# Tasks

## 1. Базовая линия и отчёт

- [x] 1.1 Удалить шаблонные `ExampleUnitTest`/`ExampleInstrumentedTest`, выполнить базовый прогон
  `./gradlew build lintDebug test assembleRelease` и `./gradlew compileDebugAndroidTestKotlin`
  (и `connectedDebugAndroidTest`, если доступен эмулятор/устройство); создать
  `docs/state/testing-report.md` с окружением, датой, командами и результатами базовой линии.
  Проверка: отчёт содержит команды и фактические результаты, `./gradlew build lintDebug test`
  зелёный.

## 2. Изоляция данных и E2E-сценарии

- [x] 2.1 Добавить в `AppContainer` необязательные параметры для `AppDatabase` и
  `RecommendationRejectionStore` с прежними продакшен-дефолтами; добавить тестовый помощник
  in-memory Room + in-memory store с закрытием БД после теста; убедиться, что существующие JVM-
  и instrumented-тесты не изменили поведения. Проверка: `./gradlew test
  compileDebugAndroidTestKotlin` и `connectedAndroidTest` зелёные.
- [x] 2.2 Добавить `WorkoutCycleE2ETest` (Compose UI + `AppNavHost` + реальные репозитории +
  in-memory Room): старт тренировки → сохранение подхода → завершение тренировки с весом тела →
  запись в «Завершённых тренировках» → отображение в «Прогрессе». Проверка: тест проходит на
  эмуляторе/устройстве через `connectedDebugAndroidTest`, результат и число проверок отражены в
  `docs/state/testing-report.md`.
- [x] 2.3 Добавить `SessionRecoveryAndHistoryDeletionE2ETest`: восстановление незавершённой
  сессии через «Продолжить» и удаление тренировки с историей через UI с сохранением завершённой
  сессии в списке. Проверка: тест проходит через `connectedDebugAndroidTest`, результат отражён в
  `docs/state/testing-report.md`.

## 3. Доступность (a11y)

- [x] 3.1 Провести аудит семантики и целей касания ключевых экранов и диалогов; добавить
  Compose-тесты минимальных размеров целей касания 48×48 dp и непустых подписей/семантики
  интерактивных элементов, исправить найденные нарушения (подписи иконочных действий, графика
  максимума, таймера, статусов). Проверка: новые/обновлённые a11y-тесты проходят в
  `connectedDebugAndroidTest`, результаты и исправления занесены в
  `docs/state/testing-report.md`.
- [x] 3.2 Добавить тесты ключевых экранов при масштабе шрифта 200 % (`LocalDensity` с
  `fontScale = 2f`) и исправить критичные случаи обрезки/недоступности действий. Проверка:
  тесты проходят в `connectedDebugAndroidTest`, итог зафиксирован в
  `docs/state/testing-report.md`.
- [x] 3.3 Добавить автоматический тест контраста WCAG AA (4,5:1 для обычного текста, 3:1 для
  крупного) для семантических статусных пар и токенов светлой темы; при расхождении привести цвета
  к `docs/ux/design-system.md`. Проверка: тест проходит в `./gradlew test` или
  `connectedDebugAndroidTest`, значения и результат отражены в `docs/state/testing-report.md`.

## 4. Безопасность и приватность

- [x] 4.1 Расширить policy-тесты (`ManifestPolicyTest` и/или новый security policy-тест):
  отсутствие любых `<uses-permission>`, единственный экспортируемый компонент — `MainActivity` с
  `LAUNCHER`, `allowBackup=false`/`fullBackupContent=false`, исключения всех доменов в
  `dataExtractionRules` для cloud-backup и device-transfer, отсутствие сетевых/аналитических
  зависимостей в `gradle/libs.versions.toml`. Проверка: `./gradlew test` зелёный, результат и
  ручная проверка секретов/версий зависимостей зафиксированы в `docs/state/testing-report.md`.
- [x] 4.2 Проверить release-сборку с R8 (`./gradlew assembleRelease`) и отсутствие сетевых
  разрешений/утечек данных по итогам аудита; зафиксировать результат и ограничение по офлайн-
  проверке CVE в `docs/state/testing-report.md`. Проверка: `assembleRelease` успешен, отчёт
  содержит раздел безопасности.

## 5. Производительность

- [x] 5.1 Добавить `PerformanceSmokeTest` (instrumented) на реалистичном наборе данных в
  in-memory Room: замер `loadSession`, истории/завершённых сессий и `loadProgress` через
  `SystemClock.elapsedRealtime()`, логирование значений и щедрые верхние границы против
  деградаций. Проверка: тест проходит через `connectedDebugAndroidTest`, замеры занесены в
  `docs/state/testing-report.md`.
- [x] 5.2 Провести замер холодного старта и прокрутки списков на доступном эмуляторе/устройстве
  (или зафиксировать недоступность устройства в известных проблемах), оценить необходимость
  baseline profile и записать результаты и решение в `docs/state/testing-report.md`. Проверка:
  раздел производительности отчёта содержит команды/значения или явную причину их отсутствия.

## 6. Ручная матрица, итоги и документация

- [x] 6.1 Подготовить и выполнить доступную часть матрицы ручной проверки (API 24 и API 37,
  TalkBack, авиарежим, переустановка/backup, масштаб 200 %, поворот/восстановление): результаты и
  непроверенные пункты занести в `docs/state/testing-report.md` и список известных проблем.
  Проверка: матрица в отчёте заполнена, каждый пункт имеет результат или причину непроверки.
- [x] 6.2 Свести итоги в `docs/state/testing-report.md` (покрытие ключевых сценариев, оценка
  Exit-критерия этапа 7), обновить `docs/architecture/tech-context.md` актуальными командами и
  структурой тестов; проверить, что документированные команды запускаются как написано.
  Проверка: отчёт завершён, `./gradlew build lintDebug test compileDebugAndroidTestKotlin`
  зелёный.
- [x] 6.3 Обновить `docs/state/current.md` (текущий этап, активный change, известные проблемы,
  следующие шаги) и проверить `openspec validate 17-testing-and-quality --strict
  --no-interactive`. Проверка: валидация change проходит, `current.md` отражает актуальный срез.

## Workflow follow-up

- Провести verify и ревью владельцем, затем заархивировать change через OpenSpec.
- После выполнения Exit-критерия этапа 7 отметить его `done` и дату в `docs/state/roadmap.md`.
