# FormFit — Play Store Asset Manifest

- **Total visual assets:** 21 opaque 32-bit PNG files (`%[opaque] = true` verified on every image)
- **Total size:** 5.15 MB (5270.2 KB)
- **Transparency:** None (`alpha = 255` across every pixel — compliant with Google Play Console icon & feature graphic specs)
- **Capture note:** No Android emulator is available in the cloud build container; screenshots are crisp static renders faithfully matching FormFit's Jetpack Compose UI, color tokens, bundled drawables, and skeletal pose geometry.

| File | Dimensions | Size | Format | Play Store Slot |
| --- | --- | --- | --- | --- |
| `icon_512.png` | `512×512` | 120.2 KB | PNG32 (srgba, opaque) | Play Store main app icon (opaque 512×512 PNG32) |
| `icon_192.png` | `192×192` | 22.9 KB | PNG32 (srgba, opaque) | Launcher preview / xxxhdpi (192×192 PNG32) |
| `icon_144.png` | `144×144` | 14.3 KB | PNG32 (srgba, opaque) | Launcher preview / xxhdpi (144×144 PNG32) |
| `icon_96.png` | `96×96` | 6.6 KB | PNG32 (srgba, opaque) | Launcher preview / xhdpi (96×96 PNG32) |
| `icon_72.png` | `72×72` | 4.0 KB | PNG32 (srgba, opaque) | Launcher preview / hdpi (72×72 PNG32) |
| `icon_48.png` | `48×48` | 2.1 KB | PNG32 (srgba, opaque) | Launcher preview / mdpi (48×48 PNG32) |
| `feature_graphic_1024x500.png` | `1024×500` | 143.5 KB | PNG32 (srgba, opaque) | Play Store feature graphic (opaque 1024×500 PNG32) |
| `screenshot_1.png` | `1080×2400` | 1161.1 KB | PNG32 (srgba, opaque) | Phone screenshot 1 — Onboarding slide 1 (Welcome to FormFit) |
| `screenshot_2.png` | `1080×2400` | 548.5 KB | PNG32 (srgba, opaque) | Phone screenshot 2 — Home screen (weekly ring, streak, Today's plan) |
| `screenshot_3.png` | `1080×2400` | 194.2 KB | PNG32 (srgba, opaque) | Phone screenshot 3 — Exercise detail (Pull-ups live pose mid-frame) |
| `screenshot_4.png` | `1080×2400` | 191.4 KB | PNG32 (srgba, opaque) | Phone screenshot 4 — Exercise detail (Tempo chips, Loop, Muscle focus, Voice) |
| `screenshot_5.png` | `1080×2400` | 175.7 KB | PNG32 (srgba, opaque) | Phone screenshot 5 — Workout player (mid-set rep halo) |
| `screenshot_6.png` | `1080×2400` | 194.8 KB | PNG32 (srgba, opaque) | Phone screenshot 6 — Workout player (rest timer countdown) |
| `screenshot_7.png` | `1080×2400` | 179.7 KB | PNG32 (srgba, opaque) | Phone screenshot 7 — Progress screen (charts & V-taper ratio slider) |
| `screenshot_8.png` | `1080×2400` | 195.7 KB | PNG32 (srgba, opaque) | Phone screenshot 8 — Settings (theme, units, joint sensitivities, reset) |
| `tablet_7inch_1.png` | `1200×1920` | 492.8 KB | PNG32 (srgba, opaque) | 7-inch tablet screenshot 1 — Home screen (adaptive rail layout) |
| `tablet_7inch_2.png` | `1200×1920` | 195.9 KB | PNG32 (srgba, opaque) | 7-inch tablet screenshot 2 — Exercise detail (Pull-ups split view) |
| `tablet_7inch_3.png` | `1200×1920` | 154.6 KB | PNG32 (srgba, opaque) | 7-inch tablet screenshot 3 — Progress screen (charts & V-taper) |
| `tablet_10inch_1.png` | `1600×2560` | 797.0 KB | PNG32 (srgba, opaque) | 10-inch tablet screenshot 1 — Home screen (adaptive rail layout) |
| `tablet_10inch_2.png` | `1600×2560` | 263.6 KB | PNG32 (srgba, opaque) | 10-inch tablet screenshot 2 — Exercise detail (Pull-ups split view) |
| `tablet_10inch_3.png` | `1600×2560` | 211.4 KB | PNG32 (srgba, opaque) | 10-inch tablet screenshot 3 — Progress screen (charts & V-taper) |

## Accompanying Store Documentation

| File | Purpose |
| --- | --- |
| `store_assets/listing.md` | App Name (27/30), Short Description (62/80), Full Description (2,050/4,000), 5 Feature Bullets (52–58 chars each), Category, Tags, Contact, Rating, Target Audience |
| `store_assets/privacy_policy.md` | Honest 8-section privacy policy covering local Room/DataStore + optional Firebase Firestore / Google Sign-In |
| `store_assets/data_safety_form.md` | Exact Play Console Data Safety questionnaire answers |
| `store_assets/pre_submission_checklist.md` | 20-point pre-submission verification checklist |
