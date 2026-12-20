# Tasks

## 1. Схема Room и репозиторий

- [x] 1.1 Добавить `MachinePhotoEntity` (`machine_photo`: `machine_id` PK/FK `CASCADE`, `jpeg` BLOB), поднять схему до v7, добавить `MIGRATION_6_7` в `DatabaseMigrations`, закоммитить `app/schemas/.../7.json`; расширить `MachineDao` (`observePhoto`, `getPhoto`, `upsertPhoto`, `deletePhoto`, `insertMachineWithPhoto`) и `MachineRepository`/`MachineRepositoryImpl` (`observeMachinePhoto`, `getMachinePhoto`, `saveMachinePhoto`, `deleteMachinePhoto`, `addMachine(..., photoJpeg)`). Проверка — `./gradlew test --tests "*MachineRepositoryImplTest*"` и наличие `7.json`.
- [x] 1.2 Обновить `MigrationTest` переходом v6→v7 (данные `machine`/`weight_option` сохраняются, таблица фото пуста) и `MachineDaoTest` (сохранение/наблюдение/удаление/каскад фото). Проверка — `./gradlew compileDebugAndroidTestKotlin`, при эмуляторе `connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.myapplication.data.local.MigrationTest,com.example.myapplication.data.local.MachineDaoTest'`.
- [x] 1.3 Обновить `docs/architecture/data-model.md`, `docs/architecture/er.md` и `docs/architecture/tech-context.md` под схему v7 и таблицу `machine_photo`. Проверка — `python3 scripts/check_docs.py`.

## 2. Обработка изображения и FileProvider

- [x] 2.1 Добавить `domain/catalog/MachinePhotoProcessor` и `data/catalog/AndroidMachinePhotoProcessor` (лимит входа 20 МБ, `inSampleSize`, поворот/отражение по EXIF, длинная сторона 1280 px, JPEG 80, без EXIF, лимит результата 2 МБ, русские ошибки); подключить в `AppContainer`. Проверка — instrumented-тест `MachinePhotoProcessorTest` (поворот, ресайз, отсутствие EXIF, слишком большой/битый файл).
- [x] 2.2 Добавить в `AndroidManifest.xml` один неэкспортируемый `FileProvider` (`${applicationId}.fileprovider`, `grantUriPermissions=true`) и `res/xml/file_paths.xml` только с `cache-path machine_photos`; обновить `ManifestPolicyTest` (ровно один неэкспортируемый provider, нет `<uses-permission>`, разрешён только cache-path). Проверка — `./gradlew test --tests "*ManifestPolicyTest*"`.
- [x] 2.3 Обновить раздел безопасности `docs/architecture/overview.md` (FileProvider, отсутствие новых разрешений) и проверить `python3 scripts/check_docs.py`.

## 3. Карточка тренажёра

- [x] 3.1 Расширить `MachineDetailFormState`/`MachineDetailViewModel`: загрузка фото существующего тренажёра, обработка выбранного изображения через `MachinePhotoProcessor`, `pendingPhotoJpeg` для нового тренажёра, немедленные сохранение/удаление для существующего, сохранение нового тренажёра с фото, русские ошибки и восстановление прежнего фото при ошибке. Проверка — `./gradlew test --tests "*MachineDetailViewModelTest*"`.
- [x] 3.2 Добавить в `MachineDetailScreen` блок фото (без фото — внутри блока только «Добавить фото» без кнопок «Заменить»/«Удалить»; с фото — превью 4:3 и кнопки «Заменить»/«Удалить» без «Добавить фото»; индикатор обработки) и строки в `strings.xml`/`docs/ux/texts.md`; в `AppNavHost` подключить `PickVisualMedia` и `TakePicture` с временным файлом в `cacheDir/machine_photos/`, чтением байтов на IO с лимитом и удалением временного файла. Проверка — `MachineDetailScreenTest` (в том числе видимость действий без фото и после удаления), `./gradlew compileDebugAndroidTestKotlin`, `python3 scripts/check_ui_strings.py`.
- [x] 3.3 Обновить `docs/ux/screens.md` (SC-03) и правило изображений в `docs/ux/design-system.md` (фото тренажёра после MVP). Проверка — `python3 scripts/check_docs.py`.

## 4. Фото в карточке упражнения

- [x] 4.1 Добавить `MachineRepository` в `WorkoutSessionViewModel` и фабрику: загружать сжатые фото по `machineId` упражнений сессии в `WorkoutSessionUiState.machinePhotos` при `reload()`; обновить `AppNavHost` и тесты. Проверка — `./gradlew test --tests "*WorkoutSessionViewModelTest*"`.
- [x] 4.2 Добавить `ui/components/MachinePhoto.kt` (декодирование вне главного потока с `inSampleSize`) и в `ExerciseCard` миниатюру 72 dp рядом с названием с открытием полноэкранного `Dialog` (закрытие по нажатию, «Закрыть», «Назад»); при отсутствии фото блок не показывать; строки в `strings.xml`/`docs/ux/texts.md`. Проверка — `WorkoutSessionScreenTest`, `AccessibilityAuditTest`, `FontScale200Test`, `python3 scripts/check_ui_strings.py`.
- [x] 4.3 Обновить `docs/ux/screens.md` (SC-10) описанием миниатюры и полноэкранного просмотра. Проверка — `python3 scripts/check_docs.py`.

## 5. JSON-бэкап

- [x] 5.1 Перевести `data/backup` на `formatVersion` 2: `MachinePhotoDto`/`machine_photo` в `BackupTables` (nullable для v1), Base64 средствами Kotlin, валидация фото (дубликаты, FK, Base64, лимит 2 МБ, обязательность списка для v2), проверка декодируемости JPEG в `BackupRepositoryImpl` на IO, обновить `BackupMappers`, `BackupDao`, `replaceAll`, `totalRecords`. Проверка — `./gradlew test --tests "*BackupFormatTest*"`.
- [x] 5.2 Обновить и дополнить `BackupRepositoryTest` и `JsonBackupE2ETest` (экспорт v2 с фото, импорт v2 с восстановлением фото, импорт v1 без фото, битое фото/отсутствующий тренажёр, `dbSchemaVersion` 7); обновить описание формата в `docs/architecture/data-model.md` и `docs/architecture/tech-context.md`. Проверка — `./gradlew compileDebugAndroidTestKotlin`, при эмуляторе `connectedDebugAndroidTest` для этих классов, `python3 scripts/check_docs.py`.

## 6. Решение, документация и завершение

- [x] 6.1 Зафиксировать ADR-040 (после реализации перевести статус в «принято») и решение R-104 в `docs/product/decisions.md`; проверить, что новых расхождений в `docs/state/conflicts.md` нет. Проверка — `python3 scripts/check_docs.py`.
- [x] 6.2 Выполнить интеграционные проверки: `./gradlew test lintDebug compileDebugAndroidTestKotlin`, при доступном эмуляторе `./gradlew connectedDebugAndroidTest`, `openspec validate 29-machine-photo --strict --no-interactive`, `python3 scripts/check_docs.py`, `python3 scripts/check_ui_strings.py`; зафиксировать результаты в `docs/state/testing-report.md`. Проверка — все команды успешны.
- [x] 6.3 Обновить `docs/state/current.md` (срез и активные change-и, до 200 строк). Проверка — `python3 scripts/check_docs.py`.

## Workflow follow-up

- Заархивировать change `29-machine-photo` после проверки владельцем и синхронизировать спеки `catalog`, `workout`, `app-quality`.
