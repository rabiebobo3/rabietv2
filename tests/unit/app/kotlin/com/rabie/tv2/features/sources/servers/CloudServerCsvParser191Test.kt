package com.rabie.tv2.features.sources.servers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudServerCsvParser191Test {
    @Test fun parsesQuotedCommasAndEscapedQuotes() {
        val rows = CloudServerCsvParser191.parse("name,type,host,mac\n\"News, Plus\",m3u,https://example.test/list,\n\"Box \"\"A\"\"\",mac,https://portal.test,aa:bb")
        assertEquals(2, rows.size)
        assertEquals("News, Plus", rows[0].name)
        assertEquals("Box \"A\"", rows[1].name)
    }

    @Test fun supportsNewlinesInsideQuotedFieldsAndCrLf() {
        val rows = CloudServerCsvParser191.parse("name,type,host,mac\r\n\"News\nInternational\",m3u,https://example.test/list,\r\n")
        assertEquals(1, rows.size)
        assertEquals("News\nInternational", rows.single().name)
    }

    @Test fun skipsHeaderOnlyMalformedAndBlankRows() {
        assertTrue(CloudServerCsvParser191.parse("name,type,host\n").isEmpty())
        val rows = CloudServerCsvParser191.parse("name,type,host\n,xtream,https://x\nGood,m3u,https://ok\nshort,row\n")
        assertEquals(listOf("Good"), rows.map { it.name })
    }

    @Test fun stripsBomAndKeepsOptionalMacEmpty() {
        val rows = CloudServerCsvParser191.parse("\uFEFFname,type,host\nGood,m3u,https://ok\n")
        assertEquals("", rows.single().mac)
    }
}
