package com.rabie.tv2.domain.catalogue

import org.junit.Assert.*;
import org.junit.Test;

class CatalogueStore191Test {
    private class Item(val id: String)
    @Test fun collectionsAreIndependentPerStoreAndPreserveOrderShallowIdentityAndReplacement() {
        val a=CatalogueStore191<Item>();val b=CatalogueStore191<Item>();val item=Item("same")
        assertTrue(a.database.isEmpty());a.database.add(item);assertSame(item,a.database[0]);assertTrue(b.database.isEmpty())
        val maps=listOf(a.live,a.movie,a.series)
        for(i in maps.indices){assertTrue(maps[i].isEmpty());for(j in maps.indices)if(i!=j)assertNotSame(maps[i],maps[j])
            maps[i]["z"]=arrayListOf(item);maps[i]["a"]=arrayListOf(item);assertEquals(listOf("z","a"),maps[i].keys.toList());assertSame(item,maps[i]["z"]!![0])}
        assertTrue(b.live.isEmpty());assertTrue(b.movie.isEmpty());assertTrue(b.series.isEmpty())
        val list=arrayListOf(item);a.database=list;assertSame(list,a.database)
        val map=linkedMapOf("current" to arrayListOf(item) as MutableList<Item>);a.live=map;a.movie=map;a.series=map
        assertSame(map,a.live);assertSame(map,a.movie);assertSame(map,a.series)
    }
    @Test fun auxiliaryMapsKeepOriginalKindsIdentityAndPerInstanceIsolation() {
        val a=CatalogueStore191<Item>();val b=CatalogueStore191<Item>();val item=Item("item")
        assertTrue(a.stalkerGenres is HashMap<*,*>);assertTrue(a.stalkerMovieCategories is LinkedHashMap<*,*>);assertTrue(a.stalkerSeriesCategories is LinkedHashMap<*,*>)
        assertTrue(a.m3uSeriesFolders is HashMap<*,*>);assertTrue(a.m3uSeasonFolders is HashMap<*,*>)
        a.stalkerGenres["genre"]="value";a.stalkerMovieCategories["z"]="1";a.stalkerMovieCategories["a"]="2";a.stalkerSeriesCategories["z"]="1";a.stalkerSeriesCategories["a"]="2"
        assertEquals(listOf("z","a"),a.stalkerMovieCategories.keys.toList());assertEquals(listOf("z","a"),a.stalkerSeriesCategories.keys.toList())
        a.m3uSeasonFolders["same"]=item;a.m3uSeriesFolders["same"]=item;assertSame(item,a.m3uSeasonFolders["same"])
        assertTrue(b.stalkerGenres.isEmpty());assertTrue(b.stalkerMovieCategories.isEmpty());assertTrue(b.stalkerSeriesCategories.isEmpty());assertTrue(b.m3uSeriesFolders.isEmpty());assertTrue(b.m3uSeasonFolders.isEmpty())
        val text=hashMapOf("replacement" to "value");a.stalkerGenres=text;a.stalkerMovieCategories=text;a.stalkerSeriesCategories=text
        assertSame(text,a.stalkerGenres);assertSame(text,a.stalkerMovieCategories);assertSame(text,a.stalkerSeriesCategories)
        val objects=hashMapOf("replacement" to item);a.m3uSeasonFolders=objects;a.m3uSeriesFolders=objects
        assertSame(objects,a.m3uSeasonFolders);assertSame(objects,a.m3uSeriesFolders)
    }
    @Test fun catalogueUndoStillRestoresCapturedAuxiliaryObjectsButCurrentMainCollections() {
        val store=CatalogueStore191<Item>();val refresh=CatalogueRefreshState191();val item=Item("before")
        store.database.add(item);store.live["before"]=arrayListOf(item);store.stalkerGenres["before"]="genre";val original=store.stalkerGenres
        val undo=refresh.captureCatalogue191({store.database},{synchronized(store.database){store.database.toList()}},
            {store.live},{store.movie},{store.series},{map->synchronized(map){map.mapValues{it.value.toList()}}},
            {listOf(refresh.snapshotMap191(store.stalkerGenres))})
        val database=arrayListOf(Item("after"));val live=linkedMapOf<String,MutableList<Item>>();val genres=hashMapOf("after" to "retained")
        store.database=database;store.live=live;store.stalkerGenres=genres;original.clear();undo()
        assertSame(database,store.database);assertSame(item,database[0]);assertSame(live,store.live);assertSame(item,live["before"]!![0])
        assertSame(genres,store.stalkerGenres);assertEquals(mapOf("after" to "retained"),genres);assertEquals(mapOf("before" to "genre"),original)
    }
}
