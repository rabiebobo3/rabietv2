package com.rabie.tv2.domain.playback

/** One owner for link maps and the metadata identifying the cached playback source. */
class PlaybackLinkCache191<C:Any> {
 var linkCacheUrl: java.util.concurrent.ConcurrentHashMap<String, String> = java.util.concurrent.ConcurrentHashMap<String, String>()
 var linkCacheTime: java.util.concurrent.ConcurrentHashMap<String, Long> = java.util.concurrent.ConcurrentHashMap<String, Long>()
 var linkCacheUsed: Boolean = false
 var linkCacheLastKey: String? = null
 var linkCacheOriginCh: C? = null
}
