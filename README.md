# IT-603: Mobile Application Development — 12 Lab Repository

**Institution:** MNS University of Agriculture, Multan — Department of AI & Data Science (Faculty of Computing)  
**Program:** BS Data Science · Semester VII · Session 2023  
**Roll No:** `2023-uam-4635`  
**Repository:** https://github.com/raohuzaifa6262-design/IT603-lab-2023-uam-4635  
**Manual:** IT-603 Laboratory Manual, Version 2.0 (October 2026)

## Environment & Versions
- **IDE:** Android Studio 2026.2.1 (`H:\Android\Android Studio`)
- **Gradle:** 9.3.1 · **Android Gradle Plugin:** 9.1.0
- **Kotlin / Compose Compiler Plugin:** 2.2.10 · **Compose BOM:** 2024.12.01 (Material 3)
- **SDK:** `compileSdk = 36`, `targetSdk = 35`, `minSdk = 24`, Java compatibility 17
- **Runtime JDK (Android Studio JBR):** OpenJDK 25.0.3
- **Backend / Tooling (Lab 07):** Python 3.14, FastAPI, Uvicorn, Pydantic

## All 12 Labs — Summary of What Each Lab Was Developed With

| Lab | Title | One-Line Summary (What It Was Developed With) | Screenshot(s) |
|---|---|---|---|
| **Lab 01** | Environment & First Compose App | **Kissan Mausam** single-screen app developed with Kotlin, Jetpack Compose, Material 3, vector drawable, and English/Urdu `strings.xml`. | [Lab 01](screenshots/Lab01_Environment_First_Compose_App.png) |
| **Lab 02** | Activities, Lifecycle, Intents & Navigation | Lifecycle logger, `ACTION_DIAL`/`ACTION_SEND` implicit intents, and typed back-stack navigation developed with `ComponentActivity`, `Log.d`, and Compose `BackHandler`. | [Home](screenshots/Lab02_Activities_Lifecycle_Intents_Navigation.png) · [List](screenshots/Lab02_CropList.png) · [Detail](screenshots/Lab02_CropDetail.png) |
| **Lab 03** | Material 3 Validated Form & Accessibility | **Farmer Registration Form** (CNIC, phone, district, land size, crops) developed with Material 3 `OutlinedTextField`, `ExposedDropdownMenuBox`, `FilterChip`, and `StateFlow` in `ViewModel`. | [Lab 03](screenshots/Lab03_Material3_Validated_Form.png) |
| **Lab 04** | MVVM, State & Framework Comparison | Unidirectional data flow app (`Loading`/`Ready`/`Error`) + comparison summary developed with `ViewModel`, Repository pattern, Kotlin Coroutines, and `StateFlow`. | [Lab 04](screenshots/Lab04_MVVM_State_Framework_Comparison.png) |
| **Lab 05** | Lists, Resources, Media & Localization | Localized English/Urdu RTL crop list with Dark Mode and audio cue developed with `LazyColumn`, `values-ur/strings.xml`, `LocalLayoutDirection`, and `ToneGenerator` (`onDispose`). | [EN](screenshots/Lab05_Lists_Resources_Media_Localization.png) · [UR RTL](screenshots/Lab05_Urdu_RTL.png) · [UR Dark](screenshots/Lab05_Urdu_Dark.png) |
| **Lab 06** | Local Offline Storage & Migrations | Persistent offline `Farmer → Field → Visit` database (v1→v2 `photoUri` migration) and district preference developed with `SQLiteOpenHelper` and `SharedPreferences`. | [Lab 06](screenshots/Lab06_Room_DataStore_Offline.png) |
| **Lab 07** | REST APIs with FastAPI & Offline Cache | Offline-first REST client + Python API (`GET /advisories`, `POST /visits`) developed with Kotlin Coroutines, `HttpURLConnection`, `org.json`, and FastAPI/Pydantic. | [Lab 07](screenshots/Lab07_Retrofit_FastAPI_REST.png) |
| **Lab 08** | Cloud Back End with Firebase | Auth, Firestore (`users/{uid}/visits`), FCM topic demo, and `firestore.rules` developed with Jetpack Compose Material 3 *(local demo mode until `google-services.json` is added)*. | [Lab 08](screenshots/Lab08_Firebase_Auth_Firestore.png) |
| **Lab 09** | Coroutines, Threads & WorkManager | Background sync (`SyncWorker`, 6h periodic, network + battery constraints), notification permission, and `Dispatchers.IO` demo developed with AndroidX `WorkManager` and `NotificationCompat`. | [Lab 09](screenshots/Lab09_Coroutines_WorkManager.png) |
| **Lab 10** | Sensors, Camera, Location & On-device ML | Live ambient light sensor (`TYPE_LIGHT`), real camera photo capture (`TakePicture` + `FileProvider`), GPS lat/lng (`LocationManager`), and on-device greenness check. | [Lab 10](screenshots/Lab10_Camera_Location_Sensors_ML.png) |
| **Lab 11** | Security, Performance & Battery | Live AES-256-GCM encryption/decryption, cleartext-disabled config, `allowBackup="false"`, and MASVS checklist developed with `AndroidKeyStore`, `Cipher`, and `network_security_config.xml`. | [Lab 11](screenshots/Lab11_Security_Performance_Battery.png) |
| **Lab 12** | Testing, CI & Release Management | Validation form, JUnit unit tests (**3/3 passing**), Compose UI tests (**2/2 passing on Redmi Note 9S in 4.975s**), and GitHub Actions workflow developed with JUnit 4, `createAndroidComposeRule<MainActivity>()`, and GitHub Actions YAML. | [Lab 12](screenshots/Lab12_Testing_Release_Evolution.png) |

## How to Run Any Lab
1. Open **one** lab folder inside `IT603_12_Labs_Kotlin_Compose_Source_Pack/LabNN_...` in **Android Studio**.
2. Wait for Gradle Sync to complete (each lab is a standalone project with its own `settings.gradle.kts` and `applicationId`).
3. Select an emulator or a USB-debugging Android phone and press **Run ▶**.
4. **Lab 07 Backend (optional live mode):**
   ```bash
   cd IT603_12_Labs_Kotlin_Compose_Source_Pack/Lab07_Retrofit_FastAPI_REST/backend
   pip install -r requirements.txt
   uvicorn main:app --host 0.0.0.0 --port 8000
   ```
5. **Lab 12 Unit Tests:** Run `gradle testDebugUnitTest` inside `Lab12_Testing_Release_Evolution`.

## Notes & Limitations
- Each lab uses offline-compatible Android/Kotlin APIs where noted (e.g., `SQLiteOpenHelper`/`SharedPreferences` in Lab 06, `HttpURLConnection` in Lab 07, `ToneGenerator` in Lab 05) to keep builds lightweight and reproducible without extra plugins.
- Lab 08 runs in local demo mode intentionally because Firebase requires each student's own private `google-services.json` (excluded from Git via `.gitignore`).
- Lab 10 camera/GPS hardware and Lab 01 physical-device screenshots should also be verified on a real Android phone.

## AI Assistance & Academic Integrity Disclosure
In accordance with the IT-603 Laboratory Manual (p. 6): build configuration fixes, implementation scaffolding for Labs 01–12, automated emulator screenshot capture, and repository documentation were assisted by an AI coding assistant (Antigravity). All code, outputs, and viva explanations should be reviewed and verified by the student prior to LMS submission.
