package com.rabie.tv2.features.main.ui

import com.rabie.tv2.features.main.binding.MainAdapterComposition191Scope191

import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.model.ServerRecord
import com.rabie.tv2.presentation.adapters.*

internal fun MainAdapterComposition191Scope191.createFullSideAdapter191(items: MutableList<ChannelRecord>) = CatalogueSideAdapter191(items, sideRowEvents191())
internal fun MainAdapterComposition191Scope191.createGroupAdapter191(groups: MutableList<String>) = CatalogueGroupAdapter191(groups, groupRowEvents191())
internal fun MainAdapterComposition191Scope191.createItemAdapter191(items: MutableList<ChannelRecord>) = CatalogueItemAdapter191(items, itemRowEvents191())
internal fun MainAdapterComposition191Scope191.createServerAdapter191(servers: MutableList<ServerRecord>) = CatalogueServerAdapter191(servers, serverRowEvents191())
