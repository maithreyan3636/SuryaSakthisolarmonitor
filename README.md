# ☀️ Surya-Shakti Solar Monitor

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white"/>
  <img src="https://img.shields.io/badge/Min%20SDK-26-F5C518?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/License-MIT-green?style=for-the-badge"/>
</p>

<p align="center">
  <b>Turning solar data into energy independence — one household at a time.</b><br/>
  A personal energy dashboard for solar-enabled homes in rural and semi-urban India.
</p>

---

## 📖 Table of Contents

- [Problem Statement](#-problem-statement)
- [About the App](#-about-the-app)
- [Features](#-features)
- [Screenshots](#-screenshots)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [How It Works](#-how-it-works)
- [Key Formulas](#-key-formulas)
- [Impact Goals](#-impact-goals)
- [Success Criteria](#-success-criteria)
- [Contributing](#-contributing)
- [License](#-license)

---

## ❗ Problem Statement

Millions of households across rural and semi-urban India are installing rooftop solar panels. Yet most users have **no simple way to understand** how much energy they are generating versus consuming. Without a monitoring tool:

- They **miss peak sun hours** for running heavy appliances like pumps and washing machines.
- They **cannot calculate actual savings** on their electricity bill.
- They remain **passive consumers** instead of becoming empowered **Prosumers** (Producers + Consumers).

**Surya-Shakti** solves this with a zero-complexity, high-contrast mobile dashboard designed to work even in bright outdoor sunlight.

---

## 🌞 About the App

**Surya-Shakti** (Sanskrit: *Solar Power*) is a personal energy dashboard that turns raw electrical data into a **Visual Energy Budget**. It enables common citizens to:

- Track daily solar generation and household consumption
- Understand their **Green Energy Independence (GEI) Score**
- Get smart **peak sun alerts** to optimise appliance usage
- View a **30-day savings report** with CO₂ offset data
- Handle **over-generation** (export to grid) scenarios automatically

> "From consumer to Prosumer — one reading at a time."

---

## ✨ Features

### 🏠 Dashboard
- **Circular GEI Meter** — Canvas-drawn dual-ring indicator showing solar vs grid ratio
- **Live stat cards** — Generation, Consumption, Net Balance, Estimated Savings
- **Weather simulation** — Sunny / Partly Cloudy / Cloudy toggle with automatic generation scaling
- **Peak Sun Alert banner** — animated notification during optimal hours (10 AM – 3 PM)
- **Over-generation banner** — shows surplus kWh being exported to the grid

### 📋 Generation Log
- Enter panel capacity (kW) and sunlight hours
- Auto-calculates estimated generation with weather multiplier
- Stores last 30 days with per-day visual bar indicators
- Weather condition chip on each log entry

### ⚡ Consumption Tracker
- Previous and current meter reading inputs
- Auto-calculates net consumption
- Editable per-unit rate (default ₹8.00/kWh), persisted locally
- Shows grid cost and potential solar savings side by side
- Input validation (prevents current < previous meter error)

### 📊 Savings Report
- **Canvas-drawn 30-day bar chart** (no third-party chart library)
- Summary: Total Generated, Total Consumed, Total Saved (₹), CO₂ Offset (kg)
- Over-generation table listing days with grid export data

### 🔔 Smart Notifications
- Daily WorkManager job fires at 10:00 AM
- Sends a "Peak Solar Hours Active" push notification on sunny days
- Notification channel: `peak_sun_alerts`

---

## 📸 Screenshots

> _Add your screenshots here after building the app._

| Dashboard | Generation Log | Savings Report |
|-----------|---------------|----------------|
| ![dashboard](screenshots/dashboard.png) | ![generation](screenshots/generation.png) | ![report](screenshots/report.png) |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI Framework | Jetpack Compose (Material 3) |
| Architecture | MVVM + Repository Pattern |
| Dependency Injection | Hilt |
| Local Database | Room (with Kotlin Coroutines + Flow) |
| Async | Kotlin Coroutines + StateFlow |
| Background Jobs | WorkManager |
| Preferences | DataStore (Preferences) |
| Navigation | Navigation Compose |
| Charts | Canvas API (custom, no library) |
| Min SDK | 26 (Android 8.0 Oreo) |
| Target SDK | 34 |

---

## 🏗️ Architecture

Surya-Shakti follows **Clean MVVM Architecture** with a unidirectional data flow:

```
┌─────────────────────────────────────────────┐
│                  UI Layer                   │
│   Compose Screens ← StateFlow ← ViewModel   │
└──────────────────────┬──────────────────────┘
                       │
┌──────────────────────▼──────────────────────┐
│               Domain Layer                  │
│          EnergyCalculator (pure Kotlin)     │
└──────────────────────┬──────────────────────┘
                       │
┌──────────────────────▼──────────────────────┐
│               Data Layer                    │
│   Repository → Room DAO → SQLite            │
│   Repository → DataStore (preferences)      │
└─────────────────────────────────────────────┘
```

**Key Architectural Decisions:**
- `StateFlow` drives all UI state — no `LiveData`
- `Repository` is the single source of truth
- `Hilt` manages all dependency injection
- `WorkManager` handles the daily notification task reliably, even after device restarts

---

## 📁 Project Structure

```
com.suryashakti.solarmonitor/
│
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt          # Room database definition
│   │   ├── EnergyLog.kt            # Room entity
│   │   └── EnergyDao.kt            # DAO interface
│   ├── repository/
│   │   └── EnergyRepository.kt     # Single source of truth
│   └── datastore/
│       └── UserPreferencesRepository.kt  # Per-unit rate persistence
│
├── domain/
│   └── EnergyCalculator.kt         # Pure business logic (no Android deps)
│
├── ui/
│   ├── theme/
│   │   ├── Color.kt                # Yellow/Black high-contrast palette
│   │   ├── Theme.kt                # MaterialTheme dark scheme
│   │   └── Type.kt                 # Typography scale
│   ├── dashboard/
│   │   ├── DashboardScreen.kt
│   │   └── CircularEnergyMeter.kt  # Custom Canvas composable
│   ├── generation/
│   │   └── GenerationScreen.kt
│   ├── consumption/
│   │   └── ConsumptionScreen.kt
│   ├── report/
│   │   ├── SavingsReportScreen.kt
│   │   └── BarChartCanvas.kt       # Custom Canvas bar chart
│   └── navigation/
│       └── AppNavigation.kt        # NavHost + Bottom nav
│
├── worker/
│   └── PeakSunWorker.kt            # WorkManager daily notification
│
├── di/
│   └── AppModule.kt                # Hilt module
│
└── MainActivity.kt
```

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- A physical device or emulator running Android 8.0+ (API 26+)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/surya-shakti-solar-monitor.git
   cd surya-shakti-solar-monitor
   ```

2. **Open in Android Studio**
   ```
   File → Open → select the cloned folder
   ```

3. **Sync Gradle**
   ```
   Android Studio will prompt — click "Sync Now"
   ```

4. **Run the app**
   ```
   Select your device/emulator → click ▶ Run (Shift + F10)
   ```

> **Note:** No API keys or backend services are required. The app is fully offline-first.

### Build Variants

| Variant | Description |
|---|---|
| `debug` | Logging enabled, no minification |
| `release` | ProGuard enabled, optimised |

---

## ⚙️ How It Works

### Weather Simulation

Since most rural users lack weather APIs, the app uses a **manual simulation toggle**:

| Condition | Generation Multiplier |
|---|---|
| ☀️ Sunny | 1.00× (100% of rated output) |
| 🌤️ Partly Cloudy | 0.65× (65% of rated output) |
| ☁️ Cloudy | 0.25× (25% of rated output) |

### Peak Sun Detection

The app checks two conditions simultaneously:
1. Weather condition is set to **Sunny**
2. Current system time is between **10:00 AM and 3:00 PM**

If both are true, the yellow animated banner appears on the dashboard.

### Over-Generation (Grid Export)

When `generation > consumption`, the app automatically:
- Calculates surplus: `exportedKwh = generation − consumption`
- Displays a green "Exporting to grid" banner
- Logs the exported kWh in the daily `EnergyLog` record

---

## 🧮 Key Formulas

```kotlin
// Estimated daily generation
val estimatedGeneration = panelCapacityKw * sunlightHours * weatherMultiplier

// Green Energy Independence score (0–100%)
val geiScore = ((generation / consumption) * 100).toInt().coerceAtMost(100)

// Net savings (only solar-covered units count)
val solarUsed = minOf(generation, consumption)
val netSavings = solarUsed * perUnitRate   // in ₹

// Grid export
val exportedKwh = maxOf(0f, generation - consumption)

// CO₂ offset (30-day report)
val co2OffsetKg = totalKWhGenerated * 0.82f   // India grid emission factor
```

---

## 🌱 Impact Goals

| Goal | Description |
|---|---|
| ♻️ Renewable Transition | Accelerating clean energy adoption at the household level |
| 🔋 Energy Security | Reducing load on the central power grid during peak hours |
| 💰 Economic Savings | Putting money back into citizens' hands through lower electricity bills |
| 📊 Data Literacy | Teaching rural users to understand and act on their own energy data |

---

## ✅ Success Criteria

- [x] **Net Savings** calculated accurately using a configurable per-unit rate (default ₹8.00/kWh)
- [x] **High-contrast UI** — Yellow (`#F5C518`) on Black (`#121212`) for sunlight readability
- [x] **Over-generation** scenarios handled — surplus logged and displayed as grid export
- [x] **30-day persistent storage** via Room DB
- [x] **Peak Sun Notification** delivered via WorkManager at 10:00 AM daily
- [x] **Offline-first** — zero internet dependency

---

## 🤝 Contributing

Contributions are welcome! Here's how to get started:

1. Fork the repository
2. Create a feature branch
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. Commit your changes
   ```bash
   git commit -m "feat: add your feature description"
   ```
4. Push to your fork
   ```bash
   git push origin feature/your-feature-name
   ```
5. Open a Pull Request

### Commit Convention

This project follows [Conventional Commits](https://www.conventionalcommits.org/):

| Prefix | Use for |
|---|---|
| `feat:` | New features |
| `fix:` | Bug fixes |
| `ui:` | UI/UX changes |
| `refactor:` | Code refactoring |
| `docs:` | Documentation updates |
| `test:` | Adding or updating tests |

---

## 📄 License

```
MIT License

Copyright (c) 2025 Surya-Shakti Contributors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
```

---

<p align="center">
  Made with ☀️ for a cleaner, greener India<br/>
  <i>"From Consumer to Prosumer — Surya-Shakti powers the change."</i>
</p>
