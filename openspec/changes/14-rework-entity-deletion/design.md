# Design

## Context

См. `proposal.md` — зачем нужен change. Текущее состояние:

- `session_exercise.exercise_id` — `RESTRICT`; `workout_exercise.exercise_id` — `RESTRICT`;
  `session.workout_id` — `RESTRICT`. `ExerciseRepositoryImpl.deleteExercise` блокирует удаление
  по любому использованию в `workout_exercise` или `session_exercise`;
  `ProgramDao.deleteWorkoutChecked` блокирует удаление по `countSessions > 0`.
- Снимки истории уже есть: `session.workout_name`, `session_exercise.exercise_name`, цели и факт в
  `session_set`. Поэтому историю можно сохранить без ссылки на удалённую сущность.
- Room-схема v4, ручной DI, MVVM + UDF; `domain` не зависит от Android/Room (ADR-026).
- ADR-024/R-35 закрепляли запрет удаления тренировки с историей через `RESTRICT`; это решение
  заменяется в части удаления сущностей с сохранением истории.

## Goals / Non-Goals

**Goals:**

- Разрешить удаление упражнения и тренировки без потери завершённой истории.
- Обновить схему Room с сохранением существующих данных (без destructive migration).
- Обновить репозитории, UI-подтверждения, тесты, модель данных и ADR.

**Non-Goals:**

- Удаление завершённых сессий и снимков истории.
- Ослабление запретов для тренажёра и правила прогрессии.
- Удаление замены упражнения и её полей (change `16`).

## Decisions

### 1. Упражнение: `SET NULL` для истории и явное удаление из шаблонов

- В схеме v5 `session_exercise.exercise_id` становится nullable с `ON DELETE SET NULL`; при
  удалении упражнения строки сессий остаются, а снимок `exercise_name`, подходы, описание и
  статус сохраняются. `HistoryExercise.exerciseId` становится `Long?`.
- `workout_exercise.exercise_id` остаётся `RESTRICT`; `ExerciseDao` получает транзакционный метод
  (в `abstract class`), который проверяет наличие упражнения в незавершённой сессии
  (`session.finished_at IS NULL`), удаляет все `workout_exercise` этого упражнения и затем само
  упражнение. `exercise_max` удаляется каскадом (`ON DELETE CASCADE`).
- `ExerciseRepositoryImpl.deleteExercise` больше не проверяет использование в шаблонах и
  завершённых сессиях; ошибка остаётся только для незавершённой сессии.
- Альтернатива — soft delete упражнения — отклонена: усложняет все запросы каталога и прогресса,
  а снимков истории достаточно для отображения прошлых сессий.

### 2. Тренировка: `SET NULL` для истории и удаление шаблона

- В схеме v5 `session.workout_id` становится nullable с `ON DELETE SET NULL`; снимок
  `session.workout_name` уже хранится. `SessionEntity.workoutId` становится `Long?`;
  `finishSession` обрабатывает `null` (не сдвигает текущую тренировку, если шаблон удалён).
- `ProgramDao.deleteWorkoutChecked` больше не проверяет `countSessions`: удаляет тренировку (её
  `workout_exercise` удаляются `CASCADE`), а `app_state.current_workout_id` при необходимости
  очищается. `session.workout_id` обнуляется внешним ключом.
- `WorkoutDetail.hasSessions`, `ProgramDao.countSessions`, `observeSessionCount` удаляются как
  неиспользуемые; `ProgramRepositoryImpl.observeWorkout` больше не комбинирует счётчик сессий.
- Незавершённая сессия удалённой тренировки остаётся открытой со снимком названия и может быть
  продолжена/завершена; `finishSession` при `workout_id = null` не сдвигает текущую тренировку.
- Альтернатива — удалять сессии вместе с тренировкой — отклонена владельцем: история должна
  оставаться.

### 3. Миграция v4 → v5

- `AppDatabase.version = 5`; `DatabaseMigrations.MIGRATION_4_5` пересоздаёт таблицы `session` и
  `session_exercise` с новыми определениями FK, копирует все строки и пересоздаёт индексы.
  SQLite требует пересоздания таблиц для смены `NOT NULL`/`ON DELETE`; `fallbackToDestructiveMigration`
  запрещён (BR-27), данные не теряются.
- `session_exercise` сохраняет `replaced_exercise_id` и FK `SET NULL` (удаление замены — отдельный
  change `16`).
- Схема экспортируется в `app/schemas/.../5.json`; `MigrationTest` покрывает v4→v5 с наличием
  сессии, упражнения сессии и подхода до и после миграции.

### 4. Слои, UI и тесты

- DAO-транзакции в `data/local/dao`; репозитории проверяют результат и возвращают понятные
  русские сообщения; `domain`-модели обновляются только в части nullable-ссылок (`HistoryExercise`,
  `WorkoutDetail` без `hasSessions`).
- `WorkoutRepositoryImpl.buildExerciseView` безопасно обрабатывает `exerciseId == null` (для
  активных сессий удаление заблокировано, для истории используется `HistoryRepository`).
- Подтверждения удаления: упражнение — «Упражнение будет удалено из справочника и тренировок.
  История тренировок сохранится.», тренировка — «Тренировка будет удалена. История завершённых
  тренировок сохранится.».
- JVM-тесты: `ExerciseRepositoryImplTest`, `ProgramRepositoryImplTest`,
  `HistoryRepositoryImplTest`; instrumented: `ProgramDaoTest`, `ExerciseDaoTest`/аналог,
  `MigrationTest`, Compose-тесты подтверждений удаления.

## Risks / Trade-offs

- [Потеря ссылки на упражнение/тренировку в истории] → снимки названий, целей, факта и статуса
  уже хранятся в `session`, `session_exercise`, `session_set`; проверяется тестами истории и
  миграции.
- [Незавершённая сессия после удаления тренировки] → сессия остаётся со снимком и может быть
  завершена; `finishSession` обрабатывает отсутствие шаблона. Покрывается тестом репозитория.
- [Удаление упражнения во время активной тренировки] → запрещено проверкой в транзакции DAO;
  UI показывает сообщение, данные не меняются.
- [Ошибка миграции таблиц с внешними ключами] → пересоздание с копированием строк и индексов,
  тест `MigrationTestHelper` на v4→v5.

## Migration Plan

1. Обновить сущности и `MIGRATION_4_5`, поднять версию Room до 5, экспортировать схему 5.
2. Прогнать `MigrationTest`, тесты DAO/репозиториев, `./gradlew build lintDebug test`.
3. При ошибке миграции — откат кода и схемы; данные на устройстве не трогаются до запуска новой
   версии. `fallbackToDestructiveMigration` не использовать.

## Open Questions

Нет.
