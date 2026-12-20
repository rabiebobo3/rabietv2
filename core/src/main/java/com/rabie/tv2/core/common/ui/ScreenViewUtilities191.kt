package com.rabie.tv2.core.common.ui

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.rabie.tv2.domain.compat.RescueNames136
import com.rabie.tv2.core.common.diagnostics.Diag

internal fun normN116(s: String): String = RescueNames136.normalize(s)
internal fun rvOf(v: View): RecyclerView? { try { var pp: android.view.ViewParent = v.getParent(); while (pp != null) { if (pp is RecyclerView) return pp as RecyclerView; pp = pp.getParent(); } } catch (e: Exception) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(e) }; return null; }
