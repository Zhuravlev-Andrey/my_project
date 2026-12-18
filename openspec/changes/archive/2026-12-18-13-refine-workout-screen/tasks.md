# Tasks

## 1. Доменная логика и репозиторий

- [x] 1.1 Добавить в `domain/workout` политику `SetCompletionPolicy` (все строки правила и добавленные подходы сохранены с `reps > 0`) и `WorkoutRepository.updateExerciseDescription(sessionId, sessionExerciseId, description)`; выполнить `./gradlew test --tests "*WorkoutCalcTest*"` после добавления/обновления тестов.
- [x] 1.2 В `WorkoutRepositoryImpl`: проверять `SetCompletionPolicy` в `completeExercise`, реализовать `updateExerciseDescription` с проверкой редактируемости сессии и принадлежности упражнения; обновить `WorkoutRepositoryImplTest` и выполнить `./gradlew test --tests "*WorkoutRepositoryImplTest*"`.
- [x] 1.3 Вынести расчёт остатка таймера в чистую функцию и покрыть её JVM-тестом (нулевой остаток, прошедшее время после блокировки); выполнить `./gradlew test --tests "*WorkoutCalcTest*"`.
- [x] 1.4 Добавить в `WorkoutRepository`/`WorkoutRepositoryImpl` удаление подхода из сессии с проверкой редактируемости; обновить `WorkoutRepositoryImplTest`.

## 2. ViewModel и навигация экрана

- [x] 2.1 В `WorkoutSessionViewModel` добавить проверку сохранности подходов перед `completeExercise` с сообщением «Сначала сохраните все подходы», метод `selectExercise(id)` для свайпа, метод сохранения описания и удаления подхода; удалить неиспользуемый `moveToNextExercise`; обновить `WorkoutSessionViewModelTest` и выполнить `./gradlew test --tests "*WorkoutSessionViewModelTest*"`.
- [x] 2.2 Обновить `WorkoutSessionRoute`/`AppNavHost`: передать новые коллбэки `onSelectExercise` и `onUpdateDescription`, убрать `onNextExercise`; проверить `./gradlew compileDebugKotlin`.

## 3. Экран сессии

- [x] 3.1 В `WorkoutSessionScreen` переставить элементы карточки: подходы → ряд «Завершить упражнение»/«Добавить упражнение» → поле «Описание» → история; убрать «Добавить упражнение» из `TopAppBar`; оставить «Пропустить» вторичным действием; проверить Compose-тестами `WorkoutSessionScreenTest` порядок и отсутствие кнопки в верхней панели.
- [x] 3.2 Сделать поле «Описание» редактируемым после завершения упражнения до конца сессии с сохранением по потере фокуса/IME Done; проверить тестом `WorkoutSessionScreenTest` вызов сохранения.
- [x] 3.3 Заменить отображение одного упражнения на `HorizontalPager` с синхронизацией `focusedExerciseId`, убрать кнопку «Перейти к следующему упражнению»; проверить тестами свайпа влево/вправо и отсутствие кнопки.
- [x] 3.4 Показывать таймер отдыха модальным окном по центру (`RestTimerModal`), не блокирующим ввод, с кнопкой «Пропустить отдых» и автоскрытием по нулю; при скрытии модального окна касанием свободного места показывать прежний `RestTimerBanner` с оставшимся временем без сброса отсчёта; проверить Compose-тестами отображение, пропуск, исчезновение, скрытие модального окна по касанию вне него и появление баннера с тем же остатком.
- [x] 3.5 В `WorkoutListScreen` показывать в карточке упражнения только название и меню «⋯»; по нажатию раскрывать «Тренажёр: …» и «Правило прогрессии: …» без истории подходов; редактирование оставить в «⋯»; обновить `WorkoutScreenTest`.
- [x] 3.6 Добавить меню по долгому нажатию на строку подхода с действиями «Изменить/Обновить» и «Удалить»; убрать кнопку «Обновить» из сохранённой строки (редактирование только через меню); удаление подхода из сессии без изменения правила и шаблона; проверить `WorkoutSessionScreenTest`.

## 4. Документация и проверка

- [x] 4.1 Добавить запись R-86 о новом порядке карточки, свайпе и таймере в `docs/product/decisions.md`; проверить, что решение не противоречит `docs/product/vision.md`.
- [x] 4.2 Запустить `./gradlew build lintDebug test`, `compileDebugAndroidTestKotlin` (и `connectedDebugAndroidTest` при доступном эмуляторе), затем `openspec validate 13-refine-workout-screen --strict --no-interactive`; исправить ошибки.
- [x] 4.3 Обновить `docs/state/current.md`, отразив реализацию change `13-refine-workout-screen`.

## Workflow follow-up

- Проверить change владельцем и по отдельной команде заархивировать его (`openspec archive`).
- Синхронизировать specs `workout` и `history` при архивации.
