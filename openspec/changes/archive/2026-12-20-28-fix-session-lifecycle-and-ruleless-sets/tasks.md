# Tasks

## 1. Репозиторий и DAO

- [x] 1.1 Добавить `OpenSessionInfo.workoutId`, `WorkoutRepository.continueSession`, транзакционное дополнение пустой сессии составом шаблона в `WorkoutDao`; обновить `WorkoutRepositoryImpl.startWorkout` (запрет старта пустой тренировки, закрытие предыдущей сессии другой тренировки, повторный старт той же) и `continueSession`. Проверка — `./gradlew test --tests "*WorkoutRepositoryImplTest*"`.
- [x] 1.2 В `ProgramDao.deleteWorkoutChecked` удалять незавершённую сессию удаляемой тренировки до удаления шаблона, сохраняя завершённые сессии. Проверка — `./gradlew test --tests "*ProgramRepositoryImplTest*"` и `ProgramDaoTest`.
- [x] 1.3 Исправить `WorkoutSessionViewModel.saveSet`: для строки без правила передавать `progressionRuleRowId = null` и не подставлять целевые значения правила; обновить подпись добавленного подхода в `WorkoutSessionScreen.buildRows`. Проверка — `./gradlew test --tests "*WorkoutSessionViewModelTest*"`.

## 2. UI

- [x] 2.1 В `WorkoutListScreen` показывать «Продолжить» только для выбранной тренировки открытой сессии, иначе «Начать тренировку»; `WorkoutListViewModel.openCurrentSession` продолжает сессию через репозиторий. Проверка — `WorkoutScreenTest`, `WorkoutListViewModelTest`.
- [x] 2.2 В `WorkoutSessionScreen` добавить действие «Завершить» в верхней панели, кнопки «Завершить тренировку»/«Добавить упражнение» в пустой сессии и «Завершить тренировку» после завершения/пропуска всех упражнений; убрать автозавершение последнего упражнения в `WorkoutSessionViewModel`. Проверка — `WorkoutSessionScreenTest`, `WorkoutSessionViewModelTest`.
- [x] 2.3 Добавить строки `action_finish` и `session_finish` в `strings.xml` и `docs/ux/texts.md`; проверить `python3 scripts/check_ui_strings.py`.

## 3. Тесты и проверки

- [x] 3.1 Обновить и дополнить JVM-, instrumented- и E2E-тесты сценариев: пустая тренировка, продолжение пустой сессии, переключение тренировки, удаление незавершённой сессии, ручное завершение, подход без правила. Проверка — `./gradlew test lintDebug compileDebugAndroidTestKotlin` (при эмуляторе — `connectedDebugAndroidTest`).
- [x] 3.2 Зафиксировать решение R-103 в `docs/product/decisions.md`, расхождение C-22 в `docs/state/conflicts.md`, обновить дельты спек и поднять `versionCode = 2`, `versionName = "1.0.1"` в `app/build.gradle.kts`. Проверка — `openspec validate 28-fix-session-lifecycle-and-ruleless-sets --strict --no-interactive`, `python3 scripts/check_docs.py`.

## 4. Завершение

- [x] 4.1 Обновить `docs/state/current.md` (мониторинг этапа 9 и срез) и отметить результаты проверок. Проверка — `python3 scripts/check_docs.py`.

## Workflow follow-up

- Заархивировать change `28-fix-session-lifecycle-and-ruleless-sets` после проверки владельцем и синхронизировать спеки `workout` и `program`.
