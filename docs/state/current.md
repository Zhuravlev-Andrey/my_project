# Текущее состояние

Обновлено: 2026-12-20.

> Срез текущего этапа, фокуса, известных проблем и мониторинга. Карта методологии —
> `docs/methodology.md`; реестр расхождений — `docs/state/conflicts.md`; история этапов и
> change-ов — `openspec/changes/archive/` и `docs/product/decisions.md`; поведение — `openspec/specs/`.

## Этап

Этап 9 «Запуск» — `in progress` с 2026-12-18 (статус и Exit-критерий — `docs/state/roadmap.md`).
MVP-релиз 1.0 выпущен: подписанный `app/build/outputs/apk/release/app-release.apk` (SHA-256
`3879f87631f86ee92d5d61b5b175fd0d9ccedc60f4dd399eaa509732ec3e2008`) проверен владельцем на
M2007J3SG (Android 12). Ответственный за мониторинг и обработку замечаний — владелец приложения.
Идёт окно наблюдения 24–72 часа; замечания, инциденты и hotfix-change-и фиксируются в разделе
«Запуск и мониторинг» ниже. Критерий этапа адаптирован R-90: подписанный APK используется
стабильно, замечания собраны, критичные дефекты закрыты hotfix-ами; Google Play, Play-бета и
Q-37…Q-41 — после MVP.

## Активные changes

Завершены и архивированы changes `21-refine-session-and-forms`
(`openspec/changes/archive/2026-12-19-21-refine-session-and-forms/`),
`22-progress-body-weight-tab` (`openspec/changes/archive/2026-12-20-22-progress-body-weight-tab/`)
и `23-delete-history-and-reset-progress`
(`openspec/changes/archive/2026-12-20-23-delete-history-and-reset-progress/`). Архивирован change
`24-json-export-import` (`openspec/changes/archive/2026-12-20-24-json-export-import/`).
Архивированы changes `25-ui-strings-and-quality`
(`openspec/changes/archive/2026-12-20-25-ui-strings-and-quality/`) и `26-hig-guidance-pass`
(`openspec/changes/archive/2026-12-20-26-hig-guidance-pass/`). Change `27-update-app-icon`
архивирован в `openspec/changes/archive/2026-12-20-27-update-app-icon/`; завершённые
change-и — в `openspec/changes/archive/`; решения — в `docs/product/decisions.md`.
Hotfix change `28-fix-session-lifecycle-and-ruleless-sets` (R-103) архивирован в
`openspec/changes/archive/2026-12-20-28-fix-session-lifecycle-and-ruleless-sets/`: исправлены
пустая тренировка, продолжение/переключение/удаление незавершённых сессий, ручное завершение и
сохранение подхода без правила; спеки `workout` и `program` синхронизированы; `versionCode 2`,
`versionName "1.0.1"`.

## Фокус

- Архивирован change `21-refine-session-and-forms` (R-95): правки формы правила, поля максимального
  веса, карточки упражнения, сетки весов, модальных окон и вибрация окончания отдыха; спеки
  синхронизированы, проверки пройдены.
- Архивирован change `22-progress-body-weight-tab` (R-96): чипы-вкладки «Максимумы»/«Вес тела»,
  общий переключатель периода (30 дней, месяц с записями, весь период), график веса тела; спеки
  синхронизированы, проверки и инструментальные тесты на эмуляторе API 37 пройдены.
- Архивирован change `23-delete-history-and-reset-progress` (R-97, R-98): удаление завершённой
  тренировки через меню действий, очистка завершённых тренировок и веса тела, сброс прогресса с
  очисткой отметок отклонений; статистика и фильтры истории не добавляются; спеки
  синхронизированы, проверки и целевые инструментальные тесты на API 37 пройдены.
- Архивирован change `24-json-export-import` (R-99): экспорт и импорт JSON всех 13 таблиц через SAF
  (`CreateDocument`/`OpenDocument`), без сети и разрешений; импорт с проверкой `formatVersion`
  (новее — отказ), таблиц, FK и `app_state`, предпросмотром и подтверждением, полной заменой в
  одной транзакции с откатом при ошибке; после импорта отметки отклонений рекомендаций
  очищаются (ADR-033); на экране «Данные» — ручные кнопки, индикатор и snackbar; юнит-,
  instrumented- и E2E-тесты проходят; спеки синхронизированы, проверки пройдены.
- Архивирован change `25-ui-strings-and-quality` (R-100): строки Compose перенесены в
  `strings.xml`, добавлены `plurals` для подходов/повторов/упражнений/дней; расширены
  `FontScale200Test`, `AccessibilityAuditTest`, `ThemeContrastTest`; добавлены Compose previews и
  `scripts/check_ui_strings.py` (хук и CI); ручной TalkBack и API 24 отложены владельцу (R-100);
  JVM- и instrumented-тесты, lint и проверки документации пройдены.
- Архивирован change `26-hig-guidance-pass` (R-101, R-102): аудит HIGAgentSkills, чек-лист и
  отклонения в `docs/ux/design-system.md`; точечные исправления доступности, контраста, семантики,
  графиков, загрузки, валидации веса и пустых состояний; `DropdownMenu` у «⋯», видимое меню
  подхода и accessibility-перестановка упражнений, «Позже» в напоминании о сессии, переходы из
  пустых списков формы упражнения; JVM-, instrumented- и E2E-тесты, lint и проверки документации
  пройдены.
- Архивирован change `27-update-app-icon` (R-93): adaptive-фон и legacy-иконки переведены на
  `#0061A4`, store-ассеты перекрашены с сохранением композиции, добавлены `AppIconAssetsTest` и
  правило иконки в `docs/ux/design-system.md`; иконка проверена на эмуляторе API 37, JVM-,
  instrumented-тесты, lint и проверки документации пройдены.
- Наблюдение за MVP-релизом 1.0 (`versionCode 1`, `versionName 1.0`, 2026-12-18…2026-12-21):
  фиксировать замечания и инциденты в разделе мониторинга; блокирующие дефекты закрывать
  hotfix-change-ом с повышенным `versionCode`.
- По необходимости выполнить оставшиеся ручные проверки из известных проблем (API 24, живой
  TalkBack, замер прокрутки на реальном устройстве); при подтверждённой проблеме
  производительности — отдельный change по baseline profile.
- Публикация в Google Play, Play-бета и Q-37…Q-41 — после MVP (R-90).

## Что есть в проекте

- MVP реализован; этапы 0–8 закрыты (статусы — `docs/state/roadmap.md`). Релиз 1.0 выпущен
  2026-12-18; этап 9 «Запуск» в работе.
- Решения владельца R-01…R-102 — в `docs/product/decisions.md`; открытых вопросов уровня MVP нет,
  Q-37…Q-41 перенесены после MVP (`docs/state/open-questions.md`). Открытых расхождений,
  блокирующих этап, нет; реестр — `docs/state/conflicts.md`.
- 23 user stories (`docs/product/user-stories.md`), 7 областей спек OpenSpec (`catalog`,
  `program`, `workout`, `history`, `progression`, `app-quality`, `navigation`),
  ADR-001…ADR-039 (`docs/architecture/adr/`).
- Архитектура: одномодульная MVVM + UDF, ручной DI (`AppContainer`); Room-схема v6 (13 таблиц),
  схемы 1–6 в `app/schemas/`, миграции v1→v6 (`DatabaseMigrations.kt`); снимки истории,
  `session.workout_id` и `session_exercise.exercise_id` nullable (`SET NULL`),
  `app_state.current_workout_id`, `session.local_date`.
- Навигация: `MainActivity` → `AppNavHost` (без библиотеки навигации); нижняя панель из пяти
  вкладок — «Тренировки», «Упражнения», «Тренажёры», «Правила», «Ещё» (R-81) с иконками
  Material Symbols и подписями (R-92); дизайн-система — сине-стальная палитра, компоненты
  `ui/components/`.
- Модель (синхронизирована с R-65…R-97): правило прогрессии владеет строками подходов, роли
  `REQUIRED`/`CALCULATED` (ADR-029); `machine` без типа (ADR-032); программы удалены, тренировка —
  верхний уровень (ADR-034); вес тела в таблице `body_weight` (ADR-030); в подходе одно целевое
  число повторов (ADR-035); явный максимальный вес append-only (ADR-036); удаление упражнения и
  тренировки сохраняет историю (ADR-037); замена упражнения удалена (ADR-038); расчёт веса —
  процент от максимума по сетке без базового веса (ADR-039, R-91).
- Приложение полностью офлайн: нет `INTERNET`, аккаунтов, аналитики и телеметрии; системный
  backup отключён (ADR-004, ADR-012). Экспорт/импорт JSON через SAF реализован (R-44, R-99,
  ADR-010): `data/backup/`, `BackupDao`, `BackupFileStore`, экран «Данные».
- Релиз: `docs/release/` — чек-лист, политика, условия, FAQ, листинг Google Play с Data Safety,
  план коммуникации, план/отчёт закрытой беты, иконка 512×512 и feature graphic в палитре
  `#0061A4` (R-93); release-подпись
  из внешних `RELEASE_*`, `./gradlew assembleRelease` и `bundleRelease`; процесс релиза, откат и
  мониторинг — в `docs/architecture/tech-context.md`.
- Тесты и качество: отчёт, матрица ручной проверки и известные ограничения —
  `docs/state/testing-report.md`; JVM- и instrumented-тесты, E2E, a11y, безопасность и
  performance smoke в `app/src/test/` и `app/src/androidTest/`.

## Блокеры и известные проблемы

- Внешняя валидация недоступна — принятый риск; прототип проверен владельцем на реальной
  тренировке (2026-12-09).
- `app/src/main/start.kts` не компилируется и не подключён к сборке; схема v1 перенесена в
  `data/local/entity`, файл оставлен как исторический черновик.
- В `gradle.properties` включено `android.disallowKotlinSourceSets=false` (совместимость AGP 9 с
  KSP); при обновлении AGP/KSP перепроверить.
- Правила прогрессии создаются и редактируются на вкладке «Правила» (`05-add-progression`); в форме
  упражнения доступен выбор существующего правила.
- `05-add-progression`: отметка отклонения рекомендации хранится в `SharedPreferences`, а не в Room
  (ADR-033, R-82); при экспорте не переносится, после импорта очищается, рекомендации пересчитываются.
- `03-add-workout`: удаление упражнения во время сессии — вне MVP (R-54); замена упражнения
  удалена (R-89, ADR-038).
- Строки Compose перенесены в `strings.xml`/`plurals` в change `25-ui-strings-and-quality`
  (R-100); контроль новых литералов — `scripts/check_ui_strings.py`. Иконки вкладок и действий —
  Material Symbols (`19-design-system-refresh`, R-92).
- Room+KSP, release-R8 и миграции v1→v6 проверены (`MigrationTest`, `./gradlew assembleRelease` на
  этапе 7); R8-правила для будущих зависимостей перепроверять при их добавлении.
- Локальный URL прототипа не открывался на телефоне; причина не подтверждена (VPN/сеть/изоляция
  клиентов). На проверку владельца не повлияло.
- `17-testing-and-quality`: ручная проверка на API 24 не выполнялась — в окружении нет
  устройства/образа API 24; отложенная ручная проверка владельца (R-100, `testing-report.md`).
- `17-testing-and-quality`: живой аудит TalkBack не запускался; автоматические проверки семантики,
  `contentDescription`, целей касания 48 dp и контраста пройдены; обход TalkBack отложен
  владельцу (R-100, `testing-report.md`).
- `17-testing-and-quality`: на эмуляторе API 37 прокрутка списка из 100 тренажёров в release-
  сборке показала janky frames 39,67 % (первый проход) / 35,64 % (после прогрева), 50-й
  перцентиль 36/31 мс, 90-й 61/44 мс; причина не отделена от окружения эмулятора. Нужна проверка
  на реальном устройстве; baseline profile отложен (требует отдельного benchmark-модуля и
  пересмотра ADR-007, подтверждённой проблемы холодного старта нет).
- Известные проблемы и матрица ручной проверки подробно — `docs/state/testing-report.md`.
- Этап 8: MVP-релиз — подписанный release APK, проверенный владельцем на
  M2007J3SG (Android 12), расчёт веса исправлен (`18-fix-weight-calculation`). Публикация в
  Google Play и закрытая бета вынесены после MVP (R-90); вопросы Q-37…Q-41 (applicationId,
  контакты/оператор, URL политики, Play Console, бета) не блокируют MVP-релиз;
  `docs/release/beta-report.md` не заполнен. Ручные проверки API 24, живого TalkBack и замера
  прокрутки на реальном устройстве остаются в известных проблемах этапа 7.

## Запуск и мониторинг (этап 9)

- 2026-12-18 — MVP-релиз 1.0 выпущен: `app/build/outputs/apk/release/app-release.apk`
  (`versionCode 1`, `versionName 1.0`), SHA-256
  `3879f87631f86ee92d5d61b5b175fd0d9ccedc60f4dd399eaa509732ec3e2008`; проверен владельцем на
  M2007J3SG (Android 12). Ответственный — владелец приложения.
- 2026-12-18…2026-12-21 — окно наблюдения 24–72 часа. Замечания, инциденты и hotfix-change-и
  записываются в этот раздел. На 2026-12-18 владелец подтвердил: замечаний нет.
- 2026-12-20 — владелец сообщил о дефектах: пустая тренировка создаёт тупиковую сессию, её нельзя
  завершить вручную, переключение на другую тренировку показывает «Продолжить» предыдущую,
  удаление тренировки оставляет «Продолжить», подход без правила не сохраняется. Hotfix change
  `28-fix-session-lifecycle-and-ruleless-sets` выполнен и архивирован (R-103, C-22, `versionCode 2`,
  `versionName "1.0.1"`); JVM-, lint-, документационные проверки и 183 instrumented-теста на
  эмуляторе API 37 — без падений, детали в `docs/state/testing-report.md`.

## Следующие шаги

1. Этап 9 «Запуск»: MVP-релиз 1.0 (подписанный
   `app/build/outputs/apk/release/app-release.apk`) используется владельцем; 24–72 часа
   наблюдения — фиксировать замечания и инциденты в `docs/state/current.md`, критичные дефекты
   закрывать hotfix-change-ами с повышенным `versionCode`; после стабилизации закрыть этап.
   Публикация в Google Play, бета и Q-37…Q-41 — после MVP (R-90).
2. При необходимости выполнить оставшиеся ручные проверки из известных проблем: API 24, живой
   TalkBack, замер прокрутки на реальном устройстве; при подтверждённой проблеме
   производительности — отдельный change по baseline profile.
3. По отдельной команде — commit изменений.
