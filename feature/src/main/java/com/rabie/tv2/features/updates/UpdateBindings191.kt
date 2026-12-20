package com.rabie.tv2.features.updates
import com.rabie.tv2.core.common.ui.AndroidWindowContext191
import com.rabie.tv2.core.common.ui.AndroidWindowHost191
import com.rabie.tv2.features.main.runtime.*
/** Continuations are update-flow events, not nested types owned by the login Activity. */
internal fun interface LoginContinuation191 { fun run() }

internal class HomeUpdateState191 {
    var updateCheckedThisOpen = false
    var homePendingApk: java.io.File? = null
}

internal class LoginUpdateState191 {
    var pendingInstallFile: java.io.File? = null
    var pendingNext: LoginContinuation191? = null
    var urlExternal = ""
}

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
