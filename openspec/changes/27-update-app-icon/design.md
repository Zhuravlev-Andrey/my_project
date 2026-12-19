# Design

## Context

См. `proposal.md` — Why. Сейчас `ic_launcher_background.xml` залит `#6650A4`, foreground — белая
гантель из пяти прямоугольников, `ic_launcher_round.xml` и `ic_launcher.xml` ссылаются на те же
drawable и используют `foreground` как `monochrome`. Legacy-иконки в `mipmap-*` и ассеты
`docs/release/store-assets/` также собраны на старой фиолетовой палитре; новые зависимости и
изменения модели данных не требуются.

## Goals / Non-Goals

**Goals:**

- Привести adaptive, legacy и store-иконки к палитре R-92 (`primary #0061A4`, белый знак).
- Сохранить имена ресурсов, плотности, размеры store-ассетов и текущую композицию.
- Закрепить соответствие палитре автоматической проверкой.

**Non-Goals:**

- Новый логотип, новая композиция feature graphic, тёмная вариация иконки.
- Изменение adaptive-icon формата, манифеста и зависимостей проекта.

## Decisions

### 1. Цвета и векторы

`ic_launcher_background.xml` получает заливку `#0061A4` (`Primary` из R-92). Белый
`ic_launcher_foreground.xml` и его использование как `monochrome` сохраняются: гантель —
текущий бренд-знак, контраст белого на `#0061A4` — 6,47:1. Альтернатива — градиент или новый
символ — отклонена: это переработка логотипа, выходящая за рамки change.

### 2. Legacy-иконки

Все `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` и `ic_launcher_round.png`
перегенерируются с той же геометрией: фон `#0061A4`, белая гантель, соответствующие размеры
48/72/96/144/192 px и формы (квадрат/круг). Имена файлов и плотности не меняются.

### 3. Store-ассеты

`play-icon-512.png` (512×512, RGBA) и `feature-graphic-1024x500.png` (1024×500, RGBA)
перекрашиваются в `#0061A4` с сохранением композиции и белого знака; размеры и формат остаются
прежними. Дополнительные ассеты и новые размеры не добавляются.

### 4. Проверка

Добавляется JVM-тест `AppIconAssetsTest`: читает `ic_launcher_background.xml` и PNG-ассеты,
проверяет наличие `#0061A4` и отсутствие `#6650A4` в XML/пикселях и совпадение размеров
store-ассетов. Проверка не требует устройства и запускается в `./gradlew test`.

## Risks / Trade-offs

- [Старые иконки остаются в кэше лаунчера Android] → переустановить debug/release APK и
  проверить adaptive и legacy иконки на эмуляторе/устройстве.
- [PNG перегенерированы с другой геометрией или краями] → сохранять размеры и проверять
  визуально/тестом размеры и цвета.
- [Store-ассеты разойдутся с APK] → обновлять их в том же change и проверять единый `#0061A4`.

## Migration Plan

1. Обновить adaptive-фон и перегенерировать legacy/store PNG.
2. Обновить `docs/ux/design-system.md`, `docs/release/release-checklist.md`,
   `docs/product/decisions.md` (R-93) и `openspec/specs/app-quality/spec.md`.
3. Прогнать `./gradlew test lintDebug connectedDebugAndroidTest`, `openspec validate`,
   `python3 scripts/check_docs.py`.

Откат — возврат предыдущих drawable/PNG и записей документации; данные и схема БД не меняются.
