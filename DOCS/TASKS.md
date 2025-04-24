# MapMood Improvement Tasks

This file outlines tasks to improve the MapMood application based on the project review. Tasks are prioritized from P1 (Critical) to P4 (Low).

## P1 - Critical Security

-   [x] **[P1]** Fix Hardcoded API Key: Remove the hardcoded Google Maps API key from `AndroidManifest.xml`. Implement secure handling using `local.properties` and `build.gradle` manifest placeholders as described in `README.md`. Update `AndroidManifest.xml` to use the placeholder (`${MAPS_API_KEY}`).
-   [x] **[P1]** Implement Runtime Permissions: Ensure proper runtime permission handling for location, camera, and storage access following Android 13+ granular permissions model.
-   [x] **[P1]** Secure Image Storage: Review image storage implementation to ensure stored images aren't accessible by other applications.

## P2 - High Priority (Architecture & Performance)

/*
DO NOT DO!!!!!!!!!!!!
-   [ ] **[P2]** Implement Background Threading for I/O:
    -   [ ] Move all `MoodNoteDBHelper` calls (or subsequent Room calls) off the main thread using Kotlin Coroutines (`viewModelScope`, `Dispatchers.IO`).
    -   [ ] Move image file saving (`saveImageToInternalAppStorage`) off the main thread.
    -   [ ] Move image file loading (`BitmapFactory.decodeFile`) in `NoteViewAdapter` and `MapFragment` off the main thread (preferably replace with an image loading library).
*/

-   [x] **[P2]** Migrate Database to Room:
    -   [x] Add Room dependencies.
    -   [x] Define `MoodNote` as a Room `@Entity`.
    -   [x] Change `Date` field type to `Long` (timestamp) or use a `TypeConverter`. Update `MoodNote` class accordingly.
    -   [x] Create a `MoodNoteDao` interface with CRUD methods annotated with `@Insert`, `@Update`, `@Delete`, `@Query`.
    -   [x] Create a `RoomDatabase` subclass.
    -   [x] Replace `MoodNoteDBHelper` usage with Room DAO calls.
-   [x] **[P2]** Implement Image Loading Library:
    -   [x] Add Glide or Coil dependency.
    -   [x] Replace `BitmapFactory.decodeFile` and manual `setImageBitmap` calls in `NoteViewAdapter` and `MapFragment` (for markers) with Glide/Coil loading calls.
-   [x] **[P2]** Implement Image Resizing on Save: Modify `AddEditMoodNote.saveImageToInternalAppStorage` to resize the `Bitmap` to reasonable dimensions/quality *before* compressing and saving the file.
-   [ ] **[P2]** Introduce ViewModels:
    -   [ ] Add ViewModel dependencies (`androidx.lifecycle:lifecycle-viewmodel-ktx`).
    -   [ ] Create `ViewModel` classes for `MapFragment`, `NoteView`, and potentially `AddEditMoodNote`.
    -   [ ] Move data fetching logic (DB calls) and state management from Fragments/Activities into ViewModels.
    -   [ ] Expose data to UI using `LiveData` or Kotlin `StateFlow`.
-   [ ] **[P2]** Implement Dependency Injection (Hilt):
    -   [ ] Add Hilt dependencies and configure the application class.
    -   [ ] Annotate Activities/Fragments with `@AndroidEntryPoint`.
    -   [ ] Provide dependencies (like the Room Database instance, DAO) using Hilt modules (`@Module`, `@Provides`).
    -   [ ] Inject dependencies into ViewModels (`@HiltViewModel`) and other classes using `@Inject`.
-   [ ] **[P2]** Implement Repository Pattern: Create repositories for data access (MoodNoteRepository) to abstract data sources and provide a clean API for ViewModels.
-   [ ] **[P2]** Memory Management: Implement memory leak detection (LeakCanary) and optimization for bitmap handling and fragment lifecycle management.

## P3 - Medium Priority (Refactoring & Modernization)

-   [ ] **[P3]** Migrate to Activity Result APIs: Replace the deprecated `onActivityResult` usage in `AddEditMoodNote` with `registerForActivityResult`.
-   [ ] **[P3]** Consistent Location Provider: Refactor `AddEditMoodNote` to use `FusedLocationProviderClient` instead of `LocationManager` for consistency with `MapFragment`.
-   [ ] **[P3]** Replace `ListView` with `RecyclerView`: Update `NoteView` and `NoteViewAdapter` to use `RecyclerView` for better performance, implementing the ViewHolder pattern. (Alternatively, migrate this screen to Jetpack Compose).
-   [ ] **[P3]** Remove Redundant Code: Delete unused `ButtonMapFragment`, `ButtonNotesFragment`, `MapViewActivity` classes and their associated layout files.
-   [ ] **[P3]** Improve Error Handling: Replace generic `RuntimeException` and basic `Toast` messages with more specific error handling, user-friendly messages (Snackbars/Dialogs), and potentially UI state representation (Loading/Success/Error).
-   [ ] **[P3]** Refactor Fragment Lifecycle Calls: Remove manual `fragment.onResume()` calls from `MainActivity`. Ensure fragments correctly handle their state within their own lifecycle methods.
-   [ ] **[P3]** (Optional but Recommended) Migrate to Kotlin: Gradually convert Java files to Kotlin, starting with data classes and moving towards Fragments/Activities/ViewModels.
-   [ ] **[P3]** Implement Navigation Component: Replace manual fragment transactions with the Navigation Component for more robust navigation between screens.
-   [ ] **[P3]** Add Structured Logging: Implement a consistent logging strategy with different log levels for debugging and production.
-   [ ] **[P3]** Implement Settings Screen: Create a settings screen for app preferences like map type, location accuracy preferences, and theme selection.

## P4 - Low Priority (UI/UX, Testing, Dependencies, Docs)

-   [ ] **[P4]** Start Jetpack Compose Migration: (Aligns with `.cursorrules`)
    -   [ ] Add Compose dependencies.
    -   [ ] Start migrating simple UI elements or screens (e.g., `AddEditMoodNote` or `NoteView`) to Compose.
    -   [ ] Implement Material 3 theming for Compose components.
-   [ ] **[P4]** Write Unit Tests:
    -   [ ] Add JUnit/Mockito dependencies if needed.
    -   [ ] Write unit tests for ViewModels (testing logic and state changes).
    -   [ ] Write unit tests for any utility classes or complex logic.
-   [ ] **[P4]** Write Instrumented Tests:
    -   [ ] Add Espresso/AndroidX Test dependencies.
    -   [ ] Write tests for Room DAO operations.
    -   [ ] Write basic UI tests for key user flows (adding a note, viewing the map/list).
-   [ ] **[P4]** Update Dependencies: Review dependencies in `app/build.gradle` and `libs.versions.toml` and update them to the latest stable versions.
-   [ ] **[P4]** Review Places API Usage: Determine if the `places` library is necessary. If so, integrate it properly; otherwise, remove the dependency.
-   [ ] **[P4]** Documentation Cleanup:
    -   [ ] Ensure consistency between `LICENSE` file (Apache 2.0) and `README.md` license section.
    -   [ ] Add actual screenshots to `README.md`.
    -   [ ] Clean up the `res/menu/` directory, removing the duplicate `menu/` subfolder and any unused XML files.
    -   [ ] Update `DOCS/ARCHITECTURE.md` to reflect the planned architecture (ViewModel, Room, Hilt, Coroutines).
-   [ ] **[P4]** Enhance UI/UX:
    -   [ ] Implement proper loading indicators during data fetching.
    -   [ ] Provide clearer feedback on actions (save, delete) using Snackbars.
    -   [ ] Implement Dark Mode support thoroughly if desired.
-   [ ] **[P4]** Implement Accessibility Features:
    -   [ ] Add content descriptions for all UI elements.
    -   [ ] Ensure proper focus handling for screen readers.
    -   [ ] Test with TalkBack and make necessary adjustments.
-   [ ] **[P4]** Create CI/CD Pipeline: Set up GitHub Actions or similar for automated build, test, and potentially release processes.

## Future Features (From README Roadmap)

-   [ ] Mood categorization and filtering
-   [ ] Cloud synchronization for notes
-   [ ] Custom map styles based on mood
-   [ ] Sharing capabilities for mood notes
-   [ ] Statistics and mood trends visualization
-   [ ] Offline maps support
-   [ ] Geofencing for location-based mood reminders
-   [ ] Integration with wearable devices for automatic mood tracking
-   [ ] Social features (optional sharing of mood data with trusted contacts)
-   [ ] Implement export/backup functionality for user data
-   [ ] Advanced search capabilities for mood notes (by date, location, keywords)