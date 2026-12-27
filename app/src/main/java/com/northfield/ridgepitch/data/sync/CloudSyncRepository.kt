package com.northfield.ridgepitch.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.ridgepitch.BuildConfig
import com.northfield.ridgepitch.domain.AiRoofSpecSuggestion
import com.northfield.ridgepitch.domain.RegionalRates
import com.northfield.ridgepitch.domain.SavedEstimateSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class CloudSyncState(
    val isFirebaseProvisioned: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
    val syncedEstimateCount: Int = 0,
)

class CloudSyncRepository(context: Context) {

    private val appContext = context.applicationContext
    private val json = Json { encodeDefaults = true }

    private val _state = MutableStateFlow(
        CloudSyncState(isFirebaseProvisioned = isFirebaseReady()),
    )
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    private fun isFirebaseReady(): Boolean {
        return runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
    }

    private fun tenantAuthOrNull(): FirebaseAuth? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun namedFirestoreOrNull(): FirebaseFirestore? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    fun refreshSession() {
        val ready = isFirebaseReady()
        val user = tenantAuthOrNull()?.currentUser
        _state.update {
            it.copy(
                isFirebaseProvisioned = ready,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.IO) {
        val auth = tenantAuthOrNull()
            ?: return@withContext Result.failure(
                IllegalStateException("Cloud Auth is unavailable in offline/unprovisioned preview."),
            )
        val clientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (clientIdRes == 0) {
            return@withContext Result.failure(
                IllegalStateException("OAuth client ID not configured in this build."),
            )
        }
        val webClientId = appContext.getString(clientIdRes)
        return@withContext runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            require(
                credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
            ) { "Unsupported credential type." }
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val email = authResult.user?.email ?: authResult.user?.uid ?: "Signed-in Contractor"
            _state.update {
                it.copy(
                    signedInEmail = authResult.user?.email,
                    signedInUid = authResult.user?.uid,
                    statusMessage = "Signed in as $email",
                )
            }
            email
        }.onFailure { err ->
            _state.update { it.copy(statusMessage = err.message ?: "Google Sign-In failed.") }
        }
    }

    fun signOut() {
        tenantAuthOrNull()?.signOut()
        _state.update {
            it.copy(
                signedInEmail = null,
                signedInUid = null,
                statusMessage = "Signed out of cloud sync.",
            )
        }
    }

    suspend fun syncEstimatesAndPreferences(
        estimates: List<SavedEstimateSnapshot>,
        rates: RegionalRates,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val user = tenantAuthOrNull()?.currentUser
            ?: return@withContext Result.failure(
                IllegalStateException("Sign in first to sync estimates to Cloud Firestore."),
            )
        val db = namedFirestoreOrNull()
            ?: return@withContext Result.failure(
                IllegalStateException("Named Firestore database '${BuildConfig.FIRESTORE_DATABASE_ID}' unavailable."),
            )

        _state.update { it.copy(isSyncing = true, statusMessage = null) }
        return@withContext runCatching {
            val uid = user.uid
            val userRoot = db.collection("users").document(uid)

            estimates.forEach { est ->
                val estimateDoc = mapOf(
                    "id" to est.id,
                    "title" to est.title,
                    "clientName" to est.clientName,
                    "address" to est.address,
                    "updatedAtEpochMs" to est.updatedAtEpochMs,
                    "payloadJson" to json.encodeToString(est),
                )
                userRoot
                    .collection("records")
                    .document("roof_estimates")
                    .collection("items")
                    .document(est.id)
                    .set(estimateDoc)
                    .await()
            }

            userRoot
                .collection("preferences")
                .document("regional_rates")
                .set(
                    mapOf(
                        "updatedAtEpochMs" to System.currentTimeMillis(),
                        "ratesJson" to json.encodeToString(rates),
                    ),
                )
                .await()

            userRoot
                .collection("backups")
                .document("latest_snapshot")
                .set(
                    mapOf(
                        "updatedAtEpochMs" to System.currentTimeMillis(),
                        "estimateCount" to estimates.size,
                    ),
                )
                .await()

            _state.update {
                it.copy(
                    isSyncing = false,
                    syncedEstimateCount = estimates.size,
                    statusMessage = "Synced ${estimates.size} estimates to ${BuildConfig.FIRESTORE_DATABASE_ID}.",
                )
            }
            estimates.size
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = err.message ?: "Cloud sync failed.",
                )
            }
        }
    }

    suspend fun logAiHistory(suggestion: AiRoofSpecSuggestion) {
        val uid = tenantAuthOrNull()?.currentUser?.uid ?: return
        val db = namedFirestoreOrNull() ?: return
        withContext(Dispatchers.IO) {
            runCatching {
                val docId = System.currentTimeMillis().toString()
                db.collection("users")
                    .document(uid)
                    .collection("ai_history")
                    .document(docId)
                    .set(
                        mapOf(
                            "createdAtEpochMs" to System.currentTimeMillis(),
                            "source" to suggestion.detectedSource,
                            "pitchRise" to suggestion.suggestedPitchRise,
                            "shingleManufacturer" to suggestion.shingleManufacturer,
                            "isLiveAi" to suggestion.isLiveAi,
                        ),
                    )
                    .await()
            }
        }
    }
}
