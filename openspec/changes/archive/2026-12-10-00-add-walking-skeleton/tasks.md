# Tasks

## 1. Зависимости и сборочный каркас

- [x] 1.1 Добавить в `gradle/libs.versions.toml` версии и алиасы Room (`room-runtime`, `room-ktx`,
  `room-compiler`), KSP-плагина, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`,
  `kotlinx-coroutines-android`, `room-testing`; проверить, что `./gradlew tasks` выполняется.
- [x] 1.2 Подключить KSP и Room в `settings.gradle.kts`/`app/build.gradle.kts`, задать
  `ksp { arg("room.schemaLocation", "$projectDir/schemas") }`; собрать `./gradlew assembleDebug`
  без ошибок.
- [x] 1.3 Добавить `sourceSets`/`ksp`-каталог для `androidTest` при необходимости и проверить, что
  `./gradlew testDebugUnitTest` проходит.

## 2. Схема Room v1 (`data/local`)

- [x] 2.1 Описать 13 сущностей по `docs/architecture/data-model.md` (включая `session_exercise`,
  `body_weight`, `plan.current_workout_id`, роли `REQUIRED`/`CALCULATED`, без `MachineType`,
  `is_calculated`, `is_warmup`, `rir`); проверить компиляцию `./gradlew assembleDebug`.
- [x] 2.2 Добавить enum `SetKind`/`ExerciseStatus` и `TypeConverter`, сохраняющие стабильные
  текстовые коды; покрыть JVM-тестом конвертера (оба направления, неизвестное значение — ошибка).
- [x] 2.3 Создать `AppDatabase` (`version = 1`, `exportSchema = true`, все сущности) и
  `DatabaseMigrations` (пустой, без destructive fallback); проверить появление
  `app/schemas/com.example.myapplication.data.local.AppDatabase/1.json` и его соответствие таблице
  v1 в `docs/architecture/data-model.md`.
- [x] 2.4 Реализовать `MachineDao` (`Flow<List<MachineEntity>>`, `insert`, `count`); покрыть
  instrumented-тестом `Room.inMemoryDatabaseBuilder` вставку и чтение; проверить
  `./gradlew connectedAndroidTest`.
- [x] 2.5 Проверить создание/удаление схемы с FK `plan.current_workout_id ↔ workout.plan_id` и
  каскадами `machine → weight_option`; добавить instrumented-тест; при отклонении от решения
  collaboration-дизайна зафиксировать ADR и запись в `docs/product/decisions.md`, иначе отметить,
  что не требуется.

## 3. Домен (`domain/catalog`)

- [x] 3.1 Добавить доменную модель `Machine` (id, name, baseWeightKg, note) и интерфейс
  `MachineRepository` (`observeMachines(): Flow<List<Machine>>`, `addMachine(...)`)
  без импортов Android/Room; проверить `ArchitectureBoundaryTest`.
- [x] 3.2 Добавить валидацию базового веса (неотрицательный; гантели — вес одной гантели, R-69)
  в `domain/catalog`; покрыть JVM-тестом граничных значений (0, отрицательное, положительное).

## 4. Реализация данных (`data/catalog`)

- [x] 4.1 Реализовать `MachineRepositoryImpl` с маппингом `MachineEntity ↔ Machine` на границе
  `data`; покрыть JVM-тестом маппинга и сохранения через фейковый `MachineDao`.
- [x] 4.2 Создать `di/AppContainer` в `MyApplication`, создающий `AppDatabase` и
  `MachineRepositoryImpl`; проверить, что `./gradlew assembleDebug` проходит и контейнер
  инициализируется в `Application.onCreate`.

## 5. UI-срез (`ui/catalog`)

- [x] 5.1 Реализовать `MachineListViewModel` с `UiState` (`Loading`/`Empty`/`Content`/`Error`),
  чтением через `Flow` и добавлением тренажёра в `viewModelScope`; покрыть JVM-тестом на фейковом
  репозитории (пусто → контент, добавление обновляет состояние, ошибка → `Error`).
- [x] 5.2 Реализовать `MachineListScreen` (список, FAB «Добавить», форма название/базовый вес/
  заметка) на Material 3; добавить Compose-тест пустого состояния и отображения элемента списка.
- [x] 5.3 Заменить `Greeting` на `AppNavHost`-заглушку с `MachineListScreen` в `MainActivity`,
  передать `AppContainer` из `MyApplication`; проверить ручной запуск `./gradlew installDebug` и
  сценарий: добавить тренажёр → он в списке → перезапуск → сохранился.

## 6. Интеграция и качество

- [x] 6.1 Прогнать `./gradlew build lintDebug` и `./gradlew connectedAndroidTest`; убедиться, что
  сборка, lint, unit- и instrumented-тесты зелёные.
- [x] 6.2 Убедиться, что новые экраны добавляются по шаблону: проверить, что пакеты `ui/<feature>`,
  интерфейс в `domain/<feature>`, реализация в `data/<feature>` и `AppContainer` описаны в
  `docs/architecture/overview.md`/`tech-context.md`; при необходимости обновить документацию.
- [x] 6.3 Обновить `docs/state/current.md` (Room подключён, схема v1, срез работает, известные
  проблемы) и статус этапа 5 в `docs/state/roadmap.md`.

## Workflow follow-up

- Заархивировать change после проверки Exit-критерия этапа 5 (`openspec archive`).
- Перенести оставшиеся задачи `01-add-catalog` на этап 6.
