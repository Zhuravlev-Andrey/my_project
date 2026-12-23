# Design

См. `proposal.md`.

## Решение

- `ImeAwareFieldGroup` возвращается к штатному `requester.bringIntoView()` без расширенного
  `Rect` и без `ImeScrollBottomSpacer()`; убираются связанные импорты и вызовы во всех формах.
- Сохраняются исправления change `38`–`39`: `imePadding()` первым в цепочке корневого `Box`,
  `LocalImeHeight` из `WindowInsets.ime` до потребления insets, `ImeAwareFieldGroup` с
  `BringIntoViewRequester` по фокусу и высоте IME.
- Версия `versionCode 9` / `versionName "1.1.5"`.

## Проверка

- `ImeFieldGroupTest` проверяет видимость поля и кнопки в пределах вьюпорта при росте
  `LocalImeHeight` и при фокусе с открытой клавиатурой (без проверки большого зазора).
- На эмуляторе API 37 с реальной Gboard: поле «Новая ступень, кг» `[42,1307][723,1475]`, окно
  IME начинается с `1517` — зазор 42 px (~16 dp), поле и кнопка целиком видны.
- Профильные UI-тесты форм, `AppNavHostTest`, `./gradlew test lintDebug`.
- Release APK `1.1.5` собирается, устанавливается и запускается на эмуляторе; ручная проверка
  владельцем на реальном устройстве.
