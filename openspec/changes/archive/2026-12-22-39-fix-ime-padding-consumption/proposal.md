# Proposal: исправление перекрытия поля клавиатурой из-за consumption insets

## Why

После change `38` владелец на реальном устройстве (Android 12) видит, что при вводе новой
ступени в форме редактирования тренажёра клавиатура примерно наполовину перекрывает поле ввода.
В `AppNavHost` `Modifier.consumeWindowInsets(innerPadding)` и
`Modifier.consumeWindowInsets(WindowInsets.navigationBars)` стоят перед `Modifier.imePadding()`:
Compose вычитает потреблённые предками insets из padding, поэтому `imePadding()` добавляет
высоту IME минус высота навигационной панели. Контент заканчивается ниже верхней границы
клавиатуры, и `ImeAwareFieldGroup` прокручивает поле к этому заниженному краю — нижняя часть
поля скрыта клавиатурой. Поведение уже закреплено требованием `app-quality` (R-115), меняется
только реализация.

## What Changes

- В `AppNavHost` порядок модификаторов корневого `Box`: `imePadding()` применяется до
  `padding(innerPadding)` и до `consumeWindowInsets(innerPadding)`/`consumeWindowInsets(navigationBars)`,
  чтобы использовать полную высоту IME без вычитания системных баров.
- Единый стандарт `ImeAwareFieldGroup`/`LocalImeHeight` сохраняется; высота IME по-прежнему
  читается до потребления insets.
- Добавляется регрессионная проверка порядка модификаторов (тест констант/исходника или
  инструментальная проверка, если harness позволяет) и обновляется отчёт о тестировании.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

Нет: требование `app-quality` «Единый стандарт видимости полей над клавиатурой» (R-115) уже
задаёт нужное поведение; change исправляет реализацию, не меняя требования.

## Impact

- `app/src/main/java/com/example/myapplication/ui/navigation/AppNavHost.kt`.
- Тесты/проверки и документация: `docs/product/decisions.md` (R-116),
  `docs/state/conflicts.md` (C-33), `docs/state/testing-report.md`, `docs/state/current.md`.
- Схема Room, JSON, логика и навигация не меняются.

## Out of Scope

- Изменение жестов/анимации системной клавиатуры и поведения диалогов.
- Отказ от edge-to-edge (R-107).
- Изменение визуальной вёрстки форм.
