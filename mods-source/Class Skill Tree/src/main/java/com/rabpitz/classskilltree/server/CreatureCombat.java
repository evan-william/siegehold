package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import com.rabpitz.classskilltree.network.CombatPackets.CreatureLook;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import com.rabpitz.classskilltree.registry.CombatSounds;
import net.minecraftforge.network.PacketDistributor;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

@Mod.EventBusSubscriber(modid = "classskilltree")
public final class CreatureCombat {
    static final String SUMMON = "rpve_creature_summon";
    private static final net.minecraft.tags.TagKey<EntityType<?>> UNDEAD_TAG = creatureTag("undead");
    private static final net.minecraft.tags.TagKey<EntityType<?>> DEMON_TAG = creatureTag("demon");
    private static final net.minecraft.tags.TagKey<EntityType<?>> HUMANOID_TAG = creatureTag("living_humanoid");
    private static final net.minecraft.tags.TagKey<EntityType<?>> ANGEL_TAG = creatureTag("angel");
    private static final UUID RALLY_MOVEMENT = UUID.fromString("b67790c1-b8ed-491c-bd8f-608c32c92dbb");
    private static final UUID RALLY_ATTACK = UUID.fromString("6b9a1fba-73c0-4a01-9c90-a911fd57e661");
    private static final Map<UUID, Runtime> ACTIVE = new HashMap<>();
    private static final int[] ANGEL_CD = {20,40,35,70}, LICH_CD = {8,35,22,70};
    private static final float[] VERDICT = {5,8,10,15}, HOLY_SLASH = {4.44F,5.55F,6.66F,7.77F};
    private static final float[] BARRAGE = {.50F,.85F,1.30F,1.90F}, NOVA = {1.10F,1.80F,2.70F,4F};
    private static final float[] CATACLYSM = {.50F,.80F,1.25F,1.90F}, BANISH = {.10F,.12F,.15F,.20F};
    private static final float[] SANCTUARY = {.20F,.25F,.30F,.40F}, EMPOWER = {.50F,.70F,.90F,1.20F};
    private static final String[] UNIVERSAL = {"phase_step","haven_leap","rally_call","hold_the_line","quicken","reprise"};
    private static final int[] UNIVERSAL_CD = {14,18,26,30,40,45};
    private static final int FLIGHT_TICKS=200, FLIGHT_COOLDOWN=600;
    private static final String[] ARCH_ICONS = {"minecraft:blaze_powder","minecraft:goat_horn",
            "minecraft:bell","minecraft:golden_sword"};
    private static final String[] LICH_ICONS = {"minecraft:blue_ice","minecraft:wither_skeleton_skull",
            "minecraft:soul_lantern","minecraft:nether_star"};
    private CreatureCombat() {}

    private static final class Runtime {
        final ServerLevel level;
        final String form;
        final Cast[] casts = new Cast[4];
        final List<AbstractRecruitEntity> units = new ArrayList<>();
        final List<SoulBolt> bolts = new ArrayList<>(6);
        final Set<UUID> verdictHits = new HashSet<>();
        long lastHit = -121, lastEmpower = -6, stunned, nextInput, orbWindow, quicken, protectedUntil, flightEnd, momentum;
        int hits, orbs, lastSlot = -1;
        String lastUniversal;
        boolean locked, innateHealing;
        float orbHealing;
        Vec3 verdictAim;
        boolean verdictMiss, warnedFlight;
        UUID lastPillar;
        Vec3 stormCenter;
        Hellgate.State hellgate;
        final DaemonSkills.State daemon = new DaemonSkills.State();
        Runtime(ServerPlayer p, String form) { level=p.serverLevel(); this.form=form; }
    }

    private record Cast(long start,int duration,int tier,int stage,Vec3 point,Vec3 aim,float weapon,float magic) {}

    private static final class SoulBolt {
        final Vec3 aim;
        Vec3 direction;
        final float power;
        final int stage;
        Vec3 head;
        double remaining = 28;

        SoulBolt(Vec3 origin, Vec3 direction, float power,int stage) {
            this.head=origin;this.aim=direction;this.direction=direction;this.power=power;this.stage=stage;
        }
    }

    private static CompoundTag persisted(ServerPlayer p) {
        CompoundTag data=p.getPersistentData();
        if(!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        return data.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static String form(ServerPlayer p) {
        CompoundTag n=persisted(p).getCompound("ClassProgression");
        if(!n.getString("path").equals("creature")) return "";
        String evolution=n.getString("specialization");
        return evolution.isEmpty()?n.getString("subclass"):evolution;
    }

    static boolean unlocked(ServerPlayer p) { return arch(form(p)) || lich(form(p)) || demonLord(form(p)); }
    private static boolean arch(String f) { return f.equals("creature_archangel"); }
    private static boolean lich(String f) { return f.equals("creature_lich"); }
    private static boolean demonLord(String f) { return f.equals("creature_demon_lord"); }
    private static boolean demon(String f) { return demonLord(f)||f.equals("creature_demon"); }
    private static boolean angel(String f) { return arch(f)||f.equals("creature_angel"); }
    private static boolean undead(String f) { return lich(f)||f.equals("creature_undead"); }
    private static net.minecraft.tags.TagKey<EntityType<?>> creatureTag(String path) {
        return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                new ResourceLocation("rpve",path));
    }
    private static boolean undead(LivingEntity e) {
        return SiegeClassSkills.undead(e)||e.getType().is(UNDEAD_TAG)||e.getTags().contains("creature_undead_unit");
    }
    private static boolean enemy(LivingEntity e) { return e.isAlive()&&SiegeClassSkills.enemy(e)&&!e.getTags().contains(SUMMON); }
    private static long time(ServerPlayer p) { return p.serverLevel().getGameTime(); }
    private static int tier(ServerPlayer p) { return Math.min(3,Math.max(0,SiegeSpecializations.rank(p)-1)); }
    private static float wad(ServerPlayer p) { return (float)p.getAttributeValue(Attributes.ATTACK_DAMAGE)*1.375F; }
    private static float magic(ServerPlayer p) {
        var power=p.getAttribute(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.SPELL_POWER.get());
        return (float)Math.max(1,power==null?10:power.getValue()*10);
    }
    private static int stage(ServerPlayer p,int slot) {
        int paid=persisted(p).getCompound("ClassProgression").getInt("specializationUpgrades");
        return Math.min(tier(p),paid>>>((slot+1)*2)&3);
    }
    private static CompoundTag timers(ServerPlayer p) {
        CompoundTag n=persisted(p);
        if(!n.contains("CreatureCooldowns")) n.put("CreatureCooldowns",new CompoundTag());
        return n.getCompound("CreatureCooldowns");
    }
    private static String key(Runtime s,int slot) { return s.form+slot; }
    private static int cooldown(ServerPlayer p,Runtime s,int slot) {
        if(demon(s.form))return DaemonSkills.COOLDOWNS[slot];
        int seconds=(arch(s.form)?ANGEL_CD:LICH_CD)[slot];
        int percent=slot>=3?0:SkillTreeServer.hasCreatureNode(p,"creature_steady_pulse_2")?6:
                SkillTreeServer.hasCreatureNode(p,"creature_steady_pulse")?3:0;
        return Math.round(seconds*20*(100-percent)/100F);
    }
    private static Runtime runtime(ServerPlayer p,String f) {
        Runtime s=ACTIVE.get(p.getUUID());
        if(s!=null && (!s.form.equals(f)||s.level!=p.serverLevel())) { clear(p);s=null; }
        if(s==null){s=new Runtime(p,f);ACTIVE.put(p.getUUID(),s);display(p,look(f),false);}
        return s;
    }

    static boolean input(ServerPlayer p,int input) {
        String form=form(p);
        if(form.isEmpty()) return false;
        if(!p.isAlive()||p.isSpectator()) return true;
        Runtime s=runtime(p,form);
        long now=time(p);
        if(now<s.nextInput||now<s.stunned) return true;
        s.nextInput=now+4;
        if(input==3||input==4) {
            var equipped=SkillTreeServer.equippedPassives(p);
            if(input-3<equipped.size()) universal(p,s,equipped.get(input-3));
            return true;
        }
        if(!unlocked(p))return true;
        if(input==7){if(arch(form))startFlight(p,s);return true;}
        int slot=input==6?3:input;
        if(slot<0||slot>=4||s.casts[slot]!=null||timers(p).getLong(key(s,slot))>now)return true;
        Vec3 at=p.position();
        if(demonLord(form)) {
            int stage=stage(p,slot);
            int duration=switch(slot){case 0->400;case 1->500;case 2->DaemonSkills.GAZE_TICKS[stage];default->Hellgate.DURATION+Hellgate.RITUAL_TICKS;};
            s.casts[slot]=new Cast(now,duration,tier(p),stage,at,p.getLookAngle(),wad(p),magic(p));
            timers(p).putLong(key(s,slot),now+duration+cooldown(p,s,slot));
            if(slot<3){s.lastSlot=slot;s.lastUniversal=null;}
            if(slot==0) {
                s.daemon.orbs=0;
                DaemonSkills.cue(p,at,Motif.HELLGATE_METEOR,1.4F,Motion.RISE,24,stage,p.getId());
            } else if(slot==1) {
                DaemonSkills.cue(p,at,Motif.CREATURE_EMPOWER,1.05F,Motion.RISE,23,stage,p.getId());
            } else if(slot==2) {
                DaemonSkills.gaze(p,stage);
            } else {
                s.hellgate=Hellgate.open(p,stage);
            }
            announceSignature(p,form,slot,at,0xFF6642);
            return true;
        }
        if(slot==3&&arch(form)&&!CombatAbilities.canMove(p,at.add(0,2.5,0))) {
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("Need space above."),true);
            s.nextInput=now+10;
            return true;
        }
        int tier=tier(p);
        int duration=arch(form)?new int[]{400,500,200+40*tier,94}[slot]:new int[]{26,600,5,160}[slot];
        Cast c=new Cast(now,duration,tier,stage(p,slot),at,p.getLookAngle(),wad(p),magic(p));
        s.casts[slot]=c;
        if(slot<3){s.lastSlot=slot;s.lastUniversal=null;}
        timers(p).putLong(key(s,slot),now+duration+cooldown(p,s,slot));
        if(slot==1) spawnHost(p,s,c);
        if(slot==3&&lich(form)){s.stormCenter=c.point;s.lastPillar=null;}
        if(slot==3&&arch(form)){
            s.verdictAim=Vec3.directionFromRotation(0,p.getYRot());
            s.verdictMiss=false;
            s.verdictHits.clear();
        }
        Motif motif=(arch(form)?new Motif[]{Motif.CREATURE_EMPOWER,Motif.CREATURE_HOST,Motif.CREATURE_SANCTUARY,Motif.CREATURE_VERDICT}
                :new Motif[]{Motif.CREATURE_SOULFROST,Motif.CREATURE_LEGION,Motif.CREATURE_SIPHON,Motif.CREATURE_CATACLYSM})[slot];
        int soundId=(arch(form)?0:4)+slot;
        int poseTicks=slot==3?(arch(form)?76:30):slot==1?24:slot==2?14:12;
        CombatAbilities.sendRangerPhase(p,0,at,p.getYRot(),1.6F,motif,angel(form)?Tone.GOLD:Tone.CYAN,
                poseTicks,56+soundId,Motion.RISE,0,c.stage);
        CombatSounds.playCreature(s.level, at, (arch(form) ? 0 : 4) + slot, CombatSounds.Phase.CAST, c.stage);
        announceSignature(p,form,slot,at,arch(form)?0xFFE1A5:0x78DBEE);
        return true;
    }

    private static void announceSignature(ServerPlayer p,String form,int slot,Vec3 point,int color){
        String name=com.rabpitz.classskilltree.data.CreatureSkills.skillName(form,slot);
        if(slot==3)CombatAbilities.announceUltimate(p,name,color);
        else CombatAbilities.announceSkill(p,point,name);
    }

    static List<com.rabpitz.classskilltree.network.CombatPackets.Slot> hud(ServerPlayer p) {
        String f=form(p);
        if(f.isEmpty())return List.of();
        Runtime s=runtime(p,f);
        var list=new ArrayList<com.rabpitz.classskilltree.network.CombatPackets.Slot>(6);
        var equipped=SkillTreeServer.equippedPassives(p);
        long now=time(p);
        for(int slot=0;slot<6;slot++) {
            String id=slot>=4 && slot-4<equipped.size()?equipped.get(slot-4):"";
            Cast cast=slot<4?s.casts[slot]:null;
            int remaining=(int)Math.max(0,cast!=null?cast.start+cast.duration-time(p):
                    timers(p).getLong(slot<4?key(s,slot):id)-now);
            var entry=com.rabpitz.classskilltree.data.SkillTreeDefinitions.passive(id).orElse(null);
            String icon=slot<4?(demon(f)?switch(slot){case 0->"minecraft:fire_charge";case 1->"minecraft:blaze_powder";
                case 2->"minecraft:fermented_spider_eye";default->"minecraft:magma_block";}:(angel(f)?ARCH_ICONS:LICH_ICONS)[slot]):entry==null?"":entry.icon();
            var state=slot<4&&!unlocked(p)?com.rabpitz.classskilltree.network.CombatPackets.State.LOCKED:
                    cast!=null?com.rabpitz.classskilltree.network.CombatPackets.State.ACTIVE:
                    remaining>0?com.rabpitz.classskilltree.network.CombatPackets.State.COOLDOWN:
                    icon.isEmpty()?com.rabpitz.classskilltree.network.CombatPackets.State.EMPTY:
                    com.rabpitz.classskilltree.network.CombatPackets.State.READY;
            list.add(new com.rabpitz.classskilltree.network.CombatPackets.Slot(icon,state,remaining,
                    cast!=null?cast.duration:slot<4?cooldown(p,s,slot):universalCooldownTicks(id),
                    slot==0?(demon(f)?s.daemon.orbs:s.hits):0,
                    slot==0?(arch(f)?7:demonLord(f)?DaemonSkills.maxOrbs(stage(p,0)):0):0,
                    demon(f)?0xFF6642:angel(f)?0xFFE1A5:0x78DBEE));
        }
        return list;
    }

    static int universalCooldownSeconds(ServerPlayer p,String id) {
        return (int)((Math.max(0,timers(p).getLong(id)-time(p))+19)/20);
    }

    private static int universalCooldownTicks(String id) {
        for(int i=0;i<UNIVERSAL.length;i++)
            if(id.equals("creature_"+UNIVERSAL[i]+"_passive"))return UNIVERSAL_CD[i]*20;
        return 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
        String f=form(p);
        if(f.isEmpty()||!p.isAlive()||p.isSpectator()){clear(p);return;}
        Runtime s=runtime(p,f);
        long now=time(p);
        boolean lock=undead(f)&&p.getHealth()<=1&&s.casts[3]==null;
        if(now%100==0||s.locked!=lock){s.locked=lock;display(p,look(f),lock);}
        if(now<s.stunned){p.setDeltaMovement(0,Math.min(0,p.getDeltaMovement().y),0);p.hurtMarked=true;}
        if(now%20==0) sun(p,f);
        if(now%80==0&&undead(f))dread(p,s);
        if(now%10==0&&SkillTreeServer.hasCreatureNode(p,"creature_clear_head")) shortenDebuffs(p);
        if(now%5==0) s.units.removeIf(unit->!unit.isAlive());
        if(now%120==0 && arch(f)) healAngelHost(p,s);
        if(s.flightEnd!=0) {
            if(now>=s.flightEnd)endFlight(p,s,true);
            else {
                if(!p.getAbilities().flying&&!p.onGround()&&!p.isPassenger()&&!p.isFallFlying()){
                    p.getAbilities().flying=true;
                    p.onUpdateAbilities();
                }
                if(!s.warnedFlight&&now>=s.flightEnd-20){
                s.warnedFlight=true;
                p.playNotifySound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,net.minecraft.sounds.SoundSource.PLAYERS,.65F,1.4F);
                }
            }
        }
        tickBolts(p,s);
        if(demon(f)) {
            DaemonSkills.fireballs(p,s.daemon,now);
            if(p.isOnFire())p.clearFire();
            if(now%20==0)for(var effect:new ArrayList<>(p.getActiveEffects()))
                if(effect.getEffect().getCategory()==MobEffectCategory.HARMFUL)p.removeEffect(effect.getEffect());
        }
        if(now<s.quicken){
            CompoundTag cooldowns=timers(p);
            for(String id:UNIVERSAL){
                if(id.equals("quicken"))continue;
                String key="creature_"+id+"_passive";
                long ready=cooldowns.getLong(key);
                if(ready>now)cooldowns.putLong(key,ready-1);
            }
        }
        for(int slot=0;slot<4;slot++) {
            Cast c=s.casts[slot];
            if(c!=null) {
                int age=(int)(now-c.start);
                if(arch(f))angelTick(p,s,c,slot,age);
                else if(lich(f))lichTick(p,s,c,slot,age);
                else if(demonLord(f)){
                    if(slot==0) {
                        if(age>=c.duration)DaemonSkills.release(p,s.daemon,c.stage);
                    }else if(slot==1)DaemonSkills.brand(p,age,c.stage);
                    else if(slot==3&&s.hellgate!=null)Hellgate.tick(p,s.hellgate,s.units,age);
                }
                if(age>=c.duration||!demon(f)&&slot==1&&age>=5&&s.units.isEmpty()) {
                    if(!demon(f)&&slot==1||s.hellgate!=null&&slot==3)discardUnits(s);
                    if(slot==3&&s.hellgate!=null){Hellgate.close(s.level,s.hellgate);s.hellgate=null;}
                    s.casts[slot]=null;
                    int ticks=arch(f)&&slot==3&&s.verdictMiss?700:cooldown(p,s,slot);
                    timers(p).putLong(key(s,slot),now+ticks);
                    if(!demon(f))CombatSounds.playCreature(s.level, c.point, (arch(f) ? 0 : 4) + slot, CombatSounds.Phase.TAIL, c.stage);
                }
            }else if(slot<3&&now<s.quicken){
                String key=key(s,slot);
                long ready=timers(p).getLong(key);
                if(ready>now)timers(p).putLong(key,ready-1);
            }
        }
        if(now%10==0) {
            CombatAbilities.requestHud(p);
            if(p.connection!=null)
                SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->p),lookState(p,s));
        }
    }

    private static void angelTick(ServerPlayer p,Runtime s,Cast c,int slot,int age) {
        if(slot==2 && age==1)visual(p,c.point,Motif.CREATURE_SANCTUARY,6+2*c.tier,Motion.LINK,c.duration,c.stage);
        if(slot==2 && age==c.duration-10 && c.stage==3)visual(p,c.point,Motif.CREATURE_SANCTUARY,6+2*c.tier,Motion.COLLAPSE,12,c.stage);
        if(slot==0 && c.stage>0 && age%24==1)visual(p,p.position().add(0,.3,0),Motif.CREATURE_EMPOWER,.85F,Motion.ORBIT,22,c.stage);
        if(slot==2 && age>0 && age%10==0) for(var target:area(p,c.point,6+2*c.tier)) {
            if(friend(p,target))target.heal(target.getMaxHealth()*new float[]{.004F,.005F,.006F,.0075F}[c.tier]);
            else if(enemy(target)&&(undead(target)||target.getType().is(DEMON_TAG)||target.getTags().contains("rpve_demon"))) {
                effect(target,MobEffects.MOVEMENT_SLOWDOWN,24,SiegeSpecializations.executable(target)?1:0);
                CombatAbilities.hit(p,target,c.magic*new float[]{.125F,.175F,.225F,.30F}[c.tier]*(SiegeSpecializations.executable(target)?1F:.5F));
            }
        }
        if(slot!=3) return;
        if(age<=30){
            Vec3 flat=p.getLookAngle().multiply(1,0,1).normalize();
            if(flat.lengthSqr()>.1)s.verdictAim=flat;
        }
        if(age==30){
            Vec3 marked=c.point.add(s.verdictAim.multiply(1,0,1).normalize().scale(6));
            visual(p,marked,Motif.CREATURE_SANCTUARY,3,Motion.LINK,24,c.stage);
            if(c.stage==3)visual(p,p.position().add(0,1.1,0),Motif.CREATURE_ANGEL_WINGS,3.8F,Motion.SHEAR,29,c.stage);
            p.playNotifySound(net.minecraft.sounds.SoundEvents.LODESTONE_COMPASS_LOCK,net.minecraft.sounds.SoundSource.PLAYERS,.7F,1.22F);
        }
        if(age>0&&age<=48) {
            double lift=age<22?.28:.078;
            if(p.getY()<c.point.y+6 && CombatAbilities.canMove(p,p.position().add(0,lift+.2,0))){
                Vec3 velocity=p.getDeltaMovement();
                p.setDeltaMovement(velocity.x*.55,lift,velocity.z*.55);
                p.hurtMarked=true;
                p.resetFallDistance();
            }
        }
        if(age<=40&&age%6==0)for(var target:verdictTargets(p,c.point,s.verdictAim,30))
            if(SiegeSpecializations.executable(target)){target.getPersistentData().putLong("CreatureRoot",time(p)+16);}
            else {effect(target,MobEffects.MOVEMENT_SLOWDOWN,20,3);}
        if(age==54) {
            CombatAbilities.shakeVerdict(p,c.point,c.stage);
            CombatSounds.playCreature(p.serverLevel(), c.point, 3, CombatSounds.Phase.IMPACT, c.stage);
            float yaw=(float)Math.toDegrees(Math.atan2(-s.verdictAim.x,s.verdictAim.z));
            CombatAbilities.sendRangerPhase(p,0,p.position().add(s.verdictAim.scale(5)).add(0,1.1,0),yaw,7+c.stage*1.2F,
                    Motif.CREATURE_VERDICT,Tone.GOLD,30,0,Motion.SHEAR,0,c.stage);
            CombatAbilities.sendRangerPhase(p,0,c.point,yaw,30,Motif.CREATURE_EMPOWER,Tone.GOLD,24,0,
                    Motion.HOLY_SLASH,0,c.stage);
            effect(p,MobEffects.SLOW_FALLING,55,0);
        }
        if(age>=54&&age<=78&&age%4==2){
            double reach=5+(age-54)*25/24.0;
            for(var target:verdictTargets(p,c.point,s.verdictAim,reach)) {
                if(s.verdictHits.size()>=40)break;
                if(!s.verdictHits.add(target.getUUID()))continue;
                hit(p,target,c.weapon*(VERDICT[c.tier]+(undead(target)?5:0)));
                effect(target,MobEffects.MOVEMENT_SLOWDOWN,100,0);
                var n=target.getPersistentData();
                n.putLong("CreatureCorrosion",time(p)+(SiegeSpecializations.executable(target)?100:50));
                n.putUUID("CreatureCorrosionOwner",p.getUUID());
                n.putFloat("CreatureCorrosionDamage",c.weapon*new float[]{.3F,.4F,.5F,.7F}[c.tier]);
                if(s.verdictHits.size()<=12)visual(p,target.position().add(0,target.getBbHeight()+.25,0),
                        Motif.CREATURE_HALO,.45F,Motion.LINK,SiegeSpecializations.executable(target)?100:50,c.stage);
            }
        }
        if(age==78){
            s.verdictMiss=s.verdictHits.isEmpty();
            if(s.verdictMiss)p.displayClientMessage(net.minecraft.network.chat.Component.literal("Divine Verdict missed."),true);
            if(c.stage>=2)visual(p,c.point.add(s.verdictAim.scale(19)),Motif.CREATURE_VERDICT,4,Motion.BURST,25,c.stage);
        }
    }

    private static List<LivingEntity> verdictTargets(ServerPlayer p,Vec3 origin,Vec3 aim,double reach){
        var targets=frontalTargets(p,origin,aim,reach);
        targets.sort(Comparator.comparingDouble(target->target.distanceToSqr(origin)));
        return targets.size()>40?targets.subList(0,40):targets;
    }

    private static List<LivingEntity> frontalTargets(ServerPlayer p,Vec3 origin,Vec3 aim,double reach){
        var targets=p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(origin,origin).inflate(reach,9,reach),
                target->enemy(target)&&insideVerdict(origin,aim,target.position(),reach)
                        && ray(p,origin.add(0,1,0),target.getBoundingBox().getCenter())
                        .distanceToSqr(target.getBoundingBox().getCenter())<.04);
        return targets;
    }

    private static boolean insideVerdict(Vec3 origin,Vec3 aim,Vec3 target,double reach){
        Vec3 gap=target.subtract(origin).multiply(1,0,1);
        return gap.lengthSqr()<=reach*reach && (gap.lengthSqr()<=1 || gap.normalize().dot(aim)>=.707);
    }

    private static void lichTick(ServerPlayer p,Runtime s,Cast c,int slot,int age) {
        if(slot==0&&age>=2&&(age-2)%4==0&&(age-2)/4<3+c.tier) {
            int shot=(age-2)/4;
            float offset=shot==0?0:(shot%2==0?1:-1)*6*net.minecraft.util.Mth.DEG_TO_RAD;
            Vec3 start=p.getEyePosition(),look=p.getLookAngle().yRot(offset),end=ray(p,start,start.add(look.scale(28)));
            s.bolts.add(new SoulBolt(start,look,c.magic*BARRAGE[c.tier],c.stage));
            CombatAbilities.rangerTrail(p,start,end,Motif.CREATURE_SOULFROST,Tone.CYAN,
                    Math.max(1,(int)Math.ceil(start.distanceTo(end)/2.0)),c.stage);
        }
        if(slot==2&&age==2){
            CombatSounds.playCreature(p.serverLevel(), c.point, 6, CombatSounds.Phase.IMPACT, c.stage);
            var targets=area(p,c.point,7+2*c.tier).stream().filter(CreatureCombat::enemy).toList();
            healInnate(p,s,Math.min(p.getMaxHealth()*.6F,Math.min(8,targets.size())*(4+2*c.tier)));
            for(var target:targets){
                CombatAbilities.hit(p,target,c.magic*NOVA[c.tier]);
                int ticks=SiegeSpecializations.executable(target)?(target.getTags().contains("commander")?30:60):15;
                target.getPersistentData().putLong("CreatureRoot",time(p)+ticks);
            }
            visual(p,c.point,Motif.CREATURE_SIPHON,7+2*c.tier,Motion.WAVE,c.stage==3?40:24,c.stage);
            if(c.stage>0)for(var chained:targets.stream().limit(8).toList()){
                if(c.stage>=2)CombatAbilities.rangerTrail(p,chained.position(),p.position().add(.4,1.1,0),
                        Motif.CREATURE_SIPHON,Tone.CYAN,12,c.stage);
                else visual(p,chained.position(),Motif.CREATURE_SHACKLES,1,Motion.RISE,20,c.stage);
            }
        }
        if(slot!=3)return;
        if(age==1)visual(p,c.point,Motif.CREATURE_SIPHON,15,Motion.LINK,c.duration,c.stage);
        if(age==14)visual(p,c.point.add(0,6,0),Motif.CREATURE_PHYLACTERY,3+c.stage*.55F,Motion.ORBIT,120,c.stage);
        if(age==36 && c.stage>=1)visual(p,c.point.add(0,7,0),Motif.CREATURE_CATACLYSM,6+c.stage,Motion.ORBIT,93,c.stage);
        if(age>0&&age<=20&&CombatAbilities.canMove(p,p.position().add(0,.5,0))){
            Vec3 velocity=p.getDeltaMovement();
            p.setDeltaMovement(velocity.x*.75,.24,velocity.z*.75);
            p.hurtMarked=true;
            p.resetFallDistance();
        }
        if(age==148){
            visual(p,s.stormCenter.add(0,-2,0),Motif.CREATURE_SIPHON,15,Motion.WAVE,26,c.stage);
            visual(p,s.stormCenter.add(0,5,0),Motif.CREATURE_CATACLYSM,7+c.stage,Motion.COLLAPSE,26,c.stage);
            CombatSounds.playCreature(p.serverLevel(),s.stormCenter,7,CombatSounds.Phase.IMPACT,c.stage);
        }
        if(age%5==0)s.stormCenter=p.position();
        if(age>0&&age%10==0&&age<=c.duration){
            Vec3 center=s.stormCenter;
            var enemies=area(p,center,15).stream().filter(CreatureCombat::enemy).toList();
            for(var target:enemies){effect(target,MobEffects.WITHER,40,2);effect(target,MobEffects.BLINDNESS,40,0);}
            var picks=enemies.stream().filter(e->!e.getUUID().equals(s.lastPillar)).toList();
            LivingEntity selected=picks.isEmpty()?null:picks.get(p.getRandom().nextInt(picks.size()));
            double angle=p.getRandom().nextDouble()*Math.PI*2, radius=p.getRandom().nextDouble()*14;
            Vec3 at=selected==null?center.add(Math.cos(angle)*radius,-3,Math.sin(angle)*radius):selected.position();
            s.lastPillar=selected==null?null:selected.getUUID();
            float drained=0;
            for(var target:enemies)if(target.distanceToSqr(at)<=2.2*2.2){
                float bonus=target.getType().is(ANGEL_TAG)||!undead(target)&&(target.getType().is(HUMANOID_TAG)
                        ||target instanceof AbstractRecruitEntity)?1.30F:1;
                float before=target.getHealth();
                if(CombatAbilities.hit(p,target,c.magic*CATACLYSM[c.tier]*bonus))
                    drained+=Math.max(0,before-target.getHealth());
            }
            visual(p,at,Motif.CREATURE_CATACLYSM,3,Motion.FALL,14,c.stage);
            if(drained>0&&p.getHealth()<p.getMaxHealth()){
                healInnate(p,s,cataclysmRecovery(drained));
                CombatAbilities.rangerTrail(p,at.add(0,.75,0),p.position().add(0,1.2,0),
                        Motif.CREATURE_SIPHON,Tone.CYAN,10,c.stage);
            }else if(c.stage>0&&age%20==0)CombatAbilities.rangerTrail(p,p.position().add(.4,1.25,0),at,
                    Motif.CREATURE_SIPHON,Tone.CYAN,8,c.stage);
            if(age%20==0)CombatSounds.playCreature(p.serverLevel(), at, 7, CombatSounds.Phase.IMPACT, c.stage);
        }
        if(age==c.duration)effect(p,MobEffects.SLOW_FALLING,30,0);
    }

    private static void tickBolts(ServerPlayer p,Runtime state) {
        var iterator=state.bolts.iterator();
        while(iterator.hasNext()) {
            SoulBolt bolt=iterator.next();
            Vec3 direct=bolt.direction;
            var target=area(p,bolt.head,10).stream().filter(CreatureCombat::enemy)
                    .filter(e->e.getBoundingBox().getCenter().subtract(bolt.head).normalize().dot(bolt.aim)>.9945)
                    .filter(e->ray(p,bolt.head,e.getBoundingBox().getCenter()).distanceToSqr(e.getBoundingBox().getCenter())<.01)
                    .min(Comparator.comparingDouble(e->e.distanceToSqr(bolt.head))).orElse(null);
            if(target!=null){
                Vec3 wish=target.getBoundingBox().getCenter().subtract(bolt.head).normalize();
                double angle=Math.acos(Math.max(-1,Math.min(1,direct.dot(wish))));
                if(angle>0.0001)bolt.direction=direct.lerp(wish,Math.min(1,.06981/angle)).normalize();
            }
            double step=Math.min(2,bolt.remaining);
            Vec3 end=ray(p,bolt.head,bolt.head.add(bolt.direction.scale(step)));
            Vec3 hitPoint=null;
            double distance=Double.POSITIVE_INFINITY;
            for(var collider:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(bolt.head,end).inflate(.24),CreatureCombat::enemy)) {
                AABB bounds=collider.getBoundingBox().inflate(.24);
                Vec3 intersect=bounds.contains(bolt.head)?bolt.head:bounds.clip(bolt.head,end).orElse(null);
                if(intersect!=null&&bolt.head.distanceToSqr(intersect)<distance){
                    hitPoint=intersect;distance=bolt.head.distanceToSqr(intersect);
                }
            }
            if(hitPoint!=null){
                healInnate(p,state,1);
                CombatAbilities.rangerTrail(p,hitPoint,p.position().add(.4,1.2,0),Motif.SOUL_WISP,Tone.CYAN,7,bolt.stage);
                for(var victim:area(p,hitPoint,1.5))if(enemy(victim)){
                    CombatAbilities.hit(p,victim,bolt.power);
                    boolean light=SiegeSpecializations.executable(victim);
                    effect(victim,MobEffects.MOVEMENT_SLOWDOWN,light?60:30,light?2:1);
                }
                visual(p,hitPoint,Motif.CREATURE_SOULFROST,1.1F,Motion.BURST,10,bolt.stage);
                iterator.remove();
                continue;
            }
            if(bolt.head.distanceToSqr(end)<step*step-.001 || bolt.remaining<=step){
                iterator.remove();
                continue;
            }
            bolt.head=end;bolt.remaining-=step;
        }
    }

    private static void healInnate(ServerPlayer p,Runtime state,float amount){
        if(amount<=0)return;
        state.innateHealing=true;
        try { p.heal(amount); }
        finally { state.innateHealing=false; }
    }

    private static float cataclysmRecovery(float healthLost){
        return Math.min(2F,Math.max(0F,healthLost)*.10F);
    }

    @SubscribeEvent
    public static void finishRottenFlesh(LivingEntityUseItemEvent.Finish event){
        if(event.getEntity() instanceof ServerPlayer p&&event.getItem().is(Items.ROTTEN_FLESH)){
            String current=form(p);
            if(undead(current))healInnate(p,runtime(p,current),1F);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void rejectExternalHealing(LivingHealEvent event){
        if(event.getEntity().getTags().contains("creature_undead_unit")){
            event.setCanceled(true);
            return;
        }
        if(!(event.getEntity() instanceof ServerPlayer p)||!undead(form(p)))return;
        Runtime state=ACTIVE.get(p.getUUID());
        if(state==null||!state.innateHealing)event.setCanceled(true);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void rejectHealingEffects(MobEffectEvent.Applicable event){
        if(event.getEntity() instanceof ServerPlayer demonPlayer&&demon(form(demonPlayer))
                &&event.getEffectInstance().getEffect().getCategory()==MobEffectCategory.HARMFUL){
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
            return;
        }
        if((event.getEntity().getTags().contains("creature_undead_unit")
                ||event.getEntity() instanceof ServerPlayer p && undead(form(p)))
                && event.getEffectInstance().getEffect()==MobEffects.REGENERATION)
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void rejectHealingDrink(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!undead(form(p)))return;
        if(event.getItemStack().is(Items.ROTTEN_FLESH)&&p.getHealth()<p.getMaxHealth()&&!p.canEat(false)){
            p.startUsingItem(event.getHand());
            event.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
            event.setCanceled(true);
            return;
        }
        if(!(event.getItemStack().getItem() instanceof PotionItem)
                ||event.getItemStack().getUseAnimation()!=UseAnim.DRINK)return;
        if(net.minecraft.world.item.alchemy.PotionUtils.getMobEffects(event.getItemStack()).stream().noneMatch(
                effect->effect.getEffect()==MobEffects.HEAL || effect.getEffect()==MobEffects.REGENERATION))return;
        event.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
        event.setCanceled(true);
        p.displayClientMessage(net.minecraft.network.chat.Component.literal("Undead cannot drink healing or regeneration potions."),true);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void lockdown(LivingHurtEvent e) {
        if(!(e.getSource().getEntity() instanceof ServerPlayer p))return;
        Runtime state=ACTIVE.get(p.getUUID());
        if(state!=null&&time(p)<state.stunned&&!CombatAbilities.generated()
                || undead(form(p))&&p.getHealth()<=1&&(state==null||state.casts[3]==null))
            e.setCanceled(true);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void daemonAttack(LivingAttackEvent e) {
        if(!(e.getEntity().level() instanceof ServerLevel level))return;
        if(e.getEntity() instanceof ServerPlayer p&&demon(form(p))&&DaemonSkills.fire(e.getSource())){
            e.setCanceled(true);
            return;
        }
        if(e.getSource().getEntity() instanceof LivingEntity attacker){
            long now=level.getGameTime();
            if(DaemonSkills.stunned(attacker,now)||DaemonSkills.possessed(attacker,now)
                    &&(!enemy(e.getEntity())||DaemonSkills.possessed(e.getEntity(),now)))e.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void damage(LivingDamageEvent e) {
        if(!(e.getEntity().level() instanceof ServerLevel level))return;
        if(e.getEntity() instanceof ServerPlayer target) {
            String f=form(target);
            Runtime s=ACTIVE.get(target.getUUID());
            if(s!=null&&s.protectedUntil>time(target))e.setAmount(e.getAmount()*.6F);
            if(demonLord(f))e.setAmount(e.getAmount()*com.rabpitz.classskilltree.data.CreatureSkills.daemonDamageTaken(target.getHealth(),target.getMaxHealth()));
            if(s!=null&&e.getSource().is(DamageTypes.FALL)
                    &&SkillTreeServer.hasCreatureNode(target,"creature_soft_landing"))e.setAmount(e.getAmount()*.70F);
            if(angel(f)){
                if(e.getSource().getEntity() instanceof LivingEntity source&&undead(source))e.setAmount(e.getAmount()*(arch(f)?.85F:1.15F));
                if(e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE))e.setAmount(e.getAmount()*(arch(f)?1.05F:1.10F));
            }
        }
        if(e.getEntity() instanceof AbstractRecruitEntity unit){
            if(unit.getTags().contains("creature_undead_unit")&&e.getSource() instanceof SpellDamageSource spell
                    &&spell.spell().getSchoolType().getId().getPath().equals("holy")){
                unit.getPersistentData().putLong("CreatureRoot",level.getGameTime()+40);
                effect(unit,MobEffects.WEAKNESS,40,0);
            }
            if(unit.getTags().contains("creature_angel_unit")){
                if(e.getSource().getEntity() instanceof LivingEntity source && undead(source))e.setAmount(e.getAmount()*1.15F);
                if(e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE))e.setAmount(e.getAmount()*1.10F);
            }
            if(unit.getOwnerUUID()!=null && level.getEntity(unit.getOwnerUUID()) instanceof ServerPlayer owner
                    &&owner.distanceToSqr(unit)<=144&&SkillTreeServer.hasCreatureNode(owner,"creature_steady_ranks"))
                e.setAmount(e.getAmount()*.95F);
        }
        var hold=e.getEntity().getPersistentData();
        if(hold.getLong("CreatureHold")>level.getGameTime())e.setAmount(e.getAmount()*(1-hold.getFloat("CreatureHoldReduction")));
        for(ServerPlayer caster:level.players()){
            Runtime s=ACTIVE.get(caster.getUUID());
            if(s==null||!arch(s.form)||s.casts[2]==null)continue;
            Cast dome=s.casts[2];
            int radius=6+2*dome.tier;
            if(e.getEntity().distanceToSqr(dome.point)<=radius*radius&&friend(caster,e.getEntity())){
                e.setAmount(e.getAmount()*(1-SANCTUARY[dome.tier]));
                break;
            }
        }
        if(e.getEntity() instanceof ServerPlayer p&&undead(form(p))&&!e.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)
                &&!e.getSource().is(DamageTypes.GENERIC_KILL)){
            Runtime s=runtime(p,form(p));
            if(e.getSource() instanceof SpellDamageSource spell&&spell.spell().getSchoolType().getId().getPath().equals("holy")
                    &&s.casts[3]==null)s.stunned=time(p)+(lich(s.form)?20:40);
            float floor=p.getPersistentData().getBoolean("CreatureSun")&&e.getSource().is(DamageTypes.ON_FIRE)?Math.max(1,p.getMaxHealth()*.25F):1;
            e.setAmount(Math.min(e.getAmount(),Math.max(0,p.getHealth()-floor)));
        }
        if(e.getSource().getEntity() instanceof AbstractRecruitEntity unit && unit.getOwnerUUID()!=null && enemy(e.getEntity())&&e.getAmount()>0
                &&level.getEntity(unit.getOwnerUUID()) instanceof ServerPlayer owner){
            Runtime gate=ACTIVE.get(owner.getUUID());
            if(gate!=null&&gate.hellgate!=null&&Hellgate.special(owner,gate.hellgate,unit,e))return;
            if(unit.getTags().contains("creature_angel_unit")){
                boolean targetIsUndead=undead(e.getEntity());
                e.setAmount(e.getAmount()*1.10F*(targetIsUndead?1.20F:1F));
                if(targetIsUndead&&unit.getRandom().nextFloat()<.10F)fear(owner,e.getEntity());
            }
            if(unit.getTags().contains("creature_undead_unit")&&undead(e.getEntity()))
                e.getEntity().getPersistentData().putLong(provocationKey(unit),level.getGameTime()+300);
            if(owner.distanceToSqr(unit)<=144&&SkillTreeServer.hasCreatureNode(owner,"creature_command_presence"))
                e.setAmount(e.getAmount()*1.05F);
        }
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||e.getAmount()<=0)return;
        String f=form(p);
        if(f.isEmpty())return;
        Runtime s=runtime(p,f);
        if(demon(f)){DaemonSkills.onHit(p,e,demonLord(f),s.casts[1]!=null,stage(p,1));return;}
        if(!enemy(e.getEntity()))return;
        if(s.momentum>time(p)&&!CombatAbilities.generated()){
            s.momentum=0;
            e.setAmount(e.getAmount()*1.10F);
        }
        if(undead(f)){
            if(p.getHealth()<=1&&s.casts[3]==null)e.setAmount(0);
            else if(!CombatAbilities.generated()&&undead(e.getEntity()))
                e.getEntity().getPersistentData().putLong(provocationKey(p),time(p)+300);
            return;
        }
        if(!angel(f)||CombatAbilities.generated())return;
        boolean melee=CombatAbilities.isMeleeHit(e,p);
        boolean weapon=melee||e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE);
        if(!weapon&&!(e.getSource() instanceof SpellDamageSource))return;
        var target=e.getEntity();
        e.setAmount(e.getAmount()*1.10F*(arch(f)&&weapon?1.25F:1)*(undead(target)?arch(f)?1.35F:1.20F:1));
        if(undead(target)&&p.getRandom().nextFloat()<(arch(f)?.4F:.1F))fear(p,target);
        if(!arch(f))return;
        if(melee&&s.lastHit!=time(p)){
            if(time(p)-s.lastHit>120)s.hits=0;
            s.lastHit=time(p);
            if(++s.hits==7){
                s.hits=0;
                float power=wad(p)*HOLY_SLASH[tier(p)];
                CombatAbilities.queueRangerEffect(p,()->slash(p,power,0,true));
            }
        }
        Cast power=s.casts[0];
        if(melee&&power!=null&&time(p)-s.lastEmpower>=6){
            s.lastEmpower=time(p);
            CombatAbilities.queueRangerEffect(p,()->slash(p,power.weapon*EMPOWER[power.tier],power.stage,false));
        }
    }

    private static void slash(ServerPlayer p,float damage,int stage,boolean wave) {
        Vec3 from=p.getEyePosition(),look=p.getLookAngle();
        Vec3 end=ray(p,from,from.add(look.scale(wave?12:8)));
        double width=wave?1.5:1.25;
        double length=from.distanceTo(end);
        var targets=p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(from,end).inflate(width),target->{
            if(!enemy(target))return false;
            Vec3 delta=target.getBoundingBox().getCenter().subtract(from);
            double along=delta.dot(look);
            return along>=0&&along<=length&&delta.subtract(look.scale(along)).lengthSqr()<=width*width;
        });
        for(var target:targets){
            boolean isUndead=undead(target);
            float damageHit=damage*(isUndead?1.35F:1);
            hit(p,target,damageHit);
            if(!wave&&isUndead&&p.getRandom().nextFloat()<BANISH[tier(p)]){
                if(target.isAlive()&&target.getHealth()<=target.getMaxHealth()*.5F&&SiegeSpecializations.executable(target))
                    hit(p,target,Math.max(damageHit,target.getHealth()*8));
                else if(SiegeSpecializations.executable(target))hit(p,target,damageHit);
                else {
                    var data=target.getPersistentData();
                    if(data.getLong("CreatureSmiteReady")<=time(p)){
                        data.putLong("CreatureSmiteReady",time(p)+60);
                        hit(p,target,damageHit);
                    }
                }
            }
        }
        if(wave){
            Vec3 impact=targets.stream().min(Comparator.comparingDouble(p::distanceToSqr))
                    .map(LivingEntity::position).orElse(end);
            for(var target:area(p,impact,5))if(enemy(target)&&undead(target))fear(p,target);
            visual(p,impact,Motif.CREATURE_HALO,5,Motion.WAVE,17,stage);
        }
        CombatAbilities.rangerTrail(p,from,end,Motif.CREATURE_EMPOWER,Tone.CYAN,11,stage);
    }

    private static void fear(ServerPlayer p,LivingEntity target){
        var n=target.getPersistentData();
        if(!(target instanceof Mob mob)||mob.isNoAi()||n.getLong("CreatureFearResolve")>time(p))return;
        if(!SiegeSpecializations.executable(target)){
            effect(target,MobEffects.WEAKNESS,40,0);
            n.putLong("CreatureFearResolve",time(p)+160);
            return;
        }
        n.putLong("CreatureFear",time(p)+160);n.putLong("CreatureFearResolve",time(p)+280);
        n.putUUID("CreatureFearOwner",p.getUUID());
        visual(p,target.position().add(0,1,0),Motif.HOLY_ARC,.8F,Motion.RISE,19,0);
    }

    @SubscribeEvent
    public static void mobTick(LivingEvent.LivingTickEvent e){
        if(!(e.getEntity().level() instanceof ServerLevel level))return;
        var entity=e.getEntity();
        long clock=level.getGameTime();
        if(entity.getPersistentData().getLong("CreatureRoot")>clock){
            entity.setDeltaMovement(0,Math.min(0,entity.getDeltaMovement().y),0);
            if(entity instanceof Mob mob)mob.getNavigation().stop();
        }
        if(entity.tickCount%10!=0)return;
        if(entity instanceof Mob mob)DaemonSkills.steer(mob,clock);
        if(entity.getPersistentData().contains("CreatureRally")&&entity.getPersistentData().getLong("CreatureRally")<=clock)
            clearRally(entity);
        var target=e.getEntity();
        var n=target.getPersistentData();
        long now=level.getGameTime();
        if(target instanceof Mob watcher&&watcher.getTarget()!=null
                &&undeadNeutrality(watcher,watcher.getTarget(),now))watcher.setTarget(null);
        if(target instanceof Mob mob&&n.getLong("CreatureFear")>now&&n.hasUUID("CreatureFearOwner")
                &&level.getEntity(n.getUUID("CreatureFearOwner")) instanceof LivingEntity p&&p.isAlive()){
            Vec3 to=target.position().add(target.position().subtract(p.position()).multiply(1,0,1).normalize().scale(7));
            mob.setTarget(null);mob.getNavigation().moveTo(to.x,to.y,to.z,1.25);
        }
        if(target.tickCount%20==0&&n.getLong("CreatureCorrosion")>now&&n.hasUUID("CreatureCorrosionOwner")
                &&level.getEntity(n.getUUID("CreatureCorrosionOwner")) instanceof ServerPlayer p&&arch(form(p)))
            hit(p,target,n.getFloat("CreatureCorrosionDamage"));
    }

    @SubscribeEvent
    public static void target(LivingChangeTargetEvent e){
        if(!(e.getEntity().level() instanceof ServerLevel level)||e.getNewTarget()==null)return;
        var data=e.getEntity().getPersistentData();
        if(DaemonSkills.possessed(e.getEntity(),level.getGameTime())
                &&(!enemy(e.getNewTarget())||DaemonSkills.possessed(e.getNewTarget(),level.getGameTime()))){
            e.setNewTarget(null);
            return;
        }
        if(data.getLong("HellgateCharmedUntil")>level.getGameTime()&&data.hasUUID("HellgateCharmer")){
            Runtime owner=ACTIVE.get(data.getUUID("HellgateCharmer"));
            if(owner!=null&&owner.hellgate!=null&&owner.hellgate.charmed.containsKey(e.getEntity())){
                e.setNewTarget(null);
                return;
            }
        }
        if(undeadNeutrality(e.getEntity(),e.getNewTarget(),level.getGameTime()))e.setNewTarget(null);
    }

    private static boolean undeadNeutrality(LivingEntity watcher,LivingEntity candidate,long now){
        boolean concealed=candidate instanceof ServerPlayer player ? undead(form(player))
                : candidate.getTags().contains("creature_undead_unit");
        return concealed&&undead(watcher)&&watcher.getPersistentData().getLong(provocationKey(candidate))<=now;
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void death(LivingDeathEvent e){
        if(e.getSource().getEntity() instanceof ServerPlayer p&&SiegeClassSkills.enemy(e.getEntity())){
            Runtime s=ACTIVE.get(p.getUUID());
            if(s!=null&&demonLord(s.form)&&s.casts[0]!=null&&time(p)<end(s.casts[0]))
                DaemonSkills.collect(p,s.daemon,s.casts[0].stage,(int)(end(s.casts[0])-time(p)));
        }
        grantOrb(e);
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void dismissDeadSummon(LivingDeathEvent event) {
        if(!(event.getEntity() instanceof AbstractRecruitEntity recruit)
                ||!recruit.getTags().contains(SUMMON)||!(recruit.level() instanceof ServerLevel level))return;
        event.setCanceled(true);
        grantOrb(event);
        if(recruit.getOwnerUUID()!=null&&level.getEntity(recruit.getOwnerUUID()) instanceof ServerPlayer owner) {
            Runtime state=ACTIVE.get(owner.getUUID());
            if(state!=null)state.units.remove(recruit);
            visual(owner,recruit.position(),recruit.getTags().contains("creature_angel_unit")?
                    Motif.CREATURE_HOST:Motif.CREATURE_LEGION,1,Motion.COLLAPSE,15,0);
        }
        discardSummon(level,recruit);
    }

    private static void grantOrb(LivingDeathEvent e){
        var dead=e.getEntity();
        if(dead.getTags().contains("rpve_no_orb")||e.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)
                ||e.getSource().is(DamageTypes.GENERIC_KILL))return;
        if(!(dead.level() instanceof ServerLevel level)||!SiegeClassSkills.enemy(dead)&&!dead.getTags().contains(SUMMON))return;
        UUID owner=dead instanceof AbstractRecruitEntity unit&&dead.getTags().contains(SUMMON)?unit.getOwnerUUID():null;
        Entity killer=e.getSource().getEntity();
        var nearest=level.getEntitiesOfClass(ServerPlayer.class,dead.getBoundingBox().inflate(12),
                     p->p.isAlive()&&lich(form(p))&&p.distanceToSqr(dead)<=144&&(owner==null||owner.equals(p.getUUID()))
                             &&(p.getHealth()<p.getMaxHealth()||mageData(p).getMana()<maxMana(p)))
                .stream().min(Comparator.<ServerPlayer>comparingDouble(p->p.distanceToSqr(dead))
                        .thenComparingInt(p->p==killer?0:1).thenComparing(ServerPlayer::getUUID)).orElse(null);
        if(nearest==null)return;
        Runtime s=runtime(nearest,form(nearest));
        long now=time(nearest);
        if(now>=s.orbWindow){s.orbWindow=now+200;s.orbs=0;s.orbHealing=0;}
        float heal=(2+tier(nearest))*(s.orbs++<6?1F:.25F)*(dead.getTags().contains(SUMMON)?.5F:1F);
        heal=Math.min(40-s.orbHealing,heal);
        if(heal<=0)return;
        healInnate(nearest,s,heal);s.orbHealing+=heal;
        float base=maxMana(nearest)*(.01F+.005F*tier(nearest));
        float mana=base*(s.orbs<=6?1F:.25F)*(owner==null?1F:.5F);
        mageData(nearest).addMana(Math.min(mana,Math.max(0,maxMana(nearest)-mageData(nearest).getMana())));
        if(s.orbs<=8)CombatAbilities.rangerTrail(nearest,dead.position(),nearest.position().add(0,1.2,0),Motif.SOUL_WISP,Tone.CYAN,13,0);
    }

    private static String provocationKey(LivingEntity p){return "CreatureProvoked:"+p.getUUID();}
    private static io.redspace.ironsspellbooks.api.magic.MagicData mageData(ServerPlayer p) {
        return io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p);
    }
    private static float maxMana(ServerPlayer p){
        var mana=p.getAttribute(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA.get());
        return mana==null?0:(float)mana.getValue();
    }
    private static void dread(ServerPlayer p,Runtime state) {
        var checked=new HashSet<Integer>();
        dreadFrom(p,p,checked);
        for(var unit:state.units)
            if(unit.isAlive()&&unit.getTags().contains("creature_undead_unit"))dreadFrom(p,unit,checked);
    }

    private static void dreadFrom(ServerPlayer p,LivingEntity source,Set<Integer> checked){
        for(var target:p.serverLevel().getEntitiesOfClass(AbstractRecruitEntity.class,
                source.getBoundingBox().inflate(6),unit->unit.distanceToSqr(source)<=36&&enemy(unit)
                        &&!unit.isNoAi()&&SiegeSpecializations.executable(unit))){
            var tag=target.getPersistentData();
            if(checked.add(target.getId())&&tag.getLong("CreatureFearResolve")<=time(p)&&p.getRandom().nextFloat()<.30F){
                tag.putLong("CreatureFear",time(p)+80);
                tag.putLong("CreatureFearResolve",time(p)+320);
                tag.putUUID("CreatureFearOwner",source.getUUID());
                visual(p,target.position(),Motif.CREATURE_SHACKLES,.7F,Motion.RISE,16,0);
            }
        }
    }
    private static void shortenDebuffs(ServerPlayer p){
        for(var debuff:List.copyOf(p.getActiveEffects())) if(debuff.getEffect().getCategory()==MobEffectCategory.HARMFUL
                &&debuff.getDuration()>1&&!debuff.isInfiniteDuration()){
            p.removeEffect(debuff.getEffect());
            p.addEffect(new MobEffectInstance(debuff.getEffect(),debuff.getDuration()-1,debuff.getAmplifier(),
                    debuff.isAmbient(),debuff.isVisible(),debuff.showIcon()));
        }
    }
    private static void rally(LivingEntity e,long expiry) {
        clearRally(e);
        var operation=net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL;
        var movement=e.getAttribute(Attributes.MOVEMENT_SPEED);
        if(movement!=null) movement.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(RALLY_MOVEMENT,"Creature Rally",.15,operation));
        var attack=e.getAttribute(Attributes.ATTACK_SPEED);
        if(attack!=null)attack.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(RALLY_ATTACK,"Creature Rally",.15,operation));
        e.getPersistentData().putLong("CreatureRally",expiry);
    }
    private static void clearRally(LivingEntity e){
        var movement=e.getAttribute(Attributes.MOVEMENT_SPEED);
        if(movement!=null)movement.removeModifier(RALLY_MOVEMENT);
        var attack=e.getAttribute(Attributes.ATTACK_SPEED);
        if(attack!=null)attack.removeModifier(RALLY_ATTACK);
        e.getPersistentData().remove("CreatureRally");
    }

    private static void sun(ServerPlayer p,String f){
        boolean light=p.serverLevel().isDay()&&p.serverLevel().canSeeSky(p.blockPosition().above())
                &&!p.isInWaterRainOrBubble()&&p.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
        boolean burn=light&&f.equals("creature_undead")&&CreatureConfig.SUN_BURN.get();
        p.getPersistentData().putBoolean("CreatureSun",burn);
        if(burn)p.setSecondsOnFire(2);
        if(light&&lich(f))effect(p,MobEffects.WEAKNESS,24,0);
    }

    private static void spawnHost(ServerPlayer p,Runtime s,Cast c){
        boolean holy=arch(s.form);
        var roster=CreatureSummonEquipment.roster(holy,c.stage);
        int count=roster.count();
        for(int i=0;i<count;i++){
            boolean ranged=i>=roster.melee()&&i<roster.melee()+roster.archers();
            boolean mage=i>=roster.melee()+roster.archers();
            var type=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("recruits",ranged?"bowman":"recruit"));
            if(type==null||!(type.create(s.level) instanceof AbstractRecruitEntity unit))continue;
            double angle=i*2*Math.PI/count;
            Vec3 at=null;
            for(int attempt=0;attempt<5;attempt++){
                double radius=3.0+(double)i/count+attempt*.8;
                double yaw=angle+attempt*.55;
                Vec3 candidate=p.position().add(Math.cos(yaw)*radius,0,Math.sin(yaw)*radius);
                if(!s.level.hasChunkAt(BlockPos.containing(candidate)))continue;
                unit.moveTo(candidate.x,candidate.y,candidate.z,p.getYRot(),0);
                if(s.level.noCollision(unit)){at=candidate;break;}
            }
            if(at==null)continue;
            unit.setCustomName(net.minecraft.network.chat.Component.literal(holy?
                    mage?"Angel Mage":ranged?"Angel Archer":"Angel Knight":
                    mage?"Grave Mage":ranged?"Risen Skeleton":"Risen Zombie"));
            unit.addTag(SUMMON);unit.setIsOwned(true);unit.setOwnerUUID(Optional.of(p.getUUID()));
            unit.setCanPickUpLoot(false);unit.setHunger(100F);unit.setAggroState(1);unit.setFollowState(0);unit.setListen(false);
            unit.getInventory().clearContent();unit.setShouldRanged(ranged);
            CreatureSummonEquipment.equip(unit,holy,ranged,mage,c.stage);
            unit.addTag(holy?"creature_angel_unit":"creature_undead_unit");
            if(holy) {
                if(s.level.getRandom().nextBoolean()) unit.addTag("creature_angel_skin_two");
                if(mage) unit.addTag("creature_angel_mage");
                if(ranged) unit.addTag("creature_angel_archer");
            }
            double hp=holy?(ranged?.4:mage?.60:.60):(ranged?.35:mage?.40:.50);
            unit.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.max(20,p.getMaxHealth()*hp));
            unit.setHealth(unit.getMaxHealth());
            var attack=unit.getAttribute(Attributes.ATTACK_DAMAGE);
            if(attack!=null)attack.setBaseValue(Math.max(3,c.weapon*(holy?(ranged?.4:.35):(ranged?.30:.35))));
            if(!s.level.addFreshEntity(unit))continue;
            var team=p.getTeam() instanceof net.minecraft.world.scores.PlayerTeam owned
                    ? owned : s.level.getScoreboard().getPlayerTeam("Defender");
            if(team!=null)s.level.getScoreboard().addPlayerToTeam(unit.getScoreboardName(),team);
            s.units.add(unit);
            display(unit,summonLook(unit),false);
            visual(p,at,holy?Motif.CREATURE_HOST:Motif.CREATURE_LEGION,1.65F,holy?Motion.FALL:Motion.RISE,22,c.stage);
            if(c.stage>=2 && i<6)visual(p,at.add(0,holy?5:0,0),holy?Motif.CREATURE_HALO:Motif.CREATURE_SHACKLES,
                    1.35F,holy?Motion.FALL:Motion.RISE,15+i*2,c.stage);
        }
        s.level.playSound(null,p.blockPosition(),holy?net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE:net.minecraft.sounds.SoundEvents.WITHER_SPAWN,
                net.minecraft.sounds.SoundSource.PLAYERS,1F,.95F);
    }

    private static void healAngelHost(ServerPlayer owner,Runtime s){
        for(AbstractRecruitEntity mage:s.units){
            if(!mage.isAlive()||!mage.getTags().contains("creature_angel_mage"))continue;
            var target=area(owner,mage.position(),12).stream().filter(e->friend(owner,e)&&e.getHealth()<e.getMaxHealth())
                    .min(Comparator.comparingDouble(e->e.getHealth()/e.getMaxHealth())).orElse(null);
            if(target!=null){
                target.heal(.04F*target.getMaxHealth());
                CombatAbilities.rangerTrail(owner,mage.getEyePosition(),target.getBoundingBox().getCenter(),
                        Motif.CREATURE_HOST,Tone.GOLD,9,stage(owner,1));
            }
        }
    }

    private static void universal(ServerPlayer p,Runtime s,String id){
        if(timers(p).getLong(id)>time(p))return;
        int index=Arrays.asList(UNIVERSAL).indexOf(id.replace("creature_","").replace("_passive",""));
        if(index<0)return;
        Vec3 start=p.position();
        if(index<2){
            var target=index==1?area(p,start,20).stream().filter(e->e!=p&&friend(p,e))
                    .filter(e->e.getEyePosition().subtract(p.getEyePosition()).normalize().dot(p.getLookAngle())>.92)
                    .min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null):null;
            Vec3 wish=target==null?ray(p,p.getEyePosition(),p.getEyePosition().add(p.getLookAngle().scale(index==0?7:12))).add(0,-p.getEyeHeight(),0):
                    target.position().add(1,0,0);
            Vec3 safe=start;
            for(int step=1;step<=10;step++){
                Vec3 next=start.lerp(wish,step*.1);
                if(!CombatAbilities.canMove(p,next))break;
                safe=next;
            }
            if(safe.distanceToSqr(start)<.25||!CombatAbilities.move(p,safe))return;
            if(index==0)s.protectedUntil=time(p)+8;
            else {
                effect(p,MobEffects.MOVEMENT_SPEED,40,0);
                if(target!=null)SiegeSpecializations.ward(target,target.getMaxHealth()*.06F,p.server.overworld().getGameTime(),80);
            }
            if(SkillTreeServer.hasCreatureNode(p,"creature_momentum"))s.momentum=time(p)+80;
            CombatAbilities.rangerTrail(p,start,safe,angel(s.form)?Motif.HOLY_ARC:Motif.SOUL_WISP,Tone.CYAN,13,0);
        } else if(index==2||index==3){
            var units=area(p,start,index==2?16:10).stream().filter(e->e instanceof AbstractRecruitEntity unit&&unit.isOwnedBy(p)).toList();
            for(var e:units.isEmpty()?List.of(p):units){
                if(index==2)rally(e,time(p)+160);
                else{
                    e.getPersistentData().putLong("CreatureHold",time(p)+120);
                    e.getPersistentData().putFloat("CreatureHoldReduction",e==p?.15F:.20F);
                }
            }
            visual(p,start,Motif.CATHEDRAL,6,Motion.WAVE,20,0);
        }else if(index==4)s.quicken=time(p)+120;
        else{
            if(s.lastUniversal==null&&(s.lastSlot<0||s.casts[s.lastSlot]!=null))return;
            String key=s.lastUniversal!=null?s.lastUniversal:key(s,s.lastSlot);
            long end=timers(p).getLong(key);
            if(end<=time(p))return;
            timers(p).putLong(key,time(p)+(end-time(p))*3/5);
        }
        timers(p).putLong(id,time(p)+UNIVERSAL_CD[index]*20L);
        if(index!=5)s.lastUniversal=id;
        com.rabpitz.classskilltree.data.SkillTreeDefinitions.passive(id)
                .ifPresent(skill->CombatAbilities.announceSkill(p,start,skill.title()));
    }

    private static void startFlight(ServerPlayer p,Runtime s){
        var a=p.getAbilities();
        if(s.flightEnd>time(p)){
            if(!a.flying&&!p.isPassenger()&&!p.isFallFlying()){
                if(p.onGround()&&!CombatAbilities.move(p,p.position().add(0,.32,0)))return;
                a.flying=true;
                if(p.connection!=null)p.onUpdateAbilities();
            }
            return;
        }
        if(a.mayfly||p.isPassenger()||p.isFallFlying()||s.casts[3]!=null||timers(p).getLong("flight")>time(p))return;
        Vec3 origin=p.position();
        if(p.onGround()&&!CombatAbilities.move(p,origin.add(0,.32,0)))return;
        var n=new CompoundTag();n.putBoolean("mayfly",a.mayfly);n.putBoolean("flying",a.flying);n.putFloat("speed",a.getFlyingSpeed());
        persisted(p).put("CreatureFlight",n);
        s.flightEnd=time(p)+FLIGHT_TICKS;
        timers(p).putLong("flight",s.flightEnd+FLIGHT_COOLDOWN);
        s.warnedFlight=false;
        a.mayfly=true;a.flying=true;a.setFlyingSpeed(a.getFlyingSpeed()*.7F);
        if(p.connection!=null)p.onUpdateAbilities();
        visual(p,p.position(),Motif.CREATURE_HALO,5,Motion.WAVE,24,1);
    }
    private static void endFlight(ServerPlayer p,Runtime s,boolean glide){
        var root=persisted(p);
        if(!root.contains("CreatureFlight"))return;
        var n=root.getCompound("CreatureFlight");var a=p.getAbilities();
        a.mayfly=n.getBoolean("mayfly")||p.isCreative()||p.isSpectator();a.flying=a.mayfly&&n.getBoolean("flying");
        a.setFlyingSpeed(n.getFloat("speed"));
        if(p.connection!=null)p.onUpdateAbilities();
        root.remove("CreatureFlight");if(s!=null)s.flightEnd=0;
        timers(p).putLong("flight",Math.max(timers(p).getLong("flight"),time(p)+FLIGHT_COOLDOWN));
        if(glide)effect(p,MobEffects.SLOW_FALLING,60,0);
    }
    private static void clear(ServerPlayer p){
        Runtime s=ACTIVE.remove(p.getUUID());
        if(s!=null){display(p,0,false);endFlight(p,s,false);DaemonSkills.close(p,s.daemon);if(s.hellgate!=null)Hellgate.close(s.level,s.hellgate);discardUnits(s);}
    }
    private static void discardUnits(Runtime s){
        for(var unit:s.units){
            discardSummon(s.level,unit);
        }
        s.units.clear();
    }
    private static void discardSummon(ServerLevel level,AbstractRecruitEntity unit){
        var team=level.getScoreboard().getPlayersTeam(unit.getScoreboardName());
        if(team!=null)level.getScoreboard().removePlayerFromTeam(unit.getScoreboardName(),team);
        display(unit,0,false);
        unit.getInventory().clearContent();
        unit.setOwnerUUID(Optional.empty());
        unit.setIsOwned(false);
        unit.discard();
    }
    @SubscribeEvent
    public static void summonGear(net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e){
        if(e.getTarget().getTags().contains(SUMMON)){
            e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            e.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void dismissSummon(com.talhanation.recruits.RecruitEvent.Dismissed event){
        if(event.getRecruit().getTags().contains(SUMMON))event.setCanceled(true);
    }
    @SubscribeEvent public static void drops(LivingDropsEvent e){if(e.getEntity().getTags().contains(SUMMON))e.setCanceled(true);}
    @SubscribeEvent public static void xp(LivingExperienceDropEvent e){if(e.getEntity().getTags().contains(SUMMON))e.setCanceled(true);}
    @SubscribeEvent public static void load(EntityJoinLevelEvent e){if(!e.getLevel().isClientSide&&e.loadedFromDisk()&&e.getEntity().getTags().contains(SUMMON))e.setCanceled(true);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)endFlight(p,null,false);}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    @SubscribeEvent public static void stop(ServerStoppedEvent e){ACTIVE.clear();}

    static int audit(net.minecraft.commands.CommandSourceStack source) {
        if(source.getEntity()!=null)return 0;
        var level=source.getLevel();
        var player=TreeDamageAudit.controlledAttacker(level,"e32932c7-3c23-438a-85ed-fae4ae88df79","CreatureAudit");
        var target=EntityType.ZOMBIE.create(level);
        CompoundTag saved=persisted(player);
        CompoundTag old=saved.getCompound("ClassProgression").copy();
        CompoundTag priorTimers=saved.getCompound("CreatureCooldowns").copy();
        CompoundTag oldTree=player.getPersistentData().getCompound("ClassSkillTree").copy();
        CompoundTag cfg=new CompoundTag();
        saved.put("ClassProgression",cfg);
        try {
            if(target==null)throw new IllegalStateException("Cannot create undead fixture");
            cfg.putString("path","creature");
            cfg.putString("subclass","creature_angel");
            cfg.putString("chosen_D","audit");
            var attack=new LivingDamageEvent(target,level.damageSources().playerAttack(player),10);
            damage(attack);
            if(Math.abs(attack.getAmount()-13.2F)>.01F||unlocked(player))throw new IllegalStateException("Angel form");
            String rally="creature_rally_call_passive";
            SkillTreeServer.addPoints(player,5);
            SkillTreeServer.unlock(player,rally+"_rune_1");
            SkillTreeServer.unlock(player,rally+"_rune_2");
            SkillTreeServer.unlock(player,rally);
            SkillTreeServer.togglePassive(player,rally);
            if(!SkillTreeServer.hasEquippedPassive(player,rally)||!input(player,3)
                    ||hud(player).get(4).state()!=com.rabpitz.classskilltree.network.CombatPackets.State.COOLDOWN
                    ||hud(player).get(0).state()!=com.rabpitz.classskilltree.network.CombatPackets.State.LOCKED)
                throw new IllegalStateException("D-rank unlock, equip, cast and HUD");
            clearRally(player);
            cfg.putString("specialization","creature_archangel");
            cfg.putString("chosen_B","audit");
            cfg.putString("chosen_SS","audit");
            cfg.putInt("specializationUpgrades",1<<4);
            if(stage(player,1)!=1||CreatureSummonEquipment.roster(true,stage(player,1)).count()!=4)
                throw new IllegalStateException("SS with level-two Heavenly Host");
            cfg.remove("chosen_SS");
            cfg.remove("specializationUpgrades");
            var arch=new LivingDamageEvent(target,level.damageSources().playerAttack(player),10);
            damage(arch);
            if(Math.abs(arch.getAmount()-18.5625F)>.01F||!unlocked(player))throw new IllegalStateException("Archangel replacement");
            Runtime flight=runtime(player,form(player));
            boolean grounded=player.onGround();
            player.setOnGround(false);
            long takeoff=time(player);
            try {
                startFlight(player,flight);
                if(flight.flightEnd!=takeoff+200||timers(player).getLong("flight")!=takeoff+800
                        ||!player.getAbilities().mayfly||!player.getAbilities().flying)
                    throw new IllegalStateException("Archangel flight window and cooldown");
            } finally {
                endFlight(player,flight,false);
                player.setOnGround(grounded);
            }
            cfg.putString("subclass","creature_undead");
            cfg.putString("specialization","creature_lich");
            player.setHealth(3);
            var incoming=new LivingDamageEvent(player,level.damageSources().mobAttack(target),30);
            damage(incoming);
            if(Math.abs(incoming.getAmount()-2)>.01F)throw new IllegalStateException("1 HP floor");
            player.setHealth(1);
            var suppressed=new LivingHurtEvent(target,level.damageSources().playerAttack(player),12);
            lockdown(suppressed);
            if(!suppressed.isCanceled())throw new IllegalStateException("Lockdown output");
            Runtime state=runtime(player,form(player));
            player.heal(8);
            if(player.getHealth()!=1)throw new IllegalStateException("External heal blocked");
            var rottenFlesh=new ItemStack(Items.ROTTEN_FLESH);
            finishRottenFlesh(new LivingEntityUseItemEvent.Finish(player,rottenFlesh,0,ItemStack.EMPTY));
            if(player.getHealth()!=2)throw new IllegalStateException("Lich rotten flesh must restore exactly 1 HP");
            cfg.remove("specialization");
            finishRottenFlesh(new LivingEntityUseItemEvent.Finish(player,rottenFlesh,0,ItemStack.EMPTY));
            if(player.getHealth()!=3)throw new IllegalStateException("Base Undead rotten flesh must restore exactly 1 HP");
            cfg.putString("specialization","creature_lich");
            state=runtime(player,form(player));
            player.setHealth(1);
            if(cataclysmRecovery(0)!=0||cataclysmRecovery(10)!=1||cataclysmRecovery(500)!=2)
                throw new IllegalStateException("Cataclysm life drain");
            if(player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40)))
                throw new IllegalStateException("Regeneration blocked");
            healInnate(player,state,2);
            if(player.getHealth()!=3)throw new IllegalStateException("Lich soul healing");
            player.setHealth(1);
            state.casts[3]=new Cast(time(player),160,0,0,player.position(),player.getLookAngle(),1,1);
            var released=new LivingHurtEvent(target,level.damageSources().playerAttack(player),12);
            lockdown(released);
            if(released.isCanceled())throw new IllegalStateException("Undying Override");
            if(com.rabpitz.classskilltree.data.SkillTreeDefinitions.passivesForPath("creature").size()!=6)
                throw new IllegalStateException("Creature tree");
            if(!insideVerdict(Vec3.ZERO,new Vec3(0,0,1),new Vec3(0,-6,29),30)
                    ||insideVerdict(Vec3.ZERO,new Vec3(0,0,1),new Vec3(0,0,-12),30)
                    ||insideVerdict(Vec3.ZERO,new Vec3(0,0,1),new Vec3(0,0,31),30))
                throw new IllegalStateException("Divine Verdict sweep geometry");
            if(com.rabpitz.classskilltree.data.SkillTreeDefinitions.nodesForPath("creature").stream()
                    .filter(node->node.y()<0).count()!=420)
                throw new IllegalStateException("Creature attribute branches");
            auditSummons(level);
            Hellgate.audit(level);
            Hellgate.auditSummonPlacement(level);
            DaemonSkills.audit(level);
            if(!com.rabpitz.siegeenemybuilding.SiegeEnemyBuilding.auditTrackRestore(level))
                throw new IllegalStateException("Machine track restoration");
            source.sendSuccess(()->net.minecraft.network.chat.Component.literal("Creature audit passed: D skill path, 420 attribute nodes, form damage, healing, flight timer, Verdict geometry, summon levels and gear, Hellgate roles, and siege track restoration."),false);
            return 1;
        }catch(RuntimeException failure){
            source.sendFailure(net.minecraft.network.chat.Component.literal("Creature audit failed: "+failure.getMessage()));
            return 0;
        }finally{
            clear(player);
            saved.put("ClassProgression",old);saved.put("CreatureCooldowns",priorTimers);
            player.getPersistentData().put("ClassSkillTree",oldTree);
            player.setHealth(player.getMaxHealth());
            if(target!=null)target.discard();
        }
    }

    private static void auditSummons(ServerLevel level){
        var type=ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("recruits","recruit"));
        int[] host={3,4,6,8},legion={6,10,16,20};
        for(int stage=0;stage<4;stage++){
            if(CreatureSummonEquipment.roster(true,stage).count()!=host[stage]
                    ||CreatureSummonEquipment.roster(false,stage).count()!=legion[stage])
                throw new IllegalStateException("Summon cap at level "+(stage+1));
            for(boolean holy:new boolean[]{true,false}){
                if(type==null||!(type.create(level) instanceof AbstractRecruitEntity unit))
                    throw new IllegalStateException("Recruit unit type is missing");
                try {
                    CreatureSummonEquipment.equip(unit,holy,false,false,stage);
                    if(!unit.getItemBySlot(EquipmentSlot.HEAD).isEmpty())
                        throw new IllegalStateException("Summon helmet must leave skin visible");
                    for(var slot:new EquipmentSlot[]{EquipmentSlot.CHEST,EquipmentSlot.LEGS,
                            EquipmentSlot.FEET,EquipmentSlot.MAINHAND})
                        if(unit.getItemBySlot(slot).isEmpty())throw new IllegalStateException("Empty summon gear slot "+slot);
                    CreatureSummonEquipment.equip(unit,holy,false,true,stage);
                    var book=io.redspace.ironsspellbooks.api.spells.ISpellContainer.get(unit.getMainHandItem());
                    if(book==null||book.getActiveSpells().size()!=1)throw new IllegalStateException("Summon mage spellbook");
                } finally {
                    unit.discard();
                }
            }
        }
    }

    private static long end(Cast cast) { return cast==null?0:cast.start+cast.duration; }
    private static CreatureLook lookState(ServerPlayer p,Runtime s) {
        if(demon(s.form))return new CreatureLook(p.getUUID(),look(s.form),false,s.daemon.orbs,s.units.size(),tier(p),
                0,end(s.casts[0]),end(s.casts[1]),end(s.casts[2]),end(s.casts[3]));
        boolean holy=arch(s.form);
        return new CreatureLook(p.getUUID(),look(s.form),s.locked,s.hits,s.units.size(),tier(p),
                s.flightEnd,holy?end(s.casts[0]):0,holy?end(s.casts[2]):0,
                holy?end(s.casts[3]):0,holy?0:end(s.casts[3]));
    }

    private static int look(String f) {
        return switch(f) { case "creature_angel"->1;case "creature_archangel"->2;case "creature_undead"->3;case "creature_lich"->4;case "creature_demon"->7;case "creature_demon_lord"->8;default->0; };
    }
    static void display(Entity entity,int form,boolean lock){
        if (entity instanceof ServerPlayer p && p.connection == null) return;
        Runtime state=entity instanceof ServerPlayer p?ACTIVE.get(p.getUUID()):null;
        CreatureLook packet=state!=null&&form>0?lookState((ServerPlayer)entity,state):new CreatureLook(entity.getUUID(),form,lock);
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->entity),packet);
    }
    static void showTyrant(ServerPlayer player, int stage, long expires) {
        player.getPersistentData().putLong("PVE_TyrantVisualEnd", expires);
        player.getPersistentData().putInt("PVE_TyrantVisualStage", stage);
        if (player.connection != null) SkillTreeNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                tyrantLook(player));
    }

    private static CreatureLook tyrantLook(ServerPlayer player) {
        var data = player.getPersistentData();
        long expiry = data.getLong("PVE_TyrantVisualEnd");
        int form = expiry > player.level().getGameTime() ? 35 : 0;
        return new CreatureLook(player.getUUID(), form, false, 0, 0,
                net.minecraft.util.Mth.clamp(data.getInt("PVE_TyrantVisualStage"), 0, 3), 0, 0, 0, 0, expiry);
    }
    @SubscribeEvent
    public static void tracking(PlayerEvent.StartTracking e) {
        if(!(e.getEntity() instanceof ServerPlayer viewer))return;
        Entity target=e.getTarget();
        if (target instanceof ServerPlayer player) {
            var tyrant = tyrantLook(player);
            if (tyrant.form() == 35) {
                SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), tyrant);
                return;
            }
        }
        int form=target instanceof ServerPlayer p?look(form(p)):summonLook(target);
        if(form>0)SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->viewer),new CreatureLook(target.getUUID(),form,
                target instanceof ServerPlayer p&&p.getHealth()<=1&&undead(form(p))));
    }
    @SubscribeEvent
    public static void untrack(PlayerEvent.StopTracking e) {
        if(e.getEntity() instanceof ServerPlayer viewer && (e.getTarget() instanceof ServerPlayer target && (look(form(target))>0 || tyrantLook(target).form()==35)
                || summonLook(e.getTarget())>0))
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->viewer),new CreatureLook(e.getTarget().getUUID(),0,false));
    }

    private static int summonLook(Entity entity) {
        var tags=entity.getTags();
        if(tags.contains("creature_necropuppet"))return 17;
        if(tags.contains("creature_undead_unit"))return 16;
        if(tags.contains("creature_angel_unit")) {
            int role=tags.contains("creature_angel_mage")?2:tags.contains("creature_angel_archer")?1:0;
            return 20+role+(tags.contains("creature_angel_skin_two")?3:0);
        }
        return Hellgate.appearance(entity);
    }

    private static boolean friend(ServerPlayer p,LivingEntity target){return p==target||SiegeClassSkills.allied(p,target);}
    private static List<LivingEntity> area(ServerPlayer p,Vec3 center,double r){
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,r*2,r*2,r*2),e->e.isAlive()&&e.distanceToSqr(center)<=r*r);
    }
    private static Vec3 ray(ServerPlayer p,Vec3 from,Vec3 to){
        return p.serverLevel().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();
    }
    private static void hit(ServerPlayer p,LivingEntity target,float amount){CombatAbilities.physicalHit(p,target,amount);}
    private static void effect(LivingEntity target,MobEffect effect,int ticks,int level){target.addEffect(new MobEffectInstance(effect,ticks,level,false,true));}
    private static void visual(ServerPlayer p,Vec3 at,Motif motif,float radius,Motion move,int ticks,int stage){
        CombatAbilities.sendRangerPhase(p,0,at,p.getYRot(),radius,motif,angel(form(p))?Tone.GOLD:Tone.CYAN,ticks,0,move,0,stage);
    }
}
