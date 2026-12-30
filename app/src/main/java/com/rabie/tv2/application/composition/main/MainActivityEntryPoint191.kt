package com.rabie.tv2.application.composition.main

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.rabie.tv2.features.main.MainActivity

/** App-composition boundary for Android services that need to reopen the screen. */
object MainActivityEntryPoint191 {
    fun className(): String = MainActivity::class.java.name

    fun contentIntent(context: Context, requestCode: Int, flags: Int): PendingIntent =
        PendingIntent.getActivity(
            context,
            requestCode,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            flags
        )
}
