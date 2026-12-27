package com.northfield.ridgepitch.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RidgePitchDao {

    @Transaction
    @Query("SELECT * FROM roof_estimates ORDER BY updatedAtEpochMs DESC")
    fun observeEstimates(): Flow<List<RoofEstimateWithFacets>>

    @Transaction
    @Query("SELECT * FROM roof_estimates ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllEstimates(): List<RoofEstimateWithFacets>

    @Query("SELECT COUNT(*) FROM roof_estimates")
    suspend fun countEstimates(): Int

    @Upsert
    suspend fun upsertEstimate(estimate: RoofEstimateEntity)

    @Upsert
    suspend fun upsertFacets(facets: List<RoofFacetEntity>)

    @Query("DELETE FROM roof_facets WHERE estimateId = :estimateId AND id NOT IN (:keepFacetIds)")
    suspend fun deleteRemovedFacets(estimateId: String, keepFacetIds: List<String>)

    @Query("DELETE FROM roof_facets WHERE estimateId = :estimateId")
    suspend fun deleteAllFacetsForEstimate(estimateId: String)

    @Transaction
    suspend fun saveEstimateWithFacets(
        estimate: RoofEstimateEntity,
        facets: List<RoofFacetEntity>,
    ) {
        upsertEstimate(estimate)
        if (facets.isEmpty()) {
            deleteAllFacetsForEstimate(estimate.id)
        } else {
            deleteRemovedFacets(estimate.id, facets.map { it.id })
            upsertFacets(facets)
        }
    }

    @Query("DELETE FROM roof_estimates WHERE id = :estimateId")
    suspend fun deleteEstimate(estimateId: String)

    @Query("SELECT * FROM shingle_catalog_presets ORDER BY manufacturerName ASC")
    fun observeShinglePresets(): Flow<List<ShinglePresetEntity>>

    @Upsert
    suspend fun upsertShinglePreset(preset: ShinglePresetEntity)
}
