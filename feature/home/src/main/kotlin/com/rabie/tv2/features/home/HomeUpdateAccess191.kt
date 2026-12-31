package com.rabie.tv2.features.home

const val HOME_UPDATE_INSTALL_PERMISSION_REQUEST191 = 7101

/** Home-facing update actions; the App composition adapter owns the update feature binding. */
interface HomeUpdateAccess191 {
    fun checkAppUpdate()

    /** Checks install permission and resumes an existing pending APK, reporting unavailable states in Home UI. */
    fun resumePendingUpdate()
}
