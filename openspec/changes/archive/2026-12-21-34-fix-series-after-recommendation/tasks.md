# Tasks

## 1. Доменная логика и репозиторий

- [x] 1.1 В `domain/progression/ProgressionRepository.kt` добавить обязательный параметр `sessionStartedAt: Long` в `applyRecommendation` и `rejectRecommendation`; в `domain/progression/ProgressionModels.kt` перевести `consecutiveSuccesses` на включительную границу `startedAt >= seriesFloorMillis`. Проверка — `./gradlew test --tests "*ProgressionCalculatorTest*"`.
- [x] 1.2 В `data/progression/ProgressionRepositoryImpl.kt` записывать в `ExerciseMaxEntity.setOn` и в `RecommendationRejectionStore.markRejected` переданное `sessionStartedAt` вместо `clock()`, сохранив пересчёт рекомендации и ошибки при отсутствии максимума/шага. Проверка — `./gradlew test --tests "*ProgressionRepositoryImplTest*"`.

## 2. ViewModel, фейки и регрессионные тесты

- [x] 2.1 В `WorkoutSessionViewModel` передавать `session.startedAt` из активной сессии в `applyRecommendation` и `rejectRecommendation` (при отсутствии сессии — сообщение об ошибке без записи); обновить `FakeProgressionRepository` и вызовы в тестах. Проверка — `./gradlew test --tests "*WorkoutSessionViewModelTest*"`.
- [x] 2.2 Добавить регрессионные JVM-тесты: тренировка применения повышения с `ABOVE` даёт серию 1 и рекомендацию после второго успеха (сценарий «№15 → №16 → №17»), аналогично для снижения и отклонения; отдельно проверить, что прошлые успехи до `sessionStartedAt` не входят. Проверка — `./gradlew test --tests "*ProgressionCalculatorTest*" --tests "*ProgressionRepositoryImplTest*"`.

## 3. Документация, версия и проверки

- [x] 3.1 Зафиксировать `C-27` в `docs/state/conflicts.md` (код против спеки `progression`) и решение `R-109` в `docs/product/decisions.md`; обновить `docs/state/testing-report.md` результатами JVM- и lint-проверок. Проверка — `python3 scripts/check_docs.py`.
- [x] 3.2 Поднять версию hotfix в `app/build.gradle.kts` до `versionCode 7`, `versionName "1.1.3"`, выполнить `./gradlew test lintDebug compileDebugAndroidTestKotlin`, `python3 scripts/check_ui_strings.py`, `python3 scripts/check_docs.py`, `openspec validate 34-fix-series-after-recommendation --strict --no-interactive` и `./gradlew assembleRelease`; зафиксировать SHA-256 APK в `docs/state/current.md`. Проверка — успешные команды и записанный SHA-256.
- [x] 3.3 Обновить `docs/state/conflicts.md`: `C-27` со статусом `решено`/`закрыто` после синхронизации спеки при архивации и ссылкой на `R-109` и регрессионные тесты. Проверка — `python3 scripts/check_docs.py`.
- [x] 3.4 Обновить `docs/state/current.md`. Проверка — `python3 scripts/check_docs.py`, `openspec validate 34-fix-series-after-recommendation --strict --no-interactive`.

## Workflow follow-up

- Заархивировать change `34-fix-series-after-recommendation` после проверки и синхронизировать спеку `progression`.
