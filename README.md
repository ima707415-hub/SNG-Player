# SNG Player

**SNG Player** is an Android audio player by **777GDONLINE**.

## Current features
- Dark cosmic-style interface.
- Opens the custom SNG v1 container.
- Plays MP3 audio stored inside an SNG file.
- Uses the Android system file picker.

## SNG v1 container format
| Offset | Size | Description |
|---|---:|---|
| 0 | 8 bytes | ASCII signature: `SNG777GD` |
| 8 | 4 bytes | Version number, unsigned little-endian (currently 1) |
| 12 | Remaining bytes | MP3 audio data |

## Build the APK
Every push to `main` starts the **Build SNG Player APK** workflow. You can also start it manually from the Actions tab.

When the workflow finishes:
1. Open the successful workflow run.
2. Find the Artifacts section.
3. Download `SNG-Player-debug`.
4. Extract the ZIP to get `app-debug.apk`.

This is a debug APK for testing, not a Play Store release.

## Project details
- App: SNG Player
- Creator: 777GDONLINE
- Package: `com.ggd.online.sngplayer`
- Version: 1.0
