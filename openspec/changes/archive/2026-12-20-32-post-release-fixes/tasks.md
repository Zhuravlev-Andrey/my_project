# Tasks

## 1. Ввод текста и edge-to-edge

- [x] 1.1 Добавить `KeyboardCapitalization.Sentences` во все редактируемые текстовые поля форм и диалогов (`ExerciseDetailScreen`, `MachineDetailScreen`, `RuleDetailScreen`, `WorkoutDetailScreen`, `WorkoutListScreen`, `WorkoutSessionScreen`), не меняя числовые поля и read-only селекторы. Проверка — `./gradlew compileDebugKotlin`, `check_ui_strings.py`.
- [x] 1.2 Исправить edge-to-edge и отступы: прозрачные системные бары в `MainActivity`, корневой `Scaffold` с нулевыми `contentWindowInsets`, поглощение системных insets и скрытие нижней навигации при открытой клавиатуре в `AppNavHost`. Проверка — `./gradlew test lintDebug compileDebugAndroidTestKotlin`, ручная проверка на устройстве владельцем.

## 2. Кнопки создания и выбор тренировки

- [x] 2.1 Заменить перекрывающие FAB на полноширинные кнопки внизу (`bottomBar`) в `MachineListScreen`, `ExerciseListScreen`, `RuleListScreen`, `ExercisePickerScreen`, `WorkoutListScreen`; круглую FAB «+» рядом с чипами и `workout_create_fab` сохранить. Проверка — обновить/добавить UI-тесты `MachineListScreenTest`, `ExerciseListScreenTest`, `RuleListScreenTest`, `ExercisePickerScreenTest`, `WorkoutScreenTest`.
- [x] 2.2 В `WorkoutListViewModel` переводить выбор на новую текущую тренировку при изменении `isCurrent`, сохраняя ручной выбор при неизменной текущей и обрабатывая исчезновение выбранной. Проверка — `./gradlew test --tests "*WorkoutListViewModelTest*"`.

## 3. Прошлые веса, фото в списке и модальная рекомендация

- [x] 3.1 Удалить «Прошлые веса» из `WorkoutSessionScreen`, `SessionExerciseView`, `WorkoutRepositoryImpl`, `WorkoutDao.getPastWeights`, `FakeWorkoutDao`, строку `session_past_weights` и связанные тесты; обновить конструкторы в тестах/превью. Проверка — `./gradlew test compileDebugAndroidTestKotlin`, обновлённый `WorkoutSessionScreenTest`.
- [x] 3.2 Добавить фото в список тренажёров: `MachineDao.observeAllPhotos`, `MachineRepository.observeMachinePhotos`, `MachineRepositoryImpl`, `MachineListUiState.Content.photos`, `MachineListViewModel` combine, миниатюра в `MachineListScreen` через `rememberMachinePhotoBitmap`; обновить фейки репозитория. Проверка — `./gradlew test --tests "*MachineRepositoryImplTest*" --tests "*MachineListViewModelTest*"`, обновлённый `MachineListScreenTest`.
- [x] 3.3 Заменить плашку рекомендации модальным диалогом в `WorkoutSessionScreen` с заголовком «Следующий максимальный вес», primary «Применить» и text «Отклонить»; закрытие вне кнопок скрывает без отклонения; убрать `RecommendationBanner` из `ExerciseCard`; добавить строку `session_recommendation_title` в `strings.xml`. Проверка — `WorkoutSessionScreenTest`, `check_ui_strings.py`.

## 4. График веса тела

- [x] 4.1 Добавить хронологический порядок точек графика веса тела (`ProgressPeriodFilter.bodyWeightChartPoints`), использовать его в `BodyWeightTab` для графика и дат, не меняя порядок списка истории. Проверка — `ProgressPeriodFilterTest` (возрастающий и убывающий вес), `ProgressScreenTest` (даты в описании графика).

## 5. Тесты, документация и решение

- [x] 5.1 Дополнить/обновить instrumented- и E2E-тесты: фото в списке тренажёров, кнопки создания, модальная рекомендация, отсутствие прошлых весов, выбор новой текущей после завершения сессии, a11y/font-scale тесты. Проверка — `./gradlew test lintDebug compileDebugAndroidTestKotlin`, при эмуляторе `./gradlew connectedDebugAndroidTest`.
- [x] 5.2 Обновить `docs/ux/screens.md`, `docs/ux/design-system.md`, `docs/ux/texts.md`, `docs/ux/flows.md`; `docs/architecture/data-model.md`, `docs/architecture/overview.md` при необходимости; создать `docs/architecture/adr/ADR-041-machine-photo-list.md`, обновить статус/ссылку ADR-040 и реестр `docs/architecture/adr/README.md`; добавить решение `R-107` в `docs/product/decisions.md` и пометки к затронутым R; уточнить `docs/product/user-stories.md` (US-07) и `docs/product/vision.md` при противоречии. Проверка — `python3 scripts/check_docs.py`.
- [x] 5.3 Зафиксировать результаты проверок в `docs/state/testing-report.md` и обновить `docs/state/current.md` (срез и активные change-и, до 200 строк). Проверка — `python3 scripts/check_docs.py`, `openspec validate 32-post-release-fixes --strict --no-interactive`.
- [x] 5.4 Обновить `docs/state/conflicts.md`: при выявленных расхождениях записать C-NN; проверить, что открытых расхождений нет или они закрыты. Проверка — `python3 scripts/check_docs.py`.

## Workflow follow-up

- Заархивировать change `32-post-release-fixes` после проверки и синхронизировать спеки `catalog`, `navigation`, `program`, `workout`, `progression`, `app-quality`.
