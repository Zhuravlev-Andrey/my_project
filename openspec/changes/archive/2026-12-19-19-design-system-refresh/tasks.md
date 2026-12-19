# Tasks

## 1. Подготовка и решения

- [x] 1.1 Согласовать открытые вопросы change 19 (иконки вкладок/«Ещё», поведение подписей на 150–200 %, сохранение testTag); проверка — ответы зафиксированы в proposal/design: иконки `exercise`, `self_improvement`, `construction`, `calculate`, `more_horiz`, `monitoring`, `task_alt`, `database`; мягкий перенос в две строки; testTag сохраняются.

## 2. Палитра и тема

- [x] 2.1 Заменить светлую палитру в `ui/theme/Color.kt` и `Theme.kt` на сине-стальную с полным набором ролей и нейтральными семантическими статусами; проверка — `./gradlew test --tests "*ThemeContrastTest*"` зелёный.
- [x] 2.2 Расширить `ThemeContrastTest` Проверками всех новых ролей и статусов (`BELOW`, `NORMAL`, `ABOVE`, `SKIPPED`, `COMPLETED`), включая пары контейнер/контент; проверка — тест проходит с порогом 4,5:1.
- [x] 2.3 Обновить `docs/ux/design-system.md` (таблица цветов, семантические статусы, семантические токены для будущей тёмной темы без её включения) и решение в `docs/product/decisions.md`; проверка — `python3 scripts/check_docs.py` зелёный.

## 3. Иконки и навигация

- [x] 3.1 Добавить векторные иконки Material Symbols для вкладок (`exercise`, `self_improvement`, `construction`, `calculate`, `more_horiz`), действий и статусов; заменить буквенные заглушки в `AppNavHost.kt` на `Icon` 24 dp и компактные подписи `labelSmall`; проверка — `openspec/specs/navigation`-сценарии покрыты UI-тестом навигации.
- [x] 3.2 Перевести `MoreScreen.kt` на строки списка с ведущими иконками (`monitoring`, `task_alt`, `database`), вторичными подписями и `chevron_right`; проверка — UI-тест `MoreScreen`/`AppNavHostTest` подтверждает переходы в «Прогресс», «Завершённые тренировки» и «Данные».
- [x] 3.3 Добавить UI-тест на отсутствие переноса подписей вкладок внутри слова при масштабе 100 % на ширине 360 dp и тест `FontScale200Test` для навигации (подписи видимы, мягкий перенос не более чем в две строки); проверка — тесты проходят.

## 4. Общие компоненты

- [x] 4.1 Создать `ui/components/` с `PrimaryButton`, `SecondaryButton`, `TextAction`, `DestructiveButton`, `IconAction`, `AddFab` (`CircleShape`, иконка `add`), `AppTopBar` (`arrow_back`), `ConfirmDialog` и `StatusBadge`; проверка — `./gradlew compileDebugKotlin` успешен.
- [x] 4.2 Перевести `WorkoutListScreen.kt` на круглый `AddFab` с `contentDescription = "Создать тренировку"` и заменить текстовые `+`/`⋯`/`●` в интерактивных элементах на иконки; проверка — UI-тест формы FAB и наличия иконок проходит.
- [x] 4.3 Заменить приватный `ExerciseStatusChip` и текстовые статусы в `ExerciseHistorySection.kt` и `HistorySessionScreen.kt` на общий `StatusBadge` с иконкой, текстом и семантическим фоном; проверка — UI-тесты статусов в карточке, истории и деталях завершённой тренировки проходят.
- [x] 4.4 Перевести диалоги подтверждения на `ConfirmDialog`: destructive-кнопка не primary, «Отмена» рядом, цель касания 48 dp; проверка — UI-тест диалога удаления проверяет роли кнопок и размеры.

## 5. Завершение

- [x] 5.1 Обновить `openspec/specs/app-quality/spec.md` и `openspec/specs/navigation/spec.md` дельтами change, `docs/ux/design-system.md`; выполнить `./gradlew test lintDebug`, `openspec validate 19-design-system-refresh --strict --no-interactive`, `python3 scripts/check_docs.py`; проверка — все команды зелёные, существующие `testTag` и семантика UI-тестов сохранены.
- [x] 5.2 Обновить `docs/state/current.md` (активные changes и срез); проверка — `python3 scripts/check_docs.py` зелёный.
