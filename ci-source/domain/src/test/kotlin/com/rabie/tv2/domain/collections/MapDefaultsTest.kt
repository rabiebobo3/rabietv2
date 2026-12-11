package com.rabie.tv2.domain.collections

import org.junit.Assert.*;
import org.junit.Test;

class MapDefaultsTest {
    @Test fun existingValueWins() { assertEquals("value",mapOf("key" to "value").valueOrDefaultCompat("key","default")) }
    @Test fun missingValueUsesDefault() { assertEquals("default",mapOf("key" to "value").valueOrDefaultCompat("other","default")) }
    @Test fun existingNullIsNotTreatedAsMissing() { assertNull(mapOf<String,String?>("key" to null).valueOrDefaultCompat("key","default")) }
    @Test fun nullKeyAndEmptyValueRemainValid() { assertEquals("",mapOf<String?,String>(null to "").valueOrDefaultCompat(null,"default")) }
    @Test fun defaultExpressionIsEvaluatedEagerlyEvenWhenPresent() {
        var count=0
        assertEquals("value",mapOf("key" to "value").valueOrDefaultCompat("key",run { count++; "default" }))
        assertEquals(1,count)
    }
    @Test fun lookupAndContainsOrderMatchesJavaDefaultMethod() {
        for (data in listOf(mapOf("key" to "value"),mapOf("key" to null),emptyMap<String,String?>())) {
            val trace=arrayListOf<String>()
            val map=object:Map<String,String?> by data {
                override fun get(key:String):String? { trace.add("get"); return data[key] }
                override fun containsKey(key:String):Boolean { trace.add("contains"); return data.containsKey(key) }
            }
            assertEquals(data.getOrDefault("key","default"),map.valueOrDefaultCompat("key","default"))
            assertEquals(if (data["key"]!=null) listOf("get") else listOf("get","contains"),trace)
        }
    }
}
