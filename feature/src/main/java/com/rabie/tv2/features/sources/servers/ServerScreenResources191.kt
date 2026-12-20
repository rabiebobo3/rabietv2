package com.rabie.tv2.features.sources.servers

import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AlertDialog
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag

/** Dialog and picker resources tied to the source screen, never retained by domain/data. */
internal class ServerScreenResources191 : AutoCloseable {
    lateinit var serverDialog: AlertDialog
    lateinit var formDialog: AlertDialog
    lateinit var cloudDialog: AlertDialog
    lateinit var filePicker: ActivityResultLauncher<String>
    var selectedFilePath: String = ""
    val serverReady get() = this::serverDialog.isInitialized
    val formReady get() = this::formDialog.isInitialized
    val cloudReady get() = this::cloudDialog.isInitialized

    /** Dismiss every dialog even if another dismissal fails. */
    override fun close() {
        val dialogs = arrayListOf<AlertDialog>()
        if (serverReady) dialogs.add(serverDialog)
        if (formReady) dialogs.add(formDialog)
        if (cloudReady) dialogs.add(cloudDialog)
        dialogs.forEach { dialog ->
            try { dialog.dismiss() }
            catch (error: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(error) }
        }
    }
}
