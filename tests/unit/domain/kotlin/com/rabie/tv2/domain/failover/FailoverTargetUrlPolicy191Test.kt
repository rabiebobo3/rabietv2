package com.rabie.tv2.domain.failover

import com.rabie.tv2.domain.model.ServerRecord
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class FailoverTargetUrlPolicy191Test {
    @Test
    fun onlyUrlLessMacTargetsCanRestoreTheirMatchingStoredServer() {
        val stored = ServerRecord().apply { id = "backup"; url = "http://portal.invalid" }
        val target = ServerRecord().apply { id = "backup"; mac = "00:11:22:33:44:55" }

        assertSame(stored, FailoverTargetUrlPolicy191.matchingBackup(target, listOf(stored)))
        assertNull(FailoverTargetUrlPolicy191.matchingBackup(target, emptyList()))
    }

    @Test
    fun explicitUrlOrMissingMacDoesNotReplaceTargetUrl() {
        val stored = ServerRecord().apply { id = "backup"; url = "http://portal.invalid" }
        val withUrl = ServerRecord().apply { id = "backup"; url = "http://explicit.invalid"; mac = "00:11" }
        val withoutMac = ServerRecord().apply { id = "backup"; mac = " " }

        assertNull(FailoverTargetUrlPolicy191.matchingBackup(withUrl, listOf(stored)))
        assertNull(FailoverTargetUrlPolicy191.matchingBackup(withoutMac, listOf(stored)))
    }
}
