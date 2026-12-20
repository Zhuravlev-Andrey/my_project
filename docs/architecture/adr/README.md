# Реестр ADR

| ADR | Решение | Статус |
|---|---|---|
| [ADR-001](ADR-001-openspec-spec-driven.md) | OpenSpec и спецификации как источник поведения | Принято |
| [ADR-002](ADR-002-room-offline-storage.md) | Room как локальное хранилище | Принято |
| [ADR-003](ADR-003-weight-snapshot.md) | Снимок веса в факте | Принято |
| [ADR-004](ADR-004-fully-offline.md) | Полностью офлайн | Принято |
| [ADR-005](ADR-005-session-exercise.md) | `SessionExercise` с описанием и статусом | Принято |
| [ADR-006](ADR-006-no-muscle-groups-mvp.md) | Без мышечных групп в MVP | Принято |
| [ADR-007](ADR-007-single-module-mvvm-udf.md) | Один модуль, MVVM + UDF | Принято |
| [ADR-008](ADR-008-manual-di.md) | Ручное DI | Принято |
| [ADR-009](ADR-009-session-set-fk.md) | FK `session_set` на `session_exercise` | Принято |
| [ADR-010](ADR-010-json-backup-saf.md) | JSON-бэкап через SAF | Принято; реализовано (R-44, R-99) |
| [ADR-011](ADR-011-room-versioning-migrations.md) | Версионирование Room и миграции | Принято |
| [ADR-012](ADR-012-disable-cloud-backup.md) | Отключение облачного backup | Принято |
| [ADR-013](ADR-013-set-kind-progression.md) | Роль подхода `SetKind` и прогрессия | Принято; заменён ADR-023 в части `EXTRA`, ADR-028 в части `WARMUP`, ADR-029 в части ролей |
| [ADR-014](ADR-014-history-snapshots.md) | Исторические снимки вместо жёстких ссылок | Принято |
| [ADR-015](ADR-015-current-workout-id.md) | Текущая тренировка в `plan.current_workout_id` | Заменён ADR-034 в части хранения текущей |
| [ADR-016](ADR-016-session-local-date.md) | Локальная дата сессии | Принято |
| [ADR-017](ADR-017-remove-unused-fields.md) | Удаление неиспользуемых полей | Принято |
| [ADR-018](ADR-018-cascade-delete-program-history.md) | Каскадное удаление программы с историей | Отклонено (заменено ADR-024) |
| [ADR-019](ADR-019-immutable-finished-sessions.md) | Завершённые сессии неизменяемы | Принято |
| [ADR-020](ADR-020-workout-name-snapshot.md) | Снимок названия тренировки в сессии | Принято |
| [ADR-021](ADR-021-unified-docs-openspec.md) | Единая папка `docs/` и поведение в OpenSpec | Принято |
| [ADR-022](ADR-022-recompute-recommendations.md) | Рекомендации по весу не хранятся, пересчитываются | Принято |
| [ADR-023](ADR-023-progression-reps-max.md) | Повышение по `reps_max` во всех рабочих подходах | Отклонено (заменено ADR-029: успех по расчётному подходу) |
| [ADR-024](ADR-024-program-delete-restrict.md) | Удаление программы без `CASCADE` на `session` | Принято; заменён ADR-037 в части запрета удаления тренировки с историей |
| [ADR-025](ADR-025-skip-replace-exercise.md) | Пропуск и замена упражнения в сессии | Принято; заменён ADR-038 в части замены; пропуск остаётся |
| [ADR-026](ADR-026-layer-boundaries-domain.md) | Границы слоёв: `domain` без Android и Room | Принято |
| [ADR-027](ADR-027-reusable-progression-rules.md) | Переиспользуемые правила прогрессии | Принято; параметры уточнены ADR-029 (R-65, R-66, R-75) |
| [ADR-028](ADR-028-remove-warmup.md) | Удаление роли `WARMUP` | Принято; роли уточнены ADR-029 (`REQUIRED`/`CALCULATED`) |
| [ADR-029](ADR-029-rule-owned-scheme.md) | Схема подходов принадлежит правилу прогрессии | Принято |
| [ADR-030](ADR-030-body-weight-table.md) | Вес тела отдельной append-only таблицей | Принято |
| [ADR-031](ADR-031-multiple-programs.md) | Поддержка нескольких программ | Отклонено (заменено ADR-034) |
| [ADR-032](ADR-032-remove-machine-type.md) | Убрать тип тренажёра | Принято |
| [ADR-033](ADR-033-rejection-marker-outside-room.md) | Отметка отклонения рекомендации вне Room | Принято |
| [ADR-034](ADR-034-workout-as-top-level.md) | Тренировка как верхний уровень, отказ от программ | Принято |
| [ADR-035](ADR-035-single-reps-per-set.md) | Одно целевое число повторов в подходе | Принято |
| [ADR-036](ADR-036-explicit-exercise-max.md) | Явный максимальный вес упражнения | Принято |
| [ADR-037](ADR-037-entity-delete-preserves-history.md) | Удаление сущностей с сохранением истории | Принято |
| [ADR-038](ADR-038-remove-exercise-replace.md) | Удаление замены упражнения в сессии | Принято |
| [ADR-039](ADR-039-weight-calculation-without-base-weight.md) | Расчёт веса без базового веса | Принято |
| [ADR-040](ADR-040-machine-photo.md) | Фото тренажёра | Принято; уточнён ADR-041 в части чтения фото списком (change `29-machine-photo`, R-104) |
| [ADR-041](ADR-041-machine-photo-list.md) | Фото тренажёра в списке тренажёров | Принято (change `32-post-release-fixes`, R-107) |

Новые ADR получают статус «предложено» до реализации и проверки. После реализации статус
меняется на «принято»; отложенные решения остаются «отложено» с указанием этапа. Заменённые ADR
получают статус «отклонено (заменено ADR-NNN)» либо пометку «заменён ADR-NNN в части …».
