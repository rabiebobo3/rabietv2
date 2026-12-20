package com.rabie.tv2.data.sources.stalker

import com.rabie.tv2.domain.sources.TextRequestTransport;
/** At most one recovery for a transport-failed page, never for arbitrary JSON text.
 * A recovered page is requested again, not skipped. Upstream reads current headers lazily. */
class StalkerRenewOnceTransport(
    private val upstream: TextRequestTransport,
    private val valid: () -> Boolean,
    private val renew: ((Boolean) -> Unit) -> Unit
) : TextRequestTransport {
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        if (!valid()) return
        var recovered = false
        var terminal = false
        fun success(body: String) { if (valid() && !terminal) { terminal = true; onSuccess(body) } }
        fun error(reason: String?) { if (valid() && !terminal) { terminal = true; onError(reason) } }
        upstream.get(url, ::success, { original ->
            if (valid() && !terminal && !recovered) {
                recovered = true
                var completed = false
                renew { ready ->
                    if (!completed && valid() && !terminal) {
                        completed = true
                        if (ready) upstream.get(url, ::success, ::error) else error(original)
                    }
                }
            }
        })
    }
}
