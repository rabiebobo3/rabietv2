package com.rabie.tv2.domain.sources

/** Platform-neutral effects required to authenticate an Xtream source before catalogue loading. */
interface XtreamLoginPort191 {
    fun online(): Boolean
    fun offline()
    fun showLoading()
    fun clearDebug()
    fun configure()
    fun credentialsReady(): Boolean
    fun missingCredentials()
    fun requestUserInfo(success: () -> Unit, error: (String?) -> Unit)
    fun isCurrent(): Boolean
    fun loadCatalogue()
    fun failed(error: String?)
}

/** Owns the ordered Xtream preflight/authentication transition, not Android presentation effects. */
class XtreamLoginCoordinator191(private val port: XtreamLoginPort191) {
    fun start() {
        if (!port.online()) {
            port.offline()
            return
        }
        port.showLoading()
        port.clearDebug()
        port.configure()
        if (!port.credentialsReady()) {
            port.missingCredentials()
            return
        }
        val terminal = java.util.concurrent.atomic.AtomicBoolean(false)
        try {
            port.requestUserInfo(
                success = { if (terminal.compareAndSet(false, true) && port.isCurrent()) port.loadCatalogue() },
                error = { message -> if (terminal.compareAndSet(false, true) && port.isCurrent()) port.failed(message) }
            )
        } catch (failure: Exception) {
            if (!terminal.compareAndSet(false, true)) throw failure
            if (port.isCurrent()) port.failed(failure.message)
        }
    }
}
