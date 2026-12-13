package com.rabie.tv2.presentation.adapters

import android.os.Handler;
import android.os.Looper;
import androidx.recyclerview.widget.RecyclerView;

/** Owns screen list transactions and the group adapter; no source/player/Activity dependency. */
internal class CatalogueListHost191 {
    private val main = Handler(Looper.getMainLooper())
    private val mutations = UiMutationQueue191()
    @Volatile private var closed = false
    lateinit var groupAdapter: CatalogueGroupAdapter191
    val groupReady get() = this::groupAdapter.isInitialized

    fun transaction(action: () -> Unit) {
        if (closed) return
        if (Looper.myLooper() == Looper.getMainLooper()) {
            mutations.submit { if (!closed) action() }
        } else {
            main.post { if (!closed) mutations.submit(action) }
        }
    }
    fun bind(view: RecyclerView, adapter: RecyclerView.Adapter<*>) {
        transaction {
            check(Looper.myLooper() == Looper.getMainLooper())
            view.adapter = adapter
        }
    }
    fun close() {
        closed = true
        if (Looper.myLooper() == Looper.getMainLooper()) mutations.close()
        else main.post { mutations.close() }
    }
}
