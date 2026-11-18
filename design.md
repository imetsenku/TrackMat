# Learning Materials — Design

Local-only Android app for storing learning materials. Package `com.example.trackmat`.

## Product

Each material has:

- **Title** (required)
- **Type** (`ASSIGNMENT`, `ACTIVITY`, `EXERCISE`, `PROJECT`, or `CUSTOM`)
- **Custom type name** (required when type is `CUSTOM`; otherwise empty)
- **Notes**
- **Due date and time** (required)
- **Progress** (`NOT_STARTED`, `IN_PROGRESS`, or `FINISHED`)
- Optional **attachments** copied on-device

## Material type

On add/edit, type is chosen from a dropdown: **Assignment, Activity, Exercise, Project, Custom Material Type**. Choosing Custom shows a **Custom type** text field for a unique name (e.g. Quiz). Save is disabled until that name is non-blank.

Dashboard, details, and type chips show title-case preset labels, or the custom name for `CUSTOM`. Types use Trello label bars (Assignment red, Activity green, Exercise yellow, Project blue, Custom purple). The dashboard filter is ViewModel-side: **All, Assignment, Activity, Exercise, Project, Custom** (all custom names share the Custom filter).

Room `learning_material_database` v4: `customTypeName` added via `MIGRATION_2_3`; `progress` added via `MIGRATION_3_4`. Keep `MIGRATION_1_2`.

## Progress

Progress is one of **Not started**, **In progress**, or **Finished**, stored as `TaskProgress` on `LearningMaterial.progress`. New materials and rows migrated from v3 start as **Not started**.

- Dashboard cards show the status words under the title. The card still opens details.
- Details uses a three-way segmented control. A tap saves immediately.
- Add/edit uses the same control as form state and writes it only on Save.
- The dashboard type filter is unchanged.

## Due date

Due date is a required deadline: calendar **day plus time of day**, stored as epoch milliseconds (`Long`) on `LearningMaterial.dueDate`.

- On add/edit, tapping the **Due Date** card opens a Material 3 **date picker**, then a **12-hour time picker**.
- Any date is allowed, including past dates. Cancel/dismiss leaves the previous value.
- New materials default to **now + 1 day** (same local clock as “now”).
- Dashboard, details, and the edit card show `MMM dd, yyyy, h:mm a`.
- Due-date color is semantic: **overdue** (past now) uses `#C9372C`; **due soon** (within 24 hours) uses `#B65C02`; later dates use secondary text `#5E6C84`. **Finished** uses that same secondary text and does not show overdue or due-soon color.
- There is no way to clear the due date; reminders and sort-by-due-date are out of scope.

## Architecture

MVVM. `LearningMaterialViewModel` owns UI state (Room + `AttachmentStorage` via `Factory`).

- Room `learning_material_database` v4: `LearningMaterial`, `MaterialAttachment` (FK cascade).
- Repository is the only path to DAO + files.
- Navigation 3: dashboard → details → add/edit. Delete from edit pops back to the dashboard and shows a snackbar (`Material deleted.`).
- Filter is ViewModel-side (`FilterType`), not a Room query.

## Attachments

Picker URIs are copied into `filesDir/attachments/` with a UUID name and opened via FileProvider. Policy: PDF, DOCX, MP4, JPEG/PNG/WebP/GIF/HEIC/HEIF; 100 MB max. Queue on edit; persist/remove only on save.

## Visual language

Trello tokens from `ui/DESIGN-android.md`, applied to the existing three screens (not a kanban board). Prototype: `ui/prototype.html`.

- Fixed light `TrackMatTheme` (`TrelloColors` / `TrelloTypography`). No Material You dynamic color, no dark theme.
- Dashboard uses board-blue chrome (`#0079BF`), a Filter chip, Trello-style white cards, and a square action-blue FAB (`#0C66E4`). No bottom navigation bar.
- Details and add/edit use white top bars on list-surface (`#F1F2F4`), uppercase section labels, and navy-tinted card shadows.
- Action blue is the only CTA color; delete uses overdue red.
