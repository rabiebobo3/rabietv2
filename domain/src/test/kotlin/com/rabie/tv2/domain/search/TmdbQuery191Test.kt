package com.rabie.tv2.domain.search

import org.junit.Assert.*
import org.junit.Test

class TmdbQuery191Test {
    @Test fun arabicLettersAreKeptAndPercentEncodedAsUtf8() {
        assertEquals("فيلم", TmdbQuery191.sanitize("فيلم"))
        assertEquals("%D9%81%D9%8A%D9%84%D9%85", TmdbQuery191.encoded("فيلم"))
    }
    @Test fun punctuationBecomesASpaceAndSpacesAreCollapsed() {
        assertEquals("Spider Man 2", TmdbQuery191.sanitize("Spider-Man: (2)"))
        assertEquals("Spider+Man+2", TmdbQuery191.encoded("Spider-Man: (2)"))
    }
    @Test fun regexMetacharactersAndBracketsNeverThrow() {
        assertEquals("a b", TmdbQuery191.sanitize("a[b"))
        assertEquals("", TmdbQuery191.encoded("[]{}()*+?\\"))
    }
    @Test fun nullOrBlankYieldsEmptyQuery() { assertEquals("", TmdbQuery191.encoded(null)); assertEquals("", TmdbQuery191.encoded("   ")) }
    @Test fun mixedArabicAndLatinKeepsBoth() { assertEquals("Avatar أفاتار 2", TmdbQuery191.sanitize("Avatar | أفاتار 2")) }
}
