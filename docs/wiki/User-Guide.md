# User Guide

This guide walks through the complete workflow from first launch to saving a comparison set.

---

## First launch

The first time you open TRAPHOUSE, Android will ask for **camera permission**. Tap **Allow** — the app cannot function without it.

If you deny the permission, a prompt appears on the camera screens with a button to request it again.

---

## Step 1: Start a session

The **Launch screen** offers two ways to begin:

| Option | When to use |
|--------|------------|
| **Take Reference Photo** | You are on-site and want to capture the "before" state fresh |
| **Load Reference Photo** | You already have a "before" photo in your gallery |

There is also a toggle: **Save captured reference to Photos**. When enabled, every reference photo you take with the camera is automatically copied to your device gallery (`Pictures/TrapHouse`) in addition to being used in-session. This is off by default.

---

## Step 2: Take or load the reference

### Taking a reference photo

The **Reference Capture screen** opens the full camera viewfinder.

- Tap the **flip icon** (top-right corner) to switch between back and front camera.
- Tap the **shutter button** (large white circle at the bottom) to capture.
- A confirmation screen appears showing the captured image. Tap:
  - **Use Photo** — accepts the photo and advances to alignment.
  - **Retake** — discards the photo and returns to the viewfinder.

### Loading from gallery

The system photo picker opens. Select any photo. TRAPHOUSE copies it into the session directory and advances directly to the Alignment screen.

---

## Step 3: Align your shot

The **Alignment screen** shows the live camera feed with your reference image overlaid as a ghost.

**Controls:**

| Control | Location | Function |
|---------|----------|----------|
| Overlay slider | Top bar | Adjusts reference opacity (10% to 90%) |
| Flip icon (↻) | Top-right of slider row | Switches front / back camera |
| Shutter button | Bottom center | Captures the comparison photo |
| Re-take Reference | Bottom-left | Goes back to the Reference Capture screen |
| Change Reference | Bottom-right | Returns to the Launch screen to pick a different reference |

**Tips:**
- Lower the opacity when you need to see the live scene clearly; raise it when you need to line up specific details.
- Take your time matching framing, angle, and distance before tapping the shutter.
- Front camera is useful for self-portraits or situations where you need to see your own face in frame.

---

## Step 4: Compare

The **Comparison screen** shows your before and after photos full-screen.

### Navigation

| Action | Effect |
|--------|--------|
| Tap anywhere on the image | Toggle between BEFORE and AFTER |
| Tap **Before** button | Jump directly to the reference (before) image |
| Tap **After** button | Jump directly to the comparison (after) image |
| Tap **Blink** | Start rapid 500 ms alternation between the two images |
| Tap **Stop** (while blinking) | Stop blink mode |

The current image is labeled with a colored badge in the top-left corner:
- **BEFORE** — orange badge
- **AFTER** — amber badge

### Bottom row controls

| Button | Function |
|--------|---------|
| **New Ref** | Go back to the Reference Capture screen (keeps comparison) |
| **Retake** | Go back to the Alignment screen to reshoot the comparison |
| **Save** | Save both images to `Pictures/TrapHouse` on the device |
| **New Comparison Set** | Clear everything and return to the Launch screen |

---

## Saving your work

Tap **Save** from the Comparison screen. Both images are written to the device gallery:

- `Pictures/TrapHouse/TrapHouse_Before_YYYYMMDD_HHmmss.jpg`
- `Pictures/TrapHouse/TrapHouse_After_YYYYMMDD_HHmmss.jpg`

A confirmation snackbar appears at the top of the screen.

> **Note:** If you loaded the reference from your gallery (rather than capturing it), the Save button will show "Cannot save loaded reference." The loaded reference is not re-saved to avoid duplicates; only freshly captured sessions can be saved as a matched pair.

---

## Starting over

Tap **New Comparison Set** from the Comparison screen. This:

1. Clears all session image files from internal storage.
2. Resets all UI state (opacity, blink mode, camera selection).
3. Returns to the Launch screen ready for a new session.

Camera selection (front/back) resets to back camera at the start of each new session.
