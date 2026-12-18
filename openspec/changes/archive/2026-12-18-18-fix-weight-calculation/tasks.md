# Tasks

## 1. Расчёт и репозиторий

- [x] 1.1 Упростить `WeightCalculator.calculateWeight` до «процент от максимума → ближайшая ступень сетки» без базового веса; удалить неиспользуемые helper-функции; обновить `ExerciseMaxPolicy.recalculatePlannedWeights` и вызов в `WorkoutRepositoryImpl`; обновить тесты `WorkoutCalcTest` и `WorkoutRepositoryImplTest`, добавив кейс 25/50/100 % при максимуме 50, сетке 10–50 и базовом весе 5 → 10/30/50. Проверка: `./gradlew test --tests "*WorkoutCalcTest*" --tests "*WorkoutRepositoryImplTest*"` зелёный.
- [x] 1.2 Обновить подсказку в `WorkoutSessionScreen` («в расчёте веса не участвует») и `WorkoutSessionScreenTest`; выполнить `./gradlew compileDebugAndroidTestKotlin`. Проверка: успешно.

## 2. Документация

- [x] 2.1 Обновить спеку `workout` (дельта change), глоссарий, `docs/architecture/data-model.md`, ADR-039 и R-91 в `docs/product/decisions.md`, пометить R-06 как уточнённый R-91 в части базового веса.
- [x] 2.2 Выполнить `./gradlew build lintDebug test compileDebugAndroidTestKotlin`, `openspec validate 18-fix-weight-calculation --strict --no-interactive`, при доступном эмуляторе — `connectedDebugAndroidTest`; заархивировать change и синхронизировать спеку.

## 3. Завершение

- [x] 3.1 Обновить `docs/state/current.md`, пересобрать подписанный release APK (`./gradlew assembleRelease`) и установить на устройство/эмулятор для повторной проверки сценария владельца.
