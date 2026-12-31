package com.rabie.tv2.domain.favorites

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class PersonalLibraryDeletedGroupTest {
    @Test
    fun hiddenGroupMembershipIsOwnedByPersonalLibrary() {
        val library = PersonalLibrary191({ ChannelRecord() }, {}, {})
        val row = ChannelRecord()
        assertEquals(false, library.isGroupDeleted("Hidden"))
        library.hideGroup("Hidden") { mapOf("Hidden" to mutableListOf(row)) }
        assertEquals(true, library.isGroupDeleted("Hidden"))
        assertEquals(true, row.isDeleted)
        assertEquals(listOf(row), library.deletedItems)
    }
}
