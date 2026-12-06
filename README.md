<div align="center">

# 🎓 Bunk Guru
### *Your Smart Attendance Assistant & Bunk Calculator*

[![Download APK](https://img.shields.io/badge/Download-APK%20(Releases)-FF6F00?style=for-the-badge&logo=android&logoColor=white)](https://github.com/imscaryclown/bunk-guru/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Android-SDK%2026%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Supabase](https://img.shields.io/badge/Supabase-Backend-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)](https://supabase.com)
[![Gemini AI](https://img.shields.io/badge/Gemini%202.5%20Flash-AI%20OCR-8E75B2?style=for-the-badge&logo=google&logoColor=white)](https://aistudio.google.com)

<br />

<p align="center">
  <b>Never accidentally fall below 75% attendance again.</b><br>
  Bunk Guru is a native Android app built in 100% Kotlin & Jetpack Compose that simplifies student life by calculating safe bunks, managing weekly schedules, tracking daily check-ins, and leveraging Gemini AI to parse timetables and subjects directly from images or text.
</p>

[Download APK](#-option-1-direct-download-recommended-for-users) •
[Key Features](#-key-features) •
[Tech Stack](#-tech-stack) •
[Architecture](#-project-architecture) •
[Getting Started](#-getting-started) •
[Team](#-meet-the-team)

---

</div>

## 💡 Why Bunk Guru?

Every college student knows the daily dilemma:
> *"Kitne classes bunk kar sakte hain?"*  
> *"Will my attendance drop below 75% if I miss today's 9 AM lecture?"*

Miscalculations lead to attendance shortages, debarment, and unnecessary exam stress. **Bunk Guru** gives students complete control with real-time tracking, intelligent bunk calculations, offline-first persistence, and automatic timetable extraction.

---

## ✨ Key Features

### 📊 1. Real-Time Attendance Dashboard
- **Overall Attendance Ring:** Smooth animated progress ring showing live attendance percentage against the 75% safety threshold (`ON TRACK` / `DANGER ZONE`).
- **Safe Bunks & Recovery Counter:** Instantly know how many classes you can safely skip or need to attend.
- **Today's Check-Ins & Backfill:** Mark today's scheduled lectures and backfill missed check-ins from the past 7 days.
- **Subject-Wise Cards:** Separate Theory & Practical counts with custom icons, colors, and inline adjustments.

### 🧮 2. Smart Bunk Calculator (What-If Simulator)
- **Overall & Per-Subject Simulation:** Test upcoming bunks or attended lectures before skipping a class.
- **Exact Threshold Math:** `BigDecimal`-backed 75% calculations for zero rounding surprises.

### 🤖 3. AI Timetable & Subject OCR (Gemini 2.5 Flash)
- **Image / CSV / Text Import:** Snap a photo or upload a screenshot, CSV, or raw text of your timetable or subject list; Ktor-powered Gemini REST client (`gemini-2.5-flash-lite` → `gemini-2.5-flash` fallback) extracts subjects, rooms, professors, and time slots into an interactive review screen.
- **Profile Attendance Scan:** Auto-fill attendance totals from ERP screenshots.

### 📅 4. Weekly Schedule & Batch Sharing
- **Monday–Sunday Slot Management:** Theory & practical slots with start/end times and room numbers.
- **6-Character Share Codes:** Share your entire semester timetable with classmates or import theirs with one code.

### 🗓️ 5. Calendar Heatmap & Retroactive History
- **Monthly Heatmap:** Visualize attendance consistency across the month.
- **Retroactive Edits:** Update past lecture check-ins (`lecture happened` / `attended`) and automatically recalculate subject counters.

### ☁️ 6. Offline-First Room + Supabase Cloud Sync
- **Local-First Persistence:** Normalized Room database with per-record `SyncStatus` and Preferences DataStore.
- **Reliable Background Sync:** WorkManager syncs pending offline changes automatically with exponential backoff when connectivity returns.

---

## 🛠 Tech Stack

| Domain | Technology / Library |
|---|---|
| **Language & Build** | [Kotlin](https://kotlinlang.org) (`2.1.0`), Gradle Kotlin DSL, Version Catalog, KSP |
| **UI & Design** | [Jetpack Compose](https://developer.android.com/compose) (`2025.04.01` BOM), Material 3, [Haze](https://github.com/chrisbanes/haze) (`1.5.2`), [Coil 3](https://coil-kt.github.io/coil/) (`3.1.0`) |
| **Architecture & DI** | MVVM + Unidirectional Data Flow (`StateFlow`), Type-Safe Navigation Compose (`2.8.9`), [Hilt](https://dagger.dev/hilt/) (`2.54`) |
| **Local Storage & Sync** | [Room](https://developer.android.com/training/data-storage/room) (`2.6.1`), Preferences DataStore (`1.1.4`), [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) (`2.10.0`) |
| **Backend & Auth** | [supabase-kt](https://github.com/supabase-community/supabase-kt) (`3.1.1` — Auth, Postgrest, Storage) |
| **Networking & AI** | [Ktor](https://ktor.io) (`3.0.3` OkHttp), Gemini REST API (`gemini-2.5-flash-lite` / `gemini-2.5-flash`), `kotlinx.serialization` |
| **Testing** | JUnit 4, `kotlinx-coroutines-test`, [Turbine](https://github.com/cashapp/turbine) |

---

## 📂 Project Architecture

Bunk Guru follows a modular, **feature-first MVVM + UDF architecture**:

```text
app/src/main/java/com/bunkguru/app/
├── core/
│   ├── common/          # AppResult, coroutine dispatchers, image utils, UiEvent
│   ├── datastore/       # Preferences DataStore (theme & sync metadata)
│   ├── domain/          # AttendanceMath, CSV/time utilities, domain models
│   ├── local/           # Room database, entities, DAOs, SyncStatus
│   ├── network/         # SupabaseDataSource, GeminiClient
│   ├── sync/            # CloudSyncEngine, PendingSyncWorker, SyncScheduler
│   └── ui/              # Material 3 theme, typography, motion, shared components
├── data/
│   ├── model/           # Domain models, Supabase DTOs, mappers
│   └── repository/      # AuthRepository, ProfileRepository, AttendanceRepository
├── di/                  # Hilt modules (Database, Dispatchers, Network, Sync)
├── feature/
│   ├── auth/            # Login, Signup, Forgot Password, AuthViewModel
│   ├── calculator/      # Interactive Bunk Calculator
│   ├── dashboard/       # Home Dashboard & daily check-in flow
│   ├── history/         # Calendar Heatmap & History log
│   ├── profile/         # Profile, settings, and About screen
│   ├── schedule/        # Weekly Schedule, Batch Share, Timetable Import/Review
│   └── subjects/        # Subjects CRUD, Subject Import/Review
└── navigation/          # Type-safe Routes, BunkGuruNavHost, MainShellScreen
```

---

## 🚀 Getting Started

### 📱 Option 1: Direct Download (Recommended for Users)

If you simply want to install and use Bunk Guru on your Android device:

1. Go to the **[Latest GitHub Releases](https://github.com/imscaryclown/bunk-guru/releases/latest)** page.
2. Download the latest APK (`v1.0.8`).
3. Tap on the downloaded file on your Android device *(Android 8.0 / SDK 26+)* to install.
4. Open the app, set up your schedule or snap a picture with AI, and you're good to go! 🎉

---

### 💻 Option 2: Build & Run from Source (For Developers)

#### 📋 Prerequisites
- [Android Studio](https://developer.android.com/studio) (Meerkat / Ladybug or newer)
- Android SDK `35` & JDK `17`
- Android Device or Emulator (`minSdk 26+`)

#### 📥 1. Clone the Repository
```bash
git clone https://github.com/imscaryclown/bunk-guru.git
cd bunk-guru
```

#### 🔑 2. Configure `local.properties`
Create `local.properties` from the example template (`local.properties` is gitignored and never committed):

```bash
cp local.properties.example local.properties
```
*(On Windows PowerShell: `Copy-Item local.properties.example local.properties`)*

Add your local Android SDK path, Supabase credentials, and Gemini API key:
```properties
sdk.dir=C\:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-supabase-anon-key
GEMINI_API_KEY=your-gemini-api-key
```
> [!NOTE]
> You can generate a free Gemini API key from [Google AI Studio](https://aistudio.google.com/).

#### ▶️ 3. Build & Run Tests
```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest
```
*(On Windows: `.\gradlew.bat assembleDebug` and `.\gradlew.bat testDebugUnitTest`)*

---

## 👥 Meet the Team

Bunk Guru was conceptualized and built with ❤️ by students from **Galgotias University**:

<div align="center">
<table>
  <tr>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable-nodpi/dev_alfaaz.jpg" width="100px" style="border-radius:50%;" alt="Md Alfaaz"/><br />
      <sub><b>Md Alfaaz</b></sub><br />
      <sub>Lead Developer</sub><br />
      <a href="https://github.com/imscaryclown">💻 GitHub</a> •
      <a href="https://www.linkedin.com/in/md-alfaaz-4b13b314b">🔗 LinkedIn</a> •
      <a href="https://instagram.com/mdalfaaz">📷 Instagram</a>
    </td>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable-nodpi/dev_utkarsh.jpg" width="100px" style="border-radius:50%;" alt="Utkarsh Singh"/><br />
      <sub><b>Utkarsh Singh</b></sub><br />
      <sub>Collaborator & Designer</sub><br />
      <a href="https://www.linkedin.com/in/utkarsh-singh-2b0279387">🔗 LinkedIn</a> •
      <a href="https://instagram.com/utkarshsingh.47">📷 Instagram</a>
    </td>
  </tr>
</table>
</div>

---

## 🤝 Contributing

Contributions, issues, and feature suggestions are welcome!

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'feat: Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

<div align="center">
  <sub>Made with ❤️ for students everywhere</sub>
</div>
