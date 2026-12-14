# ExamSaathi — Smart Exam Preparation & AI Learning Platform

**ExamSaathi** is an offline-first, cloud-synced, gamified Android exam preparation platform built with **Kotlin** and **Jetpack Compose (Material Design 3)**. Designed for West Bengal Board students (**WBBSE / WBCHSE / WBBPE**, Classes 5–10 and beyond), it combines structured curriculum learning, timed mock tests, an **AI Doubt Solver** powered by **Firebase AI Logic (Gemini)**, a **Video Hub & Audio Podcasts**, real-time **Statewide Leaderboards**, **1v1 Multiplayer Quiz Battles**, and a full **In-App Admin Panel** — with seamless **Bengali (`বাংলা`)** and **English** language support plus **Light & Dark Mode**.

---

## Table of Contents

1. [Key Features (A to Z)](#key-features-a-to-z)
2. [AI Doubt Solver Credit Policy](#ai-doubt-solver-credit-policy)
3. [Tech Stack & Libraries](#tech-stack--libraries)
4. [Architecture & Project Structure](#architecture--project-structure)
5. [Firebase, Firestore & Security Rules](#firebase-firestore--security-rules)
6. [Firebase 9-Feature Suite (Details, How It Works & Configuration Guide)](#firebase-9-feature-suite-details-how-it-works--configuration-guide)
7. [Getting Started (Local Setup & Build)](#getting-started-local-setup--build)
8. [Testing (Unit, Robolectric & Firestore Rules)](#testing-unit-robolectric--firestore-rules)
9. [Permissions & Privacy Compliance](#permissions--privacy-compliance)
10. [Troubleshooting](#troubleshooting)

---

## Key Features (A to Z)

### 1. Authentication, Onboarding & Student Profiles
- **Google Sign-In**: Powered by Jetpack **Credential Manager** (`GetSignInWithGoogleOption`) and **Firebase Auth**.
- **Guest Mode**: Explore curriculum, quizzes, and study tools immediately before linking an account.
- **Age Gate & Onboarding**: Guided class, board, school, district (West Bengal districts & schools dataset), and target exam setup with **Google Play Families Policy** protection for Under-13 students.
- **Profile & Cloud Avatar**: Editable profile, compressed Cloud Storage student avatar (`users/{uid}/profile/avatar.jpg`), XP, level, study streak, coins, badges, certificates, and personalized performance analytics.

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

### 6. Gamification & Real-Time Community
- **Daily Focus Goal & Streaks**: Daily study goal ring on the Home screen, streak counter, server-verified daily bonus, and streak repair.
- **XP, Levels, Coins & Wallet**: Earn XP and coins from quizzes, daily tasks, and challenges.
- **Real-Time Statewide Leaderboard**: Live Firestore-synced top students across West Bengal.
- **Challenge Arena, 1v1 Realtime Battles & Live Study Squads**: Low-latency multiplayer battles and live online presence powered by Firebase Realtime Database.
- **Journey Map, Study Planner, Badges & Certificates**: Visual roadmap and downloadable/shareable milestones.

### 7. Built-In Admin Panel (`ui/screens/admin/`)
Accessible to authorized admin UIDs (enforced in UI, `firestore.rules`, `storage.rules`, and Cloud Functions):
- **Dashboard & Cloud Integrity Check**: Real-time collection counts across `education_boards`, `classes`, `subjects`, `chapters`, `topics`, `questions`, and `test_templates`, plus cloud-to-local sync.
- **Curriculum CRUD**: Manage Boards, Classes, Subjects, Chapters, and Topics.
- **Question Bank & Bulk Import**: Add individual questions or bulk import sets.
- **Test Templates, Custom Tests & Live Exams**: Create and publish exams.
- **Podcast Manager, Index Manager & Governance**: Review student `content_reports` and inspect immutable `admin_activity` audit logs.

### 8. Studio Design, Accessibility & Personalization
- **Material Design 3 Studio System**: Layered M3 surface container tiers (`surfaceContainerLowest`–`surfaceContainerHighest`), custom Bengali + Latin typography (`Hind Siliguri`, `Noto Sans Bengali`, `Plus Jakarta Sans`), smooth `AnimatedContent` screen transitions, spring press-scale cards, shimmer skeletons, and adaptive tablet containers (`StudioUiPrimitives.kt`).
- **In-App Theme & Language Switcher**: Instant Light/Dark mode toggle (independent of system theme) and Bengali/English toggle.
- **Accessibility**: Minimum `48dp` interactive touch targets, TalkBack `contentDescription` labels, and Compose `testTag` identifiers across primary controls.
- **Production Release Optimization**: Release builds run R8 code minification (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), and full `app/proguard-rules.pro` keep rules.

---

## AI Doubt Solver Credit Policy

Defined in `app/src/main/java/com/example/data/ai/DoubtAiService.kt` (`AiCreditPolicy`) and dynamically tunable via **Firebase Remote Config** (`daily_free_ai_credits`, `ad_reward_ai_credits`, `ai_doubt_enabled`):

| Action / Policy | Default Credits |
| :--- | :---: |
| **Daily Free Refresh** | **15 credits / day** (auto-refreshes to minimum daily free quota) |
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
| **Build System** | Gradle Kotlin DSL, Android Gradle Plugin (AGP) `9.1.1`, KSP `2.3.5`, Release R8 + Resource Shrinking |
| **Android SDK** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`, Java `11` |
| **UI Framework** | Jetpack Compose (`BOM 2024.09.00`), Material 3, Navigation Compose `2.8.9`, Local Bundled Google Fonts (`Hind Siliguri`, `Noto Sans Bengali`, `Plus Jakarta Sans`) |
| **State & Concurrency** | MVVM (`ViewModel`), `StateFlow`, Kotlin Coroutines `1.10.2` |
| **Local Persistence** | Room `2.7.0` (`room-runtime`, `room-ktx`, `room-compiler`) |
| **Firebase Backend Suite** | Firebase BoM `34.17.0` — **Firestore**, **Auth**, **AI Logic (`firebase-ai`)**, **App Check** (`recaptcha` + `debug`), **Remote Config**, **Cloud Messaging (FCM)**, **Crashlytics**, **Analytics**, **Cloud Storage**, **In-App Messaging (FIAM)**, **Performance Monitoring**, **Cloud Functions (v2)**, **Realtime Database (RTDB)** |
| **Authentication** | Jetpack Credential Manager `1.5.0`, Google Identity (`googleid 1.1.1`) |
| **Media & Images** | Media3 ExoPlayer `1.5.1`, Coil Compose `2.7.0` |
| **Networking & Parsing** | Retrofit `2.12.0`, OkHttp `4.10.0`, Moshi `1.15.2`, Gson `2.10.1`, Kotlinx Serialization `1.7.3` |
| **Charts & Markdown** | Vico Compose M3 `2.0.0-alpha.26`, Markwon `4.6.2` (Core, Tables, HTML) |
| **Monetization** | Google Play Billing `7.1.1`, Google Mobile Ads (AdMob) `23.6.0` |
| **Testing** | JUnit 4, Robolectric `4.16.1`, Roborazzi `1.59.0`, Coroutines Test, `@firebase/rules-unit-testing` |

---

## Architecture & Project Structure

ExamSaathi follows an **Offline-First MVVM Architecture**: bundled curriculum assets and Room provide instant local loading, while `FirestoreService`, `RealtimeDatabaseService`, `FirebaseStorageService`, and `CloudFunctionsService` synchronize cloud updates, media, presence, battles, and backend logic.

```text
.
├── app/
│   ├── build.gradle.kts                  # App config (applicationId = com.examsaathi.app, Release R8)
│   ├── proguard-rules.pro                # Production R8/ProGuard keep rules (Crashlytics, Firebase, Serialization)
│   ├── google-services.json              # Firebase Android & OAuth client configuration
│   └── src/main/
│       ├── AndroidManifest.xml           # Permissions, FCM & AudioPodcastService, FileProvider
│       ├── assets/data/                  # Pre-bundled curriculum JSON (class_5..class_10, wbbpe, wbchse)
│       ├── res/
│       │   ├── font/                     # Bundled .ttf fonts (hind_siliguri, noto_sans_bengali, plus_jakarta_sans, tiro_bangla)
│       │   ├── values/
│       │   │   ├── firebase_applet_config.xml # Named Firestore DB ID & reCAPTCHA site key
│       │   │   └── strings.xml           # Localized strings
│       │   └── xml/
│       │       └── remote_config_defaults.xml # Default values for Firebase Remote Config
│       └── java/com/example/
│           ├── DeshExamApplication.kt    # Application entry point & Firebase manager startup
│           ├── MainActivity.kt           # Edge-to-edge host, App Check, FCM/FIAM deep links, AnimatedContent
│           ├── data/
│           │   ├── ai/                   # DoubtAiService (Firebase.ai Gemini + failover + AiCreditPolicy)
│           │   ├── auth/                 # FirebaseAuthService & Google Sign-In credential handling
│           │   ├── cloud/                # CloudFunctionsService (HTTPS Callable Functions, asia-south1)
│           │   ├── firestore/            # FirestoreService (named DB) & FirestoreCurriculumSeeder
│           │   ├── local/                # Room Database, DAOs, Entities & Local JSON seeding
│           │   ├── model/                # Domain models & UI data classes
│           │   ├── network/              # Retrofit / API services (e.g., Internet Archive)
│           │   ├── realtime/             # RealtimeDatabaseService (presence, 1v1 battles, squad presence)
│           │   ├── repository/           # DeshExamRepository (offline-first coordinator)
│           │   └── storage/              # FirebaseStorageService (compressed avatars, doubt images, study files)
│           ├── notification/             # FcmTopicManager, MadhyamikFirebaseMessagingService, AudioPodcastService
│           ├── ui/
│           │   ├── components/           # RemoteNoticeBanner, StudioUiPrimitives (shimmer, empty state, adaptive)
│           │   ├── screens/              # 50+ Compose screens (Home, Auth, DoubtSolver, VideoHub, MockTests, etc.)
│           │   │   └── admin/            # 15 Admin Panel screens (Dashboard, CRUD, Bulk Import, Governance)
│           │   ├── theme/                # Material 3 ColorScheme, Typography, DesignSystem tokens
│           │   └── viewmodel/            # DeshExamViewModel & state flows
│           └── util/                     # RemoteConfigManager, CrashlyticsManager, AnalyticsManager,
│                                         # InAppMessagingManager, PerformanceMonitor, AppCheckInitializer
├── functions/
│   ├── package.json                      # Cloud Functions v2 (Node 20) dependencies
│   └── index.js                          # 5 backend Cloud Functions (asia-south1)
├── gradle/libs.versions.toml             # Centralized Version Catalog
├── firebase.json                         # Firebase project & local emulator config (port 8085)
├── firestore.rules                       # Hardened Firestore Security Rules
├── firestore.test.js                     # Automated Firestore security rules test suite
├── storage.rules                         # Cloud Storage Security Rules
├── database.rules.json                   # Realtime Database Security Rules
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

## Firebase 9-Feature Suite (Details, How It Works & Configuration Guide)

ExamSaathi integrates **9 production Firebase modules** on top of core Auth, Firestore, App Check, and Firebase AI Logic. Every module degrades gracefully offline and enforces **Google Play Families Policy** safeguards for Under-13 students.

---

### 1. Firebase Remote Config
- **Files**:
  - `app/src/main/java/com/example/util/RemoteConfigManager.kt`
  - `app/src/main/java/com/example/ui/components/RemoteNoticeBanner.kt`
  - `app/src/main/res/xml/remote_config_defaults.xml`
- **How It Works**:
  - Loads local XML defaults first so the app works immediately offline, then fetches & activates live values from Firebase Remote Config (`minimumFetchInterval = 60s` in Debug, `3600s` in Release).
  - Attaches a real-time `ConfigUpdateListener` so publishing a change in Firebase Console updates the UI immediately without requiring an app restart or Play Store update.
  - Exposes `RemoteConfigManager.config` as a `StateFlow<AppRemoteConfig>` consumed by `HomeScreen` (`RemoteNoticeBanner`) and `DoubtAiService` (AI credits & kill-switch).
- **Supported Parameters (`remote_config_defaults.xml`)**:

| Parameter Key | Default | Purpose |
| :--- | :--- | :--- |
| `daily_free_ai_credits` | `15` | Daily free AI Doubt Solver credits (`1–500`) |
| `ad_reward_ai_credits` | `3` | Credits granted per rewarded ad (`1–50`) |
| `ai_doubt_enabled` | `true` | Remote kill-switch for AI Doubt Solver maintenance |
| `home_notice_enabled` | `false` | Shows/hides the Home announcement banner |
| `home_notice_title_bn` / `_en` | `""` | Bilingual notice title (Bengali / English) |
| `home_notice_body_bn` / `_en` | `""` | Bilingual notice message body |
| `exam_countdown_label_bn` / `_en` | `""` | Exam countdown title (e.g., `"মাধ্যমিক ২০২৬"`) |
| `exam_countdown_date` | `""` | Target date in `yyyy-MM-dd` format (auto-calculates days left) |
| `min_supported_version_code` | `1` | Minimum supported Android `versionCode` for update prompts |

- **How to Configure**:
  1. Open **Firebase Console → Engage / Run → Remote Config**.
  2. Click **Create configuration** and add any of the keys from the table above (exact spelling).
  3. Example: Set `home_notice_enabled = true`, `home_notice_title_bn = "নতুন মক টেস্ট লাইভ!"`, `exam_countdown_date = "2026-02-10"`.
  4. Click **Publish changes**. Connected apps receive the update in real time.

---

### 2. Firebase Cloud Messaging (FCM)
- **Files**:
  - `app/src/main/java/com/example/notification/FcmTopicManager.kt`
  - `app/src/main/java/com/example/notification/MadhyamikFirebaseMessagingService.kt`
  - `app/src/main/java/com/example/MainActivity.kt` (reactive deep-link handling)
  - `app/src/main/AndroidManifest.xml` (`firebase_messaging_auto_init_enabled = true`)
- **How It Works**:
  - Automatically retrieves and caches the FCM registration token, subscribes students to preference-based & class-specific topics, and syncs the token + topics to the signed-in user's Firestore device document (`FirestoreService.saveUserFcmToken`).
  - Automatically unsubscribes from the old class topic and subscribes to the new one when the student switches classes (`FcmTopicManager.syncClassTopic`).
  - Routes incoming notifications to dedicated Android notification channels (`study_reminders_channel`, `board_notices_channel`, etc.) and supports deep-linking straight to target screens when tapped.
  - Users can toggle each notification category and view connection status inside **Settings**.
- **Subscribed Topics**:
  - Global: `examsaathi_all`, `madhyamik_all`
  - Preference toggles: `daily_study_reminders`, `mock_test_alerts`, `exam_tips_bengali`, `streak_alerts`
  - Dynamic Class Topic: `examsaathi_class_<number>` (e.g., `examsaathi_class_10`, `examsaathi_class_9`)
- **Supported Custom Data Payload Keys**:
  - `type`: `study_reminder`, `mock_test_alert`, `streak_alert`, `board_notice`, `exam_tip`
  - `target_screen`: `home`, `mock`, `challenge`, `doubt_solver`, `leaderboard`, etc.
  - `target_id` / `test_id`, `subject_name`, `starts_in_minutes`, `streak_days`
- **How to Configure**:
  1. Ensure **Cloud Messaging** is enabled in **Firebase Console → Project Settings → Cloud Messaging**.
  2. To send a campaign manually: go to **Firebase Console → Messaging → Create your first campaign → Firebase Notification messages**.
  3. Under **Target**, choose **Topic** and enter e.g. `examsaathi_class_10` or `examsaathi_all`.
  4. Under **Additional options → Custom data**, optionally add `type` (e.g. `board_notice`) and `target_screen` (e.g. `mock`).
  5. On Android 13+, students must allow the runtime `POST_NOTIFICATIONS` permission prompt.

---

### 3. Firebase Crashlytics
- **Files**:
  - `app/src/main/java/com/example/util/CrashlyticsManager.kt`
  - `app/proguard-rules.pro` (`SourceFile,LineNumberTable` preserved for de-obfuscation)
  - `app/build.gradle.kts` (`alias(libs.plugins.firebase.crashlytics)`)
- **How It Works**:
  - Captures fatal crashes automatically and records caught **non-fatal exceptions** (`CrashlyticsManager.recordNonFatal`) from `DoubtAiService`, `FirebaseStorageService`, and `CloudFunctionsService`.
  - Attaches privacy-safe diagnostic keys (`app_version`, `version_code`, `build_type`, `current_screen`, `active_class`, `app_language`, `is_guest`, `is_pro`, `age_band`) and navigation breadcrumbs (`Navigate -> <screen>`).
  - **Privacy & Under-13 Protection**: Never logs PII (name/email/phone). For Under-13 or guest users, `setUserId("")` is strictly enforced. Users can toggle crash reporting on/off anytime in **Settings**.
  - Admins have a built-in **Diagnostic Test** button (`CrashlyticsManager.sendDiagnosticTestEvent()`) that sends a harmless non-fatal event without crashing the app.
- **How to Configure**:
  1. Open **Firebase Console → Release & Monitor → Crashlytics** and click **Enable Crashlytics**.
  2. When building a minified Release APK/AAB (`./gradlew :app:bundleRelease`), the Crashlytics Gradle plugin automatically uploads ProGuard/R8 mapping files so stack traces remain human-readable.
  3. Verify delivery by tapping the Admin Diagnostic Test option in Settings and checking the **Non-fatals** tab in Firebase Console (typically appears within 1–5 minutes).

---

### 4. Firebase Analytics
- **Files**:
  - `app/src/main/java/com/example/util/AnalyticsManager.kt`
  - `app/src/main/AndroidManifest.xml` (`google_analytics_adid_collection_enabled = false`)
- **How It Works**:
  - Tracks educational engagement without collecting Advertising IDs or personal identifiers.
  - **Strict Families Policy Compliance**: If the student selects Under-13 in Age Gate (`AnalyticsManager.applyAgePolicy`), Analytics collection is immediately disabled, user ID is cleared, and local analytics data is reset (`resetAnalyticsData()`).
  - 13+ users can also toggle usage analytics on/off in **Settings**.
- **Logged Events & User Properties**:
  - **Events**: `screen_view`, `quiz_started` (`quiz_mode`, `student_class`, `question_count`), `quiz_completed` (`quiz_mode`, `student_class`, `score`, `total_questions`, `accuracy_pct`, `xp_earned`), `ai_doubt_asked` (`subject`, `student_class`, `tutor_mode`, `has_image`, `language`), `class_switched` (`student_class`), `login` (`method`).
  - **User Properties**: `student_class`, `app_language` (`bn`/`en`), `is_pro`.
- **How to Configure**:
  1. Open **Firebase Console → Project Settings → Integrations → Google Analytics** and verify your project is linked to a GA4 property.
  2. Go to **Analytics → Custom definitions** to register custom event parameters (`student_class`, `quiz_mode`, `subject`, `tutor_mode`, `accuracy_pct`) as custom dimensions/metrics for dashboard charts.
  3. To test in real time on a dev device: enable DebugView via `adb shell setprop debug.firebase.analytics.app com.examsaathi.app` and open **Firebase Console → Analytics → DebugView**.

---

### 5. Cloud Storage for Firebase
- **Files**:
  - `app/src/main/java/com/example/data/storage/FirebaseStorageService.kt`
  - `storage.rules` (root directory)
  - `app/src/main/java/com/example/ui/screens/EditProfileScreen.kt` & `DeshExamViewModel.kt`
- **How It Works**:
  - **Student Avatars**: Selected via Android's zero-permission Photo Picker, automatically resized/compressed to a lightweight JPEG (`max 512px`, 82% quality), and uploaded to `users/{uid}/profile/avatar.jpg`. If offline or Storage isn't enabled yet, it gracefully saves a durable local compressed copy inside `filesDir/avatars/` so avatars never break.
  - **AI Doubt Images**: Compressed (`max 1280px`) and optionally stored under `users/{uid}/doubts/doubt_<timestamp>.jpg`.
  - **Admin Study Materials**: Helper `uploadStudyMaterial()` uploads PDFs, PYQs, or audio podcasts to `study_materials/{category}/{classId}/{fileName}` with live upload progress callbacks.
  - **Account Deletion Cleanup**: Automatically removes `users/{uid}/profile/avatar.jpg` when a student deletes their account.
- **Security Rules (`storage.rules`)**:
  - `users/{userId}/profile/{fileName}` — Signed-in read; owner-only write (`<= 2 MB`, `image/*`).
  - `users/{userId}/doubts/{fileName}` — Owner/Admin read & delete; owner-only write (`<= 5 MB`, `image/*`).
  - `study_materials/{allPaths=**}` — Public read; Admin-only write (`<= 50 MB`, PDF/audio/image).
  - Default deny on all other paths.
- **How to Configure & Deploy**:
  1. Open **Firebase Console → Build → Storage** and click **Get started** (choose `asia-south1` / Mumbai for lowest latency in West Bengal).
  2. Add `"storage": { "rules": "storage.rules" }` to `firebase.json` (or paste `storage.rules` directly in **Firebase Console → Storage → Rules**).
  3. Deploy via CLI:
     ```bash
     firebase deploy --only storage
     ```

---

### 6. Firebase In-App Messaging (FIAM)
- **Files**:
  - `app/src/main/java/com/example/util/InAppMessagingManager.kt`
  - `app/src/main/java/com/example/MainActivity.kt` (wires `setDeepLinkHandler` and `onScreenChanged`)
- **How It Works**:
  - Displays contextual in-app modals/banners/cards from Firebase Console campaigns without pushing a new app version.
  - **Distraction-Free Exam Shield**: Automatically suppresses all popups (`setMessagesSuppressed(true)`) on 10 sensitive screens (`SPLASH`, `AGE_GATE`, `AUTH`, `ONBOARDING`, `ASSESSMENT`, `OMR_PRACTICE`, `LIVE_QUIZ`, `LIVE_MOCK_TEST`, `MULTIPLAYER_BATTLE`, `BATTLE`) so students are never interrupted during timed exams.
  - **Under-13 Compliance**: Disables automatic data collection and suppresses all in-app messages for Under-13 users.
  - **Deep-Link CTA Routing**: Supports `examsaathi://<route>` button URLs (e.g., `examsaathi://mock`, `examsaathi://doubt_solver`, `examsaathi://pro`) to navigate directly inside the app.
- **Custom Campaign Trigger Events**:
  - `home_opened`
  - `quiz_completed`
  - `high_score_achieved`
  - `mock_hub_opened`
  - `ai_doubt_opened`
- **How to Configure**:
  1. Ensure **Firebase In-App Messaging API** is enabled in Google Cloud Console for your Firebase project.
  2. Open **Firebase Console → Engage → Messaging → Create your first campaign → Firebase In-App messages**.
  3. Choose layout (Card / Modal / Banner), set the CTA action URL to e.g. `examsaathi://mock`, and under **Scheduling → Event triggers**, select one of the custom events above (e.g. `high_score_achieved`).
  4. Test on a device using its Firebase Installation ID (**Logcat**: search `FIAM.Headless` for the Installation ID → paste into **Test on device** in Console).

---

### 7. Firebase Performance Monitoring
- **Files**:
  - `app/src/main/java/com/example/util/PerformanceMonitor.kt`
- **How It Works**:
  - Automatically measures app startup, screen rendering (frozen/slow frames), and HTTP network latencies, plus **4 custom ExamSaathi traces**:
    - `app_startup_init` — Cold-start initialization duration
    - `ai_doubt_stream_solution` — Gemini AI Doubt Solver streaming latency & status
    - `quiz_session_load` — Quiz/Mock test loading duration
    - `storage_avatar_upload` — Cloud Storage avatar upload latency (`status` attribute + `payload_bytes` metric)
  - Automatically disables telemetry for Under-13 users (`isPerformanceCollectionEnabled = false`).
- **How to Configure**:
  1. Open **Firebase Console → Release & Monitor → Performance** and click **Get started**.
  2. Run the app on a physical device or emulator with internet access; custom traces appear under **Performance → Custom traces** (usually within 15–30 minutes of first events).
  3. Optionally add the `com.google.firebase.firebase-perf` Gradle plugin in `app/build.gradle.kts` if you also want automatic bytecode instrumentation of every OkHttp network call (custom traces already work out of the box with `libs.firebase.perf`).

---

### 8. Cloud Functions for Firebase (v2 — `asia-south1`)
- **Files**:
  - `functions/index.js` & `functions/package.json`
  - `app/src/main/java/com/example/data/cloud/CloudFunctionsService.kt`
- **How It Works**:
  - Runs trusted server-side logic in **Mumbai (`asia-south1`)** with **Firebase App Check enforcement (`enforceAppCheck: true`)** and admin UID verification against the named Firestore database.
  - Gracefully detects undeployed functions (`NOT_FOUND` / `UNIMPLEMENTED`) and returns a friendly `isBackendNotDeployed` flag without crashing the app.
- **Included Functions (`functions/index.js`)**:

| Function Name | Trigger Type | Access | Purpose |
| :--- | :--- | :--- | :--- |
| `sendAdminBroadcastNotification` | HTTPS Callable | Admin only | Dispatches topic-targeted FCM notifications (`board_notices_channel`) |
| `claimDailyStreakBonus` | HTTPS Callable | Signed-in user | Awards `+25` coins once per **IST calendar day** via atomic Firestore transaction (anti-clock-tampering) |
| `verifyProPassOrder` | HTTPS Callable | Signed-in user | Records Play Billing purchase tokens for server-side verification before granting `isPro` |
| `computeWeeklyLeaderboardRanks` | HTTPS Callable | Admin only | Recalculates top-200 statewide leaderboard `rank` values in a batch |
| `sendScheduledStudyReminder` | Cloud Scheduler | Automated (`0 20 * * *`, `Asia/Kolkata`) | Sends daily 8:00 PM IST Bengali study reminder to `daily_study_reminders` topic |

- **How to Configure & Deploy**:
  1. Upgrade your Firebase project to the **Blaze (Pay-as-you-go)** plan (required by Cloud Functions v2 & Cloud Scheduler; includes generous monthly free tier).
  2. Add `"functions": [{ "source": "functions", "codebase": "default" }]` to `firebase.json`.
  3. Install dependencies and deploy from the project root:
     ```bash
     cd functions && npm install && cd ..
     firebase deploy --only functions
     ```
  4. *(Optional for Pro Pass verification)*: Add your Google Play Developer API service account credentials in `verifyProPassOrder` inside `functions/index.js` to validate `purchaseToken` before setting `isPro = true`.

---

### 9. Firebase Realtime Database (RTDB)
- **Files**:
  - `app/src/main/java/com/example/data/realtime/RealtimeDatabaseService.kt`
  - `database.rules.json` (root directory)
- **How It Works**:
  - Provides sub-second WebSocket sync for ephemeral real-time features that complement Firestore:
    1. **Live Online Presence (`presence/{uid}`)**: Marks signed-in 13+ students as online with `ServerValue.TIMESTAMP` and registers `onDisconnect().removeValue()` so offline/killed devices disappear automatically. Streams live online count via `observeOnlineStudentsCount()`.
    2. **1v1 Multiplayer Battle Rooms (`battle_rooms/{roomCode}`)**: Creates (`waiting`), joins (`active`), and syncs live per-question scores (`scores/{uid}`) with sub-second latency.
    3. **Live Study Squad Presence (`squad_presence/{squadId}/{uid}`)**: Shows which squad members are actively studying and which subject they are studying, with automatic `onDisconnect()` cleanup.
  - Gracefully degrades if RTDB has not yet been provisioned in Firebase Console.
- **Security Rules (`database.rules.json`)**:
  - Default deny at root.
  - `presence/$uid`: Authenticated read; owner-only write with schema validation (`online`, `classId <= 40`, `lastSeen`).
  - `battle_rooms/$roomCode`: Authenticated read; host/guest write; `scores/$uid` strictly owner-only with `score` bounded `0..1000`.
  - `squad_presence/$squadId/$uid`: Authenticated read; owner-only write (`name <= 40`).
- **How to Configure & Deploy**:
  1. Open **Firebase Console → Build → Realtime Database** and click **Create Database** (choose **Singapore `asia-southeast1`** for lowest latency to India, start in **Locked mode**).
  2. Re-download `google-services.json` from **Firebase Console → Project Settings → Your Apps** and place it in `app/google-services.json` so it includes the new `firebase_url` field.
  3. Add `"database": { "rules": "database.rules.json" }` to `firebase.json` (or paste `database.rules.json` in **Firebase Console → Realtime Database → Rules**).
  4. Deploy rules via CLI:
     ```bash
     firebase deploy --only database
     ```

---

### Quick Full-Stack Firebase CLI Deployment Reference

Once you have added the `storage`, `database`, and `functions` entries to `firebase.json` and logged in with `firebase login`:

```bash
# Deploy Firestore, Storage, and Realtime Database security rules
firebase deploy --only firestore:rules,storage,database

# Deploy Cloud Functions (v2, asia-south1) — requires Blaze plan
cd functions && npm install && cd ..
firebase deploy --only functions
```

---

## Getting Started (Local Setup & Build)

### Prerequisites
- **Android Studio** (Meerkat / Ladybug or newer supporting AGP `9.1.1`)
- **JDK 17+** (Gradle daemon) with Kotlin `2.2.10`
- **Android SDK 36** (`compileSdk = 36`)
- *(Optional for rules testing & backend deploy)* **Node.js 20+** & **Firebase CLI** (`npm i -g firebase-tools`)

### 1. Environment & Secrets Configuration
- The project uses the **Secrets Gradle Plugin** reading `.env` (with `.env.example` as template).
- **Do NOT** store API keys in `local.properties` or commit `.env` (already in `.gitignore`).
- **Gemini AI calls require NO `GEMINI_API_KEY`**: AI Doubt Solver routes through **Firebase AI Logic (`Firebase.ai`)** with **Firebase App Check** attestation.
- In debug builds, `FIREBASE_APPCHECK_DEBUG_TOKEN` can be supplied via launch intent extra or registered in Firebase Console → App Check.

### 2. Firebase Configuration Files
Ensure the following files match your Firebase project (`com.examsaathi.app`):
- `app/google-services.json` (must contain your debug/release SHA-1 `certificate_hash`, OAuth web client for `R.string.default_web_client_id`, and `firebase_url` if Realtime Database is enabled)
- `app/src/main/res/values/firebase_applet_config.xml` (contains `firestore_database_id` and `recaptcha_site_key`)

### 3. Build & Run

```bash
# Compile Debug Kotlin & resources
./gradlew :app:compileDebugKotlin

# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK / Bundle (R8 minified + resource shrunk)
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

**Google Play Policy & Families Safeguards**:
- Zero-permission **Android Photo Picker** (`PickVisualMedia`) is used for image uploads (no broad `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` permissions).
- AdServices permissions (`ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_TOPICS`) are explicitly removed via `tools:node="remove"`, and Analytics Advertising ID collection is disabled (`google_analytics_adid_collection_enabled="false"`).
- **Under-13 Protection**: When a student indicates they are Under 13 in Age Gate, Firebase Analytics, Performance Monitoring, In-App Messaging, and Crashlytics persistent user IDs are automatically disabled.
- **User Controls**: 13+ users can toggle Crash Reporting, Usage Analytics, and individual FCM notification topics anytime inside **Settings**.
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
- **Cloud Functions returns `NOT_FOUND` / `UNIMPLEMENTED`**
  - Confirm your project is on the Firebase Blaze plan and run `firebase deploy --only functions` from the root directory.
- **Realtime Database presence or 1v1 Battles not syncing**
  - Create the Realtime Database instance in Firebase Console, re-download `app/google-services.json` (with `firebase_url`), and deploy `database.rules.json`.
