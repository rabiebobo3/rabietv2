package com.rabie.tv2.domain.sources

/** Builds the legacy API address; encoding supplied by platform adapter, no networking or logging. */
class XtreamApiAddress(private val encodeValue: (String) -> String) {
    fun build(host: String, username: String, password: String,
              action: String?, parameters: Map<String, String?>?): String {
        val address = StringBuilder(host + "/player_api.php?")
        address.append("username=").append(encodeValue(username))
        address.append("&password=").append(encodeValue(password))
        if (!action.isNullOrEmpty()) address.append("&action=").append(action)
        if (parameters != null) for ((name, value) in parameters) {
            if (!value.isNullOrEmpty()) address.append("&").append(name).append("=").append(encodeValue(value))
        }
        return address.toString()
    }
}
