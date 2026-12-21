package com.rabie.tv2.features.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeMainNavigation191Test {
    @Test fun navigatorReceivesTheCompleteRequestedDestination() {
        val requests = mutableListOf<HomeMainRequest191>()
        val navigator = HomeMainNavigator191 { requests += it }
        val destination = HomeMainRequest191(mode = "series", action = "open", autoSearch = "Drama")

        navigator.open(destination)

        assertEquals(listOf(destination), requests)
    }
}
