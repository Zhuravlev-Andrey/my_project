# Tasks

## 1. Исправление формы тренажёра и IME

- [x] 1.1 В `ui/navigation/AppNavHost` добавить `machineFormToken`, увеличивать его при открытии существующего тренажёра и при нажатии «Создать тренажёр», передавать в `MachineDetailRoute` и использовать ключ `machine-$machineId-$formToken`. Проверка — регрессионный тест `AppNavHostTest` (создать тренажёр → назад → «Создать тренажёр» открывает пустую форму «Новый тренажёр»).
- [x] 1.2 В `ui/navigation/AppNavHost` применить `Modifier.imePadding()` к контейнеру контента внешнего `Scaffold`, чтобы прокручиваемые формы и поле ступени оставались видимыми над клавиатурой; при необходимости добавить прокрутку к активному полю в `MachineDetailScreen`. Проверка — `MachineDetailScreenTest`, ручная проверка ввода ступеней на эмуляторе/устройстве.

## 2. Тесты и проверки

- [x] 2.1 Дополнить `AppNavHostTest` сценариями повторного создания тренажёра и открытия существующего тренажёра после создания нового; при возможности добавить в `MachineDetailScreenTest` проверку видимости поля «Новая ступень, кг» при эмуляции IME-insets. Проверка — `./gradlew test lintDebug compileDebugAndroidTestKotlin`; при эмуляторе — `connectedDebugAndroidTest` целевых классов.
- [x] 2.2 Зафиксировать решение R-105 в `docs/product/decisions.md`, поднять `versionCode = 3`, `versionName = "1.0.2"` в `app/build.gradle.kts`, дополнить `docs/state/testing-report.md` результатами проверок и ручной проверки клавиатуры. Проверка — `openspec validate 30-fix-machine-form-creation-and-keyboard --strict --no-interactive`, `python3 scripts/check_docs.py`.

## 3. Завершение

- [x] 3.1 Обновить `docs/state/current.md` (мониторинг этапа 9 и срез, уложившись в 200 строк). Проверка — `python3 scripts/check_docs.py`.

## Workflow follow-up

- Заархивировать change `30-fix-machine-form-creation-and-keyboard` после проверки владельцем и синхронизировать спеку `catalog`.
