# MyPlacesApp — Personal Places Manager for Android

An Android application that allows users to manage a personal list of locations: save, edit, filter, and visualize them on an interactive map. Developed as a final project for the *Event-Driven Programming* course at Universidad Alfonso X el Sabio (UAX).

---

## Overview

MyPlacesApp lets users build their own collection of meaningful places — restaurants, spots, hidden gems — enriched with custom titles, descriptions, and map coordinates. Every location is persisted locally and can be explored in detail or on a full interactive map.

The app is fully bilingual (🇪🇸 Spanish / 🇬🇧 English) and adapts to the device locale automatically.

---

## Features

### Location Management
- **Create** new locations by tapping on an interactive Google Map
- **Edit** title, description, and map coordinates from the detail view
- **Delete** locations with a confirmation dialog (from list or detail view)
- **Mark as favourite** with persistent state (yellow star indicator)

### List & Filtering
- Filter locations by **favourites only**
- **Alphabetical sorting**
- Combine both filters simultaneously
- Filter preferences persist across app restarts via `SharedPreferences`

### Map Integration (Google Maps SDK)
- Tap-to-select with a **temporary blue marker** and a **confirmed red marker**
- Smooth camera animation on location selection
- "My Location" button with runtime permission handling
- Available on both the Create and Detail screens

### Additional Functionality
- **Mock data loader** — simulates async data import via a background thread with a progress bar
- **Push notification** scheduling with runtime permission handling
- **Last update** timestamp displayed in device locale format
- **Android Profiler analysis** — documented CPU/RAM behaviour including the Maps rendering spike

---

## Architecture & Technical Decisions

| Layer | Technology |
|---|---|
| Language | Java |
| UI | Activities + Fragments |
| Local persistence | Room (SQLite ORM) |
| User preferences | SharedPreferences |
| Maps | Google Maps SDK for Android |
| Location | Google Location Services (FusedLocationProvider) |
| Background work | Java Thread (non-blocking mock loader) |
| Build system | Gradle |

### Key Design Decisions

**Validation-first UX** — The save button is disabled until both a map location and a non-empty title are confirmed. Users can never accidentally persist an incomplete entry.

**Explicit location confirmation** — A two-step marker flow (temporary blue → confirmed red) prevents accidental saves from misclicks on the map.

**Favourite state persistence** — Toggling a favourite updates the database immediately, independently of the "Save Changes" action, giving users instant and reliable feedback.

**Non-blocking data import** — The mock data loader runs on a secondary thread to keep the main UI thread free, demonstrated with a progress bar simulation.

**Filter state persistence** — Active filters survive app restarts, respecting the user's last preferences via SharedPreferences.

---

## Performance Analysis

The app was profiled with **Android Profiler** during a typical usage session including list operations and detail view navigation.

**Finding:** Opening `DetailActivity` triggers a CPU and RAM spike caused by Google Maps SDK initialisation and the map rendering engine loading.

**Mitigation applied:** Map-related operations are decoupled from the main thread to avoid UI blocking. The map is loaded asynchronously so that when the user taps "Show Map", it renders instantly without perceived latency.

**Known trade-off:** The map loads regardless of whether the user expands it. This is a conscious UX choice (zero-latency expand) with a documented memory cost. A potential optimisation — switching to Maps Lite Mode or lazy loading — is noted for future iterations.

**Risk on low-end devices:** Repeatedly opening and closing map activities without proper lifecycle management could cause slowdowns. Lifecycle methods are handled to mitigate this.

---

## Project Structure

```
app/
└── src/main/
    ├── java/uax/guillermo/sanchez/perez/myplacesapp/
    │   ├── data/           # Room database, DAO, entities
    │   ├── ui/             # Activities and Fragments
    │   └── utils/          # Helpers and utilities
    └── res/
        ├── layout/         # XML layouts
        ├── values/         # Strings (ES/EN), colours, styles
        └── drawable/       # Icons and assets
```

---

## Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 26+
- A valid **Google Maps API Key**

### Setup

1. Clone the repository
   ```bash
   git clone https://github.com/Gjota/MyPlacesApp.git
   ```

2. Add your Google Maps API key in `local.properties` or directly in `AndroidManifest.xml`:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_API_KEY_HERE"/>
   ```

3. Open the project in Android Studio and run on an emulator or physical device (API 26+)

---

## Permissions

| Permission | Purpose |
|---|---|
| `ACCESS_FINE_LOCATION` | Show user's current position on map |
| `ACCESS_COARSE_LOCATION` | Fallback location accuracy |
| `POST_NOTIFICATIONS` | Schedule local reminders |

All permissions are requested at runtime following Android best practices.

---

## Potential Improvements

- Lazy map loading (only initialise Maps SDK when the user expands the map view)
- Evaluate Maps Lite Mode for lower memory footprint on detail screens
- Cloud sync / export to JSON or GPX
- Category tagging for locations
- Search by title

---

## Author

**Guillermo Sánchez Pérez**
Grado en Ingeniería Informática — Universidad Alfonso X el Sabio (UAX)
[LinkedIn](https://www.linkedin.com/in/guillermo-sánchez-pérez-011709170) · [GitHub](https://github.com/Gjota)
