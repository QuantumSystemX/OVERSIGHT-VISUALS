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

        root.addOrReplaceChild("cape",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5.0F, -11.0F, 2.0F, 10.0F, 16.0F, 0.35F),
                PartPose.ZERO);

        CubeListBuilder logo = CubeListBuilder.create().texOffs(0, 0);
        float pixel = 0.20F;
        float startX = -4.4F;
        float startY = -6.6F;
        for (int letter = 0; letter < LETTERS.length; letter++) {
            for (int row = 0; row < 7; row++) {
                for (int column = 0; column < 4; column++) {
                    if (LETTERS[letter][row].charAt(column) == '#') {
                        float x = startX + letter * 1.0F + column * pixel;
                        float y = startY + row * pixel;
                        logo = logo.addBox(x, y, 2.39F, pixel, pixel, 0.12F);
                    }
                }
            }
        }

        root.addOrReplaceChild("logo", logo, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }
}
