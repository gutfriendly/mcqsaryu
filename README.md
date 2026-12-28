# Learning World – Puzzle Engine v20

This update keeps the existing Android Java learning app and adds a separate Kotlin/libGDX puzzle activity.

## Puzzle technology
- Kotlin 2.0.21 + Android Gradle Plugin 8.5.2 / Gradle 8.7.
- libGDX 1.13.1 for 2D rendering, touch input and game lifecycle.
- Box2D 1.13.1 for maze wall fixtures and ray-cast collision checks.
- Android Java `MainActivity` remains the app entry point and launches the game activity from Twinkle's Brain Games section.

## Included game modes
- Maze Explorer: 20 seeded mazes, three grid sizes/difficulty bands, DFS maze generation, visible walls/dead ends, adjacent-cell finger tracing and Box2D wall ray-casts.
- Shape Builder: 20 named geometric assembly layouts, seven draggable polygon pieces, rotation control, target snapping and completion progression.
- Back returns from the game engine to the existing puzzle page; the existing app's page-level Back controls remain in place.

## GitHub Actions
The workflow uses Temurin Java 17 and Gradle 8.7 and runs `clean assembleDebug`. The APK is uploaded as a workflow artifact.

The build has not been executed in this offline workspace. Run the workflow in GitHub Actions to verify dependency resolution and Android compilation before installing the APK on a device.
