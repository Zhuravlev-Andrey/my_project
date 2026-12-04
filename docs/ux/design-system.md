# Дизайн-система

Состояние: заготовка. Ниже зафиксировано фактическое состояние шаблона и решения из
документов; полноценные токены и компоненты появятся на этапе 3.

## Основа

- Jetpack Compose, Material 3.
- Edge-to-edge: `enableEdgeToEdge()` в `MainActivity`.
- Русский интерфейс.
- Системная тёмная тема работает в MVP (R-21); ручной выбор темы — после MVP. Шаблон уже
  поддерживает `darkColorScheme` и динамические цвета.

Источник: `app/src/main/java/com/example/myapplication/MainActivity.kt`,
`app/src/main/java/com/example/myapplication/ui/theme/Theme.kt`,
`memory-bank/productContext.md`, `memory-bank/roadmap.md`.

## Цвета (фактический шаблон)

| Токен | Светлая тема | Тёмная тема |
|---|---|---|
| `primary` | `Purple40` `#6650A4` | `Purple80` `#D0BCFF` |
| `secondary` | `PurpleGrey40` `#625B71` | `PurpleGrey80` `#CCC2DC` |
| `tertiary` | `Pink40` `#7D5260` | `Pink80` `#EFB8C8` |

- На Android 12+ включён динамический цвет (`dynamicLightColorScheme`/`dynamicDarkColorScheme`).
- Остальные роли Material 3 не переопределены.
- Системная тёмная тема остаётся в MVP (R-21). `[НУЖНО РЕШЕНИЕ]` Оставлять ли динамический
  цвет.

Источник: `Color.kt`, `Theme.kt`.

## Типографика (фактический шаблон)

- `bodyLarge`: `FontFamily.Default`, `FontWeight.Normal`, 16 sp, line height 24 sp,
  letter-spacing 0.5 sp.
- Остальные стили — значения Material 3 по умолчанию.
- `[НУЖНО РЕШЕНИЕ]` Нужны ли отдельные стили для чисел веса/повторов и крупных показаний таймера.

Источник: `Type.kt`.

## Отступы и компоненты

- `[НУЖНО РЕШЕНИЕ]` Сетка отступов, радиусы, размеры touch targets и набор компонентов
  фиксируются на этапе 3.
- `[ПРЕДЛОЖЕНИЕ]` Минимальный touch target 48×48 dp; контраст WCAG AA (см. QA-09, QA-11).
- Базовые компоненты MVP: списки справочников, формы, карточка упражнения, строка подхода,
  таймер, календарь, график, диалоги подтверждения импорта/удаления.

## Доступность

- TalkBack, `contentDescription`, логичный порядок обхода.
- Touch targets и масштабирование шрифта — см. `docs/requirements/quality-attributes.md`
  (QA-08…QA-11).
- `[НУЖНО РЕШЕНИЕ]` Целевые пороги контраста и размеров.

## Тексты интерфейса

- Русский язык; тексты будут храниться в `app/src/main/res/values/strings.xml`.
- Сейчас в `strings.xml` только `app_name` = `My Application`.
- `[НУЖНО РЕШЕНИЕ]` Название приложения и терминология («тренировка», «сессия», «программа»)
  требуют утверждения.

## Связанные документы

- UX-потоки: `docs/ux/flows.md`
- Wireframes: `docs/ux/wireframes/`
- Качество: `docs/requirements/quality-attributes.md`
- Открытые вопросы: `docs/requirements/open-questions.md`
