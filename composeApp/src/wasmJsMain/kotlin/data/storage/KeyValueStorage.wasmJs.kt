package data.storage
import kotlinx.browser.localStorage
actual class KeyValueStorage {
    actual fun getString(key: String): String? = localStorage.getItem(key)
    actual fun putString(key: String, value: String) { localStorage.setItem(key, value) }
}
