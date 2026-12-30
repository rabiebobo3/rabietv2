package com.rabie.tv2.features.main

import android.content.Context
import android.view.View
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContract

import com.rabie.tv2.di.composition.main.MainScreenComposition191

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.appcompat.app.AppCompatActivity
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.core.lifecycle.AndroidCompatActivityHost191
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord

/** Android entry point only. Feature state and wiring live in the private composition root. */
class MainActivity : AppCompatActivity() {
    private val screen by lazy { MainScreenComposition191(AndroidCompatActivityHost191(this)) }

    /** Persisted/binary compatibility names; active features use domain records. */
    class Ch : com.rabie.tv2.domain.model.ChannelRecord()
    class Server : com.rabie.tv2.domain.model.ServerRecord()

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); screen.create() }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data); screen.activityResult(requestCode, resultCode, data)
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults); screen.permissionsResult(requestCode, permissions, grantResults)
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); screen.newIntent(intent) }
    override fun dispatchKeyEvent(event: KeyEvent): Boolean = screen.dispatch(event) { super.dispatchKeyEvent(event) }
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean = screen.keyDown(keyCode) { super.onKeyDown(keyCode, event) }
    override fun onPause() { screen.pause { super.onPause() } }
    override fun onUserLeaveHint() { screen.userLeaveHint { super.onUserLeaveHint() } }
    override fun onStop() { screen.stop { super.onStop() } }
    override fun onStart() { screen.start { super.onStart() } }
    override fun onResume() { screen.resume { super.onResume() } }
    override fun onDestroy() { screen.destroy { super.onDestroy() } }
}
