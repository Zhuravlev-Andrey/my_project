# Tasks

## 1. Исправление порядка insets в AppNavHost

- [x] 1.1 В `AppNavHost` переставить модификаторы корневого `Box`: `.imePadding()` до `.padding(innerPadding)`, `.consumeWindowInsets(innerPadding)` и `.consumeWindowInsets(WindowInsets.navigationBars)`; поведение нижней навигации и `LocalImeHeight` сохранить. Проверка — `./gradlew compileDebugKotlin`.
- [x] 1.2 Добавить JVM-регрессионный тест порядка модификаторов: в `AppNavHost.kt` `imePadding()` встречается в цепочке корневого `Box` раньше `consumeWindowInsets(innerPadding)` и `consumeWindowInsets(WindowInsets.navigationBars)`. Проверка — `./gradlew test`.
- [x] 1.3 Прогнать `./gradlew test lintDebug` и `./gradlew connectedDebugAndroidTest` (эмулятор API 37), обновить debug-сборку `./gradlew assembleDebug installDebug`. Проверка — успешные прогоны, путь к APK.

## 2. Документация, решение и срез

- [x] 2.1 Зафиксировать `R-116` в `docs/product/decisions.md` (исправление порядка insets, уточняет R-115), `C-33` в `docs/state/conflicts.md`, добавить раздел change `39` в `docs/state/testing-report.md`. Проверка — `python3 scripts/check_docs.py`.
- [x] 2.2 Обновить `docs/state/current.md` (срез, завершённый change `39`, ручная проверка клавиатуры за владельцем, до 200 строк). Проверка — `python3 scripts/check_docs.py`, `openspec validate 39-fix-ime-padding-consumption --strict --no-interactive`, `python3 scripts/check_ui_strings.py`.

## Workflow follow-up

- Заархивировать change `39-fix-ime-padding-consumption` после проверки; передать владельцу обновлённую сборку для ручной проверки на устройстве.
