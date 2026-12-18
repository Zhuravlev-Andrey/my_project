# Design

## Context

См. `proposal.md` — зачем нужен change. Текущее состояние:

- `session_exercise.replaced_exercise_id` (nullable, FK `exercise` `SET NULL`, индекс) хранит
  ссылку на заменённое упражнение; `WorkoutRepositoryImpl.buildExerciseView` берёт правило
  подходов у заменённого упражнения (`replacedExerciseId ?: exerciseId`).
- `WorkoutRepository.replaceExercise` меняет `exercise_id`, `exercise_name`, `replaced_exercise_id`
  и сбрасывает `status`/`skipped`; `WorkoutSessionScreen` показывает кнопку «Заменить» и диалог
  `ReplaceExerciseDialog`.
- Схема Room v4; change `14` переводит её на v5 (`exercise_id` nullable с `SET NULL`), поэтому
  этот change выполняется после `14` и даёт версию v6.
- Пропуск (`skipped`) и его обработка в истории/прогрессии остаются без изменений.

## Goals / Non-Goals

**Goals:**

- Убрать замену упражнения из UI, домена, репозитория и БД.
- Сохранить пропуск и все его эффекты.
- Сохранить данные существующих сессий при миграции v5→v6.

**Non-Goals:**

- Удалять пропуск упражнения.
- Менять поведение статусов, серии и рекомендаций, кроме удаления упоминаний замены.
- Менять экран тренировки в части порядка элементов (change `13`).

## Decisions

### 1. UI и ViewModel

- В `WorkoutSessionScreen` удаляются кнопка «Заменить», состояние `replaceTarget`, диалог
  `ReplaceExerciseDialog` и колбэк `onReplaceExercise`; кнопка «Пропустить» остаётся.
- `WorkoutSessionViewModel.replaceExercise` и `AppNavHost`-проброс колбэка удаляются.
- В `SessionExerciseView` удаляется `replacedExerciseId`; правило/название упражнения всегда
  относятся к самому упражнению сессии.

### 2. Домен, репозиторий и правило подходов

- Из `WorkoutRepository` и `WorkoutRepositoryImpl` удаляется `replaceExercise`; `buildExerciseView`
  использует `sessionExercise.exerciseId` как владельца правила вместо
  `replacedExerciseId ?: exerciseId`.
- Для активных сессий после change `14` `exercise_id` может быть `null` только в завершённых
  сессиях (удаление в незавершённой запрещено); `buildExerciseView` безопасно обрабатывает
  `null` (без правила и максимума).
- Альтернатива — оставить поле и методы, скрыв только кнопку — отклонена: мёртвая модель и
  миграционная сложность без пользовательской ценности.

### 3. Миграция v5 → v6

- `AppDatabase.version = 6`; `DatabaseMigrations.MIGRATION_5_6` пересоздаёт `session_exercise`
  без `replaced_exercise_id` и его индекса, копирует все остальные поля и строки, сохраняет FK
  `exercise_id` `SET NULL` (из change `14`) и `session_id` `CASCADE`.
- Схема экспортируется в `app/schemas/.../6.json`; `MigrationTest` проверяет v5→v6 с данными
  сессии, упражнения и подхода.
- Зависимость: change `16` применяется после `14` (базовая версия v5). Если `14` ещё не применён,
  миграция объединяется с изменением `session_exercise` из `14` от текущей версии схемы; номер
  версии остаётся следующим свободным.

### 4. Документация и тесты

- Обновить `docs/architecture/data-model.md`, `docs/architecture/er.md`; ADR-025 перевести в
  статус «заменён ADR-038 в части замены; пропуск остаётся», добавить ADR-038 и R-89.
- JVM-тесты: `WorkoutRepositoryImplTest` (правило берётся у своего упражнения, метода замены
  нет), `WorkoutSessionViewModelTest` (удалены тесты замены), `MigrationTest`.
- Compose-тесты: `WorkoutSessionScreenTest` — кнопки «Заменить» нет, «Пропустить» остаётся.

## Risks / Trade-offs

- [Потеря данных замены в старых сессиях] → в `session_exercise` уже сохранены `exercise_name`
  заменяющего и его подходы; удаление ссылки на заменённое не ломает историю.
- [Порядок миграций 14 и 16] → change `16` явно зависит от `14`; при отдельном применении номер
  миграции согласуется с текущей версией схемы, тест `MigrationTest` обязателен.
- [Кнопка «Пропустить» на экране] → она остаётся; сценарий пропуска и серия не меняются,
  проверяется существующими и обновлёнными тестами.

## Migration Plan

1. После применения change `14` поднять версию Room до 6, добавить `MIGRATION_5_6`, обновить
   сущность и экспортировать схему 6.
2. Прогнать `MigrationTest`, JVM- и Compose-тесты, `./gradlew build lintDebug test`.
3. Откат — возврат поля/методов и предыдущей схемы; данные совместимы, так как поле было
   nullable-ссылкой.

## Open Questions

Нет.
