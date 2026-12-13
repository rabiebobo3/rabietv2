package com.rabie.tv2.features.cast.ui

import android.content.Context;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.SessionManagerListener;
import com.rabie.tv2.domain.screen.SessionLifecycle191;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.domain.account.*

/** SDK adapter; owns registration, session and cached flags, never owns the screen. */
internal class CastSessionOwner191 {
    private val lifecycle = SessionLifecycle191<CastSession>()
    lateinit var context: CastContext
        private set
    val contextReady get() = this::context.isInitialized
    val listenerReady get() = lifecycle.registered
    var session: CastSession?
        get() = lifecycle.session
        set(value) { lifecycle.refresh(value, lifecycle.connected) }
    var casting: Boolean
        get() = lifecycle.connected
        set(value) { lifecycle.refresh(lifecycle.session, value) }

    fun initialize(platformContext: Context, connected: () -> Unit, ended: () -> Unit) {
        context = CastContext.getSharedInstance(platformContext)
        val manager = context.sessionManager
        lifecycle.attach { lease ->
            val listener = object : SessionManagerListener<CastSession> {
                override fun onSessionStarting(session: CastSession) {}
                override fun onSessionStarted(session: CastSession, id: String) { lifecycle.accept(lease, session, true, connected) }
                override fun onSessionStartFailed(session: CastSession, error: Int) { lifecycle.accept(lease, lifecycle.session, false) }
                override fun onSessionEnding(session: CastSession) {}
                override fun onSessionEnded(session: CastSession, error: Int) { lifecycle.accept(lease, null, false, ended) }
                override fun onSessionResuming(session: CastSession, id: String) {}
                override fun onSessionResumed(session: CastSession, suspended: Boolean) { lifecycle.accept(lease, session, true) }
                override fun onSessionResumeFailed(session: CastSession, error: Int) {}
                override fun onSessionSuspended(session: CastSession, reason: Int) { lifecycle.accept(lease, lifecycle.session, false) }
            }
            manager.addSessionManagerListener(listener, CastSession::class.java)
            val unregister: () -> Unit = { manager.removeSessionManagerListener(listener, CastSession::class.java) }
            unregister
        }
        val current = manager.currentCastSession
        lifecycle.refresh(current, current?.isConnected == true)
    }
    fun active(platformContext: Context): CastSession? {
        val current = CastContext.getSharedInstance(platformContext).sessionManager.currentCastSession
        lifecycle.refresh(current, current?.isConnected == true)
        return if (lifecycle.connected) lifecycle.session else null
    }
    fun close() {
        try { lifecycle.close() }
        catch (error: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(error) }
    }
}
