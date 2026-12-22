package com.rabpitz.siegeeventcard;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

final class RaidTactics {
    private static final String CAPTAIN = "PVERaidCaptain";
    private static final String FORMATION = "PVERaidFormationUntil";
    private static final UUID CAPTAIN_HEALTH = UUID.fromString("1310ba20-d48e-43fd-8274-1864459ac41f");
    private static final int SQUAD_SIZE = 6;
    private static final Map<ServerLevel, Battle> BATTLES = new WeakHashMap<>();

    enum Order { FORM_UP, PUSH, REGROUP }

    enum Faction {
        WARBRAND(1, "Banner Captain", "Shield wall", ChatFormatting.RED),
        DYNASTY(2, "Formation Officer", "Drum advance", ChatFormatting.LIGHT_PURPLE),
        PIRATE(4, "Boatswain", "Board on the salvo", ChatFormatting.AQUA),
        HEXBOUND(5, "Coven Leader", "Feigned retreat", ChatFormatting.DARK_PURPLE),
        DRAGON(6, "Drake Warden", "Drake charge", ChatFormatting.GOLD);

        final int id;
        final String captain;
        final String push;
        final ChatFormatting color;

        Faction(int id, String captain, String push, ChatFormatting color) {
            this.id = id;
            this.captain = captain;
            this.push = push;
            this.color = color;
        }

        static Faction of(ServerLevel level, LivingEntity entity) {
            int id = SpecialCardRuntime.factionOf(level, entity);
            if (id == 3 && entity.getPersistentData().contains("PVERaidOriginFaction"))
                id = entity.getPersistentData().getInt("PVERaidOriginFaction");
            for (Faction faction : values()) if (faction.id == id) return faction;
            int slot = Math.floorMod(entity.getUUID().hashCode(), values().length);
            return values()[slot];
        }
    }

    private static final class Battle {
        final List<Squad> squads = new ArrayList<>();
        int wave = -1;
    }

    private static final class Squad {
        final Faction faction;
        final int lane;
        boolean tank;
        final List<UUID> members = new ArrayList<>(SQUAD_SIZE);
        UUID captain;
        UUID rune;
        UUID target;
        Order order = Order.REGROUP;
        Vec3 rally;
        long until;
        long scattered;
        int failedPaths;

        Squad(Faction faction, int lane) {
            this.faction = faction;
            this.lane = lane;
        }
    }

    private RaidTactics() {}

    static int audit(net.minecraft.commands.CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        Vec3 point = Vec3.atCenterOf(level.getSharedSpawnPos()).add(0, 20, 0);
        var audit = new ArrayList<Mob>();
        var target = net.minecraft.world.entity.EntityType.PIG.create(level);
        if (target == null) return 0;
        try {
            target.moveTo(point.x + 10, point.y, point.z, 0, 0);
            target.addTag("PVEDefender");
            level.addFreshEntity(target);
            for (Faction faction : Faction.values()) {
                Squad squad = new Squad(faction, 1);
                for (int i = 0; i < 4; i++) {
                    Mob unit = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
                    if (unit == null) return 0;
                    unit.setNoAi(true);
                    unit.moveTo(point.x + i, point.y, point.z, 0, 0);
                    unit.addTag("PVEEnemy");
                    unit.addTag("PVERecruitEnemy");
                    unit.getPersistentData().putInt("SEC_CivilFaction", faction.id);
                    level.addFreshEntity(unit);
                    audit.add(unit);
                    squad.members.add(unit.getUUID());
                }
                promote(level, squad);
                if (squad.captain == null || !(level.getEntity(squad.captain) instanceof Mob captain)
                        || Faction.of(level, captain) != faction || !RaidTactics.hostile(level, captain, target)) return 0;
                var maximum = captain.getAttribute(Attributes.MAX_HEALTH);
                if (maximum == null || !captain.hasEffect(MobEffects.DAMAGE_BOOST)) return 0;
                float doubled = captain.getMaxHealth();
                maximum.removeModifier(CAPTAIN_HEALTH);
                float normal = captain.getMaxHealth();
                refreshLeadership(captain);
                refreshLeadership(captain);
                if (Math.abs(doubled - normal * 2) > .01 || captain.getMaxHealth() != doubled
                        || captain.getEffect(MobEffects.DAMAGE_BOOST).getAmplifier() != 0) return 0;
                advance(level, captain, squad, target, true, 100);
                if (squad.order != Order.FORM_UP) return 0;
                advance(level, captain, squad, target, true, 180);
                if (squad.order != Order.PUSH) return 0;
                squad.members.remove(squad.captain);
                squad.captain = null;
                captain.discard();
                scatter(level, squad, 200);
                run(level, squad, null, 260);
                if (squad.captain != null || squad.order != Order.REGROUP) return 0;
                run(level, squad, null, 280);
                if (squad.captain == null) return 0;
                discardRune(level, squad);
                for (Mob mob : audit) mob.discard();
                audit.clear();
            }
            source.sendSuccess(() -> Component.literal("Raid tactics audit passed: five captains, 2x Max HP, Strength I, orders and succession."), false);
            return 1;
        } finally {
            target.discard();
            for (Mob mob : audit) mob.discard();
        }
    }

    static void tick(ServerLevel level) {
        if (level.getScoreboard().getObjective("PVE") == null) return;
        boolean active = CardServer.score(level, "#Active", "PVE") == 1;
        boolean raid = active && CardServer.score(level, "#RecruitRaidActive", "PVE") == 1;
        RaidSpecialUnits.tick(level, raid);
        RaidArtillery.tick(level, raid);
        if (!raid) {
            Battle old = BATTLES.remove(level);
            if (old != null) for (Squad squad : old.squads) discardRune(level, squad);
            return;
        }
        long now = level.getGameTime();
        if (now % 20 != 0 || level.players().isEmpty()) return;
        Battle battle = BATTLES.computeIfAbsent(level, ignored -> new Battle());
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (battle.wave != wave) {
            for (Squad squad : battle.squads) discardRune(level, squad);
            battle.squads.clear();
            battle.wave = wave;
        }
        var recruits = new ArrayList<Mob>();
        var commanders = new HashMap<Faction, Mob>();
        List<Entity> expiredRunes = null;
        for (Entity entity : level.getAllEntities()) {
            if (entity == null || entity.isRemoved()) continue;
            if (entity.getTags().contains("PVERaidCommandRune")
                    && entity.getPersistentData().getLong("PVERaidRuneExpires") <= now) {
                if (expiredRunes == null) expiredRunes = new ArrayList<>();
                expiredRunes.add(entity);
            }
            if (!(entity instanceof Mob mob) || !enemy(mob)) continue;
            Faction faction = Faction.of(level, mob);
            if (SpecialCardRuntime.isCommander(mob)) commanders.putIfAbsent(faction, mob);
            else if (!RaidSpecialUnits.controlled(mob) && !mob.getTags().contains(RaidArtillery.CREW)
                    && !mob.getTags().contains(WarbrandSiege.ENGINEER)) {
                updateHelmet(mob);
                recruits.add(mob);
            }
        }
        if (expiredRunes != null) expiredRunes.forEach(Entity::discard);
        for (Iterator<Squad> it = battle.squads.iterator(); it.hasNext();) {
            Squad squad = it.next();
            squad.members.removeIf(id -> !(level.getEntity(id) instanceof Mob mob) || !enemy(mob)
                    || Faction.of(level, mob) != squad.faction);
            if (squad.members.isEmpty()) {
                discardRune(level, squad);
                it.remove();
                continue;
            }
            if (squad.captain != null && !squad.members.contains(squad.captain)) {
                squad.captain = null;
                scatter(level, squad, now);
            }
        }
        for (Squad squad : battle.squads) recruits.removeIf(mob -> squad.members.contains(mob.getUUID()));
        for (Squad squad : battle.squads) {
            if (squad.captain != null && squad.members.size() < SQUAD_SIZE
                    && level.getEntity(squad.captain) instanceof Mob captain) {
                fill(level, squad, recruits, captain.position());
            }
            run(level, squad, commanders.get(squad.faction), now);
        }
        recruits.sort(Comparator.comparing((Mob mob) -> !mob.getTags().contains(CAPTAIN)));
        while (!recruits.isEmpty()) {
            Mob seed = recruits.remove(0);
            Faction faction = Faction.of(level, seed);
            int ordinal = (int) battle.squads.stream().filter(s -> s.faction == faction).count();
            Squad squad = new Squad(faction, ordinal % 3);
            squad.tank = faction == Faction.DRAGON && (ordinal % 2 == 0 || seed.getTags().contains(DragonGuard.TAG));
            if (faction == Faction.DRAGON && seed.getTags().contains(CAPTAIN)) squad.tank = seed.getTags().contains(DragonGuard.TAG);
            squad.members.add(seed.getUUID());
            fill(level, squad, recruits, seed.position());
            if (squad.members.size() == 1) {
                Squad nearest = battle.squads.stream().filter(other -> other.faction == faction && other.captain != null
                                && level.getEntity(other.captain) instanceof Mob)
                        .min(Comparator.comparingDouble(other -> seed.distanceToSqr(level.getEntity(other.captain))))
                        .orElse(null);
                if (nearest != null) {
                    nearest.members.add(seed.getUUID());
                    continue;
                }
            }
            promote(level, squad);
            battle.squads.add(squad);
            run(level, squad, commanders.get(faction), now);
        }
    }

    private static void fill(ServerLevel level, Squad squad, List<Mob> recruits, Vec3 center) {
        for (Iterator<Mob> it = recruits.iterator(); it.hasNext() && squad.members.size() < SQUAD_SIZE;) {
            Mob recruit = it.next();
            if (recruit.position().distanceToSqr(center) > 48 * 48 || Faction.of(level, recruit) != squad.faction) continue;
            squad.members.add(recruit.getUUID());
            it.remove();
        }
    }

    private static void promote(ServerLevel level, Squad squad) {
        Mob captain = squad.members.stream().map(level::getEntity).filter(Mob.class::isInstance).map(Mob.class::cast)
                .filter(mob -> !elite(mob))
                .min(Comparator.comparingInt(mob -> mob.getTags().contains(CAPTAIN) ? 0 : ranged(mob) ? 2 : 1))
                .orElse(null);
        if (captain == null) return;
        squad.captain = captain.getUUID();
        if (captain.addTag(CAPTAIN)) {
            captain.getPersistentData().putInt("PVERaidOriginFaction", squad.faction.id);
            captain.setCustomName(Component.literal(squad.faction.captain).withStyle(squad.faction.color, ChatFormatting.BOLD));
            captain.setCustomNameVisible(true);
        }
        updateHelmet(captain);
        if (squad.tank) DragonGuard.equip(level, captain);
        refreshLeadership(captain);
        RaidBodies.refresh(captain, true);
        squad.until = 0;
    }

    private static void run(ServerLevel level, Squad squad, Mob commander, long now) {
        if (squad.captain == null) {
            if (now >= squad.scattered) promote(level, squad);
            return;
        }
        if (!(level.getEntity(squad.captain) instanceof Mob leader)) return;
        if (squad.rune != null && !(level.getEntity(squad.rune) instanceof LivingEntity rune && rune.isAlive())) {
            scatter(level, squad, now);
        }
        if (now < squad.scattered) return;
        LivingEntity target = squad.target != null && level.getEntity(squad.target) instanceof LivingEntity current
                && hostile(level, leader, current) && leader.distanceToSqr(current) < 54 * 54 ? current : null;
        if (target == null || now >= squad.until) {
            target = target(level, leader, 48, squad.lane);
            if (target == null) {
                if (commander != null && commander != leader && leader.distanceToSqr(commander) > 64)
                    leader.getNavigation().moveTo(commander, 1);
                for (UUID id : squad.members) {
                    if (level.getEntity(id) instanceof Mob mob && mob != leader && mob.distanceToSqr(leader) > 16)
                        mob.getNavigation().moveTo(leader, 1.05D);
                }
                return;
            }
            squad.target = target.getUUID();
            advance(level, leader, squad, target, commander != null, now);
        }
        if (squad.order == Order.PUSH) {
            LivingEntity threat = leader.getLastHurtByMob();
            if (threat != null && leader.tickCount - leader.getLastHurtByMobTimestamp() < 60
                    && leader.distanceToSqr(threat) < 12 * 12 && hostile(level, leader, threat)
                    && !eliteTarget(target)) {
                target = threat;
                squad.target = threat.getUUID();
            }
        }
        Vec3 toward = target.position().subtract(leader.position()).multiply(1, 0, 1).normalize();
        Vec3 right = new Vec3(-toward.z, 0, toward.x);
        boolean push = squad.order == Order.PUSH;
        int paths = 0;
        int failed = 0;
        for (int index = 0; index < squad.members.size(); index++) {
            if (!(level.getEntity(squad.members.get(index)) instanceof Mob mob)) continue;
            boolean ranged = ranged(mob);
            if (push && ranged && mob.distanceToSqr(target) < 4.5 * 4.5) {
                Vec3 away = mob.position().subtract(target.position()).multiply(1, 0, 1).normalize();
                Vec3 retreat = mob.position().add(away.scale(4.5)).add(right.scale(index % 2 == 0 ? 1.7 : -1.7));
                if (mob.getNavigation().moveTo(retreat.x, retreat.y, retreat.z, 1.18)) {
                    mob.getPersistentData().putLong(FORMATION, now + 24);
                    mob.setTarget(null);
                    mob.getLookControl().setLookAt(target, 25, 25);
                    continue;
                }
            }
            if (push && (!ranged || mob.hasLineOfSight(target))) {
                mob.getPersistentData().remove(FORMATION);
                releaseShield(mob);
                if (mob.getTarget() != target) mob.setTarget(target);
                if (mob.getVehicle() instanceof Mob mount) mount.getNavigation().moveTo(target, 1.22);
                else if (!ranged && elite(mob)) mob.getNavigation().moveTo(target, 1.18);
                else if (!ranged && squad.faction == Faction.DRAGON) mob.getNavigation().moveTo(target, 1.27);
                continue;
            }
            mob.getPersistentData().putLong(FORMATION, now + 24);
            if (mob.getTarget() != null) mob.setTarget(null);
            double rank = ranged ? -3.0 : elite(mob) ? 1.6 : 0.4;
            double spacing = switch (squad.faction) {
                case WARBRAND -> 1.4;
                case HEXBOUND, DYNASTY -> 2.4;
                default -> 1.8;
            };
            if (ranged && squad.faction == Faction.HEXBOUND) rank -= 2;
            Vec3 slot = squad.rally.add(right.scale((index % 3 - 1) * spacing)).add(toward.scale(rank));
            if (push && ranged) {
                // Fan out while the melee line holds the marked target.
                slot = mob.position().add(right.scale(index % 2 == 0 ? 3 : -3)).subtract(toward.scale(1.25));
            }
            if (mob.distanceToSqr(slot) > 2.25) {
                releaseShield(mob);
                paths++;
                if (!mob.getNavigation().moveTo(slot.x, slot.y, slot.z, 1.05)) failed++;
            } else if (!ranged && (squad.faction == Faction.WARBRAND || mob.getTags().contains(DragonGuard.TAG))
                    && mob.getOffhandItem().is(Items.SHIELD)) {
                mob.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
            }
            mob.getLookControl().setLookAt(target, 25, 25);
        }
        squad.failedPaths = paths > 0 && failed == paths ? squad.failedPaths + 1 : 0;
        if (squad.failedPaths >= 2) {
            squad.rally = leader.position();
            squad.failedPaths = 0;
        }
    }

    private static void advance(ServerLevel level, Mob leader, Squad squad, LivingEntity target, boolean commanded, long now) {
        discardRune(level, squad);
        Vec3 ahead = target.position().subtract(leader.position()).multiply(1, 0, 1).normalize();
        Vec3 flank = new Vec3(-ahead.z, 0, ahead.x).scale(squad.lane == 1 ? 6 : squad.lane == 2 ? -6 : 0);
        switch (squad.order) {
            case REGROUP -> {
                squad.order = Order.FORM_UP;
                squad.rally = leader.position().add(ahead.scale(squad.faction == Faction.HEXBOUND ? -3 : 2))
                        .add(commanded ? flank : Vec3.ZERO);
                squad.until = now + (squad.faction == Faction.DYNASTY ? 60 : 40);
                if (squad.faction == Faction.HEXBOUND) squad.rune = RaidArtillery.placeRune(level, leader, squad.rally);
                if (squad.faction == Faction.PIRATE || squad.faction == Faction.DYNASTY)
                    RaidArtillery.requestSalvo(level, leader, target, now);
                var marker = squad.faction == Faction.DRAGON ? target.position() : squad.rally;
                level.sendParticles(ParticleTypes.END_ROD, marker.x, marker.y + .25, marker.z, 14, 1.6, .12, 1.6, .015);
                if (squad.faction == Faction.DRAGON) for (int i = 1; i <= 4; i++) {
                    Vec3 mark = leader.position().lerp(target.position(), i / 5.0);
                    level.sendParticles(ParticleTypes.FLAME, mark.x, mark.y + .22, mark.z, 4, .23, .07, .23, .009);
                }
                String form = switch (squad.faction) {
                    case WARBRAND -> "Shields up! Archers behind the line!";
                    case DYNASTY -> "Dress the ranks! Wait for the drums!";
                    case PIRATE -> "Hold for the broadside!";
                    case HEXBOUND -> "Draw them into the rune!";
                    case DRAGON -> squad.tank ? "Rally under my ward!" : "Spread out! Mark the prey!";
                };
                cue(level, leader, squad.faction, form, false);
            }
            case FORM_UP -> {
                if ((squad.faction == Faction.PIRATE || squad.faction == Faction.DYNASTY)
                        && RaidArtillery.waitForSalvo(level, leader, now)) {
                    squad.until = now + 20;
                    return;
                }
                squad.order = Order.PUSH;
                squad.until = now + (squad.faction == Faction.DRAGON ? 80 : 120);
                cue(level, leader, squad.faction, squad.faction.push, true);
            }
            case PUSH -> {
                squad.order = Order.REGROUP;
                squad.rally = leader.position().subtract(ahead.scale(2));
                squad.until = now + 60;
                cue(level, leader, squad.faction, "Regroup! Back to formation!", false);
            }
        }
    }

    private static void scatter(ServerLevel level, Squad squad, long now) {
        discardRune(level, squad);
        squad.order = Order.REGROUP;
        squad.until = now + 80;
        squad.scattered = now + 80;
        squad.target = null;
        for (UUID id : squad.members) if (level.getEntity(id) instanceof Mob mob) {
            mob.getPersistentData().remove(FORMATION);
            releaseShield(mob);
            mob.getNavigation().stop();
            mob.setTarget(null);
            level.sendParticles(ParticleTypes.SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(), 5, .2, .15, .2, .015);
        }
    }

    static boolean holdingFormation(ServerLevel level, LivingEntity entity) {
        return enemy(entity) && entity.getPersistentData().getLong(FORMATION) > level.getGameTime();
    }

    private static void releaseShield(Mob mob) {
        if (mob.isUsingItem() && mob.getUseItem().is(Items.SHIELD)) mob.stopUsingItem();
    }

    static void refreshLeadership(LivingEntity recruit) {
        var tags = recruit.getTags();
        boolean officer = tags.contains(CAPTAIN) || tags.contains("SECAllianceCommander");
        if (!officer) return;
        var health = recruit.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && health.getModifier(CAPTAIN_HEALTH) == null) {
            float fraction = recruit.getMaxHealth() > 0 ? recruit.getHealth() / recruit.getMaxHealth() : 1;
            health.addPermanentModifier(new AttributeModifier(CAPTAIN_HEALTH, "Siege Raid Captain Max Health", 1,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
            if (recruit.isAlive()) recruit.setHealth(fraction * recruit.getMaxHealth());
        }
        var strength = recruit.getEffect(MobEffects.DAMAGE_BOOST);
        if (strength == null || strength.getAmplifier() == 0 && strength.getDuration() < 30)
            recruit.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 65, 0, false, false, true));
    }

    static boolean officer(LivingEntity entity) {
        return entity.getTags().contains(CAPTAIN) || SpecialCardRuntime.isCommander(entity);
    }

    private static void discardRune(ServerLevel level, Squad squad) {
        Entity rune = squad.rune == null ? null : level.getEntity(squad.rune);
        if (rune != null) rune.discard();
        squad.rune = null;
    }

    private static void cue(ServerLevel level, Mob captain, Faction faction, String order, boolean commit) {
        var signal = switch (faction) {
            case DYNASTY -> SoundEvents.NOTE_BLOCK_BASEDRUM.value();
            case PIRATE -> SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(commit ? 6 : 1).value();
            case WARBRAND -> SoundEvents.BELL_BLOCK;
            case HEXBOUND -> SoundEvents.ILLUSIONER_CAST_SPELL;
            case DRAGON -> SoundEvents.ENDER_DRAGON_GROWL;
        };
        level.playSound(null, captain.blockPosition(), signal, SoundSource.HOSTILE, 1.3F, commit ? 1.25F : .75F);
        captain.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        var particles = switch (faction) {
            case WARBRAND -> ParticleTypes.CRIT;
            case PIRATE -> ParticleTypes.CLOUD;
            case DYNASTY -> ParticleTypes.FIREWORK;
            case HEXBOUND -> ParticleTypes.WITCH;
            case DRAGON -> ParticleTypes.SOUL_FIRE_FLAME;
        };
        level.sendParticles(particles, captain.getX(), captain.getY() + captain.getBbHeight(), captain.getZ(),
                12, .35, .32, .35, .065);
        for (ServerPlayer player : level.players()) if (player.distanceToSqr(captain) < 30 * 30)
            player.displayClientMessage(Component.empty().append(captain.getDisplayName()).append("  /  " + order).withStyle(faction.color), true);
    }

    static LivingEntity target(ServerLevel level, Mob attacker, int range, int lane) {
        var tags = attacker.getTags();
        if (enemy(attacker) && !tags.contains("PVESideEnemy") && !tags.contains("PVEFlankerExtraEnemy")
                && !tags.contains("PVEMainGateRelayed") && !RaidSpecialUnits.controlled(attacker)
                && CardServer.score(level, "#GateBreached", "PVE") > 0) {
            var relay = level.getEntitiesOfClass(LivingEntity.class, attacker.getBoundingBox().inflate(range, 18, range),
                            e -> e.isAlive() && e.getTags().contains("PVEGateLure"))
                    .stream().min(Comparator.comparingDouble(attacker::distanceToSqr)).orElse(null);
            if (relay != null) return relay;
        }
        boolean breached = !RaidSpecialUnits.allied(attacker)
                && CardServer.score(level, lane == 2 ? "#SideGateBreached" : "#GateBreached", "PVE") > 0;
        return level.getEntitiesOfClass(LivingEntity.class, attacker.getBoundingBox().inflate(range, 10, range),
                target -> hostile(level, attacker, target) && attacker.distanceToSqr(target) <= range * range)
                .stream().min(Comparator.comparingDouble(target -> attacker.distanceToSqr(target)
                        * (breached && target.getTags().contains("PVEKing") ? .20
                        : target.getTags().contains(lane == 2 ? "PVESideGate" : "PVEGate") && lane != 1 ? .45 : 1)))
                .orElse(null);
    }

    static boolean hostile(ServerLevel level, LivingEntity source, LivingEntity target) {
        if (target == source || !target.isAlive() || target.isSpectator()
                || target instanceof ServerPlayer player && player.isCreative()) return false;
        var tags = target.getTags();
        if (tags.contains("PVERaidCommandRune") || tags.contains(RaidArtillery.HULL)
                || tags.contains("PVEGateLure") || tags.contains("PVESideGateLure") || tags.contains("PVEBuildingLure")
                || target instanceof net.minecraft.world.entity.decoration.ArmorStand) return false;
        if (target.getTeam() != null && source.getTeam() != null && target.getTeam().isAlliedTo(source.getTeam())) return false;
        if (WarbrandSiege.defender(source)) return WarbrandSiege.defenderTarget(target);
        if (RaidSpecialUnits.allied(source))
            return SpecialCardRuntime.isEnemy(target) && !RaidSpecialUnits.allied(target);
        if (tags.contains("PVEDefender") || tags.contains("SECAllianceAid") || tags.contains("PVEGate")
                || tags.contains("PVESideGate") || tags.contains("PVEKing")
                || target.getTeam() != null && "Defender".equals(target.getTeam().getName())) return true;
        return enemy(target) && source.getPersistentData().getBoolean("SEC_CivilWar")
                && target.getPersistentData().getBoolean("SEC_CivilWar")
                && Faction.of(level, target) != Faction.of(level, source);
    }

    static boolean blocksFriendlyFire(ServerLevel level, LivingEntity attacker, LivingEntity victim) {
        var tags = victim.getTags();
        if (!tags.contains("PVERecruitEnemy") && !tags.contains(RaidArtillery.HULL) && !RaidSpecialUnits.controlled(victim)
                && !tags.contains("SECAllianceAid")) return false;
        LivingEntity target = RaidArtillery.damageSide(level, victim);
        LivingEntity source = RaidArtillery.damageSide(level, attacker);
        if (target.getTeam() != null && source.getTeam() != null && target.getTeam().isAlliedTo(source.getTeam())) return true;
        if (!target.getTags().contains("PVEEnemy") || !source.getTags().contains("PVEEnemy")) return false;
        boolean civil = target.getPersistentData().getBoolean("SEC_CivilWar")
                && source.getPersistentData().getBoolean("SEC_CivilWar");
        return !civil || Faction.of(level, target) == Faction.of(level, source);
    }

    private static boolean eliteTarget(LivingEntity target) {
        return target.getTags().contains("PVEGate") || target.getTags().contains("PVESideGate");
    }

    static boolean enemy(LivingEntity entity) {
        var tags = entity.getTags();
        return entity.isAlive() && tags.contains("PVEEnemy") && tags.contains("PVERecruitEnemy")
                && !tags.contains("SECAllianceAid") && !tags.contains("SECAllianceCommander");
    }

    private static boolean elite(Mob mob) {
        return mob.getTags().contains("PVEWarbrandJuggernaut") || mob.getTags().contains("PVERare");
    }

    private static void updateHelmet(Mob mob) {
        var tags = mob.getTags();
        var data = mob.getPersistentData();
        var slot = net.minecraft.world.entity.EquipmentSlot.HEAD;
        if (tags.contains(CAPTAIN)) {
            if (data.contains("PVERaidOptionalHelmet") && mob.getItemBySlot(slot).isEmpty())
                mob.setItemSlot(slot, net.minecraft.world.item.ItemStack.of(data.getCompound("PVERaidOptionalHelmet")));
            data.remove("PVERaidOptionalHelmet");
            return;
        }
        if (elite(mob) || data.getBoolean("PVERaidHelmetRoll")) return;
        data.putBoolean("PVERaidHelmetRoll", true);
        var helmet = mob.getItemBySlot(slot);
        if ((mob.getUUID().hashCode() & 1) == 0 && !helmet.isEmpty()) {
            data.put("PVERaidOptionalHelmet", helmet.save(new net.minecraft.nbt.CompoundTag()));
            mob.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    private static boolean ranged(Mob mob) {
        var item = mob.getMainHandItem();
        return item.is(Items.BOW) || item.is(Items.CROSSBOW) || mob.getTags().contains("PVERanged")
                || mob.getTags().contains("PVEMage");
    }

    static void clear(ServerLevel level) {
        BATTLES.remove(level);
        DragonGuard.clear(level);
        RaidArtillery.clear(level);
        RaidSpecialUnits.clear(level);
    }
}
