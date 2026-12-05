# GymDay

A Kotlin + Jetpack Compose workout planner, daily training log, and nutrition shopping list.

## Visual direction

- **App:** Black/charcoal canvas (`#0B0B0B` background, `#161616` cards, `#2B2B2B` borders), bold typography, neon-lime (`#C6FF3D`) accents on buttons, progress bars, checkboxes and the current day. Dark `MaterialTheme` (`ui/theme/Theme.kt`). The launch theme (`AndroidManifest.xml`) is also dark to avoid a white flash before Compose loads.
- **Widget:** unchanged compact bento card; not yet restyled to the dark theme (see Remaining work).
- **Media:** exercise demonstration media (photo/GIF) is picked from the user's gallery via `ActivityResultContracts.GetContent()` and stored under the app's private `files/exercise_media` directory. Coil 3 GIF support is included. If no media is attached, the exercise card shows a neutral icon placeholder — nothing invented.

## Screens

- **Home** (`ui/home`) — today's split, progress bar, Start Workout, Nutrition and Import Plan shortcuts, week strip.
- **Workout** (`ui/workout`) — exercise cards with demo media, sets/reps/weight, a checkbox for set tracking, and an expandable section for target muscles, step-by-step instructions, and personal notes. "Add exercise" lets you attach a demo photo/GIF.
- **Nutrition** (`ui/nutrition`) — weekly shopping list with daily/weekly purchase quantities, calories and protein per item, and a running daily total against the stated targets (110–130 g protein, 2000–2400 kcal). No prices are shown: quantities/calories are calculated (see below), but no real price data was given, so none is invented.
- **Import Plan** (`ui/importplan`) — paste a plan as plain text (e.g. `Monday: Push-ups 3x10-12, Squats 3x15` or `Wednesday - Rest`); `data/PlanTextParser.kt` parses it locally (no network/AI call — this is a plain rule-based parser, kept honest about what it is) and previews it before saving, replacing that day's exercises.
- **Settings** (`ui/settings`) — daily reminder time, unchanged logic.

## Seeded data (first launch only, never overwrites later edits)

- **Workout split:** Mon/Thu = Upper Body, Tue/Fri = Lower Body, Wed/Sun = Rest, Sat = Rest / Light Walking.
- **Upper Body exercises** (Mon & Thu): Push-ups (3×8-12), Backpack Rows (3×10-12), Pike Push-ups (3×6-10), each with standard form-cue instructions and target muscles.
- **Lower Body (Tue/Fri) has no seeded exercises yet** — no exercise list for these days was available to build from, and none was invented. The day shows "Add exercise" so they can be filled in (or pasted via Import Plan) when available.
- **Nutrition shopping list:** Eggs, Milk, Bananas, Chicken Breast, Curd, Rice, Peanuts, Dal. Quantities, calories and protein are calculated from standard per-100g nutrition reference values for each food against the stated daily targets (see `basis` field on each `NutritionItemEntity` for the exact reference figure used, e.g. "Raw skinless chicken breast: ~120 kcal, 22.5g protein per 100g"). Totals land at ~2098 kcal / ~123.6 g protein per day, inside the stated ranges.

## Build

1. Open this repository in Android Studio, or push it to GitHub.
2. Use JDK 17 and Android SDK 35.
3. Run `gradle :app:assembleDebug`.
4. GitHub Actions (`.github/workflows/build-apk.yml`) builds and signs a release APK on every push to `main`, uploading it as a workflow artifact and attaching it to a new GitHub Release tagged `gymday-build-<run_number>`.

## Notes

- Package: `com.gymday`; minSdk 26, targetSdk 35.
- Room (schema v2) stores workout splits, exercises and nutrition items; DataStore stores reminder settings. Schema v2 adds `nutrition_items` and two `ExerciseEntity` fields (`instructionSteps`, `targetMuscles`); `fallbackToDestructiveMigration(true)` is set since there is no installed base with real user data yet — add a real migration before shipping to anyone who already has v1 data.
- WorkManager schedules a daily reminder. Android 13+ requires notification permission.
- The widget deep-links to `gymday://workout/{day}`.

## Remaining / next steps

- **Lower Body exercises (Tue/Fri)** — need the actual exercise list to seed; nothing was invented in its place.
- Widget is still on the old light/pastel style; restyling it to match the dark/lime app theme is a separate follow-up.
- No in-app "Progress" / streak screen yet (it appeared in the reference design but wasn't part of this round's scope); can be added as real stats computed from stored completion data.
- Exercise demo media must be attached manually per exercise (gallery picker) — there's no bundled exercise media library.
- Validate the project builds with the Android Gradle Plugin and Kotlin versions configured in the version catalog before publishing. Broader UI/database tests still remain.
