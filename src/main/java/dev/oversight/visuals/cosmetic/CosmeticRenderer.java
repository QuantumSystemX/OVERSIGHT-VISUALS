package dev.oversight.visuals.cosmetic;

import dev.oversight.visuals.OversightVisualsClient;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;

public final class CosmeticRenderer {
    private static final ModelLayerLocation OVERSIGHT_CAPE_LAYER = new ModelLayerLocation(\n            Identifier.fromNamespaceAndPath(OversightVisualsClient.MOD_ID, "oversight_cape"),\n            "main"\n    );\n\n    private static final ModelLayerLocation SANTA_HAT_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(OversightVisualsClient.MOD_ID, "santa_hat"),
            "main"
    );

    private CosmeticRenderer() {
    }

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(SANTA_HAT_LAYER, SantaHatModel::createLayer);\n        EntityModelLayerRegistry.registerModelLayer(OVERSIGHT_CAPE_LAYER, OversightCapeModel::createLayer);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (entityType, entityRenderer, registrationHelper, context) -> {
                    if (entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {\n                        registrationHelper.register(new OversightCapeLayer(\n                                avatarRenderer,\n                                context.bakeLayer(OVERSIGHT_CAPE_LAYER)\n                        ));
                        registrationHelper.register(new SantaHatLayer(
                                avatarRenderer,
                                context.bakeLayer(SANTA_HAT_LAYER)
                        ));
                    }
                }
        );
    }
}
