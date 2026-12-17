package com.rabie.tv2.domain.sources

/** The portal handler owns link renewal. A generic eager reprepare must not consume
 * the same error first or restart that selection while renewal is pending.
 * This does not change the independent six-second primary rescue deadline.
 */
object LiveErrorDispatch {
    fun handle(portalLive: Boolean, portal: () -> Unit, primary: () -> Boolean): Boolean {
        if (portalLive) { portal(); return true }
        return primary()
    }
    fun immediatePrimaryRetry(portalActive: Boolean): Boolean = !portalActive
}
