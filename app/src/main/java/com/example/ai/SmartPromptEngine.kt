package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.abs

private const val TAG = "SmartPromptEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

data class SmartPromptPlan(
    val title: String,
    val originalPrompt: String,
    val englishPrompt: String,
    val characterDescription: String,
    val locationDescription: String,
    val seed: Long,
    val clipBeats: List<String>,
)

class SmartPromptEngine {

    private val planSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short 2-5 word title for the video"),
            "englishPrompt" to Schema.string(
                description = "Faithful cinematic English translation/adaptation of the user prompt without changing the user's requested story or subject"
            ),
            "characterDescription" to Schema.string(
                description = "Locked detailed appearance of the main person/subject (face, age, skin tone, hair, outfit, accessories) that stays 100% identical across every clip"
            ),
            "locationDescription" to Schema.string(
                description = "Locked detailed environment, lighting, camera style, and background that stays 100% identical across every clip"
            ),
            "clipBeats" to Schema.array(
                items = Schema.string(),
                description = "Continuous sequential 8-second camera action beats keeping the exact same character, outfit, and location"
            ),
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = planSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || Regex("\\b(?:400|401|403)\\b").containsMatchIn(msg)) return false
            return Regex("\\b(?:429|503|504)\\b").containsMatchIn(msg) ||
                listOf("unavailable", "overloaded", "high demand", "quota", "rate limit", "too many requests")
                    .any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun buildConsistentPlan(
        userPrompt: String,
        clipCount: Int,
        referenceBitmap: Bitmap?,
        presetCharacterLock: String? = null,
        presetLocationLock: String? = null,
    ): SmartPromptPlan {
        val deterministicSeed = abs((userPrompt.trim() + System.currentTimeMillis() / 60000L).hashCode().toLong()) % 899999L + 100000L
        val cleanPrompt = userPrompt.trim().ifBlank { "Royal golden cinema portrait in slow motion" }

        val instruction = buildString {
            appendLine("You are the SYED VEO KING Smart Prompt & Character Consistency Director for Google Veo 3.")
            appendLine("CRITICAL RULES:")
            appendLine("1. If the user prompt is in Urdu, Roman Urdu, Hindi, or English, convert it to the best faithful cinematic English prompt for Veo 3. Keep the exact same meaning and action requested by the user with NO extra unwanted story changes.")
            appendLine("2. If a reference image is provided, examine the person/subject in the image carefully and write characterDescription so their exact face, facial features, skin tone, hair, expression, and identity remain 100% identical.")
            appendLine("3. Character face, clothes, and hairstyle MUST stay identical in all $clipCount clips. Location and background MUST stay identical in all $clipCount clips.")
            appendLine("4. Generate exactly $clipCount continuous 8-second clipBeats that flow like one single-camera unbroken take.")
            if (!presetCharacterLock.isNullOrBlank()) {
                appendLine("Preset Character Lock: $presetCharacterLock")
            }
            if (!presetLocationLock.isNullOrBlank()) {
                appendLine("Preset Location Lock: $presetLocationLock")
            }
            appendLine("User Prompt: \"$cleanPrompt\"")
        }

        return try {
            val jsonStr = runWithFallback { model ->
                val sb = StringBuilder()
                val inputContent = if (referenceBitmap != null) {
                    content {
                        image(referenceBitmap)
                        text(instruction)
                    }
                } else {
                    content {
                        text(instruction)
                    }
                }
                model.generateContentStream(inputContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) sb.append(delta)
                }
                sb.toString()
            }

            if (jsonStr.isBlank()) {
                return buildFallbackPlan(cleanPrompt, clipCount, deterministicSeed, presetCharacterLock, presetLocationLock)
            }

            val obj = JSONObject(jsonStr)
            val title = obj.optString("title").ifBlank { cleanPrompt.take(36) }
            val englishPrompt = obj.optString("englishPrompt").ifBlank { cleanPrompt }
            val charDesc = obj.optString("characterDescription")
                .ifBlank { presetCharacterLock ?: "Consistent lead subject matching the user prompt and reference photo identically." }
            val locDesc = obj.optString("locationDescription")
                .ifBlank { presetLocationLock ?: "Consistent single-camera environment with stable lighting and background." }
            val beatsArr = obj.optJSONArray("clipBeats")
            val parsedBeats = mutableListOf<String>()
            if (beatsArr != null) {
                for (i in 0 until beatsArr.length()) {
                    val b = beatsArr.optString(i).trim()
                    if (b.isNotEmpty()) parsedBeats.add(b)
                }
            }
            while (parsedBeats.size < clipCount) {
                parsedBeats.add("Continuous single-take continuation #${parsedBeats.size + 1}: $englishPrompt")
            }
            SmartPromptPlan(
                title = title,
                originalPrompt = cleanPrompt,
                englishPrompt = englishPrompt,
                characterDescription = charDesc,
                locationDescription = locDesc,
                seed = deterministicSeed,
                clipBeats = parsedBeats.take(clipCount),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "SmartPromptEngine using deterministic fallback after AI exception: ${e.message}")
            buildFallbackPlan(cleanPrompt, clipCount, deterministicSeed, presetCharacterLock, presetLocationLock)
        }
    }

    private fun buildFallbackPlan(
        prompt: String,
        clipCount: Int,
        seed: Long,
        presetChar: String?,
        presetLoc: String?,
    ): SmartPromptPlan {
        val translated = translateCommonUrduKeywords(prompt)
        val charLock = presetChar ?: "Same identical person/character as described and shown in reference photo, unchanged face, hairstyle, and clothing across all shots."
        val locLock = presetLoc ?: "Same continuous single-camera setting, fixed lighting, and consistent background across all clips."
        val beats = (1..clipCount).map { idx ->
            "Continuous shot part $idx of $clipCount: $translated"
        }
        return SmartPromptPlan(
            title = prompt.take(32).ifBlank { "Royal AI Video" },
            originalPrompt = prompt,
            englishPrompt = translated,
            characterDescription = charLock,
            locationDescription = locLock,
            seed = seed,
            clipBeats = beats,
        )
    }

    private fun translateCommonUrduKeywords(input: String): String {
        val lower = input.lowercase()
        return when {
            "dulha" in lower -> "Transform the exact person from the reference image into a royal Pakistani groom (Dulha) wearing an embroidered gold and black sherwani and traditional turban, cinematic 4K motion: $input"
            "bandar" in lower -> "Funny cinematic monkey vlogging directly to camera in lively streets: $input"
            "bacha" in lower || "baby" in lower -> "Adorable joyful child speaking and reacting expressively on camera in warm cinematic lighting: $input"
            else -> input
        }
    }
}
