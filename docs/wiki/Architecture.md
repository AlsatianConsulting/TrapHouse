# Architecture

TRAPHOUSE is a single-activity Android app built with Jetpack Compose and a unidirectional data flow pattern.

---

## High-level overview

```
MainActivity
    └── TrapHouseApp (Composable)
            ├── reads: TrapHouseUiState (StateFlow)
            └── writes: TrapHouseViewModel methods
                    ├── ReferenceCaptureScreen
                    ├── AlignmentScreen
                    ├── ComparisonScreen
                    └── LaunchScreen
```

There is no Compose Navigation or fragment back-stack. Screen routing is handled by a `when(uiState.currentScreen)` block inside `TrapHouseApp`. All navigation is driven by ViewModel state mutations.

---

## TrapHouseUiState

All app state lives in a single data class:

```kotlin
data class TrapHouseUiState(
    val currentScreen: AppScreen = AppScreen.LAUNCH,
    val referenceImageUri: Uri? = null,
    val comparisonImageUri: Uri? = null,
    val saveReferenceToPhotos: Boolean = false,
    val overlayOpacity: Float = 0.4f,
    val showBeforeImage: Boolean = true,
    val blinkModeEnabled: Boolean = false,
    val useFrontCamera: Boolean = false,
)
```

`TrapHouseViewModel` exposes this as `StateFlow<TrapHouseUiState>`. Composables collect it with `collectAsState()`. Every user action maps to one ViewModel method that calls `_uiState.update { ... }`.

---

## ViewModel

`TrapHouseViewModel` extends `AndroidViewModel` (not plain `ViewModel`) because it needs an `Application` context to construct `SessionRepository`. All IO work runs on `viewModelScope.launch(Dispatchers.IO)`.

Key methods:

| Method | Purpose |
|--------|---------|
| `navigateTo(screen)` | Pure screen navigation |
| `loadReferenceFromUri(uri)` | Copies a content URI to internal storage on IO thread, then sets reference |
| `confirmReferencePhoto(file)` | Optionally saves to gallery on IO, sets reference URI |
| `setComparisonImage(uri)` | Sets comparison URI, advances to COMPARISON screen |
| `toggleCamera()` | Flips `useFrontCamera`; camera screens react via LaunchedEffect |
| `startNewSession()` | Clears session files on IO, resets state |

---

## Camera layer (`CameraHelper`)

`CameraHelper` wraps CameraX into a simple two-method API:

```kotlin
fun startCamera(cameraSelector: CameraSelector = DEFAULT_BACK_CAMERA, onReady: () -> Unit = {})
fun capturePhoto(outputFile: File, executor: Executor, onSuccess: (File) -> Unit, onError: (Exception) -> Unit)
```

`startCamera` calls `unbindAll()` before rebinding, so it is safe to call multiple times (e.g., on camera flip). The camera lifecycle is bound to the `LifecycleOwner` passed at construction — CameraX handles unbinding automatically when the lifecycle is destroyed.

### Camera flip flow

1. User taps the flip icon → `viewModel.toggleCamera()` → `useFrontCamera` flips in state.
2. The camera screen recomposes; `cameraSelector` val is recomputed.
3. `LaunchedEffect(useFrontCamera, cameraHelper)` fires → calls `cameraHelper.startCamera(newSelector)`.
4. CameraX unbinds the old camera, binds the new one.

---

## Data layer (`SessionRepository`)

`SessionRepository` handles all file operations:

| Method | Description |
|--------|-------------|
| `createImageFile(prefix)` | Creates a timestamped `.jpg` in `filesDir/session/` |
| `copyUriToSessionFile(uri, prefix)` | Copies a content URI into the session directory |
| `saveToGallery(file, displayName)` | Writes to MediaStore via `Pictures/TrapHouse`, handles IS_PENDING on API 29+ |
| `saveComparisonSet(ref, comp)` | Calls `saveToGallery` for both files |
| `clearSession()` | Deletes all files in the session directory |

Session files are private to the app (`Context.filesDir`). They are never visible in the gallery unless explicitly saved via `saveToGallery`.

---

## Image loading

Reference and comparison bitmaps are loaded with `produceState`, which runs the decode on a coroutine and delivers the result to the composable without blocking the main thread.

Decoding pipeline (`loadBitmapFromUri`):
1. **Bounds decode** — reads image dimensions without allocating pixels (`inJustDecodeBounds = true`)
2. **Downsampling** — computes `inSampleSize` to cap the longest dimension at 2048 px
3. **Full decode** — allocates the downsampled bitmap
4. **EXIF rotation** — reads orientation from EXIF metadata and applies a `Matrix` transform

This keeps memory use bounded regardless of input resolution.

---

## Theme

The app uses the Alsatian Consulting brand system:

| Token | Hex | Role |
|-------|-----|------|
| `EmberPrimary` | `#E87722` | Primary actions, BEFORE label |
| `EmberHover` | `#F1914B` | Tertiary |
| `EmberPressed` | `#B85510` | "New Comparison Set" button container |
| `EmberSoft` | `#FFB16B` | Secondary, AFTER label |
| `WarmInk900` | `#1A120C` | App background |
| `WarmInk800` | `#23170F` | Surface |
| `WarmInk600` | `#3A2A1E` | Surface variant |
| `WarmCream100` | `#F6EDE5` | Primary text |
| `WarmCreamMute` | `#BBAEA4` | Muted / secondary text |
| `BrandError` | `#DC2626` | Error, Stop/Blink button active state |

Display type uses **Northwest Bold** (`R.font.northwest_bold`), Alsatian Consulting's product wordmark font.

---

## Security notes

- No network calls. No analytics. No third-party SDKs beyond AndroidX.
- Session images are stored in `Context.filesDir` — private to the app, inaccessible to other apps without root.
- Release builds use R8 minification and resource shrinking.
- Signing key is stored outside the repository; `keystore.properties` is gitignored.
- All error paths use structured logging (`Log.e` / `Log.w`) rather than `printStackTrace()`.
