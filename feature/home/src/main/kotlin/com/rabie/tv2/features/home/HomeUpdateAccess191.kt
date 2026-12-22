package com.rabie.tv2.features.home

/** Home-facing update actions; the App composition adapter owns the update feature binding. */
interface HomeUpdateAccess191 {
    fun checkAppUpdate()

    /** Returns true only when an allowed, existing pending APK was handed to the installer flow. */
    fun installPendingUpdate(canInstallPackages: Boolean): Boolean
}
