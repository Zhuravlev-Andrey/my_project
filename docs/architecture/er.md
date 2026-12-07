# ER-диаграмма v1

Уровень детализации: таблицы, ключи и связи; полные поля — в
`docs/architecture/data-model.md`.

```mermaid
erDiagram
    machine ||--o{ weight_option : has
    machine ||--o{ exercise : has
    plan ||--o{ workout : contains
    plan |o--o| workout : current
    workout ||--o{ workout_exercise : includes
    exercise ||--o{ workout_exercise : used_in
    set_scheme ||--o{ set_scheme_row : has
    set_scheme ||--o{ workout_exercise : schema
    exercise ||--o{ exercise_max : has
    progression_rule |o--o{ exercise : applies_to
    workout ||--o{ session : produces
    session ||--o{ session_exercise : has
    exercise ||--o{ session_exercise : used_in
    session_exercise ||--o{ session_set : has
    set_scheme_row |o--o{ session_set : snapshot_of

    machine {
        int id PK
        string name
        string type
        real base_weight_kg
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
    plan {
        int id PK
        int current_workout_id FK
        string name
    }
    workout {
        int id PK
        int plan_id FK
        string name
        int position
    }
    set_scheme {
        int id PK
        string name
    }
    set_scheme_row {
        int id PK
        int set_scheme_id FK
        int set_number
        real percent
        int reps_min
        int reps_max
        string kind
    }
    workout_exercise {
        int id PK
        int workout_id FK
        int exercise_id FK
        int set_scheme_id FK
        int position
    }
    exercise_max {
        int id PK
        int exercise_id FK
        real weight_kg
        int grid_position
        long set_on
    }
    progression_rule {
        int id PK
        string name
        int increase_after_successes
        int step_up_positions
        int step_down_positions
        boolean decrease_on_required_failure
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
        int set_scheme_row_id FK
        int set_number
        string kind
        int target_reps_min
        int target_reps_max
        real planned_percent
        real planned_weight_kg
        real weight_kg
        int reps
    }
```

- `session.workout_id` — `RESTRICT`; `CASCADE` не используется, сессии программы удаляются явно
  (ADR-024, R-35).
- `session.workout_name` — снимок названия (ADR-020).
- `session_set.rir` в MVP отсутствует (R-16).
