package dev.oversight.visuals.cosmetic;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;

public final class OversightCapeLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final int PURPLE = 0xFF54208F;
    private static final int PINK = 0xFFFF72D2;
    private static final float DEG_TO_RAD = (float) Math.PI / 180.0F;

    private final ModelPart cape;
    private final ModelPart logo;

    public OversightCapeLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, ModelPart root) {
        super(parent);
        this.cape = root.getChild("cape");
        this.logo = root.getChild("logo");
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector queue, int light,
                       AvatarRenderState state, float limbAngle, float limbDistance) {
        if (!isEnabled() || state.isInvisible) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        TextureAtlasSprite concrete = client.getBlockRenderer().getBlockModelShaper()
                .getParticleIcon(Blocks.WHITE_CONCRETE.defaultBlockState());
        RenderType renderType = RenderTypes.entityCutoutNoCull(concrete.atlasLocation());

        // Reuse the interpolated motion values used by Minecraft's vanilla cape.
        // Reset first because this custom layer is not an EntityModel animation pass.
        Quaternionf capeMotion = new Quaternionf()
                .rotateY(-(float) Math.PI)
                .rotateX((6.0F + state.capeLean / 2.0F + state.capeFlap) * DEG_TO_RAD)
                .rotateZ(state.capeLean2 / 2.0F * DEG_TO_RAD)
                .rotateY((180.0F - state.capeLean2 / 2.0F) * DEG_TO_RAD);

        cape.resetPose();
        logo.resetPose();
        cape.rotateBy(capeMotion);
        logo.rotateBy(capeMotion);

        poseStack.pushPose();
        getParentModel().body.translateAndRotate(poseStack);
        queue.submitModelPart(cape, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                concrete, false, false, PURPLE, null, 0);
        queue.submitModelPart(logo, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                concrete, false, false, PINK, null, 0);
        poseStack.popPose();
    }

    private static boolean isEnabled() {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get("oversight_cape")
                .map(Module::isEnabled)
                .orElse(false);
    }
}
