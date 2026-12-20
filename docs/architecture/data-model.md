# Модель данных

Схема Room v7 (MVP + фото тренажёра), синхронизированная с решениями владельца (R-62…R-107).
Это единственное место описания таблиц, полей и связей; требования к данным и правила
поведения — в OpenSpec.

## Общие соглашения

- Все id — `Long`, `autoGenerate` (`0` = не сохранён).
- Вес — кг (`Double`); время — `Long`, мс UTC (BR-02); enum Room хранит стабильным текстовым
  кодом через TypeConverter (не именем константы).
- Календарная дата сессии — `session.local_date`, `yyyy-MM-dd` по локальному часовому поясу;
  смена часового пояса не меняет уже сохранённую дату (BR-02, ADR-016).
- В факте (`session_set`) вес — снимок числом: правка сетки не меняет историю (ADR-003, R-06,
  R-91).
- `exercise_max` хранит снимок `weight_kg` и `grid_position`; ссылки на `weight_option` нет
  (ADR-014, R-06).
- `session_set.weight_kg` и `planned_weight_kg` хранят рассчитанный или введённый вес;
  базовый вес снаряда справочный и в расчёте не участвует (R-91).
- `weight_option.position` — порядок ступени, назначается системой и меняется перестановкой;
  не вычисляется из веса (R-46). Значение ступени редактируется (R-69).
- У тренажёра нет типа: поля `type` и enum `MachineType` удалены (R-69).
- У тренажёра не более одного фото: сжатый JPEG хранится отдельной таблицей `machine_photo`,
  `observeAll` BLOB не читает, а список тренажёров получает фото отдельным запросом
  `observeAllPhotos` и показывает миниатюру в строке; фото удаляется каскадом вместе с тренажёром
  (R-104, R-107, ADR-040, ADR-041).
- Текущая тренировка — `app_state.current_workout_id` (singleton `id=1`), а не флаг в `workout`
  (ADR-034). При завершении сессии она сдвигается на следующую по глобальному `position`;
  доступна ручная правка через «Сделать текущей» (R-22, R-83).
- Программы (`plan`) удалены: тренировка — верхний уровень, `workout.position` уникален глобально
  (R-83, ADR-034).
- Правило прогрессии владеет строками подходов: `progression_rule_row` задаёт процент, повторы и
  роль. В тренировке-шаблоне строки подходов не хранятся (R-65, ADR-029).
- Прогрессия — не более одного правила на упражнение; одно правило может использоваться многими
  упражнениями (ADR-027).
- Шаги повышения и снижения — соседние ступени сетки тренажёра; отдельных полей шага нет
  (R-65, R-66).
- Вес тела хранится отдельно от сессий и максимумов, append-only (R-73, ADR-030).
- Каскады v7: удаление тренажёра чистит его сетку и фото (`CASCADE`); удаление используемого упражнением
  тренажёра или правила прогрессии запрещено (`RESTRICT`); удаление правила чистит его строки
  (`CASCADE`); `workout_exercise.exercise_id` — `RESTRICT` (связи шаблона удаляются явно в
  транзакции при удалении упражнения); `session_exercise.exercise_id`, `session.workout_id`,
  `session_set.progression_rule_row_id`, `app_state.current_workout_id`, `body_weight.session_id` —
  `SET NULL`; `exercise_max.exercise_id` — `CASCADE`.
- Замена упражнения в сессии удалена (R-89, ADR-038): `session_exercise` не хранит ссылку на
  заменённое упражнение, строки правила всегда принадлежат самому упражнению сессии; пропуск
  (`skipped`) сохраняется.
- Удаление упражнения или тренировки с историей разрешено (R-87, ADR-037): завершённые сессии и
  снимки сохраняются, `session_exercise.exercise_id` и `session.workout_id` обнуляются.
- Завершённые сессии неизменяемы (R-12).

## Перечисления

### SetKind

- `REQUIRED` — обязательный; провал (ниже целевого числа повторов) снижает вес на одну ступень сетки.
- `CALCULATED` — расчётный; ровно один на правило, определяет успех и следующий максимальный вес;
  обычно совпадает с самым тяжёлым подходом.

Разминочные подходы в MVP не записываются; все сохранённые подходы считаются рабочими.
Источник: ADR-013, ADR-028, R-56, R-65, R-66, R-75, ADR-029.

### ExerciseStatus

- `BELOW` — хотя бы один обязательный подход ниже целевого числа повторов; вес следует снижать.
- `NORMAL` — обязательные не ниже целевого числа, но расчётный подход ниже цели.
- `ABOVE` — все обязательные не ниже цели и расчётный подход достиг цели (за одну тренировку).
- `null` — упражнение ещё не завершено.

Статус выставляется при завершении и не пересчитывается после правки шаблона. Завершённая сессия
неизменяема (R-12); до завершения статус может пересчитываться.

Источник: R-12, R-75, R-84, ADR-035.

## Сущности по группам

| Группа | Сущности | Назначение |
|---|---|---|
| Справочники | `machine`, `machine_photo`, `weight_option`, `exercise` | Тренажёры, фото, сетки весов, упражнения |
| Шаблон | `workout`, `workout_exercise` | Тренировки и состав |
| Состояние | `app_state` | Текущая тренировка (singleton) |
| Данные пользователя | `progression_rule`, `progression_rule_row`, `exercise_max`, `body_weight` | Правила прогрессии, максимумы, вес тела |
| Журнал | `session`, `session_exercise`, `session_set` | Факт сессии, упражнения и подходы |

## Таблицы v7 (14)

| Таблица | Ключ / связи | Назначение |
|---|---|---|
| `machine` | PK `id` | Тренажёр/снаряд: `name`, `base_weight_kg`, `note?`; типа нет (R-69) |
| `machine_photo` | PK/FK `machine_id` → `machine` CASCADE | Одно необязательное фото тренажёра: `jpeg` BLOB (сжатый JPEG, R-104) |
| `weight_option` | FK `machine_id` → `machine` CASCADE | Сетка весов: `value_kg`, `position`; unique(`machine_id`,`position`), unique(`machine_id`,`value_kg`) |
| `exercise` | FK `machine_id` → `machine` RESTRICT, `progression_rule_id?` → `progression_rule` RESTRICT | Упражнение: `name`, `technique?`, `rest_seconds`; не более одного правила прогрессии |
| `workout` | PK `id`; unique `position` | Тренировка верхнего уровня: `name`, `position` |
| `app_state` | PK `id` (всегда `1`); FK `current_workout_id` → `workout` SET NULL | Singleton-состояние: текущая тренировка (ADR-034) |
| `workout_exercise` | FK `workout_id` → `workout` CASCADE, `exercise_id` → `exercise` RESTRICT | Упражнение в шаблоне: `position`; unique(`workout_id`,`position`); строк подходов нет |
| `progression_rule` | PK `id`; unique `name` | Именованное правило: `name`, `successes_required`; одно правило может использоваться многими упражнениями |
| `progression_rule_row` | FK `rule_id` → `progression_rule` CASCADE | Строка правила: `set_number`, `percent`, `reps`, `kind` (`SetKind`); unique(`rule_id`,`set_number`); ровно одна `CALCULATED` на правило проверяется в домене |
| `exercise_max` | FK `exercise_id` → `exercise` CASCADE | История максимумов: `weight_kg`, `grid_position?`, `set_on` |
| `session` | FK `workout_id?` → `workout` SET NULL | Факт тренировки: `workout_name` (снимок, R-15), `started_at`, `finished_at?`, `local_date` |
| `session_exercise` | FK `session_id` → `session` CASCADE, `exercise_id?` → `exercise` SET NULL | Упражнение в сессии: `position`, `exercise_name`, `description?`, `status?`, `skipped` (default `0`); unique(`session_id`,`position`) |
| `session_set` | FK `session_exercise_id` → `session_exercise` CASCADE, `progression_rule_row_id?` → `progression_rule_row` SET NULL | Подход: `set_number`, `kind`, снимок целей (`target_reps?`, `planned_percent?`, `planned_weight_kg?`), `weight_kg`, `reps`; unique(`session_exercise_id`,`set_number`). `rir` в MVP не используется (R-16) |
| `body_weight` | FK `session_id?` → `session` SET NULL | Вес тела: `weight_kg`, `local_date`; append-only, последняя запись — текущий вес (R-73) |

## Индексы v7

Кроме PK и unique (у `machine_photo` отдельного индекса нет — PK `machine_id`):

- `exercise(machine_id)`, `exercise(progression_rule_id)`, `session(workout_id)`,
  `session(local_date)`, `progression_rule(name)`, `progression_rule_row(rule_id)`.
- `app_state(current_workout_id)`; unique `workout(position)`.
- `workout_exercise(exercise_id)`.
- `exercise_max(exercise_id)`.
- `session_exercise(exercise_id)`, `session_set(session_exercise_id)`,
  `session_set(progression_rule_row_id)` — отдельный индекс на FK сохраняется, даже если его
  частично покрывает unique-индекс.
- `weight_option(machine_id)`, `body_weight(local_date)`, `body_weight(session_id)`.

## Связи

```
machine 1 ── 0..1 machine_photo
machine 1 ── N weight_option
machine 1 ── N exercise
app_state 1 ── 0..1 workout (current_workout_id)
workout 1 ── N workout_exercise N ── 1 exercise
exercise N ── 0..1 progression_rule
progression_rule 1 ── N progression_rule_row
exercise 1 ── N exercise_max
workout 1 ── 0..N session
session 1 ── N session_exercise N ── 0..1 exercise
session_exercise 1 ── N session_set N ── 0..1 progression_rule_row
session 1 ── 0..N body_weight
```

ER-диаграмма: `docs/architecture/er.md`.

## Бизнес-правила → модель данных

| Правило | Где реализуется | Статус |
|---|---|---|
| BR-01, BR-02 | `docs/architecture/data-model.md` | Зафиксировано |
| BR-03 | `machine.base_weight_kg` | Зафиксировано |
| BR-04 | `progression_rule_row.kind` | Закрыто: R-65, R-66, R-75 |
| BR-05 | расчёт веса в `domain` | Закрыто: R-06, R-09, R-91 |
| BR-06 | `weight_option.position` | Закрыто: R-46, R-69 |
| BR-07 | поток тренировки (`docs/ux/flows.md`) | Требует проектирования |
| BR-08 | `exercise_max` | Закрыто: R-06, R-25, R-45, R-75 |
| BR-09…BR-12 | `session_set`, `session_exercise`, `exercise_max` | Зафиксировано |
| BR-13 | `session` | Закрыто: R-15 |
| BR-14 | FK `SET NULL` для истории, `RESTRICT` для шаблона; явное удаление в транзакции | Закрыто: R-87, ADR-037 |
| BR-15…BR-20 | `progression_rule`, `progression_rule_row`, `exercise_max` | Закрыто: R-07, R-08, R-12, R-13, R-23, R-24, R-26, R-27, R-31, R-55, R-65, R-66, R-75 |
| BR-21, BR-22 | `app_state.current_workout_id` | Закрыто: R-22, R-83 |
| BR-23 | `workout` | Закрыто: R-83 (программы удалены) |
| BR-24 | календарь (`docs/ux/flows.md`) | Вне MVP: R-43 |
| BR-25 | `session.finished_at` | Закрыто: R-11 |
| BR-26…BR-28 | `docs/architecture/data-model.md` (экспорт/импорт, версии) | Закрыто: R-44, R-99 (change `24-json-export-import`) |

## Жизненный цикл

### Справочники

- Удаление `machine` каскадно удаляет `weight_option` и `machine_photo`.
- Удаление `machine`, на котором есть `exercise`, запрещено.
- Удаление `exercise` разрешено при использовании в `workout_exercise` и завершённых сессиях:
  связи `workout_exercise` удаляются явно в транзакции, `exercise_max` — каскадом, сессии и
  снимки сохраняются (ADR-037, R-87). Удаление упражнения из незавершённой сессии
  (`session.finished_at IS NULL`) запрещено.
- Удаление `progression_rule`, используемого упражнением, запрещено; удаление правила каскадно
  удаляет `progression_rule_row`.

### Шаблон

- Тренировка — верхний уровень; список тренировок один, чипы на «Тренировках» (R-83).
- Удаление тренировки с историей разрешено: шаблон и его `workout_exercise` удаляются,
  `session.workout_id` становится `NULL` (`SET NULL`), завершённые сессии и незавершённая сессия
  со снимком названия сохраняются (ADR-037, R-87).
- `app_state.current_workout_id` при удалении тренировки становится `NULL`.
- Порядок тренировок задаётся глобальным `position`; после последней список начинается заново.
- В MVP можно пропустить упражнение; замена упражнения удалена (R-89, ADR-038), выбор другой
  тренировки — после MVP (R-10).
- Строки подходов в шаблоне не хранятся: их задаёт правило прогрессии упражнения (R-65).

### История

- `exercise_max` — append-only; актуальный максимум — самая поздняя запись по `set_on`.
- `body_weight` — append-only; последняя запись по `local_date` — текущий вес; запись MAY быть
  связана с сессией (R-73).
- `session` создаётся при старте, `finished_at = null` — незавершённая; после завершения
  выставляется время. Незавершённая сессия сохраняет дату старта и при следующем запуске
  предлагает завершение или удаление (R-11). `session.workout_name` — снимок имени (R-15,
  ADR-020).
- `session.local_date` фиксирует календарный день старта в формате `yyyy-MM-dd`; смена часового
  пояса не меняет сохранённое значение (BR-02, ADR-016).
- Завершённая сессия неизменяема (R-12, ADR-019), но её удаление разрешено с подтверждением
  (R-97).
- Удаление одной завершённой сессии удаляет `session`, каскадно `session_exercise` и
  `session_set`; `exercise_max`, шаблон, справочники и `body_weight` сохраняются, у `body_weight`
  обнуляется `session_id` (R-97).
- Очистка завершённых тренировок удаляет все `session` с `finished_at IS NOT NULL`; незавершённая
  сессия, `exercise_max`, `body_weight` (`session_id = NULL`), шаблоны и справочники сохраняются
  (R-97).
- `session_exercise` хранит снимок названия, описание и статус; удаление упражнения обнуляет
  `exercise_id` (`SET NULL`), снимки и подходы сохраняются (R-87, ADR-037).
- `session_set` хранит снимок целей, роль и факт.
- `session_set.progression_rule_row_id` — `SET NULL`: удаление или правка строки правила не
  удаляет историю.
- Очистка веса тела удаляет все `body_weight`, не меняя сессии, максимумы и шаблоны (R-97).
- Сброс прогресса удаляет все `exercise_max` и очищает отметки отклонений рекомендаций в
  `SharedPreferences` (`clearAll()`); завершённые тренировки, вес тела и шаблоны сохраняются,
  рекомендации пересчитываются из оставшейся истории (R-97, ADR-033).

## Отличия от `start.kts`

Источник: ADR-005, ADR-006, ADR-009, ADR-013…016, ADR-029…032.

- Добавлена `session_exercise` — связь сессии и упражнения с порядком, описанием и статусом.
- `session_set` ссылается на `session_exercise_id`, а не на пару (`session_id`, `exercise_id`).
- Удалены `muscle_group` и `exercise_muscle`; мышечные группы вернутся миграцией после MVP.
- Удалены `weight_option.is_calculated`, `exercise.reps_min/max`, `workout.is_current`,
  `session.note`, `session_set.rir` (R-16; RIR — после MVP).
- Удалён тип тренажёра (`MachineType`); значение каждой ступени сетки редактируется (R-69).
- Схемы вынесены из `exercise`/`workout_exercise` в правило прогрессии: `set_scheme` и
  `set_scheme_row` заменены на `progression_rule_row` (R-65, ADR-029).
- Роли подходов: `REQUIRED` и `CALCULATED`; `EXTRA` и `WARMUP` удалены (R-56, R-75, ADR-028).
- Добавлена `body_weight` для веса тела (R-73, ADR-030).
- Программы удалены, тренировка — верхний уровень (R-83, ADR-034).
- Текущая тренировка — `app_state.current_workout_id`; после завершения сессии — следующая по
  глобальному `position`, с возможностью ручной правки (R-22).
- `exercise_max` хранит снимок `weight_kg` + `grid_position` вместо `weight_option_id`.
- История защищена снимками: `session.workout_name`, `session_exercise.exercise_name`,
  `session_set` (цели, роль, план), `session.local_date`.

## Прогрессия и статусы

Правила расчёта статуса, серии успехов и рекомендаций описаны в OpenSpec
`05-add-progression`. Модель хранит только данные для этих расчётов: `progression_rule`,
`progression_rule_row`, `exercise_max` и снимки целей в `session_set`; первичный `exercise_max`
создаётся в `03-add-workout` (R-25, R-75).

Источник: R-07, R-08, R-13, R-23, R-25, R-26, R-27, R-55, R-56, R-65, R-66, R-75.

## Экспорт/импорт

Источник: ADR-010, R-04, R-17, R-44, R-99, R-104.

- Формат — один JSON-файл UTF-8:
  `{ formatVersion, exportedAt, appVersionName, dbSchemaVersion, tables: { <table>: [ ... ] } }`.
  Текущий `formatVersion` — 2; экспорт пишет `dbSchemaVersion` 7.
- DTO повторяют поля сущностей в camelCase; ключи `tables` — имена таблиц (`weight_option`,
  `progression_rule`, `machine_photo` и т. д.); id сохраняются как есть. Имена полей стабильны:
  в рамках `formatVersion` — только аддитивные изменения.
- Фото тренажёра в `machine_photo`: `machineId`, `jpegBase64` (Base64 сжатого JPEG, лимит
  2 МБ). Импорт читает `formatVersion` 1 без фото и 2 с обязательным списком `machine_photo`;
  файлы новее 2 отклоняются как созданные более новой версией приложения (R-104, ADR-040).
- Механизм — Storage Access Framework без разрешений: `CreateDocument("application/json")` для
  экспорта, `OpenDocument` для импорта; имя файла `workout-backup-YYYYMMDD-HHmm.json`.
- Импорт — полная замена данных в одной транзакции: очистка таблиц → вставка с явными id →
  сброс `sqlite_sequence` → commit. Любая ошибка — rollback, данные не меняются; `machine_photo`
  удаляется перед `machine` и вставляется после него.
- Валидация: поддерживаемая `formatVersion` (новее — отказ с сообщением «Файл создан более
  новой версией приложения»), наличие всех таблиц, целостность внешних ключей, `app_state`
  содержит не более одной строки (`id=1`), `current_workout_id` ссылается на существующую
  тренировку; для фото — уникальность `machineId`, FK на тренажёр, корректный Base64, непустой
  результат, лимит 2 МБ и декодируемость JPEG до подтверждения/замены. Количество записей
  предпросмотра включает фото. Перед заменой — подтверждение пользователя.
- Перенос истории из Excel в MVP не нужен (R-17).

## Версионирование

- Room `version = 7` (v1 — базовая схема; v2 — `session_exercise.skipped` и
  `replaced_exercise_id`; v3 — удаление программ; v4 — одно целевое число повторов; v5 —
  nullable-ссылки `session.workout_id` и `session_exercise.exercise_id` с `SET NULL`, R-87,
  ADR-037; v6 — удаление `session_exercise.replaced_exercise_id` и его индекса, R-89, ADR-038;
  v7 — таблица `machine_photo`, R-104, ADR-040), `exportSchema = true` (BR-27). Миграции:
  `MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`, `MIGRATION_4_5`, `MIGRATION_5_6`,
  `MIGRATION_6_7`; `MIGRATION_4_5` пересоздаёт `session` и `session_exercise` с копированием
  строк и индексов, `MIGRATION_5_6` пересоздаёт `session_exercise` без
  `replaced_exercise_id`, сохраняя `exercise_id` `SET NULL` и `session_id` `CASCADE`;
  `MIGRATION_6_7` создаёт `machine_photo` без изменения существующих таблиц.
- Схемы коммитятся в `app/schemas/com.example.myapplication.data.local.AppDatabase/<version>.json`
  (ADR-011).
- Любое изменение таблиц: поднять версию, добавить `Migration(n, n+1)` в `DatabaseMigrations`,
  подключить через `.addMigrations(...)`; `fallbackToDestructiveMigration` запрещён (BR-27).
- Каждый шаг миграции покрывается `MigrationTestHelper`.
- `formatVersion` независим от версии схемы Room; ломающее изменение JSON — новый `formatVersion`
  и миграция при импорте (BR-28).
- Модель данных можно менять на этапах 3–6 через ADR (зафиксировано в задании миграции).
- `rir` в MVP не используется и будет удалён из схемы; вернуть миграцией после MVP (R-16).
- Системный backup отключён (R-18, ADR-012).

## Связанные документы

- Поведение: `openspec/specs/`, `openspec/changes/14-rework-entity-deletion/`,
  `openspec/changes/16-remove-replace-exercise/`
- Архитектура: `docs/architecture/overview.md`
- ADR: `docs/architecture/adr/ADR-014-*.md`, `ADR-015-*.md`, `ADR-016-*.md`, `ADR-017-*.md`,
  `ADR-029-*.md`…`ADR-032-*.md`, `ADR-034-*.md`, `ADR-037-*.md`, `ADR-038-*.md`, `ADR-040-*.md`
- Открытые вопросы: `docs/state/open-questions.md`
