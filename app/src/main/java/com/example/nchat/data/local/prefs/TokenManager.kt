package com.example.nchat.data.local.prefs

import android.content.SharedPreferences
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages authentication tokens and XMPP credentials using EncryptedSharedPreferences.
 */
@Singleton
class TokenManager @Inject constructor(
    private val encryptedPrefs: SharedPreferences
) {
    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_XMPP_JID = "xmpp_jid"
        private const val KEY_XMPP_PASSWORD = "xmpp_password"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_AVATAR_URL = "avatar_url"
        private const val KEY_FCM_TOKEN = "fcm_token"
    }

    fun saveToken(token: String) {
        encryptedPrefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }

    fun getToken(): String? {
        return encryptedPrefs.getString(KEY_AUTH_TOKEN, null)
    }

    fun clearToken() {
        encryptedPrefs.edit().remove(KEY_AUTH_TOKEN).apply()
    }

    fun isLoggedIn(): Boolean {
        return getToken() != null
    }

    fun saveXmppCredentials(jid: String, password: String) {
        encryptedPrefs.edit()
            .putString(KEY_XMPP_JID, jid)
            .putString(KEY_XMPP_PASSWORD, password)
            .apply()
    }

    fun getXmppJid(): String? {
        return encryptedPrefs.getString(KEY_XMPP_JID, null)
    }

    fun getXmppPassword(): String? {
        return encryptedPrefs.getString(KEY_XMPP_PASSWORD, null)
    }

    fun saveUserId(userId: String) {
        encryptedPrefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): String? {
        return encryptedPrefs.getString(KEY_USER_ID, null)
    }

    fun saveDisplayName(name: String) {
        encryptedPrefs.edit().putString(KEY_DISPLAY_NAME, name).apply()
    }

    fun getDisplayName(): String? {
        return encryptedPrefs.getString(KEY_DISPLAY_NAME, null)
    }

    fun saveAvatarUrl(url: String) {
        encryptedPrefs.edit().putString(KEY_AVATAR_URL, url).apply()
    }

    fun getAvatarUrl(): String? {
        return encryptedPrefs.getString(KEY_AVATAR_URL, null)
    }

    fun saveFcmToken(token: String) {
        encryptedPrefs.edit().putString(KEY_FCM_TOKEN, token).apply()
    }

    fun getFcmToken(): String? {
        return encryptedPrefs.getString(KEY_FCM_TOKEN, null)
    }

    fun clearAll() {
        encryptedPrefs.edit().clear().apply()
    }
}
