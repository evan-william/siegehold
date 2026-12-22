package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Ability;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "classskilltree")
public final class RedesignCombat {
    enum Kit {
        WINDBLADE("windblade", Tone.CYAN, Motif.CROSSWIND_CHEVRON, Motif.SLALOM_VANE, Motif.DRAFT_LANE, Motif.TYPHOON_BANDS),
        TRAILWARDEN("trailwarden", Tone.GREEN, Motif.BRIAR_SEED, Motif.BLOOM_FLOWER, Motif.GREENWALK_TRACK, Motif.FRONTIER_TREE),
        SIEGE("siege_marksman", Tone.ORANGE, Motif.BRACE_SIGIL, Motif.BASTION_RAIL, Motif.GATE_PIN_RIG, Motif.CONVERGENCE_BALLISTA),
        ARCANE("arcane_artillerist", Tone.VIOLET, Motif.CONDUIT_ARC, Motif.RELAY_HOOP, Motif.PRISM_SPLITTER, Motif.CELESTIAL_STAR),
        ASSASSIN("assassin", Tone.VIOLET, Motif.DEBT_STITCH, Motif.BREATH_SLIT, Motif.EXIT_SHUTTER, Motif.LIGHTSOUT_PINS),
        SHINOBI("shadow_shinobi", Tone.VIOLET, Motif.SMOKE_DOUBLE, Motif.INK_SWAP_RIG, Motif.SHADOW_STONES, Motif.PARADE_LANTERN),
        POISONER("poisoner", Tone.GREEN, Motif.CONTAGION_SPORE, Motif.VIPER_POOL, Motif.ANTIDOTE_VIAL, Motif.VENOM_GREENHOUSE),
        TRAPMASTER("trapmaster", Tone.GOLD, Motif.LINK_THREAD, Motif.SILK_PEG, Motif.CROSSED_WIRE_RIG, Motif.CLOCKWORK_GRID);

        final String id;
        final Tone tone;
        final Motif passive;
        final Motif[] skills;
        Kit(String id, Tone tone, Motif passive, Motif... skills) {
            this.id = id;
            this.tone = tone;
            this.passive = passive;
            this.skills = skills;
        }
    }

    private static final Map<String, Kit> KITS = java.util.Arrays.stream(Kit.values())
            .collect(java.util.stream.Collectors.toUnmodifiableMap(kit -> kit.id, kit -> kit));
    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final UUID WIND_SPEED = UUID.fromString("43a80ebe-0b97-4a3b-95ab-fff99e81d6e5");
    private static final UUID GREEN_SPEED = UUID.fromString("43a80ebe-0b97-4a3b-95ab-fff99e81d6e6");
    private static final String SHOT = "CSTRedesignArrow";

    private RedesignCombat() {}

    private record Debt(Vec3 point, float amount, long expires) {}
    private record Venom(float dps, long end, long next, int generation) {}
    private record PathPoint(Vec3 point, int age, double distance) {}
    private record WireHit(Prop wire, long due, float bonus, Set<Integer> visited, int depth) {}
    private record Action(long due, Runnable run) {}
    private static final class Prop {
        final Vec3 point, aim;
        final long born, expires;
        final int kind, visual, stage;
        final float power;
        Prop(Vec3 p, Vec3 direction, long born, long expires, int kind, int visual, int stage, float power) {
            point = p; aim = direction; this.born = born; this.expires = expires; this.kind = kind;
            this.visual = visual; this.stage = stage; this.power = power;
        }
    }

    private static final class State {
        final Kit kit;
        final ServerLevel level;
        final Active[] casts = new Active[3];
        final List<Prop> seeds = new ArrayList<>(), doubles = new ArrayList<>(), traps = new ArrayList<>();
        final Map<UUID, Debt> debt = new LinkedHashMap<>();
        final Map<UUID, Venom> venom = new HashMap<>();
        final Map<Integer, Vec3> arrows = new LinkedHashMap<>();
        final ArrayDeque<Action> pending = new ArrayDeque<>();
        final ArrayDeque<WireHit> chain = new ArrayDeque<>();
        Vec3 last, velocity = Vec3.ZERO, braceAt;
        int stationary;
        float lastArrow = 6;
        long nextSpeed, nextSeed, nextConduit, nextSubstitute, nextTripwire;
        State(ServerPlayer player, Kit kit) {
            this.kit = kit;
            level = player.serverLevel();
            last = player.position();
        }
    }

    static final class Active {
        final State state;
        final Kit kit;
        final int slot, tier, stage, duration;
        final long start;
        final float damage;
        final Vec3 origin, direction;
        Vec3 point, end, lastSeed;
        UUID target;
        int cooldown, count, secondCount, visual, side = 1, age, lockTick;
        long next;
        double distance;
        boolean close, recast, braced, flipped;
        final List<Prop> own = new ArrayList<>();
        final List<Vec3> departedDoubles = new ArrayList<>(3);
        final List<PathPoint> path = new ArrayList<>();
        final Map<UUID, Integer> hits = new HashMap<>();
        Active(State state, int slot, int tier, int stage, int duration, int cooldown, long start, float damage,
               Vec3 origin, Vec3 direction, Vec3 point) {
            this.state = state; kit = state.kit; this.slot = slot; this.tier = tier; this.stage = stage;
            this.duration = duration; this.cooldown = cooldown; this.start = start; this.damage = damage;
            this.origin = origin; this.direction = direction; this.point = point;
        }
        Motif motif() { return kit.skills[slot]; }
    }

    static boolean handles(Ability ability) { return ability.program().startsWith("redesign_"); }

    private static Kit kit(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator() || SiegeClassSkills.attackerTeam(p) || SiegeSpecializations.rank(p) == 0) return null;
        return KITS.get(SiegeSpecializations.specialization(p));
    }

    private static State state(ServerPlayer player, Kit kind) {
        State state = STATES.get(player.getUUID());
        if (state != null && state.kit == kind && state.level == player.serverLevel()) return state;
        if (state != null) clear(player);
        state = new State(player, kind);
        STATES.put(player.getUUID(), state);
        return state;
    }

    static Active prepare(ServerPlayer player, Ability ability, int slot, int level, long now, int lateral) {
        Kit kind = kit(player);
        if (kind == null) return null;
        State state = state(player, kind);
        Vec3 origin = player.position(), direction = forward(player);
        Vec3 point = switch (kind) {
            case TRAILWARDEN -> slot == 2 ? aim(player, 30) : origin;
            case SIEGE -> slot == 0 ? origin : aim(player, slot == 1 ? 30 : 40);
            case ARCANE -> aim(player, slot == 2 ? 35 : 30);
            case SHINOBI -> slot == 0 ? origin : aim(player, slot == 1 ? 18 : 20);
            case POISONER -> aim(player, slot == 2 ? 20 : 18);
            case TRAPMASTER -> aim(player, 25);
            default -> origin;
        };
        if (!loaded(player, point)) return null;
        int duration = switch (kind) {
            case SIEGE -> slot == 0 ? 16 : slot == 2 ? 140 : 160;
            case ASSASSIN -> slot == 0 ? 8 : slot == 2 ? 20 : 60;
            case TRAPMASTER -> slot == 2 ? 240 : 1;
            case TRAILWARDEN -> slot == 0 ? (state.seeds.isEmpty() ? 21 : 1) : ability.ticks();
            default -> ability.ticks();
        };
        float damage = playerAttack(player);
        if (kind.ordinal() <= Kit.ARCANE.ordinal()) damage = state.lastArrow;
        Active cast = new Active(state, slot, tier(player), level, duration, ability.cooldown() * 20, now, damage,
                origin, direction, point);
        cast.braced = state.braceAt != null;
        cast.side = lateral;
        if (kind == Kit.ASSASSIN && slot < 2) {
            LivingEntity target = aimedEnemy(player, slot == 0 ? 12 : 16, entity -> slot == 0 || state.debt.containsKey(entity.getUUID()));
            if (target == null && slot == 1) {
                player.displayClientMessage(Component.literal("Aim at an enemy carrying Debt."), true);
                return null;
            }
            if (target != null) {
                cast.target = target.getUUID();
                cast.point = target.position();
            }
        }
        return cast;
    }

    static void start(ServerPlayer player, Active c) {
        c.state.casts[c.slot] = c;
        switch (c.kit) {
            case WINDBLADE -> {
                if (c.slot == 0) {
                    if (c.side == 0) c.side = 1;
                    dash(player, c, c.direction.yRot(-Mth.HALF_PI).scale(c.side), 6);
                } else if (c.slot == 1) {
                    c.end = dash(player, c, c.direction, 10);
                    c.visual = propFx(player, c, c.origin, Motif.DRAFT_LANE, 160, 2.6F);
                    strikeLane(player, c, c.origin, c.end, 2.4, r(c,120,180,260,360), 35, null);
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 2, false, false));
                    sound(player, c.origin, SoundEvents.TRIDENT_RIPTIDE_2, .9F, 1.15F);
                } else {
                    speed(player, WIND_SPEED, .2);
                    c.path.add(new PathPoint(c.origin, 0, 0));
                }
            }
            case TRAILWARDEN -> {
                if (c.slot == 0 && !c.state.seeds.isEmpty()) bloomAll(player, c, c.state.seeds, 3, 2, r(c, 110,160,220,320), 30);
                else if (c.slot == 0)
                    for (int i = -1; i <= 1; i++) c.own.add(seed(player, c.state, c.origin.add(c.direction.yRot(i * .52F).scale(6)), c.stage, 1));
                else if (c.slot == 1) {
                    speed(player, GREEN_SPEED, .15);
                    c.lastSeed = c.origin;
                } else c.visual = propFx(player, c, c.point, Motif.FRONTIER_TREE, 200, 10);
            }
            case SIEGE -> {
                if (c.slot == 0) trail(player, c, player.getEyePosition(), clip(player, player.getEyePosition(), player.getEyePosition().add(c.direction.scale(40))));
                if (c.slot == 1) c.visual = propFx(player, c, c.point, Motif.GATE_PIN_RIG, 160, 2);
                if (c.slot == 2) for (int i = 0; i < 3; i++) addLayout(player, c, radial(c.point, c.direction, i, 3, 8), 140, Motif.CONVERGENCE_BALLISTA);
            }
            case ARCANE -> {
                if (c.slot == 2)
                    for (Vec3 corner : square(c.point, 5, 4)) addLayout(player, c, corner, 200, Motif.CELESTIAL_STAR);
                else c.visual = propFx(player, c, c.point, c.motif(), c.duration, 1.5F);
            }
            case ASSASSIN -> {
                if (c.slot == 0 && c.target == null) dash(player, c, c.direction, 5);
                if (c.slot == 1) {
                    LivingEntity target = find(player, c.target);
                    float debt = release(c.state, c.target);
                    if (target != null) {
                        hit(player, target, debt + c.damage * r(c,80,120,170,250));
                        dashTo(player, c, target.position().add(c.direction.scale(2)));
                    }
                }
                if (c.slot == 2) fx(player, c, c.origin, 5, 20, Motion.COLLAPSE);
            }
            case SHINOBI -> {
                if (c.slot == 0) {
                    doubleAt(player, c.state, player.position(), c.stage);
                    area(player, c, c.origin, 2.5, r(c,90,130,180,260), 0);
                    Vec3 end = dash(player, c, c.direction, 8);
                    strikeLane(player, c, c.origin, end, 1.1, r(c,120,170,240,340), 0, null);
                } else if (c.slot == 1) {
                    Vec3 a = dashTo(player, c, c.point);
                    doubleAt(player, c.state, a, c.stage);
                    area(player, c, a, 2.5, r(c,140,200,280,400), 40);
                    Vec3 b = dash(player, c, c.direction, 8);
                    doubleAt(player, c.state, b, c.stage);
                    area(player, c, b, 2.5, r(c,140,200,280,400), 40);
                } else {
                    for (int i = 0; i < 5; i++)
                        addLayout(player, c, radial(c.point.add(c.direction.scale((i - 2) * .8)), c.direction, i, 5, 4 + i % 2),
                                240, Motif.PARADE_LANTERN);
                }
            }
            case POISONER -> {
                c.visual = propFx(player, c, c.point, c.motif(), c.duration, c.slot == 0 ? 3 : c.slot == 1 ? 4 : 9);
                if (c.slot == 2)
                    for (int i = 0; i < 6; i++) addLayout(player, c, radial(c.point, c.direction, i, 6, 5), 240, Motif.VENOM_GREENHOUSE);
            }
            case TRAPMASTER -> {
                if (c.slot < 2) placeTrap(player, c.state, c.point, c.direction, c.slot + 1, c.stage, c.damage);
                else {
                    c.visual = propFx(player, c, c.point, Motif.CLOCKWORK_GRID, 240, 4.5F);
                    Set<Integer> seen = new HashSet<>();
                    for (Prop trap : List.copyOf(c.state.traps))
                        if (trap.point.distanceToSqr(c.point) <= 144) enqueue(c.state, trap, now(player), 0, seen, 0);
                }
            }
        }
        sound(player, c.point, SoundEvents.AMETHYST_CLUSTER_HIT, .7F, .87F + c.slot * .15F);
    }

    static void recast(ServerPlayer player, Active c) {
        long now = now(player);
        if (now < c.next || c.close) return;
        switch (c.kit) {
            case WINDBLADE -> {
                if (c.slot == 0 && !c.recast) {
                    c.recast = true;
                    dash(player, c, c.direction.yRot(-Mth.HALF_PI).scale(-c.side), 6);
                    if (c.stage >= 2) fx(player, c, player.position(), 1.15F, 15, Motion.ORBIT);
                } else if (c.slot == 1) c.close = true;
            }
            case TRAILWARDEN -> {
                if (c.slot == 1 && c.own.size() >= 3 && c.lockTick == 0) c.lockTick = c.age;
            }
            case ARCANE -> {
                if (c.slot == 0) {
                    Vec3 next = aim(player, 30);
                    if (loaded(player, next)) {
                        clearProp(player, c.visual, c.point, c.motif(), c.stage);
                        c.point = next;
                        c.visual = propFx(player, c, c.point, c.motif(), Math.max(1, c.duration - c.age), 1.5F);
                        c.next = now + 20;
                    }
                } else if (c.slot == 1) {
                    c.flipped = !c.flipped;
                    c.next = now + 8;
                }
            }
            case ASSASSIN -> {
                if (c.slot == 1 && !c.recast) {
                    c.recast = true;
                    Vec3 from = player.position(), end = dashTo(player, c, c.origin);
                    strikeLane(player, c, from, end, 1.1, r(c,90,130,180,260), 0, null);
                    c.close = true;
                }
            }
            case SHINOBI -> {
                if (c.slot == 0 && !c.recast) {
                    if (swap(player, c, c.origin, r(c,150,220,310,450), 3.5)) {
                        c.recast = true;
                        c.close = true;
                    }
                } else if (c.slot == 1 && !c.recast) {
                    Prop target = c.state.doubles.stream().filter(d -> d.born >= c.start)
                            .filter(d -> CombatAbilities.canMove(player, d.point))
                            .min(Comparator.comparingDouble(d -> d.point.distanceToSqr(aim(player, 18)))).orElse(null);
                    if (target != null && swap(player, c, target.point, r(c,100,150,210,300), 2.5)) c.recast = true;
                } else if (c.slot == 2 && c.count < 3) {
                    Prop target = c.own.stream().filter(d -> CombatAbilities.canMove(player, d.point))
                            .min(Comparator.comparingDouble(d -> d.point.distanceToSqr(player.position()))).orElse(null);
                    if (target != null && swap(player, c, target.point, r(c,300,450,650,900), 4)) {
                        c.own.remove(target);
                        if (c.stage == 3) c.departedDoubles.add(target.point);
                        clearProp(player, target.visual, target.point, c.motif(), c.stage);
                        c.count++;
                        c.next = now + 20;
                    }
                }
            }
            case POISONER -> {
                if (c.slot == 0) c.close = true;
                if (c.slot == 1) {
                    int consumed = 0;
                    for (LivingEntity target : enemies(player, player.position(), 12)) {
                        Venom venom = c.state.venom.remove(target.getUUID());
                        if (venom == null || venom.end <= now) continue;
                        hit(player, target, venom.dps * (venom.end - now) / 20F);
                        consumed++;
                    }
                    if (consumed > 0)
                        for (LivingEntity ally : allies(player, player.position(), 8)) {
                            ally.heal(ally.getMaxHealth() * .03F * Math.min(5, consumed));
                            ally.removeEffect(MobEffects.POISON);
                            ally.removeEffect(MobEffects.WITHER);
                            ally.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                        }
                    c.close = true;
                }
            }
            default -> { }
        }
    }

    static boolean tick(ServerPlayer p, Active c, int age) {
        c.age = age;
        switch (c.kit) {
            case WINDBLADE -> wind(p, c, age);
            case TRAILWARDEN -> trailwarden(p, c, age);
            case SIEGE -> siege(p, c, age);
            case ARCANE -> arcane(p, c, age);
            case ASSASSIN -> assassin(p, c, age);
            case SHINOBI -> shinobi(p, c, age);
            case POISONER -> poisoner(p, c, age);
            case TRAPMASTER -> clockwork(p, c, age);
        }
        return !c.close && age < c.duration;
    }

    static void finish(ServerPlayer p, Active c) {
        c.state.casts[c.slot] = null;
        if (c.visual != 0)
            CombatAbilities.cancelRedesignCue(p, c.state.level, c.visual, c.point, c.motif(), c.stage);
        if (c.kit == Kit.WINDBLADE && c.slot == 2) speed(p, WIND_SPEED, 0);
        if (c.kit == Kit.TRAILWARDEN && c.slot == 1) {
            speed(p, GREEN_SPEED, 0);
            for (Prop seed : c.own) closeOnLevel(p, c.state.level, seed, Motif.BRIAR_SEED);
        }
        if (c.slot == 2)
            for (Prop prop : c.own) closeOnLevel(p, c.state.level, prop, c.motif());
    }

    private static void wind(ServerPlayer p, Active c, int age) {
        if (c.slot == 0) {
            if (c.count >= 4) c.close = true;
        } else if (c.slot == 1 && c.end != null) {
            if (c.close || age == 160) {
                strikeLane(p, c, c.origin, c.end, 3.0, r(c,260,380,530,740), 65, null);
                for (LivingEntity target : lineTargets(p, c.origin, c.end, 3.0)) {
                    if (!heavy(target)) push(target, sideOf(c, target), 1.12);
                }
                fx(p, c, c.origin.lerp(c.end, .5), 4.5F, 22, Motion.BURST);
                sound(p, c.end, SoundEvents.TRIDENT_THUNDER, .7F, 1.3F);
            } else if (age > 0 && age % 20 == 0) {
                for (LivingEntity target : lineTargets(p, c.origin, c.end, 2.5)) {
                    if (increment(c.hits, target, 4)) hit(p, target, c.damage * r(c,75,110,155,220));
                    if (heavy(target)) slow(target, 28, 1);
                    else push(target, sideOf(c, target), .72);
                }
                if (age % 40 == 0) trail(p, c, c.origin, c.end);
                for (LivingEntity ally : allies(p, c.origin.lerp(c.end, .5), 8))
                    if (lineDistance(ally.position(), c.origin, c.end) <= 2.75) {
                        ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 1, false, false));
                        ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 0, false, false));
                    }
            }
        } else if (c.slot == 2) {
            if (age == 240 && c.count == 0) area(p, c, p.position(), 5, r(c,350,500,700,1000), 0);
            if (age % 3 != 0 || c.count >= 2) return;
            Vec3 pos = p.position();
            PathPoint last = c.path.get(c.path.size() - 1);
            double step = last.point.distanceTo(pos);
            if (step < .35 || step > 6) return;
            PathPoint newest = new PathPoint(pos, age, last.distance + step);
            c.path.add(newest);
            if (age % 6 == 0) trail(p, c, last.point, pos);
            for (int i = 0; i < c.path.size() - 1; i++) {
                PathPoint first = c.path.get(i);
                if (age - first.age < 30 || newest.distance - first.distance < 18 || pos.distanceToSqr(first.point) > 9) continue;
                var closed = c.path.subList(i, c.path.size());
                Vec3 center = centroid(closed.stream().map(PathPoint::point).toList());
                double radius = Mth.clamp(closed.stream().mapToDouble(node -> node.point.distanceTo(center)).average().orElse(3) + 2, 5, 12);
                float power = r(c,700,1000,1400,2000) * (++c.count == 2 ? 1.30F : 1);
                for (LivingEntity enemy : enemies(p, center, radius)) {
                    hit(p, enemy, c.damage * power * (heavy(enemy) ? .70F : 1));
                    if (!heavy(enemy)) push(enemy, center.subtract(enemy.position()), .70);
                }
                fx(p, c, center, (float) radius, 27, Motion.ORBIT);
                c.path.clear();
                c.path.add(new PathPoint(pos, age, 0));
                break;
            }
        }
    }

    private static void trailwarden(ServerPlayer p, Active c, int age) {
        if (c.slot == 0 && age == 20 && !c.own.isEmpty())
            bloomAll(p, c, c.own, 3, 2, r(c,110,160,220,320) * .6F, 30);
        if (c.slot == 1) {
            if (c.lockTick == 0 && age < 160 && c.own.size() < 8 && c.lastSeed.distanceToSqr(p.position()) >= 4) {
                c.lastSeed = p.position();
                c.own.add(seed(p, c.state, c.lastSeed, c.stage, 1));
            }
            if (c.lockTick == 0 && age >= 160) c.lockTick = age;
            if (c.lockTick == 0) return;
            int step = age - c.lockTick;
            if (step % 2 == 0 && step / 2 < c.own.size())
                bloom(p, c, c.own.get(step / 2), 2.2, 3, r(c,90,130,180,260), 20);
            if (step >= c.own.size() * 2) c.close = true;
        }
        if (c.slot == 2) {
            if (age == 176) fx(p, c, c.point, 10, 24, Motion.RISE);
            if (age >= 24 && age % 20 == 0) {
                for (LivingEntity ally : allies(p, c.point, 10))
                    ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 24, 0, false, false));
                for (LivingEntity target : enemies(p, c.point, 10)) slow(target, 24, 0);
            }
            if (age != 200) return;
            for (LivingEntity target : enemies(p, c.point, 10))
                hit(p, target, c.damage * r(c,700,1000,1400,2100) * (heavy(target) ? .6F : 1));
            fx(p, c, c.point, 10, 31, Motion.BURST);
        }
    }

    private static void siege(ServerPlayer p, Active c, int age) {
        if (c.slot == 0 && age == 16) {
            Vec3 from = p.getEyePosition();
            Vec3 end = clip(p, from, from.add(c.direction.scale(40)));
            boolean brace = c.braced && c.state.braceAt != null;
            for (LivingEntity enemy : lineTargets(p, from, end, .8)) {
                hit(p, enemy, c.damage * r(c,260,420,640,950) * (brace ? 1.4F : 1F));
                enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1, false, false));
                if (brace && heavy(enemy)) slow(enemy, 30, 3);
            }
            release(p, c, from, end);
        } else if (c.slot == 1) {
            if (age % 20 == 0) for (LivingEntity enemy : enemies(p, c.point, 4)) slow(enemy, 24, 1);
            if (age == 160) area(p, c, c.point, 4, r(c,140,200,280,400), 0);
        } else if (c.slot == 2) {
            if (age == 130) {
                Vec3 next = aim(p, 40);
                if (loaded(p, next)) c.point = next;
                fx(p, c, c.point, 4, 10, Motion.LINK);
            }
            if (age != 60 && age != 100 && age != 140) return;
            for (Prop rig : c.own) {
                Vec3 start = rig.point.add(0, 1, 0);
                Vec3 end = clip(p, start, start.add(c.point.add(0, 1, 0).subtract(start).normalize().scale(25)));
                strikeLane(p, c, start, end, .8, r(c,150,220,320,450) * (age == 140 ? 2 : 1), 0, null);
            }
        }
    }

    private static void arcane(ServerPlayer p, Active c, int age) {
        if (c.slot != 2) return;
        if (age == 30 || age == 80 || age == 130) fx(p, c, c.point, 5, 20, Motion.LINK);
        if (age == 50 || age == 100 || age == 150) {
            Vec3[] corners = square(c.point, 5, 1);
            int[] pairs = age == 50 ? new int[]{0, 1, 2, 3} : age == 100 ? new int[]{0, 2, 1, 3} : new int[]{0, 3, 1, 2};
            Set<UUID> hit = new HashSet<>();
            strikeLane(p, c, corners[pairs[0]], corners[pairs[1]], .7, r(c,160,230,330,480), 0, hit);
            strikeLane(p, c, corners[pairs[2]], corners[pairs[3]], .7, r(c,160,230,330,480), 0, hit);
            if (age == 100) area(p, c, c.point, 2.5, r(c,100,150,210,300), 0);
        }
        if (age == 200) {
            for (Prop star : c.own) trail(p, c, star.point, c.point);
            for (LivingEntity enemy : enemies(p, c.point, 7))
                hit(p, enemy, c.damage * r(c,800,1150,1650,2400) * (heavy(enemy) ? .70F : 1));
            fx(p, c, c.point, 7, 26, Motion.BURST);
        }
    }

    private static void assassin(ServerPlayer p, Active c, int age) {
        if (c.slot == 0 && age == 8 && c.target != null) {
            LivingEntity target = find(p, c.target);
            if (target == null) {
                dashTo(p, c, c.point);
                c.cooldown = 120;
                return;
            }
            dashTo(p, c, target.position().subtract(Vec3.directionFromRotation(0, target.getYRot()).scale(1.35)));
            if (p.distanceToSqr(target) <= 16) {
                float amount = c.damage * r(c,220,320,450,650);
                if (hit(p, target, amount * .35F) && target.isAlive()) saveDebt(p, c.state, target, amount * .65F);
            }
        }
        if (c.slot != 2 || age != 20) return;
        var selected = new ArrayList<LivingEntity>();
        for (UUID id : List.copyOf(c.state.debt.keySet())) {
            LivingEntity target = find(p, id);
            if (target != null && p.distanceToSqr(target) <= 900) selected.add(target);
        }
        for (LivingEntity target : nearest(p, p.position(), 30)) {
            if (selected.size() >= 5) break;
            if (!selected.contains(target)) selected.add(target);
        }
        for (LivingEntity target : selected) {
            hit(p, target, release(c.state, target.getUUID()) + c.damage * r(c,400,600,900,1400));
            fx(p, c, target.position(), 1.25F, 19, Motion.SLASH);
        }
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1, false, false));
    }

    private static void shinobi(ServerPlayer p, Active c, int age) {
        if (c.slot == 0 && age == 80 && !c.recast) {
            area(p, c, c.origin, 2.5, r(c,90,130,180,260), 0);
            return;
        }
        if (c.slot != 2 || c.own.isEmpty()) return;
        if (age > 0 && age < 240 && age % 30 == 0) {
            Prop doubleActor = c.own.get((age / 30 - 1) % c.own.size());
            int hits = 0;
            for (LivingEntity enemy : nearest(p, doubleActor.point, 3)) {
                if (hits++ >= 10) break;
                hit(p, enemy, c.damage * r(c,120,180,260,380));
            }
            fx(p, c, doubleActor.point, 2.6F, 19, Motion.SLASH);
        }
        if (age == 240) {
            Vec3 center = centroid(c.own.stream().map(d -> d.point).toList());
            for (Prop doubleActor : c.own) trail(p, c, doubleActor.point, center);
            for (Vec3 departed : c.departedDoubles) trail(p, c, departed, center);
            area(p, c, center, 6, r(c,150,220,320,450) + c.own.size() * r(c,120,180,260,380), 0);
        }
    }

    private static void poisoner(ServerPlayer p, Active c, int age) {
        double radius = c.slot == 0 ? 3 : c.slot == 1 ? 4 : 9;
        if (!c.close && age > 0 && age % 20 == 0) {
            for (LivingEntity enemy : enemies(p, c.point, radius)) {
                applyVenom(p, c.state, enemy, 0);
                if (c.slot != 1) slow(enemy, 23, 0);
            }
        }
        if (c.slot == 0 && (c.close || age == 160)) {
            int hits = 0;
            for (LivingEntity enemy : nearest(p, c.point, 3)) {
                if (!c.state.venom.containsKey(enemy.getUUID())) continue;
                if (hits++ >= 8) break;
                hit(p, enemy, c.damage * r(c,120,180,260,380));
                fx(p, c, enemy.position(), 1, 16, Motion.RISE);
                if (c.stage == 3 && hits <= 4) {
                    Vec3 target = enemy.position();
                    trail(p, c, c.point, target);
                    enqueueAction(c.state, now(p) + 3, () -> trail(p, c, c.point, target.add(0, .3, 0)));
                }
            }
        }
        if (c.slot == 2 && age > 0 && age % 40 == 0) {
            Prop bed = c.own.get(age / 40 - 1);
            area(p, c, bed.point, 3, r(c,140,200,290,420), 0);
        }
        if (c.slot == 2 && age == 240) {
            List<LivingEntity> targets = enemies(p, c.point, 9).stream()
                    .filter(enemy -> c.state.venom.containsKey(enemy.getUUID())).toList();
            for (LivingEntity enemy : targets) {
                long nearby = targets.stream().filter(other -> other != enemy && enemy.distanceToSqr(other) <= 16).limit(4).count();
                hit(p, enemy, c.damage * (r(c,300,450,650,1000) + .5F * nearby));
                if (!heavy(enemy)) enemy.push(0, .72, 0);
            }
            fx(p, c, c.point, 9, 28, Motion.BURST);
        }
    }

    private static void clockwork(ServerPlayer p, Active c, int age) {
        if (c.slot != 2) return;
        if (!c.flipped && age >= 5 && p.position().distanceToSqr(c.point) < .58) {
            c.flipped = true;
            if (c.stage == 3) {
                CombatAbilities.sendRangerPhase(p, c.visual, c.point, yaw(c.direction), 4.5F,
                        c.motif(), c.kit.tone, Math.max(1, 240 - age), 51, Motion.LINK, 0, c.stage);
            }
            fx(p, c, c.point, 4.5F, 20, Motion.ORBIT);
        }
        if (c.stage >= 2 && age > 0 && age < 240 && age % 20 == 16) {
            float yaw = c.flipped ? 90 : 0;
            CombatAbilities.sendRangerPhase(p, 0, c.point, yaw, 4.5F, c.motif(), c.kit.tone,
                    4, 52, Motion.LINK, 0, c.stage);
        }
        if (age > 0 && age <= 240 && age % 20 == 0) {
            for (LivingEntity enemy : inBox(p, c.point, 4.5)) {
                double offset = c.flipped ? enemy.getX() - c.point.x : enemy.getZ() - c.point.z;
                if ((Mth.floor(offset + 4.5) & 1) != ((age / 20) & 1)) continue;
                hit(p, enemy, c.damage * r(c,120,180,260,380));
                if (c.hits.merge(enemy.getUUID(), 1, Integer::sum) >= 3) slow(enemy, 40, 3);
            }
            fx(p, c, c.point, 4.5F, 15, Motion.WAVE);
        }
        if (age == 240) {
            for (LivingEntity enemy : enemies(p, c.point, 6)) {
                hit(p, enemy, c.damage * r(c,700,1000,1500,2200));
                if (!heavy(enemy)) enemy.push(0, .7, 0);
            }
            fx(p, c, c.point, 6, 28, Motion.BURST);
        }
    }

    private static final int[] BRIAR_SLOW = {40,40,60,60};
    private static final float[] CROSSWIND = {.20F,.25F,.30F,.40F}, PIERCE = {.10F,.15F,.20F,.25F},
            BRACE = {.25F,.30F,.35F,.45F}, CONDUIT = {.15F,.20F,.25F,.35F}, DEBT = {1.4F,1.55F,1.7F,1.9F},
            VENOM = {.20F,.25F,.30F,.40F}, SPORE = {.60F,.80F,1.1F,1.6F}, LINK = {.20F,.25F,.30F,.40F};

    static void tickPassives(ServerPlayer player) {
        Kit kind = kit(player);
        if (kind == null) { clear(player); return; }
        State s = state(player, kind);
        long now = now(player);
        Vec3 position = player.position();
        s.velocity = position.subtract(s.last);
        s.last = position;
        while (!s.pending.isEmpty() && s.pending.peekFirst().due <= now) s.pending.removeFirst().run.run();
        switch (kind) {
            case SIEGE -> {
                if (s.braceAt != null && (!player.onGround() || s.braceAt.distanceToSqr(position) > 4)) s.braceAt = null;
                if (player.onGround() && s.velocity.horizontalDistanceSqr() < .0004) {
                    if (++s.stationary == 20 && s.braceAt == null) {
                        s.braceAt = position;
                        passiveFx(player, kind, position, 1.2F, 24, Motion.LINK);
                    }
                } else s.stationary = 0;
                trackArrows(player, s);
            }
            case ARCANE -> trackArrows(player, s);
            case TRAILWARDEN -> {
                var it = s.seeds.iterator();
                while (it.hasNext()) {
                    Prop seed = it.next();
                    if (now >= seed.expires) {
                        clearProp(player, seed.visual, seed.point, Motif.BRIAR_SEED, seed.stage);
                        it.remove();
                    } else if (now == seed.born + 30)
                        CombatAbilities.sendRangerPhase(player, seed.visual, seed.point, 0, 2.5F, Motif.BRIAR_SEED,
                                Tone.GREEN, (int)(seed.expires - now), 34, Motion.LINK, 0, seed.stage);
                }
                if (now % 8 == 0) {
                    for (Prop seed : s.seeds)
                        if (now >= seed.born + 30 || frontier(s, seed.point))
                            for (LivingEntity target : enemies(player, seed.point, 2.5))
                                if (!heavy(target)) slow(target, BRIAR_SLOW[tier(player)], 1);
                    Active walk = s.casts[1];
                    if (walk != null) for (Prop seed : walk.own)
                        if (now >= seed.born + 30) for (LivingEntity ally : allies(player, seed.point, 2.5))
                            ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false));
                }
            }
            case ASSASSIN -> {
                var it = s.debt.entrySet().iterator();
                while (it.hasNext()) {
                    var entry = it.next();
                    LivingEntity target = find(player, entry.getKey());
                    if (target != null && entry.getValue().expires > now) continue;
                    if (target != null) {
                        float amount = entry.getValue().amount * .60F;
                        enqueueAction(s, now + 1, () -> hit(player, target, amount));
                    }
                    it.remove();
                }
            }
            case SHINOBI -> s.doubles.removeIf(d -> now >= d.expires);
            case POISONER -> tickVenom(player, s, now);
            case TRAPMASTER -> tickTraps(player, s, now);
            default -> { }
        }
    }

    static void arrowLaunch(ServerPlayer p, AbstractArrow arrow, boolean bolt) {
        Kit kind = kit(p);
        if (kind == null || kind.ordinal() > Kit.ARCANE.ordinal() || arrow.getPersistentData().contains(SHOT)) return;
        State s = state(p, kind);
        var shot = new net.minecraft.nbt.CompoundTag();
        shot.putString("kit", kind.id);
        shot.putBoolean("bolt", bolt);
        float arrowDamage = (float) Math.max(1, Math.ceil(arrow.getBaseDamage() * arrow.getDeltaMovement().length()));
        shot.putFloat("power", arrowDamage);
        s.lastArrow = arrowDamage;
        Vec3 direction = arrow.getDeltaMovement().normalize();
        if (kind == Kit.WINDBLADE) {
            Active draft = s.casts[1];
            boolean crosswind = strafe(s.velocity, direction) || s.casts[0] != null || s.casts[2] != null
                    || draft != null && draft.end != null && lineDistance(p.position(), draft.origin, draft.end) <= 2.25;
            shot.putBoolean("crosswind", crosswind);
            shot.putDouble("dx", s.velocity.x);
            shot.putDouble("dz", s.velocity.z);
            Active slalom = s.casts[0];
            if (slalom != null && direction.lengthSqr() > .01 && slalom.count < 4 && slalom.lockTick != p.tickCount) {
                slalom.lockTick = p.tickCount;
                slalom.count++;
                int volleys = slalom.recast && slalom.secondCount++ == 0 ? 2 : 1;
                enqueueAction(s, now(p) + 1, () -> {
                    Vec3 start = arrow.position();
                    for (int i = 0; i < volleys; i++) {
                        Vec3 aim = volleys == 1 ? direction : direction.yRot(i == 0 ? -.1396F : .1396F);
                        strike(p, slalom, start, start.add(aim.scale(12)), .5, arrowDamage * r(slalom,70,100,140,200), 0, null);
                    }
                });
            }
        } else if (kind == Kit.SIEGE && bolt) {
            shot.putBoolean("braced", s.braceAt != null);
            shot.putInt("tier", tier(p));
        }
        arrow.getPersistentData().put(SHOT, shot);
        if ((kind == Kit.ARCANE || kind == Kit.SIEGE) && s.arrows.size() < 96) s.arrows.put(arrow.getId(), arrow.position());
    }

    private static boolean strafe(Vec3 velocity, Vec3 facing) {
        Vec3 step = velocity.multiply(1,0,1), aim = facing.multiply(1,0,1);
        return step.lengthSqr() + 1e-10 >= .0225 && aim.lengthSqr() > .001
                && Math.abs(step.normalize().dot(aim.normalize())) <= Math.cos(Math.toRadians(50));
    }

    private static void trackArrows(ServerPlayer p, State s) {
        var it = s.arrows.entrySet().iterator();
        while (it.hasNext()) {
            var arrow = it.next();
            if (!(s.level.getEntity(arrow.getKey()) instanceof AbstractArrow entity) || !entity.isAlive()) { it.remove(); continue; }
            Vec3 from = arrow.getValue(), to = entity.position();
            if (from.distanceToSqr(to) > .0001) shotSegment(p, s, entity, from, to);
            else if (entity.getDeltaMovement().lengthSqr() < .001) { it.remove(); continue; }
            arrow.setValue(to);
        }
    }

    private static void shotSegment(ServerPlayer p, State s, AbstractArrow arrow, Vec3 from, Vec3 to) {
        var shot = arrow.getPersistentData().getCompound(SHOT);
        float power = shot.getFloat("power");
        long now = now(p);
        if (s.kit == Kit.SIEGE) {
            Active pin = s.casts[1];
            if (pin != null && pin.count < 2 && pin.next <= now && !shot.getBoolean("drive")
                    && shot.getBoolean("bolt") && shot.getBoolean("braced")
                    && lineDistance(pin.point.add(0,.9,0), from, to) <= .75 * .75) {
                shot.putBoolean("drive", true);
                pin.count++;
                pin.next = now + 24;
                area(p, pin, pin.point, 4, r(pin,180,260,360,520), 30);
            }
            return;
        }
        if (s.kit != Kit.ARCANE) return;
        Active relay = s.casts[0], prism = s.casts[1], star = s.casts[2];
        if (relay != null && !relay.close && relay.count < 6 && !shot.getBoolean("relay") && lineDistance(relay.point, from, to) <= 2.25) {
            var target = nearest(p, relay.point, 25).stream().findFirst().orElse(null);
            if (target != null) {
                shot.putBoolean("relay", true);
                relay.count++;
                strike(p, relay, relay.point, target.getBoundingBox().getCenter(), .55, power * r(relay,80,115,160,230), 0, null);
                if (relay.count >= 6) relay.close = true;
            }
        }
        if (prism != null && prism.count < 10 && !shot.getBoolean("split") && lineDistance(prism.point, from, to) <= 2.25) {
            shot.putBoolean("split", true);
            prism.count++;
            float angle = prism.flipped ? 1.309F : .384F;
            Vec3 aim = to.subtract(from).normalize();
            for (int side : new int[]{-1,1})
                strike(p, prism, prism.point, prism.point.add(aim.yRot(side * angle).scale(18)),
                        .55, power * r(prism,70,100,140,200), 0, null);
        }
        if (star != null && star.count < 5 && lineDistance(star.point.add(0,1,0), from, to) <= 2.25)
            shot.putBoolean("starfall", true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void impact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof ServerPlayer p)
                || !arrow.getPersistentData().contains(SHOT)) return;
        Kit kind = kit(p);
        if (kind != Kit.TRAILWARDEN && kind != Kit.ARCANE && kind != Kit.SIEGE) return;
        State s = state(p, kind);
        var shot = arrow.getPersistentData().getCompound(SHOT);
        if (!shot.getString("kit").equals(kind.id)) return;
        Vec3 point = event.getRayTraceResult().getLocation();
        if (kind == Kit.TRAILWARDEN && !shot.getBoolean("seed") && p.distanceToSqr(point) <= 1600 && now(p) >= s.nextSeed) {
            shot.putBoolean("seed", true);
            s.nextSeed = now(p) + 30;
            if (s.seeds.size() == 5) {
                Prop old = s.seeds.remove(0);
                clearProp(p, old.visual, old.point, Motif.BRIAR_SEED, old.stage);
            }
            s.seeds.add(seed(p, s, point, SiegeSpecializations.paidLevels(p, 0), 0));
        } else if (kind != Kit.TRAILWARDEN) {
            Vec3 from = s.arrows.get(arrow.getId());
            if (from != null && from.distanceToSqr(point) > .0001) shotSegment(p, s, arrow, from, point);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent event) {
        if (event.getAmount() <= 0 || CombatAbilities.generated() || !SiegeClassSkills.enemy(event.getEntity())
                || !(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        Kit kind = kit(p);
        if (kind == null) return;
        State s = state(p, kind);
        var direct = event.getSource().getDirectEntity();
        var shot = direct instanceof AbstractArrow a && a.getPersistentData().contains(SHOT) ? a.getPersistentData().getCompound(SHOT) : null;
        boolean real = shot != null && kind.id.equals(shot.getString("kit")), melee = CombatAbilities.isMeleeHit(event, p);
        LivingEntity enemy = event.getEntity();
        long now = now(p);
        int tier = tier(p);
        switch (kind) {
            case WINDBLADE -> {
                if (!real && !(direct instanceof net.minecraft.world.entity.projectile.ThrownTrident)
                        && !(direct instanceof net.minecraft.world.entity.projectile.Projectile projectile
                        && (projectile.getType().toString().contains("javelin") || projectile.getType().toString().contains("boomerang")))) return;
                if (s.nextSpeed <= now) {
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, tier < 2 ? 40 : tier == 2 ? 60 : 80, 0, false, false));
                    s.nextSpeed = now + 20;
                }
                if (real && shot.getBoolean("crosswind")) {
                    event.setAmount(event.getAmount() * (1 + CROSSWIND[tier]));
                    if (!heavy(enemy)) push(enemy, new Vec3(shot.getDouble("dx"),0,shot.getDouble("dz")), .5);
                    passiveFx(p, kind, enemy.position(), .85F, 11, Motion.SHEAR);
                }
            }
            case TRAILWARDEN -> {
                if (!real) return;
                if (heavy(enemy) && s.seeds.stream().anyMatch(seed -> enemy.distanceToSqr(seed.point) <= 6.25
                        && (now >= seed.born + 30 || frontier(s, seed.point)))) event.setAmount(event.getAmount() * (1.06F + .02F * tier));
                Active field = s.casts[2];
                if (field != null && field.age >= 24 && field.count < 20 && field.next <= now && enemy.distanceToSqr(field.point) <= 100) {
                    field.count++;
                    field.next = now + 8;
                    Vec3 point = enemy.position();
                    enqueueAction(s, now + 1, () -> area(p, field, point, 2.5, r(field,90,130,180,260), 0));
                }
            }
            case SIEGE -> {
                if (real && shot.getBoolean("bolt") && shot.getBoolean("braced")) event.setAmount(event.getAmount() * (1 + BRACE[tier]));
            }
            case ARCANE -> {
                if (!real) return;
                if (shot.getBoolean("bolt") && now >= s.nextConduit) {
                    LivingEntity next = nearest(p, enemy.position(), 4).stream().filter(target -> target != enemy).findFirst().orElse(null);
                    if (next != null) {
                        s.nextConduit = now + 10;
                        float amount = shot.getFloat("power") * CONDUIT[tier];
                        enqueueAction(s, now + 1, () -> {
                            hit(p, next, amount);
                            CombatAbilities.rangerTrail(p, enemy.position().add(0,.8,0), next.position().add(0,.8,0),
                                    Motif.CONDUIT_ARC, Tone.VIOLET, 8, SiegeSpecializations.paidLevels(p, 0));
                        });
                    }
                }
                Active star = s.casts[2];
                if (star != null && star.count < 5 && shot.getBoolean("starfall")) {
                    shot.putBoolean("starfall", false);
                    star.count++;
                    float amount = shot.getFloat("power") * r(star,60,90,120,180);
                    Vec3 end = enemy.position().add(0,.85,0);
                    enqueueAction(s, now + 1, () -> {
                        for (Prop node : star.own) { hit(p, enemy, amount); trail(p, star, node.point, end); }
                    });
                }
            }
            case ASSASSIN -> {
                if (melee && behind(p, enemy)) {
                    float original = event.getAmount();
                    saveDebt(p, s, enemy, original * .65F);
                    event.setAmount(original * .35F);
                }
            }
            case SHINOBI -> { if (melee && behind(p, enemy)) smokeReward(p); }
            case POISONER -> {
                if (!melee) return;
                if (poisonImmune(enemy)) event.setAmount(event.getAmount() + .08F * playerAttack(p));
                else applyVenom(p, s, enemy, 0);
            }
            default -> { }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hurt(LivingHurtEvent event) {
        if (event.getAmount() <= 0) return;
        if (event.getEntity() instanceof ServerPlayer p && kit(p) == Kit.SHINOBI && event.getAmount() >= p.getMaxHealth() * .25F) {
            State s = state(p, Kit.SHINOBI);
            long now = now(p);
            if (s.nextSubstitute <= now) {
                Prop target = s.doubles.stream().filter(d -> now < d.expires && p.distanceToSqr(d.point) <= 144 && CombatAbilities.canMove(p, d.point))
                        .min(Comparator.comparingDouble(d -> p.distanceToSqr(d.point))).orElse(null);
                Vec3 from = p.position();
                if (target != null && CombatAbilities.move(p, target.point)) {
                    s.doubles.remove(target);
                    clearProp(p, target.visual, target.point, Motif.SMOKE_DOUBLE, target.stage);
                    doubleAt(p, s, from, SiegeSpecializations.paidLevels(p, 0));
                    smokeReward(p);
                    event.setAmount(event.getAmount() * .5F);
                    s.nextSubstitute = now + 400;
                }
            }
        }
        if (!CombatAbilities.generated() && event.getSource().getDirectEntity() instanceof AbstractArrow arrow
                && arrow.getOwner() instanceof ServerPlayer p && kit(p) == Kit.SIEGE
                && arrow.getPersistentData().contains(SHOT) && SiegeClassSkills.enemy(event.getEntity())) {
            var shot = arrow.getPersistentData().getCompound(SHOT);
            if (!shot.getString("kit").equals(Kit.SIEGE.id) || !shot.getBoolean("bolt")) return;
            float value = PIERCE[Mth.clamp(shot.getInt("tier"),0,3)];
            if (shot.getBoolean("braced")) value *= 2;
            if (heavy(event.getEntity())) value = Math.min(value, shot.getBoolean("braced") ? .20F : .10F);
            SiegeSpecializations.pierce(event, event.getEntity(), value);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        var dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level) || !SiegeClassSkills.enemy(dead)) return;
        for (ServerPlayer p : level.players()) {
            State s = STATES.get(p.getUUID());
            if (s == null || s.kit != Kit.POISONER || s.level != level || !p.isAlive()) continue;
            Venom venom = s.venom.remove(dead.getUUID());
            if (venom == null || venom.generation >= 2 || venom.end < now(p)) continue;
            Vec3 center = dead.position();
            enqueueAction(s, now(p) + 1, () -> contagion(p, s, center, venom.generation + 1));
        }
    }

    static int placeTripwire(ServerPlayer p) {
        if (kit(p) != Kit.TRAPMASTER) return 0;
        State s = state(p, Kit.TRAPMASTER);
        if (now(p) < s.nextTripwire) return 0;
        Vec3 point = aim(p, 10);
        if (!loaded(p, point)) return 0;
        for (Prop trap : List.copyOf(s.traps)) if (trap.kind == 0) removeTrap(p, s, trap);
        placeTrap(p, s, point, forward(p), 0, SiegeSpecializations.paidLevels(p, 0), playerAttack(p));
        s.nextTripwire = now(p) + 360;
        p.displayClientMessage(Component.literal("Tripwire placed"), true);
        return 1;
    }

    private static void tickTraps(ServerPlayer p, State s, long now) {
        if (now % 2 == 0) for (Prop trap : List.copyOf(s.traps)) {
            boolean trigger = switch (trap.kind) {
                case 0 -> enemies(p, trap.point, 2.25).stream().anyMatch(target -> !heavy(target));
                case 1 -> !enemies(p, trap.point, 3.5).isEmpty();
                default -> inWire(p, trap, trap.aim, 6) || inWire(p, trap, trap.aim.yRot(Mth.HALF_PI), 5);
            };
            if (trigger) enqueue(s, trap, now, 0, new HashSet<>(), 0);
            else if (now >= trap.expires) {
                if (trap.kind == 1) enqueue(s, trap, now, -.4F, new HashSet<>(), 0);
                else removeTrap(p, s, trap);
            }
        }
        while (!s.chain.isEmpty() && s.chain.peekFirst().due <= now) {
            WireHit trigger = s.chain.removeFirst();
            if (!s.traps.contains(trigger.wire)) continue;
            fireTrap(p, s, trigger, now);
        }
    }

    private static void fireTrap(ServerPlayer p, State s, WireHit trigger, long now) {
        Prop trap = trigger.wire;
        removeTrap(p, s, trap);
        float scale = 1 + trigger.bonus;
        int tier = tier(p);
        if (trap.kind == 0) {
            nearest(p, trap.point, 2.25).stream().filter(target -> !heavy(target)).limit(3)
                    .forEach(target -> slow(target, tier < 2 ? 40 : 60, 2));
        } else if (trap.kind == 1) {
            for (LivingEntity target : enemies(p, trap.point, 3.5)) {
                hit(p, target, trap.power * ratio(tier,130,190,270,390) * scale);
                slow(target, 50, 2);
            }
            CombatAbilities.sendRangerPhase(p, 0, trap.point, 0, 3.5F, Motif.SILK_PEG,
                    Tone.GOLD, 16, 0, Motion.BURST, 0, trap.stage);
        } else {
            Vec3 blue = trap.aim.yRot(Mth.HALF_PI);
            boolean redFirst = inWire(p, trap, trap.aim, 6);
            float whip = trap.power * ratio(tier,110,160,230,330) * scale;
            fireWire(p, trap, redFirst ? trap.aim : blue, redFirst ? 6 : 5, whip);
            enqueueAction(s, now + 6, () -> {
                fireWire(p, trap, redFirst ? blue : trap.aim, redFirst ? 5 : 6, whip);
                for (LivingEntity enemy : enemies(p, trap.point, 2.5)) {
                    hit(p, enemy, trap.power * ratio(tier,90,130,180,260) * scale);
                    if (!heavy(enemy)) push(enemy, enemy.position().subtract(trap.point), .85);
                }
                CombatAbilities.sendRangerPhase(p, 0, trap.point, 0, 2.5F, Motif.CROSSED_WIRE_RIG,
                        Tone.GOLD, 17, 0, Motion.BURST, 0, trap.stage);
            });
        }
        int delay = 5;
        for (Prop other : List.copyOf(s.traps)) {
            if (trap.point.distanceToSqr(other.point) > 64) continue;
            if (enqueue(s, other, now + delay, Math.min(1, Math.max(0, trigger.bonus) + LINK[tier]), trigger.visited, trigger.depth + 1)) {
                CombatAbilities.rangerTrail(p, trap.point.add(0,.2,0), other.point.add(0,.2,0),
                        Motif.LINK_THREAD, Tone.GOLD, delay + 4, trap.stage);
                delay += 5;
            }
        }
        sound(p, trap.point, SoundEvents.TRIPWIRE_CLICK_ON, .72F, 1F + .08F * Math.min(trigger.depth,4));
    }

    private static boolean enqueue(State s, Prop trap, long due, float bonus, Set<Integer> seen, int depth) {
        if (s.chain.size() >= 16 || seen.contains(trap.visual) || s.chain.stream().anyMatch(entry -> entry.wire == trap)) return false;
        seen.add(trap.visual);
        var entry = new WireHit(trap, due, bonus, seen, depth);
        if (s.chain.isEmpty() || s.chain.peekLast().due <= due) s.chain.addLast(entry);
        else {
            var sorted = new ArrayList<>(s.chain);
            sorted.add(entry);
            sorted.sort(Comparator.comparingLong(WireHit::due));
            s.chain.clear();
            s.chain.addAll(sorted);
        }
        return true;
    }

    private static boolean inWire(ServerPlayer p, Prop trap, Vec3 direction, double reach) {
        return !lineTargets(p, trap.point.subtract(direction.scale(reach)), trap.point.add(direction.scale(reach)), .46).isEmpty();
    }

    private static void fireWire(ServerPlayer p, Prop trap, Vec3 direction, double reach, float amount) {
        Vec3 from = trap.point.subtract(direction.scale(reach)), to = trap.point.add(direction.scale(reach));
        for (LivingEntity target : lineTargets(p, from, to, .62)) { hit(p,target,amount); slow(target,30,1); }
        CombatAbilities.rangerTrail(p, from, to, Motif.CROSSED_WIRE_RIG, Tone.GOLD, 13, trap.stage);
    }

    private static Motif trapMotif(int kind) {
        return kind == 0 ? Motif.LINK_THREAD : kind == 1 ? Motif.SILK_PEG : Motif.CROSSED_WIRE_RIG;
    }

    private static void placeTrap(ServerPlayer p, State s, Vec3 point, Vec3 aim, int kind, int stage, float damage) {
        if (s.traps.size() == 8) removeTrap(p, s, s.traps.get(0));
        int duration = kind == 0 ? 160 : kind == 1 ? 280 : 240;
        int id = CombatAbilities.sendRangerPhase(p, 0, point, yaw(aim), kind == 2 ? 4F : 1.3F,
                trapMotif(kind), Tone.GOLD, duration, 0, Motion.LINK, 0, stage);
        s.traps.add(new Prop(point,aim,now(p),now(p)+duration,kind,id,stage,damage));
    }

    private static void removeTrap(ServerPlayer p, State s, Prop trap) {
        s.traps.remove(trap);
        clearProp(p, trap.visual, trap.point, trapMotif(trap.kind), trap.stage);
    }

    private static void tickVenom(ServerPlayer p, State s, long now) {
        var it = s.venom.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            LivingEntity enemy = find(p, entry.getKey());
            Venom venom = entry.getValue();
            if (enemy == null || venom.end < now) it.remove();
            else if (now >= venom.next) {
                entry.setValue(new Venom(venom.dps,venom.end,now+20,venom.generation));
                enqueueAction(s, now + 1, () -> hit(p, enemy, venom.dps));
            }
        }
    }

    private static boolean poisonImmune(LivingEntity mob) {
        return !mob.canBeAffected(new MobEffectInstance(MobEffects.POISON,40));
    }

    private static void applyVenom(ServerPlayer p, State s, LivingEntity target, int generation) {
        if (!target.isAlive() || poisonImmune(target)) return;
        Venom prior = s.venom.get(target.getUUID());
        if (prior == null && s.venom.size() >= 256) return;
        long now = now(p);
        int tier = tier(p);
        s.venom.put(target.getUUID(), new Venom(playerAttack(p)*VENOM[tier],now+20L*(2+tier),
                prior == null ? now+20 : prior.next,prior == null ? generation : Math.min(prior.generation,generation)));
        if (prior == null) passiveFx(p, Kit.POISONER, target.position(), .8F, 21, Motion.RISE);
    }

    private static void contagion(ServerPlayer p, State s, Vec3 center, int generation) {
        int count = 0;
        Set<UUID> seen = new HashSet<>();
        for (LivingEntity target : nearest(p,center,6)) {
            if (s.venom.containsKey(target.getUUID()) || poisonImmune(target)) continue;
            if (count++ >= 3) break;
            applyVenom(p,s,target,generation);
            float damage = playerAttack(p)*SPORE[tier(p)]*(generation==2?.6F:1);
            for (LivingEntity enemy : enemies(p,target.position(),2)) if (seen.add(enemy.getUUID())) hit(p,enemy,damage);
            passiveFx(p, Kit.POISONER, target.position(), 2, 16, Motion.BURST);
        }
    }

    private static void saveDebt(ServerPlayer p, State s, LivingEntity target, float remainder) {
        UUID id = target.getUUID();
        Debt prior = s.debt.get(id);
        if (prior == null && s.debt.size() >= 5) {
            UUID oldest = s.debt.keySet().iterator().next();
            Debt evicted = s.debt.remove(oldest);
            LivingEntity enemy = find(p,oldest);
            if (enemy != null) enqueueAction(s,now(p)+1,() -> hit(p,enemy,evicted.amount*.6F));
        }
        float value = Math.min(playerAttack(p)*8, remainder*DEBT[tier(p)]+(prior==null?0:prior.amount));
        s.debt.remove(id);
        s.debt.put(id,new Debt(target.position(),value,now(p)+200));
        if (prior == null) passiveFx(p,Kit.ASSASSIN,target.position().add(0,.8,0),1,14,Motion.LINK);
    }

    private static float release(State s, UUID id) {
        Debt debt = s.debt.remove(id);
        return debt == null ? 0 : debt.amount;
    }

    private static void smokeReward(ServerPlayer p) {
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,60,0,false,false));
        SiegeSpecializations.ward(p, 2+tier(p), p.server.overworld().getGameTime(), 60);
    }

    private static boolean swap(ServerPlayer p, Active c, Vec3 destination, float power, double radius) {
        Vec3 origin = p.position();
        if (!loaded(p,destination) || !CombatAbilities.move(p,destination)) return false;
        doubleAt(p,c.state,origin,c.stage);
        smokeReward(p);
        trail(p,c,origin,destination);
        area(p,c,origin,radius,power,0);
        return true;
    }

    private static void doubleAt(ServerPlayer p, State s, Vec3 origin, int stage) {
        if (s.doubles.size() >= 3) {
            Prop old = s.doubles.remove(0);
            clearProp(p,old.visual,old.point,Motif.SMOKE_DOUBLE,old.stage);
        }
        int id = CombatAbilities.sendRangerPhase(p,0,origin,p.getYRot(),.9F,Motif.SMOKE_DOUBLE,Tone.VIOLET,120,0,Motion.LINK,0,stage);
        s.doubles.add(new Prop(origin,forward(p),now(p),now(p)+120,0,id,stage,0));
    }

    private static Prop seed(ServerPlayer p, State s, Vec3 point, int stage, int kind) {
        int duration = kind==0?240:185;
        int id = CombatAbilities.sendRangerPhase(p,0,point,p.getYRot(),kind==0?.85F:.58F,Motif.BRIAR_SEED,Tone.GREEN,duration,0,Motion.LINK,0,stage);
        return new Prop(point,forward(p),now(p),now(p)+duration,kind,id,stage,0);
    }

    private static boolean frontier(State s, Vec3 point) {
        Active c=s.casts[2];
        return c!=null && c.age>=24 && point.distanceToSqr(c.point)<=100;
    }

    private static void bloomAll(ServerPlayer p, Active c, List<Prop> seeds, double radius, int cap, float damage, int time) {
        for (Prop seed : List.copyOf(seeds)) bloom(p,c,seed,radius,cap,damage,time);
        seeds.clear();
    }

    private static void bloom(ServerPlayer p, Active c, Prop seed, double radius, int cap, float ratio, int time) {
        for (LivingEntity enemy : enemies(p,seed.point,radius)) {
            if (increment(c.hits,enemy,cap)) hit(p,enemy,c.damage*ratio);
            slow(enemy,time,4);
        }
        clearProp(p,seed.visual,seed.point,Motif.BRIAR_SEED,seed.stage);
        fx(p,c,seed.point,(float)radius,20,Motion.BURST);
        if (c.stage == 3) {
            enqueueAction(c.state, now(p) + 3, () -> CombatAbilities.sendRangerPhase(p, 0, seed.point,
                    yaw(c.direction), (float)radius, c.motif(), c.kit.tone, 12, 53, Motion.BURST, 0, c.stage));
        }
    }

    static void clear(ServerPlayer p) {
        State s = STATES.remove(p.getUUID());
        if (s == null) return;
        speed(p,WIND_SPEED,0);
        speed(p,GREEN_SPEED,0);
        for (Prop seed : s.seeds) CombatAbilities.cancelRedesignCue(p,s.level,seed.visual,seed.point,Motif.BRIAR_SEED,seed.stage);
        for (Prop actor : s.doubles) CombatAbilities.cancelRedesignCue(p,s.level,actor.visual,actor.point,Motif.SMOKE_DOUBLE,actor.stage);
        for (Prop trap : s.traps) CombatAbilities.cancelRedesignCue(p,s.level,trap.visual,trap.point,trapMotif(trap.kind),trap.stage);
    }

    static void clearAll() { STATES.clear(); }

    private static void addLayout(ServerPlayer p, Active c, Vec3 point, int ticks, Motif motif) {
        int id = propFx(p,c,point,motif,ticks,1.5F);
        c.own.add(new Prop(point,c.direction,now(p),now(p)+ticks,0,id,c.stage,c.damage));
    }

    private static int propFx(ServerPlayer p, Active c, Vec3 point, Motif motif, int ticks, float radius) {
        return CombatAbilities.sendRangerPhase(p,0,point,yaw(c.direction),radius,motif,c.kit.tone,ticks,0,Motion.LINK,0,c.stage);
    }

    private static void clearProp(ServerPlayer p, int id, Vec3 point, Motif motif, int stage) {
        CombatAbilities.cancelRedesignCue(p,p.serverLevel(),id,point,motif,stage);
    }

    private static void fx(ServerPlayer p, Active c, Vec3 at, float radius, int ticks, Motion motion) {
        CombatAbilities.sendRangerPhase(p,0,at,yaw(c.direction),radius,c.motif(),c.kit.tone,ticks,0,motion,0,c.stage);
    }

    private static void passiveFx(ServerPlayer p, Kit kind, Vec3 at, float radius, int ticks, Motion motion) {
        CombatAbilities.sendRangerPhase(p,0,at,p.getYRot(),radius,kind.passive,kind.tone,ticks,0,motion,0,
                SiegeSpecializations.paidLevels(p,0));
    }

    private static void strikeLane(ServerPlayer p, Active c, Vec3 from, Vec3 to, double width, float power, int slow, Set<UUID> hits) {
        strike(p,c,from,to,width,c.damage*power,slow,hits);
    }

    private static void strike(ServerPlayer p, Active c, Vec3 from, Vec3 to, double width, float amount, int slow, Set<UUID> hits) {
        Vec3 end=clip(p,from,to);
        for (LivingEntity enemy : lineTargets(p,from,end,width)) {
            if (hits!=null && !hits.add(enemy.getUUID())) continue;
            hit(p,enemy,amount);
            if (slow>0) slow(enemy,slow,1);
        }
        release(p,c,from,end);
    }

    private static void release(ServerPlayer p, Active c, Vec3 from, Vec3 to) {
        CombatAbilities.rangerRelease(from);
        trail(p,c,from,to);
    }

    private static void trail(ServerPlayer p, Active c, Vec3 from, Vec3 to) {
        CombatAbilities.rangerTrail(p,from,to,c.motif(),c.kit.tone,13,c.stage);
    }

    private static void area(ServerPlayer p, Active c, Vec3 center, double radius, float power, int slow) {
        for (LivingEntity enemy : enemies(p,center,radius)) {
            hit(p,enemy,c.damage*power);
            if (slow>0) slow(enemy,slow,4);
        }
        fx(p,c,center,(float)radius,20,Motion.BURST);
    }

    private static Vec3 dashTo(ServerPlayer p, Active c, Vec3 target) {
        Vec3 delta=target.subtract(p.position());
        return dash(p,c,delta.normalize(),delta.length());
    }

    private static Vec3 dash(ServerPlayer p, Active c, Vec3 direction, double distance) {
        Vec3 start=p.position();
        Vec3 end=start;
        for (double step=.25; step<=Math.min(distance,27);step+=.25) {
            Vec3 destination=start.add(direction.scale(step));
            if (!loaded(p,destination) || !CombatAbilities.canMove(p,destination)) break;
            end=destination;
        }
        if (end.distanceToSqr(start)>.0001) CombatAbilities.move(p,end);
        trail(p,c,start,p.position());
        return p.position();
    }

    private static boolean behind(ServerPlayer p, LivingEntity enemy) {
        Vec3 delta=p.position().subtract(enemy.position()).multiply(1,0,1);
        return delta.lengthSqr()>.0001 && Vec3.directionFromRotation(0,enemy.getYRot()).dot(delta.normalize()) < -.5;
    }

    private static boolean increment(Map<UUID,Integer> hits, LivingEntity enemy, int cap) {
        UUID id=enemy.getUUID();
        int old=hits.getOrDefault(id,0);
        if (old>=cap) return false;
        hits.put(id,old+1);
        return true;
    }

    private static void speed(ServerPlayer p, UUID id, double amount) {
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed==null) return;
        speed.removeModifier(id);
        if (amount!=0) speed.addTransientModifier(new AttributeModifier(id,"Redesign skill speed",amount,AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private static void slow(LivingEntity enemy, int ticks, int grade) {
        enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,heavy(enemy)?Math.max(1,ticks/2):ticks,
                heavy(enemy)?Math.min(1,grade):grade,false,false));
    }

    private static boolean heavy(LivingEntity target) {
        return !SiegeClassSkills.lightMob(target) || !SiegeSpecializations.executable(target);
    }

    private static boolean loaded(ServerPlayer p, Vec3 point) { return p.serverLevel().hasChunkAt(BlockPos.containing(point)); }
    private static boolean hit(ServerPlayer p, LivingEntity enemy, float damage) { return CombatAbilities.physicalHit(p,enemy,damage); }
    private static Vec3 aim(ServerPlayer p, double distance) {
        Vec3 eye=p.getEyePosition();
        return clip(p,eye,eye.add(p.getLookAngle().scale(distance)));
    }
    private static Vec3 clip(ServerPlayer p, Vec3 from, Vec3 to) {
        return p.serverLevel().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();
    }
    private static Vec3 forward(ServerPlayer p) { return Vec3.directionFromRotation(0,p.getYRot()); }
    private static float yaw(Vec3 v) { return (float)Math.atan2(-v.x,v.z)*Mth.RAD_TO_DEG; }
    private static float playerAttack(ServerPlayer p) { return (float)p.getAttributeValue(Attributes.ATTACK_DAMAGE); }
    private static long now(ServerPlayer p) { return p.serverLevel().getGameTime(); }
    private static int tier(ServerPlayer p) { return RangerDuelistAbilities.tier(p); }
    private static void closeOnLevel(ServerPlayer player, ServerLevel level, Prop prop, Motif motif) {
        CombatAbilities.cancelRedesignCue(player, level, prop.visual, prop.point, motif, prop.stage);
    }

    private static float r(Active c,int b,int a,int s,int ss) { return ratio(c.tier,b,a,s,ss); }
    private static float ratio(int tier,int b,int a,int s,int ss) {
        return (switch(tier){case 0->b;case 1->a;case 2->s;default->ss;})/100F;
    }

    private static void enqueueAction(State s, long due, Runnable action) {
        if (s.pending.size()>=512) return;
        var entry=new Action(due,action);
        if (s.pending.isEmpty() || s.pending.peekLast().due<=due) s.pending.addLast(entry);
        else {
            var sorted=new ArrayList<>(s.pending);
            sorted.add(entry);
            sorted.sort(Comparator.comparingLong(Action::due));
            s.pending.clear();
            s.pending.addAll(sorted);
        }
    }

    private static Vec3 centroid(List<Vec3> points) {
        Vec3 sum=Vec3.ZERO;
        for (Vec3 point:points) sum=sum.add(point);
        return sum.scale(1D/points.size());
    }
    private static Vec3 radial(Vec3 center,Vec3 direction,int i,int count,double radius) {
        return center.add(direction.yRot(i*Mth.TWO_PI/count).scale(radius));
    }
    private static Vec3[] square(Vec3 point,double r,double y) {
        return new Vec3[]{point.add(-r,y,-r),point.add(-r,y,r),point.add(r,y,-r),point.add(r,y,r)};
    }
    private static Vec3 sideOf(Active c,LivingEntity target) {
        Vec3 side=c.direction.yRot(Mth.HALF_PI);
        return side.scale(target.position().subtract(c.origin).dot(side)<0?-1:1);
    }
    private static void push(LivingEntity e,Vec3 dir,double strength) {
        Vec3 motion=dir.multiply(1,0,1).normalize().scale(strength);
        e.push(motion.x,.10,motion.z);
        e.hurtMarked=true;
    }
    private static double lineDistance(Vec3 point,Vec3 from,Vec3 to) {
        Vec3 span=to.subtract(from);
        return span.lengthSqr()<1E-8 ? point.distanceToSqr(from)
                : point.distanceToSqr(from.add(span.scale(Mth.clamp(point.subtract(from).dot(span)/span.lengthSqr(),0,1))));
    }
    private static List<LivingEntity> lineTargets(ServerPlayer p,Vec3 from,Vec3 to,double width) {
        if (from.distanceToSqr(to)<.0001) return List.of();
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(width,1.35,width),
                target -> valid(target) && (target.getBoundingBox().inflate(width,.75,width).contains(from)
                        || target.getBoundingBox().inflate(width,.75,width).clip(from,to).isPresent()));
    }
    private static List<LivingEntity> enemies(ServerPlayer p,Vec3 center,double radius) {
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,2*radius,2*radius,2*radius),
                e -> valid(e) && e.distanceToSqr(center)<=radius*radius);
    }
    private static boolean valid(LivingEntity e) { return e.isAlive() && SiegeClassSkills.enemy(e); }
    private static List<LivingEntity> inBox(ServerPlayer p,Vec3 center,double radius) {
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,2*radius,4,2*radius),RedesignCombat::valid);
    }
    private static List<LivingEntity> nearest(ServerPlayer p,Vec3 center,double radius) {
        var targets=enemies(p,center,radius);
        targets.sort(Comparator.comparingDouble(e->e.distanceToSqr(center)));
        return targets;
    }
    private static List<LivingEntity> allies(ServerPlayer p,Vec3 center,double radius) {
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,AABB.ofSize(center,2*radius,2*radius,2*radius),
                e->e.isAlive() && (e==p || SiegeClassSkills.allied(p,e)) && e.distanceToSqr(center)<=radius*radius);
    }
    private static LivingEntity aimedEnemy(ServerPlayer p,double reach,java.util.function.Predicate<LivingEntity> accept) {
        Vec3 start=p.getEyePosition(), end=aim(p,reach);
        return lineTargets(p,start,end,1).stream().filter(accept)
                .min(Comparator.comparingDouble(e->e.distanceToSqr(start))).orElse(null);
    }
    private static LivingEntity find(ServerPlayer p,UUID id) {
        return id!=null && p.serverLevel().getEntity(id) instanceof LivingEntity e && valid(e)?e:null;
    }
    private static void sound(ServerPlayer p,Vec3 center,net.minecraft.sounds.SoundEvent sound,float volume,float pitch) {
        p.serverLevel().playSound(null,BlockPos.containing(center),sound,SoundSource.PLAYERS,volume,pitch);
    }

    private static void verifyDamageHooks(ServerLevel level) {
        ServerPlayer attacker = TreeDamageAudit.controlledAttacker(level, "19c08118-ae41-4c1e-a81c-edde6a9023df", "RedesignAudit");
        ServerPlayer other = TreeDamageAudit.controlledAttacker(level, "950043bb-acc9-4b2c-843a-03892ee7a4e0", "RedesignOther");
        LivingEntity target = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        if (target == null) throw new IllegalStateException("Cannot create damage fixture");
        CompoundTag progression = new CompoundTag();
        progression.putString("specialization", "assassin");
        progression.putString("chosen_B", "audit");
        CompoundTag persisted = attacker.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
        persisted.put("ClassProgression", progression);
        attacker.getPersistentData().put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, persisted);
        try {
            target.setPos(attacker.getX(), attacker.getY(), attacker.getZ() + 1);
            target.setYBodyRot(0);
            target.setYRot(0);
            if (!behind(attacker, target)) target.setYRot(180);
            var hit = new LivingDamageEvent(target, level.damageSources().playerAttack(attacker), 40F);
            damage(hit);
            State primary = state(attacker, Kit.ASSASSIN);
            State secondary = state(other, Kit.ASSASSIN);
            if (Math.abs(hit.getAmount() - 14F) > .001F || !primary.debt.containsKey(target.getUUID()))
                throw new IllegalStateException("Backstab did not retain 35% immediate damage");
            if (release(secondary, target.getUUID()) != 0)
                throw new IllegalStateException("Debt leaked to another caster");
            saveDebt(attacker, primary, target, 10_000);
            if (Math.abs(release(primary,target.getUUID()) - 8*playerAttack(attacker)) > .001F
                    || release(primary,target.getUUID()) != 0)
                throw new IllegalStateException("Debt cap or double release");
        } finally {
            clear(attacker);
            clear(other);
            persisted.remove("ClassProgression");
            target.discard();
        }
    }

    static int audit(net.minecraft.commands.CommandSourceStack source) {
        try {
            for (Kit kit : Kit.values()) {
                var skills=com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit(kit.id);
                if (skills.size()!=3 || !skills.stream().allMatch(RedesignCombat::handles))
                    throw new IllegalStateException("Incomplete kit "+kit.id);
            }
            Vec3 aim=new Vec3(0,0,1);
            if (strafe(new Vec3(.1499,0,0),aim) || !strafe(new Vec3(.15,0,0),aim)
                    || strafe(new Vec3(0,0,1),aim) || !strafe(new Vec3(-1,0,0),aim))
                throw new IllegalStateException("Crosswind release threshold");
            if (ratio(3,700,1000,1400,2000)!=20 || ratio(0,120,180,260,380)!=1.2F
                    || lineDistance(new Vec3(1,0,1),Vec3.ZERO,new Vec3(2,0,0))!=1)
                throw new IllegalStateException("Tier coefficients or crossing geometry");
            verifyDamageHooks(source.getLevel());
            com.rabpitz.classskilltree.network.CombatPackets.auditCueRoundTrip();
            source.sendSuccess(()->Component.literal("Eight subclass redesign audit passed: 24 catalog entries, Crosswind thresholds, tier values, crossing geometry, damage events, Debt cap, caster isolation, and packet encoding."),false);
            return 1;
        } catch (RuntimeException failure) {
            source.sendFailure(Component.literal("Eight subclass redesign audit failed: "+failure.getMessage()));
            return 0;
        }
    }
}
