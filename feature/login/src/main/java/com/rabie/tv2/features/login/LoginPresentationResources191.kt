package com.rabie.tv2.features.login

/** App-owned login layout IDs passed to the feature presentation without exposing App R. */
data class LoginPresentationResources191(
    val layout: Int,
    val offlineEntry: Int,
    val username: Int,
    val password: Int,
    val eye: Int,
    val login: Int,
    val progress: Int,
    val error: Int
)

fun interface LoginScreenInitializer191 {
    fun afterSuperOnCreate()
}

fun interface LoginHomeNavigation191 {
    fun openHome()
}

fun interface LoginExitConfirmation191 {
    fun show()
}
