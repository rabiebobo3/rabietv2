package com.rabie.tv2.data.sources

import com.rabie.tv2.domain.sources.TextRequestTransport;
import org.json.JSONObject
import java.util.Locale
/** At most one recovery for a failed page or an explicit authentication denial.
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
        fun error(reason: String?) { if (valid() && !terminal) { terminal = true; onError(reason) } }
        fun retry(original: String?) {
            if (!valid() || terminal) return
            if (recovered) { error(original); return }
            recovered = true
            var completed = false
            renew { ready ->
                if (!completed && valid() && !terminal) {
                    completed = true
                    if (ready) upstream.get(url, { body ->
                        if (StalkerAuthDenial191.isExplicit(body)) error("portal authentication denied")
                        else if (valid() && !terminal) { terminal = true; onSuccess(body) }
                    }, ::error) else error(original)
                }
            }
        }
        upstream.get(url, { body ->
            if (valid() && !terminal) {
                if (StalkerAuthDenial191.isExplicit(body)) retry("portal authentication denied")
                else { terminal = true; onSuccess(body) }
            }
        }, ::retry)
    }
}

/** Only explicit authentication failures justify a new handshake. A generic portal error
 * may be a subscription or content restriction and must not trigger credential renewal. */
private object StalkerAuthDenial191 {
    fun isExplicit(body: String): Boolean = try {
        val root = JSONObject(body)
        val candidates = listOfNotNull(root.optJSONObject("js"), root.optJSONObject("error"), root)
        candidates.any { obj ->
            listOf("error", "message", "error_message", "error_description", "code", "status").any { field ->
                val raw = obj.opt(field)
                if (raw == null || raw == JSONObject.NULL || raw is JSONObject) false else {
                    val text = raw.toString().trim().lowercase(Locale.ROOT)
                    text == "401" || text == "403" || text == "unauthorized" || text == "unauthorised" ||
                        text == "invalid token" || text == "token expired" || text == "expired token" ||
                        text == "invalid_token" || text == "token_expired"
                }
            }
        }
    } catch (_: Exception) { false }
}
