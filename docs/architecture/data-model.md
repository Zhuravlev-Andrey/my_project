# Модель данных

Схема Room v1 (MVP), перенесённая из прежнего memory bank (история в git) 2026-12-03. Это
единственное место описания таблиц, полей и связей; требования к данным и правила поведения — в
OpenSpec.

## Общие соглашения

- Все id — `Long`, `autoGenerate` (`0` = не сохранён).
- Вес — кг (`Double`); время — `Long`, мс UTC (BR-02); enum Room хранит стабильным текстовым
  кодом через TypeConverter (не именем константы).
- Календарная дата сессии — `session.local_date`, `yyyy-MM-dd` по локальному часовому поясу;
  смена часового пояса не меняет уже сохранённую дату (BR-02, ADR-016).
- В факте (`session_set`) вес — снимок числом с базовым весом снаряда: правка сетки не меняет
  историю (ADR-003, R-06).
- `exercise_max` хранит снимок `weight_kg` и `grid_position` без базового веса; ссылки на
  `weight_option` нет (ADR-014, R-06).
- `session_set.weight_kg` и `planned_weight_kg` хранят вес с базовым весом снаряда (R-06).
- `weight_option.position` — порядок ступени, назначается системой и меняется перестановкой;
  не вычисляется из веса (R-46).
- Текущая тренировка — `plan.current_workout_id`, а не флаг в `workout` (ADR-015). При
  завершении сессии она сдвигается на следующую по `position`; доступна ручная правка (R-22).
- В MVP одна программа; модель допускает несколько.
- Прогрессия — не более одного правила на упражнение; одно правило может использоваться многими
  упражнениями; цели повторов берутся из схемы (ADR-013, ADR-027).
- Каскады v1: удаление тренажёра чистит его сетку (`CASCADE`); удаление используемых упражнения,
  схемы, тренировки или правила прогрессии запрещено (`RESTRICT`); `session_set.set_scheme_row_id`
  — `SET NULL`; `plan.current_workout_id` — `SET NULL`.
- По R-14/R-35 удаление программы с историей удаляет её сессии явно в одной транзакции; FK
  `session.workout_id` остаётся `RESTRICT` (ADR-024).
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

Источник: `start.kts:29-48`.

### SetKind

- `REQUIRED` — обязательный; провал даёт снижение.
- `EXTRA` — дополнительный; успех N тренировок подряд учитывается для повышения.

Разминочные подходы в MVP не записываются; все сохранённые подходы считаются рабочими.
Источник: ADR-013, ADR-028, R-56.

### ExerciseStatus

- `BELOW` — хотя бы один обязательный подход ниже `reps_min`; вес следует снижать.
- `NORMAL` — все обязательные не ниже `reps_min`, но не все рабочие достигли `reps_max`.
- `ABOVE` — все рабочие достигли `reps_max` и условия повышения выполнены.
- `null` — упражнение ещё не завершено.

Статус выставляется при завершении и не пересчитывается после правки шаблона. Завершённая сессия
неизменяема (R-12); до завершения статус может пересчитываться.

Источник: R-07, R-12.

## Сущности по группам

| Группа | Сущности | Назначение |
|---|---|---|
| Справочники | `machine`, `weight_option`, `exercise` | Тренажёры, сетки весов, упражнения |
| Шаблон | `plan`, `workout`, `set_scheme`, `set_scheme_row`, `workout_exercise` | Программа, тренировки A/B, схемы, состав |
| Данные пользователя | `exercise_max`, `progression_rule` | Максимумы и переиспользуемые правила прогрессии |
| Журнал | `session`, `session_exercise`, `session_set` | Факт сессии, упражнения и подходы |

## Таблицы v1 (13)

| Таблица | Ключ / связи | Назначение |
|---|---|---|
| `machine` | PK `id` | Тренажёр/снаряд: `name`, `type` (`MachineType`), `base_weight_kg`, `note?` |
| `weight_option` | FK `machine_id` → `machine` CASCADE | Сетка весов: `value_kg`, `position`; unique(`machine_id`,`position`) |
| `exercise` | FK `machine_id` → `machine` RESTRICT, `progression_rule_id?` → `progression_rule` RESTRICT | Упражнение: `name`, `technique?`, `rest_seconds`; не более одного правила прогрессии |
| `plan` | PK `id`; FK `current_workout_id` → `workout` SET NULL | Программа: `name`, текущая тренировка |
| `workout` | FK `plan_id` → `plan` CASCADE | Тренировка A/B: `name`, `position`; unique(`plan_id`,`position`) |
| `set_scheme` | PK `id` | Схема подходов: `name` |
| `set_scheme_row` | FK `set_scheme_id` CASCADE | Строка схемы: `set_number`, `percent`, `reps_min`, `reps_max`, `kind` (`SetKind`); unique(`set_scheme_id`,`set_number`) |
| `workout_exercise` | FK `workout_id` CASCADE, `exercise_id` RESTRICT, `set_scheme_id` RESTRICT | Упражнение в шаблоне: `position`; unique(`workout_id`,`position`) |
| `exercise_max` | FK `exercise_id` CASCADE | История максимумов: `weight_kg`, `grid_position?`, `set_on` |
| `progression_rule` | PK `id`; unique `name` | Именованное правило прогрессии: `name`, `increase_after_successes`, `step_up_positions`, `step_down_positions`, `decrease_on_required_failure`; одно правило может использоваться многими упражнениями |
| `session` | FK `workout_id` RESTRICT; сессии программы удаляются явно (R-35, ADR-024) | Факт тренировки: `workout_name` (снимок, R-15), `started_at`, `finished_at?`, `local_date` |
| `session_exercise` | FK `session_id` CASCADE, `exercise_id` RESTRICT | Упражнение в сессии: `position`, `exercise_name`, `description?`, `status?`; unique(`session_id`,`position`) |
| `session_set` | FK `session_exercise_id` CASCADE, `set_scheme_row_id` SET NULL | Подход: `set_number`, `kind`, снимок целей (`target_reps_min/max?`, `planned_percent?`, `planned_weight_kg?`), `weight_kg`, `reps`; unique(`session_exercise_id`,`set_number`). `rir` в MVP не используется (R-16) |

## Индексы v1

Кроме PK и unique:

- `exercise(machine_id)`, `exercise(progression_rule_id)`, `workout(plan_id)`, `session(workout_id)`,
  `session(local_date)`, `progression_rule(name)`.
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
exercise N ── 0..1 progression_rule
workout 1 ── N session
session 1 ── N session_exercise N ── 1 exercise
session_exercise 1 ── N session_set N ── 0..1 set_scheme_row
```

ER-диаграмма v1: `docs/architecture/er.md`.

## Бизнес-правила → модель данных

| Правило | Где реализуется | Статус |
|---|---|---|
| BR-01, BR-02 | `docs/architecture/data-model.md` | Зафиксировано |
| BR-03 | `machine.base_weight_kg` | Зафиксировано |
| BR-04 | `set_scheme_row.kind` | Зафиксировано |
| BR-05 | расчёт веса в `domain` | Закрыто: R-06, R-09 |
| BR-06 | `weight_option.position` | Закрыто: R-46 |
| BR-07 | поток тренировки (`docs/ux/flows.md`) | Требует проектирования |
| BR-08 | `exercise_max` | Закрыто: R-06, R-25, R-45, R-56 |
| BR-09…BR-12 | `session_set`, `session_exercise`, `exercise_max` | Зафиксировано |
| BR-13 | `session` | Закрыто: R-15 |
| BR-14 | FK `RESTRICT`; явное удаление в транзакции | Закрыто: R-14, R-35, ADR-024 |
| BR-15…BR-20 | `progression_rule`, `exercise_max` | Закрыто: R-07, R-08, R-12, R-13, R-23, R-24, R-26, R-27, R-31, R-55 |
| BR-21, BR-22 | `plan.current_workout_id` | Закрыто: R-22 |
| BR-23 | `plan` | MVP-решение |
| BR-24 | календарь (`docs/ux/flows.md`) | Вне MVP: R-43 |
| BR-25 | `session.finished_at` | Закрыто: R-11 |
| BR-26…BR-28 | `docs/architecture/data-model.md` (экспорт/импорт, версии) | После MVP: R-44 |

## Жизненный цикл

### Справочники

- Удаление `machine` каскадно удаляет `weight_option`.
- Удаление `machine`, на котором есть `exercise`, запрещено.
- Удаление `exercise`, используемого в `workout_exercise` или `session_exercise`, запрещено.
- Удаление `set_scheme`, используемой в `workout_exercise`, запрещено; UI показывает, где она
  используется.

### Шаблон

- В MVP одна активная программа; модель допускает несколько.
- Удаление `plan` каскадно удаляет `workout`; `session.workout_id` остаётся `RESTRICT`, поэтому
  отдельную тренировку с историей удалить нельзя.
- Удаление программы с историей разрешено с подтверждением: её сессии, `session_exercise` и
  `session_set` удаляются явно в одной транзакции, без `CASCADE` (R-35, ADR-024).
- `plan.current_workout_id` при удалении тренировки становится `NULL`.
- Порядок тренировок задаётся `position`; после последней программа начинается заново.
- В MVP можно пропустить или заменить упражнение; выбор другой тренировки — после MVP (R-10).

### История

- `exercise_max` — append-only; актуальный максимум — самая поздняя запись по `set_on`.
- `session` создаётся при старте, `finished_at = null` — незавершённая; после завершения
  выставляется время. Незавершённая сессия сохраняет дату старта и при следующем запуске
  предлагает завершение или удаление (R-11). `session.workout_name` — снимок имени (R-15,
  ADR-020).
- `session.local_date` фиксирует календарный день старта в формате `yyyy-MM-dd`; смена часового
  пояса не меняет сохранённое значение (BR-02, ADR-016).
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

Правила расчёта статуса, серии успехов и рекомендаций описаны в OpenSpec
`05-add-progression`. Модель хранит только данные для этих расчётов: `progression_rule`,
`exercise_max` и снимки целей в `session_set`; первичный `exercise_max` создаётся в
`03-add-workout` (R-25, R-56).

Источник: R-07, R-08, R-13, R-23, R-25, R-26, R-27, R-55, R-56.

## Экспорт/импорт

Источник: ADR-010, R-04, R-17.

- Формат — один JSON-файл UTF-8:
  `{ formatVersion, exportedAt, appVersionName, dbSchemaVersion, tables: { <table>: [ ... ] } }`.
- DTO повторяют поля сущностей в camelCase; id сохраняются как есть. Имена полей стабильны:
  в рамках `formatVersion` — только аддитивные изменения.
- Механизм — Storage Access Framework без разрешений: `CreateDocument("application/json")` для
  экспорта, `OpenDocument` для импорта; имя файла `workout-backup-YYYYMMDD-HHmm.json`.
- Импорт — полная замена данных в одной транзакции: очистка таблиц → вставка с явными id →
  сброс `sqlite_sequence` → commit. Любая ошибка — rollback, данные не меняются.
- Валидация: поддерживаемая `formatVersion` (новее — отказ), наличие всех таблиц, целостность
  внешних ключей, `plan.current_workout_id` принадлежит этому же плану. Перед заменой —
  подтверждение пользователя.
- Перенос истории из Excel в MVP не нужен (R-17).

## Версионирование

- Room `version = 1`, `exportSchema = true` (BR-27).
- Схемы коммитятся в `app/schemas/com.example.myapplication.data.local.AppDatabase/<version>.json`
  (ADR-011).
- Любое изменение таблиц: поднять версию, добавить `Migration(n, n+1)` в `DatabaseMigrations`,
  подключить через `.addMigrations(...)`; `fallbackToDestructiveMigration` запрещён (BR-27).
- Каждый шаг миграции покрывается `MigrationTestHelper`.
- `formatVersion` независим от версии схемы Room; ломающее изменение JSON — новый `formatVersion`
  и миграция при импорте (BR-28).
- Модель данных можно менять на этапах 3–6 через ADR (зафиксировано в задании миграции).
- `rir` в MVP не используется и будет удалён из схемы; вернуть миграцией после MVP (R-16).
- Системный backup отключается на этапе 4 (R-18, ADR-012).

## Связанные документы

- Поведение: `openspec/changes/05-add-progression/`, `openspec/changes/03-add-workout/`
- Архитектура: `docs/architecture/overview.md`
- ADR: `docs/architecture/adr/ADR-014-*.md`, `ADR-015-*.md`, `ADR-016-*.md`, `ADR-017-*.md`
- Открытые вопросы: `docs/state/open-questions.md`
