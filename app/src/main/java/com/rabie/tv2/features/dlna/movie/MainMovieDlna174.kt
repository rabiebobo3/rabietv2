package com.rabie.tv2.features.dlna.movie
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.rabie.tv2.DlnaCastService
import com.rabie.tv2.features.dlna.binding.MainMovieDlna174Scope191
import com.rabie.tv2.features.dlna.live.dlnaLanIp
import com.rabie.tv2.features.main.runtime.sourceActivationLease
import com.rabie.tv2.features.sources.stalker.isStalkerServer
import com.rabie.tv2.features.sources.stalker.ultimate187Headers
import java.net.URL;

internal fun MainMovieDlna174Scope191.dlnaMovie174(ctrl: String, source: String, title: String, prepared187: Boolean = false) {
 if (!prepared187 && sourceRequests191.ultimate187Host?.handoffKnown(source, com.rabie.tv2.portal.PlaybackDestination.DLNA, ctrl) == true) return
 val command191 = dlnaControl191.beginCommand()
 val source191 = sourceActivationLease(sourceRuntime191.activeServerId)
 val current191 = { source191() && dlnaControl191.isCurrentCommand(command191) }
 val svc = dlnaControl191.serviceType.ifEmpty { "urn:schemas-upnp-org:service:AVTransport:1" }
 val headers = HashMap<String,String>()
 headers["User-Agent"] = "Mozilla/5.0"
 headers["Accept"] = "*/*"
 if (isStalkerServer()) {
  try {
   val a=URL(source); val b=URL(stalkerSessionState.basePath)
   if (a.protocol==b.protocol && a.host.equals(b.host,true) && a.port==b.port) {
    headers.putAll(stalkerSessionState.headers.filterKeys { !it.equals("Host",true) && !it.equals("Range",true) })
    if (stalkerSessionState.cookie.isNotEmpty()) headers["Cookie"]=stalkerSessionState.cookie
    if (stalkerSessionState.token.isNotEmpty()) headers["Authorization"]="Bearer " + stalkerSessionState.token
   }
  } catch (_: Exception) {}
 }
 ultimate187Headers(source)?.let { shared -> headers.clear(); headers.putAll(shared) }
 Toast.makeText(this,"فحص الفيلم وتجهيز إرساله…",Toast.LENGTH_SHORT).show()
 com.rabie.tv2.features.dlna.movie.MovieDlnaRuntime191.send(
  ctrl, svc, source, title, headers, { dlnaLanIp() }, current191
 ) { result ->
  val accepted = result.accepted
  val message = result.report
  runOnUiThread {
   if(!current191())return@runOnUiThread
   if(accepted) {
    DlnaCastService.startCast(this,title,ctrl,svc)
    Toast.makeText(this,"أُرسل رابط الفيلم وأمر التشغيل؛ تحقق من الصورة والصوت على الجهاز",Toast.LENGTH_LONG).show()
   }else {
    AlertDialog.Builder(this).setTitle("تعذّر إرسال الفيلم — التقرير الكامل")
     .setMessage(message).setPositiveButton("إغلاق",null)
     .setNeutralButton("نسخ التقرير") { _,_ ->
      (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("DLNA movies",message))
     }.show()
   }
  }
 }
}
