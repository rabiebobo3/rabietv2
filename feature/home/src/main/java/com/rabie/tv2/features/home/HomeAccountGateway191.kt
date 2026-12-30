package com.rabie.tv2.features.home
import com.rabie.tv2.core.common.diagnostics.Diag


/**
 * Read-only account access for the home screen. Exposes only the fields the screen presents;
 * no DatabaseReference escapes the data layer.
 */
class HomeAccountGateway191 {
    fun load(user: String, onResult: (com.rabie.tv2.features.home.AccountSnapshot191?, String?) -> Unit) {
        try {
            com.google.firebase.database.FirebaseDatabase.getInstance().getReference("users").child(user).get()
                .addOnSuccessListener { snap ->
                    if (snap == null || !snap.exists()) { onResult(null, "missing"); return@addOnSuccessListener }
                    val expiry = value(snap.child("expiry"))
                    val serverId = value(snap.child("server_id"))
                    val blocked = value(snap.child("blocked"))
                    if (serverId.isEmpty()) { onResult(com.rabie.tv2.features.home.AccountSnapshot191(expiry, serverId, blocked, null), null); return@addOnSuccessListener }
                    try {
                        com.google.firebase.database.FirebaseDatabase.getInstance().getReference("servers").child(serverId).child("name").get()
                            .addOnSuccessListener { name -> onResult(com.rabie.tv2.features.home.AccountSnapshot191(expiry, serverId, blocked, value(name).ifEmpty { null }), null) }
                            .addOnFailureListener { onResult(com.rabie.tv2.features.home.AccountSnapshot191(expiry, serverId, blocked, null), null) }
                    } catch (e: Exception) { onResult(com.rabie.tv2.features.home.AccountSnapshot191(expiry, serverId, blocked, null), null) }
                }
                .addOnFailureListener { error -> onResult(null, error.message ?: "network") }
        } catch (e: Exception) { onResult(null, e.message ?: "unavailable") }
    }

    private fun value(c: com.google.firebase.database.DataSnapshot): String = try {
        val raw: Any? = c.getValue()
        if (raw == null) "" else java.util.Objects.toString(raw).trim()
    } catch (e: Exception) {
        Diag.swallowed(e)
        ""
    }
}
