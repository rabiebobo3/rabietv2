package com.rabie.tv2.di.composition.home

import android.content.Intent
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.lifecycle.AndroidScreenHost191
import com.rabie.tv2.data.repositories.home.HomeBackgroundRepository191
import com.rabie.tv2.features.home.HomeBackgroundAccess191
import com.rabie.tv2.features.home.HomeMainNavigator191
import com.rabie.tv2.features.home.HomePresentation191
import com.rabie.tv2.features.home.HomePrayerAccess191
import com.rabie.tv2.features.guide.PrayerManager
import com.rabie.tv2.features.main.MainActivity
import java.io.File

/** App-level adapter assembly for the Home feature's background file/network capability. */
internal object HomeScreenComposition191 {
    private const val BACKGROUND_ENDPOINT =
        "https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/rabie_tv2/assets/bg_"

    fun create(host: AndroidScreenHost191, filesDir: File): HomePresentation191 {
        val repository = HomeBackgroundRepository191(filesDir, BACKGROUND_ENDPOINT) { error -> Diag.swallowed(error) }
        val access = object : HomeBackgroundAccess191 {
            override fun file(index: Int) = repository.file(index)
            override fun download(onChanged: () -> Unit) = repository.download(onChanged)
        }
        val mainNavigator = HomeMainNavigator191 { request ->
            val intent = Intent(host.context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            request.mode?.let { intent.putExtra("home_mode", it) }
            request.action?.let { intent.putExtra("home_action", it) }
            request.autoSearch?.let { intent.putExtra("auto_search", it) }
            host.context.startActivity(intent)
        }
        val prayerAccess = object : HomePrayerAccess191 {
            override val names get() = PrayerManager.NAMES
            override val cities get() = PrayerManager.CITIES
            override val weatherTemperature get() = PrayerManager.wTemp
            override val weatherDescription get() = PrayerManager.wDesc
            override fun downloadAdhan(context: android.content.Context) = PrayerManager.downloadAdhan(context)
            override fun autoLocate(context: android.content.Context) = PrayerManager.autoLocate(context)
            override fun checkAndTrigger(context: android.content.Context) = PrayerManager.checkAndTrigger(context)
            override fun getLat(context: android.content.Context) = PrayerManager.getLat(context)
            override fun getLon(context: android.content.Context) = PrayerManager.getLon(context)
            override fun getCity(context: android.content.Context) = PrayerManager.getCity(context)
            override fun setCity(context: android.content.Context, name: String, latitude: String, longitude: String) =
                PrayerManager.setCity(context, name, latitude, longitude)
            override fun compute(latitude: Double, longitude: Double, calendar: java.util.Calendar) =
                PrayerManager.compute(latitude, longitude, calendar)
            override fun raa(value: Double) = PrayerManager.raa(value)
            override fun fmt(value: Double) = PrayerManager.fmt(value)
            override fun hasArabic(value: String) = PrayerManager.hasArabic(value)
            override fun smartLocate(context: android.content.Context, onDone: (Boolean, String) -> Unit) =
                PrayerManager.smartLocate(context, onDone)
            override fun fetchWeather(context: android.content.Context, onDone: Runnable) =
                PrayerManager.fetchWeather(context, onDone)
            override fun fetchMatches(onDone: (String) -> Unit) = PrayerManager.fetchMatches(onDone)
        }
        return HomePresentation191(host, access, prayerAccess, mainNavigator)
    }
}
