package com.rabie.tv2.features.guide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerPresentationPolicy191Test {
    @Test fun mapsWeatherCodesToExistingArabicLabels() {
        assertEquals("صافٍ ☀️", PrayerPresentationPolicy191.weatherDescription(0))
        assertEquals("صافٍ جزئياً 🌤️", PrayerPresentationPolicy191.weatherDescription(2))
        assertEquals("غائم ☁️", PrayerPresentationPolicy191.weatherDescription(3))
        assertEquals("ضباب 🌫️", PrayerPresentationPolicy191.weatherDescription(45))
        assertEquals("مطر 🌧️", PrayerPresentationPolicy191.weatherDescription(67))
        assertEquals("مطر 🌧️", PrayerPresentationPolicy191.weatherDescription(82))
        assertEquals("ثلج ❄️", PrayerPresentationPolicy191.weatherDescription(86))
        assertEquals("عواصف ⛈️", PrayerPresentationPolicy191.weatherDescription(99))
    }

    @Test fun recognizesArabicAndRejectsLatinOrEmptyNames() {
        assertTrue(PrayerPresentationPolicy191.hasArabic("بجاية"))
        assertFalse(PrayerPresentationPolicy191.hasArabic("Bejaia"))
        assertFalse(PrayerPresentationPolicy191.hasArabic(""))
        assertFalse(PrayerPresentationPolicy191.hasArabic(null))
    }

    @Test fun matchesClosestCityOnlyInsideLegacyRadius() {
        assertEquals("بجاية", PrayerPresentationPolicy191.nearestCityName(36.7509, 5.0567))
        assertEquals("", PrayerPresentationPolicy191.nearestCityName(0.0, 0.0))
    }

    @Test fun cityPickerOrderAndCoordinatesRemainStable() {
        assertEquals(13, PrayerPresentationPolicy191.cities.size)
        assertEquals("الجزائر العاصمة", PrayerPresentationPolicy191.cities.first().name)
        assertEquals(36.7509, PrayerPresentationPolicy191.cities[7].latitude, 0.000001)
        assertEquals(5.0567, PrayerPresentationPolicy191.cities[7].longitude, 0.000001)
    }
}
