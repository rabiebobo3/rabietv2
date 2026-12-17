package com.rabie.tv2

import com.google.gson.Gson;
import com.rabie.tv2.domain.model.ChannelRecord;
import com.rabie.tv2.domain.model.ServerRecord;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.main.MainActivity

class ModelCompatibilityTest {
    private val gson = Gson()
    private fun oldFields(value: Any): String = gson.toJsonTree(value).asJsonObject.also { it.remove("portalType") }.toString()
    private fun <T> filled(type: Class<T>): T {
        val json = gson.toJsonTree(type.getDeclaredConstructor().newInstance()).asJsonObject
        json.keySet().toList().forEach { key ->
            val value = json[key].asJsonPrimitive
            when {
                value.isString -> json.addProperty(key, "عربي-$key")
                value.isBoolean -> json.addProperty(key, true)
                else -> json.addProperty(key, 123456)
            }
        }
        return gson.fromJson(json, type)
    }
    @Test fun channelDefaultsSerializeExactlyLikeOldSchema() {
        assertEquals(gson.toJson(LegacyChannelRecord()), oldFields(com.rabie.tv2.domain.model.ChannelRecord()))
    }
    @Test fun serverDefaultsSerializeExactlyLikeOldSchema() {
        assertEquals(gson.toJson(LegacyServerRecord()), gson.toJson(com.rabie.tv2.domain.model.ServerRecord()))
    }
    @Test fun allChannelFieldsSerializeExactlyLikeOldSchema() {
        assertEquals(gson.toJson(filled(LegacyChannelRecord::class.java)), oldFields(filled(com.rabie.tv2.domain.model.ChannelRecord::class.java)))
    }
    @Test fun allServerFieldsSerializeExactlyLikeOldSchema() {
        assertEquals(gson.toJson(filled(LegacyServerRecord::class.java)), gson.toJson(filled(com.rabie.tv2.domain.model.ServerRecord::class.java)))
    }
    @Test fun oldChannelJsonLoadsIntoCompatibilityTypeAndBack() {
        val oldJson = gson.toJson(filled(LegacyChannelRecord::class.java))
        assertEquals(oldJson, oldFields(gson.fromJson(oldJson, com.rabie.tv2.domain.model.ChannelRecord::class.java)))
    }
    @Test fun oldServerJsonLoadsIntoCompatibilityTypeAndBack() {
        val oldJson = gson.toJson(filled(LegacyServerRecord::class.java))
        assertEquals(oldJson, gson.toJson(gson.fromJson(oldJson, com.rabie.tv2.domain.model.ServerRecord::class.java)))
    }
    @Test fun compatibilityClassNamesRemainStable() {
        assertEquals("com.rabie.tv2.features.main.MainActivity\$Ch", Class.forName("com.rabie.tv2.features.main.MainActivity\$Ch").name)
        assertEquals(ChannelRecord::class.java, Class.forName("com.rabie.tv2.features.main.MainActivity\$Ch").superclass)
        assertEquals("com.rabie.tv2.features.main.MainActivity\$Server", Class.forName("com.rabie.tv2.features.main.MainActivity\$Server").name)
        assertEquals(ServerRecord::class.java, Class.forName("com.rabie.tv2.features.main.MainActivity\$Server").superclass)
    }
    @Test fun standaloneModelsHaveNoOuterInstanceAndRetainMutability() {
        val channel = ChannelRecord().apply { n = "test"; resumePos = 42L }
        val server = ServerRecord().apply { id = "server"; isActive = "1" }
        assertEquals("test", channel.n); assertEquals(42L, channel.resumePos)
        assertEquals("server", server.id)
        assertTrue(com.rabie.tv2.domain.model.ChannelRecord() is ChannelRecord)
        assertTrue(com.rabie.tv2.domain.model.ServerRecord() is ServerRecord)
    }
    @Test fun providerKindIsOptionalForLegacyAndSurvivesRoundTrip() {
        val old = gson.fromJson("{}", com.rabie.tv2.domain.model.ChannelRecord::class.java)
        assertEquals("", old.portalType)
        old.portalType = "vod"
        assertEquals("vod", gson.fromJson(gson.toJson(old), com.rabie.tv2.domain.model.ChannelRecord::class.java).portalType)
    }

}
