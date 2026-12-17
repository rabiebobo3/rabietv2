package com.rabie.tv2.features.cast.service

import com.rabie.tv2.features.main.runtime.*


import android.content.Context;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.CastMediaOptions;
import com.google.android.gms.cast.framework.media.NotificationOptions;
import com.rabie.tv2.features.main.MainActivity

class CastOptionsProvider : OptionsProvider {
 override fun getAdditionalSessionProviders(context: Context): MutableList<SessionProvider>? = null
 override fun getCastOptions(context: Context): CastOptions {
  val notification = NotificationOptions.Builder().setTargetActivityClassName(MainActivity::class.java.name).build()
  val media = CastMediaOptions.Builder().setNotificationOptions(notification).build()
  return CastOptions.Builder().setReceiverApplicationId("CC1AD845")
   .setCastMediaOptions(media).setEnableReconnectionService(true).setResumeSavedSession(true)
   .setStopReceiverApplicationWhenEndingSession(false).build()
 }
}
