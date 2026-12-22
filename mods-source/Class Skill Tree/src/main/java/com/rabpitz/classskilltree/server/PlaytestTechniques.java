package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static com.rabpitz.classskilltree.server.WarriorRework.*;

final class PlaytestTechniques {
    private static final UUID RAMPAGE_SPEED = UUID.fromString("f63774c5-1d21-4766-a7d4-b6795d25f33c");
    private static final int[] RAMPAGE_TARGETS = {3,5,8,10};
    private static final int[] SILK_CUT = {12,18,26,36};
    private static final int[] FOUNDRY_WIDTH = {6,8,10,14,20};
    private static final String[] FOUNDRY_STEPS = {"blast_one","blast_two","blast_three","blast_four","blast_five"};

    private PlaytestTechniques() {}

    static boolean handles(String id) {
        return switch (id) {
            case "warrior_ordnance", "warrior_magnetic", "warrior_foundry", "warrior_blood_rampage",
                    "warrior_dread_end", "warrior_pirouette", "warrior_silk_volley" -> true;
            default -> false;
        };
    }

    static void start(ServerPlayer player, WarriorRework.Cast cast) {
        switch (cast.program) {
            case "warrior_blood_rampage" -> attribute(player,Attributes.ATTACK_SPEED,RAMPAGE_SPEED,.30);
            case "warrior_foundry" -> sound(player,cast.point,SoundEvents.PISTON_EXTEND,.8F,.66F);
            case "warrior_silk_volley" -> sound(player,cast.point,SoundEvents.AMETHYST_CLUSTER_HIT,1F,1.25F);
            default -> { }
        }
    }

    static boolean tick(ServerPlayer p, WarriorRework.Cast c, LivingEntity target, int tick, int end) {
        switch (c.program) {
            case "warrior_ordnance" -> {
                if (tick%20==1 && inside(c.point,p.position(),7))
                    CombatAbilities.evolutionCue(p.serverLevel(),p.position(),c.yaw,3.2F,Motif.FUSE_COIL,Tone.ORANGE,
                            22,Motion.ORBIT,c.upgrade,p.getId());
                if (tick == 40 || tick == 80 || tick == 120 || tick == 160 || tick == end)
                    ordnanceBeat(p,c,tick,end);
                while (!c.technique.anvils.isEmpty() && c.technique.anvils.peek().tick <= tick) {
                    Vec3 center=c.technique.anvils.remove().point;
                    radiusHit(p,center,2.6,c.tierDamage("anvil"),.45);
                    impact(p,center,c.yaw,2.8F,Motif.FAULTS,Tone.ORANGE,Motion.BURST,c.upgrade,
                            SoundEvents.GENERIC_EXPLODE,ParticleTypes.SMALL_FLAME);
                }
            }
            case "warrior_magnetic" -> magnetic(p,c,tick,end);
            case "warrior_foundry" -> {
                if (tick == end-28) {
                    CombatAbilities.anchoredEvolutionCue(p.serverLevel(), c.point, c.yaw, 7.5F,
                            Motif.FOUNDRY_REACTOR, Tone.SILVER, 28, Motion.FORM, c.upgrade, p.getId());
                    cue(p,c.point,c.yaw,9,Motif.PYLONS,Tone.ORANGE,28,Motion.RISE,c.upgrade);
                    sound(p,c.point,SoundEvents.ANVIL_PLACE,1.1F,.66F);
                } else if (tick == end-8) {
                    cue(p,c.point,c.yaw,9,Motif.COMPRESSION_TUBE,Tone.ORANGE,10,Motion.PULL,c.upgrade);
                    sound(p,c.point,SoundEvents.BEACON_POWER_SELECT,.90F,.54F);
                }
                int i=switch (tick) { case 40 -> 0; case 80 -> 1; case 120 -> 2; case 160 -> 3; default -> tick==end?4:-1; };
                if (i>=0) foundry(p,c,i);
            }
            case "warrior_blood_rampage" -> rampage(p,c,tick);
            case "warrior_dread_end" -> {
                if (tick>0 && tick%60==0) {
                    radiusHit(p,c.point,8,c.tierDamage("sweep"),.70);
                    impact(p,c.point,c.yaw,7.6F,Motif.SIEGE_BLADE,Tone.ORANGE,Motion.ORBIT,c.upgrade,
                            SoundEvents.ANVIL_LAND,ParticleTypes.CRIT);
                    cue(p,c.point,c.yaw,8,Motif.CRUSHER_RING,Tone.ORANGE,18,Motion.WAVE,c.upgrade);
                }
                if (tick==end) impact(p,c.point,c.yaw,8,Motif.FAULTS,Tone.ORANGE,Motion.BURST,c.upgrade,
                        SoundEvents.GENERIC_EXPLODE,ParticleTypes.EXPLOSION);
            }
            case "warrior_pirouette" -> {
                int count=c.tier+3;
                if (tick>=8 && (tick-8)%5==0 && (tick-8)/5<count) {
                    int index=(tick-8)/5;
                    Vec3 center=c.point;
                    Vec3 origin=center.add(forward(c.yaw+index*360F/count).scale(2.8));
                    trail(p,origin,center,Motif.SILK_ECHO,Tone.PINK,14,c.upgrade);
                    if (target!=null) {
                        cue(p,origin,c.yaw+index*360F/count,2,Motif.PIROUETTE,Tone.PINK,14,Motion.SLASH,c.upgrade);
                        radiusHit(p,center,2.6,c.tierDamage("echo"),0);
                        sound(p,origin,SoundEvents.PLAYER_ATTACK_SWEEP,.60F,1.05F+index*.07F);
                    }
                }
            }
            case "warrior_silk_volley" -> {
                if (target==null) return false;
                if (tick>0 && tick%6==0) {
                    CombatAbilities.physicalHit(p,target,SILK_CUT[c.tier]);
                    if (tick%24==0) sound(p,target.position(),SoundEvents.PLAYER_ATTACK_SWEEP,.53F,1.35F);
                }
            }
            default -> throw new IllegalStateException("Unknown playtest skill "+c.program);
        }
        return tick < end;
    }

    static boolean meleeProc(WarriorRework.Cast c) { return c.program.equals("warrior_ordnance")
            || c.program.equals("warrior_silk_volley") || c.program.equals("warrior_pirouette"); }

    static void attack(ServerPlayer p, WarriorRework.Cast c, LivingEntity target) {
        if (c.program.equals("warrior_silk_volley") || c.program.equals("warrior_pirouette")) {
            if (target.getUUID().equals(c.target) && c.elapsed-c.technique.lastProc>=8) {
                c.technique.lastProc=c.elapsed;
                CombatAbilities.evolutionCue(p.serverLevel(),p.position(),p.getYRot(),2.3F,Motif.SILK_ECHO,
                        Tone.PINK,12,Motion.SLASH,c.upgrade,p.getId());
            }
            return;
        }
        if (!c.program.equals("warrior_ordnance") || c.elapsed-c.technique.lastProc<8 || c.technique.anvils.size()>=4
                || c.elapsed+8>=c.skill.ticks() || !inside(c.point,p.position(),7) || !inside(c.point,target.position(),7)) return;
        c.technique.lastProc=c.elapsed;
        c.technique.anvils.add(new Pending(c.elapsed+8,target.position()));
        CombatAbilities.anchoredEvolutionCue(p.serverLevel(), target.position(), p.getYRot(), 3, Motif.FLAME_ANVIL,
                Tone.ORANGE, 8, Motion.FALL, c.upgrade, p.getId());
        sound(p,target.position(),SoundEvents.ANVIL_PLACE,.60F,.72F);
    }

    static void finish(ServerPlayer p, WarriorRework.Cast c) {
        if (c.program.equals("warrior_blood_rampage")) remove(p,Attributes.ATTACK_SPEED,RAMPAGE_SPEED);
    }

    private static void ordnanceBeat(ServerPlayer p, WarriorRework.Cast c, int tick, int end) {
        double radius=tick==end?7:5.5;
        for (LivingEntity enemy : enemies(p,c.point,radius,32)) {
            if (tick==40) enemy.setSecondsOnFire(4);
            if (tick==120 && Math.abs(enemy.getX()-c.point.x)>1.45 && Math.abs(enemy.getZ()-c.point.z)>1.45) continue;
            CombatAbilities.physicalHit(p,enemy,c.attack*(tick==end?1.65F:.85F));
            if (tick==end) push(enemy,c.point,.7);
        }
        Motif geometry = switch (tick) {
            case 40 -> Motif.FUSES;
            case 120 -> Motif.FUSE_COIL;
            default -> Motif.CHARGES;
        };
        Motion motion = tick==40 || tick==120 ? Motion.FAN : Motion.BURST;
        CombatAbilities.anchoredEvolutionCue(p.serverLevel(), c.point, c.yaw, (float) radius, geometry,
                Tone.ORANGE, tick==end ? 29 : 18, motion, c.upgrade, p.getId());
        sound(p, c.point, SoundEvents.GENERIC_EXPLODE, tick==end ? 1.2F : .8F, tick==end ? .62F : .98F);
    }

    private static void magnetic(ServerPlayer p, WarriorRework.Cast c, int tick, int end) {
        if (tick==20 || tick==40 || tick==60) {
            boolean shove=tick==40;
            for (LivingEntity enemy : enemies(p,c.point,6.5,36)) {
                push(enemy,c.point,shove?.68:-.54);
                CombatAbilities.physicalHit(p,enemy,c.attack);
            }
            cue(p,c.point,c.yaw,4,Motif.PISTONS,Tone.CYAN,12,shove?Motion.WALL:Motion.PULL,c.upgrade);
        }
        if (tick==end-6) {
            cue(p,c.point,c.yaw,3,Motif.COMPRESSION_TUBE,Tone.CYAN,7,Motion.PULL,c.upgrade);
            sound(p,c.point,SoundEvents.PISTON_CONTRACT,.76F,.72F);
        }
        if (tick==end) {
            Vec3 dir=forward(c.yaw), endPoint=c.point.add(dir.scale(10));
            var clip=p.serverLevel().clip(new ClipContext(c.point.add(0,.4,0),endPoint.add(0,.4,0),
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            double length=clip.getType()==HitResult.Type.MISS?10:Math.max(0,clip.getLocation().distanceTo(c.point.add(0,.4,0))-.15);
            if (length<.15) return;
            endPoint=c.point.add(dir.scale(length));
            trail(p,c.point,endPoint,Motif.RAM_SPIKES,Tone.CYAN,120,c.upgrade);
            cue(p,c.point,c.yaw,(float)length,Motif.COMPRESSION_TUBE,Tone.CYAN,14,Motion.BOLT,c.upgrade);
            Vec3 hitStart = c.point.add(0, .7, 0);
            Vec3 hitEnd = endPoint.add(0, .7, 0);
            var bounds = new net.minecraft.world.phys.AABB(hitStart, hitEnd).inflate(3, 3, 3);
            for (LivingEntity enemy : p.serverLevel().getEntitiesOfClass(LivingEntity.class, bounds,
                    e -> e.isAlive() && SiegeClassSkills.enemy(e)
                            && ramIntersects(e.getBoundingBox(), hitStart, hitEnd)
                            && p.serverLevel().clip(new ClipContext(hitStart, e.getBoundingBox().getCenter(),
                            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS)) {
                CombatAbilities.physicalHit(p,enemy,c.tierDamage("ram"));
                push(enemy,c.point,.6);
            }
            sound(p,endPoint,SoundEvents.PISTON_EXTEND,1.06F,.61F);
        }
    }

    private static boolean ramIntersects(net.minecraft.world.phys.AABB target, Vec3 from, Vec3 to) {
        var expanded = target.inflate(2.75, 2.1, 2.75);
        return expanded.contains(from) || expanded.clip(from, to).isPresent();
    }

    private static void foundry(ServerPlayer p, WarriorRework.Cast c, int index) {
        int half=FOUNDRY_WIDTH[index]/2;
        double amount=c.tierDamage(FOUNDRY_STEPS[index]);
        for (LivingEntity enemy : p.serverLevel().getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(c.point,c.point).inflate(half,5,half),
                e->e.isAlive() && SiegeClassSkills.enemy(e) && inside(c.point,e.position(),half))) {
            double distance=Math.sqrt(enemy.position().subtract(c.point).horizontalDistanceSqr());
            double fraction=index==4 ? 1-.6*Math.max(0,Math.min(1,(distance-2)/8)) : 1;
            CombatAbilities.physicalHit(p,enemy,(float)(amount*fraction));
            if(index==4) push(enemy,c.point,.92);
        }
        impact(p,c.point,c.yaw,half,index==4?Motif.FOUNDRY_CLOUD:Motif.FAULTS,Tone.ORANGE,
                index==4?Motion.ASCEND:Motion.BURST,c.upgrade,SoundEvents.GENERIC_EXPLODE,ParticleTypes.EXPLOSION);
        if (index == 4) {
            cue(p,c.point,c.yaw,10,Motif.CRUSHER_RING,Tone.GOLD,24,Motion.WAVE,c.upgrade);
            cue(p,c.point.add(0,1.25,0),c.yaw,8.5F,Motif.FOUNDRY_REACTOR,Tone.ORANGE,32,Motion.BURST,c.upgrade);
            cue(p,c.point.add(0,.3,0),c.yaw+35,9,Motif.FAULTS,Tone.RED,34,Motion.WAVE,c.upgrade);
            sound(p,c.point,SoundEvents.WARDEN_SONIC_BOOM,1.6F,.62F);
        } else {
            cue(p,c.point,c.yaw+index*27,half,Motif.CRUSHER_RING,Tone.ORANGE,14,Motion.WAVE,c.upgrade);
        }
    }

    private static void rampage(ServerPlayer p, WarriorRework.Cast c, int tick) {
        if (tick % 40 == 0) {
            CombatAbilities.evolutionCue(p.serverLevel(), p.position(), p.getYRot(), 3.8F,
                    Motif.BLOOD_ARC, Tone.RED, 42, Motion.ORBIT, c.upgrade, p.getId());
        }
        if (tick>=10 && (tick-10)%140==0) {
            var targets=enemies(p,p.position(),16,64);
            targets.sort(Comparator.comparingDouble(p::distanceToSqr));
            c.technique.targets=targets.stream().limit(RAMPAGE_TARGETS[c.tier]).map(LivingEntity::getUUID).toList();
            c.technique.step=0;
            c.technique.next=tick;
            cue(p,p.position(),p.getYRot(),3.1F,Motif.REAVER_ARC,Tone.RED,12,Motion.ORBIT,c.upgrade);
        }
        var state=c.technique;
        if (tick!=state.next || state.step>=state.targets.size()) return;
        UUID id=state.targets.get(state.step++);
        state.next=tick+6;
        if (!(p.serverLevel().getEntity(id) instanceof LivingEntity target) || !target.isAlive()
                || !SiegeClassSkills.enemy(target) || p.distanceToSqr(target)>24*24) return;
        Vec3 before=p.position();
        Vec3 offset=before.subtract(target.position()).multiply(1,0,1).normalize().scale(1.35);
        Vec3 after=target.position().add(offset);
        if (!p.serverLevel().hasChunkAt(BlockPos.containing(after)) || !CombatAbilities.canMove(p,after)) return;
        if (p.serverLevel().clip(new ClipContext(p.getEyePosition(),after.add(0,1,0),ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS) return;
        if (!CombatAbilities.move(p,after)) return;
        trail(p,before,after,Motif.DASH_TRAIL,Tone.RED,10,c.upgrade);
        CombatAbilities.evolutionCue(p.serverLevel(),target.position(),yaw(target.position().subtract(after)),
                2.1F,Motif.REAVER_ARC,Tone.RED,12,Motion.SLASH,c.upgrade,p.getId());
        CombatAbilities.physicalHit(p,target,c.tierDamage("blink"));
        sound(p,after,SoundEvents.PLAYER_ATTACK_SWEEP,.7F,.95F);
    }

    private static void radiusHit(ServerPlayer p,Vec3 center,double radius,float amount,double knockback) {
        for (LivingEntity enemy : enemies(p,center,radius,64)) {
            CombatAbilities.physicalHit(p,enemy,amount);
            if (knockback>0) push(enemy,center,knockback);
        }
    }

    private static boolean inside(Vec3 center,Vec3 point,double half) {
        return Math.abs(point.x-center.x)<=half && Math.abs(point.z-center.z)<=half && Math.abs(point.y-center.y)<=5;
    }

    static int audit(net.minecraft.commands.CommandSourceStack source) {
        var titan=com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("monster_hunter").get(2);
        var fenrir=com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("packmaster").get(2);
        var foundry=com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("iron_engineer").get(2);
        var silk=com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("blade_dancer").get(2);
        var rampage=com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("blood_reaver").get(2);
        var level=source.getLevel();
        var player=TreeDamageAudit.controlledAttacker(level,"a6d0da0e-209a-4afd-912e-ec02b2009327","PlaytestAudit");
        var target=net.minecraft.world.entity.EntityType.SPIDER.create(level);
        if (target==null) return 0;
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
        try {
            if (titan.ticks()!=120 || titan.ratio("main",3)!=11F || !titan.tierDamage("main")
                    || !fenrir.tierDamage("fenrir") || fenrir.ratio("fenrir",0)!=5F || fenrir.ratio("fenrir",3)!=10F
                    || foundry.ratio("blast_five",3)!=30F || rampage.ticks()!=500 || !rampage.tierDamage("blink")
                    || rampage.ratio("blink",2)!=10.0F)
                throw new IllegalStateException("Tier tables or timers");
            for (int tier=0; tier<4; tier++) {
                var cast=new WarriorRework.Cast(silk,0,10,Vec3.ZERO,target.getUUID(),0);
                cast.technique=new State();
                cast.tier=tier;
                int hits=0;
                float perBlade=switch (tier) { case 0 -> 12; case 1 -> 18; case 2 -> 26; default -> 36; };
                for (int i=1;i<=silk.ticks();i++) {
                    target.setHealth(500);
                    tick(player,cast,target,i,silk.ticks());
                    float lost=500-target.getHealth();
                    float expected=i%6==0 ? perBlade : 0;
                    if (Math.abs(lost-expected)>.01F)
                        throw new IllegalStateException("Silk tier "+tier+" tick "+i+" got "+lost+"; expected "+expected);
                    if (lost>0) hits++;
                }
                if (hits!=50) throw new IllegalStateException("Expected 50 blades, got "+hits);
            }
            source.sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                    "Playtest combat audit passed: tier damage keys, active durations, and 50 single blades at each of four tiers."),false);
            return 1;
        } catch (RuntimeException failure) {
            source.sendFailure(net.minecraft.network.chat.Component.literal("Playtest combat audit failed: "+failure.getMessage()));
            return 0;
        } finally {
            target.discard();
        }
    }

    static final class State {
        final ArrayDeque<Pending> anvils=new ArrayDeque<>();
        List<UUID> targets=List.of();
        int step;
        int next;
        int lastProc=-30;
    }

    private record Pending(int tick, Vec3 point) {}
}
