# Project Plan

Create a Learning material storage app, its purpose is to only store assignments and activities.

## Project Brief

# Project Brief: Learning Material Storage App

## Features
1. **Material Dashboard:** A central list view displaying all saved assignments and activities, allowing users to quickly browse their stored materials.
2. **Add Material Entry:** A simple input form to create and store new learning materials, capturing essential details like title, material type (assignment or activity), and notes/due date.
3. **Material Details & Editing:** A dedicated view to read the full details of a specific assignment or activity, with the ability to update or modify the stored information.
4. **Basic Filtering:** A quick toggle or filter mechanism to isolate and view only assignments or only activities to help users easily find what they need.

## High-Level Tech Stack
* **Language:** Kotlin
* **UI Toolkit:** Jetpack Compose
* **Navigation & Adaptive Strategy:** Jetpack Navigation 3 (state-driven) and Compose Material Adaptive (for responsive, adaptive layouts across devices).
* **Architecture & Asynchrony:** MVVM pattern utilizing Kotlin Coroutines and StateFlow.
* **Local Persistence:** Room Database (explicitly required to reliably store and retrieve the assignments and activities on the device).

## Implementation Steps

### Task_1_DatabaseSetup: Set up Room Database, Entity, Dao, and Repository for Learning Materials
- **Status:** COMPLETED
- **Updates:** Room DB, Entity, Dao, and Repository set up successfully. Includes MaterialType enum (ASSIGNMENT, ACTIVITY). Build succeeded.
- **Acceptance Criteria:**
  - Room database is implemented
  - CRUD operations are defined in Dao
  - Repository exposes data via Flow

### Task_2_ViewModelSetup: Implement MVVM architecture with Kotlin Coroutines and StateFlow for state management
- **Status:** COMPLETED
- **Updates:** ViewModel created with Coroutines and StateFlow. Exposes materials (with filtering support), currentMaterial, and CRUD operations. Build succeeded.
- **Acceptance Criteria:**
  - ViewModel handles state for dashboard, details, and forms
  - Filtering logic for assignments/activities is implemented

### Task_3_UIAndNavigation: Build UI screens with Jetpack Compose and setup Jetpack Navigation 3
- **Status:** COMPLETED
- **Updates:** Navigation and filtering bugs fixed during refinement loop.
- **Acceptance Criteria:**
  - Dashboard with filtering works
  - Add/Edit forms are functional
  - Material Details screen is implemented
  - Navigation flows correctly between screens
  - Adaptive layouts are used

### Task_4_RunAndVerify: Run and Verify application stability and requirements
- **Status:** COMPLETED
- **Updates:** Post-refinement verification successful. All navigation and filtering bugs are fixed. App is stable with no crashes.
- **Acceptance Criteria:**
  - project builds successfully
  - app does not crash
  - make sure all existing tests pass
  - Filtering, adding, and editing materials work seamlessly
- **Duration:** N/A

