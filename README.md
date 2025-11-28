# 🌊 Never More Pay For Water

**Приложение для отслеживания расходов на водоснабжение и расчёта тепла в системе отопления**

---

## 📋 Описание проекта

**Never More Pay For Water** — это мобильное приложение на Android, которое помогает пользователям:

1. **Отслеживать города по геолокации** — сохранять координаты городов, получать текущую погоду через API
2. **Рассчитывать расход тепла на отопление** — анализировать использование тепловой энергии в зимний период на основе разницы температур батареи и исходящей воды
3. **Оценить фактическое использование тепла** — сравнить реальный расход с потерями в городской системе теплоснабжения

Приложение предназначено для жилищно-коммунального сектора и помогает оптимизировать расходы на коммунальные услуги.

---

## 🎯 Основные возможности

### 1. **Управление городами и погодой**
- ✅ Добавление города по названию (поддержка русского языка)
- ✅ Добавление города через тап на интерактивную карту (OpenStreetMap/Leaflet)
- ✅ Автоматическое определение координат города через API Nominatim
- ✅ Отображение текущей температуры через API Open-Meteo
- ✅ Список сохранённых городов с их геокоординатами

### 2. **Учёт тепловой энергии**
- ✅ Ежедневное логирование температур:
  - Температура батареи (система отопления)
  - Температура исходящей воды (из водопровода/водоёма)
  - Объём прошедшей воды в день (или использование среднего значения)
- ✅ Автоматический расчёт суточного расхода тепла в килокалориях (ккал)
- ✅ Фильтрация записей по месяцам (YYYY-MM формат)
- ✅ Экспорт данных в CSV для анализа в Excel

### 3. **Расчётная логика**
- Формула: **Q (ккал) = Объём (л) × ΔT (°C)**
  - ΔT = Температура батареи − Температура воды
- Суммирование суточных затрат за месяц
- Использование среднего суточного расхода из квитанции (месячный объём ÷ дни)

---

## 🏗️ Архитектура приложения

### Трёхслойная архитектура — Диаграмма

```
                    ┌──────────────────────────────────────────────────┐
                    │      АРХИТЕКТУРА ПРИЛОЖЕНИЯ ANDROID             │
                    └──────────────────────────────────────────────────┘


         ╔═══════════════════════════════════════════╗
         ║           FRONTEND (Presentation)         ║
         ║   ┌─────────────────────────────────────┐ ║
         ║   │    🎨 Android UI/UX Layer          │ ║
         ║   │  ✦ Material Design 3                │ ║
         ║   │  ✦ 3 Activities (Main/Add/Heat)    │ ║
         ║   │  ✦ XML Layouts                      │ ║
         ║   │  ✦ WebView + Leaflet Map           │ ║
         ║   └─────────────────────────────────────┘ ║
         ║         Main | Add | Heat Activities      ║
         ║         activity_*.xml Layouts            ║
         ╚═════════════════╤════════════════════════╝
                          │
                          ↓
         ╔═══════════════════════════════════════════╗
         ║      BUSINESS LOGIC (Controllers)        ║
         ║   ┌─────────────────────────────────────┐ ║
         ║   │    ⚙️ Java Logic Layer              │ ║
         ║   │  ✦ Networking (OkHttp)             │ ║
         ║   │  ✦ Calculations (Heat formulas)    │ ║
         ║   │  ✦ Data Processing                  │ ║
         ║   │  ✦ API Integrations                │ ║
         ║   └─────────────────────────────────────┘ ║
         ║    AddActivity | HeatActivity            ║
         ║    Business Rules & Workflows            ║
         ╚═════════════════╤════════════════════════╝
                          │
          ┌───────────────┼───────────────┐
          ↓               ↓               ↓


    ╔═══════════════════╗  ╔═══════════════════╗  ╔══════════════════╗
    ║   🗄️ DATABASE    ║  ║   🌐 EXTERNAL API ║  ║   ☁️ SERVICES    ║
    ║  SQLite Layer    ║  ║   (REST/HTTP)     ║  ║   Third-party    ║
    ╠═══════════════════╣  ╠═══════════════════╣  ╠══════════════════╣
    │                   │  │                   │  │                  │
    │ ✦ cities table   │  │ ✦ Nominatim API  │  │ ✦ Nominatim     │
    │ ✦ heat table     │  │ ✦ Open-Meteo API │  │ ✦ Open-Meteo    │
    │ ✦ CRUD ops      │  │ ✦ Leaflet/OSM    │  │ ✦ OpenStreetMap │
    │                   │  │                   │  │                  │
    │ DBCities.java    │  │ OkHttp Client    │  │ Geocoding        │
    │ StCity.java      │  │ JSON Parsing     │  │ Weather Data     │
    │ StHeat.java      │  │                   │  │ Map Tiles        │
    │                   │  │                   │  │                  │
    ╚═══════════════════╝  ╚═══════════════════╝  ╚══════════════════╝
       Local Storage          Network Layer         Remote Services


                          ↑               ↑               ↑
                          └───────────────┼───────────────┘
                                          │
                    ┌─────────────────────┴──────────────────┐
                    │      DATA LAYER (Persistence)        │
                    │   ✦ Cities stored in SQLite          │
                    │   ✦ Heat records cached locally      │
                    │   ✦ API responses processed          │
                    │   ✦ Offline capability               │
                    └──────────────────────────────────────┘
```

---

### 📊 Детальная диаграмма взаимодействия компонентов

```
╔════════════════════════════════════════════════════════════════════════╗
║                      NEVER MORE PAY FOR WATER                          ║
║                    APPLICATION ARCHITECTURE FLOW                       ║
╚════════════════════════════════════════════════════════════════════════╝


                            🎬 USER INTERFACE 🎬
                        (Material Design 3 Components)
┌──────────────────────────────────────────────────────────────────────┐
│                                                                        │
│  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐   │
│  │  MainActivity    │  │  AddActivity     │  │  HeatActivity    │   │
│  │  ┌────────────┐  │  │  ┌────────────┐  │  │  ┌────────────┐  │   │
│  │  │ ListView   │  │  │  │ EditText   │  │  │  │ EditText   │  │   │
│  │  │ Cities     │  │  │  │ WebView    │  │  │  │ ListView   │  │   │
│  │  │ List       │  │  │  │ Map        │  │  │  │ Temperature│  │   │
│  │  │            │  │  │  │ Buttons    │  │  │  │ Results    │  │   │
│  │  └────────────┘  │  │  └────────────┘  │  │  └────────────┘  │   │
│  └────────┬─────────┘  └────────┬─────────┘  └────────┬─────────┘   │
└───────────┼──────────────────────┼──────────────────────┼─────────────┘
            │                      │                      │
            │ User Interaction     │ User Input           │ User Data Entry
            ↓                      ↓                      ↓
            
┌──────────────────────────────────────────────────────────────────────┐
│                    🔧 BUSINESS LOGIC LAYER 🔧                        │
│                      (Java Controllers)                              │
├──────────────────────────────────────────────────────────────────────┤
│                                                                        │
│  AddActivity.java              HeatActivity.java                     │
│  ├─ findCoordinates()          ├─ addHeatEntry()                    │
│  ├─ reverseGeocode()           ├─ calculateKcal()                   │
│  ├─ fetchWeather()             ├─ filterByMonth()                   │
│  ├─ handleMapClick()           ├─ exportToCSV()                     │
│  └─ validateInput()            └─ calculateTotals()                 │
│                                                                        │
│  OkHttp Networking Client      Calculation Engine                    │
│  ├─ HTTP Requests              ├─ Temp Difference (ΔT)               │
│  ├─ JSON Parsing               ├─ Volume × ΔT Formula               │
│  ├─ Error Handling             ├─ Monthly Aggregation               │
│  └─ Async Callbacks            └─ CSV Export Logic                  │
│                                                                        │
└────────┬─────────────────────────────────────────┬───────────────────┘
         │                                         │
         │ Query/Insert/Update/Delete              │ API Calls
         │                                         │
         ↓                                         ↓

┌──────────────────────────────────────────────────────────────────────┐
│                      📡 DATA ACCESS LAYER 📡                         │
├──────────────────────────────────────────────────────────────────────┤
│                                                                        │
│  DBCities.java (DAO Pattern)                                         │
│  ├─ insertHeat()          ├─ selectHeatAll()                        │
│  ├─ insertCity()          ├─ selectHeatByMonth()                    │
│  ├─ updateHeat()          ├─ deleteHeat()                           │
│  └─ deleteCity()          └─ SQL Query Building                     │
│                                                                        │
│  Models:                                                              │
│  ├─ StCity.java (id, name, lat, lon, temperature, syncDate)         │
│  └─ StHeat.java (id, date, radiatorTemp, waterTemp, volumeLiters)   │
│                                                                        │
└──────┬──────────────────────────────────────────────────────┬────────┘
       │                                                      │
       │ CRUD Operations                          API Requests (OkHttp)
       ↓                                                      ↓


┌─────────────────────────────────────────────────────────────────────┐
│             🗄️  LOCAL STORAGE        🌐  REMOTE SERVICES          │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│  SQLite Database              Nominatim API                        │
│  (cities.db)                  ├─ Forward Geocoding                 │
│  ├─ cities table              │  (City name → Lat/Lon)            │
│  │ ├─ id                      └─ Reverse Geocoding                 │
│  │ ├─ name                       (Lat/Lon → City name)            │
│  │ ├─ lat                                                          │
│  │ ├─ lon                    Open-Meteo API                       │
│  │ ├─ temperature            ├─ Current Temperature               │
│  │ └─ syncdate               └─ Weather Data                      │
│  │                                                                  │
│  └─ heat table                OpenStreetMap + Leaflet              │
│     ├─ id                    ├─ Map Tiles                          │
│     ├─ date (ISO)            ├─ Interactive Map                    │
│     ├─ radiator_temp         └─ Tap-to-Pick Coordinates          │
│     ├─ water_temp                                                  │
│     └─ volume_liters                                               │
│                                                                      │
│  Database Version Control: v1 → v2 Migration                       │
│  (Added heat table without losing cities data)                     │
│                                                                      │
└────────────────────────────────────────────────────────────────────┘


                    🔄 FULL DATA FLOW EXAMPLE 🔄

User enters "Moscow" in AddActivity
         ↓
  OkHttp → Nominatim API (Forward Geocoding)
         ↓
 Returns: {lat: 55.75, lon: 37.62}
         ↓
  populate etLat & etLon fields
         ↓
  OkHttp → Open-Meteo API (Get Weather)
         ↓
 Returns: {temperature: 12.5°C}
         ↓
  Display: "🌡️ Температура: 12.5°C"
         ↓
 User clicks Save
         ↓
  DBCities.insertCity() → SQLite
         ↓
 City appears in MainActivity ListView
```

### Компоненты по слоям:

### Компоненты приложения

#### **Presentation Layer (Верстальщик)**
- **MainActivity.java** — главный экран, список городов
- **AddActivity.java** — форма добавления города
- **HeatActivity.java** — форма ввода и анализа данных о тепле
- **XML Layout файлы** — UI описание всех экранов
  - `activity_main.xml`
  - `add_activity.xml`
  - `activity_heat.xml`

#### **Business Logic Layer (Разработчик логики)**
- **AddActivity.java** — логика поиска городов, вызов API, вывод погоды
- **HeatActivity.java** — расчёты ккал, фильтрация, экспорт CSV
- **Networking** — OkHttp для запросов к Nominatim и Open-Meteo

#### **Data Layer (Backend разработчик)**
- **DBCities.java** — SQLite операции (CRUD)
  - Таблица `cities` — список городов с координатами
  - Таблица `heat` — записи о температурах и расходах
- **StCity.java** — модель данных города
- **StHeat.java** — модель данных записи о тепле

---

## 👥 Роли команды из 3 человек

### 1️⃣ **Верстальщик / UI/UX Developer**
**Ответственность:** Презентационный слой и пользовательский интерфейс

**Что делал:**
- Проектирование экранов приложения (wireframes/mockups)
- Создание XML layouts для всех активностей:
  - Главный экран со списком городов
  - Форма добавления города с инпутами для названия, координат
  - Форма учёта тепла с полями для ввода температур
- Дизайн Material Design 3 (цветовая схема, компоненты, типография)
- Настройка EditText, Button, Card компонентов
- Адаптивность UI под разные размеры экрана
- Интеграция WebView для интерактивной карты (Leaflet/OpenStreetMap)

**Файлы:**
```
res/layout/
├── activity_main.xml
├── add_activity.xml
├── activity_heat.xml
└── list_item.xml

res/values/
├── colors.xml (Material Design 3 палитра)
├── themes.xml
└── strings.xml (русский текст)

res/drawable/
└── edit_text_background.xml
```

---

### 2️⃣ **Backend Developer / Data Layer**
**Ответственность:** Управление данными и персистентностью

**Что делал:**
- Проектирование схемы SQLite базы данных
  - Таблица `cities`: id, name, temperature, lat, lon, flag, syncdate
  - Таблица `heat`: id, date, radiator_temp, water_temp, volume_liters
- Реализация DBCities.java (DAO паттерн):
  - Insert/Update/Delete операции для городов
  - Insert/Update/Delete операции для записей о тепле
  - Select методы с фильтрацией по месяцам
  - Query построение для сложных фильтраций
- Миграция базы данных (DATABASE_VERSION управление)
- Модели данных: StCity.java, StHeat.java
- Оптимизация запросов к БД

**Файлы:**
```
java/
├── DBCities.java (CRUD операции)
├── StCity.java (модель города)
└── StHeat.java (модель записи о тепле)
```

---

### 3️⃣ **Full-Stack / Integration Developer**
**Ответственность:** Интеграция внешних API, сетевые запросы, расчёты, логика приложения

**Что делал:**
- Интеграция с Nominatim API (геокодирование):
  - Forward geocoding (город → координаты)
  - Reverse geocoding (координаты → название города)
  - Поддержка русского языка (accept-language: ru)
  - Обработка ошибок и null-safety
  
- Интеграция с Open-Meteo API (данные о погоде):
  - Получение текущей температуры
  - Парсинг JSON ответа
  - Вывод на UI в реальном времени

- Создание WebView мостика для интерактивной карты:
  - JavaScript interface (Android.pick(lat, lng))
  - Загрузка Leaflet assets
  - Обработка тапа по карте

- Реализация расчётной логики (HeatActivity.java):
  - Формула: Q (ккал) = объём × (T батареи − T воды)
  - Суммирование за месяц
  - Фильтрация записей

- Экспорт данных в CSV

- Обработка сетевых ошибок, асинхронные операции (Callbacks, OkHttp)

**Файлы:**
```
java/
├── AddActivity.java (логика поиска + API вызовы + карта)
├── HeatActivity.java (расчёты + фильтрация + экспорт)
└── MainActivity.java (навигация)

assets/
└── map_picker.html (Leaflet карта)

AndroidManifest.xml (permissions для интернета)
```

---

## 📊 Архитектурная схема взаимодействия

```
╔════════════════════════════════════════════════════════════╗
║             ВЕРСТАЛЬЩИК (Presentation)                    ║
║  ┌─────────────────────────────────────────────────────┐  ║
║  │ activity_main.xml → ListView городов               │  ║
║  │ add_activity.xml → EditText + WebView карта + Button│  ║
║  │ activity_heat.xml → EditText для T° + ListView      │  ║
║  │ Material Design 3 → colors.xml + themes.xml         │  ║
║  └─────────────┬───────────────────────┬───────────────┘  ║
║                │                       │                   ║
╚════════════════╪═══════════════════════╪═══════════════════╝
                 │                       │
           ┌─────▼──────────┐   ┌────────▼──────────┐
           │  AddActivity   │   │  HeatActivity    │
           │ (FULL-STACK)   │   │ (FULL-STACK)     │
           ├─ API Calls     │   ├─ Calculations    │
           ├─ Networking    │   ├─ CSV Export      │
           ├─ WebView JS    │   └─ Data Flow       │
           └─────┬──────────┘   └────────┬──────────┘
                 │                       │
           ┌─────▼───────────────────────▼──────┐
           │  FULL-STACK (Integration Layer)    │
           │  ┌──────────────────────────────┐  │
           │  │ Nominatim API (Geocoding)   │  │
           │  │ Open-Meteo API (Weather)    │  │
           │  │ OpenStreetMap/Leaflet       │  │
           │  │ OkHttp Networking           │  │
           │  └──────────────────────────────┘  │
           └────────────────┬────────────────────┘
                            │
           ┌────────────────▼──────────────────┐
           │  BACKEND (Data Layer)            │
           │  ┌──────────────────────────────┐ │
           │  │  DBCities.java (DAO)        │ │
           │  │  ┌──────────────────────┐   │ │
           │  │  │ SQLite Database      │   │ │
           │  │  │ ┌─────────────────┐  │   │ │
           │  │  │ │ cities table    │  │   │ │
           │  │  │ │ heat table      │  │   │ │
           │  │  │ └─────────────────┘  │   │ │
           │  │  └──────────────────────┘   │ │
           │  │  StCity.java / StHeat.java  │ │
           │  └──────────────────────────────┘ │
           └──────────────────────────────────┘
```

---

## 🔌 Внешние зависимости и API

### 1. **Nominatim API** (OpenStreetMap Geocoding)
- **Forward Geocoding:** `https://nominatim.openstreetmap.org/search`
  - Ввод: название города (русский)
  - Вывод: широта, долгота
- **Reverse Geocoding:** `https://nominatim.openstreetmap.org/reverse`
  - Ввод: широта, долгота
  - Вывод: адрес, название города

### 2. **Open-Meteo API** (Free Weather)
- **URL:** `https://api.open-meteo.com/v1/forecast`
- Параметры: latitude, longitude, current=temperature_2m
- Вывод: текущая температура в °C
- **Преимущество:** Нет необходимости в API ключе

### 3. **OpenStreetMap + Leaflet** (Interactive Map)
- **Карта:** Бесплатная открытая карта мира
- **Библиотека:** Leaflet.js (CDN)
- **Функциональность:** Тап по карте → передача координат в Android через JavaScript мостик

### 4. **Android Libraries**
```gradle
dependencies {
    implementation 'androidx.appcompat:appcompat:1.x.x'
    implementation 'com.google.android.material:material:1.x.x'
    implementation 'com.squareup.okhttp3:okhttp:4.x.x'  // HTTP клиент
    implementation 'org.json:json:20210307'             // JSON парсер
}
```

---

## 📈 Поток данных: Примеры

### **Сценарий 1: Добавление города через поиск**

```
Пользователь вводит "Москва"
    ↓
AddActivity.findAndDisplayCoordinates()
    ↓
OkHttp запрос к Nominatim: 
  GET https://nominatim.openstreetmap.org/search?q=Москва&format=json
    ↓
Nominatim возвращает: { lat: 55.751244, lon: 37.618423, ... }
    ↓
AddActivity.processGeocodingResponse() парсит JSON
    ↓
etLat.setText("55.751244"), etLon.setText("37.618423")
    ↓
Запрос к Open-Meteo для получения температуры
    ↓
Вывод: "🌡️ Температура: 12.5°C"
    ↓
Пользователь нажимает "Сохранить"
    ↓
DBCities.insert() сохраняет в SQLite
    ↓
Город появляется в MainActivity ListView
```

### **Сценарий 2: Расчёт тепла за месяц**

```
Пользователь заполняет ежедневные данные в HeatActivity:
- 2025-01-15: батарея 65°C, вода 10°C, объём 100 л
- 2025-01-16: батарея 62°C, вода 9°C, объём 100 л
- 2025-01-17: батарея 60°C, вода 8°C, объём 100 л
    ↓
Каждая запись: DBCities.insertHeat()
    ↓
Пользователь нажимает "Фильтровать" за "2025-01"
    ↓
HeatActivity.refreshListFiltered("2025-01")
    ↓
DBCities.selectHeatByMonth() выбирает записи за месяц
    ↓
Расчёт суточных ккал:
- 15 янв: 100 × (65 - 10) = 5500 ккал
- 16 янв: 100 × (62 - 9)  = 5300 ккал
- 17 янв: 100 × (60 - 8)  = 5200 ккал
    ↓
Суммирование: 5500 + 5300 + 5200 = 16000 ккал за 3 дня
    ↓
tvSummary.setText("Суммарно ккал (учтены записи за 2025-01): 16000.00")
    ↓
Пользователь экспортирует в CSV
    ↓
HeatActivity.exportCsv() генерирует файл heat_export.csv
    ↓
CSV содержит: date, rad_temp, water_temp, volume_l, kcal
```

### **Сценарий 3: Добавление города через карту**

```
Пользователь видит встроенную карту в add_activity.xml
    ↓
WebView загружает map_picker.html (Leaflet)
    ↓
Пользователь тапит на карту (например, Санкт-Петербург)
    ↓
JavaScript вызывает: Android.pick(59.9311, 30.3609)
    ↓
JavascriptInterface.pick() в AddActivity получает координаты
    ↓
etLat.setText("59.9311"), etLon.setText("30.3609")
    ↓
AddActivity.reverseGeocodeAndFetchWeather() запускается
    ↓
Nominatim reverse: { address: { city: "Санкт-Петербург" } }
    ↓
etLoc.setText("Санкт-Петербург")
    ↓
Open-Meteo: { current: { temperature_2m: 5.2 } }
    ↓
tvTemperature.setText("🌡️ Температура: 5.2°C")
    ↓
Город полностью заполнен, пользователь сохраняет
```

---

## 🗂️ Структура файлов проекта

```
nevermorepayforwater/
├── app/
│   ├── build.gradle
│   ├── src/
│   │   └── main/
│   │       ├── AndroidManifest.xml          (permissions, activities)
│   │       ├── java/com/smallangrycoders/nevermorepayforwater/
│   │       │   ├── MainActivity.java        (главный экран, список городов)
│   │       │   ├── AddActivity.java         (добавление города, API интеграция)
│   │       │   ├── HeatActivity.java        (учёт тепла, расчёты, экспорт)
│   │       │   ├── DBCities.java            (DAO, SQLite операции)
│   │       │   ├── StCity.java              (модель города)
│   │       │   └── StHeat.java              (модель записи о тепле)
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   ├── activity_main.xml    (ListView городов)
│   │       │   │   ├── add_activity.xml     (форма добавления + WebView карта)
│   │       │   │   ├── activity_heat.xml    (форма учёта тепла)
│   │       │   │   └── list_item.xml        (шаблон элемента ListView)
│   │       │   ├── values/
│   │       │   │   ├── colors.xml           (Material Design 3 палитра)
│   │       │   │   ├── themes.xml           (Material Design 3 тема)
│   │       │   │   └── strings.xml          (русский текст)
│   │       │   ├── drawable/
│   │       │   │   └── edit_text_background.xml
│   │       │   └── xml/
│   │       │       └── network_security_config.xml
│   │       └── assets/
│   │           └── map_picker.html          (Leaflet интерактивная карта)
│   └── proguard-rules.pro
├── gradle.properties
└── settings.gradle
```

---

## 🔐 Безопасность и API ключи

### ✅ **Используемые API без ключей:**
- ✅ **Nominatim** — бесплатное геокодирование (User-Agent требуется)
- ✅ **Open-Meteo** — бесплатная погода (API ключ не требуется)
- ✅ **OpenStreetMap** — бесплатные карты

### ⚠️ **Сетевая безопасность:**
```xml
<!-- network_security_config.xml -->
Разрешены HTTP запросы только к доверенным доменам:
- nominatim.openstreetmap.org
- api.open-meteo.com
- unpkg.com (Leaflet CDN)
```

### 📱 **Требуемые permissions:**
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

---

## 🚀 Как это работает вместе

### **Триангуляция ролей:**

| Компонент | Верстальщик | Backend | Full-Stack | Результат |
|-----------|-------------|---------|-----------|-----------|
| UI Layout | ✅ Дизайн XML | | | Красивый интерфейс |
| City List | ✅ ListView шаблон | ✅ selectAll() | | Отображение городов |
| Add Form | ✅ EditText + Button | ✅ insertCity() | ✅ API geocoding | Добавление города |
| Heat Form | ✅ EditText для T° | ✅ insertHeat() | ✅ Расчёты ккал | Ввод и расчёт тепла |
| CSV Export | | | ✅ FileOutputStream | Экспорт данных |
| Map Picker | ✅ WebView layout | | ✅ JS interface + Leaflet | Выбор на карте |

---

## 📚 Ключевые паттерны и подходы

### **Паттерны проектирования:**
1. **DAO (Data Access Object)** — DBCities.java инкапсулирует всю работу с БД
2. **Model-View-Controller (MVC)** — Разделение на models (StCity, StHeat), views (layouts), controllers (Activities)
3. **Callback паттерн** — Асинхронные OkHttp запросы с Callback
4. **Factory pattern** — OpenHelper внутренний класс для создания БД

### **Best Practices:**
- ✅ Использование try-catch для парсинга JSON
- ✅ null-safety проверки перед использованием объектов
- ✅ Асинхронные сетевые операции (не в UI потоке)
- ✅ runOnUiThread для обновления UI
- ✅ Константы для SQL запросов и API URLs


## 🎯 Возможные улучшения

1. **Архитектура:**
   - Переход на MVVM с LiveData
   - Использование Room вместо raw SQLite
   - Dependency Injection (Dagger/Hilt)

2. **Функциональность:**
   - Облачная синхронизация данных
   - Графики расхода тепла
   - Прогнозирование расходов на основе истории
   - Поддержка нескольких языков

3. **UI/UX:**
   - Тёмная тема
   - Анимации переходов между экранами
   - Более детальные информационные подсказки

4. **Безопасность:**
   - Локальное шифрование данных
   - Биометрическая аутентификация

---
