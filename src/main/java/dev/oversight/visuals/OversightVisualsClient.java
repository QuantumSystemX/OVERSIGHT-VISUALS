package dev.oversight.visuals;

import net.fabricmc.api.ClientModInitializer;
import dev.oversight.visuals.module.ModuleManager;

public final class OversightVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "oversight_visuals";
    private static ModuleManager moduleManager;

    @Override
    public void onInitializeClient() {
        moduleManager = new ModuleManager();
        moduleManager.registerDefaults();
    }

    public static ModuleManager getModuleManager() {
        return moduleManager;
    }
}
