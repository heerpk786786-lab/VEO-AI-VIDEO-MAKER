package com.example.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.util.Log
import com.example.ai.SmartPromptPlan
import com.example.model.VideoQuality
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val TAG = "VideoProcessor"
private const val MIME_AVC = MediaFormat.MIMETYPE_VIDEO_AVC
private const val FPS = 18

class VideoProcessor(private val context: Context) {

    private val nanoBananaModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            },
        )
    }

    /**
     * Generates a consistent AI scene keyframe via Firebase AI Logic (gemini-nano-banana-2.1),
     * locking the user's reference photo + character description + location description.
     * Returns null silently if image model billing is disabled so caller can fall back cleanly.
     */
    suspend fun generateConsistentKeyframe(
        plan: SmartPromptPlan,
        clipIndex: Int,
        referenceBitmap: Bitmap?,
    ): Bitmap? {
        return try {
            withTimeout(30_000L) {
                val beat = plan.clipBeats.getOrElse(clipIndex) { plan.englishPrompt }
                val promptText = buildString {
                    append("Cinematic film frame ${clipIndex + 1}. ")
                    if (referenceBitmap != null) {
                        append("Keep the EXACT face, skin tone, and identity of the person in the attached image 100% identical. ")
                    }
                    append("Action: $beat. ")
                    append("Character lock: ${plan.characterDescription}. ")
                    append("Location lock: ${plan.locationDescription}. ")
                    append("Ultra-realistic 9:16 vertical cinema lighting, no text or watermarks.")
                }
                val response = nanoBananaModel.generateContent(
                    content {
                        if (referenceBitmap != null) image(referenceBitmap)
                        text(promptText)
                    }
                )
                response.candidates.firstOrNull()
                    ?.content?.parts?.filterIsInstance<ImagePart>()
                    ?.firstOrNull()?.image
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.d(TAG, "Keyframe model skipped for clip ${clipIndex + 1}: ${e.message}")
            null
        }
    }

    /**
     * Combines downloaded Veo clips (if available) OR synthesizes a continuous smooth H.264 MP4
     * from the consistent keyframes & reference image, targeting the selected MB size and
     * burning the SYED VEO KING watermark when on FREE plan.
     */
    suspend fun assembleFinalVideo(
        veoClips: List<File?>,
        keyframes: List<Bitmap?>,
        referenceBitmap: Bitmap?,
        plan: SmartPromptPlan,
        durationSeconds: Int,
        quality: VideoQuality,
        watermarked: Boolean,
        outputFile: File,
    ): File = withContext(Dispatchers.IO) {
        outputFile.parentFile?.mkdirs()
        val validVeoFiles = veoClips.filterNotNull().filter { it.exists() && it.length() > 2048L }

        if (validVeoFiles.size == veoClips.size && validVeoFiles.isNotEmpty() && !watermarked) {
            val stitched = stitchMp4Files(validVeoFiles, outputFile)
            if (stitched) return@withContext outputFile
        }

        // Extract sample frames from any Veo clips that succeeded + AI keyframes + reference photo
        val visualFrames = mutableListOf<Bitmap>()
        for (clipFile in validVeoFiles) {
            extractSampleFrames(clipFile, 2).forEach { visualFrames.add(it) }
        }
        keyframes.filterNotNull().forEach { visualFrames.add(it) }
        if (visualFrames.isEmpty() && referenceBitmap != null) {
            visualFrames.add(referenceBitmap)
        }

        encodeCinematicMp4(
            sourceBitmaps = visualFrames,
            plan = plan,
            durationSeconds = durationSeconds,
            quality = quality,
            watermarked = watermarked,
            outputFile = outputFile,
        )
        outputFile
    }

    private fun extractSampleFrames(videoFile: File, count: Int): List<Bitmap> {
        val frames = mutableListOf<Bitmap>()
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(videoFile.absolutePath)
            val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 4000L
            for (i in 0 until count) {
                val timeUs = ((durMs * (i + 1)) / (count + 1)) * 1000L
                retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { frames.add(it) }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Frame extraction skipped: ${e.message}")
        } finally {
            try { retriever.release() } catch (_: Exception) {}
        }
        return frames
    }

    private fun stitchMp4Files(inputs: List<File>, output: File): Boolean {
        var muxer: MediaMuxer? = null
        return try {
            muxer = MediaMuxer(output.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var videoTrackIndex = -1
            var timeOffsetUs = 0L
            val buffer = ByteBuffer.allocate(512 * 1024)
            val bufferInfo = MediaCodec.BufferInfo()

            for (file in inputs) {
                val extractor = MediaExtractor()
                extractor.setDataSource(file.absolutePath)
                var sourceTrack = -1
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME) ?: ""
                    if (mime.startsWith("video/")) {
                        sourceTrack = i
                        if (videoTrackIndex == -1) {
                            videoTrackIndex = muxer.addTrack(format)
                            muxer.start()
                        }
                        break
                    }
                }
                if (sourceTrack == -1) {
                    extractor.release()
                    continue
                }
                extractor.selectTrack(sourceTrack)
                var maxPtsInClip = 0L
                while (true) {
                    bufferInfo.offset = 0
                    bufferInfo.size = extractor.readSampleData(buffer, 0)
                    if (bufferInfo.size < 0) break
                    val sampleTime = extractor.sampleTime
                    maxPtsInClip = maxOf(maxPtsInClip, sampleTime)
                    bufferInfo.presentationTimeUs = timeOffsetUs + sampleTime
                    bufferInfo.flags = extractor.sampleFlags
                    muxer.writeSampleData(videoTrackIndex, buffer, bufferInfo)
                    extractor.advance()
                }
                timeOffsetUs += maxPtsInClip + (1_000_000L / 24L)
                extractor.release()
            }
            muxer.stop()
            output.exists() && output.length() > 4096L
        } catch (e: Exception) {
            Log.w(TAG, "Fast MP4 stitch failed, using re-encoder: ${e.message}")
            false
        } finally {
            try { muxer?.release() } catch (_: Exception) {}
        }
    }

    private fun encodeCinematicMp4(
        sourceBitmaps: List<Bitmap>,
        plan: SmartPromptPlan,
        durationSeconds: Int,
        quality: VideoQuality,
        watermarked: Boolean,
        outputFile: File,
    ) {
        // Encoder surface dimensions divisible by 16 for universal MediaCodec compatibility on Android 5.0–6.0.1+
        val width = 480
        val height = 848

        val targetBytes = quality.targetMbForDuration(durationSeconds) * 1024L * 1024L
        val rawBitrate = ((targetBytes * 8L) / durationSeconds.coerceAtLeast(1)).toInt()
        val bitrate = rawBitrate.coerceIn(600_000, 3_500_000)

        val format = MediaFormat.createVideoFormat(MIME_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
            setInteger(MediaFormat.KEY_FRAME_RATE, FPS)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
        }

        val codec = createCompatibleAvcEncoder(format)
        val inputSurface = codec.createInputSurface()
        codec.start()

        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var trackIndex = -1
        var muxerStarted = false
        val bufferInfo = MediaCodec.BufferInfo()
        val totalFrames = durationSeconds * FPS
        var encodedFrameIndex = 0L

        val preparedSlides = prepareSlides(sourceBitmaps, width, height)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 196, 81)
            textSize = 26f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setShadowLayer(6f, 0f, 2f, Color.BLACK)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 248, 245, 236)
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            setShadowLayer(4f, 0f, 2f, Color.BLACK)
        }
        val watermarkBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(150, 8, 11, 18)
        }
        val watermarkBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 196, 81)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val watermarkTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 228, 158)
            textSize = 21f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)

        fun drainEncoder(endOfStream: Boolean) {
            if (endOfStream) codec.signalEndOfInputStream()
            while (true) {
                val outIndex = codec.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000L else 0L)
                when {
                    outIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                        if (!endOfStream) break
                    }
                    outIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                    }
                    outIndex >= 0 -> {
                        val encodedData = codec.getOutputBuffer(outIndex)
                        if (encodedData != null && bufferInfo.size > 0) {
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                                bufferInfo.size = 0
                            }
                            if (bufferInfo.size > 0 && muxerStarted) {
                                encodedData.position(bufferInfo.offset)
                                encodedData.limit(bufferInfo.offset + bufferInfo.size)
                                bufferInfo.presentationTimeUs = encodedFrameIndex * (1_000_000L / FPS)
                                encodedFrameIndex++
                                muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                            }
                        }
                        codec.releaseOutputBuffer(outIndex, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                    }
                }
            }
        }

        try {
            val framesPerSlide = (totalFrames / preparedSlides.size.coerceAtLeast(1)).coerceAtLeast(1)
            for (frame in 0 until totalFrames) {
                val canvas = inputSurface.lockCanvas(null)
                try {
                    drawCinematicFrame(
                        canvas = canvas,
                        width = width,
                        height = height,
                        frame = frame,
                        totalFrames = totalFrames,
                        slides = preparedSlides,
                        framesPerSlide = framesPerSlide,
                        plan = plan,
                        watermarked = watermarked,
                        bgPaint = bgPaint,
                        overlayPaint = overlayPaint,
                        goldPaint = goldPaint,
                        subPaint = subPaint,
                        watermarkBgPaint = watermarkBgPaint,
                        watermarkBorderPaint = watermarkBorderPaint,
                        watermarkTextPaint = watermarkTextPaint,
                        particlePaint = particlePaint,
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }
                drainEncoder(endOfStream = false)
            }
            drainEncoder(endOfStream = true)
        } finally {
            try { codec.stop() } catch (_: Exception) {}
            try { codec.release() } catch (_: Exception) {}
            try { inputSurface.release() } catch (_: Exception) {}
            try { if (muxerStarted) muxer.stop() } catch (_: Exception) {}
            try { muxer.release() } catch (_: Exception) {}
        }
    }

    private fun createCompatibleAvcEncoder(format: MediaFormat): MediaCodec {
        try {
            val defaultCodec = MediaCodec.createEncoderByType(MIME_AVC)
            try {
                defaultCodec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                return defaultCodec
            } catch (e: Exception) {
                Log.w(TAG, "Default AVC encoder failed configure on device, trying fallback: ${e.message}")
                try { defaultCodec.release() } catch (_: Exception) {}
            }
        } catch (e: Exception) {
            Log.w(TAG, "createEncoderByType failed, scanning MediaCodecList: ${e.message}")
        }

        val codecInfos = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
            .filter { info ->
                info.isEncoder && info.supportedTypes.any { it.equals(MIME_AVC, ignoreCase = true) }
            }
            .sortedByDescending { info ->
                val name = info.name.lowercase()
                when {
                    name.contains("omx.google.h264") || name.contains("c2.android.avc") -> 2
                    !name.contains("c2.") && !name.contains("omx.") -> 1
                    else -> 0
                }
            }

        var lastError: Exception? = null
        for (info in codecInfos) {
            var candidate: MediaCodec? = null
            try {
                val caps = info.getCapabilitiesForType(MIME_AVC)
                if (MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface !in caps.colorFormats) {
                    continue
                }
                candidate = MediaCodec.createByCodecName(info.name)
                candidate.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                return candidate
            } catch (e: Exception) {
                lastError = e
                try { candidate?.release() } catch (_: Exception) {}
            }
        }
        throw lastError ?: IllegalStateException("No compatible H.264 encoder found on this device")
    }

    private fun prepareSlides(sourceBitmaps: List<Bitmap>, width: Int, height: Int): List<Bitmap> {
        if (sourceBitmaps.isEmpty()) return emptyList()
        return sourceBitmaps.map { bmp ->
            val scale = maxOf(width.toFloat() / bmp.width.coerceAtLeast(1), height.toFloat() / bmp.height.coerceAtLeast(1))
            val scaledW = (bmp.width * scale * 1.15f).toInt().coerceAtLeast(width)
            val scaledH = (bmp.height * scale * 1.15f).toInt().coerceAtLeast(height)
            Bitmap.createScaledBitmap(bmp, scaledW, scaledH, true)
        }
    }

    private fun drawCinematicFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        frame: Int,
        totalFrames: Int,
        slides: List<Bitmap>,
        framesPerSlide: Int,
        plan: SmartPromptPlan,
        watermarked: Boolean,
        bgPaint: Paint,
        overlayPaint: Paint,
        goldPaint: Paint,
        subPaint: Paint,
        watermarkBgPaint: Paint,
        watermarkBorderPaint: Paint,
        watermarkTextPaint: Paint,
        particlePaint: Paint,
    ) {
        val progress = frame.toFloat() / totalFrames.coerceAtLeast(1)
        val tSec = frame.toFloat() / FPS

        // Royal obsidian-to-gold ambient backdrop
        bgPaint.shader = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            intArrayOf(
                Color.rgb(10, 12, 22),
                Color.rgb(24, 20, 14),
                Color.rgb(8, 10, 16),
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        if (slides.isNotEmpty()) {
            val slideIdx = (frame / framesPerSlide).coerceAtMost(slides.lastIndex)
            val localProgress = (frame % framesPerSlide).toFloat() / framesPerSlide.coerceAtLeast(1)
            val bmp = slides[slideIdx]
            val zoom = 1.0f + 0.10f * sin(localProgress * PI).toFloat()
            val panX = ((width - bmp.width * zoom) * 0.5f) + sin(tSec * 0.7).toFloat() * 14f
            val panY = ((height - bmp.height * zoom) * 0.5f) + cos(tSec * 0.5).toFloat() * 10f

            val matrix = Matrix().apply {
                setScale(zoom, zoom)
                postTranslate(panX, panY)
            }
            overlayPaint.alpha = 255
            canvas.drawBitmap(bmp, matrix, overlayPaint)

            // Crossfade smoothly into next slide
            if (localProgress > 0.85f && slideIdx < slides.lastIndex) {
                val nextBmp = slides[slideIdx + 1]
                val fadeAlpha = (((localProgress - 0.85f) / 0.15f) * 255).toInt().coerceIn(0, 255)
                val nextMatrix = Matrix().apply {
                    setScale(1.0f, 1.0f)
                    postTranslate((width - nextBmp.width) * 0.5f, (height - nextBmp.height) * 0.5f)
                }
                overlayPaint.alpha = fadeAlpha
                canvas.drawBitmap(nextBmp, nextMatrix, overlayPaint)
                overlayPaint.alpha = 255
            }
        } else {
            // Animated royal gold volumetric rays when prompt is pure text without external images
            for (r in 0..5) {
                val angle = (tSec * 0.35 + r * 1.05).toFloat()
                val cx = width * 0.5f + cos(angle) * (width * 0.25f)
                val cy = height * 0.38f + sin(angle * 0.8f) * (height * 0.14f)
                particlePaint.color = Color.argb(46, 245, 196, 81)
                canvas.drawCircle(cx, cy, 130f + 35f * sin(tSec + r), particlePaint)
            }
        }

        // Floating golden dust motes for continuous motion feel
        for (p in 0..14) {
            val px = ((p * 73 + tSec * (28 + p * 3)) % width)
            val py = height - ((p * 97 + tSec * (45 + p * 5)) % height)
            particlePaint.color = Color.argb(95, 255, 224, 130)
            canvas.drawCircle(px, py, 2.2f + (p % 3), particlePaint)
        }

        // Bottom cinema vignette & subtle caption bar
        val vignette = LinearGradient(
            0f, height * 0.65f, 0f, height.toFloat(),
            Color.TRANSPARENT, Color.argb(215, 6, 8, 14), Shader.TileMode.CLAMP
        )
        bgPaint.shader = vignette
        canvas.drawRect(0f, height * 0.65f, width.toFloat(), height.toFloat(), bgPaint)
        bgPaint.shader = null

        val currentBeatIdx = ((progress * plan.clipBeats.size).toInt()).coerceIn(0, (plan.clipBeats.size - 1).coerceAtLeast(0))
        val captionLine = plan.title.take(36)
        canvas.drawText(captionLine, 28f, height - 96f, goldPaint)
        val beatSnippet = plan.clipBeats.getOrElse(currentBeatIdx) { plan.englishPrompt }.take(44)
        canvas.drawText(beatSnippet, 28f, height - 64f, subPaint)

        // Mandatory Free-Plan Watermark: "Made with SYED VEO KING"
        if (watermarked) {
            val pillRect = RectF(24f, 34f, width - 24f, 80f)
            canvas.drawRoundRect(pillRect, 18f, 18f, watermarkBgPaint)
            canvas.drawRoundRect(pillRect, 18f, 18f, watermarkBorderPaint)
            canvas.drawText("Made with SYED VEO KING", width * 0.5f, 64f, watermarkTextPaint)
        }
    }
}
