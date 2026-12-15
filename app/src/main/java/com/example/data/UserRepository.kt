package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import com.example.R
import com.example.auth.PhoneSessionStore
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.AppStats
import com.example.model.BackupCodeRecord
import com.example.model.GeneratedVideoRecord
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.PaymentOrder
import com.example.model.SubscriptionPlan
import com.example.model.UserProfile
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class UserRepository(
    private val db: FirebaseFirestore,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val secureRandom = SecureRandom()

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun requirePhoneUserId(userId: String): String {
        val clean = PhoneSessionStore.normalizePhoneUserId(userId)
        require(PhoneSessionStore.isValidPhoneUserId(clean)) {
            "Valid mobile number ID required."
        }
        return clean
    }

    /**
     * Mobile Number Login / Signup:
     * - Number is the User ID (e.g. "03001234567").
     * - If already exists in Firestore, loads and returns the exact same old account/plan/quota/backupCode.
     * - If new, creates a FREE profile under users/{phoneId}.
     */
    suspend fun loginOrCreateByPhone(rawPhone: String): Result<UserProfile> {
        val phoneId = PhoneSessionStore.normalizePhoneUserId(rawPhone)
        if (!PhoneSessionStore.isValidPhoneUserId(phoneId)) {
            return Result.failure(IllegalArgumentException("Sahi Mobile Number likhen (e.g. 0300-1234567)"))
        }
        val formattedPhone = PhoneSessionStore.formatPhoneForDisplay(phoneId)
        val docPath = "users/$phoneId"
        return try {
            val userRef = db.collection("users").document(phoneId)
            val snap = userRef.get().await()
            val today = todayDateKey()

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to phoneId,
                    "phoneNumber" to formattedPhone,
                    "displayName" to formattedPhone,
                    "email" to "",
                    "plan" to SubscriptionPlan.FREE.id,
                    "backupCode" to "",
                    "dailyQuotaDate" to today,
                    "dailyVideosUsed" to 0L,
                    "totalVideosGenerated" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userRef.set(payload).await()
                incrementGlobalStat("totalUsers")
                Result.success(
                    UserProfile(
                        id = phoneId,
                        userId = phoneId,
                        phoneNumber = formattedPhone,
                        displayName = formattedPhone,
                        email = "",
                        plan = SubscriptionPlan.FREE.id,
                        backupCode = "",
                        dailyQuotaDate = today,
                        dailyVideosUsed = 0L,
                        totalVideosGenerated = 0L,
                    )
                )
            } else {
                val existingProfile = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfile(
                    id = phoneId,
                    userId = phoneId,
                    phoneNumber = formattedPhone,
                    displayName = formattedPhone,
                    dailyQuotaDate = today,
                )
                if (existingProfile.dailyQuotaDate != today) {
                    userRef.update(
                        mapOf(
                            "dailyQuotaDate" to today,
                            "dailyVideosUsed" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
                Result.success(
                    existingProfile.copy(
                        id = phoneId,
                        userId = phoneId,
                        phoneNumber = existingProfile.phoneNumber.ifBlank { formattedPhone },
                        displayName = existingProfile.displayName.ifBlank { formattedPhone },
                        dailyQuotaDate = today,
                        dailyVideosUsed = if (existingProfile.dailyQuotaDate == today) existingProfile.dailyVideosUsed else 0L,
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath, phoneId)
            Result.failure(e)
        }
    }

    suspend fun ensureUserProfile(userId: String): Result<Unit> {
        return loginOrCreateByPhone(userId).map { }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile> = flow {
        val uid = requirePhoneUserId(userId)
        val formatted = PhoneSessionStore.formatPhoneForDisplay(uid)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserProfile(
                            id = uid,
                            userId = uid,
                            phoneNumber = formatted,
                            displayName = formatted,
                            dailyQuotaDate = todayDateKey(),
                        )
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.GET, path, uid)
                    }
                    throw error
                }
        )
    }

    fun observeMyVideos(userId: String): Flow<List<GeneratedVideoRecord>> = flow {
        val uid = requirePhoneUserId(userId)
        val path = "users/$uid/videos"
        emitAll(
            db.collection("users").document(uid).collection("videos")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GeneratedVideoRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path, uid)
                    }
                    throw error
                }
        )
    }

    suspend fun saveGeneratedVideoAndIncrementQuota(
        userId: String,
        videoId: String,
        record: GeneratedVideoRecord,
    ): Result<Unit> {
        val docPath = "users/$userId/videos/$videoId"
        return try {
            val uid = requirePhoneUserId(userId)
            val safeId = videoId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")

            val videoPayload = mapOf(
                "userId" to uid,
                "title" to record.title.ifBlank { "Royal AI Video" }.take(140),
                "originalPrompt" to record.originalPrompt.ifBlank { "AI Video" }.take(2500),
                "englishPrompt" to record.englishPrompt.ifBlank { "AI Video" }.take(3000),
                "durationSeconds" to record.durationSeconds.coerceIn(20L, 90L),
                "quality" to record.quality,
                "targetSizeMb" to record.targetSizeMb.coerceIn(1L, 100L),
                "actualSizeMb" to record.actualSizeMb.coerceIn(0.0, 200.0),
                "localFilePath" to record.localFilePath.take(500),
                "watermarked" to record.watermarked,
                "seed" to record.seed.coerceAtLeast(0L),
                "characterDescription" to record.characterDescription.take(2000),
                "locationDescription" to record.locationDescription.take(2000),
                "clipCount" to record.clipCount.coerceIn(1L, 20L),
                "templateName" to record.templateName.take(120),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("users").document(uid).collection("videos").document(safeId)
                .set(videoPayload)
                .await()

            val today = todayDateKey()
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val currentDate = userSnap.getString("dailyQuotaDate").orEmpty()
            val currentUsed = userSnap.getLong("dailyVideosUsed") ?: 0L
            val nextDaily = if (currentDate == today) currentUsed + 1L else 1L

            userRef.update(
                mapOf(
                    "dailyQuotaDate" to today,
                    "dailyVideosUsed" to nextDaily,
                    "totalVideosGenerated" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            incrementGlobalStat("totalVideos")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath, userId)
            Result.failure(e)
        }
    }

    suspend fun deleteVideo(userId: String, videoId: String, localFilePath: String): Result<Unit> {
        val docPath = "users/$userId/videos/$videoId"
        return try {
            val uid = requirePhoneUserId(userId)
            db.collection("users").document(uid).collection("videos").document(videoId).delete().await()
            if (localFilePath.isNotBlank()) {
                try { File(localFilePath).delete() } catch (_: Exception) {}
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath, userId)
            Result.failure(e)
        }
    }

    suspend fun submitPaymentOrder(
        userId: String,
        userName: String,
        requestedPlan: SubscriptionPlan,
        paymentMethod: PaymentMethod,
        senderNumber: String,
        transactionId: String,
        screenshotBitmap: Bitmap,
    ): Result<Unit> {
        val orderId = "ord_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val docPath = "paymentOrders/$orderId"
        return try {
            val uid = requirePhoneUserId(userId)
            require(requestedPlan == SubscriptionPlan.PRO || requestedPlan == SubscriptionPlan.KING) {
                "Only PRO or KING plans can be purchased."
            }
            val cleanSender = senderNumber.trim()
            val cleanTid = transactionId.trim()
            require(cleanSender.length in 7..20) { "Enter a valid sender mobile number (7-20 digits)." }
            require(cleanTid.length in 3..64) { "Enter a valid Transaction / Order ID from SMS." }

            val screenshotBase64 = compressScreenshotToBase64(screenshotBitmap)
            require(screenshotBase64.length in 10..650_000) { "Screenshot size is out of bounds." }

            val displayPhone = userName.trim().ifBlank { PhoneSessionStore.formatPhoneForDisplay(uid) }.take(100)

            val payload = mapOf(
                "userId" to uid,
                "userEmail" to "",
                "userName" to displayPhone,
                "requestedPlan" to requestedPlan.id,
                "amountPkr" to requestedPlan.pricePkr,
                "paymentMethod" to paymentMethod.id,
                "receiverNumber" to paymentMethod.accountNumber,
                "senderNumber" to cleanSender,
                "transactionId" to cleanTid,
                "screenshotBase64" to screenshotBase64,
                "status" to OrderStatus.PENDING.id,
                "adminNote" to "",
                "backupCode" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("paymentOrders").document(orderId).set(payload).await()
            incrementGlobalStat("totalOrders")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath, userId)
            Result.failure(e)
        }
    }

    fun observeUserOrders(userId: String): Flow<List<PaymentOrder>> = flow {
        val uid = requirePhoneUserId(userId)
        val path = "paymentOrders"
        emitAll(
            db.collection("paymentOrders")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path, uid)
                    }
                    throw error
                }
        )
    }

    // --- Backup / Restore Unique 6-Digit Code System ---

    private suspend fun allocateUniqueBackupCodeForUser(userId: String): Pair<String, Boolean> {
        val userSnap = db.collection("users").document(userId).get().await()
        val existingCode = userSnap.getString("backupCode").orEmpty().trim()
        if (existingCode.matches(Regex("^[0-9]{6}$"))) {
            val codeSnap = db.collection("backupCodes").document(existingCode).get().await()
            if (codeSnap.exists() && codeSnap.getString("userId") == userId) {
                return existingCode to true
            }
        }

        repeat(25) {
            val candidate = (100000 + secureRandom.nextInt(900000)).toString()
            val snap = db.collection("backupCodes").document(candidate).get().await()
            if (!snap.exists()) {
                return candidate to false
            }
        }
        throw IllegalStateException("Could not allocate a unique 6-digit backup code. Please retry.")
    }

    /**
     * Restores a PRO/KING account or transfers a paid plan via a unique 6-Digit Backup Code.
     * - When [targetPhoneUserId] is null (called from Login screen), returns and logs into the original userId.
     * - When [targetPhoneUserId] is non-null (called from inside app), restores that PRO/KING plan onto [targetPhoneUserId]
     *   and updates the code ownership so one code belongs to one active user.
     */
    suspend fun restoreByBackupCode(
        rawCode: String,
        targetPhoneUserId: String? = null,
    ): Result<UserProfile> {
        val code = rawCode.trim()
        if (!code.matches(Regex("^[0-9]{6}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid 6-digit Backup Code (e.g. 884739)."))
        }
        val docPath = "backupCodes/$code"
        return try {
            val codeRef = db.collection("backupCodes").document(code)
            val codeSnap = codeRef.get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("Backup Code $code not found."))
            }
            val record = codeSnap.toObject(
                BackupCodeRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("Invalid Backup Code record."))

            val restoredPlan = SubscriptionPlan.fromRaw(record.plan)
            if (restoredPlan == SubscriptionPlan.FREE) {
                return Result.failure(IllegalStateException("This Backup Code has no active PRO/KING plan."))
            }

            val destinationUserId = if (targetPhoneUserId.isNullOrBlank()) {
                record.userId
            } else {
                requirePhoneUserId(targetPhoneUserId)
            }

            // Ensure destination user profile exists first
            val ensured = loginOrCreateByPhone(destinationUserId)
            if (ensured.isFailure) return ensured
            val destProfile = ensured.getOrThrow()

            val batch = db.batch()
            if (destinationUserId != record.userId) {
                batch.update(
                    codeRef,
                    mapOf(
                        "userId" to destinationUserId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.update(
                db.collection("users").document(destinationUserId),
                mapOf(
                    "plan" to restoredPlan.id,
                    "backupCode" to code,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()

            Result.success(
                destProfile.copy(
                    plan = restoredPlan.id,
                    backupCode = code,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath, targetPhoneUserId)
            Result.failure(e)
        }
    }

    // --- Admin Panel Operations ---

    fun verifyAdminPassword(input: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.trim().toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        // SHA-256 of the admin passcode
        return digest == "877246cc2ff7da00e5fd4c6c3e57b528740057ff50f0ed4377ec8558d19931a1"
    }

    fun observeAllOrdersForAdmin(): Flow<List<PaymentOrder>> = flow {
        val path = "paymentOrders"
        emitAll(
            db.collection("paymentOrders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGlobalStats(): Flow<AppStats> = flow {
        val path = "appStats/global"
        emitAll(
            db.collection("appStats").document("global")
                .snapshots()
                .map { snap ->
                    snap.toObject(AppStats::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppStats()
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun approveOrder(order: PaymentOrder): Result<String> {
        val orderPath = "paymentOrders/${order.id}"
        return try {
            val uid = requirePhoneUserId(order.userId)
            val (backupCode, codeAlreadyExistsForUser) = allocateUniqueBackupCodeForUser(uid)

            val batch = db.batch()
            val codeRef = db.collection("backupCodes").document(backupCode)
            val orderRef = db.collection("paymentOrders").document(order.id)
            val userRef = db.collection("users").document(uid)

            if (codeAlreadyExistsForUser) {
                batch.update(
                    codeRef,
                    mapOf(
                        "plan" to order.requestedPlan,
                        "orderId" to order.id,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else {
                batch.set(
                    codeRef,
                    mapOf(
                        "code" to backupCode,
                        "userId" to uid,
                        "plan" to order.requestedPlan,
                        "orderId" to order.id,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            batch.update(
                userRef,
                mapOf(
                    "plan" to order.requestedPlan,
                    "backupCode" to backupCode,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                orderRef,
                mapOf(
                    "status" to OrderStatus.APPROVED.id,
                    "adminNote" to "Approved • Backup Code: $backupCode",
                    "backupCode" to backupCode,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(backupCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, orderPath, order.userId)
            Result.failure(e)
        }
    }

    suspend fun rejectOrder(order: PaymentOrder, reason: String = "Receipt verification failed"): Result<Unit> {
        val orderPath = "paymentOrders/${order.id}"
        return try {
            db.collection("paymentOrders").document(order.id)
                .update(
                    mapOf(
                        "status" to OrderStatus.REJECTED.id,
                        "adminNote" to reason.take(300),
                        "backupCode" to "",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, orderPath, order.userId)
            Result.failure(e)
        }
    }

    private suspend fun incrementGlobalStat(field: String) {
        val statsRef = db.collection("appStats").document("global")
        try {
            val snap = statsRef.get().await()
            if (!snap.exists()) {
                val initMap = mutableMapOf<String, Any>(
                    "totalUsers" to if (field == "totalUsers") 1L else 0L,
                    "totalVideos" to if (field == "totalVideos") 1L else 0L,
                    "totalOrders" to if (field == "totalOrders") 1L else 0L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                statsRef.set(initMap).await()
            } else {
                statsRef.update(
                    mapOf(
                        field to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "appStats/global")
        }
    }

    private fun compressScreenshotToBase64(bitmap: Bitmap): String {
        val maxDim = 720
        val scale = minOf(maxDim.toFloat() / bitmap.width.coerceAtLeast(1), maxDim.toFloat() / bitmap.height.coerceAtLeast(1), 1f)
        val w = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val h = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val resized = Bitmap.createScaledBitmap(bitmap, w, h, true)
        var quality = 75
        var bytes: ByteArray
        do {
            val baos = ByteArrayOutputStream()
            resized.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            bytes = baos.toByteArray()
            quality -= 15
        } while (bytes.size > 380_000 && quality >= 25)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
