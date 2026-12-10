# Proposal

## Why

Этап 4 закрыт, но в коде нет ни Room, ни слоёв `domain`/`data`/`ui`: приложение всё ещё
показывает шаблонный `Greeting`. Прежде чем реализовывать MVP по change-ам этапа 6, нужен тонкий
сквозной срез «экран → ViewModel → репозиторий → Room → ответ», который проверит рискованные
решения (Room+KSP на AGP 9.5.1/Kotlin 2.2.10, схема v1, циклические FK, ручной DI) и задаст
шаблон для новых экранов.

## What Changes

- Подключаются зависимости и плагины: Room (`room-runtime`, `room-ktx`, `room-compiler` через
  KSP), Lifecycle (`lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`), корутины.
- Создаётся `AppDatabase` (версия 1, `exportSchema = true`) со всеми 13 таблицами схемы v1 из
  `docs/architecture/data-model.md`; сущности переносятся из `start.kts`, но приводятся к v1
  (тип тренажёра, `is_calculated`, `is_warmup`, `rir`, `MuscleGroup` и т. п. убираются; добавляются
  `session_exercise`, `body_weight`, `plan.current_workout_id`; роли подходов — `REQUIRED`/
  `CALCULATED`).
- Схема экспортируется в `app/schemas/` и коммитится; `fallbackToDestructiveMigration` не
  используется.
- Добавляется ручной DI: `AppContainer` в `MyApplication` создаёт `AppDatabase` и репозиторий.
- Реализуется один сквозной сценарий из `01-add-catalog` (тонкий срез, без дублирования спеки):
  список тренажёров из Room и добавление тренажёра (название, базовый вес, заметка) с сохранением
  в БД и обновлением списка; данные переживают перезапуск приложения.
- Добавляется `ui/catalog/` (`MachineListScreen`, `MachineListViewModel`, `UiState`), интерфейс
  репозитория в `domain/catalog/`, реализация в `data/catalog/`, DAO в `data/local/`.
- `MainActivity` переключается с `Greeting` на экран списка тренажёров; `MyApplication` передаёт
  контейнер.
- Добавляется DAO-тест на устройстве/эмуляторе и JVM-тест репозитория-маппера; архитектурный тест
  `ArchitectureBoundaryTest` остаётся зелёным.
- **BREAKING** для внутреннего кода: шаблонный `Greeting` удаляется, `MainActivity` показывает
  продуктовый экран.

Вне объёма: остальные экраны и фичи из `01-add-catalog`…`06-add-app-quality`, навигация на 5
вкладок, правила прогрессии, тренировки, история, прогресс, экспорт/импорт, миграции схемы,
release-подпись, baseline profile.

## Capabilities

### New Capabilities

### Modified Capabilities

Поведение тонкого среза уже описано в change `01-add-catalog` (создание тренажёра, базовый вес,
заметка). Новых требований уровня спеки этот change не вводит, поэтому спеки не создаются:
`.openspec.yaml` содержит `skip_specs: true`. После реализации срез будет закрыт главной спекой
`catalog` при архивации `01-add-catalog` на этапе 6.

## Impact

Затрагивает `app/build.gradle.kts`, `gradle/libs.versions.toml`, `settings.gradle.kts` (плагин
KSP), `AndroidManifest.xml` (`android:name=".MyApplication"` уже задан), `MainActivity.kt`,
`MyApplication.kt`, `app/schemas/`, новые пакеты `di/`, `data/local/`, `data/catalog/`,
`domain/catalog/`, `ui/catalog/`, тесты. Ссылки: US-01, FR-01, BR-01, BR-03, UC-01, R-38, R-69,
ADR-005…011, ADR-026, ADR-027, ADR-029…032, `docs/architecture/tech-context.md`,
`docs/architecture/data-model.md`. Exit-критерий этапа 5: скелет работает на устройстве/эмуляторе,
сборка воспроизводима, новые экраны добавляются по отработанному шаблону.
