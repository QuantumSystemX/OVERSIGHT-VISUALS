package dev.oversight.visuals.cosmetic;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class OversightCapeModel {
    private static final String[][] LETTERS = {
            {".##.", "#..#", "#..#", "#..#", "#..#", "#..#", ".##."},
            {"#..#", "#..#", "#..#", "#..#", ".##.", ".##.", "..#."},
            {"####", "#...", "#...", "###.", "#...", "#...", "####"},
            {"###.", "#..#", "#..#", "###.", "#.#.", "#..#", "#..#"},
            {".###", "#...", "#...", ".##.", "...#", "...#", "###."},
            {"####", "..#.", "..#.", "..#.", "..#.", "..#.", "####"},
            {".##.", "#..#", "#...", "#.##", "#..#", "#..#", ".###"},
            {"#..#", "#..#", "#..#", "####", "#..#", "#..#", "#..#"},
            {"####", "..#.", "..#.", "..#.", "..#.", "..#.", "..#."}
    };

    private OversightCapeModel() {
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Vanilla cape proportions and attachment point: 10 x 16 x 1,
        // mounted at the upper back and rotated to face away from the player.
        PartPose capePose = PartPose.offsetAndRotation(
                0.0F, 0.0F, 2.0F, 0.0F, (float) Math.PI, 0.0F
        );

        root.addOrReplaceChild("cape",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5.0F, 0.0F, -1.0F, 10.0F, 16.0F, 1.0F),
                capePose);

        CubeListBuilder logo = CubeListBuilder.create().texOffs(0, 0);
        float pixel = 0.20F;
        float startX = -4.4F;
        float startY = 6.0F;

        // Mirror the logo in model space so it reads normally on the
        // outward-facing side after the vanilla 180-degree cape rotation.
        for (int letter = 0; letter < LETTERS.length; letter++) {
            for (int row = 0; row < 7; row++) {
                for (int column = 0; column < 4; column++) {
                    if (LETTERS[letter][row].charAt(column) == '#') {
                        int mirroredLetter = LETTERS.length - 1 - letter;
                        int mirroredColumn = 3 - column;
                        float x = startX + mirroredLetter * 1.0F + mirroredColumn * pixel;
                        float y = startY + row * pixel;
                        logo = logo.addBox(x, y, -1.06F, pixel, pixel, 0.06F);
                    }
                }
            }
        }

        root.addOrReplaceChild("logo", logo, capePose);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
