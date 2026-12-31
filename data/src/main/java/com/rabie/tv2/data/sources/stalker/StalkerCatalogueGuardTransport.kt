package com.rabie.tv2.data.sources.stalker

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import com.rabie.tv2.data.sources.CatalogueReplySource

/** Streaming validation of catalogue envelopes, without another full live array in memory. */
class StalkerCatalogueGuardTransport(
    private val upstream: TextRequestTransport,
    private val valid: () -> Boolean,
    private val failure: () -> Unit
) : TextRequestTransport {
    override fun get(url: String, onSuccess: (String) -> Unit, onError: (String?) -> Unit) {
        if (!valid()) return
        upstream.get(url, { body ->
            if (valid()) {
                if (usable(body, valid) && valid()) onSuccess(body) else { CatalogueReplySource.release(body); if (valid()) { failure(); if (valid()) onError("invalid catalogue response") } }
            } else CatalogueReplySource.release(body)
        }, { error -> if (valid()) { failure(); if (valid()) onError(error) } })
    }
    companion object {
        private fun scanArray(reader: JsonReader, valid: () -> Boolean) {
            reader.beginArray()
            while (reader.hasNext()) {
                if (!valid()) throw java.io.InterruptedIOException("cancelled catalogue validation")
                reader.skipValue()
            }
            reader.endArray()
        }
        fun usable(body: String, valid: () -> Boolean = { true }): Boolean = try {
            JsonReader(CatalogueReplySource.open(body)).use { reader ->
                var array = false; var error = false
                reader.beginObject()
                while (reader.hasNext()) {
                    if (reader.nextName() != "js") { reader.skipValue(); continue }
                    when (reader.peek()) {
                        JsonToken.BEGIN_ARRAY -> { array = true; scanArray(reader, valid) }
                        JsonToken.BEGIN_OBJECT -> {
                            reader.beginObject()
                            while (reader.hasNext()) {
                                when (reader.nextName()) {
                                    "data", "categories" -> { if (reader.peek() == JsonToken.BEGIN_ARRAY) { array = true; scanArray(reader, valid) } else reader.skipValue() }
                                    "error" -> {
                                        error = error || when (reader.peek()) {
                                            JsonToken.NULL -> { reader.nextNull(); false }
                                            JsonToken.BOOLEAN -> reader.nextBoolean()
                                            JsonToken.NUMBER, JsonToken.STRING -> reader.nextString().trim().let {
                                                it.isNotEmpty() && it != "0" && !it.equals("false", true) && !it.equals("null", true)
                                            }
                                            else -> { reader.skipValue(); true }
                                        }
                                    }
                                    else -> reader.skipValue()
                                }
                            }
                            reader.endObject()
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
                array && !error && reader.peek() == JsonToken.END_DOCUMENT
            }
        } catch (_: Exception) { false }
    }
}
