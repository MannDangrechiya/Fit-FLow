# Privacy Policy — FormFit

**Effective Date:** December 19, 2026  
**Last Updated:** December 19, 2026  
**App Name:** FormFit (`com.aistudio.formfit.vtxrkp`)  
**Developer Contact:** support@formfit.app

---

## 1. Who We Are & Scope

FormFit is an Android fitness training application that provides guided workouts, on-device skeletal pose animations, voice coaching, and personal progress tracking. This Privacy Policy explains what information FormFit stores on your device, what optional cloud data is processed if you choose to sign in, and how you can export or permanently delete your data.

We built FormFit to respect your privacy: **FormFit contains no advertisements, no analytics SDKs, no crash-reporting trackers, and no third-party data-broker integrations.**

---

## 2. Data We Collect & How It Is Stored

### A. On-Device Data (Local Only by Default)
All core features work offline without creating an account. By default, the following user-entered records stay exclusively on your device using Android Room (SQLite) and Jetpack DataStore:
- Workout logs, completed sets, reps, rest intervals, and personal records (PRs)
- Body measurements you enter (height, body weight history, shoulder and waist/hip measurements)
- App preferences (dark theme, sound effects, voice coaching toggle, measurement units, joint sensitivity tags, onboarding status)
- Weekly workout goals and streak history

### B. Optional Cloud Sync & Authentication (Google Sign-In / Firebase)
If you **voluntarily** sign in with Google to enable cloud backup and multi-device sync, FormFit uses **Google Sign-In via Android Credential Manager**, **Firebase Authentication**, and **Google Cloud Firestore** to store and synchronize:
- Account identifier and basic Google profile info (Firebase UID, email address, display name)
- Your synced workout logs, personal records, weight history, measurements, and app preferences scoped strictly to your private account path (`users/{uid}/...`)

If you do not sign in, FormFit does **not** transmit your workout or measurement records to our servers.

### C. Device Permissions
FormFit declares **no dangerous/runtime permissions** (no Camera, no Microphone, no Location, no Contacts, no Call Logs, and no broad Storage permissions). If you choose to attach a local exercise video clip, FormFit uses the zero-permission Android system file/photo picker. The merged release manifest includes only standard install-time/library permissions:
- `INTERNET` and `ACCESS_NETWORK_STATE` (used only for optional Google Sign-In and Firebase Firestore sync)
- `USE_BIOMETRIC` / `USE_FINGERPRINT` and `READ_GSERVICES` (merged by Jetpack Credential Manager / Google Play services for secure sign-in)

---

## 3. Data We Do NOT Collect

FormFit does **not** collect, store, or transmit:
- Advertising IDs or cross-app tracking identifiers
- Precise or approximate GPS location
- Contacts, SMS messages, call logs, or calendar events
- Camera photos, microphone audio recordings, or biometric templates
- Payment card or financial information (FormFit has no ads, subscriptions, or in-app purchases)

---

## 4. How We Use Your Data

We use your data strictly to provide the app's functionality:
- Display your workout plans, streaks, charts, personal records, and V-taper ratio calculations
- Run on-device voice coaching via Android Text-to-Speech (TTS)
- Back up and restore your workout history across devices if you opt in to Google Sign-In cloud sync

We **never** sell, rent, license, or share your personal or fitness data with advertisers or data brokers.

---

## 5. Third-Party Services

FormFit uses only the following Google services when optional cloud sign-in/sync is used:
- **Firebase Authentication & Cloud Firestore** (Google LLC) — authentication and private encrypted-in-transit database sync
- **Google Play Services / Credential Manager** (Google LLC) — secure Google Sign-In prompt

Please review Google's and Firebase's official policies for details on their infrastructure security:
- Google Privacy Policy: https://policies.google.com/privacy
- Firebase Privacy & Security: https://firebase.google.com/support/privacy

All network traffic between FormFit and Firebase/Google services is encrypted in transit via HTTPS/TLS.

---

## 6. Data Retention & Deletion Rights

- **Local Data:** Stored on your device until you clear it in **Settings → Reset All Data**, clear app storage in Android Settings, or uninstall FormFit.
- **Cloud Data:** If you signed in with Google, your synced records remain in your private Firebase Firestore path until you delete them. You can permanently erase **both** local and cloud data directly inside the app via **Settings → Reset All Data** (check the optional "Also delete cloud backup" box), or by emailing `support@formfit.app` from your signed-in address. Deletion requests sent by email are completed within 7 business days.
- **Sign Out:** Signing out disconnects cloud sync on that device immediately without deleting your cloud backup unless requested.

---

## 7. Children's Privacy

FormFit is designed for adults aged **18 and older**. We do not knowingly collect personal information from children under 13 (or under the applicable age of digital consent in your jurisdiction). If you believe a child has submitted personal data through optional Google Sign-In, please contact `support@formfit.app` so we can promptly delete it.

---

## 8. Changes to This Policy & Contact

If we update this Privacy Policy, we will revise the "Last Updated" date at the top of this page and include the updated summary inside our release notes. Continued use of FormFit after an update indicates acceptance of the revised policy.

For any privacy questions, data export requests, or deletion requests, contact:

- **Email:** `support@formfit.app`
- **Hosted Policy URL:** `https://formfit.app/privacy`
