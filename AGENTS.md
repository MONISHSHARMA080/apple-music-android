# AGENTS.md — Apple Music for Android

This file defines the non-negotiable engineering, design, and review standards for all human and AI contributors working on `apple-music-android`.

## 1. Mandatory Review Gate (After Every Commit & Pull Request)

**Every commit and every Pull Request MUST run the `thermo-nuclear-code-quality-review` skill** located at `.agents/skills/thermo-nuclear-code-quality-review/SKILL.md`.

- Do not merge or finalize a PR without running a thermo-nuclear maintainability audit on the full diff.
- Do not let any file cross ~1,000 lines without a compelling structural reason.
- Reject ad-hoc conditionals and spaghetti growth; prefer deleting complexity via cleaner abstractions.

## 2. Installed Skills

Load and follow these project skills in `.agents/skills/`:
- `.agents/skills/thermo-nuclear-code-quality-review/SKILL.md` — Mandatory post-commit & PR maintainability audit.
- `.agents/skills/android-modern-arch/SKILL.md` — Multi-module Android architecture, UDF, Compose, Navigation 3, Ktor 3, Hilt, and MusicKit SDK boundaries.
- `.agents/skills/liquid-glass-hig/SKILL.md` — Apple iOS 26 Liquid Glass & HIG implementation rules using `io.github.kyant0:backdrop`.

## 3. UI & UX Decision Hierarchy

When making any UI, layout, motion, or navigation decision, follow this strict 3-step priority order:
1. **Mirror Apple Music on iOS 26 (Liquid Glass)** — layout, 5-tab navigation (`Home`, `New`, `Radio`, `Library`, `Search`), floating Liquid Glass tab bar & mini-player, typography hierarchy, and interactions.
2. **Consult Apple official documentation** — [Liquid Glass Technology Overview](https://developer.apple.com/documentation/technologyoverviews/liquid-glass) and [Apple Human Interface Guidelines](https://developer.apple.com/design/human-interface-guidelines/). Document the decision in the PR description and inform the user.
3. **Ask the user** — only if genuinely ambiguous after Steps 1 and 2.

## 4. Technical Non-Negotiables

- **Theme System**: Build with `UiThemeStyle` supporting `LiquidGlass` (active now via `io.github.kyant0:backdrop:2.0.2` real-time shader lensing/refraction — never fake blur). Keep `Material3Expressive` stubbed behind the theme selector for future implementation; do **not** implement M3 Expressive until explicitly requested.
- **Data Layer Split**:
  - Use **Apple MusicKit Android SDK 1.1.4** (`MusicKitAuth-release-1.1.5.aar`, `MediaPlayback-release-1.1.4.aar`) for authentication and playback/queue control.
  - Use **Ktor 3** (`core:network`) only for Apple Music REST API endpoints that the Android SDK does not provide (Home recommendations, Catalog search, Charts, New releases, Library CRUD, Radio stations).
- **No Analytics in v1**: Do not add Firebase Analytics, PostHog, Crashlytics, or telemetry SDKs in v1.
- **Modern Android Architecture**: Multi-module Clean Architecture, Unidirectional Data Flow (UDF), Jetpack Compose + Navigation 3, Hilt DI, Kotlin Coroutines & Flow, edge-to-edge UI.
- **Proprietary SDK Binaries**: Never commit Apple `.aar` files or developer private keys/tokens to Git. Use the `mock` flavor for CI and `musickit` flavor when local AARs are installed.
