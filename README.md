# RuStoreLike

Учебный Android-клиент каталога приложений в стиле RuStore. Проект собран на Kotlin + Jetpack
Compose и реализует витрину, категории, поиск, карточку приложения, просмотр скриншотов, онбординг и
установку APK через `PackageInstaller` в фоне.

Источник данных сейчас локальный: каталог, иконки, скриншоты и APK лежат в `app/src/main/assets`,
поэтому приложение работает без внешнего backend.

<img height="400" alt="Onboarding" src="https://github.com/viktor-coffer/RuStoreLike/raw/main/docs/pics/photo_1_2026-07-02_18-22-40.jpg"><img height="400" alt="Витрина" src="https://github.com/viktor-coffer/RuStoreLike/raw/main/docs/pics/photo_2_2026-07-02_18-22-40.jpg"><img height="400" alt="Фильтрация" src="https://github.com/viktor-coffer/RuStoreLike/raw/main/docs/pics/photo_3_2026-07-02_18-22-40.jpg"><img height="400" alt="Карточка" src="https://github.com/viktor-coffer/RuStoreLike/raw/main/docs/pics/photo_4_2026-07-02_18-22-40.jpg"><img height="400" alt="Поиск" src="https://github.com/viktor-coffer/RuStoreLike/raw/main/docs/pics/photo_5_2026-07-02_18-22-40.jpg">

## Что реализовано

- Онбординг с сохранением первого запуска в `DataStore`
- Витрина приложений с фильтрацией по категориям: Финансы, Инструменты, Игры, Государственные,
  Транспорт
- Экран списка категорий
- Поиск с подсказками, debounce и показом популярных приложений при пустом результате
- Карточка приложения с описанием, возрастным рейтингом, кнопкой установки/открытия/удаления и
  горизонтальным списком скриншотов
- Полноэкранный просмотрщик скриншотов
- Фоновая установка APK через foreground service
- Удаление через `PackageInstaller`
- Обработка ошибок загрузки через экран ошибки, snackbar и pull-to-refresh на основных экранах

## Архитектура

Проект использует `Clean Architecture` + `MVVM` и один модуль `:app`.

- `presentation/` — Compose-экраны, `ViewModel`, навигация, сервис установки, общие UI-компоненты
- `domain/` — модели, интерфейсы репозиториев и use case'ы
- `data/` — реализации репозиториев, local datasource, download/install pipeline, `DataStore`

DI построен на Hilt:

- `@HiltAndroidApp` в `RuStoreLikeApp`
- биндинги репозиториев в `SingletonComponent`
- `@AssistedInject` / `@AssistedFactory` там, где в `ViewModel` нужны runtime-параметры (`appId`,
  фильтр категории)

Навигация сделана на `Navigation3`:

- `RSLNavKey` сериализован и хранит все экраны
- `NavigatedApp` собирает back stack и создает экраны через `NavDisplay`

## Технический стек

| Технология             | Версия     |
|------------------------|------------|
| Kotlin                 | 2.4.0      |
| Android Gradle Plugin  | 9.2.1      |
| Gradle                 | 9.5.1      |
| compileSdk / targetSdk | 37         |
| minSdk                 | 30         |
| Jetpack Compose BOM    | 2026.06.00 |
| Navigation3            | 1.1.3      |
| Lifecycle              | 2.11.0     |
| Hilt                   | 2.59.2     |
| DataStore Preferences  | 1.2.1      |
| Coil 3                 | 3.5.0      |
| Kotlin Serialization   | 1.11.0     |
| Kotlin Logging         | 8.0.4      |
| SLF4J Android          | 2.0.17-0   |

Также используются `Foreground Service`, `PackageInstaller`, `Flow`/`StateFlow`, `SharedFlow`,
`Coroutines`, `Material3` и `LifecycleService`.

## Интересные технические решения

- **DownloadRepositoryImpl** хранит состояние загрузок в `ConcurrentHashMap<String, DownloadTask>` и
  эмитит прогресс через `MutableStateFlow`. Загрузка идет из APK-asset'а в cache-файл, поэтому
  прогресс основан на реальных байтах, а не на заглушке. `subscriptionCount` используется для
  очистки задач после ухода всех подписчиков и уменьшения гонок при отписке.
- **InstallRepositoryImpl** держит отдельные потоки состояния по `packageName`, а также маппинги
  `sessionId → packageName`, `packageName → sessionId` и `packageName → Job`. Это позволяет
  независимо отслеживать install/uninstall для разных пакетов и аккуратно очищать состояние после
  терминальных событий.
- **InstallState** и `AppInstallationState` оформлены как `sealed interface`, а
  `ObserveAppInstallationUseCase` объединяет download- и install-flow и отдает более позднюю фазу с
  приоритетом установки над загрузкой.
- **InstallStatusReceiver** и `UninstallStatusReceiver` — `@AndroidEntryPoint`-receiver'ы с
  `exported=false`. Для колбэков `PackageInstaller` используются `PendingIntent.FLAG_MUTABLE` и
  чтение `Intent.EXTRA_INTENT` с учетом API 33+, что делает схему совместимой с современными
  требованиями Android.
- **ApkInstallationService** — `LifecycleService`, которое сразу уходит в foreground через
  `ServiceCompat.startForeground`, затем собирает `ObserveAppInstallationUseCase` и обновляет
  notification с sampled-прогрессом. Это позволяет установке не зависеть от экрана и не прерываться
  при уходе пользователя.
- **SearchViewModel** разделяет состояние ввода и состояние запроса: `query` идет через
  `debounce(300 ms)`, `distinctUntilChanged` и `collectLatest`, а отдельный `requestJob` отменяет
  устаревшие запросы при новом вводе.
- **Первый запуск** хранится в `DataStore`, а `NavigatedApp` ждет ненулевое значение
  `isFirstLaunchFlow` до выбора стартового экрана. Это убирает визуальное «мигание» между onboarding
  и main flow.
- **Refresh-состояния** на витрине, категориях и карточке приложения держатся отдельно от основного
  `Loading`-состояния, а ошибки обновления уходят в `SharedFlow` и показываются snackbar'ом.

## Сборка и запуск

- **Android Studio:** актуальный Android Studio с поддержкой AGP 9.2.1 и JDK 17
- **minSdk:** 30
- **targetSdk:** 37
- **compileSdk:** 37

Сборка debug APK:

```bash
./gradlew assembleDebug
```

На Windows:

```powershell
gradlew.bat assembleDebug
```

Для установки и теста на устройстве backend не нужен — все данные уже лежат в приложении. При первом
запуске на Android 13+ потребуется разрешение на уведомления, чтобы работал foreground service
установки.

## Известные ограничения

- Backend / сеть для каталога не подключены; источник данных — локальный mock datasource
- `DownloadRepositoryImpl` содержит `TODO()` для remote APK-источника

## Видео

[ССЫЛКА НА ВИДЕО](https://disk.yandex.ru/i/anzU4_aEl3ZiCw)
