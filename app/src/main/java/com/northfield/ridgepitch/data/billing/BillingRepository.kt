package com.northfield.ridgepitch.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BillingSku(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
) {
    MONTHLY("ridgepitch_pro_monthly", BillingClient.ProductType.SUBS, "$5.99/mo"),
    YEARLY("ridgepitch_pro_yearly", BillingClient.ProductType.SUBS, "$39.99/yr"),
    LIFETIME("ridgepitch_pro_lifetime", BillingClient.ProductType.INAPP, "$69.99"),
}

data class BillingUiState(
    val isPlayProActive: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isConnected: Boolean = false,
    val pricesBySku: Map<String, String> = BillingSku.entries.associate {
        it.productId to it.fallbackPrice
    },
    val lastBillingMessage: String? = null,
)

class BillingRepository(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val productDetailsCache = mutableMapOf<String, ProductDetails>()
    private var hasSubsEntitlement = false
    private var hasInAppEntitlement = false

    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    handlePurchases(purchases)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(lastBillingMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(lastBillingMessage = "Play Billing error (${billingResult.responseCode}).")
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun startConnectionAndRefresh() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        val ready = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                        _state.update { it.copy(isConnected = ready) }
                        if (ready) {
                            queryCatalogAndPurchases()
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isConnected = false) }
                    }
                },
            )
        }.onFailure {
            _state.update { it.copy(isConnected = false) }
        }
    }

    fun onResumeRefresh() {
        if (billingClient.isReady) {
            queryAllOwnedPurchases()
        } else {
            startConnectionAndRefresh()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(lastBillingMessage = "Google Play Billing unavailable on this device.")
            }
            startConnectionAndRefresh()
            return
        }
        queryAllOwnedPurchases(userInitiated = true)
    }

    fun launchPurchase(activity: Activity, sku: BillingSku) {
        if (!billingClient.isReady) {
            _state.update {
                it.copy(lastBillingMessage = "Google Play Store is not signed in on this device.")
            }
            startConnectionAndRefresh()
            return
        }
        val details = productDetailsCache[sku.productId]
        if (details == null) {
            _state.update {
                it.copy(lastBillingMessage = "Loading Play Store pricing for ${sku.productId}...")
            }
            queryCatalogAndPurchases()
            return
        }
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (sku.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken != null) {
                productParamsBuilder.setOfferToken(offerToken)
            }
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    fun clearMessage() {
        _state.update { it.copy(lastBillingMessage = null) }
    }

    private fun queryCatalogAndPurchases() {
        queryProductsForType(
            BillingClient.ProductType.SUBS,
            listOf(BillingSku.MONTHLY.productId, BillingSku.YEARLY.productId),
        )
        queryProductsForType(
            BillingClient.ProductType.INAPP,
            listOf(BillingSku.LIFETIME.productId),
        )
        queryAllOwnedPurchases()
    }

    private fun queryProductsForType(productType: String, ids: List<String>) {
        val products = ids.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val updatedPrices = _state.value.pricesBySku.toMutableMap()
                queryResult.productDetailsList.forEach { details ->
                    productDetailsCache[details.productId] = details
                    val formatted = if (productType == BillingClient.ProductType.SUBS) {
                        details.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.firstOrNull()
                            ?.formattedPrice
                    } else {
                        details.oneTimePurchaseOfferDetails?.formattedPrice
                    }
                    if (!formatted.isNullOrBlank()) {
                        updatedPrices[details.productId] = formatted
                    }
                }
                _state.update { it.copy(pricesBySku = updatedPrices) }
            }
        }
    }

    private fun queryAllOwnedPurchases(userInitiated: Boolean = false) {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                hasSubsEntitlement = evaluatePurchases(purchases, isSubs = true)
                publishEntitlementState(userInitiated)
            }
        }

        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(inAppParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                hasInAppEntitlement = evaluatePurchases(purchases, isSubs = false)
                publishEntitlementState(userInitiated)
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        purchases.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                val isSub = purchase.products.any {
                    it == BillingSku.MONTHLY.productId || it == BillingSku.YEARLY.productId
                }
                if (isSub) hasSubsEntitlement = true else hasInAppEntitlement = true
                acknowledgeIfNeeded(purchase)
            } else if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
                _state.update {
                    it.copy(
                        isPendingPurchase = true,
                        lastBillingMessage = "Payment pending Play confirmation.",
                    )
                }
            }
        }
        publishEntitlementState(userInitiated = false)
    }

    private fun evaluatePurchases(purchases: List<Purchase>, isSubs: Boolean): Boolean {
        var active = false
        var pending = false
        val targetProducts = if (isSubs) {
            setOf(BillingSku.MONTHLY.productId, BillingSku.YEARLY.productId)
        } else {
            setOf(BillingSku.LIFETIME.productId)
        }
        purchases.forEach { purchase ->
            if (purchase.products.any { it in targetProducts }) {
                when (purchase.purchaseState) {
                    Purchase.PurchaseState.PURCHASED -> {
                        active = true
                        acknowledgeIfNeeded(purchase)
                    }
                    Purchase.PurchaseState.PENDING -> pending = true
                }
            }
        }
        if (pending) {
            _state.update { it.copy(isPendingPurchase = true) }
        }
        return active
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (!purchase.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            scope.launch(Dispatchers.IO) {
                billingClient.acknowledgePurchase(ackParams) { _ -> }
            }
        }
    }

    private fun publishEntitlementState(userInitiated: Boolean) {
        val active = hasSubsEntitlement || hasInAppEntitlement
        _state.update { prev ->
            prev.copy(
                isPlayProActive = active,
                isPendingPurchase = if (active) false else prev.isPendingPurchase,
                lastBillingMessage = when {
                    userInitiated && active -> "Pro entitlement restored."
                    userInitiated && !active -> "No active RidgePitch Pro purchases found."
                    else -> prev.lastBillingMessage
                },
            )
        }
    }
}
