package com.rabie.tv2.features.login

import android.content.Context
import android.content.SharedPreferences

/** Single owner of the login/session preference file; the screen never opens it itself. */
internal class LoginPreferences191(context: Context) {
    val store: SharedPreferences = context.getSharedPreferences("fb_session", Context.MODE_PRIVATE)
    fun hasSession(): Boolean = store.getBoolean("logged_in", false)
    fun username(): String = store.getString("username", "") ?: ""
    fun password(): String = store.getString("password", "") ?: ""
    fun sessionToken(): String = store.getString("session_token", "") ?: ""
    fun saveSession(user: String, password: String, token: String) {
        store.edit().putBoolean("logged_in", true).putString("username", user).putString("password", password).putString("session_token", token).apply()
    }
    fun clearSession() = store.edit().clear().apply()
}
