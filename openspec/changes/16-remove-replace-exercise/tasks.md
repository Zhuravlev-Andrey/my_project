# Tasks

## 1. Модель, репозиторий и миграция

- [ ] 1.1 Удалить `replacedExerciseId` из `SessionExerciseEntity`/`SessionExerciseView`, метод `replaceExercise` из `WorkoutRepository`/`WorkoutRepositoryImpl`; в `buildExerciseView` брать правило у `sessionExercise.exerciseId`; обновить `WorkoutRepositoryImplTest` и выполнить `./gradlew test --tests "*WorkoutRepositoryImplTest*"`.
- [ ] 1.2 Поднять Room до версии 6, добавить `MIGRATION_5_6` (пересоздание `session_exercise` без `replaced_exercise_id` и индекса, сохранение FK `exercise_id SET NULL`), экспортировать схему `6.json`; обновить `MigrationTest` тестом v5→v6 и выполнить `./gradlew compileDebugAndroidTestKotlin` (и `connectedDebugAndroidTest --tests "*MigrationTest*"` при эмуляторе).

## 2. ViewModel и экран тренировки

- [ ] 2.1 Удалить `replaceExercise` из `WorkoutSessionViewModel` и `onReplaceExercise` из `WorkoutSessionRoute`/`AppNavHost`; обновить `WorkoutSessionViewModelTest` и выполнить `./gradlew test --tests "*WorkoutSessionViewModelTest*"`.
- [ ] 2.2 Удалить кнопку «Заменить», состояние `replaceTarget` и диалог `ReplaceExerciseDialog` из `WorkoutSessionScreen`, сохранив «Пропустить»; обновить `WorkoutSessionScreenTest` (кнопки «Заменить» нет, «Пропустить» есть) и выполнить `./gradlew compileDebugAndroidTestKotlin`.

## 3. Документация и проверка

- [ ] 3.1 Обновить `docs/architecture/data-model.md` и `docs/architecture/er.md` (убрать `replaced_exercise_id`), перевести ADR-025 в статус «заменён ADR-038 в части замены; пропуск остаётся», добавить ADR-038 и запись R-89 в `docs/product/decisions.md`; проверить ссылки в реестре ADR.
- [ ] 3.2 Запустить `./gradlew build lintDebug test`, `compileDebugAndroidTestKotlin` (и `connectedDebugAndroidTest` при доступном эмуляторе), затем `openspec validate 16-remove-replace-exercise --strict --no-interactive`; исправить ошибки.
- [ ] 3.3 Обновить `docs/state/current.md`, отразив реализацию change `16-remove-replace-exercise`.

## Workflow follow-up

- Проверить change владельцем и по отдельной команде заархивировать его (`openspec archive`).
- Синхронизировать specs `workout` и `progression` при архивации; убрать упоминание замены из Purpose этих спек.
