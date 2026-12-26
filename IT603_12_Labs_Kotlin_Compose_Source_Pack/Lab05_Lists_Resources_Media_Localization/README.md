# IT-603 Lab 05: Lists, Resources, Media and Localization

## Purpose
The sample displays a stable-key crop list and English/Urdu toggle. Add values-ur/strings.xml for real Android locale resources. Place a licensed MP3 in app/src/main/assets/ and use Media3 ExoPlayer; the playback lifecycle sample is in reference/.

## Open and run
1. Install Android Studio Ladybug 2024.2 or later.
2. Install Android SDK 35 and create an API 34/35 emulator.
3. Open this lab's folder (the folder containing `settings.gradle.kts`) in Android Studio.
4. Allow Gradle sync to finish, then run the `app` configuration.
5. To test on a phone, enable Developer options and USB debugging, connect the phone, and select it as the run target.

## Included
- A standalone Android Studio project scaffold.
- A simple Compose screen to confirm the project opens and runs.
- `app/src/main/java/pk/edu/mnsuam/it603lab/reference/LabTaskReference.kt.txt`: lab-specific implementation reference. Integrate it into the app with the required imports/dependencies and your own configuration.
- Viva questions from the manual's topic.

## Lab task / viva preparation
1. Why LazyColumn instead of Column?
2. How does Android select resources for a locale?
3. What is RTL mirroring?
4. Why release ExoPlayer in onDispose?

## Important testing note
This source pack was prepared from the IT-603 laboratory manual, but it has not been built or executed on your computer. The basic Compose scaffold is intended as the launchable starting point; advanced integrations (Firebase project, FastAPI server, Room schema/migrations, CameraX/GPS hardware, ML Kit model, signing key, and profiler measurements) require the configuration and verification described in the manual. Do not report screenshots, measurements or tests as completed until you have actually run them.
