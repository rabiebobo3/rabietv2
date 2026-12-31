package com.rabie.tv2.core.storage
import com.rabie.tv2.core.common.diagnostics.Diag

/** Shared Firebase string adapter, independent of screen/auth/update state. */
internal fun text(c: com.google.firebase.database.DataSnapshot): String = firebaseString191(c)

internal fun firebaseString191(c: com.google.firebase.database.DataSnapshot): String {
    try { val value: Any? = c.getValue(); return if (value == null) "" else java.util.Objects.toString(value).trim() }
    catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e); return "" }
}
