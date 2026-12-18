# Tasks

## 1. Данные и репозиторий истории

- [x] 1.1 Описать модели чтения `domain/history` (`CompletedSessionSummary`, `HistorySession`,
  `HistoryExercise`, `HistorySet`, `ExerciseHistoryEntry`) и интерфейс `HistoryRepository`
  (завершённые сессии программы, детали сессии, история упражнения); проверить сборку.
- [x] 1.2 Добавить `HistoryDao` с запросами к `session`, `session_exercise`, `session_set`
  (только завершённые сессии, порядок по датам, исключение текущей сессии, чтение снимков) и
  зарегистрировать в `AppDatabase`; проверить сборку.
- [x] 1.3 Реализовать `HistoryRepositoryImpl` с маппингом entity → доменные модели; добавить
  `historyRepository` в `AppContainer`; JVM-тест на фейковом DAO; проверить
  `./gradlew test --tests "*HistoryRepositoryImpl*"`.

## 2. Список и детали завершённых тренировок

- [x] 2.1 Расширить `WorkoutListViewModel`/`WorkoutListUiState` завершёнными сессиями выбранной
  программы и событием открытия деталей; JVM-тест ViewModel; проверить `./gradlew test`.
- [x] 2.2 Добавить в `WorkoutListScreen` секцию «Завершённые тренировки» (название, дата, пустое
  состояние без кнопки старта) и переход по клику; проверить сборку.
- [x] 2.3 Реализовать `HistorySessionViewModel` и `HistorySessionScreen` — детали сессии только
  для чтения (название, дата, упражнения, подходы, цели и факт, описания, статусы); проверить
  сборку.
- [x] 2.4 Подключить маршрут `HISTORY_SESSION` в `AppNavHost` (`sessionId`, `BackHandler`,
  возврат на «Тренировки»); проверить ручной сценарий на эмуляторе.

## 3. История подходов в карточке упражнения

- [x] 3.1 В `WorkoutSessionViewModel` подгружать историю для завершённых упражнений
  (`loadExerciseHistory` по `exercise_id`, без текущей сессии) и отдавать в UI-состоянии;
  JVM-тест ViewModel; проверить `./gradlew test`.
- [x] 3.2 Показать в `WorkoutSessionScreen` под кнопками «Завершить упражнение»/«Перейти к
  следующему» секцию «История подходов» по датам с весом, повторами и статусом; проверить сборку.

## 4. Тесты и документация

- [x] 4.1 Добавить instrumented-тест `HistoryDaoTest` (фильтр `finished_at`, порядок, исключение
  текущей сессии, снимки); проверить на эмуляторе.
- [x] 4.2 Добавить Compose instrumented-тесты секции завершённых тренировок и экрана деталей;
  проверить на эмуляторе.
- [x] 4.3 Прогнать `./gradlew build lintDebug connectedAndroidTest` на эмуляторе API 37 и
  исправить падения.
- [x] 4.4 Обновить `docs/state/current.md` (этап 6, `04-add-history`); проверить полноту записи.

## Workflow follow-up

- После проверки change владельцем — заархивировать `04-add-history` (`openspec archive`).
- Обновить статус в `docs/state/roadmap.md`.
