package dev.oversight.visuals.utility;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

public final class RenderFeatureController {
    private static boolean wasOnGround = true;

    private RenderFeatureController() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(RenderFeatureController::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            wasOnGround = true;
            return;
        }

        var player = client.player;
        if (enabled("world_particles") && player.tickCount % 5 == 0) {
            double ox = (client.level.random.nextDouble() - 0.5) * 3.0;
            double oz = (client.level.random.nextDouble() - 0.5) * 3.0;
            client.level.addParticle(ParticleTypes.END_ROD,
                    player.getX() + ox, player.getY() + 0.4 + client.level.random.nextDouble() * 1.8,
                    player.getZ() + oz, 0.0, 0.012, 0.0);
        }

        boolean onGround = player.onGround();
        if (enabled("jump_circles") && wasOnGround && !onGround && player.getDeltaMovement().y > 0.0) {
            ring(client, player.getX(), player.getY() + 0.06, player.getZ(), 0.65, 16);
        }
        wasOnGround = onGround;

        if (enabled("nimbus") && player.tickCount % 4 == 0) {
            double y = player.getY() + player.getBbHeight() + 0.18;
            ring(client, player.getX(), y, player.getZ(), 0.42, 12);
        }
    }

    private static void ring(Minecraft client, double x, double y, double z, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0 * i / points;
            client.level.addParticle(ParticleTypes.END_ROD,
                    x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius,
                    0.0, 0.008, 0.0);
        }
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id).map(Module::isEnabled).orElse(false);
    }
}
