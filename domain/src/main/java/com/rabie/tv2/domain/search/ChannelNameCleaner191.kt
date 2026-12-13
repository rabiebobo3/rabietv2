package com.rabie.tv2.domain.search

/** Name-cleaning policy and per-session mapping cache; no Android or persistence dependency. */
class ChannelNameCleaner191(private val mappings: () -> Array<String>) {
    private val leading = Regex("^[#\\*\\|\\-_%\\s]+")
    private val language = Regex("(?i)(^|\\s)(ARABIC|ARAB)(\\s|$)")
    private val whitespace = Regex("\\s{2,}")
    private var cachedMappings: Array<String>? = null

    fun clean(raw: String): String {
        try {
            var text = raw.trim()
            if (text.isEmpty()) return text
            text = leading.replace(text, "").trim()
            text = language.replace(text, " ").trim()
            text = whitespace.replace(text, " ")
            if (cachedMappings == null) cachedMappings = mappings()
            for (line in cachedMappings ?: emptyArray()) {
                val split = line.indexOf("=>")
                if (split > 0) {
                    val old = line.substring(0, split).trim()
                    val replacement = line.substring(split + 2).trim()
                    if (old.isNotEmpty() && replacement.isNotEmpty() && (text == old || raw.trim() == old)) return replacement
                }
            }
            return if (text.isEmpty()) raw.trim() else text
        } catch (failure: Exception) {
            return raw
        }
    }
}
