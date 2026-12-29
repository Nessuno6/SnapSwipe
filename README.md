# SnapSwipe

A super lightweight, Tinder-style screenshot cleaner for Android built with Jetpack Compose and the Samsung One UI 9 design system.

## Features
- **Swipe Left → Queue for Trash**: Toss screenshots into a session trash pile with instant Undo support.
- **Swipe Right → Keep**: Keep the screenshot as-is and move smoothly to the next one.
- **Batch Trash Confirmation**: Review everything in your trash pile (tap any tile to restore) and move them safely to Android's system Trash in one tap (`MediaStore.createTrashRequest`), showing total MB freed.
- **Tap to Inspect**: Full-screen pinch-to-zoom & double-tap preview with date, file size, and resolution.
- **Lightweight & Offline**: Zero ads, zero analytics, zero cloud uploads — everything runs locally on-device.
- **In-App Auto-Updater**: Checks GitHub Releases every 24 hours via `WorkManager` (plus manual check in Settings) and installs APK updates directly in-app.

## Build
```bash
./gradlew assembleRelease
```

## License
MIT
