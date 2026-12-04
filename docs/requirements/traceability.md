# Трассировка требований

Связи «user story → use case → FR/BR → спека → тест». US, UC, FR и BR заполнены; спеки и
тесты появятся на этапах 5–7. Поведение реализованных функций будет храниться в
`openspec/specs/`, здесь только ссылки.

## User stories → use cases → требования → спека → тест

| Story | Use case | FR | BR | Спека | Тест |
|---|---|---|---|---|---|
| US-01 | UC-01 | FR-01 | BR-01, BR-03 | | |
| US-02 | UC-01 | FR-02 | BR-06 | | |
| US-03 | UC-01 | FR-03 | BR-01 | | |
| US-04 | UC-02 | FR-04, FR-05 | BR-22, BR-23 | | |
| US-05 | UC-02 | FR-06…FR-08 | BR-04, BR-12, BR-15 | | |
| US-06 | UC-02 | FR-09 | BR-21 | | |
| US-07 | UC-03 | FR-11, FR-12, FR-14 | BR-07, BR-11, BR-13 | | |
| US-08 | UC-03 | FR-13, FR-15 | BR-05, BR-06, BR-09 | | |
| US-09 | UC-03 | FR-15, FR-16 | BR-07, BR-18 | | |
| US-10 | UC-03 | FR-17 | BR-30 | | |
| US-11 | UC-03 | FR-18 | BR-11, BR-18 | | |
| US-12 | UC-03, UC-04 | FR-19, FR-20 | BR-25, R-12, R-22 | | |
| US-13 | UC-06 | FR-22 | BR-24 | | |
| US-14 | UC-06 | FR-23 | BR-11…BR-13 | | |
| US-15 | UC-06 | FR-24 | BR-09, BR-10 | | |
| US-16 | UC-07 | FR-25 | — | | |
| US-17 | UC-07 | FR-26 | BR-10 | | |
| US-18 | UC-07 | FR-27, FR-30 | BR-15…BR-17, BR-20 | | |
| US-19 | UC-07 | FR-16, FR-28 | BR-18 | | |
| US-20 | UC-07 | FR-29, FR-30 | BR-19, BR-20 | | |
| US-21 | UC-08 | FR-31, FR-32 | BR-26…BR-28 | | |
| US-22 | UC-08 | FR-33 | ADR-004, QA-02 | | |

## Решения без отдельной user story

| Решение | Use case | FR | BR |
|---|---|---|---|
| R-10, R-27 — пропуск и замена упражнения | UC-05 | FR-21 | BR-29 |
| R-14 — удаление программы с историей | UC-02 | FR-10 | BR-14 |
| R-12 — неизменяемость завершённой сессии | UC-03 | FR-19 | BR-25 |
| R-15 — снимок `workout_name` | UC-03 | FR-11 | BR-13 |
| R-22 — сдвиг текущей тренировки | UC-03 | FR-19 | BR-21 |
| R-23, R-25 — перерыв и `WARMUP` | UC-07 | FR-30 | BR-20 |
| R-26 — ручная правка | UC-03 | FR-16 | BR-18, BR-20 |

## Бизнес-правила → модель данных

| Правило | Где реализуется | Статус |
|---|---|---|
| BR-01, BR-02 | `docs/architecture/data-model.md` | Зафиксировано |
| BR-03 | `machine.base_weight_kg` | Зафиксировано |
| BR-04 | `set_scheme_row.kind` | Зафиксировано |
| BR-05 | `docs/requirements/business-rules.md` | Закрыто: R-06, R-09 |
| BR-06 | `weight_option.position` | Зафиксировано |
| BR-07 | `docs/ux/flows.md` | Требует проектирования |
| BR-08 | `exercise_max` | Закрыто: R-06, R-25 |
| BR-09…BR-12 | `session_set`, `session_exercise`, `exercise_max` | Зафиксировано |
| BR-13 | `session` | Закрыто: R-15 |
| BR-14 | Каскады `RESTRICT` | Закрыто: R-14, ADR-018 |
| BR-15…BR-20 | `progression_rule`, `exercise_max` | Закрыто: R-07, R-08, R-12, R-13, R-23, R-24, R-26, R-27 |
| BR-21, BR-22 | `plan.current_workout_id` | Закрыто: R-22 |
| BR-23 | `plan` | MVP-решение |
| BR-24 | `docs/ux/flows.md` | Требует проектирования |
| BR-25 | `session.finished_at` | Закрыто: R-11 |
| BR-26…BR-28 | `docs/requirements/data-requirements.md` | Зафиксировано |

## Открытые связи

- Use cases: `docs/requirements/use-cases/README.md` — созданы.
- FR: `docs/requirements/functional.md` — FR-01…FR-33 созданы.
- Спеки: `openspec/specs/` — появятся с реализацией.
- Тесты: `app/src/test/`, `app/src/androidTest/` — сейчас только шаблонные.
