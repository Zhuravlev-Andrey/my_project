# Текущее состояние

Обновлено: 2026-12-18.

## Этап

Этап 9 «Запуск» — `in progress` с 2026-12-18. MVP-релиз 1.0 выпущен: подписанный
`app/build/outputs/apk/release/app-release.apk` (SHA-256
`3879f87631f86ee92d5d61b5b175fd0d9ccedc60f4dd399eaa509732ec3e2008`) проверен владельцем на
M2007J3SG (Android 12). Ответственный за мониторинг и обработку замечаний — владелец приложения.
Идёт окно наблюдения 24–72 часа; замечания, инциденты и hotfix-change-и фиксируются здесь.
Критерий этапа адаптирован R-90: подписанный APK используется стабильно, замечания собраны,
критичные дефекты закрыты hotfix-ами; Google Play, Play-бета и Q-37…Q-41 — после MVP.

Этап 8 «Подготовка к релизу» — `done` 2026-12-18: подготовлены артефакты релиза
(`docs/release/`), release-подпись через внешние свойства, `assembleRelease`/`bundleRelease`,
брендированные иконки и графика магазина; процесс релиза и откат описаны в
`docs/architecture/tech-context.md`. Решением R-90 MVP-релиз — подписанный release APK для
установки вручную; публикация в Google Play и Play-бета вынесены после MVP. Release-keystore
создан вне репозитория, подписанный APK собран и проверен владельцем на M2007J3SG (Android 12);
по итогам проверки выполнен change `18-fix-weight-calculation` (расчёт веса без базового веса,
R-91, ADR-039). Ручные проверки API 24, живого TalkBack и замера прокрутки остаются в
известных проблемах (см. `docs/state/testing-report.md`).

Этап 7 «Тестирование и качество» — `done` 2026-12-18; change
`17-testing-and-quality` реализован, проверен и заархивирован в
`openspec/changes/archive/2026-12-18-17-testing-and-quality/`. Этап 6 «Разработка MVP по change-ам» — `done` 2026-12-13; все change-и MVP
заархивированы, Exit-критерий выполнен. Первый change
`01-add-catalog` реализован и заархивирован (справочники тренажёров, сеток весов и упражнений),
спека `catalog` добавлена в `openspec/specs/`. Второй change `02-add-program` реализован и
заархивирован 2026-12-11 (программы, тренировки-шаблоны, состав и порядок, текущая тренировка;
спека `program`). Третий change `03-add-workout` реализован, проверен владельцем и заархивирован
2026-12-12: проведение тренировки, подходы, таймер, завершение с весом тела, пропуск и замена;
спека `workout` добавлена в `openspec/specs/`. Четвёртый change `04-add-history` реализован,
проверен и заархивирован 2026-12-12: список завершённых тренировок, детали, история подходов;
спека `history` добавлена в `openspec/specs/`. Пятый `05-add-progression` и шестой
`06-add-app-quality` заархивированы 2026-12-13 (прогрессия; навигация R-81, «Данные», качество).
Change `07-flatten-programs-to-workouts` реализован 2026-12-15: программы убраны, тренировка — верхний
уровень (R-83, ADR-034).
Этап 5 «Walking skeleton» закрыт
2026-12-10: скелет работает на эмуляторе, сборка воспроизводима, новые экраны добавляются по
шаблону. Этап 4 «Настройка проекта и инфраструктуры» закрыт 2026-12-10, этап 3 «UX и дизайн» —
2026-12-09, этап 2 — 2026-12-03. Документационная миграция завершена 2026-12-07. Продуктовые
этапы — в `docs/state/roadmap.md`.

## Активные changes

Активных changes нет. Этап 8 подготовил релизные документы, конфигурацию подписи и ассеты;
по итогам ручной проверки release APK выполнен change `18-fix-weight-calculation`
(расчёт веса без базового веса, R-91, ADR-039) и заархивирован в
`openspec/changes/archive/2026-12-18-18-fix-weight-calculation/`. Этап 7 /
`17-testing-and-quality` заархивирован 2026-12-18 в
`openspec/changes/archive/2026-12-18-17-testing-and-quality/`: E2E-сценарии
(`WorkoutCycleE2ETest`, `SessionRecoveryAndHistoryDeletionE2ETest`), a11y-аудит и контраст
WCAG AA, policy-тесты безопасности, `PerformanceSmokeTest`, отчёт
`docs/state/testing-report.md`, обновлены `docs/architecture/tech-context.md`. Итоговые
проверки: `build lintDebug test compileDebugAndroidTestKotlin` — успех, JVM 146/0 падений;
`connectedDebugAndroidTest` на API 37 — 112/0 падений; `assembleRelease` с R8 — успех.
`00-add-walking-skeleton` заархивирован 2026-12-10, `01-add-catalog` — 2026-12-11
(`openspec/changes/archive/2026-12-11-01-add-catalog/`, спека `openspec/specs/catalog/`),
`02-add-program` — 2026-12-11 (`openspec/changes/archive/2026-12-11-02-add-program/`, спека
`openspec/specs/program/`), `03-add-workout` — 2026-12-12
(`openspec/changes/archive/2026-12-12-03-add-workout/`, спека `openspec/specs/workout/`),
`04-add-history` — 2026-12-12 (`openspec/changes/archive/2026-12-12-04-add-history/`, спека
`openspec/specs/history/`), `05-add-progression` — 2026-12-13
(`openspec/changes/archive/2026-12-13-05-add-progression/`, спека `openspec/specs/progression/`),
`06-add-app-quality` — 2026-12-13
(`openspec/changes/archive/2026-12-13-06-add-app-quality/`, спеки `openspec/specs/app-quality/` и
`openspec/specs/navigation/`). `07-flatten-programs-to-workouts` реализован 2026-12-15, проверен
(`build`, `lintDebug`, `test`, `connectedDebugAndroidTest`) и заархивирован в
`openspec/changes/archive/2026-12-15-07-flatten-programs-to-workouts/`.
Change `08-single-reps-per-set` реализован 2026-12-16 (одно целевое число повторов в подходе,
статус `ABOVE` сразу по тренировке, рекомендация по числу `ABOVE`, Room v4 и `MIGRATION_3_4`),
проверен (`build`, `lintDebug`, `test`, `connectedDebugAndroidTest`), спеки `progression`,
`workout` и `history` обновлены и заархивирован в
`openspec/changes/archive/2026-12-16-08-single-reps-per-set/`. `add-backup` вынесен за MVP.
Change `09-refine-progression-rules` реализован 2026-12-16: подписи и пояснения полей формы
правила, параметры списка правил отдельными строками без расчётного подхода, подпись «Полных
тренировок для повышения», тесты на кириллицу; проверен (`build`, `lintDebug`, `test`), спека
`progression` синхронизирована и change заархивирован в
`openspec/changes/archive/2026-12-16-09-refine-progression-rules/`.
Change `10-refine-weight-grid` реализован 2026-12-16: автоматическая сортировка ступеней сетки по
весу, удаление ручной перестановки и кнопки «OK» (сохранение по потере фокуса/IME Done),
необязательный базовый вес, список тренажёров без базового веса, предупреждение при правиле без
сетки; проверен (`test`, `lintDebug`, `connectedDebugAndroidTest` — 62 теста, 0 падений), спека
`catalog` синхронизирована и change заархивирован в
`openspec/changes/archive/2026-12-16-10-refine-weight-grid/`.
Change `11-unify-entity-ux` реализован 2026-12-17: Extended FAB «Создать тренажёр»/«Создать
упражнение»/«Создать правило»; на «Тренировках» при пустом списке — Extended FAB «Создать
тренировку», при наличии тренировок — круглая FAB «+» рядом с чипами, при выбранной тренировке —
Extended FAB «Добавить упражнение» в правом нижнем углу; карточки в списках
тренажёров/упражнений/упражнений тренировки, удаление только на экране существующей сущности,
корневой список правил без «Назад», центрированные и переписанные описания пустых состояний;
проверен (`build`, `lintDebug`, `test`, `connectedDebugAndroidTest`), спеки синхронизированы и
change заархивирован в `openspec/changes/archive/2026-12-17-11-unify-entity-ux/`.
Change `12-refine-workout-session` реализован 2026-12-17: явный «Максимальный вес, кг» вместо
стартового (append-only `exercise_max`, пересчёт несохранённых подходов по «Ок», `saveSet` не
создаёт максимум), автопереход к следующему упражнению, финальные действия «Завершить
тренировку»/«Добавить упражнение», цветные статусные чипы и история подходов по тапу в списке
тренировки через общий `ExerciseHistorySection`; ADR-036 (принято), R-85 заменяет R-45 и
часть R-54; проверен (`build`, `lintDebug`, `test`, `connectedDebugAndroidTest` — 81 тест),
спеки `workout` и `history` синхронизированы и change заархивирован в
`openspec/changes/archive/2026-12-17-12-refine-workout-session/`.
Change `13-refine-workout-screen` реализован 2026-12-18: порядок карточки упражнения (подходы →
«Завершить упражнение»/«Добавить упражнение» → описание → история), запрет завершения с
несохранёнными подходами на уровнях ViewModel и репозитория (`SetCompletionPolicy`), редактируемое
описание после завершения упражнения, свайп между упражнениями через `HorizontalPager` без кнопки
перехода, модальный таймер отдыха с автоскрытием и возвратом к баннеру по касанию вне окна, карточка
упражнения в тренировке с раскрытием тренажёра и правила по тапу и редактированием в «⋯», меню по
долгому нажатию на подход с «Изменить/Обновить» и «Удалить»; R-86 добавлено в
`docs/product/decisions.md`; JVM-тесты (`WorkoutCalcTest`, `WorkoutRepositoryImplTest`,
`WorkoutSessionViewModelTest`) и Compose-тесты (`WorkoutSessionScreenTest`, `WorkoutScreenTest`)
обновлены; `build`, `lintDebug`, `test`, `compileDebugAndroidTestKotlin`,
`connectedDebugAndroidTest` (94 теста, 0 падений) и `openspec validate
13-refine-workout-screen --strict --no-interactive` зелёные; спеки `workout` и `history`
синхронизированы, change заархивирован в
`openspec/changes/archive/2026-12-18-13-refine-workout-screen/`.
Change `14-rework-entity-deletion` реализован 2026-12-18: удаление упражнения разрешено при
использовании в тренировках и завершённых сессиях (упражнение удаляется из справочника и
тренировок, история и снимки сохраняются; блокируется только использование в незавершённой
сессии), удаление тренировки с историей разрешено (шаблон и его упражнения удаляются,
завершённые сессии и снимок названия сохраняются, `current_workout_id` очищается); Room-схема
поднята до v5 (`session.workout_id` и `session_exercise.exercise_id` — nullable с `SET NULL`,
`MIGRATION_4_5`), подтверждения удаления сообщают о сохранении истории; ADR-037 (принято), R-87
заменяет R-35/R-38 в части запрета удаления с историей; `build`, `lintDebug`, `test`,
`compileDebugAndroidTestKotlin`, `connectedDebugAndroidTest` (99 тестов, 0 падений) и `openspec
validate 14-rework-entity-deletion --strict --no-interactive` зелёные; спеки `catalog`,
`program`, `history` синхронизированы, change заархивирован в
`openspec/changes/archive/2026-12-18-14-rework-entity-deletion/`.
Change `15-start-any-workout` реализован 2026-12-18: кнопка «Начать тренировку» на вкладке
«Тренировки» показывается для любой выбранной тренировки при отсутствии незавершённой сессии;
`WorkoutRepository.startWorkout(workoutId)` запускает выбранную тренировку, атомарно через
`WorkoutDao.createSession` делает её текущей и при наличии открытой сессии возвращает её без
создания второй; после завершения ротация идёт от стартовой тренировки. Правило «любая кнопка с
символом “+” — круглая FAB» зафиксировано R-88; существующая круглая FAB сохранена, текстовый «+» в
выборе упражнения кнопкой не является. `build`, `lintDebug`, `test`,
`compileDebugAndroidTestKotlin`, `connectedDebugAndroidTest` (101 тест, 0 падений) и
`openspec validate 15-start-any-workout --strict --no-interactive` зелёные; `docs/ux/screens.md`
согласован; спеки `workout` и `navigation` синхронизированы, change заархивирован в
`openspec/changes/archive/2026-12-18-15-start-any-workout/`.
Change `16-remove-replace-exercise` реализован 2026-12-18: замена упражнения удалена из UI,
ViewModel, репозитория и модели (кнопка и диалог «Заменить», `replaceExercise`,
`replacedExerciseId`); пропуск сохранён, строки правила, максимум и история всегда относятся к
самому упражнению. Room-схема поднята до v6 (`MIGRATION_5_6` пересоздаёт `session_exercise` без
`replaced_exercise_id` и индекса, сохраняя `exercise_id SET NULL`), схема экспортирована в
`6.json`; ADR-025 переведён, добавлены ADR-038 и R-89; `build`, `lintDebug`, `test` (141),
`compileDebugAndroidTestKotlin`, `connectedDebugAndroidTest` (103 теста, 0 падений) и `openspec
validate 16-remove-replace-exercise --strict --no-interactive` зелёные; спеки `workout` и
`progression` синхронизированы, change заархивирован в
`openspec/changes/archive/2026-12-18-16-remove-replace-exercise/`.

## Фокус

Change `18-fix-weight-calculation` реализован 2026-12-18 по итогам ручной проверки release APK
на телефоне: расчётный вес считается как процент от максимума, округлённый до ближайшей ступени
сетки (при равенстве — вверх), без вычитания и прибавления базового веса; пример владельца
(максимум 50, сетка 10–50, база 5, 25/50/100 %) даёт 10/30/50. Поле «Базовый вес» оставлено
справочным; R-91, ADR-039; спека `workout` синхронизирована; JVM- и Compose-тесты обновлены;
подписанный release APK пересобран.

Этап 6 завершён по объёму: все change-и MVP заархивированы. `01-add-catalog` и `02-add-program`
доведены до конца: справочники, программы, тренировки-шаблоны, состав и порядок упражнений,
текущая тренировка, удаление программы с историей; changes заархивированы. `03-add-workout`
реализован (старт сессии, подходы, таймер, завершение с весом тела, пропуск/замена), проверен и
заархивирован. `04-add-history` реализован (завершённые тренировки, детали, история подходов),
проверен и заархивирован. `05-add-progression` реализован, проверен и заархивирован 2026-12-13:
статусы/серия, рекомендации, правила прогрессии, экран прогресса и вес тела. `06-add-app-quality`
реализован и заархивирован 2026-12-13 (полная навигация R-81, экран «Данные»,
офлайн/backup/тема/доступность). `07-flatten-programs-to-workouts` реализован 2026-12-15:
плоский список тренировок, `app_state`, раздел «Завершённые тренировки». Этап 7 «Тестирование и
качество» закрыт 2026-12-18: change `17-testing-and-quality` заархивирован, отчёт —
`docs/state/testing-report.md`; Exit-критерий по автоматизированным проверкам выполнен,
ручные пункты матрицы (API 24, живой TalkBack, прокрутка на реальном устройстве) остаются в
известных проблемах. Этап 8 «Подготовка к релизу» начат 2026-12-18: артефакты
`docs/release/` (чек-лист, политика, условия, FAQ, листинг, бета-отчёт, коммуникации,
ассеты), release-подпись из внешних `RELEASE_*` и `bundleRelease`, брендированные иконки;
R-90: MVP-релиз — подписанный release APK, Google Play и Play-бета — после MVP; остались
release-keystore, проверка APK и ручные проверки этапа 7.

## Что есть в проекте

- Этапы 0–1 закрыты 2026-11-25; этап 2 закрыт 2026-12-03; этап 3 закрыт 2026-12-09; этап 4 закрыт
  2026-12-10; этап 5 закрыт 2026-12-10.
- Решения владельца R-01…R-90 зафиксированы в `docs/product/decisions.md`; открытых вопросов
  уровня MVP нет; Q-37…Q-41 перенесены после MVP (`docs/state/open-questions.md`).
- 23 user stories (`docs/product/user-stories.md`), FR-01…FR-33, 7 use cases, ADR-001…ADR-038
  и диаграммы.
- Архитектура: одномодульная MVVM + UDF, ручной DI; Room-схема v6 (13 таблиц), снимки истории,
  `session.workout_id` и `session_exercise.exercise_id` nullable (`SET NULL`) для сохранения
  истории, `app_state.current_workout_id`, `session.local_date`.
- Модель (синхронизирована с R-65…R-89): правило прогрессии владеет строками подходов,
  роли `REQUIRED`/`CALCULATED` (ADR-029); `machine` без типа (ADR-032); программы удалены,
  тренировка — верхний уровень (ADR-034); вес тела в отдельной таблице `body_weight` (ADR-030).
  `session_set.rir` убран из MVP; в подходе одно целевое число повторов (`reps`/`target_reps`, ADR-035);
  удаление упражнения и тренировки сохраняет историю (ADR-037); замена упражнения удалена
  (R-89, ADR-038).
- Этап 8 (2026-12-18, закрыт): `docs/release/` — чек-лист релиза, политика конфиденциальности,
  условия использования, справка/FAQ, листинг Google Play с Data Safety, план коммуникации,
  план/отчёт закрытой беты, иконка 512×512 и feature graphic; `app/build.gradle.kts` — release-
  подпись из внешних `RELEASE_*` без секретов в репозитории, `./gradlew assembleRelease` и
  `bundleRelease`; брендированные adaptive/legacy-иконки; `tech-context.md` — production,
  процесс релиза, откат, мониторинг и версионирование; `README.md` актуализирован. R-90:
  MVP-релиз — подписанный release APK; Google Play (аккаунт, AAB, листинг, скриншоты, ревью,
  Play-бета) и закрытая бета перенесены после MVP; материалы для них подготовлены заранее.
  Change `18-fix-weight-calculation` (2026-12-18): расчёт веса без базового веса (R-91,
  ADR-039), спека `workout` обновлена, архив —
  `openspec/changes/archive/2026-12-18-18-fix-weight-calculation/`.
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
- Этап 6 / `01-add-catalog` (2026-12-11): справочники тренажёров (форма без типа), сетка весов
  (добавление с автосортировкой, ручная перестановка, редактирование и удаление ступеней),
  упражнения (название, тренажёр, отдых, необязательное правило прогрессии со сводкой).
  Удаление тренажёра чистит сетку и блокируется при использовании упражнениями; удаление
  упражнения блокируется при использовании в шаблонах и сессиях. Слои `domain/catalog` →
  `data/catalog` → `ui/catalog`, ручной DI дополнен репозиториями упражнений и правил.
  Room-схема не менялась (v1).
- Навигация `01-add-catalog`: `AppNavHost` с двумя вкладками «Тренажёры»/«Упражнения» и
  маршрутами списков/форм без библиотеки навигации; полная нижняя навигация R-81 — отдельный
  change (`06-add-app-quality`/`02-add-program`).
- Тесты `01-add-catalog`: JVM (валидация, репозитории, ViewModel) и instrumented (сортировка и
  уникальность сетки, каскад, подсчёт использования, Compose-формы); `./gradlew test lintDebug
  build` и `connectedDebugAndroidTest` зелёные на эмуляторе API 37.
- Этап 6 / `02-add-program` (2026-12-11): несколько программ с созданием, переключением,
  переименованием и удалением (единственную удалить нельзя); тренировки-шаблоны с автонумерацией,
  перестановкой и текущей тренировкой (`plan.current_workout_id`); состав тренировки из
  справочника или с созданием на месте, перестановка и редактирование упражнения (R-68, R-74);
  строки подходов не хранятся (R-65). Удаление программы с историей — явное удаление сессий,
  упражнений сессий и подходов в одной транзакции (ADR-024); удаление тренировки с историей
  запрещено. Слои `domain/program` → `data/program` → `ui/program`, `ProgramDao` в `AppDatabase`,
  ручной DI дополнен `ProgramRepository`. Room-схема не менялась (v1).
- Навигация `02-add-program`: третья вкладка «Тренировки» (SC-01/SC-06) и маршруты
  тренировки-шаблона (SC-07) и выбора упражнения (SC-22); создание упражнения на месте
  возвращает в тренировку. Навигация по-прежнему без библиотеки.
- Тесты `02-add-program`: JVM (валидация, порядок тренировок, репозиторий на фейковом DAO) и
  instrumented (позиции, перестановка, каскад, удаление сессий программы, Compose-экраны);
  `./gradlew build lintDebug` и `compileDebugAndroidTestKotlin` зелёные; `connectedDebugAndroidTest`
  не запускался — эмулятор не подключён.
- Этап 6 / `03-add-workout` (2026-12-12): старт текущей тренировки создаёт сессию со снимком
  названия, даты и упражнений; экран сессии показывает строки правила, предвыбранный вес и
  повторы, прошлые веса, подсказку о базовом весе; сохранение подхода сохраняет фактические
  значения и создаёт первичный максимум без базового веса; таймер отдыха без фоновой службы;
  завершение упражнения с описанием; пропуск и замена с сохранением ссылки на заменённое;
  завершение сессии со сдвигом текущей тренировки и запросом веса тела; восстановление
  незавершённой сессии с напоминанием. Слои `domain/workout` → `data/workout` → `ui/workout`;
  `WorkoutDao`, `workoutRepository` в `AppContainer`. Room-схема поднята до v2 миграцией
  (`session_exercise.skipped`, `session_exercise.replaced_exercise_id`, FK `SET NULL`).
- Тесты `03-add-workout`: JVM (расчёты веса/статуса/максимума, репозиторий на фейковом DAO,
  ViewModel) и instrumented (миграция v1→v2, `WorkoutDao`, Compose-экран сессии) добавлены;
  `./gradlew test lintDebug build` и `compileDebugAndroidTestKotlin` зелёные;
  `connectedAndroidTest` прошёл на эмуляторе API 37.
- Этап 6 / `04-add-history` (2026-12-12): на экране «Тренировки» появилась секция завершённых
  тренировок выбранной программы с пустым состоянием без кнопки старта; детали завершённой
  сессии открываются только для чтения (название, упражнения, подходы, цели и факт, описания,
  статусы); в карточке упражнения под кнопками завершения показывается «История подходов» по
  датам с весом, повторами и статусом. Слои `domain/history` → `data/history` → `ui/history`;
  `HistoryDao` (только чтение), `historyRepository` в `AppContainer`. Room-схема не менялась (v2).
- Тесты `04-add-history`: JVM (маппинг `HistoryRepositoryImpl` на фейковом DAO, `WorkoutListViewModel`,
  `WorkoutSessionViewModel`) и instrumented (`HistoryDao`, Compose-тесты секции истории, экрана
  деталей и карточки упражнения); `./gradlew build lintDebug test` и
  `connectedDebugAndroidTest` зелёные на эмуляторе API 37.
- Этап 6 / `05-add-progression` (2026-12-13): чистая логика `domain/progression`
  (`ProgressionCalculator`: статус `BELOW`/`NORMAL`/`ABOVE`, серия успехов, перерыв >14 дней,
  повышение/снижение по сетке, R-28), `ProgressionRepository` с `ProgressionDao` (история
  максимумов, вес тела) и отметкой отклонения в `SharedPreferences` (ADR-033, R-82);
  `WorkoutRepository` сохраняет `session_exercise.status` при завершении и отдаёт `computedStatus`
  для незавершённых; рекомендация показывается в карточке упражнения с «Применить»/«Отклонить» и
  скрывается после первого подхода; CRUD правил прогрессии с валидацией и блокировкой удаления
  используемого; экран «Прогресс» (Canvas-график максимума с датами, текущий максимум, история,
  вес тела) и экраны «Правила». Room-схема не менялась (v2).
- Навигация `05-add-progression`: нижняя навигация стала 5 вкладок («Тренировки», «Тренажёры»,
  «Упражнения», «Правила», «Ещё»); «Ещё» ведёт в «Прогресс». Полный порядок R-81 и экран «Данные»
  добавлены в `06-add-app-quality`; библиотека навигации не подключена.
- Тесты `05-add-progression`: JVM (`ProgressionCalculator`, `ProgressionRepositoryImpl`,
  `ProgressionRuleValidation`, `WorkoutRepositoryImpl`, `WorkoutSessionViewModel`) и instrumented
  (`ProgressionDao`, Compose экранов «Прогресс» и плашки рекомендации); `./gradlew build lintDebug
  test` и `connectedDebugAndroidTest` зелёные на эмуляторе API 37.
- Навигация `06-add-app-quality`: нижняя навигация приведена к порядку R-81 («Тренировки»,
  «Упражнения», «Тренажёры», «Правила», «Ещё»), стартовый экран — «Тренировки»; «Ещё» ведёт в
  «Прогресс» и «Данные»; добавлен экран «Данные» (SC-21) только с текстом о локальном хранении.
  Тест `AppNavHostTest` проверяет порядок вкладок и переход «Ещё» → «Данные» → «Назад».
- Качество `06-add-app-quality`: приложение офлайн (нет `INTERNET`), backup отключён, только
  светлая тема, `minSdk 24`/`targetSdk 37`; новые строки — в `strings.xml`. JVM-тест
  `ManifestPolicyTest` фиксирует инварианты манифеста, темы и версий API. Экран «Ещё» и «Данные»
  прокручиваются (масштаб шрифта до 200 %). Тесты: `./gradlew build lintDebug test
  compileDebugAndroidTestKotlin` и `connectedDebugAndroidTest` зелёные на эмуляторе API 37.
- Этап 6 / `07-flatten-programs-to-workouts` (2026-12-15): программы удалены, `plan` и
  `workout.plan_id` убраны; тренировки — глобальный список с уникальным `position`, текущая — в
  singleton `app_state(id=1)` (ADR-034). Вкладка «Тренировки»: чипы тренировок с индикатором
  текущей, «+» создания, упражнения выбранной тренировки inline, «Сделать текущей» в меню «⋯».
  Завершённые сессии — единый раздел «Завершённые тренировки» в «Ещё»; маршрут `WORKOUT_DETAIL`
  удалён (`HISTORY_SESSION` назад → «Завершённые тренировки»). Room-схема v3: `MIGRATION_2_3`
  сбрасывает сессии/тренировки, справочники сохраняются (разрешено владельцем). Имена
  `domain/program`/`ProgramDao`/`ProgramRepository*` сохранены как техдолг. Тесты: JVM и
  instrumented обновлены; `./gradlew build lintDebug test`, `compileDebugAndroidTestKotlin` и
  `connectedDebugAndroidTest` (55 тестов, 0 падений) зелёные на эмуляторе API 37.
- Этап 6 / `09-refine-progression-rules` (2026-12-16): форма правила подписывает процент «Процент
  от максимума» и поясняет процент/повторы; список правил показывает подходы и полные тренировки
  для повышения отдельными строками и скрывает расчётный подход; сообщения об успехах переименованы.
  Тесты на кириллицу добавлены в `ProgressionRuleValidationTest`, `CatalogValidationTest`,
  `ProgramDomainTest`; `RuleListSummaryTest` проверяет две строки без процента. Фильтров по
  алфавиту в `ui`/`domain` не было — текущее поведение воспроизведено тестами.
- Этап 6 / `10-refine-weight-grid` (2026-12-16): ступени сетки весов хранятся и показываются по
  возрастанию веса с переиндексацией позиций 1..N при добавлении/изменении/удалении; ручная
  перестановка и кнопка «OK» убраны, значение ступени сохраняется по потере фокуса/IME Done;
  базовый вес необязателен (пусто = 0 кг) и не показывается в списке тренажёров; при правиле
  упражнения без сетки форма упражнения и карточка тренировки показывают предупреждение. Схема
  Room не менялась (v4); чтение сетки и расчёт рекомендаций сортируют ступени по весу.
  Тесты обновлены и добавлены (`MachineRepositoryImplTest`, `MachineDaoTest`, `MachineDetailViewModelTest`,
  `ProgressionCalculatorTest`, Compose-тесты каталога/тренировки); `test`, `lintDebug`,
  `compileDebugAndroidTestKotlin` и `connectedDebugAndroidTest` (62 теста, 0 падений) зелёные на
  эмуляторе API 37.
- Этап 6 / `11-unify-entity-ux` (2026-12-17): единый UX создания/удаления/возврата на четырёх
  вкладках — FAB с подписями «Создать тренажёр», «Создать упражнение», «Создать правило»; на
  «Тренировках» пустой список создаётся через Extended FAB «Создать тренировку», при наличии
  тренировок — через круглую FAB «+» рядом с чипами, добавление упражнения — Extended FAB
  «Добавить упражнение» в правом нижнем углу; списки тренажёров/упражнений и упражнения тренировки
  оформлены `Card`; inline-«Удалить» из списков убрано, «Удалить» в шапке показывается только у
  существующей сущности; у списка правил убрана кнопка «Назад»; описания пустых состояний
  переписаны и в «Тренировках»/«Правилах» центрированы. Тесты добавлены/обновлены
  (`MachineListScreenTest`, `ExerciseListScreenTest`, `MachineDetailScreenTest`,
  `ExerciseDetailScreenTest`, `RuleListScreenTest`, `RuleDetailScreenTest`, `WorkoutScreenTest`);
  `build`, `lintDebug`, `test`, `connectedDebugAndroidTest` зелёные на эмуляторе API 37.
- OpenSpec: схема `spec-driven`, `17-testing-and-quality` заархивирован в
  `openspec/changes/archive/2026-12-18-17-testing-and-quality/` 2026-12-18 (отчёт
  `docs/state/testing-report.md`);
  `16-remove-replace-exercise` заархивирован в
  `openspec/changes/archive/2026-12-18-16-remove-replace-exercise/` 2026-12-18 (Room v6,
  ADR-038, R-89);
  `15-start-any-workout` заархивирован в
  `openspec/changes/archive/2026-12-18-15-start-any-workout/` 2026-12-18;
  `13-refine-workout-screen` и `12-refine-workout-session` заархивированы, реализовано 7 спек
  (`catalog`, `program`, `workout`, `history`, `progression`, `app-quality`, `navigation`);
  `00-add-walking-skeleton`
  заархивирован в `openspec/changes/archive/2026-12-10-00-add-walking-skeleton/`,
  `01-add-catalog` — в `openspec/changes/archive/2026-12-11-01-add-catalog/`, `02-add-program` — в
  `openspec/changes/archive/2026-12-11-02-add-program/`, `03-add-workout` — в
  `openspec/changes/archive/2026-12-12-03-add-workout/`, `04-add-history` — в
  `openspec/changes/archive/2026-12-12-04-add-history/`, `05-add-progression` — в
  `openspec/changes/archive/2026-12-13-05-add-progression/`, `06-add-app-quality` — в
  `openspec/changes/archive/2026-12-13-06-add-app-quality/`, `07-flatten-programs-to-workouts` — в
  `openspec/changes/archive/2026-12-15-07-flatten-programs-to-workouts/`,
  `08-single-reps-per-set` — в `openspec/changes/archive/2026-12-16-08-single-reps-per-set/`,
  `09-refine-progression-rules` — в `openspec/changes/archive/2026-12-16-09-refine-progression-rules/`,
  `10-refine-weight-grid` — в `openspec/changes/archive/2026-12-16-10-refine-weight-grid/`,
  `11-unify-entity-ux` — в `openspec/changes/archive/2026-12-17-11-unify-entity-ux/`,
  `12-refine-workout-session` — в `openspec/changes/archive/2026-12-17-12-refine-workout-session/`,
  `13-refine-workout-screen` — в `openspec/changes/archive/2026-12-18-13-refine-workout-screen/`,
  `14-rework-entity-deletion` — в
  `openspec/changes/archive/2026-12-18-14-rework-entity-deletion/`,
  `15-start-any-workout` — в `openspec/changes/archive/2026-12-18-15-start-any-workout/`,
  `16-remove-replace-exercise` — в
  `openspec/changes/archive/2026-12-18-16-remove-replace-exercise/`,
  `18-fix-weight-calculation` — в
  `openspec/changes/archive/2026-12-18-18-fix-weight-calculation/`.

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
  (ADR-033, R-82); при будущем экспорте/импорте она не переносится, рекомендации пересчитываются.
- `03-add-workout`: удаление упражнения во время сессии — вне MVP (R-54); замена упражнения
  удалена (R-89, ADR-038).
- `06-add-app-quality`: часть старых строк интерфейса остаётся захардкоженной в Compose, а не в
  `strings.xml`; миграция — отдельный техдолг. Иконки вкладок — текстовые заглушки, не Material
  Symbols (подписи доступны TalkBack).
- Room+KSP, release-R8 и миграции v1→v6 проверены (`MigrationTest`, `./gradlew assembleRelease` на
  этапе 7); R8-правила для будущих зависимостей перепроверять при их добавлении.
- Локальный URL прототипа не открывался на телефоне; причина не подтверждена (VPN/сеть/изоляция
  клиентов). На проверку владельца не повлияло.
- `17-testing-and-quality`: ручная проверка на API 24 не выполнялась — в окружении нет
  устройства/образа API 24; требуется проверка владельцем перед релизом.
- `17-testing-and-quality`: живой аудит TalkBack не запускался; автоматические проверки семантики,
  целей касания 48 dp и контраста пройдены, ручной обход TalkBack остаётся ручным действием
  владельца.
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
