package com.rabie.tv2

object CatalogueJson135 {
fun elements(json: String?): Sequence<com.google.gson.JsonElement> = sequence {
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
