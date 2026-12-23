# Proposal: компактное расположение поля над клавиатурой

## Why

После change `40` (`1.1.4`) владелец подтвердил, что поле «Новая ступень, кг» больше не
перекрывается клавиатурой, но между блоком ввода и клавиатурой остаётся слишком большое пустое
пространство. Причина — запас 64 dp в `ImeAwareFieldGroup` и спейсер 80 dp внизу форм, введённые
в change `40`; на корректных IME-insets они избыточны. На эмуляторе API 37 с реальной Gboard
штатная прокрутка без дополнительного запаса даёт зазор 42 px (~16 dp) и поле целиком видно.

## What Changes

- Убираются запас 64 dp в `ImeAwareFieldGroup` и `ImeScrollBottomSpacer()` из прокручиваемых
  форм; остаётся единый стандарт `ImeAwareFieldGroup` + `LocalImeHeight` и исправленный порядок
  insets в `AppNavHost` (R-115, R-116).
- Требование `app-quality` о запасе не менее 56 dp заменяется требованием компактного
  расположения: поле и связанные кнопки видны над клавиатурой с небольшим зазором (не более
  32 dp на устройствах с корректными IME-insets), без дополнительных спейсеров.
- Версия повышается до `versionCode 9` / `versionName "1.1.5"`; обновляются debug- и
  release-сборки.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `app-quality`: требование «Запас пространства над клавиатурой» заменяется требованием
  компактного расположения поля над клавиатурой.

## Impact

- `ui/components/ImeFieldGroup.kt` и формы тренажёра, упражнения, правила, тренировки, сессии.
- `app/build.gradle.kts` (версия).
- `docs/product/decisions.md` (R-118), `docs/state/conflicts.md` (C-35),
  `docs/ux/design-system.md`, `docs/ux/screens.md`, `docs/state/testing-report.md`,
  `docs/state/current.md`, release-артефакт.
- Схема Room, JSON, логика и навигация не меняются.

## Out of Scope

- Повторное изменение порядка insets в `AppNavHost` и стандарта `ImeAwareFieldGroup`.
- Изменение вёрстки форм, не связанных с клавиатурой.
- Поддержка устройств, где IME-insets полностью отсутствуют (отдельное решение).
