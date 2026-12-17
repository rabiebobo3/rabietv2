package com.rabie.tv2.presentation.adapters

import com.rabie.tv2.domain.model.ChannelRecord

class ManageAdapter191(items: MutableList<ChannelRecord>, listener: OnItemClickListener) :
    CatalogueManageAdapter191<ChannelRecord>(items, { listener.onRestore(it) }) {
    fun interface OnItemClickListener { fun onRestore(item: ChannelRecord) }
}
