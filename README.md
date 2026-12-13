# OVERSIGHT VISUALS

A modular Minecraft Fabric client focused on visual customization.

## Current status

**Prototype — Minecraft 1.21.11. Version 0.1.33.**

Implemented:
- Fabric client initializer and module registry
- Dark category-based menu opened and closed with **Right Shift**
- Search field filtering modules by name, description and ID
- HUD modules: Watermark, FPS Counter, Coordinates, Armor HUD and Direction HUD
- Separate vertical positions for Coordinates and Direction HUD
- **Santa Hat** cosmetic module with a native 3D hat model
- **OVERSIGHT Cape** cosmetic: purple cape with a pink pixel-art logo; the cape now extends behind the player without a 180-degree local yaw, and the pink OVERSIGHT inscription is horizontally mirrored; cape geometry and motion follow Minecraft 1.21.11's vanilla cape model
- English and Russian translations
- HUD rendering registered through Fabric's HUD element API

HUD modules and cosmetics are disabled by default and can be toggled in the menu.

## Version 0.1.33

- Restored the vanilla cape attachment transform so the cape hangs behind the player's body instead of rotating into it.
- Kept the horizontally mirrored OVERSIGHT inscription.

## Build and testing

- Minecraft: 1.21.11
- Mod loader: Fabric
- Java target: 21
- Build system: Gradle + Fabric Loom

A successful Gradle build confirms compilation and packaging. It does not by itself confirm in-game rendering or runtime behavior; the cape still needs an in-game visual check.

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API version.
3. Put `oversight-visuals-0.1.33.jar` into the Minecraft `mods` folder.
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
