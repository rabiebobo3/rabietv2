package com.rabie.tv2.features.main.ui.MainUi

import com.rabie.tv2.domain.model.ChannelRecord as Ch;
import com.rabie.tv2.R

import com.rabie.tv2.features.main.binding.MainUiScope191

import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import java.io.*;
import java.util.*;
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.toggleFull

// ═══════════════════════════════════════════════════════════════════
// MainUi.kt — الواجهة: التهيئة، الأحداث، اللوحة الجانبية، الشعار العائم، التحميل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.initFloatingPermanent() {
screenViews191.floatingPermanent = findViewById(R.id.floating_permanent);
screenViews191.floatingPermanentTitle = findViewById(R.id.floating_permanent_title);
if (screenViews191.ready_floatingPermanent) {
screenViews191.floatingPermanent.setVisibility(View.VISIBLE);
screenViews191.floatingPermanent.setAlpha(0.6f);
if (screenViews191.ready_floatingPermanentTitle) screenViews191.floatingPermanentTitle.setText(      "Rabie Pro"      );
screenViews191.floatingPermanent.setOnClickListener({ v ->  if (screenViews191.ready_sidePanelFull && screenViews191.sidePanelFull.getVisibility() == View.VISIBLE) hideSidePanelFull(); else showSidePanelFull(); });
screenViews191.floatingPermanent.setFocusable(false);
}
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.updateFloatingPermanent() {
if (screenViews191.ready_floatingPermanentTitle) screenViews191.floatingPermanentTitle.setText(      "Rabie Pro"      );
if (screenViews191.ready_floatingPermanent) { screenViews191.floatingPermanent.setVisibility(View.VISIBLE); screenViews191.floatingPermanent.setAlpha(0.6f); }
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.applyBackground(bgName: String) {
if (!screenViews191.ready_rootLayout) screenViews191.rootLayout = findViewById(R.id.root_layout);
var resId: Int = navigationState191.backgroundMap.get(bgName) ?: 0
if (resId != null) { screenViews191.rootLayout.setBackgroundResource(resId); com.rabie.tv2.core.settings.SettingsFeatureAccess191.write(screenPreferences191.settingsPref, "background", com.rabie.tv2.domain.settings.SettingValue191.Text(bgName)); }
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.startSplashAnimation() {
try {
if (!screenViews191.ready_splash) return
screenViews191.splash.alpha = 1f
screenViews191.splash.findViewById<View>(R.id.splash_logo_card)?.apply { scaleX = 1f; scaleY = 1f }
screenViews191.splash.findViewById<View>(R.id.splash_title)?.apply { alpha = 1f; translationY = 0f }
} catch (_: Exception) {}
}


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.setupSmallPlayerFocus() {
if (!screenViews191.ready_smallPlayerContainer) return;
screenViews191.smallPlayerContainer.setFocusable(true);
screenViews191.smallPlayerContainer.setClickable(true);
screenViews191.smallPlayerContainer.setOnClickListener({ v ->
if (playbackResources191.channelReady) toggleFull(true);
else { Toast.makeText(this,       "اختر قناة أولاً"      , Toast.LENGTH_SHORT).show(); if (screenViews191.ready_rvI) screenViews191.rvI.requestFocus(); }
});
screenViews191.smallPlayerContainer.setOnFocusChangeListener({ v, hasFocus ->
v.animate().scaleX((if (hasFocus) 1.04f else 1f)).scaleY((if (hasFocus) 1.04f else 1f)).setDuration(140).start();
if (screenViews191.ready_smallPlayerFocusHint) screenViews191.smallPlayerFocusHint.setVisibility((if (hasFocus) View.VISIBLE else View.GONE));
});
if (screenViews191.ready_smallPV) { screenViews191.smallPV.setOnClickListener({ v ->  if (playbackResources191.channelReady) toggleFull(true); }); screenViews191.smallPV.setFocusable(false); }
}
