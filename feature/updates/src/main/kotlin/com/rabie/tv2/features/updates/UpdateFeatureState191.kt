package com.rabie.tv2.features.updates

typealias LoginContinuation191 = com.rabie.tv2.domain.workflow.Continuation191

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
