# SILVER DUEL

Android-first ancient-civilization turn-based card battle game.

## Version 0.1.0 starter
- Kotlin + Jetpack Compose
- Black-and-gold visual direction
- Initial home screen, civilization selection, card collection and playable local battle prototype
- Three planned civilizations: Persia, Rome and Egypt
- Single-player prototype against a simple local AI turn
- Online multiplayer is planned but is not connected to a server in this starter

## Build
Requires JDK 17 and Gradle 8.9.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds a debug APK on pushes to `main` and on manual workflow dispatch.

## Planned next steps
1. Implement full 30-card decks and balanced card rules.
2. Add campaign missions, progression, rewards and save data.
3. Improve battlefield and card artwork/UI.
4. Add account, matchmaking and authoritative online multiplayer backend.

This repository currently contains a playable UI/mechanics starter, not the complete production game.
