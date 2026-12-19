# Design

## Context

См. `proposal.md`. Сейчас `Theme.kt` использует стандартные `Purple40`/`PurpleGrey40`/`Pink40`,
`AppNavHost.kt` показывает буквенные заглушки `Т/У/С/П/Е`, `MoreScreen.kt` состоит из трёх
`Button`, а `WorkoutSessionScreen.kt` содержит приватный `ExerciseStatusChip` без иконки.
`WorkoutListScreen.kt` создаёт FAB с текстом `+` и стандартной скруглённой формой Material 3.

## Goals / Non-Goals

**Goals:**

- Ввести полную светлую палитру Material 3 и семантические статусы с проверкой контраста.
- Сделать единые компоненты кнопок, иконок, статуса, диалогов и верхней панели в
  `ui/components/`.
- Перевести нижнюю навигацию на Material Symbols и компактные подписи, а «Ещё» — на строки
  списка.
- Исправить форму FAB «+» на круглую (R-88) и убрать текстовые символы-иконки.
- Подготовить семантические токены к будущей тёмной теме, не включая её (R-42).

**Non-Goals:**

- Реализация тёмной темы, RTL и новых локалей.
- Финальный аудит HIGAgentSkills (change `26`).
- Поведенческие правки списков/сессий/прогресса (changes `20`–`24`).
- Массовая миграция всех старых строк в `strings.xml` (change `25`).

## Decisions

### 1. Палитра

Полная светлая схема: `primary #0061A4`, `onPrimary #FFFFFF`, `primaryContainer #D1E4FF`,
`onPrimaryContainer #001D36`; `secondary #535F70`, `onSecondary #FFFFFF`,
`secondaryContainer #D7E3F7`, `onSecondaryContainer #101C2B`; `tertiary #8A4F00`,
`onTertiary #FFFFFF`, `tertiaryContainer #FFDDB3`, `onTertiaryContainer #2B1700`;
`background/surface #FAFCFF`, `onSurface #191C20`, `surfaceVariant #DEE3EA`,
`onSurfaceVariant #41484D`, `outline #73777C`; `error #BA1A1A`, `onError #FFFFFF`,
`errorContainer #FFDAD6`, `onErrorContainer #410002`.

Семантические статусы: `BELOW` `#FFDAD6/#410002`, `NORMAL` `#E6E8EB/#1D1B20`, `ABOVE`
`#D7F0DB/#0B3B16`, `SKIPPED` `#E2E2E2/#444444`, `COMPLETED` `#D7E3FF/#1B3A6B`. Все пары
проверяются тестом `ThemeContrastTest` (порог 4,5:1). Альтернатива — зелёная/бирюзовая палитра —
отклонена: конфликтует с семантикой `ABOVE` и успеха.

### 2. Иконки

Небольшой набор иконок Material Symbols импортируется как векторные drawable в
`res/drawable/` (без тяжёлой зависимости `material-icons-extended`): вкладки, `add`, `delete`,
`more_vert`, `arrow_back`, `chevron_right`, статусы. Если позже иконок станет много — можно
рассмотреть `material-icons-extended`, но в этом change векторный набор предпочтителен.

Нижняя навигация: `NavigationBarItem` с `Icon` 24 dp и подписью `labelSmall` (11 sp,
`letterSpacing = 0sp`), `maxLines = 1`, уменьшенными горизонтальными отступами. Поведение на
150–200 % — открытый вопрос; до ответа подписи остаются видимыми, тест проверяет обычный масштаб.

### 3. Компоненты

В `ui/components/`:

- `PrimaryButton`, `SecondaryButton`, `TextAction`, `DestructiveButton` (error-цвет, не primary);
- `IconAction` (`IconButton` 48 dp, Material Symbols, обязательный `contentDescription` или
  декоративный `null`);
- `AddFab` (`FloatingActionButton` с `CircleShape` и иконкой `add`);
- `AppTopBar` (`TopAppBar` с `IconAction` `arrow_back` вместо текстовой «Назад»);
- `ConfirmDialog` (заголовок, текст последствий, «Отмена» и destructive-подтверждение);
- `StatusBadge` (pill высотой ≥32 dp, иконка + текст `labelLarge`, семантический фон/контент,
  лёгкий контур/тень в цвет контейнера).

Компоненты используют только токены темы и не содержат бизнес-логики. Существующие экраны
переводятся на них по мере правок; полный аудит всех кнопок закрепляется тестами и change `25`.

### 4. «Ещё» и меню

`MoreScreen` использует `ListItem`/строки в `Card` с ведущей иконкой, заголовком, вторичной
подписью и `chevron_right`; порядок: «Прогресс», «Завершённые тренировки», «Данные».

## Risks / Trade-offs

- [Смена палитры и компонентов затрагивает много экранов] → сначала вводим токены и компоненты,
  затем тесты контраста и UI-тесты навигации/статусов; визуально проверяем ключевые экраны.
- [Подписи вкладок на 200 % могут не поместиться] → открытый вопрос 2; тест на 100 % и
  отдельная проверка 200 % после решения.
- [Векторные иконки нужно поддерживать вручную] → набор небольшой и фиксируется в
  `design-system.md`; при росте числа иконок пересмотреть зависимость.

## Migration Plan

1. Обновить тему и `ThemeContrastTest`.
2. Добавить иконки и компоненты, перевести `AppNavHost`, `MoreScreen`, FAB и статусы.
3. Обновить `design-system.md`, решения/спеки, прогнать тесты.

Откат — возврат предыдущих значений темы и компонентов; схема БД и данные не меняются.

## Open Questions

1. Финальные имена иконок Material Symbols для пяти вкладок и строк «Ещё» — подтвердить
   визуально (рекомендуемый набор в proposal).
2. Поведение подписей вкладок на масштабе 150–200 %: мягкие переносы в две строки или скрытие
   подписи с `contentDescription`?
3. Сохранять ли текущие `testTag` и семантику UI-тестов без изменений?
