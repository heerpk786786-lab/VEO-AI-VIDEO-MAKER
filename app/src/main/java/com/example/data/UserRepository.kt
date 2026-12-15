package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.AppStats
import com.example.model.GeneratedVideoRecord
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.PaymentOrder
import com.example.model.SubscriptionPlan
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class UserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun ensureUserProfile(userId: String, displayName: String, email: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val today = todayDateKey()
            val safeName = displayName.trim().ifBlank { "Royal Creator" }.take(100)
            val safeEmail = email.trim().take(150)

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "plan" to SubscriptionPlan.FREE.id,
                    "dailyQuotaDate" to today,
                    "dailyVideosUsed" to 0L,
                    "totalVideosGenerated" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userRef.set(payload).await()
                incrementGlobalStat("totalUsers")
            } else {
                val currentQuotaDate = snap.getString("dailyQuotaDate").orEmpty()
                if (currentQuotaDate != today) {
                    userRef.update(
                        mapOf(
                            "dailyQuotaDate" to today,
                            "dailyVideosUsed" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserProfile(id = uid, userId = uid, dailyQuotaDate = todayDateKey())
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyVideos(userId: String): Flow<List<GeneratedVideoRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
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
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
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
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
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
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVideo(userId: String, videoId: String, localFilePath: String): Result<Unit> {
        val docPath = "users/$userId/videos/$videoId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            db.collection("users").document(uid).collection("videos").document(videoId).delete().await()
            if (localFilePath.isNotBlank()) {
                try { File(localFilePath).delete() } catch (_: Exception) {}
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitPaymentOrder(
        userId: String,
        userName: String,
        userEmail: String,
        requestedPlan: SubscriptionPlan,
        paymentMethod: PaymentMethod,
        senderNumber: String,
        transactionId: String,
        screenshotBitmap: Bitmap,
    ): Result<Unit> {
        val orderId = "ord_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val docPath = "paymentOrders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(requestedPlan == SubscriptionPlan.PRO || requestedPlan == SubscriptionPlan.KING) {
                "Only PRO or KING plans can be purchased."
            }
            val cleanSender = senderNumber.trim()
            val cleanTid = transactionId.trim()
            require(cleanSender.length in 7..20) { "Enter a valid sender mobile number (7-20 digits)." }
            require(cleanTid.length in 3..64) { "Enter a valid Transaction / Order ID from SMS." }

            val screenshotBase64 = compressScreenshotToBase64(screenshotBitmap)
            require(screenshotBase64.length in 10..650_000) { "Screenshot size is out of bounds." }

            val payload = mapOf(
                "userId" to uid,
                "userEmail" to userEmail.trim().take(150),
                "userName" to userName.trim().ifBlank { "User" }.take(100),
                "requestedPlan" to requestedPlan.id,
                "amountPkr" to requestedPlan.pricePkr,
                "paymentMethod" to paymentMethod.id,
                "receiverNumber" to paymentMethod.accountNumber,
                "senderNumber" to cleanSender,
                "transactionId" to cleanTid,
                "screenshotBase64" to screenshotBase64,
                "status" to OrderStatus.PENDING.id,
                "adminNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("paymentOrders").document(orderId).set(payload).await()
            incrementGlobalStat("totalOrders")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserOrders(userId: String): Flow<List<PaymentOrder>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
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
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- Admin Panel Operations ---

    fun verifyAdminPassword(input: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.trim().toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        // SHA-256 of the admin passcode
        return digest == "877246cc2ff7da00e5fd4c6c3e57b528740057ff50f0ed4377ec8558d19931a1"
    }

    suspend fun checkIsFirestoreAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals("heerpk786786@gmail.com", ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    fun observeAllOrdersForAdmin(): Flow<List<PaymentOrder>> = flow {
        val uid = requireUserId()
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
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGlobalStats(): Flow<AppStats> = flow {
        val uid = requireUserId()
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
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun approveOrder(order: PaymentOrder): Result<Unit> {
        val orderPath = "paymentOrders/${order.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            val orderRef = db.collection("paymentOrders").document(order.id)
            val userRef = db.collection("users").document(order.userId)
            batch.update(
                orderRef,
                mapOf(
                    "status" to OrderStatus.APPROVED.id,
                    "adminNote" to "Approved by Admin",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "plan" to order.requestedPlan,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, orderPath)
            Result.failure(e)
        }
    }

    suspend fun rejectOrder(order: PaymentOrder, reason: String = "Receipt verification failed"): Result<Unit> {
        val orderPath = "paymentOrders/${order.id}"
        return try {
            requireUserId()
            db.collection("paymentOrders").document(order.id)
                .update(
                    mapOf(
                        "status" to OrderStatus.REJECTED.id,
                        "adminNote" to reason.take(300),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, orderPath)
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
