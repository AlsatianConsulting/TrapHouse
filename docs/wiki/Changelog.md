# Changelog

---

## v1.0.0 — 2026-06-05

First full release.

### New in 1.0

- **Front camera support** — flip between front and back camera on both the Reference Capture and Alignment screens with a single tap
- **Alsatian Consulting design system** — full brand palette (Ember orange family, Warm Ink dark surfaces), Northwest Bold wordmark font, warm-dark color scheme throughout
- **Custom app icon** — full adaptive icon set at all mipmap densities
- **OWASP-compliant security pass** — structured logging replaces `printStackTrace()`, all IO runs on `viewModelScope`, `AndroidViewModel` owns the `SessionRepository`, no unscoped coroutines
- **R8 minification + resource shrinking** enabled for release builds
- **Dead code removed** — no-op `DisposableEffect`, unused `activeUri` variable, redundant `SessionRepository` in `MainActivity`

### Core features (carried from MVP)

- Take or load a reference photo
- Alignment overlay with adjustable opacity (10–90%)
- Tap-to-compare and blink mode (500 ms)
- Save both images to `Pictures/TrapHouse` as a matched pair
- Session management with temp-file cleanup

---

## v0.1.1 — 2026-05-XX (pre-release)

- Save loaded reference URIs across recompositions
- EXIF rotation applied in photo confirm screen
- Image downsampling to cap memory at 2048 px longest side
- Session cleanup on new session start

---

## v0.1.0 — 2026-05-04 (MVP)

- Initial working build
- Reference capture (camera + gallery load)
- Alignment screen with opacity slider
- Comparison screen with before/after toggle and blink mode
- MediaStore save for both images
