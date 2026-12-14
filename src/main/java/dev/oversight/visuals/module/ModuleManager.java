package dev.oversight.visuals.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.CloudStatus;
import net.minecraft.server.level.ParticleStatus;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class ModuleManager {
    private final Map<String, Module> modules = new LinkedHashMap<>();

    public void register(Module module) {
        String id = module.getId().toLowerCase(Locale.ROOT);
        if (modules.putIfAbsent(id, module) != null) {
            throw new IllegalArgumentException("A module with id '" + id + "' is already registered");
        }
    }

    public Optional<Module> get(String id) {
        return Optional.ofNullable(modules.get(id.toLowerCase(Locale.ROOT)));
    }

    public Collection<Module> getAll() { return Collections.unmodifiableCollection(modules.values()); }

    public Collection<Module> getByCategory(Category category) {
        return modules.values().stream().filter(module -> module.getCategory() == category).toList();
    }

    public void registerDefaults() {
        register(new Module("watermark", "Watermark", "Displays the client name on screen.", Category.VISUALS) { });
        register(new Module("custom_crosshair", "Custom Crosshair", "Replaces the vanilla crosshair with a compact violet design.", Category.VISUALS) { });
        register(new Module("dot_crosshair", "Dot Crosshair", "Displays a small centered dot instead of the vanilla crosshair.", Category.VISUALS) { });
        register(new Module("hit_color", "Hit Color", "Briefly outlines the living entity you hit.", Category.VISUALS) { });
        register(new Module("hit_particles", "Hit Particles", "Spawns visual critical particles around a hit target.", Category.VISUALS) { });

        register(new Module("fps_counter", "FPS Counter", "Displays the current frame rate.", Category.HUD) { });
        register(new Module("coordinates", "Coordinates", "Displays your current XYZ position.", Category.HUD) { });
        register(new Module("armor_hud", "Armor HUD", "Displays equipped armor and remaining durability.", Category.HUD) { });
        register(new Module("direction_hud", "Direction HUD", "Displays the cardinal direction you are facing.", Category.HUD) { });
        register(new Module("keystrokes", "Keystrokes", "Shows movement, jump and sprint key states.", Category.HUD) { });
        register(new Module("ping_display", "Ping Display", "Displays your current server latency in milliseconds.", Category.HUD) { });
        register(new Module("biome_display", "Biome Display", "Displays the name of the biome you are standing in.", Category.HUD) { });
        register(new Module("local_clock", "Local Clock", "Displays your computer's local time.", Category.HUD) { });
        register(new Module("hit_marker", "Hit Marker", "Shows a brief marker when you swing at a living target.", Category.HUD) { });
        register(new Module("target_hud", "Target HUD", "Displays the last attacked living target and its health.", Category.HUD) { });

        register(new Module("pulse_watermark", "Pulse Watermark", "Animates the watermark with a soft brightness pulse.", Category.ANIMATIONS) { });
        register(new Module("rainbow_crosshair", "Rainbow Crosshair", "Animates the crosshair through a smooth color cycle.", Category.ANIMATIONS) { });
        register(new Module("death_animation", "Death Animation", "Adds a client-side animated visual sequence when a player dies.", Category.ANIMATIONS) { });
        register(new Module("death_effects", "Death Effects", "Adds configurable soul, dust and ring effects to player deaths.", Category.ANIMATIONS) { });
        register(new Module("shahed_death_effect", "Black Drone Death", "A stylized black delta-wing drone flies into the death location.", Category.ANIMATIONS) { });
        register(new Module("player_animations", "Player Animations", "Adds subtle ambient visual motion effects around nearby players.", Category.ANIMATIONS) { });
        register(new Module("hit_sound", "Hit Sound", "Plays a local sound when attacking a living target.", Category.ANIMATIONS) { });

        register(new Module("reduced_weather", "Reduced Weather", "Temporarily minimizes the weather rendering radius.", Category.RENDER) {
            private Integer previous;
            @Override protected void onEnable() {
                Minecraft client = Minecraft.getInstance();
                previous = client.options.weatherRadius().get();
                client.options.weatherRadius().set(0);
            }
            @Override protected void onDisable() {
                if (previous != null) {
                    Minecraft.getInstance().options.weatherRadius().set(previous);
                    previous = null;
                }
            }
        });
        register(new Module("no_entity_shadows", "No Entity Shadows", "Temporarily disables entity shadows.", Category.RENDER) {
            private Boolean previous;
            @Override protected void onEnable() {
                Minecraft client = Minecraft.getInstance();
                previous = client.options.entityShadows().get();
                client.options.entityShadows().set(false);
            }
            @Override protected void onDisable() {
                if (previous != null) {
                    Minecraft.getInstance().options.entityShadows().set(previous);
                    previous = null;
                }
            }
        });
        register(new Module("hitbox_highlight", "Hitbox Highlight", "Outlines the living entity currently under your crosshair.", Category.RENDER) { });
        register(new Module("pearl_tracer", "Pearl Tracer", "Draws a client-side trail behind ender pearls thrown by you.", Category.RENDER) { });
        register(new Module("fps_boost", "FPS Boost", "Reduces particles, disables clouds and entity shadows, and turns off VSync. Original settings are restored when disabled.", Category.RENDER) {
            private Boolean previousVsync;
            private Boolean previousEntityShadows;
            private CloudStatus previousCloudStatus;
            private ParticleStatus previousParticles;
            @Override protected void onEnable() {
                Minecraft client = Minecraft.getInstance();
                previousVsync = client.options.enableVsync().get();
                previousEntityShadows = client.options.entityShadows().get();
                previousCloudStatus = client.options.cloudStatus().get();
                previousParticles = client.options.particles().get();
                client.options.enableVsync().set(false);
                client.options.entityShadows().set(false);
                client.options.cloudStatus().set(CloudStatus.OFF);
                client.options.particles().set(ParticleStatus.MINIMAL);
            }
            @Override protected void onDisable() {
                Minecraft client = Minecraft.getInstance();
                if (previousVsync != null) {
                    client.options.enableVsync().set(previousVsync);
                    previousVsync = null;
                }
                if (previousEntityShadows != null) {
                    client.options.entityShadows().set(previousEntityShadows);
                    previousEntityShadows = null;
                }
                if (previousCloudStatus != null) {
                    client.options.cloudStatus().set(previousCloudStatus);
                    previousCloudStatus = null;
                }
                if (previousParticles != null) {
                    client.options.particles().set(previousParticles);
                    previousParticles = null;
                }
            }
        });

        register(new Module("fullbright", "Fullbright", "Raises gamma while enabled and restores the previous value when disabled.", Category.RENDER) {
            private Double previousGamma;
            @Override protected void onEnable() {
                Minecraft client = Minecraft.getInstance();
                previousGamma = client.options.gamma().get();
                client.options.gamma().set(16.0);
            }
            @Override protected void onDisable() {
                if (previousGamma != null) {
                    Minecraft.getInstance().options.gamma().set(previousGamma);
                    previousGamma = null;
                }
            }
        });
        register(new Module("world_particles", "World Particles", "Adds subtle ambient particles around the player.", Category.COSMETIC) { });
        register(new Module("jump_circles", "Jump Circles", "Creates a particle ring when the player jumps.", Category.COSMETIC) { });
        register(new Module("nimbus", "Nimbus", "Creates a decorative particle halo above the player.", Category.COSMETIC) { });

        register(new Module("pulse_general", "Pulse · General", "Hit particles, flash and weapon aura settings.", Category.UTILITY) { });
        register(new Module("pulse_view_model", "Pulse · View Model", "Hand position, rotation, scale and presets.", Category.UTILITY) { });
        register(new Module("pulse_swing", "Pulse · Swing", "Custom item swing animation settings.", Category.UTILITY) { });
        register(new Module("pulse_player", "Pulse · Player / China Hat", "China Hat appearance and animation settings.", Category.UTILITY) { });
        register(new Module("pulse_trails", "Pulse · Trails", "Player trail modes, colors and motion settings.", Category.UTILITY) { });
        register(new Module("pulse_hud", "Pulse · HUD", "Crosshair and HUD appearance settings.", Category.UTILITY) { });
        register(new Module("pulse_theme", "Pulse · Theme", "Menu theme, palette and typography settings.", Category.UTILITY) { });
        register(new Module("pulse_fire", "Pulse · Fire", "First-person fire overlay settings.", Category.UTILITY) { });
        register(new Module("pulse_pearl", "Pulse · Pearl Tracer", "Ender pearl trail appearance settings.", Category.UTILITY) { });
        register(new Module("auto_sprint", "Auto Sprint", "Automatically sprints while moving forward when vanilla conditions allow.", Category.UTILITY) { });
        register(new Module("auto_tool", "Auto Tool", "Selects the strongest hotbar tool for the block you are mining.", Category.UTILITY) { });
        register(new Module("auto_jump", "Auto Jump", "Automatically jumps while moving forward and grounded.", Category.UTILITY) { });
        register(new Module("low_health_alert", "Low Health Alert", "Shows a warning when health drops below 25 percent.", Category.UTILITY) { });
        register(new Module("low_food_alert", "Low Food Alert", "Warns when the hunger bar reaches six points or less.", Category.UTILITY) { });
        register(new Module("durability_alert", "Durability Alert", "Warns once when a held or worn item reaches 10 percent durability.", Category.UTILITY) { });
        register(new Module("low_air_alert", "Low Air Alert", "Warns when your underwater air supply is running low.", Category.UTILITY) { });
        register(new Module("void_warning", "Void Warning", "Warns when you approach the bottom of the world.", Category.UTILITY) { });

        register(new Module("santa_hat", "Santa Hat", "Wear a festive Santa hat on player models.", Category.COSMETIC) { });
        register(new Module("oversight_cape", "OVERSIGHT Cape", "Purple cape with a pink OVERSIGHT logo.", Category.COSMETIC) { });
        register(new Module("golden_crown", "Golden Crown", "Adds a gold pixel-style crown to player models.", Category.COSMETIC) { });
        register(new Module("player_trails", "Player Trails", "Leaves a subtle particle trail behind your player.", Category.COSMETIC) { });
        register(new Module("china_hat", "China Hat", "Creates a small decorative particle halo above your head.", Category.COSMETIC) { });

        register(new Module("server_info", "Server Info", "Displays the current multiplayer server name and address.", Category.SERVER) { });
    }
}
