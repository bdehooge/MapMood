# MapMood

A mood journaling app for Android that associates notes with locations and optional images, viewable on a map and a list.

## Table of Contents
- [Features](#features)
- [Screenshots](#screenshots)
- [Tech Stack & Dependencies](#tech-stack--dependencies)
- [System Requirements](#system-requirements)
- [Setup & Installation](#setup--installation)
- [Usage](#usage)
- [Known Issues/Limitations](#known-issueslimitations)
- [Troubleshooting](#troubleshooting)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

## Features

- **Map View:** See all your mood notes as pins on a Google Map
- **List View:** Browse your mood notes in a list format
- **Create & Edit:** Add new mood notes or edit existing ones
- **Location-based:** Automatically captures your current location or select a location on the map
- **Image Support:** Attach images to your mood notes from camera or gallery
- **Material Design:** Clean, intuitive user interface
- **Data Persistence:** All mood notes stored locally on device

## Screenshots

![Map View](screenshots/map_view.png)
![List View](screenshots/list_view.png)
![Add/Edit Note](screenshots/add_edit_note.png)

*Note: These are placeholder images. Actual screenshots will be added soon.*

## Tech Stack & Dependencies

- **Language:** Java
- **Platform:** Android SDK
- **Maps & Location:**
  - Google Maps SDK
  - Google Places API
  - Google Location Services
- **Database:** SQLite
- **UI Components:**
  - AndroidX AppCompat
  - Material Components

## System Requirements

- Android 6.0 (Marshmallow, API level 23) or higher
- Google Play Services installed
- Minimum 50MB of free storage space
- Device with GPS capability for location features
- Camera (optional, for image capture)

## Setup & Installation

1. Clone the repository
   ```
   git clone https://github.com/yourusername/MapMood.git
   ```

2. Open the project in Android Studio

3. **Important: Configure Google Maps API Key**
   
   The app requires a valid Google Maps API key to function properly. For security reasons, you should NOT use the hardcoded key in AndroidManifest.xml. 
   
   Instead, do the following:
   
   a. Create a file named `local.properties` in the root directory (if it doesn't exist already)
   
   b. Add your Google Maps API key in the following format:
   ```
   MAPS_API_KEY=YourActualAPIKeyHere
   ```
   
   c. Modify `app/build.gradle` to include:
   ```gradle
   android {
       defaultConfig {
           // other config...
           manifestPlaceholders = [MAPS_API_KEY: project.properties['MAPS_API_KEY'] ?: ""]
       }
   }
   ```
   
   d. Update the AndroidManifest.xml:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="${MAPS_API_KEY}" />
   ```

4. Build and run the app on an emulator or physical device

## Usage

1. **Map View**: 
   - View all mood notes on the map
   - Tap anywhere on the map to add a new mood note at that location
   - Tap on existing pins to view or edit mood notes

2. **List View**:
   - Scroll through all your mood notes
   - Tap on a note to edit it

3. **Adding/Editing Notes**:
   - Add a title and content to your mood note
   - Optionally add an image from your camera or gallery
   - Location is captured automatically based on your current position or where you tapped on the map
   - Save or cancel your changes

## Known Issues/Limitations

- The Google Maps API key is currently hardcoded in AndroidManifest.xml. For production use, please follow the setup instructions to secure your API key.
- Storage permissions are requested for image handling but may need updates for newer Android versions.

## Troubleshooting

- **Map Not Loading**: Ensure you've correctly configured your Google Maps API key and that it has the necessary permissions enabled (Maps SDK for Android).
- **Location Not Working**: Check if location permissions are granted and GPS is enabled on the device.
- **Images Not Saving**: Verify storage permissions are granted for Android 11+ (R) devices.
- **App Crashes on Startup**: Ensure Google Play Services is updated on your device.

## Roadmap

Future improvements planned for MapMood:

- Mood categorization and filtering
- Cloud synchronization for notes
- Custom map styles based on mood
- Sharing capabilities for mood notes
- Statistics and mood trends visualization
- Dark mode support
- Offline maps support

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request. For details, see the [CONTRIBUTING.md](DOCS/CONTRIBUTING.md) document.

## License

This project is licensed under the MIT License - see the LICENSE file for details.