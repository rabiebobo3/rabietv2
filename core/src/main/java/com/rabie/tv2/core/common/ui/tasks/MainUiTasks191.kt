package com.rabie.tv2.core.common.ui.tasks

import android.os.Handler
import android.os.Looper
import com.rabie.tv2.features.main.runtime.*
/** Owns the screen's main-thread queue and stable UI task identities. */
internal class MainUiTasks191(
    hideFloating: () -> Unit,
    private val showFloating: () -> Unit,
    hideZap: () -> Unit,
    hideOverlay: () -> Unit,
    watchPlayback: () -> Unit
) : AutoCloseable {
    val handler = Handler(Looper.getMainLooper())
    private var closed = false
    val hideFloatingTextRunnable = Runnable { if (!closed) hideFloating() }
    val zapHideRun116 = Runnable { if (!closed) hideZap() }
    val hideOverlayRunnable = Runnable { if (!closed) hideOverlay() }
    val liveWatch151 = Runnable { if (!closed) watchPlayback() }
    var loadPctTicker: Runnable? = null
    val floatingTextLoop = object : Runnable {
        override fun run() {
            if (closed) return
            showFloating()
            if (!closed) handler.postDelayed(this, 20 * 60 * 1000L)
        }
    }
    override fun close() {
        closed = true
        handler.removeCallbacksAndMessages(null)
        loadPctTicker = null
    }
}
