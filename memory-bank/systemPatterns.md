# System Patterns

## Архитектура (зафиксирована на этапе 2, уточнена 2026-12-03)

Одномодульное Compose-приложение, MVVM + однонаправленный поток данных (UDF). Слои разделены
пакетами внутри `:app`; отдельных Gradle-модулей на MVP нет.

```
UI (Compose)  →  ViewModel  →  Repository  →  DAO / Room
     ↑                │              │
     └── UiState ←────┘              └── domain/calc (чистые расчёты)
```

- `ui/` — экраны, компоненты, навигация, тема. Экраны получают `UiState` и отправляют события
  в ViewModel; никаких прямых обращений к DAO.
- `ui/<feature>/` — `<Feature>Screen.kt`, `<Feature>ViewModel.kt`, `UiState` (data class или
  sealed interface), одноразовые события — через `Channel`/`SharedFlow`.
- `domain/` — чистые функции без Android: расчёт веса по сетке, оценка прогрессии, статус
  упражнения, валидация ввода. Тестируются JVM-тестами.
- `data/local/` — Room: `entity/`, `dao/`, `AppDatabase`, `DatabaseMigrations`.
- `data/repository/` — интерфейсы и реализации, отдают `Flow` для чтения и `suspend` для записи.
- `data/backup/` — JSON-экспорт/импорт и DTO бэкапа.
- `di/` — ручной DI: `AppContainer` в `MyApplication`.
- `MainActivity` — единственная Activity, `setContent { AppNavHost() }`, edge-to-edge.

Соглашения слоёв:

- Репозитории и ViewModel работают на корутинах; Room-запросы — `suspend`/`Flow`, запись — на
  `Dispatchers.IO`.
- ViewModel переживает поворот экрана; состояние — `StateFlow<UiState>`, сбор в Compose через
  `collectAsStateWithLifecycle()`.
- Прагматичное упрощение MVP: Room-сущности используются как модели чтения в UI и репозиториях;
  отдельные domain-модели вводятся только там, где нужны расчёты. При росте сложности — маппинг
  entity → domain (отдельное решение).
- Навигация — Navigation Compose с типизированными маршрутами (kotlinx.serialization).
- Ошибки данных не пробрасываются исключениями в UI: репозитории возвращают `Result<T>` или
  доменную ошибку, ViewModel кладёт её в `UiState`.

Текущее состояние кода: UI-шаблон `MainActivity → MyApplicationTheme → Scaffold → Greeting`;
продуктовый слой ещё не создан. Приложение полностью офлайн (ADR-004).

## Модель данных Room v1 (MVP)

Нормализованная схема: справочники → шаблон → данные пользователя → журнал.

Соглашения:

- Все id — `Long`, `autoGenerate` (`0` = не сохранён).
- Вес — кг (`Double`); время — `Long`, мс UTC; enum Room хранит стабильным текстовым кодом
  через TypeConverter (не именем константы).
- В факте (`SessionSet`) вес — снимок числом: правка сетки не меняет историю (ADR-003).
- `ExerciseMax` хранит снимок `weight_kg` и `grid_position`; ссылки на `WeightOption` нет,
  поэтому сетку можно менять, не ломая историю (ADR-014).
- `WeightOption.position` — задаваемый порядок ступени, не вычисляется.
- Текущая тренировка — `Plan.current_workout_id`, а не флаг в `Workout` (ADR-015).
- В MVP одна программа; модель допускает несколько.
- Прогрессия — не более одного правила на упражнение; цели повторов берутся из схемы (ADR-013).
- Каскады: удаление тренажёра чистит его сетку (`CASCADE`); удаление используемых упражнения,
  схемы или тренировки запрещено (`RESTRICT`); `session_set.set_scheme_row_id` — `SET NULL`;
  `plan.current_workout_id` — `SET NULL`. По R-14/ADR-018 удаление программы с историей
  каскадно удаляет сессии и подходы после подтверждения; в v1 пока `RESTRICT`.

Таблицы v1 (13):

| Таблица | Ключ / связи | Назначение |
|---------|--------------|------------|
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
| `session` | FK `workout_id` RESTRICT (v1) | Факт тренировки: `workout_name` (снимок), `started_at`, `finished_at?`, `local_date` |
| `session_exercise` | FK `session_id` CASCADE, `exercise_id` RESTRICT | Упражнение в сессии: `position`, `exercise_name`, `description?`, `status?`; unique(`session_id`,`position`) |
| `session_set` | FK `session_exercise_id` CASCADE, `set_scheme_row_id` SET NULL | Подход: `set_number`, `kind`, снимок целей (`target_reps_min/max?`, `planned_percent?`, `planned_weight_kg?`), `weight_kg`, `reps`; unique(`session_exercise_id`,`set_number`). `rir` в MVP нет (R-16) |

Индексы v1 (кроме PK и unique):

- `exercise(machine_id)`, `workout(plan_id)`, `session(workout_id)`, `session(local_date)`.
- `plan(current_workout_id)`.
- `workout_exercise(exercise_id)`, `workout_exercise(set_scheme_id)`.
- `exercise_max(exercise_id)`.
- `session_exercise(exercise_id)`, `session_set(session_exercise_id)`,
  `session_set(set_scheme_row_id)` — отдельный индекс на FK сохраняется, даже если его
  частично покрывает unique-индекс.

Отличия от `start.kts` (ADR-005, ADR-006, ADR-009, ADR-013…016):

- Добавлена `session_exercise` — связь сессии и упражнения с порядком, описанием и статусом.
- `session_set` ссылается на `session_exercise_id`, а не на пару (`session_id`, `exercise_id`).
- Удалены `muscle_group` и `exercise_muscle`; мышечные группы вернутся миграцией после MVP.
- Удалены `weight_option.is_calculated`, `exercise.reps_min/max`, `workout.is_current`,
  `session.note`.
- Текущая тренировка — `plan.current_workout_id`.
- `set_scheme_row.is_warmup` заменён на `kind` (`SetKind`).
- `exercise_max` хранит снимок `weight_kg` + `grid_position`.
- История защищена снимками: `session.workout_name`, `session_exercise.exercise_name`,
  `session_set` (цели, роль, план), `session.local_date`. Завершённая сессия неизменяема
  (R-12, ADR-019).

`ExerciseStatus`: `BELOW` — провален обязательный подход (снижать вес), `NORMAL` —
обязательные выполнены, но повышать рано, `ABOVE` — условия повышения выполнены. `null` —
упражнение ещё не завершено. Статус выставляется при завершении и не пересчитывается после
правки шаблона; до завершения сессии статус и серия пересчитываются по текущим подходам,
включая ручную правку (R-26). Завершённая сессия неизменяема (R-12).

`SetKind`: `WARMUP` (не участвует в прогрессе), `REQUIRED` (провал даёт снижение),
`EXTRA` (успех N тренировок подряд учитывается для повышения).

Правило прогрессии: после завершения тренировки domain сравнивает выполненные подходы с
целями схемы. Если обязательный подход провален и `decrease_on_required_failure` — предложить
снижение на `step_down_positions` сразу после одного провала (R-24). Если все рабочие подходы
(`REQUIRED` и `EXTRA`) достигли `reps_max` в `increase_after_successes` тренировках подряд —
предложить повышение на `step_up_positions`; без `EXTRA` успех считается по `REQUIRED` (R-08).
Серия сбрасывается при `BELOW` и после перерыва больше 14 дней; пропуск/замена серию не
сбрасывает, но упражнение не считается успешным (R-23, R-27). Новый `ExerciseMax`
фиксируется только после подтверждения пользователем.

Если у упражнения нет `ExerciseMax`, при первой тренировке приложение запрашивает стартовый
вес; после первого рабочего подхода (`REQUIRED`/`EXTRA`) создаётся `ExerciseMax`, после
`WARMUP` — нет (R-25). Удаление схемы, используемой в шаблоне, блокируется; UI показывает,
где она используется.

`MachineType`: `STACK`, `PLATE_LOADED`, `SMITH`, `DUMBBELL`, `BARBELL`, `KETTLEBELL`.

## Экспорт/импорт (MVP)

- Формат — один JSON-файл UTF-8 (ADR-010):
  `{ formatVersion, exportedAt, appVersionName, dbSchemaVersion, tables: { <table>: [ ... ] } }`.
- DTO повторяют поля сущностей в camelCase; id сохраняются как есть. Имена полей стабильны:
  в рамках `formatVersion` — только аддитивные изменения.
- Механизм — Storage Access Framework без разрешений: `CreateDocument("application/json")`
  для экспорта, `OpenDocument` для импорта; имя файла `workout-backup-YYYYMMDD-HHmm.json`.
- Импорт — полная замена данных в одной транзакции: очистка таблиц → вставка с явными id →
  сброс `sqlite_sequence` → commit. Любая ошибка — rollback, данные не меняются.
- Валидация импорта: поддерживаемая `formatVersion` (новее — отказ), наличие всех таблиц,
  целостность внешних ключей, `plan.current_workout_id` принадлежит этому же плану.
  Перед заменой — подтверждение пользователя.

## Версионирование и миграции

- Room `version = 1`; `exportSchema = true`; схемы коммитятся в
  `app/schemas/com.example.myapplication.data.local.AppDatabase/<version>.json` (ADR-011).
- Любое изменение таблиц: поднять версию, добавить `Migration(n, n+1)` в `DatabaseMigrations`,
  подключить через `.addMigrations(...)`. `fallbackToDestructiveMigration` запрещён.
- Каждый шаг миграции покрывается тестом `MigrationTestHelper` (instrumented).
- Версия формата бэкапа (`formatVersion`) независима от версии схемы Room; ломающее изменение
  JSON — новый `formatVersion` и миграция при импорте.
- Версии приложения — `versionCode`/`versionName` в `app/build.gradle.kts`.

## Обработка ошибок

- Ожидаемые ошибки (валидация, конфликт уникальности, битый файл импорта) — доменные типы,
  не исключения; UI показывает русское сообщение и не теряет введённые данные.
- Неожиданные ошибки логируются через `Log` с тегом; crash-reporting и аналитика не
  добавляются (ADR-004). Глобальный обработчик — этап 4.

## Безопасность и приватность

- Нет разрешения `INTERNET` и сетевых вызовов; нет аккаунтов, аналитики и телеметрии.
- Секретов в коде и репозитории нет; ключи подписи — вне репозитория (этап 4/8).
- Отключение системного облачного backup запланировано на этап 4 (ADR-012, R-18). Сейчас
  `allowBackup="true"`; перенос данных — через явный экспорт/импорт.
- Экспортированный файл пользователь сам выбирает через SAF; приложение не пишет во внешние
  каталоги без его действия.
- Для Play Data Safety: данные не собираются и не передаются.

## Отложено (дальнейшие доработки)

- Отключение системного backup (ADR-012): `allowBackup="false"` и правила
  `dataExtractionRules`/`backup_rules`; проверить `bmgr` на minSdk 24 и API 31+; этап 4 (R-18).
  Экспорт — обычный JSON без шифрования; шифрование — отдельным решением.
  Напоминание об экспорте в настройках данных — этап 3/6.
- Фоновый таймер отдыха и уведомления — после MVP; в MVP таймер только на экране.
- Мышечные группы (ADR-006) и несколько программ — после MVP.

## Окружения

- `debug` — разработка и устройство/эмулятор; `release` — R8, подпись, магазин.
- `staging` как отдельное окружение не используется: сервера нет. При необходимости —
  internal-трек Google Play на этапе 8.

## Риски и спайки (этап 2)

- Room + KSP на AGP 9.5.1 / Kotlin 2.2.10 — проверить сборку в walking skeleton (этап 5).
- kotlinx.serialization + R8 — keep-правила и release-сборка; проверить на этапе 5/7.
- Миграции Room — схемы и `MigrationTestHelper` настроить до первой миграции (этап 5/7).
- minSdk 24 — `java.time` недоступен без desugaring; используем `Long`-таймстемпы.
- Navigation Compose с типизированными маршрутами требует kotlinx.serialization — учесть в
  зависимостях.
- Циклические FK `plan.current_workout_id` ↔ `workout.plan_id` — проверить создание схемы и
  удаление на этапе 5; альтернатива — хранить `current_workout_position` без FK.

## Процесс

- OpenSpec схема `spec-driven`; поведение — в `openspec/specs/`, изменения — в `openspec/changes/`.
- Спеки пишутся в Given/When/Then, артефакты и UI — на русском.

## ADR

- ADR-001: OpenSpec `spec-driven` — подтверждено `openspec/config.yaml`; дата: 2026-11-25.
- ADR-002: офлайн-хранение на Room — причина: локальные данные и офлайн-требование; дата: 2026-11-28.
- ADR-003: снимок веса в журнале вместо ссылки на сетку — причина: неизменность истории; дата: 2026-11-28.
- ADR-004: полностью офлайн — данные только в локальной Room/SQLite, без сервера, сети, аккаунтов и синхронизации — причина: требование владельца и работа без интернета; следствие: серверные пункты чек-листа не применимы, бэкап — экспорт/импорт — дата: 2026-11-25.
- ADR-005: описание и статус упражнения хранятся в `SessionExercise` (сессия + упражнение + порядок + описание + статус) — причина: нужно описание после каждого упражнения и снимок статуса для истории; альтернатива — заметка только на сессии или на подходе — дата: 2026-11-25, уточнено 2026-12-03.
- ADR-006: в MVP-схеме нет `MuscleGroup`/`ExerciseMuscle`; мышцы добавляются позже миграцией — причина: в MVP мышцы не указываем; альтернатива — оставить неиспользуемые таблицы — дата: 2026-11-25.
- ADR-007: одномодульная MVVM + UDF (Compose → ViewModel → Repository → Room), слои — пакетами; навигация Navigation Compose — причина: MVP, один разработчик, простые потоки; альтернативы — multi-module/Clean с отдельным domain-модулем (избыточно) — дата: 2026-11-28.
- ADR-008: ручной DI через `AppContainer` в `Application` вместо Hilt/Koin — причина: меньше процессоров и зависимостей (KSP нужен только Room), ниже риск сборки; альтернатива — Hilt (стандартнее, но тяжелее для MVP); возможна миграция позже — дата: 2026-11-28.
- ADR-009: `SessionSet` ссылается на `SessionExercise`, а не на (`session_id`, `exercise_id`) — причина: упражнение и порядок в сессии задаются один раз, подходы не дублируют связь; альтернатива — оставить пару ключей как в `start.kts` — дата: 2026-11-28.
- ADR-010: экспорт/импорт — один JSON-файл через SAF, импорт полностью заменяет данные в транзакции — причина: бэкап и перенос без сети и разрешений; альтернативы — CSV (плохо для связей), копия SQLite (хрупко при версиях) — дата: 2026-11-28.
- ADR-011: версионирование Room с `exportSchema`, коммитом схем и явными миграциями; destructive fallback запрещён — причина: сохранить данные пользователя; дата: 2026-11-28.
- ADR-012: системный облачный backup отключить, бэкап — только экспорт/импорт — причина: приватность и полный офлайн; следствие: восстановление после переустановки — вручную из файла — дата: 2026-11-28; **отложено до этапа 4 (R-18)**.
- ADR-013: роль подхода — `SetKind` (`WARMUP`/`REQUIRED`/`EXTRA`) вместо `is_warmup`; прогрессия: провал `REQUIRED` → снижение сразу, успех `EXTRA` N тренировок подряд → повышение; без `EXTRA` успех по `REQUIRED`; перерыв больше 14 дней сбрасывает серию; `WARMUP` не создаёт максимум — причина: разные правила для обязательных и дополнительных подходов — дата: 2026-12-03.
- ADR-014: исторические снимки вместо жёстких ссылок: `exercise_max.weight_kg/grid_position`, `session.workout_name`, `session_exercise.exercise_name`, снимок целей в `session_set` — причина: правка сетки и шаблона не должна менять историю — дата: 2026-12-03.
- ADR-015: текущая тренировка — `plan.current_workout_id`; `workout.is_current` удалён — причина: структурная гарантия ровно одной текущей тренировки — дата: 2026-12-03.
- ADR-016: календарная дата — `session.local_date` (`yyyy-MM-dd`) при UTC-таймстемпах — причина: граница локального дня и смена часового пояса — дата: 2026-12-03.
- ADR-017: удалены `weight_option.is_calculated` и `exercise.reps_min/max`; цели повторов — только в `set_scheme_row`; `session_set.rir` убран из MVP (R-16) — причина: один источник истины и отсутствие неиспользуемых полей в MVP — дата: 2026-12-03.
- ADR-018: удаление программы с историей каскадно удаляет сессии и подходы после подтверждения (R-14) — причина: владелец должен удалять ошибочные программы — статус: предложено, дата: 2026-12-03.
- ADR-019: завершённые сессии неизменяемы; правки и пересчёт серии — только до завершения (R-12, R-26) — причина: доверие к истории — статус: предложено, дата: 2026-12-03.
- ADR-020: `session.workout_name` — снимок названия тренировки (R-15) — причина: переименование шаблона не должно менять историю — статус: предложено, дата: 2026-12-03.

Формат новой записи: `ADR-NNN: решение — причина — дата`.
