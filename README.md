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
7. [বাংলায় ধাপে ধাপে সম্পূর্ণ Firebase সেটআপ গাইড (Step-by-Step Bengali Guide)](#বাংলায়-ধাপে-ধাপে-সম্পূর্ণ-firebase-সেটআপ-গাইড-step-by-step-bengali-guide)
8. [Getting Started (Local Setup & Build)](#getting-started-local-setup--build)
9. [Testing (Unit, Robolectric & Firestore Rules)](#testing-unit-robolectric--firestore-rules)
10. [Permissions & Privacy Compliance](#permissions--privacy-compliance)
11. [Troubleshooting](#troubleshooting)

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
  - `app/src/main/AndroidManifest.xml` (`firebase_messaging_auto_init_enabled = false`, enabled cleanly after notification permission is granted on physical devices)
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

## বাংলায় ধাপে ধাপে সম্পূর্ণ Firebase সেটআপ গাইড (Step-by-Step Bengali Guide)

ExamSaathi অ্যাপের ভেতরে সব ৯টি Firebase ফিচারের কোড ইতিমধ্যেই সম্পূর্ণভাবে যুক্ত করা আছে। এগুলো আপনার নিজের Firebase প্রজেক্টে লাইভ চালু করতে নিচের **ধাপ ০ থেকে ধাপ ১০** অনুসরণ করুন।

---

### ধাপ ০: প্রাথমিক প্রস্তুতি (Firebase CLI ও SHA-1 / SHA-256 যোগ করা)

যেকোনো Firebase ফিচার চালু করার আগে এই প্রাথমিক কাজগুলো করে নিন:

1. **Firebase Console খুলুন:** [https://console.firebase.google.com](https://console.firebase.google.com)-এ গিয়ে আপনার ExamSaathi প্রজেক্টটি সিলেক্ট করুন।
2. **SHA-1 ও SHA-256 Fingerprint যোগ করুন** (Google Sign-In এবং App Check-এর জন্য অত্যন্ত জরুরি):
   - আপনার কম্পিউটারের টার্মিনালে নিচের কমান্ড চালিয়ে Debug ও Release কী-স্টোরের SHA-1 এবং SHA-256 বের করুন:
     ```bash
     # Debug Keystore (ডেভেলপমেন্টের জন্য)
     keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android

     # Release Keystore (Play Store রিলিজের জন্য)
     keytool -list -v -keystore my-upload-key.jks -alias upload
     ```
   - **Firebase Console → Project Settings (⚙️) → Your Apps → `com.examsaathi.app` → Add fingerprint**-এ ক্লিক করে Debug এবং Release—উভয় SHA-1 ও SHA-256 পেস্ট করে **Save** করুন।
3. **Firebase CLI ইনস্টল ও লগইন করুন** (Rules ও Cloud Functions deploy করার জন্য):
   ```bash
   npm install -g firebase-tools
   firebase login
   ```
4. **সঠিক প্রজেক্ট সিলেক্ট করুন:** প্রজেক্টের রুট ফোল্ডারে টার্মিনাল খুলে চালান:
   ```bash
   firebase use --add
   ```
   এবং তালিকা থেকে আপনার Firebase প্রজেক্টটি সিলেক্ট করুন।

---

### ধাপ ১: Firebase Remote Config সেটআপ (Home নোটিশ, পরীক্ষার কাউন্টডাউন ও AI ক্রেডিট)

অ্যাপ Play Store-এ আপডেট না করেই হোম স্ক্রিনে জরুরি নোটিশ, পরীক্ষার কাউন্টডাউন এবং AI Doubt Solver-এর ফ্রি ক্রেডিট পরিবর্তন করতে পারবেন।

1. **Firebase Console → Run / Engage → Remote Config**-এ যান এবং **Create configuration** (বা **Add parameter**) ক্লিক করুন।
2. নিচের প্যারামিটারগুলো ঠিক একই বানানে যোগ করুন:

| Parameter Name | Data Type | উদাহরণ মান (Value) | অ্যাপে কোথায় দেখবেন |
| :--- | :--- | :--- | :--- |
| `home_notice_enabled` | Boolean | `true` | Home Screen-এর উপরের Notice Banner চালু/বন্ধ করে |
| `home_notice_title_bn` | String | `নতুন মাধ্যমিক মক টেস্ট লাইভ!` | বাংলা মোডে ব্যানারের শিরোনাম |
| `home_notice_title_en` | String | `New Madhyamik Mock Test Live!` | ইংরেজি মোডে ব্যানারের শিরোনাম |
| `home_notice_body_bn` | String | `আজই ফ্রি ফুল-সিলেবাস টেস্ট দিয়ে তোমার প্রস্তুতি যাচাই করো।` | বাংলা মোডে ব্যানারের বিবরণ |
| `home_notice_body_en` | String | `Test your preparation today with the free full-syllabus mock.` | ইংরেজি মোডে ব্যানারের বিবরণ |
| `exam_countdown_label_bn` | String | `মাধ্যমিক পরীক্ষা ২০২৭` | Home Screen-এ পরীক্ষার কাউন্টডাউন টাইটেল |
| `exam_countdown_label_en` | String | `Madhyamik Exam 2027` | ইংরেজি মোডে কাউন্টডাউন টাইটেল |
| `exam_countdown_date` | String | `2027-02-10` *(অবশ্যই `yyyy-MM-dd` ফরম্যাটে)* | স্বয়ংক্রিয়ভাবে আর কত দিন বাকি তা হিসাব করে দেখায় |
| `daily_free_ai_credits` | Number | `15` | AI Doubt Solver-এ দৈনিক ফ্রি ক্রেডিট (`1–500`) |
| `ad_reward_ai_credits` | Number | `3` | রিওয়ার্ডেড অ্যাড দেখলে কত ক্রেডিট পাবে (`1–50`) |
| `ai_doubt_enabled` | Boolean | `true` | `false` করলে AI Doubt Solver মেইনটেন্যান্স মোডে যাবে |
| `min_supported_version_code` | Number | `1` | ন্যূনতম অ্যাপ ভার্সন কন্ট্রোল |

3. সব প্যারামিটার যোগ করার পর উপরের **Publish changes** বাটনে ক্লিক করুন।
4. **অ্যাপে যাচাই:** অ্যাপের **Home Screen** খুলুন—লাইভ নোটিশ ব্যানার ও পরীক্ষার কাউন্টডাউন সাথে সাথে দেখা যাবে।

---

### ধাপ ২: Firebase Cloud Messaging (FCM — পুশ নোটিফিকেশন) সেটআপ

ছাত্রছাত্রীদের ক্লাস অনুযায়ী পড়াশোনার রিমাইন্ডার, মক টেস্ট অ্যালার্ট ও বোর্ড নোটিশ পাঠাতে পারবেন।

1. **Firebase Console → Project Settings → Cloud Messaging**-এ গিয়ে নিশ্চিত করুন **Firebase Cloud Messaging API (V1)** চালু (`Enabled`) আছে।
2. **প্রথম টেস্ট নোটিফিকেশন পাঠান:**
   - **Firebase Console → Engage / Run → Messaging → Create your first campaign → Firebase Notification messages** সিলেক্ট করুন।
   - **Notification title:** যেমন `📚 আজকের পড়াশোনার সময় হয়ে গেছে!`
   - **Notification text:** যেমন `১০ মিনিটের ডেইলি কুইজ দিয়ে তোমার স্ট্রিক ধরে রাখো।`
   - **Target** ধাপে **Topic** সিলেক্ট করে নিচের যেকোনো একটি টপিক দিন:
     - সব স্টুডেন্টের জন্য: `examsaathi_all`
     - নির্দিষ্ট ক্লাসের জন্য: `examsaathi_class_10`, `examsaathi_class_9`, `examsaathi_class_8` ইত্যাদি
     - ক্যাটাগরি অনুযায়ী: `daily_study_reminders`, `mock_test_alerts`, `exam_tips_bengali`, `streak_alerts`
   - *(ঐচ্ছিক)* **Additional options → Custom data**-তে যোগ করুন:
     - `type` = `board_notice` (বা `mock_test_alert`, `study_reminder`, `streak_alert`, `exam_tip`)
     - `target_screen` = `mock` (বা `home`, `doubt_solver`, `leaderboard`, `challenge` — নোটিফিকেশনে ট্যাপ করলে সরাসরি সেই স্ক্রিনে যাবে)
   - **Review → Publish** করুন।
3. **অ্যাপে যাচাই:** নিজের **ফিজিক্যাল Android ফোনে** অ্যাপটি ওপেন করে Notification Permission **Allow** করুন। তারপর **Settings** স্ক্রিনে গিয়ে `Push Notifications Active (FCM)`, সাবস্ক্রাইবড ক্লাস টপিক এবং **Test** বাটন যাচাই করুন। *(মনে রাখবেন: এমুলেটরে Play Services সীমাবদ্ধতার কারণে FCM অটো-রেজিস্ট্রেশন বন্ধ রাখা হয়েছে যাতে `TOO_MANY_REGISTRATIONS` এরর না আসে।)*

---

### ধাপ ৩: Firebase Crashlytics (ক্র্যাশ রিপোর্টিং) সেটআপ

অ্যাপের যেকোনো অপ্রত্যাশিত ক্র্যাশ বা নেটওয়ার্ক/AI এরর রিয়েল-টাইমে দেখতে পারবেন।

1. **Firebase Console → Release & Monitor → Crashlytics**-এ যান এবং **Enable Crashlytics** বাটনে ক্লিক করুন।
2. আলাদা কোনো কোড পরিবর্তনের দরকার নেই—অ্যাপের `build.gradle.kts` ও `proguard-rules.pro` ইতিমধ্যেই কনফিগার করা আছে।
3. **অ্যাপ থেকে টেস্ট করুন:**
   - আপনার অ্যাডমিন Google অ্যাকাউন্ট দিয়ে অ্যাপে লগইন করুন।
   - **Settings** স্ক্রিনে যান এবং **Admin Diagnostic Test** বাটনে ট্যাপ করুন (এতে অ্যাপ ক্র্যাশ না করেই একটি নিরাপদ টেস্ট রিপোর্ট Crashlytics-এ পাঠাবে)।
   - ২–৫ মিনিট পর **Firebase Console → Crashlytics → Non-fatals** ট্যাবে রিপোর্টটি দেখতে পাবেন।

---

### ধাপ ৪: Firebase Analytics (ইউজার অ্যানালিটিক্স) সেটআপ

কোন ক্লাসের ছাত্রছাত্রী বেশি কুইজ দিচ্ছে, কোন বিষয়ে AI Doubt বেশি জিজ্ঞাসা হচ্ছে—সব রিপোর্ট পাবেন।

1. **Firebase Console → Project Settings → Integrations → Google Analytics**-এ গিয়ে দেখুন আপনার প্রজেক্টটি Google Analytics (GA4)-এর সাথে যুক্ত আছে কি না (না থাকলে **Enable** করুন)।
2. **Custom Definitions যোগ করুন** (চার্টে বিস্তারিত ডেটা দেখার জন্য):
   - **Firebase Console → Analytics → Custom definitions → Create custom dimension**-এ গিয়ে নিচের Event Parameter-গুলো একে একে যোগ করুন:
     - `student_class`
     - `quiz_mode`
     - `subject`
     - `tutor_mode`
     - `accuracy_pct`
3. **লাইভ যাচাই:** ১৩+ (Age 13+) সিলেক্ট করে অ্যাপে কুইজ বা AI Doubt ব্যবহার করুন। ২৪ ঘণ্টার মধ্যে ড্যাশবোর্ডে ডেটা আসবে, অথবা সাথে সাথে দেখতে চাইলে ফোন USB-তে যুক্ত করে `adb shell setprop debug.firebase.analytics.app com.examsaathi.app` চালিয়ে **Analytics → DebugView**-এ লাইভ দেখতে পারবেন। *(Under-13 ইউজারদের জন্য Families Policy অনুযায়ী Analytics স্বয়ংক্রিয়ভাবে বন্ধ থাকে।)*

---

### ধাপ ৫: Cloud Storage for Firebase (প্রোফাইল ছবি ও স্টাডি ম্যাটেরিয়াল) সেটআপ

ছাত্রছাত্রীদের প্রোফাইল অ্যাভাটার, AI ডাউট ইমেজ এবং অ্যাডমিনের PDF/Audio ফাইল ক্লাউডে সংরক্ষণ করতে এটি চালু করুন।

1. **Firebase Console → Build → Storage**-এ যান এবং **Get started** ক্লিক করুন।
2. **Start in production mode** সিলেক্ট করে **Next** দিন।
3. লোকেশন হিসেবে **`asia-south1` (Mumbai)** সিলেক্ট করে **Done** করুন (পশ্চিমবঙ্গ ও ভারতের ইউজারদের জন্য সবচেয়ে দ্রুত)।
4. **Security Rules বসান:**
   - **Firebase Console → Storage → Rules** ট্যাবে যান।
   - এই প্রজেক্টের রুট ফোল্ডারে থাকা `storage.rules` ফাইলের সম্পূর্ণ কোড কপি করে সেখানে পেস্ট করুন এবং **Publish** করুন *(অথবা ধাপ ১০-এর CLI কমান্ড দিয়ে deploy করুন)*।
5. **অ্যাপে যাচাই:** অ্যাপে Google Sign-In করে **Profile → Edit Profile**-এ যান এবং একটি প্রোফাইল ছবি সিলেক্ট করে Save করুন। **Firebase Console → Storage → Files**-এ `users/{uid}/profile/avatar.jpg` ফাইলটি দেখা যাবে।

---

### ধাপ ৬: Firebase In-App Messaging (FIAM — অ্যাপের ভেতরের পপ-আপ ব্যানার) সেটআপ

অ্যাপের ভেতরে উৎসবের অফার, নতুন মক টেস্ট ঘোষণা বা হাই-স্কোর অভিনন্দন ব্যানার দেখাতে এটি ব্যবহার করুন।

1. **Google Cloud Console** ([console.cloud.google.com](https://console.cloud.google.com))-এ আপনার Firebase প্রজেক্ট সিলেক্ট করে **APIs & Services → Library** থেকে **Firebase In-App Messaging API** সার্চ করে **Enable** করুন।
2. **Firebase Console → Engage / Run → Messaging → Create your first campaign → Firebase In-App messages** সিলেক্ট করুন।
3. **Style & Content:** Modal, Card বা Top Banner বেছে নিন, বাংলায় টাইটেল ও মেসেজ লিখুন।
   - বাটনে ডিপ-লিঙ্ক দিতে চাইলে **Button action URL**-এ লিখুন:
     - মক টেস্টে পাঠাতে: `examsaathi://mock`
     - AI Doubt Solver-এ পাঠাতে: `examsaathi://doubt_solver`
     - Pro Pass স্ক্রিনে পাঠাতে: `examsaathi://pro`
4. **Target:** অ্যাপ হিসেবে `com.examsaathi.app` সিলেক্ট করুন।
5. **Scheduling → Event triggers**-এ নিচের যেকোনো একটি কাস্টম ইভেন্ট লিখুন:
   - `home_opened` (হোম স্ক্রিন খুললে)
   - `quiz_completed` (কুইজ শেষ করলে)
   - `high_score_achieved` (হাই-স্কোর করলে)
   - `mock_hub_opened` (মক হাব খুললে)
   - `ai_doubt_opened` (AI Doubt Solver খুললে)
6. **Review → Publish** করুন। *(নোট: পরীক্ষার সময় বা Under-13 ইউজারদের জন্য অ্যাপ স্বয়ংক্রিয়ভাবে পপ-আপ বন্ধ রাখে যাতে মনোযোগ নষ্ট না হয়।)*

---

### ধাপ ৭: Firebase Performance Monitoring সেটআপ

অ্যাপ চালু হতে কত সময় লাগছে, AI উত্তর আসতে কত সেকেন্ড লাগছে এবং কুইজ লোড স্পিড মনিটর করতে পারবেন।

1. **Firebase Console → Release & Monitor → Performance**-এ যান এবং **Get started** ক্লিক করুন।
2. ১৩+ ইউজার হিসেবে ফোনে অ্যাপ ব্যবহার করুন (হোম স্ক্রিন, AI Doubt Solver, কুইজ ও প্রোফাইল ছবি আপলোড)।
3. ১৫–৩০ মিনিট পর **Firebase Console → Performance → Custom traces** ট্যাবে নিচের ৪টি কাস্টম ট্রেস দেখতে পাবেন:
   - `app_startup_init`
   - `ai_doubt_stream_solution`
   - `quiz_session_load`
   - `storage_avatar_upload`

---

### ধাপ ৮: Cloud Functions for Firebase (v2 — `asia-south1`) সেটআপ ও Deploy

সার্ভার-ভেরিফায়েড ডেইলি স্ট্রিক বোনাস (+২৫ কয়েন), রাত ৮টার অটোমেটিক স্টাডি রিমাইন্ডার, অ্যাডমিন ব্রডকাস্ট এবং Pro Pass ভেরিফিকেশনের জন্য Cloud Functions deploy করতে হবে।

1. **Blaze Plan চালু করুন:** Firebase Console-এর নিচে বামদিকে **Spark** প্ল্যানে ক্লিক করে **Blaze (Pay-as-you-go)** প্ল্যানে আপগ্রেড করুন (Cloud Functions v2 এবং Cloud Scheduler-এর জন্য বাধ্যতামূলক; তবে প্রতি মাসে বড় ফ্রি কোটা পাওয়া যায়—চাইলে Budget Alert সেট করে নিতে পারেন)।
2. `firebase.json` ফাইলে `"functions"` ব্লক যোগ করুন (ধাপ ১০-এ সম্পূর্ণ `firebase.json` দেওয়া আছে)।
3. প্রজেক্টের রুট ফোল্ডারে টার্মিনাল খুলে ডিপেন্ডেন্সি ইনস্টল ও deploy করুন:
   ```bash
   cd functions
   npm install
   cd ..
   firebase deploy --only functions
   ```
4. Deploy সফল হলে **Firebase Console → Build → Functions**-এ নিচের ৫টি ফাংশন `asia-south1` রিজিয়নে চালু দেখতে পাবেন:
   - `sendAdminBroadcastNotification` (অ্যাডমিন ব্রডকাস্ট)
   - `claimDailyStreakBonus` (প্রতিদিন IST অনুযায়ী +২৫ কয়েন বোনাস)
   - `verifyProPassOrder` (Pro Pass অর্ডার ভেরিফিকেশন)
   - `computeWeeklyLeaderboardRanks` (সাপ্তাহিক র‍্যাংক হিসাব)
   - `sendScheduledStudyReminder` (প্রতিদিন রাত ৮টায় অটোমেটিক বাংলা রিমাইন্ডার)

---

### ধাপ ৯: Firebase Realtime Database (RTDB — লাইভ অনলাইন কাউন্ট, 1v1 Battle ও Study Squad) সেটআপ

হোম স্ক্রিনে লাইভ অনলাইন স্টুডেন্ট কাউন্ট, ১ বনাম ১ কুইজ ব্যাটল এবং স্টাডি স্কোয়াডের লাইভ স্ট্যাটাস চালু করতে এটি সেট করুন।

1. **Firebase Console → Build → Realtime Database**-এ যান এবং **Create Database** ক্লিক করুন।
2. লোকেশন হিসেবে **`Singapore (asia-southeast1)`** সিলেক্ট করুন।
3. **Start in locked mode** সিলেক্ট করে **Enable** করুন।
4. **খুবই গুরুত্বপূর্ণ — নতুন `google-services.json` ডাউনলোড করুন:**
   - **Firebase Console → Project Settings → Your Apps → `com.examsaathi.app`**-এ গিয়ে নতুন **`google-services.json`** ডাউনলোড করুন।
   - পুরনো `app/google-services.json` ফাইলটিকে নতুন ফাইল দিয়ে রিপ্লেস করুন (নতুন ফাইলে `"firebase_url"` যুক্ত হয়ে আসবে, যা ছাড়া Realtime Database কানেক্ট হবে না)।
5. **Security Rules বসান:**
   - **Firebase Console → Realtime Database → Rules** ট্যাবে গিয়ে এই প্রজেক্টের `database.rules.json` ফাইলের কোড পেস্ট করে **Publish** করুন *(অথবা ধাপ ১০-এর CLI কমান্ড দিয়ে deploy করুন)*।
6. **অ্যাপে যাচাই:** অ্যাপটি নতুন করে বিল্ড করে Google Sign-In করলে **Home Screen**-এ লাইভ অনলাইন কাউন্ট এবং **Challenge Arena / 1v1 Battle**-এ রিয়েল-টাইম রুম সিঙ্ক কাজ করবে।

---

### ধাপ ১০: একসাথে সব Rules ও Functions Deploy (`firebase.json` ও CLI কমান্ড)

সবকিছু এক কমান্ডে deploy করতে আপনার প্রজেক্টের রুটের `firebase.json` ফাইলটি নিচের মতো আপডেট করুন:

```json
{
  "firestore": [
    {
      "database": "ai-studio-android-examsaat-b162e44a-fcd1-4b96-b08c-211c07ed4468",
      "rules": "firestore.rules"
    }
  ],
  "storage": {
    "rules": "storage.rules"
  },
  "database": {
    "rules": "database.rules.json"
  },
  "functions": [
    {
      "source": "functions",
      "codebase": "default"
    }
  ],
  "emulators": {
    "firestore": {
      "host": "127.0.0.1",
      "port": 8085
    },
    "ui": {
      "enabled": false
    }
  }
}
```

এরপর টার্মিনালে নিচের কমান্ডগুলো চালান:

```bash
# ১) Firestore, Storage এবং Realtime Database-এর Security Rules একসাথে deploy করুন
firebase deploy --only firestore:rules,storage,database

# ২) Cloud Functions deploy করুন (Blaze প্ল্যান প্রয়োজন)
cd functions && npm install && cd ..
firebase deploy --only functions
```

#### ফাইনাল সেটআপ চেকলিস্ট (সব ঠিকঠাক আছে কি না দেখে নিন):
- [ ] Debug ও Release SHA-1 / SHA-256 Firebase Console-এ যোগ করা হয়েছে এবং নতুন `app/google-services.json` বসানো হয়েছে।
- [ ] Remote Config প্যারামিটার যোগ করে **Publish changes** করা হয়েছে।
- [ ] Storage (`asia-south1`) চালু করে `storage.rules` deploy করা হয়েছে।
- [ ] Realtime Database (`asia-southeast1`) চালু করে `database.rules.json` deploy এবং `firebase_url` সহ নতুন `google-services.json` বসানো হয়েছে।
- [ ] Crashlytics, Analytics, Performance Monitoring এবং In-App Messaging API চালু করা হয়েছে।
- [ ] Blaze প্ল্যানে `firebase deploy --only functions` সফলভাবে শেষ হয়েছে।
- [ ] ফিজিক্যাল ফোনে Release বিল্ড ইনস্টল করে Google Sign-In, Notification, Avatar Upload এবং Remote Notice টেস্ট করা হয়েছে।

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
