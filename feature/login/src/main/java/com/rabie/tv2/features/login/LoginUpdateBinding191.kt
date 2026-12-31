package com.rabie.tv2.features.login
import com.rabie.tv2.core.lifecycle.AndroidWindowContext191
import android.content.Context
import androidx.appcompat.app.AlertDialog
import com.rabie.tv2.core.lifecycle.AndroidWindowHost191
/** Explicit update capabilities; Android composition supplies themed dialogs and the read-only Firebase provider. */
class LoginUpdateBinding191(
    host: AndroidWindowHost191,
    val state: LoginUpdateState191,
    private val database: () -> com.google.firebase.database.DatabaseReference?,
    private val createDialogBuilder: (Context) -> AlertDialog.Builder = { AlertDialog.Builder(it) }
) : AndroidWindowContext191(host) {
    val db get() = database()
    fun themedDialogBuilder(): AlertDialog.Builder = createDialogBuilder(this)
}
