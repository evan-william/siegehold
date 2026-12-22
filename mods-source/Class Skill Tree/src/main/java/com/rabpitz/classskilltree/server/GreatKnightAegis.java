package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.ClassSkillTree;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = ClassSkillTree.MOD_ID)
public final class GreatKnightAegis {
    static final String PROGRAM = "warrior_aegis";
    private static final float[] CASTER = {.50F, .60F, .75F, .85F};
    private static final float[] OTHERS = {.25F, .30F, .35F, .40F};
    private static final Map<ServerPlayer,Ward> WARDS = new HashMap<>();

    private static final class Ward {
        final WarriorRework.Cast cast;
        final ServerLevel level;
        final long end;
        final float reduction;
        final int visualId;
        long nextFlash;

        Ward(WarriorRework.Cast cast, ServerLevel level, long end, float reduction, int visualId) {
            this.cast = cast;
            this.level = level;
            this.end = end;
            this.reduction = reduction;
            this.visualId = visualId;
        }
    }

    private GreatKnightAegis() {}

    static int duration(int upgrade) { return 200 + 40 * upgrade; }

    static void start(ServerPlayer caster, WarriorRework.Cast cast) {
        var level = caster.serverLevel();
        int ticks = duration(cast.upgrade);
        long end = level.getGameTime() + ticks;
        for (var player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            float reduction = (player == caster ? CASTER : OTHERS)[cast.upgrade];
            if (keeps(current(player), reduction, end)) continue;
            int visualId = CombatAbilities.sendRangerPhase(caster, 0, player.position(), 0, reduction,
                    Motif.ROYAL_AEGIS, Tone.GOLD, ticks, 0, CombatPackets.Motion.FORM, player.getId(), cast.upgrade);
            WARDS.put(player, new Ward(cast, level, end, reduction, visualId));
            player.playNotifySound(SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, .75F, 1.24F);
            player.playNotifySound(SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, .50F, 1.43F);
        }
    }

    private static boolean keeps(Ward current, float reduction, long end) {
        return current != null && (current.reduction > reduction || current.reduction == reduction && current.end >= end);
    }

    private static Ward current(ServerPlayer player) {
        Ward ward = WARDS.get(player);
        return ward != null && ward.level == player.serverLevel() && ward.end > ward.level.getGameTime()
                && player.isAlive() && !player.isSpectator() ? ward : null;
    }

    static void reduce(ServerPlayer player, LivingDamageEvent event) {
        Ward ward = current(player);
        if (ward == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setAmount(event.getAmount() * (1 - ward.reduction));
        long now = ward.level.getGameTime();
        if (now < ward.nextFlash) return;
        ward.nextFlash = now + 8;
        ward.level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + .95, player.getZ(),
                7, .65, .32, .65, .06);
        ward.level.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, .55F, 1.42F);
    }

    static void finish(ServerPlayer caster, WarriorRework.Cast cast, ServerLevel level) {
        for (var it = WARDS.entrySet().iterator(); it.hasNext();) {
            var entry = it.next();
            Ward ward = entry.getValue();
            if (ward.cast != cast) continue;
            var player = entry.getKey();
            if (ward.end > level.getGameTime() && player.serverLevel() == level) {
                var packet = CombatAbilities.rangerCue(caster, ward.visualId, player.position(), 0, 0,
                        Motif.ROYAL_AEGIS, Tone.GOLD, 0, 0, CombatPackets.Motion.FORM, player.getId(), cast.upgrade, 0);
                for (var viewer : level.players())
                    SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), packet);
            }
            it.remove();
        }
    }

    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer viewer) || !(event.getTarget() instanceof ServerPlayer player)) return;
        Ward ward = current(player);
        if (ward == null) return;
        var packet = CombatAbilities.rangerCue(player, ward.visualId, player.position(), 0, ward.reduction,
                Motif.ROYAL_AEGIS, Tone.GOLD, (int) (ward.end - ward.level.getGameTime()), 0,
                CombatPackets.Motion.FORM, player.getId(), ward.cast.upgrade, 0);
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), packet);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) WARDS.remove(player);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) WARDS.remove(player);
    }

    @SubscribeEvent
    public static void stop(net.minecraftforge.event.server.ServerStoppedEvent event) { WARDS.clear(); }

    static boolean audit(ServerLevel level) {
        var player = TreeDamageAudit.controlledAttacker(level, "3c01db72-bb02-4566-87fb-a72e5ef71259", "RoyalAegisAudit");
        player.setPos(Vec3.atBottomCenterOf(level.getSharedSpawnPos()));
        var skill = com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("great_knight").get(0);
        if (!skill.program().equals(PROGRAM) || skill.cooldown() != 24) return false;
        try {
            for (int stage = 0; stage < 4; stage++) {
                if (duration(stage) != (10 + 2 * stage) * 20) return false;
                var cast = new WarriorRework.Cast(skill, stage, 10, player.position(), null, 0);
                for (float reduction : new float[]{CASTER[stage], OTHERS[stage]}) {
                    long end = level.getGameTime() + duration(stage);
                    var ward = new Ward(cast, level, end, reduction, 0);
                    WARDS.put(player, ward);
                    var hurt = new LivingDamageEvent(player, level.damageSources().magic(), 20);
                    reduce(player, hurt);
                    if (Math.abs(hurt.getAmount() - 20 * (1 - reduction)) > .001F
                            || !keeps(ward, reduction * .5F, end + 5)) return false;
                    WARDS.put(player, new Ward(cast, level, level.getGameTime(), reduction, 0));
                    hurt.setAmount(20);
                    reduce(player, hurt);
                    if (hurt.getAmount() != 20) return false;
                }
            }
            return true;
        } finally {
            WARDS.remove(player);
        }
    }
}
