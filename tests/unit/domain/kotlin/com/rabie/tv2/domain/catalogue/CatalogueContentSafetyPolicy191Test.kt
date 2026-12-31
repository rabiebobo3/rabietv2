package com.rabie.tv2.domain.catalogue

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueContentSafetyPolicy191Test {
    @Test
    fun sharedGroupTermsAreCaseInsensitiveForBothLegacySurfaces() {
        for (name in listOf("XXX Cinema", "ADULT", "porn", "Sex", "18+", "+18", "للكبار")) {
            assertTrue(name, CatalogueContentSafetyPolicy191.isAdultGroupName(name, includeArabicKeyword = false))
            assertTrue(name, CatalogueContentSafetyPolicy191.isAdultGroupName(name, includeArabicKeyword = true))
        }
        assertFalse(CatalogueContentSafetyPolicy191.isAdultGroupName("Sports", includeArabicKeyword = false))
    }

    @Test
    fun arabicGroupKeywordRemainsSpecificToTheBrowseProjectionLegacyPath() {
        assertFalse(CatalogueContentSafetyPolicy191.isAdultGroupName("اباحي", includeArabicKeyword = false))
        assertTrue(CatalogueContentSafetyPolicy191.isAdultGroupName("اباحي", includeArabicKeyword = true))
    }

    @Test
    fun contentClassifierChecksNameAndGroupWithTheLegacyKeywordSet() {
        for (name in listOf("XXX", "ADULT", "porn", "Sex", "18+", "+18", "للكبار", "اباحي", "جنسي")) {
            assertTrue(name, CatalogueContentSafetyPolicy191.isAdultContent(name, null))
        }
        assertTrue(CatalogueContentSafetyPolicy191.isAdultContent("News", "محتوى جنسي"))
        assertFalse(CatalogueContentSafetyPolicy191.isAdultContent("News", "Sports"))
        assertFalse(CatalogueContentSafetyPolicy191.isAdultContent(null, null))
    }
}
