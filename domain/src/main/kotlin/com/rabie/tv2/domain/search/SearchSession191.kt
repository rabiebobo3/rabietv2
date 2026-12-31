package com.rabie.tv2.domain.search
import com.rabie.tv2.domain.model.ChannelRecord
/** Screen-local search matching/cache ownership. No Android, Activity, provider or player dependency. */
class SearchSession191(private val diagnostics: (Exception) -> Unit = {}) {
    private val arRgxD = Regex("[\\u064B-\\u0652\\u0640]")
    private val arNormCache: MutableMap<String, String> = HashMap()
    private val latPhCache: MutableMap<String, String> = HashMap()
    var voiceAutoPlay = false
    private var revision = 0L
    private var closed = false
    private var nextVoiceCode = 0x4000
    private var pendingVoice: Triple<Int, Long, Boolean>? = null
    /** Unique platform codes prevent an old result from impersonating a newer request.
     * A screen never reuses a code, including after cancellation or permission delivery. */
    fun beginVoiceRequest(permission: Boolean = false): Int? {
        if (closed || nextVoiceCode > 0x7fff) return null
        val code = nextVoiceCode++
        pendingVoice = Triple(code, revision, permission)
        return code
    }
    fun consumeVoiceResult(code: Int, permission: Boolean = false): Boolean {
        val pending = pendingVoice ?: return false
        if (pending.first != code || pending.third != permission) return false
        pendingVoice = null
        return isCurrent(pending.second)
    }
    fun cancelVoiceRequest() { pendingVoice = null }
    fun begin(): Long {
        revision++
        // A new text/query generation owns the screen now. Drop any recognizer or
        // permission delivery from the previous generation immediately.
        pendingVoice = null
        return revision
    }
    fun isCurrent(ticket: Long): Boolean = !closed && revision == ticket
    fun invalidate() {
        revision++
        pendingVoice = null
        voiceAutoPlay = false
    }
    fun close() { closed = true; invalidate(); arNormCache.clear(); latPhCache.clear() }

fun arToLat(x0: String): String { try { var x: String = normAr(x0); var sb: StringBuilder = StringBuilder(); for (ch in x) { when (ch) { 'ا' -> sb.append('a'); 'ب' -> sb.append('b'); 'ت' -> sb.append('t'); 'ث' -> sb.append('s'); 'ج' -> sb.append('j'); 'ح' -> sb.append('h'); 'خ' -> sb.append("kh"); 'د' -> sb.append('d'); 'ذ' -> sb.append('z'); 'ر' -> sb.append('r'); 'ز' -> sb.append('z'); 'س' -> sb.append('s'); 'ش' -> sb.append("sh"); 'ص' -> sb.append('s'); 'ض' -> sb.append('d'); 'ط' -> sb.append('t'); 'ظ' -> sb.append('z'); 'ع' -> sb.append('a'); 'غ' -> sb.append("gh"); 'ف' -> sb.append('f'); 'ق' -> sb.append('k'); 'ك' -> sb.append('k'); 'ل' -> sb.append('l'); 'م' -> sb.append('m'); 'ن' -> sb.append('n'); 'ه' -> sb.append('h'); 'و' -> sb.append('w'); 'ي' -> sb.append('y'); ' ' -> {}; else -> { if (ch >= 'a' && ch <= 'z') sb.append(ch); else if (ch >= '0' && ch <= '9') sb.append(ch) } } }; return sb.toString(); } catch (e: Exception) { return ""; } }

fun latinPh(x0: String): String { try { var x: String = x0.toLowerCase(); var sb: StringBuilder = StringBuilder(); for (ch in x) { if (ch >= 'a' && ch <= 'z') { when (ch) { 'c' -> sb.append('k'); 'q' -> sb.append('k'); 'g' -> sb.append('j'); 'x' -> sb.append("ks"); else -> sb.append(ch) } } else if (ch >= '0' && ch <= '9') sb.append(ch) }; return sb.toString(); } catch (e: Exception) { return ""; } }

fun lcsRatio(a: String, b: String): Float { try { if (a.isEmpty() || b.isEmpty()) return 0f; var n: Int = a.length; var m: Int = b.length; if (n * m > 900000) return 0f; var prev: IntArray = IntArray(m + 1); var cur: IntArray = IntArray(m + 1); for (i in 1..n) { for (j in 1..m) { cur[j] = (if (a[i-1] == b[j-1]) prev[j-1] + 1 else Math.max(prev[j], cur[j-1])) }; var tmp: IntArray = prev; prev = cur; cur = tmp; java.util.Arrays.fill(cur, 0) }; var l: Int = prev[m]; return (2.0f * l) / (n + m); } catch (e: Exception) { return 0f } }

fun latBest(c: com.rabie.tv2.domain.model.ChannelRecord, latQ: String): Float { try { if (c.n == null || latQ.isEmpty()) return 0f; var latN: String? = latPhCache.get(c.n); if (latN == null) { latN = latinPh(c.n); if (latPhCache.size < 15000) latPhCache.put(c.n, latN) }; var best: Float = lcsRatio(latQ, latN); var sp: Int = latN!!.indexOf('k'); try { var full: String = latN; var i1: Int = indexOfWord2(full); if (i1 > 0) { var r2: Float = lcsRatio(latQ, full.substring(i1)); if (r2 > best) best = r2; } } catch (e: Exception) { diagnostics(e) }; return best; } catch (e: Exception) { return 0f } }

fun indexOfWord2(full: String): Int { try { var cnt: Int = 0; for (i in 0 until full.length) { if (full[i] == ' ') { cnt++; if (cnt == 1) return i + 1 } }; return -1; } catch (e: Exception) { return -1 } }

fun normAr(sx: String): String { try { if (sx == null) return ""; var cc: String? = arNormCache.get(sx); if (cc != null) return cc; var x: String = sx.toLowerCase(); x = arRgxD.replace(x, ""); x = x.replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ة','ه').replace('ى','ي').replace('ؤ','و').replace('ئ','ي'); if (arNormCache.size < 12000) arNormCache.put(sx, x); return x; } catch (e: Exception) { return sx; } }
}
