package com.northfield.ridgepitch.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.ridgepitch.domain.RegionalRates
import com.northfield.ridgepitch.domain.VentilationCodeRatio
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val Context.ridgePitchDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ridge_pitch_prefs",
)

data class UserSettingsState(
    val useDynamicColor: Boolean = false,
    val defaultVentRatio: VentilationCodeRatio = VentilationCodeRatio.IRC_1_300,
    val doubleIceEavesDefault: Boolean = false,
    val debugProPreview: Boolean = false,
    val regionalRates: RegionalRates = RegionalRates(),
    val activePitchLabel: String = "6/12",
    val activeMultiplierLabel: String = "1.118x",
    val activeSquaresLabel: String = "11.8 sq",
    val activeBundlesLabel: String = "36 bdl",
    val lastCloudSyncEpochMs: Long = 0L,
)

class RidgePitchPreferences(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.ridgePitchDataStore
    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DEFAULT_VENT_RATIO = stringPreferencesKey("default_vent_ratio")
        val DOUBLE_ICE_EAVES = booleanPreferencesKey("double_ice_eaves")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val REGIONAL_RATES_JSON = stringPreferencesKey("regional_rates_json")
        val WIDGET_PITCH = stringPreferencesKey("widget_pitch")
        val WIDGET_MULT = stringPreferencesKey("widget_mult")
        val WIDGET_SQUARES = stringPreferencesKey("widget_squares")
        val WIDGET_BUNDLES = stringPreferencesKey("widget_bundles")
        val LAST_CLOUD_SYNC_SEC = intPreferencesKey("last_cloud_sync_sec")
    }

    val settingsFlow: Flow<UserSettingsState> = dataStore.data.map { prefs ->
        val ventRatio = prefs[Keys.DEFAULT_VENT_RATIO]?.let { raw ->
            runCatching { VentilationCodeRatio.valueOf(raw) }.getOrNull()
        } ?: VentilationCodeRatio.IRC_1_300
        val rates = prefs[Keys.REGIONAL_RATES_JSON]?.let { raw ->
            runCatching { json.decodeFromString(RegionalRates.serializer(), raw) }.getOrNull()
        } ?: RegionalRates()
        UserSettingsState(
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            defaultVentRatio = ventRatio,
            doubleIceEavesDefault = prefs[Keys.DOUBLE_ICE_EAVES] ?: false,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            regionalRates = rates,
            activePitchLabel = prefs[Keys.WIDGET_PITCH] ?: "6/12",
            activeMultiplierLabel = prefs[Keys.WIDGET_MULT] ?: "1.118x",
            activeSquaresLabel = prefs[Keys.WIDGET_SQUARES] ?: "11.8 sq",
            activeBundlesLabel = prefs[Keys.WIDGET_BUNDLES] ?: "36 bdl",
            lastCloudSyncEpochMs = (prefs[Keys.LAST_CLOUD_SYNC_SEC] ?: 0).toLong() * 1000L,
        )
    }

    suspend fun getSnapshot(): UserSettingsState = withContext(Dispatchers.IO) {
        settingsFlow.first()
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDefaultVentRatio(ratio: VentilationCodeRatio) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DEFAULT_VENT_RATIO] = ratio.name }
        }
    }

    suspend fun setDoubleIceEavesDefault(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DOUBLE_ICE_EAVES] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setRegionalRates(rates: RegionalRates) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                it[Keys.REGIONAL_RATES_JSON] = json.encodeToString(RegionalRates.serializer(), rates)
            }
        }
    }

    suspend fun updateWidgetSnapshot(
        pitchLabel: String,
        multiplierLabel: String,
        squaresLabel: String,
        bundlesLabel: String,
    ) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                it[Keys.WIDGET_PITCH] = pitchLabel
                it[Keys.WIDGET_MULT] = multiplierLabel
                it[Keys.WIDGET_SQUARES] = squaresLabel
                it[Keys.WIDGET_BUNDLES] = bundlesLabel
            }
        }
    }

    suspend fun markCloudSyncCompleted(epochMs: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                it[Keys.LAST_CLOUD_SYNC_SEC] = (epochMs / 1000L).toInt()
            }
        }
    }
}
