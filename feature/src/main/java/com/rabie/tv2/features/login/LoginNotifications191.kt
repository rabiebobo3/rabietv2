package com.rabie.tv2.features.login
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.diagnostics.Diag

/** Notification topic/subscription policy; owns no account, view or update state. */
internal class LoginNotifications191(private val context: android.content.Context) {
    fun install() {
        try { com.rabie.tv2.features.login.LoginAuthProviders191.notifications() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }
    /** The login screen asks for POST_NOTIFICATIONS itself, because only a visible screen may show the prompt. */
    fun needsPrompt(): Boolean = try {
        android.os.Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
    } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e); false }
}
