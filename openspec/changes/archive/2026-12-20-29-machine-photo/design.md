# Design

## Context

См. `proposal.md` и дельты спек `catalog`, `workout`, `app-quality`. Текущее состояние,
которое определяет подход:

- Room-схема v6 (13 таблиц), миграции — явные `Migration(n, n+1)` в `DatabaseMigrations`,
  destructive fallback запрещён (ADR-011); `ManifestPolicyTest` требует отсутствия
  `<uses-permission>` и любых `provider` в манифесте.
- `MachineEntity` не содержит фото; `MachineDao.observeAll()` читает все поля `machine` для
  списка; `MachineRepository`/`MachineRepositoryImpl` — тонкий слой над DAO.
- JSON-бэкап (`data/backup/`) сериализует все таблицы в `BackupTables`, проверяет
  `formatVersion` и внешние ключи; `BackupFormat` тестируется JVM-тестом, `BackupRepositoryImpl`
  — instrumented-тестами. `formatVersion` сейчас 1; файл с версией новее поддерживаемой
  отклоняется (R-99, ADR-010).
- Сессия показывает одно упражнение на странице (`HorizontalPager`), `SessionExerciseView`
  уже содержит `machineId`; `WorkoutSessionViewModel.reload()` загружает данные по всем
  упражнениям сессии.
- UI не использует библиотек загрузки изображений; зависимости ограничены AndroidX/Compose/Room/
  корутинами/kotlinx.serialization (ADR-007, tech-context).
- `activity-compose` 1.8.0 содержит `PickVisualMedia`; `core-ktx` содержит `FileProvider`.

## Goals / Non-Goals

**Goals:**

- Хранить одно сжатое фото на тренажёр атомарно с БД, без сирот и без утяжеления списка
  тренажёров.
- Поддержать камеру и галерею без новых разрешений и без сети; обработать изображение до
  сохранения и не терять прежнее фото при ошибке.
- Показать фото в карточке тренажёра и в карточке упражнения активной сессии, не меняя
  завершённую историю.
- Включить фото в JSON-бэкап с сохранением совместимости чтения версии 1.

**Non-Goals:**

- Миниатюры в списке тренажёров, фото в истории, несколько фото, видеозаписи, кадрирование,
  pinch-zoom.
- Новые библиотеки загрузки изображений (Coil/Glide), новая система разрешений, сеть, облако.
- Изменение завершённых сессий и снимков истории.

## Decisions

### 1. Хранение: отдельная таблица `machine_photo`

Добавляется сущность `MachinePhotoEntity`:

- `machine_id: Long` — PK, он же FK на `machine(id)` с `ON DELETE CASCADE`;
- `jpeg: ByteArray` — сжатый JPEG (BLOB), не null.

Миграция v6→v7 создаёт таблицу явным SQL; версия `AppDatabase` и `APP_DATABASE_VERSION`
становятся 7, в `app/schemas/.../7.json` коммитится новая схема, `MigrationTest` дополняется
переходом 6→7 (существующие `machine` и `weight_option` сохраняются, новая таблица пуста).

`MachineDao` получает:

- `observePhoto(machineId): Flow<ByteArray?>` и `getPhoto(machineId): ByteArray?`;
- `upsertPhoto(MachinePhotoEntity)` (`@Upsert`), `deletePhoto(machineId)`;
- транзакционный `insertMachineWithPhoto(machine, jpeg?)` для нового тренажёра.

`MachineRepository` получает `observeMachinePhoto`, `getMachinePhoto`, `saveMachinePhoto`,
`deleteMachinePhoto`; `addMachine` получает необязательный `photoJpeg: ByteArray? = null`
(совместимо с текущими вызовами). Удаление тренажёра удаляет фото каскадом.

**Почему не другие варианты:**

- BLOB-колонка в `machine` — отклонено: `observeAll()` читал бы все фото списка.
- Файл в `filesDir` + путь в БД — отклонено: ломает атомарность импорта «заменить всё»,
  требует ручной очистки сирот и отдельной упаковки файлов в бэкап.
- SAF persistent URI — отклонено: разрешение может пропасть, файл не принадлежит приложению,
  экспорт/импорт усложняются.

### 2. Обработка изображения

В `domain/catalog` добавляется Android-независимый интерфейс
`MachinePhotoProcessor.process(raw: ByteArray): Result<ByteArray>`; реализация
`data/catalog/AndroidMachinePhotoProcessor` работает на `Dispatchers.Default`:

1. Проверка: непустой ввод, размер не больше 20 МБ; иначе понятная ошибка.
2. `BitmapFactory.Options.inJustDecodeBounds`, проверка положительных размеров и выбор
   `inSampleSize` (степень двойки), чтобы декодированный размер был близок к целевому, но не
   меньше.
3. Декодирование, чтение EXIF-ориентации через `ExifInterface(InputStream)` (API 24+),
   применение поворота/отражения, масштабирование с сохранением пропорций до длинной стороны
   1280 px.
4. Сжатие в JPEG с качеством 80; `Bitmap.compress` не пишет EXIF, поэтому геометки и прочие
   метаданные не сохраняются. Проверка размера результата (не более 2 МБ); освобождение
   промежуточных `Bitmap`.
5. Любая ошибка декодирования/кодирования возвращает `Result.failure` с русским сообщением; в UI
   показывается snackbar, прежнее фото не меняется.

Чтение исходных байтов из URI (галерея/камера) выполняет UI-маршрут на `Dispatchers.IO` с
лимитом 20 МБ: `contentResolver.openInputStream(uri)` копируется в память и закрывается сразу;
постоянное разрешение на URI не запрашивается.

### 3. Камера и галерея без разрешений

- **Галерея:** `ActivityResultContracts.PickVisualMedia` с `ImageOnly` (системный Photo Picker,
  на API 24+ фолбэк AndroidX на выбор документа); разрешения на хранилище не требуются.
- **Камера:** `ActivityResultContracts.TakePicture()` с URI от `FileProvider`
  (`androidx.core.content.FileProvider`) из `cacheDir/machine_photos/`; временный файл
  создаётся перед запуском камеры, после результата или отмены удаляется. Разрешение `CAMERA`
  в манифест не добавляется: при его объявлении пришлось бы запрашивать runtime-разрешение;
  контракт сам выдаёт камере временный доступ на запись URI.
- Манифест: один `<provider>` с `authorities="${applicationId}.fileprovider"`,
  `exported="false"`, `grantUriPermissions="true"` и `res/xml/file_paths.xml` только с
  `<cache-path name="machine_photo_cache" path="machine_photos/"/>`. Остальные компоненты и
  разрешения не меняются; `dataExtractionRules` уже исключают все домены.
- Если на устройстве нет приложения камеры или запуск не удался, показывается сообщение, прежнее
  фото сохраняется; при старте маршрута удаляются устаревшие временные файлы в
  `cacheDir/machine_photos/`.

Последовательность добавления/замены фото:

```mermaid
sequenceDiagram
    actor U as Владелец
    participant S as MachineDetailScreen/Route
    participant VM as MachineDetailViewModel
    participant P as MachinePhotoProcessor
    participant R as MachineRepository
    participant DB as Room

    U->>S: «Добавить фото» / «Заменить»
    alt Галерея
        S->>S: PickVisualMedia -> URI
    else Камера
        S->>S: temp-файл в cache + FileProvider URI -> TakePicture
    end
    S->>S: чтение байтов (лимит 20 МБ), IO
    S->>VM: onPhotoSelected(rawBytes)
    VM->>P: process(rawBytes)
    P-->>VM: JPEG 1280 px / ошибка
    alt Новый тренажёр
        VM-->>S: pendingPhotoJpeg (превью)
        U->>VM: save()
        VM->>R: addMachine(..., photoJpeg)
        R->>DB: транзакция machine + machine_photo
    else Существующий тренажёр
        VM->>R: saveMachinePhoto(id, jpeg)
        R->>DB: upsert machine_photo
    end
    S-->>U: превью обновлено / сообщение об ошибке
```

### 4. UI карточки тренажёра

- В `MachineDetailFormState`/VM добавляются состояние фотографии и флаг обработки:
  для существующего тренажёра фото приходит из `observeMachinePhoto(id)`, для нового — хранится
  в состоянии формы как `pendingPhotoJpeg`.
- В `MachineDetailScreen` блок фото размещается после полей «Название», «Базовый вес, кг»,
  «Заметка» перед кнопкой «Сохранить»:
  - нет фото — внутри блока фото поверхность-заглушка с действием «Добавить фото»; кнопки
    «Заменить» и «Удалить» не показываются;
  - есть фото — превью 4:3 со скруглением (`ContentScale.Crop`) и действия «Заменить» и
    «Удалить» (destructive-стиль для удаления); «Добавить фото» не показывается;
  - во время обработки — индикатор и недоступность действий.
- Для существующего тренажёра добавление/замена/удаление применяются сразу (как сетка весов);
  для нового фото сохраняется транзакционно вместе с тренажёром при «Сохранить». Удаление фото у
  нового тренажёра просто очищает `pendingPhotoJpeg`.
- Действия вызывают лямбды, переданные из `AppNavHost`-маршрута, где живут
  `rememberLauncherForActivityResult` и `FileProvider`; `MachineDetailScreen` остаётся
  тестируемым без Activity Result API.
- Новые пользовательские строки — только в `strings.xml`: «Фото тренажёра», «Добавить фото»,
  «Заменить», «Удалить фото», сообщения об ошибке чтения/обработки и `contentDescription` для
  превью и действий.

### 5. UI карточки упражнения в сессии

- `WorkoutSessionViewModel` получает `MachineRepository` в фабрике; при `reload()` для
  различных `machineId` упражнений сессии загружает сжатые байты фото и кладёт их в
  `WorkoutSessionUiState.machinePhotos: Map<Long, ByteArray>`. Хранятся только сжатые байты;
  декодирование — в UI.
- В `ExerciseCard` в строке с названием показывается миниатюра 72 dp (скругление 8 dp,
  `ContentScale.Crop`), если фото есть; при отсутствии фото блок не создаётся. Нажатие открывает
  полноэкранный диалог (`Dialog` с тёмным фоном, `Image` `ContentScale.Fit`, кнопка «Закрыть»,
  закрытие по нажатию на фото/вне и по системному «Назад»). Pinch-zoom не добавляется.
- Декодирование — отдельный Compose-хелпер `ui/components/MachinePhoto.kt`: `produceState` +
  `Dispatchers.Default` + `BitmapFactory.Options.inSampleSize` (миниатюра ~144 px, полноэкранный
  просмотр — по размеру экрана/до 1280 px). В `contentDescription` миниатюры — название
  тренажёра/упражнения, действие озвучивается как «Открыть фото тренажёра».
- История и детали завершённых тренировок не получают фото и не меняются.

### 6. JSON-бэкап: формат версии 2 и совместимость

- `BackupFormat.FORMAT_VERSION = 2`; поддерживаются версии 1 и 2. Файл с версией > 2 отклоняется
  с прежним сообщением «Файл создан более новой версией приложения»; версия < 1 —
  «Неподдерживаемая версия файла».
- `BackupTables` получает `@SerialName("machine_photo") val machinePhoto: List<MachinePhotoDto>? = null`.
  `MachinePhotoDto(machineId: Long, jpegBase64: String)`. Для версии 1 допускается отсутствие
  поля/пустой список; непустой список в версии 1 считается повреждённым файлом. Для версии 2
  список обязателен (может быть пустым).
- Кодирование Base64 — средствами Kotlin (`kotlin.io.encoding.Base64`, без новых зависимостей и
  без Android API в JVM-тестах). Валидация `BackupFormat.validate`: уникальность `machineId`,
  существование тренажёра, корректность Base64, непустой результат и лимит 2 МБ на фото.
  Дополнительно `BackupRepositoryImpl` в `previewImport` и `importFromJson` на
  `Dispatchers.IO` проверяет декодируемость JPEG через `BitmapFactory` (`inJustDecodeBounds`),
  чтобы повреждённое изображение отклонялось до подтверждения/замены.
- `BackupDao`: `getMachinePhotos`, `deleteMachinePhotos`, `insertMachinePhotos`; в `replaceAll`
  таблица `machine_photo` удаляется перед `machine` и вставляется после `machine` в той же
  транзакции. `sqlite_sequence` не затрагивается (у таблицы нет autoGenerate). `totalRecords`
  включает число фото, чтобы предпросмотр импорта показывал полное количество записей.
- Экспорт всегда пишет `formatVersion` 2 и `dbSchemaVersion` 7. Старая версия приложения
  отклоняет такой файл как более новый; новая версия читает файлы версии 1 без фото.

### 7. Тестирование

- JVM: `BackupFormatTest` (v1 без фото, v2 с фото, неверный Base64, дубликат/отсутствующий
  `machineId`, версия 3 отклоняется, `totalRecords`), `MachineRepositoryImplTest` (фото:
  добавление с тренажёром, замена, удаление, каскад), `MachineDetailViewModelTest` (выбор/ошибка/
  удаление/новый тренажёр), `WorkoutSessionViewModelTest` (загрузка фото в состояние),
  `ManifestPolicyTest` (один неэкспортируемый `FileProvider`, нет разрешений, `file_paths` —
  только cache-path).
- Instrumented: `MigrationTest` 6→7, `MachineDaoTest` (наблюдение/upsert/delete/каскад),
  `BackupRepositoryTest` (экспорт/импорт v2 с реальным JPEG, импорт v1, битое фото),
  `MachineDetailScreenTest` (блок фото и действия), `WorkoutSessionScreenTest` (миниатюра,
  полноэкранный просмотр, отсутствие фото), `AccessibilityAuditTest`/`FontScale200Test` для
  нового блока, E2E `JsonBackupE2ETest` (экспорт/импорт с фото).

## Risks / Trade-offs

- [Большое исходное изображение → OOM] → лимит 20 МБ, `inSampleSize` и лимит 1280 px; ошибка
  показывается пользователю, прежнее фото остаётся.
- [Рост JSON-бэкапа] → 1280 px JPEG 80 обычно 100–300 КБ, Base64 +33 %, лимит 2 МБ на фото;
  для личного справочника это приемлемо, ZIP/отдельные файлы усложнили бы формат.
- [Миграция v6→v7] → явный SQL и `MigrationTest`; destructive fallback запрещён; откат на
  старую версию приложения не предусматривается (ADR-011).
- [Поверхность `FileProvider`] → `exported=false`, только подкаталог кэша, временная выдача
  URI; `ManifestPolicyTest` фиксирует один provider и отсутствие разрешений.
- [Нет приложения камеры или отмена] → `ActivityNotFoundException`/ошибка обрабатываются
  сообщением, прежнее фото сохраняется; галерея остаётся доступной.
- [Временные файлы камеры] → удаление в `finally` после чтения/отмены и очистка устаревших
  файлов при открытии маршрута.
- [Память в сессии] → в состоянии только сжатые байты, декодирование с ресайзом для миниатюры;
  полноразмерное декодирование — только при открытии просмотра.
- [Совместимость бэкапа] → версия 1 читается, версия 2 отклоняется старыми версиями;
  отсутствие поля фото трактуется как ошибка только для версии 2.

## Migration Plan

1. Схема Room v6→v7: миграция создаёт `machine_photo`; существующие данные не меняются.
2. Формат JSON: экспорт переходит на `formatVersion` 2 и `dbSchemaVersion` 7; импорт принимает
   1 и 2.
3. Манифест: добавляется один неэкспортируемый `FileProvider`; разрешения не добавляются.
4. После релиза приложение устанавливается поверх 1.0.1 с миграцией v6→v7; откат — только
   выпуск исправленной сборки с повышенным `versionCode`, схема назад не откатывается. Перед
   выпуском сборки — `./gradlew test lintDebug assembleRelease` и проверка на устройстве.

## Open Questions

Нет.
