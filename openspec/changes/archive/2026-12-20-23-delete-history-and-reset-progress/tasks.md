# Tasks

## 1. Подготовка и решения

- [x] 1.1 Согласовать открытые вопросы change 23 (вид подтверждения массовых действий, очистка отметок отклонений, способ удаления одной тренировки, статистика и фильтр истории) — решения владельца R-97 и R-98 зафиксированы в proposal/design.

## 2. Данные и репозитории

- [x] 2.1 Добавить удаление завершённой сессии и массовую очистку завершённых сессий в DAO/репозиторий (проверка `finished_at != null`, транзакция, каскад `session_exercise`/`session_set`, сохранение `exercise_max`/`body_weight`/незавершённой сессии); проверка — юнит- и instrumented-тесты `WorkoutRepositoryImplTest`/DAO покрывают удаление и сохранность связанных данных.
- [x] 2.2 Добавить очистку веса тела (`deleteAllBodyWeights`) и сброс прогресса (`deleteAllExerciseMax`) в `ProgressionRepository`/DAO; добавить очистку отметок отклонений (`clearAll()` в `RecommendationRejectionStore`/`SharedPreferencesRejectionStore`); проверка — тесты репозитория и `SharedPreferencesRejectionStore` проходят.
- [x] 2.3 Проверить, что удаление завершённой сессии не ломает незавершённую сессию и текущую тренировку; проверка — регрессионные тесты `WorkoutRepositoryImplTest`/`ProgramRepositoryImplTest` зелёные.

## 3. UI

- [x] 3.1 В `CompletedWorkoutsScreen.kt` добавить меню действий (`more_horiz`) в строке сессии с пунктом «Удалить», `ConfirmDialog` и snackbar; проверка — UI-тест удаления одной сессии и отмены проходит.
- [x] 3.2 В `DataScreen.kt` добавить строки-действия «Очистить завершённые тренировки», «Очистить вес тела» и «Сбросить прогресс» с предупреждениями и одним подтверждением destructive-кнопкой в `ConfirmDialog` (R-97); проверка — UI-тест `DataScreenTest` проверяет наличие действий, подтверждение и отмену.
- [x] 3.3 Проверить пустые состояния после очистки («Завершённых тренировок пока нет», пустая вкладка «Вес тела»); проверка — UI-тесты пустых состояний проходят.

## 4. Документация и завершение

- [x] 4.1 Обновить `docs/architecture/data-model.md` (жизненный цикл удаления сессий/веса/максимумов), `docs/ux/screens.md`, `docs/ux/texts.md`, при необходимости ADR/R; обновить дельты `history`, `progression`, `navigation`; проверка — `python3 scripts/check_docs.py` и `openspec validate 23-delete-history-and-reset-progress --strict --no-interactive` зелёные.
- [x] 4.2 Выполнить `./gradlew test lintDebug` и доступные instrumented-тесты; проверка — команды зелёные.
- [x] 4.3 Обновить `docs/state/current.md`; проверка — `python3 scripts/check_docs.py` зелёный.
