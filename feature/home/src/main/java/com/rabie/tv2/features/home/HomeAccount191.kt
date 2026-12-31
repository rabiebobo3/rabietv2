package com.rabie.tv2.features.home

import android.widget.Toast
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.domain.account.SubscriptionExpiry191

/** Account dialog policy and request lifetime; Android presentation is supplied through a narrow host port. */
class HomeAccount191(
    private val screen: HomeAccountHost191,
    private val preferences: HomePreferences191,
    private val accountGateway: HomeAccountGateway191
) {
    private var ticket = 0L

    fun invalidateOnStop() {
        ticket++
        screen.dropAccountDialog()
    }

    private fun valid(expected: Long) = expected == ticket && screen.accountOpen()

    fun showAccountDialog() {
        val expected = ++ticket
        val user = preferences.signedInUser()
        if (user.isEmpty()) {
            Toast.makeText(screen.accountContext, "سجّل الدخول أولاً", Toast.LENGTH_SHORT).show()
            return
        }

        val loading = screen.createAccountDialogBuilder()
            .setTitle("👤 حسابي")
            .setMessage("جاري جلب بيانات الحساب...")
            .setCancelable(true)
            .create()
        screen.showAccountDialog(loading)
        loading.setOnCancelListener { if (valid(expected)) ticket++ }

        accountGateway.load(user) { snapshot, error ->
            if (!valid(expected)) return@load
            screen.accountRunOnUiThread {
                try { loading.dismiss() } catch (error: Exception) { Diag.swallowed(error) }
                if (snapshot == null) {
                    if (error == "missing") {
                        Toast.makeText(screen.accountContext, "⚠️ تعذر جلب الحساب", Toast.LENGTH_SHORT).show()
                        return@accountRunOnUiThread
                    }
                    build("👤 المستخدم: $user\n⚠️ تعذر جلب التفاصيل — تحقق من الإنترنت", expected)
                    return@accountRunOnUiThread
                }

                val blocked = snapshot.blocked.equals("true", true) || snapshot.blocked == "1"
                val active = SubscriptionExpiry191.active(snapshot.expiry) && !blocked
                val text = StringBuilder()
                    .append("👤 المستخدم: ").append(user).append("\n")
                    .append("⏰ انتهاء الاشتراك: ")
                    .append(if (snapshot.expiry.isEmpty()) "غير محدد ♾️" else snapshot.expiry).append("\n")
                    .append(if (blocked) "⛔ الحالة: محظور" else if (active) "✅ الحالة: نشط" else "⏰ الحالة: منتهي").append("\n")
                    .append(if (snapshot.serverId.isEmpty()) "" else "🖥️ السيرفر: " + (snapshot.serverName ?: snapshot.serverId))
                    .toString()
                build(text, expected)
            }
        }
    }

    private fun build(message: String, expected: Long) {
        if (!valid(expected)) return
        val dialog = screen.createAccountDialogBuilder()
            .setTitle("👤 حسابي — Rabie Pro")
            .setMessage(message)
            .setPositiveButton("👍 حسناً", null)
            .create()
        screen.showAccountDialog(dialog)
    }
}
