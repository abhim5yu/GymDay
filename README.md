# GymDay

A Kotlin + Jetpack Compose workout planner, daily training log, and nutrition shopping list.

## Visual direction

- **App:** Material 3 (Material You) with a restrained Neon Lime accent on a flat charcoal/warm-off-white tonal surface system (`ui/theme/Theme.kt`) — no gradients, shadows, elevation, glow or blur anywhere. Dark palette: `#17181B` background, `#202226` cards, `#282B30` elevated surfaces, `#3A3E44` borders, Neon Lime `#B9F229` primary. Light palette: warm off-white `#FAF8F3` background, white cards, same restrained lime primary. Both support System/Light/Dark — from Settings, or from the quick-toggle button in Home's header (added this session; both write/read the same `gymday_appearance` SharedPreferences key, so they stay in sync). Mint/lavender/peach/sky-blue remain available as restrained secondary accent tokens (`Mint`, `Lavender`, `Peach`, `SkyBlue` in `Theme.kt`), used sparingly for categorical variety, never as the primary CTA color.
- **Home layout:** rebuilt this session as a true 2-column Material 3 Bento grid (`ui/home/HomeScreen.kt`), matching the project's Bento design-system brief: a 2-wide hero tile for the day currently previewed, two 1x1 stat tiles (Tomorrow / Completed with a flat progress bar), a 2-wide exercise preview, and two 1x1 quick-action tiles (Import plan, Nutrition). Flat `premiumCard` surfaces throughout, no shadows/gradients, 14–24dp gaps and corner radii. This is also the Kotlin port of the Home screen in the uploaded HTML prototype (`GymDay – Workout Planner.html`).
- **Widget:** unchanged compact bento card; still not restyled to match the current app theme (see Remaining work — this was already true before this session).
- **Media:** exercise demonstration media (photo, GIF **or now video**) is picked via the Android Photo Picker (`ActivityResultContracts.PickVisualMedia`, image+video) or pasted directly from the clipboard, and stored under the app's private `files/exercise_media` directory. Tapping a thumbnail opens a fullscreen viewer (`ui/common/MediaViewer.kt`) with native video controls. If no media is attached, the exercise card shows a neutral icon placeholder — nothing invented.

## This session — HTML prototype feature port + Home Bento redesign

The person supplied a standalone HTML prototype ("GymDay – Workout Planner") and asked for its new ideas to be ported into this Kotlin app. Compared the prototype screen-by-screen against the real code (not just this README, which a previous session flagged as sometimes stale — and it was: see the "Seeded data" correction below) before changing anything:

- **Home → Bento grid.** See "Visual direction" above. Business logic (selected-day preview, `WorkoutViewModel` wiring) is unchanged; only the layout and the new Tomorrow/Completed tiles are new. Getting tomorrow's exercise count needed one small, genuinely new data path rather than an invented number: `WorkoutDao.observeExerciseCount(day)` → `WorkoutRepository.exerciseCount(day)` → `WorkoutViewModel.exerciseCountFlow(day)`.
- **Exercise reordering.** The prototype's headline Workouts-tab feature is hold-and-drag reordering. `ExerciseEntity` gained a `sortOrder` column (Room schema **v2 → v3**, same destructive-fallback bump already used for v1→v2 — `fallbackToDestructiveMigration(true)` is still set in `di/AppModule.kt`, so existing installs lose their saved exercises on this update, same as last time; add a real `Migration` before shipping to anyone with real data, as the previous README already warned). Implemented as **move-up/move-down buttons** on each exercise card rather than free-drag gestures: this environment has no Android SDK/emulator to verify a custom pointer-drag implementation, and a wrong gesture-math bug is worse than a slightly less flashy control. Free drag-and-drop is a reasonable follow-up once someone can test on a device.
- **Photo *and* video demo media, plus clipboard paste.** `WorkoutRepository.importMedia()` now recognizes common video MIME types; both exercise dialogs use `PickVisualMedia.ImageAndVideo` instead of an images-only `GetContent()`, and both have a new "Paste" button that reads a pasted image/video straight off the system clipboard.
- **Fixed a latent bug while adding video thumbnails:** `coil-gif` was already a gradle dependency and the old README's "Coil 3 GIF support is included" line was aspirational, not real — Coil 3 does not auto-register decoders from the classpath, and nothing in the app ever built a custom `ImageLoader`, so GIFs were never actually animating. `GymDayApp` now implements `SingletonImageLoader.Factory` and registers both `GifDecoder` and the new `VideoFrameDecoder` (from the new `coil-video` dependency). This is required for the new video feature to show anything at all, and it also makes the pre-existing GIF support real.
- **AI import / Import Plan — checked, not changed.** The prototype's "AI import" tab (compose a prompt, paste back AI JSON, preview, merge-or-replace) already exists here in a *more* capable form: `data/PlanPrompt.kt` + `data/PlanTextParser.kt` already generate a richer prompt (strength **and** cardio/circuits, plus full nutrition/meals/shopping-list) and already parse JSON first with legacy free-text as a fallback. No changes were made to avoid duplicating or regressing an already-superior feature.
- **Correction to this file:** the previous "Seeded data (first launch only...)" section described a Mon/Thu Upper, Tue/Fri Lower seeded split with specific seeded exercises. That is **not what the code does** — `WorkoutRepository.ensureSeeded()` is `= Unit` (a deliberate no-op; see its own kdoc: "The app now starts empty; nothing is seeded."). The app ships with zero workouts and zero exercises; every screenshot/description implying seeded content was stale. Removed that section below rather than carrying the inaccuracy forward again.
- **Not build-verified.** There is no Android SDK, Gradle/Maven network access, or emulator available in the environment this session ran in (sandboxed container with an allowlisted domain list that excludes Google's Maven/Android repositories), so none of this was compiled or run. Before trusting it: run `gradle :app:assembleDebug` (or let CI do it on push) and look first at (a) the Coil 3 `SingletonImageLoader.Factory`/`ImageLoader.Builder(context).components { add(...) }` shape in `GymDayApp.kt`, (b) the `PickVisualMediaRequest`/`ActivityResultContracts.PickVisualMedia` usage in `WorkoutScreen.kt`, and (c) that the v3 Room bump behaves as expected (destructive recreate, same as v1→v2).

## Screens

- **Home** (`ui/home`) — Bento grid: day strip, hero (previewed day's split + exercise/set chips or Rest), Tomorrow tile, Completed tile with progress bar, exercise preview, Import Plan / Nutrition quick-action tiles, quick theme toggle.
- **Workout** (`ui/workout`) — exercise cards with demo media (photo/GIF/video), sets/reps/weight, a checkbox for set tracking, move-up/move-down reordering, and an expandable section for target muscles, step-by-step instructions, and personal notes. "Add exercise" / "Edit exercise" let you attach a demo photo or video from the gallery or by pasting from the clipboard; tapping a thumbnail opens it fullscreen.
- **Nutrition** (`ui/nutrition`) — weekly shopping list with daily/weekly purchase quantities, calories and protein per item, and a running daily total against the stated targets (110–130 g protein, 2000–2400 kcal). Unchanged this session.
- **Import Plan** (`ui/importplan`) — generate an AI prompt (`data/PlanPrompt.kt`), paste back its JSON reply (or legacy free text), preview, and import — replacing that day's exercises. Covers workouts and nutrition in one plan. Unchanged this session; see "AI import / Import Plan" above for why.
- **Settings** (`ui/settings`) — daily reminder time, System/Light/Dark theme, app update check; unchanged logic this session.

## Build

1. Open this repository in Android Studio, or push it to GitHub.
2. Use JDK 17 and Android SDK 35.
3. Run `gradle :app:assembleDebug`.
4. GitHub Actions (`.github/workflows/build-apk.yml`) builds and signs a release APK on every push to `main`, uploading it as a workflow artifact and attaching it to a new GitHub Release tagged `gymday-build-<run_number>`.

## Notes

- Package: `com.gymday`; minSdk 26, targetSdk 35.
- Room **schema v3** (bumped this session) stores workout splits, exercises and nutrition items; DataStore stores reminder settings. v3 adds `ExerciseEntity.sortOrder` for move-up/down reordering; v2 added `nutrition_items` and `ExerciseEntity.instructionSteps`/`targetMuscles`. `fallbackToDestructiveMigration(true)` is set since there is no installed base with real user data yet — add a real migration before shipping to anyone who already has data on an earlier schema.
- The app ships with **no seeded data** — `ensureSeeded()` on both repositories is a deliberate no-op. Every workout, exercise and nutrition item comes from the user via Import Plan or manual add.
- WorkManager schedules a daily reminder. Android 13+ requires notification permission.
- The widget deep-links to `gymday://workout/{day}`.

## Remaining / next steps

- **Free drag-and-drop** exercise reordering (vs. this session's move-up/move-down buttons) — a reasonable upgrade once there's a device/emulator available to test the gesture math.
- Widget is still on its own compact style; restyling it to match the current Bento theme is a separate follow-up.
- No in-app "Progress" / streak screen yet; can be added as real stats computed from stored completion data.
- Clipboard paste for exercise media reads `ClipboardManager.primaryClip` directly; it only picks up a clip that already carries a content URI (e.g. "Copy image" from another app) — it does not decode raw bitmap/HTML clip data.
- **This session's changes are not build-verified** (no Android toolchain available in the environment they were written in) — see "This session" above for exactly what to check first.
- Validate the project builds with the Android Gradle Plugin and Kotlin versions configured in the version catalog before publishing. Broader UI/database tests still remain.
