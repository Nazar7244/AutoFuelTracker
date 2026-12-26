# AutoFuel Tracker — Жоба есебі (ПМУА 007-26 бойынша)

> Бұл файлды PDF форматқа экспорттап (мысалы, Word / Google Docs / VS Code арқылы) тапсыруға болады.

## 1. Жоба туралы жалпы ақпарат
- **Тақырыбы:** №5. Трекер расхода топлива и ТО автомобиля (Отын шығыны мен көліктің ТҚ бақылаушысы)
- **GitHub репозиторий сілтемесі:** `https://github.com/<сіздің-аккаунтыңыз>/AutoFuelTracker`
- **APK файлы:** `app-debug.apk` (Android Studio → Build → Build Bundle(s) / APK(s) → Build APK(s))
- **Рөлдерді бөлу:** *(Топпен жасасаңыз әр мүшенің рөлін, жеке жасасаңыз «Жеке жоба — Full-stack Android әзірлеуші» деп жазыңыз)*

## 2. Технологиялық стек және Архитектура (MVVM + Offline-First)
- **Тіл:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3 (NavigationBar, 4 экран)
- **Дерекқор (Offline-first):** Room (`AppDatabase`, `CarProfileDao`, `RefuelDao`, `MaintenanceDao`, `FuelPriceDao`)
- **Желі:** Retrofit 2 + OkHttp + Gson (`FuelPriceApiService`)
- **Асинхрондылық:** Kotlin Coroutines + `StateFlow` (`SharingStarted.WhileSubscribed(5000)`)
- **Фондық тапсырма:** WorkManager (`OilChangeReminderWorker` — күнделікті май ауыстыру интервалын тексеру және хабарлама жіберу)
- **Сапа және тестілеу:** JUnit 4 + `kotlinx-coroutines-test` + `MockWebServer` (Unit-тесттер), **LeakCanary 2.14** (жад ағып кетуін тексеру)

## 3. Қателерді өңдеу және Offline-First дәлелдері
1. Интернет өшірілгенде (`IOException`) қосымша құламайды: `FuelTrackerRepositoryImpl` Room кэшінен соңғы сақталған отын бағаларын (`FuelPriceDao`) қайтарады және UI-да ескерту баннерін (`StatusBanner`) көрсетеді.
2. Сервер таймауты (`SocketTimeoutException`), HTTP қателері (`HttpException`), немесе бос жауап (`prices == []`) келгенде кэш деректері сақталады.
3. **Скриншоттарды осы жерге қосыңыз:**
   - Android Studio **Profiler** (Memory) скриншоты немесе **LeakCanary** «0 retained objects / No leaks» скриншоты.
   - `./gradlew test` сәтті өткені туралы скриншот.

## 4. ИИ-құралдарды қолдану туралы декларация (ПМУА 007-26 регламенті бойынша)
Осы жобаны әзірлеу барысында ПМУА 007-26 талаптарына сәйкес келесі жасанды интеллект құралдары қолданылды:
- **Құрал атауы:** Antigravity AI (Google Deepmind / Gemini)
- **Қандай тапсырмалар үшін қолданылды:**
  1. Жоба архитектурасын (MVVM, Room + Retrofit Offline-first репозиторий үлгісін) жобалау.
  2. Jetpack Compose экрандарының (Material 3) бастапқы версткасын және қазақша интерфейсті құру.
  3. `FuelCalculator` және `FuelTrackerRepositoryImpl` модульдеріне арналған JUnit + `MockWebServer` тесттерін жазу.
  4. Есеп құрылымын және қорғауға дайындық сұрақтарын рәсімдеу.
- **Студенттің тексеруі мен үлесі:** Барлық генерацияланған код Android Studio-да тексерілді, компиляцияланды, Unit-тесттер іске қосылды және жоба талаптарына сай бейімделді.

---

## 5. Қорғауға дайындық (Сұрақ-жауап шпаргалкасы)

1. **`StateFlow` қалай жұмыс істейді? (`MainViewModel.kt`)**
   - `StateFlow` — бұл әрқашан ағымдағы мәнді сақтайтын ыстық (hot) ағын. `MainViewModel` ішінде Room DAO-дан келетін 4 `Flow` (`observeCarProfile`, `observeRefuels`, `observeMaintenance`, `observeFuelPrices`) `combine` операторы арқылы біріктіріліп, `stateIn(..., SharingStarted.WhileSubscribed(5000), MainUiState())` көмегімен `StateFlow`-ға айналады. UI жағында `collectAsStateWithLifecycle()` экран фонында кеткенде жинауды тоқтатып, ресурсты үнемдейді.
2. **Room DAO және Offline-first қалай іске асырылған?**
   - Room-да `@Entity` (кестелер) және `@Dao` (сұраныстар) бар. Барлық оқу сұраныстары `Flow<List<...>>` қайтарады, сондықтан дерекқор өзгергенде UI автоматты түрде жаңарады. Retrofit-тен бағалар келгенде `fuelPriceDao.upsertAll(...)` арқылы Room-ға жазылады, ал интернет болмаса `FuelTrackerRepositoryImpl` `catch (e: IOException)` ішінде Room кэшінен деректі оқып қайтарады.
3. **Retrofit сұранысы және қателерді өңдеу (`FuelPriceApiService.kt`)**
   - `FuelPriceApiService` интерфейсі `@GET("prices.json")` арқылы `suspend fun getFuelPrices(): FuelPriceResponseDto` шақырады. `OkHttpClient` 8 секундтық таймаутпен бапталған. Қателер (`SocketTimeoutException`, `IOException`, `HttpException`, бос тізім) `NetworkResult.Error(message, cachedData)` класына оралып, UI-ға баннер түрінде беріледі.
4. **WorkManager не үшін және қалай қолданылды?**
   - `OilChangeReminderWorker` (`CoroutineWorker`) қосымша жабық болса да күніне 1 рет (`PeriodicWorkRequestBuilder`) фондық режимде іске қосылып, Room-нан көлік жүрісін тексереді. Егер май ауыстыруға 500 км-ден аз қалса, `NotificationManagerCompat` арқылы хабарлама шығарады.
5. **Жад ағып кетуін (Memory Leak) қалай тексердіңіз?**
   - `build.gradle.kts`-те `debugImplementation(libs.leakcanary.android)` қосылған. Қосымшаны іске қосқанда LeakCanary фондық режимде Activity/Fragment/ViewModel сілтемелерін бақылайды, ал `MainViewModel` ішінде `Context` сақталмайды (тек `WorkManager` шақыруда `applicationContext` қолданылады).
