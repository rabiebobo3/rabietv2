package com.rabie.tv2.data.storage

import com.google.gson.Gson;
import com.rabie.tv2.domain.storage.ListCodec;
import java.lang.reflect.Type;

/** Caller supplies the exact legacy type so persisted field names remain unchanged. */
class GsonListCodec<T>(private val type: Type, private val gson: Gson = Gson()) : ListCodec<T> {
    override fun decode(text: String): MutableList<T>? = gson.fromJson(text, type)
    override fun encode(values: List<T>): String = gson.toJson(values)
}
