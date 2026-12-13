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
                int bestSlot = player.getInventory().selected;
                float bestSpeed = player.getInventory().getItem(bestSlot).getDestroySpeed(state);
                for (int slot = 0; slot < 9; slot++) {
                    ItemStack stack = player.getInventory().getItem(slot);
                    float speed = stack.getDestroySpeed(state);
                    if (speed > bestSpeed) {
                        bestSpeed = speed;
                        bestSlot = slot;
                    }
                }
                if (bestSlot != player.getInventory().selected) {
                    if (originalSlot < 0) originalSlot = player.getInventory().selected;
                    player.getInventory().selected = bestSlot;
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
            for (ItemStack armor : player.getArmorSlots()) low |= isLowDurability(armor);
            if (low && !durabilityWarned) {
                player.displayClientMessage(Component.literal("§c[OVERSIGHT] §fAn equipped item is almost broken!"), true);
                durabilityWarned = true;
            } else if (!low) durabilityWarned = false;
        } else durabilityWarned = false;
    }

    private static boolean isLowDurability(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.isDamageableItem()) return false;
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        return remaining <= Math.max(1, stack.getMaxDamage() / 10);
    }

    private static void restoreAutoTool(net.minecraft.client.player.LocalPlayer player) {
        if (originalSlot >= 0 && player.getInventory().selected == selectedByAutoTool) {
            player.getInventory().selected = originalSlot;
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
        jumpCooldown = 0;
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id)
                .map(Module::isEnabled)
                .orElse(false);
    }
}
