# IT-603 Lab 08: Cloud Back End with Firebase: Authentication and Firestore

## Purpose
Firebase is intentionally not preconfigured because each student must use their own Firebase project. Follow Firebase Console setup, add google-services.json locally (never commit secrets), enable Email/Password Authentication and Firestore. reference/ includes sample security rules and Android calls.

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
1. What is Backend-as-a-Service?
2. Why are Firestore security rules essential?
3. How does Firestore offline persistence help?
4. Topic vs token messaging?

## Important testing note
This source pack was prepared from the IT-603 laboratory manual, but it has not been built or executed on your computer. The basic Compose scaffold is intended as the launchable starting point; advanced integrations (Firebase project, FastAPI server, Room schema/migrations, CameraX/GPS hardware, ML Kit model, signing key, and profiler measurements) require the configuration and verification described in the manual. Do not report screenshots, measurements or tests as completed until you have actually run them.
