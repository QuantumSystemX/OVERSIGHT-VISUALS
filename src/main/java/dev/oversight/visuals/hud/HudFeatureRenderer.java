package dev.oversight.visuals.hud;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import java.util.Locale;

public final class HudFeatureRenderer {
    private static final int WHITE = 0xFFF2EEFA;
    private static final int MUTED = 0xFFBBAFCB;
    private static final int ACCENT = 0xFFB477FF;

    private HudFeatureRenderer() {
    }

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(OversightVisualsClient.MOD_ID, "module_hud"),
                HudFeatureRenderer::render
        );
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) {
            return;
        }

        int y = 8;

        if (enabled("watermark")) {
            graphics.drawString(client.font, "OVERSIGHT", 8, y, ACCENT, true);
            y += client.font.lineHeight + 3;
        }

        if (enabled("fps_counter")) {
            graphics.drawString(client.font, client.getFps() + " FPS", 8, y, WHITE, true);
            y += client.font.lineHeight + 3;
        }

        if (enabled("coordinates")) {
            String position = String.format(
                    Locale.ROOT,
                    "XYZ: %d %d %d",
                    client.player.getBlockX(),
                    client.player.getBlockY(),
                    client.player.getBlockZ()
            );
            graphics.drawString(client.font, position, 8, y, MUTED, true);
        }
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager()
                .get(id)
                .map(Module::isEnabled)
                .orElse(false);
    }
}
