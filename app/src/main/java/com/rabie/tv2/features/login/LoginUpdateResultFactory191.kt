package com.rabie.tv2.features.login

import com.google.firebase.database.DatabaseReference
import com.rabie.tv2.core.lifecycle.AndroidWindowHost191

/** Login-facing port; App composition supplies the Updates implementation. */
internal fun interface LoginUpdateResultFactory191 {
    fun create(
        host: AndroidWindowHost191,
        database: () -> DatabaseReference?
    ): (Int) -> Unit
}
