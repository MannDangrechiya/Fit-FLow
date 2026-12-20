# FormFit Evolution Plan: 3D Muscle Highlight Engine, Full-Body Plans, Yoga & Cloud User Management

FormFit expands from a focused 12-exercise V-taper tracker into a full-scale, adaptive strength and yoga training platform with live muscle-tension heat maps, joint-stress safety cues, breath pacing, pluggable 3D GLB / MP4 media playback, curated full-body training plans, and multi-device Google Sign-In cloud sync powered by Firebase.

## User Review & Critical Decisions

> [!IMPORTANT]
> **Confirmed Choices from Clarification**
> - **3D & Media Strategy**: Hybrid **Interactive 2D/3D Anatomy Engine + GLB / MP4 Asset Loader** so every exercise and yoga pose displays rich active-muscle heat maps immediately offline, while automatically upgrading to real `.glb` 3D models (SceneView / Filament) or looping `.mp4` videos (Media3 ExoPlayer) whenever assets are bundled or linked.
> - **User Management & Cloud Sync**: **Google Sign-In via Jetpack Credential Manager + Cloud Firestore** (named database ID, zero-trust per-user isolation, offline cache fallback). *Note: Firebase provisioning will be triggered via the setup consent prompt when the Cloud phase begins.*
> - **Live Visual Effects (All 4 Enabled)**:
>   1. **Muscle tension heat map** (primary movers vs. secondary stabilizers with phase-linked pulsing intensity)
>   2. **Joint stress & safety indicators** (load zones + red/amber/mint coaching alerts)
>   3. **Live breath pacing** (animated inhale / hold / exhale ring synced to yoga poses and compound lifts)
>   4. **Form posture angles & tempo cues** (real-time angle arcs such as 45° elbow tuck, 90° knee depth, and 3-1-2 tempo beats)
> - **First Execution Priority**: **Phase 1 — Interactive Muscle Engine + Yoga Section** first, followed sequentially by Full-Body Plan Catalog, GLB/MP4 3D Media Pipeline, Firebase Cloud Sync & User Management, and Performance Polish.

> [!NOTE]
> **Important Constraint on 3D Video / GLB Assets**: Creating bespoke rigged 3D anatomical videos or `.glb` files for 60+ exercises requires external 3D content sourcing (e.g., Blender / Sketchfab CC0 / recorded MP4 clips). FormFit solves this cleanly by shipping a **fully working, biomechanically accurate interactive Front/Back Muscle & Joint-Load Anatomy Engine** on Day 1, paired with a plug-and-play **Asset Registry** so dropping any `.glb` or `.mp4` into the app (or supplying a verified HTTPS stream URL) upgrades that specific movement automatically with zero code changes.

---

## 1. Overview & Core Concept

- **What It Does**: Transforms FormFit into an all-body coaching system covering **Strength, Calisthenics, Mobility, and Yoga**. Users pick a structured goal-based plan (V-Taper Recomp, Push/Pull/Legs, Full-Body Beginner, Core & Posture, or Morning/Recovery Yoga), inspect every movement through a live multi-layer anatomy & pressure viewer, and follow guided workouts or timed yoga flows synced across devices.
- **Target Audience / Persona**: Everyday lifters, home athletes, and beginners/intermediates who want crystal-clear visual understanding of *which* muscles work, *where* joint pressure goes, and *how* to breathe and align safely—without guessing from static text cards.
- **Key Value**: Combines the clarity of an anatomy textbook, the polish of a premium workout player, and the calm pacing of a yoga studio inside one dark-first, fast Android app.

---

## 2. User Experience & Visual Design

### Key User Flows
1. **Plan Selection & Personalized Home**: Users choose or switch their active training plan (e.g., *V-Taper Recomp*, *Full-Body Foundation*, *Upper/Lower Split*, *Yoga Flow & Mobility*). The Home dashboard dynamically reflects that plan's weekly schedule, today's recommended workout, daily yoga/recovery mini-session, weekly progress ring, and streak.
2. **Explore Catalog (Strength & Yoga Tabs)**: Two dedicated top-level browsing experiences:
   - **Train**: Filterable full-body library grouped by region (*Chest, Back, Shoulders, Arms, Core, Quads, Hamstrings, Glutes, Calves*), equipment (*Bodyweight, Dumbbells, Barbell, Cable, Machine*), and difficulty.
   - **Yoga**: Dedicated calm-paced pose & flow library grouped by intent (*Morning Mobility, Hip & Hamstring Release, Spine & Posture, Power Vinyasa, Evening Decompression*) with Sanskrit + English pose names, hold durations, and flow sequences.
3. **Interactive Anatomy & 3D Detail Studio**: Tapping any exercise or yoga pose opens the upgraded viewer featuring switchable modes:
   - **Anatomy & Pressure Mode (Default)**: Interactive **Front / Back toggle** full-body muscle map with animated **primary (hot mint `#00E5A0`), secondary (teal `#00B386`), and stabilizer (cool cyan `#4CC9F0`)** heat zones, dynamic concentric/eccentric pulsing tension meter, and toggleable overlays for **Joint Stress Pins** (amber/coral caution badges) and **Posture Angle Arcs** (e.g., elbow/hip/knee alignment guides).
   - **Motion Loop Mode**: Upgraded kinematic silhouette visualizer synchronized with live **tempo counters** (`3s Lower · 1s Pause · 2s Drive`) and **Breath Sync pill** (`Inhale · Hold · Exhale`).
   - **3D Model / Video Mode**: Renders real `.glb` 3D models via **SceneView (Filament)** with touch orbit/pinch-to-zoom, or looping `.mp4` streams via **Media3 ExoPlayer** whenever registered for that movement—gracefully falling back to the 3D Studio anatomical preview if no media file is attached.
4. **Guided Player (Strength Sets & Yoga Flow Timer)**:
   - *Strength Mode*: Rep halo, tempo metronome dots, active muscle mini-heat-map in the corner, voice cue button, rest countdown digit flip with audio ticks, haptic completion, and confetti finish summary.
   - *Yoga Flow Mode*: Seamless pose-to-pose transitions with a **breathing expansion ring** (4-4-4 / 4-7-8 / nasal flow timing), hold countdown, gentle chime transitions, and side-switch reminders (`Switch to Left Leg`).
5. **Account, Profile & Settings**: Google Sign-In screen (clean obsidian hero + native "Sign in with Google" button), profile editor (avatar, display name, height, weight, training goal, experience level, active plan), injury/joint sensitivity flags (e.g., *Sensitive Lower Back / Knees* automatically highlight caution badges and suggest swaps), and instant cloud sync status.

### Visual Identity & Theme
- **Aesthetic Direction**: *Biomechanical Luxury Dark* — calm obsidian canvas paired with precision neon-mint telemetry for strength intensity and softer aqua/lavender-tinted breath halos for Yoga so the two modes feel cohesive yet emotionally distinct.
- **Color Palette & Semantic Tokens**:
  - Background: `#0A0E13` (`obsidian`), Card Surface: `#141A21` (`slate`), Elevated Surface: `#1C242E`
  - Primary Accent / High Muscle Activation: `#00E5A0` (Mint)
  - Secondary / Stabilizer Activation: `#4CC9F0` (Cyan)
  - Yoga Breath Flow Accent: `#5EEAD4` (Soft Aqua)
  - Moderate Joint Load / Caution: `#FFB020` (Amber)
  - High Joint Stress / Mistake / Overextension: `#FF5C5C` (Coral Red)
  - Subtle Borders: White at `10%` opacity; Secondary Text: White at `60%` opacity
- **Typography & Hierarchy**: Locally bundled **Inter** across all weights with crisp tabular-style numeric readouts for timers, reps, tension percentages (`88% peak load`), and posture angles (`45°`).
- **Component Styling & Motion**: Material 3 with `16dp / 20dp / 24dp / 30dp` rounded geometry, edge-to-edge safe insets, `NavigationBar` on phones (`Home · Train · Yoga · Progress · Profile`) switching to `NavigationRail` on tablets (`>= 600dp`), `spring()` reveals, smooth front/back silhouette flips, heat-map pulse cycles locked to movement tempo, and minimum `48dp` interactive targets throughout.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Layered Native Anatomy Engine + Pluggable GLB/MP4 Loader**
  - *Chosen Approach*: Build a rich vector-based **Front/Back Muscle & Joint-Stress Canvas Engine** backed by structured activation metadata (`primary`, `secondary`, `stabilizer`, `tension%`, `jointLoads`, `postureAngles`, `breathPhase`), paired with a **MediaResolver** supporting bundled or remote `.glb` (**SceneView**) and `.mp4` (**Media3 ExoPlayer**).
  - *Why*: Guarantees 100% of exercises and yoga poses have stunning, interactive, pressure-highlighted visuals *immediately* without waiting on dozens of heavy 3D renders, keeps initial APK size fast and lean, and cleanly accepts real 3D/video assets as they are added.
  - *Alternatives Considered*: *WebView-only model viewer* (slow startup, poor touch handling inside nested Compose scrolls, breaks offline without assets); *hard-shipping 60+ MP4s inside APK* (bloats APK to hundreds of MB).

- **Decision 2: Firebase Firestore (Named DB) + Google Sign-In via Credential Manager**
  - *Chosen Approach*: Single-account-per-session auth gating with **Jetpack Credential Manager (`GetSignInWithGoogleOption`)**, custom named Firestore database (`R.string.firestore_database_id`), strict per-user subcollections (`/users/{uid}/...`), and strict `firestore.rules` validated locally with `firestore.test.js`.
  - *Why*: Gives true multi-device cloud backup, user profiles, injury preferences, saved custom plans, workout history, and yoga flow logs with zero hand-rolled backend maintenance or insecure anonymous auth shortcuts.
  - *Alternatives Considered*: *Local-only Room* (cannot sync across devices or back up user plans); *Anonymous Auth* (unprovisioned and unsupported in this environment).

- **Decision 3: Unified Exercise + Yoga Pose Schema**
  - *Chosen Approach*: Extend the domain model into a unified `Movement` contract (with `type = STRENGTH | YOGA | MOBILITY`, shared muscle activation map, joint stress map, tempo/breath phase config, posture angles, media descriptor, and contraindications/swaps).
  - *Why*: Allows the **Anatomy Engine**, **Voice Coach**, **Detail Studio**, and **Progress Tracker** (cumulative weekly muscle heat map!) to work seamlessly across both lifting and yoga with zero duplicated UI logic.

- **Decision 4: Safety-Aware Injury & Joint Sensitivity Flags**
  - *Chosen Approach*: Users toggle optional joint sensitivities in their profile (knees, lower back, shoulders, wrists). Any movement carrying moderate/high stress on that joint automatically displays an inline amber/coral caution banner and a one-tap **Safer Alternative** swap.
  - *Why*: Directly turns the requested "pressure/joint highlight" visual into genuinely protective, practical coaching.

---

## 4. Technical Architecture & Data Strategy

### System Architecture & Data Flow

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                          UI Layer (Jetpack Compose)                     │
│  ┌──────────────┐ ┌───────────┐ ┌───────────┐ ┌───────────┐ ┌─────────┐ │
│  │  Auth Gate   │ │   Home    │ │   Train   │ │   Yoga    │ │Progress │ │
│  │ Google SignIn│ │ Plan Hero │ │  Catalog  │ │ Pose/Flow │ │ Muscle  │ │
│  │ (Cred Mgr)   │ │ & Streak  │ │  Filters  │ │  Library  │ │ Heatmap │ │
│  └──────┬───────┘ └─────┬─────┘ └─────┬─────┘ └─────┬─────┘ └────┬────┘ │
│         │               └─────────────┼─────────────┘            │      │
│         │                             ▼                          │      │
│         │         ┌───────────────────────────────────┐          │      │
│         │         │   Movement Detail & Live Player   │          │      │
│         │         │  • AnatomyFrontBackHeatMap        │          │      │
│         │         │  • JointStressPinOverlay          │          │      │
│         │         │  • PostureAngle & Tempo Overlay   │          │      │
│         │         │  • BreathPacingHalo (In/Hold/Out) │          │      │
│         │         │  • MediaSlot (MP4 / GLB / Fallback│          │      │
│         │         └───────────────────┬───────────────┘          │      │
└─────────┼─────────────────────────────┼──────────────────────────┼──────┘
          │                             ▼                          │
┌─────────┼───────────────── State & ViewModels ───────────────────┼──────┐
│         │      UserProfileVM    CatalogAndPlanVM    PlayerVM     │      │
│         │      (keyed by uid)   (Room/Cache + Flow) (TTS/Haptic) │      │
└─────────┼─────────────────────────────┼──────────────────────────┼──────┘
          ▼                             ▼                          ▼
┌─────────────────────┐   ┌───────────────────────────┐   ┌───────────────┐
│   Media Pipeline    │   │     Audio & Feedback      │   │  Data Layer   │
│ • Media3 ExoPlayer  │   │ • TextToSpeech Coach      │   │ • Firestore   │
│   (.mp4 loop/cache) │   │ • ToneGenerator Chimes    │   │   (named DB)  │
│ • SceneView Filament│   │ • Breath Pacing Cue Ticks │   │ • DataStore   │
│   (.glb orbit/anim) │   │ • Haptic Feedback Engine  │   │   (prefs/UI)  │
│ • AssetRegistry     │   │                           │   │ • Static Seed │
│   (fallback chain)  │   │                           │   │   Catalog     │
└─────────────────────┘   └───────────────────────────┘   └───────────────┘
```

### Core Data Models (Logical Schema)
- **Movement (`STRENGTH` | `YOGA` | `MOBILITY`)**: `id`, `name`, `sanskritName?`, `bodyRegion`, `equipment`, `difficulty`, `sets`/`holdSeconds`, `reps`/`sides`, `restSeconds`, `tempo` (`eccentric-pause-concentric`), `breathPattern` (`inhale-hold-exhale`), `muscleActivations` (`muscleId -> tier PRIMARY|SECONDARY|STABILIZER + intensity 0..100 + role`), `jointLoads` (`jointId -> LOW|MODERATE|HIGH + safetyNote`), `postureAngles` (list of key joint angle cues), `saferSwapIds`, `formTips`, `commonMistakes`, `coachScript`, `media` (`videoUri?`, `modelGlbUri?`, `previewDrawable?`).
- **TrainingPlan**: `id`, `name`, `goal` (`V_TAPER`, `FULL_BODY`, `STRENGTH`, `FAT_LOSS`, `FLEXIBILITY`), `daysPerWeek`, `durationWeeks`, `scheduleDays` (list of ordered workouts/yoga flows).
- **YogaFlow**: `id`, `name`, `intent`, `durationMinutes`, `difficulty`, `poses` (ordered sequence with transition breath cues and bilateral side flags).
- **UserProfile (Firestore `/users/{uid}`)**: `displayName`, `photoUrl`, `heightCm`, `weightKg`, `shoulderWidthCm`, `hipWidthCm`, `activePlanId`, `experienceLevel`, `jointSensitivities`, `useKg`, `soundEnabled`, `voiceEnabled`, `darkMode`, `createdAt`, `updatedAt`.
- **WorkoutSessionLog (Firestore `/users/{uid}/sessions/{sessionId}`)**: `type` (`STRENGTH | YOGA`), `routineName`, `planId?`, `durationSeconds`, `setsOrPosesCompleted`, `muscleVolumeMap` (powers the weekly recovery heat map!), `completedAt`.
- **WeightEntry (Firestore `/users/{uid}/weights/{entryId}`)**: `weightKg`, `note?`, `recordedAt`.
- **CustomPlan / Bookmarks (Firestore `/users/{uid}/savedItems/{id}`)**: User-created routines and favorite exercises/poses.

### Interactive Component & State Mapping
- **Muscle Toggle & Tension Slider**: Tapping any muscle region on the Front/Back body map highlights it, shows exact activation percentage (`92%`), contraction type (`Isometric / Concentric / Eccentric`), and why it fires during that exercise.
- **Joint Stress Inspector**: Tapping an amber/coral joint pin pops a compact coaching tooltip explaining the pressure point (e.g., *"Anterior shoulder — keep elbows tucked 45° to reduce impingement"*) plus a one-tap swap button if the user flagged that joint in Profile.
- **Media Mode Switcher**: Switches seamlessly between `Anatomy & Load`, `Motion Loop`, and `3D / Video`—disposing ExoPlayer/Filament surfaces cleanly when navigating away or backgrounding so memory stays lean.
- **Yoga Breath Engine**: Drives synchronized scale expansion, color shift, gentle TTS breath cue (`"Inhale deeply... hold... exhale slowly"`), and hold timer across sequential bilateral poses.
- **Auth & Error Recovery**: Unauthenticated users see the Google Sign-In gate; cancelled sign-in surfaces a calm retry banner (`isLoading = false`); Firestore listener errors unwrap cleanly into `UiState.Error` with retry actions while offline cache continues displaying previously loaded data.

---

## 5. End-to-End Phase-Wise Roadmap

### Phase 1 — Interactive Muscle Tension Engine & Yoga Section *(Priority First)*
- Build the structured **Muscle Region & Joint Stress Metadata System** covering all major front/back muscle groups (chest, lats, rhomboids, front/side/rear delts, biceps, triceps, forearms, core/abs, obliques, lower back, glutes, quads, hamstrings, calves) and key joints (wrists, elbows, shoulders, cervical/lumbar spine, hips, knees, ankles).
- Create the interactive **Front / Back Muscle Heat-Map & Joint-Pressure Canvas** with phase-synced concentric/eccentric pulsing, tap-to-inspect muscle role tooltips, posture angle arcs, and tempo indicators.
- Build the dedicated **Yoga Tab & Yoga Flow Player**: 12–15 foundational poses + 4 curated flows (*Morning Mobility, Spine & Posture Reset, Hip & Hamstring Release, Evening Wind-Down*), Sanskrit names, bilateral left/right timers, and the live **Breath Pacing Halo**.
- Upgrade the **Progress Screen** with a **Weekly Muscle Recovery Heat Map** summarizing which muscles were trained most recently vs. fully recovered.
- *Exit Criteria*: Every existing exercise + every new yoga pose displays interactive front/back heat maps, joint stress pins, posture cues, tempo/breath pacing, and compiles cleanly offline.

### Phase 2 — Full-Body Exercise Catalog & Plan-Driven Architecture
- Expand the exercise database to **60+ full-body movements** spanning Chest, Back, Shoulders, Arms, Core, Quads, Hamstrings, Glutes, Calves, and Mobility, tagged by equipment and difficulty.
- Add **5 Curated Training Plans** (*V-Taper Recomp*, *Full-Body Foundation*, *Push / Pull / Legs*, *Home Bodyweight Only*, *Strength & Flexibility Hybrid*) with a **Plan Picker & Weekly Schedule** screen.
- Wire **Home** dynamically to the user's selected plan (today's workout, rest-day yoga suggestion, and multi-week completion tracker).
- Add **Search, Multi-Filter Chips** (body region, equipment, difficulty, muscle target), **Bookmarking**, and **Safer Alternative Swaps** tied to user joint sensitivities.
- *Exit Criteria*: Users can pick any plan, browse/search/filter 60+ exercises and yoga flows, swap movements for joint safety, and complete full multi-week schedules.

### Phase 3 — Pluggable 3D GLB Models & Looping MP4 Video Pipeline
- Integrate **Media3 ExoPlayer** for muted, looping, seamless `.mp4` exercise & yoga videos with local disk caching and playback speed controls (`0.5×`, `0.75×`, `1×` slow-motion form study).
- Integrate **SceneView (Google Filament)** for interactive `.glb` 3D animated exercise models with pinch-to-zoom, 360° orbit camera, auto-play skeletal animations, and reset-camera button.
- Build the unified **MediaResolver** priority chain: `MP4 Video (local or HTTPS) → GLB 3D Model → Interactive Anatomy Heat-Map / Motion Loop`, plus graceful offline error handling.
- Add a clean **Asset Pack Guide / Naming Convention** so you can drop real `.glb` or `.mp4` files into assets (or point to your hosted CDN URLs) to light up specific exercises automatically.
- *Exit Criteria*: Any registered `.mp4` or `.glb` renders smoothly in the detail studio and workout player with zero crashes when assets are missing or offline.

### Phase 4 — Firebase Google Sign-In, Cloud Sync & User Management
- Provision **Firebase Firestore (named DB) + Firebase Auth (Google Sign-In)** using AI Studio's setup flow and debug keystore SHA-1 / SHA-256 verification.
- Implement **Jetpack Credential Manager (`GetSignInWithGoogleOption`)** with automatic silent startup sign-in (`GetGoogleIdOption`), explicit Google Sign-In button, safe `NonCancellable` sign-out, and UID-keyed ViewModel scoping.
- Author **`firebase-blueprint.json`** and hardened zero-trust **`firestore.rules`** enforcing per-user isolation on `/users/{uid}/...`, validate rules locally with `firestore.test.js` on the Firestore emulator, and deploy rules.
- Migrate user profile, active plan, injury sensitivities, workout/yoga session logs, weight history, and custom routines to Firestore with one-time migration of existing local progress and full **Profile Management** (edit stats, manage sensitivities, switch/export/delete account data).
- *Exit Criteria*: Signing in syncs workouts, yoga flows, active plan, measurements, and preferences seamlessly across devices with strict zero-trust security verified by emulator tests.

### Phase 5 — Scale, Polish, Personalization & Release Readiness
- Add **Custom Workout & Yoga Flow Builder** so users can assemble and save their own routines.
- Add **Personal Records (PR) & Progressive Overload Suggestions** (auto-suggests rep/weight progression based on recent session logs).
- Add **Smart Rest-Day Reminders** and refined **Tablet / Foldable Canonical Layouts** (side-by-side catalog + live 3D/anatomy inspector on wide screens).
- Profile memory/FPS for SceneView + ExoPlayer disposal, run full accessibility audit (`48dp` targets, TalkBack labels, font scaling), and verify clean production build.
