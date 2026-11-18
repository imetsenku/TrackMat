# Learning Materials (TrackMat)

Local-only Android app for storing learning materials. Package `com.example.trackmat`, single Gradle module `:app`.

## Product

Each material has title, `MaterialType` (`ASSIGNMENT` | `ACTIVITY` | `EXERCISE` | `PROJECT` | `CUSTOM`), optional `customTypeName` (required when type is `CUSTOM`), notes, and due date (`Long` epoch ms). Optional attachments live on-device.

**design.md** — product and architecture design. Read and update it when changing UX, persistence, navigation, or attachment policy.

**.agent/plan.md** — original brief and completed setup tasks. Read when checking intended scope against what is already built.

## Layout

```
app/src/main/java/com/example/trackmat/
  MainActivity.kt
  data/          Room, repository, attachment copy/open
  ui/            ViewModel, Navigation 3, screens, theme
app/src/test/    JVM tests (attachment constraints)
```

Version catalog: `gradle/libs.versions.toml`. SDK path is `local.properties` (gitignored).

## Architecture

MVVM. `LearningMaterialViewModel` is the UI state owner; construct it with `LearningMaterialViewModel.Factory` (Room + `AttachmentStorage`).

- **Room** `learning_material_database` v3: `LearningMaterial`, `MaterialAttachment` (FK cascade). Keep `MIGRATION_1_2` and `MIGRATION_2_3` when bumping schema.
- **Repository** is the only path to DAO + files. Delete material deletes attachment files then the row.
- **Navigation 3** keys in `ui/navigation/Routes.kt`: dashboard → details → add/edit. `AppNavigation` uses list-detail adaptive scenes.
- **Filter** is ViewModel-side (`FilterType`), not a Room query.

## Attachments

Copy picker URIs into `filesDir/attachments/` with a UUID name. Open via FileProvider (`${applicationId}.fileprovider`, `res/xml/file_paths.xml`).

Policy lives in `AttachmentConstraints`: PDF, DOCX, MP4, JPEG/PNG/WebP/GIF/HEIC/HEIF; **100 MB** max. Reject with the existing user-facing strings. Queue on edit, persist only on save; removals apply on save.

## Commands

From the project root (Android SDK from `local.properties`):

```
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

On Windows PowerShell use `.\gradlew.bat` with the same tasks.

## Conventions

Keep persistence on-device. Match existing Compose Material 3 and Navigation 3 patterns. Prefer Kotlin Flows/`StateFlow` over one-shot UI state.

`app/build.gradle.kts` lists CameraX, Retrofit, location, and DataStore; those are unused. Wire a feature before depending on them.

After behavior changes, run the unit tests above. Extend `AttachmentConstraintsTest` when changing allowed types, size limits, or copy limits.
