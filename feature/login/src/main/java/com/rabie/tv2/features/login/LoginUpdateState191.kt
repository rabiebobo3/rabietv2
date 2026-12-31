package com.rabie.tv2.features.login

/** Login-scoped update installation state; continuation ownership stays with Login. */
typealias LoginContinuation191 = com.rabie.tv2.domain.workflow.Continuation191

class LoginUpdateState191 {
    var pendingInstallFile: java.io.File? = null
    var pendingNext: LoginContinuation191? = null
    var urlExternal: String = ""
}
