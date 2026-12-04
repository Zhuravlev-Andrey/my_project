# my_project

Android-приложение на Kotlin и Jetpack Compose; сейчас стартовый шаблон Empty Activity,
продуктовый код ещё не реализован.

## Стек

- Kotlin 2.2.10, Jetpack Compose (BOM 2026.02.01), Material 3
- AGP 9.5.1, Gradle 9.6.0
- minSdk 24, targetSdk 37

## Структура

- `app/src/main/java/com/example/myapplication/` — код приложения (`MainActivity.kt`, `ui/theme/`)
- `app/src/main/res/` — ресурсы: строки, темы, иконки
- `docs/README.md` — правила заполнения и обновления документации
- `docs/business/` — видение, границы, глоссарий
- `docs/requirements/` — US, FR, бизнес-правила, use cases, качество, данные, трассировка
- `docs/architecture/` — обзор, модель данных, ADR (`adr/README.md`)
- `docs/ux/` — потоки, дизайн-система, wireframes
- `docs/diagrams/` — контекст, ER, сценарии, карта экранов
- `memory-bank/` — операционная память и статус этапов
- `openspec/` — спецификации поведения и запланированные изменения

## Команды

- Сборка: `./gradlew build`
- Debug-сборка: `./gradlew assembleDebug`
- Установка на эмулятор/устройство: `./gradlew installDebug`
- Юнит-тесты: `./gradlew test`
- Инструментальные тесты: `./gradlew connectedAndroidTest`
- Линт: `./gradlew lint`

## Правила

- Артефакты OpenSpec и тексты интерфейса — на русском.
- Изменения планировать через OpenSpec: `openspec propose`, затем `openspec apply`.
- Не коммитить `local.properties`, `.gradle/` и `build/`.

## Memory Bank

Память проекта — `memory-bank/`; требования и архитектура — в `docs/`; поведение системы —
в `openspec/specs/` (не дублировать). Источник истины по требованиям — `docs/`, по поведению —
`openspec/specs/`; `memory-bank/` хранит только статус, контекст и краткие решения. Правила
заполнения `docs/` — в `docs/README.md`.

1. В начале каждой сессии читай по порядку: `memory-bank/activeContext.md` → `progress.md`
   → `projectbrief.md` → `roadmap.md`; остальные файлы — по необходимости задачи.
   Работай строго в рамках текущего этапа и его Exit-критерия; статусы обновляй только
   в таблице `roadmap.md` и в `activeContext.md`.
2. Перед созданием proposal/design/tasks сверяйся с `memory-bank/systemPatterns.md` и
   `memory-bank/techContext.md`.
3. После завершения change (перед `openspec archive`) обнови `activeContext.md` и `progress.md`.
4. По команде «update memory bank» просмотри ВСЕ файлы `memory-bank/` и актуализируй их.
5. При архитектурном решении добавь запись в `systemPatterns.md` (что решили, почему, дата).
6. Не храни в memory-bank секреты, токены и персональные данные.
