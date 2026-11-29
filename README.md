# EchoGram

[Русская версия](README_RU.md)

Android audio player for Telegram channels, chats, and bots. Built with Kotlin, Jetpack Compose (Material 3), Media3/ExoPlayer, and TDLib.

## What it does

- **Telegram audio library**: connects via TDLib (phone/SMS, QR code, 2FA, MTProto/SOCKS5 proxies), indexes audio tracks and audiobooks from selected channels, chats, and bots.
- **Playback**: ExoPlayer with variable speed, skip silence, loudness boost, DSP presets, USB DAC routing, sleep timer, and saved positions per track.
- **Offline & cache**: download tracks for offline listening and manage audio/cover cache size and TTL.
- **Organization**: favorites, custom playlists, auto-generated mixes and series grouping, search across tracks and categories.
- **UI**: Material 3 dynamic colors from cover art, light/dark/system themes, multiple progress bar styles, and built-in language switcher (RU, EN, UK, KK, DE, ES, FR, ZH, TR).

## Build

Requires Android SDK 35 and JDK 17.

1. Set your Telegram API credentials in `local.properties` (or pass via Gradle/env `TELEGRAM_API_ID` and `TELEGRAM_API_HASH`):
   ```properties
   TELEGRAM_API_ID=123456
   TELEGRAM_API_HASH=your_api_hash
   ```
   You can also enter them directly in the app on the login screen.

2. Build debug APK:
   ```bash
   ./gradlew assembleDebug
   ```

## License

[GPL-3.0](LICENSE)
