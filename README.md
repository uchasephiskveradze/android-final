## Overview

**Brush Coach** is an Android application that guides users through a proper tooth-brushing routine. The mouth is divided into **6 zones** (Upper Right, Upper Left, Lower Left, Lower Right, Front Teeth, Tongue), and the app allocates time to each zone (default: 3 minutes total, 6 zones).

### Key Features

- **Timer** — Configurable 2 / 3 / 4 minute routines across 6 zones
- **Visual diagram** — Teeth illustration (`mouth_front.jpg`) with color-coded zone highlights
- **Voice guidance** — Text-to-Speech (TTS) announcements on zone changes
- **Haptic feedback** — Vibration when switching zones
- **History** — Brushing session list stored locally (filters, delete)
- **Streaks** — Consecutive-day brushing tracker
- **Settings** — Voice, haptics, duration, TTS voice type, speech rate
- **Onboarding** — First-launch introduction
- **Navigation** — Side drawer menu + bottom navigation bar

### Screens

| Screen     | Description                                          |
| ---------- | ---------------------------------------------------- |
| Brush      | Timer, teeth diagram, Start / Pause / Reset controls |
| History    | Session list (`LazyColumn`), streaks, filters        |
| Settings   | User preferences (DataStore)                         |
| About      | App information                                      |
| Onboarding | First-launch guide                                   |

## Technical Details

### Architecture (MVVM)

```
UI (Compose Screens)
    ↓ collectAsState()
ViewModel (StateFlow, viewModelScope)
    ↓
Repository / DAO (Room, DataStore)
```

### Project Structure

```
app/src/main/java/com/example/final_sephiskveradze/
├── MainActivity.kt              — Entry point, Splash Screen
├── ToothbrushApp.kt             — NavHost, drawer menu, navigation
├── ToothbrushScreen.kt          — Main brushing screen
├── ToothbrushViewModel.kt       — Timer logic, TTS, zone management
├── TeethDiagram.kt              — Teeth image + zone highlight overlays
├── HistoryScreen.kt             — Session list (LazyColumn)
├── HistoryViewModel.kt          — History, filters, streaks
├── SettingsScreen.kt            — Settings UI
├── SettingsViewModel.kt
├── OnboardingScreen.kt
├── AboutScreen.kt
├── VoiceGuidance.kt             — Text-to-Speech engine
├── HapticHelper.kt              — Vibration helper
├── StreakCalculator.kt
└── data/
    ├── AppDatabase.kt           — Room database
    ├── BrushingDao.kt
    ├── BrushingSession.kt
    ├── SettingsRepository.kt    — DataStore repository
    └── UserSettings.kt

app/src/main/res/drawable/
└── mouth_front.jpg              — Teeth illustration asset
```

### Tech Stack

| Technology            | Purpose                         |
| --------------------- | ------------------------------- |
| Kotlin                | Programming language            |
| Jetpack Compose       | Declarative UI (no XML layouts) |
| Material 3            | Design system                   |
| MVVM                  | Architecture pattern            |
| Room + KSP            | Local SQLite database           |
| DataStore Preferences | User settings persistence       |
| Navigation Compose    | Screen navigation               |
| Text-to-Speech        | Voice guidance                  |
| Splash Screen API     | Launch screen                   |

### Room Database Schema

**Table:** `brushing_sessions`

| Column          | Type            | Description                   |
| --------------- | --------------- | ----------------------------- |
| id              | Long (PK, auto) | Unique identifier             |
| startTime       | Long            | Session start time (epoch ms) |
| durationSeconds | Int             | Actual duration in seconds    |
| completed       | Boolean         | Whether the session finished  |

### New Functionality (Not Used Earlier in the Course)

1. **DataStore Preferences** — Key-value settings storage (distinct from Room)
2. **Text-to-Speech** — Android TTS for zone voice announcements
3. **Haptic Feedback** — Vibration on zone transitions

---

## Getting Started

### Prerequisites

- Android Studio (Ladybug or newer)
- JDK 11+
- minSdk 26, targetSdk 36

### Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/uchasephiskveradze/android-final.git
   cd android-final
   ```

2. Open the project folder in Android Studio

3. Run **Gradle Sync**

4. Run on an emulator or physical device, or build manually:

   ```bash
   ./gradlew assembleDebug
   ```

---
