package com.rabie.tv2.features.cast.service

import android.content.Context;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.CastMediaOptions;
import com.google.android.gms.cast.framework.media.NotificationOptions;
import com.rabie.tv2.application.composition.main.MainActivityEntryPoint191

class CastOptionsProvider : OptionsProvider {
 override fun getAdditionalSessionProviders(context: Context): MutableList<SessionProvider>? = null
 override fun getCastOptions(context: Context): CastOptions {
  val notification = NotificationOptions.Builder().setTargetActivityClassName(MainActivityEntryPoint191.className()).build()
  val media = CastMediaOptions.Builder().setNotificationOptions(notification).build()
  return CastOptions.Builder().setReceiverApplicationId("CC1AD845")
   .setCastMediaOptions(media).setEnableReconnectionService(true).setResumeSavedSession(true)
   .setStopReceiverApplicationWhenEndingSession(false).build()
 }
}
