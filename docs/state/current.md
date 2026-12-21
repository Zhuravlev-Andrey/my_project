# Текущее состояние

Обновлено: 2026-12-21.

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
`34-fix-series-after-recommendation` (R-109) и `35-fix-machine-keyboard-and-save-navigation`
(R-110). Детали, проверки и решения — в архиве и `docs/product/decisions.md`.

## Фокус

- Архивированы changes `21-refine-session-and-forms` … `35-fix-machine-keyboard-and-save-navigation`
  (R-95…R-110); детали, проверки и решения — в `openspec/changes/archive/` и
  `docs/product/decisions.md`.
- Наблюдение за MVP-релизом 1.0/1.1.0 (`versionCode 1…4`, окно 2026-12-18…2026-12-21):
  фиксировать замечания и инциденты в разделе мониторинга; блокирующие дефекты закрывать
  hotfix-change-ом с повышенным `versionCode`; текущая сборка — `versionCode 7`, `versionName
  "1.1.3"` (hotfix `34`).
- По необходимости выполнить оставшиеся ручные проверки из известных проблем (API 24, живой
  TalkBack, замер прокрутки на реальном устройстве, ввод ступеней при открытой клавиатуре); при
  подтверждённой проблеме производительности — отдельный change по baseline profile.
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
- Этап 8: MVP-релиз проверен владельцем на M2007J3SG (Android 12), расчёт веса исправлен
  (`18-fix-weight-calculation`); публикация в Google Play и Q-37…Q-41 — после MVP (R-90).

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
- 2026-12-20 — `./gradlew assembleRelease` выполнен: подписанный
  `app/build/outputs/apk/release/app-release.apk` (`versionCode 2`, `versionName "1.0.1"`),
  SHA-256 `5c12a175ea95a851ab44fc0716b0e5117a973ede61d546edc76b8aabfb76d745`; передан владельцу,
  ожидается проверка на реальном устройстве.
- 2026-12-20 — владелец сообщил о дефектах формы тренажёра: клавиатура перекрывает ввод ступеней,
  а «Создать тренажёр» после создания открывает редактирование ранее созданного. Hotfix change
  `30-fix-machine-form-creation-and-keyboard` (R-105) выполнен и архивирован: IME-insets и
  прокрутка активного поля, свежий ViewModel формы на каждое открытие (`machineFormToken`),
  регрессионный тест; JVM-, lint-, документационные проверки и 184 instrumented-теста на
  эмуляторе API 37 — без падений; `versionCode 3`, `versionName "1.0.2"`.
- 2026-12-20 — change `29-machine-photo` (R-104) реализован, проверен и архивирован: JVM 191,
  instrumented 203 на API 37 — 0 падений; ручная проверка камеры/галереи на реальном устройстве —
  за владельцем.
- 2026-12-20 — change `31-finish-workout-confirmation` (R-106) выполнен и архивирован: верхняя
  кнопка «Завершить тренировку» без дублирования нижней, диалог подтверждения для всех кнопок
  завершения сессии; JVM 191, instrumented 204 на API 37 — 0 падений.
- 2026-12-20 — `./gradlew assembleRelease` выполнен: обновлённый подписанный
  `app/build/outputs/apk/release/app-release.apk` (`versionCode 4`, `versionName "1.1.0"`),
  SHA-256 `5ab8ad4643aaef276ae1d0168ef4301954ff5c4aa7a20e14e479796ed0dcb1a7`, включает changes
  `29-machine-photo` и `31-finish-workout-confirmation`; готов для установки владельцем.
- 2026-12-20 — владелец сообщил о 8 замечаниях после 1.1.0: автозаглавные буквы в полях ввода,
  белые полосы над клавиатурой и нижним меню, кнопки создания и «Добавить упражнение» поверх
  списков, выбор предыдущей тренировки после завершения сессии, лишние «Прошлые веса» в сессии,
  отсутствие фото в списке тренажёров, плашка рекомендации вместо модального окна, обратный
  порядок графика веса тела. Change `32-post-release-fixes` (R-107, ADR-041) выполнен и
  архивирован: JVM 196, lint, документационные проверки и 208 instrumented-тестов на эмуляторе
  API 37 — без падений; `versionCode 5`, `versionName "1.1.1"`, детали — в
  `docs/state/testing-report.md` и `openspec/changes/archive/2026-12-20-32-post-release-fixes/`.
- 2026-12-20 — `./gradlew assembleRelease` выполнен: обновлённый подписанный
  `app/build/outputs/apk/release/app-release.apk` (`versionCode 5`, `versionName "1.1.1"`),
  SHA-256 `14d1782b5eb0904587264d03e680a6fc62e2dd8b22d10022e003037473054f4e`; при проверке
  владельцем не запустился (дефект ниже).
- 2026-12-20 — release APK 1.1.1 не открывался на телефоне: на эмуляторе API 37 воспроизведено
  падение `InitializationProvider` с `IllegalAccessError` из-за частичной R8
  `packageScope`-оптимизации Kotlin collections. Hotfix change `33-fix-release-r8-startup` (R-108,
  C-26) выполнен и архивирован: `packageScope` убран, release использует полную оптимизацию R8;
  `versionCode 6`, `versionName "1.1.2"`; холодный запуск на эмуляторе API 37 — стартовый экран
  открывается, `FATAL EXCEPTION` нет; JVM 196, 0 падений, документационные проверки — успех.
- 2026-12-20 — `./gradlew assembleRelease` выполнен: подписанный
  `app/build/outputs/apk/release/app-release.apk` (`versionCode 6`, `versionName "1.1.2"`),
  SHA-256 `58603e6f427e24de83bfeeacf3a60f20c5433c6e90ec8bea29582ae323a7f941`; проверен холодным
  запуском на эмуляторе API 37, готов для установки владельцем.

- 2026-12-21 — владелец обнаружил, что тренировка применения рекомендации не входит в новую серию
  успехов (№15 → №16 → №17). Hotfix change `34-fix-series-after-recommendation` (R-109, C-27) выполнен и архивирован:
  граница серии — `session.startedAt` включительно; JVM 203, 0 падений, lint и документационные
  проверки — успех.
- 2026-12-21 — `./gradlew assembleRelease` выполнен: подписанный
  `app/build/outputs/apk/release/app-release.apk` (`versionCode 7`, `versionName "1.1.3"`),
  SHA-256 `f5a61fdf4c6fdecacbc15df837398ce0df66c80eb2dabbc5a5f23de2fcbb665c`; готов для установки
  владельцем.
- 2026-12-21 — владелец сообщил о дефектах после 1.1.3 (клавиатура перекрывает поле ступени,
  формы по-разному ведут себя после «Сохранить»). Change `35-fix-machine-keyboard-and-save-navigation`
  (R-110, C-28) выполнен: `imePadding` + `imeNestedScroll` без ручного requester, сохранение
  возвращает на экран открытия (кроме первого сохранения тренажёра); JVM 205, instrumented 213
  (API 37) — 0 падений; ручная проверка клавиатуры на устройстве — за владельцем.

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
