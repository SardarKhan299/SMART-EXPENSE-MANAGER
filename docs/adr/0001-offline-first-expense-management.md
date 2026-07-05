# ADR 0001 - Offline-first Expense Management

## Status

Accepted

## Context

Expense capture must work when users are travelling, in taxis, or in low-connectivity locations. Blocking expense creation on network availability would directly hurt the core workflow.

## Decision

The Android feature uses Room as the source of truth. New expenses are inserted locally first with `isSynced = false`. The UI observes Room through Kotlin Flow and updates immediately. Sync is handled by the repository through a Retrofit API boundary.

## Consequences

- The app remains useful offline.
- Business logic stays testable because the domain depends on `ExpenseRepository`, not Room or Retrofit.
- The sync implementation can evolve into WorkManager background sync without changing presentation/domain layers.
- Conflict resolution is intentionally simple in this feature and follows pending-sync/last-write-wins semantics.
