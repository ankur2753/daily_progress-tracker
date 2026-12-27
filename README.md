# AriseOS

AriseOS is an offline-first Android app for tracking daily habits, sequential milestones, gym sessions, and meals under a rank and XP system inspired by Solo Leveling.

There is no backend, no account signup, no cloud sync, and no `INTERNET` permission in `AndroidManifest.xml`. Everything lives on your device in Room (SQLite) and exports to plain JSON through Android's Storage Access Framework.

I originally built it for a 90-day personal reset, so the starter data reflects moving into a solo flat, lifting, career prep, social reps, and side projects. Every quest, milestone, and workout routine is editable or deletable inside the app, and changing the defaults takes one file edit.

## Design rules

- OLED monochrome palette only. Background `#0A0A0A`, cards `#141414`, 1dp borders `#262626`, primary text `#F5F5F5`, muted text `#888888`, white `#FFFFFF` and restrained ice blue `#60A5FA` accents.
- Zero emojis anywhere in the UI, seed data, or widgets. Thin-stroke `Icons.Outlined.*` vectors only.
- Monospace font for ranks, levels, XP, percentages, streaks, dates, and short codes. Sans-serif for titles and notes.

## Features

### Rank and five pillars

Total XP moves you from `E-RANK` to `S-RANK`.

| Rank | XP range |
| --- | --- |
| `E-RANK` | 0 to 499 |
| `D-RANK` | 500 to 1,499 |
| `C-RANK` | 1,500 to 3,499 |
| `B-RANK` | 3,500 to 6,499 |
| `A-RANK` | 6,500 to 9,999 |
| `S-RANK` | 10,000+ |

Overall level increases every `200 XP`. Each pillar level increases every `150 XP`.

The 5 pillars are `Physique` (`PHY`), `Career` (`CAR`), `Social` (`SOC`), `Craft` (`CRF`), and `Foundation` (`FND`).

### Four tabs

- **Status.** Rank card with level, overall completion percentage, XP to next rank, current streak, and today's quest count. Below that, horizontal progress bars for the 5 pillars and today's recurring daily quests with quick toggle, edit/delete, and a 30-day completion count (`4/30D`) on each row.
- **Physique.** Split into two views.
  - **Gym sessions.** Log workouts with split name, duration, body weight (`kg`), XP (`+30 XP` default), notes, and exercise rows (`sets x reps @ kg`). Includes reusable **workout routines (presets)** with a manager dialog, one-tap quick-start chips, and a preset dropdown inside the session dialog that pulls the last logged weight for each exercise.
  - **Meals and protein.** Step through dates, set a daily protein target (`120g` default), and log meals by slot (`Breakfast`, `Lunch`, `Dinner`, `Snack`) with text, approximate protein, optional kcal, camera capture, or gallery pick. Photos save to app-private storage (`files/meal_photos/`) via `FileProvider`, and Room stores only the file path so images can be analyzed later without bloating SQLite. Hitting the daily protein target adds a `+20 XP` bonus once per day and auto-checks the matching Physique daily quest. Logging a gym session does the same.
- **Milestones.** Horizontal pillar filter chips (`All`, `Physique`, `Career`, `Social`, `Craft`, `Foundation`) and a vertical timeline marking checkpoints as `CLEARED`, `ACTIVE`, or `UPCOMING`. A floating `+` button adds either a checkpoint or a daily quest.
- **Log.** 30-day monochrome consistency heatmap, active-day and best-streak counters, weekly XP breakdown by pillar, and local JSON export/import via Storage Access Framework.

### Two home screen widgets (Jetpack Glance)

Both widgets observe live Room `Flow`s and refresh immediately after changes inside the app.

- **AriseOS Status.** Resizable `4x2` (collapses to `2x2`) widget showing rank, level, XP, overall percentage, today's quest count, overall XP bar, and a 5-pillar strip (`PHY`, `CAR`, `SOC`, `CRF`, `FND`). Tapping opens the app.
- **AriseOS Dailies.** Resizable `4x3` (down to `2x2`) interactive checklist widget. Tapping any quest row toggles it straight in Room and updates both widgets. Tapping the header opens the app.

## Tech stack

| Layer | Library / Version |
| --- | --- |
| Language | Kotlin `2.1.10` |
| UI | Jetpack Compose (BOM `2025.02.00`), Material 3, Navigation Compose `2.8.8` |
| Database | Room `2.7.0` with KSP `2.1.10-1.0.31` (schema v3 with explicit migrations) |
| Widgets | Jetpack Glance `1.1.1` (`glance-appwidget`, `glance-material3`) |
| Async | Kotlin Coroutines `1.10.1` and `StateFlow` |
| Serialization | Built-in `org.json` (no extra JSON dependency) |
| SDK targets | `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35` |
| Build | AGP `8.8.2`, Gradle `8.11.1`, JDK `17` |

## Project structure

```text
app/src/main/java/com/ariseos/app/
  AriseApplication.kt
  MainActivity.kt
  data/
    db/
      AriseDatabase.kt          # Room schema v3 + MIGRATION_1_2, MIGRATION_2_3
      Converters.kt
      Daos.kt                   # Quests, logs, checkpoints, gym, routines, meals, meta
      SeedData.kt               # One-time starter quests, checkpoints, gym routines
    model/
      Entities.kt
      Pillar.kt                 # 5 core life pillars
      RankInfo.kt               # Rank tiers and UI summary models
    progression/
      ProgressionCalculator.kt  # XP, ranks, streaks, heatmap, weekly breakdown
    repository/
      AriseRepository.kt        # DB transactions, auto-tick logic, widget sync
      JsonBackupManager.kt      # Schema v3 JSON export/import (reads v1/v2/v3)
      MealPhotoStorage.kt       # FileProvider capture, gallery copy, safe thumbnails
  ui/
    AriseApp.kt                 # 4-tab NavHost, SAF launchers, photo launchers, dialogs
    AriseViewModel.kt
    components/
      GymSessionDialog.kt       # Session editor + preset routine dropdown
      MealEntryDialog.kt        # Meal editor + camera/gallery + photo viewer
      MinimalComponents.kt      # Card, progress bar, checkbox, XP badge, icons
      QuestCheckpointEditorDialog.kt
      RoutineDialogs.kt         # Routine manager and routine editor
    screens/
      StatusScreen.kt
      PhysiqueScreen.kt
      CheckpointsScreen.kt
      LogScreen.kt
    state/
      AriseUiState.kt
    theme/
      Color.kt, Theme.kt, Type.kt
  widget/
    AriseGlanceWidget.kt        # Status summary widget (4x2 / 2x2)
    AriseWidgetReceiver.kt
    AriseChecklistWidget.kt     # Interactive daily quest checklist widget
    AriseChecklistWidgetReceiver.kt
```

## Customizing starter data

First-launch seed data lives in `app/src/main/java/com/ariseos/app/data/db/SeedData.kt`:

- `initialDailyQuests()` sets the default recurring habits.
- `initialCheckpoints()` sets the default milestones per pillar.
- `initialGymRoutines()` sets the starter workout presets (`Push`, `Pull`, `Legs & Core`).

Seeds run once and set flags (`seeded_v1`, `seeded_routines_v1`) in `app_meta`, so deleting an item in the UI keeps it deleted. To re-seed after editing `SeedData.kt`, clear app storage or reinstall.

The 5 pillar names and 3-letter codes live in `app/src/main/java/com/ariseos/app/data/model/Pillar.kt`.

## Building from source

### Option 1: Android Studio

1. Clone this repository and open the root folder in Android Studio.
2. Let Gradle sync with JDK 17 and Android SDK 35.
3. Run the `app` configuration on a physical device or emulator running Android 8.0+ (API 26).

### Option 2: Command line

Requires JDK 17, Android SDK Platform 35, and Build Tools 35.0.0.

```bash
cp local.properties.example local.properties
# Edit local.properties so sdk.dir points to your Android SDK path.

export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/Android/Sdk

./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.ariseos.app/.MainActivity
```

If `./gradlew` times out downloading the Gradle distribution on a slow connection, install Gradle `8.11.1` locally and run `gradle assembleDebug`.

## Adding the widgets

1. Long-press your home screen and open **Widgets**.
2. Find **AriseOS**.
3. Drag **AriseOS Status** and/or **AriseOS Dailies** onto your home screen and resize as needed.

## Backups and notes

- JSON exports in the **Log** tab use schema version `3` and include quests, quest logs, checkpoints, gym sessions, exercises, workout routines, meal logs, and your protein target. Imports stay compatible with v1 and v2 backups.
- Meal photos are **not** embedded inside the JSON export. Only their local file paths are saved, so back up `files/meal_photos/` separately if you clear app storage or move phones.
- Room uses explicit migrations (`MIGRATION_1_2` and `MIGRATION_2_3`) rather than destructive fallback, so updates keep existing data intact.
- Remember to disable USB debugging after sideloading if banking or UPI apps on your phone complain about it.

## License

MIT. See [LICENSE](LICENSE).
