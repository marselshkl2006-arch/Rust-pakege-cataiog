package data

import data.storage.KeyValueStorage

/** Persistent cache of raw response bodies. */
class Cache {
    private val storage = KeyValueStorage()

    fun get(key: String): String? {
        return try {
            storage.getString("cache_$key")
        } catch (e: Exception) {
            null // Если чтение упало, считаем что кэша нет
        }
    }

    fun put(key: String, value: String) {
        try {
            storage.putString("cache_$key", value)
        } catch (e: Exception) {
            // Если не удалось сохранить кэш — игнорируем, чтобы не ломать работу приложения
            println("Cache save error: ${e.message}")
        }
    }
}
