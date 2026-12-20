# Тексты интерфейса

Состояние: этап 3, утверждено владельцем 2026-12-07 (R-61), уточнено 2026-12-20 (R-72…R-81,
R-94, R-95, R-97, R-98).
Строки переносятся в
`app/src/main/res/values/strings.xml`; здесь — русские формулировки и правила.

## Общие правила

- Обращение к владельцу — без «вы» с большой буквы; нейтрально, без сленга.
- Кнопка называет действие: «Сохранить подход», а не «ОК».
- Ошибка объясняет, что исправить, и не обвиняет: «Введите вес больше 0».
- Числа: вес — до 0,5 кг, запятая или точка на вводе; в тексте — «62,5 кг». `[ПРЕДЛОЖЕНИЕ]`
- Время: `мм:сс`, отдых — «120 с» в настройках и «01:32» в таймере.
- Статусы: «Ниже цели», «В цели», «Выше цели»; не «BELOW/NORMAL/ABOVE» в интерфейсе.
- Название приложения — «Треня» (R-57).

## Навигация и заголовки

| Строка | Текст |
|---|---|
| `nav_today` | Тренировки |
| `nav_exercises` | Упражнения |
| `nav_machines` | Тренажёры |
| `nav_rules` | Правила |
| `menu_more` | Ещё |
| `title_progress` | Прогресс |
| `title_rules` | Правила прогрессии |
| `title_data` | Данные |

## Тренировки

| Строка | Текст |
|---|---|
| `today_next_workout` | Следующая тренировка |
| `today_last_done` | Последняя: %1$s |
| `today_start` | Начать тренировку |
| `today_continue` | Продолжить |
| `today_finish_unfinished` | Завершить |
| `today_unfinished_title` | Незавершённая тренировка |
| `today_unfinished_body` | Начата %1$s |
| `today_no_workouts_title` | Пока нет тренировок |
| `today_no_workouts_body` | Создайте тренировку и добавьте упражнения. |
| `today_create_workout` | Создать тренировку |
| `today_workout_empty` | В тренировке пока нет упражнений |
| `workout_add` | Добавить тренировку |
| `workout_rename` | Переименовать |
| `workout_delete` | Удалить |
| `workout_delete_confirm` | Удалить тренировку? Это действие нельзя отменить. |
| `workout_delete_used` | Нельзя удалить тренировку: по ней есть завершённые сессии. |
| `workout_make_current` | Сделать текущей |
| `program_current` | Текущая |
| `workout_reorder_hint` | Зажмите и перетащите, чтобы изменить порядок |
| `workout_open` | Открыть тренировку |
| `workout_name` | Название тренировки |
| `workout_exercises` | Упражнения |
| `workout_add_exercise` | Добавить упражнение |
| `workout_delete` | Удалить тренировку |
| `workout_pick_exercise` | Выбрать упражнение |
| `workout_create_exercise` | Создать новое упражнение |
| `workout_edit_exercise` | Редактировать упражнение |

## Справочники

| Строка | Текст |
|---|---|
| `machine_name` | Название |
| `machine_base_weight` | Базовый вес, кг |
| `machine_note` | Заметка |
| `machine_grid` | Сетка весов |
| `machine_add_step` | Добавить ступень |
| `machine_grid_empty` | Добавьте хотя бы одну ступень, иначе расчёт веса недоступен. |
| `machine_delete` | Удалить тренажёр |
| `exercise_picker_title` | Выбрать упражнение |
| `exercise_machine_label` | Тренажёр: %1$s |
| `exercise_rule_label` | Правило: %1$s |
| `exercise_no_rule_label` | Правило: без правила |
| `exercise_name` | Название |
| `exercise_machine` | Тренажёр |
| `exercise_rest` | Отдых, секунд |
| `exercise_rule` | Правило прогрессии |
| `exercise_rule_summary` | %1$d подхода · %2$d успеха · %3$s |
| `exercise_rule_empty` | Без правила: вес не прогрессирует. |
| `exercise_no_rule` | Без прогрессии |
| `exercise_delete` | Удалить упражнение |
| `delete_used` | Нельзя удалить: запись используется в тренировке или истории. |

## Тренировка

| Строка | Текст |
|---|---|
| `session_started` | Начата %1$s |
| `session_finish` | Завершить тренировку |
| `session_finish_title` | Завершить тренировку? |
| `session_finish_body` | Выполнено %1$d из %2$d упражнений. После завершения сессию нельзя изменить. |
| `session_finish_confirm` | Завершить |
| `session_cancel` | Отмена |
| `session_prev` | Прошлый раз: %1$s |
| `session_weight` | Вес, кг |
| `session_reps` | Повторы |
| `session_target` | Цель |
| `session_save_set` | Сохранить подход |
| `session_add_set` | Добавить подход |
| `session_finish_exercise` | Завершить упражнение |
| `session_next_exercise` | Перейти к следующему упражнению |
| `session_status` | Статус |
| `session_description` | Добавить описание к упражнению |
| `session_history_title` | История подходов |
| `session_history_empty` | Ещё нет выполненных подходов. |
| `session_start_weight_title` | Введите стартовый вес |
| `session_start_weight_body` | Для упражнения ещё нет максимума, поэтому вес нельзя рассчитать. |
| `session_skip` | Пропустить упражнение |
| `session_replace` | Заменить упражнение |
| `session_replaces` | Заменяет: %1$s |
| `session_replaced_by` | Заменено на: %1$s |
| `session_skipped` | Пропущено |
| `session_replace_hint` | Подходы будут взяты из правила заменяемого упражнения; максимум и история — у заменяющего. |
| `recommendation_title` | Следующий максимальный вес |
| `recommendation_up` | Следующий максимальный вес: %1$s кг вместо %2$s кг. |
| `recommendation_down` | Снизить максимальный вес до %1$s кг? |
| `recommendation_reason` | Успехов подряд: %1$d. |
| `recommendation_reason_down` | Обязательный подход не выполнен: %1$s из %2$s повторов. |
| `recommendation_apply` | Применить |
| `recommendation_reject` | Отклонить |
| `recommendation_applied` | Рекомендация применена: %1$s кг. |
| `recommendation_rejected` | Рекомендация отклонена, максимальный вес: %1$s кг. |

## Таймер

| Строка | Текст |
|---|---|
| `timer_title` | Отдых · %1$s |
| `timer_reset` | Сбросить |
| `timer_hide` | Скрыть |
| `timer_finished` | Отдых закончен |

## Вес тела

| Строка | Текст |
|---|---|
| `body_weight_title` | Вес тела |
| `body_weight_body` | Введите вес тела после тренировки. Он будет показан в прогрессе отдельно. |
| `body_weight_label` | Вес тела, кг |
| `body_weight_save` | Сохранить |
| `body_weight_skip` | Пропустить |
| `body_weight_saved` | Вес тела сохранён |

## Детали завершённой тренировки

| Строка | Текст |
|---|---|
| `history_details` | Детали тренировки |
| `history_read_only` | Только чтение · снимки на момент завершения |

## Прогресс и правила

| Строка | Текст |
|---|---|
| `progress_tab_maxima` | Максимумы |
| `progress_tab_body_weight` | Вес тела |
| `progress_period_label` | Период |
| `progress_period_30_days` | Последние 30 дней |
| `progress_period_all` | Весь период |
| `progress_period_empty` | За выбранный период записей нет. |
| `progress_exercise` | Упражнение |
| `progress_exercise_hint` | Выберите упражнение |
| `progress_current` | Текущий максимум: %1$s |
| `progress_no_data` | Нужно хотя бы одно завершённое упражнение. |
| `progress_history` | История максимумов |
| `progress_body_weight` | Вес тела |
| `progress_body_weight_last` | Последний: %1$s |
| `progress_body_weight_empty` | Вес тела пока не записан |
| `progress_none` | нет |
| `progress_weight_kg` | %1$s кг |
| `cd_progress_max_chart` | График максимума упражнения %1$s: %2$s — %3$s, текущий максимум %4$s |
| `cd_progress_body_weight_chart` | График веса тела (%1$s): %2$s — %3$s, последний вес %4$s |
| `rule_name` | Название правила |
| `rule_successes` | Успехов подряд |
| `rule_sets` | Подходы правила |
| `rule_add_set` | Добавить подход |
| `rule_percent` | Процент |
| `rule_reps` | Повторы |
| `rule_reps_hint` | Число повторов |
| `rule_role_required` | Обязательный |
| `rule_role_calc` | Расчётный |
| `rule_calc_hint` | Расчётный подход определяет успех и следующий максимальный вес; обычно это самый тяжёлый подход. |
| `rule_success_hint` | Успех — все повторы расчётного подхода. После выполнения всех повторов указанного количества успехов шаг будет увеличиваться. |
| `rule_grid_hint` | Шаги вверх и вниз берутся из сетки весов тренажёра. При провале обязательного подхода вес снижается на одну ступень. |
| `rule_calc_required` | Отметьте ровно один расчётный подход. |
| `rule_delete` | Удалить правило |
| `rule_used` | Нельзя удалить: правило назначено упражнению. |

## Данные

| Строка | Текст |
|---|---|
| `data_local_only` | Все данные хранятся на устройстве. |
| `data_backup_title` | Резервная копия |
| `data_backup_description` | Сохраните данные в JSON-файл или восстановите из него. Файл выбираете вы. |
| `data_export` | Экспортировать данные |
| `data_import` | Импортировать данные |
| `data_import_confirm_title` | Импортировать данные? |
| `data_import_confirm_text` | Текущие данные будут полностью заменены данными из файла (записей: %1$d). Это действие нельзя отменить. |
| `data_actions_title` | Очистка данных |
| `data_clear_completed` | Очистить завершённые тренировки |
| `data_clear_completed_confirm_title` | Очистить завершённые тренировки? |
| `data_clear_completed_confirm_text` | Будут удалены все завершённые тренировки (количество: %1$d). Максимумы упражнений, вес тела и незавершённая тренировка сохранятся. Это действие нельзя отменить. |
| `data_clear_body_weight` | Очистить вес тела |
| `data_clear_body_weight_confirm_title` | Очистить вес тела? |
| `data_clear_body_weight_confirm_text` | Все записи веса тела будут удалены. Тренировки и максимумы упражнений сохранятся. Это действие нельзя отменить. |
| `data_reset_progress` | Сбросить прогресс |
| `data_reset_progress_confirm_title` | Сбросить прогресс? |
| `data_reset_progress_confirm_text` | Все максимальные веса упражнений будут удалены, рекомендации пересчитаются заново. Завершённые тренировки и вес тела сохранятся. Это действие нельзя отменить. |
| `completed_workout_delete_title` | Удалить тренировку? |
| `completed_workout_delete_text` | Завершённая тренировка будет удалена. Максимумы упражнений и вес тела сохранятся. Это действие нельзя отменить. |
| `action_clear` | Очистить |
| `action_reset` | Сбросить |
| `action_import` | Импортировать |

## Ошибки и подсказки

| Строка | Текст |
|---|---|
| `error_required` | Заполните поле. |
| `error_weight_positive` | Введите вес больше 0. |
| `error_weight_step` | Вес должен быть кратен 0,5 кг. |
| `error_reps_range` | Повторы должны быть от 1 до 100. |
| `error_reps_order` | Минимум повторов не больше максимума. |
| `error_percent_range` | Процент должен быть от 0 до 100. |
| `error_duplicate_step` | Такая ступень уже есть. |
| `error_order` | Минимум повторов не больше максимума. |
| `error_rest` | Отдых должен быть от 0 до 600 секунд. |
| `error_start_weight` | Введите стартовый вес больше 0. |

## Доступность

| Строка | Текст |
|---|---|
| `cd_back` | Назад |
| `cd_more` | Дополнительные действия |
| `cd_edit` | Редактировать |
| `cd_add` | Добавить |
| `cd_add_exercise` | Добавить упражнение «%1$s» |
| `cd_delete_weight_step` | Удалить ступень %1$d |
| `cd_completed_workout_menu` | Меню тренировки %1$s |
| `cd_delete` | Удалить |
| `cd_status_below` | Ниже цели |
| `cd_status_normal` | В цели |
| `cd_status_above` | Выше цели |
| `cd_timer` | Таймер отдыха, осталось %1$s |
| `cd_chart` | График прогресса: %1$s, %2$s |
| `cd_set_saved` | Подход сохранён |
| `cd_open_workout` | Открыть тренировку |
| `cd_reorder` | Зажмите и перетащите для изменения порядка |

## Связанные документы

- Дизайн-система: `docs/ux/design-system.md`
- Экраны: `docs/ux/screens.md`
- Потоки: `docs/ux/flows.md`
- Глоссарий: `docs/product/glossary.md`
