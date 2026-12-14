package dev.oversight.visuals.cosmetic;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.Blocks;
import com.mojang.blaze3d.vertex.PoseStack;

public final class SantaHatLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final int RED = 0xFFD52B35;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GOLD = 0xFFFFC928;

    private final ModelPart brim;
    private final ModelPart crownLower;
    private final ModelPart crownTip;
    private final ModelPart pom;
    private final ModelPart goldBase;
    private final ModelPart goldPointNorth;
    private final ModelPart goldPointSouth;
    private final ModelPart goldPointEast;
    private final ModelPart goldPointWest;

    public SantaHatLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, ModelPart root) {
        super(parent);
        this.brim = root.getChild("brim");
        this.crownLower = root.getChild("crown_lower");
        this.crownTip = root.getChild("crown_tip");
        this.pom = root.getChild("pom");
        this.goldBase = root.getChild("gold_base");
        this.goldPointNorth = root.getChild("gold_point_north");
        this.goldPointSouth = root.getChild("gold_point_south");
        this.goldPointEast = root.getChild("gold_point_east");
        this.goldPointWest = root.getChild("gold_point_west");
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector queue, int light,
                       AvatarRenderState state, float limbAngle, float limbDistance) {
        if (state.isInvisible) return;
        boolean santaEnabled = state.showHat && isEnabled("santa_hat");
        boolean crownEnabled = isEnabled("golden_crown");
        if (!santaEnabled && !crownEnabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        TextureAtlasSprite wool = client.getBlockRenderer().getBlockModelShaper()
                .getParticleIcon(Blocks.WHITE_WOOL.defaultBlockState());
        RenderType renderType = RenderTypes.entityCutoutNoCull(wool.atlasLocation());

        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);

        if (santaEnabled) {
            queue.submitModelPart(brim, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, WHITE, null, 0);
            queue.submitModelPart(crownLower, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, RED, null, 0);
            queue.submitModelPart(crownTip, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, RED, null, 0);
            queue.submitModelPart(pom, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, WHITE, null, 0);
        }

        if (crownEnabled) {
            queue.submitModelPart(goldBase, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, GOLD, null, 0);
            queue.submitModelPart(goldPointNorth, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, GOLD, null, 0);
            queue.submitModelPart(goldPointSouth, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, GOLD, null, 0);
            queue.submitModelPart(goldPointEast, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, GOLD, null, 0);
            queue.submitModelPart(goldPointWest, poseStack, renderType, light, OverlayTexture.NO_OVERLAY,
                    wool, false, false, GOLD, null, 0);
        }

        poseStack.popPose();
    }

    private static boolean isEnabled(String id) {
        return OversightVisualsClient.getModuleManager() != null
                && OversightVisualsClient.getModuleManager().get(id)
                .map(Module::isEnabled)
                .orElse(false);
    }
}
