# Tasks

## 1. Общий компонент поля и замена полей

- [x] 1.1 Создать `ui/components/AppTextField.kt` с обёрткой `AppOutlinedTextField` над `OutlinedTextField` и `shape = MaterialTheme.shapes.medium` (12 dp), делегирующей используемые параметры. Проверка — `./gradlew compileDebugKotlin`.
- [x] 1.2 Заменить все 31 использование `OutlinedTextField` в `ExerciseDetailScreen`, `MachineDetailScreen`, `WorkoutDetailScreen`, `WorkoutListScreen`, `ProgressScreen`, `RuleDetailScreen`, `WorkoutSessionScreen` на `AppOutlinedTextField`, сохранив параметры, `testTag`, селекторы `ExposedDropdownMenuBox` и поведение. Проверка — `./gradlew compileDebugKotlin compileDebugAndroidTestKotlin`, `python3 scripts/check_ui_strings.py`.
- [x] 1.3 Проверить прохождение UI-тестов полей и визуально на эмуляторе/устройстве формы тренажёра, упражнения, правила, селекторы и поля в диалогах на 100/150/200 %; обновить `docs/ux/design-system.md` (компонент поля, радиус 12 dp). Проверка — целевые `connectedDebugAndroidTest` для тестов полей, ручная проверка, `python3 scripts/check_docs.py`.

## 2. Документация, решение и срез

- [x] 2.1 Зафиксировать расхождение дизайн-системы и кода в `docs/state/conflicts.md` (`C-NN`: поля должны быть 12 dp), решение `R-NN` в `docs/product/decisions.md`; обновить `docs/ux/screens.md` при необходимости. Проверка — `python3 scripts/check_docs.py`.
- [x] 2.2 Обновить `docs/state/current.md` (срез и активные changes, до 200 строк). Проверка — `python3 scripts/check_docs.py`, `openspec validate 37-rounded-text-fields --strict --no-interactive`.

## Workflow follow-up

- Заархивировать change `37-rounded-text-fields` и синхронизировать спеку `app-quality` после проверки владельцем.
