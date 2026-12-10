# Design

## Context

См. `proposal.md` — Why. Текущее состояние: один модуль `:app`, только шаблон Empty Activity и
`MyApplication` с обработчиком исключений; Room, KSP, DI и слои `domain`/`data`/`ui` отсутствуют.
Стек и ограничения — `docs/architecture/tech-context.md`; схема — `docs/architecture/data-model.md`;
направление зависимостей `ui → domain ← data` и запрет Android/Room в `domain` — ADR-026 (тест
`ArchitectureBoundaryTest`). Срез поведения берётся из change `01-add-catalog` (создание
тренажёра: название, базовый вес, заметка; тип не запрашивается — R-69).

## Goals / Non-Goals

**Goals:**
- Один работающий вертикальный срез «Compose → ViewModel → репозиторий (`domain`) → реализация
  (`data`) → DAO → Room → Flow обратно», проверенный на эмуляторе/устройстве.
- Подключить Room+KSP, зафиксировать схему v1 со всеми 13 таблицами и экспортом схемы.
- Задать воспроизводимый шаблон фичи (пакеты, `UiState`, DI, маппинг на границе `data`).
- Сохранить зелёными сборку, lint и архитектурный тест.

**Non-Goals:**
- Полная реализация `catalog` (сетки весов, упражнения, редактирование/удаление), навигация,
  остальные фичи MVP.
- Миграции схемы (версия 1 — первая), экспорт/импорт, release-подпись, baseline profile.
- Пагинация, кэш в памяти, оптимизации чтения: объём данных мал.

## Decisions

1. **Полная схема v1 сразу, а не только `machine`.**
   Все 13 сущностей из `docs/architecture/data-model.md` описываются в `AppDatabase` версии 1.
   Причина: иначе каждая следующая фича этапа 6 добавляла бы таблицу и требовала миграцию; версия
   схемы фиксируется один раз. Альтернатива (только `machine` + миграции позже) отвергнута как
   более дорогая и рискованная. Границы среза задаются не схемой, а тем, что через UI/репозиторий
   проходит только `machine`.

2. **Сущности Room — только в `data/local/entity`; доменные модели и интерфейс репозитория — в
   `domain/catalog`.**
   Причина: ADR-026 запрещает использовать Room-сущности в UI и требует интерфейсы в `domain`.
   `data` маппит `MachineEntity → Machine` (доменная модель). Альтернатива (сущности как модели UI)
   отвергнута как нарушение границы.

3. **Ручной DI: `AppContainer` в `MyApplication`.**
   Причина: ADR-008 — без Hilt/Koin. `AppContainer` лениво создаёт `AppDatabase` и
   `MachineRepositoryImpl`; ViewModel получает зависимость через фабрику `viewModelFactory`.
   Альтернатива (глобальные синглтоны/SavedState) отвергнута по читаемости и тестируемости.

4. **Корутины и `Flow` для чтения, `suspend` для записи.**
   Причина: Room-ktx нативно поддерживает `Flow`; ViewModel собирает поток в `viewModelScope`.
   `UiState` — `sealed interface` (`Loading`, `Empty`, `Content(list)`, `Error`) и отдельный
   `isSaving`/поле формы. Разовые события не нужны: после вставки данные приходят через `Flow`.

5. **Enum-ы (`SetKind`, `ExerciseStatus`) — `TypeConverter` в стабильный текстовый код.**
   Причина: `data-model.md` требует код, а не имя константы. `SetKind` — `"REQUIRED"`,
   `"CALCULATED"`; `ExerciseStatus` — `"BELOW"`, `"NORMAL"`, `"ABOVE"`. Конвертеры в
   `data/local/Converters`.

6. **Связи и FK — строго по `data-model.md`.** `machine`↔`weight_option` CASCADE; ссылки на
   используемые `exercise`/`workout` — RESTRICT; `plan.current_workout_id` SET NULL; уникальные
   индексы (`weight_option(machine_id, position)`, `weight_option(machine_id, value_kg)` и др.).
   Циклический FK `plan.current_workout_id ↔ workout.plan_id` проверяется созданием схемы на
   этапе реализации; при проблеме — `defer_foreign_keys` на время транзакций или хранение
   `current_workout_id` без FK (отметить ADR, если понадобится).

7. **Один экран без библиотеки навигации.** `MainActivity.setContent { AppNavHost() }`, где
   `AppNavHost` пока — заглушка, показывающая `MachineListScreen`; `navigation-compose`
   подключается на этапе 6 вместе с нижней навигацией R-81. Причина: снизить объём среза, не
   вводить типизированные маршруты раньше времени.

8. **KSP совместимой с Kotlin 2.2.10 версии; `room.schemaLocation` → `app/schemas/`.**
   Верифицировано сборкой; сгенерированный JSON коммитится (ADR-011).

## Risks / Trade-offs

- [Room+KSP несовместимы с AGP 9.5.1/Kotlin 2.2.10] → собрать `assembleDebug` и `test` до
  написания UI; при конфликте зафиксировать рабочие версии в `libs.versions.toml`.
- [Циклический FK `plan`↔`workout` ломает создание схемы/удаление] → DAO-тест создания и удаления;
  при необходимости `defer_foreign_keys` или FK без `current_workout_id` + ADR.
- [Полная схема увеличивает объём среза] → механика копируется из `start.kts` с правками v1;
  UI/репозиторий только для `machine`.
- [Сгенерированная схема не совпадёт с `data-model.md`] → сверить `1.json` с таблицей v1 в
  ревью; расхождения исправить до коммита.
- [minSdk 24 без `java.time`] → время только `Long`; дата сессии — строка `yyyy-MM-dd`.

## Migration Plan

Схема создаётся впервые (`version = 1`), миграций нет. Откат — revert изменений сборки и удаление
`app/schemas/…/1.json` до первого релиза. `local.properties`/`build/` не коммитятся.

## Open Questions

Нет: версии зависимостей и точная конфигурация KSP решаются при реализации и проверяются сборкой,
не меняя подход; тема/навигация MVP — в change-ах этапа 6.
