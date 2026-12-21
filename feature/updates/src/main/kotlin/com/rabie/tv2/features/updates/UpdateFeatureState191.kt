package com.rabie.tv2.features.updates

/** Update-flow continuation contract, independent of Activities and Android views. */
fun interface LoginContinuation191 {
    fun run()
}

/** Home update state belongs to one screen opening, not the process or Activity type. */
class HomeUpdateState191 {
    var updateCheckedThisOpen: Boolean = false
    var homePendingApk: java.io.File? = null
}

/** Login update state is isolated from Home and carries an explicit continuation. */
class LoginUpdateState191 {
    var pendingInstallFile: java.io.File? = null
    var pendingNext: LoginContinuation191? = null
    var urlExternal: String = ""
}
