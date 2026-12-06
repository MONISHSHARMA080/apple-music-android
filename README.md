# Apple Music for Android (iOS 27 Liquid Glass)

Native Android Apple Music client built for **iOS 27 Liquid Glass** parity via [`Kyant0/AndroidLiquidGlass` (`backdrop`)](https://github.com/Kyant0/AndroidLiquidGlass), powered by **Apple MusicKit Android SDK 1.1.4**, **Ktor 3.6.2**, **Media3 1.11.1**, **Jetpack Compose**, and **Navigation 3**.

## Architecture

Multi-module Clean Architecture with strict Unidirectional Data Flow (UDF):

```
:app                  → MainActivity, Navigation 3 5-tab Apple Music shell, Hilt root
:core:model           → Pure Kotlin domain models (Song, Album, Playlist, LyricLine, LiquidGlassConfig)
:core:designsystem    → iOS 27 Liquid Glass components (Kyant0 Backdrop 2.0.2), Apple Music tokens
:core:network         → Ktor 3.6.2 Apple Music REST API v1 client (storefront, catalog, library, lyrics, ratings)
:core:auth            → MusicKitAuth 1.1.5 production repository + TokenProvider
:core:playback        → MediaPlayback 1.1.4 controller + Media3 MediaSessionService
:core:data            → Repositories, TTML lyrics parser & DataStore preferences (no analytics in v1)
```

## Production Setup (Single MusicKit Build)

1. Place Apple's two MusicKit Android `.aar` files in:
   - `core/auth/libs/MusicKitAuth-release-1.1.5.aar`
   - `core/playback/libs/MediaPlayback-release-1.1.4.aar`
2. Add your signed Apple Music Developer Token (ES256 JWT) to `local.properties` (never commit `local.properties`):
   ```properties
   APPLE_MUSIC_DEVELOPER_TOKEN=eyJhbGciOiJFUzI1NiIs...
   ```
3. Build and install on a physical Android device:
   ```bash
   ./gradlew :app:installDebug
   ```

## Quality & AI Agent Rules

See [`AGENTS.md`](AGENTS.md). Every commit and PR must pass the **Thermo-Nuclear Code Quality Review** (`.agents/skills/thermo-nuclear-code-quality-review/SKILL.md`).
