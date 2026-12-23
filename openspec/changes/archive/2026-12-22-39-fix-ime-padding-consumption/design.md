# Design

См. `proposal.md`.

## Причина

`InsetsPaddingModifierNode` в Compose Foundation вычисляет padding как
`consumedInsets (union(ancestorConsumed, insets)) - ancestorConsumedInsets`. В текущей цепочке
`AppNavHost`:

```
.padding(innerPadding)
.consumeWindowInsets(innerPadding)
.consumeWindowInsets(WindowInsets.navigationBars)
.imePadding()
```

К моменту измерения `imePadding()` в `ancestorConsumedInsets` уже включены `navigationBars`
(и `innerPadding`). Поэтому padding по низу равен `ime.bottom - navigationBars.bottom`, контент
заходит под клавиатуру на высоту навигационной панели, а `ImeAwareFieldGroup` прокручивает поле
к этому заниженному краю.

## Решение

Переставить модификаторы корневого `Box` так, чтобы `imePadding()` был внешним по отношению к
потреблению insets:

```
.fillMaxSize()
.imePadding()
.padding(innerPadding)
.consumeWindowInsets(innerPadding)
.consumeWindowInsets(WindowInsets.navigationBars)
```

`imePadding()` получает полную высоту IME (до него никто не потреблял insets), сжимает контент
до верхней границы клавиатуры и передаёт потреблённые IME-insets дочерним узлам. `padding` и
`consumeWindowInsets` для `innerPadding` и `navigationBars` применяются внутри и больше не
уменьшают IME-padding; вложенные `Scaffold` по-прежнему не дублируют системные отступы (R-107).

`LocalImeHeight` по-прежнему вычисляется в `AppNavHost` из `WindowInsets.ime` до любых
insets-модификаторов и совпадает с полной высотой клавиатуры.

## Проверка

- Инструментальный `ImeFieldGroupTest` (2 теста) и полный `connectedDebugAndroidTest` —
  регрессия единого компонента.
- Дополнительно фиксируется проверка исходника/порядка модификаторов в тесте, чтобы
  `consumeWindowInsets` не оказался снова перед `imePadding()` (JVM-тест читает
  `AppNavHost.kt` и проверяет относительный порядок вхождений в цепочке корневого `Box`).
- Обязательная ручная проверка владельца на реальном устройстве: форма редактирования
  тренажёра → «Новая ступень, кг», клавиатура не перекрывает поле и кнопку «Добавить».
