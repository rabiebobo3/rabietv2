package com.rabie.tv2.application

import com.rabie.tv2.R

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.rabie.tv2.features.login.LoginActivity
import com.rabie.tv2.core.common.diagnostics.Diag

class MyFirebaseMessagingService : FirebaseMessagingService() {
 public override fun onMessageReceived(msg: RemoteMessage) {
try {
var title: String = (msg.getNotification()?.getTitle() ?:     "Rabie Pro"    )
var body: String? = (msg.getNotification()?.getBody() ?: ((if (msg.getData().containsKey(      "body"      )) msg.getData().get(      "body"      ) else     "رسالة جديدة"    )))
show(title, body);
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}

 public override fun onNewToken(token: String) { }

private fun show(title: String, body: String?) {
try {
var nm: NotificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
if (nm == null) return;
if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
var chId: String =   "rabie_notif"  
if (Build.VERSION.SDK_INT >= 26) {
var ch: NotificationChannel = NotificationChannel(chId,       "إشعارات Rabie Pro"      , NotificationManager.IMPORTANCE_HIGH)
nm.createNotificationChannel(ch);
}
var i: Intent = Intent(this, LoginActivity::class.java)
var pi: PendingIntent = PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
var b: NotificationCompat.Builder = NotificationCompat.Builder(this, chId)
.setSmallIcon(R.drawable.ic_home_live)
.setContentTitle(title)
.setContentText(body)
.setStyle(NotificationCompat.BigTextStyle().bigText(body))
.setAutoCancel(true)
.setContentIntent(pi);
nm.notify(System.currentTimeMillis().toInt(), b.build());
} catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
}
}
