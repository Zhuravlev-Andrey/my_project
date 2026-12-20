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

Подключён `kotlinx-serialization-json` (change `24-json-export-import`); не подключён `navigation-compose`. Не добавлять: сеть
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
├── data/backup/              # JSON-экспорт/импорт через SAF, DTO
├── domain/                   # calc/, validation/, model/ (без Android)
└── ui/                       # navigation/, components/, screens/<feature>/, theme/
```

Правило зависимостей (интерфейсы репозиториев в `domain`, реализации в `data`) принято
(R-41, ADR-026). Группировка по фичам — `[ПРЕДЛОЖЕНИЕ]`. См. `docs/architecture/overview.md`.
На этапе 5 реализованы `domain/catalog`, `data/local`, `data/catalog`, `di`, `ui/catalog`,
`ui/navigation`; остальные фичи — этап 6.

## Room и схемы

- `AppDatabase` — `version = 7`, `exportSchema = true`; 14 таблиц; схема v7.
- Схемы коммитятся в `app/schemas/com.example.myapplication.data.local.AppDatabase/` (каталог
  задаётся KSP-аргументом `room.schemaLocation`); сохранены `1.json`…`7.json`.
- Миграции — явные `Migration(n, n+1)` в `DatabaseMigrations`; destructive fallback запрещён
  (ADR-011). Каждый шаг v1→v7 покрывается `MigrationTestHelper` в `androidTest` (`MigrationTest`);
  `MIGRATION_6_7` создаёт `machine_photo` (R-104, ADR-040).
- Экспорт/импорт — JSON через SAF (ADR-010, R-44, R-99, R-104); текущий `formatVersion` 2
  включает `machine_photo` (`jpegBase64`, лимит 2 МБ), импорт версии 1 без фото поддерживается;
  DAO бэкапа `BackupDao`, формат и версия — в `docs/architecture/data-model.md`.
- Сущности — в `data/local/entity`, enum-ы `SetKind`/`ExerciseStatus` хранятся стабильным
  текстовым кодом через `Converters`. `app/src/main/start.kts` остаётся историческим черновиком и
  не подключён к сборке (схема v1 отличается).

## Сборка и release

- Release включает полную оптимизацию R8 (`optimization.enable = true`) без частичного
  `packageScope`: частичная `packageScope`-оптимизация объединяла файловые фасады Kotlin
  collections и вызывала `IllegalAccessError` при запуске release APK (R-108, change `33`).
- Keep-правила — в `app/src/main/keepRules/*.keep`, не в `proguard-rules.pro`.
- Release с R8 и `lintVital` проверяется на этапе 7 (`./gradlew assembleRelease`); после установки
  release APK проверяется холодный запуск на эмуляторе/устройстве (`adb install -r`, запуск
  `MainActivity`, отсутствие `FATAL EXCEPTION`, активный экран); при добавлении
  kotlinx.serialization/Room-правил или изменении R8-настроек перепроверять release.
- Текущая версия в `app/build.gradle.kts`: `versionCode = 6`, `versionName = "1.1.2"` (hotfix
  change `33`; до этого — `versionCode = 5`, `"1.1.1"` в change `32`; `versionCode = 4`,
  `"1.1.0"` в changes `29` и `31`; `versionCode = 3`, `"1.0.2"` в change `30`; `versionCode = 2`,
  `"1.0.1"` в change `28`; релиз MVP 1.0 был `versionCode = 1`, `versionName = "1.0"`).
  Правило: перед каждой
  загрузкой в Google Play `versionCode` увеличивается на 1 (монотонно), `versionName` —
  человекочитаемая версия (`1.0`, `1.0.1`, `1.1`); `applicationId` после первой публикации не
  меняется (до публикации — Q-37, сейчас `com.example.myapplication`).
- Подпись release настраивается во `app/build.gradle.kts` только из внешних источников:
  Gradle-свойства или переменные среды `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`,
  `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`. Если заданы все четыре — создаётся
  `signingConfig` `release`; если нет — release собирается неподписанным (как в CI без секретов).
  Keystore и пароли в репозиторий не попадают (`*.jks`/`*.keystore` в `.gitignore`, проверка
  `.githooks/pre-commit`); резервная копия ключа хранится у владельца вне репозитория.
- Артефакты: `./gradlew assembleRelease` → `app/build/outputs/apk/release/` (MVP-релиз —
  подписанный APK для установки вручную); `./gradlew bundleRelease` →
  `app/build/outputs/bundle/release/app-release.aab` (для Google Play после MVP, R-90).

Источник: `app/build.gradle.kts`, `app/src/main/keepRules/rules.keep`,
`docs/release/release-checklist.md`.

## Команды

- Сборка: `./gradlew build`
- Debug: `./gradlew assembleDebug`
- Установка: `./gradlew installDebug`
- Юнит-тесты: `./gradlew test`
- Инструментальные: `./gradlew connectedDebugAndroidTest` (нужен эмулятор/устройство; проверено
  на API 37); `./gradlew connectedAndroidTest` — общий алиас.
- Линт: `./gradlew lint` / `./gradlew lintDebug`
- Release с R8: `./gradlew assembleRelease`
- AAB для Google Play: `./gradlew bundleRelease`
- Проверка change: `openspec validate <change> --strict --no-interactive`
- Выборочный instrumented-прогон одного класса:
  `./gradlew connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.myapplication.ui.e2e.WorkoutCycleE2ETest'`

Источник: `AGENTS.md`, `openspec/config.yaml`, `docs/state/testing-report.md`.

## Окружения

- `debug` — разработка и устройство/эмулятор; `release` — R8, подпись.
- MVP-релиз (R-90) — подписанный release APK, устанавливаемый на устройство вручную; серверной
  части и отдельного production-окружения нет. Google Play (AAB, internal/closed testing,
  production, поэтапный rollout) — после MVP.

Источник: прежний memory bank (история в git), `docs/release/release-checklist.md`,
`docs/product/decisions.md` (R-90).

## Процесс релиза и откат

1. Закрыть MVP-часть `docs/release/release-checklist.md` и ручные проверки этапа 7 (API 24,
   TalkBack, реальное устройство).
2. Проверить `./gradlew build lintDebug test`, при доступном эмуляторе —
   `connectedDebugAndroidTest`; собрать и подписать `./gradlew assembleRelease` (APK).
3. Установить подписанный APK на устройство, проверить запуск, полный цикл тренировки и
   обновление поверх предыдущей версии.
4. Передать APK пользователям (для личного использования — владельцу); замечания
   фиксировать в `docs/state/current.md`.
5. После MVP — публикация в Google Play: AAB (`./gradlew bundleRelease`), internal testing,
   closed testing (закрытая бета, `docs/release/beta-report.md`), production с поэтапным
   rollout; первые 24–72 часа следить за отзывами и Android vitals (этап 9).
6. Изменения схемы Room — только с явной миграцией (ADR-011); перед релизом схемы
   версионируются, destructive fallback запрещён. Данные хранятся только на устройстве, backup и
   перенос отключены (ADR-012): откат версии приложения на устройстве не вернёт данные.

План отката при инциденте: для APK — выпустить исправленную сборку с повышенным `versionCode`
(понижение версии Android не устанавливает); схему БД назад не откатывать. Для Google Play (после
MVP) — остановить rollout и выпустить hotfix с повышенным `versionCode`. Если проблема затрагивает
данные — предупредить пользователей и зафиксировать инцидент в `docs/state/current.md`.

Мониторинг: телеметрии, аналитики и crash-reporting в приложении нет (ADR-004); используются
logcat, глобальный обработчик необработанных исключений, а после MVP — отзывы Google Play,
Android vitals и сообщения на контакт поддержки (Q-38).

## Данные и приватность при релизе

- `allowBackup="false"`, `fullBackupContent="false"`, `dataExtractionRules` исключают все домены
  для cloud-backup и device-transfer (ADR-012).
- Разрешений нет, `INTERNET` отсутствует, сетевых/аналитических зависимостей нет
  (`ManifestPolicyTest`).
- Юридические материалы и ответы Data Safety: `docs/release/privacy-policy.md`,
  `docs/release/terms-of-use.md`, `docs/release/store-listing.md`.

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
  контраст WCAG AA (`ThemeContrastTest`); instrumented — DAO и схема/FK, миграции v1→v7,
  Compose-экраны, E2E-сценарии (`ui/e2e`: полный цикл тренировки, восстановление сессии,
  удаление тренировки с историей), доступность (`ui/a11y`: цели касания 48 dp, подписи, шрифт
  200 %), `PerformanceSmokeTest` (in-memory Room). Тестовые контейнеры изолированы
  (`support/TestAppContainer`: in-memory Room и `RecommendationRejectionStore`); тесты проходят
  на эмуляторе API 37 — JVM 191, instrumented 204, 0 падений (changes `29`, `31`). Отчёт и
  матрица ручной проверки — `docs/state/testing-report.md`.
- `local.properties`, `.gradle/`, `build/` не коммитить; `*.jks`/`*.keystore` игнорируются.
- Тема только светлая (R-42), динамический цвет отключён (R-58): `darkColorScheme` и
  динамические цвета не подключены.

Источник: прежний memory bank (история в git), `AndroidManifest.xml`, `app/src/main/start.kts`,
`app/src/main/java/com/example/myapplication/ui/theme/Theme.kt`.

## Связанные документы

- Архитектура: `docs/architecture/overview.md`
- Модель данных: `docs/architecture/data-model.md`
- Качество: OpenSpec `06-add-app-quality`
- Подготовка к релизу: `docs/release/README.md`
- ADR: `docs/architecture/adr/`
- Открытые вопросы: `docs/state/open-questions.md`
