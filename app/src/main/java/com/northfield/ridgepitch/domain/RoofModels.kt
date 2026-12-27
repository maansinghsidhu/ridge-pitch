package com.northfield.ridgepitch.domain

import kotlinx.serialization.Serializable

@Serializable
enum class FacetType {
    GABLE,
    HIP,
    GAMBREL,
    VALLEY,
    SHED,
}

@Serializable
enum class ShingleType(
    val sqFtPerBundle: Double,
    val bundlesPerSquare: Int,
    val capLinFtPerBundle: Double,
) {
    ARCHITECTURAL_LAMINATE(sqFtPerBundle = 33.33, bundlesPerSquare = 3, capLinFtPerBundle = 25.0),
    THREE_TAB(sqFtPerBundle = 33.33, bundlesPerSquare = 3, capLinFtPerBundle = 33.0),
    HEAVYWEIGHT_DESIGNER(sqFtPerBundle = 25.0, bundlesPerSquare = 4, capLinFtPerBundle = 20.0),
}

@Serializable
enum class VentilationCodeRatio(val denominator: Int) {
    IRC_1_300(300),
    IRC_1_150(150),
}

enum class VentilationStatus {
    BALANCED,
    EXHAUST_DEFICIT,
    INTAKE_DEFICIT,
    BOTH_DEFICIT,
}

@Serializable
data class RoofFacet(
    val id: String,
    val name: String,
    val facetType: FacetType = FacetType.GABLE,
    val horizontalLengthFt: Double,
    val horizontalWidthFt: Double,
    val risePer12: Double,
    val upperRisePer12: Double = 4.0,
    val eaveLengthFt: Double = horizontalLengthFt * 2.0,
    val rakeLengthFt: Double = 0.0,
    val ridgeLengthFt: Double = horizontalLengthFt,
    val hipLengthFt: Double = 0.0,
    val valleyLengthFt: Double = 0.0,
)

@Serializable
data class ShingleSpec(
    val manufacturerName: String = "Landmark Architectural",
    val shingleType: ShingleType = ShingleType.ARCHITECTURAL_LAMINATE,
    val exposureInches: Double = 5.625,
    val sqFtPerBundle: Double = shingleType.sqFtPerBundle,
    val capLinFtPerBundle: Double = shingleType.capLinFtPerBundle,
)

@Serializable
data class VentilationInput(
    val codeRatio: VentilationCodeRatio = VentilationCodeRatio.IRC_1_300,
    val ridgeVentLengthFt: Double = 40.0,
    val ridgeVentNfaSqInPerFt: Double = 18.0,
    val soffitVentLengthFt: Double = 80.0,
    val soffitNfaSqInPerFt: Double = 9.0,
)

@Serializable
data class RegionalRates(
    val goodMaterialPerSq: Double = 125.0,
    val betterMaterialPerSq: Double = 158.0,
    val bestMaterialPerSq: Double = 228.0,
    val baseLaborPerSq: Double = 215.0,
    val steepSlopeSurchargePerSq: Double = 55.0,
    val tearOffPerSq: Double = 78.0,
    val tearOffLayers: Int = 1,
    val disposalFlatFee: Double = 450.0,
    val overheadAndMarginPct: Double = 24.0,
)

data class FacetMetrics(
    val facetId: String,
    val horizontalAreaSqFt: Double,
    val pitchMultiplier: Double,
    val slopeDegrees: Double,
    val slopedAreaSqFt: Double,
    val effectiveRakeFt: Double,
)

data class VentilationBalanceResult(
    val atticFootprintSqFt: Double,
    val codeRatio: VentilationCodeRatio,
    val requiredTotalNfaSqIn: Double,
    val requiredExhaustNfaSqIn: Double,
    val requiredIntakeNfaSqIn: Double,
    val providedExhaustNfaSqIn: Double,
    val providedIntakeNfaSqIn: Double,
    val exhaustDeltaSqIn: Double,
    val intakeDeltaSqIn: Double,
    val recommendedRidgeVentFt: Double,
    val status: VentilationStatus,
)

data class RoofTakeoffResult(
    val facetMetrics: List<FacetMetrics>,
    val horizontalFootprintSqFt: Double,
    val totalSlopedSqFt: Double,
    val weightedPitchMultiplier: Double,
    val primaryPitchRise: Double,
    val primarySlopeDegrees: Double,
    val wastePercent: Int,
    val netSquares: Double,
    val grossSquares: Double,
    val fieldBundles: Int,
    val hipRidgeCapBundles: Int,
    val starterStripBundles: Int,
    val iceAndWaterRolls: Int,
    val syntheticUnderlaymentRolls: Int,
    val dripEdgeSticks10Ft: Int,
    val wValleyFlashingSticks10Ft: Int,
    val coilNailBoxes: Int,
    val totalEaveFt: Double,
    val totalRakeFt: Double,
    val totalRidgeFt: Double,
    val totalHipFt: Double,
    val totalValleyFt: Double,
    val ventilation: VentilationBalanceResult,
)

data class ProposalTierEstimate(
    val tierCode: String,
    val materialCost: Double,
    val laborCost: Double,
    val tearOffAndDisposalCost: Double,
    val subtotalCost: Double,
    val grossProfit: Double,
    val clientTotalPrice: Double,
    val marginPercent: Double,
)

data class ProposalComparison(
    val good: ProposalTierEstimate,
    val better: ProposalTierEstimate,
    val best: ProposalTierEstimate,
    val steepSlopeApplied: Boolean,
)

@Serializable
data class AiRoofSpecSuggestion(
    val detectedSource: String,
    val complexityLabel: String,
    val recommendedFacetType: FacetType,
    val suggestedPitchRise: Double,
    val suggestedWastePct: Int,
    val shingleManufacturer: String,
    val shingleType: ShingleType,
    val exposureInches: Double,
    val sqFtPerBundle: Double,
    val notes: String,
    val isLiveAi: Boolean,
)

data class PresetRoofTemplate(
    val id: String,
    val facets: List<RoofFacet>,
    val ventilationInput: VentilationInput,
)

@Serializable
data class EstimateBackupPayload(
    val version: Int = 1,
    val exportedAtEpochMs: Long,
    val estimates: List<SavedEstimateSnapshot>,
)

@Serializable
data class SavedEstimateSnapshot(
    val id: String,
    val title: String,
    val clientName: String,
    val address: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val wasteOverridePct: Int?,
    val doubleIceEaves: Boolean,
    val shingleSpec: ShingleSpec,
    val ventilationInput: VentilationInput,
    val facets: List<RoofFacet>,
)
