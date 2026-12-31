package com.rabie.tv2.features.login

import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.rabie.tv2.R
import com.rabie.tv2.application.CrashGuard
import com.rabie.tv2.application.composition.home.HomeActivityEntryPoint191
import com.rabie.tv2.navigation.ExitConfirm154

/** App-only theme/layout mapping and cross-screen/platform actions for feature-owned Login UI. */
internal object LoginPresentationResourcesAdapter191 {
    val theme: Int get() = R.style.RabieGoldTheme

    fun create() = LoginPresentationResources191(
        layout = R.layout.activity_login,
        offlineEntry = R.id.btn_offline_entry150,
        username = R.id.edt_login_user,
        password = R.id.edt_login_pass,
        eye = R.id.btn_eye,
        login = R.id.btn_login,
        progress = R.id.login_progress,
        error = R.id.txt_login_error
    )
}

/** Keeps application setup, exit styling and navigation mapped at the host boundary. */
internal class LoginPresentationFeatureHost191(private val activity: AppCompatActivity) :
    LoginScreenInitializer191,
    LoginHomeNavigation191,
    LoginExitConfirmation191 {
    private var exitDialog: AlertDialog? = null

    override fun afterSuperOnCreate() = CrashGuard.install(activity.applicationContext)

    override fun openHome() {
        HomeActivityEntryPoint191.open(activity)
        activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        activity.finish()
    }

    override fun show() {
        exitDialog = ExitConfirm154.show(
            activity,
            { activity.isFinishing || activity.isDestroyed },
            { activity.finishAffinity() },
            exitDialog
        )
    }
}
