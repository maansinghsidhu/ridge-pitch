package com.northfield.ridgepitch.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.ridgepitch.domain.AiRoofSpecSuggestion
import com.northfield.ridgepitch.domain.FacetType
import com.northfield.ridgepitch.domain.ShingleType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.math.min

class RoofSpecAiParser(context: Context) {

    private val appContext = context.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzePhoto(uri: Uri): Result<AiRoofSpecSuggestion> = withContext(Dispatchers.IO) {
        val bitmap = decodeScaledBitmap(uri)
            ?: return@withContext Result.failure(IllegalArgumentException("Unable to decode selected image."))
        analyzeBitmap(bitmap, sourceLabel = uri.lastPathSegment ?: "Photo Picker Image")
    }

    suspend fun analyzePreviewSample(sampleTag: String): AiRoofSpecSuggestion = withContext(Dispatchers.IO) {
        deterministicFallback(
            sourceLabel = sampleTag,
            aspectRatio = 1.45,
            note = "Offline / Preview AI Spec Parser profile applied.",
        )
    }

    suspend fun analyzeBitmap(
        bitmap: Bitmap,
        sourceLabel: String = "Selected Roof Photo",
    ): Result<AiRoofSpecSuggestion> = withContext(Dispatchers.IO) {
        val hasFirebase = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }
            .getOrDefault(false)
        if (!hasFirebase) {
            return@withContext Result.success(
                deterministicFallback(
                    sourceLabel = sourceLabel,
                    aspectRatio = bitmap.width.toDouble() / bitmap.height.coerceAtLeast(1),
                    note = "Firebase unprovisioned in offline/CI preview; " +
                        "deterministic roof & wrapper heuristic applied.",
                ),
            )
        }

        val liveAttempt = runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")
            val prompt = """
                Analyze this aerial roof photo or shingle manufacturer wrapper label.
                Return ONLY valid JSON matching this schema:
                {
                  "detectedSource": "Aerial Roof Photo or Shingle Wrapper",
                  "complexityLabel": "Standard Gable / Hip / Intersecting Valley / Architectural Wrapper",
                  "recommendedFacetType": "GABLE|HIP|GAMBREL|VALLEY|SHED",
                  "suggestedPitchRise": 7.0,
                  "suggestedWastePct": 14,
                  "shingleManufacturer": "CertainTeed Landmark",
                  "shingleType": "ARCHITECTURAL_LAMINATE|THREE_TAB|HEAVYWEIGHT_DESIGNER",
                  "exposureInches": 5.625,
                  "sqFtPerBundle": 33.33,
                  "notes": "Brief field summary"
                }
            """.trimIndent()
            val response = model.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                },
            )
            val rawText = response.text.orEmpty()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val parsed = json.decodeFromString(AiRoofSpecSuggestion.serializer(), rawText)
            parsed.copy(
                suggestedPitchRise = parsed.suggestedPitchRise.coerceIn(2.0, 18.0),
                suggestedWastePct = parsed.suggestedWastePct.coerceIn(8, 25),
                isLiveAi = true,
            )
        }

        if (liveAttempt.isSuccess) {
            liveAttempt
        } else {
            Result.success(
                deterministicFallback(
                    sourceLabel = sourceLabel,
                    aspectRatio = bitmap.width.toDouble() / bitmap.height.coerceAtLeast(1),
                    note = "Offline or network fallback active; local geometry/wrapper spec applied.",
                ),
            )
        }
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
        val maxDim = maxOf(options.outWidth, options.outHeight)
        val sampleSize = if (maxDim > 1024) maxOf(1, maxDim / 1024) else 1
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return appContext.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }

    private fun deterministicFallback(
        sourceLabel: String,
        aspectRatio: Double,
        note: String,
    ): AiRoofSpecSuggestion {
        val isValleyComplex = aspectRatio > 1.3
        val pitch = if (isValleyComplex) 8.0 else 6.0
        val waste = if (isValleyComplex) 15 else 10
        val facetType = if (isValleyComplex) FacetType.VALLEY else FacetType.GABLE
        val coverage = min(33.33, 33.33)
        return AiRoofSpecSuggestion(
            detectedSource = sourceLabel,
            complexityLabel = if (isValleyComplex) "Intersecting Hip/Valley" else "Standard Architectural Gable",
            recommendedFacetType = facetType,
            suggestedPitchRise = pitch,
            suggestedWastePct = waste,
            shingleManufacturer = "Landmark Pro Architectural",
            shingleType = ShingleType.ARCHITECTURAL_LAMINATE,
            exposureInches = 5.625,
            sqFtPerBundle = coverage,
            notes = note,
            isLiveAi = false,
        )
    }
}
