package com.example.auth

import android.content.Context
import com.example.model.SubscriptionPlan
import com.example.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PhoneSessionStore {
    private const val PREFS_NAME = "syed_veo_king_session"
    private const val KEY_PHONE_USER_ID = "logged_in_phone_user_id"

    fun getSavedPhoneUserId(context: Context): String? {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_PHONE_USER_ID, null)?.trim().orEmpty()
            raw.takeIf { it.length in 10..15 && it.all(Char::isDigit) }
        } catch (_: Throwable) {
            null
        }
    }

    fun savePhoneUserId(context: Context, phoneUserId: String) {
        try {
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_PHONE_USER_ID, phoneUserId)
                .apply()
        } catch (_: Throwable) {}
    }

    fun clearSession(context: Context) {
        try {
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_PHONE_USER_ID)
                .apply()
        } catch (_: Throwable) {}
    }

    fun saveCachedProfile(context: Context, profile: UserProfile) {
        try {
            val uid = profile.userId.ifBlank { profile.id }
            if (uid.isBlank()) return
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("plan_$uid", profile.plan)
                .putString("backup_$uid", profile.backupCode)
                .putString("quota_date_$uid", profile.dailyQuotaDate)
                .putLong("quota_used_$uid", profile.dailyVideosUsed)
                .putLong("total_videos_$uid", profile.totalVideosGenerated)
                .apply()
        } catch (_: Throwable) {}
    }

    fun getCachedProfile(context: Context, phoneUserId: String): UserProfile {
        val formatted = formatPhoneForDisplay(phoneUserId)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val plan = prefs.getString("plan_$phoneUserId", SubscriptionPlan.FREE.id) ?: SubscriptionPlan.FREE.id
            val backup = prefs.getString("backup_$phoneUserId", "").orEmpty()
            val qDate = prefs.getString("quota_date_$phoneUserId", today) ?: today
            val qUsed = if (qDate == today) prefs.getLong("quota_used_$phoneUserId", 0L) else 0L
            val total = prefs.getLong("total_videos_$phoneUserId", 0L)
            UserProfile(
                id = phoneUserId,
                userId = phoneUserId,
                phoneNumber = formatted,
                displayName = formatted,
                plan = plan,
                backupCode = backup,
                dailyQuotaDate = today,
                dailyVideosUsed = qUsed,
                totalVideosGenerated = total,
            )
        } catch (_: Throwable) {
            UserProfile(
                id = phoneUserId,
                userId = phoneUserId,
                phoneNumber = formatted,
                displayName = formatted,
                dailyQuotaDate = today,
            )
        }
    }

    /**
     * Normalizes formats like "0300-1234567", "+92 300 1234567", "0300 1234567" -> "03001234567".
     */
    fun normalizePhoneUserId(rawInput: String): String {
        val digits = rawInput.filter { it.isDigit() }
        val normalized = when {
            digits.startsWith("0092") && digits.length >= 14 -> "0" + digits.drop(4)
            digits.startsWith("92") && digits.length == 12 -> "0" + digits.drop(2)
            digits.length == 10 && digits.startsWith("3") -> "0$digits"
            else -> digits
        }
        return normalized
    }

    fun isValidPhoneUserId(normalizedId: String): Boolean {
        return normalizedId.length in 10..15 && normalizedId.all { it.isDigit() }
    }

    fun formatPhoneForDisplay(phoneUserId: String): String {
        return if (phoneUserId.length == 11 && phoneUserId.startsWith("03")) {
            "${phoneUserId.substring(0, 4)}-${phoneUserId.substring(4)}"
        } else {
            phoneUserId
        }
    }
}
