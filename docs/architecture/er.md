# ER-диаграмма v7

Уровень детализации: таблицы, ключи и связи; полные поля — в
`docs/architecture/data-model.md`. Синхронизировано с R-65…R-107 2026-12-20.

```mermaid
erDiagram
    machine ||--o| machine_photo : has
    machine ||--o{ weight_option : has
    machine ||--o{ exercise : has
    app_state |o--o| workout : current
    workout ||--o{ workout_exercise : includes
    exercise ||--o{ workout_exercise : used_in
    progression_rule |o--o{ exercise : applies_to
    progression_rule ||--o{ progression_rule_row : has
    exercise ||--o{ exercise_max : has
    workout |o--o{ session : produces
    session ||--o{ session_exercise : has
    exercise |o--o{ session_exercise : snapshot_of
    session_exercise ||--o{ session_set : has
    progression_rule_row |o--o{ session_set : snapshot_of
    session |o--o{ body_weight : records

    machine {
        int id PK
        string name
        real base_weight_kg
        string note
    }
    machine_photo {
        int machine_id PK
        blob jpeg
    }
    weight_option {
        int id PK
        int machine_id FK
        int position
        real value_kg
    }
    exercise {
        int id PK
        int machine_id FK
        int progression_rule_id FK
        string name
        int rest_seconds
    }
    app_state {
        int id PK
        int current_workout_id FK
    }
    workout {
        int id PK
        string name
        int position
    }
    workout_exercise {
        int id PK
        int workout_id FK
        int exercise_id FK
        int position
    }
    progression_rule {
        int id PK
        string name
        int successes_required
    }
    progression_rule_row {
        int id PK
        int rule_id FK
        int set_number
        real percent
        int reps
        string kind
    }
    exercise_max {
        int id PK
        int exercise_id FK
        real weight_kg
        int grid_position
        long set_on
    }
    session {
        int id PK
        int workout_id FK
        string workout_name
        timestamp started_at
        timestamp finished_at
        date local_date
    }
    session_exercise {
        int id PK
        int session_id FK
        int exercise_id FK
        int position
        string exercise_name
        string description
        string status
    }
    session_set {
        int id PK
        int session_exercise_id FK
        int progression_rule_row_id FK
        int set_number
        string kind
        int target_reps
        real planned_percent
        real planned_weight_kg
        real weight_kg
        int reps
    }
    body_weight {
        int id PK
        int session_id FK
        real weight_kg
        date local_date
    }
```

- `session.workout_id` — `SET NULL`: удаление тренировки сохраняет сессию со снимком названия
  (ADR-037, R-87).
- `session_exercise.exercise_id` — `SET NULL`: удаление упражнения сохраняет снимок в истории;
  `workout_exercise.exercise_id` — `RESTRICT`, связи шаблона удаляются явно в транзакции
  (ADR-037, R-87).
- `session.workout_name` — снимок названия (ADR-020).
- `session_set.rir` в MVP отсутствует (R-16).
- У `machine` нет типа (R-69); `weight_option.value_kg` редактируется (R-69).
- Строки подходов принадлежат `progression_rule` (ADR-029); ровно одна строка `CALCULATED`
  на правило.
- `body_weight` — отдельная append-only таблица (R-73, ADR-030).
- `machine_photo` — одно необязательное фото тренажёра (JPEG BLOB), читается списком отдельным запросом для миниатюры; удаляется каскадом вместе с
  тренажёром (R-104, ADR-040).
- Программы удалены; тренировка — верхний уровень, текущая — в `app_state` (R-83, ADR-034).
- Замена упражнения удалена: `session_exercise` не хранит `replaced_exercise_id`, пропуск
  остаётся (R-89, ADR-038).
