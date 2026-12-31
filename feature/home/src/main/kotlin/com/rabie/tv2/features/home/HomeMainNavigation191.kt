package com.rabie.tv2.features.home

/** A request from Home to open or reuse the Main screen without depending on its Activity type. */
data class HomeMainRequest191(
    val mode: String? = null,
    val action: String? = null,
    val autoSearch: String? = null
)

/** App composition supplies the Android navigation adapter for the Main screen. */
fun interface HomeMainNavigator191 {
    fun open(request: HomeMainRequest191)
}
