package com.northfield.ridgepitch

import com.northfield.ridgepitch.domain.FacetType
import com.northfield.ridgepitch.domain.RegionalRates
import com.northfield.ridgepitch.domain.RoofFacet
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.domain.ShingleSpec
import com.northfield.ridgepitch.domain.ShingleType
import com.northfield.ridgepitch.domain.VentilationCodeRatio
import com.northfield.ridgepitch.domain.VentilationInput
import com.northfield.ridgepitch.domain.VentilationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoofTakeoffEngineTest {

    @Test
    fun pitchMultiplierMatchesExactRoofingGeometry() {
        assertEquals(1.05409, RoofTakeoffEngine.pitchMultiplier(4.0), 0.0001)
        assertEquals(1.11803, RoofTakeoffEngine.pitchMultiplier(6.0), 0.0001)
        assertEquals(1.41421, RoofTakeoffEngine.pitchMultiplier(12.0), 0.0001)
        assertEquals(RoofTakeoffEngine.pitchMultiplier(2.0), RoofTakeoffEngine.pitchMultiplier(0.5), 0.0001)
        assertEquals(RoofTakeoffEngine.pitchMultiplier(18.0), RoofTakeoffEngine.pitchMultiplier(24.0), 0.0001)
    }

    @Test
    fun degreesConversionRoundTripsHalfPitch() {
        val deg = RoofTakeoffEngine.pitchDegrees(8.0)
        assertEquals(33.69, deg, 0.05)
        assertEquals(8.0, RoofTakeoffEngine.degreesToRisePer12(deg), 0.01)
    }

    @Test
    fun gableTakeoffComputesSquaresBundlesUnderlaymentAndFlashing() {
        val template = RoofTakeoffEngine.defaultGableTemplate()
        val result = RoofTakeoffEngine.calculateTakeoff(
            facets = template.facets,
            shingleSpec = ShingleSpec(shingleType = ShingleType.ARCHITECTURAL_LAMINATE),
            wastePercentOverride = 10,
            doubleIceEaves = false,
            ventilationInput = template.ventilationInput,
        )

        // 24 * 40 = 960 sq ft horizontal * 1.118034 = 1073.31 sq ft sloped
        assertEquals(960.0, result.horizontalFootprintSqFt, 0.1)
        assertEquals(1073.31, result.totalSlopedSqFt, 0.5)
        assertEquals(10, result.wastePercent)
        // Gross = 1073.31 * 1.10 = 1180.64 sq ft = 11.81 squares
        assertEquals(11.81, result.grossSquares, 0.05)
        // 1180.64 / 33.33 = 35.42 -> ceil = 36 bundles
        assertEquals(36, result.fieldBundles)
        // 40 ft ridge / 25 lin ft per cap bundle = 2 bundles
        assertEquals(2, result.hipRidgeCapBundles)
        // 80 ft eave * 3 ft = 240 sq ft -> ceil(240/180) = 2 rolls
        assertEquals(2, result.iceAndWaterRolls)
        assertTrue(result.syntheticUnderlaymentRolls >= 1)
        assertTrue(result.dripEdgeSticks10Ft >= 14)
        assertEquals(0, result.wValleyFlashingSticks10Ft)
    }

    @Test
    fun designerShinglesIncreaseBundlesAndLowPitchDoublesIceCourse() {
        val lowSlopeGable = listOf(
            RoofFacet(
                id = "low",
                name = "Low Slope",
                facetType = FacetType.GABLE,
                horizontalLengthFt = 40.0,
                horizontalWidthFt = 24.0,
                risePer12 = 3.0,
                eaveLengthFt = 80.0,
                rakeLengthFt = 49.4,
                ridgeLengthFt = 40.0,
            ),
        )
        val arch = RoofTakeoffEngine.calculateTakeoff(
            facets = lowSlopeGable,
            shingleSpec = ShingleSpec(shingleType = ShingleType.ARCHITECTURAL_LAMINATE),
        )
        val designer = RoofTakeoffEngine.calculateTakeoff(
            facets = lowSlopeGable,
            shingleSpec = ShingleSpec(shingleType = ShingleType.HEAVYWEIGHT_DESIGNER),
        )
        assertTrue(designer.fieldBundles > arch.fieldBundles)
        // <4/12 automatically uses 2 courses of 3 ft = 480 sq ft -> ceil(480/180) = 3 rolls
        assertEquals(3, arch.iceAndWaterRolls)
    }

    @Test
    fun ircVentilationDetectsBalancedAndDeficits() {
        val balanced = RoofTakeoffEngine.calculateVentilationBalance(
            atticFootprintSqFt = 1200.0,
            input = VentilationInput(
                codeRatio = VentilationCodeRatio.IRC_1_300,
                ridgeVentLengthFt = 20.0,
                ridgeVentNfaSqInPerFt = 18.0,
                soffitVentLengthFt = 40.0,
                soffitNfaSqInPerFt = 9.0,
            ),
        )
        assertEquals(576.0, balanced.requiredTotalNfaSqIn, 0.1)
        assertEquals(VentilationStatus.BALANCED, balanced.status)

        val intakeDeficit = RoofTakeoffEngine.calculateVentilationBalance(
            atticFootprintSqFt = 1200.0,
            input = VentilationInput(
                codeRatio = VentilationCodeRatio.IRC_1_150,
                ridgeVentLengthFt = 40.0,
                ridgeVentNfaSqInPerFt = 18.0,
                soffitVentLengthFt = 20.0,
                soffitNfaSqInPerFt = 9.0,
            ),
        )
        assertEquals(VentilationStatus.INTAKE_DEFICIT, intakeDeficit.status)

        val bothDeficit = RoofTakeoffEngine.calculateVentilationBalance(
            atticFootprintSqFt = 2400.0,
            input = VentilationInput(
                codeRatio = VentilationCodeRatio.IRC_1_150,
                ridgeVentLengthFt = 10.0,
                ridgeVentNfaSqInPerFt = 18.0,
                soffitVentLengthFt = 10.0,
                soffitNfaSqInPerFt = 9.0,
            ),
        )
        assertEquals(VentilationStatus.BOTH_DEFICIT, bothDeficit.status)
    }

    @Test
    fun proposalComparisonAppliesSteepSlopeSurchargeAtSevenOverTwelve() {
        val standardTemplate = RoofTakeoffEngine.defaultGableTemplate()
        val standardTakeoff = RoofTakeoffEngine.calculateTakeoff(
            facets = standardTemplate.facets,
            shingleSpec = ShingleSpec(),
        )
        val standardQuote = RoofTakeoffEngine.calculateProposalComparison(
            takeoff = standardTakeoff,
            rates = RegionalRates(),
        )
        assertFalse(standardQuote.steepSlopeApplied)

        val steepTemplate = RoofTakeoffEngine.presetTemplates().first { it.id == "hip_estate" }
        val steepTakeoff = RoofTakeoffEngine.calculateTakeoff(
            facets = steepTemplate.facets,
            shingleSpec = ShingleSpec(),
        )
        val steepQuote = RoofTakeoffEngine.calculateProposalComparison(
            takeoff = steepTakeoff,
            rates = RegionalRates(),
        )
        assertTrue(steepQuote.steepSlopeApplied)
        assertTrue(steepQuote.best.clientTotalPrice > steepQuote.better.clientTotalPrice)
        assertTrue(steepQuote.better.clientTotalPrice > steepQuote.good.clientTotalPrice)
    }
}
