package com.example.auth

import android.content.Context

object PhoneSessionStore {
    private const val PREFS_NAME = "syed_veo_king_session"
    private const val KEY_PHONE_USER_ID = "logged_in_phone_user_id"

    fun getSavedPhoneUserId(context: Context): String? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PHONE_USER_ID, null)?.trim().orEmpty()
        return raw.takeIf { it.length in 10..15 && it.all(Char::isDigit) }
    }

    fun savePhoneUserId(context: Context, phoneUserId: String) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PHONE_USER_ID, phoneUserId)
            .apply()
    }

    fun clearSession(context: Context) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_PHONE_USER_ID)
            .apply()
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
