package com.rabie.tv2.domain.storage

/** Minimal persistence port: implementations own the storage mechanism. */
interface TextStore {
    fun read(key: String, defaultValue: String?): String?
    fun write(key: String, value: String)
}

/** Serialization boundary; domain repositories do not depend on Gson or Android. */
interface ListCodec<T> {
    fun decode(text: String): MutableList<T>?
    fun encode(values: List<T>): String
}
