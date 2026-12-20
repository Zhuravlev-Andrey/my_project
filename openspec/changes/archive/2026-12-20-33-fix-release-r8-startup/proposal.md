# Proposal: исправление запуска release-сборки после 1.1.1

## Why

Владелец установил release APK 1.1.1 на телефон и не смог открыть приложение. На эмуляторе API 37
воспроизведено падение при старте: `InitializationProvider` падает с
`IllegalAccessError: Class kotlin.collections.h extended by class nl is inaccessible`. Причина —
частичная оптимизация R8 с `optimization.packageScope = setOf("androidx.**", "kotlin.**",
"kotlinx.**")`: R8 объединил файловые фасады Kotlin collections и оставил один класс в другом
пакете, из-за чего наследник потерял доступ к package-private суперклассу. Debug- и
instrumented-тесты не запускают release-сборку, поэтому дефект не был пойман автоматически.

## What Changes

- Release-сборка использует полную оптимизацию R8 (`optimization.enable = true`) без частичного
  `optimization.packageScope`; это устраняет некорректное объединение классов Kotlin collections
  при старте.
- Версия поднимается до `versionCode 6`, `versionName "1.1.2"`.
- Добавляется проверка запуска release APK на эмуляторе/устройстве после установки: приложение
  должно открывать стартовый экран без падений; результат фиксируется в `testing-report.md` и
  `current.md`.
- Обновляются `docs/architecture/tech-context.md` (конфигурация R8), `docs/state/conflicts.md`
  (C-26), `docs/product/decisions.md` (R-108), `current.md` и SHA-256 нового APK.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `app-quality`: release-сборка с R8 MUST запускаться на устройстве/эмуляторе без падений
  и открывать стартовый экран.

## Impact

- `app/build.gradle.kts`: убрать `packageScope`, поднять версию.
- `docs/architecture/tech-context.md`, `docs/state/current.md`, `docs/state/testing-report.md`,
  `docs/state/conflicts.md`, `docs/product/decisions.md`.
- `openspec/changes/33-fix-release-r8-startup/specs/app-quality/spec.md`;
  пересборка подписанного `app-release.apk` и проверка запуска на эмуляторе API 37.

## Out of scope

- Изменение функциональности приложения и пользовательского интерфейса.
- Добавление новых зависимостей и изменение схемы Room/JSON.
- Публикация в Google Play и вопросы Q-37…Q-41 (R-90).
