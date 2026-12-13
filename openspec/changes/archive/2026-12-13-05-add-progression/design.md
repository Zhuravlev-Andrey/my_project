# Design

## Context

См. `proposal.md` — зачем нужен change, и `specs/progression/spec.md` — требования. Здесь только
технический подход.

Текущее состояние (2026-12-13):

- Один модуль `:app`, MVVM + UDF, ручной DI `AppContainer`; слои `ui → domain ← data` (ADR-026),
  `domain` без Android/Room.
- `03-add-workout` пишет снимки `session`, `session_exercise`, `session_set`, создаёт первичный
  `exercise_max`; `status` не выставляется (перенесено сюда). `04-add-history` даёт чтение
  завершённых сессий и подходов.
- `progression_rule`/`progression_rule_row` уже есть в схеме v2, но репозиторий только читает;
  формы упражнения умеют выбирать правило и показывать сводку.
- `body_weight` уже пишется при завершении сессии, но не читается.
- Экранов прогресса, правил и «Ещё» нет; нижняя навигация — 3 вкладки без библиотеки.
- `minSdk 24`: `java.time` недоступен; даты — `Long`/`yyyy-MM-dd`.

## Goals / Non-Goals

**Goals:**

- Слой `domain/progression` с чистыми расчётами: статус `BELOW`/`NORMAL`/`ABOVE`, серия успехов,
  повышение/снижение по соседним ступеням сетки, перерыв больше 14 дней.
- `progressionRepository`: история максимумов, вес тела, пересчёт рекомендации, применение и
  отклонение.
- CRUD правил прогрессии (именованные, строки подходов, ровно один `CALCULATED`, блокировка
  удаления используемого правила).
- Запись `session_exercise.status` при завершении упражнения; пересчёт статуса при сохранении и
  правке подхода.
- Рекомендация в карточке упражнения в начале тренировки с «Применить»/«Отклонить», скрывается
  после первого подхода.
- Экран прогресса (график максимума, текущий максимум, история, вес тела) и экраны правил.
- JVM- и instrumented-тесты расчётов, репозиториев и экранов.

**Non-Goals:**

- Изменение схемы Room и миграции: `exercise_max`, `progression_rule*`, `body_weight` уже есть.
- Отдельный раздел истории, графики объёма/веса, 1RM/PR (после MVP).
- Полная нижняя навигация R-81 и экран «Данные» — `06-add-app-quality`; здесь минимально
  добавляются входы в «Правила» и «Прогресс».
- Библиотека навигации.

## Decisions

### 1. Чистый расчёт в `domain/progression`

`ProgressionCalculator` (без Android/Room) принимает правило, максимум, сетку и историю подходов:

- `consecutiveSuccesses(sessions, afterMillis, successesRequired)` — число успешных завершённых
  сессий подряд (по расчётному подходу `reps >= reps_max` и весу не ниже плана, R-28); `BELOW`
  сбрасывает серию, `NORMAL` её не увеличивает и не сбрасывает; перерыв больше 14 дней обнуляет.
- `status(rule, history, currentSets)` — `BELOW`, если любой обязательный подход ниже `reps_min`;
  `ABOVE`, если расчётный подход успешен и набрано `successes_required`; иначе `NORMAL`. Без
  правила — `NORMAL`.
- `recommendation(rule, max, grid, series, lastSession)` — повышение на следующую ступень при
  `series >= successes_required` и наличии ступени; иначе снижение на предыдущую ступень, если
  последняя сессия `BELOW` и перерыв не больше 14 дней.

Причина: расчёты тестируются JVM-тестами и переиспользуются в `WorkoutRepository` (запись статуса)
и `ProgressionRepository` (рекомендация), не дублируются.

### 2. `progressionRepository` и `ProgressionDao` без миграции

- `data/local/dao/ProgressionDao`: `exercise_max` (история/последний), `body_weight`, чтение
  упражнения/тренажёра/сетки/правила; `insert` максимума. Регистрируется в `AppDatabase`, схема не
  меняется.
- `data/progression/ProgressionRepositoryImpl` реализует `domain/progression/ProgressionRepository`:
  - `observeExercisesWithMax()` — упражнения, у которых есть максимум;
  - `observeBodyWeights()` — append-only история;
  - `loadProgress(exerciseId)` — текущий максимум, история максимумов и точки графика (дата из
    `set_on`, локальный `yyyy-MM-dd`);
  - `recommendationFor(exerciseId)` — правило + максимум + сетка + история сессий (через
    `HistoryRepository`);
  - `applyRecommendation(...)` — вставка нового `exercise_max` (вес без базового, `grid_position`);
  - `rejectRecommendation(...)` — отметка отклонения.
- `progressionRepository` добавляется в `AppContainer`.

### 3. Отметка отклонения — SharedPreferences

`series` не хранится в БД (ADR-022): пересчитывается из истории. Чтобы отклонение (R-30/R-48)
переживало перезапуск, `RejectionStore` в `data/progression` хранит время последнего отклонения по
`exercise_id` в `SharedPreferences`. `consecutiveSuccesses` учитывает только сессии после
`max(последний максимум set_on, отклонение)`; максимум при отклонении не меняется. Это не таблица
рекомендаций и не меняет схему Room. Решение фиксируется в ADR-033.

### 4. Статус пишется в `WorkoutRepository.completeExercise`

`WorkoutRepositoryImpl` получает `ProgressionDao` (для правила/сетки) и читает историю завершённых
сессий упражнения; при завершении вычисляет `status` через `ProgressionCalculator` и сохраняет в
`session_exercise.status`. `loadSession` дополнительно отдаёт `computedStatus` для незавершённых
упражнений (пересчёт при сохранении/правке подхода), не помечая упражнение завершённым. Завершение
с правилом без расчётного подхода сохраняет `NORMAL`.

Причина: статус — часть факта сессии и должен сохраняться в одной транзакции с завершением
упражнения; UI не должен сам писать статус.

### 5. Рекомендация в карточке

`WorkoutSessionViewModel` после `loadSession` для упражнений без сохранённых подходов запрашивает
`recommendationFor(exerciseId)` и складывает в `Map<sessionExerciseId, WeightRecommendation>`.
`WorkoutSessionScreen` показывает плашку «Следующий максимальный вес» с «Применить»/«Отклонить»
(R-71, R-76); после первого подхода (`sets.isNotEmpty()`) рекомендация не запрашивается и плашка
скрыта. «Применить» вызывает `applyRecommendation` и перезагружает сессию, чтобы пересчитать
плановые веса; «Отклонить» — `rejectRecommendation` и скрывает плашку.

### 6. Правила прогрессии: CRUD в существующем репозитории

Расширяем `domain/catalog/ProgressionRuleRepository` методами `createRule`, `updateRule`,
`deleteRule`, `countUsage` (правило уже используется формой упражнения). `ProgressionRuleDao`
получает вставку/обновление правила и строк, удаление строк по правилу, удаление правила и подсчёт
использования. `ProgressionRuleValidation` в `domain/progression` проверяет название,
`successes_required > 0`, непустые строки, `repsMin <= repsMax`, ровно один `CALCULATED`. Изменение
правила заменяет строки; ссылки `session_set.progression_rule_row_id` становятся `NULL` (SET NULL,
история сохраняется снимками).

### 7. UI: прогресс, правила, «Ещё»

- `ui/progress`: `ProgressViewModel` (выбор упражнения, график, максимумы, вес тела) и
  `ProgressScreen` (простой Canvas-график фактического максимума с датами, список истории и блок
  `body_weight`); рекомендаций здесь нет (R-64).
- `ui/progression`: `RuleListScreen`/`RuleDetailScreen` + ViewModel; список с названием, числом
  подходов/успехов и расчётным процентом; редактор строк с ролями; удаление используемого правила
  блокируется.
- Навигация `AppNavHost`: вкладки «Правила» и «Ещё»; «Ещё» ведёт в `ProgressScreen` (полный экран
  «Данные» и порядок вкладок R-81 — в `06`). Маршруты `RULES`, `RULE_DETAIL`, `MORE`, `PROGRESS`,
  `BackHandler`.

### 8. Тестирование

- JVM: `ProgressionCalculator` (статусы, серия, перерыв, рекомендации повышения/снижения, R-28);
  `ProgressionRepositoryImpl` и `ProgressionRuleRepositoryImpl` на фейковых DAO; `RejectionStore`
  на in-memory `SharedPreferences`; ViewModel-тесты (прогресс, правила, карточка рекомендации).
- Instrumented: `ProgressionDao` (история максимумов, вес тела, использование правила),
  миграция не нужна; Compose-тесты экрана прогресса, правил и плашки рекомендации.

## Risks / Trade-offs

- [Отклонение в SharedPreferences] → ещё одно хранилище помимо Room; при экспорте/импорте после MVP
  отметки не переносятся. Приемлемо: рекомендации пересчитываются, отметка — вспомогательная.
- [Серия пересчитывается из истории] → правка шаблона/правила меняет будущие рекомендации, но не
  завершённые статусы (R-12, ADR-019).
- [Статус только при завершении упражнения] → до завершения показываем вычисленный статус, но не
  сохраняем; `isCompleted` остаётся по сохранённому статусу/пропуску.
- [График на Canvas] → минимальный, без библиотек; при необходимости позже заменим.
- [Рекомендация требует максимума] → для упражнения без максимума плашка не показывается, пока не
  появится первичный максимум (R-25).
- [Навигация «Правила»/«Ещё»] → временные вкладки; полный порядок R-81 — `06-add-app-quality`.

## Migration Plan

Схема Room не меняется, миграция не требуется. Добавляются `domain/progression`, `data/progression`,
`ProgressionDao` и его регистрация, `RejectionStore`, расширение `ProgressionRuleRepository`/DAO,
расчёт в `WorkoutRepository`, экраны прогресса и правил, маршруты и вкладки. После реализации —
`./gradlew build lintDebug test` и `connectedAndroidTest` на эмуляторе API 37.

## Open Questions

Нет.
