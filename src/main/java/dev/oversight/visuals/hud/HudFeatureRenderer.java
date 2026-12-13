package dev.oversight.visuals.hud;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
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
            y += client.font.lineHeight + 3;
        }

        if (enabled("direction_hud")) {
            graphics.drawString(client.font, "Facing: " + getDirection(client.player.getYRot()),
                    8, y, ACCENT, true);
            y += client.font.lineHeight + 3;
        }

        if (enabled("armor_hud")) {
            EquipmentSlot[] armorSlots = {
                    EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS,
                    EquipmentSlot.FEET
            };
            int armorX = client.getWindow().getGuiScaledWidth() - 26;
            int armorY = 8;
            for (EquipmentSlot slot : armorSlots) {
                ItemStack stack = client.player.getItemBySlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }

                graphics.renderItem(stack, armorX, armorY);
                if (stack.isDamageableItem()) {
                    int remaining = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                    int percent = remaining * 100 / stack.getMaxDamage();
                    int color = percent <= 20 ? 0xFFFF5555 : percent <= 50 ? 0xFFFFC45C : WHITE;
                    graphics.drawString(client.font, percent + "%", armorX - 29, armorY + 5, color, true);
                }
                armorY += 20;
            }
        }
    }

    private static String getDirection(float yaw) {
        float normalizedYaw = (yaw % 360.0F + 360.0F) % 360.0F;
        int directionIndex = (int) Math.floor((normalizedYaw + 22.5F) / 45.0F) % 8;
        return switch (directionIndex) {
            case 0 -> "South";
            case 1 -> "South-West";
            case 2 -> "West";
            case 3 -> "North-West";
            case 4 -> "North";
            case 5 -> "North-East";
            case 6 -> "East";
            default -> "South-East";
        };
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager()
                .get(id)
                .map(Module::isEnabled)
                .orElse(false);
    }
}
