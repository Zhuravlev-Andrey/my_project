# Tasks

## 1. Навигация R-81

- [x] 1.1 Переставить пункты нижней навигации в `AppNavHost` в порядок «Тренировки», «Упражнения»,
  «Тренажёры», «Правила», «Ещё»; вынести подписи в `strings.xml` (`nav_*`); проверить сборку
  `./gradlew assembleDebug` и ручной порядок вкладок.
- [x] 1.2 Добавить в `AppScreen` маршрут `DATA`, пункт «Данные» в `MoreScreen` и `BackHandler`
  «Данные» → «Ещё»; проверить ручной сценарий «Ещё» → «Данные» → «Назад».

## 2. Экран «Данные» (SC-21)

- [x] 2.1 Реализовать `ui/more/DataScreen` с заголовком «Данные», текстами `data_local_only` и
  `data_export_after_mvp`, без кнопок экспорта/импорта; обернуть содержимое в `verticalScroll`;
  добавить строки в `strings.xml`; проверить сборку.
- [x] 2.2 Добавить instrumented-тест `DataScreenTest` (заголовок, оба текста, отсутствие кнопок
  экспорта/импорта) и Compose-тест `AppNavHostTest` на порядок вкладок и переход «Ещё» → «Данные»;
  проверить `./gradlew compileDebugAndroidTestKotlin`.

## 3. Офлайн, backup, тема, платформа

- [x] 3.1 Добавить JVM-тест `ManifestPolicyTest`: `AndroidManifest.xml` не содержит
  `android.permission.INTERNET`, содержит `allowBackup="false"`, `fullBackupContent="false"` и
  правила `dataExtractionRules`; `Theme.kt` не использует `darkColorScheme`; `build.gradle.kts`
  содержит `minSdk = 24` и `targetSdk = 37`; проверить `./gradlew test --tests "*ManifestPolicy*"`.

## 4. Доступность и локализация нового UI

- [x] 4.1 Проверить и при необходимости поправить `MoreScreen`/`DataScreen`: цели касания не
  меньше 48 dp, порядок обхода сверху вниз, русские подписи из ресурсов; проверить визуально при
  масштабе шрифта 200 %.

## 5. Проверка и документация

- [x] 5.1 Прогнать `./gradlew build lintDebug test compileDebugAndroidTestKotlin` и
  `connectedAndroidTest` на эмуляторе API 37; исправить падения.
- [x] 5.2 Обновить `docs/state/current.md` (этап 6, `06-add-app-quality`: навигация R-81, «Данные»,
  офлайн/тема/доступность) и отметить, что R-81 закрыт.

## Workflow follow-up

- После проверки change владельцем — заархивировать `06-add-app-quality` (`openspec archive`) и
  обновить статус в `docs/state/roadmap.md`.
