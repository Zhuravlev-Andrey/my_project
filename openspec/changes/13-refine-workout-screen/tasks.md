# Tasks

## 1. Доменная логика и репозиторий

- [ ] 1.1 Добавить в `domain/workout` политику `SetCompletionPolicy` (все строки правила и добавленные подходы сохранены с `reps > 0`) и `WorkoutRepository.updateExerciseDescription(sessionId, sessionExerciseId, description)`; выполнить `./gradlew test --tests "*WorkoutCalcTest*"` после добавления/обновления тестов.
- [ ] 1.2 В `WorkoutRepositoryImpl`: проверять `SetCompletionPolicy` в `completeExercise`, реализовать `updateExerciseDescription` с проверкой редактируемости сессии и принадлежности упражнения; обновить `WorkoutRepositoryImplTest` и выполнить `./gradlew test --tests "*WorkoutRepositoryImplTest*"`.
- [ ] 1.3 Вынести расчёт остатка таймера в чистую функцию и покрыть её JVM-тестом (нулевой остаток, прошедшее время после блокировки); выполнить `./gradlew test --tests "*WorkoutCalcTest*"`.

## 2. ViewModel и навигация экрана

- [ ] 2.1 В `WorkoutSessionViewModel` добавить проверку сохранности подходов перед `completeExercise` с сообщением «Сначала сохраните все подходы», метод `selectExercise(id)` для свайпа и метод сохранения описания; удалить неиспользуемый `moveToNextExercise`; обновить `WorkoutSessionViewModelTest` и выполнить `./gradlew test --tests "*WorkoutSessionViewModelTest*"`.
- [ ] 2.2 Обновить `WorkoutSessionRoute`/`AppNavHost`: передать новые коллбэки `onSelectExercise` и `onUpdateDescription`, убрать `onNextExercise`; проверить `./gradlew compileDebugKotlin`.

## 3. Экран сессии

- [ ] 3.1 В `WorkoutSessionScreen` переставить элементы карточки: подходы → ряд «Завершить упражнение»/«Добавить упражнение» → поле «Описание» → история; убрать «Добавить упражнение» из `TopAppBar`; оставить «Пропустить» вторичным действием; проверить Compose-тестами `WorkoutSessionScreenTest` порядок и отсутствие кнопки в верхней панели.
- [ ] 3.2 Сделать поле «Описание» редактируемым после завершения упражнения до конца сессии с сохранением по потере фокуса/IME Done; проверить тестом `WorkoutSessionScreenTest` вызов сохранения.
- [ ] 3.3 Заменить отображение одного упражнения на `HorizontalPager` с синхронизацией `focusedExerciseId`, убрать кнопку «Перейти к следующему упражнению»; проверить тестами свайпа влево/вправо и отсутствие кнопки.
- [ ] 3.4 Заменить `RestTimerBanner` на модальное окно по центру (`RestTimerModal`), не блокирующее ввод, с кнопкой «Пропустить отдых» и автоскрытием по нулю; проверить Compose-тестами отображение, пропуск и исчезновение.

## 4. Документация и проверка

- [ ] 4.1 Добавить запись R-86 о новом порядке карточки, свайпе и таймере в `docs/product/decisions.md`; проверить, что решение не противоречит `docs/product/vision.md`.
- [ ] 4.2 Запустить `./gradlew build lintDebug test`, `compileDebugAndroidTestKotlin` (и `connectedDebugAndroidTest` при доступном эмуляторе), затем `openspec validate 13-refine-workout-screen --strict --no-interactive`; исправить ошибки.
- [ ] 4.3 Обновить `docs/state/current.md`, отразив реализацию change `13-refine-workout-screen`.

## Workflow follow-up

- Проверить change владельцем и по отдельной команде заархивировать его (`openspec archive`).
- Синхронизировать specs `workout` и `history` при архивации.
