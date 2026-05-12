# MyPlacesApp

Android app for keeping a personal list of places: somewhere to mark spots you want to remember, with a title, a short description, and a position on the map. Built as the final project for the **Event-Driven Programming** course at UAX (Grado en Ingeniería Informática).

It's a course project. I treated the design and performance decisions as if it weren't, and this README focuses on those rather than on listing features.

## What it does

- Drop a marker on a Google Map, give it a title and description, and save it.
- Edit or delete saved places from the list or from their detail view.
- Mark a place as favourite. The state is written immediately, separately from the "save changes" action.
- Filter the list by favourites only, alphabetically, or both at once. Filter state survives app restarts.
- Trigger a mock data loader that imports dummy entries on a background thread with a visible progress bar.
- Schedule a local notification as a reminder.

UI strings are in Spanish and English, switched by the device locale.

## Stack

- Java, Android SDK, min API 26
- MVVM with ViewModel + LiveData, and a Repository layer for data access
- Activities and Fragments for the UI, RecyclerView with a custom adapter for the list
- Room for local persistence
- SharedPreferences (wrapped in a `PrefsManager` helper) for filter state
- Google Maps SDK for Android
- FusedLocationProvider for current location
- `ExecutorService` + `Handler` for the background loader and posting results back to the main thread

## Design decisions worth mentioning

A few choices that aren't obvious from the code alone:

**Two-step marker placement.** When you tap the map, you first see a temporary blue marker. Nothing is saved until you confirm, which turns it red. The reason: misclicks on a phone are common, and committing a misplaced marker to the database is annoying to undo.

**Save button is disabled until valid.** No location, no title, no save. Cleaner than letting people hit "save" and surfacing a validation error after the fact.

**Favourite toggle writes immediately.** Tapping the star persists on the spot, independent of any "save changes" button. Marking a favourite feels like a small action; users don't expect to have to confirm it.

**Filter state persists across restarts.** If you closed the app with "favourites only + alphabetical" active, that's what you see when you open it next. Stored in SharedPreferences.

## Performance notes from the Profiler

I ran the app through Android Profiler during a typical session: opening the list, opening detail views, scrolling, opening the map. The clearest finding was a CPU and RAM spike every time `DetailActivity` opens, caused by the Google Maps SDK initialising and the renderer loading.

What I did about it: the map loads asynchronously so the rest of the detail screen doesn't block. When the user taps "Show map" it's already there, no perceived latency.

What I deliberately didn't do: lazy-load the map only when the user actually expands it. That would save memory on devices where the user never opens the map, but it would add a noticeable delay the first time they do. I traded memory for perceived performance. On a low-end device under repeated open/close cycles this trade-off could bite.

If I were to keep working on this, that's the first thing I'd revisit, probably by switching to Maps Lite Mode for the preview and only spinning up the full SDK on explicit interaction.

## Project layout

```
app/src/main/
├── java/uax/guillermo/sanchez/perez/myplacesapp/
│   ├── data/         Room database and DAO
│   ├── model/        Place entity
│   ├── repository/   Repository layer (data access)
│   ├── ui/
│   │   ├── activities/   MainActivity, CreatePlaceActivity, DetailActivity
│   │   ├── adapters/     PlaceAdapter (RecyclerView)
│   │   └── fragments/    PlaceDeleteFragment
│   ├── utils/        PrefsManager (SharedPreferences wrapper)
│   └── viewmodel/    PlaceViewModel
└── res/
    ├── drawable/   Icons and assets
    ├── layout/     XML layouts
    ├── menu/       Menu XML
    └── values/     Strings (ES/EN), colours, styles
```

## Running it

You'll need Android Studio (Hedgehog or later) and a Google Maps API key.

1. Clone the repo.
2. Add your Maps key to `local.properties`:
   ```
   MAPS_API_KEY=your_key_here
   ```
   It's read by Gradle and injected into the manifest as `${mapsApiKey}`, so the key itself never gets committed.
3. Open in Android Studio and run on an emulator or device on API 26 or higher.

## Permissions

- `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` for the "my location" button on the map.
- `POST_NOTIFICATIONS` for the reminder feature.

All requested at runtime.

## What I'd change if I rebuilt it today

- **Migrate to Kotlin.** I used Java because it's the language I learned the fundamentals with and what the course expected. Kotlin is the de facto standard for Android today — Google has been Kotlin-first since 2019, new libraries document Kotlin examples first, and most Android job listings ask for it explicitly. For a project meant to evolve, Java is increasingly the wrong default.
- **Add real unit tests.** The project currently only has the `ExampleUnitTest` and `ExampleInstrumentedTest` files that Android Studio generates by default — placeholders, not actual tests. The natural places to start would be the DAO and the filter logic in the repository, both of which are well isolated and easy to test in memory.

---

Guillermo Sánchez Pérez · [LinkedIn](https://www.linkedin.com/in/guillermo-sánchez-pérez-011709170) · [GitHub](https://github.com/Gjota)
