# Tasks

## 1. Единый компонент и провайдер IME

- [x] 1.1 Добавить `ui/components/ImeFieldGroup.kt`: `LocalImeHeight` и `ImeAwareFieldGroup`, который по фокусу вложенного поля и изменению высоты IME запрашивает `BringIntoViewRequester.bringIntoView()` после кадра. В `AppNavHost` вычислить `WindowInsets.ime` до `imePadding()`, обернуть контент в `CompositionLocalProvider(LocalImeHeight provides …)`; в `MachineDetailScreen` убрать `Modifier.imeNestedScroll()`. Проверка — `./gradlew compileDebugKotlin`.
- [x] 1.2 Перевести на `ImeAwareFieldGroup` форму тренажёра: поля названия/базового веса/заметки, `WeightOptionRow` (поле + удаление), строку новой ступени (поле + «Добавить»). Проверка — `MachineDetailScreenTest`, `./gradlew compileDebugAndroidTestKotlin`.
- [x] 1.3 Перевести на `ImeAwareFieldGroup` остальные формы: `WorkoutSessionScreen` (блок максимума, строка подхода, описание, `BodyWeightDialog`), `RuleDetailScreen` (название, успехи, строка правила), `ExerciseDetailScreen` (название, техника, отдых), `WorkoutDetailScreen` (название), `WorkoutListScreen.NameDialog`. Проверка — профильные UI-тесты (`RuleDetailScreenTest`, `ExerciseDetailScreenTest`, `WorkoutScreenTest`, `WorkoutSessionScreenTest`, `AppNavHostTest`) и `./gradlew compileDebugAndroidTestKotlin`.
- [x] 1.4 Добавить инструментальный `ImeFieldGroupTest`, имитирующий сжатие области контента при росте `LocalImeHeight`, и проверить прокрутку к полю группы; прогнать `./gradlew connectedDebugAndroidTest` (при доступном эмуляторе/устройстве) и `./gradlew test lintDebug`.

## 2. Документация, решение и срез

- [x] 2.1 Зафиксировать решение `R-115` в `docs/product/decisions.md` (единый стандарт видимости полей над клавиатурой, уточняет R-105/R-110), расхождение `C-32` в `docs/state/conflicts.md` (заявленный `imeNestedScroll` не обеспечивал видимость), обновить `docs/ux/screens.md` (SC-03 и общий стандарт форм), `docs/ux/design-system.md`, `docs/state/testing-report.md` (проверки change `38`, ручная проверка клавиатуры на устройстве за владельцем). Проверка — `python3 scripts/check_docs.py`.
- [x] 2.2 Обновить `docs/state/current.md` (срез, активные changes, известные проблемы, до 200 строк). Проверка — `python3 scripts/check_docs.py`, `openspec validate 38-unified-keyboard-visibility --strict --no-interactive`, `python3 scripts/check_ui_strings.py`.

## Workflow follow-up

- Собрать и установить debug-сборку (`./gradlew assembleDebug`, при устройстве — `./gradlew installDebug`), передать владельцу для ручной проверки; заархивировать change `38-unified-keyboard-visibility` после подтверждения.
