package dev.oversight.visuals.utility;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public final class PulseFeatureController {
    private static LivingEntity target, highlighted, hitColorTarget;
    private static boolean attackWasDown, highlightedPreviousGlow, hitColorPreviousGlow;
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
            if (enabled("hitbox_highlight") && crosshairEntity instanceof LivingEntity living) {
                if (highlighted != living) {
                    restoreHighlight();
                    highlighted = living;
                    highlightedPreviousGlow = living.isCurrentlyGlowing();
                    living.setGlowingTag(true);
                }
            } else restoreHighlight();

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
                if (enabled("hit_particles")) {
                    for (int i = 0; i < 8; i++) {
                        double ox = (client.level.random.nextDouble() - 0.5) * living.getBbWidth();
                        double oz = (client.level.random.nextDouble() - 0.5) * living.getBbWidth();
                        client.level.addParticle(ParticleTypes.CRIT, living.getX() + ox,
                                living.getY() + living.getBbHeight() * 0.6, living.getZ() + oz,
                                ox * 0.08, 0.12, oz * 0.08);
                    }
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

            if (enabled("player_trails") && client.player.tickCount % 2 == 0) {
                client.level.addParticle(ParticleTypes.END_ROD, client.player.getX(),
                        client.player.getY() + 0.08, client.player.getZ(), 0, 0.015, 0);
            }
            if (enabled("china_hat") && client.player.tickCount % 4 == 0) {
                double radius = 0.42, y = client.player.getY() + client.player.getBbHeight() + 0.12;
                for (int i = 0; i < 12; i++) {
                    double angle = Math.PI * 2.0 * i / 12.0;
                    client.level.addParticle(ParticleTypes.END_ROD,
                            client.player.getX() + Math.cos(angle) * radius, y,
                            client.player.getZ() + Math.sin(angle) * radius, 0, 0.01, 0);
                }
            }
        });
    }

    private static void restoreHighlight() {
        if (highlighted != null) {
            highlighted.setGlowingTag(highlightedPreviousGlow);
            highlighted = null;
        }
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
