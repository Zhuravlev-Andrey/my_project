# Tasks

## 1. Доменная модель и валидация справочников

- [x] 1.1 Добавить в `domain/catalog` модели `WeightOption`, `Exercise`,
  `ProgressionRuleSummary` (+ строка правила) и маппинг-независимые типы.
- [x] 1.2 Добавить `WeightOptionValidation`, `ExerciseValidation`; дополнить
  `MachineValidation` сообщениями для редактирования и удаления.
- [x] 1.3 Расширить `MachineRepository` операциями чтения одного тренажёра, обновления,
  удаления и работы с сеткой; добавить `ExerciseRepository` и
  `ProgressionRuleRepository` (только чтение правил).

## 2. Слой данных

- [x] 2.1 Перевести `MachineDao` в `abstract class`; добавить чтение по id, update,
  delete, подсчёт упражнений и `@Transaction`-операции сетки (вставка с автосортировкой,
  перестановка, изменение значения, удаление) по решению design.
- [x] 2.2 Добавить в `AppDatabase` и реализовать `ExerciseDao` (CRUD, подсчёт
  использований в `workout_exercise`/`session_exercise`) и `ProgressionRuleDao`
  (чтение правил и строк для сводки).
- [x] 2.3 Реализовать `MachineRepositoryImpl` (расширение), `ExerciseRepositoryImpl`,
  `ProgressionRuleRepositoryImpl` и регистрацию в `AppContainer`.

## 3. UI справочников

- [x] 3.1 Переделать `MachineListScreen` на переход к форме и удаление; обновить
  `MachineListViewModel` (выбор тренажёра, удаление, ошибки).
- [x] 3.2 Добавить `MachineDetailScreen` + `MachineDetailViewModel`: поля формы, блок
  «Сетка весов», добавление/редактирование/удаление и перестановка ступеней, ошибки
  дубликата.
- [x] 3.3 Добавить `ExerciseListScreen` + `ExerciseListViewModel` и
  `ExerciseDetailScreen` + `ExerciseDetailViewModel`: название, тренажёр, отдых,
  необязательное правило со сводкой, удаление с учётом использования.
- [x] 3.4 Обновить `AppNavHost`: вкладки «Тренажёры»/«Упражнения», маршруты списков и
  форм, `BackHandler`, передача репозиториев.

## 4. Тесты и проверка

- [x] 4.1 JVM-тесты: валидация справочников, `MachineRepositoryImpl` (сетка, удаление),
  `ExerciseRepositoryImpl`, ViewModel-состояния.
- [x] 4.2 Instrumented-тесты: автосортировка/уникальность/перестановка сетки, каскад
  удаления тренажёра, запрет удаления используемых тренажёра и упражнения.
- [x] 4.3 Compose-тест формы тренажёра и формы упражнения (поля и сводка правила).
- [x] 4.4 Прогнать `./gradlew test lintDebug build` и `connectedDebugAndroidTest` на
  эмуляторе; исправить найденное.

## 5. Документация

- [x] 5.1 Обновить `docs/state/current.md`: статус `01-add-catalog`, что реализовано,
  известные ограничения (правила прогрессии доступны только для чтения до
  `05-add-progression`).
