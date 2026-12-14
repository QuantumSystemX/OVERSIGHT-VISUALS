package dev.pulsevisual;

import dev.pulsevisual.animation.SwingAnimator;
import dev.pulsevisual.config.ConfigManager;
import dev.pulsevisual.effect.HitEffectManager;
import dev.pulsevisual.effect.WeaponEffect;
import dev.pulsevisual.hud.VisualHud;
import dev.pulsevisual.render.ChinaHatRenderer;
import dev.pulsevisual.render.PearlTracer;
import dev.pulsevisual.render.TrailRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

public final class PulseVisualBridge {
    private PulseVisualBridge() { }

    public static void register() {
        ConfigManager.load();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            WeaponEffect.tick(client);
            TrailRenderer.tick(client);
            SwingAnimator.tick(client);
            PearlTracer.tick(client);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() && player instanceof LocalPlayer && entity instanceof LivingEntity) {
                boolean critical = player.fallDistance > 0 && !player.onGround()
                        && !player.isInWater() && !player.onClimbable() && !player.isPassenger();
                HitEffectManager.onAttack(entity, critical);
            }
            return InteractionResult.PASS;
        });
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("oversight_visuals", "pulse_visual_hud"),
                VisualHud::render
        );
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            ChinaHatRenderer.render(context);
            TrailRenderer.render(context);
            PearlTracer.render(context);
        });
    }
}
