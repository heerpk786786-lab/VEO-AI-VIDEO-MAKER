package com.example.video

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.ForegroundInfo
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.ai.SmartPromptEngine
import com.example.ai.SmartPromptPlan
import com.example.core.configureAppCheck
import com.example.data.UserRepository
import com.example.model.ClipProgressItem
import com.example.model.ClipStage
import com.example.model.GeneratedVideoRecord
import com.example.model.GenerationUiState
import com.example.model.SubscriptionPlan
import com.example.model.VideoQuality
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.ceil

private const val TAG = "VideoGenCoordinator"
private const val CHANNEL_ID = "syed_veo_king_generation"
private const val PROGRESS_NOTIFICATION_ID = 7001
private const val DONE_NOTIFICATION_ID = 7002
private const val WORK_NAME = "syed_veo_king_video_gen"

object VideoGenerationCoordinator {

    private val _state = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val state: StateFlow<GenerationUiState> = _state.asStateFlow()

    @Volatile
    private var pendingReferenceBitmap: Bitmap? = null

    fun setPendingReferenceBitmap(bitmap: Bitmap?) {
        pendingReferenceBitmap = bitmap
    }

    fun getPendingReferenceBitmap(): Bitmap? = pendingReferenceBitmap

    fun resetToIdle() {
        _state.value = GenerationUiState.Idle
    }

    fun enqueueGeneration(
        context: Context,
        userId: String,
        prompt: String,
        durationSeconds: Int,
        quality: VideoQuality,
        plan: SubscriptionPlan,
        templateName: String = "",
        presetCharacterLock: String? = null,
        presetLocationLock: String? = null,
        referenceFilePath: String? = null,
    ) {
        val inputData = Data.Builder()
            .putString(VideoGenerationWorker.KEY_USER_ID, userId)
            .putString(VideoGenerationWorker.KEY_PROMPT, prompt)
            .putInt(VideoGenerationWorker.KEY_DURATION_SEC, durationSeconds.coerceIn(20, 90))
            .putString(VideoGenerationWorker.KEY_QUALITY, quality.id)
            .putString(VideoGenerationWorker.KEY_PLAN, plan.id)
            .putString(VideoGenerationWorker.KEY_TEMPLATE_NAME, templateName)
            .putString(VideoGenerationWorker.KEY_CHAR_LOCK, presetCharacterLock.orEmpty())
            .putString(VideoGenerationWorker.KEY_LOC_LOCK, presetLocationLock.orEmpty())
            .putString(VideoGenerationWorker.KEY_REF_PATH, referenceFilePath.orEmpty())
            .build()

        val request = OneTimeWorkRequestBuilder<VideoGenerationWorker>()
            .setInputData(inputData)
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .build()

        try {
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request,
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to enqueue WorkManager job: ${t.message}")
            _state.value = GenerationUiState.Error(
                "Could not start background video task on this device (${t.localizedMessage ?: "WorkManager error"})."
            )
        }
    }

    internal fun updateState(newState: GenerationUiState) {
        _state.value = newState
    }

    fun showCompletedVideo(record: GeneratedVideoRecord) {
        _state.value = GenerationUiState.Completed(record)
    }

    fun showError(message: String) {
        _state.value = GenerationUiState.Error(message)
    }
}

class VideoGenerationWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun getForegroundInfo(): ForegroundInfo {
        ensureNotificationChannel()
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("SYED VEO KING")
            .setContentText("Video Ban Rahi Hai... Veo 3 Fast Engine Active")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(PROGRESS_NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(PROGRESS_NOTIFICATION_ID, notification)
        }
    }

    override suspend fun doWork(): Result {
        ensureNotificationChannel()
        try {
            configureAppCheck(applicationContext)
        } catch (_: Throwable) {
        }
        try {
            setForeground(getForegroundInfo())
        } catch (t: Throwable) {
            Log.w(TAG, "Foreground service promotion skipped: ${t.message}")
        }

        val userId = inputData.getString(KEY_USER_ID).orEmpty()
        val rawPrompt = inputData.getString(KEY_PROMPT).orEmpty().ifBlank { "Royal AI cinema portrait" }
        val durationSec = inputData.getInt(KEY_DURATION_SEC, 30).coerceIn(20, 90)
        val quality = VideoQuality.fromRaw(inputData.getString(KEY_QUALITY))
        val userPlan = SubscriptionPlan.fromRaw(inputData.getString(KEY_PLAN))
        val templateName = inputData.getString(KEY_TEMPLATE_NAME).orEmpty()
        val charLock = inputData.getString(KEY_CHAR_LOCK)?.ifBlank { null }
        val locLock = inputData.getString(KEY_LOC_LOCK)?.ifBlank { null }
        val refPath = inputData.getString(KEY_REF_PATH).orEmpty()

        val referenceBitmap: Bitmap? = VideoGenerationCoordinator.getPendingReferenceBitmap()
            ?: refPath.takeIf { it.isNotBlank() }?.let { path ->
                try { BitmapFactory.decodeFile(path) } catch (_: Throwable) { null }
            }

        val clipCount = ceil(durationSec / 8.0).toInt().coerceIn(3, 12)
        val estimatedTotalGenSec = when (userPlan) {
            SubscriptionPlan.KING -> (38 + durationSec / 3).coerceIn(40, 75)
            SubscriptionPlan.PRO -> (44 + durationSec / 2).coerceIn(45, 110)
            SubscriptionPlan.FREE -> (48 + durationSec).coerceIn(45, 150)
        }

        val clipStates = MutableList(clipCount) { idx ->
            ClipProgressItem(clipIndex = idx, totalClips = clipCount, stage = ClipStage.QUEUED)
        }

        val initialPlan = SmartPromptPlan(
            title = rawPrompt.take(34),
            originalPrompt = rawPrompt,
            englishPrompt = rawPrompt,
            characterDescription = charLock ?: "Locking character face & style...",
            locationDescription = locLock ?: "Locking single-camera environment...",
            seed = 786123L,
            clipBeats = List(clipCount) { rawPrompt },
        )

        fun publishProgress(
            plan: SmartPromptPlan,
            elapsedSec: Int,
            overrideFraction: Float? = null,
        ) {
            val doneCount = clipStates.count { it.stage == ClipStage.DONE }
            val clipFrac = doneCount.toFloat() / clipCount.toFloat()
            val timeFrac = elapsedSec.toFloat() / estimatedTotalGenSec.toFloat()
            val frac = overrideFraction ?: ((clipFrac * 0.55f + timeFrac * 0.45f).coerceIn(0.03f, 0.99f))
            val remSec = (estimatedTotalGenSec - elapsedSec).coerceAtLeast(1)
            VideoGenerationCoordinator.updateState(
                GenerationUiState.Generating(
                    originalPrompt = plan.originalPrompt,
                    englishPrompt = plan.englishPrompt,
                    characterDescription = plan.characterDescription,
                    locationDescription = plan.locationDescription,
                    seed = plan.seed,
                    durationSeconds = durationSec,
                    quality = quality,
                    elapsedGenSeconds = elapsedSec,
                    estimatedTotalGenSeconds = estimatedTotalGenSec,
                    remainingGenSeconds = remSec,
                    progressFraction = frac,
                    clips = clipStates.toList(),
                    statusHeadline = "Video Ban Rahi Hai...",
                )
            )
        }

        publishProgress(initialPlan, 0, 0.02f)

        val smartEngine = SmartPromptEngine()
        val veoClient = VeoVideoClient()
        val processor = VideoProcessor(applicationContext)

        var activePlan = initialPlan
        val tempDir = File(applicationContext.cacheDir, "veo_clips_${UUID.randomUUID()}").apply { mkdirs() }
        val finalVideoId = "vid_${System.currentTimeMillis()}_${(1000..9999).random()}"
        val videosDir = File(applicationContext.filesDir, "videos").apply { mkdirs() }
        val finalVideoFile = File(videosDir, "$finalVideoId.mp4")

        try {
            var elapsedSec = 0
            activePlan = smartEngine.buildConsistentPlan(
                userPrompt = rawPrompt,
                clipCount = clipCount,
                referenceBitmap = referenceBitmap,
                presetCharacterLock = charLock,
                presetLocationLock = locLock,
            )

            val veoFiles = arrayOfNulls<File>(clipCount)
            var firstFailureReason: String? = null

            coroutineScope {
                val timerJob = launch {
                    while (true) {
                        delay(1000L)
                        elapsedSec++
                        publishProgress(activePlan, elapsedSec)
                        if (clipStates.all { it.stage == ClipStage.DONE }) break
                    }
                }

                // Parallel real Veo 3 Fast API clip generation (no fake fallback)
                val parallelJobs = (0 until clipCount).map { idx ->
                    async(Dispatchers.IO) {
                        clipStates[idx] = clipStates[idx].copy(stage = ClipStage.GENERATING)
                        publishProgress(activePlan, elapsedSec)

                        val clipOut = File(tempDir, "clip_$idx.mp4")
                        when (
                            val outcome = veoClient.generateClipWithRetries(
                                clipIndex = idx,
                                plan = activePlan,
                                quality = quality,
                                referenceBitmap = referenceBitmap,
                                outputFile = clipOut,
                            )
                        ) {
                            is VeoClipResult.Success -> {
                                veoFiles[idx] = outcome.file
                                clipStates[idx] = clipStates[idx].copy(stage = ClipStage.DONE)
                            }
                            is VeoClipResult.Failure -> {
                                if (firstFailureReason == null) {
                                    firstFailureReason = outcome.reason
                                }
                                clipStates[idx] = clipStates[idx].copy(stage = ClipStage.DONE)
                            }
                        }
                        publishProgress(activePlan, elapsedSec)
                    }
                }
                parallelJobs.awaitAll()
                timerJob.cancel()
            }

            val completedClips = veoFiles.filterNotNull()
            if (completedClips.isEmpty()) {
                val msg = firstFailureReason
                    ?: "Veo API could not generate the video. Check your VEO_API_KEY and internet connection."
                VideoGenerationCoordinator.showError(msg)
                return Result.failure()
            }

            val stitched = withContext(Dispatchers.IO) {
                processor.stitchRealVeoClips(
                    veoClips = completedClips,
                    outputFile = finalVideoFile,
                )
            }
            if (!stitched || !finalVideoFile.exists() || finalVideoFile.length() <= 2048L) {
                VideoGenerationCoordinator.showError("Failed to finalize Veo MP4 video file on device.")
                return Result.failure()
            }

            VideoGenerationCoordinator.updateState(
                GenerationUiState.Generating(
                    originalPrompt = activePlan.originalPrompt,
                    englishPrompt = activePlan.englishPrompt,
                    characterDescription = activePlan.characterDescription,
                    locationDescription = activePlan.locationDescription,
                    seed = activePlan.seed,
                    durationSeconds = durationSec,
                    quality = quality,
                    elapsedGenSeconds = durationSec,
                    estimatedTotalGenSeconds = estimatedTotalGenSec,
                    remainingGenSeconds = 0,
                    progressFraction = 1f,
                    clips = clipStates.map { it.copy(stage = ClipStage.DONE) },
                    statusHeadline = "$durationSec Second ki Video Tayyar Hai!",
                )
            )

            val actualSizeMb = ((finalVideoFile.length().toDouble() / (1024.0 * 1024.0)) * 100.0).toInt() / 100.0
            val record = GeneratedVideoRecord(
                id = finalVideoId,
                userId = userId,
                title = activePlan.title,
                originalPrompt = activePlan.originalPrompt,
                englishPrompt = activePlan.englishPrompt,
                durationSeconds = durationSec.toLong(),
                quality = quality.id,
                targetSizeMb = quality.targetMbForDuration(durationSec).toLong(),
                actualSizeMb = actualSizeMb,
                localFilePath = finalVideoFile.absolutePath,
                watermarked = userPlan.hasWatermark,
                seed = activePlan.seed,
                characterDescription = activePlan.characterDescription,
                locationDescription = activePlan.locationDescription,
                clipCount = completedClips.size.toLong(),
                templateName = templateName,
            )

            if (userId.isNotBlank()) {
                try {
                    val repo = UserRepository(applicationContext)
                    repo.saveGeneratedVideoAndIncrementQuota(userId, finalVideoId, record)
                } catch (t: Throwable) {
                    Log.w(TAG, "Cloud video save skipped cleanly: ${t.message}")
                }
            }

            VideoGenerationCoordinator.showCompletedVideo(record)
            sendCompletionNotification(durationSec)
            return Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.e(TAG, "Real Veo generation error: ${t.message}", t)
            VideoGenerationCoordinator.showError(
                t.localizedMessage ?: "Veo video generation failed. Please try again."
            )
            return Result.failure()
        } finally {
            try { tempDir.deleteRecursively() } catch (_: Throwable) {}
            VideoGenerationCoordinator.setPendingReferenceBitmap(null)
        }
    }

    private fun ensureNotificationChannel() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "SYED VEO KING Video Generation",
                        NotificationManager.IMPORTANCE_HIGH,
                    ).apply {
                        description = "Background AI video generation progress and completion alerts"
                    }
                    nm.createNotificationChannel(channel)
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Notification channel setup skipped: ${t.message}")
        }
    }

    private fun sendCompletionNotification(durationSec: Int) {
        try {
            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val pi = PendingIntent.getActivity(
                applicationContext,
                0,
                intent,
                piFlags,
            )
            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("SYED VEO KING")
                .setContentText("Apki Video Tayyar Hai! ($durationSec Sec)")
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(DONE_NOTIFICATION_ID, notification)
        } catch (t: Throwable) {
            Log.w(TAG, "Completion notification skipped: ${t.message}")
        }
    }

    companion object {
        const val KEY_USER_ID = "user_id"
        const val KEY_PROMPT = "prompt"
        const val KEY_DURATION_SEC = "duration_sec"
        const val KEY_QUALITY = "quality"
        const val KEY_PLAN = "plan"
        const val KEY_TEMPLATE_NAME = "template_name"
        const val KEY_CHAR_LOCK = "char_lock"
        const val KEY_LOC_LOCK = "loc_lock"
        const val KEY_REF_PATH = "ref_path"
    }
}
