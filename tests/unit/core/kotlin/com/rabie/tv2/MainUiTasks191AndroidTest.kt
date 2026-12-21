package com.rabie.tv2
import com.rabie.tv2.core.common.ui.tasks.MainUiTasks191

import android.os.Looper
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import java.time.Duration
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
@LooperMode(LooperMode.Mode.PAUSED)
class MainUiTasks191AndroidTest {
    @Test fun closingScopeCancelsQueuedWork() {
        var calls = 0
        val owner = MainUiTasks191({ calls++ }, {}, {}, {}, {})
        owner.handler.postDelayed(owner.hideFloatingTextRunnable, 20L)
        owner.close()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40L))
        assertEquals(0, calls)
    }
    @Test fun closedStableTasksCannotRunAgain() {
        var calls = 0
        val owner = MainUiTasks191({ calls++ }, { calls++ }, { calls++ }, { calls++ }, { calls++ })
        owner.close(); owner.close()
        owner.hideFloatingTextRunnable.run(); owner.floatingTextLoop.run()
        owner.zapHideRun116.run(); owner.hideOverlayRunnable.run(); owner.liveWatch151.run()
        assertEquals(0, calls)
    }
    @Test fun floatingLoopStopsReschedulingAfterClose() {
        var calls = 0
        val owner = MainUiTasks191({}, { calls++ }, {}, {}, {})
        owner.floatingTextLoop.run()
        assertEquals(1, calls)
        owner.close()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMinutes(21L))
        assertEquals(1, calls)
    }
    @Test fun closingScopeReleasesTickerAndPreservesTaskIdentity() {
        val owner = MainUiTasks191({}, {}, {}, {}, {})
        assertSame(owner.liveWatch151, owner.liveWatch151)
        owner.loadPctTicker = Runnable {}
        owner.close()
        assertNull(owner.loadPctTicker)
    }
}
