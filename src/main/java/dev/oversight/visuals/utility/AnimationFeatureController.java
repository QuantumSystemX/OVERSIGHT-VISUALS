package dev.oversight.visuals.utility;

import dev.oversight.visuals.ClientSettings;
import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class AnimationFeatureController {
    private static final Map<UUID, DeathSequence> DEATHS = new HashMap<>();
    private static final Map<UUID, Float> LAST_HEALTH = new HashMap<>();
    private static int ambientTick;

    private AnimationFeatureController() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(AnimationFeatureController::tick);
    }

    private static void tick(Minecraft client) {
        if (client.level == null || client.player == null) {
            DEATHS.clear();
            LAST_HEALTH.clear();
            return;
        }

        boolean deathAnimation = enabled("death_animation");
        boolean deathEffects = enabled("death_effects");
        boolean playerAnimations = enabled("player_animations");
        if (!deathAnimation && !deathEffects && !playerAnimations) {
            DEATHS.clear();
            LAST_HEALTH.clear();
            return;
        }

        ambientTick++;
        for (Player target : client.level.players()) {
            UUID id = target.getUUID();
            float health = target.getHealth();
            Float previous = LAST_HEALTH.put(id, health);

            if ((deathAnimation || deathEffects) && previous != null
                    && previous > 0.0f && health <= 0.0f) {
                DEATHS.put(id, new DeathSequence(target.getX(), target.getY(), target.getZ()));
                if (deathEffects) burst(client, target.getX(), target.getY() + 0.9, target.getZ());
            }

            if (playerAnimations && target != client.player && target.isAlive()
                    && ambientTick % Math.max(2, 12 - ClientSettings.animationSpeed() * 2) == 0) {
                double lift = 0.015 * ClientSettings.animationSmoothness();
                client.level.addParticle(ParticleTypes.END_ROD,
                        target.getX(), target.getY() + 0.15 + client.level.random.nextDouble() * 1.4,
                        target.getZ(), 0.0, lift, 0.0);
            }
        }

        Iterator<Map.Entry<UUID, DeathSequence>> iterator = DEATHS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, DeathSequence> entry = iterator.next();
            DeathSequence sequence = entry.getValue();
            sequence.age++;
            if (sequence.age > 35) {
                iterator.remove();
                continue;
            }
            if (deathAnimation && sequence.age % Math.max(1, 6 - ClientSettings.animationSpeed()) == 0) {
                double radius = 0.15 + sequence.age * 0.025;
                int points = 4 + ClientSettings.animationSmoothness() * 2;
                for (int i = 0; i < points; i++) {
                    double angle = Math.PI * 2.0 * i / points + sequence.age * 0.08;
                    client.level.addParticle(ParticleTypes.SOUL,
                            sequence.x + Math.cos(angle) * radius,
                            sequence.y + sequence.age * 0.025,
                            sequence.z + Math.sin(angle) * radius,
                            0.0, 0.025, 0.0);
                }
            }
            if (deathEffects && sequence.age % 3 == 0) {
                int count = ClientSettings.animationIntensity() * 2;
                for (int i = 0; i < count; i++) {
                    double angle = client.level.random.nextDouble() * Math.PI * 2.0;
                    double radius = client.level.random.nextDouble() * (0.25 + sequence.age * 0.012);
                    client.level.addParticle(ParticleTypes.ASH,
                            sequence.x + Math.cos(angle) * radius,
                            sequence.y + client.level.random.nextDouble() * 1.4,
                            sequence.z + Math.sin(angle) * radius,
                            0.0, 0.01, 0.0);
                }
            }
        }
    }

    private static void burst(Minecraft client, double x, double y, double z) {
        int count = 8 + ClientSettings.animationIntensity() * 8;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0 * i / count;
            double speed = 0.025 + ClientSettings.animationSpeed() * 0.012;
            client.level.addParticle(ParticleTypes.SOUL,
                    x, y, z, Math.cos(angle) * speed, 0.035 + speed, Math.sin(angle) * speed);
        }
        client.level.addParticle(ParticleTypes.POOF, x, y, z, 0.0, 0.04, 0.0);
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id).map(Module::isEnabled).orElse(false);
    }

    private static final class DeathSequence {
        private final double x, y, z;
        private int age;
        private DeathSequence(double x, double y, double z) { this.x=x; this.y=y; this.z=z; }
    }
}
