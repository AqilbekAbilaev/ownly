# Ownly

A personal inventory app for living with fewer things. You log everything you own, review each item (keep, donate, sell, trash), and watch your item count go down.

- Requirements: https://claude.ai/artifact/EWHKzFdGZ67nsPEhCbAeY9
- Design (phone and desktop screens): https://claude.ai/artifact/JTfyXwAxz4PMgMGnaZPyiX

## How we work

- **Tests first, always.** Write or extend the tests for a feature, run them and see them fail, then write the code until they pass. Never add behaviour without a test that asked for it.
- **Small increments.** One feature at a time. Commit the tests and the implementation as separate commits.
- **Every feature earns its place.** Build only what the requirements' version 1 scope lists. Ideas under "Later" wait.

## Stack

- Kotlin Multiplatform. Android ships first; a desktop app (Compose Multiplatform, JVM) comes later and shares the code.
- `shared/`: domain logic in `commonMain`, tests in `commonTest` (kotlin.test). Runs on the JVM target with no Android SDK needed.
- Planned next: Room (KMP) for storage, an Android app module with Jetpack Compose.
- No server, no account, no internet access in version 1. Data stays on the device.

## Commands

- Run the tests: `gradle :shared:jvmTest`

## Status

- Done: in-memory domain (`Inventory`, `Item`, `Category`, `Status`, `Decision`): adding items, review decisions with undo, let-go history, browsing, filters and place suggestions. 22 tests, all passing.
- Next: storage with Room (KMP), tests first, so the inventory survives closing the app.
