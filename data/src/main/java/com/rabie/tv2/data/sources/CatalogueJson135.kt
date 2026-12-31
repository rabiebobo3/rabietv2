package com.rabie.tv2.data.sources
import com.rabie.tv2.domain.sources.CatalogueReplySource191

object CatalogueJson135 {
fun elements(json: String?, sourceAccess: com.rabie.tv2.domain.sources.CatalogueReplySource191 = CatalogueReplySource, valid: () -> Boolean = { true }): Sequence<com.google.gson.JsonElement> = sequence {
    if (json == null) return@sequence
    val source = sourceAccess.open(json)
    try {
        if (!valid()) return@sequence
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
            while (true) {
                if (!valid()) return@sequence
                if (!reader.hasNext()) break
                yield(com.google.gson.JsonParser.parseReader(reader))
            }
            reader.endArray()
        }
    } finally { source.close(); sourceAccess.release(json) }
}
}
