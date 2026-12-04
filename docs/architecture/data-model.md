# Модель данных

Схема Room v1 (MVP), перенесённая из `memory-bank/systemPatterns.md` (2026-12-03). Это
единственное место описания таблиц, полей и связей; требования к данным — в
`docs/requirements/data-requirements.md`, правила — в `docs/requirements/business-rules.md`.

## Общие соглашения

- Все id — `Long`, `autoGenerate` (`0` = не сохранён).
- Вес — кг (`Double`); время — `Long`, мс UTC; enum Room хранит стабильным текстовым кодом через
  TypeConverter (не именем константы).
- В факте (`session_set`) вес — снимок числом с базовым весом снаряда: правка сетки не меняет
  историю (ADR-003, R-06).
- `exercise_max` хранит снимок `weight_kg` и `grid_position` без базового веса; ссылки на
  `weight_option` нет (ADR-014, R-06).
- `weight_option.position` — задаваемый порядок ступени, не вычисляется.
- Текущая тренировка — `plan.current_workout_id`, а не флаг в `workout` (ADR-015). При
  завершении сессии она сдвигается на следующую по `position`; доступна ручная правка (R-22).
- В MVP одна программа; модель допускает несколько.
- Прогрессия — не более одного правила на упражнение; цели повторов берутся из схемы (ADR-013).
- Каскады v1: удаление тренажёра чистит его сетку (`CASCADE`); удаление используемых упражнения,
  схемы или тренировки запрещено (`RESTRICT`); `session_set.set_scheme_row_id` — `SET NULL`;
  `plan.current_workout_id` — `SET NULL`.
- По R-14 удаление программы с историей должно каскадно удалять сессии; это меняет
  `session.workout_id` с `RESTRICT` на каскадное поведение и оформляется ADR-018 со статусом
  «предложено».
- Завершённые сессии неизменяемы (R-12).

## Перечисления

### MachineType

`STACK`, `PLATE_LOADED`, `SMITH`, `DUMBBELL`, `BARBELL`, `KETTLEBELL`.

- `STACK` — блочный тренажёр с плитками.
- `PLATE_LOADED` — тренажёр с блинами.
- `SMITH` — Смит: вес блинов плюс гриф.
- `DUMBBELL` — гантели: вес одной гантели.
- `BARBELL` — штанга.
- `KETTLEBELL` — гиря.

Источник: `start.kts:29-48`, `systemPatterns.md`.

### SetKind

- `WARMUP` — разминочный, не участвует в прогрессе.
- `REQUIRED` — обязательный; провал даёт снижение.
- `EXTRA` — дополнительный; успех N тренировок подряд учитывается для повышения.

Источник: ADR-013, `systemPatterns.md`.

### ExerciseStatus

- `BELOW` — хотя бы один обязательный подход ниже `reps_min`; вес следует снижать.
- `NORMAL` — все обязательные не ниже `reps_min`, но не все рабочие достигли `reps_max`.
- `ABOVE` — все рабочие достигли `reps_max` и условия повышения выполнены.
- `null` — упражнение ещё не завершено.

Статус выставляется при завершении и не пересчитывается после правки шаблона. Завершённая сессия
неизменяема (R-12); до завершения статус может пересчитываться.

Источник: `systemPatterns.md`, R-07, R-12.

## Таблицы v1 (13)

| Таблица | Ключ / связи | Назначение |
|---|---|---|
| `machine` | PK `id` | Тренажёр/снаряд: `name`, `type` (`MachineType`), `base_weight_kg`, `note?` |
| `weight_option` | FK `machine_id` → `machine` CASCADE | Сетка весов: `value_kg`, `position`; unique(`machine_id`,`position`) |
| `exercise` | FK `machine_id` → `machine` RESTRICT | Упражнение: `name`, `technique?`, `rest_seconds` |
| `plan` | PK `id`; FK `current_workout_id` → `workout` SET NULL | Программа: `name`, текущая тренировка |
| `workout` | FK `plan_id` → `plan` CASCADE | Тренировка A/B: `name`, `position`; unique(`plan_id`,`position`) |
| `set_scheme` | PK `id` | Схема подходов: `name` |
| `set_scheme_row` | FK `set_scheme_id` CASCADE | Строка схемы: `set_number`, `percent`, `reps_min`, `reps_max`, `kind` (`SetKind`); unique(`set_scheme_id`,`set_number`) |
| `workout_exercise` | FK `workout_id` CASCADE, `exercise_id` RESTRICT, `set_scheme_id` RESTRICT | Упражнение в шаблоне: `position`; unique(`workout_id`,`position`) |
| `exercise_max` | FK `exercise_id` CASCADE | История максимумов: `weight_kg`, `grid_position?`, `set_on` |
| `progression_rule` | PK/FK `exercise_id` CASCADE | `increase_after_successes`, `step_up_positions`, `step_down_positions`, `decrease_on_required_failure` |
| `session` | FK `workout_id` RESTRICT (v1); R-14/ADR-018 предлагает каскадное удаление | Факт тренировки: `workout_name` (снимок, R-15), `started_at`, `finished_at?`, `local_date` |
| `session_exercise` | FK `session_id` CASCADE, `exercise_id` RESTRICT | Упражнение в сессии: `position`, `exercise_name`, `description?`, `status?`; unique(`session_id`,`position`) |
| `session_set` | FK `session_exercise_id` CASCADE, `set_scheme_row_id` SET NULL | Подход: `set_number`, `kind`, снимок целей (`target_reps_min/max?`, `planned_percent?`, `planned_weight_kg?`), `weight_kg`, `reps`; unique(`session_exercise_id`,`set_number`). `rir` в MVP не используется (R-16) |

## Индексы v1

Кроме PK и unique:

- `exercise(machine_id)`, `workout(plan_id)`, `session(workout_id)`, `session(local_date)`.
- `plan(current_workout_id)`.
- `workout_exercise(exercise_id)`, `workout_exercise(set_scheme_id)`.
- `exercise_max(exercise_id)`.
- `session_exercise(exercise_id)`, `session_set(session_exercise_id)`,
  `session_set(set_scheme_row_id)` — отдельный индекс на FK сохраняется, даже если его частично
  покрывает unique-индекс.

## Связи

```
machine 1 ── N weight_option
machine 1 ── N exercise
plan    1 ── N workout
plan    1 ── 0..1 workout (current_workout_id)
workout 1 ── N workout_exercise N ── 1 exercise
workout_exercise N ── 1 set_scheme 1 ── N set_scheme_row
exercise 1 ── N exercise_max
exercise 1 ── 0..1 progression_rule
workout 1 ── N session
session 1 ── N session_exercise N ── 1 exercise
session_exercise 1 ── N session_set N ── 0..1 set_scheme_row
```

ER-диаграмма v1: `docs/diagrams/er.md`.

## Жизненный цикл

### Справочники

- Удаление `machine` каскадно удаляет `weight_option`.
- Удаление `machine`, на котором есть `exercise`, запрещено.
- Удаление `exercise`, используемого в `workout_exercise` или `session_exercise`, запрещено.
- Удаление `set_scheme`, используемой в `workout_exercise`, запрещено; UI показывает, где она
  используется.

### Шаблон

- В v1 удаление `plan` каскадно удаляет `workout`, но `session.workout_id` `RESTRICT` блокирует
  удаление тренировки с историей.
- По R-14 удаление программы с историей разрешено с подтверждением и каскадно удаляет сессии и
  подходы; это изменение схемы оформляется ADR-018 (предложено).
- `plan.current_workout_id` при удалении тренировки становится `NULL`.
- Порядок тренировок задаётся `position`; после последней программа начинается заново.

### История

- `exercise_max` — append-only; актуальный максимум — самая поздняя запись по `set_on`.
- `session` создаётся при старте, `finished_at = null` — незавершённая; после завершения
  выставляется время. Незавершённая сессия сохраняет дату старта и при следующем запуске
  предлагает завершение или удаление (R-11). `session.workout_name` — снимок имени (R-15,
  ADR-020).
- Завершённая сессия неизменяема (R-12, ADR-019).
- `session_exercise` хранит снимок названия, описание и статус.
- `session_set` хранит снимок целей, роль и факт.
- `session_set.set_scheme_row_id` — `SET NULL`: удаление строки схемы не удаляет историю.

## Отличия от `start.kts`

Источник: ADR-005, ADR-006, ADR-009, ADR-013…016.

- Добавлена `session_exercise` — связь сессии и упражнения с порядком, описанием и статусом.
- `session_set` ссылается на `session_exercise_id`, а не на пару (`session_id`, `exercise_id`).
- Удалены `muscle_group` и `exercise_muscle`; мышечные группы вернутся миграцией после MVP.
- Удалены `weight_option.is_calculated`, `exercise.reps_min/max`, `workout.is_current`,
  `session.note`, `session_set.rir` (R-16; RIR — после MVP).
- Текущая тренировка — `plan.current_workout_id`; после завершения сессии — следующая по
  `position`, с возможностью ручной правки (R-22).
- `set_scheme_row.is_warmup` заменён на `kind` (`SetKind`).
- `exercise_max` хранит снимок `weight_kg` + `grid_position` вместо `weight_option_id`.
- История защищена снимками: `session.workout_name`, `session_exercise.exercise_name`,
  `session_set` (цели, роль, план), `session.local_date`.

## Прогрессия и статусы

Правило прогрессии: после завершения тренировки `domain` сравнивает выполненные подходы с целями
схемы.

- Если обязательный подход ниже `reps_min` и `decrease_on_required_failure` — предложить снижение
  на `step_down_positions`.
- Если все рабочие подходы (`REQUIRED` и `EXTRA`) достигли `reps_max` в
  `increase_after_successes` тренировках подряд — предложить повышение на `step_up_positions`.
  Без `EXTRA` успех считается по `REQUIRED`.
- Серия сбрасывается при `BELOW`; пропуск не сбрасывает; после долгого перерыва серия
  сбрасывается, максимум сохраняется, предлагается снижение.
- Новый `exercise_max` фиксируется только после подтверждения пользователем.

Первичный `exercise_max` создаётся после первого рабочего подхода (`REQUIRED`/`EXTRA`), не после
`WARMUP` (R-25). Долгий перерыв — больше 14 дней (R-23). Ручная правка до завершения сессии
пересчитывает статус и серию (R-26); пропуск/замена серию не сбрасывает, но упражнение не
считается успешным (R-27).

Источник: R-07, R-08, R-13, R-23, R-25, R-26, R-27.

## Экспорт/импорт

Формат и правила — в `docs/requirements/data-requirements.md` и ADR-010. Импорт заменяет данные
целиком в одной транзакции; id сохраняются; `formatVersion` независим от версии схемы Room.

## Версионирование

- Room `version = 1`, `exportSchema = true`.
- Схемы коммитятся в `app/schemas/com.example.myapplication.data.local.AppDatabase/<version>.json`
  (ADR-011).
- Любое изменение таблиц: поднять версию, добавить `Migration(n, n+1)` в `DatabaseMigrations`,
  подключить через `.addMigrations(...)`; destructive fallback запрещён.
- Каждый шаг миграции покрывается `MigrationTestHelper`.
- `[НУЖНО РЕШЕНИЕ]` Разрешено ли менять модель данных через ADR на этапах 3–6; по заданию —
  разрешено, с записью в ADR.

## Связанные документы

- Требования к данным: `docs/requirements/data-requirements.md`
- Бизнес-правила: `docs/requirements/business-rules.md`
- Архитектура: `docs/architecture/overview.md`
- ADR: `docs/architecture/adr/ADR-014-*.md`, `ADR-015-*.md`, `ADR-016-*.md`, `ADR-017-*.md`
- Открытые вопросы: `docs/requirements/open-questions.md`
