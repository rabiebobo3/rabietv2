package com.rabie.tv2.features.main.navigation
import com.rabie.tv2.compat.catalogue.OrderPolicy156
import com.rabie.tv2.core.ui.getT
import com.rabie.tv2.domain.catalogue.CatalogueBrowseProjection191;
import com.rabie.tv2.domain.catalogue.RegionalGroupOrder;
import com.rabie.tv2.features.catalogue.binding.MainBrowseProjection191Scope191
import com.rabie.tv2.features.catalogue.screen.itemOrderKey156
import com.rabie.tv2.features.catalogue.screen.readOrder156
import com.rabie.tv2.features.main.ui.isAdultContent
import com.rabie.tv2.features.main.util.catalogueSnapshot136
import com.rabie.tv2.features.main.util.databaseSnapshot136
import com.rabie.tv2.features.sources.stalker.isStalkerServer

internal fun MainBrowseProjection191Scope191.browseProjection191() = CatalogueBrowseProjection191(
    personalLibrary191, { navigationState191.isKidsMode }, { isStalkerServer() },
    { catalogueStore191.live }, { catalogueStore191.movie }, { catalogueStore191.series },
    { catalogueStore191.stalkerMovieCategories }, { catalogueStore191.stalkerSeriesCategories }, { catalogueStore191.stalkerGenres },
    { catalogueSnapshot136(it) }, { databaseSnapshot136() },
    { getT(it) }, { isAdultContent(it) }, { readOrder156(it) }, { itemOrderKey156(it) },
    { groups, saved -> RegionalGroupOrder.arrange(OrderPolicy156.apply(groups, saved)) }
)
