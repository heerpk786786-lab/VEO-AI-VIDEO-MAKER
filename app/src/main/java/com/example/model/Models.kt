package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class SubscriptionPlan(
    val id: String,
    val title: String,
    val pricePkr: Long,
    val dailyLimit: Int,
    val hasWatermark: Boolean,
    val priorityLabel: String,
) {
    FREE(
        id = "FREE",
        title = "FREE PLAN",
        pricePkr = 0L,
        dailyLimit = 3,
        hasWatermark = true,
        priorityLabel = "Standard Speed",
    ),
    PRO(
        id = "PRO",
        title = "PRO PLAN",
        pricePkr = 499L,
        dailyLimit = 10,
        hasWatermark = false,
        priorityLabel = "Fast Priority",
    ),
    KING(
        id = "KING",
        title = "KING PLAN",
        pricePkr = 999L,
        dailyLimit = Int.MAX_VALUE,
        hasWatermark = false,
        priorityLabel = "Fastest Priority + VIP Support",
    );

    companion object {
        fun fromRaw(raw: String?): SubscriptionPlan =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: FREE
    }
}

enum class VideoQuality(
    val id: String,
    val label: String,
    val resolutionLabel: String,
    val mbFor90Sec: Int,
    val width: Int,
    val height: Int,
) {
    FAST(
        id = "FAST",
        label = "FAST",
        resolutionLabel = "720p Fast",
        mbFor90Sec = 25,
        width = 720,
        height = 1280,
    ),
    HD(
        id = "HD",
        label = "HD (1080p)",
        resolutionLabel = "1080p Full HD",
        mbFor90Sec = 50,
        width = 1080,
        height = 1920,
    ),
    ULTRA_HD(
        id = "ULTRA_HD",
        label = "ULTRA HD",
        resolutionLabel = "1080p+ Ultra",
        mbFor90Sec = 70,
        width = 1080,
        height = 1920,
    );

    fun targetMbForDuration(durationSeconds: Int): Int {
        val scaled = (mbFor90Sec * (durationSeconds / 90.0)).toInt()
        return scaled.coerceAtLeast(6)
    }

    companion object {
        fun fromRaw(raw: String?): VideoQuality =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: HD
    }
}

enum class PaymentMethod(
    val id: String,
    val displayName: String,
    val accountNumber: String,
    val accountTitle: String,
) {
    EASYPAISA(
        id = "EASYPAISA",
        displayName = "Easypaisa",
        accountNumber = "03436523646",
        accountTitle = "SYED TOHEED ALI",
    ),
    JAZZCASH(
        id = "JAZZCASH",
        displayName = "JazzCash",
        accountNumber = "03076342482",
        accountTitle = "SYED TOHEED ALI",
    );

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: EASYPAISA
    }
}

enum class OrderStatus(val id: String) {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED");

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phoneNumber: String = "",
    val displayName: String = "",
    val email: String = "",
    val plan: String = SubscriptionPlan.FREE.id,
    val backupCode: String = "",
    val dailyQuotaDate: String = "",
    val dailyVideosUsed: Long = 0L,
    val totalVideosGenerated: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val subscriptionPlan: SubscriptionPlan
        get() = SubscriptionPlan.fromRaw(plan)
}

@Keep
@IgnoreExtraProperties
data class GeneratedVideoRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val originalPrompt: String = "",
    val englishPrompt: String = "",
    val durationSeconds: Long = 30L,
    val quality: String = VideoQuality.HD.id,
    val targetSizeMb: Long = 25L,
    val actualSizeMb: Double = 0.0,
    val localFilePath: String = "",
    val watermarked: Boolean = true,
    val seed: Long = 0L,
    val characterDescription: String = "",
    val locationDescription: String = "",
    val clipCount: Long = 4L,
    val templateName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userName: String = "",
    val requestedPlan: String = SubscriptionPlan.PRO.id,
    val amountPkr: Long = 499L,
    val paymentMethod: String = PaymentMethod.EASYPAISA.id,
    val receiverNumber: String = PaymentMethod.EASYPAISA.accountNumber,
    val senderNumber: String = "",
    val transactionId: String = "",
    val screenshotBase64: String = "",
    val status: String = OrderStatus.PENDING.id,
    val adminNote: String = "",
    val backupCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BackupCodeRecord(
    @DocumentId val id: String = "",
    val code: String = "",
    val userId: String = "",
    val plan: String = SubscriptionPlan.PRO.id,
    val orderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppStats(
    @DocumentId val id: String = "",
    val totalUsers: Long = 0L,
    val totalVideos: Long = 0L,
    val totalOrders: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class ViralTemplate(
    val id: String,
    val title: String,
    val urduTag: String,
    val category: String,
    val prompt: String,
    val characterLock: String,
    val locationLock: String,
    val recommendedSeconds: Int,
)

enum class ClipStage {
    QUEUED,
    GENERATING,
    DONE,
}

data class ClipProgressItem(
    val clipIndex: Int,
    val totalClips: Int,
    val stage: ClipStage,
)

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Generating(
        val originalPrompt: String,
        val englishPrompt: String,
        val characterDescription: String,
        val locationDescription: String,
        val seed: Long,
        val durationSeconds: Int,
        val quality: VideoQuality,
        val elapsedGenSeconds: Int,
        val estimatedTotalGenSeconds: Int,
        val remainingGenSeconds: Int,
        val progressFraction: Float,
        val clips: List<ClipProgressItem>,
        val statusHeadline: String,
    ) : GenerationUiState

    data class Completed(
        val video: GeneratedVideoRecord,
    ) : GenerationUiState

    data class Error(
        val message: String,
    ) : GenerationUiState
}
