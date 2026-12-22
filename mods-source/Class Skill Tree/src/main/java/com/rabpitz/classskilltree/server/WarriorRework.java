package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Ability;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public final class WarriorRework {
    private static final UUID SPEED = UUID.fromString("3c01db72-bb02-4566-87fb-a72e5ef71052");
    private static final UUID OFFERING = UUID.fromString("3c01db72-bb02-4566-87fb-a72e5ef71053");
    private static final String STUN = "CstWarriorStunEnd";
    private static final int CAP = 20;
    private static final int CROWN_HITS = 10;
    private static final double[] KNIGHT_HEALTH = {.20, .30, .40, .50};
    private static final float[] BLEED = {.20F, .28F, .38F, .50F};
    private static final float[] CONTRACT = {.8F, 1.1F, 1.4F, 1.8F};
    private static final float[] BITE = {1.2F, 1.7F, 2.35F, 3.2F};
    private static final float[] DRAKE_BREATH = {1.2F, 1.7F, 2.4F, 3.3F};
    private static final float[] PARRY = {.08F, .10F, .12F, .20F};
    private static final Map<String, Integer> AIM_RANGES = Map.of(
            "warrior_moon", 10, "warrior_contract", 18, "warrior_hunt", 16,
            "warrior_fang", 16, "warrior_wild", 20, "warrior_chain", 16,
            "warrior_pirouette", 18, "warrior_silk_volley", 20, GreatKnightCombo.PROGRAM, 16);
    private static final float[] PILLAR_POWER = {1F, 1.5F, 2F, 2.5F, 3F, 4F};

    private WarriorRework() {}

    static int audit(net.minecraft.commands.CommandSourceStack source) {
        var kits = List.of("great_knight", "sword_saint", "polearm_master", "landsknecht",
                "monster_hunter", "packmaster", "drake_rider");
        int checks = 0;
        var verified = new HashSet<String>();
        for (String kit : kits) {
            for (Ability skill : com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit(kit)) {
                if (!skill.program().startsWith("warrior_")) continue;
                verified.add(skill.program());
                for (String part : skill.damage().keySet()) {
                    for (int paid = 0; paid < 4; paid++) {
                        Cast a = new Cast(skill, paid, 10, Vec3.ZERO, null, 0);
                        Cast b = new Cast(skill, paid, 25, Vec3.ZERO, null, 0);
                        if (Math.abs(b.damage(part) - a.damage(part) * 2.5F) > .01F
                                || paid > 0 && skill.ratio(part, paid) <= skill.ratio(part, paid - 1)) {
                            source.sendFailure(Component.literal("Warrior audit failed: " + skill.name() + " " + part));
                            return 0;
                        }
                        checks++;
                    }
                }
            }
        }
        if (verified.size() != 18) {
            source.sendFailure(Component.literal("Warrior audit failed: incomplete ability catalog"));
            return 0;
        }
        if (!GreatKnightAegis.audit(source.getLevel())) {
            source.sendFailure(Component.literal("Warrior audit failed: Royal Aegis reduction, duration or overlap"));
            return 0;
        }
        var knight = com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit("great_knight");
        var combo = knight.get(1);
        var crown = new Cast(knight.get(2), 0, 10, Vec3.ZERO, null, 0);
        if (!combo.program().equals(GreatKnightCombo.PROGRAM) || GreatKnightCombo.STUN_TICKS != 100
                || !combo.damage().equals(Map.of("first", List.of(100, 120, 140, 160),
                "second", List.of(120, 150, 180, 200), "third", List.of(220, 250, 280, 300),
                "main", List.of(800, 1200, 1500, 2000))) || crown.threshold() != 10
                || java.util.stream.IntStream.range(0, 4).anyMatch(paid -> CombatAbilities.cooldownTicks(combo, paid) != 600)) {
            source.sendFailure(Component.literal("Warrior audit failed: Great Knight combo or Crown threshold"));
            return 0;
        }
        var level = source.getLevel();
        var player = TreeDamageAudit.controlledAttacker(level, "3c01db72-bb02-4566-87fb-a72e5ef71111", "WarriorAudit");
        var enemy = net.minecraft.world.entity.EntityType.SPIDER.create(level);
        float before = enemy == null ? 0 : enemy.getHealth();
        if (enemy == null || !CombatAbilities.physicalHit(player, enemy, 5)
                || Math.abs(before - enemy.getHealth() - 5) > .01F) {
            source.sendFailure(Component.literal("Warrior audit failed: physical damage integration"));
            return 0;
        }
        if (!auditKnightHealth(player)) {
            source.sendFailure(Component.literal("Warrior audit failed: Knight Discipline health stacking or cleanup"));
            return 0;
        }
        int count = checks;
        source.sendSuccess(() -> Component.literal("Warrior audit passed: 18 skills, " + count + " scaling checks and physical damage."), false);
        return 1;
    }

    private static boolean auditKnightHealth(ServerPlayer player) {
        var data = new net.minecraft.nbt.CompoundTag();
        data.putString("specialization", "great_knight");
        data.putString("chosen_SS", "audit");
        var persistent = player.getPersistentData();
        var maximum = player.getAttribute(Attributes.MAX_HEALTH);
        if (maximum == null) return false;
        var tier = new AttributeModifier("Warrior SS audit bonus", 11, AttributeModifier.Operation.ADDITION);
        maximum.addTransientModifier(tier);
        double before = maximum.getValue();
        persistent.put("ClassProgression", data);
        try {
            for (int i = 0; i < KNIGHT_HEALTH.length; i++) {
                data.putInt("specializationUpgrades", i);
                SkillTreeEvents.refreshKnightHealth(player);
                SkillTreeEvents.refreshKnightHealth(player);
                if (Math.abs(maximum.getValue() - before * (1 + KNIGHT_HEALTH[i])) > .001) return false;
            }
            data.remove("specialization");
            SkillTreeEvents.refreshKnightHealth(player);
            return Math.abs(maximum.getValue() - before) <= .001;
        } finally {
            persistent.remove("ClassProgression");
            SkillTreeEvents.refreshKnightHealth(player);
            maximum.removeModifier(tier);
        }
    }

    static final class Passive {
        UUID lastTarget;
        int hits;
        int bloodlust;
        Vec3 lastPosition;
        double travel;
        long offeringEnd;
        final Map<UUID, Bleed> bleeds = new LinkedHashMap<>();
        final Map<UUID, Long> contracts = new LinkedHashMap<>();
    }

    private record Bleed(long expires, long nextTick, float damage) {}
    private record DrakeRush(Vec3 point, Vec3 direction, int tick, float damage, Set<UUID> hit) {}

    static final class Cast {
        final Ability skill;
        final String program;
        final int upgrade;
        final float attack;
        final UUID target;
        final Set<UUID> touched = new HashSet<>();
        final Set<UUID> aided = new HashSet<>();
        Vec3 point;
        Vec3 origin;
        Vec3 moonPoint;
        float moonRadius = 2.5F;
        double liftHeight;
        float yaw;
        float guard;
        int hits;
        int blades;
        int elapsed;
        int sequence = -1;
        long stunUntil;
        long lastLanded = Long.MIN_VALUE / 2;
        int moonCue;
        boolean fired;
        boolean redirected;
        boolean complete;
        boolean launched;
        int tier;
        final List<DrakeRush> drakes = new ArrayList<>();
        final List<com.rabpitz.classskilltree.network.CombatPackets.Cue> huntVisuals = new ArrayList<>();
        PlaytestTechniques.State technique;
        GreatKnightCombo knightCombo;
        int crownPose;
        int crownOrbit;

        Cast(Ability skill, int upgrade, float attack, Vec3 point, UUID target, float yaw) {
            this.skill = skill;
            this.program = skill.program();
            this.upgrade = upgrade;
            this.attack = attack;
            this.point = point;
            this.target = target;
            this.yaw = yaw;
        }

        float damage(String part) { return attack * skill.ratio(part, upgrade); }
        float reach(float base) { return base + upgrade * .65F; }
        float tierDamage(String part) { return attack * skill.ratio(part, tier); }
        int threshold() {
            return switch (program) {
                case "warrior_crown" -> CROWN_HITS;
                case "warrior_hunt" -> 6;
                case "warrior_tyrant" -> 5;
                default -> 0;
            };
        }
        int progress() {
            return program.equals("warrior_tyrant") ? hits % 5 : hits;
        }
    }

    static double knightHealth(ServerPlayer player) {
        return SiegeSpecializations.specialization(player).equals("great_knight") && SiegeSpecializations.rank(player) > 0
                ? KNIGHT_HEALTH[SiegeSpecializations.paidLevels(player, 0)] : 0;
    }

    static Cast prepare(ServerPlayer player, Ability skill, int upgrade) {
        Integer range = AIM_RANGES.get(skill.program());
        LivingEntity target = range == null ? null : aimedEnemy(player, range);
        if (range != null && target == null) {
            notice(player, "Aim at a visible enemy within " + range + " blocks.");
            return null;
        }
        Cast cast = new Cast(skill, upgrade, attack(player), target == null ? player.position() : target.position(),
                target == null ? null : target.getUUID(), player.getYRot());
        cast.tier = Mth.clamp(SiegeSpecializations.rank(player) - 1, 0, 3);
        if (PlaytestTechniques.handles(cast.program)) {
            if (target == null && skill.aim() == com.rabpitz.classskilltree.data.CombatAbilityCatalog.Aim.AIM) {
                var hit = player.pick(21, 1F, false);
                cast.point = hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                        ? hit.getLocation().add(0, .04, 0) : player.position().add(forward(cast.yaw).scale(8));
            }
            cast.technique = new PlaytestTechniques.State();
        }
        return cast;
    }

    private static LivingEntity aimedEnemy(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.pick(range, 1F, false).getLocation();
        EntityHitResult result = ProjectileUtil.getEntityHitResult(player, eye, end,
                new AABB(eye, end).inflate(1), entity -> entity instanceof LivingEntity e
                        && e.isAlive() && SiegeClassSkills.enemy(e), eye.distanceToSqr(end));
        return result == null ? null : (LivingEntity) result.getEntity();
    }

    static void start(ServerPlayer p, Cast c, Passive passive) {
        c.origin = p.position();
        if (c.technique != null) {
            PlaytestTechniques.start(p, c);
            return;
        }
        switch (c.program) {
            case "warrior_tyrant" -> CreatureCombat.showTyrant(p, c.upgrade, time(p) + c.skill.ticks());
            case GreatKnightAegis.PROGRAM -> GreatKnightAegis.start(p,c);
            case GreatKnightCombo.PROGRAM -> c.knightCombo = new GreatKnightCombo(p, c);
            case "warrior_moon" -> {
                LivingEntity target = target(p, c);
                if (target != null) {
                    c.stunUntil = time(p) + 121;
                    stun(target, 121);
                }
                double ceiling = Math.min(clearRise(p, c.origin), clearRise(p, c.point));
                c.liftHeight = Math.min(12, ceiling);
                if (ceiling >= 6) {
                    c.moonRadius = (float) Math.min(2.5, Math.max(1.5, (ceiling - 3) * .32));
                    c.moonPoint = c.point.add(0, Math.min(8.5, ceiling - c.moonRadius - .9), 0);
                } else {
                    c.moonRadius = 1.5F;
                    c.moonPoint = c.point.add(forward(c.yaw+90).scale(2.4)).add(0, Math.min(2.2, ceiling*.6+.85), 0);
                }
                c.moonCue = CombatAbilities.moonlightCue(p.serverLevel(), 0, c.moonPoint, c.yaw,
                        c.moonRadius, 120, c.upgrade, p.getId());
                sound(p, c.point, SoundEvents.BEACON_ACTIVATE, .85F, .6F);
            }
            case "warrior_offering" -> {
                float fraction = 1F - p.getHealth() / p.getMaxHealth();
                float payment = Math.min(p.getHealth() * .15F, Math.max(0, p.getHealth() - 1));
                p.setHealth(p.getHealth() - payment);
                gainBloodlust(p, passive, payment);
                float bonus = Mth.lerp(fraction, new float[]{.10F,.12F,.16F,.20F}[c.upgrade],
                        new float[]{.20F,.24F,.32F,.50F}[c.upgrade]);
                attribute(p, Attributes.ATTACK_SPEED, OFFERING, bonus);
                attribute(p, Attributes.ATTACK_DAMAGE, OFFERING, bonus);
                passive.offeringEnd = time(p) + 120;
                impact(p, c.origin, c.yaw, 4, Motif.PYRE, Tone.RED, Motion.RISE, c.upgrade, SoundEvents.WITHER_SHOOT, ParticleTypes.CRIMSON_SPORE);
            }
            case "warrior_frenzy" -> {
                List<ServerPlayer> players = p.serverLevel().getPlayers(other -> other != p
                        && other.isAlive() && !other.isSpectator());
                ServerPlayer victim = players.isEmpty() ? p : players.get(p.getRandom().nextInt(players.size()));
                float paid = Math.max(0, victim.getHealth() - 1);
                victim.setHealth(Math.min(victim.getHealth(), 1));
                if (victim == p) gainBloodlust(p, passive, paid);
                notice(victim, "Rite of the Blood Moon | Sacrifice: " + p.getGameProfile().getName());
                attribute(p, Attributes.MOVEMENT_SPEED, SPEED, new double[]{.20,.30,.40,.55}[c.upgrade]);
                sound(p, p.position(), SoundEvents.WITHER_SPAWN, .85F, .82F);
                particles(p, p.position(), ParticleTypes.CRIMSON_SPORE, 24, 1.45);
            }
            case "warrior_chain" -> {
                LivingEntity e = target(p, c);
                if (e != null) {
                    CombatAbilities.physicalHit(p, e, c.damage("first"));
                    push(e, p.position(), -.85);
                    trail(p, p.position().add(0, .65, 0), e.position().add(0,.4,0), Motif.CONTRACT_CHAIN, Tone.GOLD, 15, c.upgrade);
                    impact(p, e.position(), c.yaw, 2, Motif.COINS, Tone.GOLD, Motion.LINK, c.upgrade, SoundEvents.CHAIN_PLACE, ParticleTypes.CRIT);
                }
            }
            case "warrior_hunt", "warrior_fang", "warrior_wild", "warrior_contract" -> {
                if (c.program.equals("warrior_hunt")) {
                    LivingEntity prey = target(p, c);
                    if (prey != null && SiegeSpecializations.executable(prey)) {
                        c.stunUntil = time(p) + 120;
                        stun(prey, 120);
                    }
                    sound(p,c.point,SoundEvents.CHAIN_PLACE,1.1F,.58F);
                    break;
                }
                Motif motif = switch (c.program) {
                    case "warrior_contract" -> Motif.CONTRACT_CANNON;
                    case "warrior_hunt" -> Motif.HUNT_CHAINS;
                    default -> Motif.HUNT_SIGNS;
                };
                if (c.program.equals("warrior_contract")) cannons(p,c,Motion.FORM);
                else impact(p, c.point, c.yaw, c.program.equals("warrior_hunt") ? 3 : c.reach(7), motif, c.skill.color(), Motion.FORM,
                        c.upgrade, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(), ParticleTypes.END_ROD);
            }
            case "warrior_company" -> sound(p, p.position(), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), .72F, 1.18F);
            default -> { }
        }
    }

    static boolean tick(ServerPlayer p, Cast c, Passive passive, int tick, int end) {
        c.elapsed = tick;
        LivingEntity target = c.target == null ? null : target(p, c);
        if (target != null && !c.redirected) c.point = target.position();
        if (c.technique != null) return PlaytestTechniques.tick(p,c,target,tick,end);
        switch (c.program) {
            case "warrior_lunar_dash", "warrior_wake" -> dash(p, c, tick);
            case GreatKnightCombo.PROGRAM -> {
                if (!c.knightCombo.tick(p, c, target, tick)) return false;
            }
            case "warrior_crown" -> {
                if (c.sequence >= 0) {
                    int elapsed = tick - c.sequence;
                    if (elapsed < 60 && elapsed % 2 == 0) floatAbove(p, c.origin, 3.8, elapsed);
                    if (elapsed == 60) crownSwords(p, c);
                    if (elapsed >= 60) return false;
                } else if (c.hits == CROWN_HITS - 1 && tick % 10 == 0) {
                    for (int side : new int[]{-1, 1}) {
                        Vec3 point = p.position().add(forward(p.getYRot() + side * 90).scale(3.4)).add(0, 1.8, 0);
                        cue(p, point, p.getYRot(), 5, Motif.CROWN_SWORD, Tone.RED, 16, Motion.FORM, c.upgrade);
                    }
                }
            }
            case "warrior_moon" -> {
                if (target == null || c.sequence >= 0) {
                    if (c.sequence < 0) {
                        c.sequence = tick;
                        CombatAbilities.moonlightCue(p.serverLevel(), c.moonCue, c.moonPoint, c.yaw,
                                c.moonRadius, 6, c.upgrade, p.getId());
                    }
                    if (tick - c.sequence < 6 && tick < end) return true;
                    CombatAbilities.evolutionCue(p.serverLevel(), c.moonPoint, c.yaw, c.moonRadius, Motif.LUNAR_SPLIT,
                            Tone.SILVER, 20, Motion.BURST, c.upgrade, p.getId());
                    return false;
                }
                if (tick < end && tick % 4 == 0) {
                    Vec3 difference = target.position().subtract(c.origin).multiply(1, 0, 1);
                    floatAbove(p, c.origin.add(difference.scale(Math.min(1, tick / 28.0))), c.liftHeight, tick);
                }
                if (tick >= end) {
                    CombatAbilities.physicalHit(p, target, c.damage("main"));
                    CombatAbilities.evolutionCue(p.serverLevel(), c.moonPoint, c.yaw, c.moonRadius, Motif.LUNAR_SPLIT,
                            Tone.SILVER, 26, Motion.BURST, c.upgrade, p.getId());
                    cue(p,p.position().add(0,1.1,0),c.yaw,(float)Math.max(2,p.getY()-c.point.y+1),
                            Motif.LUNAR_CUT,Tone.SILVER,9,Motion.TRAJECTORY,c.upgrade);
                    impact(p, c.point.add(0, 2, 0), p.getYRot(), c.reach(11), Motif.HOLY_ARC,
                            Tone.SILVER, Motion.SLASH, c.upgrade, SoundEvents.TRIDENT_THUNDER, ParticleTypes.END_ROD);
                }
            }
            case "warrior_offering" -> {
                if (tick == 12) sweep(p, c, p.position(), 9, 2.8F, "main", Motif.DREAD_ARC, Tone.RED, false, .8);
            }
            case "warrior_crimson" -> {
                if (tick == 12) areaHit(p, c, p.position(), c.reach(5), "first", .8, false, Motif.DREAD_ARC, Motion.WAVE);
                if (tick == 39) {
                    boolean full = passive.bloodlust == 10;
                    if (full) passive.bloodlust = 0;
                    Vec3 point = p.position();
                    impact(p, point, p.getYRot(), c.reach(7), Motif.MAW, Tone.RED, Motion.SLASH, c.upgrade, SoundEvents.WITHER_SHOOT, ParticleTypes.CRIT);
                    for (LivingEntity e : enemies(p, point, c.reach(7), CAP)) {
                        float before = e.getHealth();
                        CombatAbilities.physicalHit(p, e, c.damage("main"));
                        p.heal(Math.max(0, before - e.getHealth()) * .15F);
                        if (full && passive.bleeds.remove(e.getUUID()) != null) {
                            CombatAbilities.physicalHit(p, e, c.damage("bleed"));
                            particles(p, e.position(), ParticleTypes.CRIMSON_SPORE, 11, 1);
                        }
                    }
                }
            }
            case "warrior_frenzy" -> {
                if (tick % 4 == 0) p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            case "warrior_company" -> {
                if (tick % 8 == 0) company(p, c);
            }
            case "warrior_contract" -> {
                if (tick == 13 || tick == 21 || tick == end - 8) sound(p,c.point,SoundEvents.FIRECHARGE_USE,.8F,.67F);
                if (tick == 21 || tick == 29) {
                    cannons(p,c,Motion.BURST,tick==21?0:1);
                    areaHit(p, c, c.point, c.reach(4), "first", .25, false, Motif.FAULTS, Motion.BURST);
                }
                if (tick == 96) sound(p, c.point, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), .6F, .5F);
                if (tick >= end) {
                    cannons(p,c,Motion.BURST);
                    areaHit(p, c, c.point, c.reach(7), "main", 1.2, true, Motif.FAULTS, Motion.BURST);
                }
            }
            case "warrior_hunt" -> {
                if (target == null) return false;
                if (c.sequence >= 0) {
                    int phase = tick-c.sequence;
                    if (phase <= 10) floatAbove(p,c.origin,4,phase*2);
                    if (phase >= 18) {
                        slamHunt(p,c,target);
                        return false;
                    }
                    return true;
                }
            }
            case "warrior_fang" -> {
                if (tick == 12 || tick == 20) packPaths(p, c, c.point, 2, 10, false);
                if (tick == 34) {
                    areaHit(p, c, c.point, c.reach(6), "main", -.95, false, Motif.CLAWS, Motion.SLASH);
                    sound(p, c.point, SoundEvents.WOLF_GROWL, .95F, .75F);
                }
            }
            case "warrior_whistle" -> {
                if (tick == 10) packPaths(p, c, p.position(), 3, 11, true);
                if (tick == 23) areaHit(p, c, p.position(), c.reach(7), "first", .9, false, Motif.SPIRIT_WOLF, Motion.PULL);
                if (tick == 40 && p.onGround()) p.setDeltaMovement(p.getDeltaMovement().add(0,.28,0));
                if (tick == 46) {
                    CombatAbilities.evolutionCue(p.serverLevel(),p.position(),p.getYRot(),c.reach(6),Motif.PACK_CUT,
                            Tone.CYAN,16,Motion.SLASH,c.upgrade,p.getId());
                    packPaths(p,c,p.position().add(forward(p.getYRot()).scale(5)),2,8,false);
                    areaHit(p, c, p.position(), c.reach(8), "main", .45, false, Motif.CLAWS, Motion.WAVE);
                }
            }
            case "warrior_wild" -> {
                if (!c.fired && c.sequence < 0 && (tick == 20 || tick == 64 || tick == 104)) {
                    packPaths(p, c, c.point, 3 + c.upgrade, 15 + c.upgrade * 2, true);
                    areaHit(p, c, c.point, c.reach(10), "first", -.5, false, Motif.HUNT_SIGNS, Motion.COLLAPSE);
                }
                if (c.sequence < 0 && tick >= end - 20) launchWild(p, c);
                if (!c.fired && c.sequence >= 0 && tick >= c.sequence) finishWild(p, c);
                if (c.fired) {
                    if (tick >= c.sequence + 16) {
                        freezeFenrir(p,c);
                        return false;
                    }
                    return true;
                }
            }
            case "warrior_scales" -> {
                if (!c.fired && tick >= end) releaseScales(p, c);
                if (c.fired) return false;
            }
            case "warrior_tyrant" -> {
                tickDrakes(p,c,tick);
                if (c.sequence >= 0 && tick >= c.sequence + 20) {
                    areaHit(p, c, c.point, c.reach(9), "main", .4, true, Motif.DRAGON_SCORCH, Motion.WAVE);
                    c.sequence = -1;
                }
            }
            default -> { }
        }
        return !c.complete && (tick < end || c.program.equals("warrior_crown") && c.sequence >= 0
                || c.program.equals("warrior_tyrant") && (c.sequence >= 0 || !c.drakes.isEmpty()));
    }

    static void recast(ServerPlayer p, Cast c) {
        if (c.elapsed < 5 || c.complete) return;
        switch (c.program) {
            case "warrior_chain" -> {
                LivingEntity target = target(p, c);
                if (target == null || p.distanceToSqr(target) > 22 * 22) return;
                Vec3 before = p.position();
                Vec3 dir = target.position().subtract(p.position()).multiply(1, 0, 1).normalize();
                movePath(p, dir, Math.min(17, p.distanceTo(target) + 1.5));
                trail(p,before,p.position(),Motif.DASH_TRAIL,Tone.GOLD,12,c.upgrade);
                c.yaw = p.getYRot();
                CombatAbilities.physicalHit(p, target, c.damage("main"));
                Vec3 start = target.position().add(dir.scale(.25));
                for (LivingEntity e : line(p, start, dir, c.reach(5), 2)) {
                    if (e != target) CombatAbilities.physicalHit(p, e, c.damage("main"));
                }
                impact(p, target.position(), yaw(dir), c.reach(6), Motif.CHAINS, Tone.GOLD, Motion.SLASH, c.upgrade, SoundEvents.PLAYER_ATTACK_SWEEP, ParticleTypes.CRIT);
                c.complete = true;
            }
            case "warrior_hunt" -> { }
            case "warrior_contract", "warrior_wild", "warrior_tyrant" -> {
                if (c.redirected) return;
                var hit = p.pick(24, 1F, false);
                if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return;
                c.point = hit.getLocation();
                c.yaw = p.getYRot();
                c.redirected = true;
                if (c.program.equals("warrior_contract")) cannons(p,c,Motion.FORM);
                if (c.program.equals("warrior_wild")) launchWild(p, c);
                if (c.program.equals("warrior_tyrant")) {
                    c.sequence = c.elapsed;
                    Vec3 head = c.point.add(0, 6, 0);
                    Tone element = drakeTone(p);
                    impact(p, head, c.yaw, c.reach(9), Motif.DRAKE_HEAD,
                            element, Motion.FALL, c.upgrade, SoundEvents.ENDER_DRAGON_GROWL, ParticleTypes.FLAME);
                    cue(p, head.add(0, -.44, 0), c.yaw, 6, Motif.DRAKE_BREATH, element, 19, Motion.FALL, c.upgrade);
                }
            }
            case "warrior_scales" -> releaseScales(p, c);
            default -> { }
        }
    }

    static void incoming(ServerPlayer p, Cast c, LivingHurtEvent event) {
        if (!c.program.equals("warrior_scales") || c.fired) return;
        c.guard = Math.min(.75F, c.guard + Math.max(0, event.getAmount()) * .025F);
        event.setAmount(event.getAmount() * .60F);
        if (c.elapsed % 4 == 0) cue(p, p.position(), p.getYRot(), 4, Motif.SCALES, Tone.ORANGE, 15, Motion.WALL, c.upgrade);
    }

    static void attack(ServerPlayer p, Cast c, LivingEntity target, float landedDamage) {
        if (c.technique != null) {
            PlaytestTechniques.attack(p,c,target);
            return;
        }
        switch (c.program) {
            case "warrior_crown" -> {
                if (c.hits >= CROWN_HITS) return;
                c.hits++;
                c.yaw = p.getYRot();
                sweep(p, c, p.position(), c.reach(10), 3.2F, "arc", Motif.DREAD_ARC, Tone.RED, true, .25);
                if (c.hits == CROWN_HITS) {
                    c.origin = p.position();
                    c.sequence = c.elapsed;
                    c.crownPose = GreatKnightCombo.pose(p, c, com.rabpitz.classskilltree.network.CombatPackets.KNIGHT_CROWN_POSE, 66);
                    c.crownOrbit = CombatAbilities.sendRangerPhase(p, 0, p.position(), c.yaw, 4, Motif.CROWN_SWORD,
                            Tone.RED, 60, com.rabpitz.classskilltree.network.CombatPackets.KNIGHT_CROWN_ORBIT,
                            Motion.ORBIT, p.getId(), c.upgrade);
                    impact(p, c.origin, c.yaw, c.reach(8), Motif.JUDGMENT_BOLT, Tone.GOLD, Motion.ASCEND,
                            c.upgrade, SoundEvents.TRIDENT_THUNDER, ParticleTypes.FLAME);
                } else {
                    GreatKnightCombo.pose(p, c, com.rabpitz.classskilltree.network.CombatPackets.KNIGHT_SWING_POSE, 10);
                }
            }
            case "warrior_frenzy" -> {
                float cleave = sweep(p, c, p.position(), c.reach(9), 3.6F, "main", Motif.BLOOD_ARC, Tone.RED, false, .35);
                p.heal((landedDamage + cleave) * .20F);
            }
            case "warrior_hunt" -> {
                if (c.hits >= 6 || !target.isAlive() || !target.getUUID().equals(c.target) || time(p)-c.lastLanded < 4) return;
                c.lastLanded = time(p);
                int index=c.hits++;
                Vec3 pillar=target.position().add(forward(index*60+c.yaw).scale(Math.max(2.1,target.getBbWidth()*.6+1.1)));
                int ticks=Math.max(19,140-c.elapsed);
                c.huntVisuals.add(CombatAbilities.persistentVisual(p.serverLevel(),pillar,c.yaw,2,Motif.HUNT_PILLAR,
                        Tone.GOLD,ticks,Motion.FORM,c.upgrade));
                Vec3 link=target.position().add(0,.84,0);
                Vec3 delta=pillar.subtract(link);
                c.huntVisuals.add(CombatAbilities.persistentVisual(p.serverLevel(),link,yaw(delta),
                        (float)Math.sqrt(delta.horizontalDistanceSqr()),Motif.CONTRACT_CHAIN,Tone.GOLD,ticks,
                        Motion.TRAJECTORY,c.upgrade));
                sound(p,pillar,SoundEvents.ANVIL_LAND,1.05F,.62F+index*.075F);
                particles(p,pillar,ParticleTypes.POOF,14,.8);
                for (LivingEntity enemy : enemies(p,pillar,3,CAP))
                    CombatAbilities.physicalHit(p,enemy,c.attack*PILLAR_POWER[index]);
                if (c.hits == 6) {
                    c.origin=p.position();
                    c.sequence=c.elapsed;
                    if (target.isAlive() && SiegeSpecializations.executable(target)) {
                        c.stunUntil=time(p)+20;
                        stun(target,20);
                    }
                }
            }
            case "warrior_tyrant" -> {
                c.hits++;
                c.yaw = p.getYRot();
                Vec3 direction=forward(c.yaw);
                Vec3 head=p.position().add(direction.scale(2.5)).add(forward(c.yaw+90).scale(.75)).add(0,1.15,0);
                CombatAbilities.evolutionCue(p.serverLevel(),head,c.yaw,7.5F,Motif.BLUE_DRAKE,Tone.CYAN,12,
                        Motion.PACK_RUSH,c.upgrade,p.getId());
                CombatAbilities.evolutionCue(p.serverLevel(),head.add(direction.scale(.7)),c.yaw,7.5F,Motif.BLUE_BREATH,
                        Tone.CYAN,12,Motion.BOLT,c.upgrade,p.getId());
                sound(p,head,SoundEvents.ENDER_DRAGON_GROWL,.85F,1.22F);
                if (c.drakes.size()<6) c.drakes.add(new DrakeRush(p.position(),direction,c.elapsed,c.damage("first"),new HashSet<>()));
                if (c.hits % 5 == 0) {
                    Vec3 point = target.position();
                    CombatAbilities.anchoredEvolutionCue(p.serverLevel(), point, c.yaw, c.reach(5),
                            Motif.TYRANT_TALONS, Tone.CYAN, 18, Motion.FALL, c.upgrade, p.getId());
                    cue(p, point, c.yaw, c.reach(6), Motif.DRAGON_SCORCH, Tone.CYAN, 20, Motion.WAVE, c.upgrade);
                    areaHit(p, c, point, c.reach(6), "claw", .95, true, Motif.CLAWS, Motion.SHEAR);
                    sound(p, point, SoundEvents.ENDER_DRAGON_HURT, 1.5F, .66F);
                    sound(p, point, SoundEvents.TRIDENT_THUNDER, .85F, 1.15F);
                }
            }
            default -> { }
        }
    }

    static void passives(ServerPlayer p, String spec, Passive state, LivingEntity target, boolean melee,
                         LivingDamageEvent event) {
        switch (spec) {
            case "landsknecht", "packmaster", "drake_rider", "polearm_master" -> { }
            default -> { return; }
        }
        int tier = Mth.clamp(SiegeSpecializations.rank(p) - 1, 0, 3);
        if (spec.equals("polearm_master") && melee) {
            UUID id = target.getUUID();
            long now = time(p);
            Bleed old = state.bleeds.get(id);
            if (old != null && old.expires > now) p.heal(.02F * p.getMaxHealth());
            if (state.bleeds.size() >= 12 && old == null) state.bleeds.remove(state.bleeds.keySet().iterator().next());
            state.bleeds.put(id, new Bleed(now + 80, old == null ? now + 20 : old.nextTick,
                    attack(p) * BLEED[tier]));
        }
        if (spec.equals("landsknecht") && melee && countHit(state, target) >= 3) {
            state.hits = 0;
            CombatAbilities.queuePhysicalHit(p, target, attack(p) * CONTRACT[tier]);
            if (state.contracts.size() >= 12) state.contracts.remove(state.contracts.keySet().iterator().next());
            state.contracts.put(target.getUUID(), time(p) + 160);
            impact(p, target.position(), p.getYRot(), 3, Motif.COINS, Tone.GOLD, Motion.FORM, tier, SoundEvents.CHAIN_HIT, ParticleTypes.CRIT);
        }
        var direct = spec.equals("packmaster") && !melee ? event.getSource().getDirectEntity() : null;
        var key = direct == null ? null : ForgeRegistries.ENTITY_TYPES.getKey(direct.getType());
        if (spec.equals("packmaster") && (melee || key != null && key.getPath().contains("javelin"))) {
            int count = countHit(state, target);
            if (count == 1) {
                for (Wolf wolf : p.serverLevel().getEntitiesOfClass(Wolf.class, p.getBoundingBox().inflate(14),
                        w -> w.isAlive() && !w.isOrderedToSit() && w.isOwnedBy(p)).stream().limit(6).toList()) wolf.setTarget(target);
            }
            if (count == 4) {
                state.hits = 0;
                CombatAbilities.queuePhysicalHit(p, target, attack(p) * BITE[tier]);
                impact(p, target.position(), p.getYRot(), 4 + tier, Motif.SPIRIT_WOLF, Tone.GREEN, Motion.SLASH,
                        tier, SoundEvents.WOLF_GROWL, ParticleTypes.CRIT);
            }
        }
        if (spec.equals("drake_rider") && melee && state.travel >= (p.isPassenger() ? 4 : 6)) {
            state.travel = 0;
            Vec3 origin = p.position();
            impact(p, origin.add(forward(p.getYRot()).scale(3)), p.getYRot(), 4 + tier, Motif.DRAKE_HEAD,
                    Tone.ORANGE, Motion.BOLT, tier, SoundEvents.ENDER_DRAGON_GROWL, ParticleTypes.FLAME);
            float fire = attack(p) * DRAKE_BREATH[tier];
            target.setSecondsOnFire(4);
            CombatAbilities.queuePhysicalHit(p, target, fire);
            for (LivingEntity e : line(p, origin, forward(p.getYRot()), 6 + tier, 2)) {
                if (e != target) { e.setSecondsOnFire(4); CombatAbilities.physicalHit(p, e, fire); }
            }
        }
    }

    static void passiveTick(ServerPlayer p, String spec, Passive passive, long now) {
        if (passive.offeringEnd > 0 && now >= passive.offeringEnd) {
            passive.offeringEnd = 0;
            remove(p, Attributes.ATTACK_SPEED, OFFERING);
            remove(p, Attributes.ATTACK_DAMAGE, OFFERING);
        }
        if (spec.equals("drake_rider")) {
            Vec3 pos = p.position();
            if (passive.lastPosition != null && (p.isPassenger() || p.isSprinting())) {
                double d = pos.distanceTo(passive.lastPosition);
                double limit = p.isPassenger() ? 4 : 6;
                if (d < 3 && passive.travel < limit && passive.travel + d >= limit) {
                    particles(p, p.position(), ParticleTypes.SMALL_FLAME, 16, 1);
                    sound(p, p.position(), SoundEvents.BLAZE_AMBIENT, .55F, 1.3F);
                }
                passive.travel = d > 3 ? passive.travel : Math.min(6, passive.travel + d);
            }
            passive.lastPosition = pos;
        }
        if (now % 5 != 0) return;
        var iterator = passive.bleeds.entrySet().iterator();
        while (iterator.hasNext()) {
            var mark = iterator.next();
            var bleed = mark.getValue();
            if (!(p.serverLevel().getEntity(mark.getKey()) instanceof LivingEntity e) || !e.isAlive()
                    || now > bleed.expires || p.distanceToSqr(e) > 64 * 64) { iterator.remove(); continue; }
            if (now >= bleed.nextTick) {
                mark.setValue(new Bleed(bleed.expires, now + 20, bleed.damage));
                CombatAbilities.physicalHit(p, e, bleed.damage);
                particles(p, e.position(), ParticleTypes.CRIMSON_SPORE, 5, .35);
            }
        }
        var contracts = passive.contracts.entrySet().iterator();
        while (contracts.hasNext()) {
            var mark = contracts.next();
            if (now >= mark.getValue()) { contracts.remove(); continue; }
            Entity entity = p.serverLevel().getEntity(mark.getKey());
            if (entity instanceof LivingEntity target && target.isDeadOrDying()) {
                contracts.remove();
                p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, 1));
                for (LivingEntity ally : sample(p.serverLevel(), target.position(), 9, 8, e -> SiegeClassSkills.allied(p, e)))
                    ally.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, 1));
                impact(p, target.position(), p.getYRot(), 4, Motif.COINS, Tone.GOLD, Motion.BURST, 0,
                        SoundEvents.EXPERIENCE_ORB_PICKUP, ParticleTypes.END_ROD);
            }
        }
    }

    static boolean parry(ServerPlayer p, LivingHurtEvent event) {
        var main = p.getMainHandItem().getItem();
        var id = ForgeRegistries.ITEMS.getKey(main);
        if (!(main instanceof SwordItem) && (id == null || !id.getPath().contains("katana")
                && !id.getPath().contains("sword"))) return false;
        Entity source = event.getSource().getEntity();
        Entity direct = event.getSource().getDirectEntity();
        if (!(source instanceof LivingEntity) && !(direct instanceof AbstractArrow)) return false;
        int tier = Mth.clamp(SiegeSpecializations.rank(p) - 1, 0, 3);
        if (!(tier == 3 && direct instanceof AbstractArrow) && p.getRandom().nextFloat() >= PARRY[tier]) return false;
        event.setCanceled(true);
        impact(p, p.position(), p.getYRot(), 3, Motif.MIRRORS, Tone.SILVER, Motion.SHEAR,
                tier, SoundEvents.SHIELD_BLOCK, ParticleTypes.CRIT);
        return true;
    }

    static void gainBloodlust(ServerPlayer p, Passive passive, float amount) {
        if (amount <= 0) return;
        passive.bloodlust = Math.min(10, passive.bloodlust + Math.max(1, Mth.ceil(amount * 30 / p.getMaxHealth())));
        notice(p, "Crimson Oath | Bloodlust " + passive.bloodlust + "/10");
    }

    static void bleedSlash(ServerPlayer p, Passive passive, LivingEntity target, int level) {
        if (!target.isAlive() || target.level()!=p.level()) return;
        long now=time(p);
        if (passive.bleeds.size()>=32 && !passive.bleeds.containsKey(target.getUUID()))
            passive.bleeds.remove(passive.bleeds.keySet().iterator().next());
        var current=passive.bleeds.get(target.getUUID());
        float base=attack(p);
        passive.bleeds.put(target.getUUID(),new Bleed(now+60,current==null?now+20:current.nextTick,base*.80F));
        float yaw = p.getYRot();
        CombatAbilities.evolutionCue(p.serverLevel(),target.position(),yaw,3.3F,Motif.REAVER_ARC,
                Tone.RED,16,Motion.SLASH,level,p.getId());
        CombatAbilities.anchoredEvolutionCue(p.serverLevel(),target.position().add(0, .45, 0),yaw + 28,2.7F,Motif.BLOOD_ARC,
                Tone.RED,12,Motion.SHEAR,level,p.getId());
        CombatAbilities.physicalHit(p,target,base*1.60F);
    }

    static void finish(ServerPlayer p, Cast c, ServerLevel level) {
        if (c.program.equals("warrior_tyrant")) CreatureCombat.showTyrant(p, 0, 0);
        if (GreatKnightAegis.PROGRAM.equals(c.program)) GreatKnightAegis.finish(p,c,level);
        if (c.knightCombo != null) c.knightCombo.finish(p, c, level);
        if (c.program.equals("warrior_crown") && c.sequence >= 0 && c.elapsed - c.sequence < 60) {
            CombatAbilities.cancelRedesignCue(p, level, c.crownPose, c.origin, Motif.CROWN_SWORD, c.upgrade);
            CombatAbilities.sendRangerPhase(p, c.crownOrbit, c.origin, c.yaw, 4, Motif.CROWN_SWORD,
                    Tone.RED, 0, com.rabpitz.classskilltree.network.CombatPackets.KNIGHT_CROWN_ORBIT,
                    Motion.ORBIT, p.getId(), c.upgrade);
        }
        if (c.technique != null) PlaytestTechniques.finish(p,c);
        if (c.program.equals("warrior_frenzy")) remove(p, Attributes.MOVEMENT_SPEED, SPEED);
        if (c.program.equals("warrior_moon") || c.program.equals("warrior_hunt")) {
            if (c.target != null && level.getEntity(c.target) instanceof LivingEntity target
                    && target.getPersistentData().getLong(STUN) == c.stunUntil)
                target.getPersistentData().remove(STUN);
            if (c.moonCue != 0) CombatAbilities.moonlightCue(level, c.moonCue,
                    c.moonPoint, c.yaw, c.moonRadius, 0, c.upgrade, p.getId());
            for (var visual:c.huntVisuals) CombatAbilities.clearPersistentVisual(level,visual);
        }
    }

    static void clear(ServerPlayer p, Passive passive) {
        remove(p, Attributes.ATTACK_DAMAGE, OFFERING);
        remove(p, Attributes.ATTACK_SPEED, OFFERING);
        remove(p, Attributes.MOVEMENT_SPEED, SPEED);
        passive.offeringEnd = 0;
        passive.bleeds.clear();
        passive.contracts.clear();
        passive.lastPosition = null;
        passive.lastTarget = null;
        passive.hits = passive.bloodlust = 0;
        passive.travel = 0;
    }

    static boolean stunned(LivingEntity e) {
        return e.level() instanceof ServerLevel && e.getPersistentData().contains(STUN)
                && e.getPersistentData().getLong(STUN) > e.level().getGameTime();
    }

    public static void stun(LivingEntity e, int ticks) {
        e.getPersistentData().putLong(STUN, Math.max(e.getPersistentData().getLong(STUN), e.level().getGameTime() + ticks));
        if (e instanceof Mob mob) mob.getNavigation().stop();
    }

    private static void dash(ServerPlayer p, Cast c, int tick) {
        Vec3 dir = forward(c.yaw);
        boolean lunar = c.program.equals("warrior_lunar_dash");
        boolean drake = c.program.equals("warrior_wake");
        int speed = lunar ? 2 : 1;
        int last = lunar ? 5 : 10;
        if (tick >= 1 && tick <= last && !c.launched) {
            Vec3 origin = p.position();
            double moved = movePath(p, dir, speed);
            Vec3 center = p.position();
            if (moved > 0) trail(p,origin,center,Motif.DASH_TRAIL,c.skill.color(),9,c.upgrade);
            if (tick == 1 || tick % 3 == 0) cue(p, origin, c.yaw, c.reach(drake ? 5 : 4),
                    drake ? Motif.DRAKE_HEAD : lunar ? Motif.MIRRORS : Motif.HAMMER,
                    c.skill.color(), 12, Motion.SLASH, c.upgrade);
            for (LivingEntity enemy : enemies(p, center, c.reach(lunar ? 2.8F : 2.25F), 8)) {
                if (c.touched.size() >= 24 || !c.touched.add(enemy.getUUID())) continue;
                if (!drake) CombatAbilities.physicalHit(p, enemy, c.damage(lunar ? "main" : "trail"));
                if (!lunar) push(enemy, origin, .8);
            }
            if (moved < speed) c.launched = true;
        }
        if (drake && tick == 16) sweep(p, c, p.position(), c.reach(14), 3.2F, "main", Motif.DRAKE_HEAD, drakeTone(p), true, .8);
    }

    private static void crownSwords(ServerPlayer p, Cast c) {
        Vec3 from = p.position();
        var targets = enemies(p, from, c.reach(14), 12).stream()
                .sorted(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(from))).limit(3).toList();
        for (LivingEntity e : targets) {
            float yaw = yaw(e.position().subtract(from));
            impact(p, e.position(), yaw, c.reach(5), Motif.CROWN_SWORD, Tone.RED, Motion.FALL, c.upgrade,
                    SoundEvents.GENERIC_EXPLODE, ParticleTypes.FLAME);
            for (LivingEntity splash : sample(p.serverLevel(), e.position(), 1.5, 8, SiegeClassSkills::enemy)) {
                splash.setSecondsOnFire(4);
                CombatAbilities.physicalHit(p, splash, c.damage("main"));
            }
        }
    }

    private static void company(ServerPlayer p, Cast c) {
        Vec3 center = p.position();
        for (int side : new int[]{-1, 1}) {
            Vec3 pos = center.add(forward(p.getYRot() + side * 90).scale(3));
            cue(p, pos, p.getYRot(), c.reach(5), Motif.STANDARDS, Tone.GOLD, 15, Motion.WAVE, c.upgrade);
        }
        if (c.elapsed % 16 == 0) sound(p, center, SoundEvents.IRON_GOLEM_STEP, .8F, .75F);
        for (LivingEntity e : line(p, center, forward(p.getYRot()), c.reach(6), 4)) {
            if (c.touched.size() < 32 && c.touched.add(e.getUUID())) {
                CombatAbilities.physicalHit(p, e, c.damage("main"));
                push(e, center.add(forward(p.getYRot()).scale(4)), -.65);
            }
        }
        for (LivingEntity ally : sample(p.serverLevel(), center, 5, 12, e -> e == p || SiegeClassSkills.allied(p, e))) {
            if (c.aided.size() < 24 && c.aided.add(ally.getUUID()))
                ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0));
        }
    }

    private static void releaseScales(ServerPlayer p, Cast c) {
        c.fired = true;
        c.yaw = p.getYRot();
        Vec3 from = p.position();
        impact(p, from.add(forward(c.yaw).scale(4)), c.yaw, c.reach(9), Motif.SCALES, Tone.ORANGE, Motion.FAN,
                c.upgrade, SoundEvents.BLAZE_SHOOT, ParticleTypes.FLAME);
        for (LivingEntity e : line(p, from, forward(c.yaw), c.reach(9), 3.6)) {
            push(e, from, .7);
            CombatAbilities.physicalHit(p, e, c.damage("main") * (1 + c.guard));
        }
    }

    private static void launchWild(ServerPlayer p, Cast c) {
        c.sequence = Math.min(c.skill.ticks(), c.elapsed + 20);
        c.redirected = true;
        float radius = c.reach(12);
        packPaths(p, c, c.point, 6 + c.upgrade, radius, true);
    }

    private static void finishWild(ServerPlayer p, Cast c) {
        c.fired = true;
        float radius = c.reach(12);
        for (int i = -1; i <= 1; i++) cue(p, c.point, c.yaw + i * 47, radius, Motif.CLAWS,
                Tone.GREEN, 36, Motion.SLASH, c.upgrade);
        areaHit(p, c, c.point, radius, "main", .95, false, Motif.HUNT_SIGNS, Motion.BURST);
        Vec3 start=c.point.subtract(forward(c.yaw).scale(9));
        cue(p,start,c.yaw,16,Motif.FENRIR,Tone.CYAN,20,Motion.PACK_RUSH,c.upgrade);
        trail(p,start,start.add(forward(c.yaw).scale(16)),Motif.FROST_TRACK,Tone.CYAN,100,c.upgrade);
        sound(p, c.point, SoundEvents.WOLF_HOWL, 1.35F, .68F);
    }

    private static void freezeFenrir(ServerPlayer p, Cast c) {
        Vec3 dir=forward(c.yaw), start=c.point.subtract(dir.scale(9));
        int freeze=40+10*c.tier;
        for (LivingEntity enemy : line(p,start,dir,16,2)) {
            if (CombatAbilities.physicalHit(p,enemy,c.tierDamage("fenrir")) && enemy.isAlive()) {
                enemy.setTicksFrozen(Math.max(enemy.getTicksFrozen(),enemy.getTicksRequiredToFreeze()+freeze));
                enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,freeze,2),p);
                if (SiegeSpecializations.executable(enemy)) stun(enemy,freeze);
            }
        }
        impact(p,start.add(dir.scale(16)),c.yaw,4,Motif.ICE_SHARDS,Tone.CYAN,Motion.BURST,c.upgrade,
                SoundEvents.GLASS_BREAK,ParticleTypes.SNOWFLAKE);
    }

    private static void tickDrakes(ServerPlayer p, Cast c, int tick) {
        for (var iterator=c.drakes.iterator();iterator.hasNext();) {
            var rush=iterator.next();
            int age=tick-rush.tick;
            if (age<2 || (age&1)!=0) continue;
            Vec3 front=rush.point.add(rush.direction.scale(Math.max(0,age-2)));
            for (LivingEntity enemy : line(p,front,rush.direction,Math.min(3,12-age),2)) {
                if (!rush.hit.add(enemy.getUUID())) continue;
                if (CombatAbilities.physicalHit(p,enemy,rush.damage)) enemy.setSecondsOnFire(3);
                push(enemy,rush.point,.65);
            }
            if (age>=10) iterator.remove();
        }
    }

    private static void slamHunt(ServerPlayer p, Cast c, LivingEntity prey) {
        Vec3 center=prey.position();
        Vec3 land=center.add(0,prey.getBbHeight()+.16,0);
        var level=p.serverLevel();
        if (level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),land,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p))
                .getType()==net.minecraft.world.phys.HitResult.Type.MISS) CombatAbilities.move(p,land);
        for (LivingEntity enemy : enemies(p,center,5,CAP)) {
            CombatAbilities.physicalHit(p,enemy,c.tierDamage("main"));
            push(enemy,center,1.1);
        }
        impact(p,center,c.yaw,5,Motif.HUNT_BREAK,Tone.GOLD,Motion.BURST,c.upgrade,
                SoundEvents.GENERIC_EXPLODE,ParticleTypes.EXPLOSION);
        sound(p,center,SoundEvents.CHAIN_BREAK,1.3F,.62F);
    }

    private static void cannons(ServerPlayer p, Cast c, Motion motion) {
        cannons(p,c,motion,-1);
    }

    private static void cannons(ServerPlayer p, Cast c, Motion motion, int selected) {
        for (int i=0;i<3;i++) {
            if (selected>=0 && i!=selected) continue;
            float angle=c.yaw+120*i+40;
            Vec3 point=c.point.add(forward(angle).scale(6.1));
            cue(p,point,yaw(c.point.subtract(point)),4,Motif.CONTRACT_CANNON,Tone.GOLD,
                    motion==Motion.BURST?17:29,motion,c.upgrade);
            if (motion==Motion.BURST) sound(p,point,SoundEvents.FIREWORK_ROCKET_BLAST,.9F,.69F+i*.08F);
        }
    }

    private static void packPaths(ServerPlayer p, Cast c, Vec3 center, int count, float radius, boolean ring) {
        for (int i = 0; i < count; i++) {
            float angle = c.yaw + (ring ? i * 360F / count : i == 0 ? -78 : 78);
            Vec3 from = center.add(forward(angle).scale(radius * .67));
            cue(p, from, angle + 180, radius * .62F, Motif.SPIRIT_WOLF, Tone.GREEN, 25, Motion.PACK_RUSH, c.upgrade);
            if (i < 3) sound(p, from, i == 1 ? SoundEvents.WOLF_GROWL : SoundEvents.WOLF_HOWL, .83F, .8F + .12F*i);
        }
    }

    private static void areaHit(ServerPlayer p, Cast c, Vec3 center, float radius, String part, double force,
                                boolean fire, Motif motif, Motion motion) {
        impact(p, center, c.yaw, radius, motif, c.skill.color(), motion, c.upgrade,
                motion == Motion.BURST || motion == Motion.FALL ? SoundEvents.GENERIC_EXPLODE : SoundEvents.PLAYER_ATTACK_SWEEP,
                fire ? ParticleTypes.FLAME : ParticleTypes.CRIT);
        for (LivingEntity e : enemies(p, center, radius, CAP)) {
            CombatAbilities.physicalHit(p, e, c.damage(part));
            if (fire) e.setSecondsOnFire(4);
            if (force != 0) push(e, center, force);
        }
    }

    private static float sweep(ServerPlayer p, Cast c, Vec3 start, float distance, float width, String part,
                              Motif motif, Tone tone, boolean fire, double force) {
        Vec3 dir = forward(c.yaw);
        Vec3 center = start.add(dir.scale(distance * .42));
        impact(p, center, c.yaw, distance * .75F, motif, tone, Motion.SLASH, c.upgrade,
                motif == Motif.DRAKE_HEAD ? SoundEvents.ENDER_DRAGON_GROWL : SoundEvents.PLAYER_ATTACK_SWEEP,
                fire ? ParticleTypes.FLAME : ParticleTypes.CRIT);
        float damage = 0;
        for (LivingEntity e : line(p, start, dir, distance, width)) {
            float before = e.getHealth();
            CombatAbilities.physicalHit(p, e, c.damage(part));
            damage += Math.max(0, before - e.getHealth());
            if (fire) e.setSecondsOnFire(4);
            push(e, start, force);
        }
        return damage;
    }

    private static Tone drakeTone(ServerPlayer player) {
        var armor = ForgeRegistries.ITEMS.getKey(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).getItem());
        if (armor == null) return Tone.ORANGE;
        if (armor.getPath().contains("dragonsteel_ice")) return Tone.CYAN;
        if (armor.getPath().contains("dragonsteel_lightning")) return Tone.VIOLET;
        return Tone.ORANGE;
    }

    static List<LivingEntity> line(ServerPlayer p, Vec3 start, Vec3 dir, double len, double width) {
        var result = new ArrayList<LivingEntity>();
        var box = new AABB(start, start.add(dir.scale(len))).inflate(width, 2.7, width);
        p.serverLevel().getEntities(EntityTypeTest.forClass(LivingEntity.class), box, e -> {
            if (!e.isAlive() || !SiegeClassSkills.enemy(e)) return false;
            Vec3 offset = e.position().subtract(start).multiply(1, 0, 1);
            double distance = offset.dot(dir);
            return distance >= -.45 && distance <= len && offset.subtract(dir.scale(distance)).lengthSqr() <= width * width;
        }, result, CAP);
        return result;
    }

    static List<LivingEntity> enemies(ServerPlayer p, Vec3 center, double r, int cap) {
        return sample(p.serverLevel(), center, r, cap,
                e -> SiegeClassSkills.enemy(e) && e.position().subtract(center).horizontalDistanceSqr() <= r * r);
    }

    private static List<LivingEntity> sample(ServerLevel level, Vec3 center, double r, int cap,
                                              Predicate<LivingEntity> pred) {
        var result = new ArrayList<LivingEntity>();
        level.getEntities(EntityTypeTest.forClass(LivingEntity.class), new AABB(center, center).inflate(r, 4, r),
                e -> e.isAlive() && pred.test(e), result, cap);
        return result;
    }

    private static int countHit(Passive state, LivingEntity target) {
        if (!target.getUUID().equals(state.lastTarget)) {
            state.lastTarget = target.getUUID();
            state.hits = 0;
        }
        return ++state.hits;
    }

    private static LivingEntity target(ServerPlayer p, Cast c) {
        return c.target != null && p.serverLevel().getEntity(c.target) instanceof LivingEntity e
                && e.isAlive() && SiegeClassSkills.enemy(e) && p.distanceToSqr(e) <= 48 * 48 ? e : null;
    }

    static double movePath(ServerPlayer p, Vec3 dir, double distance) {
        double moved = 0;
        while (moved + .5 <= distance && CombatAbilities.move(p, p.position().add(dir.scale(.5)))) moved += .5;
        return moved;
    }

    private static void floatAbove(ServerPlayer p, Vec3 origin, double height, int elapsed) {
        double y = height * Math.min(1, elapsed / 16.0);
        if (CombatAbilities.move(p, origin.add(0, y, 0))) p.setDeltaMovement(Vec3.ZERO);
    }

    private static double clearRise(ServerPlayer player, Vec3 from) {
        var level=player.serverLevel();
        var box=player.getBoundingBox().move(from.subtract(player.position()));
        double height=0;
        while (height<12 && from.y + height + 3 < level.getMaxBuildHeight()
                && !level.getBlockCollisions(player,box.move(0,height+.5,0)).iterator().hasNext()) height+=.5;
        return height;
    }

    private static float attack(ServerPlayer p) {
        return (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    static void attribute(ServerPlayer p, Attribute attribute, UUID id, double amount) {
        var instance = p.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(id, "PVE specialization ability", amount,
                AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    static void remove(ServerPlayer p, Attribute attribute, UUID id) {
        var instance = p.getAttribute(attribute);
        if (instance != null) instance.removeModifier(id);
    }

    static Vec3 forward(float yaw) { return Vec3.directionFromRotation(0, yaw); }
    static float yaw(Vec3 vector) { return (float) Math.toDegrees(Math.atan2(-vector.x, vector.z)); }
    private static long time(ServerPlayer p) { return p.serverLevel().getGameTime(); }
    private static void notice(ServerPlayer p, String text) { p.displayClientMessage(Component.literal(text), true); }

    static void push(LivingEntity target, Vec3 center, double amount) {
        if (!SiegeClassSkills.lightMob(target)) return;
        Vec3 motion = target.position().subtract(center).multiply(1, 0, 1).normalize().scale(amount);
        target.push(motion.x, Math.max(.05, amount * .21), motion.z);
        target.hurtMarked = true;
    }

    static void cue(ServerPlayer p, Vec3 at, float yaw, float radius, Motif motif, Tone tone,
                            int ticks, Motion motion, int upgrade) {
        CombatAbilities.evolutionCue(p.serverLevel(), at, yaw, radius, motif, tone, ticks, motion, upgrade);
    }

    static void trail(ServerPlayer p, Vec3 from, Vec3 to, Motif motif, Tone tone, int ticks, int level) {
        Vec3 delta=to.subtract(from);
        float length=(float)Math.sqrt(delta.horizontalDistanceSqr());
        if (length>.08F)
            CombatAbilities.evolutionCue(p.serverLevel(),from,yaw(delta),length,motif,tone,ticks,Motion.TRAJECTORY,level,p.getId());
    }

    static void impact(ServerPlayer p, Vec3 at, float yaw, float radius, Motif motif, Tone tone,
                               Motion motion, int upgrade, SoundEvent sound, ParticleOptions particles) {
        cue(p, at, yaw, radius, motif, tone, 22 + 4 * upgrade, motion, upgrade);
        sound(p, at, sound, .95F, 1F - .06F * upgrade);
        particles(p, at, particles, 18 + 6 * upgrade, radius * .24);
    }

    static void sound(ServerPlayer p, Vec3 at, SoundEvent sound, float volume, float pitch) {
        p.serverLevel().playSound(null, BlockPos.containing(at), sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void particles(ServerPlayer p, Vec3 at, ParticleOptions options, int count, double spread) {
        p.serverLevel().sendParticles(options, at.x, at.y + .6, at.z, count, spread, .65, spread, .055);
    }
}
