# DOCS/DEVELOPER_GUIDE.md

---

# 🗺️ MapMood Developer Guide

This guide provides information for developers working on the MapMood codebase (implemented in Java).

## 📚 Table of Contents

- [⚙️ Setup](#️-setup)
- [🏗️ Building](#️-building)
- [🧪 Testing](#️-testing)
- [🗄️ Database Schema](#️-database-schema)
- [🧩 Key Implementation Notes](#️-key-implementation-notes)
- [🐞 Debugging](#️-debugging)
- [🚀 Performance Considerations](#️-performance-considerations)
- [♿ Accessibility Guidelines](#️-accessibility-guidelines)
- [📦 Deployment](#️-deployment)
- [🖋️ Coding Style](#️-coding-style)

## ⚙️ Setup

1.  Clone the repository.
2.  Open the project in Android Studio.
3.  **Configure your Google Maps API Key**:
    *   Create a `local.properties` file in the project root.
    *   Add the line: `MAPS_API_KEY=YOUR_API_KEY`.
    *   **Do not commit this file**.
    *   Refer to `README.md` for detailed instructions.
4.  Build and run the project.

## 🏗️ Building

Use the standard Android Studio build process. Ensure the required Android SDK versions are installed, as specified in `app/build.gradle`.

### Build Improvements

-   **Java Compatibility**: The project uses Java 11 compatibility for both source and target in `compileOptions`. This ensures compatibility with modern Android tooling while avoiding deprecation warnings.

-   **Required Hardware Features**: The app correctly declares optional hardware features in the manifest. For example:
    ```xml
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-feature android:name="android.hardware.camera" android:required="false" />
    ```
    This ensures devices without cameras can still install the app from Google Play.

-   **Room Entity Optimization**: The `MoodNote` entity class follows Room best practices:
    *   Uses `@Ignore` annotation to mark non-primary constructors
    *   Maintains consistent primitive types between fields and getter/setter methods
    *   Properly documents all fields and methods for maintainability

-   **Gradle Commands**: Common Gradle commands for the project:
    ```bash
    # Clean and build
    ./gradlew clean build

    # Stop any running Gradle daemons
    ./gradlew --stop

    # Build specific variant
    ./gradlew assembleDebug
    ```

## 🧪 Testing

-   **Unit Tests**: Located in `app/src/test`. Run via Android Studio's test runner or with the command:
    ```bash
    ./gradlew testDebugUnitTest
    ```
-   **Instrumented Tests**: Located in `app/src/androidTest`. Require an emulator or device. Run via Android Studio's test runner or with the command:
    ```bash
    ./gradlew connectedDebugAndroidTest
    ```

## 🗄️ Database Schema

The application uses Room Persistence Library. The `mood_note` table schema is defined by the `MoodNote` entity class (`@Entity(tableName = "mood_note")`):

-   `id` (INTEGER PRIMARY KEY AUTOINCREMENT) - `@PrimaryKey(autoGenerate = true)`
-   `title` (TEXT) - `@ColumnInfo(name = "title")`
-   `content` (TEXT) - `@ColumnInfo(name = "content")`
-   `date` (INTEGER) - `@ColumnInfo(name = "date")`, stored as Long timestamp via `DateConverter`.
-   `path_to_image` (TEXT) - `@ColumnInfo(name = "path_to_image")`, absolute path in internal storage.
-   `latitude` (REAL) - `@ColumnInfo(name = "latitude")`
-   `longitude` (REAL) - `@ColumnInfo(name = "longitude")`

Database operations are defined in the `MoodNoteDao` interface. The schema definition can be found in `app/schemas/.../1.json`.

## 🧩 Key Implementation Notes

-   **Fragment Management**: `MainActivity` uses `FragmentManager` and `FragmentTransaction` to show/hide `MapFragment` and `NoteView`.
-   **Image Handling**:
    *   `AddEditMoodNote` uses `startActivityForResult` (consider migrating to `ActivityResultLauncher` for better lifecycle handling) to handle camera (`ACTION_IMAGE_CAPTURE`) and gallery (`ACTION_PICK`) intents.
    *   Images are saved to the app's internal storage using `ContextWrapper.getDir("MapMoodImages", Context.MODE_PRIVATE)`.
    *   The image path is stored in the Room database.
    *   `NoteViewAdapter` loads these images using Glide.
-   **Location**:
    *   `FusedLocationProviderClient` is used in `MapFragment` to obtain the last known location or request updates.
    *   `LocationManager` is used in `AddEditMoodNote` for single updates via a `LocationListener`.
    *   Consider unifying location services by exclusively using `FusedLocationProviderClient` for consistency.
-   **Parcelable**: `MoodNote` implements `Parcelable` to facilitate passing data between Activities and Fragments via Intents.
-   **Database Access**: Currently, database access via `MoodNoteDao` happens directly within Activities/Fragments. **CRITICAL:** This needs to be moved to background threads.

## 🐞 Debugging

### Common Issues

-   **Map Not Loading**:
    *   Check Logcat for Google Maps API errors.
    *   Ensure the API key in `local.properties` is correct and enabled.
-   **Location Updates Not Working**:
    *   Verify location permissions are granted at runtime.
    *   Ensure device location services are enabled.
-   **Database Issues**:
    *   Use Android Studio's **App Inspection** tab (for Room databases) to view data, schema, and run queries.
    *   Check Logcat for Room errors.
-   **Image Loading Failures**:
    *   Check file paths stored in the database.
    *   Ensure read/write/media permissions are correctly handled.
    *   Look for Glide errors in Logcat.
-   **ANRs (Application Not Responding)**:
    *   Likely caused by performing database operations or heavy image processing on the main UI thread. Use the Profiler to confirm and move work to background threads.

### Debug Tools

-   **Logcat**: Utilize tagged logs (`Log.d(TAG, "message")`).
-   **Android Profiler**: Monitor CPU, memory, and network usage. Identify main thread blocking.
-   **Layout Inspector**: Debug UI issues in fragments and activities.
-   **App Inspection (Database Inspector)**: Inspect Room database directly within Android Studio.

### Debug Build Configuration

Use the "debug" build variant in Android Studio for potentially more verbose logging or debugging features if configured.

## 🚀 Performance Considerations

1.  **Threading (CRITICAL)**:
    *   Move all Room database operations (`MoodNoteDao` calls) off the main thread using `ExecutorService`, `HandlerThread`, or `AsyncTask` (use cautiously).
    *   Move image saving/resizing (`saveImageToInternalAppStorage`) to a background thread.
2.  **Image Handling**:
    *   Images are already resized before saving, which is good.
    *   Glide is used for efficient loading in `NoteViewAdapter` and `MapFragment`.
3.  **UI Performance**:
    *   Consider replacing `ListView` in `NoteView` with `RecyclerView` for better view recycling and performance with many items.
4.  **Map Performance**:
    *   If performance degrades with many markers, consider map clustering libraries.
    *   Optimize location update frequency.
5.  **Memory Management**:
    *   Ensure listeners (e.g., `LocationListener`) are unregistered in appropriate lifecycle methods (`onPause`, `onDestroy`).
    *   Avoid memory leaks by carefully managing Context references. Use `getApplicationContext()` where appropriate.

## ♿ Accessibility Guidelines

Ensure the app is accessible:

1.  **Content Descriptions**: Add `android:contentDescription` to `ImageViews`, `ImageButtons`, and other non-textual elements in XML layouts. Dynamically set descriptions for map markers if needed.
2.  **Text Contrast**: Ensure sufficient contrast between text and background colors defined in `colors.xml` and `themes.xml`.
3.  **Touch Targets**: Ensure buttons and clickable items in XML layouts have a minimum size of 48dp x 48dp.
4.  **Keyboard Navigation**: Test navigation using a keyboard or D-pad if applicable.

## 📦 Deployment

-   Generate a signed release APK or App Bundle using Android Studio's "Build" > "Generate Signed Bundle / APK..." menu.
-   Ensure `minifyEnabled` and `proguardFiles` are configured correctly in `app/build.gradle` for the release build type if code shrinking/obfuscation is desired (currently `minifyEnabled false`).
-   Thoroughly test the release build.

## 🖋️ Coding Style

-   Follow standard Java conventions.
-   Use consistent naming (`camelCase` for methods/variables, `PascalCase` for classes, `UPPER_SNAKE_CASE` for constants).
-   Keep methods focused and reasonably short.
-   Use descriptive names.
-   Add JavaDoc comments for public methods and classes.
-   Organize imports and remove unused ones (Ctrl+Alt+O in Android Studio).
-   Format code consistently (Ctrl+Alt+L in Android Studio).