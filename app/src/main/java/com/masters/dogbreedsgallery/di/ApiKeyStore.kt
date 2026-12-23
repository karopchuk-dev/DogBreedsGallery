package com.masters.dogbreedsgallery.di

import android.content.Context

class ApiKeyStore(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("dog_api_settings", Context.MODE_PRIVATE)

    fun read(): String = preferences.getString("api_key", "").orEmpty()
        .takeIf { isValid(it) } ?: ""

    fun save(key: String) {
        val normalized = key.trim()
        require(normalized.isEmpty() || isValid(normalized))
        preferences.edit().putString("api_key", normalized).apply()
    }

    companion object {
        // HTTP header values must not contain non-ASCII characters, spaces or control characters.
        fun isValid(key: String): Boolean =
            key.isNotEmpty() && key.all { it in '!'..'~' }
    }
}
