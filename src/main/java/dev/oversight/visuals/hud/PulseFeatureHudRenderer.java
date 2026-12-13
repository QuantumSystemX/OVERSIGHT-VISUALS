package dev.oversight.visuals.hud;

import dev.oversight.visuals.ClientSettings;
import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import dev.oversight.visuals.utility.PulseFeatureController;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

public final class PulseFeatureHudRenderer {
    private PulseFeatureHudRenderer() { }

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(OversightVisualsClient.MOD_ID, "pulse_feature_hud"),
                PulseFeatureHudRenderer::render
        );
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        if (enabled("watermark")) {
            graphics.fill(6, 6, 88, 21, 0x990B0A12);
            int color = ClientSettings.watermarkColor();
            if (enabled("pulse_watermark")) {
                double pulse = (Math.sin(System.currentTimeMillis() / 420.0) + 1.0) / 2.0;
                int factor = 150 + (int)(105 * pulse);
                color = 0xFF000000 | (factor << 16) | ((factor * 0xB4 / 255) << 8) | 0xFF;
            }
            graphics.drawString(client.font, "OVERSIGHT", 8, 8, color, true);
        }

        if (enabled("hit_marker") && PulseFeatureController.isHitMarkerVisible()) {
            int cx = client.getWindow().getGuiScaledWidth() / 2;
            int cy = client.getWindow().getGuiScaledHeight() / 2;
            int c = 0xFFFFE6E6;
            graphics.fill(cx - 7, cy - 7, cx - 5, cy - 3, c);
            graphics.fill(cx - 7, cy - 7, cx - 3, cy - 5, c);
            graphics.fill(cx + 5, cy - 7, cx + 7, cy - 3, c);
            graphics.fill(cx + 3, cy - 7, cx + 7, cy - 5, c);
            graphics.fill(cx - 7, cy + 3, cx - 5, cy + 7, c);
            graphics.fill(cx - 7, cy + 5, cx - 3, cy + 7, c);
            graphics.fill(cx + 5, cy + 3, cx + 7, cy + 7, c);
            graphics.fill(cx + 3, cy + 5, cx + 7, cy + 7, c);
        }

        if (enabled("target_hud")) {
            LivingEntity target = PulseFeatureController.getTarget();
            if (target != null && target.isAlive()) {
                int center = client.getWindow().getGuiScaledWidth() / 2;
                int y = client.getWindow().getGuiScaledHeight() - 66;
                String name = target.getName().getString();
                String health = String.format(java.util.Locale.ROOT, ClientSettings.russian() ? "%.1f / %.1f ОЗ" : "%.1f / %.1f HP",
                        target.getHealth(), target.getMaxHealth());
                int boxWidth = Math.max(client.font.width(name), client.font.width(health)) + 22;
                int left = center - boxWidth / 2;
                graphics.fill(left, y, left + boxWidth, y + 42, ClientSettings.panelColor());
                graphics.fill(left, y, left + boxWidth, y + 2, ClientSettings.watermarkColor());
                graphics.drawString(client.font, name, left + 10, y + 8, 0xFFF2EEFA, true);
                graphics.drawString(client.font, health, left + 10, y + 23, 0xFFBBAFCB, false);
                int barWidth = boxWidth - 20;
                float ratio = Math.max(0, Math.min(1, target.getHealth() / target.getMaxHealth()));
                graphics.fill(left + 10, y + 36, left + 10 + barWidth, y + 39, 0xFF4A3C55);
                graphics.fill(left + 10, y + 36, left + 10 + (int)(barWidth * ratio), y + 39,
                        ratio <= 0.25F ? 0xFFFF5555 : ClientSettings.watermarkColor());
            }
        }
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id)
                .map(Module::isEnabled).orElse(false);
    }
}
