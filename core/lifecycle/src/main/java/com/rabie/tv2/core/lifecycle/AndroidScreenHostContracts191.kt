package com.rabie.tv2.core.lifecycle

import android.app.PictureInPictureParams
import android.content.Intent
import android.view.View
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner

/** Android host capabilities consumed by App presentation/composition adapters. */
interface AndroidWindowHost191 {
    val context: android.content.Context
    val window: android.view.Window
    val intent: Intent
    val currentFocus: View?
    val isFinishing: Boolean
    val isDestroyed: Boolean
    fun <T> observeSuccess(task: com.google.android.gms.tasks.Task<T>, listener: com.google.android.gms.tasks.OnSuccessListener<in T>): com.google.android.gms.tasks.Task<T> { error("No task observation on this host") }
    fun <T> observeFailure(task: com.google.android.gms.tasks.Task<T>, listener: com.google.android.gms.tasks.OnFailureListener): com.google.android.gms.tasks.Task<T> { error("No task observation on this host") }
    fun setContentView(layout: Int)
    fun setContentView(view: View) { error("View content is not supported by this host") }
    fun <T : View> findViewById(id: Int): T
    fun runOnUiThread(action: Runnable)
    fun finishAffinity()
    fun overridePendingTransition(enter: Int, exit: Int)
    fun finish()
    fun startActivityForResult(intent: Intent, requestCode: Int)
    fun requestPermissions(permissions: Array<String>, requestCode: Int)
    @androidx.annotation.RequiresApi(26)
    fun enterPictureInPictureMode(parameters: PictureInPictureParams): Boolean
}

/** Screen-only capabilities are kept in the lifecycle core, separate from Activity adapters. */
interface AndroidScreenHost191 : AndroidWindowHost191, LifecycleOwner {
    val onBackPressedDispatcher: OnBackPressedDispatcher
    fun <I, O> registerForActivityResult(contract: ActivityResultContract<I, O>, callback: ActivityResultCallback<O>): ActivityResultLauncher<I>
}
