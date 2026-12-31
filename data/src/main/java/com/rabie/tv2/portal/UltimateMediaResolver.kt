package com.rabie.tv2.portal

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.domain.account.*
/** Clean implementation of inspected Ultimate branches, not a universal create_link guess.
 * Live: Player.g3 a54-c5e / TV.c9 d50; movies: g3 58-206 / c9 bc-2d6;
 * native series: TV.c9 ab6-cb4; selected VOD episode: playerExo.D1 f2-124.
 * Unsafe substring/error handling and TLS bypasses from the original are not reproduced. */
class UltimateMediaResolver(
    private val http: PortalHttp,
    private val current: () -> SessionContext?,
    private val now: () -> Long,
    private val validityMillis: (PortalMediaKind) -> Long,
    private val recover: (SessionContext, (SessionContext?) -> Unit) -> Unit = { _, done -> done(null) }
) : PortalMediaResolver {
    private fun q(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")
    private fun publicUrl(command: String): String? {
        val start = command.indexOf("http")
        if (start < 0) return null
        val url = command.substring(start).trim()
        return try {
            val uri=URI(url)
            if (uri.scheme !in setOf("http","https") || uri.host.isNullOrEmpty() || uri.rawUserInfo != null) null
            else if (uri.host.equals("localhost",true) || uri.host.startsWith("127.") || uri.host in setOf("[::1]","::1")) null
            else url
        } catch (_: Exception) { null }
    }
    private fun decodedUrl(text: String): String? {
        publicUrl(text)?.let { return it }
        fun find(value: JsonElement?): String? {
            if (value==null || value.isJsonNull) return null
            if (value.isJsonPrimitive && value.asJsonPrimitive.isString) return publicUrl(value.asString)
            if (value.isJsonObject) {
                for (name in listOf("cmd","url","js")) find(value.asJsonObject.get(name))?.let { return it }
            }
            return null
        }
        return try { find(JsonParser.parseString(text)) } catch (_: Exception) { null }
    }
    private fun decodedCommand(text: String): String? {
        fun find(value: JsonElement?): String? {
            if (value == null || value.isJsonNull) return null
            if (value.isJsonObject) {
                val obj = value.asJsonObject
                val cmd = obj.get("cmd")
                if (cmd != null && cmd.isJsonPrimitive && cmd.asString.isNotBlank()) return cmd.asString
                for (name in listOf("js", "data")) find(obj.get(name))?.let { return it }
            } else if (value.isJsonArray) for (item in value.asJsonArray) find(item)?.let { return it }
            return null
        }
        return try { find(JsonParser.parseString(text)) } catch (_: Exception) { null }
    }
    private fun firstMediaId(text: String): String? {
        fun find(v: JsonElement?): String? {
            if (v==null || v.isJsonNull) return null
            if (v.isJsonObject) {
                val obj=v.asJsonObject
                val id=obj.get("id")
                if (id!=null && id.isJsonPrimitive && id.asString.isNotBlank()) return id.asString
                for(name in listOf("js","data"))find(obj.get(name))?.let{return it}
            } else if(v.isJsonArray) for(item in v.asJsonArray)find(item)?.let{return it}
            return null
        }
        return try { find(JsonParser.parseString(text)) } catch (_: Exception) { null }
    }
    override fun resolve(context: SessionContext, item: PortalItem, success: (ResolverResult) -> Unit, failure: (String) -> Unit) {
        var terminal=false
        var recovered=false
        var active=context
        fun valid()= !terminal && current()?.lease==active.lease && active.lease.key==context.lease.key
        fun fail(message:String){if(valid()){terminal=true;failure(message)}}
        fun finish(url:String){
            if(!valid())return
            val ttl=validityMillis(item.kind)
            if(ttl<=0 || ttl>Long.MAX_VALUE-now()){fail("Invalid media validity");return}
            terminal=true;success(ResolverResult(url,now()+ttl,active.mediaHeaders(),active.lease))
        }
        fun request(query:String, done:(String?)->Unit){
            if(!valid())return
            http.get(active.lease.key.api+"?"+query,active.apiHeaders(),{status,reader->
                if(valid()){
                    val body=try{
                        require(status in 200..299)
                        val out=StringBuilder();val buffer=CharArray(4096)
                        while(true){val count=reader.read(buffer);if(count<0)break;require(out.length+count<=2_000_000);out.append(buffer,0,count)}
                        out.toString()
                    }catch(_:Exception){null}
                    if(valid())done(body)
                }
            },{if(valid())done(null)})
        }
        fun attempt(onResult:(String?)->Unit){
            val command=item.command
            if(command.isBlank()){onResult(null);return}
            when(item.kind){
                PortalMediaKind.LIVE -> {
                    if(!command.contains("localhost/")){
                        publicUrl(command)?.let{onResult(it);return}
                    }
                    request("action=create_link&type=itv&cmd="+q(command)+"&JsHttpRequest=1-xml"){onResult(it?.let(::decodedUrl))}
                }
                PortalMediaKind.MOVIE -> {
                    publicUrl(command)?.let{onResult(it);return}
                    fun originalCommand() {
                        request("action=create_link&type=vod&cmd="+q(command)+"&JsHttpRequest=1-xml"){onResult(it?.let(::decodedUrl))}
                    }
                    if(command.contains("/media/")){
                        val movie=item.movieId.ifBlank{item.id}
                        request("action=get_ordered_list&type=vod&movie_id="+q(movie)+"&JsHttpRequest=1-xml"){data->
                            val id=data?.let(::firstMediaId)
                            if(id==null)originalCommand()
                            else request("action=create_link&type=vod&cmd=/media/file_"+q(id)+".mpg&JsHttpRequest=1-xml"){reply->
                                val url=reply?.let(::decodedUrl)
                                if(url==null)originalCommand() else onResult(url)
                            }
                        }
                    }else originalCommand()
                }
                PortalMediaKind.EPISODE -> when(item.episodeRoute){
                    EpisodeRoute.NATIVE_SERIES_INFO -> request("action=series_info&type=series&cmd="+q(command)+"&JsHttpRequest=1-xml"){onResult(it?.let(::decodedUrl))}
                    EpisodeRoute.VOD_PLAYER_EPISODE -> {
                        if(item.episode.isBlank()){fail("Episode number is required");return}
                        request("action=create_link&type=vod&cmd="+q(command)+"&series="+q(item.episode)+"&HttpRequest=1-xml&token="+active.tokenParameter()){onResult(it?.let(::decodedUrl))}
                    }
                    // TV$fc tuple -> mag/d$j$a 0x3a0-0x3d0: this is an
                    // episode lookup, not create_link of a fabricated base64 command.
                    EpisodeRoute.LEGACY_VOD_EPISODE -> {
                        if (item.movieId.isBlank() || item.seasonId.isBlank() || item.episode.isBlank()) {
                            fail("Legacy movie, season and episode identifiers are required"); return
                        }
                        request("action=get_ordered_list&type=vod&movie_id="+q(item.movieId)+
                            "&season_id="+q(item.seasonId)+"&episode_id="+q(item.episode)+"&HttpRequest=1-xml") { reply ->
                            val cmd = reply?.let(::decodedCommand)
                            val direct = cmd?.let(::publicUrl)
                            if (direct != null) onResult(direct)
                            else if (cmd != null && cmd.contains("/media/file_")) {
                                request("action=create_link&type=vod&cmd="+q(cmd)+"&HttpRequest=1-xml") { onResult(it?.let(::decodedUrl)) }
                            } else onResult(null)
                        }
                    }
                    null -> fail("Explicit episode route is required")
                }
            }
        }
        attempt first@{url->
            if(!valid())return@first
            if(url!=null){finish(url);return@first}
            if(recovered){fail("Media resolution failed");return@first}
            recovered=true
            var completed=false
            recover(active) renewal@{next->
                if(completed || terminal)return@renewal
                completed=true
                if(next==null){fail("Media resolution failed");return@renewal}
                if(next.lease.key!=context.lease.key || current()?.lease!=next.lease)return@renewal
                active=next
                attempt {retry->if(valid()){if(retry==null)fail("Media resolution failed")else finish(retry)}}
            }
        }
    }
}
