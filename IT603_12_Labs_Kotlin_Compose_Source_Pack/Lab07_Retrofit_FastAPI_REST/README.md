# IT-603 Lab 07: Front-End–Back-End Connectivity: REST APIs with Retrofit and FastAPI

## Purpose
The app has a sample connectivity screen. reference/ contains Retrofit interface and a small FastAPI server. Run the Python server on your PC; on the Android emulator use 10.0.2.2 instead of localhost. For a physical phone, use your PC's LAN IP and same Wi-Fi. Use HTTPS for real deployment.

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
1. What is a REST API?
2. What do GET and POST mean?
3. Why use Retrofit instead of raw network calls?
4. Why should network calls not run on the main thread?

## Important testing note
This source pack was prepared from the IT-603 laboratory manual, but it has not been built or executed on your computer. The basic Compose scaffold is intended as the launchable starting point; advanced integrations (Firebase project, FastAPI server, Room schema/migrations, CameraX/GPS hardware, ML Kit model, signing key, and profiler measurements) require the configuration and verification described in the manual. Do not report screenshots, measurements or tests as completed until you have actually run them.
