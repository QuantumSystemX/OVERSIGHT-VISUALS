package dev.oversight.visuals.utility;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public final class PulseFeatureController {
    private static LivingEntity target, hitColorTarget;
    private static boolean attackWasDown, hitColorPreviousGlow;
    private static int targetTicks, hitMarkerTicks, hitColorTicks;

    private PulseFeatureController() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                clearTarget();
                attackWasDown = false;
                return;
            }

            Entity crosshairEntity = client.hitResult instanceof EntityHitResult hit ? hit.getEntity() : null;

            boolean attackDown = client.options.keyAttack.isDown();
            if (attackDown && !attackWasDown && crosshairEntity instanceof LivingEntity living) {
                target = living;
                targetTicks = 80;
                if (enabled("hit_marker")) hitMarkerTicks = 8;
                if (enabled("hit_color")) {
                    restoreHitColor();
                    hitColorTarget = living;
                    hitColorPreviousGlow = living.isCurrentlyGlowing();
                    living.setGlowingTag(true);
                    hitColorTicks = 10;
                }
                if (enabled("hit_sound")) {
                    client.level.playLocalSound(living.getX(), living.getY(), living.getZ(),
                            SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.65F, 1.15F, false);
                }
            }
            attackWasDown = attackDown;

            if (hitColorTicks > 0 && --hitColorTicks == 0) restoreHitColor();
            if (targetTicks > 0) targetTicks--; else target = null;
            if (hitMarkerTicks > 0) hitMarkerTicks--;

        });
    }

    private static void restoreHitColor() {
        if (hitColorTarget != null) {
            hitColorTarget.setGlowingTag(hitColorPreviousGlow);
            hitColorTarget = null;
        }
        hitColorTicks = 0;
    }

    private static void clearTarget() {
        restoreHighlight();
        restoreHitColor();
        target = null;
        targetTicks = 0;
        hitMarkerTicks = 0;
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id).map(Module::isEnabled).orElse(false);
    }

    public static LivingEntity getTarget() { return targetTicks > 0 ? target : null; }
    public static boolean isHitMarkerVisible() { return hitMarkerTicks > 0; }
}
