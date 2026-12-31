package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.model.ServerRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AssignedFailoverSelectionPolicy191Test {
    @Test
    fun keepsCurrentServerAndItsPositionWhenAssigned() {
        val first = ServerRecord().apply { id = "first" }
        val current = ServerRecord().apply { id = "current" }
        assertEquals(
            AssignedFailoverSelection191(1, "current", false),
            AssignedFailoverSelectionPolicy191.select(listOf(first, current), "current")
        )
    }

    @Test
    fun selectsFirstAssignedServerWhenCurrentServerIsNotAssigned() {
        val first = ServerRecord().apply { id = "first" }
        val second = ServerRecord().apply { id = "second" }
        assertEquals(
            AssignedFailoverSelection191(0, "first", true),
            AssignedFailoverSelectionPolicy191.select(listOf(first, second), "removed")
        )
    }

    @Test
    fun emptyAssignmentDoesNotRequestSwitch() {
        val selection = AssignedFailoverSelectionPolicy191.select(emptyList(), "current")
        assertEquals(0, selection.index)
        assertEquals(null, selection.selectedServerId)
        assertFalse(selection.shouldSwitch)
    }

    @Test
    fun lastDuplicateActiveIdWinsLikeLegacyLoop() {
        val first = ServerRecord().apply { id = "same" }
        val second = ServerRecord().apply { id = "same" }
        val selection = AssignedFailoverSelectionPolicy191.select(listOf(first, second), "same")
        assertEquals(1, selection.index)
        assertFalse(selection.shouldSwitch)
    }
}
