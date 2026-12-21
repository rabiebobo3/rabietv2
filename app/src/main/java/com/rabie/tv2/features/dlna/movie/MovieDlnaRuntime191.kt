package com.rabie.tv2.features.dlna.movie

import com.rabie.tv2.features.dlna.movie.MovieRelay174;
import com.rabie.tv2.features.dlna.movie.MovieXml174;
import com.rabie.tv2.domain.playback.MovieCastCoordinator191;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*

/** The shared file relay requires serialized preparation; ownership stays outside the screen. */
internal object MovieDlnaRuntime191 {
    private val lock = Any()
    fun send(ctrl: String, service: String, source: String, title: String, headers: Map<String, String>,
             lanIp: () -> String, isCurrent: () -> Boolean, deliver: (MovieCastCoordinator191.Result) -> Unit) {
        val commandTicket = MovieRelay174.beginCommand()
        Thread({ synchronized(lock) {
            if (!isCurrent()) return@synchronized
            val coordinator = MovieCastCoordinator191(object : MovieCastCoordinator191.Port<MovieRelay174.Entry> {
                override fun current() = isCurrent() && MovieRelay174.isCurrentCommand(commandTicket)
                override fun probe(source: String, headers: Map<String, String>) = MovieRelay174.probe(commandTicket, source, headers)
                override fun mime(media: MovieRelay174.Entry) = media.mime
                override fun size(media: MovieRelay174.Entry) = media.size
                override fun range(media: MovieRelay174.Entry) = media.range
                override fun lanIp() = lanIp.invoke()
                override fun prepare(ip: String, media: MovieRelay174.Entry) = MovieRelay174.prepare(ip, media)
                override fun metadata(title: String, url: String, media: MovieRelay174.Entry) =
                    MovieXml174.metadata(title, url, media.mime, media.size, media.range)
                override fun post(action: String, args: LinkedHashMap<String, String>): MovieCastCoordinator191.Response {
                    val result = MovieRelay174.post(commandTicket, ctrl, service, action, MovieXml174.soap(service, action, args))
                    return MovieCastCoordinator191.Response(result.code, result.detail)
                }
            })
            coordinator.send(source, title, headers)?.let { if (isCurrent()) deliver(it) }
        } }, "movie-dlna174").start()
    }
}
