# OVERSIGHT VISUALS

A modular Minecraft Fabric client focused on visual customization.

## Current status

**Prototype — Minecraft 1.21.11.**

Implemented:
- Fabric client initializer and module registry
- Dark category-based menu opened and closed with **Right Shift**
- Search field filtering modules by name, description and ID
- HUD modules:
  - **Watermark** — displays the client name
  - **FPS Counter** — displays the current frame rate
  - **Coordinates** — displays player XYZ coordinates
  - **Armor HUD** — shows equipped armor and remaining durability
  - **Direction HUD** — displays the cardinal direction the player is facing
- English and Russian keybinding translations
- HUD rendering registered through Fabric's HUD element API

HUD modules are disabled by default and can be toggled in the menu.

## Build and testing

- Minecraft: 1.21.11
- Mod loader: Fabric
- Java target: 21
- Build system: Gradle + Fabric Loom

**Build verification:** The previous build completed successfully. A follow-up build is being triggered for the menu blur fix committed on 2026-12-13.

**In-game testing:** not yet completed. A successful Gradle build confirms compilation and packaging, but does not by itself confirm runtime behavior in Minecraft.

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API version.
3. Put the `oversight-visuals-0.1.0.jar` file into the Minecraft `mods` folder.
4. Launch the Fabric profile.
5. Press **Right Shift** to open or close the menu.

## Not implemented yet

- Draggable HUD editor and saved HUD positions
- Per-module settings
- Advanced ESP and other advanced visual modules
- Full compatibility with ReallyWorld or other specific servers
- Minecraft 1.16.5 and other version adapters

## Compatibility

Only Minecraft 1.21.11 is currently targeted. Minecraft 1.16.5 and other releases require separate compatibility work and testing. A version will only be marked supported after it builds and is tested against that version.
