# KaStack Personal Assistant - Kotlin & Android Developer L1 Assignment

An offline-first, private personal assistant application built using Kotlin, Jetpack Compose, Room Database, and WorkManager background syncing. The app features a high-fidelity visual experience with a Canvas-based aura animation, a robust coroutine-based state machine pipeline, and a modular MVVM architecture.

---

## Technical Stack & Architecture Decisions

This project follows **Clean Architecture** principles and **MVVM** pattern:
- **UI Layer**: Built entirely with Jetpack Compose using modern design patterns (radial gradient glow overlays, glassmorphism card panels, slide animations).
- **Domain/State Layer**: Built using a coroutine state machine powered by Kotlin `StateFlow`.
- **Data Layer (Offline-First)**:
  - **Room Database**: Local storage for message logs and reminder cache.
  - **DataStore Preferences**: Local storage for the user profile, serialized to JSON string using Kotlinx Serialization.
  - **WorkManager**: Background synchronization triggered by network availability constraints.

---

## Features Breakdown

### Part 1: Onboarding Flow
- A 3-step swipeable/navigable onboarding flow managed by a dedicated `OnboardingViewModel`.
- **Step 1**: Value proposition slides that fade-in and slide-up sequentially using spring animation timers.
- **Step 2**: Forms for name, age, phone number, and a mock OTP validation (hardcoded `1234` check). Errors are validated inline before proceeding.
- **Step 3**: A tag grid of personality traits where the user chooses exactly 3 traits.
- **DataStore Persistence**: The collected data is serialised into a single `UserProfile` data class and persisted instantly. Back-navigation maintains input values correctly to avoid data loss.

### Part 2: Home Screen & Aura Circle
- **Aura Circle Composable**: Built with pure Canvas API (`drawCircle` and radial gradients) that creates overlapping glowing rings.
  - *Idle state*: The rings slowly breathe (radius and alpha expand and contract via infinite animations).
  - *Listening state*: Activated by the microphone toggle button (requests runtime permission `RECORD_AUDIO`). Uses `AudioRecord` to record microphone audio and adjust the glowing aura scale/radius in real-time according to voice amplitude. Includes a simulation fallback if permission is denied.
- **Input Transition**: Clicking the keyboard icon slides up a custom neon card text input panel from the bottom using spring slide animations.
- **Parallax Scroll**: Dragging the page upward fades out the Aura circle, scales it down, and slides it up more slowly than the scroll rate (parallax effect), transitioning into a scrollable chat history.

### Part 3: Coroutine State Machine
- Every message sent runs through a pipeline: `Typing` -> `Validating` -> `Processing` -> `Responding` -> `Idle` using sealed classes.
- **Concurrency & Cancellation**: If a new message is sent during `Processing` or `Responding` states, the previous job is cancelled and the new pipeline runs immediately.
- **Timeout**: The `Processing` state has a strict 8-second timeout limit using `withTimeout`. Exceeding this limit transitions the app to an `Error` state with a retry option.

### Part 4: Room & SyncManager
- **Database Schema**: Entities are `UserProfileEntity`, `ChatMessageEntity` (storing `MessageMeta` via Room custom `TypeConverters`), and `ReminderEntity`. All query interfaces return Kotlin `Flow`s.
- **Pagination**: Message queries are paginated, fetching 20 messages at a time. The list automatically fetches more when scrolled to the end.
- **WorkManager Sync**: Emits current sync status (`Idle`, `Syncing`, `Success`, `Error`) through a StateFlow. Runs a `CoroutineWorker` when connected to network (`NetworkType.CONNECTED`). Implements differential syncs using `lastSyncedAt` timestamps and local-wins conflict resolution.

### Part 5: Local Backup System Design
- Complete migration strategy for on-device local storage to a new phone. See details in [system_design.md](file:///Users/harshsomankar/.gemini/antigravity/scratch/KaStackAssistant/system_design.md).

---

## How to Build and Run the App

1. Set this directory as your active workspace.
2. Open in Android Studio or build using Gradle Wrapper:
   ```bash
   ./gradlew assembleDebug
   ```

---

## How to Run Unit Tests

Execute the state machine pipeline tests verifying happy paths, timeouts, and cancellation flows:
```bash
./gradlew testDebugUnitTest
```
All unit tests compile and pass successfully.
