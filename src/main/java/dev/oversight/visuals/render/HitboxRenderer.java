package dev.oversight.visuals.render;

import dev.oversight.visuals.OversightVisualsClient;
import dev.oversight.visuals.module.Module;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public final class HitboxRenderer {
    private HitboxRenderer() { }

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.level == null || !enabled("hitbox_highlight")) return;
            if (!(client.hitResult instanceof EntityHitResult hit)) return;
            Entity entity = hit.getEntity();
            if (entity == client.player || !entity.isAlive()) return;

            Vec3 camera = client.gameRenderer.getMainCamera().position();
            AABB box = entity.getBoundingBox().inflate(0.025);
            PoseStack matrices = context.matrices();
            matrices.pushPose();
            matrices.translate(-camera.x, -camera.y, -camera.z);
            context.commandQueue().submitCustomGeometry(matrices, RenderTypes.lines(),
                    (pose, consumer) -> drawBox(pose, consumer, box));
            matrices.popPose();
        });
    }

    private static void drawBox(PoseStack.Pose pose, VertexConsumer out, AABB b) {
        double x0=b.minX, y0=b.minY, z0=b.minZ, x1=b.maxX, y1=b.maxY, z1=b.maxZ;
        edge(pose,out,x0,y0,z0,x1,y0,z0); edge(pose,out,x1,y0,z0,x1,y0,z1);
        edge(pose,out,x1,y0,z1,x0,y0,z1); edge(pose,out,x0,y0,z1,x0,y0,z0);
        edge(pose,out,x0,y1,z0,x1,y1,z0); edge(pose,out,x1,y1,z0,x1,y1,z1);
        edge(pose,out,x1,y1,z1,x0,y1,z1); edge(pose,out,x0,y1,z1,x0,y1,z0);
        edge(pose,out,x0,y0,z0,x0,y1,z0); edge(pose,out,x1,y0,z0,x1,y1,z0);
        edge(pose,out,x1,y0,z1,x1,y1,z1); edge(pose,out,x0,y0,z1,x0,y1,z1);
    }

    private static void edge(PoseStack.Pose pose, VertexConsumer out,
                             double ax,double ay,double az,double bx,double by,double bz) {
        // RenderTypes.lines requires NORMAL and LINE_WIDTH on every vertex.
        out.addVertex(pose.pose(),(float)ax,(float)ay,(float)az)
                .setColor(190,105,255,255)
                .setNormal(0.0f,1.0f,0.0f)
                .setLineWidth(1.0f);
        out.addVertex(pose.pose(),(float)bx,(float)by,(float)bz)
                .setColor(190,105,255,255)
                .setNormal(0.0f,1.0f,0.0f)
                .setLineWidth(1.0f);
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager()!=null
                && OversightVisualsClient.getModuleManager().get(id).map(Module::isEnabled).orElse(false);
    }
}
