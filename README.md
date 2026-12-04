# Savings Tracker

An Android app for the classic money-saving challenge: a grid of amounts that add up to a
savings goal, where you tap one cell each day as you put that amount aside.
Built for the course DLBCSEMSE02 Mobile Software Engineering II at IU International University
of Applied Sciences.

<p>
  <img src="docs/screenshots/home.png" alt="Home: the active challenge and its grid" width="200">
  <img src="docs/screenshots/new-challenge.png" alt="Setting up a new challenge" width="200">
  <img src="docs/screenshots/archive.png" alt="Archive of past challenges" width="200">
  <img src="docs/screenshots/statistics.png" alt="Statistics across all challenges" width="200">
</p>

## What it does

- **Set up a challenge:** goal name, savings target, maximum per day, duration (10, 30, 50 or
  100 days), how the amounts are spread (random, fixed, ascending or descending), and an
  optional daily reminder.
- **Get a grid** whose amounts add up exactly to the target, with no cell above the daily maximum.
- **Tap a cell to mark it as saved.** Home shows saved vs. target, days left, cells done and the
  current streak.
- **Past challenges** end as completed, abandoned or "time's up" and move to the Archive, with
  their dates, the days you saved on and your best streak.
- **Statistics** across all challenges: total saved, best streak, average completion and a
  completion trend.
- **A daily reminder** at a time you choose, skipped on days you've already saved.

Supports dark theme, landscape and TalkBack; saved cells are marked with a check, not by
color alone.

## Built with

Kotlin · XML layouts with Material Design 3 · MVVM (ViewModel and LiveData) ·
Room (SQLite) with a schema migration · WorkManager · JUnit 4

## Project structure

All code is in `app/src/main/java/com/projectreport/savingstracker/`:

| Part | Files |
|---|---|
| Screens | `MainActivity` (Home), `NewChallengeActivity`, `ArchiveActivity`, `StatisticsActivity` |
| ViewModels | `HomeViewModel`, `ArchiveViewModel`, `StatisticsViewModel` |
| Logic (plain Kotlin, unit tested) | `GridGenerator`, `ProgressCalculator`, `StatisticsCalculator`, `ChallengeValidator`, `ReminderTime` |
| Data (Room) | `AppDatabase`, `Challenge`, `Cell`, `ChallengeDao`, `CellDao` |
| Daily reminder | `ReminderScheduler`, `ReminderWorker`, `ReminderNotification` |
| UI helpers | `CellAdapter`, `PlaceholderCellAdapter`, `ArchiveAdapter`, `BottomNavigation`, `ViewInsets` |

## Building and running

1. Open the project in a recent Android Studio (it uses Android Gradle Plugin 9.2 and
   compiles against Android SDK 36).
2. Let Gradle sync, then run the `app` configuration on a phone or emulator with
   **Android 7.0 (API 24) or newer**.
3. On Android 13 and newer, the app asks for notification permission when you create a
   challenge with the reminder switched on.

## Tests

59 local unit tests that run on the computer, no device needed:

| Test class | Tests | Covers |
|---|---|---|
| `GridGeneratorTest` | 9 | grid size, exact sum and limits for all four distributions |
| `ProgressCalculatorTest` | 26 | saved amount, completion, calendar days, days left, streaks |
| `StatisticsCalculatorTest` | 6 | which challenges count toward which statistic |
| `ChallengeValidatorTest` | 12 | the New challenge form checks |
| `ReminderTimeTest` | 6 | when the next reminder is due, incl. daylight saving time |

Run them in Android Studio (right-click `app/src/test` → **Run Tests**) or from the
project folder:

```
./gradlew testDebugUnitTest      (Windows: gradlew.bat testDebugUnitTest)
```

## Sample data (optional)

[`testdata/test-data.sql`](testdata/test-data.sql) fills the app with five challenges whose
results are known in advance, so the Archive and Statistics screens can be checked against
fixed numbers. Run its four statements one at a time in Android Studio's **Database Inspector**
(App Inspection → Database Inspector → New Query Tab). It deletes any existing data first.
