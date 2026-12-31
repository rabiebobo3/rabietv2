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
import com.rabie.tv2.features.main.MainActivity
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

// ═══════════════════════════════════════════════════════════════════
// MainUi.kt — الواجهة: التهيئة، الأحداث، اللوحة الجانبية، الشعار العائم، التحميل
// (دوال امتداد على MainActivity: نُقلت حرفياً من MainActivity.kt بلا تغيير في المنطق)
// ═══════════════════════════════════════════════════════════════════


@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
internal fun MainUiScope191.initializeUI() {
screenViews191.splash = findViewById(R.id.splash_screen);
screenViews191.mainUI = findViewById(R.id.main_ui_container);
screenViews191.leftSide = findViewById(R.id.left_side_container);
screenViews191.fullChLogo = findViewById(R.id.full_ch_logo);
screenViews191.tFullChName = findViewById(R.id.full_ch_name);
screenViews191.tFullDesc = findViewById(R.id.full_ch_desc);
screenViews191.fullFavBtn = findViewById(R.id.full_fav_btn);
screenViews191.smallPV = findViewById(R.id.small_player);
try { screenViews191.smallPV.setKeepContentOnPlayerReset(false); screenViews191.smallPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
screenViews191.catLoadOverlay = findViewById(R.id.cat_loading_overlay);
try { var btT: android.widget.TextView = findViewById(R.id.btn_tools); if (btT != null) btT.setOnClickListener({ v -> try { showToolsDialog() } catch (eTT: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eTT) } }) } catch (eBT: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eBT) }
try { var btQ: android.widget.TextView = findViewById(R.id.btn_quality); if (btQ != null) btQ.setOnClickListener({ v -> try { showQualityDialog() } catch (eTQ: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eTQ) } }) } catch (eBQ: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eBQ) }
buildToolsButton();
try { smartPlayback191.dataSaver = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readBoolean(screenPreferences191.settingsPref, "data_saver", false); if (smartPlayback191.dataSaver) smartPlayback191.smartQLevel = 3 } catch (eDS: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eDS) }
try { smartPlayback191.userQ = com.rabie.tv2.core.settings.SettingsFeatureAccess191.readInt(screenPreferences191.settingsPref, "user_q", -1); if (smartPlayback191.userQ >= 0) smartPlayback191.smartQLevel = smartPlayback191.userQ } catch (eUQ: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(eUQ) }
screenViews191.catLoadLabel = findViewById(R.id.txt_cat_load_label); screenViews191.catLoadPct = findViewById(R.id.txt_cat_load_pct); screenViews191.catLoadBar = findViewById(R.id.bar_cat_load); if (screenViews191.ready_catLoadOverlay) screenViews191.catLoadOverlay.setVisibility(View.GONE);
screenViews191.fullPV = findViewById(R.id.full_player); screenViews191.fullPV.setPlayer(null);
try { screenViews191.fullPV.setKeepContentOnPlayerReset(false); screenViews191.fullPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
try { screenViews191.smallPV.setKeepContentOnPlayerReset(false); screenViews191.smallPV.setShutterBackgroundColor(android.graphics.Color.BLACK); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
screenViews191.fullCont = findViewById(R.id.full_container);
screenViews191.overlay = findViewById(R.id.overlay_full);
screenViews191.tTime = findViewById(R.id.txt_time);
screenViews191.seekBar = findViewById(R.id.full_seekbar);
screenViews191.vodControls = findViewById(R.id.vod_controls);
screenViews191.ps = findViewById(R.id.loading_s);
screenViews191.pf = findViewById(R.id.loading_f);
screenViews191.btnPP = findViewById(R.id.btn_play_pause);
screenViews191.rvG = findViewById(R.id.rv_groups);
try { screenViews191.rvG.setItemAnimator(null); screenViews191.rvG.setHasFixedSize(true); screenViews191.rvG.setItemViewCacheSize(14); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
screenViews191.rvI = findViewById(R.id.rv_items);
try { screenViews191.rvI.setItemAnimator(null); screenViews191.rvI.setHasFixedSize(true); screenViews191.rvI.setItemViewCacheSize(16); } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
screenViews191.tTitle = findViewById(R.id.txt_title);
screenViews191.tDesc = findViewById(R.id.txt_description);
screenViews191.tRating = findViewById(R.id.txt_rating);
screenViews191.tYear = findViewById(R.id.txt_year);
screenViews191.tResumeInfo = findViewById(R.id.txt_resume_info);
screenViews191.tFullResume = findViewById(R.id.full_resume_text);
screenViews191.floatingText = findViewById(R.id.floating_text);
screenViews191.rootLayout = findViewById(R.id.root_layout);
screenViews191.edtSearchMain = findViewById(R.id.edt_search_main);
screenViews191.smallPlayerContainer = findViewById(R.id.small_player_container);
screenViews191.smallPlayerFocusHint = findViewById(R.id.small_player_focus_hint);
screenViews191.btnClearSearch = findViewById(R.id.btn_clear_search);
if (screenViews191.ready_rvG) screenViews191.rvG.setLayoutManager(LinearLayoutManager(this));
}
