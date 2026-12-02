# The Witness Lock Screen

A modern Android lock screen and puzzle companion inspired by Jonathan Blow's video game *The Witness*.

This repository is a complete modernization of the original [TheWitness-LockScreen](https://github.com/aren227/TheWitness-LockScreen) by [aren227](https://github.com/aren227), updated to modern Android development standards.

---

## What's Modernized

- **Modern Android SDK**: Targets Android 14+ (`targetSdk 34`, `minSdk 26` Android 8.0+), fully tested on Google Pixel 8 and Samsung Galaxy Tab S8.
- **Jetpack Compose & Material 3**: UI redesigned with Jetpack Compose, featuring responsive layouts (bottom navigation for phones, adaptive navigation rail for tablets).
- **Kotlin 2.0 & Gradle 9+**: Upgraded build system with a clean multi-module architecture (`:core` pure puzzle engine and `:app` UI/service module) powered by Gradle 9.9.3.
- **Android 14+ Compliance**: Conforms to modern Foreground Service requirements (`specialUse` type) and includes a dedicated `LockscreenActivity` with `setShowWhenLocked(true)` for reliable display over modern keyguards.
- **OpenGL ES 2.0 & Authentic Audio**: Keeps the original GLSL HDR bloom shaders and sound effects from the original game.

---

## Features

- **Free Play**: Solve endlessly generated puzzles categorized by area (Locks, Entry Area, Glass Factory, Quarry, Swamp, Treehouse).
- **The Challenge**: An 11-puzzle timed speedrun with original audio cues and countdown timer.
- **Gallery**: Browse and play 37+ procedural puzzle variants.
- **Lock Screen Companion**: Optional overlay service that presents a puzzle to unlock your device.

---

## Building and Installation

### Build from source
```bash
# Run unit tests
./gradlew test

# Assemble debug APK
./gradlew assembleDebug
```

The compiled APK will be located at `app/build/outputs/apk/debug/app-debug.apk` (and a pre-built copy in `dist/TheWitness-LockScreen-v1.0.0-debug.apk`).

### Install via ADB
```bash
adb install -r dist/TheWitness-LockScreen-v1.0.0-debug.apk
```

---

## Credits

- Based on the video game *The Witness* by Jonathan Blow and Thekla, Inc.
- Original Android project by [aren227](https://github.com/aren227/TheWitness-LockScreen).
