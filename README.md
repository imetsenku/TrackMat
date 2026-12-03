# TrackMat

TrackMat is a local-only Android application designed for storing and managing your learning materials effectively.

## Features

- **Material Management**: Add, edit, and delete learning materials.
- **Categorization**: Categorize materials by predefined types (`ASSIGNMENT`, `ACTIVITY`, `EXERCISE`, `PROJECT`) or define your own `CUSTOM` types.
- **Due Dates**: Keep track of deadlines with due dates.
- **Rich Attachments**: Attach files up to 100 MB directly to your materials. Supported formats include PDF, DOCX, MP4, JPEG, PNG, WebP, GIF, HEIC, and HEIF.
- **Local Storage**: All data and attachments are stored locally on your device for privacy and offline access.

## Architecture & Tech Stack

- **UI**: Built with [Jetpack Compose](https://developer.android.com/jetpack/compose) featuring Material 3 design and adaptive list-detail scenes.
- **Architecture**: MVVM (Model-View-ViewModel) utilizing Kotlin Flows and `StateFlow` for reactive UI state.
- **Navigation**: Uses Jetpack Navigation 3.
- **Local Database**: Powered by [Room Database](https://developer.android.com/training/data-storage/room).

## Building the Project

To build the project locally, run the following commands from the root directory:

```bash
./gradlew :app:assembleDebug
```

To run unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

*(On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`)*
