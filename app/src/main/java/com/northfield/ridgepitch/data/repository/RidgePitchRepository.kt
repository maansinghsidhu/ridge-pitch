package com.northfield.ridgepitch.data.repository

import android.content.Context
import com.northfield.ridgepitch.data.local.RidgePitchDatabase
import com.northfield.ridgepitch.data.local.ShinglePresetEntity
import com.northfield.ridgepitch.data.local.toEntity
import com.northfield.ridgepitch.data.preferences.RidgePitchPreferences
import com.northfield.ridgepitch.data.preferences.UserSettingsState
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.domain.SavedEstimateSnapshot
import com.northfield.ridgepitch.domain.ShingleSpec
import com.northfield.ridgepitch.domain.ShingleType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RidgePitchRepository(context: Context) {

    private val db = RidgePitchDatabase.getInstance(context)
    private val dao = db.ridgePitchDao()
    val preferences = RidgePitchPreferences(context)

    val savedEstimatesFlow: Flow<List<SavedEstimateSnapshot>> =
        dao.observeEstimates().map { list -> list.map { it.toSnapshot() } }

    val shinglePresetsFlow: Flow<List<ShingleSpec>> =
        dao.observeShinglePresets().map { list ->
            if (list.isEmpty()) {
                defaultShingleCatalog()
            } else {
                list.map { entity ->
                    ShingleSpec(
                        manufacturerName = entity.manufacturerName,
                        shingleType = runCatching { ShingleType.valueOf(entity.shingleTypeName) }
                            .getOrDefault(ShingleType.ARCHITECTURAL_LAMINATE),
                        exposureInches = entity.exposureInches,
                        sqFtPerBundle = entity.sqFtPerBundle,
                        capLinFtPerBundle = entity.capLinFtPerBundle,
                    )
                }
            }
        }

    val settingsFlow: Flow<UserSettingsState> = preferences.settingsFlow

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.countEstimates() == 0) {
            val preset = RoofTakeoffEngine.defaultGableTemplate()
            val now = System.currentTimeMillis()
            val starter = SavedEstimateSnapshot(
                id = "estimate-starter-gable",
                title = "Oakridge Gable 24x40",
                clientName = "Sample Inspection",
                address = "412 Cedar Ridge Ln",
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
                wasteOverridePct = null,
                doubleIceEaves = false,
                shingleSpec = defaultShingleCatalog().first(),
                ventilationInput = preset.ventilationInput,
                facets = preset.facets,
            )
            saveEstimate(starter)
            defaultShingleCatalog().forEachIndexed { idx, spec ->
                dao.upsertShinglePreset(
                    ShinglePresetEntity(
                        id = "preset-$idx",
                        manufacturerName = spec.manufacturerName,
                        shingleTypeName = spec.shingleType.name,
                        exposureInches = spec.exposureInches,
                        sqFtPerBundle = spec.sqFtPerBundle,
                        capLinFtPerBundle = spec.capLinFtPerBundle,
                    ),
                )
            }
        }
    }

    suspend fun saveEstimate(snapshot: SavedEstimateSnapshot) = withContext(Dispatchers.IO) {
        val estimateEntity = snapshot.toEntity()
        val facetEntities = snapshot.facets.mapIndexed { index, facet ->
            facet.toEntity(estimateId = snapshot.id, sortOrder = index)
        }
        dao.saveEstimateWithFacets(estimateEntity, facetEntities)
    }

    suspend fun getAllEstimates(): List<SavedEstimateSnapshot> = withContext(Dispatchers.IO) {
        dao.getAllEstimates().map { it.toSnapshot() }
    }

    suspend fun deleteEstimate(estimateId: String) = withContext(Dispatchers.IO) {
        dao.deleteEstimate(estimateId)
    }

    fun defaultShingleCatalog(): List<ShingleSpec> = listOf(
        ShingleSpec(
            manufacturerName = "Landmark Architectural",
            shingleType = ShingleType.ARCHITECTURAL_LAMINATE,
            exposureInches = 5.625,
            sqFtPerBundle = 33.33,
            capLinFtPerBundle = 25.0,
        ),
        ShingleSpec(
            manufacturerName = "Supreme 3-Tab",
            shingleType = ShingleType.THREE_TAB,
            exposureInches = 5.0,
            sqFtPerBundle = 33.33,
            capLinFtPerBundle = 33.0,
        ),
        ShingleSpec(
            manufacturerName = "Grand Manor Designer",
            shingleType = ShingleType.HEAVYWEIGHT_DESIGNER,
            exposureInches = 8.0,
            sqFtPerBundle = 25.0,
            capLinFtPerBundle = 20.0,
        ),
    )
}
