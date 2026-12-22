package com.rabpitz.siegeeventcard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = SiegeEventCard.MOD_ID, value = Dist.CLIENT)
public final class RaidAirshipClient {
    private static final RenderType MATERIAL = RenderType.entityCutoutNoCull(
            new ResourceLocation(SiegeEventCard.MOD_ID, "textures/entity/raid_airship.png"));
    private static final List<Quad> BALLOON = balloon();
    private static final List<Quad> SHIP = ship();
    private static final List<Quad> BOARDING_ROPES = ropes();
    private static final float[] MASTS = {-3.4F, .25F, 3.6F};
    private static final int RED = 0, GOLD = 1, WOOD = 2, IRON = 3, BLACK = 4, LINEN = 5, ROPE = 6, LANTERN = 7;

    private RaidAirshipClient() {}

    @SubscribeEvent
    public static void render(RenderLivingEvent.Pre<?, ?> event) {
        var entity = event.getEntity();
        if (entity.getCustomName() == null || !(entity.getCustomName().getContents() instanceof TranslatableContents name)) return;
        String key = name.getKey();
        boolean balloon = key.equals(RaidSpecialUnits.BALLOON);
        boolean anchored = key.equals(RaidSpecialUnits.SHIP_ANCHORED);
        if (!balloon && !anchored && !key.equals(RaidSpecialUnits.SHIP)) return;
        event.setCanceled(true);
        if (!balloon) return;
        var pose = event.getPoseStack();
        var sink = event.getMultiBufferSource().getBuffer(MATERIAL);
        pose.pushPose();
        try {
            pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(event.getPartialTick(), entity.yRotO, entity.getYRot())));
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin((entity.tickCount + event.getPartialTick()) * .07F) * 4));
            for (Quad quad : BALLOON) draw(sink, pose, quad);
        } finally {
            pose.popPose();
        }
    }

    @SubscribeEvent
    public static void renderFleet(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var camera = event.getCamera().getPosition();
        var pose = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        boolean drawn = false;
        for (var entity : mc.level.entitiesForRendering()) {
            if (entity.getCustomName() == null || !(entity.getCustomName().getContents() instanceof TranslatableContents name)) continue;
            boolean anchored = name.getKey().equals(RaidSpecialUnits.SHIP_ANCHORED);
            if (!anchored && !name.getKey().equals(RaidSpecialUnits.SHIP)) continue;
            var at = entity.getPosition(event.getPartialTick());
            var bounds = new AABB(at.x - 25, at.y - 17, at.z - 25, at.x + 25, at.y + 17, at.z + 25);
            if (event.getFrustum() != null && !event.getFrustum().isVisible(bounds)) continue;
            var sink = buffers.getBuffer(MATERIAL);
            float age = entity.tickCount + event.getPartialTick();
            pose.pushPose();
            try {
                pose.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
                pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(event.getPartialTick(), entity.yRotO, entity.getYRot())));
                pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * .07F) * 1.5F));
                pose.translate(0, .21F * Mth.sin(age * .085F), 0);
                pose.pushPose();
                pose.scale(2.8F, 2.35F, 2.8F);
                for (Quad quad : SHIP) draw(sink, pose, quad);
                for (float mast : MASTS) sails(sink, pose, mast, age);
                pose.popPose();
                if (anchored) for (Quad rope : BOARDING_ROPES) draw(sink, pose, rope);
            } finally {
                pose.popPose();
            }
            drawn = true;
        }
        if (drawn) buffers.endBatch(MATERIAL);
    }

    private static List<Quad> ropes() {
        var ropes = new ArrayList<Quad>(6);
        for (float x : new float[]{-1.06F, 0, 1.06F}) {
            ropes.add(face(v(x, -3.5, -1), v(x + .11, -3.5, -1), v(x + .11, -14, -1), v(x, -14, -1), ROPE));
            ropes.add(face(v(x, -3.5, -1), v(x, -3.5, -.89), v(x, -14, -.89), v(x, -14, -1), ROPE));
        }
        return List.copyOf(ropes);
    }

    private static List<Quad> balloon() {
        var model = new ArrayList<Quad>();
        for (int side = 0; side < 16; side++) {
            double a = side * Math.PI / 8, b = a + Math.PI / 8;
            for (int band = 0; band < 10; band++) {
                double y0 = -Math.PI / 2 + band * Math.PI / 10, y1 = y0 + Math.PI / 10;
                int tile = band == 3 || band == 7 ? GOLD : side % 4 == 0 ? BLACK : RED;
                model.add(face(envelope(a,y0), envelope(b,y0), envelope(b,y1), envelope(a,y1), tile));
            }
        }
        box(model,-1.15,-1.12,-.86,1.15,-.78,.86,WOOD);
        box(model,-1.17,-.78,-.86,-1,.12,.86,WOOD);
        box(model,1,-.78,-.86,1.17,.12,.86,WOOD);
        box(model,-1,-.78,-.88,1,.12,-.73,WOOD);
        box(model,-1,-.78,.73,1,.12,.88,WOOD);
        for (int side : new int[]{-1,1}) for (int front : new int[]{-1,1}) {
            double x = side, z = front * .76;
            model.add(face(v(x,.02,z),v(x+.065,.02,z),v(x*1.55+.065,1.37,z*1.55),v(x*1.55,1.37,z*1.55),ROPE));
            model.add(face(v(x,.02,z),v(x,.02,z+.065),v(x*1.55,1.37,z*1.55+.065),v(x*1.55,1.37,z*1.55),ROPE));
            box(model,x-.11,-.93,z-.11,x+.11,-.42,z+.11,IRON);
        }
        box(model,-.29,-.58,-.28,.29,.3,.28,LANTERN);
        return List.copyOf(model);
    }

    private static Point envelope(double azimuth, double latitude) {
        return v(2.4*Math.cos(latitude)*Math.cos(azimuth), 2.85+1.76*Math.sin(latitude),
                2.4*Math.cos(latitude)*Math.sin(azimuth));
    }

    private static List<Quad> ship() {
        var model = new ArrayList<Quad>();
        float[] z = {-7.8F,-6,-4,-2,1,4.5F,6.7F};
        float[] widths = {.10F,1.23F,2.2F,2.48F,2.45F,1.9F,.55F};
        for (int i=0; i<z.length-1; i++) {
            double a=z[i], b=z[i+1], w=widths[i], q=widths[i+1];
            model.add(face(v(-w,.4,a),v(w,.4,a),v(q,.4,b),v(-q,.4,b),WOOD));
            for (double side : new double[]{-1,1}) {
                model.add(face(v(side*w,.36,a),v(side*q,.36,b),v(side*q*.82,-.65,b),v(side*w*.82,-.65,a),WOOD));
                model.add(face(v(side*w*.82,-.65,a),v(side*q*.82,-.65,b),v(side*q*.33,-1.62,b),v(side*w*.33,-1.62,a),BLACK));
                model.add(face(v(side*w,.42,a),v(side*q,.42,b),v(side*q,.62,b),v(side*w,.62,a),GOLD));
            }
        }
        box(model,-1.5,.4,3.9,1.5,1.62,5.6,WOOD);
        box(model,-1.57,1.62,3.76,1.57,1.77,5.78,BLACK);
        for (double x : new double[]{-1.12,-.53,.0,.53,1.12})
            box(model,x-.15,.85,5.58,x+.15,1.25,5.64,LANTERN);
        for (int side : new int[]{-1,1}) for (double pos : new double[]{-2.7,-1.05,.6,2.2}) {
            box(model,side*1.94-.30,.48,pos-.20,side*1.94+.30,.76,pos+.2,IRON);
            box(model,Math.min(side*2.1,side*2.92),.63,pos-.10,Math.max(side*2.1,side*2.92),.80,pos+.10,BLACK);
        }
        for (float mast : new float[]{-3.4F,.25F,3.6F}) {
            float height = mast > 3 ? 4.4F : 6;
            box(model,-.105,.35,mast-.105,.105,height,mast+.105,WOOD);
            box(model,-1.92,height-.47,mast-.08,1.92,height-.32,mast+.08,WOOD);
            box(model,-1.78,height-2.43,mast-.08,1.78,height-2.29,mast+.08,WOOD);
            box(model,-.23,height-.36,mast-.23,.23,height-.15,mast+.23,LANTERN);
        }
        box(model,-.11,.48,-8.65,.11,.65,-6.95,GOLD);
        return List.copyOf(model);
    }

    private static void sails(VertexConsumer sink, PoseStack pose, float mast, float age) {
        float height = mast > 3 ? 4.4F : 6;
        for (int segment = 0; segment < 7; segment++) {
            double x = -1.87 + segment*.534, next = x+.534;
            double a = .85*Math.cos(x*.8) + .16*Math.sin(age*.095+x);
            double b = .85*Math.cos(next*.8) + .16*Math.sin(age*.095+next);
            draw(sink,pose,face(v(x,height-.41,mast),v(next,height-.41,mast),
                    v(next*.87,height-1.46,mast+b),v(x*.87,height-1.46,mast+a),segment==3 ? RED : BLACK));
            draw(sink,pose,face(v(x*.87,height-1.46,mast+a),v(next*.87,height-1.46,mast+b),
                    v(next*.90,height-2.41,mast-.12),v(x*.90,height-2.41,mast-.12),segment==3 ? GOLD : BLACK));
        }
        draw(sink,pose,face(v(0,height,mast),v(1.25,height+.04,mast+.20),v(1.08,height-.42,mast+.16),v(0,height-.42,mast),RED));
    }

    private static void box(List<Quad> model,double x,double y,double z,double a,double b,double c,int tile) {
        Point p=v(x,y,z), q=v(a,y,z), r=v(a,b,z), s=v(x,b,z);
        Point w=v(x,y,c), u=v(a,y,c), t=v(a,b,c), n=v(x,b,c);
        model.add(face(p,q,r,s,tile)); model.add(face(u,w,n,t,tile));
        model.add(face(w,p,s,n,tile)); model.add(face(q,u,t,r,tile));
        model.add(face(s,r,t,n,tile)); model.add(face(p,w,u,q,tile));
    }

    private static Point v(double x,double y,double z) { return new Point((float)x,(float)y,(float)z); }
    private static Quad face(Point a,Point b,Point c,Point d,int tile) { return new Quad(a,b,c,d,tile); }

    private static void draw(VertexConsumer sink, PoseStack pose, Quad quad) {
        float u=(quad.tile%4)*.25F+.002F, w=u+.246F;
        float v=(quad.tile/4)*.5F+.003F, t=v+.494F;
        vertex(sink,pose,quad.a,u,t); vertex(sink,pose,quad.b,w,t);
        vertex(sink,pose,quad.c,w,v); vertex(sink,pose,quad.d,u,v);
    }

    private static void vertex(VertexConsumer sink,PoseStack pose,Point point,float u,float v) {
        sink.vertex(pose.last().pose(),point.x,point.y,point.z).color(255,255,255,255).uv(u,v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.last().normal(),0,1,0).endVertex();
    }

    private record Point(float x,float y,float z) {}
    private record Quad(Point a,Point b,Point c,Point d,int tile) {}
}
