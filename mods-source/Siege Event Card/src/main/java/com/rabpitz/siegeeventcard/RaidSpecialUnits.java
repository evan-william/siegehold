package com.rabpitz.siegeeventcard;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import virtuoel.pehkui.api.ScaleTypes;

import java.util.*;

final class RaidSpecialUnits {
    static final String BALLOON = "entity.siege_event_card.warbrand_balloon";
    static final String SHIP = "entity.siege_event_card.pirate_airship";
    static final String SHIP_ANCHORED = "entity.siege_event_card.pirate_airship_anchored";
    static final String WARD = "entity.siege_event_card.ward_protector";
    static final String BARD = "entity.siege_event_card.raid_bard";
    static final String EMPEROR = "PVEDynastyEmperor";
    private static final String KIND = "PVERaidSpecialKind";
    private static final String OWNER = "PVERaidSpecialOwner";
    private static final String BOMB = "PVEWarbrandBalloonBomb";
    private static final String AIR = "PVERaidSpecialAir";
    private static final String HORSE = "PVERaidEnhancedHorse";
    private static final int BOARDING_INTERVAL = 320;
    private static final int FLEET_DELAY = 1200;
    private static final double FLEET_HEIGHT = 14;
    private static final double FLEET_SPEED = .28;
    private static final int EMPEROR_SKILL_COOLDOWN = 600;
    private static final String[] PIRATE_UNITS = java.util.stream.IntStream.range(0, 18)
            .mapToObj(i -> "function rb:pve/waves/recruit_raid/pirate/summon/unit_" + (i < 10 ? "0" : "") + i)
            .toArray(String[]::new);
    private static final String ORBIT = "PVEEmperorOrbitRock";
    static final String EXTRA = "PVERaidExtraBudget";
    private static final TicketType<ChunkPos> SHIP_TRANSIT =
            TicketType.create("pve_airship_transit", Comparator.comparingLong(ChunkPos::toLong), 80);
    private static final MobEffect[] SONG = {MobEffects.DAMAGE_BOOST, MobEffects.REGENERATION,
            MobEffects.DAMAGE_RESISTANCE, MobEffects.ABSORPTION};
    private static final float[] MELODY = {.75F, 1F, 1.12F, .94F, .84F, 1.26F, 1.12F, .75F};
    private static final Map<ServerLevel, Battle> BATTLES = new WeakHashMap<>();
    private static Mob supplyCommander;

    private RaidSpecialUnits() {}

    private record Targets(int balloons, int catapults, int ballistae, int artillery, int support) {
        static Targets at(int cap) {
            return new Targets(Math.min(10, Math.max(2, (cap - 8) / 7)),
                    Math.min(6, Math.max(1, (cap + 4) / 20)),
                    Math.min(8, Math.max(1, (cap + 5) / 15)),
                    Math.min(8, Math.max(2, cap / 12)), Math.min(4, Math.max(1, cap / 25)));
        }
    }

    private static final class Battle {
        final Map<UUID, Mob> special = new HashMap<>();
        final Map<UUID, Bomb> bombs = new HashMap<>();
        final Set<UUID> initialized = new HashSet<>();
        final Deque<Supplies> supplies = new ArrayDeque<>();
    }

    private record Supplies(Mob commander, String kind, Vec3 fixed) {}
    private record Bomb(PrimedTnt tnt, Mob balloon, long expires) {}

    static boolean allied(LivingEntity unit) {
        return unit.getTags().contains("SECAllianceAid") || unit.getTags().contains("SECAllianceCommander");
    }

    static boolean controlled(LivingEntity unit) {
        return unit.getPersistentData().contains(KIND) || unit.getTags().contains(WarbrandSiege.ENGINEER)
                || unit.getTags().contains(RaidArtillery.CREW) || unit.getTags().contains(RaidArtillery.HULL);
    }

    static boolean sameSide(ServerLevel level, LivingEntity unit, LivingEntity other) {
        if (unit == other) return true;
        if (allied(unit)) return allied(other) || other instanceof ServerPlayer && !SpecialCardRuntime.isEnemy(other)
                || other.getTags().contains("PVEDefender")
                || other.getTeam() != null && "Defender".equals(other.getTeam().getName());
        if (!SpecialCardRuntime.isEnemy(other) || allied(other)) return false;
        return !unit.getPersistentData().getBoolean("SEC_CivilWar")
                || !other.getPersistentData().getBoolean("SEC_CivilWar")
                || SpecialCardRuntime.factionOf(level, unit) == SpecialCardRuntime.factionOf(level, other);
    }

    static boolean extraSupply() { return supplyCommander != null; }

    static boolean isShip(Entity entity) {
        return entity.getPersistentData().getString(KIND).equals("ship");
    }

    static void alignSupply(ServerLevel level, LivingEntity unit) {
        if (supplyCommander != null) {
            align(level, supplyCommander, unit);
            unit.addTag(EXTRA);
        }
    }

    private static void align(ServerLevel level, Mob commander, LivingEntity unit) {
        int faction = allied(commander) ? commander.getPersistentData().getInt("SECAllianceFaction")
                : SpecialCardRuntime.factionOf(level, commander);
        unit.getPersistentData().putInt("SEC_CivilFaction", faction);
        if (allied(commander)) {
            unit.removeTag("PVEEnemy");
            unit.removeTag("PVERecruitEnemy");
            unit.removeTag("PVECustomRecruitEnemy");
            unit.addTag("SECAllianceAid");
            unit.addTag("PVEDefender");
            unit.getPersistentData().putInt("SECAllianceFaction", faction);
        } else {
            unit.addTag("PVEEnemy");
            unit.addTag("PVERecruitEnemy");
            unit.getPersistentData().putBoolean("SEC_CivilWar", commander.getPersistentData().getBoolean("SEC_CivilWar"));
        }
        var board = level.getScoreboard();
        String teamName = allied(commander) ? "Defender" : "Attacker";
        var team = board.getPlayerTeam(teamName);
        if (team != null) board.addPlayerToTeam(unit.getScoreboardName(), team);
    }

    static void clear(ServerLevel level) {
        Battle battle = BATTLES.remove(level);
        if (battle == null) return;
        battle.bombs.values().forEach(bomb -> bomb.tnt.discard());
        battle.special.values().forEach(Entity::discard);
    }

    static void tick(ServerLevel level, boolean raid) {
        long now = level.getGameTime();
        Battle battle = BATTLES.get(level);
        if (battle == null && !raid) return;
        if (battle == null) {
            battle = new Battle();
            BATTLES.put(level, battle);
        }
        if (!raid) {
            battle.supplies.clear();
            battle.initialized.clear();
        }
        if (now % 20 == 0) {
            List<Entity> expired = null;
            List<Mob> dragonCommanders = null;
            List<Mob> pirateCommanders = new ArrayList<>();
            Mob dynastyLeader = null;
            Mob dynastyFallback = null;
            boolean emperorPresent = false;
            boolean dynastyRaid = raid && CardServer.score(level, "#RecruitRaidFaction", "PVE") == 2;
            for (Entity entity : level.getAllEntities()) {
                if (entity == null || entity.isRemoved()) continue;
                if (entity.getTags().contains(BOMB) && !battle.bombs.containsKey(entity.getUUID())
                        || entity.getTags().contains(ORBIT) && (!raid || entity.getPersistentData().getLong("Expires") <= now
                        || !entity.getPersistentData().hasUUID(OWNER)
                        || !(level.getEntity(entity.getPersistentData().getUUID(OWNER)) instanceof Mob master) || !master.isAlive())) {
                    if (expired == null) expired = new ArrayList<>();
                    expired.add(entity);
                }
                if (!(entity instanceof Mob mob) || !mob.isAlive()) continue;
                if (mob.getPersistentData().contains(KIND)) battle.special.putIfAbsent(mob.getUUID(), mob);
                if (dynastyRaid && mob.getTags().contains("PVEEnemy") && !allied(mob)) {
                    if (mob.getTags().contains(EMPEROR)) emperorPresent = true;
                    else if (mob.getTags().contains("PVEDynastyCommander")) dynastyLeader = mob;
                    else if (dynastyFallback == null && RaidTactics.enemy(mob)
                            && SpecialCardRuntime.factionOf(level, mob) == 2) dynastyFallback = mob;
                }
                if (!raid || !SpecialCardRuntime.isCommander(mob)) continue;
                if (mob.getTags().contains("PVEPirateCaptain")) pirateCommanders.add(mob);
                if (allied(mob) && mob.getPersistentData().getInt("SECAllianceFaction") == 6) {
                    if (dragonCommanders == null) dragonCommanders = new ArrayList<>();
                    dragonCommanders.add(mob);
                }
                if (!battle.initialized.add(mob.getUUID())) continue;
                int wave = CardServer.score(level, "#Wave", "PVE");
                var persistent = mob.getPersistentData();
                if (persistent.contains("PVERaidSupplyWave") && persistent.getInt("PVERaidSupplyWave") == wave) continue;
                persistent.putInt("PVERaidSupplyWave", wave);
                reinforce(level, battle, mob);
            }
            if (expired != null) expired.forEach(Entity::discard);
            if (dynastyRaid) ensureEmperor(level, battle, dynastyLeader == null ? dynastyFallback : dynastyLeader, emperorPresent);
            for (Mob commander : pirateCommanders) deployFleet(level, battle, commander, now);
            if (dragonCommanders != null) for (Mob commander : dragonCommanders) alliedDragon(level, battle, commander, now);
        }
        if (raid && now % 5 == 0 && !battle.supplies.isEmpty()) {
            Supplies next = battle.supplies.removeFirst();
            if (next.commander.isAlive()) deploy(level, battle, next);
        }
        List<Mob> boarders = null;
        for (var iterator = battle.special.values().iterator(); iterator.hasNext();) {
            Mob unit = iterator.next();
            if (!unit.isAlive() || level.getEntity(unit.getUUID()) != unit) { iterator.remove(); continue; }
            var data = unit.getPersistentData();
            String kind = data.getString(KIND);
            if (unit.getTags().contains(AIR)) unit.clearFire();
            Mob commander = data.hasUUID(OWNER) && level.getEntity(data.getUUID(OWNER)) instanceof Mob owner ? owner : null;
            if (kind.equals("ship")) {
                if (boarders == null) boarders = new ArrayList<>();
                updateShip(level, boarders, unit, commander, raid, now);
            } else if (!raid || kind.equals("balloon") && (commander == null || !commander.isAlive())) {
                if (kind.equals("balloon")) impact(level, unit.position(), 1);
                if (kind.equals("emperor") && unit.getVehicle() instanceof Horse horse) horse.discard();
                unit.discard();
            } else if (data.contains("LandingY")) {
                updateDescent(unit);
            } else if (kind.equals("balloon")) {
                updateBalloon(level, battle, unit, now);
            } else if (kind.equals("emperor")) {
                updateEmperor(level, unit, now);
            } else if (kind.equals("dragon") && (now + unit.getId()) % 20 == 0) {
                LivingEntity target = RaidTactics.target(level, unit, 75, 1);
                if (unit.getTarget() != target) unit.setTarget(target);
            } else if (kind.equals("bard")) {
                long beat = now + unit.getId();
                if (beat % 6 == 0) {
                    int index = (int) (beat / 6 % MELODY.length);
                    level.playSound(null, unit.blockPosition(), SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.RECORDS,
                            .95F, MELODY[index]);
                }
                if (beat % 30 == 0) song(level, unit);
                if (beat % 40 == 0 && commander != null && unit.distanceToSqr(commander) > 36)
                    unit.getNavigation().moveTo(commander, 1.02);
            } else if (kind.equals("ward") && (now + unit.getId()) % 12 == 0) {
                aura(level, unit, 15, ParticleTypes.WITCH);
            } else if (allied(unit) && (now + unit.getId()) % 20 == 0) {
                LivingEntity target = RaidTactics.target(level, unit, 48, 1);
                if (unit.getTarget() != target) unit.setTarget(target);
                if (target != null) unit.getNavigation().moveTo(target, 1.12);
            }
        }
        if (boarders != null) for (Mob unit : boarders) battle.special.put(unit.getUUID(), unit);
        for (var iterator = battle.bombs.values().iterator(); iterator.hasNext();) {
            Bomb bomb = iterator.next();
            if (!raid || !bomb.balloon.isAlive() || !bomb.tnt.isAlive()) {
                bomb.tnt.discard();
                iterator.remove();
            } else if (bomb.tnt.onGround() || now >= bomb.expires) {
                Vec3 center = bomb.tnt.position();
                impact(level, center, 1.4);
                for (var target : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(3.8, 3, 3.8),
                        victim -> balloonTarget(level, bomb.balloon, victim))) {
                    float damage = (float) (54 - Math.min(24, target.distanceToSqr(bomb.tnt) * 1.5D));
                    target.hurt(level.damageSources().explosion(bomb.tnt, bomb.balloon), damage);
                }
                bomb.tnt.discard();
                iterator.remove();
            }
        }
        if (!raid && battle.special.isEmpty() && battle.bombs.isEmpty()) BATTLES.remove(level);
    }

    private static void reinforce(ServerLevel level, Battle battle, Mob commander) {
        int faction = allied(commander) ? commander.getPersistentData().getInt("SECAllianceFaction")
                : SpecialCardRuntime.factionOf(level, commander);
        int cap = Math.max(1, CardServer.score(level, "#EnemyCap", "PVE"));
        Targets counts = Targets.at(cap);
        if (!allied(commander) && CardServer.score(level, "#SpawnQueueActive", "PVE") == 1) {
            int slots = CardServer.score(level, "#RecruitRaidCount", "PVE");
            int reserved = counts.support + (faction == 2 ? 1 : faction == 5 ? counts.support : 0);
            CardServer.setScore(level, "#RecruitRaidCount", "PVE", Math.max(0, slots - reserved));
        }
        if (faction == 1) {
            queue(battle, commander, "balloon", counts.balloons);
            queue(battle, commander, "catapult", counts.catapults);
            queue(battle, commander, "ballista", counts.ballistae);
        } else if (faction == 2) {
            if (allied(commander)) queue(battle, commander, "emperor", 1);
            queue(battle, commander, "hwacha", counts.artillery);
        } else if (faction == 4) {
            queue(battle, commander, "cannon", counts.artillery);
            commander.getPersistentData().putLong("PVERaidFleetAt", level.getGameTime() + FLEET_DELAY);
            commander.getPersistentData().putInt("PVERaidFleetRemaining", Math.min(5, Math.max(1, cap / 18)));
        } else if (faction == 5) {
            queue(battle, commander, "ward", counts.support);
        } else if (faction == 6 && allied(commander)) {
            queue(battle, commander, "tank", counts.support);
        }
        queue(battle, commander, "bard", counts.support);
    }

    private static void alliedDragon(ServerLevel level, Battle battle, Mob commander, long now) {
        var state = commander.getPersistentData();
        if (!state.contains("PVEAlliedDragonAt")) {
            state.putLong("PVEAlliedDragonAt", now + 1200);
            return;
        }
        if (state.getLong("PVEAlliedDragonAt") > now) return;
        state.putLong("PVEAlliedDragonAt", now + 1200);
        String element = commander.getTags().contains("PVEIceDragonMarshal") ? "ice"
                : commander.getTags().contains("PVELightningDragonMarshal") ? "lightning" : "fire";
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("iceandfire", element + "_dragon"));
        if (type == null || !(type.create(level) instanceof Mob dragon)) return;
        var nbt = new net.minecraft.nbt.CompoundTag();
        dragon.saveWithoutId(nbt);
        nbt.putInt("AgeTicks", 1200000);
        dragon.load(nbt);
        mark(level, commander, dragon, "dragon");
        dragon.addTag(EXTRA);
        dragon.addTag("PVEFlying");
        dragon.setCustomName(Component.literal("Allied Covenant " + element + " dragon"));
        dragon.setCustomNameVisible(true);
        if (dragon instanceof TamableAnimal pet) {
            var owner = commander.getPersistentData();
            if (owner.hasUUID("SECAllianceOwner")) {
                pet.setOwnerUUID(owner.getUUID("SECAllianceOwner"));
                pet.setTame(true);
            }
        }
        dragon.moveTo(commander.getX(), commander.getY() + 14, commander.getZ(), commander.getYRot(), 0);
        if (level.addFreshEntity(dragon)) battle.special.put(dragon.getUUID(), dragon);
    }

    private static void queue(Battle battle, Mob commander, String kind, int count) {
        for (int i = 0; i < count; i++) battle.supplies.addLast(new Supplies(commander, kind, null));
    }

    private static Vec3 allianceSpot(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) if (entity.getTags().contains("PVEAllianceSpot")) return entity.position();
        return null;
    }

    private static Vec3 anchor(ServerLevel level, Mob commander) {
        if (allied(commander)) {
            Vec3 point = allianceSpot(level);
            return point == null ? commander.position() : point;
        }
        int first = level.random.nextInt(3);
        for (int i = 0; i < 3; i++) {
            Vec3 point = SpecialCardRuntime.raidAnchor(level, String.valueOf((char) ('A' + (first + i) % 3)));
            if (point != null) return point;
        }
        return commander.position();
    }

    private static void ensureEmperor(ServerLevel level, Battle battle, Mob leader, boolean present) {
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (present) {
            CardServer.setScore(level, "#DynastyEmperorWave", "PVE", wave + 1);
            return;
        }
        if (leader == null || CardServer.score(level, "#DynastyEmperorWave", "PVE") == wave + 1) return;
        Mob emperor = ground(level, leader, "emperor", anchor(level, leader));
        if (emperor != null) {
            battle.special.put(emperor.getUUID(), emperor);
            CardServer.setScore(level, "#DynastyEmperorWave", "PVE", wave + 1);
        }
    }

    private static void deployFleet(ServerLevel level, Battle battle, Mob commander, long now) {
        var order = commander.getPersistentData();
        if (!order.contains("PVERaidFleetRemaining")) {
            boolean afloat = battle.special.values().stream().anyMatch(ship -> isShip(ship)
                    && ship.getPersistentData().hasUUID(OWNER) && ship.getPersistentData().getUUID(OWNER).equals(commander.getUUID()));
            if (afloat) {
                order.putInt("PVERaidFleetRemaining", 0);
                return;
            }
            order.putInt("PVERaidFleetRemaining", 1);
            order.putLong("PVERaidFleetAt", now + FLEET_DELAY);
        }
        int remaining = order.getInt("PVERaidFleetRemaining");
        if (remaining <= 0 || now < order.getLong("PVERaidFleetAt")) return;
        boolean ally = allied(commander);
        Vec3 gate = SpecialCardRuntime.raidAnchor(level, "B");
        Vec3 alliance = allianceSpot(level);
        if (gate == null || alliance == null) return;
        Vec3 start = ally ? alliance : gate;
        Vec3 destination = ally ? gate : alliance;
        double height = Math.min(level.getMaxBuildHeight() - 16, Math.max(start.y, destination.y) + FLEET_HEIGHT);
        Vec3 home = new Vec3(start.x, height, start.z);
        var chunk = new ChunkPos(BlockPos.containing(home));
        level.getChunkSource().addRegionTicket(SHIP_TRANSIT, chunk, 1, chunk);
        if (!level.hasChunkAt(BlockPos.containing(home))) return;
        Mob ship = air(level, battle, commander, "ship", SHIP, home, 360);
        if (ship == null) return;
        var data = ship.getPersistentData();
        write(data, "Home", home);
        write(data, "Dock", destination);
        data.putLong("Next", now + 20);
        order.putInt("PVERaidFleetRemaining", remaining - 1);
        order.putLong("PVERaidFleetAt", now + 60);
        if (!order.getBoolean("PVERaidFleetArrivalAnnounced")) {
            order.putBoolean("PVERaidFleetArrivalAnnounced", true);
            fleetNotice(level, ship, false);
        }
    }

    private static void deploy(ServerLevel level, Battle battle, Supplies supply) {
        Mob commander = supply.commander;
        String kind = supply.kind;
        Vec3 point = supply.fixed == null ? anchor(level, commander) : supply.fixed;
        if (kind.equals("ballista") || kind.equals("catapult") || kind.equals("hwacha") || kind.equals("cannon")) {
            supplyCommander = commander;
            try {
                if (kind.equals("ballista") || kind.equals("catapult")) {
                    WarbrandSiege.spawn(level.getServer().createCommandSourceStack().withLevel(level).withPosition(point),
                            kind.equals("ballista"));
                } else {
                    boolean isolated = allied(commander) && ReputationRuntime.isolateAllianceSpawnMarkers(level, point);
                    CardServer.setScore(level, "#RaidSupplyExtra", "PVE", 1);
                    try {
                        CardServer.run(level, point.x, point.y, point.z,
                                "function rb:pve/waves/recruit_raid/siege/spawn_" + (kind.equals("cannon") ? "pirate_cannon" : "dynasty_hwacha"));
                    } finally {
                        CardServer.setScore(level, "#RaidSupplyExtra", "PVE", 0);
                        if (isolated) ReputationRuntime.restoreAllianceSpawnMarkers(level, point);
                    }
                }
            } finally { supplyCommander = null; }
            return;
        }
        if (kind.equals("balloon")) {
            air(level, battle, commander, "balloon", BALLOON,
                    point.add(level.random.nextDouble() * 8 - 4, 12, level.random.nextDouble() * 8 - 4), 180);
        } else {
            if (!troopRoom(level, commander)) {
                battle.supplies.addLast(supply);
                return;
            }
            Mob unit = ground(level, commander, kind, point);
            if (unit != null) battle.special.put(unit.getUUID(), unit);
        }
    }

    private static boolean troopRoom(ServerLevel level, Mob commander) {
        return troopSlots(level, commander, 1) > 0;
    }

    private static int troopSlots(ServerLevel level, Mob commander, int requested) {
        int limit = Math.max(1, CardServer.score(level, "#EnemyCap", "PVE"));
        int count = 0;
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive() || living.getTags().contains(AIR)
                    || living.getTags().contains(WarbrandSiege.ENGINEER) || living.getTags().contains(RaidArtillery.CREW)
                    || living.getTags().contains(RaidArtillery.HULL)) continue;
            if (allied(commander) ? allied(living) : living.getTags().contains("PVEEnemy") && !allied(living)) {
                if (++count >= limit) return 0;
            }
        }
        return Math.min(requested, limit - count);
    }

    private static Mob air(ServerLevel level, Battle battle, Mob commander, String kind, String name, Vec3 at, int health) {
        var unit = EntityType.PHANTOM.create(level);
        if (unit == null) return null;
        mark(level, commander, unit, kind);
        unit.addTag(AIR);
        unit.addTag(EXTRA);
        unit.removeTag("PVERecruitEnemy");
        unit.addTag("PVEFlying");
        unit.setNoAi(true);
        unit.setNoGravity(true);
        unit.setSilent(true);
        unit.noPhysics = true;
        unit.setPhantomSize(kind.equals("ship") ? 7 : 3);
        unit.setCustomName(Component.translatable(name));
        unit.moveTo(at.x, at.y, at.z, 0, 0);
        health(unit, health);
        if (!level.addFreshEntity(unit)) return null;
        battle.special.put(unit.getUUID(), unit);
        return unit;
    }

    private static void mark(ServerLevel level, Mob commander, Mob unit, String kind) {
        align(level, commander, unit);
        unit.getPersistentData().putString(KIND, kind);
        unit.getPersistentData().putUUID(OWNER, commander.getUUID());
        unit.setPersistenceRequired();
        unit.setCanPickUpLoot(false);
    }

    private static boolean balloonTarget(ServerLevel level, Mob balloon, LivingEntity victim) {
        return allied(balloon) ? RaidTactics.hostile(level, balloon, victim)
                : victim instanceof ServerPlayer player && player.isAlive() && !player.isCreative()
                && !player.isSpectator() && !sameSide(level, balloon, player);
    }

    private static void updateBalloon(ServerLevel level, Battle battle, Mob balloon, long now) {
        var data = balloon.getPersistentData();
        LivingEntity target = data.hasUUID("Aim") && level.getEntity(data.getUUID("Aim")) instanceof LivingEntity aim
                && balloonTarget(level, balloon, aim) ? aim : null;
        if (target == null && (now + balloon.getId()) % 15 == 0) {
            var choices = level.getEntitiesOfClass(LivingEntity.class, balloon.getBoundingBox().inflate(124, 64, 124),
                    candidate -> balloonTarget(level, balloon, candidate));
            if (!choices.isEmpty()) {
                target = choices.get(level.random.nextInt(choices.size()));
                data.putUUID("Aim", target.getUUID());
            }
        }
        if (target == null) { balloon.setDeltaMovement(Vec3.ZERO); return; }
        double altitude = Math.min(level.getMaxBuildHeight() - 8, target.getY() + 9.0D);
        Vec3 follow = new Vec3(target.getX(), altitude, target.getZ());
        var tether = balloon.getPersistentData();
        if (tether.getLong("PVESkyhookUntil") > now) {
            Vec3 hook = Vec3.atBottomCenterOf(BlockPos.of(tether.getLong("PVESkyhookOrigin"))).add(0, 5.5, 0);
            fly(level, balloon, hook, .28);
            return;
        }
        fly(level, balloon, follow, .065);
        Vec3 delta = target.position().subtract(balloon.position());
        if (delta.horizontalDistanceSqr() > 36 || delta.y > -2 || now < data.getLong("Next")) return;
        data.putLong("Next", now + 100);
        level.playSound(null, balloon.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 2.6F, .62F);
        Vec3 spot = target.position();
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            level.sendParticles(ParticleTypes.FLAME, spot.x + 3.1 * Math.cos(angle), spot.y + .15,
                    spot.z + 3.1 * Math.sin(angle), 1, 0, 0, 0, 0);
        }
        int batch = Math.min(6, Math.max(3, CardServer.score(level, "#EnemyCap", "PVE") / 12 + 2));
        for (int i = 0; i < batch && battle.bombs.size() < 84; i++) {
            Vec3 from = balloon.position().add(level.random.nextDouble() * 2 - 1, -.7, level.random.nextDouble() * 2 - 1);
            PrimedTnt charge = new PrimedTnt(level, from.x, from.y, from.z, balloon);
            charge.setFuse(1000);
            charge.addTag(BOMB);
            charge.setDeltaMovement(spot.subtract(from).multiply(.08, 0, .08).add(0, -.36 - i * .055, 0));
            if (level.addFreshEntity(charge)) battle.bombs.put(charge.getUUID(), new Bomb(charge, balloon, now + 37 + i));
        }
    }

    private static void updateShip(ServerLevel level, List<Mob> boarders, Mob ship, Mob commander, boolean raid, long now) {
        var data = ship.getPersistentData();
        Vec3 home = read(data, "Home"), dock = read(data, "Dock");
        boolean retreat = !raid || commander != null && !commander.isAlive() || data.getBoolean("RetreatOrdered") || data.getBoolean("Retreat");
        if (!retreat && allied(ship) && (now + ship.getId()) % 40 == 0) {
            Vec3 updated = SpecialCardRuntime.raidAnchor(level, "B");
            if (updated != null && updated.distanceToSqr(dock) > 4) {
                dock = updated;
                write(data, "Dock", dock);
            }
        }
        if (retreat) {
            if (!data.getBoolean("Retreat")) {
                data.putBoolean("Retreat", true);
                UUID owner = data.hasUUID(OWNER) ? data.getUUID(OWNER) : ship.getUUID();
                boolean announced = false;
                for (Entity entity : level.getAllEntities()) {
                    if (!isShip(entity)) continue;
                    var shipData = entity.getPersistentData();
                    if (shipData.hasUUID(OWNER) && owner.equals(shipData.getUUID(OWNER))) {
                        announced |= shipData.getBoolean("RetreatAnnounced");
                        shipData.putBoolean("RetreatAnnounced", true);
                    }
                }
                if (!announced) fleetNotice(level, ship, true);
            }
            setShipName(ship, SHIP);
            fly(level, ship, home, FLEET_SPEED);
            if (ship.position().distanceToSqr(home) < 5) ship.discard();
            return;
        }
        Vec3 above = new Vec3(dock.x, Math.min(home.y, dock.y + FLEET_HEIGHT), dock.z);
        if (ship.position().distanceToSqr(above) > 3) {
            setShipName(ship, SHIP);
            fly(level, ship, above, FLEET_SPEED);
            return;
        }
        ship.setDeltaMovement(Vec3.ZERO);
        if (setShipName(ship, SHIP_ANCHORED)) {
            level.playSound(null, BlockPos.containing(dock), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 5, .65F);
        }
        if (commander == null || now < data.getLong("Next")) return;
        data.putLong("Next", now + BOARDING_INTERVAL);
        int slots = troopSlots(level, commander, 2);
        int index = data.getInt("Drops");
        int before = boarders.size();
        for (int i = 0; i < slots; i++) {
            int roll = level.random.nextInt(20);
            int kind = roll < 16 ? roll : 16 + level.random.nextInt(2);
            Vec3 landing = dock.add(index % 3 - 1, .1, index / 3 % 3 - 1);
            var unit = spawnPirateBoarder(level, commander, kind, new Vec3(landing.x, ship.getY() - 5.0, landing.z), landing.y);
            if (unit != null) {
                boarders.add(unit);
                level.sendParticles(ParticleTypes.CLOUD, unit.getX(), unit.getY(), unit.getZ(), 10, .28, .2, .28, .035);
            }
            index++;
        }
        data.putInt("Drops", index);
        if (boarders.size() > before) {
            level.playSound(null, BlockPos.containing(dock), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 2, .87F);
        }
    }

    private static Mob spawnPirateBoarder(ServerLevel level, Mob commander, int kind, Vec3 origin, double landingY) {
        AABB spot = new AABB(origin, origin).inflate(1.5);
        var existing = level.getEntitiesOfClass(Mob.class, spot, mob -> mob.getTags().contains("PVEPirateRecruit"));
        CardServer.run(level, origin.x, origin.y, origin.z, PIRATE_UNITS[kind]);
        for (Mob unit : level.getEntitiesOfClass(Mob.class, spot, mob -> mob.getTags().contains("PVEPirateRecruit"))) {
            if (existing.contains(unit)) continue;
            mark(level, commander, unit, "boarder");
            unit.getPersistentData().putDouble("LandingY", landingY);
            unit.setNoGravity(true);
            unit.setNoAi(true);
            return unit;
        }
        return null;
    }

    private static void updateDescent(Mob unit) {
        var tag = unit.getPersistentData();
        double floor = tag.getDouble("LandingY");
        double next = Math.max(floor, unit.getY() - .8);
        unit.setPos(unit.getX(), next, unit.getZ());
        unit.resetFallDistance();
        if (next <= floor || unit.onGround()) {
            tag.remove("LandingY");
            unit.setNoGravity(false);
            unit.setNoAi(false);
        }
    }

    static void pirateCommanderDeath(ServerLevel level, LivingEntity commander) {
        if (!commander.getTags().contains("PVEPirateCaptain")) return;
        Battle battle = BATTLES.get(level);
        if (battle == null) return;
        for (Mob ship : battle.special.values()) {
            var data = ship.getPersistentData();
            if (isShip(ship) && data.hasUUID(OWNER) && commander.getUUID().equals(data.getUUID(OWNER)))
                data.putBoolean("RetreatOrdered", true);
        }
    }

    private static void fleetNotice(ServerLevel level, Mob ship, boolean retreat) {
        boolean ally = allied(ship);
        String headline = retreat ? (ally ? "ALLIANCE ARMADA WITHDRAWS" : "ARMADA RETREAT")
                : ally ? "ALLIANCE ARMADA ARRIVING" : "PIRATE ARMADA ARRIVING";
        String subtitle = retreat ? "Pirate ships fade into the fog"
                : ally ? "Support ships are sailing toward Spawn B" : "Warships are sailing toward the Alliance Spot";
        for (ServerPlayer player : level.players()) {
            var color = ally ? ChatFormatting.GREEN : ChatFormatting.DARK_AQUA;
            player.sendSystemMessage(Component.literal("[" + headline + "] ").withStyle(color, ChatFormatting.BOLD)
                    .append(Component.literal(subtitle).withStyle(ChatFormatting.AQUA)));
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(10, 75, 25));
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(
                    Component.literal(subtitle).withStyle(ChatFormatting.AQUA)));
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(
                    Component.literal(headline).withStyle(color, ChatFormatting.BOLD)));
            player.playNotifySound(SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 1.8F, retreat ? .38F : .52F);
            player.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.2F, retreat ? .56F : .85F);
        }
    }

    private static boolean setShipName(Mob ship, String key) {
        if (ship.getCustomName() != null && ship.getCustomName().getContents()
                instanceof net.minecraft.network.chat.contents.TranslatableContents type && type.getKey().equals(key)) return false;
        ship.setCustomName(Component.translatable(key));
        return true;
    }

    private static void fly(ServerLevel level, Mob craft, Vec3 goal, double speed) {
        Vec3 delta = goal.subtract(craft.position());
        Vec3 step = delta.normalize().scale(Math.min(delta.length(), speed));
        if (!level.hasChunkAt(BlockPos.containing(craft.position().add(step)))) {
            if (isShip(craft)) {
                ChunkPos chunk = new ChunkPos(BlockPos.containing(craft.position().add(step)));
                level.getChunkSource().addRegionTicket(SHIP_TRANSIT, chunk, 1, chunk);
            }
            craft.setDeltaMovement(Vec3.ZERO);
            return;
        }
        craft.noPhysics = true;
        craft.clearFire();
        craft.setDeltaMovement(Vec3.ZERO);
        craft.setPos(craft.position().add(step));
        if (step.horizontalDistanceSqr() > .002) {
            float yaw = (float) Math.toDegrees(Math.atan2(-step.x, step.z));
            craft.setYRot(yaw);
            craft.setYBodyRot(yaw);
        }
    }

    private static Mob ground(ServerLevel level, Mob commander, String kind, Vec3 at) {
        String type = switch (kind) {
            case "tank", "emperor" -> "recruit_shieldman";
            default -> "recruit";
        };
        EntityType<?> registered = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("recruits", type));
        if (registered == null || !(registered.create(level) instanceof Mob unit)) return null;
        mark(level, commander, unit, kind);
        unit.moveTo(at.x, at.y, at.z, commander.getYRot(), 0);
        if (unit instanceof com.talhanation.recruits.entities.AbstractRecruitEntity recruit) {
            recruit.setHunger(100);
            recruit.setListen(false);
            recruit.setAggroState(1);
        }
        switch (kind) {
            case "bard" -> {
                unit.setCustomName(Component.translatable(BARD).withStyle(ChatFormatting.GOLD));
                health(unit, 48);
                gear(unit, EquipmentSlot.MAINHAND, new ItemStack(Items.GOAT_HORN));
            }
            case "ward" -> {
                unit.setCustomName(Component.translatable(WARD).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
                health(unit, 96);
                unit.setGlowingTag(true);
                gear(unit, EquipmentSlot.OFFHAND, new ItemStack(Items.AMETHYST_SHARD));
            }
            case "tank" -> {
                DragonGuard.equip(level, unit);
                health(unit, 110);
                scale(unit, 250F / 180F);
            }
            case "emperor" -> setupEmperor(level, unit);
            default -> throw new IllegalArgumentException("Unknown raid support: " + kind);
        }
        unit.setCustomNameVisible(unit.hasCustomName());
        if (!level.addFreshEntity(unit)) return null;
        if (kind.equals("emperor")) mountEmperor(level, unit);
        return unit;
    }

    private static void setupEmperor(ServerLevel level, Mob emperor) {
        emperor.addTag(EMPEROR);
        emperor.setCustomName(Component.literal("Dynasty Emperor").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        emperor.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.36);
        emperor.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(18);
        health(emperor, 100);
        gear(emperor, EquipmentSlot.MAINHAND, item(Items.IRON_SWORD, "magistuarmory:diamond_chivalrylance"));
        gear(emperor, EquipmentSlot.OFFHAND, item(Items.SHIELD, "magistuarmory:diamond_pavese"));
        gear(emperor, EquipmentSlot.HEAD, item(Items.NETHERITE_HELMET, "samurai_dynasty:netherite_samurai_helmet", "samurai_dynasty:diamond_samurai_helmet"));
        gear(emperor, EquipmentSlot.CHEST, item(Items.NETHERITE_CHESTPLATE, "samurai_dynasty:netherite_samurai_chestplate", "samurai_dynasty:diamond_samurai_chestplate"));
        gear(emperor, EquipmentSlot.LEGS, item(Items.NETHERITE_LEGGINGS, "samurai_dynasty:netherite_samurai_leggings", "samurai_dynasty:diamond_samurai_leggings"));
        gear(emperor, EquipmentSlot.FEET, item(Items.NETHERITE_BOOTS, "samurai_dynasty:netherite_samurai_boots", "samurai_dynasty:diamond_samurai_boots"));
        for (MobEffect effect : List.of(MobEffects.MOVEMENT_SPEED, MobEffects.DAMAGE_RESISTANCE, MobEffects.DAMAGE_BOOST))
            emperor.addEffect(new MobEffectInstance(effect, -1, 1, false, false, true));
        scale(emperor, 1.35F);
        emperor.getPersistentData().putLong("Next", level.getGameTime() + 60);
    }

    private static void mountEmperor(ServerLevel level, Mob emperor) {
        Horse horse = EntityType.HORSE.create(level);
        if (horse == null) return;
        horse.moveTo(emperor.getX(), emperor.getY(), emperor.getZ(), emperor.getYRot(), 0);
        horse.setCustomName(Component.literal("Emperor Horse"));
        horse.setCustomNameVisible(true);
        horse.setPersistenceRequired();
        horse.setTamed(true);
        horse.equipSaddle(null);
        horse.getSlot(401).set(new ItemStack(Items.DIAMOND_HORSE_ARMOR));
        horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.38);
        health(horse, emperor.getMaxHealth() * 10);
        scale(horse, 1.45F);
        horse.getPersistentData().putBoolean(HORSE, true);
        if (!level.addFreshEntity(horse) || !emperor.startRiding(horse, true)) horse.discard();
    }

    static void mountArmor(LivingEntity unit) {
        if (!(unit.getVehicle() instanceof Horse horse) || !RaidTactics.enemy(unit)
                || horse.getPersistentData().getBoolean(HORSE)) return;
        boolean commander = SpecialCardRuntime.isCommander(unit);
        boolean officer = RaidTactics.officer(unit);
        var armor = commander ? Items.DIAMOND_HORSE_ARMOR : officer ? Items.GOLDEN_HORSE_ARMOR : Items.IRON_HORSE_ARMOR;
        horse.getSlot(401).set(new ItemStack(armor));
        health(horse, horse.getMaxHealth() * (commander ? 3.2 : officer ? 2.6 : 2));
        horse.getPersistentData().putBoolean(HORSE, true);
    }

    private static void updateEmperor(ServerLevel level, Mob unit, long now) {
        var data = unit.getPersistentData();
        if (!(unit.getVehicle() instanceof Horse) && !data.getBoolean("OnFoot")) {
            gear(unit, EquipmentSlot.MAINHAND, item(Items.NETHERITE_SWORD, "samurai_dynasty:katana_netherite", "samurai_dynasty:katana"));
            data.putBoolean("OnFoot", true);
        }
        if (data.getLong("OrbitUntil") > now) orbit(level, unit, now);
        if (data.getLong("ChargeUntil") > now) {
            Vec3 direction = read(data, "Charge");
            Entity driver = unit.getVehicle() instanceof Horse horse ? horse : unit;
            var start = driver.position();
            var end = start.add(direction.scale(driver == unit ? .65 : 1.18));
            if (level.hasChunkAt(BlockPos.containing(end))
                    && level.noCollision(driver, driver.getBoundingBox().move(end.subtract(start)))) {
                driver.teleportTo(end.x, end.y, end.z);
                if (now % 2 == 0) chargeArc(level, end, direction, driver != unit);
                for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(2, 1.8, 2),
                        victim -> RaidTactics.hostile(level, unit, victim))) {
                    if (enemy.getPersistentData().getLong("PVEEmperorLastCharge") == data.getLong("ChargeUntil")) continue;
                    enemy.getPersistentData().putLong("PVEEmperorLastCharge", data.getLong("ChargeUntil"));
                    enemy.hurt(level.damageSources().mobAttack(unit), driver == unit ? 42 : 66);
                    impact(level, enemy.position(), .7);
                }
            } else data.remove("ChargeUntil");
        }
        if ((now + unit.getId()) % 10 != 0) return;
        LivingEntity target = RaidTactics.target(level, unit, 42, 1);
        if (target == null) return;
        if (unit.getTarget() != target) unit.setTarget(target);
        if (unit.getVehicle() instanceof Horse horse) horse.getNavigation().moveTo(target, 1.2);
        if (now < data.getLong("Next") || unit.distanceToSqr(target) > 22 * 22) return;
        int stage = data.getInt("Skill");
        data.putInt("Skill", (stage + 1) % 3);
        data.putLong("Next", now + EMPEROR_SKILL_COOLDOWN);
        String skill = stage == 0 ? unit.isPassenger() ? "Imperial Charge" : "Imperial Breaker"
                : stage == 2 ? "Jade Tempest" : "Shogun's Flash";
        announce(level, unit, skill);
        if (stage == 2) {
            data.putLong("OrbitUntil", now + 100);
            data.putInt("Rocks", 8);
            prepareOrbit(level, unit, now);
        } else if (stage == 0 && !unit.isPassenger()) {
            Vec3 point = unit.position();
            Vec3 forward = target.position().subtract(point).multiply(1, 0, 1).normalize();
            chargeArc(level, point, forward, true);
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(5, 2, 5),
                    candidate -> RaidTactics.hostile(level, unit, candidate)
                            && candidate.position().subtract(point).multiply(1, 0, 1).dot(forward) >= 0)) {
                victim.hurt(level.damageSources().mobAttack(unit), 58);
                victim.knockback(1.15, point.x - victim.getX(), point.z - victim.getZ());
            }
            impact(level, point.add(forward.scale(2.5)), 1.1);
            unit.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        } else {
            Vec3 delta = target.position().subtract(unit.position()).multiply(1, 0, 1);
            write(data, "Charge", delta.normalize());
            data.putLong("ChargeUntil", now + (stage == 0 && unit.isPassenger() ? 13 : 8));
            unit.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        }
    }

    private static void chargeArc(ServerLevel level, Vec3 center, Vec3 direction, boolean flame) {
        Vec3 right = new Vec3(-direction.z, 0, direction.x);
        for (int i = -4; i <= 4; i++) {
            double angle = i * .225;
            Vec3 at = center.add(direction.scale(Math.cos(angle) * 2.35))
                    .add(right.scale(Math.sin(angle) * 3.1)).add(0, .7 + .15 * Math.abs(i), 0);
            level.sendParticles(flame ? ParticleTypes.FLAME : ParticleTypes.CRIT, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    private static void prepareOrbit(ServerLevel level, Mob emperor, long now) {
        var data = emperor.getPersistentData();
        for (int i = 0; i < 8; i++) {
            var block = EntityType.BLOCK_DISPLAY.create(level);
            if (block == null) continue;
            var state = level.getBlockState(emperor.blockPosition().offset(i % 3 - 1, -1, i / 3 - 1));
            if (state.isAir()) state = Blocks.STONE.defaultBlockState();
            var nbt = new net.minecraft.nbt.CompoundTag();
            nbt.put("block_state", net.minecraft.nbt.NbtUtils.writeBlockState(state));
            nbt.putInt("teleport_duration", 4);
            block.load(nbt);
            block.addTag(ORBIT);
            block.getPersistentData().putUUID(OWNER, emperor.getUUID());
            block.getPersistentData().putLong("Expires", now + 110);
            var point = emperor.position().add(0, 2.4, 0);
            block.setPos(point);
            if (level.addFreshEntity(block)) data.putUUID("OrbitRock" + i, block.getUUID());
        }
    }

    private static void orbit(ServerLevel level, Mob unit, long now) {
        var data = unit.getPersistentData();
        int pieces = data.getInt("Rocks");
        if (pieces <= 0 || now % 4 != 0) return;
        var floor = level.getBlockState(unit.blockPosition().below());
        if (floor.isAir()) floor = Blocks.STONE.defaultBlockState();
        var dust = new BlockParticleOption(ParticleTypes.BLOCK, floor);
        for (int i = 0; i < pieces; i++) {
            double a = now * .23 + Math.PI * 2 * i / pieces;
            if (data.hasUUID("OrbitRock" + i) && level.getEntity(data.getUUID("OrbitRock" + i)) instanceof Display rock)
                rock.setPos(unit.getX() + 2.4 * Math.cos(a), unit.getY() + 2.35 + .4 * Math.sin(2 * a),
                        unit.getZ() + 2.4 * Math.sin(a));
            level.sendParticles(dust, unit.getX() + 2.4 * Math.cos(a), unit.getY() + 2.35 + .4 * Math.sin(2 * a),
                    unit.getZ() + 2.4 * Math.sin(a), 4, .16, .16, .16, .015);
        }
        if (now % 12 != 0) return;
        LivingEntity target = RaidTactics.target(level, unit, 10, 1);
        if (target == null) return;
        Vec3 from = unit.position().add(0, 2.2, 0), to = target.getEyePosition();
        if (level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, unit)).getType() != HitResult.Type.MISS) return;
        data.putInt("Rocks", pieces - 1);
        String thrown = "OrbitRock" + (pieces - 1);
        if (data.hasUUID(thrown) && level.getEntity(data.getUUID(thrown)) instanceof Display rock) {
            rock.setPos(to);
            rock.getPersistentData().putLong("Expires", now + 8);
        }
        for (int i = 1; i <= 8; i++) {
            Vec3 location = from.lerp(to, i / 8D);
            level.sendParticles(dust, location.x, location.y, location.z, 6, .22, .20, .22, .025);
        }
        target.hurt(level.damageSources().mobAttack(unit), 47);
        impact(level, target.position(), .7);
    }

    private static void announce(ServerLevel level, Mob unit, String skill) {
        var key = new ResourceLocation("war_horns", "dwellers");
        var horn = ForgeRegistries.SOUND_EVENTS.getValue(key);
        level.playSound(null, unit.blockPosition(), horn == null ? SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(6).value() : horn,
                SoundSource.HOSTILE, 3.7F, .85F);
        for (ServerPlayer player : level.players()) if (player.distanceToSqr(unit) < 72 * 72)
            player.displayClientMessage(Component.literal("DYNASTY EMPEROR  /  " + skill).withStyle(ChatFormatting.GOLD), true);
        aura(level, unit, 3, ParticleTypes.END_ROD);
    }

    static boolean parry(ServerLevel level, LivingEntity unit, DamageSource source) {
        if (!unit.getTags().contains(EMPEROR) || source.getEntity() == null || source.getEntity() == unit
                || unit.getRandom().nextFloat() >= (source.getDirectEntity() instanceof Projectile ? .30 : .15)) return false;
        Vec3 toward = source.getEntity().position().subtract(unit.position()).multiply(1, 0, 1).normalize();
        if (unit.getLookAngle().multiply(1, 0, 1).normalize().dot(toward) < .35) return false;
        level.playSound(null, unit.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.9F, 1.25F);
        level.sendParticles(ParticleTypes.CRIT, unit.getX(), unit.getY() + 1.4, unit.getZ(), 14, .35, .35, .35, .08);
        if (source.getDirectEntity() instanceof Projectile shot) shot.discard();
        return true;
    }

    static boolean rejectsDamage(LivingEntity target, DamageSource source) {
        if (!target.getPersistentData().getString(KIND).equals("balloon")) return false;
        return !(source.getDirectEntity() instanceof Projectile) && !magic(source)
                && !source.is(DamageTypes.GENERIC_KILL);
    }

    static boolean magic(DamageSource source) {
        return source instanceof io.redspace.ironsspellbooks.damage.SpellDamageSource
                || source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)
                || CardEvents.isMagic(CardEvents.damageSignature(source));
    }

    static boolean ward(ServerLevel level, LivingEntity target, DamageSource source) {
        if (!magic(source) || !(source.getEntity() instanceof LivingEntity attacker)) return false;
        Battle battle = BATTLES.get(level);
        if (battle == null) return false;
        for (Mob ward : battle.special.values()) {
            if (!ward.isAlive() || level.getEntity(ward.getUUID()) != ward || !ward.getPersistentData().getString(KIND).equals("ward")) continue;
            Vec3 offset = target.position().subtract(ward.position());
            if (offset.horizontalDistanceSqr() <= 225 && Math.abs(offset.y) <= 10
                    && sameSide(level, ward, target) && !sameSide(level, ward, attacker)) return true;
        }
        return false;
    }

    private static void song(ServerLevel level, Mob bard) {
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, bard.getBoundingBox().inflate(8, 4, 8),
                unit -> unit.isAlive() && unit.distanceToSqr(bard) <= 64 && sameSide(level, bard, unit))) {
            for (MobEffect effect : SONG) {
                var current = target.getEffect(effect);
                if (current == null || current.getAmplifier() == 0 && current.getDuration() < 35
                        && effect != MobEffects.ABSORPTION)
                    target.addEffect(new MobEffectInstance(effect, effect == MobEffects.ABSORPTION ? 100 : 65, 0, false, false, true));
            }
        }
        level.sendParticles(ParticleTypes.NOTE, bard.getX(), bard.getY() + 1.9, bard.getZ(), 4, .45, .25, .45, .05);
    }

    private static void aura(ServerLevel level, Mob unit, double radius, net.minecraft.core.particles.SimpleParticleType particle) {
        for (int i = 0; i < 18; i++) {
            double angle = i * Math.PI / 9 + level.getGameTime() * .015;
            level.sendParticles(particle, unit.getX() + radius * Math.cos(angle), unit.getY() + .25,
                    unit.getZ() + radius * Math.sin(angle), 1, 0, 0, 0, 0);
        }
    }

    private static void impact(ServerLevel level, Vec3 point, double intensity) {
        level.sendParticles(ParticleTypes.EXPLOSION, point.x, point.y, point.z, 5, intensity, .45, intensity, .035);
        level.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 15, intensity, .45, intensity, .055);
        level.playSound(null, BlockPos.containing(point), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.6F, .7F);
    }

    private static ItemStack item(net.minecraft.world.item.Item fallback, String... ids) {
        for (String id : ids) {
            var found = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
            if (found != null && found != Items.AIR) return new ItemStack(found);
        }
        return new ItemStack(fallback);
    }

    private static void gear(Mob unit, EquipmentSlot slot, ItemStack item) {
        unit.setItemSlot(slot, item);
        unit.setDropChance(slot, 0);
    }

    private static void health(LivingEntity unit, double hp) {
        unit.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);
        unit.setHealth(unit.getMaxHealth());
    }

    private static void scale(Entity unit, float value) {
        if (!ModList.get().isLoaded("pehkui")) return;
        var data = ScaleTypes.BASE.getScaleData(unit);
        data.setScaleTickDelay(0);
        data.setScale(value);
        data.setTargetScale(value);
        unit.refreshDimensions();
    }

    private static void write(net.minecraft.nbt.CompoundTag tag, String name, Vec3 at) {
        tag.putDouble(name + "X", at.x);
        tag.putDouble(name + "Y", at.y);
        tag.putDouble(name + "Z", at.z);
    }

    private static Vec3 read(net.minecraft.nbt.CompoundTag tag, String name) {
        return new Vec3(tag.getDouble(name + "X"), tag.getDouble(name + "Y"), tag.getDouble(name + "Z"));
    }

    static int audit(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        Battle battle = BATTLES.computeIfAbsent(level, ignored -> new Battle());
        List<Entity> temporary = new ArrayList<>();
        Vec3 at = Vec3.atCenterOf(level.getSharedSpawnPos()).add(0, 24, 0);
        try {
            var low = Targets.at(20);
            var high = Targets.at(50);
            require(low.balloons == 2 && low.catapults == 1 && low.ballistae == 1 && low.artillery == 2, "cap 20");
            require(high.balloons == 6 && high.catapults == 2 && high.ballistae == 3
                    && high.artillery == 4 && high.support > low.support, "cap 50");
            var hostile = EntityType.ZOMBIE.create(level);
            var friendly = EntityType.ZOMBIE.create(level);
            var attacker = EntityType.ZOMBIE.create(level);
            var receiver = EntityType.PIG.create(level);
            require(hostile != null && friendly != null && attacker != null && receiver != null, "probe entities");
            for (Mob unit : List.<Mob>of(hostile, friendly, attacker, receiver)) {
                temporary.add(unit);
                unit.setNoAi(true);
                unit.moveTo(at.x, at.y, at.z, 0, 0);
                require(level.addFreshEntity(unit), "probe spawn");
            }
            hostile.addTag("PVEEnemy");
            hostile.getPersistentData().putInt("SEC_CivilFaction", 2);
            attacker.addTag("PVEEnemy");
            friendly.addTag("SECAllianceAid");
            friendly.getPersistentData().putInt("SECAllianceFaction", 5);
            receiver.addTag("PVEDefender");
            require(RaidTactics.hostile(level, friendly, attacker) && !RaidTactics.hostile(level, friendly, receiver),
                    "ally target selection");
            Mob ward = ground(level, friendly, "ward", at.add(0, 0, 3));
            require(ward != null, "ward spawn");
            temporary.add(ward);
            battle.special.put(ward.getUUID(), ward);
            var spell = new DamageSource(level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(DamageTypes.INDIRECT_MAGIC), attacker);
            require(ward(level, receiver, spell) && !ward(level, receiver, attacker.damageSources().mobAttack(attacker)),
                    "magic-only ward");
            receiver.getAttribute(Attributes.ARMOR).setBaseValue(0);
            receiver.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
            receiver.setHealth(100);
            int oldWave = CardServer.score(level, "#Wave", "PVE");
            try {
                CardServer.setScore(level, "#Wave", "PVE", 0);
                receiver.hurt(spell, 20);
                require(Math.abs(receiver.getHealth()-97) < .05, "85 percent damage reduction");
            } finally { CardServer.setScore(level, "#Wave", "PVE", oldWave); }
            ward.discard();
            require(!ward(level, receiver, spell), "ward death");
            Mob bard = ground(level, friendly, "bard", at.add(0, 0, 2));
            require(bard != null, "bard spawn");
            temporary.add(bard);
            song(level, bard);
            require(receiver.hasEffect(MobEffects.DAMAGE_BOOST) && receiver.hasEffect(MobEffects.REGENERATION)
                    && receiver.hasEffect(MobEffects.DAMAGE_RESISTANCE) && receiver.hasEffect(MobEffects.ABSORPTION)
                    && !attacker.hasEffect(MobEffects.DAMAGE_BOOST), "bard side and four effects");
            for (int role = 0; role < PIRATE_UNITS.length; role++) {
                Mob boarder = spawnPirateBoarder(level, (role % 2 == 0 ? hostile : friendly), role, at.add(5, 6, 0), at.y);
                require(boarder != null, "Pirate pool unit " + role);
                temporary.add(boarder);
                require(!boarder.getMainHandItem().isEmpty() && boarder.isNoAi()
                        && boarder.getPersistentData().contains("LandingY"), "Pirate pool gear and descent " + role);
                require((role < 16 || boarder.getTags().contains("PVEPirateMage")) && allied(boarder) == (role % 2 != 0),
                        "Pirate mage or alliance " + role);
                boarder.discard();
            }
            int previousEmperorWave = CardServer.score(level, "#DynastyEmperorWave", "PVE");
            Battle emperorAudit = new Battle();
            Mob emperor;
            try {
                CardServer.setScore(level, "#DynastyEmperorWave", "PVE", 0);
                ensureEmperor(level, emperorAudit, hostile, false);
                ensureEmperor(level, emperorAudit, hostile, false);
                require(emperorAudit.special.size() == 1, "exactly one Dynasty Emperor despite two spawn attempts");
                emperor = emperorAudit.special.values().iterator().next();
            } finally {
                CardServer.setScore(level, "#DynastyEmperorWave", "PVE", previousEmperorWave);
            }
            require(emperor.getTags().contains(EMPEROR), "emperor spawn");
            temporary.add(emperor);
            require(emperor.getVehicle() instanceof Horse, "emperor mounted");
            Horse horse = (Horse) emperor.getVehicle();
            temporary.add(horse);
            require(horse.getMaxHealth() == emperor.getMaxHealth() * 10
                    && horse.getArmor().is(Items.DIAMOND_HORSE_ARMOR) && emperor.hasEffect(MobEffects.MOVEMENT_SPEED),
                    "emperor mount stats and armor");
            var lance = emperor.getMainHandItem().getItem();
            emperor.stopRiding();
            updateEmperor(level, emperor, level.getGameTime());
            require(emperor.getMainHandItem().getItem() != lance, "emperor dismount weapon");
            Mob air = air(level, battle, friendly, "balloon", BALLOON, at.add(0, 7, 0), 180);
            require(air != null, "balloon spawn");
            temporary.add(air);
            require(balloonTarget(level, air, attacker) && !balloonTarget(level, air, receiver)
                    && rejectsDamage(air, attacker.damageSources().mobAttack(attacker))
                    && !rejectsDamage(air, spell), "balloon allegiance and damage eligibility");
            Mob ship = air(level, battle, friendly, "ship", SHIP, at.add(0, 4, 0), 360);
            require(ship != null, "ship spawn");
            temporary.add(ship);
            var data = ship.getPersistentData();
            write(data, "Home", at.add(0, 4, 0));
            write(data, "Dock", at.add(10, 0, 0));
            friendly.addTag("PVEPirateCaptain");
            pirateCommanderDeath(level, friendly);
            updateShip(level, new ArrayList<>(), ship, null, true, level.getGameTime());
            require(data.getBoolean("Retreat") && ship.isRemoved(), "ship retreats after commander death");
            source.sendSuccess(() -> Component.literal(
                    "Raid expansion audit passed: budget, allied targeting, ward damage, bard, exactly one Emperor, mount and dismount, balloon and armada retreat, and 18 Pirate loadouts."), false);
            return 1;
        } catch (RuntimeException error) {
            source.sendFailure(Component.literal("Raid expansion audit failed: " + error.getMessage()));
            return 0;
        } finally {
            for (Entity unit : temporary) {
                battle.special.remove(unit.getUUID());
                unit.discard();
            }
        }
    }

    private static void require(boolean condition, String test) {
        if (!condition) throw new IllegalStateException(test);
    }
}
