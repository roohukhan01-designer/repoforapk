# Ludo Night — Android

A mobile-first offline Ludo game packaged in an Android WebView.

## Main sections
- **Home:** clear entry points for each play mode.
- **Local:** configure 2–4 seats, switch seats between players and bots, choose bot difficulty, and start a pass-and-play match.
- **Host:** create a private local Wi-Fi/hotspot room and share the host IP address.
- **Join:** enter the host IP and player name to join a room.
- **Settings:** sound effects, bot difficulty, saved match resume/clear, and app information.

## Gameplay
- Four-colour board, dice rolling, token selection and animated movement.
- Captures, safe squares, home lanes, bonus turns, three-sixes turn loss, and finishing positions.
- Local save/resume for pass-and-play games.
- Bot opponents with Easy, Normal and Hard difficulty.
- Experimental local-network multiplayer over WebSocket (same Wi-Fi/hotspot; no internet required).

## Build APK
The GitHub Actions workflow is at `.github/workflows/build-apk.yml`.
1. Upload the contents of this folder to the root of a GitHub repository.
2. Open **Actions → Build APK → Run workflow**.
3. Download the `LudoNight-debug-apk` artifact when the workflow completes.

The project uses Android Gradle Plugin 8.5.2, Kotlin 1.9.24 and Java 17. The CI workflow installs Gradle 8.7 and builds `assembleDebug`.

## Important testing note
The web game JavaScript is syntax-checked, but an Android SDK/device build and real multi-phone network session must still be tested in GitHub Actions/on physical devices. Local-network multiplayer is experimental and depends on device hotspot/router isolation settings.
