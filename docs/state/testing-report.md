# Отчёт о тестировании и качестве

Этап 7 «Тестирование и качество». Change `17-testing-and-quality` реализован, проверен и
заархивирован 2026-12-18 (`openspec/changes/archive/2026-12-18-17-testing-and-quality/`).

## Окружение и базовая линия (2026-12-18)

- ОС: macOS (darwin), Gradle 9.6.0, JDK 25, AGP 9.5.1, Kotlin 2.2.10.
- Устройство: эмулятор `Medium_Phone_API_37.0(AVD)`, Android 17 (API 37),
  `sdk_gphone64_arm64`.
- Изменение: удалены шаблонные `ExampleUnitTest` и `ExampleInstrumentedTest`.

| Команда | Результат |
|---|---|
| `./gradlew build lintDebug test assembleRelease` | успех (14 с) |
| JVM-тесты (`testDebugUnitTest`) | 140 тестов, 0 падений |
| `./gradlew compileDebugAndroidTestKotlin` | успех |
| `./gradlew connectedDebugAndroidTest` | 102 теста, 1 падение (базовая линия) |

Падение базовой линии: `AppNavHostTest.moreOpensCompletedWorkouts` ожидает пустой список
завершённых тренировок, но `AppNavHostTest` использует продуктовую файловую БД приложения,
которая сохранилась на эмуляторе после предыдущих запусков. Это дефект изоляции тестов, а не
продукта; исправляется в задаче 2.1 (in-memory тестовая БД и изолированное хранилище).

## Функциональные и E2E-тесты

E2E-тесты используют `AppNavHost`, реальные репозитории и изолированную in-memory Room
(`TestAppContainer`), без продуктовой БД и `SharedPreferences`.

- `WorkoutCycleE2ETest.fullWorkoutCycleUpdatesHistoryAndProgress`: старт тренировки → максимальный
  вес → сохранение подхода → завершение упражнения/тренировки с весом тела → «Завершённые
  тренировки» → детали → «Прогресс» (текущий максимум 40 кг, последний вес тела 80 кг). Проходит.
- `SessionRecoveryAndHistoryDeletionE2ETest.openSessionCanBeContinuedAndFinished`: «Продолжить»
  для незавершённой сессии → пропуск упражнения → закрытие запроса веса тела → сессия завершена,
  «Продолжить» исчезает. Проходит.
- `SessionRecoveryAndHistoryDeletionE2ETest.deletingWorkoutKeepsCompletedSessionInHistory`:
  удаление тренировки через меню «⋯» → «Удалить» → «Удалить тренировку?» сохраняет завершённую
  сессию в «Завершённых тренировках». Проходит.
- `AppNavHostTest` переведён на `TestAppContainer`; повторный прогон класса зелёный (3 теста), что
  устраняет падение базовой линии из-за сохранённой продуктовой БД на эмуляторе.

Команда выборочного прогона:
`./gradlew connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.myapplication.ui.e2e.WorkoutCycleE2ETest,com.example.myapplication.ui.e2e.SessionRecoveryAndHistoryDeletionE2ETest'`
— 3 теста, 0 падений.

## Доступность

- `AccessibilityAuditTest` (3 теста, проходит на API 37): проверяет для ключевых экранов, диалогов
  и форм цели касания не меньше 48×48 dp, непустые подписи кликабельных элементов и наличие
  `contentDescription` у иконочных действий (`⋯`, `+`).
- `FontScale200Test` (3 теста, проходит на API 37): экраны «Тренировки», сессия, «Ещё»,
  «Завершённые тренировки», детали, «Прогресс», «Данные», вкладки и форма создания при
  `fontScale = 2f`; основные действия отображаются и прокручиваются.
- `WorkoutSessionScreenTest.showsStatusChipText` проверяет подпись статуса
  `contentDescription = "Статус: норма"`; `ProgressScreenTest.showsCurrentMaxAndHistory` —
  текстовое описание графика максимума.
- Исправления: `contentDescription` добавлены меню тренировки и упражнения на «Тренировках» и
  в деталях тренировки, круглой FAB «+», чипам статусов и графику максимума; декоративные
  буквенные иконки нижней навигации и декоративный «+» выбора упражнения исключены из семантики;
  строки «Завершённых тренировок» и выбора упражнения получили минимальную высоту 56 dp.
- Таймер отдыха: текстовый отсчёт «Отдых: N с» и кнопка «Пропустить отдых» доступны TalkBack;
  live-region не добавлялся, чтобы не озвучивать каждую секунду.
- Контраст (`ThemeContrastTest`, JVM, проходит): семантические пары приведены к токенам
  `docs/ux/design-system.md` — `BELOW` 12,77:1, `NORMAL` 13,23:1, `ABOVE` 10,52:1,
  `SKIPPED` 7,52:1, `COMPLETED` 8,76:1; роли светлой темы (`primary`, `secondary`, `tertiary`
  и контейнеры, фон, поверхность, ошибки) — не ниже 4,5:1. Проверка выполнена для текста
  обычного размера (порог 4,5:1).

## HIG-проход (change `26-hig-guidance-pass`, 2026-12-20)

- Аудит выполнен по HIGAgentSkills (`SKILL.md`, `routing-index.md`, tier-1 и компоненты
  `references/hig/`); чек-лист и осознанные отклонения — в `docs/ux/design-system.md`.
- Исправления и подтверждённые R-102 переработки: destructive-текстовые действия в топбарах,
  меню и «Данных» — error-цвет; `TextAction(destructive)`; семантика `StatusBadge` объединена;
  графики на семантических токенах, даты осей скрыты от TalkBack, марки в dp; индикатор текущей
  тренировки 16 dp; строка завершённой тренировки кликабельна целиком; подписи загрузки списков и
  «Прогресса»; валидация веса тела с запятой и ошибкой у поля; действие добавления упражнения в
  пустой сессии; `DropdownMenu` у «⋯» вместо `AlertDialog`-меню; видимое меню подхода и
  accessibility-перестановка упражнений; «Позже»/закрытие напоминания о незавершённой сессии;
  переходы из пустых списков формы упражнения в «Тренажёры» и «Правила»; «Сохранить» подхода —
  secondary, чтобы primary оставался у «Завершить упражнение».
- Добавлены/обновлены тесты: `ProgressScreenTest.showsLoadingWhileInitialDataLoads`,
  `DataScreenTest.busyStateShowsProgressAndDisablesActions`,
  `WorkoutSessionScreenTest.bodyWeightDialogValidatesPositiveValue`,
  `WorkoutSessionScreenTest.visibleSetMenuButtonOpensEditAction`,
  `WorkoutSessionScreenTest.emptySessionShowsAddExerciseAction`,
  `WorkoutListScreenTest.unfinishedSessionReminderCanBePostponed`,
  `ExerciseDetailScreenTest.emptySelectorsLeadToMachinesAndRulesSections`,
  `AccessibilityAuditTest.workoutListDialogAndSessionHaveAccessibleTargets` (обновлён под
  `DropdownMenu`), `WorkoutCycleE2ETest` (прокрутка к действию после добавления меню подхода).
- Проверки: `./gradlew test lintDebug` — успех (JVM-тестов 163, 0 падений);
  `./gradlew connectedDebugAndroidTest` на API 37 — 176 тестов, 0 падений;
  `python3 scripts/check_ui_strings.py`, `python3 scripts/check_docs.py`,
  `openspec validate 26-hig-guidance-pass --strict --no-interactive` — успех.
- Живой аудит TalkBack и ручной обход интерфейса на устройстве — отложенная ручная проверка
  владельца (R-100); автоматические проверки семантики, целей касания, контраста и масштаба 200 %
  пройдены.

## Безопасность и приватность

- `ManifestPolicyTest` (расширен, JVM, проходит): нет `<uses-permission>` в манифесте; единственный
  exported-компонент — `MainActivity` с `MAIN`/`LAUNCHER`; сервисов и receiver нет; единственный
  provider — неэкспортируемый `FileProvider` с `cache-path machine_photos/` (R-104);
  `allowBackup=false`, `fullBackupContent=false`, подключены `dataExtractionRules`.
- `dataExtractionRules` исключает все домены (`root`, `file`, `database`, `sharedpref`,
  `external`) с `path="."` и для `cloud-backup`, и для `device-transfer`; `include` отсутствуют.
- В `gradle/libs.versions.toml` нет сетевых и аналитических зависимостей (Retrofit, OkHttp, Ktor,
  Volley, Firebase, Crashlytics, AppsFlyer, Sentry, Amplitude, Mixpanel, Google Analytics);
  `releaseRuntimeClasspath` содержит только AndroidX/Compose/Room/корутины/Kotlin.
- Секреты: поиск по репозиторию шаблонов ключей/токенов/паролей ничего не нашёл; pre-commit хук
  `.githooks/pre-commit` продолжает блокировать секреты и служебные файлы.
- `./gradlew assembleRelease` (R8 и lintVital) успешен; `aapt2 dump permissions`
  `app-release-unsigned.apk` показывает только внутреннее разрешение
  `com.example.myapplication.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, сетевых разрешений нет.
- Ограничение: офлайн-проверка CVE-базы зависимостей недоступна; версии проверены вручную по
  `gradle/libs.versions.toml`, актуализация — при обновлении зависимостей.

## Производительность

- `PerformanceSmokeTest` (instrumented, API 37) на реалистичном наборе в in-memory Room:
  30 завершённых сессий, 6 упражнений × 3 подхода в каждой, открытая сессия с 18 подходами,
  30 записей максимума. Замеры через `SystemClock.elapsedRealtime()`:
  `loadSession` 17 мс, `observeCompletedSessions().first()` 7 мс, `loadSessionDetails` 1 мс,
  `loadExerciseHistory` 2 мс, `loadProgress` 6 мс; подготовка данных 1385 мс. Верхняя граница
  2000 мс на запрос, тест проходит.
- Холодный старт (`adb shell am start -W -n com.example.myapplication/.MainActivity` после
  `am force-stop`): debug-сборка — 803, 917 и 855 мс `TotalTime` (3 запуска); release-сборка
  (R8, подписана debug-сертификатом для замера) — 806 мс.
- Прокрутка списка из 100 тренажёров (`LazyColumn`, release-сборка, `adb shell dumpsys gfxinfo
  ... reset` и 8 свайпов `input swipe 540 1750 540 650 250`):
  первый проход — 184 кадра, 73 janky (39,67 %), 50-й перцентиль 36 мс, 90-й 61 мс,
  95-й 77 мс, 99-й 150 мс; после прогрева — 202 кадра, 72 janky (35,64 %), 50-й перцентиль
  31 мс, 90-й 44 мс, 95-й 48 мс, 99-й 57 мс. Debug-сборка ожидаемо хуже (120 кадров,
  63,33 % janky, 50-й перцентиль 53 мс). Замеры сделаны на эмуляторе API 37 через
  инъекцию касаний; причина jank не отделена от окружения эмулятора. Пункт вынесен в известные
  проблемы: нужна проверка на реальном устройстве.
- Списки «Тренажёры», «Упражнения», «Правила», «Завершённые тренировки» и выбор упражнения
  используют `LazyColumn`; строки и карточки имеют фиксированные минимальные размеры и не
  содержат тяжёлых вычислений в композиции.
- Baseline profile: генерация отложена — требует отдельного macrobenchmark-модуля и пересмотра
  ADR-007 (один модуль), а холодный старт 0,8–0,9 с на эмуляторе не показывает подтверждённой
  проблемы. Решение зафиксировано в известных проблемах и пересматривается после проверки на
  реальном устройстве.

## Hotfix change `28-fix-session-lifecycle-and-ruleless-sets` (2026-12-20)

- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех (JVM-тесты зелёные,
  включая новые сценарии пустой тренировки, продолжения пустой сессии, переключения и удаления
  незавершённой сессии, ручного завершения и подхода без правила).
- `openspec validate 28-fix-session-lifecycle-and-ruleless-sets --strict --no-interactive`,
  `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py` — успех.
- `./gradlew connectedDebugAndroidTest` на эмуляторе `Medium_Phone_API_37.0` (Android 17) —
  успех: 183 теста, 0 падений, включая обновлённые E2E-сценарии ручного завершения, удаления
  незавершённой сессии и старта другой тренировки; два падения первого прогона были дефектами
  тестов (дубль названия правила в сиде и snackbar поверх нижней кнопки завершения) и исправлены.
- `versionCode 2`, `versionName "1.0.1"`; сборка подписанного release APK для повторной проверки
  владельцем — по отдельной команде.

## Hotfix change `30-fix-machine-form-creation-and-keyboard` (2026-12-20)

- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех (JVM-тесты зелёные).
- `./gradlew connectedDebugAndroidTest` на эмуляторе `Medium_Phone_API_37.0` (Android 17) —
  успех: 184 теста, 0 падений; добавлен регрессионный тест
  `createMachineAfterSavedMachineOpensEmptyNewForm` (создать тренажёр → назад → «Создать
  тренажёр» открывает пустую форму «Новый тренажёр», открытие созданного тренажёра показывает его
  форму редактирования).
- `openspec validate 30-fix-machine-form-creation-and-keyboard --strict --no-interactive`,
  `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py` — успех.
- Видимость поля ступени над клавиатурой обеспечена `imePadding` контента в `AppNavHost` и
  прокруткой активного поля в `MachineDetailScreen`; ручная проверка ввода ступеней при
  открытой клавиатуре на реальном устройстве — за владельцем (R-100, R-105).
- `versionCode 3`, `versionName "1.0.2"`.

## Change `29-machine-photo` (2026-12-20)

- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех; JVM-тестов 191, 0 падений:
  схема/репозиторий и миграция v1→v7, `AndroidMachinePhotoProcessor` (поворот EXIF, ресайз 1280,
  лимиты, битый файл), `ManifestPolicyTest` (один неэкспортируемый `FileProvider` и отсутствие
  разрешений), `MachineDetailViewModelTest` (новое/существующее фото, ошибка, удаление),
  `WorkoutSessionViewModelTest` (загрузка фото), `BackupFormatTest` (v1 без фото, v2 с фото,
  Base64/FK/дубликаты/лимит/версия 3).
- `./gradlew connectedDebugAndroidTest` на эмуляторе `Medium_Phone_API_37.0` (Android 17) —
  успех: 203 теста, 0 падений; добавлены/обновлены `MigrationTest` 6→7, `MachineDaoTest`,
  `MachinePhotoProcessorTest`, `MachineDetailScreenTest` (видимость «Добавить фото»/«Заменить»/
  «Удалить фото», диалог источника, состояние после удаления), `WorkoutSessionScreenTest`
  (миниатюра, полноэкранный просмотр, отсутствие фото), `BackupRepositoryTest` и
  `JsonBackupE2ETest` (v2 с фото, v1 без фото, битое фото/отсутствующий тренажёр).
- `openspec validate 29-machine-photo --strict --no-interactive`, `python3 scripts/check_docs.py`,
  `python3 scripts/check_ui_strings.py` — успех.
- Ручная проверка системной камеры и Photo Picker на реальном устройстве — за владельцем;
  автоматические проверки обработки изображения, манифеста, БД и UI пройдены.

## Change `31-finish-workout-confirmation` (2026-12-20)

- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех; JVM-тестов 191, 0 падений.
- `./gradlew connectedDebugAndroidTest` на эмуляторе `Medium_Phone_API_37.0` (Android 17) —
  успех: 204 теста, 0 падений; обновлены `WorkoutSessionScreenTest` (верхняя кнопка
  «Завершить тренировку», отсутствие дублирования, подтверждение/отмена для верхней, нижней и
  пустой кнопок), `WorkoutCycleE2ETest` и `SessionRecoveryAndHistoryDeletionE2ETest` (диалог
  подтверждения перед запросом веса тела; E2E ждут нижнюю кнопку по `session_finish_bottom`).
- `openspec validate 31-finish-workout-confirmation --strict --no-interactive`,
  `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py` — успех.
- Первый полный прогон дал 1 падение E2E из-за раннего совпадения текста верхней кнопки с
  нижней; тест переведён на ожидание `session_finish_bottom`, повторный полный прогон зелёный.

## Change `32-post-release-fixes` (2026-12-20)

- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех; JVM-тестов 196, 0 падений:
  новые тесты `WorkoutListViewModelTest` (выбор следует за новой текущей тренировкой, ручной
  выбор сохраняется), `MachineRepositoryImplTest`/`MachineListViewModelTest` (фото в списке),
  `ProgressPeriodFilterTest` (хронологический порядок графика веса тела), обновлённые тесты без
  «Прошлых весов».
- `./gradlew connectedDebugAndroidTest` на эмуляторе `Medium_Phone_API_37.0` (Android 17) —
  успех: 208 тестов, 0 падений; добавлены/обновлены `MachineListScreenTest` (миниатюра фото и
  отсутствие без фото), `WorkoutSessionScreenTest` (модальное окно рекомендации с primary
  «Применить» и text «Отклонить», цели касания 48 dp, отсутствие «Прошлых весов»),
  `ProgressScreenTest` (хронологические даты в описании графика), `WorkoutCycleE2ETest`
  (после завершения сессии выбирается новая текущая тренировка и показываются её упражнения),
  `MachineDaoTest` (`observeAllPhotos`), a11y/font-scale тесты.
- `openspec validate 32-post-release-fixes --strict --no-interactive`, `python3
  scripts/check_docs.py`, `python3 scripts/check_ui_strings.py` — успех.
- Первый полный прогон дал 2 падения (`FontScale200Test` — гонка с загрузкой сетки весов,
  `MachineListScreenTest` — `testTag` в объединённой семантике clickable-карточки) и одно
  падение нового E2E из-за ожидания текста «Тяга» вместо «1. Тяга»; тесты исправлены, повторные
  прогоны зелёные.
- `./gradlew assembleRelease` — успех: подписанный `app/build/outputs/apk/release/app-release.apk`
  (`versionCode 5`, `versionName "1.1.1"`), SHA-256
  `14d1782b5eb0904587264d03e680a6fc62e2dd8b22d10022e003037473054f4e`.
- Ручная проверка на реальном устройстве (белые полосы над клавиатурой/меню, автозаглавные буквы,
  скрытие нижней навигации при вводе, фото в списке, модальное окно рекомендации) — за
  владельцем (R-100); автоматические проверки пройдены.

## Hotfix change `33-fix-release-r8-startup` (2026-12-20)

- Симптом: владелец установил release APK 1.1.1 на телефон, приложение не открывалось. На
  эмуляторе API 37 воспроизведено падение при старте в `androidx.startup.InitializationProvider`
  (`ProcessLifecycleInitializer`): `java.lang.IllegalAccessError: Class kotlin.collections.h
  extended by class nl is inaccessible`.
- Причина: частичная R8-оптимизация `optimization.packageScope = setOf("androidx.**", "kotlin.**",
  "kotlinx.**")` объединила файловые фасады Kotlin collections и оставила наследника вне пакета
  `kotlin.collections`, из-за чего он потерял доступ к package-private суперклассу.
- Исправление: из release `optimization` убран `packageScope`, оставлена полная оптимизация R8
  (`optimization.enable = true`); версия поднята до `versionCode 6`, `versionName "1.1.2"`.
- `./gradlew assembleRelease` — успех; `adb install -r` поверх установленной версии — успех;
  холодный запуск на эмуляторе API 37 (`am force-stop` → `am start -W ...MainActivity`) —
  `LaunchState: COLD`, `MainActivity` в `topResumedActivity`, процесс жив, в logcat нет
  `FATAL EXCEPTION`/`IllegalAccessError`.
- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех (JVM 196, 0 падений);
  `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`,
  `openspec validate 33-fix-release-r8-startup --strict --no-interactive` — успех.
- APK: `app/build/outputs/apk/release/app-release.apk` (`versionCode 6`, `versionName "1.1.2"`),
  SHA-256 `58603e6f427e24de83bfeeacf3a60f20c5433c6e90ec8bea29582ae323a7f941`.
- Проверка запуска на реальном телефоне владельца остаётся за владельцем.

## Hotfix change `34-fix-series-after-recommendation` (2026-12-21)

- Симптом: рекомендация применена в начале тренировки №15, тренировки №15 и №16 выполнены на
  новом максимуме со статусом `ABOVE`, но перед №17 серия учитывала только №16 (1 успех), и
  рекомендация не показывалась. Причина: `exercise_max.set_on` и отметка отклонения писались
  `clock()` внутри сессии, а `consecutiveSuccesses` отбирал сессии по `startedAt > seriesFloor`;
  сессия применения исключалась, хотя её `startedAt` меньше `set_on`.
- Исправление: интерфейс `ProgressionRepository.applyRecommendation/rejectRecommendation`
  принимает `sessionStartedAt`; `ProgressionRepositoryImpl` записывает его в `set_on` и отметку
  отклонения; `ProgressionCalculator.consecutiveSuccesses` включает сессии с
  `startedAt >= seriesFloorMillis`; `WorkoutSessionViewModel` передаёт `session.startedAt`
  активной сессии. Прошлые записи не переписываются, схема Room и JSON не меняются.
- Добавлены регрессионные JVM-тесты: `ProgressionCalculatorTest.sessionAtSeriesFloorIsCountedAndOlderSessionsAreExcluded`,
  `ProgressionRepositoryImplTest.appliedRaiseSessionCountsAsFirstSuccessOfNewSeries`,
  `appliedLowerSessionCountsAsFirstSuccessOfNewSeries`,
  `sessionAfterRejectionCountsAsFirstSuccessOfNewSeries`,
  `WorkoutSessionViewModelTest.applyRecommendationPassesSessionStart`,
  `rejectRecommendationPassesSessionStart`,
  `applyRecommendationWithoutSessionDoesNotWrite`.
- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех; JVM-тестов 203, 0 падений;
  `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`,
  `openspec validate 34-fix-series-after-recommendation --strict --no-interactive` — успех.
- `./gradlew assembleRelease` — успех: подписанный `app/build/outputs/apk/release/app-release.apk`
  (`versionCode 7`, `versionName "1.1.3"`), SHA-256
  `f5a61fdf4c6fdecacbc15df837398ce0df66c80eb2dabbc5a5f23de2fcbb665c`.

## Hotfix change `35-fix-machine-keyboard-and-save-navigation` (2026-12-21)

- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех; JVM-тестов 205, 0 падений:
  добавлены `MachineDetailViewModelTest.newMachineSaveStaysOnFormAndRepeatSaveEmitsSaved` и
  `existingMachineSaveEmitsSaved`.
- `./gradlew connectedDebugAndroidTest` на эмуляторе `Medium_Phone_API_37.0` (Android 17) —
  успех: 213 тестов, 0 падений; в `AppNavHostTest` добавлены сценарии
  `newMachineStaysOnFormAndRepeatSaveReturnsToList`, `editingExistingMachineReturnsToMachineList`,
  `exerciseCreationAndEditFromExercisesReturnToList`, `editingExerciseFromWorkoutReturnsToWorkouts`,
  `ruleCreateAndEditReturnToRuleList`.
- Клавиатура: кастомный `bringIntoViewOnIme()` удалён; форма тренажёра использует
  `Modifier.imePadding()` корня `AppNavHost` и `Modifier.imeNestedScroll()` + `verticalScroll`.
  Тестовый harness Compose/Espresso не предоставляет API для эмуляции IME-insets в
  `WindowInsetsHolder`, поэтому автоматическая проверка видимости активного поля при поднятой
  клавиатуре невозможна; обязательная ручная проверка на реальном устройстве (активное поле
  ступени и кнопка удаления/добавления видны над клавиатурой) закреплена за владельцем
  (R-100, R-110; C-28).
- `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`,
  `openspec validate 35-fix-machine-keyboard-and-save-navigation --strict --no-interactive` — успех.

## Hotfix change `38-unified-keyboard-visibility` (2026-12-22)

- `./gradlew compileDebugKotlin`, `./gradlew test lintDebug` — успех: JVM-тестов 208, 0 падений;
  lint без ошибок.
- Добавлен `ImeFieldGroupTest` (2 теста): имитирует сжатие области контента при росте
  `LocalImeHeight` и проверяет, что поле и связанная кнопка в `ImeAwareFieldGroup` видны в
  пределах вьюпорта при открытии клавиатуры и при получении фокуса уже с открытой клавиатурой.
- `./gradlew connectedDebugAndroidTest` на эмуляторе `Medium_Phone_API_37.0` (Android 17) —
  успех: 226 тестов, 0 падений.
- Клавиатура: `imeNestedScroll()` удалён из формы тренажёра; введён общий `ImeAwareFieldGroup`
  (`BringIntoViewRequester` по фокусу и высоте IME) и передача высоты IME из `AppNavHost` до
  потребления insets; стандарт применён к формам тренажёра (включая сетку весов), упражнения,
  правила, тренировки, сессии и диалогам ввода. Реальные IME-insets harness не эмулирует,
  поэтому обязательная ручная проверка на реальном устройстве (поле ступени/новой ступени с
  кнопкой, формы и сессия) закреплена за владельцем (R-115, C-32).
- `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`,
  `openspec validate 38-unified-keyboard-visibility --strict --no-interactive` — успех.
- `./gradlew assembleDebug installDebug` — успех: debug-сборка обновлена на эмуляторе;
  `app/build/outputs/apk/debug/app-debug.apk`.

## Hotfix change `39-fix-ime-padding-consumption` (2026-12-22)

- Причина: `consumeWindowInsets(innerPadding)` и `consumeWindowInsets(WindowInsets.navigationBars)`
  стояли в корневом `Box` перед `imePadding()`; Compose вычитает потреблённые insets из padding,
  поэтому IME-padding был меньше высоты клавиатуры на высоту навигационной панели, и поле
  «Новая ступень, кг» частично уходило под клавиатуру.
- Исправление: `imePadding()` перенесён до `padding(innerPadding)` и обоих
  `consumeWindowInsets`; `LocalImeHeight` и `ImeAwareFieldGroup` не менялись.
- Добавлен JVM-тест `ImePaddingOrderTest` (порядок модификаторов в `AppNavHost.kt`);
  `./gradlew test lintDebug` — успех: 209 JVM-тестов, 0 падений.
- Профильные инструментальные тесты на эмуляторе `Medium_Phone_API_37.0` (Android 17) —
  успех, 0 падений: `ImeFieldGroupTest`, `MachineDetailScreenTest`, `AppNavHostTest`,
  `WorkoutSessionScreenTest`, `RuleDetailScreenTest`, `ExerciseDetailScreenTest`,
  `WorkoutListScreenTest`, `WorkoutDetailScreenTest`. Полный прогон 226 тестов на change `38`
  проходил; в change `39` полный прогон под высокой нагрузкой эмулятора прерывался
  таймаутами на фоновых тестах, затронутые классы прогнаны отдельно и проходят.
- `./gradlew assembleDebug installDebug` — успех; debug-сборка обновлена на эмуляторе
  (`app/build/outputs/apk/debug/app-debug.apk`).
- Ручная проверка на реальном устройстве владельца (форма редактирования тренажёра → «Новая
  ступень, кг»; поле и кнопка «Добавить» не перекрываются клавиатурой) остаётся за владельцем
  (R-116, C-33).
- `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`,
  `openspec validate 39-fix-ime-padding-consumption --strict --no-interactive` — успех.

## Hotfix change `40-ime-clearance-and-release` (2026-12-22)

- Причина: release-сборка не пересобиралась с change `34`, а `ImeAwareFieldGroup` ставил поле
  вплотную к границе вьюпорта; на устройствах с заниженными IME-insets поле оставалось частично
  под клавиатурой.
- Изменения: `ImeAwareFieldGroup` прокручивает группу с запасом 64 dp (`Rect` в
  `bringIntoView`), `ImeScrollBottomSpacer()` добавляет 80 dp запаса прокрутки внизу
  прокручиваемых форм при открытой клавиатуре, версия повышена до `versionCode 8` /
  `versionName "1.1.4"`.
- `./gradlew test lintDebug compileDebugAndroidTestKotlin` — успех; JVM-тестов 209, 0 падений.
- `ImeFieldGroupTest` — успех (2 теста, добавлена проверка зазора не менее 60 dp между группой и
  низом вьюпорта); профильные UI-тесты форм и `AppNavHostTest` — успех; в объединённом прогоне
  105 тестов зафиксирован единичный таймаут `AppNavHostTest` при высокой нагрузке хоста
  (повторный одиночный прогон — успех).
- Проверка на эмуляторе `Medium_Phone_API_37.0` (Android 17) с реальной Gboard: поле «Новая
  ступень, кг» `[42,1076][723,1244]`, окно IME начинается с `1517` — поле целиком видно над
  клавиатурой с зазором 273 px (~104 dp).
- `./gradlew assembleDebug assembleRelease` — успех: `app/build/outputs/apk/debug/app-debug.apk`
  и подписанный `app/build/outputs/apk/release/app-release.apk` (`versionCode 8`,
  `versionName "1.1.4"`, SHA-256
  `65d1c097c1e77c9d2e9feefb3f4fecc6a19f92e6303ce386336ee57b88c8c152`); release APK установлен и
  запущен на эмуляторе API 37 без падений.
- Ручная проверка на реальном устройстве владельца (установить `app-release.apk` версии `1.1.4`,
  форма редактирования тренажёра → «Новая ступень, кг») остаётся за владельцем (R-117, C-34).
- `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`,
  `openspec validate 40-ime-clearance-and-release --strict --no-interactive` — успех.

## Hotfix change `41-ime-compact-clearance` (2026-12-22)

- Причина: запас 64 dp в `ImeAwareFieldGroup` и `ImeScrollBottomSpacer()` (80 dp) из change `40`
  создавали слишком большое пустое пространство между полем и клавиатурой.
- Изменения: запас и спейсер удалены, `ImeAwareFieldGroup` использует штатный `bringIntoView()`;
  стандарт R-115/R-116 сохранён; версия `versionCode 9` / `versionName "1.1.5"`.
- `./gradlew test lintDebug` — успех: JVM-тестов 209, 0 падений; lint без ошибок.
- Профильные инструментальные тесты на эмуляторе API 37 (`ImeFieldGroupTest`,
  `MachineDetailScreenTest`, `ExerciseDetailScreenTest`, `RuleDetailScreenTest`,
  `WorkoutSessionScreenTest`, `WorkoutListScreenTest`, `WorkoutDetailScreenTest`) — успех:
  91 тест, 0 падений.
- Проверка на эмуляторе API 37 с реальной Gboard: поле «Новая ступень, кг»
  `[42,1307][723,1475]`, окно IME начинается с `1517` — зазор 42 px (~16 dp), поле и кнопка
  «Добавить» целиком видны.
- `./gradlew assembleDebug assembleRelease` — успех: debug и подписанный release APK
  (`versionCode 9`, `versionName "1.1.5"`, SHA-256
  `8dd9f7483029ad4c8a830a3a727c00634f4b8d030032ff0c7ff9b425e91e58b1`) обновлены; release APK
  установлен и запущен на эмуляторе API 37 без падений.
- Ручная проверка на реальном устройстве владельца (установить `app-release.apk` `1.1.5`,
  форма редактирования тренажёра → «Новая ступень, кг»: поле видно и расположено компактно у
  клавиатуры) остаётся за владельцем (R-118, C-35).
- `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`,
  `openspec validate 41-ime-compact-clearance --strict --no-interactive` — успех.

## Матрица ручной проверки

| Проверка | Условия | Результат |
|---|---|---|
| API 37 (targetSdk) | эмулятор `Medium_Phone_API_37.0`, Android 17 | Пройдено: 146 JVM- и 112 instrumented-тестов, E2E, a11y, безопасность, холодный старт, авиарежим, поворот |
| API 24 (minSdk) | устройство/образ API 24 отсутствуют в окружении | Отложенная ручная проверка владельца (R-100): отметить результат перед релизом; в известных проблемах `docs/state/current.md` |
| TalkBack | живой аудит с сервисом TalkBack не запускался | Отложенная ручная проверка владельца (R-100): автоматические проверки семантики, `contentDescription`, целей касания 48 dp и контраста пройдены; ручной обход выполняет владелец |
| Авиарежим | `cmd connectivity airplane-mode enable`, холодный запуск приложения | Пройдено: экран «Тренировки» и «Создать тренировку» отображаются без сетевых ошибок; разрешения `INTERNET` нет |
| Переустановка и backup | `adb uninstall` + установка заново; policy-тесты backup | Пройдено: после переустановки БД пустая; `allowBackup=false`, cloud-backup и device-transfer исключают все домены |
| Масштаб шрифта 200 % | `FontScale200Test`, `fontScale = 2f` | Пройдено автоматически: 3 теста, основные действия доступны и прокручиваются; отдельный визуальный осмотр владельцем не выполнялся |
| Поворот и восстановление | `settings put system user_rotation 1`; E2E восстановления открытой сессии | Пройдено: при повороте экран остаётся работоспособным, краха нет; открытая сессия продолжается через «Продолжить» |

## Итоги и Exit-критерий

- Финальные проверки 2026-12-18: `./gradlew build lintDebug test compileDebugAndroidTestKotlin`
  — успех; JVM-тесты — 146, 0 падений; `./gradlew connectedDebugAndroidTest` на API 37 — 112
  тестов, 0 падений; `./gradlew assembleRelease` с R8 — успех.
- Покрытие ключевых сценариев:
  - справочники (`catalog`) — JVM-валидация/репозитории, DAO/миграции, Compose-экраны, a11y и
    шрифт 200 %;
  - настройка тренировок (`program`) — репозиторий/DAO, экран «Тренировки», E2E удаления
    тренировки с сохранением истории;
  - проведение тренировки (`workout`) — расчёты, ViewModel, 20 Compose-тестов сессии,
    `WorkoutCycleE2ETest`, `PerformanceSmokeTest`;
  - восстановление сессии — `SessionRecoveryAndHistoryDeletionE2ETest`;
  - пропуск упражнения — Compose-тесты и E2E восстановления;
  - история — DAO/репозиторий, экраны деталей и истории подходов, E2E полного цикла и удаления;
  - прогресс и прогрессия — `ProgressionCalculatorTest`, репозиторий, экран «Прогресс»,
    E2E полного цикла (максимум и вес тела);
  - офлайн, приватность, доступность, платформа и локализация (`app-quality`) —
    `ManifestPolicyTest`, `ThemeContrastTest`, `AccessibilityAuditTest`, `FontScale200Test`,
    `AppNavHostTest`, ручные проверки авиарежима и поворота.
- Дефекты, найденные и закрытые в change: падение базовой линии из-за неизолированной
  продуктовой БД в `AppNavHostTest`; отсутствие подписей у иконочных действий, статусов и графика
  максимума; недостаточные цели касания строк «Завершённых тренировок» и выбора упражнения;
  расхождение семантических цветов с токенами дизайн-системы.
- Критичных и высоких открытых дефектов нет. Известные проблемы и ограничения (ручная проверка
  API 24 и TalkBack, jank прокрутки на эмуляторе/проверка на реальном устройстве, baseline
  profile, техдолг строк/иконок) зафиксированы в `docs/state/current.md`.
- Exit-критерий этапа 7 по автоматизированным проверкам выполнен: ключевые сценарии покрыты
  тестами, критичные и высокие дефекты закрыты. Ручные пункты матрицы, требующие устройства
  API 24 и TalkBack, остаются в известных проблемах до проверки владельцем.
