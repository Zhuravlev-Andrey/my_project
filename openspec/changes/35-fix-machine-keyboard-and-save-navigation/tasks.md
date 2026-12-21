# Tasks

## 1. Клавиатура в форме тренажёра

- [ ] 1.1 В `ui/catalog/MachineDetailScreen.kt` убрать кастомный `bringIntoViewOnIme()`/`BringIntoViewRequester`, добавить `Modifier.imeNestedScroll()` на прокручиваемую форму и оставить `imePadding()` корня в `AppNavHost`; блок «Сетка весов» не переносить. Проверка — `./gradlew compileDebugKotlin`, `MachineDetailScreenTest` (ввод и сохранение ступени), ручная проверка на реальном устройстве: активное поле ступени и кнопка удаления/добавления видны над клавиатурой.
- [ ] 1.2 Усилить проверку повторяющегося клавиатурного дефекта: добавить инструментальную/Compose-проверку видимости активного поля при IME-инсетах, если тестовый harness это поддерживает, иначе зафиксировать обязательную ручную проверку на устройстве в `docs/state/testing-report.md` и запись `C-NN` в `docs/state/conflicts.md`. Проверка — `./gradlew compileDebugAndroidTestKotlin`, запись в отчёте/реестре.

## 2. Возврат после сохранения форм

- [ ] 2.1 В `MachineDetailViewModel` добавить событие `Saved` только для сохранения существующего тренажёра (`currentId != 0L`); сохранение нового по-прежнему остаётся на форме в режиме редактирования. В `AppNavHost` обработать `Saved` → возврат в список тренажёров. Проверка — обновить `AppNavHostTest`: новый тренажёр остаётся на форме, после добавления ступени и повторного «Сохранить» открыт список; редактирование существующего возвращает в список.
- [ ] 2.2 В `AppNavHost.onSaved` для упражнения добавить возврат на `exerciseDetailReturn` для веток `EXERCISES` и `WORKOUTS`, сохранив добавление в тренировку (`pendingWorkoutId`) и возврат в пикер/сессию. Проверка — `AppNavHostTest`: создание/редактирование из «Упражнений» возвращает в список; редактирование из состава тренировки возвращает на «Тренировки»; сценарии пикера и сессии не меняются.
- [ ] 2.3 Зафиксировать тестами возврат в список правил после создания и редактирования правила (сценарии `AppNavHostTest`). Проверка — `./gradlew compileDebugAndroidTestKotlin`, прохождение соответствующего теста.

## 3. Документация, решение и срез

- [ ] 3.1 Обновить `docs/product/decisions.md` (новое `R-NN`, уточняющее `R-105` и фиксирующее возврат форм), `docs/ux/screens.md` (SC-03/SC-05/SC-19/SC-20/SC-07 при необходимости), `docs/state/conflicts.md` (новый `C-NN` по повторному дефекту клавиатуры и его закрытие). Проверка — `python3 scripts/check_docs.py`.
- [ ] 3.2 Обновить `docs/state/current.md` (срез и активные changes, до 200 строк). Проверка — `python3 scripts/check_docs.py`, `openspec validate 35-fix-machine-keyboard-and-save-navigation --strict --no-interactive`.

## Workflow follow-up

- Заархивировать change `35-fix-machine-keyboard-and-save-navigation` и синхронизировать спеки `catalog`, `program`, `progression` после проверки владельцем.
