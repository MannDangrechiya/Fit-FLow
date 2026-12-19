# Google Play Data Safety Form — FormFit

Exact answers to enter in **Play Console → App content → Data safety** based on the audited codebase (`com.aistudio.formfit.vtxrkp`).

> **Why this is accurate:** Core training works 100% offline with Room/DataStore. Firebase Auth (`firebase-auth`), Credential Manager (`androidx.credentials`), and Cloud Firestore (`firebase-firestore`) are bundled for **optional** Google Sign-In cloud backup. There are **no** ad SDKs, **no** analytics SDKs, and **no** crash-reporting SDKs.

---

## Overview Questions

| Play Console Question | Answer |
| --- | --- |
| Does your app collect or share any of the required user data types? | **Yes** (only if user voluntarily signs in with Google to enable cloud sync) |
| Is all of the user data collected by your app encrypted in transit? | **Yes** (HTTPS / TLS via Firebase & Google Play services) |
| Do you provide a way for users to request that their data is deleted? | **Yes** (in-app **Settings → Reset All Data** with cloud deletion checkbox, plus email `support@formfit.app`) |
| Does your app support independent security review? | **No** |
| Are users able to create an account inside the app? | **Yes** (optional Google Sign-In) |
| Can users request account/data deletion without reinstalling? | **Yes** (via `support@formfit.app` / hosted web link `https://formfit.app/privacy#6-data-retention--deletion-rights`) |

---

## Data Types Declared

Only declare the following **optional** data types transmitted when a user signs in with Google for cloud backup:

### 1. Personal Info
- **Email address**
  - Collected: **Yes** | Shared: **No**
  - Required or optional: **Optional** (only if user chooses Google Sign-In)
  - Processed ephemerally: **No** (stored in Firebase Auth to maintain session)
  - Purpose: **App functionality**, **Account management**
- **Name (display name from Google profile)**
  - Collected: **Yes** | Shared: **No**
  - Required or optional: **Optional**
  - Processed ephemerally: **No**
  - Purpose: **App functionality**, **Account management**
- **User IDs (Firebase UID)**
  - Collected: **Yes** | Shared: **No**
  - Required or optional: **Optional**
  - Processed ephemerally: **No**
  - Purpose: **App functionality**, **Account management**

### 2. Health and Fitness
- **Fitness info** *(workout logs, sets, reps, personal records, streak history, height, body weight, shoulder/waist-hip measurements)*
  - Collected: **Yes** | Shared: **No**
  - Required or optional: **Optional** (stays local-only unless user enables Google Sign-In cloud sync)
  - Processed ephemerally: **No** (stored in private Firestore `users/{uid}/...` path for backup/restore)
  - Purpose: **App functionality** (backup and cross-device sync)

---

## Data Types NOT Collected (Leave Unchecked)

- Location (Approximate / Precise) — **No**
- Financial info — **No**
- Health info (medical records / diagnoses) — **No**
- Messages (Emails, SMS, in-app chat) — **No**
- Photos and videos — **No** *(local Android Photo Picker grants single-file access only; never uploaded)*
- Audio files — **No** *(Android TTS synthesizes cues locally; no microphone access)*
- Files and docs — **No**
- Calendar — **No**
- Contacts — **No**
- App activity (Analytics, page views, in-app search history) — **No**
- Web browsing — **No**
- App info and performance (Crash logs, diagnostics) — **No**
- Device or other IDs (Advertising ID / AAID) — **No**

---

## Third-Party SDK Check

| Dependency | Data Purpose |
| --- | --- |
| `firebase-auth` + `androidx.credentials` + `googleid` | Optional Google Sign-In authentication |
| `firebase-firestore` | Optional user-scoped encrypted cloud backup |
| AdMob / Meta / AppsFlyer / Firebase Analytics / Crashlytics | **NOT included** |
