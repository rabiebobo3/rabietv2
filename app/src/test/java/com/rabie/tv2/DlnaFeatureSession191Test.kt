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
        assertNull(first.discovery.begin())
        assertNotNull(second.discovery.begin())
        second.close()
    }
}
