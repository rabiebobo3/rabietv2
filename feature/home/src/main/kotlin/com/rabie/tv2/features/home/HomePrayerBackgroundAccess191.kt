package com.rabie.tv2.features.home

import java.io.File

/** Delivers the optional mosque artwork file without exposing HTTP or storage details to Home UI. */
interface HomePrayerBackgroundAccess191 {
    fun cachedFile(): File?
    fun load(onResult: (File?) -> Unit)
}
