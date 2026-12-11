package data.storage

import java.io.File

actual class KeyValueStorage {
    private val dir = File(System.getProperty("user.home"), ".crates_catalog_data").apply { mkdirs() }

    actual fun getString(key: String): String? {
        val file = File(dir, sanitize(key))
        return if (file.exists()) file.readText() else null
    }

    actual fun putString(key: String, value: String) {
        val file = File(dir, sanitize(key))
        file.writeText(value)
    }

    // Убираем недопустимые для Linux символы
    private fun sanitize(key: String): String {
        return key.replace(Regex("[^a-zA-Z0-9.-]"), "_")
    }
}
