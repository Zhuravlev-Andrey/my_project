# Tasks

## 1. Подготовка и решения

- [ ] 1.1 Согласовать открытые вопросы change 24 (только SAF или «Поделиться», поведение при более новой `formatVersion`, напоминание об экспорте); проверка — ответы зафиксированы в proposal/design или приняты рекомендуемые значения.
- [ ] 1.2 Подключить `kotlinx-serialization-json` и плагин `kotlin.plugin.serialization` в `gradle/libs.versions.toml`/`app/build.gradle.kts`, проверить, что `./gradlew build` проходит и правила R8 не ломают release-сборку.

## 2. Формат и сервис бэкапа

- [ ] 2.1 Создать `data/backup/` DTO всех 13 таблиц в camelCase и корневой формат `{ formatVersion, exportedAt, appVersionName, dbSchemaVersion, tables }`; проверка — юнит-тест сериализации/десериализации эталонного JSON проходит.
- [ ] 2.2 Добавить DAO-методы чтения всех таблиц и транзакционной замены (очистка → вставка с явными id → сброс `sqlite_sequence` → commit); проверка — instrumented-тест импорта с откатом при ошибке проходит.
- [ ] 2.3 Реализовать `BackupService`/`BackupRepository`: экспорт всех таблиц, импорт с валидацией версии, таблиц, FK и `app_state`, русскими ошибками и `Result`; проверка — юнит-тесты валидации (битый JSON, неверная версия, невалидный FK, неверный `app_state`) и instrumented-тест полного цикла проходят.

## 3. SAF и UI

- [ ] 3.1 Подключить `CreateDocument("application/json")`/`OpenDocument()` и имена файлов `workout-backup-YYYYMMDD-HHmm.json`; проверка — instrumented-тест/ручной сценарий экспорта и импорта на устройстве/эмуляторе проходит.
- [ ] 3.2 Обновить `DataScreen.kt`: строки «Экспортировать данные» и «Импортировать данные», предпросмотр и подтверждение импорта, индикатор выполнения, snackbar, блокировка повторного запуска; проверка — UI-тест `DataScreenTest` проверяет действия, подтверждение, отмену и сообщения об ошибке.
- [ ] 3.3 Проверить отсутствие разрешения `INTERNET` и сетевых вызовов; проверка — `ManifestPolicyTest` и `./gradlew test` зелёные.
- [ ] 3.4 Обновить `docs/architecture/adr/ADR-010-json-backup-saf.md` (статус реализации), `docs/product/decisions.md` (R-44 уточнён/заменён), `docs/architecture/tech-context.md` и `docs/architecture/overview.md`; проверка — `python3 scripts/check_docs.py` зелёный.

## 4. Документация и завершение

- [ ] 4.1 Обновить дельты `app-quality` и `navigation`, `docs/ux/screens.md`, `docs/ux/texts.md`; выполнить `./gradlew test lintDebug`, `openspec validate 24-json-export-import --strict --no-interactive`, `python3 scripts/check_docs.py`; проверка — все команды зелёные.
- [ ] 4.2 Обновить `docs/state/current.md`; проверка — `python3 scripts/check_docs.py` зелёный.
