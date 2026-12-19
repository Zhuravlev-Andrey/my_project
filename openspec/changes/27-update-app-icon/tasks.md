# Tasks

## 1. Adaptive-иконка

- [ ] 1.1 Обновить фон `app/src/main/res/drawable/ic_launcher_background.xml` на `#0061A4`, сохранить белый `ic_launcher_foreground` и `monochrome`; проверка — XML содержит `#0061A4` и не содержит `#6650A4`, `mipmap-anydpi-v26/ic_launcher*.xml` ссылаются на обновлённые drawable.

## 2. Legacy-иконки и store-ассеты

- [ ] 2.1 Перегенерировать `app/src/main/res/drawable/ic_launcher_background.xml`-совместимые legacy PNG `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` и `ic_launcher_round.png` с фоном `#0061A4` и белой гантелью; проверка — размеры 48/72/96/144/192 px сохранены, фон сине-стальной, старая фиолетовая заливка отсутствует.
- [ ] 2.2 Обновить `docs/release/store-assets/play-icon-512.png` и `feature-graphic-1024x500.png` на палитру `#0061A4` с сохранением композиции; проверка — размеры 512×512 и 1024×500, формат RGBA PNG, фон `#0061A4`, `#6650A4` отсутствует.

## 3. Проверка ресурсов

- [ ] 3.1 Добавить JVM-тест `AppIconAssetsTest`, проверяющий цвета иконки в drawable/PNG и размеры store-ассетов; проверка — `./gradlew test --tests "*AppIconAssetsTest*"` зелёный.

## 4. Документация и решение

- [ ] 4.1 Зафиксировать правило иконки в `docs/ux/design-system.md`, обновить `docs/release/release-checklist.md`, добавить решение R-93 в `docs/product/decisions.md` и дельту `app-quality` в `openspec/specs/app-quality/spec.md`; проверка — `python3 scripts/check_docs.py` зелёный.

## 5. Завершение

- [ ] 5.1 Выполнить `./gradlew test lintDebug connectedDebugAndroidTest`, `openspec validate 27-update-app-icon --strict --no-interactive`, `python3 scripts/check_docs.py`; проверка — все команды зелёные, adaptive/legacy иконки проверены на эмуляторе.
- [ ] 5.2 Обновить `docs/state/current.md` (активные changes и срез); проверка — `python3 scripts/check_docs.py` зелёный.

## Workflow follow-up

- Архивация change `27-update-app-icon` после проверки на устройстве/эмуляторе и ревью результата.
