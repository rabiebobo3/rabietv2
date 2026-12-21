package com.rabie.tv2.features.updates
import com.rabie.tv2.core.lifecycle.AndroidWindowContext191
import com.rabie.tv2.core.lifecycle.AndroidWindowHost191
import com.rabie.tv2.features.main.runtime.*
/** An update binding can only access update state and Android capabilities. */
internal class HomeUpdateBinding191(host: AndroidWindowHost191, internal val state: HomeUpdateState191) : AndroidWindowContext191(host)

/** Explicit read-only Firebase provider; no login fields or whole-screen object are injected. */
internal class LoginUpdateBinding191(
    host: AndroidWindowHost191,
    internal val state: LoginUpdateState191,
    private val database: () -> com.google.firebase.database.DatabaseReference?
) : AndroidWindowContext191(host) {
    internal val db get() = database()
}
