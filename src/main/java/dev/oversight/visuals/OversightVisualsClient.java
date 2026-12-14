package dev.oversight.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import dev.oversight.visuals.cosmetic.CosmeticRenderer;
import dev.oversight.visuals.gui.ModuleMenuScreen;
import dev.oversight.visuals.hud.HudFeatureRenderer;
import dev.oversight.visuals.hud.PulseFeatureHudRenderer;
import dev.oversight.visuals.module.ModuleManager;
import dev.oversight.visuals.utility.PulseFeatureController;
import dev.oversight.visuals.render.HitboxRenderer;
import dev.oversight.visuals.utility.UtilityFeatureController;
import dev.oversight.visuals.utility.KillAuraController;
import dev.oversight.visuals.utility.RenderFeatureController;
import dev.oversight.visuals.utility.AnimationFeatureController;
import dev.oversight.visuals.utility.PulseVisualPortRenderer;
import dev.pulsevisual.PulseVisualBridge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class OversightVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "oversight_visuals";
    private static ModuleManager moduleManager;
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        ClientSettings.load();
        moduleManager = new ModuleManager();
        moduleManager.registerDefaults();
        HudFeatureRenderer.register();
        PulseFeatureHudRenderer.register();
        CosmeticRenderer.register();
        UtilityFeatureController.register();
        KillAuraController.register();
        PulseFeatureController.register();
        HitboxRenderer.register();
        RenderFeatureController.register();
        AnimationFeatureController.register();
        PulseVisualPortRenderer.register();
        PulseVisualBridge.register();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.oversight_visuals.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen instanceof ModuleMenuScreen) client.setScreen(null);
                else client.setScreen(new ModuleMenuScreen(moduleManager));
            }
        });
    }

    public static ModuleManager getModuleManager() { return moduleManager; }
}
