# Tasks

## 1. Репозиторий и DAO

- [x] 1.1 Заменить `WorkoutRepository.startCurrentWorkout()` на `startWorkout(workoutId: Long)`: проверять существование тренировки, возвращать открытую сессию при её наличии, иначе запускать выбранную тренировку; обновить `WorkoutRepositoryImplTest` и выполнить `./gradlew test --tests "*WorkoutRepositoryImplTest*"`.
- [x] 1.2 Добавить в `WorkoutDao` транзакционный запуск сессии выбранной тренировки с установкой `current_workout_id` и снимка названия/состава; обработать отсутствие строки `app_state`; проверить тестами DAO (`./gradlew compileDebugAndroidTestKotlin` и `connectedDebugAndroidTest --tests "*ProgramDaoTest*"` при доступном эмуляторе).

## 2. ViewModel и экран тренировок

- [x] 2.1 В `WorkoutListViewModel.startWorkout()` использовать `selectedWorkoutId` и новый метод репозитория; обновить `WorkoutListViewModelTest` и выполнить `./gradlew test --tests "*WorkoutListViewModelTest*"`.
- [x] 2.2 В `WorkoutListScreen` показывать «Начать тренировку» для любой выбранной тренировки при отсутствии открытой сессии (не только для текущей); обновить `WorkoutScreenTest` и проверить `./gradlew compileDebugAndroidTestKotlin`.
- [x] 2.3 Проверить все экраны на кнопки с символом «+» (должна остаться круглая FAB; подписанные кнопки создания не менять); при необходимости поправить и проверить `./gradlew test` и Compose-тестом существующей FAB.

## 3. Документация и проверка

- [x] 3.1 Добавить запись R-88 о старте любой тренировки и круглых кнопках «+» в `docs/product/decisions.md`; проверить согласованность с R-83 и `docs/ux/screens.md`.
- [x] 3.2 Запустить `./gradlew build lintDebug test`, `compileDebugAndroidTestKotlin` (и `connectedDebugAndroidTest` при доступном эмуляторе), затем `openspec validate 15-start-any-workout --strict --no-interactive`; исправить ошибки.
- [x] 3.3 Обновить `docs/state/current.md`, отразив реализацию change `15-start-any-workout`.

## Workflow follow-up

- Проверить change владельцем и по отдельной команде заархивировать его (`openspec archive`).
- Синхронизировать specs `workout` и `navigation` при архивации.
