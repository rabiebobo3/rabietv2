package com.rabie.tv2.features.guide

/** Pure guide-feature presentation and location rules; no Android or network dependencies. */
object PrayerPresentationPolicy191 {
    data class City(val name: String, val latitude: Double, val longitude: Double)

    val cities: List<City> = listOf(
        City("الجزائر العاصمة", 36.7538, 3.0588),
        City("سطيف", 36.1911, 5.4137),
        City("وهران", 35.6971, 0.6308),
        City("قسنطينة", 36.365, 6.6147),
        City("عنابة", 36.9, 7.7667),
        City("باتنة", 35.5559, 6.1741),
        City("ورقلة", 31.9527, 5.3335),
        City("بجاية", 36.7509, 5.0567),
        City("تلمسان", 34.8828, 1.315),
        City("بسكرة", 34.8504, 5.7281),
        City("غرداية", 32.4909, 3.6735),
        City("مكة المكرمة", 21.4225, 39.8262),
        City("المدينة المنورة", 24.4686, 39.6142),
    )

    /** Keeps the existing user-facing weather labels and WMO code grouping. */
    fun weatherDescription(code: Int): String = when {
        code in 1..2 -> "صافٍ جزئياً 🌤️"
        code == 3 -> "غائم ☁️"
        code in 45..48 -> "ضباب 🌫️"
        code in 51..67 || code in 80..82 -> "مطر 🌧️"
        code in 71..77 || code in 85..86 -> "ثلج ❄️"
        code in 95..99 -> "عواصف ⛈️"
        else -> "صافٍ ☀️"
    }

    fun hasArabic(text: String?): Boolean = !text.isNullOrEmpty() &&
        text.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.ARABIC }

    /** Returns a known city only when it is within the legacy 30 km matching radius. */
    fun nearestCityName(latitude: Double, longitude: Double): String {
        var nearest: City? = null
        var nearestKm = Double.POSITIVE_INFINITY
        for (city in cities) {
            val dx = city.latitude - latitude
            val dy = (city.longitude - longitude) * kotlin.math.cos(Math.toRadians(latitude))
            val distanceKm = kotlin.math.sqrt(dx * dx + dy * dy) * 111.0
            if (distanceKm < nearestKm) {
                nearest = city
                nearestKm = distanceKm
            }
        }
        return if (nearestKm < 30.0) nearest?.name.orEmpty() else ""
    }
}
