package com.example.video

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.ai.SmartPromptPlan
import com.example.model.VideoQuality
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "VeoVideoClient"
private const val PLACEHOLDER_VEO_KEY = "VEO_API_KEY_DEFAULT_VALUE"
private const val MAX_RETRIES = 3

private const val GEMINI_VEO_3_FAST_ENDPOINT =
    "https://generativelanguage.googleapis.com/v1beta/models/veo-3.0-fast-generate-001:predictLongRunning"
private const val GEMINI_VEO_31_FAST_ENDPOINT =
    "https://generativelanguage.googleapis.com/v1beta/models/veo-3.1-fast-generate-preview:predictLongRunning"
private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/"

private const val VERTEX_VEO_3_FAST_ENDPOINT =
    "https://aiplatform.googleapis.com/v1/publishers/google/models/veo-3.0-fast-generate-001:predictLongRunning"
private const val VERTEX_BASE_URL = "https://aiplatform.googleapis.com/v1/"

sealed interface VeoClipResult {
    data class Success(val file: File) : VeoClipResult
    data class Failure(val reason: String) : VeoClipResult
}

private data class VeoStartOutcome(
    val operationName: String? = null,
    val isVertexEndpoint: Boolean = false,
    val errorSummary: String? = null,
)

class VeoVideoClient {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    private fun resolveVeoApiKey(): String {
        val buildConfigKey = try {
            BuildConfig.VEO_API_KEY
        } catch (_: Throwable) {
            ""
        }.trim()
        if (buildConfigKey.isNotBlank() && buildConfigKey != PLACEHOLDER_VEO_KEY) {
            return buildConfigKey
        }
        return try {
            FirebaseApp.getInstance().options.apiKey.orEmpty().trim()
        } catch (_: Throwable) {
            ""
        }
    }

    /**
     * Generates a real 8-second Veo 3 Fast MP4 clip WITH native synchronized voice/audio
     * and 3 automatic background retries. Never falls back to synthetic/fake video.
     */
    suspend fun generateClipWithRetries(
        clipIndex: Int,
        plan: SmartPromptPlan,
        quality: VideoQuality,
        referenceBitmap: Bitmap?,
        outputFile: File,
    ): VeoClipResult {
        val apiKey = resolveVeoApiKey()
        if (apiKey.isBlank() || apiKey == PLACEHOLDER_VEO_KEY) {
            return VeoClipResult.Failure(
                "VEO_API_KEY is not configured. Add VEO_API_KEY in AI Studio Secrets panel."
            )
        }

        val consistentPrompt = buildString {
            append(plan.clipBeats.getOrElse(clipIndex) { plan.englishPrompt })
            append(". Include clear natural spoken voice, realistic dialogue/narration matching the prompt language, and synchronized ambient sound effects.")
            append(" LOCKED CHARACTER (100% consistent face, hair, clothes): ")
            append(plan.characterDescription)
            append(". LOCKED LOCATION & LIGHTING (unchanged background, single continuous camera): ")
            append(plan.locationDescription)
            append(". Photorealistic cinema quality, smooth 24fps motion, seed=${plan.seed}.")
        }

        val refBase64 = referenceBitmap?.let { encodeBitmapToBase64(it) }
        var lastError = "Veo API request failed"

        repeat(MAX_RETRIES) { attempt ->
            try {
                val startOutcome = startVeoOperation(
                    apiKey = apiKey,
                    prompt = consistentPrompt,
                    seed = plan.seed,
                    quality = quality,
                    refBase64 = refBase64,
                )
                val opName = startOutcome.operationName
                if (opName != null) {
                    val saved = pollAndSaveClip(
                        apiKey = apiKey,
                        operationName = opName,
                        isVertex = startOutcome.isVertexEndpoint,
                        destination = outputFile,
                    )
                    if (saved) {
                        return VeoClipResult.Success(outputFile)
                    } else {
                        lastError = "Veo clip ${clipIndex + 1} did not return downloadable video."
                    }
                } else if (!startOutcome.errorSummary.isNullOrBlank()) {
                    lastError = startOutcome.errorSummary
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                lastError = e.localizedMessage ?: "Network error contacting Veo API"
                Log.w(TAG, "Veo clip ${clipIndex + 1} retry ${attempt + 1}/$MAX_RETRIES: $lastError")
            }
            if (attempt < MAX_RETRIES - 1) {
                delay(1500L * (attempt + 1))
            }
        }
        return VeoClipResult.Failure(lastError)
    }

    private fun startVeoOperation(
        apiKey: String,
        prompt: String,
        seed: Long,
        quality: VideoQuality,
        refBase64: String?,
    ): VeoStartOutcome {
        val candidates = listOf(
            // Vertex Express endpoint for AQ.* keys + native generateAudio=true
            Triple(VERTEX_VEO_3_FAST_ENDPOINT, true, true),
            // Gemini Developer API Veo 3 Fast + Veo 3.1 Fast
            Triple(GEMINI_VEO_3_FAST_ENDPOINT, false, false),
            Triple(GEMINI_VEO_31_FAST_ENDPOINT, false, false),
        )

        // If key looks like AIza..., prioritize Gemini Developer API first; if AQ..., prioritize Vertex first
        val ordered = if (apiKey.startsWith("AQ.")) {
            candidates
        } else {
            listOf(candidates[1], candidates[2], candidates[0])
        }

        var lastErr = "Veo API returned an error"
        for ((endpoint, isVertex, useQueryKey) in ordered) {
            val res = tryEndpointVariants(
                endpoint = endpoint,
                apiKey = apiKey,
                isVertex = isVertex,
                useQueryKey = useQueryKey,
                prompt = prompt,
                seed = seed,
                quality = quality,
                refBase64 = refBase64,
            )
            if (res.operationName != null) return res
            if (!res.errorSummary.isNullOrBlank()) lastErr = res.errorSummary
        }
        return VeoStartOutcome(errorSummary = lastErr)
    }

    private fun tryEndpointVariants(
        endpoint: String,
        apiKey: String,
        isVertex: Boolean,
        useQueryKey: Boolean,
        prompt: String,
        seed: Long,
        quality: VideoQuality,
        refBase64: String?,
    ): VeoStartOutcome {
        // Variant 1: Full parameters (duration, aspectRatio, seed, resolution, generateAudio on Vertex)
        // Variant 2: Minimal parameters (in case an API version rejects seed/resolution)
        val paramVariants = listOf(
            JSONObject().apply {
                put("sampleCount", 1)
                put("aspectRatio", "9:16")
                put("durationSeconds", 8)
                put("personGeneration", "allow_adult")
                put("seed", seed)
                put("resolution", if (quality == VideoQuality.FAST) "720p" else "1080p")
                if (isVertex) put("generateAudio", true)
            },
            JSONObject().apply {
                put("sampleCount", 1)
                put("aspectRatio", "9:16")
                put("durationSeconds", 8)
                if (isVertex) put("generateAudio", true)
            },
        )

        var lastErr: String? = null
        for (paramsObj in paramVariants) {
            val instanceObj = JSONObject().apply {
                put("prompt", prompt)
                if (!refBase64.isNullOrEmpty()) {
                    put(
                        "image",
                        JSONObject().apply {
                            put("bytesBase64Encoded", refBase64)
                            put("mimeType", "image/jpeg")
                        }
                    )
                }
            }
            val payload = JSONObject().apply {
                put("instances", JSONArray().put(instanceObj))
                put("parameters", paramsObj)
            }

            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val finalUrl = if (useQueryKey || apiKey.startsWith("AQ.")) {
                "$endpoint?key=$encodedKey"
            } else {
                endpoint
            }

            val requestBuilder = Request.Builder()
                .url(finalUrl)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))

            if (!useQueryKey) {
                requestBuilder.addHeader("x-goog-api-key", apiKey)
            }

            httpClient.newCall(requestBuilder.build()).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful) {
                    val opName = JSONObject(body).optString("name").ifBlank { null }
                    if (opName != null) {
                        return VeoStartOutcome(
                            operationName = opName,
                            isVertexEndpoint = isVertex,
                        )
                    }
                } else {
                    val msg = extractErrorMessage(body).ifBlank { "HTTP ${resp.code}" }
                    lastErr = "Veo API (${resp.code}): $msg"
                    Log.w(TAG, "$endpoint -> $lastErr")
                    // Only retry stripped variant on HTTP 400 (unsupported field); otherwise switch endpoint
                    if (resp.code != 400) {
                        return VeoStartOutcome(errorSummary = lastErr)
                    }
                }
            }
        }
        return VeoStartOutcome(errorSummary = lastErr)
    }

    private suspend fun pollAndSaveClip(
        apiKey: String,
        operationName: String,
        isVertex: Boolean,
        destination: File,
    ): Boolean {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val baseUrl = if (isVertex) VERTEX_BASE_URL else GEMINI_BASE_URL
        val pollUrl = if (operationName.startsWith("http")) {
            if (apiKey.startsWith("AQ.") && !operationName.contains("key=")) {
                val sep = if ("?" in operationName) "&" else "?"
                "$operationName${sep}key=$encodedKey"
            } else {
                operationName
            }
        } else {
            val path = baseUrl + operationName.trimStart('/')
            if (apiKey.startsWith("AQ.")) "$path?key=$encodedKey" else path
        }

        // Poll up to 45 * 3s = 135 seconds for real Veo 3 Fast video + voice rendering
        repeat(45) {
            delay(3_000L)
            val reqBuilder = Request.Builder().url(pollUrl).get()
            if (!apiKey.startsWith("AQ.")) {
                reqBuilder.addHeader("x-goog-api-key", apiKey)
            }
            httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val code = resp.code
                    if (code in 400..499) return false
                    return@use
                }
                val json = JSONObject(resp.body?.string().orEmpty())
                if (json.optBoolean("done", false)) {
                    if (json.has("error")) {
                        Log.w(TAG, "Veo operation error: ${json.optJSONObject("error")?.toString()}")
                        return false
                    }
                    val responseObj = json.optJSONObject("response") ?: return false

                    // Case 1: Inline base64 video (Vertex AI response.videos[0].bytesBase64Encoded)
                    val vertexVideos = responseObj.optJSONArray("videos")
                    if (vertexVideos != null && vertexVideos.length() > 0) {
                        val b64 = vertexVideos.optJSONObject(0)?.optString("bytesBase64Encoded").orEmpty()
                        if (b64.isNotBlank()) {
                            destination.parentFile?.mkdirs()
                            destination.writeBytes(Base64.decode(b64, Base64.DEFAULT))
                            return destination.exists() && destination.length() > 2048L
                        }
                        val gcsOrHttpUri = vertexVideos.optJSONObject(0)?.optString("gcsUri").orEmpty()
                            .ifBlank { vertexVideos.optJSONObject(0)?.optString("uri").orEmpty() }
                        if (gcsOrHttpUri.startsWith("http")) {
                            return downloadClip(apiKey, gcsOrHttpUri, destination)
                        }
                    }

                    // Case 2: Gemini Developer API URI response
                    val videos = responseObj.optJSONArray("generatedVideos")
                        ?: responseObj.optJSONObject("generateVideoResponse")?.optJSONArray("generatedSamples")
                        ?: return false
                    val first = videos.optJSONObject(0) ?: return false
                    val videoObj = first.optJSONObject("video")
                    val downloadUrl = videoObj?.optString("uri")?.ifBlank { null }
                        ?: first.optString("uri").ifBlank { null }
                        ?: return false
                    return downloadClip(apiKey, downloadUrl, destination)
                }
            }
        }
        return false
    }

    private fun downloadClip(apiKey: String, url: String, destination: File): Boolean {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val targetUrl = if (apiKey.startsWith("AQ.") && !url.contains("key=")) {
            val sep = if ("?" in url) "&" else "?"
            "$url${sep}key=$encodedKey"
        } else {
            url
        }
        val requestBuilder = Request.Builder().url(targetUrl).get()
        if (!apiKey.startsWith("AQ.")) {
            requestBuilder.addHeader("x-goog-api-key", apiKey)
        }
        httpClient.newCall(requestBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful) return false
            val stream = resp.body?.byteStream() ?: return false
            destination.parentFile?.mkdirs()
            destination.outputStream().use { out -> stream.copyTo(out) }
            return destination.exists() && destination.length() > 2048L
        }
    }

    private fun extractErrorMessage(body: String): String {
        return try {
            JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
        } catch (_: Throwable) {
            body.take(160)
        }
    }

    private fun encodeBitmapToBase64(bitmap: Bitmap): String {
        val targetW = 720
        val targetH = (720 * bitmap.height / bitmap.width.coerceAtLeast(1)).coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }
}
