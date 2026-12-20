# Tasks

## 1. Экран сессии

- [x] 1.1 В `WorkoutSessionScreen` переименовать верхнее действие в «Завершить тренировку» (`session_finish`), скрывать его, когда все упражнения завершены/пропущены или сессия пуста; нижнюю кнопку «Завершить тренировку» оставить для финальных действий. Проверка — `WorkoutSessionScreenTest`.
- [x] 1.2 Добавить диалог подтверждения «Завершить тренировку?» (`ConfirmDialog`, `destructive = false`) для верхней, нижней и пустой кнопок с числом выполненных/пропущенных упражнений и предупреждением о неизменяемости; `onFinish` вызывать только по «Завершить», по «Отмене» сессия остаётся активной. Добавить строки в `strings.xml` и `docs/ux/texts.md`. Проверка — `WorkoutSessionScreenTest`, `python3 scripts/check_ui_strings.py`.

## 2. Тесты и документация

- [x] 2.1 Обновить UI/E2E-тесты: `WorkoutSessionScreenTest` (название верхней кнопки, отсутствие дублирования, подтверждение/отмена для верхней, нижней и пустой кнопок), `WorkoutCycleE2ETest` и `SessionRecoveryAndHistoryDeletionE2ETest` (подтверждение перед запросом веса тела). Проверка — `./gradlew test lintDebug compileDebugAndroidTestKotlin`, при эмуляторе `connectedDebugAndroidTest`.
- [x] 2.2 Обновить `docs/ux/screens.md` (SC-09/SC-12: верхняя кнопка «Завершить тренировку» без дублирования, диалог подтверждения для всех способов завершения), зафиксировать решение R-106 в `docs/product/decisions.md`, проверить `docs/state/conflicts.md`. Проверка — `python3 scripts/check_docs.py`, `openspec validate 31-finish-workout-confirmation --strict --no-interactive`.
- [x] 2.3 Зафиксировать результаты проверок в `docs/state/testing-report.md` и обновить `docs/state/current.md` (срез и активные change-и, до 200 строк). Проверка — `python3 scripts/check_docs.py`.

## Workflow follow-up

- Заархивировать change `31-finish-workout-confirmation` после проверки владельцем и синхронизировать спеку `workout`.
