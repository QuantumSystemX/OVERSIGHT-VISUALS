package dev.oversight.visuals.utility;

import dev.oversight.visuals.OversightVisualsClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4fc;
import java.util.*;

public final class PulseVisualPortRenderer {
    private static final int LIMIT=96;
    private static final Map<Integer, ArrayDeque<Vec3>> PEARLS=new LinkedHashMap<>();
    private static final ArrayDeque<Vec3> PLAYER_TRAIL=new ArrayDeque<>();
    private static Object lastWorld;
    private static Vec3 lastPlayer;
    private static int tick;
    private PulseVisualPortRenderer() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PulseVisualPortRenderer::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(PulseVisualPortRenderer::render);
    }

    private static boolean enabled(String id) {
        return OversightVisualsClient.getModuleManager()!=null
                && OversightVisualsClient.getModuleManager().get(id).map(m->m.isEnabled()).orElse(false);
    }

    private static void tick(Minecraft mc) {
        if(mc.player==null || mc.level==null) {
            PEARLS.clear(); PLAYER_TRAIL.clear(); lastWorld=null; lastPlayer=null; return;
        }
        if(lastWorld!=mc.level) {
            PEARLS.clear(); PLAYER_TRAIL.clear(); lastWorld=mc.level; lastPlayer=null;
        }
        tick++;
        if(enabled("player_trails") && tick%2==0) {
            Vec3 p=mc.player.position().add(0,0.12,0);
            if(lastPlayer==null || p.distanceToSqr(lastPlayer)>0.0025) {
                PLAYER_TRAIL.addLast(p); lastPlayer=p;
                while(PLAYER_TRAIL.size()>LIMIT) PLAYER_TRAIL.removeFirst();
            }
        } else if(!enabled("player_trails")) { PLAYER_TRAIL.clear(); lastPlayer=null; }

        if(enabled("pearl_tracer")) {
            PEARLS.values().forEach(q->{});
            PEARLS.entrySet().removeIf(entry -> {
                Entity e=mc.level.getEntity(entry.getKey());
                return !(e instanceof ThrownEnderpearl pearl) || pearl.isRemoved()
                        || pearl.getOwner()!=mc.player;
            });
            for(Entity e:mc.level.entitiesForRendering()) {
                if(e instanceof ThrownEnderpearl pearl && !pearl.isRemoved() && pearl.getOwner()==mc.player) {
                    ArrayDeque<Vec3> points=PEARLS.computeIfAbsent(pearl.getId(),k->new ArrayDeque<>());
                    Vec3 p=pearl.position();
                    if(points.isEmpty() || points.peekLast().distanceToSqr(p)>0.001) {
                        points.addLast(p);
                        while(points.size()>LIMIT) points.removeFirst();
                    }
                }
            }
            while(PEARLS.size()>32) PEARLS.remove(PEARLS.keySet().iterator().next());
        } else PEARLS.clear();
    }

    private static void render(WorldRenderContext context) {
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null || context.consumers()==null) return;
        Vec3 camera=context.worldState().cameraRenderState.pos;
        var pose=context.matrices(); pose.pushPose(); pose.translate(-camera.x,-camera.y,-camera.z);
        Matrix4fc matrix=pose.last().pose();
        VertexConsumer lines=context.consumers().getBuffer(RenderTypes.linesTranslucent());

        if(enabled("player_trails") && PLAYER_TRAIL.size()>1 && !mc.options.getCameraType().isFirstPerson()) {
            drawPath(lines,matrix,PLAYER_TRAIL,0xFF9B5CFF,0.82f,1.0f);
        }
        if(enabled("pearl_tracer")) {
            for(ArrayDeque<Vec3> points:PEARLS.values()) {
                if(points.size()>1) drawPath(lines,matrix,points,0xFF65E8FF,0.92f,1.8f);
            }
        }
        if(enabled("china_hat") && !mc.options.getCameraType().isFirstPerson()) {
            drawHat(lines,matrix,mc.player.getPosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)),
                    mc.player.getBbHeight());
        }
        pose.popPose();
    }

    private static void drawPath(VertexConsumer out,Matrix4fc matrix,ArrayDeque<Vec3> points,int color,float alpha,float width) {
        Vec3 previous=null;
        for(Vec3 point:points) {
            if(previous!=null) line(out,matrix,previous,point,color,alpha,width);
            previous=point;
        }
    }

    private static void drawHat(VertexConsumer out,Matrix4fc matrix,Vec3 pos,float playerHeight) {
        double baseY=pos.y+playerHeight+0.12, tipY=baseY+0.32, radius=0.48;
        Vec3 tip=new Vec3(pos.x,tipY,pos.z);
        Vec3 previous=null,first=null;
        for(int i=0;i<=40;i++) {
            double a=Math.PI*2*i/40.0;
            Vec3 p=new Vec3(pos.x+Math.cos(a)*radius,baseY,pos.z+Math.sin(a)*radius);
            if(first==null) first=p;
            if(previous!=null) {
                line(out,matrix,previous,p,0xFF85EAF3,0.88f,1.5f);
                if(i%2==0) line(out,matrix,tip,p,0xFFB477FF,0.75f,1.1f);
            }
            previous=p;
        }
    }

    private static void line(VertexConsumer out,Matrix4fc m,Vec3 a,Vec3 b,int color,float alpha,float width) {
        int r=(color>>16)&255,g=(color>>8)&255,bl=color&255,al=Math.max(0,Math.min(255,Math.round(alpha*255)));
        out.addVertex(m,(float)a.x,(float)a.y,(float)a.z).setColor(r,g,bl,al)
                .setNormal(0,1,0).setLineWidth(width);
        out.addVertex(m,(float)b.x,(float)b.y,(float)b.z).setColor(r,g,bl,al)
                .setNormal(0,1,0).setLineWidth(width);
    }
}
