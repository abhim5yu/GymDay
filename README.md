# GymDay

A Kotlin + Jetpack Compose workout planner, daily training log, and nutrition shopping list.

## Visual direction

- **App:** Material 3 (Material You) with a restrained Neon Lime accent on a flat charcoal/warm-off-white tonal surface system (`ui/theme/Theme.kt`) — no gradients, shadows, elevation, glow or blur anywhere. Dark palette: `#17181B` background, `#202226` cards, `#282B30` elevated surfaces, `#3A3E44` borders, Neon Lime `#B9F229` primary. Light palette: warm off-white `#FAF8F3` background, white cards, same restrained lime primary. Both support System/Light/Dark via the segmented control in Settings. Mint/lavender/peach/sky-blue are available as restrained secondary accent tokens (`Mint`, `Lavender`, `Peach`, `SkyBlue` in `Theme.kt`) used sparingly for categorical variety (e.g. the two Daily Intake stat tiles on Nutrition), never as the primary CTA color.
- **Widget:** unchanged compact bento card; not yet restyled to match (see Remaining work).
- **Media:** exercise demonstration media (photo/GIF) is picked from the user's gallery via `ActivityResultContracts.GetContent()` and stored under the app's private `files/exercise_media` directory. Coil 3 GIF support is included. If no media is attached, the exercise card shows a neutral icon placeholder — nothing invented.

## UI/UX pass (this session)

A senior-UI/UX-engineer pass across all 5 screens, surgical rather than a rewrite — existing architecture, APIs, IDs and working features were preserved:

- Replaced the color system that a concurrent session had left in a "Tomato" salmon/red palette with the Neon Lime + warm tonal system described above (the brief calls for a *restrained* lime accent, not a red/tomato one).
- Every screen's root container now has `.statusBarsPadding()` — `MainActivity` calls `enableEdgeToEdge()`, so without this the back arrow/title on each screen sat under the status bar clock/battery icons.
- Home: removed the redundant "Import a plan →" link that appeared inside the Workout-of-the-Day card even on legitimate rest days, duplicating the always-visible "Import workout plan" card above it.
- Nutrition: replaced the confusing stacked "Bought" + "Recipe" checkbox pair on each food row with one primary (purchase) checkbox plus a small bookmark toggle for recipe selection; calorie/protein figures are now hidden on a row when both are zero/unset instead of showing "0 kcal / 0.0 g protein".
- Import Plan: "View prompt" and "Copy prompt" are now the same `OutlinedButton` style side by side (equal width), instead of a mismatched `TextButton` + `OutlinedButton` pair.
- Replaced a few hardcoded `Color.Black` / `Color(0xFFCC4545)` literals (switch thumb, selected chip label, error text) with theme tokens (`OnLime`, `DangerRed`) so they stay correct in both Light and Dark mode.
- Fixed remaining "D-DAY" branding strings in `AndroidManifest.xml` (app label, widget receiver label) and the home-screen widget's own text/accent color.

**Heads up for the next session:** this repo has had rapid-fire concurrent sessions (redesign commits landed on `main` mid-task here, labelled "Tomato-inspired Material 3 color system" etc.). Check `git log` before assuming this README is in sync with `main`, and prefer small, surgical diffs over broad rewrites to avoid clobbering parallel work.

## Screens

- **Home** (`ui/home`) — today's split, progress bar, Start Workout, Nutrition and Import Plan shortcuts, week strip.
- **Workout** (`ui/workout`) — exercise cards with demo media, sets/reps/weight, a checkbox for set tracking, and an expandable section for target muscles, step-by-step instructions, and personal notes. "Add exercise" lets you attach a demo photo/GIF.
- **Nutrition** (`ui/nutrition`) — weekly shopping list with daily/weekly purchase quantities, calories and protein per item, and a running daily total against the stated targets (110–130 g protein, 2000–2400 kcal). No prices are shown: quantities/calories are calculated (see below), but no real price data was given, so none is invented.
- **Import Plan** (`ui/importplan`) — paste a plan as plain text (e.g. `Monday: Push-ups 3x10-12, Squats 3x15` or `Wednesday - Rest`); `data/PlanTextParser.kt` parses it locally (no network/AI call — this is a plain rule-based parser, kept honest about what it is) and previews it before saving, replacing that day's exercises.
- **Settings** (`ui/settings`) — daily reminder time, System/Light/Dark theme, app update check; unchanged logic this session.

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
- Widget is still on its own compact style; restyling it to match the current app theme is a separate follow-up.
- No in-app "Progress" / streak screen yet (it appeared in the reference design but wasn't part of this round's scope); can be added as real stats computed from stored completion data.
- Exercise demo media must be attached manually per exercise (gallery picker) — there's no bundled exercise media library.
- The Settings reminder time is still two raw Hour/Minute number fields plus a "Save reminder time" button rather than a single tappable time pill with a native time picker — functional, just not the most polished pattern; left alone this round per "minimal, surgical changes".
- Validate the project builds with the Android Gradle Plugin and Kotlin versions configured in the version catalog before publishing. Broader UI/database tests still remain.
