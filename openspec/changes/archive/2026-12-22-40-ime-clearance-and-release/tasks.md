# Tasks

## 1. Запас над клавиатурой

- [x] 1.1 В `ui/components/ImeFieldGroup.kt` добавить запас 64 dp в `ImeAwareFieldGroup` (расширенный `Rect` в `bringIntoView`) и компонент `ImeScrollBottomSpacer()` (80 dp при `LocalImeHeight > 0.dp`). Проверка — `./gradlew compileDebugKotlin`.
- [x] 1.2 Добавить `ImeScrollBottomSpacer()` в конец прокручиваемых форм: `MachineDetailScreen`, `ExerciseDetailScreen`, `RuleDetailScreen`, `WorkoutDetailScreen`, `WorkoutSessionScreen` (страница упражнения). Проверка — профильные UI-тесты.
- [x] 1.3 Обновить `ImeFieldGroupTest`: проверить зазор не менее 60 dp между группой и низом вьюпорта при открытой клавиатуре. Проверка — `./gradlew connectedDebugAndroidTest` (класс `ImeFieldGroupTest`).

## 2. Версия, сборки и правило

- [x] 2.1 Поднять версию в `app/build.gradle.kts` до `versionCode 8`/`versionName "1.1.4"`; обновить правило в `AGENTS.md`: после каждого изменения обновлять debug- и release-сборки и сообщать пути к APK. Проверка — `python3 scripts/check_docs.py`, `./gradlew assembleDebug assembleRelease`.
- [x] 2.2 Прогнать `./gradlew test lintDebug`, профильные instrumented-тесты форм и `ImeFieldGroupTest`; проверить на эмуляторе API 37 с реальной Gboard, что поле «Новая ступень, кг» выше границы IME. Проверка — успешные прогоны, отчёт в `docs/state/testing-report.md`.

## 3. Документация, решение и срез

- [x] 3.1 Зафиксировать `R-117` в `docs/product/decisions.md`, `C-34` в `docs/state/conflicts.md`, обновить `docs/state/testing-report.md` (проверки change `40`, ручная проверка на устройстве за владельцем). Проверка — `python3 scripts/check_docs.py`.
- [x] 3.2 Обновить `docs/state/current.md` (срез, версия сборки, SHA-256 release APK, мониторинг, до 200 строк). Проверка — `python3 scripts/check_docs.py`, `openspec validate 40-ime-clearance-and-release --strict --no-interactive`, `python3 scripts/check_ui_strings.py`.

## Workflow follow-up

- Заархивировать change `40-ime-clearance-and-release` после проверок; передать владельцу `app-release.apk` (`1.1.4`) и попросить проверить ввод новой ступени на устройстве.
