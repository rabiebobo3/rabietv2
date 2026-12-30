package com.rabie.tv2.features.login
import com.rabie.tv2.core.lifecycle.AndroidWindowContext191
import com.rabie.tv2.core.lifecycle.AndroidWindowHost191
/** Explicit read-only Firebase provider; no login fields or whole-screen object are injected. */
class LoginUpdateBinding191(
    host: AndroidWindowHost191,
    val state: LoginUpdateState191,
    private val database: () -> com.google.firebase.database.DatabaseReference?
) : AndroidWindowContext191(host) {
    val db get() = database()
}
