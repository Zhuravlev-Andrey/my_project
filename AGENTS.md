# my_project

Android-приложение «Треня» на Kotlin и Jetpack Compose; MVP реализован, сейчас этап 8
«Подготовка к релизу» (документы, подпись, материалы магазина — `docs/release/`).

## Стек

- Kotlin 2.2.10, Jetpack Compose (BOM 2026.02.01), Material 3
- AGP 9.5.1, Gradle 9.6.0
- minSdk 24, targetSdk 37

## Структура

- `app/src/main/java/com/example/myapplication/` — код приложения (`MainActivity.kt`, `ui/theme/`)
- `app/src/main/res/` — ресурсы: строки, темы, иконки
- `docs/README.md` — правила заполнения и обновления документации
- `docs/product/` — видение, US, глоссарий, решения владельца
- `docs/architecture/` — обзор, модель данных, ADR (`docs/architecture/adr/README.md`)
- `docs/ux/` — потоки, дизайн-система, экраны, карта use cases
- `docs/state/` — текущий этап, статусы, roadmap, вопросы
- `docs/release/` — чек-лист релиза, юридические документы, FAQ, листинг, бета-отчёт
- `openspec/changes/` — запланированные изменения (`<NN>-add-<area>`)
- `openspec/specs/` — поведение реализованных функций

## Команды

- Сборка: `./gradlew build`
- Debug-сборка: `./gradlew assembleDebug`
- Установка на эмулятор/устройство: `./gradlew installDebug`
- Юнит-тесты: `./gradlew test`
- Инструментальные тесты: `./gradlew connectedAndroidTest`
- Линт: `./gradlew lint`
- Release с R8: `./gradlew assembleRelease`; AAB для Google Play: `./gradlew bundleRelease`
- Проверка change: `openspec validate <change> --strict --no-interactive`

## Правила

- Артефакты OpenSpec и тексты интерфейса — на русском.
- Источник истины по требованиям — `docs/`, по поведению — `openspec/`, по статусам —
  `docs/state/`.
- Изменения планировать через OpenSpec: `openspec propose`, затем `openspec apply`; после
  реализации — `openspec archive`.
- Не коммитить `local.properties`, `.gradle/` и `build/`.

## Источники истины и порядок чтения

1. В начале каждой сессии читай по порядку: `docs/state/current.md` → `docs/state/roadmap.md` →
   `docs/product/vision.md` → `docs/product/decisions.md`; остальные файлы — по необходимости.
2. Работай строго в рамках текущего этапа в `docs/state/` и его Exit-критерия; статусы обновляй
   только в таблице `docs/state/roadmap.md` и в `docs/state/current.md`.
3. Перед созданием proposal/design/tasks сверяйся с `docs/architecture/overview.md`,
   `docs/architecture/tech-context.md` и `docs/architecture/data-model.md`.
4. Поведение реализованной системы — в `openspec/specs/`; запланированное — в
   `openspec/changes/`. Не дублируй поведение в `docs/`.
5. После завершения change (перед `openspec archive`) обнови `docs/state/current.md`.
6. При архитектурном решении добавь ADR в `docs/architecture/adr/` и запись в
   `docs/product/decisions.md`.
7. По команде «update memory bank» обнови `docs/state/current.md` и `docs/state/roadmap.md`.
8. Не храни секреты, токены и персональные данные в `docs/` и OpenSpec.
