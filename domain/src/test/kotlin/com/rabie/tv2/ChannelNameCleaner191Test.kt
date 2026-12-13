package com.rabie.tv2

import com.rabie.tv2.domain.search.ChannelNameCleaner191
import org.junit.Assert.*
import org.junit.Test

class ChannelNameCleaner191Test {
    @Test fun preservesLegacyTrimmingAndLanguageRemoval() {
        val cleaner = ChannelNameCleaner191 { emptyArray() }
        assertEquals("News", cleaner.clean("  ## ARABIC News  "))
        assertEquals("News HD", cleaner.clean("News    HD"))
        assertEquals("", cleaner.clean("   "))
        assertEquals("#", cleaner.clean(" # "))
    }
    @Test fun supportsBothCleanedAndOriginalMappingKeys() {
        val cleaner = ChannelNameCleaner191 { arrayOf("News=>Mapped", "## Sport=>Sports") }
        assertEquals("Mapped", cleaner.clean("# News"))
        assertEquals("Sports", cleaner.clean("## Sport"))
    }
    @Test fun loadsMappingsOnceAndNotForEmptyInput() {
        var reads = 0
        val cleaner = ChannelNameCleaner191 { reads++; emptyArray() }
        assertEquals("", cleaner.clean(" "))
        assertEquals(0, reads)
        cleaner.clean("a"); cleaner.clean("b")
        assertEquals(1, reads)
    }
    @Test fun loaderFailureKeepsOriginalInputAndCanRetry() {
        var reads = 0
        val cleaner = ChannelNameCleaner191 { if (++reads == 1) throw IllegalStateException(); emptyArray() }
        assertEquals(" # News ", cleaner.clean(" # News "))
        assertEquals("News", cleaner.clean(" # News "))
    }
    @Test fun malformedMappingsDoNotOverride() {
        val cleaner = ChannelNameCleaner191 { arrayOf("=>x", "News=>", "bad", "Else=>Other") }
        assertEquals("News", cleaner.clean("News"))
    }
}
