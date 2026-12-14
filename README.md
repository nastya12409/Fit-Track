# FitTrack

Android-застосунок для контролю харчування, тренувань, звичок та вимірів тіла.
Розроблено як лабораторна робота (Гуцалова Анастасія, група 23ПР2).

## Технології

| Компонент | Технологія |
|---|---|
| Мова | Kotlin |
| UI | Jetpack Compose + Material Design 3 |
| Архітектура | MVVM (шари `ui` / `domain` / `data`) |
| Локальна БД | Room (7 таблиць, 6 DAO, версія схеми 6) |
| Хмара | Cloud Firestore (лише засів розділів) |
| DI | Koin |
| Навігація | Navigation Compose (8 маршрутів) |
| Тести | JUnit (12 юніт-тестів) |

## Структура

```
app/src/main/java/com/example/fitnesstracker/
├── MainActivity.kt            # точка входу
├── FitTrackApp.kt             # Application + Koin-модулі
├── Models.kt                  # спільні доменні моделі
├── di/AppModules.kt           # модулі залежностей Koin
├── domain/                    # інтерфейси репозиторіїв (6)
├── data/                      # реалізації репозиторіїв (6) + мапери
│   └── local/                 # Room: 7 сутностей, 6 DAO
├── ui/
│   ├── screens/               # 12 файлів екранів і аркушів додавання
│   ├── viewmodel/             # 6 ViewModel + стани екранів
│   ├── components/            # 11 спільних компонентів
│   └── theme/                 # кольори, шрифти, форми, тема
```

## Збірка

```bash
./gradlew assembleDebug      # APK
./gradlew testDebugUnitTest  # юніт-тести
```

Вимоги: Android Studio (AGP + JDK 11+), `local.properties` зі шляхом до SDK
створюється автоматично.
