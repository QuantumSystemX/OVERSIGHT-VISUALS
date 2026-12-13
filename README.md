# OVERSIGHT VISUALS

A Fabric client project focused on a modular visual experience for Minecraft.

## Status

**Early development — foundation stage.** This repository contains the initial Fabric project setup and module registry. It is not yet a finished client and does not yet have a verified distributable JAR.

## Planned features

- Compact dark interface with violet accents
- Visuals, HUD, Animations, Render, Utility, Cosmetic and Server categories
- Searchable module list and configurable settings
- Draggable HUD editor
- Right Shift menu toggle
- Version-specific compatibility adapters
- Server-aware compatibility, with client-side features where possible

## Development

- Minecraft: 1.21.11
- Loader: Fabric
- Java target: 21
- Build: Gradle + Fabric Loom

Build locally with gradle build. The JAR should be generated in build/libs/ if the build succeeds.

## Compatibility

Minecraft 1.16.5 and newer releases require separate compatibility work and testing. A version will only be marked supported after it builds and is tested against that version.
