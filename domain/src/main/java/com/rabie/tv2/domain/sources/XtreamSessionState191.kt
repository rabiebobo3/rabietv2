package com.rabie.tv2.domain.sources

/** Per-screen Xtream session and original configuration policy. No networking, persistence or logging.
 * Mutable maps remain replaceable: existing callers and outstanding cache/snapshot references
 * must retain the same identity and timing semantics. Deliberately not a data class.
 */
class XtreamSessionState191 {
    var xtLiveCats: MutableMap<String, String> = HashMap<String, String>()
    var xtVodCats: MutableMap<String, String> = HashMap<String, String>()
    var xtSeriesCats: MutableMap<String, String> = HashMap<String, String>()
    var xtreamHost: String = ""
    var xtreamUsername: String = ""
    var xtreamPassword: String = ""
    var xtreamCache: MutableMap<String, String> = HashMap<String, String>()
    var xtreamCacheTime: MutableMap<String, Long> = HashMap<String, Long>()

    fun clearCatalogue191() {
        xtLiveCats.clear(); xtVodCats.clear(); xtSeriesCats.clear()
        xtreamCache.clear(); xtreamCacheTime.clear()
    }

    /** Original configure sequence: three writes, then clear CURRENT response and time maps.
     * No catch/transaction/extra reset: a throwing/reentrant map retains partial-write semantics.
     */
    fun configure191(host: String, username: String, password: String) { this.xtreamHost =(if (host != null) host!!.trim()!!.replace(Regex(      "/+$"      ),     ""      ) else     ""    ); this.xtreamUsername =(if (username != null) username.trim() else     ""    ); this.xtreamPassword =(if (password != null) password.trim() else     ""    ); xtreamCache.clear(); xtreamCacheTime.clear(); }

    fun buildApiUrl191(action: String?, params: MutableMap<String, String>?, encode: (String) -> String): String =
        XtreamApiAddress(encode).build(xtreamHost, xtreamUsername, xtreamPassword, action, params)

    /** Credentials only; catalogue refresh already snapshots category/cache maps in order. */
    fun captureRefreshRollback191(): () -> Unit {
        val oldXtHost=xtreamHost;val oldXtUser=xtreamUsername;val oldXtPass=xtreamPassword
        return { xtreamHost=oldXtHost;xtreamUsername=oldXtUser;xtreamPassword=oldXtPass }
    }
}
