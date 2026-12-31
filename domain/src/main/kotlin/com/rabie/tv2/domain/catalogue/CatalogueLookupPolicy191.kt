package com.rabie.tv2.domain.catalogue

import com.rabie.tv2.domain.model.ChannelRecord

/** Framework-free lookup rules shared by catalogue navigation and source adapters. */
object CatalogueLookupPolicy191 {
    fun isFolderNode(folderFlag: String?, hasChildren: () -> Boolean): Boolean =
        folderFlag == "1" || hasChildren()

    fun <T : ChannelRecord> hasChildren(id: String?, snapshot: () -> List<T>): Boolean {
        if (id.isNullOrEmpty()) return false
        for (item in snapshot()) if (id == item.pid) return true
        return false
    }

    fun <T : ChannelRecord> findById(
        id: String?,
        databaseLock: Any,
        snapshot: () -> List<T>
    ): T? {
        if (id.isNullOrEmpty()) return null
        synchronized(databaseLock) {
            for (item in snapshot()) if (id == item.id) return item
        }
        return null
    }

    fun findCategoryId(categories: Map<String, String>, categoryName: String): String? {
        for ((id, name) in categories) if (name == categoryName) return id
        return null
    }

    fun selectCategory(groups: List<String>, savedCategory: String?): String? =
        if (!savedCategory.isNullOrEmpty() && groups.contains(savedCategory)) savedCategory else groups.firstOrNull()
}
