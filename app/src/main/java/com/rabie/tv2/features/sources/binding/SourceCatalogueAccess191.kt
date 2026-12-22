package com.rabie.tv2.features.sources.binding

/** Source-facing mutable screen values, adapted by App composition from Catalogue presentation state. */
internal interface SourceCatalogueAccess191 {
    var mode: String
    var parentId: String
    var debugLog: StringBuilder
    var firebaseMsg: String
    var forceReload: Boolean
    var isKidsMode: Boolean
    var loadedThisSession: Boolean
    var rebuildPending: Boolean
}
