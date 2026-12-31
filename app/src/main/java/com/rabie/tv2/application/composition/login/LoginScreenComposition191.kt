package com.rabie.tv2.application.composition.login

import android.content.Context
import android.content.Intent
import com.rabie.tv2.features.downloads.ui.OfflineLibraryActivity148
import com.rabie.tv2.features.downloads.core.OfflineDownloads148
import com.rabie.tv2.features.login.LoginOfflineEntryAccess191
import com.rabie.tv2.features.login.LoginUpdateResultFactory191
import com.rabie.tv2.features.login.LoginUpdateBinding191
import com.rabie.tv2.features.login.LoginUpdateState191
import com.rabie.tv2.features.login.result191
import com.google.firebase.database.DatabaseReference
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152

/** Composition owns the Login-to-Downloads entry adapter; Login itself depends on its own port. */
object LoginScreenComposition191 {
    internal fun offlineEntryAccess(context: Context): LoginOfflineEntryAccess191 =
        LoginOfflineEntryAccess191 { entry ->
            OfflineDownloads148.installEntry(entry) {
                context.startActivity(Intent(context, OfflineLibraryActivity148::class.java))
            }
        }

    internal fun updateResultFactory191(): LoginUpdateResultFactory191 = LoginUpdateResultFactory191 { host, database ->
        val binding = LoginUpdateBinding191(host, LoginUpdateState191(), database) { context ->
            PremiumDialogBuilder152(context)
        }
        val deliver: (Int) -> Unit = { requestCode -> binding.result191(requestCode) }
        deliver
    }
}
