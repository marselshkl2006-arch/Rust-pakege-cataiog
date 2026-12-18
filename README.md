# Crates Catalog (KMP)

Кроссплатформенное приложение «Каталог крейтов» на Kotlin Multiplatform + Compose Multiplatform.

## Таргеты
Проект собирается под **два таргета**:
- Desktop (JVM)
- Web (Wasm)

Android-таргет в этой итерации не настроен (нет Android SDK/плагинов),
поэтому `androidApp` не включён в сборку. iOS не включён (нет macOS).

## Стек
- **Сеть:** Ktor, kotlinx.serialization, DTO с мапперами.
- **Хранилище:** собственный `KeyValueStorage` через `expect/actual`.
  - JVM: файловый стор в `~/.crates_catalog_data` (`java.io.File`).
  - Web: `localStorage` браузера.
- **Навигация:** Navigation 3 (`NavDisplay`), типизированные `@Serializable` маршруты.
- **Адаптив (Master-Detail):** `rememberListDetailSceneStrategy()` из
  Material3 Adaptive Navigation3, метаданные `ListPane` / `DetailPane`.
- **Состояние:** ViewModel (`lifecycle-viewmodel-compose`).

## Запуск
```bash
./gradlew :desktopApp:run
./gradlew :webApp:wasmJsBrowserDevelopmentRun
Проверки
bash
./gradlew :composeApp:jvmTest
python3 tools/check-strings.py
Структура
composeApp/ — общий код (commonMain) и платформенные actual-реализации

desktopApp/ — точка входа Desktop

webApp/ — точка входа Web
