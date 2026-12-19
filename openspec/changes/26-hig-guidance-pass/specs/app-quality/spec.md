# Spec Delta

## ADDED Requirements

### Requirement: Кросс-платформенные принципы HIG
Интерфейс MUST соответствовать применимым foundation-принципам Apple HIG (purpose, familiarity,
simplicity, craft, color, accessibility, layout, buttons, icons, lists, menus, alerts, feedback,
progress, charts) в трактовке Material 3. iOS-специфичные компоненты и материалы MUST NOT
переноситься. Чек-лист аудита и осознанные отклонения MUST быть зафиксированы в
`docs/ux/design-system.md`.

Источник: HIGAgentSkills, R-42, R-58, R-61.

#### Scenario: Аудит по принципам HIG
- **GIVEN** интерфейс после changes `19`–`25`
- **WHEN** выполняется финальный HIG-проход по HIGAgentSkills
- **THEN** для каждого применимого принципа зафиксирован результат, а найденные несоответствия
  исправлены в существующих экранах

#### Scenario: Отсутствие iOS-компонентов
- **WHEN** владелец проверяет итоговый интерфейс
- **THEN** используются компоненты и паттерны Material 3, а SF Symbols, iOS tab bar, Liquid Glass
  и другие iOS-специфичные элементы не применяются

#### Scenario: Доступность и обратная связь
- **GIVEN** проверяются кнопки, статусы, диалоги и графики
- **WHEN** владелец использует масштаб шрифта 200 % и TalkBack
- **THEN** текст не обрезается, цели касания не меньше 48×48 dp, состояния передаются не только
  цветом, а графики имеют текстовое описание
