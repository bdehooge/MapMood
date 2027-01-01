# DOCS/ARCHITECTURE.md

---

# 📐 MapMood Architecture

This document provides a comprehensive overview of the MapMood application's architecture, focusing on standard Android Java practices.

## 📚 Table of Contents

- [Core Components](#core-components)
- [Architecture Overview](#architecture-overview)
- [Data Flow](#data-flow)
- [Design Patterns](#design-patterns)
- [Key Libraries](#key-libraries)
- [Permissions](#permissions)
- [Security Considerations](#security-considerations)

## 🧩 Core Components

- **MainActivity**: Hosts the primary UI (Fragments) and manages navigation/interaction between them. Acts as a Controller.
- **MapFragment**: Displays the Google Map, handles user interactions (map clicks, marker clicks), shows MoodNote pins, requests location. Handles View and Controller logic.
- **NoteView**: Displays MoodNotes in a `ListView`. Handles View and Controller logic.
- **AddEditMoodNote**: Activity for creating and editing MoodNotes; handles user input, image selection/capture, and location data. Handles View and Controller logic.
- **MoodNote**: Data model representing a single mood note entry. Implements `Parcelable` and is a Room `@Entity`. Acts as the Model.
- **MoodNoteRepository (Conceptual)**: While not explicitly implemented, the `MoodNoteDao` serves a similar purpose for abstracting data operations. A dedicated Repository class could be added for better separation.
- **MoodNoteDao**: Room Data Access Object defining methods for database operations.
- **MoodNoteDatabase**: Room database instance providing access to DAOs.
- **NoteViewAdapter**: Custom `ArrayAdapter` to bind `MoodNote` data to the `ListView` in `NoteView`.
- **Splash screen**: the system splash (AndroidX core-splashscreen) shown while MainActivity starts.

## 🏗️ Architecture Overview

MapMood currently follows a simplified **Model-View-Controller (MVC)**-like pattern common in traditional Android development:

-   **Model**: `MoodNote` class (data structure) and the Room database (`MoodNoteDatabase`, `MoodNoteDao`) which persists the data.
-   **View**: XML Layout files (`activity_main.xml`, `fragment_map.xml`, `custom_list_view.xml`, etc.) define the user interface structure.
-   **Controller**: Activities (`MainActivity`, `AddEditMoodNote`) and Fragments (`MapFragment`, `NoteView`) handle user input, manage the UI lifecycle, interact with the Model (database via DAO), and update the View. The `NoteViewAdapter` also contains some view-binding logic.

This structure works for smaller applications but can lead to Activities/Fragments becoming large and difficult to test as complexity grows. Consider migrating towards **MVVM (Model-View-ViewModel)** or **MVP (Model-View-Presenter)** for better separation of concerns.

## 🔄 Data Flow

1.  **Adding a MoodNote**:
    *   User taps on the map in `MapFragment`.
    *   `MapFragment` starts `AddEditMoodNote` Activity with selected location data (Intent extras).
    *   User inputs mood details and selects/captures an image in `AddEditMoodNote`.
    *   On save, `AddEditMoodNote` interacts directly with `MoodNoteDao` (on a background thread - **NEEDS IMPLEMENTATION**) to insert the note.
    *   `AddEditMoodNote` finishes. `MainActivity`'s `onResume` (or a specific callback mechanism) should trigger refreshes in `MapFragment` and `NoteView` to display the new note.

2.  **Editing a MoodNote**:
    *   User selects a mood note from `MapFragment` (marker click) or `NoteView` (list item click).
    *   The respective Fragment/Adapter starts `AddEditMoodNote` Activity, passing the existing `MoodNote` object via Intent extras (`Parcelable`).
    *   User modifies details in `AddEditMoodNote` and saves changes.
    *   `AddEditMoodNote` interacts directly with `MoodNoteDao` (on a background thread - **NEEDS IMPLEMENTATION**) to update the note.
    *   `AddEditMoodNote` finishes, triggering UI refresh in `MainActivity`.

3.  **Deleting a MoodNote**:
    *   User opts to delete a mood note from the menu in `AddEditMoodNote`.
    *   `AddEditMoodNote` interacts directly with `MoodNoteDao` (on a background thread - **NEEDS IMPLEMENTATION**) to delete the note by ID.
    *   `AddEditMoodNote` finishes, triggering UI refresh in `MainActivity`.

4.  **Deleting All MoodNotes**:
    *   User selects the option from the menu in `MainActivity`.
    *   `MainActivity` interacts directly with `MoodNoteDao` (on a background thread - **NEEDS IMPLEMENTATION**) to delete all notes.
    *   `MainActivity` triggers refreshes in `MapFragment` and `NoteView`.

*(Note: The direct interaction between Activities/Fragments and the DAO is characteristic of simpler architectures but should ideally be mediated by a Repository and ViewModel/Presenter).*

## 🧠 Design Patterns

-   **MVC (Simplified)**: As described above.
-   **Adapter Pattern**: Used in `NoteViewAdapter` to adapt `MoodNote` data for the `ListView`.
-   **Singleton Pattern**: Used in `MoodNoteDatabase` to ensure a single database instance.
-   **Observer Pattern (Implicit/Needed)**: Refreshing the UI after data changes currently relies on lifecycle methods (`onResume`). Explicit observation using `LiveData` (if adopting Architecture Components) or custom listeners would be more robust.
-   **Builder Pattern (via `MarkerOptions`)**: Used for constructing map markers.

## 🛠️ Key Libraries

-   **AndroidX AppCompat & Fragments**: Core Android UI and component lifecycle management.
-   **AndroidX ConstraintLayout**: Flexible layout system.
-   **Material Components**: UI widgets following Material Design.
-   **Room Persistence Library**: Abstraction layer over SQLite for database operations.
-   **Google Play Services (Maps, Location, Places)**: For map display, location fetching, and potentially place information.
-   **Glide**: Image loading and caching library.

## 🔐 Permissions

-   **Location**: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` (Requested at runtime in `MapFragment` and `AddEditMoodNote`).
-   **Storage/Media**: `READ_MEDIA_IMAGES` (API 33+), `READ_EXTERNAL_STORAGE` (API <= 32) (Requested at runtime in `AddEditMoodNote` for gallery access). `WRITE_EXTERNAL_STORAGE` (API <= 29, currently declared but likely only needed if saving outside app-specific storage, which is not the case).
-   **Camera**: `CAMERA` (Requested at runtime in `AddEditMoodNote`).
-   **Internet**: `INTERNET` (Required for Google Maps tiles).

## 🛡️ Security Considerations

-   **API Key Security**: The Google Maps API key is stored in `local.properties` (not committed to Git) and referenced via Gradle placeholders, which is a standard practice. Ensure the key is properly restricted in the Google Cloud Console (e.g., by application ID and SHA-1 certificate fingerprint).
-   **Data Storage**: Mood notes (including image paths) are stored in the app's private internal storage via Room/SQLite. Images themselves are stored in the app's private directory (`Context.MODE_PRIVATE`), making them inaccessible to other apps.
-   **Permissions**: Runtime permissions are requested, preventing unnecessary access.