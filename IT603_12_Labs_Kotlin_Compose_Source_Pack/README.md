# IT-603 Mobile Application Development — 12 Lab Source Pack

Prepared against the uploaded MNSUAM IT-603 Laboratory Manual, Version 2.0 (October 2026).

## Projects
This ZIP contains 12 separate Android Studio projects. Each lab folder has:
- `settings.gradle.kts`, root `build.gradle.kts`, `gradle.properties`
- `app/build.gradle.kts`, `AndroidManifest.xml`, `MainActivity.kt`
- `reference/` text file with the lab-specific implementation pattern
- `README.md` with run steps and the manual's viva questions

## Technology baseline
Kotlin 2.0.21, Jetpack Compose, Material 3, Android Gradle Plugin 8.7.3, compile/target SDK 35, Java 17.

## How to use
Open one `LabNN_...` folder at a time in Android Studio. Sync Gradle and run its `app` configuration on an API 34/35 emulator.

## Important honesty note
The starter app scaffold is provided for each lab, but this pack has not been compiled or tested on your machine. The reference files are integration examples, not all drop-in production implementations. Labs involving Firebase, FastAPI, Room migrations, CameraX, location, ML Kit, WorkManager, profiling and release signing need the setup and device/service configuration described in each README. Add your own screenshots and measured results only after testing.

## Manual submission requirements
For each lab, the manual asks for source code in Git, README/run instructions, a PDF report with objectives/procedure/results/tasks/viva/references, verification evidence, and declaration of external/AI help. Follow your instructor's requirements and disclose AI assistance as required by the manual.
