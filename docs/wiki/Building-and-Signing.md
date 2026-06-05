# Building and Signing

---

## Requirements

- **Android Studio Narwhal** (or later), or the Android command-line tools
- **JDK 17+** (JDK 11 minimum, 17 recommended)
- **Android SDK 36** (compile and target)
- **Min device/emulator:** Android 8.0 (API 26)

---

## Debug build

Clone and build:

```bash
git clone git@github.com:AlsatianConsulting/traphouse-dev.git
cd traphouse-dev
./gradlew assembleDebug
```

Install on a connected device:

```bash
adb install -r app/build/outputs/apk/debug/TrapHouse-debug-*.apk
```

Or use Gradle directly:

```bash
./gradlew installDebug
```

---

## Release build (signed)

### 1. Create a keystore

If you do not already have a release keystore:

```bash
keytool -genkeypair \
  -keystore ~/.android/traphouse-release.jks \
  -alias traphouse \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=Your Name, O=Your Org, C=US"
```

Store the keystore file and passwords somewhere secure (password manager, secrets vault). **Never commit the keystore or passwords to git.**

### 2. Create `keystore.properties`

Create this file in the project root (it is already in `.gitignore`):

```properties
storeFile=/absolute/path/to/traphouse-release.jks
storePassword=your-store-password
keyAlias=traphouse
keyPassword=your-key-password
```

> For PKCS12 keystores (default in modern JDKs), `keyPassword` must equal `storePassword`.

### 3. Build

```bash
# Signed APK (direct install / sideload)
./gradlew assembleRelease

# Signed AAB (Google Play Store submission)
./gradlew bundleRelease
```

Output locations:
- `app/build/outputs/apk/release/TrapHouse-release-<version>-<timestamp>.apk`
- `app/build/outputs/bundle/release/TrapHouse-release-<version>-<timestamp>.aab`

### 4. Verify the APK signature

```bash
APKSIGNER=$(find ~/Library/Android/sdk/build-tools -name "apksigner" | sort -r | head -1)
"$APKSIGNER" verify --verbose app/build/outputs/apk/release/TrapHouse-release-*.apk
```

You should see `Verified using v2 scheme (APK Signature Scheme v2): true`.

---

## Installing the release APK on a device

```bash
adb install app/build/outputs/apk/release/TrapHouse-release-*.apk
```

If a debug version is already installed, uninstall it first (the signing certificates differ):

```bash
adb uninstall dev.alsatianconsulting.traphouse
adb install app/build/outputs/apk/release/TrapHouse-release-*.apk
```

---

## Version numbering

| Field | Location | v1.0.0 value |
|-------|----------|-------------|
| `versionCode` | `app/build.gradle.kts` | `1` |
| `versionName` | `app/build.gradle.kts` | `"1.0.0"` |

`versionCode` must increment by at least 1 for every Play Store submission. `versionName` is the human-readable string shown in the app and release notes.

---

## ProGuard / R8 rules

Release builds enable:
- `isMinifyEnabled = true` — R8 code shrinking and obfuscation
- `isShrinkResources = true` — unused resources stripped (including the bulk of `material-icons-extended`)

Custom rules in `app/proguard-rules.pro`:

```
# Preserve stack traces
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# CameraX uses reflection for Camera2 implementation
-keep class androidx.camera.** { *; }

# Compose runtime requires lambdas for recomposition
-keep class androidx.compose.runtime.** { *; }
```
