package com.northfield.ridgepitch

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.ridgepitch.data.ai.RoofSpecAiParser
import com.northfield.ridgepitch.domain.EstimateBackupPayload
import com.northfield.ridgepitch.domain.ExportSanitizer
import com.northfield.ridgepitch.domain.RoofFacet
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.domain.SavedEstimateSnapshot
import com.northfield.ridgepitch.domain.ShingleSpec
import com.northfield.ridgepitch.domain.VentilationInput
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ExportSanitizerAndBackupTest {

    @Test
    fun csvSanitizerNeutralizesFormulaPrefixes() {
        assertEquals("\"'=CMD('calc')\"", ExportSanitizer.sanitizeCsvCell("=CMD('calc')"))
        assertEquals("\"'+123\"", ExportSanitizer.sanitizeCsvCell("+123"))
        assertEquals("\"'-45\"", ExportSanitizer.sanitizeCsvCell("-45"))
        assertEquals("\"'@SUM(A1:A2)\"", ExportSanitizer.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"Safe Job\"", ExportSanitizer.sanitizeCsvCell("Safe Job"))
    }

    @Test
    fun csvTakeoffEscapesMaliciousJobTitle() {
        val takeoff = RoofTakeoffEngine.calculateTakeoff(
            facets = RoofTakeoffEngine.defaultGableTemplate().facets,
            shingleSpec = ShingleSpec(),
        )
        val csv = ExportSanitizer.buildTakeoffCsv(
            jobTitle = "=1+1",
            shingleSpec = ShingleSpec(),
            takeoff = takeoff,
        )
        assertTrue(csv.contains("\"'=1+1\""))
    }

    @Test
    fun backupJsonRoundTripsAndRejectsOversizedPayloads() {
        val snapshot = SavedEstimateSnapshot(
            id = "est-1",
            title = "Test Roof",
            clientName = "Owner",
            address = "100 Main St",
            createdAtEpochMs = 1000L,
            updatedAtEpochMs = 2000L,
            wasteOverridePct = null,
            doubleIceEaves = false,
            shingleSpec = ShingleSpec(),
            ventilationInput = VentilationInput(),
            facets = listOf(
                RoofFacet(
                    id = "f1",
                    name = "Main",
                    horizontalLengthFt = 30.0,
                    horizontalWidthFt = 24.0,
                    risePer12 = 6.0,
                ),
            ),
        )
        val json = ExportSanitizer.encodeBackupJson(
            EstimateBackupPayload(exportedAtEpochMs = 2000L, estimates = listOf(snapshot)),
        )
        val decoded = ExportSanitizer.decodeBoundedBackupJson(json.toByteArray(Charsets.UTF_8))
        assertTrue(decoded.isSuccess)
        assertEquals("Test Roof", decoded.getOrThrow().estimates.first().title)

        val oversized = ByteArray(ExportSanitizer.MAX_JSON_IMPORT_BYTES + 10)
        assertTrue(ExportSanitizer.decodeBoundedBackupJson(oversized).isFailure)
    }

    @Test
    fun aiParserPreviewSampleWorksOffline() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val parser = RoofSpecAiParser(app)
        val suggestion = parser.analyzePreviewSample("Wrapper Photo")
        assertFalse(suggestion.isLiveAi)
        assertTrue(suggestion.suggestedPitchRise in 2.0..18.0)
        assertTrue(suggestion.sqFtPerBundle > 20.0)
    }
}
