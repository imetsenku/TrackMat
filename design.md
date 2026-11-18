# Learning Materials — Design

Local-only Android app for storing learning materials. Package `com.example.atry`.

## Product

Each material has:

- **Title** (required)
- **Type** (`ASSIGNMENT`, `ACTIVITY`, `EXERCISE`, `PROJECT`, or `CUSTOM`)
- **Custom type name** (required when type is `CUSTOM`; otherwise empty)
- **Notes**
- **Due date and time** (required)
- Optional **attachments** copied on-device

## Material type

On add/edit, type is chosen from a dropdown: **Assignment, Activity, Exercise, Project, Custom Material Type**. Choosing Custom shows a **Custom type** text field for a unique name (e.g. Quiz). Save is disabled until that name is non-blank.

Dashboard, details, and badges show title-case preset labels, or the custom name for `CUSTOM`. The dashboard filter is ViewModel-side: **All, Assignment, Activity, Exercise, Project, Custom** (all custom names share the Custom filter).

Room `learning_material_database` v3: `customTypeName` added via `MIGRATION_2_3`. Keep `MIGRATION_1_2`.

## Due date

Due date is a required deadline: calendar **day plus time of day**, stored as epoch milliseconds (`Long`) on `LearningMaterial.dueDate`.

- On add/edit, tapping the **Due Date** card opens a Material 3 **date picker**, then a **12-hour time picker**.
- Any date is allowed, including past dates. Cancel/dismiss leaves the previous value.
- New materials default to **now + 1 day** (same local clock as “now”).
- Dashboard, details, and the edit card show `MMM dd, yyyy, h:mm a`.
- There is no way to clear the due date; overdue styling, reminders, and sort-by-due-date are out of scope.

## Architecture

MVVM. `LearningMaterialViewModel` owns UI state (Room + `AttachmentStorage` via `Factory`).

- Room `learning_material_database` v3: `LearningMaterial`, `MaterialAttachment` (FK cascade).
- Repository is the only path to DAO + files.
- Navigation 3: dashboard → details → add/edit.
- Filter is ViewModel-side (`FilterType`), not a Room query.

## Attachments

Picker URIs are copied into `filesDir/attachments/` with a UUID name and opened via FileProvider. Policy: PDF, DOCX, MP4, JPEG/PNG/WebP/GIF/HEIC/HEIF; 100 MB max. Queue on edit; persist/remove only on save.
