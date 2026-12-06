---
name: liquid-glass-hig
description: Implement authentic Apple iOS 26 Liquid Glass UI on Android using Kyant0/AndroidLiquidGlass (backdrop 2.0.2) following Apple's Liquid Glass overview and HIG.
---

# Apple Liquid Glass on Android (HIG & Backdrop Rules)

## Core Design Principles

1. **Navigation Layer Only**: Liquid Glass floats *above* app content (tab bar, mini-player, search pill, floating action buttons, sheets, top bar controls). **Never** apply Liquid Glass to primary content itself (lists, album grids, lyrics text, artwork cards).
2. **Real Lensing, Not Fake Blur**: Use `io.github.kyant0:backdrop` (`rememberLayerBackdrop`, `Modifier.layerBackdrop`, `Modifier.drawBackdrop`) with optical refraction/lens shaders and specular edge highlights — never substitute a flat semi-transparent `Color.copy(alpha = ...)` box.
3. **Never Stack Glass on Glass**: Floating controls share a single `LayerBackdrop` captured from the content layer beneath them.
4. **Concentric Corners**: Nested controls inside glass containers must use concentric corner radii (outer radius = inner radius + padding).
5. **Color Restraint & Legibility**: Keep glass surfaces neutral/adaptive so album artwork infuses the chrome. Reserve Apple Music signature pink (`#FA233B`) for active tab icons, primary actions, and playback progress.
6. **Accessibility Fallbacks**: Respect reduced-transparency / low-API-level (< Android 13 AGSL) environments by gracefully falling back to frosted high-contrast surfaces without crashing.

## Apple Music iOS 26 Navigation Layout

- **5 Primary Tabs**: `Home`, `New`, `Radio`, `Library`, `Search` (in a floating Liquid Glass pill dock + detached/morphing Search pill as in iOS 26).
- **Floating Mini-Player**: Sits directly above the floating Liquid Glass tab bar, morphing smoothly into the full-screen Now Playing sheet on tap/drag.
- **Future Theme Toggle**: Route all surfaces through `LocalUiThemeStyle` (`UiThemeStyle.LiquidGlass` default; `UiThemeStyle.Material3Expressive` reserved for future milestone).
