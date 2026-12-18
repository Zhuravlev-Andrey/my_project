# Tasks

## 1. Схема и миграция

- [x] 1.1 Убрать `PlanEntity`/`plan_id` из `WorkoutEntity`, добавить `AppStateEntity` (`app_state`), обновить `AppDatabase` (entities, version = 3) и проверить, что `./gradlew kspDebugKotlin` генерирует `app/schemas/.../3.json`
- [x] 1.2 Написать `MIGRATION_2_3` (сброс сессий/тренировок, удаление `plan`, пересоздание `workout`, создание `app_state`), зарегистрировать в `DatabaseMigrations.ALL` и проверить `./gradlew compileDebugKotlin`
- [x] 1.3 Обновить instrumented `MigrationTest` (v2→v3: справочник сохраняется, схема валидна) и проверить `./gradlew compileDebugAndroidTestKotlin`

## 2. Слой данных и домена

- [x] 2.1 Убрать `Program`/программные методы из `domain/program`, сделать `observeWorkouts()`, `createWorkout(name)`, `moveWorkout(id, offset)`, текущую через `app_state`; проверить `./gradlew compileDebugKotlin`
- [x] 2.2 Переписать `ProgramDao`/`ProgramRepositoryImpl` под плоские тренировки и `app_state`, убрать `planId` из фильтров `WorkoutDao`/`HistoryDao`; проверить `./gradlew compileDebugKotlin`
- [x] 2.3 Обновить `HistoryRepository`/`HistoryRepositoryImpl` (`observeCompletedSessions()` без параметра) и `WorkoutRepository.startCurrentWorkout()` без `planId`; проверить компиляцию
- [x] 2.4 Обновить unit-тесты `ProgramRepositoryImplTest`, `ProgramDomainTest`, `HistoryRepositoryImplTest`, `WorkoutRepositoryImplTest`, `FakeWorkoutDao` и проверить `./gradlew test`

## 3. Вкладка «Тренировки»

- [x] 3.1 `WorkoutListViewModel`: выбранная тренировка (чип), все тренировки с `isCurrent`, детали выбранной с упражнениями, `openSession`; убрать программы и завершённые сессии; проверить `WorkoutListViewModelTest`
- [x] 3.2 `WorkoutListScreen`: ряд чипов тренировок с индикатором текущей, «+» создания, шапка выбранной с «⋯» (переименовать/удалить/сделать текущей), кнопки старта/продолжения; проверить Compose-тестом
- [x] 3.3 Показать упражнения выбранной тренировки под чипами (добавление, перестановка, редактирование), убрать маршрут `WORKOUT_DETAIL` из `AppNavHost`; проверить `WorkoutScreenTest` и `./gradlew assembleDebug`

## 4. Раздел «Завершённые тренировки»

- [x] 4.1 Добавить экран и маршрут `COMPLETED_WORKOUTS` (единый список всех завершённых сессий, открытие деталей, «Назад» в «Ещё»); кнопку в `MoreScreen`; проверить `AppNavHostTest`
- [x] 4.2 Проверить, что на вкладке «Тренировки» больше нет списка завершённых сессий; Compose-тест на переход из «Ещё»

## 5. Интеграция и качество

- [x] 5.1 Прогнать `./gradlew build lintDebug test` и `./gradlew compileDebugAndroidTestKotlin`; устранить ошибки
- [x] 5.2 Прогнать `./gradlew connectedDebugAndroidTest` на эмуляторе API 37 (если доступен) и зафиксировать результат

## 6. Документация

- [x] 6.1 Добавить ADR «тренировка как верхний уровень, отказ от программ», запись в `docs/product/decisions.md` (заменяет R-67/ADR-031/R-81 в части программ, уточняет R-80)
- [x] 6.2 Обновить `docs/state/current.md` (состояние change, техдолг имён `Program*`)

## Workflow follow-up

- Обновить `docs/state/roadmap.md` при необходимости.
- Проверить change (`openspec validate 07-flatten-programs-to-workouts --strict --no-interactive`) и заархивировать.
