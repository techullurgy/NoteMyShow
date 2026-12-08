package com.techullurgy.notemyshow.core.storage

/** Tiny persistent key/value abstraction implemented per platform. */
interface KeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String?)
}

class InMemoryKeyValueStorage : KeyValueStorage {
    private val values = mutableMapOf<String, String>()
    override fun getString(key: String): String? = values[key]
    override fun putString(key: String, value: String?) {
        if (value == null) values.remove(key) else values[key] = value
    }
}
