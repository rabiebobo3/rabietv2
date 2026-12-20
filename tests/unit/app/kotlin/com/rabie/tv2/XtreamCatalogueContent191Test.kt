package com.rabie.tv2

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.rabie.tv2.data.sources.xtream.XtreamCatalogueContent191;
import com.rabie.tv2.data.sources.xtream.XtreamCatalogueParser;
import com.rabie.tv2.domain.catalogue.CatalogueStore191;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.sources.XtreamSessionState191;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.main.ui.*
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.data.sources.xtream.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*
class XtreamCatalogueContent191Test {
    private class Frozen(val xtreamSessionState191: XtreamSessionState191,
        val store: CatalogueStore191<ChannelRecord>, val elements:(String?)->Sequence<JsonElement>,
        val predicate:(ChannelRecord)->Boolean) {
        val database get()=store.database
        val live get()=store.live
        val movie get()=store.movie
        val series get()=store.series
        val isKidsMode=true
        fun isAdultContent(item:ChannelRecord)=!predicate(item)
private fun xtreamCatalogueParser() =
    com.rabie.tv2.data.sources.xtream.XtreamCatalogueParser(
        createEntry = { ChannelRecord() }, elements = { elements(it) }, encode = { it }
    )

fun parseXtreamCategories(json: String?, map: MutableMap<String, String>) {
    xtreamCatalogueParser().categories(json, map)
}

fun parseXtreamLiveStreams(json: String?) {
    xtreamCatalogueParser().live(json, xtreamSessionState191.xtreamHost, xtreamSessionState191.xtreamUsername, xtreamSessionState191.xtreamPassword, xtreamSessionState191.xtLiveCats,
        nextOrder = { database.size },
        allow = { !isKidsMode || !isAdultContent(it) },
        emit = { channel ->
            synchronized(database) { database.add(channel) }
            synchronized(live) { live.getOrPut(channel.g) {
                java.util.Collections.synchronizedList(ArrayList<ChannelRecord>())
            }.add(channel) }
        })
}

fun parseXtreamVodStreams(json: String?) {
try {
    val existingKeys = HashSet<String>()
    synchronized(movie) { for ((name, items) in movie) synchronized(items) {
        for (item in items) existingKeys.add(name + "\u0000" + item.id)
    } }
    xtreamCatalogueParser().movies(json, xtreamSessionState191.xtreamHost, xtreamSessionState191.xtreamUsername, xtreamSessionState191.xtreamPassword, xtreamSessionState191.xtVodCats,
        nextOrder = { database.size },
        allow = { !isKidsMode || !isAdultContent(it) },
        emit = { channel ->
            synchronized(database) { database.add(channel) }
            synchronized(movie) { movie.getOrPut(channel.g) {
                java.util.Collections.synchronizedList(ArrayList<ChannelRecord>())
            }.add(channel) }
        }, existingKeys = existingKeys)
} catch (_: Exception) {}
}

fun parseXtreamSeriesList(json: String?) {
try {
    val existingKeys = HashSet<String>()
    synchronized(series) { for ((name, items) in series) synchronized(items) {
        for (item in items) existingKeys.add(name + "\u0000" + item.id)
    } }
    xtreamCatalogueParser().series(json, xtreamSessionState191.xtreamHost, xtreamSessionState191.xtreamUsername, xtreamSessionState191.xtreamPassword, xtreamSessionState191.xtSeriesCats,
        nextOrder = { database.size },
        allow = { !isKidsMode || !isAdultContent(it) },
        emit = { channel ->
            synchronized(database) { database.add(channel) }
            synchronized(series) { series.getOrPut(channel.g) {
                java.util.Collections.synchronizedList(ArrayList<ChannelRecord>())
            }.add(channel) }
        }, existingKeys = existingKeys)
} catch (_: Exception) {}
}

    }
    @Test fun originalBindingsAndExtractedOwnerKeepSamePartialMutationAndLiveReads() {
        val input="""[{"stream_id":"1","series_id":"1","name":"one","category_id":"a"},{"stream_id":"1","series_id":"1","name":"duplicate","category_id":"a"},{"stream_id":"2","series_id":"2","name":"two","category_id":"a"}]"""
        for(kind in listOf("live","movie","series","other"))for(mask in 0..31){
            fun run(owner:Boolean):List<String>{
                val events=arrayListOf<String>();val state=XtreamSessionState191();val store=CatalogueStore191<ChannelRecord>()
                state.xtreamHost="host";state.xtreamUsername="u";state.xtreamPassword="p";state.xtLiveCats["a"]="group";state.xtVodCats["a"]="group";state.xtSeriesCats["a"]="group"
                val old=ChannelRecord();old.id="1";old.g="group";store.database.add(old)
                if(mask and 1!=0){store.movie["group"]=arrayListOf(old);store.series["group"]=arrayListOf(old)}
                var calls=0
                val allow:(ChannelRecord)->Boolean={item->
                    events.add("allow:"+item.id+":"+store.database.size)
                    if(calls++==0&&mask and 2!=0){store.database=arrayListOf();store.live=linkedMapOf();store.movie=linkedMapOf();store.series=linkedMapOf()}
                    if(mask and 4!=0&&item.id=="2")throw AssertionError("predicate")
                    !(mask and 8!=0&&item.id=="1")
                }
                val elements:(String?)->Sequence<JsonElement> = {raw->sequence{
                    events.add("elements")
                    for(item in JsonParser.parseString(raw).asJsonArray){yield(item);if(mask and 16!=0)throw IllegalStateException("partial")}
                }}
                val parser={XtreamCatalogueParser({ChannelRecord()},elements,{it})}
                val actual=XtreamCatalogueContent191(state,store,parser,allow);val legacy=Frozen(state,store,elements,allow)
                try{if(owner)actual.entryResponse(kind,input)else when(kind){"live"->legacy.parseXtreamLiveStreams(input);"movie"->legacy.parseXtreamVodStreams(input);else->legacy.parseXtreamSeriesList(input)}}catch(t:Throwable){events.add("escaped:"+t.javaClass.simpleName)}
                events.add("db:"+store.database.joinToString{"${it.id}:${it.n}:${it.order}:${it.u}"})
                for(map in listOf(store.live,store.movie,store.series))events.add(map.entries.joinToString{it.key+":"+it.value.joinToString{c->c.id+":"+c.n}})
                return events
            }
            assertEquals("$kind/$mask",run(false),run(true))
        }
    }
    @Test fun categorySelectionStillUsesCurrentTargetAndKeepsPartialResults() {
        for(kind in listOf("live","movie","series","unknown")){
            val state=XtreamSessionState191();val store=CatalogueStore191<ChannelRecord>();val target=linkedMapOf<String,String>()
            when(kind){"live"->state.xtLiveCats=target;"movie"->state.xtVodCats=target;else->state.xtSeriesCats=target}
            val content=XtreamCatalogueContent191(state,store,{XtreamCatalogueParser({ChannelRecord()},{sequence{yield(JsonParser.parseString("""{"category_id":"1","category_name":"first"}"""));throw IllegalStateException("partial") }},{it})},{true})
            content.categoryResponse(kind,"ignored");assertEquals(mapOf("1" to "first"),target)
        }
    }
    @Test fun parserFactoryFailureBoundaryRemainsDifferentForLiveAndOtherLanes() {
        for(kind in listOf("live","movie","series"))for(error in listOf(false,true)){
            val state=XtreamSessionState191();val store=CatalogueStore191<ChannelRecord>()
            val content=XtreamCatalogueContent191(state,store,{if(error)throw AssertionError("factory")else throw IllegalStateException("factory");XtreamCatalogueParser({ChannelRecord()},{emptySequence()},{it})},{true})
            var thrown:Throwable?=null;try{content.entryResponse(kind,"[]")}catch(t:Throwable){thrown=t}
            assertEquals(kind=="live"||error,thrown!=null)
        }
    }
}
