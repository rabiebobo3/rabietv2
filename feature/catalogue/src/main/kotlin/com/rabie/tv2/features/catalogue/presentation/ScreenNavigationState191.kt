package com.rabie.tv2.features.catalogue.presentation

/** Ephemeral navigation state, owned by a single screen; no Android references. */
class ScreenNavigationState191 {
    var lastClickTime: Long = 0
    var sideExpandId: String? = null
    var itemDragPos: Int = -1
    var groupDragPos: Int = -1
    var currentBackground: String = "bg_crystal_black_main"
    var backgroundMap: MutableMap<String, Int> = HashMap()
    var isKidsMode: Boolean = false
    var pendingHomeMode: String = ""
    var forceReload: Boolean = false
    var loadedThisSession: Boolean = false
    var rebuildPending: Boolean = false
    var epgNowCache: MutableMap<String, String> = HashMap()
    var pendingHomeAction: String = ""
    var firebaseMsg: String = ""
    var refreshSettling156: Boolean = false
    var debugLog: StringBuilder = StringBuilder()
}
