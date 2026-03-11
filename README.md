# Mistake Challenge 🎯

Android-приложение для трекинга ошибок по проектам. Философия: ошибки — это путь к росту!

## Функциональность

### Проекты
- Создание проектов с названием и описанием
- Установка дневной нормы ошибок для каждого проекта
- Редактирование и удаление проектов

### Трекинг ошибок
- Добавление ошибок с кратким описанием
- Индивидуальный прогресс-бар для каждого проекта
- При достижении дневной нормы:
  - 🎊 Анимация фейерверка
  - 🔔 Звуковой сигнал
  - 🥳 Шуточное поздравление

### Общий прогресс
- Прогресс-бар вверху складывает прогресс по всем проектам
- При выполнении нормы по всем проектам — грандиозное поздравление "Вы супер ошибкомен!"

## Архитектура

```
app/
├── data/
│   ├── db/
│   │   ├── entity/   — Room entities (Project, Mistake)
│   │   ├── dao/      — DAO interfaces
│   │   └── AppDatabase.kt
│   └── repository/   — AppRepository
├── ui/
│   ├── main/         — MainActivity, ProjectAdapter
│   ├── project/      — ProjectDetailActivity, MistakeAdapter
│   ├── dialog/       — AddProjectDialog, AddMistakeDialog
│   └── views/        — FireworksView (кастомная анимация)
└── viewmodel/        — MainViewModel, ProjectDetailViewModel
```

**Stack:** Kotlin • Room • LiveData • ViewModel • ViewBinding • Material Design 3

## Сборка

```bash
./gradlew assembleDebug
```
