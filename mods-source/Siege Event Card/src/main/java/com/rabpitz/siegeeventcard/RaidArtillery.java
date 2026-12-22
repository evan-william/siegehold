package com.rabpitz.siegeeventcard;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

final class RaidArtillery {
    static final String CREW = "PVERaidArtilleryCrew";
    static final String HULL = "PVERaidArtilleryHull";
    static final String CANNON_NAME = "entity.siege_event_card.deck_cannon";
    static final String HWACHA_NAME = "entity.siege_event_card.hwacha";
    private static final String PIECE = "PVERaidArtilleryPiece";
    private static final String OWNER = "PVERaidMachine";
    private static final int HWACHA_ROWS = 4;
    private static final int HWACHA_WAVES = 8;
    private static final int SHOT_LIMIT = 560;
    private static final String BOLT = "PVERaidHwachaBolt";
    private static final Map<ServerLevel, Battery> BATTERIES = new WeakHashMap<>();
    private static final Map<String, List<Double>> OFFSETS = loadOffsets();

    private static final class Battery {
        final Map<UUID, Machine> machines = new HashMap<>();
        final List<Shot> shots = new ArrayList<>();
        final Map<Arrow, HashSet<UUID>> bolts = new HashMap<>();
    }

    private static final class Machine {
        final List<UUID> pieces = new ArrayList<>();
        Vec3 aim;
        long fireAt;
        long ready;
        int bursts;
        float yaw;
        HashSet<UUID> volley;
    }

    private static final class Shot {
        final Mob crew;
        final Vec3 step;
        Vec3 position;
        int left;

        Shot(Mob crew, Vec3 position, Vec3 direction) {
            this.crew = crew;
            this.position = position;
            step = direction.scale(1.35);
            left = 37;
        }
    }

    private RaidArtillery() {}

    static void clear(ServerLevel level) {
        Battery battery = BATTERIES.remove(level);
        if (battery != null) for (Arrow arrow : battery.bolts.keySet()) arrow.discard();
    }

    private static void conceal(Mob hull, Mob crew) {
        String key = isCannon(hull) ? CANNON_NAME : HWACHA_NAME;
        if (!(hull.getCustomName() != null && hull.getCustomName().getContents()
                instanceof net.minecraft.network.chat.contents.TranslatableContents name && name.getKey().equals(key)))
            hull.setCustomName(Component.translatable(key));
        hull.setCustomNameVisible(false);
        if (hull.isCurrentlyGlowing()) hull.setGlowingTag(false);
        if (!hull.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY))
            hull.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.INVISIBILITY, Integer.MAX_VALUE, 0, false, false, false));
        if (!hull.isInvisible()) hull.setInvisible(true);
        var health = hull.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        double durability = isCannon(hull) ? 220 : 190;
        if (health != null && health.getBaseValue() < durability) {
            float fraction = hull.getHealth() / hull.getMaxHealth();
            health.setBaseValue(durability);
            if (hull.isAlive()) hull.setHealth(hull.getMaxHealth() * fraction);
        }
        if (crew != null && crew.getTeam() instanceof net.minecraft.world.scores.PlayerTeam team && team != hull.getTeam())
            hull.level().getScoreboard().addPlayerToTeam(hull.getScoreboardName(), team);
    }

    static void refreshHullVisibility(ServerLevel level, Mob hull) {
        if (hull.getTags().contains(HULL)) conceal(hull, operator(level, hull));
    }

    static LivingEntity damageSide(ServerLevel level, LivingEntity entity) {
        if (entity instanceof Mob hull && hull.getTags().contains(HULL)) {
            Mob crew = operator(level, hull);
            if (crew != null) return crew;
        }
        return entity;
    }

    static int audit(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        var crew = EntityType.ZOMBIE.create(level);
        var enemy = EntityType.PIG.create(level);
        var ally = EntityType.PIG.create(level);
        var hull = EntityType.IRON_GOLEM.create(level);
        if (crew == null || enemy == null || ally == null || hull == null) return 0;
        Vec3 spawn = Vec3.atCenterOf(level.getSharedSpawnPos());
        Vec3 at = new Vec3(spawn.x, level.getMaxBuildHeight() - 12, spawn.z);
        int previousWave = CardServer.score(level, "#Wave", "PVE");
        try {
            CardServer.setScore(level, "#Wave", "PVE", 0);
            crew.setNoAi(true);
            crew.moveTo(at.x, at.y, at.z, 0, 0);
            ally.moveTo(at.x + .6, at.y, at.z + 2, 0, 0);
            enemy.moveTo(at.x + 1.1, at.y, at.z, 0, 0);
            crew.addTag("PVEEnemy");
            crew.addTag("PVERecruitEnemy");
            crew.addTag("PVEPirateAudit");
            enemy.addTag("PVEDefender");
            enemy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100.0);
            enemy.setHealth(100);
            level.addFreshEntity(crew);
            level.addFreshEntity(ally);
            level.addFreshEntity(enemy);
            var weapon = new Machine();
            weapon.volley = new HashSet<>();
            var test = BATTERIES.computeIfAbsent(level, ignored -> new Battery());
            Vec3 origin = at.add(0, .48, 0);
            Vec3 direction = new Vec3(1, 0, 0);
            float oldHealth = enemy.getHealth();
            tickTestArrow(level, test, crew, weapon, origin, direction);
            float after = enemy.getHealth();
            boolean bolt = Math.abs(oldHealth - after - 20) < .01F && weapon.volley.contains(enemy.getUUID());
            enemy.invulnerableTime = 0;
            tickTestArrow(level, test, crew, weapon, origin, direction);
            boolean capped = enemy.getHealth() == after;
            enemy.invulnerableTime = 0;
            boolean shellStopped = !step(level, new Shot(crew, origin, direction));
            boolean shell = shellStopped && Math.abs(after - enemy.getHealth() - 42) < .01F;
            var probe = new Arrow(level, crew);
            probe.addTag(BOLT);
            test.bolts.put(probe, weapon.volley);
            var contact = new ProjectileImpactEvent(probe, new EntityHitResult(ally));
            impact(contact);
            test.bolts.remove(probe);
            probe.discard();
            boolean allySafe = ally.getHealth() == ally.getMaxHealth()
                    && contact.getImpactResult() == ProjectileImpactEvent.ImpactResult.SKIP_ENTITY;
            if (!bolt || !capped || !shell || !allySafe) {
                source.sendFailure(Component.literal("Raid artillery audit failed: bolt=" + bolt + ", shell=" + shell
                        + ", cap=" + capped + ", friendly=" + allySafe + ", health=" + oldHealth + "/" + after
                        + "/" + enemy.getHealth() + ", registered=" + (level.getEntity(enemy.getUUID()) == enemy)));
                return 0;
            }
            hull.addTag(HULL);
            hull.addTag("PVEPirateCannon");
            hull.getPersistentData().putUUID("PVERaidCrew", crew.getUUID());
            hull.moveTo(at.x, at.y, at.z + 4, 0, 0);
            level.addFreshEntity(hull);
            conceal(hull, crew);
            float hullHealth = hull.getHealth();
            boolean friendlyBlocked = !hull.hurt(crew.damageSources().mobAttack(crew), 4) && hull.getHealth() == hullHealth;
            boolean defenderHit = hull.hurt(enemy.damageSources().mobAttack(enemy), 4) && hull.getHealth() < hullHealth;
            if (!hull.isInvisible() || !hull.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY)
                    || !friendlyBlocked || !defenderHit) {
                source.sendFailure(Component.literal("Raid artillery audit failed: invisible hull or direct friendly-fire protection."));
                return 0;
            }
            Battery barrage = new Battery();
            weapon = new Machine();
            weapon.aim = at.add(0, 1, 25);
            weapon.volley = new HashSet<>();
            hull.removeTag("PVEPirateCannon");
            try {
                for (int wave = HWACHA_WAVES; wave > 0; wave--) {
                    weapon.bursts = wave;
                    fire(level, barrage, hull, crew, weapon);
                }
                if (barrage.bolts.size() != 128 || barrage.bolts.keySet().stream()
                        .anyMatch(arrow -> arrow.getOwner() != crew || arrow.getDeltaMovement().z < 2 || !arrow.isNoGravity())) {
                    source.sendFailure(Component.literal("Raid artillery audit failed: Hwacha 4 by 4 grid across eight waves."));
                    return 0;
                }
            } finally {
                for (Arrow arrow : barrage.bolts.keySet()) arrow.discard();
            }
            var obsolete = new ArrayList<Arrow>();
            for (int index = 0; index < 12; index++) {
                Arrow stale = new Arrow(level, crew);
                stale.setPos(at);
                stale.addTag(BOLT);
                level.addFreshEntity(stale);
                obsolete.add(stale);
            }
            recover(level, test);
            if (obsolete.stream().anyMatch(stale -> !stale.isRemoved())) {
                obsolete.forEach(Entity::discard);
                source.sendFailure(Component.literal("Raid artillery audit failed: obsolete bolt cleanup."));
                return 0;
            }
            source.sendSuccess(() -> Component.literal("Raid artillery audit passed: 128 native arrows, concealed hull, friendly fire and salvo cap, obsolete bolts removed safely."), false);
            return 1;
        } finally {
            CardServer.setScore(level, "#Wave", "PVE", previousWave);
            crew.discard();
            enemy.discard();
            ally.discard();
            hull.discard();
        }
    }

    private static void tickTestArrow(ServerLevel level, Battery battery, Mob crew, Machine weapon, Vec3 at, Vec3 direction) {
        launch(level, battery, crew, weapon, false, at, at.add(direction));
        Arrow arrow = battery.bolts.keySet().stream().filter(bolt -> bolt.getOwner() == crew).findFirst().orElseThrow();
        try {
            for (int tick = 0; tick < 3 && !arrow.isRemoved(); tick++) arrow.tick();
        } finally {
            arrow.discard();
            battery.bolts.remove(arrow);
        }
    }

    static int bind(CommandSourceStack source) {
        if (!(source.getEntity() instanceof Mob hull) || !hull.getTags().contains(HULL)) return 0;
        ServerLevel level = source.getLevel();
        Mob crew = null;
        Battery battery = BATTERIES.computeIfAbsent(level, ignored -> new Battery());
        Machine machine = battery.machines.computeIfAbsent(hull.getUUID(), ignored -> new Machine());
        for (Entity entity : level.getEntities(hull, hull.getBoundingBox().inflate(9),
                e -> e.getTags().contains("PVERaidFreshArtillery"))) {
            entity.removeTag("PVERaidFreshArtillery");
            entity.getPersistentData().putUUID(OWNER, hull.getUUID());
            if (entity instanceof Mob operator && operator.getTags().contains(CREW)) crew = operator;
            if (entity.getTags().contains(PIECE)) machine.pieces.add(entity.getUUID());
        }
        if (crew == null) {
            remove(level, hull, machine);
            return 0;
        }
        hull.getPersistentData().putUUID("PVERaidCrew", crew.getUUID());
        RaidSpecialUnits.alignSupply(level, crew);
        RaidSpecialUnits.alignSupply(level, hull);
        conceal(hull, crew);
        spread(level, hull);
        layout(level, hull, crew, machine, hull.getYRot());
        return 1;
    }

    private static void spread(ServerLevel level, Mob hull) {
        var nearby = level.getEntitiesOfClass(Mob.class, hull.getBoundingBox().inflate(16),
                other -> other != hull && other.getTags().contains(HULL));
        if (nearby.stream().noneMatch(other -> other.distanceToSqr(hull) < 16)) return;
        Vec3 center = hull.position();
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 3;
            double radius = i < 6 ? 5.5 : 10;
            Vec3 at = center.add(radius * Math.cos(angle), 0, radius * Math.sin(angle));
            if (!level.hasChunkAt(net.minecraft.core.BlockPos.containing(at))
                    || nearby.stream().anyMatch(other -> other.position().distanceToSqr(at) < 16)
                    || !level.noCollision(hull, hull.getBoundingBox().move(at.subtract(center)))) continue;
            hull.teleportTo(at.x, at.y, at.z);
            return;
        }
    }

    static void tick(ServerLevel level, boolean raid) {
        Battery battery = BATTERIES.get(level);
        if (!raid) {
            if (battery != null) {
                for (var entry : battery.machines.entrySet())
                    if (level.getEntity(entry.getKey()) instanceof Mob hull) remove(level, hull, entry.getValue());
                clear(level);
            }
            return;
        }
        long now = level.getGameTime();
        if (battery == null) {
            battery = new Battery();
            BATTERIES.put(level, battery);
        }
        if (now % 20 == 0) recover(level, battery);
        for (Iterator<Map.Entry<UUID, Machine>> it = battery.machines.entrySet().iterator(); it.hasNext();) {
            var entry = it.next();
            if (!(level.getEntity(entry.getKey()) instanceof Mob hull)) {
                it.remove();
                continue;
            }
            Machine machine = entry.getValue();
            Mob crew = operator(level, hull);
            if (!hull.isAlive() || crew == null || !RaidTactics.enemy(crew) && !RaidSpecialUnits.allied(crew)) {
                remove(level, hull, machine);
                it.remove();
                continue;
            }
            if (!crew.isNoAi()) crew.setNoAi(true);
            if (machine.aim == null) {
                if ((now + hull.getId()) % 20 != 0 || now < machine.ready) continue;
                LivingEntity target = RaidTactics.target(level, crew, 44, 1);
                if (target == null) continue;
                load(level, hull, crew, machine, target, now);
            } else if (now >= machine.fireAt) {
                fire(level, battery, hull, crew, machine);
                if (--machine.bursts == 0) {
                    machine.aim = null;
                    machine.ready = now + (isCannon(hull) ? 150 : 220);
                } else machine.fireAt = now + 5;
            } else if (now % 10 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, hull.getX(), hull.getY() + 1.2, hull.getZ(),
                        7, .24, .12, .24, .018);
            }
        }
        for (Iterator<Shot> it = battery.shots.iterator(); it.hasNext();) {
            Shot shot = it.next();
            if (!step(level, shot)) {
                it.remove();
            }
        }
        battery.bolts.keySet().removeIf(arrow -> {
            if (!arrow.isRemoved() && (arrow.tickCount >= 34 || !raid)) arrow.discard();
            return arrow.isRemoved();
        });
    }

    private static void load(ServerLevel level, Mob hull, Mob crew, Machine machine, LivingEntity target, long now) {
        machine.aim = target.getEyePosition().add(0, -.28, 0);
        machine.yaw = yaw(machine.aim.subtract(hull.position()));
        machine.fireAt = now + (isCannon(hull) ? 42 : 54);
        machine.bursts = isCannon(hull) ? 1 : HWACHA_WAVES;
        machine.volley = new HashSet<>();
        layout(level, hull, crew, machine, machine.yaw);
        warn(level, hull, machine.aim);
    }

    static void requestSalvo(ServerLevel level, Mob leader, LivingEntity target, long now) {
        Battery battery = BATTERIES.get(level);
        if (battery == null) return;
        for (var entry : battery.machines.entrySet()) {
            Machine machine = entry.getValue();
            if (machine.aim != null || now < machine.ready || !(level.getEntity(entry.getKey()) instanceof Mob hull)
                    || hull.distanceToSqr(leader) >= 22 * 22 || hull.distanceToSqr(target) >= 44 * 44) continue;
            Mob crew = operator(level, hull);
            if (crew == null || !RaidTactics.enemy(crew) || RaidTactics.Faction.of(level, crew) != RaidTactics.Faction.of(level, leader)
                    || !RaidTactics.hostile(level, crew, target)) continue;
            load(level, hull, crew, machine, target, now);
            return;
        }
    }

    private static void recover(ServerLevel level, Battery battery) {
        var parts = new ArrayList<Entity>();
        List<Entity> staleBolts = null;
        for (Entity entity : level.getAllEntities()) {
            if (entity == null || entity.isRemoved()) continue;
            if (entity instanceof Mob && entity.getTags().contains(HULL))
                battery.machines.computeIfAbsent(entity.getUUID(), ignored -> new Machine());
            if (entity.getTags().contains(PIECE)) parts.add(entity);
            if (entity.getTags().contains(BOLT) && !battery.bolts.containsKey(entity)) {
                if (staleBolts == null) staleBolts = new ArrayList<>();
                staleBolts.add(entity);
            }
        }
        if (staleBolts != null) staleBolts.forEach(Entity::discard);
        for (Entity part : parts) {
            if (!part.getPersistentData().hasUUID(OWNER)) continue;
            UUID owner = part.getPersistentData().getUUID(OWNER);
            Machine machine = battery.machines.get(owner);
            if (machine == null) {
                int missing = part.getPersistentData().getInt("PVERaidMissingHull") + 1;
                if (missing >= 3) part.discard();
                else part.getPersistentData().putInt("PVERaidMissingHull", missing);
            } else {
                part.getPersistentData().remove("PVERaidMissingHull");
                if (!machine.pieces.contains(part.getUUID())) machine.pieces.add(part.getUUID());
            }
        }
    }

    private static Mob operator(ServerLevel level, Mob hull) {
        var data = hull.getPersistentData();
        if (data.hasUUID("PVERaidCrew") && level.getEntity(data.getUUID("PVERaidCrew")) instanceof Mob mob) return mob;
        return null;
    }

    private static boolean isCannon(Entity hull) {
        return hull.getTags().contains("PVEPirateCannon");
    }

    private static void layout(ServerLevel level, Mob hull, Mob crew, Machine machine, float yaw) {
        hull.setYRot(yaw);
        hull.setYBodyRot(yaw);
        crew.setYRot(yaw);
        crew.setYBodyRot(yaw);
        crew.setYHeadRot(yaw);
        Vec3 forward = Vec3.directionFromRotation(0, yaw);
        Vec3 right = new Vec3(forward.z, 0, -forward.x);
        Vec3 fallback = hull.position().subtract(forward.scale(1.55));
        var box = crew.getBoundingBox().move(fallback.subtract(crew.position()));
        if (!level.getBlockCollisions(crew, box).iterator().hasNext()) crew.teleportTo(fallback.x, fallback.y, fallback.z);
        for (UUID id : machine.pieces) {
            Entity piece = level.getEntity(id);
            if (piece == null) continue;
            for (String tag : piece.getTags()) {
                var offset = OFFSETS.get(tag);
                if (offset == null) continue;
                Vec3 at = hull.position().add(right.scale(offset.get(0))).add(0, offset.get(1), 0)
                        .add(forward.scale(offset.get(2)));
                piece.moveTo(at.x, at.y, at.z, yaw, 0);
                break;
            }
        }
    }

    private static void warn(ServerLevel level, Mob hull, Vec3 aim) {
        level.playSound(null, hull.blockPosition(), SoundEvents.CROSSBOW_LOADING_START, SoundSource.HOSTILE, 2, .72F);
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            level.sendParticles(ParticleTypes.FLAME, aim.x + 1.8 * Math.cos(angle), aim.y - .45,
                    aim.z + 1.8 * Math.sin(angle), 1, 0, 0, 0, 0);
        }
    }

    private static void fire(ServerLevel level, Battery battery, Mob hull, Mob crew, Machine machine) {
        boolean cannon = isCannon(hull);
        Vec3 forward = Vec3.directionFromRotation(0, machine.yaw);
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 start = hull.position().add(0, cannon ? 1.15 : 1.48, 0).add(forward.scale(1.48));
        level.playSound(null, hull.blockPosition(), cannon ? SoundEvents.GENERIC_EXPLODE : SoundEvents.CROSSBOW_SHOOT,
                SoundSource.HOSTILE, cannon ? 2.7F : 1.7F, cannon ? .62F : .85F);
        level.sendParticles(cannon ? ParticleTypes.POOF : ParticleTypes.CRIT, start.x, start.y, start.z,
                cannon ? 24 : 10, .35, .25, .35, .17);
        if (cannon) {
            launch(level, battery, crew, machine, true, start, machine.aim);
            return;
        }
        for (int row = 0; row < HWACHA_ROWS; row++) for (int column = 0; column < HWACHA_ROWS; column++) {
            double x = column - 1.5;
            double y = row - 1.5;
            Vec3 from = start.add(right.scale(x * .36)).add(0, y * .24, 0);
            double drift = machine.bursts % 2 == 0 ? -.22 : .22;
            Vec3 to = machine.aim.add(right.scale(x * 1.25 + drift)).add(0, y * .58, 0);
            launch(level, battery, crew, machine, false, from, to);
        }
    }

    private static void launch(ServerLevel level, Battery battery, Mob crew, Machine machine, boolean cannon,
                               Vec3 from, Vec3 to) {
        if (battery.shots.size() + battery.bolts.size() >= SHOT_LIMIT) return;
        Vec3 direction = to.subtract(from).normalize();
        if (direction.lengthSqr() == 0) return;
        if (!cannon) {
            Arrow arrow = new Arrow(level, crew);
            arrow.setPos(from);
            arrow.setNoGravity(true);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            arrow.addTag(BOLT);
            arrow.shoot(direction.x, direction.y, direction.z, 2.85F, 0);
            if (level.addFreshEntity(arrow)) battery.bolts.put(arrow, machine.volley);
            return;
        }
        battery.shots.add(new Shot(crew, from, direction));
    }

    static void impact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof Arrow arrow) || !(arrow.level() instanceof ServerLevel level)
                || !arrow.getTags().contains(BOLT)) return;
        var battery = BATTERIES.get(level);
        var volley = battery == null ? null : battery.bolts.get(arrow);
        if (volley != null && arrow.getOwner() instanceof Mob crew
                && event.getRayTraceResult() instanceof EntityHitResult result) {
            if (!(result.getEntity() instanceof LivingEntity target) || !RaidTactics.hostile(level, crew, target)) {
                event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
                return;
            }
            if (volley.add(target.getUUID())) target.hurt(crew.damageSources().arrow(arrow, crew), 20);
        }
        event.setImpactResult(ProjectileImpactEvent.ImpactResult.STOP_AT_CURRENT_NO_DAMAGE);
        arrow.discard();
    }

    private static boolean step(ServerLevel level, Shot shot) {
        Vec3 from = shot.position;
        Vec3 next = from.add(shot.step);
        if (!level.hasChunkAt(net.minecraft.core.BlockPos.containing(next))) return false;
        var block = level.clip(new ClipContext(from, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shot.crew));
        Vec3 impact = block.getType() == HitResult.Type.MISS ? next : block.getLocation();
        double best = from.distanceToSqr(impact) + 1.0E-8;
        LivingEntity hit = null;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, impact).inflate(.30),
                candidate -> RaidTactics.hostile(level, shot.crew, candidate))) {
            AABB bounds = victim.getBoundingBox().inflate(.24);
            var intersection = bounds.contains(from) ? java.util.Optional.of(from) : bounds.clip(from, impact);
            if (intersection.isEmpty()) continue;
            double distance = from.distanceToSqr(intersection.get());
            if (distance >= best) continue;
            best = distance;
            impact = intersection.get();
            hit = victim;
        }
        level.sendParticles(ParticleTypes.SMOKE, impact.x, impact.y, impact.z, 4, .04, .04, .04, .008);
        if (hit != null || block.getType() != HitResult.Type.MISS) {
            explode(level, shot, impact.subtract(shot.step.normalize().scale(.07)), hit);
            return false;
        }
        shot.position = next;
        return --shot.left > 0;
    }

    private static void explode(ServerLevel level, Shot shot, Vec3 at, LivingEntity direct) {
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 3, .28, .25, .28, .025);
        level.playSound(null, net.minecraft.core.BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2, .8F);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(3.8),
                target -> RaidTactics.hostile(level, shot.crew, target))) {
            double distance = victim.getBoundingBox().getCenter().distanceTo(at);
            if (victim != direct && (distance > 3.8 || level.clip(new ClipContext(at, victim.getEyePosition(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shot.crew)).getType() != HitResult.Type.MISS)) continue;
            victim.hurt(shot.crew.damageSources().mobAttack(shot.crew),
                    victim == direct ? 42 : (float) (33 - distance * 4.35));
        }
    }

    static boolean waitForSalvo(ServerLevel level, Mob leader, long now) {
        Battery battery = BATTERIES.get(level);
        if (battery == null) return false;
        for (var entry : battery.machines.entrySet()) {
            if (entry.getValue().aim == null || entry.getValue().fireAt <= now
                    || !(level.getEntity(entry.getKey()) instanceof Mob hull) || hull.distanceToSqr(leader) >= 22 * 22) continue;
            Mob crew = operator(level, hull);
            if (crew != null && RaidTactics.Faction.of(level, crew) == RaidTactics.Faction.of(level, leader)) return true;
        }
        return false;
    }

    static UUID placeRune(ServerLevel level, Mob caster, Vec3 at) {
        var rune = EntityType.ARMOR_STAND.create(level);
        if (rune == null) return null;
        rune.moveTo(at.x, at.y, at.z, caster.getYRot(), 0);
        rune.setCustomName(Component.literal("Hexbound Command Rune").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
        rune.setCustomNameVisible(true);
        rune.setGlowingTag(true);
        rune.addTag("PVERaidCommandRune");
        rune.getPersistentData().putLong("PVERaidRuneExpires", level.getGameTime() + 80);
        return level.addFreshEntity(rune) ? rune.getUUID() : null;
    }

    private static void remove(ServerLevel level, Mob hull, Machine machine) {
        for (UUID id : machine.pieces) {
            Entity part = level.getEntity(id);
            if (part != null) part.discard();
        }
        Mob crew = operator(level, hull);
        if (crew != null && crew.isAlive()) {
            crew.setNoAi(false);
            crew.removeTag(CREW);
        }
        if (hull.isAlive()) hull.discard();
    }

    private static float yaw(Vec3 vector) {
        return (float) Math.toDegrees(Math.atan2(-vector.x, vector.z));
    }

    private static Map<String, List<Double>> loadOffsets() {
        var stream = java.util.Objects.requireNonNull(RaidArtillery.class.getResourceAsStream(
                "/assets/siege_event_card/raid_artillery_models.json"));
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, new TypeToken<Map<String, List<Double>>>() {}.getType());
        } catch (java.io.IOException error) {
            throw new java.io.UncheckedIOException(error);
        }
    }
}
