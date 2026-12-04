# GymDay

A Kotlin + Jetpack Compose workout planner and daily training log.

## Visual direction

- **Widget:** compact warm-cream bento card with a dark 2px outline, hard offset shadow, today's split, up to three exercise names, and a clear tap-to-open affordance.
- **App:** Soft Bento + Neo-brutalist cards; warm off-white canvas, charcoal text, pastel mint/lavender/peach day cards, rounded 18dp corners, bold borders and flat fills. Exercise cards show completion, sets, reps, weight and form notes. Material light theme is the initial theme.
- **Media:** exercise media is stored under the app's private `files/exercise_media` directory. Coil 3 GIF support is included in dependencies.

## Build

1. Open this repository in Android Studio, or push it to GitHub.
2. Use JDK 17 and Android SDK 35.
3. Run `gradle :app:assembleDebug`.
4. GitHub Actions builds on every push. Download `GymDay-debug-APK` from the workflow run's Artifacts section.

## Notes

- Package: `com.gymday`
- minSdk 26, targetSdk 35.
- Room stores workout splits and exercises; DataStore stores reminder settings.
- WorkManager schedules a daily reminder. Android 13+ requires notification permission.
- The widget deep-links to `gymday://workout/{day}`.

This is a starter implementation. Validate the project with the Android Gradle Plugin and Kotlin versions configured in the version catalog before publishing. Some production refinements remain, including full exercise editing/media-picker UI, theme persistence, exact-alarm scheduling alternatives, and broader UI/database tests.
