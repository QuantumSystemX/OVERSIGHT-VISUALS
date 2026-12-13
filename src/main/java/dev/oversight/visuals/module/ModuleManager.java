package dev.oversight.visuals.module;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleStatus;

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

    public Collection<Module> getAll() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public Collection<Module> getByCategory(Category category) {
        return modules.values().stream()
                .filter(module -> module.getCategory() == category)
                .toList();
    }

    public void registerDefaults() {
        register(new Module("watermark", "Watermark", "Displays the client name on screen.", Category.VISUALS) { });
        register(new Module("custom_crosshair", "Custom Crosshair", "Replaces the vanilla crosshair with a compact violet design.", Category.VISUALS) { });
        register(new Module("dot_crosshair", "Dot Crosshair", "Displays a small centered dot instead of the vanilla crosshair.", Category.VISUALS) { });

        register(new Module("fps_counter", "FPS Counter", "Displays the current frame rate.", Category.HUD) { });
        register(new Module("coordinates", "Coordinates", "Displays your current XYZ position.", Category.HUD) { });
        register(new Module("armor_hud", "Armor HUD", "Displays equipped armor and remaining durability.", Category.HUD) { });
        register(new Module("direction_hud", "Direction HUD", "Displays the cardinal direction you are facing.", Category.HUD) { });
        register(new Module("keystrokes", "Keystrokes", "Shows movement, jump and sprint key states.", Category.HUD) { });
        register(new Module("ping_display", "Ping Display", "Displays your current server latency in milliseconds.", Category.HUD) { });
        register(new Module("biome_display", "Biome Display", "Displays the name of the biome you are standing in.", Category.HUD) { });
        register(new Module("local_clock", "Local Clock", "Displays your computer's local time.", Category.HUD) { });

        register(new Module("pulse_watermark", "Pulse Watermark", "Animates the watermark with a soft brightness pulse.", Category.ANIMATIONS) { });
        register(new Module("rainbow_crosshair", "Rainbow Crosshair", "Animates the crosshair through a smooth color cycle.", Category.ANIMATIONS) { });

        register(new Module("reduced_particles", "Reduced Particles", "Temporarily switches particle rendering to Minimal.", Category.RENDER) {
            private ParticleStatus previous;

            @Override
            protected void onEnable() {
                Minecraft client = Minecraft.getInstance();
                previous = client.options.particles().get();
                client.options.particles().set(ParticleStatus.MINIMAL);
            }

            @Override
            protected void onDisable() {
                if (previous != null) {
                    Minecraft.getInstance().options.particles().set(previous);
                    previous = null;
                }
            }
        });
        register(new Module("no_entity_shadows", "No Entity Shadows", "Temporarily disables entity shadows.", Category.RENDER) {
            private Boolean previous;

            @Override
            protected void onEnable() {
                Minecraft client = Minecraft.getInstance();
                previous = client.options.entityShadows().get();
                client.options.entityShadows().set(false);
            }

            @Override
            protected void onDisable() {
                if (previous != null) {
                    Minecraft.getInstance().options.entityShadows().set(previous);
                    previous = null;
                }
            }
        });

        register(new Module("auto_sprint", "Auto Sprint", "Automatically sprints while moving forward when vanilla conditions allow.", Category.UTILITY) { });

        register(new Module("santa_hat", "Santa Hat", "Wear a festive Santa hat on player models.", Category.COSMETIC) { });
        register(new Module("oversight_cape", "OVERSIGHT Cape", "Purple cape with a pink OVERSIGHT logo.", Category.COSMETIC) { });
        register(new Module("golden_crown", "Golden Crown", "Adds a gold pixel-style crown to player models.", Category.COSMETIC) { });

        register(new Module("server_info", "Server Info", "Displays the current multiplayer server name and address.", Category.SERVER) { });
    }
}
