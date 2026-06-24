# Simple Q — Android App

Thought-provoking question app that fights cognitive atrophy. Users get one question per day (from "How was your day?" to "How do you know you're happy?"), answer privately, then unlock the community feed to see how others responded. The "answer before you peek" mechanic is intentional — prevents anchoring.

## Tech Stack

- **App:** Kotlin + Jetpack Compose (Android 8.0+ / API 26+)
- **Auth:** Firebase Authentication (email/password + Google Sign-In)
- **Database:** Cloud Firestore
- **Notifications:** Local AlarmManager (daily reminder) + Firebase Cloud Messaging (future)
- **Backend:** Firebase Cloud Function (Node.js) assigns the daily question at midnight UTC
- **Local prefs:** DataStore Preferences

Package name: `com.simpleq`

## Before You Can Build (New Machine Setup)

### 1. Install Android Studio
Download from [developer.android.com/studio](https://developer.android.com/studio). Install and open it once to let it download the Android SDK.

### 2. Add `google-services.json`
- Go to [console.firebase.google.com](https://console.firebase.google.com)
- Open the Simple Q project → Project Settings → Your apps → Android app
- Download `google-services.json`
- Place it at: `app/google-services.json`

This file is gitignored if the repo is public — keep it private or store it securely.

### 3. Add the Google Sign-In Web Client ID
- Firebase Console → Authentication → Sign-in method → Google → copy the **Web client ID**
- Open `app/src/main/res/values/strings.xml`
- Replace `YOUR_WEB_CLIENT_ID_HERE` with the actual client ID

### 4. Open and sync the project
- Android Studio → File → Open → select this folder
- Wait for Gradle sync to complete (downloads all dependencies automatically)
- If prompted about a missing Gradle wrapper, click "OK" to let Studio download it

### 5. Run on a device or emulator
- Connect an Android phone via USB (enable Developer Mode + USB Debugging), or
- Create an emulator: Device Manager → Create Device → Pixel 8, API 35
- Press the green Run button

---

## Firestore Setup (First Time Only)

### Seed the question bank
```bash
pip install firebase-admin

# Download service account key:
# Firebase Console → Project Settings → Service accounts → Generate new private key
# Save the file as: scripts/serviceAccountKey.json

python scripts/seed_questions.py
```
This uploads all 130+ questions and schedules daily questions for the next 90 days.

### Deploy Firestore rules and indexes
```bash
npm install -g firebase-tools
firebase login
firebase deploy --only firestore
```

### Deploy the Cloud Function (keeps daily schedule rolling)
```bash
cd functions
npm install
cd ..
firebase deploy --only functions
```

---

## Project Structure

```
app/src/main/java/com/simpleq/
├── MainActivity.kt              Entry point
├── SimpleQApp.kt                Application class, notification channel setup
├── data/
│   ├── model/                   Question, Answer, User data classes
│   └── repository/              Firestore access (singletons)
│       ├── QuestionRepository   Fetches daily + random questions
│       ├── AnswerRepository     Submit answers, load community feed, load journal
│       └── UserRepository       Create/get user, streak tracking
├── notification/
│   ├── NotificationScheduler    Schedules/cancels AlarmManager daily reminder
│   ├── NotificationReceiver     BroadcastReceiver — shows notification, reschedules after boot
│   └── SimpleQFirebaseMessagingService  FCM hook (future use)
└── ui/
    ├── navigation/NavGraph.kt   All routes + bottom nav logic
    ├── theme/                   Color, Type, Theme (Material 3, warm palette)
    └── screens/
        ├── auth/                SignInScreen, SignUpScreen, AuthViewModel
        ├── home/                HomeScreen, HomeViewModel (daily question + answer flow)
        ├── community/           CommunityScreen, CommunityViewModel (post-answer reveal)
        ├── journal/             JournalScreen, JournalViewModel (user's past answers)
        └── settings/            SettingsScreen, SettingsViewModel (notifications, privacy, sign out)
```

## Key Firestore Collections

| Collection | Purpose |
|---|---|
| `questions/{id}` | Question bank (text, category) |
| `daily_schedule/{YYYY-MM-DD}` | Which question is shown each day |
| `users/{uid}` | Profile, streak, lastAnsweredDate, defaultPublic |
| `answers/{id}` | userId, questionId, text, isPublic, submittedAt |

Community answers query: `answers WHERE questionId == X AND isPublic == true` — only shown after the current user has submitted their own answer for that question.

## Adding New Questions

Edit `app/src/main/assets/questions.json` and re-run `scripts/seed_questions.py`. Categories: `light`, `reflective`, `philosophical`, `deep`.

## Extending Daily Schedule

The Cloud Function (`functions/index.js`) runs nightly and adds tomorrow's question automatically. If you need to manually extend:
```bash
python scripts/seed_questions.py
```
(Safe to re-run — uses `merge: true` so it won't overwrite existing schedule entries.)
