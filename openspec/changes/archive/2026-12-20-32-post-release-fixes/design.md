# Design

## Context

См. `proposal.md`. Текущее состояние:

- Текстовые `OutlinedTextField` в формах не задают `KeyboardCapitalization`, поэтому системная
  клавиатура не включает заглавную букву в начале текста.
- `MainActivity` вызывает `enableEdgeToEdge()` со стандартным `navigationBarStyle` (светлый
  scrim `#E6FFFFFF`), а `AppNavHost` вкладывает `Scaffold` с `bottomBar` в `Scaffold` экранов,
  применяя `padding(innerPadding)` и `imePadding()` без `consumeWindowInsets`; внутренние экраны
  повторно получают `navigationBars` и создают белые полосы над нижним меню и клавиатурой.
- `MachineListScreen`, `ExerciseListScreen`, `RuleListScreen`, `ExercisePickerScreen` и
  `WorkoutListScreen` используют `ExtendedFloatingActionButton`, перекрывающий список.
- `WorkoutListViewModel` держит `selectedWorkoutId` и меняет выбор только если выбранной
  тренировки больше нет; после завершения сессии текущая тренировка сдвигается, а выбранная
  остаётся прежней.
- `SessionExerciseView.pastWeights` загружается через `WorkoutDao.getPastWeights` и показывается
  в `ExerciseCard`.
- `MachineListViewModel` наблюдает только `observeMachines()`; фото лежит в `machine_photo` и
  читается точечно (`observeMachinePhoto`/`getMachinePhoto`). ADR-040 фиксировал отсутствие фото в
  списке; владелец решил добавить миниатюры.
- `RecommendationBanner` рисуется внутри `ExerciseCard` двумя `TextAction`; модальное окно
  отсутствует.
- `BodyWeightTab` строит `ChartPoint` из `history`, где история в репозитории уже развёрнута
  «новые → старые» (`asReversed()`), поэтому график и подписи дат идут справа налево; максимумы
  строятся из `chartPoints` в порядке «старые → новые».

## Goals / Non-Goals

**Goals:**

- Исправить перечисленные дефекты без изменения Room-схемы, расчётов и формата бэкапа.
- Сохранить существующие `testTag`, семантику и доступность (48 dp, TalkBack, масштаб 200 %).
- Обновить источник истины: спеки, UX-документы, R-107, ADR-041.

**Non-Goals:**

- Не менять модель данных и JSON-бэкап; фото уже хранится в `machine_photo`.
- Не менять логику прогрессии, статусов и максимумов, кроме порядка точек графика и показа
  рекомендации.
- Не добавлять библиотеки загрузки изображений и не менять правила разрешений.

## Decisions

### 1. Автозаглавные буквы

Во всех редактируемых текстовых полях (название и заметка тренажёра, название и техника
упражнения, название правила, название тренировки и диалоги создания/переименования, описание
упражнения) явно задаётся
`KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, ...)`; существующие
`imeAction`/`keyboardType` сохраняются. Числовые поля (`Decimal`/`Number`), read-only селекторы и
выпадающие поля не меняются.

### 2. Edge-to-edge, отступы и клавиатура

- `MainActivity` вызывает
  `enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT), navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))`,
  чтобы на API 29+ не было светлого scrim и `isNavigationBarContrastEnforced = false`, а на
  старых API использовался прозрачный scrim при светлых системных иконках.
- Корневой `Scaffold` в `AppNavHost` получает `contentWindowInsets = WindowInsets(0, 0, 0, 0)`;
  внутренние экраны сами применяют `TopAppBar` (статус-бар) и контент. `Box` контента:
  `Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding).consumeWindowInsets(WindowInsets.navigationBars).imePadding()`.
- Нижняя навигация скрывается, пока `WindowInsets.ime` имеет ненулевой нижний inset (через
  `WindowInsets.ime.getBottom(LocalDensity.current) > 0`): тогда `innerPadding.bottom` = 0, а
  `imePadding()` поднимает контент ровно над клавиатурой без белой полосы; системные `navigationBars`
  поглощены, поэтому вложенные `Scaffold` не добавляют отступ над нижним меню, когда оно видно.
- `AppBottomBar` остаётся `Surface` с `NavigationBarDefaults.containerColor` и
  `windowInsetsPadding(NavigationBarDefaults.windowInsets)`; прозрачный системный nav bar
  показывает цвет поверхности, а не белую полосу.

### 3. Полноширинные кнопки создания

В списках тренажёров, упражнений, правил, выбора упражнения и на «Тренировках» вместо
`floatingActionButton` используется `bottomBar` внутреннего `Scaffold` с `PrimaryButton` во всю
ширину (`Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)`); содержимое
получает `innerPadding`, поэтому кнопка не перекрывает список и доступна в пустом состоянии.
Круглая FAB `AddFab` остаётся только для «+» рядом с чипами тренировок. `testTag`
`workout_create_fab` и семантика существующих тестов сохраняются для круглой FAB; текстовые
кнопки получают стабильные `testTag` при необходимости и остаются доступны TalkBack как обычные
кнопки.

### 4. Выбор тренировки после завершения

В `WorkoutListViewModel` отслеживается идентификатор текущей тренировки в потоке
`repository.observeWorkouts()`: при первом излучении выбирается текущая (или первая); при
изменении `isCurrent` на другую непустую тренировку выбор переводится на неё; если выбранная
тренировка исчезла — на текущую/первую; ручной выбор чипа при неизменной текущей сохраняется.
Это покрывает завершение сессии (текущая сдвигается), старт тренировки и удаление выбранной.

### 5. Удаление прошлых весов

Удаляются отображение в `ExerciseCard`, строка `session_past_weights`, поле
`SessionExerciseView.pastWeights`, расчёт в `WorkoutRepositoryImpl`, запрос
`WorkoutDao.getPastWeights` и соответствующие поля фейков/тестов. История подходов по датам на
экране упражнения остаётся.

### 6. Фото в списке тренажёров

- `MachineDao` получает `observeAllPhotos(): Flow<List<MachinePhotoEntity>>` (отдельный запрос
  без чтения BLOB в `observeAll`); `MachineRepository` — `observeMachinePhotos(): Flow<Map<Long, ByteArray>>`;
  реализация маппит список в map.
- `MachineListViewModel` объединяет `observeMachines()` и `observeMachinePhotos()` через
  `combine`; `MachineListUiState.Content` получает `photos: Map<Long, ByteArray>` (по умолчанию
  пустая карта, чтобы существующие вызовы и тесты оставались совместимыми).
- `MachineListScreen` в строке `MachineRow` показывает миниатюру 72 dp слева, если фото есть:
  декодирование через `rememberMachinePhotoBitmap(photo, 144)`, скругление 8 dp,
  `ContentScale.Crop`, `contentDescription` `cd_machine_photo` («Фото тренажёра %1$s»), `testTag`
  `machine_list_photo_<id>` на контейнере. Без фото блок не создаётся.
- Завершённая история и детали истории фото не получают. Принято решение R-107; ADR-041
  уточняет ADR-040 в части чтения фото списком, отдельная таблица `machine_photo` сохраняется.

### 7. Рекомендация веса в модальном окне

- `RecommendationBanner` внутри `ExerciseCard` удаляется; `ExerciseCard` больше не получает
  `recommendation` и колбэки применения/отклонения.
- `WorkoutSessionScreen` вычисляет активное упражнение по `focusedExerciseId` (fallback как у
  пейджера) и, если для него есть рекомендация и упражнение не завершено/не пропущено, сессия не
  завершена, показывает `AlertDialog` с `shape = MaterialTheme.shapes.extraLarge`:
  - заголовок — `session_recommendation_title` («Следующий максимальный вес»);
  - текст — существующие строки `session_recommendation_raise`/`session_recommendation_successes`
    для повышения или `session_recommendation_lower`/`session_recommendation_lower_reason` для
    снижения;
  - `confirmButton` — `PrimaryButton` «Применить» (`testTag("recommendation_apply")`), вызывает
    `onApplyRecommendation(exercise.exerciseId)`;
  - `dismissButton` — `TextAction` «Отклонить» (`testTag("recommendation_reject")`), вызывает
    `onRejectRecommendation(exercise.exerciseId, exercise.id)`;
  - `onDismissRequest` (вне окна/назад) запоминает `dismissedRecommendationExerciseId` и скрывает
    окно для этого упражнения без отклонения (серия не сбрасывается, R-48); смена упражнения
    снова проверяет рекомендацию для нового активного упражнения.
- Диалог показывается на уровне экрана, а не внутри страницы `HorizontalPager`, чтобы не
  открываться для соседних невидимых страниц.

### 8. Хронологический график веса тела

В `ProgressPeriod.kt` добавляется `ProgressPeriodFilter.bodyWeightChartPoints(entries)`:
разворачивает историю (она приходит «новые → старые») в порядок «старые → новые» и строит
`ChartPoint`. `BodyWeightTab` использует эту функцию для `WeightChart` и `ChartDates`, поэтому
рост веса идёт слева направо вверх, а даты подписываются от ранней к поздней; список истории и
последний вес не меняются. Для максимумов порядок `chartPoints` уже хронологический.

### 9. Тестирование

- JVM: `WorkoutListViewModelTest` — выбор следует за новой текущей после смены `isCurrent`, ручной
  выбор сохраняется; `MachineRepositoryImplTest.observeMachinePhotos`, `MachineListViewModelTest`
  — фото в `Content`; `ProgressPeriodFilterTest` — `bodyWeightChartPoints` для
  возрастающего/убывающего веса; обновить тесты конструкторов `SessionExerciseView` без
  `pastWeights`.
- Instrumented: `MachineListScreenTest` — миниатюра при наличии фото и отсутствие без фото;
  `WorkoutSessionScreenTest` — модальное окно рекомендации, кнопки, вызовы callback, отсутствие
  плашки/«Прошлых весов»; `ProgressScreenTest` — описание графика веса тела содержит даты от
  ранней к поздней; обновить `ExerciseListScreenTest`/`RuleListScreenTest`/
  `ExercisePickerScreenTest`/`WorkoutScreenTest`/`FontScale200Test`/`AccessibilityAuditTest` на
  новые кнопки; E2E — завершение тренировки и выбор новой текущей, фото в списке тренажёров.
- Проверки: `./gradlew test lintDebug compileDebugAndroidTestKotlin`, при эмуляторе
  `./gradlew connectedDebugAndroidTest`, `openspec validate 32-post-release-fixes --strict
  --no-interactive`, `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`.

## Risks / Trade-offs

- [Чтение фото списком] → отдельный запрос читает BLOB всех фото; для личного справочника
  количество тренажёров невелико, декодирование идёт вне главного потока с `inSampleSize`
  144 px. При росте справочника можно добавить отдельную таблицу миниатюр (вне этого change).
- [Прозрачный nav bar на API 24–28] → явный `SystemBarStyle.light(TRANSPARENT, TRANSPARENT)`
  сохраняет светлые системные иконки; на старых API контент под навигацией закрыт
  `AppBottomBar` с `windowInsetsPadding`. Ручная проверка API 24 остаётся за владельцем (R-100).
- [Скрытие нижней навигации при клавиатуре] → стандартное поведение; существующие поля и кнопки
  остаются доступны, `imePadding()` поднимает контент. Проверяется на устройстве/эмуляторе.
- [Модальное окно рекомендации] → не блокирует сценарий при закрытии вне кнопок: закрытие
  считается игнорированием без сброса серии; «Отклонить» по-прежнему сбрасывает серию.
- [Совместимость тестов] → удаление `pastWeights` затрагивает фейки и конструкторы; все
  обновления выполняются в одном change.
