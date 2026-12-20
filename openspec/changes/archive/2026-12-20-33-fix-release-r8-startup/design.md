# Design

## Context

Release-сборка 1.1.1 с R8 падает до старта Activity в `androidx.startup.InitializationProvider`
(`ProcessLifecycleInitializer`) с `java.lang.IllegalAccessError`: обфусцированный класс `nl`
(исходно `kotlin.collections.CollectionsKt__MutableCollectionsJVMKt`) наследует
`kotlin.collections.h` (`CollectionsKt__IterablesKt`), при этом `nl` оказался в default-пакете, а
`kotlin.collections.h` — package-private. В `app/build.gradle.kts` для release включён
`optimization { enable = true; packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**") }`.
Отладка на эмуляторе API 37 подтвердила, что удаление `packageScope` (полная оптимизация R8)
устраняет падение: Activity переходит в `topResumedActivity`, в logcat нет `FATAL EXCEPTION`.

## Goals / Non-Goals

**Goals:**

- Вернуть работоспособный запуск подписанного release APK.
- Зафиксировать проверку запуска release APK в процессе и документации.

**Non-Goals:**

- Не менять UI, данные, зависимости и поведение фич.
- Не настраивать новый R8 keep-rule, если полная оптимизация R8 работает штатно.

## Decisions

### 1. Убрать частичный `packageScope` из release

Оставляем `optimization { enable = true }` (полный R8) и удаляем `packageScope`; по умолчанию
AGP использует `packageScope = ["**"]`, что отключает частичную/gradual-оптимизацию и не вызывает
описанный R8-дефект объединения Kotlin file facade. Это минимальное и откатываемое изменение
build-конфигурации; размер APK/R8 остаётся штатным. Альтернатива с keep-правилом для
`kotlin.collections.**` не устраняет корневую причину для других пакетов и увеличивает APK.

### 2. Версия и проверка запуска

- `versionCode 6`, `versionName "1.1.2"` — поверх уже установленной владельцем 1.1.1.
- После `./gradlew assembleRelease` установить APK на эмулятор API 37 (`adb install -r`), запустить
  `MainActivity`, убедиться, что Activity в `topResumedActivity` и в logcat нет `FATAL EXCEPTION`,
  затем выполнить `adb install -r` повторно (проверка обновления) и зафиксировать SHA-256.
- Проверить, что `./gradlew test lintDebug compileDebugAndroidTestKotlin` и `check_docs.py`
  проходят; `openspec validate 33-fix-release-r8-startup --strict --no-interactive`.

### 3. Документация

Обновить `docs/architecture/tech-context.md` (R8 без `packageScope`), `docs/product/decisions.md`
(R-108), `docs/state/conflicts.md` (C-26: заявленный проверенный R8-release падал при старте),
`docs/state/testing-report.md` и `current.md` (новый APK, SHA-256, проверка запуска).

## Risks / Trade-offs

- [Полная оптимизация R8 вместо `packageScope`] → возможное незначительное изменение размера APK
  и времени сборки; проверяется `assembleRelease` и запуском на эмуляторе.
- [Ручная проверка на телефоне] → автоматически проверен запуск на эмуляторе API 37; финальная
  проверка на реальном устройстве владельца (Android 12) остаётся за владельцем.
