package com.rabie.tv2.domain.catalogue

import org.junit.Assert.*;
import org.junit.Test;

class RegionalGroupOrderTest {
    @Test fun arabicCountriesStayTogether() {
        assertEquals(listOf("AR SPORTS", "DZ NEWS", "DZ SPORT", "EG CINEMA", "FR", "UK"), RegionalGroupOrder.arrange(listOf("FR", "DZ NEWS", "EG CINEMA", "UK", "AR SPORTS", "DZ SPORT")))
    }
    @Test fun flagsAreRecognized() { assertEquals(listOf("🇩🇿 Sport", "France"), RegionalGroupOrder.arrange(listOf("France", "🇩🇿 Sport"))) }
    @Test fun arabicTextIsRecognized() { assertEquals(listOf("قنوات الأطفال", "FR"), RegionalGroupOrder.arrange(listOf("FR", "قنوات الأطفال"))) }
    @Test fun unknownGroupsRemainStable() { assertEquals(listOf("Unclassified B", "Unclassified A"), RegionalGroupOrder.arrange(listOf("Unclassified B", "Unclassified A"))) }
    @Test fun shortCodeMustBeAWholeWord() { assertEquals(listOf("CARTOONS", "OTHER"), RegionalGroupOrder.arrange(listOf("CARTOONS", "OTHER"))) }
    @Test fun labelsAreNeverRewritten() { val labels=listOf("★ DZ | SPORT 4K", "العربية 📺", "UK"); assertEquals(labels.toSet(), RegionalGroupOrder.arrange(labels).toSet()) }
    @Test fun repeatedLabelsNotDropped() { assertEquals(3,RegionalGroupOrder.arrange(listOf("AR", "FR", "AR")).size) }
    @Test fun emptyIsValid() { assertTrue(RegionalGroupOrder.arrange(emptyList()).isEmpty()) }
    @Test fun frenchAndEnglishGroupsAreContiguous() {
        val input = listOf("UK SPORT", "FR CINEMA", "DE NEWS", "FR SPORT", "UK NEWS")
        assertEquals(listOf("FR CINEMA", "FR SPORT", "UK SPORT", "UK NEWS", "DE NEWS"), RegionalGroupOrder.arrange(input))
    }
    @Test fun oldMixedCustomOrderCannotScatterCountriesAgain() {
        val previouslySaved = listOf("FR SPORT", "UK NEWS", "FR CINEMA", "UK SPORT")
        assertEquals(listOf("FR SPORT", "FR CINEMA", "UK NEWS", "UK SPORT"), RegionalGroupOrder.arrange(previouslySaved))
    }
    @Test fun frenchAccentsAndFlagsShareOneBucket() {
        assertEquals(listOf("Français Sport", "🇫🇷 NEWS", "FR|CINEMA", "UK"), RegionalGroupOrder.arrange(listOf("Français Sport", "UK", "🇫🇷 NEWS", "FR|CINEMA")))
    }
    @Test fun classificationIsIdempotentForLargeMixedIndex() {
        val input=(0 until 5000).map { (if(it%2==0) "FR" else "UK")+" CHANNELS "+it }
        val result=RegionalGroupOrder.arrange(input)
        assertEquals(result,RegionalGroupOrder.arrange(result));assertEquals(input.toSet(),result.toSet())
        assertTrue(result.take(2500).all { it.startsWith("FR") })
    }
    @Test fun isoCountriesOutsideOriginalHandwrittenListAreGrouped() {
        val output=RegionalGroupOrder.arrange(listOf("NG SPORT", "FR SPORT", "ZA NEWS", "Nigeria NEWS", "🇫🇷 CINEMA"))
        assertEquals(listOf("FR SPORT", "🇫🇷 CINEMA", "NG SPORT", "Nigeria NEWS", "ZA NEWS"),output)
    }
}
