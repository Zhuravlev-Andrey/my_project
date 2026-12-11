# Tasks

## 1. Домен и данные

- [x] 1.1 Добавить доменные модели и интерфейс `ProgramRepository` в `domain/program`
      (программа, тренировка, состав, сводка), валидацию названий и `WorkoutOrdering.next`.
- [x] 1.2 Добавить `ProgramDao` в `data/local/dao` с запросами программ, тренировок и состава,
      транзакциями перестановки и удаления программы с историей; подключить в `AppDatabase`.
- [x] 1.3 Реализовать `ProgramRepositoryImpl` в `data/program` и зарегистрировать его в
      `AppContainer`.

## 2. UI

- [x] 2.1 Реализовать `WorkoutListViewModel` и `WorkoutListScreen` (SC-01/SC-06): чипы программ,
      создание/переименование/удаление, список тренировок, текущая, добавление и перестановка.
- [x] 2.2 Реализовать `WorkoutDetailViewModel` и `WorkoutDetailScreen` (SC-07): название, состав,
      добавление, перестановка, удаление упражнения, переход к редактированию упражнения.
- [x] 2.3 Реализовать `ExercisePickerViewModel` и `ExercisePickerScreen` (SC-22) с созданием
      упражнения на месте.
- [x] 2.4 Расширить `AppNavHost`: вкладка «Тренировки» и маршруты списка, деталей, выбора
      упражнения; возврат после создания упражнения добавляет его в тренировку.

## 3. Тесты

- [x] 3.1 JVM-тесты: валидация, `WorkoutOrdering.next`, `ProgramRepositoryImpl` на фейковом DAO.
- [x] 3.2 Instrumented-тесты `ProgramDaoTest`: позиции, unique, каскад и удаление сессий.
- [x] 3.3 Compose-тесты списка тренировок и формы тренировки.

## 4. Завершение

- [x] 4.1 Прогнать `./gradlew build lintDebug` (и `connectedDebugAndroidTest` при эмуляторе),
      починить замечания.
- [x] 4.2 Обновить `docs/state/current.md`; проверить `openspec validate 02-add-program --strict`.
