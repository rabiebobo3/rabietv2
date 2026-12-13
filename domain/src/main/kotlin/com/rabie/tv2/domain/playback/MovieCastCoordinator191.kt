package com.rabie.tv2.domain.playback

/** Movie receiver orchestration. No Activity, worker, Android, socket or concrete relay dependency. */
class MovieCastCoordinator191<M>(private val port: Port<M>) {
    interface Port<M> {
        fun current(): Boolean
        fun probe(source: String, headers: Map<String, String>): M
        fun mime(media: M): String
        fun size(media: M): Long
        fun range(media: M): Boolean
        fun lanIp(): String
        fun prepare(ip: String, media: M): String
        fun metadata(title: String, url: String, media: M): String
        fun post(action: String, args: LinkedHashMap<String, String>): Response
    }
    data class Response(val code: Int, val detail: String)
    data class Result(val accepted: Boolean, val report: String)
    fun send(source: String, title: String, headers: Map<String, String>): Result? {
        val report = StringBuilder("DLNA movies v174\n")
        var success = false
        try {
            if (!port.current()) return null
            val media = port.probe(source, headers)
            report.append("Source: HTTP success; MIME=").append(port.mime(media)).append("; size=").append(port.size(media)).append("; Range=").append(port.range(media)).append('\n')
            if (!port.current()) return null
            val ip = port.lanIp()
            val candidates = arrayListOf<Pair<String, String>>()
            if (ip.isNotEmpty()) candidates.add("Phone relay" to port.prepare(ip, media))
            if (!headers.keys.any { it.equals("Cookie", true) || it.equals("Authorization", true) || it.equals("Referer", true) }) candidates.add("Direct" to source)
            for ((kind, url) in candidates) {
                for (withMetadata in listOf(true, false)) {
                    if (!port.current()) return null
                    val metadata = if (withMetadata) port.metadata(title, url, media) else ""
                    val set = port.post("SetAVTransportURI", linkedMapOf("InstanceID" to "0", "CurrentURI" to url, "CurrentURIMetaData" to metadata))
                    report.append(kind).append(if (withMetadata) " / metadata" else " / empty metadata").append(" / SetURI: ").append(set.detail).append('\n')
                    if (set.code !in 200..299) continue
                    if (!port.current()) return null
                    val play = port.post("Play", linkedMapOf("InstanceID" to "0", "Speed" to "1"))
                    report.append("Play: ").append(play.detail).append('\n')
                    if (play.code in 200..299) { success = true; break }
                }
                if (success) break
            }
        } catch (failure: Exception) { report.append("Failure: ").append(failure.javaClass.simpleName).append('\n') }
        return if (port.current()) Result(success, report.toString()) else null
    }
}
