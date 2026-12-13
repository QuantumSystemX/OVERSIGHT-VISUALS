package dev.oversight.visuals.mixin.client;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightTexture.class)
public abstract class FullBrightMixin {
    @Inject(method = "getBrightness(Lnet/minecraft/world/level/dimension/DimensionType;I)F",
            at = @At("HEAD"), cancellable = true)
    private static void oversight$forceDimensionBrightness(DimensionType dimensionType, int lightLevel,
                                                            CallbackInfoReturnable<Float> cir) {
        if (oversight$isEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "getBrightness(FI)F", at = @At("HEAD"), cancellable = true)
    private static void oversight$forceAmbientBrightness(float ambientLight, int lightLevel,
                                                         CallbackInfoReturnable<Float> cir) {
        if (oversight$isEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }

    private static boolean oversight$isEnabled() {
        if (OversightVisualsClient.getModuleManager() == null) {
            return false;
        }
        return OversightVisualsClient.getModuleManager()
                .get("fullbright")
                .map(Module::isEnabled)
                .orElse(false);
    }
}
