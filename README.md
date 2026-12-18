# my_project

Android-приложение «Треня» — офлайн-дневник и конструктор силовых тренировок на Kotlin и
Jetpack Compose. MVP реализован и проверен; репозиторий на этапе 8 «Подготовка к релизу»:
настроены release-сборка и подпись, подготовлены чек-лист релиза, юридические документы,
материалы Google Play и план закрытой беты (`docs/release/`). MVP-релиз — подписанный release
APK для установки вручную; публикация в Google Play вынесена после MVP (R-90).

## Стек

- Kotlin 2.2.10, Jetpack Compose (BOM 2026.02.01), Material 3
- AGP 9.5.1, Gradle 9.6.0
- minSdk 24, targetSdk 37
- Один модуль `:app`, namespace `com.example.myapplication`

## Команды

- Сборка: `./gradlew build`
- Debug-сборка: `./gradlew assembleDebug`
- Установка: `./gradlew installDebug`
- Юнит-тесты: `./gradlew test`
- Инструментальные тесты: `./gradlew connectedAndroidTest`
- Линт: `./gradlew lint`
- Release с R8: `./gradlew assembleRelease`
- AAB для Google Play: `./gradlew bundleRelease`
- Проверка change: `openspec validate <change> --strict --no-interactive`

## Инфраструктура

- CI: `.github/workflows/ci.yml` — сборка, тесты и `lintDebug` на каждый push/PR.
- Линтер: Android Lint (`abortOnError = true`, `checkDependencies = true`).
- Проверка границ слоёв: `app/src/test/java/com/example/myapplication/ArchitectureBoundaryTest.kt`.
- pre-commit: `.githooks/pre-commit` — блокирует служебные/секретные файлы и возможные секреты.
  Включить локально: `git config core.hooksPath .githooks`. Полные проверки Gradle можно включить
  переменной `RUN_GRADLE_CHECKS=1`.
- Системный облачный backup отключён (ADR-012).

## Документация

- `docs/state/` — этап, статусы, roadmap, вопросы.
- `docs/product/` — видение, user stories, глоссарий, решения владельца.
- `docs/architecture/` — обзор, модель данных, ADR.
- `docs/ux/` — потоки, экраны, дизайн-система, прототип.
- `docs/release/` — чек-лист релиза, политика, условия, FAQ, листинг, бета-отчёт.
- `openspec/specs/` — поведение реализованных функций, `openspec/changes/` — запланированные.

Правила работы и порядок чтения — в `AGENTS.md` и `docs/README.md`.
