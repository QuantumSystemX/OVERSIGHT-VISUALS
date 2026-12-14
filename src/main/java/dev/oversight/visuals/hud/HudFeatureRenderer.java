package dev.oversight.visuals.hud;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.ClientSettings;
import dev.oversight.visuals.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import java.awt.Color;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class HudFeatureRenderer {
    private static final int WHITE = 0xFFF2EEFA;
    private static final int MUTED = 0xFFBBAFCB;
    private static final int ACCENT = 0xFFB477FF;
    private static final int KEY_IDLE = 0xCC171521;
    private static final int KEY_PRESSED = 0xFF7040B8;
    private static final DateTimeFormatter CLOCK_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private HudFeatureRenderer() {
    }

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(OversightVisualsClient.MOD_ID, "module_hud"),
                HudFeatureRenderer::render
        );

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanillaCrosshair -> (graphics, tickCounter) -> {
            boolean custom = enabled("custom_crosshair");
            boolean dot = enabled("dot_crosshair");
            boolean rainbow = enabled("rainbow_crosshair");
            if (!custom && !dot && !rainbow) {
                vanillaCrosshair.render(graphics, tickCounter);
                return;
            }

            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.options.hideGui) {
                return;
            }

            int centerX = client.getWindow().getGuiScaledWidth() / 2;
            int centerY = client.getWindow().getGuiScaledHeight() / 2;
            int color = rainbow ? rainbowColor() : 0xFFE6B7FF;

            if (dot) {
                renderDotCrosshair(graphics, centerX, centerY);
            } else {
                graphics.fill(centerX - 1, centerY - 5, centerX + 1, centerY - 2, color);
                graphics.fill(centerX - 1, centerY + 2, centerX + 1, centerY + 5, color);
                graphics.fill(centerX - 5, centerY - 1, centerX - 2, centerY + 1, color);
                graphics.fill(centerX + 2, centerY - 1, centerX + 5, centerY + 1, color);
                graphics.fill(centerX - 1, centerY - 1, centerX + 1, centerY + 1, 0xFF6D3DAA);
            }
        });
    }

    private static void renderDotCrosshair(GuiGraphics graphics, int centerX, int centerY) {
        int radius=ClientSettings.dotCrosshairRadius();
        boolean gradient=ClientSettings.dotCrosshairGradient();
        boolean rainbowPulse=ClientSettings.dotCrosshairRainbowPulse() || enabled("rainbow_crosshair");
        int base=ClientSettings.dotCrosshairColor();
        int size=7;
        long now=System.currentTimeMillis();
        float hue=(now%6000L)/6000.0F;
        float pulse=0.62F+0.38F*(float)((Math.sin(now/260.0)+1.0)*0.5);
        for(int row=0;row<size;row++) {
            int inset=switch(radius) {
                case 1 -> (row==0||row==size-1)?2:0;
                case 2 -> (row==0||row==size-1)?3:(row==1||row==size-2)?1:0;
                case 3 -> (row==0||row==size-1)?3:(row==1||row==size-2)?2:(row==2||row==size-3)?1:0;
                default -> 0;
            };
            int left=centerX-size/2+inset;
            int right=centerX+size/2+1-inset;
            int color;
            if(rainbowPulse) {
                int rgb=Color.HSBtoRGB((hue+row*0.035F)%1.0F,0.82F,Math.max(0.35F,pulse));
                color=0xFF000000|(rgb&0x00FFFFFF);
            } else if(gradient) {
                int top=blend(base,0xFFFFFFFF,0.48F);
                int bottom=blend(base,0xFF7B45C8,0.35F);
                color=blend(top,bottom,row/(float)(size-1));
            } else color=base;
            graphics.fill(left,centerY-size/2+row,right,centerY-size/2+row+1,color);
        }
    }

    private static int blend(int first,int second,float amount) {
        float t=Math.max(0.0F,Math.min(1.0F,amount));
        int r=(int)(((first>>16)&255)*(1-t)+((second>>16)&255)*t);
        int g=(int)(((first>>8)&255)*(1-t)+((second>>8)&255)*t);
        int b=(int)((first&255)*(1-t)+(second&255)*t);
        return 0xFF000000|(r<<16)|(g<<8)|b;
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.options.hideGui) {
            return;
        }

        int y = 8;

        if (enabled("watermark")) {
            int watermarkColor = enabled("pulse_watermark") ? pulseColor() : ACCENT;
            graphics.drawString(client.font, "OVERSIGHT", 8, y, watermarkColor, false);
            y += client.font.lineHeight + 3;
        }

        if (enabled("fps_counter")) {
            graphics.drawString(client.font, client.getFps() + " FPS", 8, y, WHITE, true);
            y += client.font.lineHeight + 3;
        }

        if (enabled("ping_display") && client.getConnection() != null) {
            var playerInfo = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (playerInfo != null) {
                graphics.drawString(client.font, (ClientSettings.russian() ? "Пинг: " : "Ping: ") + playerInfo.getLatency() + (ClientSettings.russian() ? " мс" : " ms"),
                        8, y, ACCENT, true);
                y += client.font.lineHeight + 3;
            }
        }

        if (enabled("coordinates")) {
            String position = String.format(
                    Locale.ROOT,
                    (ClientSettings.russian() ? "Координаты: %d %d %d" : "XYZ: %d %d %d"),
                    client.player.getBlockX(),
                    client.player.getBlockY(),
                    client.player.getBlockZ()
            );
            graphics.drawString(client.font, position, 8, y, MUTED, true);
            y += client.font.lineHeight + 3;
        }

        if (enabled("biome_display")) {
            String biome = client.level.getBiome(client.player.blockPosition())
                    .unwrapKey()
                    .map(key -> key.identifier().toString())
                    .orElse("unknown");
            graphics.drawString(client.font, (ClientSettings.russian() ? "Биом: " : "Biome: ") + (biome.equals("unknown") && ClientSettings.russian() ? "неизвестно" : biome), 8, y, MUTED, true);
            y += client.font.lineHeight + 3;
        }

        if (enabled("local_clock")) {
            graphics.drawString(client.font, (ClientSettings.russian() ? "Время: " : "Time: ") + LocalTime.now().format(CLOCK_FORMAT),
                    8, y, MUTED, true);
            y += client.font.lineHeight + 3;
        }

        if (enabled("direction_hud")) {
            graphics.drawString(client.font, (ClientSettings.russian() ? "Направление: " : "Facing: ") + getDirection(client.player.getYRot()),
                    8, y, ACCENT, true);
            y += client.font.lineHeight + 3;
        }

        if (enabled("server_info") && client.getCurrentServer() != null) {
            var server = client.getCurrentServer();
            String serverLine = (ClientSettings.russian() ? "Сервер: " : "Server: ") + server.name + " [" + server.ip + "]";
            graphics.drawString(client.font, serverLine, 8, y, MUTED, true);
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

        if (enabled("keystrokes")) {
            renderKeystrokes(graphics, client);
        }
    }

    private static void renderKeystrokes(GuiGraphics graphics, Minecraft client) {
        int left = 8;
        int top = client.getWindow().getGuiScaledHeight() - 91;
        int gap = 2;
        int keySize = 20;

        drawKey(graphics, client, "W", left + keySize + gap, top,
                keySize, keySize, client.options.keyUp.isDown());
        drawKey(graphics, client, "A", left, top + keySize + gap,
                keySize, keySize, client.options.keyLeft.isDown());
        drawKey(graphics, client, "S", left + keySize + gap, top + keySize + gap,
                keySize, keySize, client.options.keyDown.isDown());
        drawKey(graphics, client, "D", left + (keySize + gap) * 2, top + keySize + gap,
                keySize, keySize, client.options.keyRight.isDown());
        drawKey(graphics, client, ClientSettings.russian() ? "ПРОБЕЛ" : "SPACE", left, top + (keySize + gap) * 2,
                keySize * 3 + gap * 2, 14, client.options.keyJump.isDown());
        drawKey(graphics, client, "SHIFT", left, top + (keySize + gap) * 2 + 16,
                31, 14, client.options.keyShift.isDown());
        drawKey(graphics, client, ClientSettings.russian() ? "БЕГ" : "SPRINT", left + 33, top + (keySize + gap) * 2 + 16,
                33, 14, client.options.keySprint.isDown());
    }

    private static void drawKey(GuiGraphics graphics, Minecraft client, String label,
                                int x, int y, int width, int height, boolean pressed) {
        graphics.fill(x, y, x + width, y + height, pressed ? KEY_PRESSED : KEY_IDLE);
        graphics.fill(x, y, x + width, y + 1, pressed ? 0xFFFFD8FF : 0xFF494052);
        int textColor = pressed ? 0xFFFFFFFF : MUTED;
        graphics.drawString(client.font, label,
                x + (width - client.font.width(label)) / 2,
                y + (height - 8) / 2, textColor, false);
    }

    private static int pulseColor() {
        double wave = (Math.sin(System.currentTimeMillis() / 420.0) + 1.0) / 2.0;
        int brightness = 150 + (int) (105 * wave);
        return 0xFF000000 | (brightness << 16) | (brightness << 8) | 0xFF;
    }

    private static int rainbowColor() {
        float hue = (System.currentTimeMillis() % 6000L) / 6000.0F;
        return 0xFF000000 | (Color.HSBtoRGB(hue, 0.72F, 1.0F) & 0x00FFFFFF);
    }

    private static String getDirection(float yaw) {
        float normalizedYaw = (yaw % 360.0F + 360.0F) % 360.0F;
        int directionIndex = (int) Math.floor((normalizedYaw + 22.5F) / 45.0F) % 8;
        if (ClientSettings.russian()) {
            return switch (directionIndex) {
                case 0 -> "Юг";
                case 1 -> "Юго-запад";
                case 2 -> "Запад";
                case 3 -> "Северо-запад";
                case 4 -> "Север";
                case 5 -> "Северо-восток";
                case 6 -> "Восток";
                default -> "Юго-восток";
            };
        }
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
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id)
                .map(Module::isEnabled)
                .orElse(false);
    }
}
