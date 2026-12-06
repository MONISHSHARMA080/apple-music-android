# Apple Music for Android (Liquid Glass)

Native Android Apple Music client inspired by **iOS 26 Apple Music** with authentic **Liquid Glass** lensing/refraction via [`Kyant0/AndroidLiquidGlass` (`backdrop`)](https://github.com/Kyant0/AndroidLiquidGlass), powered by **Apple MusicKit Android SDK 1.1.4**, **Ktor 3**, **Jetpack Compose**, and **Navigation 3**.

## Architecture

Multi-module Clean Architecture with strict Unidirectional Data Flow (UDF):

```
:app                  → MainActivity, Navigation 3 5-tab Apple Music shell, Hilt root
:core:model           → Pure Kotlin domain models (Song, Album, Playlist, PlaybackSnapshot, UiThemeStyle)
:core:designsystem    → iOS 26 Liquid Glass components (Kyant0 Backdrop 2.0.2), Apple Music tokens
:core:network         → Ktor 3.5.1 Apple Music REST API v1 client (for non-SDK endpoints)
:core:auth            → MusicKitAuth 1.1.5 wrapper + Mock flavor implementation
:core:playback        → MediaPlayback 1.1.4 wrapper + reactive StateFlow bridge
:core:data            → Repositories + DataStore preferences (no analytics in v1)
```

## Build Flavors

- **`mock`** — Compiles and runs out of the box without proprietary Apple `.aar` binaries (ideal for UI/Liquid Glass iteration and CI).
- **`musickit`** — Uses local `MusicKitAuth-release-1.1.5.aar` and `MediaPlayback-release-1.1.4.aar` (see [`libs/README.md`](libs/README.md)).

## Quality & AI Agent Rules

See [`AGENTS.md`](AGENTS.md). Every commit and PR must pass the **Thermo-Nuclear Code Quality Review** (`.agents/skills/thermo-nuclear-code-quality-review/SKILL.md`).
