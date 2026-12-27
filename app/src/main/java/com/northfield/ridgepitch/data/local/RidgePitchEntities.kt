package com.northfield.ridgepitch.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.northfield.ridgepitch.domain.FacetType
import com.northfield.ridgepitch.domain.RoofFacet
import com.northfield.ridgepitch.domain.SavedEstimateSnapshot
import com.northfield.ridgepitch.domain.ShingleSpec
import com.northfield.ridgepitch.domain.ShingleType
import com.northfield.ridgepitch.domain.VentilationCodeRatio
import com.northfield.ridgepitch.domain.VentilationInput

@Entity(tableName = "roof_estimates")
data class RoofEstimateEntity(
    @PrimaryKey val id: String,
    val title: String,
    val clientName: String,
    val address: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val wasteOverridePct: Int?,
    val doubleIceEaves: Boolean,
    val shingleManufacturer: String,
    val shingleTypeName: String,
    val exposureInches: Double,
    val sqFtPerBundle: Double,
    val capLinFtPerBundle: Double,
    val ventRatioName: String,
    val ridgeVentLengthFt: Double,
    val ridgeVentNfaSqInPerFt: Double,
    val soffitVentLengthFt: Double,
    val soffitNfaSqInPerFt: Double,
)

@Entity(
    tableName = "roof_facets",
    foreignKeys = [
        ForeignKey(
            entity = RoofEstimateEntity::class,
            parentColumns = ["id"],
            childColumns = ["estimateId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["estimateId"])],
)
data class RoofFacetEntity(
    @PrimaryKey val id: String,
    val estimateId: String,
    val sortOrder: Int,
    val name: String,
    val facetTypeName: String,
    val horizontalLengthFt: Double,
    val horizontalWidthFt: Double,
    val risePer12: Double,
    val upperRisePer12: Double,
    val eaveLengthFt: Double,
    val rakeLengthFt: Double,
    val ridgeLengthFt: Double,
    val hipLengthFt: Double,
    val valleyLengthFt: Double,
)

@Entity(tableName = "shingle_catalog_presets")
data class ShinglePresetEntity(
    @PrimaryKey val id: String,
    val manufacturerName: String,
    val shingleTypeName: String,
    val exposureInches: Double,
    val sqFtPerBundle: Double,
    val capLinFtPerBundle: Double,
)

data class RoofEstimateWithFacets(
    @Embedded val estimate: RoofEstimateEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "estimateId",
    )
    val facets: List<RoofFacetEntity>,
) {
    fun toSnapshot(): SavedEstimateSnapshot {
        val shingleType = runCatching { ShingleType.valueOf(estimate.shingleTypeName) }
            .getOrDefault(ShingleType.ARCHITECTURAL_LAMINATE)
        val ventRatio = runCatching { VentilationCodeRatio.valueOf(estimate.ventRatioName) }
            .getOrDefault(VentilationCodeRatio.IRC_1_300)
        return SavedEstimateSnapshot(
            id = estimate.id,
            title = estimate.title,
            clientName = estimate.clientName,
            address = estimate.address,
            createdAtEpochMs = estimate.createdAtEpochMs,
            updatedAtEpochMs = estimate.updatedAtEpochMs,
            wasteOverridePct = estimate.wasteOverridePct,
            doubleIceEaves = estimate.doubleIceEaves,
            shingleSpec = ShingleSpec(
                manufacturerName = estimate.shingleManufacturer,
                shingleType = shingleType,
                exposureInches = estimate.exposureInches,
                sqFtPerBundle = estimate.sqFtPerBundle,
                capLinFtPerBundle = estimate.capLinFtPerBundle,
            ),
            ventilationInput = VentilationInput(
                codeRatio = ventRatio,
                ridgeVentLengthFt = estimate.ridgeVentLengthFt,
                ridgeVentNfaSqInPerFt = estimate.ridgeVentNfaSqInPerFt,
                soffitVentLengthFt = estimate.soffitVentLengthFt,
                soffitNfaSqInPerFt = estimate.soffitNfaSqInPerFt,
            ),
            facets = facets
                .sortedBy { it.sortOrder }
                .map { f ->
                    RoofFacet(
                        id = f.id,
                        name = f.name,
                        facetType = runCatching { FacetType.valueOf(f.facetTypeName) }
                            .getOrDefault(FacetType.GABLE),
                        horizontalLengthFt = f.horizontalLengthFt,
                        horizontalWidthFt = f.horizontalWidthFt,
                        risePer12 = f.risePer12,
                        upperRisePer12 = f.upperRisePer12,
                        eaveLengthFt = f.eaveLengthFt,
                        rakeLengthFt = f.rakeLengthFt,
                        ridgeLengthFt = f.ridgeLengthFt,
                        hipLengthFt = f.hipLengthFt,
                        valleyLengthFt = f.valleyLengthFt,
                    )
                },
        )
    }
}

fun SavedEstimateSnapshot.toEntity(): RoofEstimateEntity = RoofEstimateEntity(
    id = id,
    title = title,
    clientName = clientName,
    address = address,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    wasteOverridePct = wasteOverridePct,
    doubleIceEaves = doubleIceEaves,
    shingleManufacturer = shingleSpec.manufacturerName,
    shingleTypeName = shingleSpec.shingleType.name,
    exposureInches = shingleSpec.exposureInches,
    sqFtPerBundle = shingleSpec.sqFtPerBundle,
    capLinFtPerBundle = shingleSpec.capLinFtPerBundle,
    ventRatioName = ventilationInput.codeRatio.name,
    ridgeVentLengthFt = ventilationInput.ridgeVentLengthFt,
    ridgeVentNfaSqInPerFt = ventilationInput.ridgeVentNfaSqInPerFt,
    soffitVentLengthFt = ventilationInput.soffitVentLengthFt,
    soffitNfaSqInPerFt = ventilationInput.soffitNfaSqInPerFt,
)

fun RoofFacet.toEntity(estimateId: String, sortOrder: Int): RoofFacetEntity = RoofFacetEntity(
    id = id,
    estimateId = estimateId,
    sortOrder = sortOrder,
    name = name,
    facetTypeName = facetType.name,
    horizontalLengthFt = horizontalLengthFt,
    horizontalWidthFt = horizontalWidthFt,
    risePer12 = risePer12,
    upperRisePer12 = upperRisePer12,
    eaveLengthFt = eaveLengthFt,
    rakeLengthFt = rakeLengthFt,
    ridgeLengthFt = ridgeLengthFt,
    hipLengthFt = hipLengthFt,
    valleyLengthFt = valleyLengthFt,
)
