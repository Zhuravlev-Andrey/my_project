# Карта экранов MVP

```mermaid
flowchart TD
    START[Запуск] --> NEXT[Следующая тренировка]
    START --> NAV[Навигация]

    NEXT --> WORKOUT[Экран тренировки]
    WORKOUT --> EXERCISE[Упражнение и подходы]
    WORKOUT --> TIMER[Таймер отдыха]
    WORKOUT --> FINISH[Завершение тренировки]
    WORKOUT --> SKIP[Пропуск/замена упражнения]

    NAV --> DIR[Справочники]
    DIR --> MACHINES[Тренажёры и сетки]
    DIR --> EXERCISES[Упражнения]

    NAV --> PLAN[Программа]
    PLAN --> WORKOUTS[Тренировки A/B]
    WORKOUTS --> SCHEME[Схема подходов]

    NAV --> HISTORY[История и календарь]
    HISTORY --> DETAILS[Детали сессии]
    HISTORY --> EXHIST[История упражнения]

    NAV --> PROGRESS[Прогресс]
    PROGRESS --> MAX[Максимум и график]
    PROGRESS --> RULE[Правило прогрессии]

    NAV --> DATA[Данные]
    DATA --> EXPORT[Экспорт JSON]
    DATA --> IMPORT[Импорт JSON]
```

Источник: `docs/ux/flows.md`, MVP из `docs/business/vision-scope.md`.
