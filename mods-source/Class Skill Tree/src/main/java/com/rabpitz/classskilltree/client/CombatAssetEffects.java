package com.rabpitz.classskilltree.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Cue;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CombatAssetEffects {
    private static final Map<Integer, Visual> FORMATIONS = new LinkedHashMap<>();
    private static final Map<Integer, Visual> IMPACTS = new LinkedHashMap<>();
    private static final Map<Integer, Visual> WINGS = new LinkedHashMap<>();
    private static final Map<Integer, Visual> ROYAL_SHIELDS = new LinkedHashMap<>();
    private static final Map<Integer, Visual> INFERNO_BEAMS = new LinkedHashMap<>();
    private static final Map<Integer, Long> RECOIL = new LinkedHashMap<>();
    private static final SilkEchoRenderer SILK_ECHO = new SilkEchoRenderer();
    private static final FrameBudget FRAME = new FrameBudget();
    private static final int BLOOD_REAVER_ULT = CombatChoreography.profile("blood_reaver", 2).id();
    private static MultiBufferSource.BufferSource buffers;
    private static Level currentLevel;
    private static Cue feastHandCue;
    private static long moonStarted = Long.MIN_VALUE;
    private static long originalDay;
    private static boolean originalTimeCycle;
    private static long verdictShakeEnd;
    private static int verdictShakeLength;
    private static float verdictShakePower;
    private record SkyRitual(long start,long end){}
    private static final java.util.Map<Integer,SkyRitual> INFERNAL_SKIES=new java.util.HashMap<>();

    private CombatAssetEffects() {}

    public static void receive(Cue cue) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        changeLevel(level);
        if (cue.phase() == com.rabpitz.classskilltree.network.CombatPackets.INFERNO_TOWER_BEAM) {
            long now = level.getGameTime();
            INFERNO_BEAMS.put(cue.id(), new Visual(cue, now + cue.remaining(), now, 0));
            return;
        }
        if (cue.motif() == Motif.ROYAL_AEGIS) {
            int player = cue.followEntity();
            if (cue.remaining() > 0) {
                long now = level.getGameTime();
                ROYAL_SHIELDS.put(player,new Visual(cue, now + cue.remaining(), now, 0));
            } else {
                var shield = ROYAL_SHIELDS.get(player);
                if (shield != null && shield.cue.id() == cue.id()) ROYAL_SHIELDS.remove(player);
            }
            return;
        }
        if(cue.phase()==com.rabpitz.classskilltree.network.CombatPackets.HELLGATE_SKY){
            if(cue.remaining()<=0)INFERNAL_SKIES.remove(cue.id());
            else INFERNAL_SKIES.put(cue.id(),new SkyRitual(level.getGameTime(),level.getGameTime()+cue.remaining()));
            return;
        }
        if(cue.phase()==com.rabpitz.classskilltree.network.CombatPackets.VERDICT_SHAKE){
            verdictShakeLength=cue.remaining();
            verdictShakeEnd=level.getGameTime()+verdictShakeLength;
            verdictShakePower=cue.radius();
            return;
        }
        if (cue.actor()!=0 || cue.followEntity()!=0) CombatPlayerPose.receive(level,cue);
        if (cue.phase()>=66) return;
        if (cue.followEntity() != 0) {
            if (cue.motion() == Motion.DOOM_SLASH || cue.motion() == Motion.DOOM_DIVE)
                RECOIL.put(cue.followEntity(), level.getGameTime() + 8);
        }
        var visuals = cue.motion() == Motion.FORM ? FORMATIONS : IMPACTS;
        if (cue.remaining() <= 0) {
            Visual removed = visuals.remove(cue.id());
            if (removed != null) WINGS.remove(removed.cue.followEntity(), removed);
            return;
        }
        int cap = visuals == FORMATIONS ? 16 : 48;
        if (!visuals.containsKey(cue.id()) && visuals.size() >= cap) {
            var iterator = visuals.values().iterator();
            var oldest = iterator.next();
            WINGS.remove(oldest.cue.followEntity(), oldest);
            iterator.remove();
        }
        long now = level.getGameTime();
        Visual previous = visuals.get(cue.id());
        long phaseStart = previous != null && previous.cue.phase() == cue.phase() ? previous.phaseStart : now;
        float fromYaw = previous == null ? cue.yaw() : previous.cue.yaw();
        Visual visual = new Visual(cue, now + cue.remaining(), phaseStart, fromYaw);
        visuals.put(cue.id(), visual);
        if (attachedWings(cue)) WINGS.put(cue.followEntity(), visual);
    }

    static void shakeCamera(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event){
        ClientLevel level=Minecraft.getInstance().level;
        if(level==null||level!=currentLevel||verdictShakeLength<=0)return;
        float left=(float)(verdictShakeEnd-level.getGameTime()-event.getPartialTick());
        if(left<=0)return;
        float t=verdictShakeLength-left;
        float strength=verdictShakePower*left/verdictShakeLength;
        event.setRoll(event.getRoll()+Mth.sin(t*2.3F)*strength);
        event.setPitch(event.getPitch()+Mth.sin(t*1.84F)*strength*.55F);
        event.setYaw(event.getYaw()+Mth.sin(t*1.47F)*strength*.35F);
    }

    static void tick(Level level) {
        changeLevel(level);
        boolean marchNight = NecromancerPresentation.tick(level instanceof ClientLevel client ? client : null);
        if (!(level instanceof ClientLevel client)) return;
        long now = level.getGameTime();
        FORMATIONS.values().removeIf(v -> v.end <= now);
        IMPACTS.values().removeIf(v -> v.end <= now);
        WINGS.values().removeIf(v -> v.end <= now);
        ROYAL_SHIELDS.values().removeIf(v -> v.end <= now);
        RECOIL.values().removeIf(end -> end <= now);
        CombatPlayerPose.tick(now);
        var player = Minecraft.getInstance().player;
        feastHandCue = null;
        if (player != null) {
            for (Visual visual : FORMATIONS.values()) {
                Cue cue = visual.cue;
                if (cue.motif() == Motif.SOUL_FEAST_MANTLE && cue.actor() == player.getId()) {
                    feastHandCue = cue;
                    break;
                }
            }
        }
        boolean moon = false;
        if (player != null) {
            for (Visual v : FORMATIONS.values()) {
                if ((v.cue.motif() == Motif.LUNAR_MOON && v.cue.tone() == Tone.SILVER
                        || v.cue.motif() == Motif.BLOOD_MOON && v.cue.visualId() == BLOOD_REAVER_ULT
                        && com.rabpitz.classskilltree.data.CombatVisualOptions.BLOOD_MOON_SKY.get())
                        && v.cue.point().distanceToSqr(player.position()) <= 42 * 42) {
                    moon = true;
                    break;
                }
            }
        }
        INFERNAL_SKIES.values().removeIf(sky->sky.end<=now);
        long infernalStart=INFERNAL_SKIES.values().stream().mapToLong(SkyRitual::start).max().orElse(Long.MIN_VALUE);
        if (moon || marchNight || infernalStart!=Long.MIN_VALUE) {
            if (moonStarted == Long.MIN_VALUE) {
                moonStarted = now;
                originalDay = client.getDayTime();
                originalTimeCycle = client.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT);
            }
            long day=infernalStart==Long.MIN_VALUE?18000:Math.floorMod(originalDay+(now-infernalStart)*158,24000);
            client.setDayTime(originalTimeCycle?day:-Math.max(1,day));
        } else if (moonStarted != Long.MIN_VALUE) {
            client.setDayTime(originalTimeCycle ? originalDay + now - moonStarted : -Math.max(1, originalDay));
            moonStarted = Long.MIN_VALUE;
        }
    }

    private static void changeLevel(Level level) {
        if (currentLevel == level) return;
        verdictShakeLength=0;
        INFERNAL_SKIES.clear();
        currentLevel = level;
        feastHandCue = null;
        moonStarted = Long.MIN_VALUE;
        FORMATIONS.clear();
        IMPACTS.clear();
        WINGS.clear();
        ROYAL_SHIELDS.clear();
        RECOIL.clear();
        INFERNO_BEAMS.clear();
        CombatPlayerPose.clear();
    }

    static boolean infernalFog(){return !INFERNAL_SKIES.isEmpty();}

    static void feastHand(RenderHandEvent event) {
        var player = Minecraft.getInstance().player;
        if (feastHandCue == null || player == null || event.getHand() != InteractionHand.MAIN_HAND
                || event.getItemStack().isEmpty()) return;
        var mesh = CombatMeshes.get(Motif.SOUL_FEAST_BLADE);
        PoseStack stack = event.getPoseStack();
        boolean left = player.getMainArm() == HumanoidArm.LEFT;
        stack.pushPose();
        try {
            stack.translate(left ? -.34 : .34, -.39, -.82);
            stack.mulPose(Axis.YP.rotationDegrees(left ? -154F : 154F));
            stack.mulPose(Axis.XP.rotationDegrees(-28F));
            stack.scale(.37F, .37F, .37F);
            CombatMeshes.draw(mesh, Motif.SOUL_FEAST_BLADE, stack, event.getMultiBufferSource().getBuffer(mesh.material()),
                    0x8BEAFF, 76, player.tickCount + event.getPartialTick(), 0, 0, 2,
                    feastHandCue.evolution(), feastHandCue.tier(), 0);
        } finally {
            stack.popPose();
        }
    }

    static void world(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES
                || (FORMATIONS.isEmpty() && IMPACTS.isEmpty() && ROYAL_SHIELDS.isEmpty() && INFERNO_BEAMS.isEmpty())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != currentLevel) return;
        if (buffers == null) buffers = CombatMeshes.worldBuffers();
        int detail = switch (mc.options.particles().get()) {
            case MINIMAL -> 0;
            case DECREASED -> 1;
            default -> 2;
        };
        PoseStack pose = event.getPoseStack();
        Camera camera = event.getCamera();
        Vec3 eye = camera.getPosition();
        int viewer=camera.getEntity()==null?0:camera.getEntity().getId();
        FRAME.faces=detail==0?1800:detail==1?2600:3500;
        FRAME.motes=detail==0?0:detail==1?160:320;
        FRAME.hero=6;
        FRAME.echoes=6;
        pose.pushPose();
        pose.translate(-eye.x, -eye.y, -eye.z);
        try {
            drawInfernoBeams(mc.level, pose, eye, event.getPartialTick());
            drawRoyalShields(mc.level, pose, camera, event.getPartialTick(), detail, viewer);
            draw(mc.level,IMPACTS,pose,camera,event.getPartialTick(),detail,viewer,true);
            draw(mc.level,FORMATIONS,pose,camera,event.getPartialTick(),detail,viewer,true);
            draw(mc.level,IMPACTS,pose,camera,event.getPartialTick(),detail,viewer,false);
            draw(mc.level,FORMATIONS,pose,camera,event.getPartialTick(),detail,viewer,false);
        } finally {
            buffers.endBatch();
            pose.popPose();
        }
    }

    private static void drawInfernoBeams(ClientLevel level, PoseStack pose, Vec3 camera, float partial) {
        long tick = level.getGameTime();
        INFERNO_BEAMS.values().removeIf(beam -> beam.end <= tick);
        if (INFERNO_BEAMS.isEmpty()) return;

        VertexConsumer vertices = buffers.getBuffer(RenderType.lightning());
        for (Visual beam : INFERNO_BEAMS.values()) {
            Cue cue = beam.cue;
            if (level.getEntity(cue.id()) == null || !(level.getEntity(cue.followEntity())
                    instanceof net.minecraft.world.entity.LivingEntity target) || !target.isAlive()) continue;
            Vec3 from = cue.point();
            Vec3 to = target.getEyePosition(partial);
            if (from.distanceToSqr(to) > 40 * 40 || from.distanceToSqr(camera) > 96 * 96) continue;
            Vec3 axis = to.subtract(from);
            Vec3 across = axis.cross(camera.subtract(from)).normalize();
            if (across.lengthSqr() < .001) across = axis.cross(new Vec3(0, 1, 0)).normalize();
            if (across.lengthSqr() < .001) across = new Vec3(1, 0, 0);
            float width = cue.radius() * (1F + .12F * Mth.sin((tick + partial) * 1.5F));
            infernoStrip(vertices, pose, from, to, across.scale(width), cue.tone().rgb, 175);
            infernoStrip(vertices, pose, from, to, across.scale(width * .34F), 0xFFF4D2, 245);
        }
    }

    private static void infernoStrip(VertexConsumer vertices, PoseStack pose, Vec3 from, Vec3 to,
                                     Vec3 edge, int color, int alpha) {
        infernoVertex(vertices, pose, from.add(edge), color, alpha);
        infernoVertex(vertices, pose, from.subtract(edge), color, alpha);
        infernoVertex(vertices, pose, to.subtract(edge), color, alpha);
        infernoVertex(vertices, pose, to.add(edge), color, alpha);
    }

    private static void infernoVertex(VertexConsumer vertices, PoseStack pose, Vec3 point, int color, int alpha) {
        vertices.vertex(pose.last().pose(), (float) point.x, (float) point.y, (float) point.z)
                .color(color >> 16 & 255, color >> 8 & 255, color & 255, alpha).endVertex();
    }

    private static void draw(ClientLevel level, Map<Integer, Visual> visuals, PoseStack pose,
                             Camera camera, float partial, int detail,int viewer,boolean local) {
        long now = level.getGameTime();
        for (Visual visual : visuals.values()) {
            Cue cue = visual.cue;
            if (visual.end <= now || attachedWings(cue)) continue;
            if (cue.motion() == Motion.FORM && (cue.motif() == Motif.SALUTE_CANNON || cue.motif() == Motif.SIGNAL_BANNER)) continue;
            int actor=cue.actor()!=0?cue.actor():cue.followEntity();
            if ((actor!=0 && actor==viewer)!=local) continue;
            if (cue.motif() == Motif.CROWN_SWORD
                    && cue.phase() == com.rabpitz.classskilltree.network.CombatPackets.KNIGHT_CROWN_ORBIT) {
                drawCrownOrbit(level, pose, camera, partial, detail, viewer, visual);
                continue;
            }
            if(cue.motif()==Motif.DAEMON_GAZE||cue.motif()==Motif.DAEMON_EMBER){
                daemonEffect(level,pose,camera,visual,now,partial,detail,actor);
                continue;
            }
            Vec3 center = cue.point();
            float facing = cue.yaw(), trailPitch = cue.pitch();
            if (cue.followEntity() != 0 && cue.motif() != Motif.LUNAR_MOON && cue.motif() != Motif.LUNAR_SPLIT
                    && cue.motion() != Motion.DOOM_SLASH && cue.motion() != Motion.DOOM_DIVE
                    && cue.motion() != Motion.TRAJECTORY && cue.motif() != Motif.PACK_CUT
                    && cue.motif() != Motif.REAVER_ARC && cue.motif() != Motif.SILK_ECHO
                    && cue.motif() != Motif.BLUE_DRAKE && cue.motif() != Motif.BLUE_BREATH) {
                var entity = level.getEntity(cue.followEntity());
                if (entity != null) {
                    center = entity.getPosition(partial);
                    if (cue.motif() == Motif.VULNERABLE_SEAL) center = center.add(0, entity.getBbHeight() + .18, 0);
                    if (cue.motif() == Motif.SOUL_FEAST_MANTLE || cue.motif() == Motif.SKYLINE_AURA)
                        facing = entity.getViewYRot(partial);
                }
            }
            if (cue.phase() == 38 || cue.phase() == 39) {
                var arrow = level.getEntity(cue.followEntity());
                if (arrow == null || !arrow.isAlive() || arrow.getDeltaMovement().lengthSqr() < .05) continue;
                Vec3 movement = arrow.getDeltaMovement();
                facing = (float) Math.atan2(-movement.x, movement.z) * Mth.RAD_TO_DEG;
                trailPitch = (float) -Math.atan2(movement.y, movement.horizontalDistance()) * Mth.RAD_TO_DEG;
                center = arrow.getPosition(partial).subtract(movement.scale(cue.phase() == 39 ? .06 : .25));
            }
            if (cue.motif() == Motif.BLOOD_MOON && cue.motion() == Motion.FORM)
                center = center.add(Vec3.directionFromRotation(0, cue.yaw()).scale(-1.5)).add(0, 7, 0);
            double distance = camera.getPosition().distanceToSqr(center);
            if (distance > 64 * 64) continue;
            float age = visual.age(now, partial);
            float t = Mth.clamp(age / Math.max(1, cue.total()), 0F, 1F);
            int alpha = alpha(visual, age, now, partial);
            boolean ownView=local && Minecraft.getInstance().options.getCameraType().isFirstPerson();
            if (cue.motif() == Motif.SALUTE_SHELL && cue.motion() == Motion.TRAJECTORY)
                center = center.add(Vec3.directionFromRotation(cue.pitch(), cue.yaw()).scale(cue.radius() * t))
                        .add(0, 32F * t * (1F - t), 0);
            alpha = safeAlpha(cue, camera, center, t, alpha, ownView);
            if (alpha < 4) continue;
            var mesh = CombatMeshes.get(cue.motif());
            boolean hero=switch (cue.motif()) {
                case DRAKE_HEAD,BLUE_DRAKE,DRAGON,FENRIR,LUNAR_MOON,LUNAR_SPLIT,BLOOD_MOON,FOUNDRY_CLOUD,NAIL_CROSSBOW,SALUTE_CANNON,SOUL_FEAST_MANTLE -> true;
                default -> false;
            };
            if (hero && FRAME.hero<=0) continue;
            int faces = CombatMeshes.faces(mesh, cue.evolution(), cue.tier());
            int stride=faces>80 && distance>38*38 ? 2:1;
            int count=faces*(cue.motif()==Motif.SILK_VOLLEY?2:1);
            if (count/stride>FRAME.faces) stride=3;
            if (count/stride>FRAME.faces) continue;
            FRAME.faces-=count/stride;
            if (hero) FRAME.hero--;
            boolean moon = cue.motif() == Motif.LUNAR_MOON || cue.motif() == Motif.LUNAR_SPLIT || cue.motif() == Motif.BLOOD_MOON;
            int rgb = switch (cue.motif()) {
                case BLOOD_MOON, BLOOD_ARC, REAVER_ARC, BLUE_DRAKE, BLUE_BREATH, FENRIR -> 0xFFFFFF;
                case RAVEN_WINGS, DRAKE_HEAD, DRAGON, LUNAR_MOON, LUNAR_SPLIT ->
                        cue.tone() == Tone.SILVER || cue.motif() == Motif.RAVEN_WINGS ? 0xFFFFFF : color(cue.tone());
                default -> color(cue.tone());
            };
            if (cue.motif() == Motif.SILK_ECHO && FRAME.echoes > 0
                    && level.getEntity(actor) instanceof AbstractClientPlayer source) {
                FRAME.echoes--;
                pose.pushPose();
                try {
                    pose.translate(center.x, center.y, center.z);
                    pose.mulPose(Axis.YP.rotationDegrees(-cue.yaw()));
                    motion(pose, visual, now, partial, age, t);
                    SILK_ECHO.draw(source, pose, buffers, t, alpha, cue.evolution());
                } finally {
                    pose.popPose();
                }
            } else if (cue.motif() == Motif.SILK_VOLLEY) {
                silkVolley(pose, camera, center, mesh, age, alpha, cue, ownView, Math.max(stride, detail == 0 ? 2 : 1));
            } else {
                pose.pushPose();
                pose.translate(center.x, center.y, center.z);
                if (moon) pose.mulPose(camera.rotation());
                else {
                    float aim = cue.phase() == 33 && (cue.motif() == Motif.NAIL_CROSSBOW || cue.motif() == Motif.SALUTE_CANNON)
                            ? Mth.rotLerp(t, visual.fromYaw(), cue.yaw()) : facing;
                    pose.mulPose(Axis.YP.rotationDegrees(-aim));
                    if (cue.motif() == Motif.CLOCKWORK_GRID && cue.phase() == 51)
                        pose.mulPose(Axis.YP.rotationDegrees(90F * Mth.sin(Mth.clamp((now - visual.phaseStart() + partial) / 10F, 0F, 1F) * Mth.HALF_PI)));
                    if ((cue.motion() == Motion.TRAJECTORY || cue.phase() == 38 || cue.phase() == 39) && trailPitch != 0)
                        pose.mulPose(Axis.XP.rotationDegrees(trailPitch));
                }
                motion(pose, visual, now, partial, age, t);
                CombatMeshes.draw(mesh, cue.motif(), pose, buffers.getBuffer(mesh.material()), rgb, alpha, age, t, 0,
                        stride, cue.evolution(), cue.tier(), cue.phase(), ownView);
                pose.popPose();
                if (cue.motif() == Motif.SOUL_FEAST_MANTLE && cue.evolution() == 3 && FRAME.hero > 0) {
                    var ghost = CombatMeshes.get(Motif.SOUL_FEAST_GHOST);
                    if (FRAME.faces >= ghost.faces() / 2) {
                        FRAME.hero--;
                        FRAME.faces -= ghost.faces() / 2;
                        Vec3 rear = center.subtract(Vec3.directionFromRotation(0, facing).scale(2.5));
                        pose.pushPose();
                        pose.translate(rear.x, rear.y + .17F * Mth.sin(age * .20F), rear.z);
                        pose.mulPose(Axis.YP.rotationDegrees(-cue.yaw()));
                        pose.scale(1.45F, 1.60F, 1.45F);
                        CombatMeshes.draw(ghost, Motif.SOUL_FEAST_GHOST, pose, buffers.getBuffer(ghost.material()), rgb,
                                Math.min(89, alpha), age, t, 0, 2, 3, cue.tier(), 0);
                        pose.popPose();
                    }
                }
            }
            if (detail > 0 && distance < 36 * 36 && alpha > 24 && cue.motif() != Motif.DRAKE_BREATH) {
                int decorations=moon?5+2*detail:cue.motion()!=Motion.FORM?2+2*detail+cue.evolution():0;
                decorations=Math.min(decorations,FRAME.motes);
                FRAME.motes-=decorations;
                if (decorations>0) motes(pose,camera,center,cue,rgb,age,t,alpha,decorations);
            }
        }
    }

    static Map<String,Double> royalShieldStats() {
        var player=Minecraft.getInstance().player;
        if(player==null||player.level()!=currentLevel)return Map.of();
        var shield=ROYAL_SHIELDS.get(player.getId());
        if(shield==null||shield.end<=player.level().getGameTime())return Map.of();
        return Map.of("royal_aegis_reduction_percent",(double)shield.cue.radius(),
                "royal_aegis_seconds",(shield.end-player.level().getGameTime())/20D);
    }

    private static void drawCrownOrbit(ClientLevel level, PoseStack pose, Camera camera, float partial,
                                       int detail, int viewer, Visual visual) {
        Cue cue = visual.cue;
        var entity = level.getEntity(cue.followEntity());
        if (entity == null || !entity.isAlive() || entity.isInvisible()) return;
        Vec3 center = entity.getPosition(partial);
        if (center.distanceToSqr(camera.getPosition()) > 64 * 64) return;
        boolean firstPerson = viewer == entity.getId() && Minecraft.getInstance().options.getCameraType().isFirstPerson();
        var mesh = CombatMeshes.get(Motif.CROWN_SWORD);
        int upgrade = cue.evolution();
        int stride = detail == 0 ? 2 : 1;
        int faces = CombatMeshes.faces(mesh, upgrade, cue.tier()) * 3 / stride;
        if (faces > FRAME.faces) return;
        FRAME.faces -= faces;
        float age = visual.age(level.getGameTime(), partial);
        float opening = Mth.clamp(age / 17F, 0, 1);
        float release = Mth.clamp((age - 51) / 9F, 0, 1);
        float alpha = Math.min(opening * 2F, 1F - release) * (firstPerson ? 155 : 255);
        float spread = Mth.lerp(opening, 2.1F, 4.4F + .32F * upgrade) + release * 2;
        for (int i = 0; i < 3; i++) {
            float angle = cue.yaw() + i * 120F + age * (3.8F + .3F * upgrade);
            Vec3 offset = Vec3.directionFromRotation(0, angle).scale(spread);
            Vec3 point = center.add(offset).add(0, (firstPerson ? 2.45 : 1.45)
                    + .46 * Mth.sin(age * .19F + i * Mth.TWO_PI / 3) + release * 1.9, 0);
            pose.pushPose();
            pose.translate(point.x, point.y, point.z);
            pose.mulPose(Axis.YP.rotationDegrees(-angle));
            pose.mulPose(Axis.ZP.rotationDegrees(22 + 32 * opening + 82 * release));
            float size = (1.50F + .23F * upgrade) * Mth.lerp(opening, .42F, 1F);
            pose.scale(size, size, size);
            CombatMeshes.draw(mesh, Motif.CROWN_SWORD, pose, buffers.getBuffer(mesh.material()), cue.tone().rgb,
                    (int) alpha, age, opening, i, stride, upgrade, cue.tier(), cue.phase(), firstPerson);
            pose.popPose();
        }
    }

    private static void drawRoyalShields(ClientLevel level, PoseStack pose, Camera camera, float partial, int detail, int viewer) {
        if(ROYAL_SHIELDS.isEmpty())return;
        var mesh=CombatMeshes.get(Motif.ROYAL_AEGIS);
        if(mesh==null)return;
        long now=level.getGameTime();
        for(var entry:ROYAL_SHIELDS.entrySet()){
            Visual effect=entry.getValue();
            if(effect.end<=now)continue;
            var source=level.getEntity(entry.getKey());
            if(source==null||!source.isAlive()||source.isInvisible()||source.distanceToSqr(camera.getPosition())>64*64)continue;
            boolean firstPerson=entry.getKey()==viewer&&Minecraft.getInstance().options.getCameraType().isFirstPerson();
            int upgrade=effect.cue.evolution();
            int stride=detail==0?2:1;
            int faces=CombatMeshes.faces(mesh,upgrade,0)*3/stride;
            if(faces>FRAME.faces)continue;
            FRAME.faces-=faces;
            float age=now-effect.phaseStart+partial;
            float fade=Mth.clamp((effect.end-now-partial)/10F,0F,1F);
            Vec3 center=source.getPosition(partial);
            var vertices=buffers.getBuffer(mesh.material());
            for(int i=0;i<3;i++){
                float angle=age*(4.2F+.38F*upgrade)+i*120F;
                Vec3 direction=Vec3.directionFromRotation(0,angle);
                float radius=1.38F+.15F*upgrade;
                Vec3 at=center.add(direction.scale(radius)).add(0,source.getBbHeight()*.60+.17*Math.sin(age*.19+i*2),0);
                int alpha=(int)((firstPerson&&source.getViewVector(partial).dot(direction)>.74?90:226)*fade);
                pose.pushPose();
                pose.translate(at.x,at.y,at.z);
                pose.mulPose(Axis.YP.rotationDegrees(-angle));
                pose.mulPose(Axis.ZP.rotationDegrees(8F*Mth.sin(age*.16F+i*2)));
                float scale=.76F+upgrade*.11F;
                pose.scale(scale,scale,scale);
                CombatMeshes.draw(mesh,Motif.ROYAL_AEGIS,pose,vertices,upgrade>=2?0xFFF2C3:0xFFD36D,
                        alpha,age,0,0,stride,upgrade,0,0);
                pose.popPose();
            }
        }
    }

    private static int safeAlpha(Cue cue, Camera camera, Vec3 center, float progress, int alpha, boolean ownView) {
        Motif motif = cue.motif();
        if (ownView && motif == Motif.CREATURE_VERDICT && cue.motion() == Motion.SHEAR)
            return Math.min(alpha, center.distanceToSqr(camera.getPosition())<6.25 ? 42 : 162);
        if (motif == Motif.SILK_ECHO) {
            Vec3 movingCenter = center.add(0, .95, 0);
            if (cue.motion() == Motion.TRAJECTORY) {
                float eased = 1F - (1F - progress) * (1F - progress);
                movingCenter = movingCenter.add(Vec3.directionFromRotation(0, cue.yaw()).scale(cue.radius() * eased));
            }
            double distance = camera.getPosition().distanceTo(movingCenter);
            float fade = Mth.clamp((float) (distance - 1.15), 0F, 1F);
            alpha = (int) (alpha * fade);
        }
        if (ownView && motif.ordinal() >= Motif.CROSSWIND_CHEVRON.ordinal()) {
            Vec3 focus = center;
            if (cue.motion() == Motion.TRAJECTORY) {
                focus = focus.add(Vec3.directionFromRotation(cue.pitch(), cue.yaw()).scale(cue.radius() * progress));
            }
            Vec3 offset = focus.subtract(camera.getPosition());
            if (offset.lengthSqr() < 1.69) return 0;
            double aim = offset.normalize().dot(Vec3.directionFromRotation(camera.getXRot(), camera.getYRot()));
            return Math.min(alpha, aim > .81915 ? 51 : 145);
        }
        if (ownView && motif == Motif.SOUL_FEAST_MANTLE) return 0;
        if (cue.phase() == 38 || cue.phase() == 39) {
            double distance = center.distanceTo(camera.getPosition());
            if (ownView && distance < 2.4) return 0;
            return Math.min(alpha, ownView ? 95 : 200);
        }
        if (ownView && (motif == Motif.NAIL_CROSSBOW || motif == Motif.SALUTE_CANNON)) {
            Vec3 delta = center.subtract(camera.getPosition());
            if (delta.lengthSqr() < 1.69) return 0;
            double aim = delta.normalize().dot(Vec3.directionFromRotation(camera.getXRot(), camera.getYRot()));
            return Math.min(alpha, aim > .819 ? 45 : 127);
        }
        if (ownView && motif == Motif.SKYLINE_AURA) return Math.min(alpha, 88);
        if (cue.motion() == Motion.TRAJECTORY) {
            if (ownView && (motif == Motif.SOUL_BLUE_ARC || motif == Motif.FAR_SIGHT_BOLT
                    || motif == Motif.SOUL_WISP || motif == Motif.SOUL_REAP_TRAIL || motif == Motif.HORIZON_FIRE_BOLT
                    || motif == Motif.FEAST_CRESCENT || motif == Motif.FEAST_REAP_TRAIL)) {
                Vec3 path = Vec3.directionFromRotation(cue.pitch(), cue.yaw());
                Vec3 sample = center.add(path.scale(cue.radius() * progress));
                double d = camera.getPosition().distanceTo(sample);
                if (d < 1.3) return 0;
                if (d < 3.1 && sample.subtract(camera.getPosition()).normalize()
                        .dot(Vec3.directionFromRotation(camera.getXRot(), camera.getYRot())) > .819) return Math.min(alpha, 51);
            }
            return Math.min(alpha, ownView ? 100 : 215);
        }
        if (motif == Motif.FOUNDRY_CLOUD) alpha = Math.min(alpha,112);
        if (motif == Motif.HOLY_STANCE || motif == Motif.DRAKE_STANCE) return Math.min(alpha, ownView ? 72 : 128);
        if (cue.motion() == Motion.FORM && ownView && motif != Motif.BLOOD_MOON) return Math.min(alpha, 42);
        double extent = switch (motif) {
            case BLUE_DRAKE, BLUE_BREATH, DRAKE_HEAD, DRAGON -> 1.15;
            case BLOOD_MOON, LUNAR_MOON, LUNAR_SPLIT -> Math.min(2.7, cue.radius() * .55);
            case CONTRACT_CANNON, FENRIR, FOUNDRY_CLOUD, FLAME_ANVIL, NAIL_CROSSBOW, SALUTE_CANNON, SOUL_FEAST_MANTLE -> 1.5;
            case SANCTUM, EYE -> Math.min(4.0, cue.radius() * .48);
            default -> 0;
        };
        if (extent == 0) return alpha;
        if (cue.motion() == Motion.PACK_RUSH || motif == Motif.BLUE_BREATH)
            center = center.add(Vec3.directionFromRotation(0, cue.yaw()).scale(cue.radius() * progress));
        if (motif == Motif.FLAME_ANVIL && cue.motion() == Motion.FALL)
            center = center.add(0, 8 * (1 - progress * progress), 0);
        Vec3 delta = center.subtract(camera.getPosition());
        double distance = delta.length() - extent;
        if (ownView && distance < 10 && delta.lengthSqr() > .0025
                && delta.normalize().dot(Vec3.directionFromRotation(camera.getXRot(),camera.getYRot())) > .9903)
            alpha=cue.motion()!=Motion.FORM && progress*cue.total()<4?Math.min(alpha,63):0;
        float f = Mth.clamp((float) ((distance - .50) / 1.50), 0, 1);
        return (int) (Math.min(alpha, ownView ? 139 : 238) * f * f * (3F - 2F * f));
    }

    private static final float[] SILK_LANE_YAW = {0, 180, 135, 225, 25, 345};
    private static final float[] SILK_LANE_LIFT = {3.7F, .5F, 1.1F, .8F, 2.7F, -.85F};

    private static void daemonEffect(ClientLevel level,PoseStack pose,Camera camera,Visual visual,
                                     long now,float partial,int detail,int actor){
        Cue cue=visual.cue;
        var mesh=CombatMeshes.get(cue.motif());
        if(mesh==null)return;
        float remaining=visual.end-now-partial;
        if(remaining<=0)return;
        if(cue.motif()==Motif.DAEMON_GAZE){
            Vec3 eye=cue.point();
            if(eye.distanceToSqr(camera.getPosition())>80*80)return;
            float age=Math.max(0,22-remaining);
            float spread=1-(float)Math.pow(1-Mth.clamp(age/7,0,1),3);
            int stride=detail==0?3:2;
            int faces=CombatMeshes.faces(mesh,cue.evolution(),cue.tier())/stride;
            if(faces>FRAME.faces)return;
            FRAME.faces-=faces;
            pose.pushPose();
            pose.translate(eye.x,eye.y,eye.z);
            pose.mulPose(Axis.YP.rotationDegrees(-cue.yaw()));
            pose.mulPose(Axis.XP.rotationDegrees(cue.pitch()));
            pose.scale(cue.radius()*spread, cue.radius()*spread,cue.radius()*spread);
            CombatMeshes.draw(mesh,cue.motif(),pose,buffers.getBuffer(mesh.material()),0xC454FF,
                    (int)(232*Mth.clamp(remaining/7,0,1)),age,age/22,0,stride,cue.evolution(),cue.tier(),0);
            pose.popPose();
            return;
        }
        var source=level.getEntity(cue.followEntity());
        if(source==null)return;
        if(cue.motion()==Motion.TRAJECTORY){
            double t=Mth.clamp(1-remaining/16,0,1);
            Vec3 target=source.getPosition(partial).add(0,source.getBbHeight()*.5,0);
            Vec3 point=cue.point().lerp(target,t).add(0,Math.sin(Math.PI*t)*2.5,0);
            drawEmber(pose,mesh,cue,point,(float)t*16,1.24F,detail);
            return;
        }
        Vec3 origin=source.getPosition(partial);
        if(origin.distanceToSqr(camera.getPosition())>64*64)return;
        float age=(now-visual.phaseStart)+partial;
        int count=Mth.clamp((int)cue.radius(),0,10);
        for(int i=0;i<count;i++){
            double angle=age*.095+i*Math.PI*2/count;
            double radius=(count<=4?2.3:2.65)+cue.evolution()*.13;
            Vec3 point=origin.add(Math.cos(angle)*radius,source.getBbHeight()-.08+Math.sin(angle*2)*.39,Math.sin(angle)*radius);
            if(point.distanceToSqr(camera.getPosition())>.60)drawEmber(pose,mesh,cue,point,age+i*7,1F,detail);
        }
    }

    private static void drawEmber(PoseStack pose,CombatMeshes.Mesh mesh,Cue cue,Vec3 center,float age,float scale,int detail){
        int stride=detail==0?2:1;
        int faces=CombatMeshes.faces(mesh,0,0)*2/stride;
        if(faces>FRAME.faces)return;
        FRAME.faces-=faces;
        pose.pushPose();
        pose.translate(center.x,center.y,center.z);
        pose.mulPose(Axis.YP.rotationDegrees(age*9));
        pose.mulPose(Axis.ZP.rotationDegrees(age*5));
        float width=scale*(1.19F+cue.evolution()*.20F);
        pose.scale(width,width,width);
        var vertices=buffers.getBuffer(mesh.material());
        CombatMeshes.draw(mesh,cue.motif(),pose,vertices,0xFFB937,255,age,0,0,stride,0);
        pose.scale(1.32F,1.32F,1.32F);
        CombatMeshes.draw(mesh,cue.motif(),pose,vertices,0xF2411C,112,age,0,0,stride,0);
        pose.popPose();
    }

    private static void silkVolley(PoseStack pose, Camera camera, Vec3 center, CombatMeshes.Mesh mesh, float age,
                                   int alpha, Cue cue, boolean ownView, int stride) {
        int volley = Math.min(49, (int) (age / 6F));
        var vertices = buffers.getBuffer(mesh.material());
        Vec3 aim = center.add(0, 1, 0);
        Vec3 view = Vec3.directionFromRotation(camera.getXRot(), camera.getYRot());
        int seed = Math.floorMod(cue.id(), SILK_LANE_YAW.length);
        for (int beat = volley; beat >= Math.max(0, volley - 1); beat--) {
            float t = (age - 6 * beat) / 10F;
            if (t >= 1F) continue;
            int lane = (seed + beat) % SILK_LANE_YAW.length;
            float angle = cue.yaw() + SILK_LANE_YAW[lane];
            Vec3 entry = Vec3.directionFromRotation(0, angle)
                    .scale(lane == 0 ? .45F : 4.25F).add(0, SILK_LANE_LIFT[lane], 0);
            Vec3 axis = entry.normalize();
            Vec3 tipOffset = t <= .60F ? entry.scale(1F - t / .60F)
                    : axis.scale(-1.5F * (t - .60F) / .40F);
            int stage = cue.evolution();
            float scale = 1.20F + .16F * stage;
            Vec3 tip = aim.add(tipOffset);
            Vec3 position = tip.add(axis.scale(1.96F * scale));
            Vec3 eye = camera.getPosition();
            Vec3 tail = position.add(axis.scale(.40F * scale));
            Vec3 span = tail.subtract(tip);
            double along = Mth.clamp(eye.subtract(tip).dot(span) / span.lengthSqr(), 0, 1);
            Vec3 sight = tip.add(span.scale(along)).subtract(eye);
            double near = sight.length();
            if (ownView && near < 2.6 && near > .001 && sight.dot(view) / near > .866) continue;
            float nearby = Mth.clamp((float) (near - 1.3), 0F, 1F);
            if (nearby <= 0) continue;
            pose.pushPose();
            pose.translate(position.x, position.y, position.z);
            pose.mulPose(new org.joml.Quaternionf().rotationTo(0F, 1F, 0F,
                    (float) -axis.x, (float) -axis.y, (float) -axis.z));
            pose.mulPose(Axis.YP.rotationDegrees(stage * 19F * Mth.sin(t * Mth.PI) + (beat % 2 == 0 ? -25F : 25F)));
            pose.scale(scale, scale, scale);
            int rgb = stage == 3 ? 0xFFDDF6 : stage == 2 ? 0xFFE3BC : 0xFFF4FF;
            CombatMeshes.draw(mesh, Motif.SILK_VOLLEY, pose, vertices, rgb,
                    (int) (alpha * nearby * Math.min(1F, (1F - t) / .36F)),
                    age, t, 0, stride, stage);
            pose.popPose();
        }
    }

    private static void motion(PoseStack pose, Visual visual, long now, float partial, float age, float t) {
        Cue cue = visual.cue;
        float radius = cue.radius(), eased = 1F - (1F - t) * (1F - t);
        float size = radius * .86F;
        switch (cue.motif()) {
            case RAVEN_WINGS -> size = 1.9F;
            case LUNAR_MOON, LUNAR_SPLIT -> size = Mth.clamp(cue.radius(), 1.5F, 2.5F);
            case BLOOD_MOON -> size = 2.2F;
            case HOLY_STANCE, DRAKE_STANCE -> size = 1.55F;
            case SPIRIT_WOLF -> size = 1.05F + cue.evolution() * .20F;
            case FENRIR -> size = 2.4F + cue.evolution() * .22F;
            case BLUE_DRAKE -> size = 1.55F + cue.evolution() * .14F;
            case DRAKE_HEAD, DRAGON -> size = Math.min(1.26F, .8F + radius * .09F);
            case CONTRACT_CANNON -> size = 1.6F;
            case NAIL_CROSSBOW -> size = 1.32F;
            case SIGNAL_BRACKETS, SIGNAL_ARROWS, SKYLINE_SQUARE -> size = radius;
            case SALUTE_BLAST, SALUTE_SHRAPNEL, HORIZON_CRATER -> size = radius;
            case SOUL_CINDER -> size = 1.2F;
            case SALUTE_CANNON -> size = 1.48F;
            case SOUL_FEAST_MANTLE -> size = 1.1F;
            case SKYLINE_AURA -> size = 1.55F;
            case DEAD_EYE_SIGIL, VULNERABLE_SEAL, ECHO_BOW -> size = .84F;
            case HUNT_PILLAR -> size = 1.5F + .24F * cue.evolution();
            case HUNT_CHAINS -> size = 3.2F;
            case FOUNDRY_CLOUD -> size = radius;
            case FLAME_ANVIL -> size = 1.65F + .16F * cue.evolution();
            case FUSE_COIL -> size = cue.motion() == Motion.ORBIT ? 1.12F : Math.min(3.4F, radius * .50F);
            case SILK_ECHO -> size = 1.0F;
            case CROWN_SWORD -> size = .80F + radius * .32F;
            default -> { }
        }
        switch (cue.motion()) {
            case FORM -> {
                var gesture = CombatChoreography.gesture(cue.visualId());
                float phaseBeat = 1 - Mth.clamp((now + partial - visual.phaseStart) / 8F, 0, 1);
                if (cue.motif() == Motif.LUNAR_MOON || cue.motif() == Motif.BLOOD_MOON) {
                    pose.translate(0, Mth.sin(age * .06F) * .22F, 0);
                    size *= Mth.lerp(Mth.clamp(age / 18F, 0, 1), .50F, 1F);
                } else if (cue.motif() == Motif.CROWN_SWORD) {
                    pose.translate(0, .22F * Mth.sin(age * .22F), 0);
                    pose.mulPose(Axis.YP.rotationDegrees(age * 7F));
                } else if (gesture != null) {
                    float wave = Mth.sin(age * .16F), form = Mth.clamp(age / 9F, 0, 1);
                    float spin = switch (gesture) {
                        case SPIRAL, ORCHESTRA -> age * 3.3F;
                        case VORTEX -> age * -4.4F;
                        case ECLIPSE, FORGE -> age * .8F;
                        case SWEEP, MIRROR, PROCESSION -> wave * 15F;
                        default -> 0F;
                    };
                    float bob = switch (gesture) {
                        case LIFT, DESCEND, ASSEMBLE -> .4F * wave + (1 - form) * 1.2F;
                        case RUPTURE, COUNT, TOLL -> phaseBeat * .7F;
                        case CHASE, DIVE -> wave * .65F;
                        default -> .16F * wave;
                    };
                    pose.translate(0, bob, 0);
                    pose.mulPose(Axis.YP.rotationDegrees(spin));
                    size *= (.58F + .42F * form) * (1 + phaseBeat * .08F);
                }
            }
            case HOLY_SLASH, DOOM_SLASH -> {
                pose.translate(0, 1.05F, radius * t);
                pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(t, -23F, 17F)));
                size = 2.1F + radius * .15F;
            }
            case DOOM_DIVE -> {
                pose.translate(0, (1 - t * t) * (3.5F + cue.evolution()), radius * t * .56F);
                pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(t, -54F, 49F)));
            }
            case PACK_RUSH -> {
                pose.translate(0, Math.max(0F, Mth.sin(age * .81F)) * .15F
                        + Mth.sin(Mth.PI * Mth.clamp((t - .58F) * 2.4F, 0, 1)) * .77F,
                        radius * t * (cue.motif() == Motif.SPIRIT_WOLF ? 1.24F : 1F));
            }
            case WALL -> pose.translate(0, .15F, Mth.lerp(eased, -.45F, .90F) * radius);
            case WAVE -> size *= Mth.lerp(eased, .23F, 1.08F);
            case RISE, ASCEND -> {
                pose.translate(0, eased * (1.7F + .21F * radius), 0);
                if (cue.motif() != Motif.LUNAR_MOON) pose.mulPose(Axis.YP.rotationDegrees(age * 8F));
            }
            case SLASH, SHEAR -> {
                if (cue.motif()==Motif.CREATURE_VERDICT) {
                    float strike=Mth.clamp((t-.12F)/.76F,0,1);
                    pose.translate((strike-.5F)*radius*.85F,1.2F+Mth.cos(strike*Mth.PI)*1.45F,1.7F*strike);
                    pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(strike,-75F,72F)));
                    pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(strike,-74F,116F)));
                } else {
                    float sweep=t*t*(3-2*t);
                    pose.translate(.68F * (sweep - .5F) * radius, .85F + .17F * Mth.sin(sweep*Mth.PI), 0);
                    pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(sweep, -52F, 53F)));
                    pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(sweep, -30F, 27F)));
                }
            }
            case FALL -> {
                if (cue.motif() == Motif.SIGNAL_ARROWS) pose.translate(0, (1 - t) * 18F, 0);
                else if (cue.motif() == Motif.DRAKE_BREATH) {
                    pose.mulPose(Axis.XP.rotationDegrees(90F));
                    pose.scale(.33F + eased * .67F, .33F + eased * .67F, .21F + eased * .96F);
                } else if (cue.motif() == Motif.DRAKE_HEAD || cue.motif() == Motif.DRAGON) {
                    pose.mulPose(Axis.XP.rotationDegrees(65F));
                } else {
                    pose.translate(0, cue.motif() == Motif.FLAME_ANVIL || cue.motif() == Motif.HELLGATE_METEOR ?
                            (1 - t * t) * 8F : (1 - eased) * 4.6F, 0);
                    if (cue.motif() == Motif.CROWN_SWORD) pose.mulPose(Axis.ZP.rotationDegrees(166F));
                }
            }
            case BURST, HOLY_STRIKE -> {
                if (cue.motif() != Motif.LUNAR_SPLIT && cue.motif() != Motif.SKYLINE_SQUARE)
                    size *= Mth.lerp(eased, .42F, 1F);
            }
            case BOLT -> {
                if (cue.motif() == Motif.BLUE_BREATH) {
                    pose.translate(0,0,radius*t);
                    pose.scale(1.65F,1.45F,4.6F);
                    return;
                }
                pose.translate(0, .7F, Mth.lerp(t, -.65F, 1F) * radius);
            }
            case LINK -> { if(cue.motif()!=Motif.HELLGATE_FIELD)size *= .8F + .24F * Mth.sin(t * Mth.PI); }
            case ORBIT -> {
                pose.mulPose(Axis.YP.rotationDegrees(t * (cue.motif()==Motif.SIEGE_BLADE?360F:220F)));
                if (cue.motif()==Motif.SIEGE_BLADE) {
                    pose.translate(0,1.65F,0);
                    pose.mulPose(Axis.XP.rotationDegrees(88F));
                }
            }
            case PULL -> size *= Mth.lerp(eased, 1F, .18F);
            case FAN -> {
                if (cue.motif() != Motif.FUSE_COIL && cue.motif() != Motif.FUSES) size *= Mth.lerp(eased, .45F, 1.06F);
            }
            case COLLAPSE -> size *= .9F - .7F * Mth.sin(Mth.PI * t);
            case SIGNATURE -> {
                var profile = CombatChoreography.visual(cue.visualId());
                if (profile != null) switch (profile.route()) {
                    case SPIRAL -> { pose.translate(0, 2.5F * t, 0); pose.mulPose(Axis.YP.rotationDegrees(t * 160F)); }
                    case ORBIT -> pose.mulPose(Axis.YP.rotationDegrees(t * -250F));
                    case RAKE, FAN -> pose.translate(0, .1F, (t - .5F) * radius);
                    case CROSS -> pose.mulPose(Axis.ZP.rotationDegrees((t - .5F) * 70F));
                    case INWARD -> size *= Mth.lerp(eased, 1.1F, .27F);
                    case DESCENT -> pose.translate(0, (1 - eased) * 4F, 0);
                    case MIRROR -> pose.mulPose(Axis.YP.rotationDegrees(35F * Mth.sin(t * Mth.PI)));
                    case RING -> size *= Mth.lerp(eased, .4F, 1.05F);
                }
            }
            case TRAJECTORY -> {
                if (cue.motif() == Motif.LUNAR_CUT) pose.mulPose(Axis.XP.rotationDegrees(90F));
                if (cue.motif() == Motif.SALUTE_SHELL) return;
                if (cue.motif() == Motif.SOUL_BLUE_ARC || cue.motif() == Motif.SOUL_WISP
                        || cue.motif() == Motif.FAR_SIGHT_BOLT || cue.motif() == Motif.HORIZON_FIRE_BOLT
                        || cue.motif() == Motif.FEAST_CRESCENT) {
                    pose.translate(0, cue.motif() == Motif.SOUL_WISP ? .24F * Mth.sin(t * Mth.PI) : 0, radius * t);
                    size = cue.motif() == Motif.SOUL_BLUE_ARC || cue.motif() == Motif.FEAST_CRESCENT ? 1.65F + .12F * cue.evolution()
                            : cue.motif() == Motif.SOUL_WISP ? .33F : 1.15F;
                    pose.scale(size, size, size);
                    return;
                }
                if (cue.motif() == Motif.SILK_ECHO) {
                    pose.translate(0,0,eased*radius);
                    return;
                }
                float extension=cue.motif()==Motif.CONTRACT_CHAIN && cue.total()<=18
                        ? Mth.clamp(t*cue.total()/12F,.06F,1F):1F;
                pose.scale(1F + .12F * cue.evolution(), 1F + .15F * cue.evolution(), radius*extension);
                return;
            }
        }
        pose.scale(size, size, size);
    }

    private static void motes(PoseStack pose, Camera camera, Vec3 origin, Cue cue, int rgb,
                              float age, float t, int alpha, int count) {
        var vertices = buffers.getBuffer(CombatMeshes.MOTE);
        boolean moon = cue.motif() == Motif.LUNAR_SPLIT || cue.motif() == Motif.LUNAR_MOON;
        float span = moon ? 2.6F : Math.min(4F, cue.radius() * .42F);
        if (cue.motion() == Motion.HOLY_SLASH || cue.motion() == Motion.DOOM_SLASH || cue.motion() == Motion.PACK_RUSH) {
            float yaw = cue.yaw() * Mth.DEG_TO_RAD;
            origin = origin.add(-Mth.sin(yaw) * cue.radius() * t, .65F, Mth.cos(yaw) * cue.radius() * t);
        }
        for (int i = 0; i < count; i++) {
            float a = i * 2.4F + cue.id() * .47F + age * .07F;
            float radius = span * (.36F + .7F * t);
            float size = .055F + .025F * (i % 3) + .05F * t;
            pose.pushPose();
            pose.translate(origin.x + Mth.sin(a) * radius, origin.y + (i % 4) * .35F + t * .63F,
                    origin.z + Mth.cos(a) * radius);
            pose.mulPose(camera.rotation());
            var matrix = pose.last();
            CombatMeshes.vertex(vertices, matrix, -size, -size, 0, 0, 1, rgb, alpha);
            CombatMeshes.vertex(vertices, matrix, size, -size, 0, 1, 1, rgb, alpha);
            CombatMeshes.vertex(vertices, matrix, size, size, 0, 1, 0, rgb, alpha);
            CombatMeshes.vertex(vertices, matrix, -size, size, 0, 0, 0, rgb, alpha);
            pose.popPose();
        }
    }

    static void wings(AbstractClientPlayer player, PoseStack pose, MultiBufferSource buffers, float partial,
                      net.minecraft.client.model.geom.ModelPart body) {
        Visual visual = WINGS.get(player.getId());
        if (visual == null || player.level() != currentLevel || player.isSpectator()) return;
        long now = player.level().getGameTime();
        float age = visual.age(now, partial);
        int alpha = alpha(visual, age, now, partial);
        if (alpha < 4) return;
        float recoil = Mth.clamp((RECOIL.getOrDefault(player.getId(), now) - now - partial) / 8F, 0, 1);
        var mesh = CombatMeshes.get(Motif.RAVEN_WINGS);
        pose.pushPose();
        body.translateAndRotate(pose);
        pose.translate(0, .36F, .14F);
        float size = 1.09F + visual.cue.evolution() * .12F;
        pose.scale(size, -size, size);
        CombatMeshes.draw(mesh, Motif.RAVEN_WINGS, pose, buffers.getBuffer(mesh.material()), 0xFFFFFF,
                alpha, age, 0, recoil, 1, visual.cue.evolution());
        pose.popPose();
    }

    private static boolean attachedWings(Cue cue) {
        return cue.motif() == Motif.RAVEN_WINGS && cue.followEntity() != 0 && cue.motion() == Motion.FORM;
    }

    private static int alpha(Visual visual, float age, long now, float partial) {
        float remaining = visual.end - now - partial;
        if (visual.cue.phase() >= 32 && visual.cue.phase() <= 36
                && (visual.cue.motif() == Motif.NAIL_CROSSBOW || visual.cue.motif() == Motif.SALUTE_CANNON))
            return visual.cue.phase() == 32 ? (int) (255 * Mth.clamp((age + 1) / 5F, 0, 1)) : 255;
        float entrance = Mth.clamp((age + 1) / (visual.cue.motion() == Motion.FORM ? 7F : 2F), 0, 1);
        float exit = Mth.clamp(remaining / (visual.cue.motion() == Motion.FORM ? 8F : 4F), 0, 1);
        float softEntrance=entrance*entrance*(3-2*entrance);
        float softExit=exit*exit*(3-2*exit);
        return (int) (255 * softEntrance * (visual.cue.motif() == Motif.SILK_VOLLEY ? 1F : softExit));
    }

    private static int color(Tone tone) {
        return switch (tone) {
            case GOLD -> 0xFFE28D;
            case VIOLET -> 0xB792FF;
            case ORANGE -> 0xFFA35F;
            case SILVER -> 0xD7EAFF;
            case PINK -> 0xFFACDB;
            case CYAN -> 0x86EAFF;
            case GREEN -> 0xA0F6C8;
            case RED -> 0xFF6451;
        };
    }

    private record Visual(Cue cue, long end, long phaseStart, float fromYaw) {
        float age(long now, float partial) { return Math.max(0F, cue.total() - (end - now) + partial); }
    }

    private static final class FrameBudget {
        int echoes;
        int faces;
        int motes;
        int hero;
    }
}
