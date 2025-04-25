# DOCS/TASKS.md

# MapMood - Development Tasks & Improvements

This file tracks pending tasks, bug fixes, and potential improvements for the MapMood application.

## ❗ Critical Tasks

-   [x] **Implement Background Threading:** Move all Room database operations (`MoodNoteDao` calls in `MainActivity`, `AddEditMoodNote`, `NoteView`, `MapFragment`) off the main UI thread. Use `ExecutorService` and `Handler` for managing background work and posting results back to the UI thread. This is crucial to prevent ANRs (Application Not Responding).
    -   [x] Background thread for `moodNoteDao.insert()` in `AddEditMoodNote`.
    -   [x] Background thread for `moodNoteDao.update()` in `AddEditMoodNote`.
    -   [x] Background thread for `moodNoteDao.deleteById()` in `AddEditMoodNote`.
    -   [x] Background thread for `moodNoteDao.deleteAll()` in `MainActivity`.
    -   [x] Background thread for `moodNoteDao.getAllMoodNotes()` in `NoteView` and `MapFragment`.
    -   [x] Background thread for `moodNoteDao.getMoodNoteById()` in `MapFragment`.
    -   [x] Background thread for image saving/resizing (`saveImageToInternalAppStorage`) in `AddEditMoodNote`.

## ✨ High Priority Improvements

-   [ ] **Replace `ListView` with `RecyclerView`:** Update `NoteView` and `NoteViewAdapter` to use `RecyclerView` for significantly better performance and memory efficiency, especially with images.
-   [ ] **Refactor Architecture (Repository):** Introduce a Repository class (e.g., `MoodNoteRepository`) to abstract data access logic. Activities/Fragments should interact with the Repository, not directly with the `MoodNoteDao`. The Repository will handle the background threading internally.
-   [x] **Migrate `startActivityForResult`:** Update `AddEditMoodNote` to use the `ActivityResultLauncher` API for handling camera and gallery intents instead of the deprecated `startActivityForResult`.

## 🧹 Code Cleanup & Refactoring

-   [ ] **Remove Unused Code:**
    -   [ ] Verify if `MapViewActivity.java` is unused and remove it.
    -   [ ] Verify if `ButtonMapFragment.java` and `ButtonNotesFragment.java` are unused and remove them.
    -   [ ] Remove the redundant `res/menu/menu/` directory if its contents are unused duplicates.
-   [ ] **Clean `AndroidManifest.xml`:** Remove commented-out or unused component declarations (e.g., `MapViewActivity`).
-   [ ] **Unify Location Providers:** Consider using only `FusedLocationProviderClient` in both `MapFragment` and `AddEditMoodNote` for consistency.

## 🚀 Medium Priority Improvements

-   [ ] **Refactor Architecture (ViewModel/LiveData):** Introduce `ViewModel` and `LiveData` (Java versions from Android Architecture Components) to manage UI-related data, handle lifecycle events more robustly, and further separate concerns. The `ViewModel` would interact with the `Repository`.
-   [ ] **Improve Error Handling:** Implement more specific `try-catch` blocks (e.g., `IOException` for file operations, specific SQL exceptions if necessary) and provide clearer user feedback on errors.
-   [ ] **Navigation Component:** Evaluate using the Jetpack Navigation Component for managing fragment transitions within `MainActivity`.
-   [ ] **Map Clustering:** If performance becomes an issue with many map markers, implement marker clustering.

## 🧪 Testing

-   [ ] **Increase Test Coverage:** Add more unit tests (especially if a Repository/ViewModel is added) and Espresso UI tests for key user flows.

## 📚 Documentation

-   [ ] **Update Architecture Docs:** Revise `ARCHITECTURE.md` if MVVM/Repository patterns are implemented.
-   [ ] **Remove `Jetpack.md`:** Delete the `Jetpack.md` file as it pertains to Kotlin/Compose.
-   [ ] **Add Screenshots:** Update `README.md` with actual application screenshots.

## 💡 Low Priority / Future Ideas

-   [ ] **Dependency Injection:** Integrate Hilt or Dagger 2 if the project complexity warrants it.
-   [ ] **Enhanced Mood Features:** Add mood categorization, filtering, search, or basic statistics.
-   [ ] **Cloud Sync/Backup:** Add an option to sync notes online.
-   [ ] **UI/UX Enhancements:** Implement dark mode support more thoroughly, add custom map marker styles, improve animations/transitions.
-   [ ] **Crash Reporting:** Integrate Firebase Crashlytics or another reporting tool.