package com.rabie.tv2.domain.catalogue

/** Pure timing decision for the legacy catalogue single/double-click interaction. */
object CatalogueClickGesturePolicy191 {
    const val DOUBLE_CLICK_WINDOW_MS = 350L

    fun usesLiveClickGesture(channelType: String?): Boolean = channelType == "live"

    /** Intentionally matches the legacy `now - last < 350` check, including an initial zero timestamp. */
    fun isSecondClick(lastClickTimeMs: Long, nowMs: Long): Boolean =
        nowMs - lastClickTimeMs < DOUBLE_CLICK_WINDOW_MS

    /** The delayed single-click callback fires at the inclusive edge and only for a pending click. */
    fun isSingleClickDue(lastClickTimeMs: Long, nowMs: Long): Boolean =
        lastClickTimeMs != 0L && nowMs - lastClickTimeMs >= DOUBLE_CLICK_WINDOW_MS
}
