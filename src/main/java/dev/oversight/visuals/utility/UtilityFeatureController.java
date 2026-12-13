package dev.oversight.visuals.utility;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class UtilityFeatureController {
    private static int originalSlot = -1;
    private static int selectedByAutoTool = -1;
    private static boolean healthWarned;
    private static boolean foodWarned;
    private static boolean durabilityWarned;
    private static boolean airWarned;
    private static boolean voidWarned;
    private static int jumpCooldown;

    private UtilityFeatureController() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(UtilityFeatureController::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            resetTransientState();
            return;
        }

        var player = client.player;
        if (client.screen != null) {
            restoreAutoTool(player);
            return;
        }

        if (enabled("auto_sprint")) {
            boolean movingForward = client.options.keyUp.isDown();
            boolean sneaking = client.options.keyShift.isDown();
            boolean hasFood = player.getFoodData().getFoodLevel() > 6;
            if (movingForward && !sneaking && hasFood && !player.isUsingItem()) {
                player.setSprinting(true);
            }
        }

        if (enabled("auto_tool")) {
            if (client.options.keyAttack.isDown() && client.hitResult instanceof BlockHitResult hit) {
                BlockState state = client.level.getBlockState(hit.getBlockPos());
                int bestSlot = player.getInventory().getSelectedSlot();
                float bestSpeed = player.getInventory().getItem(bestSlot).getDestroySpeed(state);
                for (int slot = 0; slot < 9; slot++) {
                    ItemStack stack = player.getInventory().getItem(slot);
                    float speed = stack.getDestroySpeed(state);
                    if (speed > bestSpeed) {
                        bestSpeed = speed;
                        bestSlot = slot;
                    }
                }
                if (bestSlot != player.getInventory().getSelectedSlot()) {
                    if (originalSlot < 0) originalSlot = player.getInventory().getSelectedSlot();
                    player.getInventory().setSelectedSlot(bestSlot);
                    selectedByAutoTool = bestSlot;
                }
            } else {
                restoreAutoTool(player);
            }
        } else {
            restoreAutoTool(player);
        }

        if (enabled("auto_jump")) {
            if (jumpCooldown > 0) jumpCooldown--;
            if (jumpCooldown == 0 && player.onGround() && client.options.keyUp.isDown()
                    && !client.options.keyShift.isDown() && !player.isPassenger()) {
                player.jumpFromGround();
                jumpCooldown = 4;
            }
        } else {
            jumpCooldown = 0;
        }

        if (enabled("low_health_alert")) {
            if (player.getHealth() <= player.getMaxHealth() * 0.25f) {
                if (!healthWarned) {
                    player.displayClientMessage(Component.literal("§c[OVERSIGHT] §fLow health!"), true);
                    healthWarned = true;
                }
            } else healthWarned = false;
        } else healthWarned = false;

        if (enabled("low_food_alert")) {
            if (player.getFoodData().getFoodLevel() <= 6) {
                if (!foodWarned) {
                    player.displayClientMessage(Component.literal("§6[OVERSIGHT] §fHunger is low!"), true);
                    foodWarned = true;
                }
            } else foodWarned = false;
        } else foodWarned = false;

        if (enabled("durability_alert")) {
            boolean low = false;
            ItemStack mainHand = player.getMainHandItem();
            ItemStack offHand = player.getOffhandItem();
            low |= isLowDurability(mainHand);
            low |= isLowDurability(offHand);
            for (int armorSlot = 0; armorSlot < 4; armorSlot++) low |= isLowDurability(player.getInventory().getItem(36 + armorSlot));
            if (low && !durabilityWarned) {
                player.displayClientMessage(Component.literal("§c[OVERSIGHT] §fAn equipped item is almost broken!"), true);
                durabilityWarned = true;
            } else if (!low) durabilityWarned = false;
        } else durabilityWarned = false;

        if (enabled("low_air_alert")) {
            if (player.isUnderWater() && player.getAirSupply() <= 60) {
                if (!airWarned) {
                    player.displayClientMessage(Component.literal("§b[OVERSIGHT] §fAir supply is low!"), true);
                    airWarned = true;
                }
            } else airWarned = false;
        } else airWarned = false;

        if (enabled("void_warning")) {
            boolean nearBottom = player.getY() <= client.level.getMinY() + 8.0
                    && !player.isCreative() && !player.isSpectator();
            if (nearBottom && !voidWarned) {
                player.displayClientMessage(Component.literal("§c[OVERSIGHT] §fDanger: you are near the bottom of the world!"), true);
                voidWarned = true;
            } else if (!nearBottom) voidWarned = false;
        } else voidWarned = false;
    }

    private static boolean isLowDurability(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.isDamageableItem()) return false;
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        return remaining <= Math.max(1, stack.getMaxDamage() / 10);
    }

    private static void restoreAutoTool(net.minecraft.client.player.LocalPlayer player) {
        if (originalSlot >= 0 && player.getInventory().getSelectedSlot() == selectedByAutoTool) {
            player.getInventory().setSelectedSlot(originalSlot);
        }
        originalSlot = -1;
        selectedByAutoTool = -1;
    }

    private static void resetTransientState() {
        originalSlot = -1;
        selectedByAutoTool = -1;
        healthWarned = false;
        foodWarned = false;
        durabilityWarned = false;
        airWarned = false;
        voidWarned = false;
        jumpCooldown = 0;
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id)
                .map(Module::isEnabled)
                .orElse(false);
    }
}
