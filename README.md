# my_project

Android-приложение «Треня» — офлайн-дневник и конструктор силовых тренировок на Kotlin и
Jetpack Compose. MVP реализован, релиз 1.0 выпущен. Текущее состояние, этап и замечания — в
`docs/state/current.md` и `docs/state/roadmap.md`; материалы релиза — в `docs/release/`.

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
- Проверка согласованности документации: `python3 scripts/check_docs.py`

## Инфраструктура

- CI: `.github/workflows/ci.yml` — проверка согласованности документации, сборка, тесты и
  `lintDebug` на каждый push/PR.
- Линтер: Android Lint (`abortOnError = true`, `checkDependencies = true`).
- Проверка границ слоёв: `app/src/test/java/com/example/myapplication/ArchitectureBoundaryTest.kt`.
- pre-commit: `.githooks/pre-commit` — блокирует служебные/секретные файлы и возможные секреты,
  запускает проверку согласованности документации. Включить локально:
  `git config core.hooksPath .githooks`. Полные проверки Gradle можно включить переменной
  `RUN_GRADLE_CHECKS=1`.
- Системный облачный backup отключён (ADR-012).

## Документация

- `docs/methodology.md` — карта методологии: что читать, куда писать, как обрабатывать противоречия.
- `docs/state/` — этап, статусы, roadmap, вопросы, реестр расхождений (`conflicts.md`).
- `docs/product/` — видение, user stories, глоссарий, решения владельца.
- `docs/architecture/` — обзор, модель данных, ADR.
- `docs/ux/` — потоки, экраны, дизайн-система, прототип.
- `docs/release/` — чек-лист релиза, политика, условия, FAQ, листинг, бета-отчёт.
- `openspec/specs/` — поведение реализованных функций, `openspec/changes/` — запланированные.

Правила работы и порядок чтения — в `AGENTS.md`, `docs/README.md` и `docs/methodology.md`.
