# Tasks

## 1. Компактное расположение поля над клавиатурой

- [x] 1.1 Убрать запас 64 dp и `ImeScrollBottomSpacer()` из `ui/components/ImeFieldGroup.kt` и форм (тренажёр, упражнение, правило, тренировка, сессия); вернуть штатный `bringIntoView()`. Проверка — `./gradlew compileDebugKotlin`, `ImeFieldGroupTest`.
- [x] 1.2 Проверить на эмуляторе API 37 с реальной Gboard, что поле «Новая ступень, кг» и кнопка «Добавить» видны над клавиатурой с зазором не более 32 dp. Проверка — замер bounds поля и окна IME.

## 2. Версия, сборки и проверки

- [x] 2.1 Поднять версию в `app/build.gradle.kts` до `versionCode 9` / `versionName "1.1.5"`; прогнать `./gradlew test lintDebug` и профильные instrumented-тесты (`ImeFieldGroupTest`, `MachineDetailScreenTest`, `AppNavHostTest`, формы). Проверка — успешные прогоны.
- [x] 2.2 Собрать `./gradlew assembleDebug assembleRelease`, установить и запустить release APK на эмуляторе API 37; зафиксировать SHA-256. Проверка — успешный запуск, SHA-256 в отчёте.

## 3. Документация, решение и срез

- [x] 3.1 Зафиксировать `R-118` в `docs/product/decisions.md`, `C-35` в `docs/state/conflicts.md`, обновить `docs/ux/design-system.md`, `docs/ux/screens.md`, `docs/state/testing-report.md`. Проверка — `python3 scripts/check_docs.py`.
- [x] 3.2 Обновить `docs/state/current.md` (версия `1.1.5`, change `41`, SHA-256 release APK, ручная проверка за владельцем, до 200 строк). Проверка — `python3 scripts/check_docs.py`, `openspec validate 41-ime-compact-clearance --strict --no-interactive`, `python3 scripts/check_ui_strings.py`.

## Workflow follow-up

- Заархивировать change `41-ime-compact-clearance` после проверок; передать владельцу `app-release.apk` (`1.1.5`).
