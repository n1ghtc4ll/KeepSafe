# KeepSafe

Android-приложение для мониторинга пульса через Bluetooth Low Energy, интервальных тренировок и ведения антропометрического дневника.

## Стек

- **Язык и асинхронность** — Kotlin, Coroutines, Flow
- **UI** — Jetpack Compose, Material 3, Navigation 3
- **Архитектура** — MVVM, Clean Architecture
- **Внедрение зависимостей** — Koin
- **Хранение данных** — Room, DataStore Preferences
- **Работа с датчиками** — Android BLE API

## Структура проекта

[`app/src/main/java/com/example/cardioproject`](app/src/main/java/com/example/cardioproject)

```text
├── core/           Общие компоненты, Bluetooth, навигация и тема
├── workout/        Тренировки, таймер Табата, графики и история
├── settings/       Настройки, пульсовые зоны и профили Табата
└── anthrodiary/    Антропометрический дневник
```