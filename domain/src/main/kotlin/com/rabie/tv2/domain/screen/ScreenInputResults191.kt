package com.rabie.tv2.domain.screen
import com.rabie.tv2.domain.search.*
interface VoiceResult191 { fun results(): java.util.ArrayList<String>? }
interface ScreenResultPort191 {
    var voiceAutoPlay: Boolean
    val isInit_edtSearchMain: Boolean
    fun setSearch(text: String)
    fun normAr(text: String): String
    fun heard(text: String)
    fun startVoiceSearch()
    fun permissionDenied()
    fun error(e: Exception)
}
class ScreenInputResults191(private val host: ScreenResultPort191, private val resultOk: Int, private val permissionGranted: Int) {
    fun activityResult(requestCode: Int, resultCode: Int, data: VoiceResult191?) { with(host) {

if (requestCode == 9100 && resultCode == resultOk && data != null) {
try {
var res: java.util.ArrayList<String>? = data.results();
if (res != null && !res.isEmpty()) {
var said: String = res.get(0);
if (said != null && !said.trim().isEmpty()) {
heard(said);
var said2: String = said
try {
var cmdSet: java.util.HashSet<String> = java.util.HashSet(java.util.Arrays.asList<String>("افتح","شغل","ابحث","عن","لي","مرر","هات","اريد","قناه","فيلم","مسلسل","القناه","التلفاز","تلفاز","بث","على","في","رجاء","ابدا","لا","من فضلك","نعم","فقط","الي","مع","اشغل","تشغللي","شغلي","كاملة","كامله","كامل"))
var toks: kotlin.collections.List<String> = said.split(Regex("[\\s،,.!؟?:;\\-]+"))
var keep: StringBuilder = StringBuilder()
for (t in toks) { var tt: String = t.trim(); if (tt.isEmpty()) continue; var nt: String = normAr(tt); if (cmdSet.contains(nt) || cmdSet.contains(tt)) continue; keep.append(tt).append(" "); }
var out: String = keep.toString().trim();
if (!out.isEmpty()) said2 = out;
} catch (e: Exception) { error(e) }
voiceAutoPlay = true;
if (isInit_edtSearchMain) { setSearch(said2); }
}
}
} catch (e: Exception) { error(e) }
}
    } }
    fun permissionResult(requestCode: Int, grantResults: IntArray) { with(host) {

if (requestCode == 9101) {
if (grantResults.size > 0 && grantResults[0] == permissionGranted) startVoiceSearch();
else permissionDenied();
}
    } }
}
