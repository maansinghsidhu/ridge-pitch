package com.northfield.ridgepitch.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.ridgepitch.BuildConfig
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.data.billing.BillingSku
import com.northfield.ridgepitch.data.billing.BillingUiState
import com.northfield.ridgepitch.ui.theme.TabularMetricMedium

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallSheet(
    billingState: BillingUiState,
    debugProPreview: Boolean,
    onToggleDebugPreview: (Boolean) -> Unit,
    onPurchaseSku: (Activity, BillingSku) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_paywall"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.paywall_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))
            val bullets = listOf(
                R.string.pro_benefit_ai,
                R.string.pro_benefit_pdf,
                R.string.pro_benefit_sync,
                R.string.pro_benefit_analytics,
            )
            bullets.forEach { resId ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(resId),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Best value annual highlighted
            SkuOptionCard(
                title = stringResource(R.string.sku_yearly_title),
                subtitle = stringResource(R.string.sku_yearly_badge),
                price = billingState.pricesBySku[BillingSku.YEARLY.productId] ?: BillingSku.YEARLY.fallbackPrice,
                highlighted = true,
                tag = "btn_buy_yearly",
                onClick = { activity?.let { onPurchaseSku(it, BillingSku.YEARLY) } },
            )
            Spacer(modifier = Modifier.height(8.dp))
            SkuOptionCard(
                title = stringResource(R.string.sku_monthly_title),
                subtitle = stringResource(R.string.sku_monthly_sub),
                price = billingState.pricesBySku[BillingSku.MONTHLY.productId] ?: BillingSku.MONTHLY.fallbackPrice,
                highlighted = false,
                tag = "btn_buy_monthly",
                onClick = { activity?.let { onPurchaseSku(it, BillingSku.MONTHLY) } },
            )
            Spacer(modifier = Modifier.height(8.dp))
            SkuOptionCard(
                title = stringResource(R.string.sku_lifetime_title),
                subtitle = stringResource(R.string.sku_lifetime_sub),
                price = billingState.pricesBySku[BillingSku.LIFETIME.productId] ?: BillingSku.LIFETIME.fallbackPrice,
                highlighted = false,
                tag = "btn_buy_lifetime",
                onClick = { activity?.let { onPurchaseSku(it, BillingSku.LIFETIME) } },
            )

            if (billingState.isPendingPurchase) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.billing_pending_notice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            billingState.lastBillingMessage?.let { billingMsg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = billingMsg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("text_billing_status"),
                )
            }

            if (BuildConfig.DEBUG) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    onClick = { onToggleDebugPreview(!debugProPreview) },
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_debug_pro_preview"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.debug_pro_preview_title),
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = stringResource(R.string.debug_pro_preview_sub),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = debugProPreview,
                            onCheckedChange = onToggleDebugPreview,
                            modifier = Modifier.testTag("switch_debug_pro_preview"),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.action_restore_purchases))
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_dismiss_paywall"),
                ) {
                    Text(stringResource(R.string.action_close))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SkuOptionCard(
    title: String,
    subtitle: String,
    price: String,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = if (highlighted) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onClick,
                modifier = Modifier.testTag(tag),
            ) {
                Text(text = price, style = TabularMetricMedium)
            }
        }
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
