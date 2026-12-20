package com.rabie.tv2.presentation.catalogue

import com.rabie.tv2.domain.catalogue.CataloguePageState
import java.util.Collections
import com.rabie.tv2.data.sources.*
import com.rabie.tv2.data.sources.stalker.*
import com.rabie.tv2.data.repositories.*

/** Stable paging identities for one screen; resets must mutate these same page-state objects. */
class StalkerScreenState191 {
    val pages = StalkerCategoryPages()
    val movies = CataloguePageState()
    val series = CataloguePageState()
    var liveOwner: String = ""
    val liveLoading = Collections.synchronizedSet(HashSet<String>())
    val liveLoaded = Collections.synchronizedSet(HashSet<String>())
}
