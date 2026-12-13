package dev.oversight.visuals.cosmetic;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Cape geometry is oriented directly behind the player; logo pixels remain readable from behind.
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

        // Match Minecraft 1.21.11's PlayerCapeModel transform exactly.
        // The 180-degree local yaw turns the vanilla -Z box toward the back (+Z).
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

        // Mirror the complete inscription horizontally: reverse both letter order
        // and each glyph's pixel columns. Cape geometry and its motion stay unchanged.
        for (int letter = 0; letter < LETTERS.length; letter++) {
            int sourceLetter = LETTERS.length - 1 - letter;
            for (int row = 0; row < 7; row++) {
                for (int column = 0; column < 4; column++) {
                    int sourceColumn = 3 - column;
                    if (LETTERS[sourceLetter][row].charAt(sourceColumn) == '#') {
                        float x = startX + letter * 1.0F + column * pixel;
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
