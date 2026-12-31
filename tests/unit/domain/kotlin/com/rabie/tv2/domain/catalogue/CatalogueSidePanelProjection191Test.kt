package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogueSidePanelProjection191Test {
    @Test
    fun expandedEpisodesTakePriorityAndEmptyExpansionRequestsHostReset() {
        val selected = channel("episode", streamType = "episode", order = 2)
        val result = project(
            type = "movie", expandedId = "series", expanded = listOf(selected),
            movie = mapOf("group" to mutableListOf(channel("fallback", order = 1)))
        )
        assertEquals(listOf(selected), result.items)
        assertFalse(result.clearExpandedId)

        val empty = project(type = "movie", expandedId = "series")
        assertTrue(empty.clearExpandedId)
    }

    @Test
    fun episodeFallbackMatchesMovieIdAndFiltersDeletedAndAdultRows() {
        val valid = channel("ok", streamType = "episode", movieId = "movie-1", order = 2)
        val adult = channel("adult", streamType = "episode", movieId = "movie-1", adult = true, order = 1)
        val wrong = channel("wrong", streamType = "episode", movieId = "other")
        val deleted = channel("deleted", streamType = "episode", movieId = "movie-1", deleted = true)
        val result = project(type = "episode", movieId = "movie-1", kids = true, database = listOf(valid, adult, wrong, deleted))
        assertEquals(listOf(valid), result.items)
    }

    @Test
    fun vodGroupFallbackUsesMovieOrSeriesMapThenTypedDatabaseRows() {
        val movie = channel("movie", streamType = "movie", group = "group", order = 3)
        val result = project(type = "movie", movie = mapOf("group" to mutableListOf(movie)))
        assertEquals(listOf(movie), result.items)

        val series = channel("series", streamType = "series", group = "group")
        val fallback = project(type = "series", database = listOf(series))
        assertEquals(listOf(series), fallback.items)
    }

    @Test
    fun parentBrowseAndRootCategoryFallbackKeepLegacyFilters() {
        val child = channel("child", parent = "folder", order = 4)
        val other = channel("other", parent = "elsewhere")
        val parentResult = project(parent = "folder", database = listOf(other, child))
        assertEquals(listOf(child), parentResult.items)

        val category = channel("category", streamType = "movie", group = "group", parent = "root")
        val rootResult = project(mode = "movie", category = "group", database = listOf(category))
        assertEquals(listOf(category), rootResult.items)
    }

    @Test
    fun deletedRootCategorySuppressesFallbackProjection() {
        val result = project(category = "deleted", deletedGroups = setOf("deleted"),
            database = listOf(channel("candidate", group = "deleted", parent = "root")))
        assertTrue(result.deletedCategory)
        assertEquals(emptyList<ChannelRecord>(), result.items)
    }

    private fun project(
        type: String = "live",
        group: String = "group",
        movieId: String = "",
        expandedId: String? = null,
        expanded: List<ChannelRecord> = emptyList(),
        mode: String = "live",
        category: String = "category",
        parent: String = "root",
        kids: Boolean = false,
        deletedGroups: Set<String> = emptySet(),
        movie: Map<String, MutableList<ChannelRecord>> = emptyMap(),
        series: Map<String, MutableList<ChannelRecord>> = emptyMap(),
        live: Map<String, MutableList<ChannelRecord>> = emptyMap(),
        database: List<ChannelRecord> = emptyList()
    ) = CatalogueSidePanelProjection191.project(
        channelReady = true,
        currentType = type,
        currentGroup = group,
        currentMovieId = movieId,
        expandedId = expandedId,
        mode = mode,
        category = category,
        parentId = parent,
        kidsMode = kids,
        deletedGroups = deletedGroups,
        movieMap = { movie },
        seriesMap = { series },
        liveMap = { live },
        databaseSnapshot = { database },
        expandedEpisodes = { expanded },
        snapshotGroup = { it.toList() },
        getType = { it.streamType },
        isAdultContent = { it.desc == "adult" }
    )

    private fun channel(
        id: String,
        streamType: String = "live",
        movieId: String = "",
        group: String = "",
        parent: String = "",
        order: Int = 0,
        adult: Boolean = false,
        deleted: Boolean = false
    ) = ChannelRecord().apply {
        this.id = id
        this.streamType = streamType
        this.movieId = movieId
        this.g = group
        this.pid = parent
        this.order = order
        this.isDeleted = deleted
        // Tests use the classifier callback as the adult-content oracle.
        this.desc = if (adult) "adult" else ""
    }
}
