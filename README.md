# OVERSIGHT VISUALS

A modular Minecraft Fabric client focused on visual customization.

## Current status

**Prototype stage — Minecraft 1.21.11.**

Implemented in the repository:
- Fabric client initializer and module registry
- Category-based menu opened and closed with Right Shift
- First HUD modules: Watermark, FPS Counter and Coordinates
- HUD rendering registered through Fabric's HudElement API

The three HUD modules are disabled by default and can be toggled in the menu. This is an early prototype: there are no advanced ESP features, draggable HUD editor, search, settings system or 1.16.5 adapter yet.

**Build status:** not yet verified in GitHub Actions. A distributable JAR is not confirmed.

## Planned features

- Dark interface with violet accents
- Visuals, HUD, Animations, Render, Utility, Cosmetic and Server categories
- Searchable modules and configurable settings
- Draggable HUD editor
- Version-specific compatibility adapters
- Server-aware compatibility, with client-side features where possible

## Development

- Minecraft: 1.21.11
- Loader: Fabric
- Java target: 21
- Build: Gradle + Fabric Loom

Build with `gradle build`. If the build succeeds, the remapped JAR should be available in `build/libs/`.

## Compatibility

Minecraft 1.16.5 and newer releases require separate compatibility work and testing. A version will only be marked supported after it builds and is tested against that version.
