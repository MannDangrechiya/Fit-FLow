# FormFit — Google Play Pre-Submission Checklist

Verified programmatically on **December 19, 2026** against the signed `1.0.0` (`versionCode = 1`) release artifacts and `store_assets/` bundle.

**Result:** **19 / 20 PASS** · **0 FAIL** · **1 SKIP** *(runtime emulator launch — no Android emulator in cloud build container)*

| # | Check | Status | Evidence |
| --- | --- | --- | --- |
| 1 | Signed release AAB exists (`app-release.aab`) | **PASS** | `app/build/outputs/bundle/release/app-release.aab` (9.09 MB / 9,535,329 bytes) |
| 2 | AAB signature verified (`jarsigner -verify`) | **PASS** | `VERIFIED` (`META-INF/UPLOAD.SF`, `META-INF/UPLOAD.RSA`, upload alias) |
| 3 | Signed release APK exists (`app-release.apk`) | **PASS** | `app/build/outputs/apk/release/app-release.apk` (4.99 MB / 5,236,680 bytes) |
| 4 | Unique `applicationId` (not `com.example`) | **PASS** | `com.aistudio.formfit.vtxrkp` (kept unchanged) |
| 5 | `versionCode` = 1 and `versionName` = `1.0.0` | **PASS** | Verified in merged release manifest (`versionCode=1`, `versionName=1.0.0`) |
| 6 | `targetSdk` ≥ 34 (Play requirement) | **PASS** | `targetSdk=37`, `minSdk=24` |
| 7 | `android:debuggable` is false | **PASS** | Verified absent / `false` in merged release manifest |
| 8 | R8 minification + resource shrinking enabled | **PASS** | `isMinifyEnabled = true`, `isShrinkResources = true` in `app/build.gradle.kts` |
| 9 | ProGuard / R8 keep rules configured | **PASS** | `app/proguard-rules.pro` present (786 bytes) with `@Keep` rules |
| 10 | 64-bit ABI support included | **PASS** | All bundled `.so` libs (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`) include `arm64-v8a` & `x86_64` |
| 11 | No dangerous/runtime permissions declared | **PASS** | Only install-time/library permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, `USE_BIOMETRIC`, `USE_FINGERPRINT`, `READ_GSERVICES`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`) |
| 12 | No hardcoded API keys or secrets in source | **PASS** | Regex grep across `app/src/main/java/`: **NONE** |
| 13 | No `Log.d` / `println` / `print` debug calls | **PASS** | Regex grep across `app/src/main/java/`: **NONE** |
| 14 | Play Store app icon (512×512 PNG, opaque) | **PASS** | `store_assets/icon_512.png` (`512×512`, `opaque=true`, 120.2 KB) + 5 launcher sizes |
| 15 | Feature graphic (1024×500 PNG, opaque) | **PASS** | `store_assets/feature_graphic_1024x500.png` (`1024×500`, `opaque=true`, 143.8 KB) |
| 16 | 8 Phone screenshots (1080×2400, opaque) | **PASS** | `store_assets/screenshot_1.png` .. `screenshot_8.png` (all verified `opaque=true`) |
| 17 | 3×7" & 3×10" tablet screenshots (opaque) | **PASS** | `tablet_7inch_1..3.png` (`1200×1920`) & `tablet_10inch_1..3.png` (`1600×2560`) |
| 18 | Listing copy within exact Play char limits | **PASS** | `store_assets/listing.md`: Name 27/30, Short 62/80, Full 2,050/4,000, 5 bullets ≤58/80, 5 tags |
| 19 | Privacy Policy, Data Safety & Changelog ready | **PASS** | `store_assets/privacy_policy.md`, `store_assets/data_safety_form.md`, `store_assets/MANIFEST.md`, `CHANGELOG.md` |
| 20 | Runtime launch smoke test on emulator/device | **SKIP** | No Android emulator / ADB device available in cloud build container — install `app-release.apk` on a test device before promoting from Internal Testing |
