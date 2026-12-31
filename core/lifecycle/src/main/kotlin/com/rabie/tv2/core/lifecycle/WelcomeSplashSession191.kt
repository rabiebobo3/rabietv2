package com.rabie.tv2.core.lifecycle

/** Process-lifetime owner for the legacy Home/Main splash gates, without a cross-feature state dependency. */
class WelcomeSplashGate191 {
    private var homeShown = false
    private var mainShown = false

    @Synchronized fun claimHome(): Boolean {
        if (homeShown) return false
        homeShown = true
        return true
    }

    /** Main is suppressed after Home, while the legacy Main-first flow still permits Home's own splash. */
    @Synchronized fun claimMain(): Boolean {
        if (mainShown || homeShown) return false
        mainShown = true
        return true
    }
}

/** Single process session shared by the Home and Main screen adapters. */
object WelcomeSplashSession191 {
    private val gate = WelcomeSplashGate191()
    fun claimHome(): Boolean = gate.claimHome()
    fun claimMain(): Boolean = gate.claimMain()
}
