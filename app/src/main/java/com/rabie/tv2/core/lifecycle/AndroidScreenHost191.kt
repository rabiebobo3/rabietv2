package com.rabie.tv2.core.lifecycle

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.view.View
import android.view.Window
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.rabie.tv2.features.main.runtime.*

/** Android capabilities only. Never exposes feature state, a screen controller or a graph. */
internal interface AndroidWindowHost191 {
    val context: Context
    val window: Window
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
    fun enterPictureInPictureMode(parameters: android.app.PictureInPictureParams): Boolean
}

internal interface AndroidScreenHost191 : AndroidWindowHost191, LifecycleOwner {
    val onBackPressedDispatcher: OnBackPressedDispatcher
    fun <I, O> registerForActivityResult(contract: ActivityResultContract<I, O>, callback: ActivityResultCallback<O>): ActivityResultLauncher<I>
}

/** Android binding support only; not available to domain/data policies. */
internal abstract class AndroidWindowContext191(private val androidHost: AndroidWindowHost191) : ContextWrapper(androidHost.context) {
    fun <T> observeSuccess(task: com.google.android.gms.tasks.Task<T>, listener: com.google.android.gms.tasks.OnSuccessListener<in T>) = androidHost.observeSuccess(task, listener)
    fun <T> observeFailure(task: com.google.android.gms.tasks.Task<T>, listener: com.google.android.gms.tasks.OnFailureListener) = androidHost.observeFailure(task, listener)
    fun getWindow(): Window = androidHost.window
    val intent get() = androidHost.intent
    @get:JvmName("currentFocusValue191")
    val currentFocus get() = androidHost.currentFocus
    fun getCurrentFocus(): View? = androidHost.currentFocus
    val isFinishing get() = androidHost.isFinishing
    val isDestroyed get() = androidHost.isDestroyed
    fun setContentView(layout: Int) = androidHost.setContentView(layout)
    fun setContentView(view: View) = androidHost.setContentView(view)
    fun <T : View> findViewById(id: Int): T = androidHost.findViewById(id)
    fun runOnUiThread(action: Runnable) = androidHost.runOnUiThread(action)
    fun finishAffinity() = androidHost.finishAffinity()
    fun overridePendingTransition(enter: Int, exit: Int) = androidHost.overridePendingTransition(enter, exit)
    fun finish() = androidHost.finish()
    fun startActivityForResult(intent: Intent, requestCode: Int) = androidHost.startActivityForResult(intent, requestCode)
    fun requestPermissions(permissions: Array<String>, requestCode: Int) = androidHost.requestPermissions(permissions, requestCode)
    @androidx.annotation.RequiresApi(26)
    fun enterPictureInPictureMode(parameters: android.app.PictureInPictureParams) = androidHost.enterPictureInPictureMode(parameters)
}

internal abstract class AndroidBindingContext191(private val lifecycleHost: AndroidScreenHost191) : AndroidWindowContext191(lifecycleHost), LifecycleOwner {
    override val lifecycle: Lifecycle get() = lifecycleHost.lifecycle
    val onBackPressedDispatcher get() = lifecycleHost.onBackPressedDispatcher
    fun <I, O> registerForActivityResult(contract: ActivityResultContract<I, O>, callback: ActivityResultCallback<O>) = lifecycleHost.registerForActivityResult(contract, callback)
}

internal fun <T> com.google.android.gms.tasks.Task<T>.observeSuccess191(host: AndroidWindowContext191, listener: com.google.android.gms.tasks.OnSuccessListener<in T>) = host.observeSuccess(this, listener)
internal fun <T> com.google.android.gms.tasks.Task<T>.observeFailure191(host: AndroidWindowContext191, listener: com.google.android.gms.tasks.OnFailureListener) = host.observeFailure(this, listener)
