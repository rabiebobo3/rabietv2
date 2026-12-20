package com.rabie.tv2.features.home

import androidx.appcompat.app.AlertDialog

import android.widget.Toast
import com.rabie.tv2.application.*
import com.rabie.tv2.core.common.ui.PremiumDialogBuilder152
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.core.common.diagnostics.Diag
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.account.SubscriptionExpiry191

/**
 * Account dialog window policy. The account fields come from HomeAccountGateway191 in the data
 * layer; this class never holds a database reference.
 */
internal class HomeAccount191(private val screen: HomePresentation191) {
    private var ticket = 0L

    fun invalidateOnStop() {
        ticket++
        screen.dropAccountDialog()
    }

    private fun valid(expected: Long) = expected == ticket && screen.accountOpen()

    fun showAccountDialog() {
        val expected = ++ticket
        val user = screen.preferences.signedInUser()
        if (user.isEmpty()) { Toast.makeText(screen, "سجّل الدخول أولاً", Toast.LENGTH_SHORT).show(); return }
        val loading = PremiumDialogBuilder152(screen).setTitle("👤 حسابي").setMessage("جاري جلب بيانات الحساب...").setCancelable(true).create()
        screen.showAccountDialog(loading)
        loading.setOnCancelListener { if (valid(expected)) ticket++ }
        screen.accountGateway.load(user) { snapshot, error ->
            if (!valid(expected)) return@load
            screen.runOnUiThread {
                try { loading.dismiss() } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
                if (snapshot == null) {
                    if (error == "missing") { Toast.makeText(screen, "⚠️ تعذر جلب الحساب", Toast.LENGTH_SHORT).show(); return@runOnUiThread }
                    build("👤 المستخدم: " + user + "\n⚠️ تعذر جلب التفاصيل — تحقق من الإنترنت", expected)
                    return@runOnUiThread
                }
                val blocked = snapshot.blocked.equals("true", true) || snapshot.blocked == "1"
                val active = com.rabie.tv2.domain.account.SubscriptionExpiry191.active(snapshot.expiry) && !blocked
                val text = StringBuilder()
                    .append("👤 المستخدم: ").append(user).append("\n")
                    .append("⏰ انتهاء الاشتراك: ").append(if (snapshot.expiry.isEmpty()) "غير محدد ♾️" else snapshot.expiry).append("\n")
                    .append(if (blocked) "⛔ الحالة: محظور" else if (active) "✅ الحالة: نشط" else "⏰ الحالة: منتهي").append("\n")
                    .append(if (snapshot.serverId.isEmpty()) "" else "🖥️ السيرفر: " + (snapshot.serverName ?: snapshot.serverId))
                    .toString()
                build(text, expected)
            }
        }
    }

    private fun build(message: String, expected: Long) {
        if (!valid(expected)) return
        val dialog = PremiumDialogBuilder152(screen).setTitle("👤 حسابي — Rabie Pro").setMessage(message).setPositiveButton("👍 حسناً", null).create()
        screen.showAccountDialog(dialog)
    }
}
