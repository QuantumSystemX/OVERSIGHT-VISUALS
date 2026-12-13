package dev.oversight.visuals.utility;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public final class UtilityFeatureController {
    private UtilityFeatureController() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(UtilityFeatureController::tick);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.screen != null || !enabled("auto_sprint")) {
            return;
        }

        boolean movingForward = client.options.keyUp.isDown();
        boolean sprintKeyHeld = client.options.keySprint.isDown();
        boolean sneaking = client.options.keyShift.isDown();
        boolean hasFood = client.player.getFoodData().getFoodLevel() > 6;
        boolean usingItem = client.player.isUsingItem();

        if (movingForward && !sprintKeyHeld && !sneaking && hasFood && !usingItem) {
            client.player.setSprinting(true);
        }
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id)
                .map(Module::isEnabled)
                .orElse(false);
    }
}
