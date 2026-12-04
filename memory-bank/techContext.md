# Tech Context

## Стек (проверено)

- Android, Kotlin 2.2.10, Compose BOM 2026.02.01, Material 3.
- AGP 9.5.1, Gradle 9.6.0; Java source/target 11, Gradle daemon JDK 25.
- compileSdk/targetSdk 37, minSdk 24; namespace/applicationId `com.example.myapplication`.
- Один модуль `:app`; версии — `gradle/libs.versions.toml`.
- Configuration cache включён (`gradle.properties`); foojay resolver в `settings.gradle.kts`.

## Планируемые зависимости (подключить на этапе 5)

Версии фиксируются в `gradle/libs.versions.toml` при подключении, не в этом файле.

- Room: `androidx.room:room-runtime`, `room-ktx`, компилятор через KSP
  (`androidx.room:room-compiler`); плагин KSP версии, совместимой с Kotlin 2.2.10.
- Lifecycle: `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`.
- Navigation: `androidx.navigation:navigation-compose`.
- Корутины: `kotlinx-coroutines-android`.
- Сериализация: `kotlinx-serialization-json` + плагин `kotlin-serialization`
  (бэкап и типизированные маршруты).
- Тесты Room: `androidx.room:room-testing` (миграции, `MigrationTestHelper`).

Не добавлять: сеть (Retrofit/OkHttp), аккаунты, аналитику, crash-reporting, DI-фреймворки
(Hilt/Koin) — решение ADR-008.

## Структура пакетов (план, ADR-007)

```
com.example.myapplication
├── MyApplication.kt          # создаёт AppContainer
├── MainActivity.kt           # setContent { AppNavHost() }
├── di/AppContainer.kt        # ручной DI
├── data/local/               # entity/, dao/, AppDatabase, DatabaseMigrations
├── data/repository/          # интерфейсы и реализации
├── data/backup/              # JSON-экспорт/импорт, DTO
├── domain/                   # calc/, validation/, model/ (без Android)
└── ui/                       # navigation/, components/, screens/<feature>/, theme/
```

## Room и схемы

- `AppDatabase` — `version = 1`, `exportSchema = true`.
- Схемы коммитятся в `app/schemas/com.example.myapplication.data.local.AppDatabase/`
  (каталог задаётся KSP-аргументом `room.schemaLocation`).
- Миграции — явные `Migration(n, n+1)` в `DatabaseMigrations`; destructive fallback запрещён
  (ADR-011). Каждый шаг покрывается `MigrationTestHelper` в `androidTest`.
- Экспорт/импорт — JSON через SAF (ADR-010); формат и версия описаны в `systemPatterns.md`.

## Команды

- Сборка: `./gradlew build`
- Debug: `./gradlew assembleDebug`
- Установка: `./gradlew installDebug`
- Юнит-тесты: `./gradlew test`
- Инструментальные: `./gradlew connectedAndroidTest`
- Линт: `./gradlew lint`

## Ограничения и грабли

- Приложение полностью офлайн (ADR-004): не добавлять сеть, серверные API, аккаунты,
  синхронизацию и аналитику без пересмотра решения. Разрешения `INTERNET` нет.
- `app/src/main/start.kts` — черновик Room-модели в пакете `com.example.workout.data`.
  Лежит вне `java/`, не компилируется; зависимостей Room в `app/build.gradle.kts` нет.
  Служит источником модели, но не копируется как есть: схема v1 отличается (ADR-005/006/009),
  в ней `session.workout_name` (R-15) и нет `session_set.rir` (R-16).
- `app/src/main/AndroidManifest.xml`: сейчас `allowBackup="true"` и стандартные
  `backup_rules`/`data_extraction_rules`. Отключение облачного backup (ADR-012) запланировано
  на этап 4 (R-18).
- Release включает R8 (`optimization.enable = true`) с `packageScope` для androidx/kotlin/kotlinx.
- Keep-правила — в `app/src/main/keepRules/*.keep`, не в `proguard-rules.pro`.
  Для kotlinx.serialization и Room при необходимости добавить правила и проверить release.
- minSdk 24: `java.time` недоступен без core library desugaring — используем `Long`-таймстемпы.
- Нет CI, отдельного конфига линтера и продуктовых тестов; тесты в `app/src/test` и
  `app/src/androidTest` — шаблонные.
- `local.properties`, `.gradle/`, `build/` не коммитить; `*.jks`/`*.keystore` игнорируются.
