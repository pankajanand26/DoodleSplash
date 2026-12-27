# Doodle Splash — Kids Drawing Game (Android)

A cheerful, tactile, zero-dependency native Android drawing game built for kids with pure Java and the Android SDK (`minSdk 24`, `targetSdk 35`).

## Features
- **Free Draw** — Blank sketchbook for open-ended creativity.
- **Coloring Fun (18 Pages in 4 Theme Packs)** — 18 crisp vector coloring pages organized into **Animals** (*Dino, Fish, Cat, Teddy Bear, Elephant, Lion*), **Space & Rides** (*Rocket, Robot, Sailboat, UFO, Car*), **Treats** (*Cupcake, Ice Cream, Birthday Cake*), and **Home & Festive** (*House, Butterfly, Diya Lamp, Kite*), rendered freshly on top with high-contrast outlines (black with a subtle white halo on light paper; white on Night) so lines stay sharp over any color and guide flood-fill cleanly.
- **Color by Number (6 Pages)** — Leak-proof closed vector regions (*Flower, Rocket, House, Butterfly, Fish, Diya Lamp*) with a matching **1–5 numbered color key**, exact `Region` hit-testing, live match counter, undo/redo, and joyful completion celebration!
- **Trace & Learn (94 Packs)** — Scrollable tabbed picker with **Shapes (6)**, **Uppercase A–Z (26)**, **Lowercase a–z (26)**, **Cursive a–z (26)**, and **0–9 Numbers (10)** — complete with next-dot guidance, per-contour completion verification (`>= 92%` overall & `>= 80%` on every contour), built-in Android `TextToSpeech` voice prompts (tap the title to replay!), and a joyful completion celebration (triple confetti/star/heart cannons, spinning golden sunburst, bouncing star medallion banner, fanfare, and earned ★!).
- **Hidden Picture Scratch Art** — Dark starry scratch coat hiding an animated shimmering rainbow gradient with twinkling stars **and selectable hidden illustrations** (*Rainbow, Dino, Rocket, Butterfly, Elephant, Diya Lamp, Cake*)! Dragging sprays flying metallic foil flakes & rainbow sparkle particles (with **Scratch**, **Star Cut**, and **Stickers** tools), gentle twinkle chimes, a live **reveal progress bar** (celebrating at 50% and 80%!), 4 foil themes (**Classic, Pastel, Aurora, Silver**), and a golden sparkle curtain wipe on **Re-coat**!
- **My Gallery** — Save drawings internally (re-open to keep painting or delete) and export PNGs to `Pictures/DoodleSplash` via scoped `MediaStore`.
- **9 Playful Tools** — Crayon, Rainbow Magic, Neon Glow (works on both light paper and Night chalkboard without auto-switching backgrounds), Sparkle/Glitter, **Pattern Roller** (evenly spaced trails of *Stars, Hearts, Flowers, Paws, Bubbles, Diamonds, Rainbows, Leaves* in any color & symmetry), **Fireworks Brush** (live blooming multi-ring starburst explosions + glowing permanent marks), Paint Bucket (BFS scanline flood-fill respecting coloring outlines), Eraser, and **24 scalable vector Stickers** (*Star, Heart, Smile, Sun, Cloud, Flower, Paw, Butterfly, Crown, Rocket, Rainbow, Moon, Ice Cream, Cupcake, Balloon, Donut, Music, Diamond, Umbrella, Car, Teddy, Ladybug, Diya, Frog*).
- **Symmetry & 6× / 8× Rangoli Mode** — Toggle between `1×`, `2× Mirror`, `4× Magic`, **`6× Rangoli`** (60° lotus), and **`8× Rangoli`** (45° mandala) radial symmetry (with a quick-launch home card chooser and delicate radial guide lines — works with Roller, Fireworks & Scratch Art too!).
- **Paper Backgrounds** — White Paper, Cream Sketchpad (with subtle polka dots), Sky Pastel, and Night Chalkboard, accessible from an always-visible **Paper** pill button.
- **Android 15+ Edge-to-Edge Safe** — Proper `WindowInsets` padding and light system bar icons across all screens so the status bar, notch, and bottom navigation bar never overlap controls.
- **Undo / Redo**, **Clear / Re-coat Confirmation**, **12-color palette**, **3 brush sizes**, **Confetti celebrations**, and **synthesized PCM sound effects** with mute toggle.

## Project Structure
```text
DoodleSplash/
├── .github/workflows/android-release.yml # Automated APK build & GitHub Release workflow
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/doodlesplash/kids/
│       │   ├── MainActivity.java        # Animated home screen, CBN banner & tabbed pickers
│       │   ├── DrawingActivity.java     # Studio UI, tools, roller/sticker strips, CBN keys, TTS
│       │   ├── GalleryActivity.java     # Local gallery grid
│       │   ├── DrawingView.java         # Canvas engine, Roller, Fireworks, CBN, Scratch Art, Rangoli
│       │   ├── SceneTemplates.java      # 18 coloring pages, hidden scratch art & trace guide rendering
│       │   ├── ColoringPacks.java       # 4 themed pack categories for Coloring Fun
│       │   ├── ColorByNumberPages.java  # 6 closed-Region Color by Number pages & 1-5 key
│       │   ├── TraceCatalog.java        # 94 trace vectors (Shapes, A-Z, a-z, Cursive, 0-9)
│       │   ├── VoiceHelper.java         # Android TextToSpeech voice prompt wrapper
│       │   ├── StickerRenderer.java     # 24 vector stickers
│       │   ├── SoundEffects.java        # Zero-asset PCM AudioTrack sound synth
│       │   ├── StorageHelper.java       # Internal gallery, MediaStore export, stars
│       │   ├── ConfettiOverlay.java     # Triple-cannon confetti, sunburst & star medallion animation
│       │   └── UiUtils.java             # Toy button drawables, bounce animations, WindowInsets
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
