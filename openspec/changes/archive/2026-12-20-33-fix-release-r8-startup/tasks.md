# Tasks

## 1. Исправление сборки

- [x] 1.1 В `app/build.gradle.kts` убрать `packageScope` из `optimization` release (оставить `enable = true`) и поднять версию до `versionCode 6`, `versionName "1.1.2"`. Проверка — `./gradlew assembleRelease`.
- [x] 1.2 Собрать подписанный release APK, установить на эмулятор API 37, запустить `MainActivity`, проверить отсутствие `FATAL EXCEPTION` в logcat и `topResumedActivity`; проверить установку `adb install -r` поверх предыдущей версии; вычислить SHA-256 APK. Проверка — вывод `adb`/logcat и `shasum`.

## 2. Документация и завершение

- [x] 2.1 Обновить `docs/architecture/tech-context.md` (R8 без `packageScope`), добавить `R-108` в `docs/product/decisions.md`, зафиксировать `C-26` в `docs/state/conflicts.md`, обновить `docs/state/testing-report.md` и `docs/state/current.md` (версия 1.1.2, SHA-256, инцидент и hotfix). Проверка — `python3 scripts/check_docs.py`, `openspec validate 33-fix-release-r8-startup --strict --no-interactive`.
- [x] 2.2 Проверить `./gradlew test lintDebug compileDebugAndroidTestKotlin`, `python3 scripts/check_ui_strings.py`, синхронизировать спеку `app-quality` и архивировать change. Проверка — команды успешны, `openspec validate --specs --strict --no-interactive`.

## Workflow follow-up

- Заархивировать change `33-fix-release-r8-startup` после проверки и синхронизировать спеку `app-quality`.
