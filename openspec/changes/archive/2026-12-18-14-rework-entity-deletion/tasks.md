# Tasks

## 1. Схема Room v5 и миграция

- [x] 1.1 Сделать `SessionEntity.workoutId` nullable и `SessionExerciseEntity.exerciseId` nullable; обновить `JournalEntities` (FK `SET NULL`) и `AppDatabase` до версии 5; добавить `MIGRATION_4_5` с пересозданием `session` и `session_exercise` и копированием строк/индексов; проверить `./gradlew compileDebugKotlin`.
- [x] 1.2 Экспортировать схему `app/schemas/com.example.myapplication.data.local.AppDatabase/5.json` и обновить `MigrationTest` тестом v4→v5 с сохранением сессии, упражнения сессии и подхода; выполнить `./gradlew connectedDebugAndroidTest --tests "*MigrationTest*"` при доступном эмуляторе (или `compileDebugAndroidTestKotlin`).

## 2. DAO и репозитории

- [x] 2.1 В `ExerciseDao`/`ExerciseRepositoryImpl` реализовать транзакционное удаление упражнения: блокировать только при использовании в незавершённой сессии, удалять `workout_exercise` и упражнение, оставлять сессии со снимками; обновить `ExerciseRepositoryImplTest` и выполнить `./gradlew test --tests "*ExerciseRepositoryImplTest*"`.
- [x] 2.2 В `ProgramDao`/`ProgramRepositoryImpl` убрать проверку истории и `hasSessions`/`countSessions`/`observeSessionCount`; удаление тренировки очищает `current_workout_id` и сохраняет сессии; обновить `ProgramDaoTest`/`ProgramRepositoryImplTest` и выполнить `./gradlew test --tests "*ProgramRepositoryImplTest*"`.
- [x] 2.3 Обновить `WorkoutDao`/`WorkoutRepositoryImpl`/`HistoryRepositoryImpl` и `HistoryExercise.exerciseId` на nullable-ссылки, обработать `workout_id = null` в `finishSession` и `exercise_id = null` в маппинге; обновить `HistoryRepositoryImplTest`/`WorkoutRepositoryImplTest` и выполнить `./gradlew test`.

## 3. UI и документация

- [x] 3.1 Обновить тексты подтверждений удаления упражнения и тренировки в `ExerciseDetailScreen`, `WorkoutListScreen`, `WorkoutDetailScreen` (история сохраняется) и обновить Compose-тесты удаления; выполнить `./gradlew compileDebugAndroidTestKotlin`.
- [x] 3.2 Добавить ADR-037 «Удаление сущностей с сохранением истории», обновить реестр ADR, `docs/architecture/data-model.md`, `docs/architecture/er.md` и запись R-87 в `docs/product/decisions.md` (заменяет R-35/R-38 в части запрета удаления с историей); проверить согласованность ссылок.
- [x] 3.3 Запустить `./gradlew build lintDebug test` и `openspec validate 14-rework-entity-deletion --strict --no-interactive`; исправить ошибки.
- [x] 3.4 Обновить `docs/state/current.md`, отразив реализацию change `14-rework-entity-deletion`.

## Workflow follow-up

- Проверить change владельцем и по отдельной команде заархивировать его (`openspec archive`).
- Синхронизировать specs `catalog`, `program`, `history` при архивации.
