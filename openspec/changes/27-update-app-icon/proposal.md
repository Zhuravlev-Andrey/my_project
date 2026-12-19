# Proposal: обновление иконки приложения

## Why

После обновления дизайн-системы (R-92) приложение использует сине-стальную палитру
(`primary #0061A4`), но иконка всё ещё построена на старой фиолетовой палитре: фон адаптивной
иконки `ic_launcher_background` — `#6650A4`, а иконка магазина и feature graphic в
`docs/release/store-assets/` — фиолетовые. Иконка выглядит оторванной от интерфейса и brand-цвета
приложения.

## What Changes

- Адаптивный фон `ic_launcher_background` переводится на `primary #0061A4`; белая гантель
  `ic_launcher_foreground` сохраняется как бренд-знак, монохромная иконка остаётся на том же
  векторе.
- Legacy-иконки `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher(.png|_round.png)`
  перегенерируются в новой палитре.
- Store-assets `docs/release/store-assets/play-icon-512.png` и
  `docs/release/store-assets/feature-graphic-1024x500.png` обновляются с фиолетового фона на
  сине-стальной `#0061A4` с сохранением текущей композиции и белого бренд-знака.
- В `docs/ux/design-system.md` фиксируется правило: иконка приложения использует `primary` и
  белый бренд-знак; в `docs/release/release-checklist.md` отмечается обновлённая иконка.
- Добавляется проверка ресурсов/ассетов на отсутствие старого фиолетового `#6650A4` и на
  соответствие иконки палитре `#0061A4`.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `app-quality`: брендированная иконка приложения соответствует палитре дизайн-системы
  (`primary #0061A4`, белый бренд-знак), включая adaptive, legacy и store-ассеты.

## Impact

- `app/src/main/res/drawable/ic_launcher_background.xml`, `ic_launcher_foreground.xml`,
  `app/src/main/res/mipmap-*/ic_launcher*.png`.
- `docs/release/store-assets/play-icon-512.png`, `feature-graphic-1024x500.png`.
- `docs/ux/design-system.md`, `docs/release/release-checklist.md`, `docs/product/decisions.md`,
  `openspec/specs/app-quality/spec.md`.
- Тест/проверка ресурсов и ассетов.

## Out of scope

- Перерисовка логотипа/бренд-знака, смена названия приложения и новая композиция feature graphic.
- Изменение adaptive-icon формата, добавление новых плотностей или анимации иконки.
- Тёмная тема и отдельная тёмная вариация иконки.
- Загрузка в Google Play и обновление карточки магазина (после MVP, R-90).
