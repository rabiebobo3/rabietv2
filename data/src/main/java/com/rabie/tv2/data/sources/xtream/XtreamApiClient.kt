package com.rabie.tv2.data.sources.xtream

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import com.rabie.tv2.domain.account.*

/** Source-response coordination only; not Firebase authentication or an account-security migration. */
class XtreamApiClient(
    private val transport: TextRequestTransport,
    private val cachedResponses: MutableMap<String, String>,
    private val cachedTimes: MutableMap<String, Long>,
    private val ttlMillis: Long,
    private val online: () -> Boolean,
    private val nowMillis: () -> Long,
    private val valid: () -> Boolean = { true }
) {
    fun fetch(address: () -> String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        if (!valid()) return
        val deliverError: (String?) -> Unit = { if (valid()) onError(it) }
        if (!online()) {
            deliverError("No Internet")
            return
        }
        val url = address()
        if (!valid()) return
        if (cachedResponses.containsKey(url) && cachedTimes.containsKey(url)) {
            if (nowMillis() - (cachedTimes[url] ?: 0L) < ttlMillis) {
                if (valid()) onSuccess(cachedResponses[url] ?: "")
                return
            }
        }
        if (!valid()) return
        transport.get(url, { response ->
            if (!valid()) {
                discardTemporaryResponse(response)
            } else if (acceptResponse(response, deliverError)) {
                if (!valid()) {
                    discardTemporaryResponse(response)
                } else {
                    if (!response.startsWith("@catalogue135:") && !response.startsWith("@catalogue145:") && response.length < 262144) {
                        cachedResponses[url] = response
                        cachedTimes[url] = nowMillis()
                    }
                    if (valid()) onSuccess(response) else discardTemporaryResponse(response)
                }
            }
        }, deliverError)
    }

    /** Match existing marker ownership: 135 is disposable, 145 is a persistent cache. */
    private fun discardTemporaryResponse(response: String) {
        if (response.startsWith("@catalogue135:")) {
            try { java.io.File(response.removePrefix("@catalogue135:")).delete() } catch (_: Exception) {}
        }
    }

    private fun acceptResponse(response: String, onError: (String?) -> Unit): Boolean {
        try {
            val obj = Gson().fromJson(response, JsonObject::class.java)
            if (obj.has("user_info")) {
                val info = obj.getAsJsonObject("user_info")
                val status = if (info.has("status")) info.get("status").asString.toLowerCase() else ""
                if (status.isNotEmpty() && status != "active" && status != "valid") {
                    onError("Account status: " + status)
                    return false
                }
            }
            if (obj.has("message")) {
                val message = obj.get("message").asString.toLowerCase()
                if (message.contains("invalid username") || message.contains("invalid password") ||
                    message.contains("expired") || message.contains("disabled")) {
                    onError(obj.get("message").asString)
                    return false
                }
            }
        } catch (_: Exception) {
            // Preserve existing permissive handling of non-object/file-backed responses.
        }
        return true
    }
}
