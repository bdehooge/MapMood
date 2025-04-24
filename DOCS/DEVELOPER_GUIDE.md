Certainly! Here's your updated `DEVELOPER_GUIDE.md` with thoughtfully placed emojis to enhance readability and engagement:

---

# 🗺️ MapMood Developer Guide

This guide provides information for developers working on the MapMood codebase.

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

1. Clone the repository.
2. Open the project in Android Studio.
3. **Configure your Google Maps API Key**:
   - Create a `local.properties` file in the project root.
   - Add the line: `MAPS_API_KEY=YOUR_API_KEY`.
   - **Do not commit this file**.
   - Refer to `README.md` or `API_KEY_SETUP.md` for detailed instructions.
4. Build and run the project.

## 🏗️ Building

Use the standard Android Studio build process. Ensure the required Android SDK versions are installed, as specified in `app/build.gradle`.

### Build Improvements

- **Java Compatibility**: The project uses Java 11 compatibility for both source and target in `compileOptions`. This ensures compatibility with modern Android tooling while avoiding deprecation warnings.
  
- **Required Hardware Features**: The app correctly declares optional hardware features in the manifest. For example:
  ```xml
  <uses-permission android:name="android.permission.CAMERA" />
  <uses-feature android:name="android.hardware.camera" android:required="false" />
  ```
  This ensures devices without cameras can still install the app from Google Play.

- **Room Entity Optimization**: The `MoodNote` entity class follows Room best practices:
  - Uses `@Ignore` annotation to mark non-primary constructors
  - Maintains consistent primitive types between fields and getter/setter methods
  - Properly documents all fields and methods for maintainability

- **Gradle Commands**: Common Gradle commands for the project:
  ```bash
  # Clean and build
  ./gradlew clean build
  
  # Stop any running Gradle daemons
  ./gradlew --stop
  
  # Build specific variant
  ./gradlew assembleDebug
  ```

## 🧪 Testing

- **Unit Tests**: Located in `app/src/test`. Run via Android Studio's test runner or with the command:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Instrumented Tests**: Located in `app/src/androidTest`. Require an emulator or device. Run via Android Studio's test runner or with the command:
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

## 🗄️ Database Schema

The `mood_note` table includes the following columns:

- `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
- `title` (TEXT)
- `content` (TEXT)
- `date` (TEXT - formatted as "MM-dd-yyyy HH:mm")
- `path_to_image` (TEXT - absolute path to the image file in internal storage)
- `latitude` (REAL)
- `longitude` (REAL)

**Note**: Consider migrating to the Room persistence library for better performance, compile-time query verification, and integration with modern Android architecture components. Room reduces boilerplate code and provides an abstraction layer over SQLite, enhancing data loading times and maintainability.

## 🧩 Key Implementation Notes

- **Fragment Management**: `MainActivity` uses `FragmentManager` and `FragmentTransaction` to show/hide `MapFragment` and `NoteView`.
- **Image Handling**:
  - `AddEditMoodNote` uses `ActivityResultLauncher` with `ActivityResultContracts` to handle camera (`ACTION_IMAGE_CAPTURE`) and gallery (`ACTION_PICK`) intents.
  - Images are saved to the app's internal storage using `ContextWrapper.getDir("MapMoodImages", Context.MODE_PRIVATE)`.
  - The image path is stored in the database.
  - `NoteViewAdapter` loads these images using `BitmapFactory.decodeFile`.
  - For efficient image loading and caching, consider using Glide, which offers advanced memory management and supports various image formats, including animated GIFs.
- **Location**:
  - `FusedLocationProviderClient` is used in `MapFragment` to obtain the last known location or request updates.
  - `LocationManager` is used in `AddEditMoodNote` for single updates.
  - Consider unifying location services by exclusively using `FusedLocationProviderClient` for consistency and improved performance.
- **Parcelable**: `MoodNote` implements `Parcelable` to facilitate passing data between Activities and Fragments via Intents.

## 🐞 Debugging

### Common Issues

- **Map Not Loading**:
  - Check Logcat for Google Maps API errors.
  - Ensure the API key is correctly configured and has the necessary permissions enabled.
- **Location Updates Not Working**:
  - Verify that location permissions are granted at runtime.
  - Ensure the test device has location services enabled.
- **Database Issues**:
  - Use Android Studio's Device File Explorer to browse the app's database at `/data/data/cosc.brocku.mapmood/databases`.
  - Copy the database to your computer for inspection with a SQLite browser.
- **Image Loading Failures**:
  - Check file paths in the database against actual paths in internal storage.
  - Ensure read/write permissions are correctly handled, especially for Android 10 and above.

### Debug Tools

- **Logcat**: Utilize tagged logs (`Log.d(TAG, "message")`) throughout the code for debugging.
- **Android Profiler**: Monitor CPU, memory, and network usage.
- **Layout Inspector**: Debug UI issues in fragments and activities.
- **Database Inspector**: Inspect SQLite data directly within Android Studio.

### Debug Build Configuration

The app includes a debug build variant with additional logging enabled. Set build variants to "debug" in Android Studio for more verbose logs.

## 🚀 Performance Considerations

1. **Image Handling**:
   - Resize images before saving to reduce memory usage and storage requirements.
   - Use Glide for efficient image loading and caching in list views. Glide offers advanced features like automatic memory and disk caching, image transformations, and support for various image formats.
   - Implement lazy loading for images in `NoteViewAdapter` to improve scrolling performance.
2. **Map Performance**:
   - Cluster markers when displaying many notes in close proximity to enhance map readability and performance.
   - Limit the frequency of location updates to conserve battery life.
   - Use map camera bounds to query only for notes within the visible area.
3. **Database Operations**:
   - Perform database operations on a background thread using Executors or coroutines to prevent blocking the main thread.
   - Implement paging for the `NoteView` list when handling a large number of notes.
   - Transition to the Room persistence library for better performance, compile-time safety, and integration with LiveData and ViewModel components.
4. **Memory Management**:
   - Dispose of resources properly in lifecycle methods, such as listeners and broadcast receivers.
   - Avoid memory leaks by using `WeakReference` where appropriate.
   - Refrain from holding strong references to contexts or activities in long-lived objects.

## ♿ Accessibility Guidelines

Ensure the app is accessible to all users by following these guidelines:

1. **Content Descriptions**:
   - Add content descriptions to all `ImageView` elements, especially map markers and action buttons.
   - Example: `mapMarker.setContentDescription("Mood note: " + note.getTitle());`
2. **Text Contrast**:
   - Maintain a sufficient contrast ratio (minimum 4.5:1) between text and background.
   - Utilize Android Material theme colors that conform to accessibility standards.
3. **Touch Targets**:
   - Ensure touchable elements are at least 48dp x 48dp in size.
   - Provide adequate spacing between interactive elements to prevent accidental taps.
4. **Keyboard Navigation**:
   - Support keyboard navigation for all interactive elements.
