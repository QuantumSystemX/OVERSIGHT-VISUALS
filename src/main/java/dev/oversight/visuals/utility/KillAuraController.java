package dev.oversight.visuals.utility;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class KillAuraController {
    private static final double RANGE = 3.2D;
    private static final double MIN_LOOK_DOT = 0.6427876097D; // 50 degrees

    private static Player lastPlayer;
    private static boolean waitingForRecharge;

    private KillAuraController() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(KillAuraController::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null) {
            lastPlayer = null;
            waitingForRecharge = false;
            return;
        }

        Player player = client.player;
        if (player != lastPlayer) {
            lastPlayer = player;
            waitingForRecharge = false;
        }

        if (!enabled() || client.level == null || client.gameMode == null
                || client.screen != null || player.isSpectator() || player.isDeadOrDying()) {
            waitingForRecharge = false;
            return;
        }

        // A new attack is allowed only after the vanilla attack meter has recharged.
        if (player.getAttackStrengthScale(0.0F) < 1.0F) {
            waitingForRecharge = false;
            return;
        }
        if (waitingForRecharge) return;

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        AABB searchBox = player.getBoundingBox().inflate(RANGE);

        LivingEntity target = client.level.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> isValidTarget(player, entity, eye, look)
        ).stream().min((first, second) ->
                Double.compare(player.distanceToSqr(first), player.distanceToSqr(second))
        ).orElse(null);

        if (target == null) return;

        client.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND);
        player.resetAttackStrengthTicker();
        waitingForRecharge = true;
    }

    private static boolean isValidTarget(Player player, LivingEntity target, Vec3 eye, Vec3 look) {
        if (target == player || !target.isAlive() || target.isSpectator()
                || player.isAlliedTo(target)) return false;
        // Target players and every living mob, including passive animals.
        if (!player.hasLineOfSight(target)) return false;

        Vec3 toTarget = target.getBoundingBox().getCenter().subtract(eye);
        if (toTarget.lengthSqr() < 1.0E-6D) return true;
        return look.dot(toTarget.normalize()) >= MIN_LOOK_DOT;
    }

    private static boolean enabled() {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get("killaura")
                .map(Module::isEnabled)
                .orElse(false);
    }
}
