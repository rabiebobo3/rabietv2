package com.rabie.tv2

import com.rabie.tv2.features.dlna.session.DlnaFeatureSession191
import org.junit.Assert.*
import org.junit.Test

class DlnaFeatureSession191Test {
    @Test fun discoveryAndControlLifetimeArePerScreen() {
        val first = DlnaFeatureSession191 {}
        val second = DlnaFeatureSession191 {}
        assertNotSame(first.control, second.control)
        assertNotSame(first.discovery, second.discovery)
        val command = first.control.beginCommand()
        first.close()
        assertFalse(first.control.isCurrentCommand(command))
        assertTrue(first.control.isClosed())
        val retiredCommand = first.control.beginCommand()
        assertEquals(-1, first.control.post(retiredCommand, "http://127.0.0.1/control", "Play", "<x/>"))
        assertNull(first.discovery.begin())
        assertNotNull(second.discovery.begin())
        second.close()
    }
}
