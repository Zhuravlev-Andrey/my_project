# Tasks

## 1. Вкладка «Тренировки» и перестановка

- [ ] 1.1 Согласовать с владельцем один из вариантов цвета старта из `design.md`, добавить семантические токены `start`/`onStart` в `ui/theme/Color.kt` и `LightColorScheme`, кнопку старта высотой 56 dp (в `ui/components/Buttons.kt`), обновить `ThemeContrastTest`. Проверка — `./gradlew test --tests "*ThemeContrastTest*"`, `check_ui_strings.py`.
- [ ] 1.2 Перестроить `WorkoutListScreen`: в `bottomBar` акцентная кнопка «Начать тренировку» (или «Продолжить «<имя>»» при открытой сессии), вторичная кнопка «Добавить упражнение» — над списком упражнений на месте прежней кнопки старта; обновить `WorkoutScreenTest` и проходящие через экран E2E-тесты. Проверка — `./gradlew test compileDebugAndroidTestKotlin`, целевые UI-тесты.
- [ ] 1.3 Добавить `res/drawable/ic_drag_indicator.xml`, ручку `drag_indicator` у выбранного чипа тренировки, горизонтальную перестановку чипов долгим нажатием (`moveWorkout`) и действия TalkBack «Переместить левее/правее»; текстовую подсказку не добавлять. Проверка — обновить/добавить тесты `WorkoutScreenTest` (перестановка, ручка, TalkBack-действия).
- [ ] 1.4 Добавить видимую ручку `drag_indicator` слева в карточках упражнений состава тренировки и визуальное выделение карточки при перетаскивании (тень/подъём), сохранив перетаскивание за ручку и долгим нажатием; текстовую подсказку не добавлять. Проверка — `WorkoutScreenTest`: ручка видна, порядок меняется, подсказки нет.

## 2. Карточка упражнения в сессии

- [ ] 2.1 Добавить `machineName` в `SessionExerciseView` и заполнить его в `WorkoutRepositoryImpl.buildExerciseView`; в `WorkoutSessionScreen` показывать `Тренажёр: <название>` под названием упражнения (и с фото, и без). Обновить конструкторы в тестах/превью/фейках. Проверка — `./gradlew test compileDebugAndroidTestKotlin`, обновлённые тесты сессии.
- [ ] 2.2 Сделать блок максимального веса компактным: при наличии максимума — строка `Максимальный вес: <значение> кг` и действие «Изменить»; при вводе/редактировании — поле «Макс. вес, кг» и кнопки «Отмена»/«Сохранить» под полем всегда (убрать ветку переноса по `fontScale`). Обновить строки `strings.xml`, `WorkoutSessionScreenTest`, `FontScale200Test`, `WorkoutCycleE2ETest`, превью. Проверка — `./gradlew test compileDebugAndroidTestKotlin`, `check_ui_strings.py`.
- [ ] 2.3 Добавить неблокирующее сообщение о статусе завершённого/пропущенного упражнения при автопереходе (событие из `WorkoutSessionViewModel` + `Snackbar` с текстом из строковых ресурсов `status_*` и новой строки формата); статус на карточке сохраняется. Проверка — `WorkoutSessionViewModelTest`/`WorkoutSessionScreenTest` на сообщение после завершения и пропуска, отсутствие задержки перехода.

## 3. Документация, решения и проверки

- [ ] 3.1 Обновить `docs/ux/screens.md` (SC-01/SC-07/SC-10/SC-09), `docs/ux/design-system.md` (акцентная кнопка старта, ручка `drag_indicator`, компактный максимум), `docs/ux/texts.md` (новые/изменённые строки), `docs/product/decisions.md` (новое `R-NN`, уточняющее `R-77`, `R-95`, `R-107`), `docs/state/conflicts.md` (зафиксировать расхождение R-77/чипов и R-107/кнопок, закрыть после синхронизации). Проверка — `python3 scripts/check_docs.py`.
- [ ] 3.2 Обновить `docs/state/current.md` (срез и активные changes, до 200 строк). Проверка — `python3 scripts/check_docs.py`, `openspec validate 36-workout-screen-polish --strict --no-interactive`.

## Workflow follow-up

- Заархивировать change `36-workout-screen-polish` и синхронизировать спеки `program`, `workout`, `app-quality` после проверки владельцем.
