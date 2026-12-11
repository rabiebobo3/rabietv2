package com.rabie.tv2.data.storage

import com.rabie.tv2.domain.storage.ListCodec;
import org.json.JSONArray;

/** Exact existing Android JSON representation for ordering keys and values. */
class JsonStringListCodec : ListCodec<String> {
    override fun decode(text: String): MutableList<String> {
        val array = JSONArray(text)
        return (0 until array.length()).map { array.getString(it) }.toMutableList()
    }
    override fun encode(values: List<String>): String = JSONArray(values).toString()
}
