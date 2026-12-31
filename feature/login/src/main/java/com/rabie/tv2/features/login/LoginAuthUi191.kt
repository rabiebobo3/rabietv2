package com.rabie.tv2.features.login

/** Platform-neutral UI port implemented by the App-owned Android login screen. */
interface LoginAuthUi191 {
    fun credentials(): Pair<String, String>
    fun busyChanged(busy: Boolean)
    fun error(message: String)
    fun authenticated(message: String)
    fun sessionRejected(message: String, restoreUser: String?)
    fun navigateHome()
    fun requestNotificationPermission()
}
