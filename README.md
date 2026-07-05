# Smart Expense Manager - Android Hands-on Feature

This repository contains Part 10 of the Mobile Applications Engineering Manager evaluation: a production-oriented Android implementation of the Expense Management feature.

## Feature Scope

The implemented feature lets a user:

- Add an expense with title, category, amount, and ISO currency code.
- Persist expenses locally using Room.
- See an immediate offline-first expense list.
- Track pending sync state for locally saved records.
- Trigger a Retrofit-backed sync boundary for pending expenses.

The API base URL is a placeholder (`https://api.smartexpense.example/`) because the assessment focuses on mobile architecture and code quality rather than a live backend.

## Technology Stack

- Kotlin
- Jetpack Compose + Material 3
- MVVM with StateFlow
- Clean Architecture
- Hilt dependency injection
- Room local database
- Retrofit network boundary
- Kotlin Coroutines
- JUnit + coroutines-test

## Architecture

```text
presentation/
  ExpenseManagerScreen.kt
  ExpenseManagerViewModel.kt
      |
domain/
  model/
  repository/
  usecase/
      |
data/
  local/       Room database, DAO, entity
  remote/      Retrofit API and DTOs
  repository/  Offline-first repository implementation
```

The UI talks only to the ViewModel. The ViewModel calls use cases. Use cases depend on the `ExpenseRepository` interface. The data layer provides an offline-first repository that saves locally first and syncs pending records through Retrofit.

## Setup

1. Open this folder in Android Studio.
2. Let Gradle sync complete.
3. Run the app on an emulator or Android device.

CLI commands:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Design Decisions

- Expense Management was chosen because it maps directly to the assessment's Smart Expense Manager domain.
- Room is the source of truth, matching the offline-first strategy in the architecture document.
- Retrofit exists behind a repository boundary so backend delivery can lag without blocking mobile development.
- Amounts are stored as integer minor units to avoid floating-point financial errors.
- The sample uses last-write-wins/pending-sync semantics, consistent with the main architecture write-up.

## Assumptions

- Authentication is handled elsewhere in the full product and would inject bearer tokens into OkHttp.
- The backend exposes `POST /v1/expenses` for sync.
- Receipt capture, edit/delete, and conflict UI are intentionally outside this focused hands-on scope.
- SQLCipher would be added for production encrypted Room storage; this sample keeps dependencies lean for review speed.
