# OVERSIGHT VISUALS

A modular Minecraft Fabric client focused on visual customization.

## Current status

**Prototype — Minecraft 1.21.11. Version 0.1.6.**

The Right Shift menu contains seven sections: Visuals, HUD, Animations, Render, Utility, Cosmetic and Server.

### Added in 0.1.6

- **Visuals:** Dot Crosshair — a small centered dot.
- **HUD:** Biome Display — current biome identifier; Local Clock — the computer's local time.
- **Animations:** Pulse Watermark — animated watermark brightness; Rainbow Crosshair — cycling crosshair color.
- **Render:** Reduced Weather — temporarily minimizes the weather rendering radius; No Entity Shadows — temporarily disables entity shadows. Both restore the previous client option when switched off.
- **Utility:** Auto Sprint — starts sprinting while moving forward when basic vanilla conditions permit.
- **Cosmetic:** Golden Crown — gold pixel-style crown on player models.
- **Server:** Server Info — displays the current multiplayer server name and address.

### Existing features

- Dark category menu opened and closed with **Right Shift**, with search.
- Watermark, FPS Counter, Coordinates, Armor HUD, Direction HUD, Keystrokes and Ping Display.
- Custom Crosshair.
- Santa Hat and OVERSIGHT Cape cosmetics.
- English and Russian translation resources.
- Client-side Fabric HUD and player model renderers.

The modules are implemented inside OVERSIGHT VISUALS and do not require Pulse Visuals. Most modules are disabled by default. Some modules change client options only while enabled and restore the previous values when disabled.

## Build and testing

- Minecraft: 1.21.11
- Mod loader: Fabric
- Java target: 21
- Build system: Gradle + Fabric Loom

A successful Gradle build confirms compilation and packaging, not in-game runtime behavior. The new modules still require in-game testing, especially the crown model, HUD placement and Auto Sprint behavior.

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API version.
3. Put `oversight-visuals-0.1.6.jar` into the Minecraft `mods` folder.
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


## Version 0.6.0 — PulseVisual migration, stage 1

This major update adds original client-side visual implementations inspired by the public PulseVisual feature set:
- Pearl Tracer: tracks only ender pearls whose server-reported owner is the local player; bounded trail history is cleared when pearls disappear or the world changes. Adds persistent Line, Rainbow, Pulse and Fade styles, selectable colors and four width levels.
- Player Trails: bounded world-space line trail with persistent Line, Rainbow, Pulse and Fade styles, selectable colors and four width levels; rendered in third person.
- China Hat: upgraded to a rotating wireframe cone above the local player in third person.
- Existing hit particles, hit sound, HUD and menu settings remain part of OVERSIGHT.
- Interface scale is adjustable from 75% to 125% and persisted in the client config.

These are independent implementations, not copied PulseVisual source code. Settings are saved in `config/oversight_visuals.properties`. This is the first migration stage: View Model, custom Swing, Fire overlay scaling, and the remaining PulseVisual modules are still pending and are not represented as completed features.
