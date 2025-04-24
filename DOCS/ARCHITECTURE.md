
---

# 📐 MapMood Architecture

This document provides a comprehensive overview of the MapMood application's architecture, incorporating modern Android development practices to ensure scalability, maintainability, and testability.

## 📚 Table of Contents

- [Core Components](#core-components)
- [Architecture Overview](#architecture-overview)
- [Data Flow](#data-flow)
- [Design Patterns](#design-patterns)
- [Key Libraries](#key-libraries)
- [Permissions](#permissions)
- [Security Considerations](#security-considerations)

## 🧩 Core Components

- **MainActivity**: Hosts the primary UI and manages navigation between screens.
- **MapScreen**: Displays the Google Map, handles user interactions (map clicks, marker clicks), shows MoodNote pins, and requests location.
- **NoteListScreen**: Displays MoodNotes in a list using Compose's `LazyColumn`.
- **AddEditMoodNoteScreen**: Composable for creating and editing MoodNotes; handles user input, image selection/capture, and location data.
- **MoodNote**: Data model representing a single mood note entry. Implements `Parcelable`.
- **MoodNoteRepository**: Abstracts data operations, interacting with `MoodNoteDao` for database access.
- **MoodNoteDao**: Data Access Object defining methods for database operations using Room.
- **MoodNoteDatabase**: Room database instance providing access to DAOs.
- **MoodNoteViewModel**: Manages UI-related data and business logic for mood notes.
- **SplashScreen**: Initial splash screen displayed on app launch. ([How to structure your jetpack compose project - Jonas Rodehorst](https://jonas-rodehorst.dev/blog/how-to-structure-your-jetpack-compose-project?utm_source=chatgpt.com), [Follow best practices | Jetpack Compose - Android Developers](https://developer.android.com/develop/ui/compose/performance/bestpractices?utm_source=chatgpt.com), [MVVM with Jetpack Compose: Structuring Your App for Clean ...](https://medium.com/%40sks727633/mvvm-with-jetpack-compose-structuring-your-app-for-clean-architecture-42f4bad4c99e?utm_source=chatgpt.com))

## 🏗️ Architecture Overview

MapMood adopts the Model-View-ViewModel (MVVM) architecture, enhanced with Clean Architecture principles to separate concerns and improve testability. ([MVVM with Jetpack Compose: Structuring Your App for Clean ...](https://medium.com/%40sks727633/mvvm-with-jetpack-compose-structuring-your-app-for-clean-architecture-42f4bad4c99e?utm_source=chatgpt.com))

```

┌──────────────────────────────┐
│        Presentation Layer     │
│  ┌────────────────────────┐  │
│  │     Compose UI         │  │
│  └────────────┬───────────┘  │
│               │              │
│  ┌────────────▼───────────┐  │
│  │     ViewModel Layer    │  │
│  └────────────┬───────────┘  │
└───────────────│──────────────┘
                │
┌───────────────▼──────────────┐
│         Domain Layer         │
│  ┌────────────────────────┐  │
│  │     Use Cases          │  │
│  └────────────┬───────────┘  │
└───────────────│──────────────┘
                │
┌───────────────▼──────────────┐
│          Data Layer          │
│  ┌────────────────────────┐  │
│  │     Repository         │  │
│  └────────────┬───────────┘  │
│               │              │
│  ┌────────────▼───────────┐  │
│  │        Room DAO        │  │
│  └────────────┬───────────┘  │
│               │              │
│  ┌────────────▼───────────┐  │
│  │     SQLite Database    │  │
│  └────────────────────────┘  │
└──────────────────────────────┘
```


## 🔄 Data Flow

1. **Adding a MoodNote**:
   - User taps on the map in `MapScreen`.
   - Navigates to `AddEditMoodNoteScreen` with selected location data.
   - User inputs mood details and selects/captures an image.
   - On save, `MoodNoteViewModel` invokes the appropriate use case to insert the note via `MoodNoteRepository`.
   - Upon successful insertion, navigates back to `MapScreen`, which observes the updated data and refreshes the UI. ([MVVM with Jetpack Compose: Structuring Your App for Clean ...](https://medium.com/%40sks727633/mvvm-with-jetpack-compose-structuring-your-app-for-clean-architecture-42f4bad4c99e?utm_source=chatgpt.com))

2. **Editing a MoodNote**:
   - User selects a mood note from `MapScreen` or `NoteListScreen`.
   - Navigates to `AddEditMoodNoteScreen` with existing mood note data.
   - User modifies details and saves changes.
   - `MoodNoteViewModel` updates the note via the appropriate use case and `MoodNoteRepository`.
   - UI observes changes and updates accordingly.

3. **Deleting a MoodNote**:
   - User opts to delete a mood note from `AddEditMoodNoteScreen`.
   - `MoodNoteViewModel` deletes the note via the appropriate use case and `MoodNoteRepository`.
   - UI observes changes and updates accordingly.

4. **Deleting All MoodNotes**:
   - User selects the option to delete all mood notes from `MainActivity`.
   - `MoodNoteViewModel` clears all notes via the appropriate use case and `MoodNoteRepository`.
   - UI observes changes and updates accordingly.

## 🧠 Design Patterns

- **MVVM (Model-View-ViewModel)**: Separates UI logic from business logic, enhancing testability and maintainability.
- **Repository Pattern**: Provides a clean API for data access, abstracting the data sources.
- **Use Case Pattern**: Encapsulates specific business logic actions, promoting single responsibility.
- **Observer Pattern**: Utilized through LiveData or StateFlow to observe data changes and update the UI reactively.
- **Dependency Injection**: Implemented using Hilt to manage dependencies efficiently. ([MVVM with Jetpack Compose: Structuring Your App for Clean ...](https://medium.com/%40sks727633/mvvm-with-jetpack-compose-structuring-your-app-for-clean-architecture-42f4bad4c99e?utm_source=chatgpt.com), [Modern Android App Architecture with Clean Code Principles (2025 ...](https://rezaramesh.medium.com/modern-android-app-architecture-with-clean-code-principles-2025-edition-95f4c2afeadb?utm_source=chatgpt.com), [Architecting your Compose UI bookmark_border - Android Developers](https://developer.android.com/develop/ui/compose/architecture?utm_source=chatgpt.com))

## 🛠️ Key Libraries

- **Jetpack Compose**: Modern toolkit for building native Android UI.
- **Room**: Persistence library providing an abstraction layer over SQLite.
- **Hilt**: Dependency injection library for Android.
- **Kotlin Coroutines & Flow**: 