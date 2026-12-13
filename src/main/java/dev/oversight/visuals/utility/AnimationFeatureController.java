package dev.oversight.visuals.utility;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.oversight.visuals.ClientSettings;
import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

public final class AnimationFeatureController {
    private static final Map<UUID, DeathSequence> DEATHS = new HashMap<>();
    private static final Map<UUID, Float> LAST_HEALTH = new HashMap<>();
    private static final Set<UUID> DEATH_TRIGGERED = new HashSet<>();
    private static int ambientTick;

    private AnimationFeatureController() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(AnimationFeatureController::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(AnimationFeatureController::renderDrones);
    }

    private static void tick(Minecraft client) {
        if (client.level == null || client.player == null) {
            DEATHS.clear();
            LAST_HEALTH.clear();
            DEATH_TRIGGERED.clear();
            return;
        }

        boolean deathAnimation = enabled("death_animation");
        boolean deathEffects = enabled("death_effects");
        boolean playerAnimations = enabled("player_animations");
        boolean shahedEffect = enabled("shahed_death_effect");
        if (!deathAnimation && !deathEffects && !playerAnimations && !shahedEffect) {
            DEATHS.clear();
            LAST_HEALTH.clear();
            return;
        }

        ambientTick++;
        for (Player target : client.level.players()) {
            UUID id = target.getUUID();
            float health = target.getHealth();
            Float previous = LAST_HEALTH.put(id, health);

            boolean deathDetected = (previous != null && previous > 0.0f && health <= 0.0f)
                    || target.isDeadOrDying();
            if ((deathAnimation || deathEffects || shahedEffect) && deathDetected
                    && !DEATH_TRIGGERED.contains(id)) {
                DEATH_TRIGGERED.add(id);
                DEATHS.put(id, new DeathSequence(target.getX(), target.getY(), target.getZ(), shahedEffect));
                if (deathEffects) burst(client, target.getX(), target.getY() + 0.9, target.getZ());
            }
            if (target.isAlive() && health > 0.0f) DEATH_TRIGGERED.remove(id);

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
            if (sequence.age > (sequence.shahed ? 48 : 35)) {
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
            if (sequence.shahed && sequence.age <= 32) emitDroneExhaust(client, sequence);
            if (sequence.shahed && sequence.age == 33) impactBurst(client, sequence.x, sequence.y + 0.85, sequence.z);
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

    private static Vec3 dronePosition(DeathSequence sequence) {
        double progress = Math.min(1.0, sequence.age / 33.0);
        Vec3 start = new Vec3(sequence.x + 8.0, sequence.y + 5.5, sequence.z + 8.0);
        Vec3 end = new Vec3(sequence.x, sequence.y + 0.9, sequence.z);
        return start.lerp(end, progress);
    }

    private static Vec3 droneForward(DeathSequence sequence) {
        Vec3 end = new Vec3(sequence.x, sequence.y + 0.9, sequence.z);
        return end.subtract(new Vec3(sequence.x + 8.0, sequence.y + 5.5, sequence.z + 8.0)).normalize();
    }

    private static void emitDroneExhaust(Minecraft client, DeathSequence sequence) {
        Vec3 center = dronePosition(sequence);
        Vec3 forward = droneForward(sequence);
        Vec3 exhaust = center.subtract(forward.scale(1.0));
        if (sequence.age % 2 == 0) {
            client.level.addParticle(ParticleTypes.LARGE_SMOKE, exhaust.x, exhaust.y, exhaust.z,
                    -forward.x * 0.025, -forward.y * 0.025, -forward.z * 0.025);
            client.level.addParticle(ParticleTypes.SMOKE,
                    exhaust.x - forward.x * 0.35, exhaust.y - forward.y * 0.35, exhaust.z - forward.z * 0.35,
                    -forward.x * 0.04, -forward.y * 0.04, -forward.z * 0.04);
        }
    }

    // Render a recognizable, dark delta-wing Shahed-136-style airframe as client-only 3D geometry.
    private static void renderDrones(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        boolean any = DEATHS.values().stream().anyMatch(s -> s.shahed && s.age <= 32);
        if (!any) return;

        Vec3 camera = client.gameRenderer.getMainCamera().position();
        PoseStack matrices = context.matrices();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        context.commandQueue().submitCustomGeometry(matrices, RenderTypes.lines(), (pose, consumer) -> {
            for (DeathSequence sequence : DEATHS.values()) {
                if (!sequence.shahed || sequence.age > 32) continue;
                drawShahed136(pose, consumer, dronePosition(sequence), droneForward(sequence));
            }
        });
        matrices.popPose();
    }

    private static void drawShahed136(PoseStack.Pose pose, VertexConsumer out, Vec3 center, Vec3 forward) {
        Vec3 worldUp = new Vec3(0.0, 1.0, 0.0);
        Vec3 side = forward.cross(worldUp);
        if (side.lengthSqr() < 1.0E-5) side = new Vec3(1.0, 0.0, 0.0);
        side = side.normalize();
        Vec3 up = side.cross(forward).normalize();

        // Local model coordinates: forward, lateral span, and vertical height.
        Vec3 nose = modelPoint(center, forward, side, up, 1.05, 0.0, 0.0);
        Vec3 rootFront = modelPoint(center, forward, side, up, 0.38, 0.0, 0.025);
        Vec3 tail = modelPoint(center, forward, side, up, -0.95, 0.0, 0.0);
        Vec3 leftTip = modelPoint(center, forward, side, up, -0.28, -1.35, 0.015);
        Vec3 rightTip = modelPoint(center, forward, side, up, -0.28, 1.35, 0.015);
        Vec3 leftRear = modelPoint(center, forward, side, up, -0.82, -0.58, 0.015);
        Vec3 rightRear = modelPoint(center, forward, side, up, -0.82, 0.58, 0.015);

        // Outer delta-wing outline and tapered fuselage.
        droneLine(pose, out, nose, leftTip, 112, 112, 122);
        droneLine(pose, out, nose, rightTip, 112, 112, 122);
        droneLine(pose, out, leftTip, leftRear, 92, 92, 102);
        droneLine(pose, out, rightTip, rightRear, 92, 92, 102);
        droneLine(pose, out, leftRear, tail, 112, 112, 122);
        droneLine(pose, out, rightRear, tail, 112, 112, 122);
        droneLine(pose, out, nose, tail, 145, 145, 152);

        // Wing spars, engine housing, rear propeller and small vertical stabilizer.
        Vec3 leftRoot = modelPoint(center, forward, side, up, 0.28, -0.38, 0.035);
        Vec3 rightRoot = modelPoint(center, forward, side, up, 0.28, 0.38, 0.035);
        droneLine(pose, out, leftRoot, leftRear, 80, 80, 90);
        droneLine(pose, out, rightRoot, rightRear, 80, 80, 90);
        Vec3 engineTop = modelPoint(center, forward, side, up, -0.48, 0.0, 0.16);
        Vec3 engineBase = modelPoint(center, forward, side, up, -0.82, 0.0, -0.10);
        droneLine(pose, out, engineTop, engineBase, 125, 125, 132);
        Vec3 finTip = modelPoint(center, forward, side, up, -0.72, 0.0, 0.36);
        droneLine(pose, out, engineTop, finTip, 110, 110, 118);
        droneLine(pose, out, finTip, tail, 110, 110, 118);
        Vec3 propLeft = modelPoint(center, forward, side, up, -1.02, -0.22, 0.0);
        Vec3 propRight = modelPoint(center, forward, side, up, -1.02, 0.22, 0.0);
        droneLine(pose, out, propLeft, propRight, 155, 155, 165);
    }

    private static Vec3 modelPoint(Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                                   double longitudinal, double lateral, double vertical) {
        return center.add(forward.scale(longitudinal * 1.45)).add(side.scale(lateral * 1.45)).add(up.scale(vertical * 1.45));
    }

    private static void droneLine(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b,
                                  int red, int green, int blue) {
        out.addVertex(pose.pose(), (float) a.x, (float) a.y, (float) a.z)
                .setColor(red, green, blue, 255).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(3.0f);
        out.addVertex(pose.pose(), (float) b.x, (float) b.y, (float) b.z)
                .setColor(red, green, blue, 255).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(2.0f);
    }

    private static void impactBurst(Minecraft client, double x, double y, double z) {
        int count = 10 + ClientSettings.animationIntensity() * 6;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0 * i / count;
            double speed = 0.035 + ClientSettings.animationSpeed() * 0.012;
            client.level.addParticle(ParticleTypes.LARGE_SMOKE, x, y, z,
                    Math.cos(angle) * speed, 0.025 + speed, Math.sin(angle) * speed);
        }
        client.level.addParticle(ParticleTypes.EXPLOSION, x, y, z, 0.0, 0.0, 0.0);
        client.level.addParticle(ParticleTypes.POOF, x, y, z, 0.0, 0.08, 0.0);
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
        private final boolean shahed;
        private int age;
        private DeathSequence(double x, double y, double z, boolean shahed) {
            this.x = x; this.y = y; this.z = z; this.shahed = shahed;
        }
    }
}
