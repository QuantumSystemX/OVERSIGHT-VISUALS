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
import net.minecraft.world.entity.LivingEntity;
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
            DEATH_TRIGGERED.clear();
            return;
        }

        ambientTick++;
        boolean trackDeaths = deathAnimation || deathEffects || shahedEffect;
        Set<UUID> seenEntities = trackDeaths ? new HashSet<>() : Set.of();
        // Track all rendered living entities so the Shahed effect also reacts to mob deaths.
        for (net.minecraft.world.entity.Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity target)) continue;

            boolean isPlayer = target instanceof Player;
            if (!isPlayer && !shahedEffect) continue;

            UUID id = target.getUUID();
            if (trackDeaths) seenEntities.add(id);
            float health = target.getHealth();
            Float previous = trackDeaths ? LAST_HEALTH.put(id, health) : null;
            boolean deathDetected = trackDeaths && ((previous != null && previous > 0.0f && health <= 0.0f)
                    || target.isDeadOrDying());

            boolean triggerDeathVisual = shahedEffect || (isPlayer && (deathAnimation || deathEffects));
            if (triggerDeathVisual && deathDetected && !DEATH_TRIGGERED.contains(id)) {
                DEATH_TRIGGERED.add(id);
                boolean showPlayerDeathAnimation = isPlayer && deathAnimation;
                boolean showPlayerDeathEffects = isPlayer && deathEffects;
                DEATHS.put(id, new DeathSequence(target.getX(), target.getY(), target.getZ(),
                        shahedEffect, showPlayerDeathAnimation, showPlayerDeathEffects));
                if (showPlayerDeathEffects) burst(client, target.getX(), target.getY() + 0.9, target.getZ());
            }
            if (target.isAlive() && health > 0.0f) DEATH_TRIGGERED.remove(id);

            if (playerAnimations && target instanceof Player player && player != client.player && target.isAlive()
                    && ambientTick % Math.max(2, 12 - ClientSettings.animationSpeed() * 2) == 0) {
                double lift = 0.015 * ClientSettings.animationSmoothness();
                client.level.addParticle(ParticleTypes.END_ROD,
                        target.getX(), target.getY() + 0.15 + client.level.random.nextDouble() * 1.4,
                        target.getZ(), 0.0, lift, 0.0);
            }
        }
        if (trackDeaths) {
            LAST_HEALTH.keySet().removeIf(id -> !seenEntities.contains(id));
            DEATH_TRIGGERED.removeIf(id -> !seenEntities.contains(id) && !DEATHS.containsKey(id));
        } else {
            LAST_HEALTH.clear();
            DEATH_TRIGGERED.clear();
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
            if (sequence.deathAnimation && sequence.age % Math.max(1, 6 - ClientSettings.animationSpeed()) == 0) {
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
            if (sequence.deathEffects && sequence.age % 3 == 0) {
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
        double eased = progress * progress * (3.0 - 2.0 * progress);
        Vec3 start = new Vec3(sequence.x + 8.0, sequence.y + 5.5, sequence.z + 8.0);
        Vec3 end = new Vec3(sequence.x, sequence.y + 0.9, sequence.z);
        Vec3 base = start.lerp(end, eased);
        // A shallow curved approach makes the aircraft visibly bank toward the target.
        return base.add(Math.sin(progress * Math.PI) * 0.42, Math.sin(progress * Math.PI) * 0.28, 0.0);
    }

    private static Vec3 droneForward(DeathSequence sequence) {
        double progress = Math.min(1.0, sequence.age / 33.0);
        Vec3 start = new Vec3(sequence.x + 8.0, sequence.y + 5.5, sequence.z + 8.0);
        Vec3 end = new Vec3(sequence.x, sequence.y + 0.9, sequence.z);
        Vec3 tangent = end.subtract(start).add(
                Math.cos(progress * Math.PI) * 0.42 * Math.PI,
                Math.cos(progress * Math.PI) * 0.28 * Math.PI, 0.0);
        return tangent.normalize();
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

    // Render a filled, recognizable delta-wing airframe, with a separate dark outline.
    private static void renderDrones(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        boolean any = DEATHS.values().stream().anyMatch(s -> s.shahed && s.age <= 32);
        if (!any) return;

        Vec3 camera = client.gameRenderer.getMainCamera().position();
        PoseStack matrices = context.matrices();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        context.commandQueue().submitCustomGeometry(matrices, RenderTypes.debugFilledBox(), (pose, consumer) -> {
            for (DeathSequence sequence : DEATHS.values()) {
                if (!sequence.shahed || sequence.age > 32) continue;
                drawShahed136(pose, consumer, null, dronePosition(sequence), droneForward(sequence), sequence.age);
            }
        });
        context.commandQueue().submitCustomGeometry(matrices, RenderTypes.lines(), (pose, consumer) -> {
            for (DeathSequence sequence : DEATHS.values()) {
                if (!sequence.shahed || sequence.age > 32) continue;
                drawShahed136(pose, null, consumer, dronePosition(sequence), droneForward(sequence), sequence.age);
            }
        });
        matrices.popPose();
    }

    private static void drawShahed136(PoseStack.Pose pose, VertexConsumer fill, VertexConsumer outline,
                                      Vec3 center, Vec3 forward, int age) {
        Vec3 worldUp = new Vec3(0.0, 1.0, 0.0);
        Vec3 side = forward.cross(worldUp);
        if (side.lengthSqr() < 1.0E-5) side = new Vec3(1.0, 0.0, 0.0);
        side = side.normalize();
        Vec3 up = side.cross(forward).normalize();

        Vec3 nose = modelPoint(center, forward, side, up, 1.05, 0.0, 0.0);
        Vec3 tail = modelPoint(center, forward, side, up, -0.95, 0.0, 0.0);
        Vec3 leftTip = modelPoint(center, forward, side, up, -0.28, -1.35, 0.48);
        Vec3 rightTip = modelPoint(center, forward, side, up, -0.28, 1.35, 0.48);
        Vec3 leftRear = modelPoint(center, forward, side, up, -0.82, -0.58, 0.015);
        Vec3 rightRear = modelPoint(center, forward, side, up, -0.82, 0.58, 0.015);

        if (fill != null) {
            Vec3 wingNoseTop = modelPoint(center, forward, side, up, 1.05, 0.0, 0.045);
            Vec3 leftTipTop = modelPoint(center, forward, side, up, -0.28, -1.35, 0.48);
            Vec3 rightTipTop = modelPoint(center, forward, side, up, -0.28, 1.35, 0.48);
            Vec3 leftRearTop = modelPoint(center, forward, side, up, -0.82, -0.58, 0.045);
            Vec3 rightRearTop = modelPoint(center, forward, side, up, -0.82, 0.58, 0.045);
            Vec3 tailTop = modelPoint(center, forward, side, up, -0.95, 0.0, 0.045);
            Vec3 wingNoseBottom = modelPoint(center, forward, side, up, 1.05, 0.0, -0.025);
            Vec3 leftTipBottom = modelPoint(center, forward, side, up, -0.28, -1.35, 0.41);
            Vec3 rightTipBottom = modelPoint(center, forward, side, up, -0.28, 1.35, 0.41);
            Vec3 leftRearBottom = modelPoint(center, forward, side, up, -0.82, -0.58, -0.025);
            Vec3 rightRearBottom = modelPoint(center, forward, side, up, -0.82, 0.58, -0.025);
            Vec3 tailBottom = modelPoint(center, forward, side, up, -0.95, 0.0, -0.025);

            // Broad, filled delta wings: top and underside on both sides.
            droneQuad(pose, fill, wingNoseTop, leftTipTop, leftRearTop, tailTop, 19, 21, 24);
            droneQuad(pose, fill, wingNoseTop, tailTop, rightRearTop, rightTipTop, 15, 17, 20);
            droneQuad(pose, fill, wingNoseBottom, tailBottom, leftRearBottom, leftTipBottom, 8, 9, 11);
            droneQuad(pose, fill, wingNoseBottom, rightTipBottom, rightRearBottom, tailBottom, 10, 11, 13);

            // Tapered central fuselage, assembled from filled panels.
            Vec3 fTop = modelPoint(center, forward, side, up, 0.82, 0.0, 0.105);
            Vec3 fBottom = modelPoint(center, forward, side, up, 0.82, 0.0, -0.075);
            Vec3 fLeft = modelPoint(center, forward, side, up, 0.72, -0.13, 0.0);
            Vec3 fRight = modelPoint(center, forward, side, up, 0.72, 0.13, 0.0);
            Vec3 mTop = modelPoint(center, forward, side, up, -0.72, 0.0, 0.115);
            Vec3 mBottom = modelPoint(center, forward, side, up, -0.72, 0.0, -0.085);
            Vec3 mLeft = modelPoint(center, forward, side, up, -0.72, -0.14, 0.0);
            Vec3 mRight = modelPoint(center, forward, side, up, -0.72, 0.14, 0.0);
            droneQuad(pose, fill, fTop, fLeft, mLeft, mTop, 25, 27, 30);
            droneQuad(pose, fill, fTop, mTop, mRight, fRight, 20, 22, 25);
            droneQuad(pose, fill, fLeft, fBottom, mBottom, mLeft, 9, 10, 12);
            droneQuad(pose, fill, fRight, mRight, mBottom, fBottom, 8, 9, 11);
            droneQuad(pose, fill, fTop, fRight, fBottom, fLeft, 18, 20, 23);
            droneQuad(pose, fill, mTop, mLeft, mBottom, mRight, 12, 13, 16);

            // Raised rear engine cowling and vertical tail fin.
            Vec3 engineFrontTop = modelPoint(center, forward, side, up, -0.42, 0.0, 0.19);
            Vec3 engineFrontLeft = modelPoint(center, forward, side, up, -0.42, -0.16, 0.08);
            Vec3 engineFrontRight = modelPoint(center, forward, side, up, -0.42, 0.16, 0.08);
            Vec3 engineRearTop = modelPoint(center, forward, side, up, -0.91, 0.0, 0.17);
            Vec3 engineRearLeft = modelPoint(center, forward, side, up, -0.91, -0.13, 0.07);
            Vec3 engineRearRight = modelPoint(center, forward, side, up, -0.91, 0.13, 0.07);
            droneQuad(pose, fill, engineFrontTop, engineFrontLeft, engineRearLeft, engineRearTop, 28, 30, 33);
            droneQuad(pose, fill, engineFrontTop, engineRearTop, engineRearRight, engineFrontRight, 21, 23, 26);
            droneQuad(pose, fill, engineFrontLeft, engineFrontRight, engineRearRight, engineRearLeft, 9, 10, 12);

            Vec3 finBaseFront = modelPoint(center, forward, side, up, -0.48, 0.0, 0.13);
            Vec3 finBaseRear = modelPoint(center, forward, side, up, -0.94, 0.0, 0.13);
            Vec3 finTip = modelPoint(center, forward, side, up, -0.76, 0.0, 0.55);
            Vec3 finTipBack = modelPoint(center, forward, side, up, -0.88, 0.0, 0.48);
            droneQuad(pose, fill, finBaseFront, finTip, finTipBack, finBaseRear, 30, 32, 35);
            droneQuad(pose, fill,
                    modelPoint(center, forward, side, up, -0.48, -0.025, 0.13),
                    modelPoint(center, forward, side, up, -0.94, -0.025, 0.13),
                    modelPoint(center, forward, side, up, -0.88, 0.025, 0.48),
                    modelPoint(center, forward, side, up, -0.76, 0.025, 0.55), 12, 13, 16);

            // Two solid propeller blades at the rear.
            double propellerAngle = age * 0.82;
            double bladeSide = Math.cos(propellerAngle) * 0.30;
            double bladeUp = Math.sin(propellerAngle) * 0.30;
            Vec3 propA = modelPoint(center, forward, side, up, -1.08, -bladeSide, -bladeUp);
            Vec3 propB = modelPoint(center, forward, side, up, -1.08, bladeSide, bladeUp);
            Vec3 propC = modelPoint(center, forward, side, up, -1.08, -bladeSide * 0.13, -bladeUp * 0.13);
            Vec3 propD = modelPoint(center, forward, side, up, -1.08, bladeSide * 0.13, bladeUp * 0.13);
            droneQuad(pose, fill, propA, propC, propD, propB, 35, 37, 40);

            // Faceted nose section and tapered front fairing.
            Vec3 noseTip = modelPoint(center, forward, side, up, 1.19, 0.0, 0.0);
            Vec3 noseTop = modelPoint(center, forward, side, up, 0.78, 0.0, 0.105);
            Vec3 noseLeft = modelPoint(center, forward, side, up, 0.78, -0.105, 0.0);
            Vec3 noseRight = modelPoint(center, forward, side, up, 0.78, 0.105, 0.0);
            Vec3 noseBottom = modelPoint(center, forward, side, up, 0.78, 0.0, -0.075);
            droneQuad(pose, fill, noseTip, noseLeft, noseTop, noseTop, 25, 27, 29);
            droneQuad(pose, fill, noseTip, noseTop, noseRight, noseRight, 32, 34, 37);
            droneQuad(pose, fill, noseTip, noseRight, noseBottom, noseBottom, 11, 12, 14);
            droneQuad(pose, fill, noseTip, noseBottom, noseLeft, noseLeft, 8, 9, 11);

            // Matte olive-gray access panels and subtle wing control-surface breaks.
            Vec3 leftPanelA = modelPoint(center, forward, side, up, 0.05, -0.16, 0.052);
            Vec3 leftPanelB = modelPoint(center, forward, side, up, -0.52, -0.92, 0.052);
            Vec3 leftPanelC = modelPoint(center, forward, side, up, -0.66, -0.78, 0.052);
            Vec3 leftPanelD = modelPoint(center, forward, side, up, -0.12, -0.12, 0.052);
            droneQuad(pose, fill, leftPanelA, leftPanelB, leftPanelC, leftPanelD, 24, 26, 23);
            Vec3 rightPanelA = modelPoint(center, forward, side, up, 0.05, 0.16, 0.052);
            Vec3 rightPanelB = modelPoint(center, forward, side, up, -0.12, 0.12, 0.052);
            Vec3 rightPanelC = modelPoint(center, forward, side, up, -0.66, 0.78, 0.052);
            Vec3 rightPanelD = modelPoint(center, forward, side, up, -0.52, 0.92, 0.052);
            droneQuad(pose, fill, rightPanelA, rightPanelB, rightPanelC, rightPanelD, 21, 23, 20);

            // Rear pusher-motor housing and propeller hub.
            Vec3 hubFront = modelPoint(center, forward, side, up, -0.96, 0.0, 0.0);
            Vec3 hubBack = modelPoint(center, forward, side, up, -1.19, 0.0, 0.0);
            Vec3 hubTop = modelPoint(center, forward, side, up, -1.08, 0.0, 0.105);
            Vec3 hubBottom = modelPoint(center, forward, side, up, -1.08, 0.0, -0.105);
            Vec3 hubLeft = modelPoint(center, forward, side, up, -1.08, -0.105, 0.0);
            Vec3 hubRight = modelPoint(center, forward, side, up, -1.08, 0.105, 0.0);
            droneQuad(pose, fill, hubFront, hubTop, hubLeft, hubLeft, 39, 41, 44);
            droneQuad(pose, fill, hubFront, hubRight, hubTop, hubTop, 29, 31, 34);
            droneQuad(pose, fill, hubFront, hubBottom, hubRight, hubRight, 48, 50, 54);
            droneQuad(pose, fill, hubFront, hubLeft, hubBottom, hubBottom, 10, 11, 13);
            droneQuad(pose, fill, hubBack, hubTop, hubRight, hubRight, 17, 19, 22);


        }

        if (outline != null) {
            droneLine(pose, outline, nose, leftTip, 72, 75, 80);
            droneLine(pose, outline, nose, rightTip, 72, 75, 80);
            droneLine(pose, outline, leftTip, leftRear, 47, 50, 55);
            droneLine(pose, outline, rightTip, rightRear, 47, 50, 55);
            droneLine(pose, outline, leftRear, tail, 59, 62, 67);
            droneLine(pose, outline, rightRear, tail, 59, 62, 67);
            droneLine(pose, outline, nose, tail, 82, 85, 90);
            double propellerAngle = age * 0.82;
            Vec3 propLeft = modelPoint(center, forward, side, up, -1.08,
                    -Math.cos(propellerAngle) * 0.30, -Math.sin(propellerAngle) * 0.30);
            Vec3 propRight = modelPoint(center, forward, side, up, -1.08,
                    Math.cos(propellerAngle) * 0.30, Math.sin(propellerAngle) * 0.30);
            droneLine(pose, outline, propLeft, propRight, 94, 97, 102);
            Vec3 noseTip = modelPoint(center, forward, side, up, 1.19, 0.0, 0.0);
            Vec3 noseRingTop = modelPoint(center, forward, side, up, 0.78, 0.0, 0.105);
            Vec3 noseRingLeft = modelPoint(center, forward, side, up, 0.78, -0.105, 0.0);
            Vec3 noseRingRight = modelPoint(center, forward, side, up, 0.78, 0.105, 0.0);
            Vec3 noseRingBottom = modelPoint(center, forward, side, up, 0.78, 0.0, -0.075);
            droneLine(pose, outline, noseTip, noseRingTop, 58, 60, 64);
            droneLine(pose, outline, noseTip, noseRingLeft, 105, 107, 111);
            droneLine(pose, outline, noseTip, noseRingRight, 125, 127, 131);
            droneLine(pose, outline, noseTip, noseRingBottom, 42, 44, 47);
            droneLine(pose, outline,
                    modelPoint(center, forward, side, up, -0.96, 0.0, 0.0),
                    modelPoint(center, forward, side, up, -1.19, 0.0, 0.0), 155, 157, 162);
            droneLine(pose, outline,
                    modelPoint(center, forward, side, up, -0.52, -0.92, 0.055),
                    modelPoint(center, forward, side, up, -0.66, -0.78, 0.055), 91, 94, 86);
            droneLine(pose, outline,
                    modelPoint(center, forward, side, up, -0.52, 0.92, 0.055),
                    modelPoint(center, forward, side, up, -0.66, 0.78, 0.055), 91, 94, 86);
        }
    }

    private static void droneQuad(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                                  int red, int green, int blue) {
        out.addVertex(pose.pose(), (float) a.x, (float) a.y, (float) a.z).setColor(red, green, blue, 255);
        out.addVertex(pose.pose(), (float) b.x, (float) b.y, (float) b.z).setColor(red, green, blue, 255);
        out.addVertex(pose.pose(), (float) c.x, (float) c.y, (float) c.z).setColor(red, green, blue, 255);
        out.addVertex(pose.pose(), (float) d.x, (float) d.y, (float) d.z).setColor(red, green, blue, 255);
    }

    private static Vec3 modelPoint(Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                                   double longitudinal, double lateral, double vertical) {
        // Uniformly reduce the entire model while keeping its proportions.
        double scale = 0.82;
        return center.add(forward.scale(longitudinal * scale))
                .add(side.scale(lateral * scale))
                .add(up.scale(vertical * scale));
    }

    private static void droneLine(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b,
                                  int red, int green, int blue) {
        out.addVertex(pose.pose(), (float) a.x, (float) a.y, (float) a.z)
                .setColor(red, green, blue, 255).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(3.0f);
        out.addVertex(pose.pose(), (float) b.x, (float) b.y, (float) b.z)
                .setColor(red, green, blue, 255).setNormal(0.0f, 1.0f, 0.0f).setLineWidth(3.0f);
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
        private final boolean deathAnimation;
        private final boolean deathEffects;
        private int age;
        private DeathSequence(double x, double y, double z, boolean shahed,
                             boolean deathAnimation, boolean deathEffects) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.shahed = shahed;
            this.deathAnimation = deathAnimation;
            this.deathEffects = deathEffects;
        }
    }
}
