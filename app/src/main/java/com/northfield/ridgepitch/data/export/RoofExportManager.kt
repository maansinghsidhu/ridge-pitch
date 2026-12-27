package com.northfield.ridgepitch.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.ridgepitch.domain.EstimateBackupPayload
import com.northfield.ridgepitch.domain.ExportSanitizer
import com.northfield.ridgepitch.domain.ProposalComparison
import com.northfield.ridgepitch.domain.RegionalRates
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.domain.RoofTakeoffResult
import com.northfield.ridgepitch.domain.ShingleSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.roundToInt

class RoofExportManager(context: Context) {

    private val appContext = context.applicationContext

    suspend fun writeCsvToCache(
        jobTitle: String,
        shingleSpec: ShingleSpec,
        takeoff: RoofTakeoffResult,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "ridgepitch-takeoff.csv")
        val csv = ExportSanitizer.buildTakeoffCsv(jobTitle, shingleSpec, takeoff)
        file.writeText(csv, Charsets.UTF_8)
        file
    }

    suspend fun writeBackupJsonToCache(payload: EstimateBackupPayload): File = withContext(Dispatchers.IO) {
        val dir = File(appContext.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "ridgepitch-backup.json")
        file.writeText(ExportSanitizer.encodeBackupJson(payload), Charsets.UTF_8)
        file
    }

    suspend fun readBoundedBackupFromUri(uri: Uri): Result<EstimateBackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val maxAllowed = ExportSanitizer.MAX_JSON_IMPORT_BYTES
            val bytes = appContext.contentResolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArray(8192)
                val out = ByteArrayOutputStream()
                var total = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    total += read
                    if (total > maxAllowed) {
                        throw IllegalArgumentException(
                            "Backup exceeds ${maxAllowed / 1024} KB limit.",
                        )
                    }
                    out.write(buffer, 0, read)
                }
                out.toByteArray()
            } ?: error("Cannot open selected backup file.")
            ExportSanitizer.decodeBoundedBackupJson(bytes).getOrThrow()
        }
    }

    suspend fun generateProposalPdf(
        jobTitle: String,
        clientName: String,
        address: String,
        shingleSpec: ShingleSpec,
        takeoff: RoofTakeoffResult,
        rates: RegionalRates,
        comparison: ProposalComparison,
    ): File = withContext(Dispatchers.IO) {
        val outDir = File(appContext.filesDir, "proposals").apply { mkdirs() }
        val outFile = File(outDir, "RidgePitch-Proposal.pdf")
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        drawProposalHeader(canvas)

        val bodyBoldPaint = Paint().apply {
            color = 0xFF18191C.toInt()
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = 0xFF33363B.toInt()
            textSize = 11f
            isAntiAlias = true
        }
        val monoPaint = Paint().apply {
            color = 0xFF18191C.toInt()
            textSize = 11f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }

        var y = 132f
        canvas.drawText("Project: $jobTitle", 36f, y, bodyBoldPaint)
        y += 18f
        val clientText = clientName.ifBlank { "Homeowner" }
        val addrText = address.ifBlank { "On-Site Inspection" }
        canvas.drawText("Client: $clientText  |  Address: $addrText", 36f, y, bodyPaint)
        y += 26f

        y = drawTakeoffSection(canvas, y, shingleSpec, takeoff, bodyBoldPaint, bodyPaint, monoPaint)
        drawProposalTiers(canvas, y, rates, comparison, bodyBoldPaint, bodyPaint, monoPaint)

        document.finishPage(page)
        FileOutputStream(outFile).use { stream ->
            document.writeTo(stream)
        }
        document.close()
        outFile
    }

    private fun drawProposalHeader(canvas: android.graphics.Canvas) {
        val headerPaint = Paint().apply {
            color = 0xFF141518.toInt()
            style = Paint.Style.FILL
        }
        val accentPaint = Paint().apply {
            color = 0xFFC84B31.toInt()
            style = Paint.Style.FILL
        }
        val titlePaint = Paint().apply {
            color = 0xFFF6F4F0.toInt()
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val subHeaderPaint = Paint().apply {
            color = 0xFFB8BCC4.toInt()
            textSize = 11f
            isAntiAlias = true
        }
        canvas.drawRect(0f, 0f, 612f, 96f, headerPaint)
        canvas.drawRect(0f, 96f, 612f, 102f, accentPaint)
        canvas.drawText("RIDGEPITCH ROOFING PROPOSAL", 36f, 44f, titlePaint)
        canvas.drawText("Northfield Software LTD • High-Altitude Slate & Copper Estimate", 36f, 68f, subHeaderPaint)
    }

    private fun drawTakeoffSection(
        canvas: android.graphics.Canvas,
        startY: Float,
        shingleSpec: ShingleSpec,
        takeoff: RoofTakeoffResult,
        bodyBoldPaint: Paint,
        bodyPaint: Paint,
        monoPaint: Paint,
    ): Float {
        var y = startY
        canvas.drawText("ROOF GEOMETRY & MATERIAL TAKEOFF", 36f, y, bodyBoldPaint)
        y += 18f
        val pitchStr = RoofTakeoffEngine.formatRise(takeoff.primaryPitchRise)
        val degStr = RoofTakeoffEngine.formatOneDecimal(takeoff.primarySlopeDegrees)
        val multStr = RoofTakeoffEngine.formatThreeDecimals(takeoff.weightedPitchMultiplier)
        canvas.drawText("Primary Pitch: $pitchStr/12 ($degStr deg, x$multStr)", 36f, y, monoPaint)
        y += 16f
        val slopedAreaStr = "${takeoff.totalSlopedSqFt.roundToInt()} sq ft"
        val grossSqStr = RoofTakeoffEngine.formatTwoDecimals(takeoff.grossSquares)
        canvas.drawText(
            "Sloped Area: $slopedAreaStr | Gross (${takeoff.wastePercent}% waste): $grossSqStr sq",
            36f,
            y,
            monoPaint,
        )
        y += 16f
        canvas.drawText(
            "Shingles: ${takeoff.fieldBundles} field + ${takeoff.hipRidgeCapBundles} cap + " +
                "${takeoff.starterStripBundles} starter (${shingleSpec.manufacturerName})",
            36f,
            y,
            bodyPaint,
        )
        y += 16f
        canvas.drawText(
            "Underlayment: ${takeoff.iceAndWaterRolls} Ice/Water, " +
                "${takeoff.syntheticUnderlaymentRolls} Synthetic, " +
                "${takeoff.dripEdgeSticks10Ft} Drip Edge, " +
                "${takeoff.wValleyFlashingSticks10Ft} Valley",
            36f,
            y,
            bodyPaint,
        )
        y += 16f
        val exhaustNfa = takeoff.ventilation.providedExhaustNfaSqIn.roundToInt()
        val intakeNfa = takeoff.ventilation.providedIntakeNfaSqIn.roundToInt()
        canvas.drawText(
            "IRC ${takeoff.ventilation.codeRatio.name}: " +
                "Exhaust $exhaustNfa sq in / Intake $intakeNfa sq in (${takeoff.ventilation.status.name})",
            36f,
            y,
            bodyPaint,
        )
        return y + 30f
    }

    private fun drawProposalTiers(
        canvas: android.graphics.Canvas,
        startY: Float,
        rates: RegionalRates,
        comparison: ProposalComparison,
        bodyBoldPaint: Paint,
        bodyPaint: Paint,
        monoPaint: Paint,
    ) {
        var y = startY
        canvas.drawText("GOOD / BETTER / BEST SHINGLE TIER COMPARISON", 36f, y, bodyBoldPaint)
        y += 18f
        val tiers = listOf(
            "GOOD (3-Tab Value)" to comparison.good,
            "BETTER (Architectural Laminate)" to comparison.better,
            "BEST (Class-4 Impact Designer)" to comparison.best,
        )
        tiers.forEach { (label, est) ->
            canvas.drawText(label, 36f, y, bodyBoldPaint)
            y += 15f
            val tierSummary = String.format(
                Locale.US,
                "Mat: $%.0f | Lab: $%.0f | Tear (${rates.tearOffLayers}L): $%.0f | TOTAL: $%.0f",
                est.materialCost,
                est.laborCost,
                est.tearOffAndDisposalCost,
                est.clientTotalPrice,
            )
            canvas.drawText(tierSummary, 44f, y, monoPaint)
            y += 22f
        }
        y += 16f
        canvas.drawText(
            "Includes ${rates.tearOffLayers}-layer tear-off, dump ($${rates.disposalFlatFee.roundToInt()}), " +
                "ice/water barrier, and nail sweep.",
            36f,
            y,
            bodyPaint,
        )
    }

    fun buildShareFileIntent(file: File, mimeType: String, subject: String): Intent {
        val uri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            file,
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildShareTextIntent(text: String, subject: String): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
}
