package com.rabie.tv2.domain.account

import java.util.Locale

/** Login/session admission decisions; Firebase, tokens, preferences and messages are effects. */
object AccountAdmission191 {
    enum class Rejection { MISSING_PASSWORD, WRONG_PASSWORD, BLOCKED, EXPIRED, PASSWORD_CHANGED }
    fun login(remotePassword: String, supplied: String, blocked: String, expiry: String,
              now: Long = System.currentTimeMillis()): Rejection? = when {
        remotePassword.isEmpty() -> Rejection.MISSING_PASSWORD
        remotePassword != supplied -> Rejection.WRONG_PASSWORD
        blocked(blocked) -> Rejection.BLOCKED
        !SubscriptionExpiry191.active(expiry, now) -> Rejection.EXPIRED
        else -> null
    }
    fun session(remotePassword: String, saved: String, blocked: String, expiry: String,
                now: Long = System.currentTimeMillis()): Rejection? = when {
        blocked(blocked) -> Rejection.BLOCKED
        !SubscriptionExpiry191.active(expiry, now) -> Rejection.EXPIRED
        saved.isNotEmpty() && remotePassword.isNotEmpty() && saved != remotePassword -> Rejection.PASSWORD_CHANGED
        else -> null
    }
    fun blocked(value: String): Boolean = value.lowercase(Locale.US).let { it == "true" || it == "1" }
}
