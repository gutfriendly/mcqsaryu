# Learning World – Puzzle Engine v23 (Android stability pass)

This update keeps the existing Java learning app and its separate Kotlin/libGDX puzzle activity.

## Stability changes
- Removed the optional Box2D native dependency and all Box2D initialization. Maze movement uses the generated grid passages as the single collision authority, avoiding ABI/native-library startup failures.
- Disabled multisampling (`numSamples = 0`) to avoid unnecessary EGL/driver compatibility issues on older Android devices.
- Removed unused shape texture loading from the prior version.
- Kept the maze generator, level progression, shape drag/drop and the existing Java learning app.

## Build
GitHub Actions uses Temurin Java 17 and Gradle 8.7 and runs `clean assembleDebug`. The workflow uploads the debug APK as `Learning-World-Puzzles-v23-APK`.

The ZIP and source-level checks can be performed here, but an Android SDK/device build and runtime test have not been run in this workspace. GitHub Actions remains the authoritative compile check.
