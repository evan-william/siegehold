package com.rabpitz.classskilltree.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.CreatureLook;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = "classskilltree")
public final class CreatureAppearance {
    private static final Map<UUID, CreatureLook> LOOKS = new HashMap<>();
    private static Object level;

    private CreatureAppearance() {}

    public static void accept(CreatureLook info) {
        clearOnWorldChange();
        if (info.form() == 0) LOOKS.remove(info.id());
        else LOOKS.put(info.id(),info);
    }

    static Map<String, Double> stats() {
        clearOnWorldChange();
        var player=Minecraft.getInstance().player;
        CreatureLook look=player==null?null:LOOKS.get(player.getUUID());
        if(look==null)return Map.of();
        Map<String,Double> values=new java.util.LinkedHashMap<>();
        long now=player.level().getGameTime();
        if (look.form()==1||look.form()==2) {
            boolean arch=look.form()==2;
            values.put("melee_damage",.10);values.put("magic_damage",.10);
            values.put("undead_damage",arch?.35:.20);values.put("undead_damage_taken",arch?-.15:.15);
            values.put("projectile_damage_taken",arch?.05:.10);values.put("holy_fear_chance",arch?.40:.10);
            if(arch)values.put("weapon_damage",.25);
            if(look.hits()>0)values.put("creature_holy_slash_count",(double)look.hits());
            if(look.sanctuaryEnd()>now)values.put("sanctuary_damage_reduction",new double[]{.20,.25,.30,.40}[look.tier()]);
            remaining(values,"creature_flight_seconds",look.flightEnd(),now);
            remaining(values,"creature_empower_seconds",look.empowerEnd(),now);
            remaining(values,"creature_sanctuary_seconds",look.sanctuaryEnd(),now);
            remaining(values,"creature_verdict_seconds",look.verdictEnd(),now);
        }else if(look.form()==3||look.form()==4) {
            values.put("creature_last_health",1D);
            values.put("creature_lockdown",look.lockdown()?1D:0D);
            if(look.form()==4){
                values.put("soul_orb_healing",(double)(2+look.tier()));
                values.put("soul_orb_mana",.01+.005*look.tier());values.put("holy_stun_duration",-.50);
                values.put("creature_sun_immunity",1D);
            }
            remaining(values,"creature_override_seconds",look.overrideEnd(),now);
            if(look.lockdown()) for(String key:java.util.List.of("melee_damage","magic_damage","projectile_damage","weapon_damage","life_steal",
                    "crit_damage","crit_chance","all_damage","fire_spell_power","blood_spell_power","holy_spell_power",
                    "ice_spell_power","lightning_spell_power","ender_spell_power","evocation_spell_power",
                    "nature_spell_power","abyssal_spell_power","eldritch_spell_power","aqua_spell_power","technomancy_spell_power"))
                values.put(key,-1D);
        }else if(look.form()==7||look.form()==8) {
            var daemon=look.form()==8;
            var branded=look.sanctuaryEnd()>now;
            values.put("daemon_fire_spell_percent",daemon?(double)com.rabpitz.classskilltree.data.CreatureSkills.DAEMON_FIRE_BONUS
                    :com.rabpitz.classskilltree.data.CreatureSkills.DEMON_FIRE_BONUS);
            values.put("daemon_non_axe_percent",com.rabpitz.classskilltree.data.CreatureSkills.NON_AXE_MULTIPLIER-1D);
            values.put("daemon_combust_percent",daemon?(double)com.rabpitz.classskilltree.data.CreatureSkills.DAEMON_COMBUST
                    :com.rabpitz.classskilltree.data.CreatureSkills.DEMON_COMBUST);
            values.put("daemon_fire_immunity",1D);
            values.put("daemon_effect_immunity",1D);
            if(daemon){
                values.put("daemon_damage_reduction_percent",1D-com.rabpitz.classskilltree.data.CreatureSkills.daemonDamageTaken(player.getHealth(),player.getMaxHealth()));
                if(branded){
                    values.put("daemon_brand_combust_percent",(double)com.rabpitz.classskilltree.data.CreatureSkills.SOULBRAND_COMBUST);
                    values.put("daemon_reap_chance_percent",(double)com.rabpitz.classskilltree.data.CreatureSkills.SOUL_REAP_CHANCE);
                    values.put("daemon_reap_damage_percent",(double)com.rabpitz.classskilltree.data.CreatureSkills.SOUL_REAP_DAMAGE);
                }
                if(look.empowerEnd()>now)values.put("daemon_ember_count",(double)look.hits());
                remaining(values,"daemon_ember_seconds",look.empowerEnd(),now);
                remaining(values,"daemon_soulbrand_seconds",look.sanctuaryEnd(),now);
                remaining(values,"daemon_gaze_seconds",look.verdictEnd(),now);
                remaining(values,"creature_hellgate_seconds",look.overrideEnd(),now);
                if(look.overrideEnd()>now)values.put("creature_summon_count",(double)look.summons());
            }
        }
        if(look.summons()>0) values.put("creature_summon_count",(double)look.summons());
        return Map.copyOf(values);
    }

    private static void remaining(Map<String,Double> values,String key,long end,long now) {
        if(end>now)values.put(key,(end-now)/20D);
    }

    public static CreatureLook lookup(UUID actor) {
        clearOnWorldChange();
        return LOOKS.get(actor);
    }

    private static final String[] SUMMON_SKINS = {"succubus","hell_knight","hell_soldier","infernal_archer",
            "hell_mage","undead","necropuppet","","","angel_1","angel_1","angel_1","angel_2","angel_2","angel_2"};
    private static final ResourceLocation[] SUMMON_TEXTURES = java.util.Arrays.stream(SUMMON_SKINS)
            .map(name -> name.isEmpty()?null:new ResourceLocation("classskilltree","textures/creature/recruits/"+name+".png"))
            .toArray(ResourceLocation[]::new);

    public static ResourceLocation summonSkin(UUID id) {
        var look=lookup(id);
        int form=look==null?0:look.form();
        int index=(form>=30&&form<=34?form-19:form)-11;
        return index>=0&&index<SUMMON_TEXTURES.length?SUMMON_TEXTURES[index]:null;
    }

    private static void clearOnWorldChange() {
        Object current=Minecraft.getInstance().level;
        if (current!=level) {
            LOOKS.clear();
            level=current;
        }
    }

    @SubscribeEvent
    public static void render(RenderLivingEvent.Post<?, ?> event) {
        clearOnWorldChange();
        LivingEntity actor=event.getEntity();
        CreatureLook look=LOOKS.get(actor.getUUID());
        if(look==null || actor.isInvisible()) return;
        if (look.form() == 35 && actor.level().getGameTime() >= look.overrideEnd()) {
            LOOKS.remove(actor.getUUID());
            return;
        }
        var mc=Minecraft.getInstance();
        if(actor==mc.player&&mc.options.getCameraType().isFirstPerson())return;
        if(mc.getCameraEntity()!=null&&mc.getCameraEntity().distanceToSqr(actor)>48*48)return;
        PoseStack pose=event.getPoseStack();
        float partial=event.getPartialTick();
        float age=actor.tickCount+partial;
        float yaw=Mth.rotLerp(partial,actor.yBodyRotO,actor.yBodyRot);
        float head=Mth.rotLerp(partial,actor.yHeadRotO,actor.yHeadRot);
        boolean distant=mc.getCameraEntity()!=null&&mc.getCameraEntity().distanceToSqr(actor)>24*24;
        int stride=distant?2:1;
        pose.pushPose();
        try {
            pose.mulPose(Axis.YP.rotationDegrees(-yaw));
            int form=look.form();
            boolean elite=form>=30&&form<=34;
            if(elite)form-=19;
            if (form == 35) {
                double height = actor.getBbHeight();
                int stage = look.tier();
                draw(event, Motif.TYRANT_WINGS, 0, height * .73, -.34, 1.05F + stage * .08F, 0x88DFFF, 225, age, stage, stride);
                draw(event, Motif.TYRANT_TAIL, 0, height * .48, -.25, 1, 0x6FBAEE, 235, age, stage, stride);
                pose.mulPose(Axis.YP.rotationDegrees(yaw-head));
                draw(event, Motif.TYRANT_HORNS, 0, height -.04, 0, 1, 0xBBEBFF, 250, age, stage, stride);
            } else if(form==7||form==8||form>=11&&form<=15) {
                double h=actor.getBbHeight();
                float spread=form==8?1.24F:form==12?1.05F:form==11?.84F:.94F;
                int color=switch(form){case 11->0xEC567B;case 12->0x8E2932;case 14->0xA13D52;case 15->0xBE5750;default->0xA72940;};
                if(form==8||elite)draw(event,Motif.DEMON_WINGS,0,h*.70,-.30,spread,color,235,age,elite?3:0,stride);
                draw(event,Motif.DEMON_TAIL,0,h*.47,-.22,spread,color,230,age,0,stride);
                pose.mulPose(Axis.YP.rotationDegrees(yaw-head));
                draw(event,Motif.DEMON_HORNS,0,h-.08,0,form==8?1.08F:form==7?.53F:.78F,0xDD5340,255,age,0,stride);
            } else if(form==17) {
                draw(event,Motif.CREATURE_SHACKLES,0,.19,0,.56F,0x88DB75,140,age,0,stride);
            } else if(form<=2||form>=20){
                boolean royal=look.form()==2;
                boolean archer=form>=20&&(form-20)%3==1, mage=form>=20&&(form-20)%3==2;
                double back=actor.isFallFlying()?-.38:actor.isCrouching()?-.27:-.17;
                if(actor instanceof net.minecraft.client.player.AbstractClientPlayer player
                        && player.getCloakTextureLocation()!=null) back-=.12;
                float span=royal?1.03F:archer?.76F:mage?.60F:.64F;
                draw(event,Motif.CREATURE_ANGEL_WINGS,0,actor.getBbHeight()*.68,back,span,
                        mage?0xDAB8FD:archer?0xC8E9FF:0xFFF5EB,mage?155:220,age,royal?3:archer?1:0,stride);
                pose.mulPose(Axis.YP.rotationDegrees(yaw-head));
                pose.mulPose(Axis.ZP.rotationDegrees(-12));
                draw(event,Motif.CREATURE_HALO,0,actor.getBbHeight()+.22,0,royal?.77F:.58F,
                        mage?0xDAB8FD:archer?0xA5DBFA:0xFFE493,220,age,royal?3:mage?2:0,stride);
                if(royal&&look.hits()>0)draw(event,Motif.CREATURE_REGALIA,0,actor.getBbHeight()+.48,0,
                        .27F+.023F*look.hits(),0xC4F4FF,165,age,Math.min(3,(look.hits()+1)/2),stride);
            }else{
                int rgb=look.lockdown()?0x66727A:0x73E0F5;
                draw(event,Motif.CREATURE_SHACKLES,0,.25,0,.70F,rgb,185,age,look.lockdown()?2:0,stride);
                draw(event,Motif.CREATURE_PHYLACTERY,.42,actor.getBbHeight()*.75+.10*Mth.sin(age*.08F),.13,.40F,rgb,200,age,look.form()==4?3:0,stride);
                if(look.form()==4){
                    draw(event,Motif.CREATURE_GRIMOIRE,-.60,actor.getBbHeight()*.65,0,.63F,rgb,230,age,3,stride);
                    draw(event,Motif.CREATURE_REGALIA,0,actor.getBbHeight()+.04,0,.62F,rgb,230,age,3,stride);
                    draw(event,Motif.CREATURE_LICH_CLOAK,0,actor.getBbHeight()*.81,-.19,.94F,0x326B92,144,age,2,stride);
                }
                pose.mulPose(Axis.YP.rotationDegrees(yaw-head));
                if(!(actor instanceof net.minecraft.client.player.AbstractClientPlayer))
                    draw(event,Motif.CREATURE_SOUL_EYES,0,actor.getBbHeight()-.23,.255,.69F,
                            rgb,look.lockdown()?90:228,age,0,stride);
            }
        }finally{pose.popPose();}
    }

    private static void draw(RenderLivingEvent.Post<?,?> event,Motif motif,double x,double y,double z,float scale,
                             int tint,int alpha,float age,int stage,int stride){
        var mesh=CombatMeshes.get(motif);
        PoseStack pose=event.getPoseStack();
        pose.pushPose();
        pose.translate(x,y,z);
        pose.scale(scale,scale,scale);
        CombatMeshes.draw(mesh,motif,pose,event.getMultiBufferSource().getBuffer(mesh.material()),
                tint,alpha,age,(age%40F)/40F,0,stride,stage);
        pose.popPose();
    }
}
