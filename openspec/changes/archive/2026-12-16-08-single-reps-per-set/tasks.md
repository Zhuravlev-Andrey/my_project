# Tasks

## 1. Домен и валидация

- [x] 1.1 Заменить `repsMin`/`repsMax` на `reps` в доменных моделях (`domain/catalog`, `domain/progression`, `domain/workout`, `domain/history`), включая `Lower.targetReps`; обновить `ProgressionRuleValidation` (цель > 0) и проверить `./gradlew test --tests "*ProgressionRuleValidationTest"`.
- [x] 1.2 Обновить `ProgressionCalculator`: `status(rule, currentSets)` выставляет `ABOVE` сразу при выполнении всех обязательных и расчётного подходов на цель, `NORMAL` — когда расчётный ниже цели; серия считает `ABOVE`, `NORMAL` не сбрасывает, `BELOW` сбрасывает; рекомендация повышения — при серии >= числа успехов. Проверить `ProgressionCalculatorTest` (включая сценарии `ABOVE` без числа успехов, `NORMAL`, серии и рекомендации).
- [x] 1.3 Обновить `SetStatusCalculator` и `ExerciseMaxPolicy` под `targetReps`; проверить `WorkoutCalcTest`.

## 2. Данные и миграция

- [x] 2.1 Заменить колонки в сущностях: `progression_rule_row.reps` и `session_set.target_reps` (nullable); убрать `reps_min`/`reps_max` и `target_reps_min`/`target_reps_max`.
- [x] 2.2 Поднять версию Room до 4, добавить `MIGRATION_3_4` (пересоздание `progression_rule_row` и `session_set` с переносом `reps_min`→`reps`, `target_reps_min`→`target_reps`, восстановлением индексов/FK), включить миграцию в `DatabaseMigrations.ALL`; проверить генерацию `app/schemas/.../4.json` сборкой.
- [x] 2.3 Обновить репозитории `data/catalog`, `data/progression`, `data/workout`, `data/history` под новые поля; проверить `./gradlew test --tests "*RepositoryImplTest"`.

## 3. UI

- [x] 3.1 Форма правила (`RuleDetailViewModel`, `RuleDetailScreen`): одно поле «Повторы» (целое число), дефолт для нового правила, без `repsMin`/`repsMax`.
- [x] 3.2 Сводка правила (`ExerciseDetailScreen`), строка подхода и вьюмодель тренировки (`WorkoutSessionScreen`, `WorkoutSessionViewModel`), история подходов (`HistorySessionScreen`): показывать и сохранять одно целевое число повторов; текст рекомендации снижения использует `targetReps`.
- [x] 3.3 Обновить JVM- и Compose-тесты, использующие старые поля (`WorkoutSessionViewModelTest`, `HistorySessionScreenTest`, `WorkoutSessionScreenTest`, `ExerciseDetailScreenTest` при необходимости); проверить `./gradlew test`.

## 4. Инструментальные тесты

- [x] 4.1 Обновить SQL-вставки в `ExerciseDaoTest` и `HistoryDaoTest` под новые колонки; проверить `./gradlew compileDebugAndroidTestKotlin`.
- [x] 4.2 Добавить в `MigrationTest` проверку `MIGRATION_3_4` с переносом `reps_min`→`reps` и `target_reps_min`→`target_reps`; прогнать миграционные и DAO-тесты на эмуляторе (`connectedDebugAndroidTest` при доступном устройстве).

## 5. Документация и проверка

- [x] 5.1 Добавить ADR-035 «одно число повторов в подходе» (перенос диапазона через `reps_min`), запись R-84 в `docs/product/decisions.md`, обновить `docs/architecture/data-model.md`, `docs/architecture/er.md` и `docs/product/glossary.md` под одно значение повторов и новую семантику статуса.
- [x] 5.2 Обновить Impact в `proposal.md` на Room v4 и `session_set.target_reps`; проверить `openspec validate 08-single-reps-per-set --strict --no-interactive`.
- [x] 5.3 Прогнать `./gradlew build lintDebug test` (и `connectedDebugAndroidTest` при доступном эмуляторе); убедиться, что сборка, линт и тесты зелёные.
- [x] 5.4 Обновить `docs/state/current.md` о завершении change `08-single-reps-per-set` и проверках.

## Workflow follow-up

- Заархивировать change после проверки владельцем: `openspec archive 08-single-reps-per-set`.
