# Proposal: удаление замены упражнения

## Why

Владелец пересмотрел необходимость замены упражнения в сессии: сценарий используется редко, а
поддержка требует отдельной ссылки в модели, правил наследования подходов и отдельной истории.
Пропуск упражнения остаётся нужным. Убрать замену — упростить экран тренировки, модель данных и
спеки.

## What Changes

- Оставить «Пропустить» и всё поведение пропуска (упражнение не считается успешным, серия не
  сбрасывается, шаблон не меняется).
- Убрать «Заменить» из карточки упражнения, диалог выбора заменяющего упражнения и связанные
  колбэки/методы ViewModel и репозитория.
- **BREAKING** модель данных: удалить поле `session_exercise.replaced_exercise_id` и его индекс;
  строки правила упражнения сессии всегда берутся у самого упражнения, а не у заменённого.
- Миграция Room v5→v6 (выполняется после change `14-rework-entity-deletion`), обновление схемы,
  тестов и спек `workout` и `progression`.
- Обновить ADR-025 (замена удалена, пропуск остаётся) и зафиксировать решение R-89.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `workout`: удаление требования и сценариев замены упражнения; пропуск сохраняется.
- `progression`: правила серии и статуса больше не упоминают замену.

## Impact

- `domain/workout/WorkoutModels`, `WorkoutRepository`, `data/workout/WorkoutRepositoryImpl`,
  `ui/workout/WorkoutSessionScreen`, `WorkoutSessionViewModel`, `ui/navigation/AppNavHost`.
- `data/local/entity/JournalEntities`, `AppDatabase` (v6), `DatabaseMigrations`
  (`MIGRATION_5_6`), `app/schemas/.../6.json`, `MigrationTest`.
- Тесты `WorkoutSessionScreenTest`, `WorkoutSessionViewModelTest`, `WorkoutRepositoryImplTest`,
  `MigrationTest`.
- `docs/architecture/data-model.md`, `docs/architecture/er.md`, ADR-025/ADR-038, R-89.

## Out of scope

- Удаление пропуска упражнения.
- Изменение порядка карточки, свайпа и таймера отдыха (change `13-refine-workout-screen`).
- Удаление сущностей и сохранение истории (change `14-rework-entity-deletion`).
- Старт тренировок и кнопки «+» (change `15-start-any-workout`).
