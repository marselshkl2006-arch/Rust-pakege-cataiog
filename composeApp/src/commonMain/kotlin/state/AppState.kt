package state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import data.storage.KeyValueStorage

@Stable
class AppState : ViewModel() {
    private val storage = KeyValueStorage()

    var isDarkTheme by mutableStateOf(storage.getString("theme") == "dark")
        private set

    var language by mutableStateOf(storage.getString("lang") ?: "ru")
        private set

    fun toggleTheme() {
        isDarkTheme = !isDarkTheme
        storage.putString("theme", if (isDarkTheme) "dark" else "light")
    }

    fun changeLanguage(language: String) {
        require(language in SUPPORTED_LANGUAGES) { "Unsupported language: $language" }
        this.language = language
        storage.putString("lang", language)
    }

    companion object {
        val SUPPORTED_LANGUAGES = listOf("ru", "en")
    }
}
