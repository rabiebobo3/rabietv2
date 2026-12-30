package com.rabie.tv2.features.home

import android.content.Context
import java.util.Calendar

/** Narrow Home-facing Guide capability; the App composition layer supplies the Guide implementation. */
interface HomePrayerAccess191 {
    val names: Array<String>
    val cities: Array<Array<String>>
    val weatherTemperature: String
    val weatherDescription: String

    fun downloadAdhan(context: Context)
    fun autoLocate(context: Context): Boolean
    fun checkAndTrigger(context: Context)
    fun getLat(context: Context): Double
    fun getLon(context: Context): Double
    fun getCity(context: Context): String
    fun setCity(context: Context, name: String, latitude: String, longitude: String)
    fun compute(latitude: Double, longitude: Double, calendar: Calendar): Array<Double>
    fun raa(value: Double): Double
    fun fmt(value: Double): String
    fun hasArabic(value: String): Boolean
    fun smartLocate(context: Context, onDone: (Boolean, String) -> Unit)
    fun fetchWeather(context: Context, onDone: Runnable)
    fun fetchMatches(onDone: (String) -> Unit)
}
