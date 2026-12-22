package com.rabpitz.classskilltree.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.math.Axis;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.network.CombatPackets.Cue;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.fml.ModList;

import java.util.HashMap;
import java.util.Map;

final class CombatPlayerPose {
    private static final Map<Integer, Pose> POSES = new HashMap<>();

    private CombatPlayerPose() {}

    static void receive(ClientLevel level, Cue cue) {
        if (!(level.getEntity(cue.actor()!=0?cue.actor():cue.followEntity()) instanceof AbstractClientPlayer player)) return;
        boolean closing=cue.remaining()<=0 && cue.actor()!=0 && cue.visualId()>0 && cue.phase()>=64;
        if (cue.remaining() <= 0 && !closing) {
            Pose existing = POSES.get(player.getId());
            if (existing != null && existing.source == cue.id()) {
                long now=level.getGameTime();
                POSES.put(player.getId(), new Pose(existing.source,Map.of(),now,now+4,false,existing.snapshot(now)));
            }
            return;
        }
        String name;
        boolean scripted=true;
        if (closing) {
            Pose current=POSES.get(player.getId());
            if (current!=null && current.scripted() && current.source()!=cue.id()) return;
            scripted=false;
            name="profile_"+cue.visualId()+(cue.phase()==64?"_finish":"_cancel");
        } else if (cue.motif() == Motif.CROWN_SWORD && cue.phase() == CombatPackets.KNIGHT_COMBO_POSE) name = "knightRoyalDive";
        else if (cue.motif() == Motif.CROWN_SWORD && cue.phase() == CombatPackets.KNIGHT_CROWN_POSE) name = "knightCrownCall";
        else if (cue.motif() == Motif.CROWN_SWORD && cue.phase() == CombatPackets.KNIGHT_SWING_POSE) {
            Pose current = POSES.get(player.getId());
            if (current != null && current.scripted() && current.end() - current.start() > 10) return;
            name = "knightCrownSwing";
        } else if (cue.motif() == Motif.LUNAR_MOON && cue.motion() == Motion.FORM) name = "moonDraw";
        else if (cue.motif() == Motif.LUNAR_SPLIT) name = "moonCut";
        else if (cue.motion() == Motion.DOOM_SLASH) name = "ravenCut";
        else if (cue.motion() == Motion.DOOM_DIVE) name = "ravenDive";
        else if (cue.motif() == Motif.PACK_CUT) name = "packFinish";
        else if (cue.motif() == Motif.REAVER_ARC) name = "reaverSlice";
        else if (cue.motif() == Motif.SILK_ECHO && cue.motion() == Motion.SLASH) name = "silkTurn";
        else if (cue.motif() == Motif.DASH_TRAIL && cue.motion() == Motion.TRAJECTORY) {
            if (cue.phase() == CombatPackets.KNIGHT_COMBO_TRAIL) return;
            name = "dash";
        }
        else if (cue.phase()==55&&cue.motif()==Motif.CREATURE_SHACKLES) name="hellgateRitual";
        else if (cue.phase()>=56&&cue.phase()<=63&&cue.motif().name().startsWith("CREATURE_"))
            name="creatureSkill"+(cue.phase()-56);
        else if (cue.actor()!=0 && cue.visualId()>0) {
            scripted=false;
            Pose current=POSES.get(player.getId());
            if (current!=null && current.scripted()) return;
            if (cue.motion()==Motion.FORM && cue.total()-cue.remaining()>9) return;
            String phase=cue.phase()==67 || cue.motion()==Motion.FORM && cue.phase()!=0 ? "_release"
                    : cue.motion()==Motion.FORM ? "_cast" : "_impact";
            name="profile_"+cue.visualId()+phase;
        } else return;
        long now = level.getGameTime();
        int duration = cue.motif() == Motif.LUNAR_SPLIT ? 12 : scripted?cue.total():10+cue.evolution()*2;
        if (cue.evolution()>0) name+="_lv"+(Math.min(cue.evolution(),3)+1);
        var clip=ClipLibrary.CLIPS.get(name);
        if (clip==null) return;
        Pose previous=POSES.get(player.getId());
        if(previous!=null && previous.source==cue.id() && previous.tracks==clip)return;
        Map<String,float[]> entry=previous==null?Map.of():previous.snapshot(now);
        POSES.put(player.getId(), new Pose(cue.id(), clip, now, now + duration, scripted, entry));
        if (ModList.get().isLoaded("playeranimator")) CombatPlayerAnimator.attach(player);
    }

    static Pose silkEcho(int evolution) {
        String name = evolution == 0 ? "silkTurn" : "silkTurn_lv" + (evolution + 1);
        return new Pose(0, ClipLibrary.CLIPS.get(name), 0, 14, true, Map.of());
    }

    static void tick(long tick) { POSES.values().removeIf(pose -> pose.end <= tick); }
    static void clear() { POSES.clear(); }

    static Pose get(AbstractClientPlayer player) { return POSES.get(player.getId()); }

    static void hand(RenderHandEvent event) {
        AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player == null || event.getHand() != InteractionHand.MAIN_HAND) return;
        Pose pose = get(player);
        if (pose == null) return;
        float elapsed=player.level().getGameTime()-pose.start+event.getPartialTick();
        boolean left = player.getMainArm() == HumanoidArm.LEFT;
        var stack = event.getPoseStack();
        stack.mulPose(Axis.XP.rotationDegrees(pose.rotation("rightArm",1,elapsed) * .19F));
        stack.mulPose(Axis.YP.rotationDegrees(pose.rotation("rightArm",2,elapsed) * (left ? -.27F : .27F)));
        stack.mulPose(Axis.ZP.rotationDegrees(pose.rotation("rightArm",3,elapsed) * (left ? -.26F : .26F)));
    }

    private static float ease(float time) {
        float t=Mth.clamp(time,0,1);
        return t*t*(3-2*t);
    }

    record Pose(int source, Map<String, float[][]> tracks, long start, long end, boolean scripted,
                Map<String,float[]> entry) {
        Map<String,float[]> snapshot(long now) {
            var values=new HashMap<String,float[]>();
            for(String bone : new String[]{"rightArm","leftArm","head","body","rightLeg","leftLeg"}){
                float elapsed=now-start;
                values.put(bone,new float[]{0,rotation(bone,1,elapsed),rotation(bone,2,elapsed),rotation(bone,3,elapsed)});
            }
            return values;
        }

        float rotation(String bone,int axis,float elapsed) {
            float duration=end-start;
            float t=Mth.clamp(elapsed/duration,0,1);
            float[] previous=entry.get(bone);
            float[][] keys=tracks.get(bone);
            float current=keys==null?0:sample(keys,axis,t);
            float output=Mth.lerp(ease(elapsed/Math.min(4,duration)),previous==null?0:previous[axis],current);
            return keys==null?output:output*ease((duration-elapsed)/Math.min(4,duration));
        }

        float sample(float[][] keys, int axis, float t) {
            if(t<=keys[0][0])return keys[0][axis];
            if(t>=keys[keys.length-1][0])return keys[keys.length-1][axis];
            int after = 1;
            while (after < keys.length - 1 && keys[after][0] < t) after++;
            float[] a = keys[after - 1], b = keys[after];
            float u = (t - a[0]) / (b[0] - a[0]);
            return Mth.lerp(ease(u), a[axis], b[axis]);
        }
    }

    private static final class ClipLibrary {
        private static final Map<String, Map<String, float[][]>> CLIPS = load();

        private static Map<String, Map<String, float[][]>> load() {
            try (var reader = CombatMeshes.open("player_clips.json")) {
                return new Gson().fromJson(reader, new TypeToken<Map<String, Map<String, float[][]>>>() {});
            } catch (java.io.IOException e) {
                throw new IllegalStateException("Could not read combat pose clips", e);
            }
        }
    }
}
