# Архитектура: обзор

Документ описывает текущую архитектуру и границы слоёв. Поведение системы и проверяемые
сценарии — только в `openspec/specs/`; история архитектурных решений — в
`docs/architecture/adr/`. Детали модели — в `docs/architecture/data-model.md`, стек и команды —
в `docs/architecture/tech-context.md`. Текущий срез проекта — в `docs/state/current.md`. Если
документ расходится с фактом — заводится `C-NN` в `docs/state/conflicts.md`.

## Текущая архитектура

Одномодульное Compose-приложение, MVVM + однонаправленный поток данных (UDF). Слои разделены
пакетами внутри `:app`; отдельных Gradle-модулей на MVP нет.

```
UI (Compose)  →  ViewModel  →  Repository  →  DAO / Room
     ↑                │              │
     └── UiState ←────┘              └── domain (чистые расчёты)
```

- `ui/` — экраны, компоненты, навигация, тема. Экраны получают `UiState` и отправляют события в
  ViewModel; прямых обращений к DAO нет.
- `ui/<feature>/` — `<Feature>Screen.kt`, `<Feature>ViewModel.kt`, `UiState` (data class или
  sealed interface), одноразовые события — через `Channel`/`SharedFlow`.
- `domain/` — чистые функции без Android: расчёт веса по сетке, оценка прогрессии, статус
  упражнения, валидация ввода, интерфейсы репозиториев. Тестируются JVM-тестами.
- `data/local/` — Room: `entity/`, `dao/`, `AppDatabase`, `DatabaseMigrations`.
- `data/<feature>/` — реализации репозиториев, отдают `Flow` для чтения и `suspend` для записи;
  `SharedPreferencesRejectionStore` — отметка отклонения рекомендации (ADR-033).
- `data/backup/` — JSON-экспорт/импорт и DTO бэкапа (R-44, R-99, ADR-010).
- `di/` — ручной DI: `AppContainer` в `MyApplication`.
- `MainActivity` — единственная Activity, `setContent { AppNavHost() }`, edge-to-edge.

Источник: ADR-007, ADR-008, ADR-026, `app/src/main/java/com/example/myapplication/`.

## Правило зависимостей

Принято (R-41, ADR-026): направление зависимостей `ui → domain ← data`. `domain` не зависит от
Android, Room и Compose. Интерфейсы репозиториев находятся в `domain`, реализации — в `data`. UI
зависит от доменных моделей и интерфейсов, но не от Room-сущностей и DAO. `data` реализует
интерфейсы `domain` и может зависеть от Room; `domain` о `data` не знает.

```
ui ──────────────→ domain ←────────────── data
│                    ↑                      │
│                    └── интерфейсы ◄───────┘
└── Compose, ViewModel     репозиториев     Room, DAO, DTO
```

Следствия:

- Room-сущности не используются как модели чтения в UI; для UI и домена — отдельные модели или
  маппинг на границе `data`. Это заменяет прагматичное упрощение MVP (Room-сущности как модели
  чтения) по R-41/ADR-026.
- Расчёты веса, прогрессии и статусов живут в `domain` и не импортируют Android/Room.
- Ошибки данных не пробрасываются исключениями в UI: репозитории возвращают `Result<T>` или
  доменную ошибку, ViewModel кладёт её в `UiState`.

## Группировка по фичам внутри слоёв

Текущая структура пакетов (R-41, ADR-026):

```
com.example.myapplication
├── domain/
│   ├── model/          # общие типы: статусы, SetKind
│   ├── catalog/        # тренажёры, сетки, упражнения
│   ├── program/        # тренировки-шаблоны, состав, текущая тренировка
│   ├── workout/        # сессия, подходы, максимумы, таймер
│   ├── history/        # завершённые тренировки, история подходов
│   └── progression/    # правила, рекомендации, прогресс, вес тела
├── data/
│   ├── local/          # Room: entity/, dao/, AppDatabase, миграции
│   ├── catalog/
│   ├── program/
│   ├── workout/
│   ├── history/
│   └── progression/
├── ui/
│   ├── navigation/
│   ├── catalog/
│   ├── program/
│   ├── workout/
│   ├── history/
│   ├── progress/
│   ├── progression/
│   ├── more/           # «Ещё», «Данные»
│   └── theme/
└── di/
```

Имена `program`/`Program*` сохранены после уплощения тренировок (R-83, ADR-034) как техдолг;
отдельный `data/backup/` реализован после MVP (R-44, R-99).

## Сценарии и потоки

Поведение и проверяемые сценарии не дублируются в этом документе: источник истины —
`openspec/specs/` (области `workout`, `history`, `progression`, `program`, `catalog`,
`navigation`, `app-quality`). Исторические проектные сценарии этапа 2 заменены реализованными
спеками; sequence-диаграммы для сложных новых потоков добавляются в `design.md` change-а.

## Один модуль и проверка границ

Принято (R-41, ADR-026): на MVP остаётся один модуль `:app`. Границы слоёв проверяются
автоматически: правила зависимостей (`domain` не импортирует `android.*`, `androidx.room.*`,
`data.*`; `ui` не импортирует `data.local.*`) вынесены в JVM-тест архитектуры
`ArchitectureBoundaryTest` на этапе 4.

## Ошибки

- Ожидаемые ошибки (валидация, конфликт уникальности, битый файл импорта) — доменные типы, не
  исключения; UI показывает русское сообщение и не теряет введённые данные.
- Неожиданные ошибки логируются через `Log` с тегом; crash-reporting и аналитика не добавляются
  (ADR-004). Глобальный обработчик добавлен в `MyApplication` на этапе 4.

Источник: прежний memory bank (история в git).

## Безопасность и приватность

- Нет разрешения `INTERNET` и сетевых вызовов; нет аккаунтов, аналитики и телеметрии.
- Секретов в коде и репозитории нет; ключи подписи — вне репозитория (этап 4/8).
- Отключение системного облачного backup реализовано на этапе 4 (ADR-012, R-18):
  `allowBackup="false"`, правила исключают все домены. Перенос данных — через явный
  экспорт/импорт JSON через SAF (R-44, R-99, ADR-010).
- Экспортированный файл пользователь выбирает через SAF; приложение не пишет во внешние каталоги
  без его действия.
- Фото тренажёра обрабатывается на устройстве (лимит входа 20 МБ, длинная сторона 1280 px, JPEG
  80, без EXIF/геометок, лимит результата 2 МБ) и хранится в Room (`machine_photo`, BLOB, R-104,
  ADR-040). Камера запускается системным приложением через `TakePicture` с временным файлом в
  `cacheDir/machine_photos/`, галерея — через `PickVisualMedia`; новые разрешения не добавляются.
  В манифесте — один неэкспортируемый `FileProvider` (`${applicationId}.fileprovider`), отдающий
  только `cache-path machine_photos/`; временный файл удаляется после обработки/отмены, при
  старте маршрута удаляются устаревшие файлы. Фото также показывается миниатюрой в списке
  тренажёров (R-107, ADR-041); в завершённой истории фото нет. `ManifestPolicyTest` проверяет один
  provider и отсутствие разрешений.
- Для Play Data Safety: данные не собираются и не передаются.

Источник: `AndroidManifest.xml`, ADR-004, ADR-012, ADR-040.

## Риски и спайки

Проверено на этапах 5–8: Room + KSP на AGP 9.5.1 / Kotlin 2.2.10, R8 и release-сборка,
миграции Room v1→v7 (`MigrationTest`), minSdk 24 (используются `Long`-таймстемпы), отказ от
Navigation Compose в пользу `AppScreen`. Остаточные известные проблемы и ручные проверки —
в `docs/state/current.md` и `docs/state/testing-report.md`: проверка на API 24, живой TalkBack,
замер прокрутки на реальном устройстве, решение по baseline profile после подтверждённой
проблемы. Риск отсутствия внешней валидации принят на этапе 0.

Источник: `docs/state/testing-report.md`, `docs/state/current.md`, ADR-004, ADR-007.

## Процесс

- Поведение — в `openspec/specs/`, изменения — в `openspec/changes/` (схема `spec-driven`);
  спеки пишутся в Given/When/Then, артефакты и UI — на русском.
- Правила работы и карта методологии — `AGENTS.md`, `docs/README.md`, `docs/methodology.md`,
  `openspec/config.yaml`; статусы — `docs/state/roadmap.md` и `docs/state/current.md`.
- Трудно откатываемые решения фиксируются в ADR; противоречия — `C-NN` в
  `docs/state/conflicts.md`, решения владельца — `R-NN` в `docs/product/decisions.md`.

Источник: `openspec/config.yaml`, ADR-001, ADR-021.

## Связанные документы

- Методология и карта структуры: `docs/methodology.md`
- Модель данных: `docs/architecture/data-model.md`
- Технический контекст: `docs/architecture/tech-context.md`
- ADR: `docs/architecture/adr/`
- Открытые вопросы: `docs/state/open-questions.md`
- Расхождения: `docs/state/conflicts.md`
- Диаграммы: `docs/architecture/context.md`, `docs/architecture/er.md`, `docs/ux/screens.md`
