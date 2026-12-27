package com.northfield.ridgepitch.domain

import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.math.tan

object RoofTakeoffEngine {

    const val MIN_RISE_PER_12 = 2.0
    const val MAX_RISE_PER_12 = 18.0
    private const val RUN_INCHES = 12.0
    private const val SQ_FT_PER_SQUARE = 100.0
    private const val ICE_WATER_NET_SQ_FT_PER_ROLL = 180.0
    private const val ICE_WATER_COURSE_WIDTH_FT = 3.0
    private const val SYNTHETIC_NET_SQ_FT_PER_ROLL = 900.0
    private const val DRIP_EDGE_STICK_FT = 10.0
    private const val DRIP_EDGE_OVERLAP_FACTOR = 1.05
    private const val VALLEY_STICK_NET_FT = 9.5
    private const val STARTER_BUNDLE_LIN_FT = 100.0
    private const val NAILS_PER_BOX = 7200.0
    private const val NAILS_PER_SQUARE_STANDARD = 320.0
    private const val NAILS_PER_SQUARE_STEEP = 480.0
    private const val STEEP_SLOPE_THRESHOLD_RISE = 7.0
    private const val LOW_SLOPE_DOUBLE_ICE_RISE = 4.0

    fun clampRise(risePer12: Double): Double {
        return risePer12.coerceIn(MIN_RISE_PER_12, MAX_RISE_PER_12)
    }

    fun pitchMultiplier(risePer12: Double): Double {
        val safeRise = clampRise(risePer12)
        val ratio = safeRise / RUN_INCHES
        return sqrt(1.0 + ratio * ratio)
    }

    fun pitchDegrees(risePer12: Double): Double {
        val safeRise = clampRise(risePer12)
        return Math.toDegrees(atan(safeRise / RUN_INCHES))
    }

    fun degreesToRisePer12(degrees: Double): Double {
        val clampedDeg = degrees.coerceIn(5.0, 62.0)
        val rise = tan(Math.toRadians(clampedDeg)) * RUN_INCHES
        val roundedHalf = (rise * 2.0).roundToInt() / 2.0
        return clampRise(roundedHalf)
    }

    fun computeFacetMetrics(facet: RoofFacet): FacetMetrics {
        val safeLen = max(1.0, facet.horizontalLengthFt)
        val safeWidth = max(1.0, facet.horizontalWidthFt)
        val horizontalArea = safeLen * safeWidth
        val mult = when (facet.facetType) {
            FacetType.GAMBREL -> {
                val lowerMult = pitchMultiplier(facet.risePer12)
                val upperMult = pitchMultiplier(facet.upperRisePer12)
                (lowerMult + upperMult) / 2.0
            }
            else -> pitchMultiplier(facet.risePer12)
        }
        val slopedArea = horizontalArea * mult
        val computedRake = if (facet.rakeLengthFt > 0.0) {
            facet.rakeLengthFt
        } else {
            when (facet.facetType) {
                FacetType.GABLE -> safeWidth * mult * 2.0
                FacetType.GAMBREL -> safeWidth * mult * 2.0
                FacetType.SHED -> safeWidth * mult * 2.0
                FacetType.HIP, FacetType.VALLEY -> 0.0
            }
        }
        return FacetMetrics(
            facetId = facet.id,
            horizontalAreaSqFt = horizontalArea,
            pitchMultiplier = mult,
            slopeDegrees = pitchDegrees(facet.risePer12),
            slopedAreaSqFt = slopedArea,
            effectiveRakeFt = computedRake,
        )
    }

    fun recommendedWastePercent(facets: List<RoofFacet>): Int {
        if (facets.isEmpty()) return 10
        val hasHip = facets.any { it.facetType == FacetType.HIP || it.hipLengthFt > 0.0 }
        val hasValley = facets.any { it.facetType == FacetType.VALLEY || it.valleyLengthFt > 0.0 }
        val hasGambrel = facets.any { it.facetType == FacetType.GAMBREL }
        var waste = 10
        if (hasHip || hasGambrel) waste += 4
        if (hasValley) waste += 4
        if (facets.size >= 4) waste += 2
        return waste.coerceIn(10, 22)
    }

    fun calculateTakeoff(
        facets: List<RoofFacet>,
        shingleSpec: ShingleSpec,
        wastePercentOverride: Int? = null,
        doubleIceEaves: Boolean = false,
        ventilationInput: VentilationInput = VentilationInput(),
    ): RoofTakeoffResult {
        val metrics = facets.map(::computeFacetMetrics)
        val totalHoriz = metrics.sumOf { it.horizontalAreaSqFt }
        val totalSloped = metrics.sumOf { it.slopedAreaSqFt }
        val weightedMult = if (totalHoriz > 0.0) totalSloped / totalHoriz else 1.0
        val primaryFacet = facets.maxByOrNull { it.horizontalLengthFt * it.horizontalWidthFt }
        val primaryRise = primaryFacet?.risePer12 ?: 6.0
        val primaryDegrees = pitchDegrees(primaryRise)

        val wastePct = (wastePercentOverride ?: recommendedWastePercent(facets)).coerceIn(0, 35)
        val netSq = totalSloped / SQ_FT_PER_SQUARE
        val grossSqFt = totalSloped * (1.0 + wastePct / 100.0)
        val grossSq = grossSqFt / SQ_FT_PER_SQUARE

        val bundleCoverage = shingleSpec.sqFtPerBundle.coerceAtLeast(15.0)
        val fieldBundles = if (grossSqFt > 0.0) ceil(grossSqFt / bundleCoverage).toInt() else 0

        val totalEave = facets.sumOf { max(0.0, it.eaveLengthFt) }
        val totalRake = metrics.sumOf { max(0.0, it.effectiveRakeFt) }
        val totalRidge = facets.sumOf { max(0.0, it.ridgeLengthFt) }
        val totalHip = facets.sumOf { max(0.0, it.hipLengthFt) }
        val totalValley = facets.sumOf { max(0.0, it.valleyLengthFt) }

        val capCoverage = shingleSpec.capLinFtPerBundle.coerceAtLeast(10.0)
        val ridgeHipFt = totalRidge + totalHip
        val capBundles = if (ridgeHipFt > 0.0) ceil(ridgeHipFt / capCoverage).toInt() else 0

        val perimeterStarterFt = totalEave + totalRake
        val starterBundles = if (perimeterStarterFt > 0.0) {
            ceil(perimeterStarterFt / STARTER_BUNDLE_LIN_FT).toInt()
        } else {
            0
        }

        val eaveCourseCount = if (doubleIceEaves || primaryRise < LOW_SLOPE_DOUBLE_ICE_RISE) 2 else 1
        val iceWaterSqFt =
            (totalEave * ICE_WATER_COURSE_WIDTH_FT * eaveCourseCount) +
                (totalValley * ICE_WATER_COURSE_WIDTH_FT)
        val iceWaterRolls = if (iceWaterSqFt > 0.0) {
            ceil(iceWaterSqFt / ICE_WATER_NET_SQ_FT_PER_ROLL).toInt()
        } else {
            0
        }

        val remainingSyntheticSqFt = max(0.0, totalSloped - iceWaterSqFt)
        val syntheticRolls = if (remainingSyntheticSqFt > 0.0) {
            ceil(remainingSyntheticSqFt / SYNTHETIC_NET_SQ_FT_PER_ROLL).toInt()
        } else {
            0
        }

        val dripEdgeSticks = if (perimeterStarterFt > 0.0) {
            ceil((perimeterStarterFt * DRIP_EDGE_OVERLAP_FACTOR) / DRIP_EDGE_STICK_FT).toInt()
        } else {
            0
        }

        val valleySticks = if (totalValley > 0.0) {
            ceil(totalValley / VALLEY_STICK_NET_FT).toInt()
        } else {
            0
        }

        val nailsPerSq = if (primaryRise >= STEEP_SLOPE_THRESHOLD_RISE) {
            NAILS_PER_SQUARE_STEEP
        } else {
            NAILS_PER_SQUARE_STANDARD
        }
        val nailBoxes = if (grossSq > 0.0) {
            ceil((grossSq * nailsPerSq) / NAILS_PER_BOX).toInt()
        } else {
            0
        }

        val ventilation = calculateVentilationBalance(
            atticFootprintSqFt = totalHoriz,
            input = ventilationInput,
        )

        return RoofTakeoffResult(
            facetMetrics = metrics,
            horizontalFootprintSqFt = totalHoriz,
            totalSlopedSqFt = totalSloped,
            weightedPitchMultiplier = weightedMult,
            primaryPitchRise = primaryRise,
            primarySlopeDegrees = primaryDegrees,
            wastePercent = wastePct,
            netSquares = netSq,
            grossSquares = grossSq,
            fieldBundles = fieldBundles,
            hipRidgeCapBundles = capBundles,
            starterStripBundles = starterBundles,
            iceAndWaterRolls = iceWaterRolls,
            syntheticUnderlaymentRolls = syntheticRolls,
            dripEdgeSticks10Ft = dripEdgeSticks,
            wValleyFlashingSticks10Ft = valleySticks,
            coilNailBoxes = nailBoxes,
            totalEaveFt = totalEave,
            totalRakeFt = totalRake,
            totalRidgeFt = totalRidge,
            totalHipFt = totalHip,
            totalValleyFt = totalValley,
            ventilation = ventilation,
        )
    }

    fun calculateVentilationBalance(
        atticFootprintSqFt: Double,
        input: VentilationInput,
    ): VentilationBalanceResult {
        val safeFootprint = max(0.0, atticFootprintSqFt)
        val requiredTotalNfaSqIn = (safeFootprint / input.codeRatio.denominator.toDouble()) * 144.0
        val requiredExhaust = requiredTotalNfaSqIn / 2.0
        val requiredIntake = requiredTotalNfaSqIn / 2.0

        val providedExhaust = max(0.0, input.ridgeVentLengthFt) * max(0.0, input.ridgeVentNfaSqInPerFt)
        val providedIntake = max(0.0, input.soffitVentLengthFt) * max(0.0, input.soffitNfaSqInPerFt)

        val exhaustDelta = providedExhaust - requiredExhaust
        val intakeDelta = providedIntake - requiredIntake

        val exhaustShort = exhaustDelta < -1.0
        val intakeShort = intakeDelta < -1.0

        val status = when {
            exhaustShort && intakeShort -> VentilationStatus.BOTH_DEFICIT
            exhaustShort -> VentilationStatus.EXHAUST_DEFICIT
            intakeShort -> VentilationStatus.INTAKE_DEFICIT
            else -> VentilationStatus.BALANCED
        }

        val perFtNfa = input.ridgeVentNfaSqInPerFt.coerceAtLeast(1.0)
        val recommendedRidgeFt = ceil(requiredExhaust / perFtNfa)

        return VentilationBalanceResult(
            atticFootprintSqFt = safeFootprint,
            codeRatio = input.codeRatio,
            requiredTotalNfaSqIn = requiredTotalNfaSqIn,
            requiredExhaustNfaSqIn = requiredExhaust,
            requiredIntakeNfaSqIn = requiredIntake,
            providedExhaustNfaSqIn = providedExhaust,
            providedIntakeNfaSqIn = providedIntake,
            exhaustDeltaSqIn = exhaustDelta,
            intakeDeltaSqIn = intakeDelta,
            recommendedRidgeVentFt = recommendedRidgeFt,
            status = status,
        )
    }

    fun calculateProposalComparison(
        takeoff: RoofTakeoffResult,
        rates: RegionalRates,
    ): ProposalComparison {
        val squares = takeoff.grossSquares.coerceAtLeast(0.0)
        val steepSlope = takeoff.primaryPitchRise >= STEEP_SLOPE_THRESHOLD_RISE
        val effectiveLaborRate = rates.baseLaborPerSq +
            if (steepSlope) rates.steepSlopeSurchargePerSq else 0.0
        val layers = rates.tearOffLayers.coerceIn(0, 3)

        fun buildTier(tierCode: String, materialRatePerSq: Double): ProposalTierEstimate {
            val matCost = squares * max(0.0, materialRatePerSq)
            val laborCost = squares * max(0.0, effectiveLaborRate)
            val tearOffCost = (squares * max(0.0, rates.tearOffPerSq) * layers) +
                if (layers > 0 && squares > 0.0) max(0.0, rates.disposalFlatFee) else 0.0
            val subtotal = matCost + laborCost + tearOffCost
            val marginFrac = (rates.overheadAndMarginPct.coerceIn(0.0, 65.0)) / 100.0
            val clientTotal = if (marginFrac < 0.95) subtotal / (1.0 - marginFrac) else subtotal
            val profit = clientTotal - subtotal
            val actualMarginPct = if (clientTotal > 0.0) (profit / clientTotal) * 100.0 else 0.0
            return ProposalTierEstimate(
                tierCode = tierCode,
                materialCost = matCost,
                laborCost = laborCost,
                tearOffAndDisposalCost = tearOffCost,
                subtotalCost = subtotal,
                grossProfit = profit,
                clientTotalPrice = clientTotal,
                marginPercent = actualMarginPct,
            )
        }

        return ProposalComparison(
            good = buildTier("GOOD", rates.goodMaterialPerSq),
            better = buildTier("BETTER", rates.betterMaterialPerSq),
            best = buildTier("BEST", rates.bestMaterialPerSq),
            steepSlopeApplied = steepSlope,
        )
    }

    fun defaultGableTemplate(): PresetRoofTemplate = PresetRoofTemplate(
        id = "gable_standard",
        facets = listOf(
            RoofFacet(
                id = "gable-main",
                name = "Main Gable 24x40",
                facetType = FacetType.GABLE,
                horizontalLengthFt = 40.0,
                horizontalWidthFt = 24.0,
                risePer12 = 6.0,
                eaveLengthFt = 80.0,
                rakeLengthFt = 53.7,
                ridgeLengthFt = 40.0,
                hipLengthFt = 0.0,
                valleyLengthFt = 0.0,
            ),
        ),
        ventilationInput = VentilationInput(
            codeRatio = VentilationCodeRatio.IRC_1_300,
            ridgeVentLengthFt = 32.0,
            ridgeVentNfaSqInPerFt = 18.0,
            soffitVentLengthFt = 72.0,
            soffitNfaSqInPerFt = 9.0,
        ),
    )

    fun presetTemplates(): List<PresetRoofTemplate> = listOf(
        defaultGableTemplate(),
        PresetRoofTemplate(
            id = "hip_estate",
            facets = listOf(
                RoofFacet(
                    id = "hip-main",
                    name = "Main Hip 30x48",
                    facetType = FacetType.HIP,
                    horizontalLengthFt = 48.0,
                    horizontalWidthFt = 30.0,
                    risePer12 = 7.0,
                    eaveLengthFt = 156.0,
                    rakeLengthFt = 0.0,
                    ridgeLengthFt = 18.0,
                    hipLengthFt = 89.0,
                    valleyLengthFt = 0.0,
                ),
            ),
            ventilationInput = VentilationInput(
                codeRatio = VentilationCodeRatio.IRC_1_300,
                ridgeVentLengthFt = 16.0,
                ridgeVentNfaSqInPerFt = 18.0,
                soffitVentLengthFt = 140.0,
                soffitNfaSqInPerFt = 9.0,
            ),
        ),
        PresetRoofTemplate(
            id = "valley_intersection",
            facets = listOf(
                RoofFacet(
                    id = "valley-primary",
                    name = "Primary Wing 28x44",
                    facetType = FacetType.GABLE,
                    horizontalLengthFt = 44.0,
                    horizontalWidthFt = 28.0,
                    risePer12 = 8.0,
                    eaveLengthFt = 88.0,
                    rakeLengthFt = 67.3,
                    ridgeLengthFt = 44.0,
                    hipLengthFt = 0.0,
                    valleyLengthFt = 0.0,
                ),
                RoofFacet(
                    id = "valley-cross",
                    name = "Cross Gable + Valleys",
                    facetType = FacetType.VALLEY,
                    horizontalLengthFt = 20.0,
                    horizontalWidthFt = 22.0,
                    risePer12 = 8.0,
                    eaveLengthFt = 40.0,
                    rakeLengthFt = 26.4,
                    ridgeLengthFt = 20.0,
                    hipLengthFt = 0.0,
                    valleyLengthFt = 34.0,
                ),
            ),
            ventilationInput = VentilationInput(
                codeRatio = VentilationCodeRatio.IRC_1_150,
                ridgeVentLengthFt = 48.0,
                ridgeVentNfaSqInPerFt = 18.0,
                soffitVentLengthFt = 116.0,
                soffitNfaSqInPerFt = 9.0,
            ),
        ),
        PresetRoofTemplate(
            id = "gambrel_barn",
            facets = listOf(
                RoofFacet(
                    id = "gambrel-barn",
                    name = "Gambrel Barn 26x36",
                    facetType = FacetType.GAMBREL,
                    horizontalLengthFt = 36.0,
                    horizontalWidthFt = 26.0,
                    risePer12 = 16.0,
                    upperRisePer12 = 4.0,
                    eaveLengthFt = 72.0,
                    rakeLengthFt = 70.4,
                    ridgeLengthFt = 36.0,
                    hipLengthFt = 0.0,
                    valleyLengthFt = 0.0,
                ),
            ),
            ventilationInput = VentilationInput(
                codeRatio = VentilationCodeRatio.IRC_1_300,
                ridgeVentLengthFt = 32.0,
                ridgeVentNfaSqInPerFt = 18.0,
                soffitVentLengthFt = 64.0,
                soffitNfaSqInPerFt = 9.0,
            ),
        ),
    )

    fun buildDistributorOrderText(
        jobTitle: String,
        shingleSpec: ShingleSpec,
        takeoff: RoofTakeoffResult,
    ): String = buildString {
        appendLine("RIDGEPITCH MATERIAL ORDER — $jobTitle")
        appendLine("Shingle Spec: ${shingleSpec.manufacturerName} (${shingleSpec.shingleType.name})")
        val degText = formatOneDecimal(takeoff.primarySlopeDegrees)
        val multText = formatThreeDecimals(takeoff.weightedPitchMultiplier)
        appendLine("Pitch: ${formatRise(takeoff.primaryPitchRise)}/12 ($degText deg, x$multText)")
        appendLine(
            "Sloped Area: ${takeoff.totalSlopedSqFt.roundToInt()} sq ft | " +
                "Gross Squares (${takeoff.wastePercent}% waste): ${formatTwoDecimals(takeoff.grossSquares)} sq",
        )
        appendLine("---")
        appendLine("• Field Shingles: ${takeoff.fieldBundles} bundles")
        appendLine("• Hip & Ridge Cap: ${takeoff.hipRidgeCapBundles} bundles")
        appendLine("• Starter Strip: ${takeoff.starterStripBundles} bundles")
        appendLine("• Ice & Water Shield: ${takeoff.iceAndWaterRolls} rolls")
        appendLine("• Synthetic Underlayment: ${takeoff.syntheticUnderlaymentRolls} rolls")
        appendLine("• 10-ft Drip Edge: ${takeoff.dripEdgeSticks10Ft} sticks")
        appendLine("• 10-ft W-Valley Flashing: ${takeoff.wValleyFlashingSticks10Ft} sticks")
        appendLine("• 1-1/4\" Coil Roofing Nails: ${takeoff.coilNailBoxes} boxes")
        val exhaustIn = takeoff.ventilation.providedExhaustNfaSqIn.roundToInt()
        val intakeIn = takeoff.ventilation.providedIntakeNfaSqIn.roundToInt()
        appendLine(
            "• IRC ${takeoff.ventilation.codeRatio.name}: Exhaust $exhaustIn sq in / " +
                "Intake $intakeIn sq in (${takeoff.ventilation.status.name})",
        )
    }

    fun formatRise(rise: Double): String {
        val rounded = (rise * 2.0).roundToInt() / 2.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.1f", rounded)
        }
    }

    fun formatOneDecimal(value: Double): String {
        return String.format(java.util.Locale.US, "%.1f", value)
    }

    fun formatTwoDecimals(value: Double): String {
        return String.format(java.util.Locale.US, "%.2f", value)
    }

    fun formatThreeDecimals(value: Double): String {
        return String.format(java.util.Locale.US, "%.3f", value)
    }
}
