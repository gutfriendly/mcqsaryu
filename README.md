# Learning World – Brain Games v28

This project retains the existing Learning World Java app and adds a native Android Brain Games experience for Twinkle.

## Brain Games
- Maze Adventure: 20 seeded maze levels, increasing grid sizes, walls/dead ends, finger movement with intermediate-cell collision checks, reset and completion feedback.
- Shape Creative Lab: 20 named picture themes (English + Hindi), seven draggable geometric pieces, rotation control, target placement, haptic feedback and completion progression. A large emoji picture guide is shown for each theme.
- Native Android Canvas implementation; no LibGDX, Box2D, OpenGL game engine or external game runtime dependencies.
- Android Back returns from the game Activity to the level-selection screen.

## Build
GitHub Actions builds `app-debug.apk` with Java 17 and Gradle 8.7. Push to `main`/`master` or run the workflow manually.

## Verification status
The source and archive were statically checked in this workspace. Android SDK/Gradle build and on-device runtime testing were not available here. Run GitHub Actions and test on a physical device before treating this release as production verified.

## Notes
The shape activity uses picture-guide themes with geometric-piece placement; it is not a pixel-accurate jigsaw/tangram silhouette system. The 20 themes are named and distinct, but the final assembly is guided by the target positions and picture guide.
