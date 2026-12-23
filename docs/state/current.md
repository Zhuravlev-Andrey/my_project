# Текущее состояние

Обновлено: 2026-12-22.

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

Активных changes нет.

Завершённые changes архивированы в `openspec/changes/archive/`; последние —
`28-fix-session-lifecycle-and-ruleless-sets` (R-103), `29-machine-photo` (R-104),
`30-fix-machine-form-creation-and-keyboard` (R-105), `31-finish-workout-confirmation` (R-106),
`32-post-release-fixes` (R-107), `33-fix-release-r8-startup` (R-108),
`34-fix-series-after-recommendation` (R-109), `35-fix-machine-keyboard-and-save-navigation` (R-110), `36-workout-screen-polish` (R-111…R-113),
`37-rounded-text-fields` (R-114), `38-unified-keyboard-visibility` (R-115),
`39-fix-ime-padding-consumption` (R-116), `40-ime-clearance-and-release` (R-117) и
`41-ime-compact-clearance` (R-118).
Детали, проверки и решения — в архиве и `docs/product/decisions.md`.

## Фокус

- Changes `21-refine-session-and-forms` … `36-workout-screen-polish` (R-95…R-113)
  архивированы; детали — в `openspec/changes/archive/` и `docs/product/decisions.md`.
- Наблюдение за MVP-релизом 1.0/1.1.0 (`versionCode 1…4`, окно 2026-12-18…2026-12-21):
  фиксировать замечания и инциденты в разделе мониторинга; блокирующие дефекты закрывать
  hotfix-change-ом с повышенным `versionCode`; текущая сборка — `versionCode 9`, `versionName
  "1.1.5"` (hotfix `41`).
- По необходимости выполнить оставшиеся ручные проверки из известных проблем (API 24, живой
  TalkBack, замер прокрутки на реальном устройстве, ввод в формах при открытой клавиатуре);
  при подтверждённой проблеме производительности — отдельный change по baseline profile.
- Публикация в Google Play, Play-бета и Q-37…Q-41 — после MVP (R-90).

## Что есть в проекте

- MVP реализован; этапы 0–8 закрыты (статусы — `docs/state/roadmap.md`). Релиз 1.0 выпущен
  2026-12-18; этап 9 «Запуск» в работе.
- Решения владельца R-01…R-109 — в `docs/product/decisions.md`; открытых вопросов уровня MVP нет,
  Q-37…Q-41 перенесены после MVP (`docs/state/open-questions.md`). Открытых расхождений,
  блокирующих этап, нет; реестр — `docs/state/conflicts.md`.
- 23 user stories (`docs/product/user-stories.md`), 7 областей спек OpenSpec (`catalog`,
  `program`, `workout`, `history`, `progression`, `app-quality`, `navigation`),
  ADR-001…ADR-041 (`docs/architecture/adr/`).
- Архитектура: одномодульная MVVM + UDF, ручной DI (`AppContainer`); Room-схема v7 (14 таблиц,
  включая `machine_photo`), схемы 1–7 в `app/schemas/`, миграции v1→v7 (`DatabaseMigrations.kt`);
  снимки истории,
  `session.workout_id` и `session_exercise.exercise_id` nullable (`SET NULL`),
  `app_state.current_workout_id`, `session.local_date`; JSON-экспорт/импорт — `formatVersion` 2
  с фото (`machine_photo`, импорт v1 без фото).
- Навигация: `MainActivity` → `AppNavHost` (без библиотеки навигации); нижняя панель из пяти
  вкладок — «Тренировки», «Упражнения», «Тренажёры», «Правила», «Ещё» (R-81) с иконками
  Material Symbols и подписями (R-92); дизайн-система — сине-стальная палитра, компоненты
  `ui/components/`.
- Модель (синхронизирована с R-65…R-97): правило прогрессии владеет строками подходов, роли
  `REQUIRED`/`CALCULATED` (ADR-029); `machine` без типа (ADR-032); программы удалены, тренировка —
  верхний уровень (ADR-034); вес тела в таблице `body_weight` (ADR-030); в подходе одно целевое
  число повторов (ADR-035); явный максимальный вес append-only (ADR-036); удаление упражнения и
  тренировки сохраняет историю (ADR-037); замена упражнения удалена (ADR-038); расчёт веса —
  процент от максимума по сетке без базового веса (ADR-039, R-91); одно необязательное фото
  тренажёра в `machine_photo` (ADR-040, R-104) и миниатюрой в списке тренажёров (ADR-041,
  R-107).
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
- В `gradle.properties` включено `android.disallowKotlinSourceSets=false` (AGP 9 + KSP); перепроверить при обновлении.
- Правила прогрессии создаются и редактируются на вкладке «Правила» (`05-add-progression`); в форме
  упражнения доступен выбор существующего правила.
- `05-add-progression`: отметка отклонения рекомендации хранится в `SharedPreferences`, а не в Room
  (ADR-033, R-82); при экспорте не переносится, после импорта очищается, рекомендации пересчитываются.
- `03-add-workout`: удаление упражнения во время сессии — вне MVP (R-54); замена упражнения
  удалена (R-89, ADR-038).
- Строки Compose перенесены в `strings.xml`/`plurals` в change `25-ui-strings-and-quality`
  (R-100); контроль новых литералов — `scripts/check_ui_strings.py`. Иконки вкладок и действий —
  Material Symbols (`19-design-system-refresh`, R-92).
- Room+KSP, release-R8 и миграции v1→v7 проверены (`MigrationTest`, `./gradlew assembleRelease` на
  этапе 7 + change `29`); R8-правила для будущих зависимостей перепроверять при их добавлении.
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
- `38-unified-keyboard-visibility` … `41-ime-compact-clearance`: реальные IME-insets в
  Compose-harness не эмулируются; `ImeFieldGroupTest` проверяет прокрутку группы поля, на
  эмуляторе API 37 с Gboard поле «Новая ступень, кг» видно с зазором 42 px (~16 dp) над IME;
  ручная проверка на устройстве владельца — за владельцем (R-115…R-118, C-32…C-35).
- Этап 8: MVP-релиз проверен владельцем на M2007J3SG (Android 12), расчёт веса исправлен
  (`18-fix-weight-calculation`); публикация в Google Play и Q-37…Q-41 — после MVP (R-90).

## Запуск и мониторинг (этап 9)

- 2026-12-18…2026-12-21 — MVP-релиз 1.0 проверен владельцем на M2007J3SG (Android 12), окно
  наблюдения 24–72 часа; замечания и hotfix-change-и `28`…`35` (R-103…R-110,
  `versionCode 2…7`, `versionName 1.0.1…1.1.3`) выполнены и архивированы; SHA-256 APK,
  проверки и детали — в `openspec/changes/archive/` и `docs/product/decisions.md`.
- 2026-12-21 — release-сборка: `versionCode 7`, `versionName "1.1.3"`,
  SHA-256 `f5a61fdf4c6fdecacbc15df837398ce0df66c80eb2dabbc5a5f23de2fcbb665c`; change `35`
  (R-110) выполнен: JVM 205, instrumented 213 на API 37 — 0 падений; ручная проверка
  клавиатуры на устройстве — за владельцем.
- 2026-12-21 — change `36-workout-screen-polish` (R-111…R-113) выполнен и архивирован
  (`openspec/changes/archive/2026-12-22-36-workout-screen-polish/`): кнопка старта
  `StartButton` 56 dp внизу «Тренировок» primary-стиля и primary-кнопка «Добавить упражнение» над списком, ручки
  `drag_indicator` и перестановка карточек/чипов с TalkBack-действиями, компактный блок
  максимума, сообщение о статусе после автоперехода, `Тренажёр: <название>` в карточке
  упражнения; JVM 208, lint, документационные проверки и 224 instrumented-теста на API 37 —
  0 падений; ручная проверка перетаскивания на устройстве — за владельцем.
- 2026-12-22 — change `37-rounded-text-fields` (R-114) выполнен и архивирован
  (`openspec/changes/archive/2026-12-22-37-rounded-text-fields/`): общий компонент
  `AppOutlinedTextField` со скруглением 12 dp, все 23 использования `OutlinedTextField` в 7 экранах
  переведены на него; 7 целевых классов instrumented-тестов, lint, проверки документации и
  визуальная проверка форм/селекторов/диалога на эмуляторе API 37 (100/200 %) — без падений.

- 2026-12-22 — change `38-unified-keyboard-visibility` (R-115) выполнен и архивирован
  (`openspec/changes/archive/2026-12-22-38-unified-keyboard-visibility/`): убран неверный
  `imeNestedScroll()` в форме тренажёра, введены общий `ImeAwareFieldGroup` и единая передача
  высоты IME из `AppNavHost`; стандарт применён к формам тренажёра (включая сетку весов),
  упражнения, правила, тренировки, сессии и диалогам ввода; `ImeFieldGroupTest` (2 теста) в
  полном прогоне; JVM 208, instrumented 226 на API 37 — 0 падений; debug-сборка обновлена
  (`app/build/outputs/apk/debug/app-debug.apk`); ручная проверка клавиатуры на устройстве — за
  владельцем (R-115, C-32).
- 2026-12-22 — change `39-fix-ime-padding-consumption` (R-116) выполнен и архивирован: в
  `AppNavHost` `imePadding()` перенесён до `padding(innerPadding)` и
  `consumeWindowInsets(innerPadding/navigationBars)` — раньше Compose вычитал высоту навигационной
  панели из IME-padding, и поле «Новая ступень, кг» частично уходило под клавиатуру; добавлен
  JVM-тест `ImePaddingOrderTest`; профильные instrumented-тесты (включая `ImeFieldGroupTest`,
  `MachineDetailScreenTest`, `AppNavHostTest`) — 0 падений; debug-сборка обновлена
  (`app/build/outputs/apk/debug/app-debug.apk`); ручная проверка на устройстве — за владельцем
  (R-116, C-33).
- 2026-12-22 — change `40-ime-clearance-and-release` (R-117) выполнен и архивирован: в
  `ImeAwareFieldGroup` добавлен запас 64 dp при прокрутке к группе поля, в прокручиваемые формы —
  `ImeScrollBottomSpacer()` (80 dp при открытой клавиатуре); версия повышена до `versionCode 8` /
  `versionName "1.1.4"`; обновлены debug- и release-сборки, release APK SHA-256
  `65d1c097c1e77c9d2e9feefb3f4fecc6a19f92e6303ce386336ee57b88c8c152` установлен и запущен на
  эмуляторе API 37; на эмуляторе с реальной Gboard поле «Новая ступень, кг» видно с зазором
  273 px (~104 dp) над окном IME; JVM 209, профильные UI-тесты — успех; в объединённом прогоне
  105 тестов зафиксирован единичный таймаут `AppNavHostTest` при нагрузке хоста (повторный
  одиночный прогон — успех); ручная проверка на реальном устройстве — за владельцем (R-117,
  C-34).
- 2026-12-22 — change `41-ime-compact-clearance` (R-118) выполнен и архивирован: убраны запас
  64 dp и `ImeScrollBottomSpacer()` из change `40` (слишком большое пустое пространство над
  клавиатурой), `ImeAwareFieldGroup` использует штатный `bringIntoView()`; версия `versionCode 9`
  / `1.1.5`, release APK SHA-256
  `8dd9f7483029ad4c8a830a3a727c00634f4b8d030032ff0c7ff9b425e91e58b1`; на эмуляторе с Gboard
  поле «Новая ступень, кг» видно с зазором 42 px (~16 dp) над IME; JVM 209, профильные
  instrumented 91 — 0 падений; ручная проверка на устройстве — за владельцем (R-118, C-35).

## Следующие шаги

1. Этап 9 «Запуск»: MVP-релиз 1.0 (подписанный
   `app/build/outputs/apk/release/app-release.apk`) используется владельцем; 24–72 часа
   наблюдения — фиксировать замечания и инциденты в `docs/state/current.md`, критичные дефекты
   закрывать hotfix-change-ами с повышенным `versionCode`; после стабилизации закрыть этап.
   При необходимости проверить на устройстве перетаскивание (change `36`) и единый стандарт
   клавиатуры (changes `38`–`41`, R-115…R-118), установив
   `app/build/outputs/apk/release/app-release.apk` (`versionCode 9`, `1.1.5`).
   Публикация в Google Play, бета и Q-37…Q-41 — после MVP (R-90).
2. При необходимости выполнить оставшиеся ручные проверки из известных проблем: API 24, живой
   TalkBack, замер прокрутки на реальном устройстве; при подтверждённой проблеме
   производительности — отдельный change по baseline profile.
3. По отдельной команде — commit изменений.
