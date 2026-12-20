# Tasks

## 1. Подготовка и решения

- [x] 1.1 Согласовать открытые вопросы change 25 (ручной TalkBack/API 24, previews/скриншот-тесты); проверка — ответы зафиксированы в proposal/design или приняты рекомендуемые значения.

## 2. Числительные и строковые ресурсы

- [x] 2.1 Добавить `plurals` для подходов, повторов, упражнений и дней и применить в сводке правила, списке правил, счётчиках тренировки и истории; проверка — юнит-тесты/UI-тесты проверяют формы 1/2/5 и 11/21.
- [x] 2.2 Перенести оставшиеся строки `ui/program`, `ui/catalog`, `ui/workout` в `strings.xml` и заменить на `stringResource`; обновить соответствующие UI-тесты; проверка — `./gradlew test` и `compileDebugAndroidTestKotlin` зелёные.
- [x] 2.3 Перенести оставшиеся строки `ui/progression`, `ui/progress`, `ui/history`, `ui/more` в `strings.xml`; обновить UI-тесты; проверка — `./gradlew test` и `compileDebugAndroidTestKotlin` зелёные.
- [x] 2.4 Перенести строки `AppNavHost`, диалогов, ошибок и `contentDescription` в `strings.xml`; проверить, что новые строки из changes `19`–`24` также в ресурсах; проверка — поиск литералов в `ui/` не находит пользовательских строк вне allowlist.

## 3. Проверки качества

- [x] 3.1 Расширить `FontScale200Test` сценариями нижней навигации, строк кнопок, карточки упражнения и сетки весов; проверка — тест проходит.
- [x] 3.2 Расширить `AccessibilityAuditTest` проверкой `contentDescription` кнопок-иконок и декоративных иконок, а `ThemeContrastTest` — новыми цветовыми парами при необходимости; проверка — тесты зелёные.
- [x] 3.3 Добавить автоматическую проверку отсутствия новых hardcoded-строк (`scripts/check_ui_strings.py` или тест) с allowlist и подключить к существующей проверке/хуку; проверка — скрипт/тест проходит на текущем коде и падает на новом `Text("...")`.
- [x] 3.4 Обновить матрицу ручной проверки в `docs/state/testing-report.md` (TalkBack и API 24 — отложенная ручная проверка владельца по R-100); проверка — `python3 scripts/check_docs.py` зелёный.
- [x] 3.5 Добавить Compose previews новых и изменённых компонентов (навигация, кнопки, карточка упражнения, сетка весов); проверка — `compileDebugKotlin` зелёный, previews открываются в Android Studio.

## 4. Документация и завершение

- [x] 4.1 Обновить `docs/ux/texts.md`, дельту `app-quality`, при необходимости правило в `docs/README.md`/`AGENTS.md`; выполнить `./gradlew test lintDebug`, `openspec validate 25-ui-strings-and-quality --strict --no-interactive`, `python3 scripts/check_docs.py`; проверка — все команды зелёные.
- [x] 4.2 Обновить `docs/state/current.md`; проверка — `python3 scripts/check_docs.py` зелёный.
