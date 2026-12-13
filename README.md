# OVERSIGHT VISUALS

A modular Minecraft Fabric client focused on visual customization.

## Current status

**Prototype — Minecraft 1.21.11. Version 0.1.5.**

Implemented:
- Fabric client initializer and module registry
- Dark category-based menu opened and closed with **Right Shift**
- Search field filtering modules by name, description and ID
- HUD modules: Watermark, FPS Counter, Coordinates, Armor HUD, Direction HUD, **Keystrokes** and **Ping Display**
- **Ping Display**: shows the local player's current server latency in milliseconds when connected to a multiplayer server
- **Custom Crosshair**: replaces the vanilla crosshair with a compact violet design while enabled
- Separate vertical positions for Coordinates and Direction HUD
- **Santa Hat** cosmetic module with a native 3D hat model
- **OVERSIGHT Cape** cosmetic: purple cape with a pink pixel-art logo; the cape uses Minecraft 1.21.11's vanilla attachment and motion transform; the pink OVERSIGHT inscription is laid out in normal left-to-right reading order
- English and Russian translations
- HUD rendering registered through Fabric's HUD element API

The visual modules are implemented independently in OVERSIGHT VISUALS; Pulse Visuals is not a dependency. Modules and cosmetics are disabled by default and can be toggled in the menu.

## Version 0.1.5

- Removed Full Bright and its mixin implementation.
- Replaced it with Ping Display in the HUD category.
- Ping Display reads the local player's latency from the active multiplayer connection and displays it in milliseconds.
- Kept Keystrokes and Custom Crosshair.

## Build and testing

- Minecraft: 1.21.11
- Mod loader: Fabric
- Java target: 21
- Build system: Gradle + Fabric Loom

A successful Gradle build confirms compilation and packaging. It does not by itself confirm in-game rendering or runtime behavior; the new HUD feature and the cape still need an in-game visual check.

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API version.
3. Put `oversight-visuals-0.1.5.jar` into the Minecraft `mods` folder.
4. Launch the Fabric profile.
5. Press **Right Shift** to open or close the menu.

## Not implemented yet

- Own distant-terrain LOD renderer (target: up to 128 chunks)
- Draggable HUD editor and saved HUD positions
- Per-module settings
- Advanced ESP and other advanced visual modules
- Full compatibility with ReallyWorld or other specific servers
- Minecraft 1.16.5 and other version adapters

## Compatibility

Only Minecraft 1.21.11 is currently targeted. Minecraft 1.16.5 and other releases require separate compatibility work and testing. A version will only be marked supported after it builds and is tested against that version.
