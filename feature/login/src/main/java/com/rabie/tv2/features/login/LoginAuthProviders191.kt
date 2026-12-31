package com.rabie.tv2.features.login
import com.rabie.tv2.core.common.diagnostics.Diag

/** The only place that opens Firebase for the login screen. Presentation receives the handle. */
object LoginAuthProviders191 {
    fun database(): com.google.firebase.database.DatabaseReference? = try {
        com.google.firebase.database.FirebaseDatabase.getInstance().getReference()
    } catch (e: Exception) {
        com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e); null
    }

    fun snapshotText191(snapshot: com.google.firebase.database.DataSnapshot): String = try {
        snapshot.getValue()?.toString()?.trim().orEmpty()
    } catch (e: Exception) {
        com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e)
        ""
    }

    fun notifications() {
        try { com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("all") }
        catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }
    }
}
