package com.northfield.ridgepitch.domain

import kotlinx.serialization.json.Json

object ExportSanitizer {

    const val MAX_JSON_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_ESTIMATES = 200
    const val MAX_FACETS_PER_ESTIMATE = 64

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val trimmed = raw.trim()
        val firstChar: Char? = trimmed.firstOrNull()
        val neutralized = if (firstChar != null && firstChar in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$trimmed"
        } else {
            trimmed
        }
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun buildTakeoffCsv(
        jobTitle: String,
        shingleSpec: ShingleSpec,
        takeoff: RoofTakeoffResult,
    ): String = buildString {
        appendLine("Job,Item,Quantity,Unit,Notes")
        appendRow(
            jobTitle,
            "Field Shingles",
            takeoff.fieldBundles.toString(),
            "bundles",
            shingleSpec.manufacturerName,
        )
        appendRow(
            jobTitle,
            "Hip & Ridge Cap",
            takeoff.hipRidgeCapBundles.toString(),
            "bundles",
            "${takeoff.totalRidgeFt + takeoff.totalHipFt} lin ft",
        )
        appendRow(
            jobTitle,
            "Starter Strip",
            takeoff.starterStripBundles.toString(),
            "bundles",
            "${takeoff.totalEaveFt + takeoff.totalRakeFt} lin ft",
        )
        appendRow(jobTitle, "Ice & Water Shield", takeoff.iceAndWaterRolls.toString(), "rolls", "Eaves + Valleys")
        appendRow(
            jobTitle,
            "Synthetic Underlayment",
            takeoff.syntheticUnderlaymentRolls.toString(),
            "rolls",
            "Net overlap 900 sq ft/roll",
        )
        appendRow(jobTitle, "10-ft Drip Edge", takeoff.dripEdgeSticks10Ft.toString(), "sticks", "5% overlap")
        appendRow(
            jobTitle,
            "10-ft W-Valley Flashing",
            takeoff.wValleyFlashingSticks10Ft.toString(),
            "sticks",
            "${takeoff.totalValleyFt} lin ft valley",
        )
        appendRow(jobTitle, "Coil Roofing Nails", takeoff.coilNailBoxes.toString(), "boxes", "7200 nails/box")
        appendRow(
            jobTitle,
            "Gross Squares",
            RoofTakeoffEngine.formatTwoDecimals(takeoff.grossSquares),
            "squares",
            "${takeoff.wastePercent}% waste",
        )
    }

    private fun StringBuilder.appendRow(
        job: String,
        item: String,
        qty: String,
        unit: String,
        notes: String,
    ) {
        append(sanitizeCsvCell(job))
        append(',')
        append(sanitizeCsvCell(item))
        append(',')
        append(sanitizeCsvCell(qty))
        append(',')
        append(sanitizeCsvCell(unit))
        append(',')
        appendLine(sanitizeCsvCell(notes))
    }

    fun encodeBackupJson(payload: EstimateBackupPayload): String {
        return jsonCodec.encodeToString(EstimateBackupPayload.serializer(), payload)
    }

    fun decodeBoundedBackupJson(rawBytes: ByteArray): Result<EstimateBackupPayload> {
        if (rawBytes.size > MAX_JSON_IMPORT_BYTES) {
            return Result.failure(
                IllegalArgumentException("Backup exceeds 512 KB limit (${rawBytes.size} bytes)."),
            )
        }
        return runCatching {
            val payload = jsonCodec.decodeFromString(
                EstimateBackupPayload.serializer(),
                rawBytes.toString(Charsets.UTF_8),
            )
            require(payload.estimates.size <= MAX_IMPORT_ESTIMATES) {
                "Backup contains too many estimates (max $MAX_IMPORT_ESTIMATES)."
            }
            payload.estimates.forEach { est ->
                require(est.facets.size <= MAX_FACETS_PER_ESTIMATE) {
                    "Estimate '${est.title}' exceeds $MAX_FACETS_PER_ESTIMATE facets."
                }
            }
            payload
        }
    }
}
