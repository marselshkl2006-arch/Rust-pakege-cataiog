# Crates Catalog (KMP)

Кроссплатформенное приложение «Каталог крейтов» на Kotlin Multiplatform + Compose Multiplatform.

## Стек
- **Сеть:** Ktor, kotlinx.serialization, DTO с мапперами.
- **Хранилище:** `expect/actual` KeyValueStorage (Preferences на JVM, LocalStorage на Web).
- **Навигация:** Navigation 3 с кастомной `SceneStrategy` для Master-Detail.
- **Состояние:** ViewModel.

## Запуск
```bash
./gradlew :desktopApp:run
./gradlew :webApp:wasmJsBrowserDevelopmentRun
