package com.rabie.tv2.presentation.screen

import com.rabie.tv2.features.catalogue.screen.RefreshView156
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.*;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.google.android.gms.cast.framework.*;
import java.io.*;
import java.util.*;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.presentation.adapters.CatalogueListHost191
import com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191

/** Activity-scoped view bindings; lateinit storage and readiness remain paired. */
internal class MainViewBindings191 {
    private val listsDelegate = lazy { com.rabie.tv2.presentation.adapters.CatalogueListHost191() }
    val lists get() = listsDelegate.value
    fun closeLists() { if (listsDelegate.isInitialized()) listsDelegate.value.close() }

    lateinit var rvG: RecyclerView
    val ready_rvG get() = this::rvG.isInitialized
    lateinit var rvI: RecyclerView
    val ready_rvI get() = this::rvI.isInitialized
    lateinit var tTitle: TextView
    val ready_tTitle get() = this::tTitle.isInitialized
    lateinit var tTime: TextView
    val ready_tTime get() = this::tTime.isInitialized
    lateinit var tFullChName: TextView
    val ready_tFullChName get() = this::tFullChName.isInitialized
    lateinit var tDesc: TextView
    val ready_tDesc get() = this::tDesc.isInitialized
    lateinit var tRating: TextView
    val ready_tRating get() = this::tRating.isInitialized
    lateinit var tYear: TextView
    val ready_tYear get() = this::tYear.isInitialized
    lateinit var tFullDesc: TextView
    val ready_tFullDesc get() = this::tFullDesc.isInitialized
    lateinit var tResumeInfo: TextView
    val ready_tResumeInfo get() = this::tResumeInfo.isInitialized
    lateinit var tFullResume: TextView
    val ready_tFullResume get() = this::tFullResume.isInitialized
    lateinit var tResumeBadgeInfo: TextView
    val ready_tResumeBadgeInfo get() = this::tResumeBadgeInfo.isInitialized
    lateinit var smallPV: PlayerView
    val ready_smallPV get() = this::smallPV.isInitialized
    lateinit var fullPV: PlayerView
    val ready_fullPV get() = this::fullPV.isInitialized
    lateinit var mainUI: View
    val ready_mainUI get() = this::mainUI.isInitialized
    lateinit var fullCont: View
    val ready_fullCont get() = this::fullCont.isInitialized
    lateinit var overlay: View
    val ready_overlay get() = this::overlay.isInitialized
    lateinit var vodControls: View
    val ready_vodControls get() = this::vodControls.isInitialized
    lateinit var splash: View
    val ready_splash get() = this::splash.isInitialized
    lateinit var leftSide: View
    val ready_leftSide get() = this::leftSide.isInitialized
    lateinit var fullChLogo: ImageView
    val ready_fullChLogo get() = this::fullChLogo.isInitialized
    lateinit var fullFavBtn: ImageView
    val ready_fullFavBtn get() = this::fullFavBtn.isInitialized
    lateinit var seekBar: SeekBar
    val ready_seekBar get() = this::seekBar.isInitialized
    lateinit var ps: ProgressBar
    val ready_ps get() = this::ps.isInitialized
    lateinit var pf: ProgressBar
    val ready_pf get() = this::pf.isInitialized
    lateinit var btnPP: ImageButton
    val ready_btnPP get() = this::btnPP.isInitialized
    lateinit var floatingText: TextView
    val ready_floatingText get() = this::floatingText.isInitialized
    lateinit var floatingPermanent: View
    val ready_floatingPermanent get() = this::floatingPermanent.isInitialized
    lateinit var floatingPermanentLogo: ImageView
    val ready_floatingPermanentLogo get() = this::floatingPermanentLogo.isInitialized
    lateinit var floatingPermanentTitle: TextView
    val ready_floatingPermanentTitle get() = this::floatingPermanentTitle.isInitialized
    lateinit var catLoadOverlay: android.widget.LinearLayout
    val ready_catLoadOverlay get() = this::catLoadOverlay.isInitialized
    lateinit var catLoadLabel: android.widget.TextView
    val ready_catLoadLabel get() = this::catLoadLabel.isInitialized
    lateinit var catLoadPct: android.widget.TextView
    val ready_catLoadPct get() = this::catLoadPct.isInitialized
    lateinit var catLoadBar: android.widget.ProgressBar
    val ready_catLoadBar get() = this::catLoadBar.isInitialized
    lateinit var rootLayout: RelativeLayout
    val ready_rootLayout get() = this::rootLayout.isInitialized
    lateinit var edtSearchMain: EditText
    val ready_edtSearchMain get() = this::edtSearchMain.isInitialized
    lateinit var smallPlayerContainer: View
    val ready_smallPlayerContainer get() = this::smallPlayerContainer.isInitialized
    lateinit var smallPlayerFocusHint: View
    val ready_smallPlayerFocusHint get() = this::smallPlayerFocusHint.isInitialized
    lateinit var sidePanelFull: LinearLayout
    val ready_sidePanelFull get() = this::sidePanelFull.isInitialized
    lateinit var rvFullSide: RecyclerView
    val ready_rvFullSide get() = this::rvFullSide.isInitialized
    lateinit var spinnerFullGroups: Spinner
    val ready_spinnerFullGroups get() = this::spinnerFullGroups.isInitialized
    lateinit var btnClearSearch: ImageButton
    val ready_btnClearSearch get() = this::btnClearSearch.isInitialized
    lateinit var btnShowSidePanel: ImageButton
    val ready_btnShowSidePanel get() = this::btnShowSidePanel.isInitialized
    lateinit var btnCloseSidePanel: ImageButton
    val ready_btnCloseSidePanel get() = this::btnCloseSidePanel.isInitialized
    var btnVoiceSearch: TextView? = null
    lateinit var fullSideAdapter: com.rabie.tv2.presentation.adapters.CatalogueSideAdapter191<com.rabie.tv2.domain.model.ChannelRecord>
    val ready_fullSideAdapter get() = this::fullSideAdapter.isInitialized
    var zapCard116: android.widget.FrameLayout? = null
    var refreshView156: RefreshView156? = null
}
