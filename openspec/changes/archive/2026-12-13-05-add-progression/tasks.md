# Tasks

## 1. Домен прогрессии

- [x] 1.1 Добавить `domain/progression`: модели (`MaxEntry`, `ExerciseProgress`, `BodyWeightEntry`,
  `WeightRecommendation`, `ProgressionSet`, `HistoricalSession`) и `ProgressionCalculator`
  (статус, серия, перерыв >14 дней, рекомендации повышения/снижения, R-28); JVM-тест
  `ProgressionCalculatorTest`; проверить `./gradlew test --tests "*ProgressionCalculator*"`.
- [x] 1.2 Добавить `ProgressionRepository` (история максимумов, вес тела, рекомендация, применение,
  отклонение) и расширить `ProgressionRuleRepository` методами создания/изменения/удаления/usage;
  проверить сборку.

## 2. Данные и отметка отклонения

- [x] 2.1 Добавить `ProgressionDao` (история/последний максимум, вес тела, упражнение/тренажёр/
  сетка/правило, вставка максимума) и зарегистрировать в `AppDatabase`; проверить сборку.
- [x] 2.2 Реализовать `ProgressionRepositoryImpl` и `RejectionStore` (SharedPreferences), добавить
  `progressionRepository` в `AppContainer`; JVM-тесты на фейковых DAO и in-memory store; проверить
  `./gradlew test --tests "*ProgressionRepositoryImpl*"`.

## 3. Статус, серия и рекомендации в тренировке

- [x] 3.1 В `WorkoutRepositoryImpl` вычислять и сохранять `session_exercise.status` при завершении
  упражнения; отдавать `computedStatus` для незавершённых с пересчётом при сохранении/правке
  подхода (R-26, R-75); JVM-тест репозитория; проверить `./gradlew test`.
- [x] 3.2 В `WorkoutSessionViewModel` запрашивать рекомендацию для упражнений без подходов и
  обрабатывать «Применить»/«Отклонить»; JVM-тест ViewModel; проверить `./gradlew test`.
- [x] 3.3 Показать в `WorkoutSessionScreen` плашку рекомендации с кнопками, скрывать после первого
  подхода (R-71, R-76); показать вычисленный статус; проверить сборку.

## 4. Правила прогрессии

- [x] 4.1 Добавить операций CRUD правил в `ProgressionRuleDao`/`ProgressionRuleRepositoryImpl` и
  `ProgressionRuleValidation` (один `CALCULATED`, `repsMin <= repsMax`, уникальное название,
  блокировка удаления используемого); JVM-тест; проверить `./gradlew test`.
- [x] 4.2 Реализовать `RuleListViewModel`/`RuleListScreen` (название, подходы, успехи, расчётный
  процент, создание, открытие); проверить сборку.
- [x] 4.3 Реализовать `RuleDetailViewModel`/`RuleDetailScreen` (название, успехи, строки подходов,
  роли, подсказки, удаление с проверкой использования); проверить сборку.

## 5. Экран прогресса и навигация

- [x] 5.1 Реализовать `ProgressViewModel`/`ProgressScreen`: выбор упражнения, Canvas-график
  фактического максимума с датами, текущий максимум и история, блок веса тела (R-64, R-73);
  проверить сборку.
- [x] 5.2 Подключить маршруты `RULES`, `RULE_DETAIL`, `MORE`, `PROGRESS` и вкладки «Правила»/«Ещё»
  в `AppNavHost` с `BackHandler`; проверить ручной сценарий на эмуляторе.

## 6. Тесты и документация

- [x] 6.1 Добавить instrumented-тест `ProgressionDaoTest` (история максимумов, вес тела,
  использование правила) и Compose-тесты экрана прогресса, правил и плашки рекомендации.
- [x] 6.2 Прогнать `./gradlew build lintDebug test connectedAndroidTest` на эмуляторе API 37 и
  исправить падения.
- [x] 6.3 Обновить `docs/state/current.md` (этап 6, `05-add-progression`) и добавить ADR-033 об
  отметке отклонения; проверить полноту записи.

## Workflow follow-up

- После проверки change владельцем — заархивировать `05-add-progression` (`openspec archive`) и
  обновить статус в `docs/state/roadmap.md`.
