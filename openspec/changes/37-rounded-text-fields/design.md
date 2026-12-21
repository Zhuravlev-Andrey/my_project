# Design

## Context

См. `proposal.md` — Why; требование — `specs/app-quality` («Скругление полей ввода»).

- В `docs/ux/design-system.md` уже закреплено: «Радиусы: карточка — 16 dp, поле и кнопка — 12 dp».
- В UI 31 использование `OutlinedTextField` в 7 файлах без `shape`; Material 3 по умолчанию даёт
  `OutlinedTextFieldDefaults.shape` (около 4 dp), поэтому поля выглядят острыми.
- Кнопки уже используют `MaterialTheme.shapes.medium` (12 dp) через `PrimaryButton` и др.

## Goals / Non-Goals

**Goals:**

- Все поля ввода (включая read-only селекторы и поля в диалогах) имеют скругление 12 dp и
  единый вид; существующие `testTag`, поведение, ошибки и доступность сохраняются.

**Non-Goals:**

- Не трогать `Card`/`Surface` вне полей, не менять цвета, отступы и тексты.
- Не вводить скриншот-тесты (R-100).

## Decisions

### 1. Общий компонент `AppOutlinedTextField`

- В `ui/components/AppTextField.kt` создаётся `@Composable fun AppOutlinedTextField(...)`,
  оборачивающий `OutlinedTextField` с `shape = MaterialTheme.shapes.medium` и
  делегированием используемых параметров (`value`, `onValueChange`, `modifier`, `enabled`,
  `readOnly`, `label`, `placeholder`, `supportingText`, `isError`, `singleLine`, `maxLines`,
  `keyboardOptions`, `keyboardActions`, `trailingIcon`, `colors` при необходимости).
- Все 31 `OutlinedTextField` в `ExerciseDetailScreen`, `MachineDetailScreen`,
  `WorkoutDetailScreen`, `WorkoutListScreen`, `ProgressScreen`, `RuleDetailScreen`,
  `WorkoutSessionScreen` заменяются на `AppOutlinedTextField`; параметры и `testTag` не меняются.
  Read-only селекторы в `ExposedDropdownMenuBox` получают тот же компонент (модификатор
  `menuAnchor` передаётся как есть).
- Альтернатива «проставить `shape = MaterialTheme.shapes.medium` в каждом из 31 вызова» проще,
  но оставляет риск пропустить новое поле; выбран общий компонент. При проблемах с типами
  параметров допускается вариант с явным `shape` на местах — поведение то же.

### 2. Проверки

- Существующие UI-тесты полей (`MachineDetailScreenTest`, `ExerciseDetailScreenTest`,
  `RuleDetailScreenTest`, `WorkoutSessionScreenTest`, `FontScale200Test`) должны проходить без
  изменения поведения; при необходимости добавить проверку наличия `testTag` и ввода.
- Визуальная проверка на эмуляторе/устройстве: форма тренажёра, упражнения, правила, селекторы,
  поля в диалогах (масса тела, создание тренировки).
- Обновить `docs/ux/design-system.md`: компонент поля ввода — `AppOutlinedTextField`, радиус
  12 dp; `docs/ux/screens.md` при необходимости (без дублирования требования).

## Risks / Trade-offs

- Обёртка может потерять редкий параметр `OutlinedTextField` → перечислить все используемые
  параметры и проверить компиляцией всех экранов; при необходимости добавить недостающий.
- Скругление меняет визуальный размер поля на несколько dp → проверить отсутствие обрезания
  подписи и ошибки на 100/150/200 % и в узких диалогах.

## Migration Plan

Миграция данных не требуется; откат — revert замены полей и удаление компонента.
