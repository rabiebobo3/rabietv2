package com.rabie.tv2.data.sources

import java.io.File;
import java.io.Reader;
import java.io.StringReader;
import com.rabie.tv2.domain.sources.CatalogueReplySource191;

/** Internal transport reply contract. Opening never consumes/deletes a temporary reply;
 * the final consumer owns release, including rejected/cancelled replies. */
object CatalogueReplySource : CatalogueReplySource191 {
    private const val TEMP = "@catalogue135:"
    private const val SAVED = "@catalogue145:"
    fun file(body: String): File? = when {
        body.startsWith(TEMP) -> File(body.substring(TEMP.length))
        body.startsWith(SAVED) -> File(body.substring(SAVED.length))
        else -> null
    }
    override fun open(body: String): Reader {
        val file = file(body) ?: return StringReader(body)
        require(file.isFile && file.length() <= 256L * 1024 * 1024) { "Invalid catalogue source" }
        return file.reader(Charsets.UTF_8)
    }
    override fun release(body: String) { if (body.startsWith(TEMP)) file(body)?.delete() }

    /**148 MAC catalogue reader, relocated without changing traversal/file ownership. */
fun elements148(json: String?): Sequence<com.google.gson.JsonElement> = sequence {
    if (json == null) return@sequence
    val persistent = json.startsWith("@catalogue145:")
    val file = if (persistent) java.io.File(json.removePrefix("@catalogue145:")) else if (json.startsWith("@catalogue135:")) java.io.File(json.removePrefix("@catalogue135:")) else null
    val source: java.io.Reader = if (file != null) file.reader(Charsets.UTF_8) else java.io.StringReader(json)
    try {
        com.google.gson.stream.JsonReader(source).use { reader ->
            var depth = 0
            while (reader.peek() == com.google.gson.stream.JsonToken.BEGIN_OBJECT && depth < 6) {
                reader.beginObject(); depth++
                var found = false
                while (reader.hasNext()) {
                    val name = reader.nextName()
                    if ((name == "js" || name == "data" || name == "channels") &&
                        (reader.peek() == com.google.gson.stream.JsonToken.BEGIN_ARRAY || reader.peek() == com.google.gson.stream.JsonToken.BEGIN_OBJECT)) { found = true; break }
                    reader.skipValue()
                }
                if (!found) throw java.io.IOException("Invalid catalogue envelope")
            }
            if (reader.peek() != com.google.gson.stream.JsonToken.BEGIN_ARRAY) throw java.io.IOException("Expected catalogue array")
            reader.beginArray()
            while (reader.hasNext()) yield(com.google.gson.JsonParser.parseReader(reader))
            reader.endArray()
        }
    } finally { source.close(); if (!persistent) file?.delete() }
}
}
