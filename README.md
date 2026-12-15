# GK Champion – Class 1

An offline Android quiz app for Twinkle Saryu Dalal's Class 1 GK Level 2 practice.

## Features
- 30 MCQs across Festivals of India, My Body, and Animal Baby Names
- Immediate correct/incorrect feedback and short explanations
- Score summary and retry-wrong-answers flow
- Topic practice
- No login, internet permission, ads, or external services

## Build APK with GitHub Actions
1. Create a new **public or private** GitHub repository.
2. Upload the contents of this project to the repository root (keep `.github/workflows/android.yml`).
3. Commit/push to `main` (or `master`).
4. Open the repository's **Actions** tab.
5. Open **Build Android APK** and wait for the workflow to finish.
6. Open the completed workflow run, scroll to **Artifacts**, and download `GK-Champion-Class-1-APK`.
7. Extract the ZIP. Install `app-debug.apk` on the Android phone. If Android asks, allow installation from that source.

You can also start a build manually from Actions → Build Android APK → Run workflow.

## Technical details
- Native Android app, Java
- Android Gradle Plugin 8.5.2
- Gradle 8.7
- Java 17
- minSdk 23 (Android 6.0+)
- target/compile SDK 35

## Local build
With Android SDK installed:
```bash
gradle assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Notes
This is a practice app, not an official school paper. The question set is based on the three topics in the school notice.
