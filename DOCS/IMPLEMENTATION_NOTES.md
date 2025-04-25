# Implementation Notes: Background Threading & ActivityResultLauncher Migration

This document provides detailed information about the implementation of background threading for database operations and the migration from deprecated `startActivityForResult` to the modern `ActivityResultLauncher` API in the MapMood application.

## Background Threading Implementation

### Overview

Previously, the MapMood application performed database operations and image processing directly on the main UI thread, which could lead to Application Not Responding (ANR) errors, especially when dealing with larger images or datasets. We implemented background threading using the `java.util.concurrent.ExecutorService` and `android.os.Handler` pattern to move these operations off the main thread.

### Implementation Details

1. **Core Components Added to Each Class:**
   - `ExecutorService executorService`: Used to execute tasks on a background thread.
   - `Handler mainThreadHandler`: Used to post results/UI updates back to the main thread.
   - Proper lifecycle management: Each component properly shuts down its `ExecutorService` in the appropriate lifecycle method (`onDestroy` for Activities, `onDestroyView` for Fragments).

2. **AddEditMoodNote.java:**
   - Added background threading for:
     - Image saving operation (`saveImageToInternalAppStorage`)
     - Database insert operation (`moodNoteDao.insert`)
     - Database update operation (`moodNoteDao.update`)
     - Database delete operation (`moodNoteDao.deleteById`)
   - Implemented proper error handling for these background operations
   - Ensured all UI updates (toasts, activity finishing) happen on the main thread via `Handler`

3. **MainActivity.java:**
   - Added background threading for the "Delete All" operation (`moodNoteDao.deleteAll`)
   - Implemented proper error handling and UI updates on the main thread

4. **NoteView.java:**
   - Added background threading for loading mood notes (`moodNoteDao.getAllMoodNotes`)
   - Added background threading for refreshing mood notes list
   - Implemented proper error handling and UI updates on the main thread

5. **MapFragment.java:**
   - Added background threading for loading notes to pins (`moodNoteDao.getAllMoodNotes`)
   - Added background threading for retrieving a specific mood note by ID (`moodNoteDao.getMoodNoteById`)
   - Added background threading for adjusting the camera to include all markers
   - Implemented proper error handling and UI updates on the main thread

### Threading Pattern Used

We followed a consistent pattern across all classes:

```java
// Execute database or I/O operation on a background thread
executorService.execute(() -> {
    try {
        // Perform database or I/O operation
        SomeResult result = performLongRunningOperation();
        
        // Post results back to the main thread
        mainThreadHandler.post(() -> {
            // Update UI with the results
            updateUI(result);
        });
    } catch (Exception e) {
        // Handle errors on the main thread
        mainThreadHandler.post(() -> 
            showErrorToUser(e.getMessage()));
    }
});
```

This pattern ensures that:
1. Long-running operations are executed off the main thread
2. UI updates happen only on the main thread
3. Errors are properly caught and reported to the user
4. Resource cleanup happens reliably

## ActivityResultLauncher Migration

### Overview

The Android team has deprecated the `startActivityForResult()` and `onActivityResult()` methods in favor of the more modern `ActivityResultLauncher` API from the AndroidX Activity library. We updated the `AddEditMoodNote` class to use this new API for camera and gallery intents.

### Implementation Details

1. **Added ActivityResultLauncher Fields:**
   ```java
   private ActivityResultLauncher<Intent> takePictureLauncher;
   private ActivityResultLauncher<Intent> pickImageLauncher;
   ```

2. **Removed Request Code Constants:**
   - Removed `REQUEST_TAKE_PHOTO` and `REQUEST_PICK_PHOTO` constants as they're no longer needed with the new API
   - Kept permission request constants as they still use the traditional request code approach

3. **Registered Launchers:**
   - Created a `registerActivityResultLaunchers()` method called during `onCreate()`
   - Registered launchers using `registerForActivityResult()` with appropriate callback implementations
   - Each launcher handles its result independently with cleaner, type-safe callbacks

4. **Removed `onActivityResult()`:**
   - Completely removed the old `onActivityResult()` method
   - Moved its logic into the respective launcher callback implementations

5. **Updated Launch Methods:**
   - Updated `openCamera()` to use `takePictureLauncher.launch()` instead of `startActivityForResult()`
   - Updated `openGallery()` to use `pickImageLauncher.launch()` instead of `startActivityForResult()`

### Benefits of This Migration

1. **Type Safety:** The new API is more type-safe and less error-prone
2. **Decoupled Results:** Each activity result is handled separately, making the code more modular
3. **Lifecycle Awareness:** The new API is integrated with the Activity and Fragment lifecycle
4. **Reduced Boilerplate:** No need for manually checking request codes and result codes in a single method
5. **Future Compatibility:** Aligns the code with Android's recommended approach going forward

## Conclusion

These implementations significantly improve the application's stability, responsiveness, and maintainability:

1. **Stability:** By preventing ANR errors that could occur when performing long-running operations on the main thread
2. **Responsiveness:** By ensuring the UI remains responsive while database operations and image processing occur in the background
3. **Maintainability:** By modernizing the code with the latest Android APIs and following best practices

The changes are non-invasive to the user experience but provide considerable benefits to application performance and reliability. 