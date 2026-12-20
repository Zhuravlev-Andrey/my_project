# Реестр расхождений и противоречий

Здесь фиксируются расхождения между источниками проекта: документ против документа, решение
против правила, правило против практики, документ против спеки или кода. Спор о выборе без
расхождения источников — это открытый вопрос `Q-NN` в `docs/state/open-questions.md`.

Регламент работы — в `docs/methodology.md`, раздел «Противоречие и превращение его в правило».

## Правила ведения

1. Обнаруженное противоречие не разрешается молча: сначала запись `C-NN` в этот файл.
2. Новые номера добавляются в конец; номер не переиспользуется и не меняется.
3. Итоговая запись не удаляется и не переписывается: меняется только статус, при закрытии
   добавляются ссылки на решение и правило.
4. Статусы: `открыто` — зафиксировано, анализ не завершён; `ждёт решения` — нужно решение
   владельца, при необходимости связано с `Q-NN`; `решено` — решение есть (`R-NN`), идёт
   синхронизация источников; `закрыто` — источники синхронизированы, правило/проверка созданы
   или явно решено, что правило не нужно.
5. Если противоречие требует решения владельца, оно связывается с `Q-NN`; после ответа
   фиксируется `R-NN` в `docs/product/decisions.md` с пометкой «Заменяет/Уточняет R-MM».
6. Если проблема системная или повторилась, она превращается в правило: поведение —
   `openspec/specs/`, архитектура — ADR, процесс — `AGENTS.md`/`docs/README.md`/
   `openspec/config.yaml`/`docs/methodology.md`, проверяемое ограничение — тест, скрипт, хук или
   CI. Ссылка на правило обязательна в колонке «Итог и правило».

## Реестр

| C | Дата | Статус | Расхождение | Итог и правило | Ссылки |
|---|---|---|---|---|---|
| C-12 | 2026-12-18 | закрыто | В `docs/architecture/tech-context.md` смешивались Gradle daemon toolchain JDK 25 и Java source/target 11 («Java 11»). | `tech-context.md` уточнён: это разные параметры; запись перенесена в реестр при его введении. | `docs/architecture/tech-context.md` |
| C-13 | 2026-12-18 | закрыто | `AGENTS.md` и корневой `README.md` называли текущим этап 8, тогда как `roadmap.md` и `current.md` — этап 9 «Запуск» (`in progress`). | Актуализированы `AGENTS.md` и `README.md` на этап 9; добавлена автоматическая проверка согласованности текущего этапа в `scripts/check_docs.py` (CI). | `AGENTS.md`, `README.md`, `docs/state/roadmap.md`, `docs/state/current.md`, `scripts/check_docs.py` |
| C-14 | 2026-12-18 | закрыто | `docs/architecture/overview.md` описывал состояние walking skeleton (Room v1, только каталог, навигация-заглушка), а `docs/state/open-questions.md` содержал закрытый раздел «Не блокирует MVP» как открытый. Фактически Room v6, MVP и релиз 1.0 реализованы, этапы 3–4 закрыты. | `overview.md` приведён к текущему состоянию (Room v6, слои, навигация, релиз); дублирующие сценарии заменены ссылкой на `openspec/specs/`; `open-questions.md` очищен до открытых вопросов; добавлено правило «поведение — только в спеках». | `docs/architecture/overview.md`, `docs/state/open-questions.md`, `docs/README.md` |
| C-15 | 2026-12-18 | закрыто | ADR-019, ADR-020, ADR-022, ADR-024, ADR-027, ADR-028 в реестре и файлах имели статус «предложено», хотя соответствующие изменения реализованы, а change-и заархивированы; правило смены статуса после реализации не применялось. | Статусы переведены в «принято» с пометками об уточнениях/заменах (ADR-024 — заменён ADR-037 в части запрета удаления тренировки с историей); реестр обновлён. Правило закреплено в `docs/README.md` (ADR `предложено` → `принято` после реализации) и в чек-листе. | `docs/architecture/adr/`, `docs/architecture/adr/README.md`, `docs/README.md` |
| C-16 | 2026-12-18 | закрыто | `prompt-migration.md` выглядел действующей инструкцией и содержал правило «не разрешай противоречия сам», которого не было в активных правилах; процесс фиксации расхождений не был описан. | Файл помечен историческим; в `AGENTS.md` и `docs/README.md` добавлено правило фиксации `C-NN` и регламент в новом `docs/state/conflicts.md`; создана карта `docs/methodology.md`. | `prompt-migration.md`, `AGENTS.md`, `docs/README.md`, `docs/state/conflicts.md`, `docs/methodology.md` |
| C-17 | 2026-12-18 | закрыто | `docs/state/current.md` разросся до журнала хронологии change-ов (~420 строк), тогда как `openspec/config.yaml` требует «срез, а не журнал»; историю изменений дублирует `openspec/changes/archive/`. | `current.md` сокращён до среза (этап, активные changes, фокус, состав, известные проблемы, мониторинг, следующие шаги); подробная история остаётся в `openspec/changes/archive/` и `docs/product/decisions.md`. Правило «current — только срез, история — в archive/decisions» закреплено в `AGENTS.md`, `docs/README.md`, `docs/methodology.md`, `openspec/config.yaml`, `docs/state/roadmap.md`; `scripts/check_docs.py` проверяет предел 200 строк для `current.md`. | `docs/state/current.md`, `AGENTS.md`, `docs/README.md`, `docs/methodology.md`, `openspec/config.yaml`, `docs/state/roadmap.md`, `scripts/check_docs.py` |
| C-18 | 2026-12-18 | закрыто | `docs/state/open-questions.md` содержал раздел «Не блокирует MVP (этапы 3–4)» с уже закрытыми пунктами, что нарушало правило «только открытые вопросы». | Раздел удалён; закрытые вопросы отсылают к `docs/product/decisions.md`; правило «в `open-questions.md` только открытые `Q-NN`» подтверждено в `docs/README.md`. | `docs/state/open-questions.md`, `docs/README.md` |
| C-19 | 2026-12-19 | закрыто | Правила методологии дублировались в `AGENTS.md`, `docs/README.md`, `docs/methodology.md`, `openspec/config.yaml` и `roadmap.md`; часть из них была привязана к продукту/этапу, а волатильные статусы попадали в постоянные файлы и устаревали. | `docs/methodology.md` стал единым универсальным регламентом (принципы, роли, приоритет источников, жизненный цикл правил, противоречия, change-цикл, шаблон для других продуктов); `docs/README.md` сокращён до индекса; `AGENTS.md`, `openspec/config.yaml`, `roadmap.md` и `overview.md` очищены от дублей и волатильных сведений; `scripts/check_docs.py` расширен и подключён к pre-commit; исторические `Ход:` удалены из `roadmap.md` (история — в архиве и решениях). | `docs/methodology.md`, `docs/README.md`, `AGENTS.md`, `openspec/config.yaml`, `docs/state/roadmap.md`, `docs/architecture/overview.md`, `scripts/check_docs.py`, `.githooks/pre-commit` |
| C-20 | 2026-12-20 | закрыто | `docs/ux/design-system.md` требовал минимальный размер текста 12 sp, но утверждённая типографика (R-92, `Type.kt`) задаёт `labelSmall` 11 sp для нижней навигации; HIG допускает минимум 11 pt. | Уточнено: обычный текст — не меньше 12 sp; подписи нижней навигации `labelSmall` и осей графика — не меньше 11 sp; HIG-аудит change 26 подтвердил соответствие. | `docs/ux/design-system.md`, `app/src/main/java/com/example/myapplication/ui/theme/Type.kt` |
| C-21 | 2026-12-20 | закрыто | `docs/ux/screens.md` (SC-14) перечисляла кнопку «Завершить» в напоминании о незавершённой сессии, тогда как `WorkoutListScreen` показывал «Продолжить» и «Удалить» и не давал закрыть диалог. | SC-14 приведена к фактическому UI: «Продолжить», «Удалить», «Позже»; в change 26 добавлено явное закрытие «Позже»/вне окна/назад (R-102). | `docs/ux/screens.md`, `app/src/main/java/com/example/myapplication/ui/program/WorkoutListScreen.kt` |
| C-22 | 2026-12-20 | закрыто | `openspec/specs/workout/spec.md` и UX-документы требовали ручное завершение и блок «Завершить тренировку» после всех упражнений, но UI не показывал действие завершения, вручную завершить пустую сессию было нельзя, а последнее упражнение завершало сессию автоматически; спека `program` сохраняла незавершённую сессию после удаления тренировки, и кнопка «Продолжить» оставалась. | Change `28-fix-session-lifecycle-and-ruleless-sets` (R-103): добавлено ручное завершение, исправлены старт/продолжение/удаление сессий, спека `workout` и `program` синхронизированы в change; добавлены JVM-, UI- и E2E-тесты. | `openspec/changes/28-fix-session-lifecycle-and-ruleless-sets/`, `docs/product/decisions.md` (R-103) |
| C-23 | 2026-12-20 | закрыто | R-88 и спеки `catalog`, `navigation`, `program`, `progression` требовали Extended FAB «Создать ...» и «Добавить упражнение», перекрывающий списки; владелец после релиза 1.1.0 запросил полноширинные кнопки внизу без перекрытия. | Решение R-107: кнопки с подписями переведены в полноширинные внизу (`bottomBar`), круглая FAB «+» у чипов сохранена; спеки, UX-документы и тесты обновлены. | `docs/product/decisions.md` (R-107), `openspec/specs/catalog/spec.md`, `navigation/spec.md`, `program/spec.md`, `progression/spec.md`, `docs/ux/screens.md`, `docs/ux/design-system.md` |
| C-24 | 2026-12-20 | закрыто | R-104, ADR-040, спека `catalog` и дизайн-система исключали фото из списка тренажёров, а владелец запросил показывать фото в списке. | Решение R-107 и ADR-041: отдельный запрос `observeAllPhotos`/`observeMachinePhotos`, миниатюра в строке списка; `observeAll` и `machine_photo` сохранены, история без фото; спека, ADR и документация синхронизированы. | `docs/product/decisions.md` (R-107), `docs/architecture/adr/ADR-041-machine-photo-list.md`, `openspec/specs/catalog/spec.md`, `docs/ux/design-system.md` |
| C-25 | 2026-12-20 | закрыто | R-64/R-71/R-76, дизайн-система и `screens.md` описывали рекомендацию плашкой в карточке; US-07 и `vision.md` упоминали прошлые веса в сессии, а владелец запросил модальное окно рекомендации и удаление прошлых весов. | Решение R-107: рекомендация — модальное окно с primary «Применить» и text «Отклонить», закрытие вне кнопок не отклоняет; прошлые веса удалены из сессии, US-07 и `vision.md` уточнены; спеки `progression` и `workout`, UX-документы и тесты обновлены. | `docs/product/decisions.md` (R-107), `openspec/specs/progression/spec.md`, `workout/spec.md`, `docs/ux/screens.md`, `docs/ux/design-system.md`, `docs/product/user-stories.md`, `docs/product/vision.md` |

## Связанные документы

- Регламент: `docs/methodology.md`
- Правила документации: `docs/README.md`
- Решения владельца: `docs/product/decisions.md`
- Открытые вопросы: `docs/state/open-questions.md`
