# my_project

Android-приложение «Треня» — офлайн-конструктор и дневник тренировок на Kotlin и Jetpack Compose.
Текущее состояние и этап проекта — в `docs/state/current.md` и `docs/state/roadmap.md`.

## Стек

- Kotlin 2.2.10, Jetpack Compose (BOM 2026.02.01), Material 3
- AGP 9.5.1, Gradle 9.6.0
- minSdk 24, targetSdk 37

## Структура

- Код: `app/src/main/java/com/example/myapplication/` (`domain/`, `data/`, `ui/`, `di/`)
- Ресурсы: `app/src/main/res/`
- Карта методологии и все правила: `docs/methodology.md`
- Индекс документации: `docs/README.md`
- Правила OpenSpec: `openspec/config.yaml`
- История: `openspec/changes/archive/`, решения — `docs/product/decisions.md`, ADR — `docs/architecture/adr/`

## Команды

- Сборка: `./gradlew build`
- Debug-сборка: `./gradlew assembleDebug`
- Установка на эмулятор/устройство: `./gradlew installDebug`
- Юнит-тесты: `./gradlew test`
- Инструментальные тесты: `./gradlew connectedAndroidTest`
- Линт: `./gradlew lint`
- Release с R8: `./gradlew assembleRelease`; AAB для Google Play: `./gradlew bundleRelease`
- Проверка change: `openspec validate <change> --strict --no-interactive`
- Проверка согласованности документации: `python3 scripts/check_docs.py`

## Постоянные правила

- Этот файл — постоянные правила для агента; подробный регламент — `docs/methodology.md`.
- Источник истины: требования — `docs/`, поведение — `openspec/specs/`, запланированное
  поведение — `openspec/changes/`, статусы — `docs/state/roadmap.md` и `docs/state/current.md`.
- Менять поведение только через OpenSpec change: `propose → apply → archive`. Прямые правки кода
  вне change запрещены, включая hotfix (он тоже change с повышенной версией).
- Противоречия не разрешать самостоятельно: фиксировать `C-NN` в `docs/state/conflicts.md`, при
  необходимости заводить `Q-NN`, решение владельца — `R-NN` в `docs/product/decisions.md`;
  синхронизировать источники; повторяющуюся проблему превращать в правило или автоматическую
  проверку. Подробный порядок — `docs/methodology.md`, раздел 6.
- Не дублировать один факт в разных файлах: ссылка вместо копии. Требования — в `docs/`,
  проверяемые сценарии — только в OpenSpec.
- Архитектурное решение: ADR в `docs/architecture/adr/` (`предложено` до реализации, `принято`
  после), запись в реестре и `R-NN` в `docs/product/decisions.md`.
- `current.md` — только срез (не журнал, до 200 строк); историю вести в
  `openspec/changes/archive/` и `docs/product/decisions.md`.
- Старые `R-NN`, ADR и архив не переписывать: заменять пометками/статусами.
- Не добавлять секреты, токены и персональные данные в документацию, OpenSpec и код.
- Пользовательские строки Compose — только в `strings.xml`/`plurals` через `stringResource`/`pluralStringResource`; проверка — `python3 scripts/check_ui_strings.py`.
- Не коммитить `local.properties`, `.gradle/`, `build/`, ключи; коммит — только по отдельной
  команде.
- После каждого изменения кода или ресурсов обновлять сборки (`./gradlew assembleDebug
  assembleRelease`, при подключённом устройстве/эмуляторе — `./gradlew installDebug`), чтобы
  владелец сразу проверял изменение вручную; в ответе сообщать, что сборки обновлены, и пути к
  APK (`app/build/outputs/apk/debug/app-debug.apk` и
  `app/build/outputs/apk/release/app-release.apk`).

## Порядок чтения

1. В начале каждой сессии: `docs/state/current.md` → `docs/state/roadmap.md` →
   `docs/product/vision.md` → `docs/product/decisions.md`; затем проверить
   `docs/state/conflicts.md` и `docs/state/open-questions.md`; остальное — по необходимости.
2. Перед нетривиальной задачей или изменением документации: `docs/methodology.md`.
3. Перед proposal/design/tasks: `docs/architecture/overview.md`,
   `docs/architecture/tech-context.md`, `docs/architecture/data-model.md`.
4. Работать в рамках текущего этапа и его Exit-критерия.
5. После change обновить `docs/state/current.md` (срез); при закрытии этапа — таблицу
   `docs/state/roadmap.md`. По команде «update memory bank» обновить `current.md` и `roadmap.md`,
   проверить `conflicts.md` и `open-questions.md`.
6. `prompt-migration.md` — исторический документ разовой миграции, не действующая инструкция.
