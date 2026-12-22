# Doodle Splash — Kids Drawing Game (Android)

A cheerful, tactile, zero-dependency native Android drawing game built for kids with pure Java and the Android SDK (`minSdk 24`, `targetSdk 35`).

## Features
- **Free Draw** — Blank sketchbook for open-ended creativity.
- **Coloring Fun** — 6 vector coloring pages (*Rocket, Dino, House, Fish, Cat, Butterfly*) rendered freshly on top with high-contrast outlines (black with a subtle white halo on light paper; white on Night) so lines stay sharp over any color and guide flood-fill cleanly.
- **Trace & Learn** — 8 dotted tracing challenges (*Star, Heart, Triangle, Letter A, Letter B, Number 1, Number 2, Number 3*) with live percentage tracking, glowing checkpoints, confetti bursts, and earned stars.
- **My Gallery** — Save drawings internally (re-open to keep painting or delete) and export PNGs to `Pictures/DoodleSplash` via scoped `MediaStore`.
- **7 Playful Tools** — Crayon, Rainbow Magic, Neon Glow (works on both light paper and Night chalkboard without auto-switching backgrounds), Sparkle/Glitter, Paint Bucket (BFS scanline flood-fill respecting coloring outlines), Eraser, and 10 scalable vector **Stickers** (*Star, Heart, Smile, Sun, Cloud, Flower, Paw, Butterfly, Crown, Rocket*).
- **Symmetry / Kaleidoscope Mode** — Toggle between `1×`, `2× Mirror`, and `4× Magic` drawing.
- **Paper Backgrounds** — White Paper, Cream Sketchpad (with subtle polka dots), Sky Pastel, and Night Chalkboard, accessible from an always-visible **Paper** pill button.
- **Android 15+ Edge-to-Edge Safe** — Proper `WindowInsets` padding and light system bar icons across all screens so the status bar, notch, and bottom navigation bar never overlap controls.
- **Undo / Redo**, **Clear Confirmation**, **12-color palette**, **3 brush sizes**, **Confetti celebrations**, and **synthesized PCM sound effects** with mute toggle.

## Project Structure
```text
DoodleSplash/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/doodlesplash/kids/
│       │   ├── MainActivity.java        # Animated home screen & template picker
│       │   ├── DrawingActivity.java     # Studio UI, tools, palette, stickers, trace bar
│       │   ├── GalleryActivity.java     # Local gallery grid
│       │   ├── DrawingView.java         # Custom Canvas engine, brushes, flood fill, undo/redo
│       │   ├── SceneTemplates.java      # 6 coloring pages & 8 trace challenges
│       │   ├── StickerRenderer.java     # 10 vector stickers
│       │   ├── SoundEffects.java        # Zero-asset PCM AudioTrack sound synth
│       │   ├── StorageHelper.java       # Internal gallery, MediaStore export, stars
│       │   ├── ConfettiOverlay.java     # Celebration particles
│       │   └── UiUtils.java             # Chunky toy button drawables & bounce animations
│       └── res/
│           ├── drawable/ic_launcher.xml
│           └── values/{colors,strings,styles}.xml
├── build_apk.sh                         # Offline APK compiler/signer (aapt2 + javac + d8 + apksigner)
└── build/DoodleSplash-debug.apk         # Ready-to-install signed debug APK
```

## Build & Install
### Rebuild offline (no Gradle/Maven download required)
```bash
./build_apk.sh
```
This compiles resources with `aapt2`, compiles Java with `javac --release 11`, converts bytecode with `d8`, aligns with `zipalign`, and signs with `apksigner` into `build/DoodleSplash-debug.apk`.

### Install on an Android device or emulator
```bash
adb install -r build/DoodleSplash-debug.apk
```

### Open in Android Studio
Open the `/home/antigravity/DoodleSplash` directory in Android Studio (`build.gradle` and `settings.gradle` are included with zero third-party dependencies).

## Automated Releases (GitHub Actions)
Pushing to `main` (or manually running the workflow) triggers `.github/workflows/android-release.yml`, which:
1. Sets up JDK 21 and Android SDK API 35 / Build Tools 35.0.0.
2. Runs `./build_apk.sh` to build, align, and sign the APK.
3. Uploads the APK as a workflow artifact (30-day retention).
4. Publishes a new GitHub Release tagged `v<versionName>-build.<run_number>` with the APK and its SHA-256 checksum attached.

> **Optional consistent signing:** Add a `KEYSTORE_BASE64` repository secret (base64-encoded `debug.keystore` using password `android` and alias `androiddebugkey`) so new releases can install directly over previous releases without signature conflicts.
