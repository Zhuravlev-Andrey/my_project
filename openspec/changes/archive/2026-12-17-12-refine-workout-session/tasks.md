# Tasks

## 1. Доменная модель и репозиторий тренировки

- [x] 1.1 Обновить `domain/workout` (`WorkoutModels`, `WorkoutRepository`, `ExerciseMaxPolicy`): убрать `startingWeightKg`, добавить `saveExerciseMax`, `addExerciseToSession`, валидацию максимума и пересчёт плановых весов; обновить `WorkoutCalcTest` и проверить `./gradlew test --tests "*WorkoutCalcTest*"`.
- [x] 1.2 Реализовать в `WorkoutRepositoryImpl`: `saveSet` без создания максимума, `saveExerciseMax` (проверка сессии и веса, append в `exercise_max`), `addExerciseToSession` (новая `session_exercise` без изменения шаблона), расчёт плановых весов через `ExerciseMaxPolicy`; обновить `WorkoutRepositoryImplTest` и проверить `./gradlew test --tests "*WorkoutRepositoryImplTest*"`.

## 2. ViewModel тренировки и списка тренировок

- [x] 2.1 В `WorkoutSessionViewModel`/`WorkoutSessionUiState` добавить `focusedExerciseId` с автопереходом после завершения/пропуска, `saveExerciseMax`, `addExercise` с фокусом на новом упражнении и перейти к следующему; обновить `WorkoutSessionViewModelTest` и проверить `./gradlew test --tests "*WorkoutSessionViewModelTest*"`.
- [x] 2.2 В `WorkoutListViewModel`/`WorkoutListUiState` подключить `HistoryRepository` и загрузку истории упражнений выбранной тренировки; обновить фабрику, `AppNavHost` и `WorkoutListViewModelTest`; проверить `./gradlew test --tests "*WorkoutListViewModelTest*"`.

## 3. Экран сессии

- [x] 3.1 Заменить «Стартовый вес» на «Максимальный вес, кг» с кнопкой «Ок» и кнопкой «Изменить максимальный вес» для существующего максимума; добавить валидацию ввода и вызов `saveExerciseMax`; проверить тестами `WorkoutSessionScreenTest` на поле, кнопку редактирования и ошибку ввода.
- [x] 3.2 Добавить цветной индикатор статуса с текстами «ниже»/«норма»/«выше»/«пропущено»/«завершено»; проверить Compose-тестами `WorkoutSessionScreenTest` отображение статусов и доступность текста.
- [x] 3.3 Добавить автопереход (прокрутку к сфокусированному упражнению), кнопку «Перейти к следующему упражнению», финальный блок «Завершить тренировку»/«Добавить упражнение» и диалог добавления упражнения; обновить `AppNavHost` и проверить `WorkoutSessionScreenTest`.
- [x] 3.4 Вынести общий блок истории подходов в `ui/history/ExerciseHistorySection` и использовать его в `WorkoutSessionScreen`; проверить существующими Compose-тестами истории.

## 4. История по тапу в тренировке

- [x] 4.1 В `WorkoutListScreen` и `WorkoutDetailScreen` показывать историю подходов по тапу на упражнение, оставить редактирование только в «⋯»; обновить `WorkoutScreenTest` тестами «тап → история» и «⋯ → редактирование».
- [x] 4.2 Убедиться, что `WorkoutListScreen` получает историю из `WorkoutListViewModel` через `AppNavHost`; проверить instrumented-тесты `./gradlew connectedDebugAndroidTest` при доступном эмуляторе (или `compileDebugAndroidTestKotlin`).

## 5. Документация и проверка

- [x] 5.1 Добавить ADR о явном максимальном весе, обновить реестр ADR и `docs/product/decisions.md` (R-45/R-54 заменены, добавить R-85); проверить `docs/architecture/adr/README.md` и `docs/product/decisions.md`.
- [x] 5.2 Запустить `./gradlew build lintDebug test` и `openspec validate 12-refine-workout-session --strict --no-interactive`, исправить ошибки и убедиться в зелёном результате.
- [x] 5.3 Обновить `docs/state/current.md`, отразив реализацию `12-refine-workout-session` и текущий срез проекта.

## Workflow follow-up

- Проверить change владельцем и по отдельной команде заархивировать его (`openspec archive`).
- Синхронизировать specs `workout` и `history` при архивации.
