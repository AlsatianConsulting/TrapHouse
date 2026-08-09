# TRAPHOUSE

<a href="https://play.google.com/store/apps/details?id=dev.alsatianconsulting.traphouse"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="80"></a>

**Before / after photo comparison for Android**

Built by [Alsatian Consulting](https://alsatian.consulting) · v1.0.0 · Apache 2.0

---

## What it does

TRAPHOUSE lets you take a reference photo, then live-preview the same scene through the camera with the reference overlaid at adjustable opacity. Tap the shutter to capture an "after" shot, then compare the two images side-by-side with tap-to-toggle or blink mode.

Designed for trades work, staging, inspections, landscaping, and any context where you need to document change over time.

---

## Screenshots

| Launch | Before | After |
|--------|--------|-------|
| ![Launch screen](screenshots/screen_launch.png) | ![Before](screenshots/before.jpg) | ![After](screenshots/after.jpg) |

*Example: desk hardware comparison captured with TRAPHOUSE on a Pixel 7*

---

## Features

- **Reference capture** — Take a photo with the camera or load one from your gallery
- **Front / back camera toggle** — Flip between cameras on both the reference capture and alignment screens
- **Alignment overlay** — Live viewfinder with the reference image ghosted over it at adjustable opacity (10–90%), so you can perfectly match your framing
- **Tap-to-compare** — Full-screen display that toggles between BEFORE and AFTER on tap, labeled with an orange badge
- **Blink mode** — Rapid 500 ms alternation to reveal subtle differences at a glance
- **Save to Photos** — Saves both images as a matched pair (`TrapHouse_Before_…` / `TrapHouse_After_…`) into `Pictures/TrapHouse` on the device
- **Session management** — "New Comparison Set" resets state and clears temp files with no disk residue

---

## How to use

1. **Open the app.** Grant camera permission when prompted.
2. **Take or load a reference photo.**
   - Tap **Take Reference Photo** to open the live viewfinder. Tap the shutter; review and confirm (or retake). Tap the flip icon to switch cameras.
   - Tap **Load Reference Photo** to pick an existing image from your gallery.
3. **Align your shot.** The Alignment screen shows the live camera feed with your reference overlaid. Drag the **Overlay** slider to set opacity. Tap the flip icon (↻) to switch between front and back camera. Frame your shot to match the reference, then tap the shutter.
4. **Compare.** The Comparison screen shows BEFORE and AFTER full-screen. Tap anywhere to toggle. Use **Blink** for rapid alternation. Use **Before** / **After** buttons to jump directly.
5. **Save or continue.**
   - Tap **Save** to write both images to `Pictures/TrapHouse`.
   - Tap **Retake** or **New Ref** to go back and reshoot.
   - Tap **New Comparison Set** to start a fresh session.

---

## Build

### Requirements

- Android Studio Narwhal or later
- Android SDK 36, JDK 17+
- Device or emulator running Android 8.0 (API 26) or higher

### Debug build

```bash
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/*.apk
```

### Signed release build

1. Create `keystore.properties` in the project root (never committed — already in `.gitignore`):

   ```properties
   storeFile=/absolute/path/to/your.jks
   storePassword=<password>
   keyAlias=traphouse
   keyPassword=<password>
   ```

2. Build:

   ```bash
   ./gradlew assembleRelease   # APK
   ./gradlew bundleRelease     # AAB for Play Store
   ```

---

## Tech stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 2.3.0 |
| UI | Jetpack Compose · Material 3 · BOM 2025.11.01 |
| Camera | CameraX 1.5.2 (Camera2 backend) |
| Architecture | Single-activity · AndroidViewModel · StateFlow |
| Image I/O | BitmapFactory with EXIF-aware rotation + downsampling |
| Persistence | Internal session files + MediaStore gallery writes |
| Build | Gradle 9.5 · AGP 8.13 · R8 minification + resource shrinking |
| Min SDK | 26 (Android 8.0 Oreo) |
| Target SDK | 36 (Android 16) |

---

## Project structure

```
app/src/main/java/dev/alsatianconsulting/traphouse/
├── MainActivity.kt                  Single activity, screen router
├── camera/
│   └── CameraHelper.kt             CameraX lifecycle wrapper
├── data/
│   └── SessionRepository.kt        Session file I/O, MediaStore gallery writes
├── ui/
│   ├── screens/
│   │   ├── LaunchScreen.kt
│   │   ├── ReferenceCaptureScreen.kt
│   │   ├── AlignmentScreen.kt      Overlay viewfinder + bitmap utilities
│   │   └── ComparisonScreen.kt
│   └── theme/
│       ├── Color.kt                Alsatian Consulting brand palette
│       ├── Theme.kt
│       └── Type.kt                 Northwest Bold display font
└── viewmodel/
    └── TrapHouseViewModel.kt       All UI state, session lifecycle
```

---

## Permissions

| Permission | Purpose |
|-----------|---------|
| `CAMERA` | Live preview and photo capture |
| `WRITE_EXTERNAL_STORAGE` (API ≤ 28 only) | MediaStore gallery writes on older devices |

The Android Photo Picker (load from gallery) requires no additional permissions on API 33+.

---

## License

Apache License 2.0 — see [LICENSE](LICENSE)

© 2026 Alsatian Consulting
