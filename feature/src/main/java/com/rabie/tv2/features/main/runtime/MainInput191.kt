package com.rabie.tv2.features.main.runtime

import com.rabie.tv2.features.main.binding.MainInput191Scope191
import com.rabie.tv2.features.search.startVoiceSearch

import android.app.Activity.RESULT_OK;
import android.content.Intent;
import android.content.pm.PackageManager.PERMISSION_GRANTED;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import com.rabie.tv2.domain.screen.*;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.catalogue.screen.*
import com.rabie.tv2.features.sources.servers.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.search.*
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.showSettingsMenu

internal class AndroidInputExtras191(private val intent: Intent) : InputExtras191 {
    override fun getStringExtra(key: String) = intent.getStringExtra(key)
    override fun removeExtra(key: String) { intent.removeExtra(key) }
}
internal fun MainInput191Scope191.createInputRouter191(): ScreenInputRouter191 {
val screen = this
return ScreenInputRouter191(object : ScreenInputPort191 {
    override fun getIntent(): InputExtras191 { val current: Intent = screen.intent; return AndroidInputExtras191(current) }
    override var pendingHomeMode: String
        get() = screen.navigationState191.pendingHomeMode
        set(value) { screen.navigationState191.pendingHomeMode = value }
    override var pendingHomeAction: String
        get() = screen.navigationState191.pendingHomeAction
        set(value) { screen.navigationState191.pendingHomeAction = value }
    override val currentMode get() = screen.catalogueScreenState.mode
    override val isInit_edtSearchMain get() = screen.screenViews191.ready_edtSearchMain
    override fun databaseReady() = !screen.catalogueStore191.database.isEmpty()
    override fun setSearch(text: String) { screen.screenViews191.edtSearchMain.setText(text) }
    override fun setMode(mode: String) { screen.setMode(mode) }
    override fun refreshFromHome151(network: Boolean) { screen.refreshFromHome151(network) }
    override fun showSettingsMenu() { screen.showSettingsMenu() }
    override fun showCloudServersDialog() { screen.showCloudServersDialog() }
    override fun postDelayed(delay: Long, action: () -> Unit) { screen.uiTasks191.handler.postDelayed({ action() }, delay) }
    override fun traceNavigation158(event: String) { screen.traceNavigation158(event) }
    override fun error(e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
})
}
internal fun MainInput191Scope191.createInputResults191(): ScreenInputResults191 {
val screen = this
return ScreenInputResults191(object : ScreenResultPort191 {
    override var voiceAutoPlay: Boolean
        get() = screen.searchSession191.voiceAutoPlay
        set(value) { screen.searchSession191.voiceAutoPlay = value }
    override val isInit_edtSearchMain get() = screen.screenViews191.ready_edtSearchMain
    override fun setSearch(text: String) { screen.screenViews191.edtSearchMain.setText(text) }
    override fun normAr(text: String) = screen.searchSession191.normAr(text)
    override fun heard(text: String) { Toast.makeText(screen, "🎙️ " + text, Toast.LENGTH_SHORT).show() }
    override fun startVoiceSearch() { screen.startVoiceSearch() }
    override fun permissionDenied() { Toast.makeText(screen, "⚠️ إذن الميكروفون مرفوض — البحث الصوتي معطل", Toast.LENGTH_LONG).show() }
    override fun error(e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}, RESULT_OK, PERMISSION_GRANTED)
}
internal fun voiceResult191(data: Intent?): VoiceResult191? = data?.let { intent -> object : VoiceResult191 {
    override fun results() = intent.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
} }
