# Screens Reference

TRAPHOUSE has four screens managed by a single `AppScreen` enum in the ViewModel. Navigation is controlled by state — there are no back-stack fragments or Navigation Compose routes.

---

## Launch screen (`LaunchScreen.kt`)

**State:** `AppScreen.LAUNCH`

The home screen. Shown on first launch and after "New Comparison Set."

| Element | Description |
|---------|-------------|
| TRAPHOUSE wordmark | Brand display type (Northwest Bold, orange) |
| Subtitle | "Before / after photo comparison" |
| **Take Reference Photo** (primary button) | Checks for camera permission; opens Reference Capture if granted, requests permission otherwise |
| **Load Reference Photo** (outlined button) | Opens the Android system photo picker (no permission needed on API 33+) |
| **Save captured reference to Photos** toggle | Persists across sessions via ViewModel state |

---

## Reference Capture screen (`ReferenceCaptureScreen.kt`)

**State:** `AppScreen.REFERENCE_CAPTURE`

Full-screen camera viewfinder for capturing the reference photo.

| Element | Description |
|---------|-------------|
| Back arrow (top-left) | Returns to Launch screen |
| "Take Reference Photo" label (top-center) | Fixed title |
| Flip camera icon (top-right) | Switches between `DEFAULT_FRONT_CAMERA` and `DEFAULT_BACK_CAMERA`; camera restarts immediately |
| Live preview | Full-screen `PreviewView` via `AndroidView` |
| Shutter button (bottom-center) | Circular white button; shows a progress indicator while capturing |

After capture, the **Photo Confirm** sub-screen appears (inline, same composable):

| Element | Description |
|---------|-------------|
| Full-screen preview | Shows the captured photo with EXIF rotation applied |
| **Retake** | Deletes the captured file, returns to viewfinder |
| **Use Photo** | Calls `confirmReferencePhoto(file)` on the ViewModel; advances to Alignment |

---

## Alignment screen (`AlignmentScreen.kt`)

**State:** `AppScreen.ALIGNMENT`

Live camera feed with the reference image as a ghost overlay.

| Element | Description |
|---------|-------------|
| Live preview (background) | Full-screen `PreviewView` |
| Reference overlay | Reference image drawn at `overlayOpacity` alpha via `Modifier.alpha(...)` |
| **Overlay** label + slider (top) | Adjusts opacity from 0.1 to 0.9 |
| Flip icon (top-right, in slider row) | Switches cameras; same behavior as Reference Capture |
| Shutter button (bottom-center) | Captures the comparison photo |
| "Capture Comparison" label | Below shutter button |
| **Re-take Reference** (bottom-left) | `↺` icon + label; navigates to `REFERENCE_CAPTURE` |
| **Change Reference** (bottom-right) | `↺` icon + label; navigates to `LAUNCH` |

The reference image is decoded asynchronously via `produceState` with downsampling (max 2048 px) and EXIF rotation applied.

---

## Comparison screen (`ComparisonScreen.kt`)

**State:** `AppScreen.COMPARISON`

Full-screen before/after viewer.

| Element | Description |
|---------|-------------|
| Active image (full-screen) | Shows either reference (before) or comparison (after) bitmap |
| BEFORE / AFTER badge (top-left) | Colored pill label; orange = BEFORE, amber = AFTER |
| "Tap to toggle" hint (top-right) | Hidden during blink mode |
| Tap gesture (whole screen) | Toggles between BEFORE and AFTER when blink mode is off |

**Bottom control panel** (semi-transparent overlay):

Row 1:
| Button | Active color | Effect |
|--------|-------------|--------|
| **Before** | Primary (orange) | Forces BEFORE image |
| **After** | Secondary (amber) | Forces AFTER image |
| **Blink** / **Stop** | Error red when active | Toggles 500 ms blink loop |

Row 2:
| Button | Effect |
|--------|--------|
| **New Ref** | Navigate to `REFERENCE_CAPTURE` |
| **Retake** | Navigate to `ALIGNMENT` |
| **Save** | Writes both images to `Pictures/TrapHouse` via MediaStore |

Row 3:
| Button | Effect |
|--------|--------|
| **New Comparison Set** | Clears session, resets state, navigate to `LAUNCH` |

---

## Camera permission denied screen

Shown inline when the app needs camera access but the user has denied or not yet granted it.

| Element | Description |
|---------|-------------|
| "Camera permission required" text | Centered |
| **Grant permission** button | Re-fires the `RequestPermission` launcher |
