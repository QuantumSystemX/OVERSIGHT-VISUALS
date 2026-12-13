# OVERSIGHT VISUALS

A modular Minecraft Fabric client focused on visual customization.

## Current status

**Prototype stage.** The repository contains the Fabric project foundation, module categories and registry, a dark category-based menu, and a Right Shift keybinding.

The menu currently provides category navigation. Feature modules are not implemented yet, so the category lists are intentionally empty. No distributable JAR has been verified.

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
