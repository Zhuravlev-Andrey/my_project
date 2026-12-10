# Текущее состояние

Обновлено: 2026-12-10.

## Этап

Этап 5 «Walking skeleton» — `done` 2026-12-10: скелет работает на эмуляторе, сборка воспроизводима,
новые экраны добавляются по шаблону. Этап 4 «Настройка проекта и инфраструктуры» закрыт
2026-12-10. Следующий — этап 6 «Разработка MVP по change-ам». Этап 3 «UX и дизайн» закрыт
2026-12-09, этап 2 — 2026-12-03. Документационная миграция завершена 2026-12-07. Продуктовые
этапы — в `docs/state/roadmap.md`.

## Активные changes

`00-add-walking-skeleton` заархивирован 2026-12-10. Активны `01-add-catalog`, `02-add-program`,
`03-add-workout`, `04-add-history`, `05-add-progression`, `06-add-app-quality`; все валидны.
`add-backup` вынесен за MVP.

## Фокус

Этап 5 закрыт, скелет заархивирован. Этап 6 начинается с `01-add-catalog` — сетки весов,
упражнения, редактирование и удаление.

## Что есть в проекте

- Этапы 0–1 закрыты 2026-11-25; этап 2 закрыт 2026-12-03; этап 3 закрыт 2026-12-09; этап 4 закрыт
  2026-12-10; этап 5 закрыт 2026-12-10.
- Решения владельца R-01…R-81 зафиксированы в `docs/product/decisions.md`; открытых вопросов
  уровня MVP нет (`docs/state/open-questions.md`).
- 23 user stories (`docs/product/user-stories.md`), FR-01…FR-33, 7 use cases, ADR-001…ADR-032
  и диаграммы.
- Архитектура: одномодульная MVVM + UDF, ручной DI; Room-схема v1 (13 таблиц), снимки истории,
  `plan.current_workout_id`, `session.local_date`.
- Модель (синхронизирована с R-65…R-81): правило прогрессии владеет строками подходов,
  роли `REQUIRED`/`CALCULATED` (ADR-029); `machine` без типа (ADR-032); несколько программ (ADR-031);
  вес тела в отдельной таблице `body_weight` (ADR-030). `session_set.rir` убран из MVP.
- Этап 5 (2026-12-10): подключены Room 2.8.5 + KSP, схема v1 из 13 таблиц экспортируется в
  `app/schemas/…/1.json`; `AppContainer` (ручной DI) в `MyApplication`; сквозной срез
  `MainActivity → AppNavHost → MachineListScreen` → `MachineListViewModel` → `MachineRepository` →
  `MachineRepositoryImpl` → `MachineDao` → Room; добавление тренажёра сохраняется и переживает
  перезапуск. `Greeting` удалён, навигация — заглушка `AppNavHost`.
- Тесты этапа 5: JVM (конвертеры, валидация веса, репозиторий, ViewModel) и instrumented (DAO,
  схема/FK и каскады, Compose-экран); `./gradlew build lintDebug` и `connectedDebugAndroidTest`
  зелёные на эмуляторе API 37.
- Этап 4: `.github/workflows/ci.yml` (build + lintDebug), Android Lint с `abortOnError`,
  `.githooks/pre-commit`, `MyApplication` с обработчиком необработанных исключений,
  `ArchitectureBoundaryTest`, backup отключён (ADR-012), `README.md` заполнен.
- OpenSpec: схема `spec-driven`, 6 активных change-областей; `00-add-walking-skeleton`
  заархивирован в `openspec/changes/archive/2026-12-10-00-add-walking-skeleton/`.

## Блокеры и известные проблемы

- Внешняя валидация недоступна — принятый риск; прототип проверен владельцем на реальной
  тренировке (2026-12-09).
- `app/src/main/start.kts` не компилируется и не подключён к сборке; схема v1 перенесена в
  `data/local/entity`, файл оставлен как исторический черновик.
- В `gradle.properties` включено `android.disallowKotlinSourceSets=false` (совместимость AGP 9 с
  KSP); при обновлении AGP/KSP перепроверить.
- Сквозной срез включает только список и добавление тренажёров; сетки весов, упражнения,
  редактирование/удаление и остальные экраны — этап 6.
- Room+KSP, R8/сериализация и миграции: Room+KSP и release-R8 проверены на этапе 5; миграции — при
  первой смене схемы на этапе 6/7.
- Локальный URL прототипа не открывался на телефоне; причина не подтверждена (VPN/сеть/изоляция
  клиентов). На проверку владельца не повлияло.

## Следующие шаги

1. Этап 6: начать с `01-add-catalog` — сетки весов, упражнения, редактирование и удаление.
2. Подключать `navigation-compose` при переходе к нижней навигации (R-81).
3. По отдельной команде — commit изменений.
