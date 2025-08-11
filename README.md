<!-- PROJECT HEADER -->
<h1 align="center">🌍 Travel Companion</h1>
<p align="center">
  Save your favorite destinations, view details on a map, fetch fun facts, and see your <b>live location</b> — built with <b>Kotlin</b>, <b>Room</b>, <b>Retrofit</b>, and <b>Google Maps</b>.
</p>

<p align="center">
  <a href="https://github.com/dhruvjivani/TravelCompanion"><img src="https://img.shields.io/badge/GitHub-Repo-24292F?logo=github&logoColor=white" /></a>
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Kotlin-1.9%2B-7F52FF?logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/minSdk-31-blue" />
  <img src="https://img.shields.io/badge/targetSdk-35-blue" />
</p>

<p align="center">
  <a href="#-features">Features</a> •
  <a href="#-screenshots">Screenshots</a> •
  <a href="#-quick-start">Quick Start</a> •
  <a href="#-how-it-works">How it Works</a> •
  <a href="#-rubric--requirements">Rubric</a> •
  <a href="#-troubleshooting--faq">Troubleshooting</a>
</p>

---

## ✨ Features

- 🗂️ **Destination List** — RecyclerView backed by **Room** (SQLite)
- ➕ **Add / Edit** with validation & date picker
- 🗑️ **Swipe to Delete** (UI + DB)
- 📄 **Details Screen** — name, country, description, date
- 🗺️ **Google Maps** — show destination marker
- 🌐 **API Integration** — fetch a fun fact via Retrofit (CatFact API)
- 📍 **Live Location** — blue dot + moving marker + status chip + “Center on me” FAB
- ⚙️ **Preferences** — sort by Name / Country (SharedPreferences)
- 🧭 **Sticky Top App Bar** — Back button works on all non-main screens

---

## 📸 Screenshots

> Place images in `docs/screenshots/` and commit them. Keep the filenames or update the paths below.

| Destination List | Add / Edit |
|---|---|
| ![Destination List](screenshots/main_list.png) | ![Add/Edit](screenshots/add_edit.png) |

| Details | Live Location |
|---|---|
| ![Details](screenshots/details.png) | ![Location](screenshots/location_live.png) |

---

## 🚀 Quick Start

### 1) Clone the repo
```bash
git clone https://github.com/dhruvjivani/TravelCompanion.git
cd TravelCompanion
```

### 2) Open in Android Studio
- Use **Android Studio Koala+** (or Giraffe+).  
- Let Gradle sync.

### 3) Google Maps API Key
Add your key through the Gradle placeholder (already wired):
```kotlin
// app/build.gradle.kts → defaultConfig
manifestPlaceholders["MAPS_API_KEY"] = "YOUR_API_KEY"
```
The manifest reads it as:
```xml
<meta-data
  android:name="com.google.android.geo.API_KEY"
  android:value="${MAPS_API_KEY}" />
```

### 4) Run it
- Launch on an emulator/device (API 31+).  
- Grant location permissions when prompted for the live map screen.

---

## 🧭 How to Use

- **Add a Destination:** Tap the **+ FAB** → fill in *Name*, *Country*, optional *Description*, *Date* → **Save**.  
- **Open Details:** Tap a list item → view details + map marker (if lat/lng available).  
- **Edit:** On Details → **Edit** → update → **Save** → screen refreshes automatically.  
- **Delete:** On Details → **Delete** → confirm.  
- **Live Location:** From the main screen menu → **My Location** → see the **blue dot**, a live **“You” marker**, and a **status chip** with coordinates. Tap the target **FAB** to re-center.

---

## 🧱 Tech Stack

- **Language:** Kotlin  
- **Architecture:** MVVM (ViewModel + LiveData)  
- **Local DB:** Room (SQLite)  
- **Networking:** Retrofit + Gson (CatFact API)  
- **Maps & Location:** Google Maps SDK + FusedLocationProviderClient  
- **UI:** Material Components, sticky `MaterialToolbar` inside `AppBarLayout`

```
app/
├─ activities/        # Main, Add, Detail, Location
├─ adapters/          # RecyclerView adapter
├─ database/          # Room: Entity, DAO, Database
├─ network/           # Retrofit: ApiService, Models, Client
├─ utils/             # LocationHelper (permissions)
├─ viewmodels/        # DestinationViewModel
└─ res/               # layouts, menus, values, drawables
```

---

## 🧠 How it Works

**Data Flow**
```
UI ↔ ViewModel ↔ Room DAO ↔ SQLite
                   ↘ Retrofit (fact API)
```

- **Room** persists `Destination` (Create/Read/Update/Delete).
- **LiveData** updates the RecyclerView automatically.
- **Retrofit** fetches a small fact; shown as a dialog on the Details screen.
- **LocationActivity** subscribes to location updates, shows your position (blue dot) + marker, and supports re-centering.

---

## 🧪 Rubric & Requirements

| Requirement | Where |
|---|---|
| RecyclerView destination list (DB-backed) | `MainActivity`, `DestinationAdapter`, Room |
| FAB to add | `MainActivity` |
| Swipe-to-delete | `MainActivity` + `ItemTouchHelper` |
| Navigation to Details | `MainActivity` → `DestinationDetailActivity` |
| Add/Edit with validation & date | `AddDestinationActivity` |
| Save/Update to SQLite | `DestinationViewModel` + Room |
| Return & refresh list | LiveData observer in `MainActivity` |
| Details view | `DestinationDetailActivity` |
| Delete with confirmation | `DestinationDetailActivity` |
| Destination map | `DestinationDetailActivity` + `SupportMapFragment` |
| Retrofit fetch & display | `DestinationDetailActivity` + `RetrofitClient` |
| Parse JSON + error handling | `ApiService`, `FactResponse` |
| User location (current + map) | `LocationActivity` |
| Show user + destination marker | `LocationActivity` (and optional extra via Intent) |
| SharedPreferences for sorting | `MainActivity` menu actions |
| Sticky app bar + back | Toolbar include + per-activity wiring |

---

## 🛠️ Configuration

**Permissions (already declared)**
```xml
<uses-permission android:name="android.permission.INTERNET"/>
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION"/>
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
```

**Sorting Preference**  
Stored under `SharedPreferences("settings")` with key `"sort"` (`"name"` or `"country"`).

---

## 🩹 Troubleshooting & FAQ

**Back button doesn’t work on Details/Add/Location**  
Make sure the AppBar is on top and back is wired:
```kotlin
setSupportActionBar(toolbar)
supportActionBar?.setDisplayHomeAsUpEnabled(true)
toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
findViewById<AppBarLayout>(R.id.appbar)?.bringToFront()
```

**Location shows “not available”**  
- Allow location permissions when prompted.  
- On emulator: **Extended Controls → Location** to send mock coordinates.  
- Make sure device GPS is on.  
- Use the bottom-right FAB to re-center.

**Duplicate resources: style/Theme.TravelCompanion**  
Define the app theme **only** in `values/themes.xml`. Put overlays (e.g., `ThemeOverlay.TravelCompanion.Toolbar`) in `values/styles.xml`. Then **Clean Project** → **Rebuild**.

**Menu text color isn’t black**  
Style the toolbar with the overlay (not menu XML):
```xml
android:theme="@style/ThemeOverlay.TravelCompanion.Toolbar"
app:popupTheme="@style/ThemeOverlay.TravelCompanion.Toolbar"
```

---

## 🧭 Roadmap

- [ ] Material 3 migration & dynamic color
- [ ] Enter/exit transitions between screens
- [ ] Photo support per destination
- [ ] Offline-first caching for API facts

---

## 🤝 Contributing

PRs welcome! For major changes, please open an issue first to discuss what you’d like to change.

---

## 📄 License

Educational use. Add a license (MIT/Apache-2.0) if you plan to distribute.

---

## 🔗 Links

- **Repo:** https://github.com/dhruvjivani/TravelCompanion  
- **Android Dev Docs:** https://developer.android.com/  
- **Google Maps SDK:** https://developers.google.com/maps/documentation/android-sdk  
- **Retrofit:** https://square.github.io/retrofit/
