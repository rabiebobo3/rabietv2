package com.rabie.tv2.core.lifecycle

import android.app.Activity
import android.content.Intent
import android.view.View
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContract
import androidx.appcompat.app.AppCompatActivity
import com.rabie.tv2.features.main.runtime.*

/** The only adapter that retains the framework Activity. It never reads feature state. */
internal open class AndroidActivityHost191(private val activity: Activity) : AndroidWindowHost191 {
    override val context get() = activity
    override val window get() = activity.window
    override val intent get() = activity.intent
    override val currentFocus get() = activity.currentFocus
    override val isFinishing get() = activity.isFinishing
    override val isDestroyed get() = activity.isDestroyed
    override fun <T> observeSuccess(task: com.google.android.gms.tasks.Task<T>, listener: com.google.android.gms.tasks.OnSuccessListener<in T>) = task.addOnSuccessListener(activity, listener)
    override fun <T> observeFailure(task: com.google.android.gms.tasks.Task<T>, listener: com.google.android.gms.tasks.OnFailureListener) = task.addOnFailureListener(activity, listener)
    override fun setContentView(layout: Int) = activity.setContentView(layout)
    override fun setContentView(view: View) = activity.setContentView(view)
    override fun <T : View> findViewById(id: Int): T = activity.findViewById(id)
    override fun runOnUiThread(action: Runnable) = activity.runOnUiThread(action)
    override fun finishAffinity() = activity.finishAffinity()
    override fun overridePendingTransition(enter: Int, exit: Int) = activity.overridePendingTransition(enter, exit)
    override fun finish() = activity.finish()
    override fun startActivityForResult(intent: Intent, requestCode: Int) = activity.startActivityForResult(intent, requestCode)
    override fun requestPermissions(permissions: Array<String>, requestCode: Int) = activity.requestPermissions(permissions, requestCode)
    @androidx.annotation.RequiresApi(26)
    override fun enterPictureInPictureMode(parameters: android.app.PictureInPictureParams) = activity.enterPictureInPictureMode(parameters)
}

internal class AndroidCompatActivityHost191(private val activity: AppCompatActivity) : AndroidActivityHost191(activity), AndroidScreenHost191 {
    override val lifecycle get() = activity.lifecycle
    override val onBackPressedDispatcher get() = activity.onBackPressedDispatcher
    override fun <I, O> registerForActivityResult(contract: ActivityResultContract<I, O>, callback: ActivityResultCallback<O>) = activity.registerForActivityResult(contract, callback)
}
