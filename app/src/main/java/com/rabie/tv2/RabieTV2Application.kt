package com.rabie.tv2

import android.app.Application
import com.rabie.tv2.application.composition.ApplicationStartupComposition191

/** Installs Android persistence adapters before any screen or service can access settings. */
class RabieTV2Application : Application() {
    override fun onCreate() {
        super.onCreate()
        ApplicationStartupComposition191.install()
    }
}
