# FrameFlow Studio (read before every change)

## Status (v0.1.0)
- Written: app shell, 6-section navigation, home screen, saved theme setting.
- BUILD NOT YET VERIFIED. Not tested on a device.
- No editing tools yet.

## v0.2.0
- Written, not yet built or tested: Video tab (import, preview, trim, export to Movies/FrameFlow, autosaved selection).
- minSdk is now 29. Fixed debug key in app/debug.keystore (testing only, never for release).
- Export stops if the user leaves the Video tab (move to WorkManager/service later).

## Environment
- Developer has an Android phone only, zero budget, specs unknown.
- Claude's container: JDK 21, no Android SDK, no access to Google Maven.
- Build: GitHub Actions (.github/workflows/build.yml). Code on the Go is optional and untested with this project.

## Architecture
Kotlin + Compose, one `app` module split by package (ui, features).
Planned: core/ (Room, storage), engines/ (video, audio, image, animation), integrations/.
Split into Gradle modules when an engine is added. UI never does media processing.

## Dependencies (all free, Apache-2.0; versions pinned for compatibility, not the newest)
AGP 8.7.3, Gradle 8.10.2, Kotlin 2.0.21, Compose BOM 2024.12.01 (Material 3, icons),
Activity Compose 1.9.3, Navigation 2.8.5, Media3 1.5.1 (ExoPlayer, Transformer; not used yet).
minSdk 26, target/compile SDK 35.

## Roadmap
1. Get a green build and install on the phone
2. Project manager (Room) and media import (Storage Access Framework)
3. Video preview, timeline, editing
4. Audio, keyframes, photo, captions, motion graphics
5. Asset library, export, settings, testing, optimisation

## Known issues
- No Gradle wrapper (the workflow installs Gradle itself).
- No custom app icon.
