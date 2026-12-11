package com.rabie.tv2

import com.rabie.tv2.data.storage.JsonStringListCodec;
import org.json.JSONArray;
import org.junit.Assert.*;
import org.junit.Test;

/** Real org.json is JVM-test-only; production continues using Android's implementation. */
class ProductionOrderCodecTest {
    @Test fun encoderMatchesOriginalJSONArrayWithSpecialCharacters() {
        val values = listOf("server/1", "عربي", "quote\"", "back\\slash", "line\nbreak", "|||", "")
        assertEquals(JSONArray(values).toString(), JsonStringListCodec().encode(values))
    }
    @Test fun savedValuesRoundTrip() {
        val values = listOf("server", "folder", "عربي", "")
        assertEquals(values, JsonStringListCodec().decode(JsonStringListCodec().encode(values)))
    }
    @Test(expected = org.json.JSONException::class) fun nullDocumentStillInvalid() {
        JsonStringListCodec().decode("null")
    }
}
