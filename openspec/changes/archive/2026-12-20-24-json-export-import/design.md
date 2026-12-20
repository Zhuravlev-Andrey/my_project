# Design

## Context

См. `proposal.md`. Формат и правила уже зафиксированы в `docs/architecture/data-model.md`
(раздел «Экспорт/импорт») и ADR-010: JSON UTF-8, `formatVersion`, `exportedAt`,
`appVersionName`, `dbSchemaVersion`, `tables`; SAF без разрешений; импорт — полная замена в
транзакции. В `docs/architecture/tech-context.md` `kotlinx-serialization-json` отмечен как
запланированный, но ещё не подключён.

## Goals / Non-Goals

**Goals:**

- Реализовать экспорт и импорт всех 13 таблиц по принятому формату через SAF.
- Сохранить полный офлайн и приватность: никакой сети, только явный выбор файла.
- Обеспечить атомарный импорт с валидацией и понятными русскими ошибками.
- Добавить действия на экран «Ещё → Данные» с индикатором и snackbar.

**Non-Goals:**

- Облако, аккаунты, синхронизация, автоматический backup (ADR-004, ADR-012).
- CSV/Excel и слияние данных.
- Кнопка «Поделиться» для экспорта и напоминание об экспорте не добавляются (R-99).

## Decisions

1. **JSON-библиотека.** Подключить `kotlinx-serialization-json` и плагин
   `kotlin.plugin.serialization` (версия Kotlin 2.2.10); DTO в `data/backup/` с
   `@Serializable`, camelCase-имена полей по `data-model.md`. Альтернатива — ручной разбор
   через `org.json` без плагина; отклонена: больше кода и риск расхождений с версией формата.
2. **Слой данных.** `BackupRepository`/`BackupService` в `data/backup/`; DAO-методы для чтения
   всех таблиц и для очистки/вставки с явными id; транзакция импорта в `Room.withTransaction`
   (или `AppDatabase.runInTransaction`); сброс `sqlite_sequence` после вставки; ошибки — Result
   с доменными типами/сообщениями. `domain` не импортирует Android/Room (ADR-026).
3. **Экспорт.** `ActivityResultContracts.CreateDocument("application/json")`; имя по умолчанию
   `workout-backup-YYYYMMDD-HHmm.json`; запись в `ContentResolver` output stream; JSON с
   `formatVersion = 1`, `exportedAt` (ISO-8601 UTC), `appVersionName`, `dbSchemaVersion`
   (текущая версия Room). В экспорт входят все таблицы, включая `body_weight` и `exercise_max`.
   Отметки отклонений `SharedPreferencesRejectionStore` не экспортируются (ADR-033).
4. **Импорт.** `ActivityResultContracts.OpenDocument()` с MIME `application/json`; чтение,
   парсинг, проверка `formatVersion` (новее — отказ), наличия таблиц, FK-целостности и
   `app_state` (не более одной строки, `current_workout_id` существует); предпросмотр с
   количеством записей и подтверждение через `ConfirmDialog`; затем транзакция
   `clear + insert + reset sequence`; при любой ошибке — rollback, данные не меняются, русское
   сообщение. После успешного импорта очистить отметки отклонений как непереносимые (ADR-033),
   чтобы рекомендации пересчитались.
5. **UI.** `DataScreen` (после change `19`) — строки-действия с иконками, `CircularProgressIndicator`
   во время операции, блокировка повторного запуска, `Snackbar` с результатом; ошибки версии —
   понятный текст. Отсутствие `INTERNET` проверяется `ManifestPolicyTest`.

## Risks / Trade-offs

- [Новая зависимость serialization увеличивает сборку] → R8-правила и тесты release; версия
  согласована с constraint `kotlinx-serialization-core:1.8.1`.
- [Большой файл или повреждённый JSON] → потоковое чтение/запись, перехват исключений,
  rollback; тесты на битый JSON и неверную версию.
- [Импорт сбрасывает `current_workout_id`/`app_state`] → валидация и тест с невалидной ссылкой;
  при ошибке данные прежние.
- [Экспорт не переносит отметки отклонений] → ADR-033; после импорта они очищаются, рекомендации
  пересчитываются.

## Migration Plan

1. Добавить зависимость и DTO/сервис бэкапа, DAO-методы, тесты формата и атомарности.
2. Подключить SAF-лаунчеры и UI на экране «Данные».
3. Обновить ADR-010, R-44, `tech-context.md`, `overview.md`, `data-model.md`, спеки, тесты.
4. Схема Room не меняется; миграции не нужны.

## Решённые вопросы (R-99)

1. Только SAF, без кнопки «Поделиться».
2. Файл с `formatVersion` новее поддерживаемого отклоняется с сообщением «Файл создан более новой
   версией приложения».
3. Напоминание об экспорте не добавляется — только ручные кнопки на экране «Данные».
