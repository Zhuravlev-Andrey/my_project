# Proposal: исправление серии успехов после применения рекомендации

## Why

После применения рекомендации на повышение или снижение текущая тренировка выпадает из следующей
серии успехов: новый максимум получает `set_on` в момент нажатия «Применить», а `started_at`
сессии был создан раньше, и `consecutiveSuccesses` с условием `startedAt > seriesFloor` её
исключает. На практике владелец применяет повышение в начале тренировки, выполняет её на новом
максимуме со статусом `ABOVE`, но система не засчитывает этот успех: рекомендация приходит на
тренировку позже, чем должна. Та же граница по времени затрагивает применение снижения и
отклонение рекомендации.

## What Changes

- Граница серии успехов привязывается к началу сессии, в которой применена или отклонена
  рекомендация: новый максимум и отметка отклонения получают время `started_at` текущей сессии,
  а серия включает сессии с `started_at >= seriesFloor`.
- Тренировка, на которой применена рекомендация и которая выполнена на новом максимуме со статусом
  `ABOVE`, становится первым успехом новой серии; прошлые тренировки до применения в серию не
  входят.
- Отклонение рекомендации обнуляет серию, но не выбрасывает текущую тренировку из новой серии.
- Обновляются спека `progression`, решение `R-109`, расхождение `C-27`, `docs/state/current.md` и
  тесты; версия приложения повышается как hotfix-изменение поведения.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

- `progression`: серия успехов после применения повышения/снижения и отклонения рекомендации
  включает тренировку, в которой действие выполнено, если она завершена со статусом `ABOVE`.

## Impact

- `domain/progression/ProgressionRepository.kt` — сигнатуры `applyRecommendation` и
  `rejectRecommendation` с временем начала сессии.
- `domain/progression/ProgressionModels.kt` — включительная граница серии в
  `ProgressionCalculator.consecutiveSuccesses`.
- `data/progression/ProgressionRepositoryImpl.kt` — запись `set_on` и отметки отклонения по
  времени начала сессии.
- `ui/workout/WorkoutSessionViewModel.kt`, `ui/navigation/AppNavHost.kt` — передача
  `session.startedAt` из активной сессии.
- Тесты `ProgressionCalculatorTest`, `ProgressionRepositoryImplTest`, `WorkoutSessionViewModelTest`,
  `FakeProgressionRepository`.
- `openspec/changes/34-fix-series-after-recommendation/specs/progression/spec.md`,
  `docs/product/decisions.md` (R-109), `docs/state/conflicts.md` (C-27),
  `docs/state/current.md`, `docs/state/testing-report.md`.
- Схема Room и формат JSON-бэкапа не меняются.

## Out of scope

- Переписывание уже сохранённых `exercise_max.set_on` и отметок отклонения в `SharedPreferences`.
- Изменение расчёта весов, порогов перерыва, правил статусов и интерфейса рекомендации.
- Изменение схемы Room, миграции и формата JSON-бэкапа.
- Публикация в Google Play и вопросы Q-37…Q-41 (R-90).
