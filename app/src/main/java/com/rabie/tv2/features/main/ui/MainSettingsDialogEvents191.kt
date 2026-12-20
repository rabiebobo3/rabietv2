package com.rabie.tv2.features.main.ui
import com.rabie.tv2.features.main.util.KIDS_PIN

import com.rabie.tv2.features.main.binding.MainSettingsDialogEvents191Scope191

import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.rabie.tv2.presentation.dialogs.ScreenSettingsDialogs191;
import com.rabie.tv2.presentation.dialogs.SettingsDialogEvents191;
import com.rabie.tv2.application.*
import com.rabie.tv2.features.cast.ui.*
import com.rabie.tv2.features.home.HomeActivity
import com.rabie.tv2.features.offline.ui.*
import com.rabie.tv2.features.offline.ui.OfflineLibraryActivity148
import com.rabie.tv2.core.diagnostics.Diag
import com.rabie.tv2.core.storage.SettingsFeatureAccess191
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.m3u.*

internal fun MainSettingsDialogEvents191Scope191.settingsDialogs191(): ScreenSettingsDialogs191 {
    val screen = this
    return ScreenSettingsDialogs191(screen, object : SettingsDialogEvents191 {
        override val isKidsMode get() = screen.navigationState191.isKidsMode
        override val isCasting get() = screen.castOwner191.casting
        override val kidsPin get() = KIDS_PIN
        override fun select(which: Int) { with(screen) {

if (which == 0) { try { var ih: android.content.Intent = android.content.Intent(this, com.rabie.tv2.features.home.HomeActivity::class.java); ih.putExtra("open_rows_picker", true); ih.addFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP); startActivity(ih); } catch (eH: Exception) { com.rabie.tv2.core.diagnostics.Diag.swallowed(eH) } }
else if (which == 1) showManageContentDialog();
else if (which == 2) showHiddenGroupsDialog();
else if (which == 3) showBackgroundSelector();
else if (which == 4) showKidsPinDialog(!navigationState191.isKidsMode);
else if (which == 5) { if (playbackResources191.channelReady) castCurrent(); else Toast.makeText(this,       "اختر قناة أولاً ثم فعل الكاست"      , Toast.LENGTH_SHORT).show(); }
else if (which == 6) showUnifiedExitDialog();
else if (which == 7) startActivity(android.content.Intent(this, OfflineLibraryActivity148::class.java));
else if (which == 8) { if(playbackResources191.channelReady) askDownload148(playbackResources191.currentCh) else Toast.makeText(this,"اختر فيلمًا أو حلقة أولًا",Toast.LENGTH_SHORT).show() }
        } }
        override fun openServerManager() { screen.showServerManager() }
        override fun setKidsMode(enable: Boolean) {
            screen.navigationState191.isKidsMode = enable
            com.rabie.tv2.core.storage.SettingsFeatureAccess191.from(screen.screenPreferences191.settingsPref).setKidsModeEnabled(enable)
        }
        override fun reloadData() { screen.loadData() }
        override fun beforeShow(dialog: AlertDialog) { screen.animateDialogShow(dialog) }
    })
}
