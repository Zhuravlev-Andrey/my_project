# Тексты интерфейса

Состояние: этап 3, `[ПРЕДЛОЖЕНИЕ]` до утверждения. Строки переносятся в
`app/src/main/res/values/strings.xml`; здесь — русские формулировки и правила.

## Общие правила

- Обращение к владельцу — без «вы» с большой буквы; нейтрально, без сленга.
- Кнопка называет действие: «Сохранить подход», а не «ОК».
- Ошибка объясняет, что исправить, и не обвиняет: «Введите вес больше 0».
- Числа: вес — до 0,5 кг, запятая или точка на вводе; в тексте — «62,5 кг». `[ПРЕДЛОЖЕНИЕ]`
- Время: `мм:сс`, отдых — «120 с» в настройках и «01:32» в таймере.
- Статусы: «Ниже цели», «В цели», «Выше цели»; не «BELOW/NORMAL/ABOVE» в интерфейсе.
- Название приложения — `[НУЖНО РЕШЕНИЕ]`; рабочее — «Конструктор тренировок».

## Навигация и заголовки

| Строка | Текст |
|---|---|
| `nav_today` | Сегодня |
| `nav_program` | Программа |
| `nav_history` | История |
| `nav_progress` | Прогресс |
| `nav_more` | Ещё |
| `title_catalog` | Справочники |
| `title_machines` | Тренажёры |
| `title_exercises` | Упражнения |
| `title_data` | Данные |

## Сегодня и программа

| Строка | Текст |
|---|---|
| `today_next_workout` | Следующая тренировка |
| `today_last_done` | Последняя: %1$s |
| `today_start` | Начать тренировку |
| `today_continue` | Продолжить тренировку |
| `today_no_program_title` | Пока нет программы |
| `today_no_program_body` | Создайте программу и добавьте тренировки. |
| `today_create_program` | Создать программу |
| `today_no_workouts` | В программе пока нет тренировок |
| `program_name` | Название программы |
| `program_workouts` | Тренировки |
| `program_add_workout` | Добавить тренировку |
| `program_current` | Текущая |
| `program_delete` | Удалить программу |
| `program_delete_confirm` | Удалить программу? История тренировок останется, шаблоны и программа удалятся. |
| `workout_name` | Название тренировки |
| `workout_exercises` | Упражнения |
| `workout_add_exercise` | Добавить упражнение |
| `workout_scheme` | Схема |
| `workout_delete` | Удалить тренировку |

## Справочники

| Строка | Текст |
|---|---|
| `machine_name` | Название |
| `machine_type` | Тип |
| `machine_base_weight` | Базовый вес, кг |
| `machine_note` | Заметка |
| `machine_grid` | Сетка весов |
| `machine_add_step` | Добавить ступень |
| `machine_grid_empty` | Добавьте хотя бы одну ступень, иначе расчёт веса недоступен. |
| `machine_delete` | Удалить тренажёр |
| `exercise_name` | Название |
| `exercise_machine` | Тренажёр |
| `exercise_rest` | Отдых, секунд |
| `exercise_rule` | Правило прогрессии |
| `exercise_no_rule` | Без прогрессии |
| `exercise_delete` | Удалить упражнение |
| `delete_used` | Нельзя удалить: запись используется в программе или истории. |

## Схема подходов

| Строка | Текст |
|---|---|
| `scheme_percent` | % |
| `scheme_reps` | Повторы |
| `scheme_role` | Роль |
| `scheme_role_required` | Обязательный |
| `scheme_role_extra` | Дополнительный |
| `scheme_add_row` | Добавить строку |
| `scheme_empty` | Добавьте хотя бы одну строку схемы. |
| `scheme_hint` | Вес считается по сетке тренажёра: базовый вес плюс процент от максимума. |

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
| `session_finish_exercise` | Завершить упражнение |
| `session_description` | Описание |
| `session_start_weight_title` | Введите стартовый вес |
| `session_start_weight_body` | Для упражнения ещё нет максимума, поэтому вес нельзя рассчитать. |
| `session_skip` | Пропустить упражнение |
| `session_replace` | Заменить упражнение |
| `session_replaces` | Заменяет: %1$s |
| `session_replaced_by` | Заменено на: %1$s |
| `session_skipped` | Пропущено |
| `session_replace_hint` | Схема будет взята у заменяемого упражнения, история и максимум — у заменяющего. |

## Таймер

| Строка | Текст |
|---|---|
| `timer_title` | Отдых · %1$s |
| `timer_reset` | Сбросить |
| `timer_hide` | Скрыть |
| `timer_finished` | Отдых закончен |

## История

| Строка | Текст |
|---|---|
| `history_empty` | Здесь появятся завершённые тренировки. |
| `history_unfinished` | Незавершена |
| `history_details` | Детали тренировки |
| `history_exercise` | История упражнения |
| `history_no_sets` | Ещё нет выполненных подходов. |

## Прогресс и правила

| Строка | Текст |
|---|---|
| `progress_exercise` | Упражнение |
| `progress_current` | Текущий максимум: %1$s |
| `progress_recommended` | Рекомендован: %1$s |
| `progress_apply` | Применить |
| `progress_decline` | Отклонить |
| `progress_no_data` | Нужно хотя бы одно завершённое упражнение. |
| `progress_history` | История максимумов |
| `progress_rules` | Правила прогрессии |
| `rule_name` | Название правила |
| `rule_successes` | Успехов подряд |
| `rule_step_up` | Шаг вверх, кг |
| `rule_step_down` | Шаг вниз, кг |
| `rule_lower_on_fail` | Снижать при провале |
| `rule_delete` | Удалить правило |
| `rule_used` | Нельзя удалить: правило назначено упражнению. |

## Данные

| Строка | Текст |
|---|---|
| `data_local_only` | Все данные хранятся на устройстве. |
| `data_export_after_mvp` | Экспорт и импорт появятся после MVP. |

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
| `cd_add` | Добавить |
| `cd_delete` | Удалить |
| `cd_status_below` | Ниже цели |
| `cd_status_normal` | В цели |
| `cd_status_above` | Выше цели |
| `cd_timer` | Таймер отдыха, осталось %1$s |
| `cd_chart` | График прогресса: %1$s, %2$s |
| `cd_set_saved` | Подход сохранён |

## Связанные документы

- Дизайн-система: `docs/ux/design-system.md`
- Экраны: `docs/ux/screens.md`
- Потоки: `docs/ux/flows.md`
- Глоссарий: `docs/product/glossary.md`
