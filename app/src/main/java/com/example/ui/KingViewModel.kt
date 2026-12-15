package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.PhoneSessionStore
import com.example.data.UserRepository
import com.example.model.AppStats
import com.example.model.GeneratedVideoRecord
import com.example.model.GenerationUiState
import com.example.model.PaymentMethod
import com.example.model.PaymentOrder
import com.example.model.SubscriptionPlan
import com.example.model.UserProfile
import com.example.model.VideoQuality
import com.example.model.ViralTemplate
import com.example.video.VideoGenerationCoordinator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

private const val TAG = "KingViewModel"

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

class KingViewModel(
    private val repository: UserRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _userProfileState = MutableStateFlow<DataUiState<UserProfile>>(
        DataUiState.Success(repository.getLocalProfile(currentUserId))
    )
    val userProfileState: StateFlow<DataUiState<UserProfile>> = _userProfileState.asStateFlow()

    private val _myVideosState = MutableStateFlow<DataUiState<List<GeneratedVideoRecord>>>(
        DataUiState.Success(emptyList())
    )
    val myVideosState: StateFlow<DataUiState<List<GeneratedVideoRecord>>> = _myVideosState.asStateFlow()

    private val _myOrdersState = MutableStateFlow<DataUiState<List<PaymentOrder>>>(
        DataUiState.Success(emptyList())
    )
    val myOrdersState: StateFlow<DataUiState<List<PaymentOrder>>> = _myOrdersState.asStateFlow()

    val generationState: StateFlow<GenerationUiState> = VideoGenerationCoordinator.state

    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private val _adminOrders = MutableStateFlow<DataUiState<List<PaymentOrder>>>(DataUiState.Loading)
    val adminOrders: StateFlow<DataUiState<List<PaymentOrder>>> = _adminOrders.asStateFlow()

    private val _globalStats = MutableStateFlow(AppStats())
    val globalStats: StateFlow<AppStats> = _globalStats.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    @Volatile
    private var cloudSyncStarted = false

    /**
     * Triggered lazily on explicit user actions (tab switches / generation / payment / restore),
     * NEVER on app startup, so opening the app never calls Firebase or Internet.
     */
    fun syncCloudIfNeeded() {
        if (cloudSyncStarted) return
        cloudSyncStarted = true
        viewModelScope.launch {
            try {
                repository.ensureUserProfile(currentUserId)
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w(TAG, "Profile sync skipped: ${t.message}")
            }
            launch {
                repository.observeUserProfile(currentUserId)
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.w(TAG, "Profile observe skipped: ${error.message}")
                    }
                    .collect { profile ->
                        _userProfileState.value = DataUiState.Success(profile)
                    }
            }
            launch {
                repository.observeMyVideos(currentUserId)
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.w(TAG, "Videos observe skipped: ${error.message}")
                    }
                    .collect { videos ->
                        _myVideosState.value = DataUiState.Success(videos)
                    }
            }
            launch {
                repository.observeUserOrders(currentUserId)
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.w(TAG, "Orders observe skipped: ${error.message}")
                    }
                    .collect { orders ->
                        _myOrdersState.value = DataUiState.Success(orders)
                    }
            }
        }
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun remainingDailyVideos(profile: UserProfile): Int {
        val plan = profile.subscriptionPlan
        if (plan == SubscriptionPlan.KING) return Int.MAX_VALUE
        val today = repository.todayDateKey()
        val usedToday = if (profile.dailyQuotaDate == today) profile.dailyVideosUsed.toInt() else 0
        return (plan.dailyLimit - usedToday).coerceAtLeast(0)
    }

    fun startVideoGeneration(
        context: Context,
        prompt: String,
        durationSeconds: Int,
        quality: VideoQuality,
        referenceBitmap: Bitmap?,
        template: ViralTemplate? = null,
    ): Boolean {
        syncCloudIfNeeded()
        val formatted = PhoneSessionStore.formatPhoneForDisplay(currentUserId)
        val profile = (userProfileState.value as? DataUiState.Success)?.data
            ?: UserProfile(
                id = currentUserId,
                userId = currentUserId,
                phoneNumber = formatted,
                displayName = formatted,
                plan = SubscriptionPlan.FREE.id,
                dailyQuotaDate = repository.todayDateKey(),
            )
        val plan = profile.subscriptionPlan
        val remaining = remainingDailyVideos(profile)
        if (remaining <= 0) {
            _bannerMessage.value = "Daily limit reached (${plan.dailyLimit} videos/day on ${plan.title}). Upgrade to PRO or KING Plan!"
            return false
        }

        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank()) {
            _bannerMessage.value = "Please enter a prompt in Urdu or English first."
            return false
        }

        var refPath: String? = null
        if (referenceBitmap != null) {
            VideoGenerationCoordinator.setPendingReferenceBitmap(referenceBitmap)
            try {
                val refFile = File(context.cacheDir, "ref_${System.currentTimeMillis()}.jpg")
                FileOutputStream(refFile).use { out ->
                    referenceBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                refPath = refFile.absolutePath
            } catch (_: Exception) {}
        } else {
            VideoGenerationCoordinator.setPendingReferenceBitmap(null)
        }

        VideoGenerationCoordinator.enqueueGeneration(
            context = context,
            userId = currentUserId,
            prompt = cleanPrompt,
            durationSeconds = durationSeconds.coerceIn(20, 90),
            quality = quality,
            plan = plan,
            templateName = template?.title.orEmpty(),
            presetCharacterLock = template?.characterLock,
            presetLocationLock = template?.locationLock,
            referenceFilePath = refPath,
        )
        return true
    }

    fun openVideoInPlayer(record: GeneratedVideoRecord) {
        VideoGenerationCoordinator.showCompletedVideo(record)
    }

    fun resetGeneratorToIdle() {
        VideoGenerationCoordinator.resetToIdle()
    }

    fun deleteVideo(record: GeneratedVideoRecord) {
        syncCloudIfNeeded()
        viewModelScope.launch {
            val res = repository.deleteVideo(currentUserId, record.id, record.localFilePath)
            _bannerMessage.value = if (res.isSuccess) {
                "Video removed."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Delete failed"
            }
        }
    }

    fun submitPaymentOrder(
        requestedPlan: SubscriptionPlan,
        paymentMethod: PaymentMethod,
        senderNumber: String,
        transactionId: String,
        screenshotBitmap: Bitmap?,
        onSuccess: () -> Unit,
    ) {
        syncCloudIfNeeded()
        if (screenshotBitmap == null) {
            _bannerMessage.value = "Please upload your Easypaisa / JazzCash payment receipt screenshot."
            return
        }
        val profile = (userProfileState.value as? DataUiState.Success)?.data
        viewModelScope.launch {
            val res = repository.submitPaymentOrder(
                userId = currentUserId,
                userName = profile?.phoneNumber.orEmpty().ifBlank { PhoneSessionStore.formatPhoneForDisplay(currentUserId) },
                requestedPlan = requestedPlan,
                paymentMethod = paymentMethod,
                senderNumber = senderNumber,
                transactionId = transactionId,
                screenshotBitmap = screenshotBitmap,
            )
            res.onSuccess {
                _bannerMessage.value = "Order submitted! Waiting for Admin approval."
                onSuccess()
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Could not submit order."
            }
        }
    }

    fun restorePlanWithBackupCode(
        code: String,
        onSuccess: () -> Unit,
    ) {
        syncCloudIfNeeded()
        viewModelScope.launch {
            val res = repository.restoreByBackupCode(
                rawCode = code,
                targetPhoneUserId = currentUserId,
            )
            res.onSuccess { restored ->
                _userProfileState.value = DataUiState.Success(restored)
                _bannerMessage.value = "${restored.subscriptionPlan.title} restored with Backup Code ${restored.backupCode}!"
                onSuccess()
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Invalid 6-Digit Backup Code"
            }
        }
    }

    fun tryUnlockAdmin(password: String): Boolean {
        val ok = repository.verifyAdminPassword(password)
        if (ok) {
            _adminUnlocked.value = true
            startAdminListeners()
        }
        return ok
    }

    fun lockAdmin() {
        _adminUnlocked.value = false
    }

    private fun startAdminListeners() {
        viewModelScope.launch {
            launch {
                repository.observeAllOrdersForAdmin()
                    .catch { error ->
                        if (error is CancellationException) throw error
                        _adminOrders.value = DataUiState.Error(error.message ?: "Admin orders load failed")
                    }
                    .collect { _adminOrders.value = DataUiState.Success(it) }
            }
            launch {
                repository.observeGlobalStats()
                    .catch { error ->
                        if (error is CancellationException) throw error
                    }
                    .collect { _globalStats.value = it }
            }
        }
    }

    fun approveOrder(order: PaymentOrder) {
        viewModelScope.launch {
            val res = repository.approveOrder(order)
            res.onSuccess { backupCode ->
                _bannerMessage.value = "Order APPROVED! ${order.requestedPlan} activated • Backup Code: $backupCode"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Approve failed"
            }
        }
    }

    fun rejectOrder(order: PaymentOrder) {
        viewModelScope.launch {
            val res = repository.rejectOrder(order)
            _bannerMessage.value = if (res.isSuccess) {
                "Order ${order.transactionId} REJECTED."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Reject failed"
            }
        }
    }
}
