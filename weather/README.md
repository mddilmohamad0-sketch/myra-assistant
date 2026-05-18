# 🌤️ Weather Dashboard

**Complete Android Weather Application with Real-time Data from OpenWeatherMap API**

## 📋 Features

✅ **Real-time Weather Data** - Current conditions for any city
✅ **5-Day Forecast** - Hourly weather predictions
✅ **Detailed Metrics**:
  - Temperature & Feels Like
  - Humidity & Wind Speed
  - Pressure & Visibility
  - Sunrise & Sunset times
  - Cloud Coverage

✅ **Beautiful UI** - Material Design with cards
✅ **Search Cities** - Find weather for any location
✅ **API Key Management** - Secure settings
✅ **Weather Icons** - Visual weather representations
✅ **Caching** - Remembers last searched city

## 🛠️ Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM
- **API**: OpenWeatherMap (Free Tier)
- **Networking**: Retrofit + Gson
- **Image Loading**: Glide
- **UI**: Material Design, RecyclerView

## 🚀 Setup

### 1. Get API Key
```
1. Go to https://openweathermap.org/api
2. Sign up for free account
3. Generate API key from "API keys" section
```

### 2. Add to App
```
1. Open Weather Dashboard app
2. Tap Settings (gear icon)
3. Paste your API Key
4. Save and app will start fetching weather
```

### 3. Search Weather
```
1. Tap Search button
2. Enter city name
3. View current weather + 5-day forecast
```

## 📊 API Endpoints Used

```
📍 Current Weather:
https://api.openweathermap.org/data/2.5/weather?q={city}&units=metric&appid={apiKey}

📅 5-Day Forecast:
https://api.openweathermap.org/data/2.5/forecast?q={city}&units=metric&appid={apiKey}
```

## 📱 Permissions Required

- `INTERNET` - API calls
- `ACCESS_FINE_LOCATION` - Optional (for GPS weather)
- `ACCESS_COARSE_LOCATION` - Optional (for GPS weather)

## 🎨 UI Components

- **Main Card** - Current temperature & conditions
- **Details Grid** - 6 weather metrics
- **Forecast List** - Horizontal scrolling hourly forecast
- **Search Dialog** - City search input
- **Settings Dialog** - API key management

## 💡 How It Works

```
1. User searches city → API call to OpenWeatherMap
   ↓
2. JSON response parsed to data models
   ↓
3. ViewModel stores data in LiveData
   ↓
4. UI observes LiveData and updates automatically
   ↓
5. Weather icons downloaded via Glide
   ↓
6. City saved in SharedPreferences
```

## 🔄 Data Flow

```
View (MainActivity)
  ↓
ViewModel (WeatherViewModel)
  ↓
Repository (WeatherRepository)
  ↓
Retrofit (WeatherApiService)
  ↓
OpenWeatherMap API
```

## ⚙️ Configuration

**Base URL**: `https://api.openweathermap.org/data/2.5/`
**Units**: Metric (°C, m/s, etc.)
**Cache**: Last 10 cities in SharedPreferences

## 📦 Dependencies

```gradle
- Retrofit 2.10.0 (REST API)
- Gson 2.10.1 (JSON parsing)
- Glide 4.16.0 (Image loading)
- Coroutines 1.7.3 (Async operations)
- Material 1.11.0 (UI components)
```

## 🎯 Free API Tier Limits

- 1,000 API calls/day
- 5-minute update frequency
- Current weather + 5-day forecast
- Perfect for learning!

---

**Bilkul Production Ready! 🌤️✨**