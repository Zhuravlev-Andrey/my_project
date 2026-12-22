# Proposal: скруглённые поля ввода

## Why

В дизайн-системе закреплено скругление поля ввода 12 dp (`MaterialTheme.shapes.medium`), но
`OutlinedTextField` во всех экранах использует дефолт Material (~4 dp), поэтому поля выглядят
острыми и выбиваются из общего стиля карточек и кнопок.

## What Changes

- Вводится общий компонент-обёртка поля ввода в `ui/components/` с формой
  `MaterialTheme.shapes.medium` (12 dp) и делегированием параметров `OutlinedTextField`.
- Все поля ввода приложения (формы тренажёра, упражнения, правила, тренировки, сессии,
  диалоги, а также read-only селекторы тренажёра/правила) переводятся на общий компонент;
  поведение, подписи, ошибки, доступность и `testTag` сохраняются.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `app-quality`: требование к скруглению полей ввода 12 dp во всех формах и диалогах.

## Impact

- Новый `ui/components/AppTextField.kt` (обёртка `OutlinedTextField`).
- Экраны `ui/catalog/ExerciseDetailScreen.kt`, `MachineDetailScreen.kt`,
  `ui/program/WorkoutDetailScreen.kt`, `WorkoutListScreen.kt`,
  `ui/progress/ProgressScreen.kt`, `ui/progression/RuleDetailScreen.kt`,
  `ui/workout/WorkoutSessionScreen.kt`.
- UI-тесты полей; `docs/ux/design-system.md` / `screens.md` при необходимости.
- Логика, схема Room и JSON-формат не меняются.

## Out of Scope

- Скругление прочих поверхностей (карточки, `Surface` сводок правил) сверх уже заданных токенов.
- Тёмная тема, смена языка и фото упражнений.
- Изменение поведения, валидации и текстов полей.
