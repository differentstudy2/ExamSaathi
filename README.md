# ExamSaathi — Smart Exam Preparation & AI Learning Platform

**ExamSaathi** is an offline-first, cloud-synced, gamified Android exam preparation platform built with **Kotlin** and **Jetpack Compose (Material Design 3)**. Designed for West Bengal Board students (**WBBSE / WBCHSE / WBBPE**, Classes 5–10 and beyond), it combines structured curriculum learning, timed mock tests, an **AI Doubt Solver** powered by **Firebase AI Logic (Gemini)**, a **Video Hub & Audio Podcasts**, real-time **Statewide Leaderboards**, and a full **In-App Admin Panel** — with seamless **Bengali (`বাংলা`)** and **English** language support plus **Light & Dark Mode**.

---

## Table of Contents

1. [Key Features (A to Z)](#key-features-a-to-z)
2. [AI Doubt Solver Credit Policy](#ai-doubt-solver-credit-policy)
3. [Tech Stack & Libraries](#tech-stack--libraries)
4. [Architecture & Project Structure](#architecture--project-structure)
5. [Firebase, Firestore & Security Rules](#firebase-firestore--security-rules)
6. [Getting Started (Local Setup & Build)](#getting-started-local-setup--build)
7. [Testing (Unit, Robolectric & Firestore Rules)](#testing-unit-robolectric--firestore-rules)
8. [Permissions & Privacy Compliance](#permissions--privacy-compliance)
9. [Troubleshooting](#troubleshooting)

---

## Key Features (A to Z)

### 1. Authentication, Onboarding & Student Profiles
- **Google Sign-In**: Powered by Jetpack **Credential Manager** (`GetSignInWithGoogleOption`) and **Firebase Auth**.
- **Guest Mode**: Explore curriculum, quizzes, and study tools immediately before linking an account.
- **Age Gate & Onboarding**: Guided class, board, school, district (West Bengal districts & schools dataset), and target exam setup.
- **Profile & Progress**: Editable profile, custom student avatar, XP, level, study streak, coins, badges, certificates, and personalized performance analytics.

### 2. AI Doubt Solver (Firebase AI Logic / Gemini)
- **Multi-Modal Input**: Ask doubts by typing, speaking (voice input), or scanning textbook/notebook photos via Android's zero-permission Photo Picker.
- **Specialized Study Modes**:
  - **Step-by-Step Solver**: Detailed WBBSE-aligned explanations in Bengali or English.
  - **Handwritten Answer Sheet Evaluation (`খাতা মূল্যায়ন`)**: Snap a photo of handwritten work to receive marks, feedback, and mistake corrections.
  - **Hint Mode (`হিন্ট মোড`)**: Socratic step-by-step clues to help students solve problems independently.
  - **Board-Style Notes & Short Notes**: Structured revision notes with Markdown tables and **KaTeX / LaTeX** math & chemistry formula rendering.
  - **Auto Practice Pack Generator**: Generates topic-aligned MCQs and flashcards directly from any solved doubt.
- **Chat History & Bookmarks**: Persistent local history with search and bookmarking.

### 3. Structured Curriculum & Offline-First Study Resources
- **Multi-Class Bundled Dataset**: Pre-bundled offline curriculum assets under `app/src/main/assets/data/` covering `class_5` through `class_10`, `wbbpe`, and `wbchse`.
- **Hierarchy Navigation**: Boards → Classes → Subjects → Chapters → Topics (`LearnTopicScreen`).
- **Study Library**:
  - Digital **Textbooks** & **PDF Notes**
  - **PYQ Explorer** (Original & Solved Previous Year Question Paper PDFs)
  - **Flashcards** & **Toppers' Guide**
  - **Bookmark Hub** & **Internet Archive Search**

### 4. Quizzes, Mock Tests & Performance Analytics
- **Topic Quiz Sets & Topic Test Zone**: Targeted chapter/topic drills.
- **Chapter Assessments & Subject Mastery Quizzes**: Progressive mastery tracking.
- **Mock Test Hub & Full-Syllabus Mocks**: Exam-realistic timed tests with **Live Mock Tests**, **Live Quizzes**, and **OMR Sheet Practice**.
- **Result Analysis & Weakness Insights**: Detailed accuracy breakdowns, Vico charts, and weak-topic identification.

### 5. Video Hub & Audio Podcasts
- **Video Hub & Video Lesson Player**: Categorized subject video lessons with **Media3 ExoPlayer** playback, progress tracking, and adaptive controls.
- **Audio Podcasts**: Chapter audio summaries with background playback via `AudioPodcastService` (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`).

### 6. Gamification & Community
- **Daily Focus Goal & Streaks**: Daily study goal ring on the Home screen, streak counter, and streak repair.
- **XP, Levels, Coins & Wallet**: Earn XP and coins from quizzes, daily tasks, and challenges.
- **Real-Time Statewide Leaderboard**: Live Firestore-synced top students across West Bengal.
- **Challenge Arena, Multiplayer Battles & Study Squads**: Compete and study with peers.
- **Journey Map, Study Planner, Badges & Certificates**: Visual roadmap and downloadable/shareable milestones.

### 7. Built-In Admin Panel (`ui/screens/admin/`)
Accessible to authorized admin UIDs (enforced both in UI and `firestore.rules`):
- **Dashboard & Cloud Integrity Check**: Real-time collection counts across `education_boards`, `classes`, `subjects`, `chapters`, `topics`, `questions`, and `test_templates`, plus cloud-to-local sync.
- **Curriculum CRUD**: Manage Boards, Classes, Subjects, Chapters, and Topics.
- **Question Bank & Bulk Import**: Add individual questions or bulk import sets.
- **Test Templates, Custom Tests & Live Exams**: Create and publish exams.
- **Podcast Manager, Index Manager & Governance**: Review student `content_reports` and inspect immutable `admin_activity` audit logs.

### 8. Design, Accessibility & Personalization
- **Material Design 3**: Custom atmospheric gradients, frosted glassmorphic surfaces, and responsive layouts (`Compact`, `Medium`, `Expanded`).
- **In-App Theme & Language Switcher**: Instant Light/Dark mode toggle (independent of system theme) and Bengali/English toggle.
- **Accessibility**: Minimum `48dp` interactive touch targets, TalkBack `contentDescription` labels, and Compose `testTag` identifiers across primary controls.

---

## AI Doubt Solver Credit Policy

Defined in `app/src/main/java/com/example/data/ai/DoubtAiService.kt` (`AiCreditPolicy`):

| Action / Policy | Credits |
| :--- | :---: |
| **Daily Free Refresh** | **15 credits / day** (auto-refreshes to minimum 15 daily) |
| **Text / Voice Doubt** | `-1 credit` |
| **Practice Pack (MCQs + Flashcards)** | `-1 credit` |
| **Photo Scan Solve** | `-2 credits` |
| **Handwritten Answer Sheet Grading** | `-2 credits` |
| **Rewarded Ad Top-Up** | `+3 credits` per ad |

---

## Tech Stack & Libraries

| Category | Technology / Version |
| :--- | :--- |
| **Language** | Kotlin `2.2.10` |
| **Build System** | Gradle Kotlin DSL, Android Gradle Plugin (AGP) `9.1.1`, KSP `2.3.5` |
| **Android SDK** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`, Java `11` |
| **UI Framework** | Jetpack Compose (`BOM 2024.09.00`), Material 3, Navigation Compose `2.8.9` |
| **State & Concurrency** | MVVM (`ViewModel`), `StateFlow`, Kotlin Coroutines `1.10.2` |
| **Local Persistence** | Room `2.7.0` (`room-runtime`, `room-ktx`, `room-compiler`) |
| **Cloud & AI Backend** | Firebase BoM `34.17.0` — **Firestore**, **Auth**, **AI Logic (`firebase-ai`)**, **App Check** (`recaptcha` + `debug`), **Messaging**, **Crashlytics** |
| **Authentication** | Jetpack Credential Manager `1.5.0`, Google Identity (`googleid 1.1.1`) |
| **Media & Images** | Media3 ExoPlayer `1.5.1`, Coil Compose `2.7.0` |
| **Networking & Parsing** | Retrofit `2.12.0`, OkHttp `4.10.0`, Moshi `1.15.2`, Gson `2.10.1`, Kotlinx Serialization `1.7.3` |
| **Charts & Markdown** | Vico Compose M3 `2.0.0-alpha.26`, Markwon `4.6.2` (Core, Tables, HTML) |
| **Monetization** | Google Play Billing `7.1.1`, Google Mobile Ads (AdMob) `23.6.0` |
| **Testing** | JUnit 4, Robolectric `4.16.1`, Roborazzi `1.59.0`, Coroutines Test, `@firebase/rules-unit-testing` |

---

## Architecture & Project Structure

ExamSaathi follows an **Offline-First MVVM Architecture**: bundled curriculum assets and Room provide instant local loading, while `FirestoreService` synchronizes cloud updates, user profiles, test attempts, progress, and leaderboards.

```text
.
├── app/
│   ├── build.gradle.kts                  # App config (applicationId = com.examsaathi.app)
│   ├── google-services.json              # Firebase Android & OAuth client configuration
│   └── src/main/
│       ├── AndroidManifest.xml           # Permissions, Services (FCM, AudioPodcastService), FileProvider
│       ├── assets/data/                  # Pre-bundled curriculum JSON (class_5..class_10, wbbpe, wbchse)
│       ├── res/values/
│       │   ├── firebase_applet_config.xml# Named Firestore DB ID & reCAPTCHA site key
│       │   └── strings.xml               # Localized strings
│       └── java/com/example/
│           ├── DeshExamApplication.kt    # Application entry point
│           ├── MainActivity.kt           # Edge-to-edge host, App Check init, Navigation & Bottom Bar
│           ├── data/
│           │   ├── ai/                   # DoubtAiService (Firebase.ai Gemini + failover + AiCreditPolicy)
│           │   ├── auth/                 # FirebaseAuthService & Google Sign-In credential handling
│           │   ├── firestore/            # FirestoreService (named DB) & FirestoreCurriculumSeeder
│           │   ├── local/                # Room Database, DAOs, Entities & Local JSON seeding
│           │   ├── model/                # Domain models & UI data classes
│           │   ├── network/              # Retrofit / API services (e.g., Internet Archive)
│           │   └── repository/           # DeshExamRepository (offline-first coordinator)
│           ├── notification/             # MadhyamikFirebaseMessagingService & AudioPodcastService
│           ├── ui/
│           │   ├── screens/              # 50+ Compose screens (Home, Auth, DoubtSolver, VideoHub, MockTests, etc.)
│           │   │   └── admin/            # 15 Admin Panel screens (Dashboard, CRUD, Bulk Import, Governance)
│           │   ├── theme/                # Material 3 ColorScheme, Typography, AppDesign tokens
│           │   └── viewmodel/            # DeshExamViewModel & state flows
│           └── util/                     # WestBengalData, ExamSaathiConfig, helpers
├── gradle/libs.versions.toml             # Centralized Version Catalog
├── firebase.json                         # Single named Firestore database & emulator config (port 8085)
├── firestore.rules                       # Hardened Firestore Security Rules
├── firestore.test.js                     # Automated Firestore security rules test suite
├── metadata.json                         # AI Studio platform app metadata
└── .env.example                          # Environment variable template (Secrets Gradle Plugin)
```

---

## Firebase, Firestore & Security Rules

### Named Firestore Database
This project uses a **named Firestore database** declared in `app/src/main/res/values/firebase_applet_config.xml` (`R.string.firestore_database_id`).
- `FirestoreService` always resolves `FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))` and never falls back to the unprovisioned `(default)` database.
- `firebase.json` is configured with this exact single database entry for local emulator testing on port `8085`.

### Security Rules Highlights (`firestore.rules`)
- **Public Read / Admin-Only Write**: Curriculum collections (`education_boards`, `classes`, `subjects`, `chapters`, `topics`, `questions`, `test_templates`, `chapter_assessments`, `subject_mastery_quizzes`, `full_syllabus_mocks`, `districts`, `podcasts`).
- **Strict User Isolation (`/users/{userId}`)**:
  - Users can only read/write their own profile and nested subcollections (`/{subcollection}/{nestedDocId=**}`).
  - Strict field allowlists (`validNewUserProfile`, `validUserProfileUpdate`) prevent client-side privilege escalation (e.g., users cannot self-set `isPro: true` or delete their profile).
- **Leaderboard (`/leaderboard/{userId}`)**: Publicly readable; writable only by the owning user (`request.auth.uid == userId`) or an Admin.
- **Content Reports & Admin Activity**: Signed-in users can create validated `open` reports in `content_reports`; only Admins can read/triage reports and write immutable logs to `admin_activity`.
- **Default Deny**: All unmatched paths are explicitly denied (`allow read, write: if false;`).

---

## Getting Started (Local Setup & Build)

### Prerequisites
- **Android Studio** (Meerkat / Ladybug or newer supporting AGP `9.1.1`)
- **JDK 17+** (Gradle daemon) with Kotlin `2.2.10`
- **Android SDK 36** (`compileSdk = 36`)
- *(Optional for local rules testing)* **Node.js 18+** & **Firebase CLI**

### 1. Environment & Secrets Configuration
- The project uses the **Secrets Gradle Plugin** reading `.env` (with `.env.example` as template).
- **Do NOT** store API keys in `local.properties` or commit `.env` (already in `.gitignore`).
- **Gemini AI calls require NO `GEMINI_API_KEY`**: AI Doubt Solver routes through **Firebase AI Logic (`Firebase.ai`)** with **Firebase App Check** attestation.
- In debug builds, `FIREBASE_APPCHECK_DEBUG_TOKEN` can be supplied via launch intent extra or registered in Firebase Console → App Check.

### 2. Firebase Configuration Files
Ensure the following files match your Firebase project (`com.examsaathi.app`):
- `app/google-services.json` (must contain your debug/release SHA-1 `certificate_hash` and OAuth web client for `R.string.default_web_client_id`)
- `app/src/main/res/values/firebase_applet_config.xml` (contains `firestore_database_id` and `recaptcha_site_key`)

### 3. Build & Run

```bash
# Compile Debug Kotlin & resources
./gradlew :app:compileDebugKotlin

# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK / Bundle (requires release keystore env vars or my-upload-key.jks)
./gradlew :app:assembleRelease
./gradlew :app:bundleRelease
```

> **Note on Signing Configs**: Debug builds automatically use `debug.keystore` (`androiddebugkey`). Release builds read `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` environment variables (or Gradle properties).

---

## Testing (Unit, Robolectric & Firestore Rules)

### 1. Android Local JVM & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```

### 2. Firestore Security Rules Unit Tests
Start the local Firestore emulator (port `8085`) and run `firestore.test.js`:

```bash
# Start Firestore emulator
firebase emulators:start --only firestore --project demo-no-project

# In another terminal, execute the Node test suite
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

All tests verify:
- Public curriculum reads & admin-only writes
- Owner-only profile isolation & `isPro` anti-escalation protection
- Public leaderboard reads & owner-only score updates

---

## Permissions & Privacy Compliance

Declared in `app/src/main/AndroidManifest.xml`:
- `INTERNET` — Cloud sync, AI Doubt Solver, Video/Podcast streaming
- `POST_NOTIFICATIONS` — Study reminders & live exam alerts (runtime-requested on Android 13+)
- `RECORD_AUDIO` — Voice doubt input (runtime-requested on demand)
- `VIBRATE` — Quiz & UI tactile feedback
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MEDIA_PLAYBACK` — Background audio podcast player

**Google Play Policy Safeguards**:
- Zero-permission **Android Photo Picker** (`PickVisualMedia`) is used for image uploads (no broad `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` permissions).
- AdServices permissions (`ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_TOPICS`) are explicitly removed via `tools:node="remove"`.
- Crashlytics, FCM auto-init, and Analytics AdID collection are disabled by default in the manifest.
- Cleartext HTTP traffic is disabled (`android:usesCleartextTraffic="false"`).

---

## Troubleshooting

- **`PERMISSION_DENIED: Permission denied on the service.` in `FirestoreService`**
  - Verify `app/src/main/res/values/firebase_applet_config.xml` contains the provisioned `firestore_database_id`, and deploy `firestore.rules` to that named database.
- **Google Sign-In cancels immediately (`GetCredentialCancellationException`) or Developer Error `10`**
  - Extract your current `debug.keystore` SHA-1 & SHA-256 via `keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android` and confirm the lowercase SHA-1 (without colons) appears under `oauth_client[].android_info.certificate_hash` in `app/google-services.json`.
  - Confirm at least one Google account is signed into the emulator/device (Settings → Accounts).
- **AI Doubt Solver returns HTTP `403` / App Check error**
  - Ensure Firebase AI Logic & App Check are enabled for the project and the debug App Check token is registered in Firebase Console (or passed via launch intent extra).
