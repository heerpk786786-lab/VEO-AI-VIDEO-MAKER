package com.example.video

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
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
import java.util.concurrent.TimeUnit

private const val TAG = "VeoVideoClient"
private const val VEO_FAST_ENDPOINT =
    "https://generativelanguage.googleapis.com/v1beta/models/veo-3.0-fast-generate-001:predictLongRunning"
private const val VEO_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/"
private const val MAX_RETRIES = 3

class VeoVideoClient {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Attempts real Google Veo 3 Fast API generation for a single 8-second clip with
     * 3 automatic background retries ("No Error System"). Returns null if API is unavailable
     * or unbilled so the coordinator seamlessly engages the keyframe-to-MP4 engine.
     */
    suspend fun generateClipWithRetries(
        clipIndex: Int,
        plan: SmartPromptPlan,
        quality: VideoQuality,
        referenceBitmap: Bitmap?,
        outputFile: File,
    ): File? {
        val apiKey = try {
            FirebaseApp.getInstance().options.apiKey.orEmpty()
        } catch (_: Exception) {
            ""
        }
        if (apiKey.isBlank()) {
            Log.w(TAG, "No Firebase project API key available for Veo REST; using seamless synthesizer.")
            return null
        }

        val consistentPrompt = buildString {
            append(plan.clipBeats.getOrElse(clipIndex) { plan.englishPrompt })
            append(". LOCKED CHARACTER (100% consistent face, hair, clothes): ")
            append(plan.characterDescription)
            append(". LOCKED LOCATION & LIGHTING (unchanged background, single continuous camera): ")
            append(plan.locationDescription)
            append(". Photorealistic, smooth cinematic 24fps motion, seed=${plan.seed}.")
        }

        val refBase64 = referenceBitmap?.let { encodeBitmapToBase64(it) }

        repeat(MAX_RETRIES) { attempt ->
            try {
                val operationName = startVeoOperation(
                    apiKey = apiKey,
                    prompt = consistentPrompt,
                    seed = plan.seed,
                    quality = quality,
                    refBase64 = refBase64,
                )
                if (operationName != null) {
                    val downloadUrl = pollUntilDone(apiKey, operationName)
                    if (downloadUrl != null && downloadClip(apiKey, downloadUrl, outputFile)) {
                        return outputFile
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Veo clip ${clipIndex + 1} silent retry ${attempt + 1}/$MAX_RETRIES: ${e.message}")
            }
            if (attempt < MAX_RETRIES - 1) {
                delay(1500L * (attempt + 1))
            }
        }
        return null
    }

    private fun startVeoOperation(
        apiKey: String,
        prompt: String,
        seed: Long,
        quality: VideoQuality,
        refBase64: String?,
    ): String? {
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
        val paramsObj = JSONObject().apply {
            put("sampleCount", 1)
            put("aspectRatio", "9:16")
            put("durationSeconds", 8)
            put("seed", seed)
            put("resolution", if (quality == VideoQuality.FAST) "720p" else "1080p")
        }
        val payload = JSONObject().apply {
            put("instances", JSONArray().put(instanceObj))
            put("parameters", paramsObj)
        }

        val request = Request.Builder()
            .url(VEO_FAST_ENDPOINT)
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                Log.d(TAG, "Veo REST status ${resp.code}: ${body.take(200)}")
                return null
            }
            return JSONObject(body).optString("name").ifBlank { null }
        }
    }

    private suspend fun pollUntilDone(apiKey: String, operationName: String): String? {
        val pollUrl = if (operationName.startsWith("http")) {
            operationName
        } else {
            VEO_BASE_URL + operationName.trimStart('/')
        }
        repeat(15) {
            delay(3_000L)
            val request = Request.Builder()
                .url(pollUrl)
                .addHeader("x-goog-api-key", apiKey)
                .get()
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string().orEmpty())
                if (json.optBoolean("done", false)) {
                    val responseObj = json.optJSONObject("response") ?: return null
                    val videos = responseObj.optJSONArray("generatedVideos")
                        ?: responseObj.optJSONObject("generateVideoResponse")?.optJSONArray("generatedSamples")
                        ?: return null
                    val first = videos.optJSONObject(0) ?: return null
                    return first.optJSONObject("video")?.optString("uri")?.ifBlank { null }
                }
            }
        }
        return null
    }

    private fun downloadClip(apiKey: String, url: String, destination: File): Boolean {
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", apiKey)
            .get()
            .build()
        httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return false
            val stream = resp.body?.byteStream() ?: return false
            destination.outputStream().use { out -> stream.copyTo(out) }
            return destination.exists() && destination.length() > 1024L
        }
    }

    private fun encodeBitmapToBase64(bitmap: Bitmap): String {
        val scaled = Bitmap.createScaledBitmap(bitmap, 720, 720 * bitmap.height / bitmap.width.coerceAtLeast(1), true)
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }
}
