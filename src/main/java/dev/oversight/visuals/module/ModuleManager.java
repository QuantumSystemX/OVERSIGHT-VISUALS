package dev.oversight.visuals.module;

import net.minecraft.client.Minecraft;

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
        register(new Module("fps_counter", "FPS Counter", "Displays the current frame rate.", Category.HUD) { });
        register(new Module("coordinates", "Coordinates", "Displays your current XYZ position.", Category.HUD) { });
        register(new Module("armor_hud", "Armor HUD", "Displays equipped armor and remaining durability.", Category.HUD) { });
        register(new Module("direction_hud", "Direction HUD", "Displays the cardinal direction you are facing.", Category.HUD) { });
        register(new Module("keystrokes", "Keystrokes", "Shows movement, jump and sprint key states.", Category.HUD) { });
        register(new Module("fullbright", "Full Bright", "Sets client gamma to maximum while enabled.", Category.RENDER) {
            private double previousGamma;
            private boolean captured;

            @Override
            protected void onEnable() {
                Minecraft client = Minecraft.getInstance();
                previousGamma = client.options.gamma().get();
                captured = true;
                client.options.gamma().set(100.0);
            }

            @Override
            protected void onDisable() {
                if (captured) {
                    Minecraft.getInstance().options.gamma().set(previousGamma);
                    captured = false;
                }
            }
        });
        register(new Module("santa_hat", "Santa Hat", "Wear a festive Santa hat on player models.", Category.COSMETIC) { });
        register(new Module("oversight_cape", "OVERSIGHT Cape", "Purple cape with a pink OVERSIGHT logo.", Category.COSMETIC) { });
    }
}
