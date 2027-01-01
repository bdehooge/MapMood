# README.md
# 🗺️ MapMood

MapMood is an Android application that allows users to create mood journal entries associated with specific geographic locations. Notes can include text descriptions and optional images, viewable on both an interactive map and a scrollable list.

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
<!-- Add other badges if applicable (e.g., build status, code coverage) -->

## 📚 Table of Contents
- [✨ Features](#-features)
- [📸 Screenshots](#-screenshots)
- [🛠️ Tech Stack & Dependencies](#️-tech-stack--dependencies)
- [⚙️ System Requirements](#️-system-requirements)
- [🚀 Setup & Installation](#-setup--installation)
- [▶️ Usage](#️-usage)
- [⚠️ Known Issues/Limitations](#️-known-issueslimitations)
- [❓ Troubleshooting](#-troubleshooting)
- [🛣️ Roadmap](#️-roadmap)
- [🤝 Contributing](#-contributing)
- [📄 License](#-license)

## ✨ Features

-   **Map View:** Displays all mood notes as markers on an interactive Google Map. Allows adding new notes by tapping the map.
-   **List View:** Provides a scrollable list of all mood notes with image previews, titles, and dates.
-   **Create & Edit Notes:** A dedicated screen to add new mood notes or edit existing ones.
-   **Location Integration:** Automatically captures the current location when adding a note, or uses the location tapped on the map. Displays note location coordinates.
-   **Image Support:** Attach images to mood notes by taking a photo with the camera or selecting from the gallery. Images are stored securely in the app's private storage.
-   **Image Optimization:** Images are resized before saving to optimize storage space and loading performance.
-   **Data Persistence:** Mood notes are saved locally using the Room Persistence Library over SQLite.
-   **Background Threading:** All database operations and image processing are performed on background threads to prevent UI freezing and ANRs.
-   **Modern API Usage:** Implements ActivityResultLauncher for handling camera and gallery intents.
-   **Material Design:** Utilizes Material Components for a clean and intuitive user interface.
-   **Permissions Handling:** Implements runtime permission requests for Location, Camera, and Storage access following Android best practices.
-   **Splash Screen:** Displays a branded splash screen on app launch.

## 📸 Screenshots

*(Screenshots need to be added here)*

<!--
![Map View](DOCS/screenshots/map_view.png)
![List View](DOCS/screenshots/list_view.png)
![Add/Edit Note](DOCS/screenshots/add_edit_note.png)
-->
*Placeholder for screenshots.*

## 🛠️ Tech Stack & Dependencies

-   **Language:** Java
-   **Platform:** Android SDK
-   **Architecture:** Currently uses Fragments hosted by a single Activity. Moving towards MVVM is recommended (see Roadmap).
-   **UI:** Android XML Layouts, Material Components, AndroidX AppCompat. Uses `ListView` (consider `RecyclerView` or Jetpack Compose).
-   **Maps & Location:**
    -   Google Maps SDK for Android
    -   Google Location Services (`FusedLocationProviderClient`)
-   **Database:** Android Room Persistence Library (over SQLite)
-   **Image Loading:** Glide
-   **Threading:** `java.util.concurrent.ExecutorService` and `android.os.Handler` for background operations
-   **Activity Results:** AndroidX Activity Result API (`ActivityResultLauncher`)
-   **Build System:** Gradle 9.6 (wrapper) with Android Gradle Plugin 9.5, JDK 17+, compileSdk 37, targetSdk 36
-   **CI:** GitHub Actions builds the debug APK and runs unit tests on every pull request (`.github/workflows/android.yml`)
-   **Dependency Management:** Gradle Versions Catalog (`libs.versions.toml`)

## ⚙️ System Requirements

-   Android 7.0 (Nougat, API level 24) or higher (required by current Google Play services)
-   Google Play Services installed and up-to-date
-   Device with GPS capability recommended for accurate location features
-   Camera (optional, required only for taking new pictures for notes)

## 🚀 Setup & Installation

1.  **Clone the repository:**
    ```bash
    git clone <repository-url>
    cd MapMood
    ```

2.  **Open the project** in Android Studio.

3.  **Maps API key (required for map tiles):**
    *   The key is **never committed**. The build reads `MAPS_API_KEY` from `local.properties` (git-ignored) first, then from the `MAPS_API_KEY` environment variable.
    *   Copy `local.properties.example` to `local.properties` and fill in `MAPS_API_KEY=...` (Android Studio also adds `sdk.dir` there for you).
    *   Without a key the app still builds and runs; the map just shows no tiles.
    *   To create a key in Google Cloud Console: enable **Maps SDK for Android** (the app no longer uses the Places API), create an API key, then restrict it to **Android apps** with package `cosc.brocku.mapmood` and your signing certificate's SHA-1 (`./gradlew signingReport` prints the debug one), and restrict the API to **Maps SDK for Android** only.

4.  **Build and Run:**
    *   Let Android Studio sync the Gradle project.
    *   Build and run the app on an emulator or a physical Android device.

## ▶️ Usage

1.  **Launch the App:** You'll see the MapMood splash screen, followed by the main interface.
2.  **Switch Views:** Use the "Map" and "Moods" buttons at the bottom to toggle between the Map View and the List View.
3.  **Map View:**
    *   See existing mood notes pinned on the map. Marker icons may show a preview if an image is attached.
    *   Tap anywhere on the map to start creating a new mood note at that specific location.
    *   Tap an existing marker pin to open the note for viewing or editing.
4.  **List View:**
    *   Scroll through all your saved mood notes, sorted by date (newest first). Each item shows a preview image (if available), title, and date.
    *   Tap on any note in the list to open it for viewing or editing.
5.  **Adding/Editing Notes:**
    *   Enter a **Title** ("What's the mood?") and **Content** ("Why?").
    *   Tap the image placeholder to **add an image** either by taking a new photo or choosing from your gallery.
    *   The **Location** (Latitude/Longitude) is automatically set based on where you tapped the map or your current location if adding without tapping the map first (requires location permission).
    *   Tap **Save** to store the note or update changes.
    *   Tap **Cancel** to discard changes.
    *   While editing an existing note, you can use the overflow menu (three dots) to **Delete** that specific note.
6.  **Deleting All Notes:** In the main Map or List view, use the overflow menu (three dots) in the top Action Bar and select "Delete All MoodNotes" to clear all entries (a confirmation dialog will appear).

## ⚠️ Known Issues/Limitations

*   **ListView Performance:** The `NoteView` uses a standard `ListView`, which can be inefficient for very large numbers of notes compared to `RecyclerView`.
*   **Architecture:** Lacks ViewModels and a Repository layer, leading to Activities/Fragments handling too much logic.
*   **Location Providers:** Currently uses both LocationManager in AddEditMoodNote and FusedLocationProviderClient in MapFragment. Should be unified.

## ❓ Troubleshooting

*   **Map Not Loading/Blank:**
    *   Ensure you have correctly configured your Google Maps API key in `local.properties`.
    *   Verify the API key is enabled for "Maps SDK for Android" in your Google Cloud Console project.
    *   Check Logcat in Android Studio for specific Google Maps SDK errors (e.g., API key issues, network problems).
    *   Ensure the device/emulator has network connectivity and updated Google Play Services.
*   **Location Not Working:**
    *   Check if the app has been granted Location permissions in the device settings.
    *   Ensure Location Services (GPS) are enabled on the device.
*   **Images Not Saving/Loading:**
    *   Verify the app has Storage/Media permissions (depending on Android version).
    *   Check Logcat for file I/O errors or Glide loading errors.
*   **App Crashes:**
    *   Check Logcat for the crash stack trace to identify the cause. Common issues might be NullPointerExceptions or permission denials.

## 🛣️ Roadmap

Future enhancements and improvements planned:

*   **UI Improvements:** Replace `ListView` with `RecyclerView` for better performance and memory efficiency.
*   **Architecture Refactoring:** Implement MVVM using Android Architecture Components (`ViewModel`, `LiveData`) and a Repository pattern to better separate concerns.
*   **Dependency Injection:** Integrate Hilt (or Dagger 2) for managing dependencies in Java.
*   **Unify Location Providers:** Standardize on using only `FusedLocationProviderClient` in both `MapFragment` and `AddEditMoodNote` for consistency.
*   **Navigation Component:** Implement Jetpack Navigation for managing screen transitions.
*   **Enhanced Testing:** Increase unit and instrumented test coverage using JUnit, Mockito, and Espresso.
*   **Mood Features:** Add mood categorization, filtering, and potentially basic statistics.
*   **Cloud Sync:** Option to back up/sync notes to a cloud service.
*   **UI/UX:** Dark mode support, custom map markers/styles.

## 🤝 Contributing

Contributions are welcome! Please read the [CONTRIBUTING.md](DOCS/CONTRIBUTING.md) guide for details on the process, code style, and commit message conventions. You can also check the [DEVELOPER_GUIDE.md](DOCS/DEVELOPER_GUIDE.md) for more technical details.

## 📄 License

This project is licensed under the Apache License, Version 2.0. See the [LICENSE](LICENSE) file for details.