package com.example.dacs3.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("DACS3Prefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_TOKEN   = "auth_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_NAME    = "user_name"
        const val KEY_EMAIL   = "user_email"
        const val KEY_ROLE    = "user_role"
        const val KEY_AVATAR  = "user_avatar"
    }

    fun saveSession(
        token: String,
        userId: Int,
        name: String,
        email: String,
        role: String,
        avatar: String?
    ) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putInt(KEY_USER_ID, userId)
            putString(KEY_NAME, name)
            putString(KEY_EMAIL, email)
            putString(KEY_ROLE, role)
            putString(KEY_AVATAR, avatar)
            apply()
        }
    }

    fun getToken(): String?  = prefs.getString(KEY_TOKEN, null)
    fun getUserId(): Int     = prefs.getInt(KEY_USER_ID, -1)
    fun getUserName(): String? = prefs.getString(KEY_NAME, null)
    fun getUserEmail(): String? = prefs.getString(KEY_EMAIL, null)
    fun getUserRole(): String? = prefs.getString(KEY_ROLE, null)
    fun isLoggedIn(): Boolean = getToken() != null

    fun clearSession() = prefs.edit().clear().apply()
}