# Технический контекст

Стек, зависимости, сборка и ограничения. Перенесено из прежнего memory bank (история в git)
2026-12-03. Команды также продублированы в `AGENTS.md` как краткая шпаргалка для агента.

## Стек (проверено)

- Android, Kotlin 2.2.10, Jetpack Compose (BOM 2026.02.01), Material 3.
- AGP 9.5.1, Gradle 9.6.0.
- `compileSdk`/`targetSdk` 37, `minSdk` 24.
- `namespace`/`applicationId` — `com.example.myapplication`.
- Один модуль `:app`; версии — `gradle/libs.versions.toml`.
- Configuration cache включён (`gradle.properties`); foojay resolver в `settings.gradle.kts`.
- `sourceCompatibility`/`targetCompatibility` — Java 11 (`app/build.gradle.kts`).
- Gradle daemon toolchain — 25 (`gradle/gradle-daemon-jvm.properties`). Это не то же самое, что
  Java source/target 11; в предыдущей формулировке «Java 11» смешивала эти понятия (C-12).

Источник: `gradle/libs.versions.toml`, `app/build.gradle.kts`, `gradle.properties`,
`settings.gradle.kts`, `gradle/gradle-daemon-jvm.properties`.

## Подключённые зависимости (этап 5)

Версии зафиксированы в `gradle/libs.versions.toml`.

- Room 2.8.5: `androidx.room:room-runtime`, `room-ktx`, компилятор через KSP
  (`androidx.room:room-compiler`, KSP `2.2.10-2.0.2`).
- Lifecycle 2.9.4: `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`.
- Корутины `kotlinx-coroutines-android` (и `kotlinx-coroutines-test` для JVM-тестов).
- Тесты Room: `androidx.room:room-testing`.
- В `gradle.properties` включено `android.disallowKotlinSourceSets=false`: AGP 9 с встроенным
  Kotlin требует, чтобы KSP регистрировал сгенерированные исходники, иначе конфигурация падает.

Ещё не подключено (этап 6): `navigation-compose`, `kotlinx-serialization-json`. Не добавлять: сеть
(Retrofit/OkHttp), аккаунты, аналитику, crash-reporting, DI-фреймворки (Hilt/Koin) — ADR-008.

Источник: `gradle/libs.versions.toml`, `app/build.gradle.kts`, `gradle.properties`.

## Структура пакетов (план, ADR-007)

```
com.example.myapplication
├── MyApplication.kt          # создаёт AppContainer
├── MainActivity.kt           # setContent { AppNavHost() }
├── di/AppContainer.kt        # ручной DI
├── data/local/               # entity/, dao/, AppDatabase, DatabaseMigrations
├── data/repository/          # интерфейсы и реализации
├── data/backup/              # после MVP: JSON-экспорт/импорт, DTO
├── domain/                   # calc/, validation/, model/ (без Android)
└── ui/                       # navigation/, components/, screens/<feature>/, theme/
```

Правило зависимостей (интерфейсы репозиториев в `domain`, реализации в `data`) принято
(R-41, ADR-026). Группировка по фичам — `[ПРЕДЛОЖЕНИЕ]`. См. `docs/architecture/overview.md`.
На этапе 5 реализованы `domain/catalog`, `data/local`, `data/catalog`, `di`, `ui/catalog`,
`ui/navigation`; остальные фичи — этап 6.

## Room и схемы

- `AppDatabase` — `version = 6`, `exportSchema = true`; 13 таблиц; схема v6.
- Схемы коммитятся в `app/schemas/com.example.myapplication.data.local.AppDatabase/` (каталог
  задаётся KSP-аргументом `room.schemaLocation`); сохранены `1.json`…`6.json`.
- Миграции — явные `Migration(n, n+1)` в `DatabaseMigrations`; destructive fallback запрещён
  (ADR-011). Каждый шаг v1→v6 покрывается `MigrationTestHelper` в `androidTest` (`MigrationTest`).
- Экспорт/импорт — после MVP (R-44): JSON через SAF (ADR-010); формат и версия — в
  `docs/architecture/data-model.md`.
- Сущности — в `data/local/entity`, enum-ы `SetKind`/`ExerciseStatus` хранятся стабильным
  текстовым кодом через `Converters`. `app/src/main/start.kts` остаётся историческим черновиком и
  не подключён к сборке (схема v1 отличается).

## Сборка и release

- Release включает R8 (`optimization.enable = true`) с `packageScope` для
  `androidx.**`, `kotlin.**`, `kotlinx.**`.
- Keep-правила — в `app/src/main/keepRules/*.keep`, не в `proguard-rules.pro`.
- Release с R8 и `lintVital` проверен на этапе 7 (`./gradlew assembleRelease`); при добавлении
  kotlinx.serialization/Room-правил перепроверять release.
- `versionCode = 1`, `versionName = "1.0"` в `app/build.gradle.kts`.

Источник: `app/build.gradle.kts`, `app/src/main/keepRules/rules.keep`.

## Команды

- Сборка: `./gradlew build`
- Debug: `./gradlew assembleDebug`
- Установка: `./gradlew installDebug`
- Юнит-тесты: `./gradlew test`
- Инструментальные: `./gradlew connectedDebugAndroidTest` (нужен эмулятор/устройство; проверено
  на API 37); `./gradlew connectedAndroidTest` — общий алиас.
- Линт: `./gradlew lint` / `./gradlew lintDebug`
- Release с R8: `./gradlew assembleRelease`
- Проверка change: `openspec validate <change> --strict --no-interactive`
- Выборочный instrumented-прогон одного класса:
  `./gradlew connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.myapplication.ui.e2e.WorkoutCycleE2ETest'`

Источник: `AGENTS.md`, `openspec/config.yaml`, `docs/state/testing-report.md`.

## Окружения

- `debug` — разработка и устройство/эмулятор; `release` — R8, подпись, магазин.
- `staging` как отдельное окружение не используется: сервера нет. При необходимости —
  internal-трек Google Play на этапе 8.

Источник: прежний memory bank (история в git).

## Ограничения и грабли

- Приложение полностью офлайн (ADR-004): не добавлять сеть, серверные API, аккаунты,
  синхронизацию и аналитику без пересмотра решения. Разрешения `INTERNET` нет.
- `app/src/main/start.kts` — черновик Room-модели в пакете `com.example.workout.data`. Лежит вне
  `java/`, не компилируется. Схема v1 перенесена в `data/local/entity`; файл оставлен как
  исторический черновик и не используется сборкой.
- `minSdk 24`: `java.time` недоступен без core library desugaring — используем `Long`-таймстемпы.
- `AndroidManifest.xml`: `allowBackup="false"`, `fullBackupContent="false"`;
  `res/xml/data_extraction_rules.xml` исключает все домены для cloud-backup и device-transfer
  (ADR-012, R-18). `backup_rules.xml` удалён.
- CI: `.github/workflows/ci.yml` запускает `./gradlew build lintDebug --no-daemon` на push/PR.
  Линтер — Android Lint (`abortOnError = true`, `checkDependencies = true`).
- Границы слоёв проверяются JVM-тестом `ArchitectureBoundaryTest` (ADR-026).
- pre-commit хук — `.githooks/pre-commit` (включается `git config core.hooksPath .githooks`);
  блокирует служебные/секретные файлы и возможные секреты.
- Тесты и качество (этап 7): JVM — конвертеры, валидация, расчёты/прогрессия, маппинг
  репозиториев и ViewModel, архитектура, политики манифеста/безопасности (`ManifestPolicyTest`),
  контраст WCAG AA (`ThemeContrastTest`); instrumented — DAO и схема/FK, миграции v1→v6,
  Compose-экраны, E2E-сценарии (`ui/e2e`: полный цикл тренировки, восстановление сессии,
  удаление тренировки с историей), доступность (`ui/a11y`: цели касания 48 dp, подписи, шрифт
  200 %), `PerformanceSmokeTest` (in-memory Room). Тестовые контейнеры изолированы
  (`support/TestAppContainer`: in-memory Room и `RecommendationRejectionStore`); тесты проходят
  на эмуляторе API 37 — JVM 146, instrumented 112, 0 падений. Отчёт и матрица ручной
  проверки — `docs/state/testing-report.md`.
- `local.properties`, `.gradle/`, `build/` не коммитить; `*.jks`/`*.keystore` игнорируются.
- Тема только светлая (R-42), динамический цвет отключён (R-58): `darkColorScheme` и
  динамические цвета не подключены.

Источник: прежний memory bank (история в git), `AndroidManifest.xml`, `app/src/main/start.kts`,
`app/src/main/java/com/example/myapplication/ui/theme/Theme.kt`.

## Связанные документы

- Архитектура: `docs/architecture/overview.md`
- Модель данных: `docs/architecture/data-model.md`
- Качество: OpenSpec `06-add-app-quality`
- ADR: `docs/architecture/adr/`
- Открытые вопросы: `docs/state/open-questions.md`
