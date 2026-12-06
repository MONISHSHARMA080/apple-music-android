---
name: android-modern-arch
description: Enforce modern 2026 Android multi-module Clean Architecture, Jetpack Compose, Navigation 3, Hilt DI, Ktor 3, and MusicKit SDK boundaries.
---

# Modern Android Architecture Guide (2026)

## Module Graph Rules

- `:app` — Application entry point, `MainActivity`, Navigation 3 root (`NavDisplay`), Hilt wiring. Depends on `:feature:*` and `:core:*`.
- `:feature:*` — Feature screens + ViewModels. May depend on `:core:designsystem`, `:core:model`, `:core:data`, `:core:playback`. Must NEVER depend on another `:feature:*` module or `:core:network` directly.
- `:core:designsystem` — Liquid Glass (`io.github.kyant0:backdrop`) components, typography, color tokens, `UiThemeStyle`. Pure UI, zero domain/data dependencies except `:core:model`.
- `:core:model` — Pure Kotlin immutable domain models (`@Immutable` / pure data classes). Zero Android framework dependencies.
- `:core:network` — Ktor 3 HTTP client + Apple Music REST API DTOs & endpoints. Never exposed to `:feature:*`.
- `:core:auth` — MusicKit Auth (`MusicKitAuth-release-1.1.5.aar`) wrapper behind `MusicAuthRepository`.
- `:core:playback` — MusicKit MediaPlayback (`MediaPlayback-release-1.1.4.aar`) wrapper behind `PlaybackController` exposing `StateFlow<PlaybackSnapshot>`.
- `:core:data` — Repositories mapping network DTOs + SDK state into `:core:model` types, plus DataStore preferences.

## State & Concurrency Rules

- Strict Unidirectional Data Flow (UDF): `ViewModel` exposes a single `StateFlow<UiState>` using `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialState)`.
- Never expose `MutableStateFlow` publicly.
- Inject `CoroutineDispatcher`s rather than hardcoding `Dispatchers.IO`.
- Use Navigation 3 (`androidx.navigation3`) with strongly-typed `@Serializable` `NavKey` destinations and per-tab back stacks.
- Keep `MainActivity` edge-to-edge (`enableEdgeToEdge()`) with transparent system bars so Liquid Glass chrome floats over full-bleed artwork.
