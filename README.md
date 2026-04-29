# Quick Utils

Quick Utils is a handy Android utility application built with Jetpack Compose. It provides a collection of small, useful tools to simplify common tasks for Android power users and developers.

## Features

- **Network Ping Test**: 
  - Real-time ping testing with live feedback.
  - Configurable number of ping requests.
  - Detailed statistics (Min/Max/Avg RTT).
- **Phone Info Shortcut**: Quick access to hidden Android radio and phone information settings.
- **Black Screen Mode**: 
  - Displays a pure black screen to save battery on OLED displays or for testing.
  - Configurable full-screen mode to hide system bars.
  - Prevents screen from dimming or turning off while active.
  - Double-tap back protection to prevent accidental exits.
- **Debug Settings Helper**:
  - Quickly monitor and toggle Developer Options and USB Debugging.
  - Selective toggles to choose which settings to disable or enable.
  - Persistent notification for easy reverting of settings.
  - Quick Settings Tile for fast access from the notification shade.
- **Modern UI**: Clean, Material 3 design with dark mode support and smooth animations.

## Tech Stack

- **UI**: Jetpack Compose (Material 3)
- **Navigation**: Navigation 3
- **Language**: Kotlin
- **Asynchronous Work**: Kotlin Coroutines & Flow
- **Build System**: Gradle (Kotlin DSL) with Version Catalog

## Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/Sajad-Lx/QuickUtils.git
   ```
2. Open the project in **Android Studio (Ladybug or newer)**.
3. Build and run the app on an Android device (API 30+).

## Permissions

Some features like the **Debug Settings Helper** require the `WRITE_SECURE_SETTINGS` permission to function. This permission can only be granted via ADB:

```bash
adb shell pm grant com.orion.quickutils android.permission.WRITE_SECURE_SETTINGS
```

## Contributing

Contributions are welcome! Feel free to open issues or submit pull requests to suggest new features or improvements.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
