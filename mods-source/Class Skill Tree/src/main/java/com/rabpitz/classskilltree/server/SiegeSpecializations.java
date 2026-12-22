package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import com.rabpitz.classskilltree.data.SpecializationData;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@Mod.EventBusSubscriber(modid = "classskilltree")
public final class SiegeSpecializations {
    private static final String TIMERS = "PveSpecializationRuntime";
    private static final String WARD = "PveSpecializationWard";
    private static final String VOLLEY = "PveSpecializationVolley";
    private static final String DEATH_MARK = "PveSpecializationDeathMarkEnds";
    private static final int DEATH_MARK_TICKS = 30 * 20;
    private static final float DEATH_MARK_CHANCE = 0.08f;
    private static final String SHOT = "PveSpecializationShot";
    private static final String[] RANKS = {"B", "A", "S", "SS"};
    private static final Pattern PROTECTED = Pattern.compile("boss|commander|captain|general|king|gate|objective|phase|marshal|barricade|pvelord");
    private static final Pattern HEAVY_TYPE = Pattern.compile("dragon|cyclops|leviathan|wither$|warden$|ignis|netherite_monstrosity");
    private static final TagKey<net.minecraft.world.entity.EntityType<?>> FORGE_BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "bosses"));
    private static final Map<UUID, State> ACTIVE = new HashMap<>();
    private static final Map<UUID, DeathExecution> DEATH_EXECUTIONS = new HashMap<>();
    private static final Map<UUID, UUID> EXECUTING = new HashMap<>();
    private static final ThreadLocal<Boolean> GENERATED = ThreadLocal.withInitial(() -> false);

    private SiegeSpecializations() {}

    private static CompoundTag progression(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag saved = root.getCompound(Player.PERSISTED_NBT_TAG);
        return saved.contains("ClassProgression") ? saved.getCompound("ClassProgression") : root.getCompound("ClassProgression");
    }

    public static String specialization(ServerPlayer player) {
        return progression(player).getString("specialization");
    }

    static String elementalMageAffinity(ServerPlayer player) {
        var state = progression(player);
        String base = state.getString("subclass");
        return base.equals("mage_elementalist") || base.equals("mage_spellblade") ? state.getString("affinity") : "";
    }

    static int paidLevels(ServerPlayer player, int slot) {
        return Math.min(Math.max(0, rank(player) - 1),
                progression(player).getInt("specializationUpgrades") >>> (slot * 2) & 3);
    }

    static int necromancerPassiveUpgrade(ServerPlayer player) {
        int packed = progression(player).getInt("specializationUpgrades");
        return Math.min(rank(player), (packed & 256) != 0 ? 4 : packed & 3);
    }

    public static int passiveRank(ServerPlayer player) {
        return rank(player) + paidLevels(player, 0);
    }

    public static int rank(ServerPlayer player) {
        CompoundTag state = progression(player);
        if (state.getString("specialization").isBlank()) return 0;
        for (int i = RANKS.length - 1; i >= 0; i--) {
            if (state.contains("chosen_" + RANKS[i])) return i + 1;
        }
        return 0;
    }

    public static void clearTransient(ServerPlayer player) {
        ACTIVE.remove(player.getUUID());
        player.getPersistentData().remove(WARD);
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("pvespecial")
                .executes(ctx -> {
                    CombatAbilities.press(ctx.getSource().getPlayerOrException(), 2);
                    return 1;
                })
                .then(Commands.literal("tripwire").executes(ctx -> RedesignCombat.placeTripwire(ctx.getSource().getPlayerOrException())))
                .then(Commands.literal("status").executes(ctx -> CombatAbilities.status(ctx.getSource().getPlayerOrException())))
                .then(Commands.literal("e").executes(ctx -> commandCast(ctx.getSource().getPlayerOrException(), 0)))
                .then(Commands.literal("q").executes(ctx -> commandCast(ctx.getSource().getPlayerOrException(), 1)))
                .then(Commands.literal("x").executes(ctx -> commandCast(ctx.getSource().getPlayerOrException(), 2))));
    }

    private static int commandCast(ServerPlayer player, int slot) {
        CombatAbilities.press(player, slot);
        return 1;
    }

    private static boolean eligible(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && !SiegeClassSkills.attackerTeam(player);
    }

    static boolean executable(LivingEntity target) {
        return target instanceof Mob && SiegeClassSkills.enemy(target) && !target.getType().is(FORGE_BOSSES)
                && !HEAVY_TYPE.matcher(entityKey(target)).find() && !SkillTreeEvents.isCommander(target)
                && !SkillTreeEvents.isCommanderRecruit(target) && !SkillTreeEvents.isGateSiegeTarget(target)
                && !PROTECTED.matcher(target.getName().getString().toLowerCase(Locale.ROOT)).find()
                && target.getTags().stream().noneMatch(tag -> PROTECTED.matcher(tag.toLowerCase(Locale.ROOT)).find());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level) || event.getAmount() <= 0) return;
        absorbWard(event, level);
        if (event.getAmount() <= 0) return;
        if (target instanceof ServerPlayer player) recordDefense(player, event);
        if (!SiegeClassSkills.enemy(target)) return;
        Entity direct = event.getSource().getDirectEntity();
        Entity source = event.getSource().getEntity();
        ServerPlayer player = source instanceof ServerPlayer serverPlayer ? serverPlayer
                : direct instanceof Projectile projectile && projectile.getOwner() instanceof ServerPlayer shooter ? shooter : null;
        if (player == null || !eligible(player)) return;
        if (player.getUUID().equals(EXECUTING.get(target.getUUID())) && executable(target)) {
            event.setAmount(Math.max(target.getHealth(), event.getAmount()));
            return;
        }
        if (GENERATED.get() || CombatAbilities.generated()) return;
        boolean melee = CombatAbilities.isMeleeHit(event, player);
        boolean arrow = genuineArrow(direct);
        boolean thrown = direct instanceof ThrowableProjectile || direct instanceof ThrownTrident
                || direct instanceof Projectile && (entityKey(direct).contains("boomerang") || entityKey(direct).contains("javelin"));
        String school = event.getSource() instanceof SpellDamageSource spell && spell.spell() != null
                && spell.spell().getSchoolType() != null ? spell.spell().getSchoolType().getId().getPath() : "";
        if (!melee && !arrow && !thrown && school.isEmpty()) return;
        if (arrow) resolveVolley(player, target, event);
        String id = specialization(player);
        int rank = passiveRank(player);
        if (rank == 0) return;
        switch (id) {
            case "great_knight", "sword_saint", "polearm_master", "landsknecht", "packmaster", "drake_rider" -> { return; }
            default -> { }
        }
        if (id.equals("dark_knight")) {
            if (melee && !CombatAbilities.deathStormActive(player))
                tryDeathMark(player, target, event, time(player), player.getRandom().nextFloat());
            return;
        }
        State state = state(player, id);
        long now = time(player);
        if (state.hitTick != now) {
            state.hitTick = now;
            state.hitTargets.clear();
        }
        if (state.hitTargets.size() >= 64 || !state.hitTargets.add(target.getUUID())) return;
        switch (id) {
            case "sword_saint" -> {
                if (melee && state.until > now && cooldown(player, id, 7)) {
                    state.until = 0;
                    scale(event, 8 + 4 * rank);
                }
            }
            case "polearm_master" -> {
                if (melee && player.isSprinting() && cooldown(player, id, 5))
                    effect(target, MobEffects.MOVEMENT_SLOWDOWN, rank >= 3 ? 40 : 20);
            }
            case "landsknecht" -> {
                if (melee && count(state, target.getUUID(), now) >= 3 && cooldown(player, id, 6)) {
                    state.count = 0;
                    scale(event, 7 + 3 * rank);
                }
            }
            case "monster_hunter" -> {
                if (melee && !executable(target) && cooldown(player, id, 12)) add(event, heavy(target, rank + 1));
            }
            case "drake_rider" -> {
                if (melee && state.travel >= (player.isPassenger() ? 4 : 6) && cooldown(player, id, 9)) {
                    push(target, player.position(), (10 + 5 * rank) / 100.0);
                    state.travel = 0;
                }
            }
            case "sapper" -> {
                if ((melee || arrow || thrown) && state.hasPoint(level, now) && target.distanceToSqr(state.point) <= 9) {
                    Vec3 point = state.point;
                    state.point = null;
                    add(event, rank + 2);
                    enemies(level, point, 3, 4, false).stream().filter(enemy -> enemy != target).limit(3)
                            .forEach(enemy -> extra(player, enemy, rank + 2, false));
                    level.sendParticles(ParticleTypes.EXPLOSION, point.x, point.y, point.z, 1, 0, 0, 0, 0);
                    feedback(player, id, "Detonated");
                }
            }
            case "blood_reaver" -> {
                if (melee && count(state, null, now) >= 4 && cooldown(player, id, 7)) {
                    state.count = 0;
                    player.heal(rank);
                }
            }
            case "dread_breaker" -> {
                if (melee && state.until > now && cooldown(player, id, 12)) {
                    state.until = 0;
                    scale(event, 8 + 4 * rank);
                    push(target, player.position(), 0.35);
                }
            }
            case "pyrostorm" -> {
                if ((school.equals("fire") || school.equals("lightning")) && cooldown(player, id, 10)) {
                    if (school.equals("fire")) {
                        add(event, rank + 1);
                        target.setSecondsOnFire(2);
                    } else chain(player, target, rank + 1);
                }
            }
            case "tidefrost" -> {
                if ((school.equals("ice") || school.equals("aqua")) && cooldown(player, id, 12)) {
                    for (LivingEntity enemy : enemies(level, target.position(), 3, 3, true)) {
                        if (school.equals("aqua")) push(enemy, target.position(), 0.45);
                        else effect(enemy, MobEffects.MOVEMENT_SLOWDOWN, 20 * (rank == 1 ? 1 : rank >= 4 ? 3 : 2));
                    }
                }
            }
            case "lightweaver" -> {
                if (school.equals("holy") && cooldown(player, id, 12)) ward(weakestAlly(player, false), rank + 1, now, 100);
            }
            case "wildspeaker" -> {
                if (school.equals("nature") && cooldown(player, id, 12))
                    enemies(level, target.position(), 3, 2, true).forEach(enemy -> effect(enemy, MobEffects.MOVEMENT_SLOWDOWN, rank < 3 ? 20 : 40));
            }
            case "bloodmancer" -> {
                if (school.equals("blood")) {
                    int hits = count(state, target.getUUID(), now);
                    if (hits == 3) {
                        show(level, target.position(), ParticleTypes.DAMAGE_INDICATOR);
                        feedback(player, id, "Mark ready");
                    }
                    if (hits >= 4 && cooldown(player, id, 9)) {
                        state.count = 0;
                        player.heal(rank);
                    }
                }
            }
            case "voidcaller" -> {
                if ((school.equals("ender") || school.equals("abyssal") || school.equals("eldritch")) && !SiegeClassSkills.ownsRiftAt(player, target.position())
                        && cooldown(player, id, 12)) {
                    for (LivingEntity enemy : enemies(level, target.position(), rank == 1 ? 2 : rank >= 4 ? 4 : 3, 3, true))
                        push(enemy, enemy.position().scale(2).subtract(target.position()), 0.46);
                }
            }
            case "arc_artillerist" -> {
                if (school.equals("technomancy") && count(state, null, now) >= 4 && cooldown(player, id, 10)) {
                    state.count = 0;
                    scale(event, 4 + 4 * rank);
                }
            }
            case "spellblade" -> {
                if (!school.isBlank()) state.until = now + 80;
                else if (melee && state.until > now && cooldown(player, id, 8)) {
                    state.until = 0;
                    scale(event, 4 + 4 * rank);
                }
            }
            case "invoker" -> {
                if (school.equals("evocation") && !SkillTreeServer.hasEquippedPassive(player, SkillTreeDefinitions.RIFT_CONVERGENCE)
                        && cooldown(player, id, 15)) add(event, rank + 1);
            }
            case "blade_dancer" -> {
                if (melee) {
                    String kind = player.getMainHandItem().getItem().getClass().getName();
                    if (state.until <= now) {
                        state.kind = "";
                        state.count = 0;
                    }
                    if (!kind.equals(state.kind)) {
                        state.kind = kind;
                        state.until = now + 120;
                        if (++state.count >= 3 && cooldown(player, id, 7)) {
                            state.count = 0;
                            scale(event, 6 + 3 * rank);
                        }
                    }
                }
            }
            default -> { /* Active, defensive or cast-triggered specialization. */ }
        }
    }

    static void tryDeathMark(ServerPlayer player, LivingEntity target, LivingDamageEvent event, long now, float roll) {
        if (roll >= DEATH_MARK_CHANCE + .02F * paidLevels(player, 0) || !target.isAlive() || DEATH_EXECUTIONS.containsKey(target.getUUID())) return;
        mark(player, target, event, now);
    }

    static boolean hasDeathMark(LivingEntity target) {
        return target.getPersistentData().getLong(DEATH_MARK) > target.level().getGameTime();
    }

    static void applyAbilityMark(ServerPlayer player, LivingEntity target) {
        if (target.isAlive() && SiegeClassSkills.enemy(target) && !DEATH_EXECUTIONS.containsKey(target.getUUID()))
            mark(player, target, null, time(player));
    }

    static void banish(ServerPlayer player, LivingEntity target, LivingDamageEvent event) {
        if (!target.isAlive() || DEATH_EXECUTIONS.containsKey(target.getUUID())) return;
        if (event != null) event.setAmount(Math.max(event.getAmount(), target.getHealth()));
        DEATH_EXECUTIONS.put(target.getUUID(), new DeathExecution(player, target,
                event == null ? player.damageSources().indirectMagic(player, player) : event.getSource()));
    }

    private static void mark(ServerPlayer player, LivingEntity target, LivingDamageEvent event, long now) {
        CompoundTag data = target.getPersistentData();
        if (data.getLong(DEATH_MARK) > now) {
            data.remove(DEATH_MARK);
            banish(player, target, event);
            return;
        }
        data.putLong(DEATH_MARK, now + DEATH_MARK_TICKS);
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, DEATH_MARK_TICKS, 0, false, true));
        show(player.serverLevel(), target.position(), ParticleTypes.SOUL);
        feedback(player, "dark_knight", "Marked " + target.getName().getString() + " for 30s (1/2)");
    }

    @SubscribeEvent
    public static void finishDeathMarks(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || DEATH_EXECUTIONS.isEmpty()) return;
        List<DeathExecution> completed = List.copyOf(DEATH_EXECUTIONS.values());
        var audible = new java.util.HashSet<UUID>();
        DEATH_EXECUTIONS.clear();
        for (DeathExecution entry : completed) {
            LivingEntity target = entry.target();
            if (target.isAlive()) {
                // A boss phase or revival can absorb the credited hit. Finish the original damage source's kill.
                target.setHealth(0);
                target.die(entry.source());
            }
            if (!target.isAlive() && target.level() instanceof ServerLevel level) {
                show(level, target.position(), ParticleTypes.SOUL_FIRE_FLAME);
                boolean holy = specialization(entry.player()).equals("holy_knight");
                if (!holy) {
                    CombatAbilities.deathMarkCue(level, target.position(), target.getId());
                    if (audible.add(entry.player().getUUID())) {
                        level.playSound(null, net.minecraft.core.BlockPos.containing(target.position()),
                                net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, .83F);
                    }
                }
                feedback(entry.player(), holy ? "holy_knight" : "dark_knight",
                        (holy ? "BANISHED" : "DEATH MARK EXECUTION") + " | " + target.getName().getString());
            }
        }
    }

    private record DeathExecution(ServerPlayer player, LivingEntity target, DamageSource source) {}

    private static void recordDefense(ServerPlayer player, LivingDamageEvent event) {
        if (!eligible(player) || rank(player) == 0 || !(event.getSource().getEntity() instanceof LivingEntity enemy)
                || !SiegeClassSkills.enemy(enemy)) return;
        String id = specialization(player);
        if (id.equals("dread_breaker") && event.getAmount() >= player.getMaxHealth() * 0.20f) {
            state(player, id).until = time(player) + 120;
        }
    }

    static void pierce(LivingHurtEvent event, LivingEntity target, float fraction) {
        float armor = target.getArmorValue();
        if (armor <= 0) return;
        float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float amount = event.getAmount();
        float goal = CombatRules.getDamageAfterAbsorb(amount, armor * (1 - fraction), toughness);
        float low = amount;
        float high = amount * 2;
        for (int i = 0; i < 12; i++) {
            float mid = (low + high) / 2;
            if (CombatRules.getDamageAfterAbsorb(mid, armor, toughness) < goal) low = mid;
            else high = mid;
        }
        event.setAmount((low + high) / 2);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void shield(ShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !eligible(player) || rank(player) == 0
                || event.getBlockedDamage() <= 0 || !(event.getDamageSource().getEntity() instanceof LivingEntity enemy)
                || !SiegeClassSkills.enemy(enemy)) return;
        String id = specialization(player);
        if (id.equals("holy_knight") && cooldown(player, id, 12)) ward(weakestAlly(player, false), passiveRank(player) + 2, time(player), 100);
    }

    static boolean shieldRelay(ServerPlayer player, LivingEntity ally) {
        int rank = passiveRank(player);
        if (!specialization(player).equals("holy_knight") || rank <= 0 || !cooldown(player, "holy_knight", 12)) {
            return false;
        }
        ward(ally, rank + 2, time(player), 100);
        return true;
    }

    static int riftBonus(ServerPlayer player) {
        return rank(player) > 0 && specialization(player).equals("invoker") ? passiveRank(player) + 1 : 0;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void cast(SpellOnCastEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !eligible(player) || event.getSchoolType() == null) return;
        int rank = passiveRank(player);
        if (rank == 0) return;
        String id = specialization(player);
        String school = event.getSchoolType().getId().getPath();
        if (id.equals("machinist") && school.equals("technomancy") && cooldown(player, id, 12))
            ward(weakestAlly(player, true), rank + 1, time(player), 100);
        if (id.equals("lightweaver") && school.equals("holy")
                && (event.getSpellId().contains("heal") || event.getSpellId().contains("blessing")) && cooldown(player, id, 12))
            ward(weakestAlly(player, false), rank + 1, time(player), 100);
    }

    @SubscribeEvent
    public static void launch(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel) || !(event.getEntity() instanceof Projectile arrow)
                || arrow.getPersistentData().contains(SHOT) || !genuineArrow(arrow)
                || !(arrow.getOwner() instanceof ServerPlayer player) || rank(player) == 0) return;
        CompoundTag shot = new CompoundTag();
        shot.putDouble("x", arrow.getX());
        shot.putDouble("y", arrow.getY());
        shot.putDouble("z", arrow.getZ());
        shot.putBoolean("bolt", arrow instanceof AbstractArrow a && a.shotFromCrossbow()
                || player.getMainHandItem().getItem() instanceof CrossbowItem || player.getOffhandItem().getItem() instanceof CrossbowItem);
        arrow.getPersistentData().put(SHOT, shot);
        RangerDuelistAbilities.launch(arrow, player);
        if (arrow instanceof AbstractArrow projectile)
            RedesignCombat.arrowLaunch(player, projectile, shot.getBoolean("bolt"));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        State state = ACTIVE.get(player.getUUID());
        if (state == null && !specialization(player).equals("drake_rider")) return;
        if (!eligible(player) || (state != null && !state.id.equals(specialization(player)))) {
            clearTransient(player);
            return;
        }
        if (state == null) state = state(player, "drake_rider");
        ServerLevel level = player.serverLevel();
        long now = time(player);
        if (state.id.equals("drake_rider")) {
            Vec3 pos = player.position();
            if (!(player.isPassenger() || player.isSprinting()) || state.level != level) state.travel = 0;
            else if (state.lastPosition != null) {
                double distance = state.lastPosition.distanceTo(pos);
                state.travel = distance > 2 ? 0 : Math.min(6, state.travel + distance);
            }
            state.lastPosition = pos;
            state.level = level;
        }
        if (state.point != null && !state.hasPoint(level, now)) state.point = null;
        if (state.platingUntil > 0 && (state.platingUntil <= now || !player.getPersistentData().contains(WARD))) {
            state.platingUntil = 0;
            enemies(level, player.position(), 3, 3, true).forEach(enemy -> push(enemy, player.position(), 0.5));
            feedback(player, state.id, "Ward released");
        }
        if (state.point != null && state.id.equals("trapmaster") && now % 4 == 0) {
            List<LivingEntity> victims = enemies(level, state.point, 1.8, 3, true);
            if (!victims.isEmpty()) {
                state.point = null;
                victims.forEach(enemy -> effect(enemy, MobEffects.MOVEMENT_SLOWDOWN, passiveRank(player) >= 3 ? 60 : 40));
                feedback(player, state.id, "Triggered");
            }
        }
        if (!state.marks.isEmpty() && state.until <= now) state.marks.clear();
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clearTransient(player);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) clearTransient(player);
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        ACTIVE.clear();
        EXECUTING.clear();
        DEATH_EXECUTIONS.clear();
    }

    private static int activate(ServerPlayer player) {
        if (!eligible(player)) return 0;
        String id = specialization(player);
        int rank = passiveRank(player);
        if (rank == 0) return tell(player, "Choose a specialization at B.");
        if (!ready(player, id)) return tell(player, "Specialization is on cooldown.");
        State state = state(player, id);
        ServerLevel level = player.serverLevel();
        long now = time(player);
        switch (id) {
            case "packmaster" -> {
                cooldown(player, id, 18);
                List<AbstractRecruitEntity> allies = level.getEntitiesOfClass(AbstractRecruitEntity.class,
                        player.getBoundingBox().inflate(10), recruit -> recruit.isAlive() && recruit.isOwnedBy(player)
                                && SiegeClassSkills.allied(player, recruit) && recruit.distanceToSqr(player) <= 100)
                        .stream().sorted(Comparator.comparingDouble(player::distanceToSqr)).limit(2).toList();
                if (allies.isEmpty()) effect(player, MobEffects.DAMAGE_BOOST, 20 * (rank + 2));
                else allies.forEach(recruit -> effect(recruit, MobEffects.DAMAGE_BOOST, 20 * (rank + 2)));
                return tell(player, "Pack Focus");
            }
            case "trapmaster" -> { return RedesignCombat.placeTripwire(player); }
            case "sapper" -> {
                HitResult hit = player.pick(10, 0, false);
                if (hit.getType() == HitResult.Type.MISS || !level.hasChunkAt(BlockPos.containing(hit.getLocation())))
                    return tell(player, "Aim at a loaded block within 10 blocks.");
                cooldown(player, id, id.equals("sapper") ? 20 : 18);
                state.point = hit.getLocation();
                state.level = level;
                state.pointUntil = now + 160;
                show(level, state.point, ParticleTypes.ENCHANT);
                return tell(player, id.equals("sapper") ? "Breach Charge placed" : "Tripwire placed");
            }
            case "iron_engineer" -> {
                cooldown(player, id, 20);
                ward(player, rank + 2, now, 100);
                state.platingUntil = now + 100;
                return tell(player, "Field Plating active");
            }
            default -> {
                return tell(player, "This specialization activates automatically. Use /pvespecial status.");
            }
        }
    }

    static void ward(LivingEntity target, float amount, long now, int duration) {
        CompoundTag data = target.getPersistentData();
        CompoundTag old = data.getCompound(WARD);
        if (old.getLong("ends") > now && old.getFloat("hp") > amount) return;
        CompoundTag ward = new CompoundTag();
        ward.putFloat("hp", amount);
        ward.putLong("ends", now + duration);
        data.put(WARD, ward);
        if (target.level() instanceof ServerLevel level) show(level, target.position(), ParticleTypes.END_ROD);
    }

    private static void absorbWard(LivingDamageEvent event, ServerLevel level) {
        CompoundTag data = event.getEntity().getPersistentData();
        if (!data.contains(WARD)) return;
        CompoundTag ward = data.getCompound(WARD);
        if (ward.getLong("ends") <= level.getServer().overworld().getGameTime()) {
            data.remove(WARD);
            return;
        }
        float absorbed = Math.min(event.getAmount(), ward.getFloat("hp"));
        event.setAmount(event.getAmount() - absorbed);
        float remaining = ward.getFloat("hp") - absorbed;
        if (remaining <= 0) data.remove(WARD);
        else ward.putFloat("hp", remaining);
    }

    private static LivingEntity weakestAlly(ServerPlayer player, boolean recruitOnly) {
        return player.serverLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(8),
                target -> SiegeClassSkills.allied(player, target) && target.distanceToSqr(player) <= 64
                        && (!recruitOnly || SkillTreeEvents.isDefenderRecruit(target)))
                .stream().min(recruitOnly ? Comparator.comparingDouble(player::distanceToSqr)
                        : Comparator.comparingDouble(target -> target.getHealth() / target.getMaxHealth())).orElse(player);
    }

    private static void setVolley(ServerPlayer player, LivingEntity target, long now, int bonus) {
        CompoundTag mark = new CompoundTag();
        mark.putUUID("owner", player.getUUID());
        mark.putLong("ends", now + 100);
        mark.putInt("damage", bonus);
        target.getPersistentData().put(VOLLEY, mark);
    }

    private static void resolveVolley(ServerPlayer shooter, LivingEntity target, LivingDamageEvent event) {
        CompoundTag data = target.getPersistentData();
        if (!data.contains(VOLLEY)) return;
        CompoundTag mark = data.getCompound(VOLLEY);
        if (mark.getLong("ends") <= time(shooter) || !mark.hasUUID("owner")) {
            data.remove(VOLLEY);
            return;
        }
        ServerPlayer owner = shooter.server.getPlayerList().getPlayer(mark.getUUID("owner"));
        if (owner == null || owner.level() != shooter.level() || !eligible(owner)) return;
        boolean solo = owner == shooter && shooter.server.getPlayerList().getPlayers().stream()
                .noneMatch(peer -> peer != shooter && peer.level() == shooter.level() && SiegeClassSkills.allied(shooter, peer));
        if (!solo && !SiegeClassSkills.allied(owner, shooter)) return;
        data.remove(VOLLEY);
        add(event, mark.getInt("damage"));
        feedback(owner, "volley_captain", "Mark consumed by " + shooter.getScoreboardName());
    }

    private static void chain(ServerPlayer player, LivingEntity target, int damage) {
        enemies(player.serverLevel(), target.position(), 3, 2, false).stream().filter(enemy -> enemy != target)
                .findFirst().ifPresent(enemy -> extra(player, enemy, damage, false));
    }

    private static List<LivingEntity> enemies(ServerLevel level, Vec3 center, double radius, int max, boolean light) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                target -> target.isAlive() && SiegeClassSkills.enemy(target) && target.distanceToSqr(center) <= radius * radius
                        && (!light || SiegeClassSkills.lightMob(target) && executable(target))).stream()
                .sorted(Comparator.comparingDouble(target -> target.distanceToSqr(center))).limit(max).toList();
    }

    private static void extra(ServerPlayer player, LivingEntity target, float damage, boolean execute) {
        if (damage <= 0 || !target.isAlive()) return;
        if (execute) EXECUTING.put(target.getUUID(), player.getUUID());
        GENERATED.set(true);
        try {
            target.hurt(player.damageSources().indirectMagic(player, player), damage);
        } finally {
            GENERATED.remove();
            if (execute) EXECUTING.remove(target.getUUID());
        }
    }

    private static double shotDistance(Entity arrow, LivingEntity target) {
        CompoundTag shot = arrow.getPersistentData().getCompound(SHOT);
        return shot.contains("x") ? target.distanceToSqr(shot.getDouble("x"), shot.getDouble("y"), shot.getDouble("z")) : 0;
    }

    private static boolean genuineArrow(Entity entity) {
        if (entity instanceof AbstractArrow arrow) return !SkillTreeEvents.isGeneratedArcherArrow(arrow) && !(arrow instanceof ThrownTrident);
        return entity instanceof Projectile && (entityKey(entity).contains("arrow") || entityKey(entity).contains("bolt"));
    }

    private static boolean bolt(Entity entity) {
        return entity instanceof AbstractArrow arrow && arrow.shotFromCrossbow()
                || entity != null && (entity.getPersistentData().getCompound(SHOT).getBoolean("bolt") || entityKey(entity).contains("bolt"));
    }

    private static String entityKey(Entity entity) {
        var id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return id == null ? "" : id.getPath();
    }

    private static String weapon(ServerPlayer player) {
        var id = ForgeRegistries.ITEMS.getKey(player.getMainHandItem().getItem());
        return id == null ? "" : id.getPath();
    }

    private static boolean isBehind(ServerPlayer player, LivingEntity target) {
        Vec3 facing = target.getLookAngle().multiply(1, 0, 1).normalize();
        return facing.dot(player.position().subtract(target.position()).multiply(1, 0, 1).normalize()) < -0.45;
    }

    private static void effect(LivingEntity target, MobEffect effect, int ticks) {
        target.addEffect(new MobEffectInstance(effect, ticks, 0, false, true));
    }

    private static void push(LivingEntity target, Vec3 origin, double strength) {
        Vec3 away = target.position().subtract(origin).multiply(1, 0, 1).normalize().scale(strength);
        target.push(away.x, 0.10, away.z);
        target.hurtMarked = true;
    }

    private static void show(ServerLevel level, Vec3 pos, net.minecraft.core.particles.ParticleOptions particle) {
        level.sendParticles(particle, pos.x, pos.y + 0.85, pos.z, 10, 0.24, 0.25, 0.24, 0.02);
    }

    private static int count(State state, UUID target, long now) {
        if (state.until <= now || target != null && !target.equals(state.target)) {
            state.count = 0;
            state.until = now + 120;
            state.target = target;
        }
        return ++state.count;
    }

    private static float heavy(LivingEntity target, float amount) {
        return Math.min(amount, target.getMaxHealth() * 0.02f);
    }

    private static void add(LivingDamageEvent event, float amount) {
        event.setAmount(event.getAmount() + amount);
    }

    private static void scale(LivingDamageEvent event, int percent) {
        add(event, event.getAmount() * percent / 100f);
    }

    private static long time(ServerPlayer player) {
        return player.server.overworld().getGameTime();
    }

    private static long expires(ServerPlayer player, String id) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(TIMERS).getLong(id);
    }

    private static boolean ready(ServerPlayer player, String id) {
        return expires(player, id) <= time(player);
    }

    private static boolean cooldown(ServerPlayer player, String id, int seconds) {
        if (!ready(player, id)) return false;
        CompoundTag root = player.getPersistentData();
        CompoundTag saved = root.getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag timers = saved.getCompound(TIMERS);
        timers.putLong(id, time(player) + seconds * 20L);
        saved.put(TIMERS, timers);
        root.put(Player.PERSISTED_NBT_TAG, saved);
        switch (id) {
            case "packmaster", "sapper", "trapmaster", "iron_engineer", "assassin" -> {
                // These active skills report their own result.
            }
            default -> feedback(player, id, "Triggered");
        }
        return true;
    }

    private static State state(ServerPlayer player, String id) {
        return ACTIVE.compute(player.getUUID(), (key, value) -> value == null || !id.equals(value.id) ? new State(id) : value);
    }

    private static void feedback(ServerPlayer player, String id, String result) {
        var spec = SpecializationData.definition(id);
        if (spec == null || player.hasDisconnected()) return;
        if (!result.startsWith("DEATH MARK EXECUTION"))
            player.playNotifySound(id.equals("dark_knight") ? net.minecraft.sounds.SoundEvents.WITHER_AMBIENT
                            : net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                    net.minecraft.sounds.SoundSource.PLAYERS, .52F, id.equals("dark_knight") ? 1.1F : 1.32F);
        int stage = paidLevels(player, 0);
        if (stage > 0 && specialization(player).equals(id)) {
            long now = time(player);
            State data = state(player, id);
            if (now >= data.nextEvolutionVisual) {
                data.nextEvolutionVisual = now + 12;
                var kit = com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit(id);
                if (!kit.isEmpty()) {
                    var shape = com.rabpitz.classskilltree.data.CombatChoreography.profile(id, 0).motif();
                    CombatAbilities.evolutionCue(player.serverLevel(), player.position(), player.getYRot(),
                            2 + stage * .7F, shape, kit.get(0).color(), 14,
                            com.rabpitz.classskilltree.network.CombatPackets.Motion.ASCEND, stage);
                }
            }
        }
        player.displayClientMessage(Component.literal(spec.ability()).withStyle(ChatFormatting.GOLD)
                .append(Component.literal(" | " + result).withStyle(ChatFormatting.WHITE)), true);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && specialization(player).equals("great_knight") && rank(player) > 0) {
            feedback(player, "great_knight", "Always Active");
        }
    }

    private static int tell(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal(message), true);
        return 1;
    }

    private static final class State {
        final String id;
        final LinkedHashSet<UUID> marks = new LinkedHashSet<>();
        final java.util.HashSet<UUID> hitTargets = new java.util.HashSet<>();
        long hitTick = Long.MIN_VALUE;
        long nextEvolutionVisual;
        long until;
        long pointUntil;
        long platingUntil;
        int count;
        UUID target;
        String kind = "";
        Vec3 point;
        Vec3 lastPosition;
        double travel;
        ServerLevel level;

        State(String id) {
            this.id = id;
        }

        boolean hasPoint(ServerLevel current, long now) {
            return point != null && level == current && pointUntil > now && current.hasChunkAt(BlockPos.containing(point));
        }
    }
}
