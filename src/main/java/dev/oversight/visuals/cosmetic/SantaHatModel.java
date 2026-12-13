package dev.oversight.visuals.cosmetic;

import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;

public final class SantaHatModel {
    private SantaHatModel() {
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("brim",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.5F, -9.0F, -4.5F, 9.0F, 2.0F, 9.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("crown_lower",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.5F, -12.0F, -3.5F, 7.0F, 3.0F, 7.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("crown_tip",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.5F, -14.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("pom",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.5F, -16.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("gold_base",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.5F, -10.0F, -4.5F, 9.0F, 1.5F, 9.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("gold_point_north",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.0F, -13.0F, -4.0F, 2.0F, 3.0F, 2.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("gold_point_south",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.0F, -13.0F, 2.0F, 2.0F, 3.0F, 2.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("gold_point_east",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(2.0F, -13.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("gold_point_west",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -13.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 32, 32);
    }
}
