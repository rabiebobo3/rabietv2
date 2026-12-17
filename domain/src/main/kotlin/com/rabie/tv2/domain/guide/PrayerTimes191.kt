package com.rabie.tv2.domain.guide

import java.util.Calendar
import java.util.Locale

/** Local astronomy and formatting only; audio, location and persistence stay in Android adapters. */
object PrayerTimes191 {
    fun compute(lat: Double, lon: Double, cal: Calendar): Array<Double> {
        val dY = cal.get(Calendar.YEAR); val dM = cal.get(Calendar.MONTH) + 1; val dD = cal.get(Calendar.DAY_OF_MONTH)
        var y: Double = if (dM <= 2) (dY - 1).toDouble() else dY.toDouble()
        var m: Double = if (dM <= 2) (dM + 12).toDouble() else dM.toDouble()
        val A = Math.floor(y / 100)
        val B = 2 - A + Math.floor(A / 4)
        val jD: Double = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + dD + B - 1524.5
        val d = jD - 2451545.0
        val g = 357.529 + 0.98560028 * d
        val q = 280.459 + 0.98564736 * d
        val L = q + 1.915 * Math.sin(Math.toRadians(g)) + 0.020 * Math.sin(Math.toRadians(2 * g))
        val e = 23.439 - 0.00000036 * d
        var RA: Double = Math.toDegrees(Math.atan2(Math.cos(Math.toRadians(e)) * Math.sin(Math.toRadians(L)), Math.cos(Math.toRadians(L)))) / 15.0
        while (RA < 0) RA += 24.0
        while (RA >= 24) RA -= 24.0
        val eqT = q / 15.0 - RA
        val decl = Math.toDegrees(Math.asin(Math.sin(Math.toRadians(e)) * Math.sin(Math.toRadians(L))))
        val tzOff = java.util.TimeZone.getDefault().getOffset(cal.getTimeInMillis()).toDouble() / 3600000.0
        val dhuhr = 12.0 + tzOff - lon / 15.0 - eqT
        val Hf: (Double) -> Double = { alphaDeg ->
            val cosH = (Math.sin(Math.toRadians(alphaDeg)) - Math.sin(Math.toRadians(decl)) * Math.sin(Math.toRadians(lat))) / (Math.cos(Math.toRadians(decl)) * Math.cos(Math.toRadians(lat)))
            if (cosH < -1 || cosH > 1) Double.NaN else Math.toDegrees(Math.acos(cosH)) / 15.0
        }
        val fajr = dhuhr - Hf(-18.0)
        val sunrise = dhuhr - Hf(-0.833)
        val sunset = dhuhr + Hf(-0.833)
        val asrAlt: Double = Math.toDegrees(Math.atan(1.0 / (1.0 + Math.tan(Math.abs(Math.toRadians(lat - decl))))))
        val asr = dhuhr + Hf(asrAlt)
        val isha = dhuhr + Hf(-17.0)
        return arrayOf(fajr, sunrise, dhuhr, asr, sunset, isha)
    }
    fun raa(x: Double): Double { var v = x; while (v < 0) v += 24.0; while (v >= 24) v -= 24.0; return v }

    fun fmt(t: Double): String {
        if (t.isNaN()) return "--:--"
        var h = Math.floor(raa(t)).toInt(); var mn = Math.round((raa(t) - h) * 60).toInt()
        if (mn >= 60) { mn -= 60; h += 1 }
        if (h >= 24) h -= 24
        return String.format(Locale.US, "%02d:%02d", h, mn)
    }

    fun toMin(t: Double): Int { if (t.isNaN()) return -1; var h = Math.floor(raa(t)).toInt(); var mn = Math.round((raa(t) - h) * 60).toInt(); if (mn >= 60) { mn -= 60; h += 1 }; return h * 60 + mn }

}
