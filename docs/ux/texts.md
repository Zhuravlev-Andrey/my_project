# Тексты интерфейса

Состояние: этап 3, утверждено владельцем 2026-12-07 (R-61), уточнено 2026-12-20 (R-72…R-81,
R-94, R-95, R-97, R-98, R-100, R-101, R-102) и 2026-12-21 (R-111). Фактические ключи и формулировки перенесены в
`app/src/main/res/values/strings.xml`; здесь — правила и справочник строк.

## Общие правила

- Обращение к владельцу — без «вы» с большой буквы; нейтрально, без сленга.
- Кнопка называет действие: «Сохранить подход», а не «ОК».
- Ошибка объясняет, что исправить, и не обвиняет: «Введите вес больше 0».
- Числа: вес — до 0,5 кг, запятая или точка на вводе; в тексте — «62,5 кг». `[ПРЕДЛОЖЕНИЕ]`
- Время: `мм:сс`, отдых — «120 с» в настройках и «01:32» в таймере.
- Статусы: «ниже», «норма», «выше»; не «BELOW/NORMAL/ABOVE» в интерфейсе.
- Название приложения — «Треня» (R-57).
- Числа с существительными склоняются через `plurals` (1 подход, 2 подхода, 5 подходов;
  11 подходов, 21 подход) — см. раздел «Числительные».
- Пользовательские строки Compose берутся только из ресурсов; проверка —
  `scripts/check_ui_strings.py` (R-100).

## Навигация, общие экраны и прогресс

| Строка | Текст |
|---|---|
| `app_name` | Треня |
| `nav_today` | Тренировки |
| `nav_exercises` | Упражнения |
| `nav_machines` | Тренажёры |
| `nav_rules` | Правила |
| `menu_more` | Ещё |
| `title_progress` | Прогресс |
| `title_completed_workouts` | Завершённые тренировки |
| `title_data` | Данные |
| `subtitle_progress` | График максимумов и вес тела |
| `subtitle_completed_workouts` | История завершённых тренировок |
| `subtitle_data` | Локальное хранение данных |
| `action_back` | Назад |
| `action_delete` | Удалить |
| `action_cancel` | Отмена |
| `cd_create_workout` | Создать тренировку |
| `cd_workout_menu` | Меню тренировки |
| `cd_exercise_menu` | Меню упражнения %1$s |
| `cd_move_exercise_up` | Переместить «%1$s» выше |
| `cd_move_exercise_down` | Переместить «%1$s» ниже |
| `cd_move_workout_left` | Переместить «%1$s» левее |
| `cd_move_workout_right` | Переместить «%1$s» правее |
| `cd_set_menu` | Меню подхода %1$d |
| `cd_current_workout` | Текущая тренировка |
| `cd_status` | Статус: %1$s |
| `status_below` | ниже |
| `status_normal` | норма |
| `status_above` | выше |
| `status_skipped` | пропущено |
| `status_completed` | завершено |
| `data_local_only` | Все данные хранятся на устройстве. |
| `data_busy` | Выполняется операция с файлом… |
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
| `action_clear` | Очистить |
| `action_reset` | Сбросить |
| `action_import` | Импортировать |
| `completed_workout_delete_title` | Удалить тренировку? |
| `completed_workout_delete_text` | Завершённая тренировка будет удалена. Максимумы упражнений и вес тела сохранятся. Это действие нельзя отменить. |
| `cd_completed_workout_menu` | Меню тренировки %1$s |
| `warning_no_weight_grid` | У тренажёра нет сетки весов — расчёт весов и рекомендации недоступны |
| `exercise_picker_title` | Выбрать упражнение |
| `exercise_machine_label` | Тренажёр: %1$s |
| `exercise_rule_label` | Правило: %1$s |
| `exercise_no_rule_label` | Правило: без правила |
| `cd_add_exercise` | Добавить упражнение «%1$s» |
| `rule_reps_hint` | Число повторов |
| `cd_delete_weight_step` | Удалить ступень %1$d |
| `progress_tab_maxima` | Максимумы |
| `progress_tab_body_weight` | Вес тела |
| `progress_period_label` | Период |
| `progress_period_30_days` | Последние 30 дней |
| `progress_period_all` | Весь период |
| `progress_period_empty` | За выбранный период записей нет. |
| `progress_no_data` | Нужно хотя бы одно завершённое упражнение. |
| `progress_exercise` | Упражнение |
| `progress_exercise_hint` | Выберите упражнение |
| `progress_current` | Текущий максимум: %1$s |
| `progress_history` | История максимумов |
| `progress_body_weight` | Вес тела |
| `progress_body_weight_last` | Последний: %1$s |
| `progress_body_weight_empty` | Вес тела пока не записан |
| `progress_none` | нет |
| `progress_weight_kg` | %1$s кг |
| `cd_progress_max_chart` | График максимума упражнения %1$s: %2$s — %3$s, текущий максимум %4$s |
| `cd_progress_body_weight_chart` | График веса тела (%1$s): %2$s — %3$s, последний вес %4$s |

## Общие действия и подписи

| Строка | Текст |
|---|---|
| `action_save` | Сохранить |
| `action_saving` | Сохраняем… |
| `action_close` | Закрыть |
| `action_edit` | Редактировать |
| `action_remove` | Убрать |
| `action_continue` | Продолжить |
| `action_finish` | Завершить |
| `action_create` | Создать |
| `action_add` | Добавить |
| `action_apply` | Применить |
| `action_reject` | Отклонить |
| `action_skip` | Пропустить |
| `action_later` | Позже |
| `action_rename` | Переименовать |
| `action_change` | Изменить |
| `action_edit_or_update` | Изменить/Обновить |
| `action_delete_workout` | Удалить тренировку |
| `label_name` | Название |
| `label_machine` | Тренажёр |
| `label_rule` | Правило прогрессии |
| `label_weight_kg` | Вес, кг |
| `label_reps` | Повторы |
| `loading` | Загрузка… |

## Заголовки

| Строка | Текст |
|---|---|
| `title_workout` | Тренировка |
| `title_new_workout` | Новая тренировка |
| `title_rename_workout` | Переименовать тренировку |
| `title_unfinished_workout` | Незавершённая тренировка |
| `title_new_exercise` | Новое упражнение |
| `title_exercise` | Упражнение |
| `title_new_machine` | Новый тренажёр |
| `title_machine` | Тренажёр |
| `title_new_rule` | Новое правило |
| `title_rule` | Правило прогрессии |
| `title_add_exercise` | Добавить упражнение |
| `title_body_weight` | Вес тела |

## Пустые состояния и ошибки

| Строка | Текст |
|---|---|
| `empty_workouts` | Здесь будут ваши тренировки. Создайте первую, чтобы подобрать упражнения и начать занятия. |
| `empty_workout_exercises` | Добавьте упражнения из справочника или создайте новое. |
| `empty_exercises` | Здесь хранятся ваши упражнения. Создайте первое упражнение и привяжите его к тренажёру. |
| `empty_machines` | Здесь хранятся тренажёры и их сетки весов. Добавьте первый тренажёр, чтобы создавать упражнения. |
| `empty_rules` | Здесь настраиваются правила прогрессии. Создайте первое правило, чтобы упражнения подсказывали, когда повышать вес. |
| `empty_exercise_picker` | В справочнике пока нет упражнений. Создайте первое. |
| `empty_exercise_picker_short` | В справочнике пока нет упражнений |
| `empty_completed_workouts` | Завершённых тренировок пока нет. |
| `empty_session_exercises` | В тренировке нет упражнений |
| `empty_sets` | Подходов нет |
| `error_session_not_found` | Сессия не найдена |
| `error_workout_not_found` | Тренировка не найдена |
| `error_save_file` | Не удалось сохранить файл |
| `error_max_weight_positive` | Введите максимальный вес больше 0 |
| `error_body_weight_positive` | Введите вес тела больше 0 |
| `error_photo_read` | Не удалось прочитать изображение |
| `error_photo_too_large` | Изображение больше 20 МБ |
| `error_camera_unavailable` | Не удалось открыть камеру |

## Тренировки

| Строка | Текст |
|---|---|
| `workout_create` | Создать тренировку |
| `workout_add_exercise` | Добавить упражнение |
| `workout_continue_named` | Продолжить «%1$s» |
| `workout_start` | Начать тренировку |
| `workout_delete_title` | Удалить тренировку? |
| `workout_delete_text` | Тренировка будет удалена. История завершённых тренировок сохранится. |
| `workout_unfinished_text` | Тренировка «%1$s» от %2$s не завершена. Продолжить или удалить её? |
| `workout_no_rule` | Без правила прогрессии |
| `workout_rule_label` | Правило прогрессии: %1$s |
| `workout_rule_summary_title` | Сводка правила |
| `workout_rule_summary_counts` | %1$s, успехов: %2$d |
| `rule_successes_required` | Полных тренировок для повышения: %1$d |

## Справочники

| Строка | Текст |
|---|---|
| `machine_create` | Создать тренажёр |
| `machine_base_weight_label` | Базовый вес, кг (необязательно) |
| `machine_note_label` | Заметка |
| `machine_photo_title` | Фото тренажёра |
| `machine_add_photo` | Добавить фото |
| `machine_replace_photo` | Заменить |
| `machine_delete_photo` | Удалить фото |
| `machine_photo_source_title` | Источник фото |
| `machine_photo_camera` | Камера |
| `machine_photo_gallery` | Галерея |
| `machine_photo_processing` | Обработка фото… |
| `cd_machine_photo` | Фото тренажёра %1$s |
| `cd_open_machine_photo` | Открыть фото тренажёра: %1$s |
| `machine_grid_title` | Сетка весов |
| `machine_grid_new_hint` | Сохраните тренажёр, чтобы добавить ступени. |
| `machine_grid_empty_hint` | Сетка пуста. Добавьте ступень — без неё расчёт веса недоступен. |
| `machine_new_step_label` | Новая ступень, кг |
| `machine_step_label` | Ступень %1$d |
| `machine_delete_title` | Удалить тренажёр? |
| `machine_delete_text` | Тренажёр и его сетка будут удалены. |
| `exercise_create` | Создать упражнение |
| `exercise_technique_label` | Техника (необязательно) |
| `exercise_rest_label` | Отдых, секунд |
| `exercise_no_rule_message` | Правило не выбрано. Упражнение будет без правила прогрессии. |
| `exercise_delete_title` | Удалить упражнение? |
| `exercise_delete_text` | Упражнение будет удалено из справочника и тренировок. История тренировок сохранится. |
| `exercise_pick_machine_hint` | Выберите тренажёр |
| `machine_create_first` | Сначала создайте тренажёр |
| `exercise_no_rule_option` | Без правила |
| `rule_not_created` | Правила ещё не созданы |
| `rule_summary_title` | Сводка правила |
| `rule_row_summary` | %1$d. %2$s · %3$s · %4$s |
| `rule_role_calc` | расчётный |
| `rule_role_required` | обязательный |
| `rule_role_calc_chip` | Расчётный |
| `rule_role_required_chip` | Обязательный |

## Правила прогрессии

| Строка | Текст |
|---|---|
| `rule_create` | Создать правило |
| `rule_name_label` | Название правила |
| `rule_successes_label` | Полных тренировок для повышения |
| `rule_sets_title` | Подходы правила |
| `rule_calc_hint_text` | Расчётный подход определяет успех и следующий максимальный вес; обычно это самый тяжёлый подход. |
| `rule_percent_label` | Процент от максимума |
| `rule_percent_max_hint` | 100% - рабочий максимум |
| `rule_set_title` | Подход %1$d |
| `rule_delete_title` | Удалить правило? |
| `rule_delete_text` | Правило будет удалено, если оно не используется упражнениями. |
| `rule_list_title` | Правила прогрессии |

## Тренировка (сессия)

| Строка | Текст |
|---|---|
| `session_exercise_counter` | Упражнение %1$d из %2$d |
| `session_base_weight_hint` | У тренажёра базовый вес %1$s кг; в расчёте веса не участвует |
| `session_max_weight_label` | Макс. вес, кг |
| `session_max_weight_value` | Максимальный вес: %1$s кг |
| `session_status_message` | %1$s: статус — %2$s |
| `session_rest_banner` | Отдых: %1$d с |
| `session_rest_title` | Отдых |
| `session_rest_seconds` | %1$d с |
| `session_skip_rest` | Пропустить отдых |
| `session_add_set` | Добавить подход |
| `session_complete_exercise` | Завершить упражнение |
| `session_finish` | Завершить тренировку |
| `session_finish_confirm_title` | Завершить тренировку? |
| `session_finish_confirm_text` | Выполнено: %1$d из %2$d. Пропущено: %3$d. После завершения тренировку нельзя будет изменить. |
| `session_add_exercise` | Добавить упражнение |
| `session_skip_exercise` | Пропустить упражнение |
| `session_description_label` | Добавить описание к упражнению |
| `session_set_title` | Подход %1$d |
| `session_set_row_label` | Подход %1$d: %2$s%% · %3$d |
| `session_recommendation_title` | Следующий максимальный вес |
| `session_recommendation_raise` | Следующий максимальный вес: %1$s кг вместо %2$s кг. |
| `session_recommendation_successes` | Успехов подряд: %1$d. |
| `session_recommendation_lower` | Снизить максимальный вес до %1$s кг? |
| `session_recommendation_lower_reason` | Обязательный подход не выполнен: %1$d из %2$s. |
| `session_body_weight_question` | Записать вес тела после тренировки? |

## История

| Строка | Текст |
|---|---|
| `history_title` | История подходов |
| `history_set_title` | Подход %1$d: %2$s |
| `history_set_entry` | Подход %1$d: %2$s кг × %3$d |
| `history_set_fact` | Факт: %1$s кг × %2$d |
| `history_target_empty` | цель не задана |

## Числительные

| Строка | Текст |
|---|---|
| `set_count` | one: %d подход; few: %d подхода; many: %d подходов; other: %d подхода |
| `rep_count` | one: %d повтор; few: %d повтора; many: %d повторов; other: %d повтора |
| `exercise_count` | one: %d упражнение; few: %d упражнения; many: %d упражнений; other: %d упражнения |
| `day_count` | one: %d день; few: %d дня; many: %d дней; other: %d дня |

## Связанные документы

- Дизайн-система: `docs/ux/design-system.md`
- Экраны: `docs/ux/screens.md`
- Потоки: `docs/ux/flows.md`
- Глоссарий: `docs/product/glossary.md`
