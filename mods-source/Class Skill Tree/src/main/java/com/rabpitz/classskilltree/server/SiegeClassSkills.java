package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.ClassSkillTree;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ClassSkillTree.MOD_ID)
public final class SiegeClassSkills {
    private static final int RELAY_COOLDOWN = 25 * 20;
    private static final int RELAY_PROTECTION = 5 * 20;
    private static final int RIFT_COOLDOWN = 40 * 20;
    private static final int RIFT_DURATION = 2 * 20;
    private static final int IMBUE_REACTION_COOLDOWN = 50;
    private static final int IMBUE_HITS = 3;
    private static final int PULSE_PERIOD = 4;
    private static final int TARGET_CAP = 12;
    private static final double RIFT_RADIUS = 6.0;
    private static final String RELAY_READY = "CST_ShieldRelayReady";
    private static final String RIFT_READY = "CST_RiftConvergenceReady";
    private static final String IMBUE_READY = "CST_ImbueReactionReady";
    private static final String IMBUE_COUNT = "CST_ImbueHits";

    private static final Map<UUID, Entity> SWINGS = new HashMap<>();
    private static final List<ImbuedStrike> STRIKES = new ArrayList<>();
    private static final Map<UUID, Rift> RIFTS = new HashMap<>();
    private static final System.Logger LOGGER = System.getLogger(SiegeClassSkills.class.getName());

    private SiegeClassSkills() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("siegeskill")
                .executes(command -> cast(command.getSource().getPlayerOrException()))
                .then(Commands.literal("status").executes(command -> status(command.getSource().getPlayerOrException()))));
    }

    static int cast(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator() || attackerTeam(player)) return 0;
        return switch (SkillTreeServer.path(player)) {
            case "warrior" -> SkillTreeServer.hasEquippedPassive(player, SkillTreeDefinitions.SHIELD_RELAY)
                    ? shieldRelay(player) : tell(player, "Unlock and equip Shield Relay in the Warrior tree.");
            case "mage" -> SkillTreeServer.hasEquippedPassive(player, SkillTreeDefinitions.RIFT_CONVERGENCE)
                    ? startRift(player) : tell(player, "Unlock and equip Rift Convergence in the Mage tree.");
            default -> tell(player, "This key casts Shield Relay for Warriors or Rift Convergence for Mages.");
        };
    }

    private static int status(ServerPlayer player) {
        return switch (SkillTreeServer.path(player)) {
            case "warrior" -> tell(player, "Shield Relay: "
                    + skillStatus(player, SkillTreeDefinitions.SHIELD_RELAY, RELAY_READY));
            case "mage" -> {
                Affinity element = focus(player).element;
                String reaction = element.reacts() && Integration.applyAura != null
                        ? player.getPersistentData().getInt(IMBUE_COUNT) + "/" + IMBUE_HITS
                        : "unavailable for this imbue";
                String imbue = SkillTreeServer.hasEquippedPassive(player, SkillTreeDefinitions.SPELL_IMBUE)
                        ? element.id + " | Reaction: " + reaction : "Not equipped";
                yield tell(player, "Rift Convergence: "
                        + skillStatus(player, SkillTreeDefinitions.RIFT_CONVERGENCE, RIFT_READY)
                        + " | Spell Imbue: " + imbue);
            }
            default -> tell(player, "Choose the Warrior or Mage path to use these skills.");
        };
    }

    private static String skillStatus(ServerPlayer player, String id, String cooldownKey) {
        return SkillTreeServer.hasEquippedPassive(player, id) ? readyText(player, cooldownKey) : "Not equipped";
    }

    static int cooldownSeconds(ServerPlayer player, String id) {
        return (cooldownTicks(player, id) + 19) / 20;
    }

    static int cooldownTicks(ServerPlayer player, String id) {
        String key = switch (id) {
            case SkillTreeDefinitions.SHIELD_RELAY -> RELAY_READY;
            case SkillTreeDefinitions.RIFT_CONVERGENCE -> RIFT_READY;
            case SkillTreeDefinitions.SPELL_IMBUE -> IMBUE_READY;
            default -> throw new IllegalArgumentException("Unknown siege ability " + id);
        };
        return (int) Math.max(0, player.getPersistentData().getLong(key) - clock(player));
    }

    private static int shieldRelay(ServerPlayer player) {
        if (!ready(player, RELAY_READY)) return tell(player, "Shield Relay: " + readyText(player, RELAY_READY));
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 end = player.pick(14, 0, false).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, eye, end,
                new AABB(eye, end).inflate(1), entity -> entity instanceof LivingEntity ally && allied(player, ally));
        if (hit == null) return tell(player, "Aim at an allied player or Recruit within 14 blocks.");
        LivingEntity ally = (LivingEntity) hit.getEntity();
        Vec3 landing = safeLanding(player, ally);
        if (landing == null) return tell(player, "No safe landing spot beside that ally.");

        startCooldown(player, RELAY_READY, RELAY_PROTECTION + RELAY_COOLDOWN);
        CombatAbilities.directTreeCast(player, SkillTreeDefinitions.SHIELD_RELAY, RELAY_PROTECTION, RELAY_COOLDOWN);
        player.stopRiding();
        player.teleportTo(landing.x, landing.y, landing.z);
        player.fallDistance = 0;
        ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, RELAY_PROTECTION, 1, false, true));
        boolean wardOfDawn = SiegeSpecializations.shieldRelay(player, ally);
        for (LivingEntity target : enemies(level, ally.position(), 4)) {
            if (!lightMob(target)) continue;
            Vec3 away = target.position().subtract(ally.position()).multiply(1, 0, 1).normalize().scale(0.75);
            target.push(away.x, 0.18, away.z);
            target.hurtMarked = true;
        }
        particles(level, ParticleTypes.END_ROD, ally.position().add(0, 1, 0), 22);
        level.playSound(null, ally.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1, 0.8F);
        return tell(player, "Shield Relay protected " + ally.getName().getString() + " for 5s."
                + (wardOfDawn ? " | Ward of Dawn triggered" : ""));
    }

    private static Vec3 safeLanding(ServerPlayer player, LivingEntity ally) {
        ServerLevel level = player.serverLevel();
        BlockPos feet = ally.blockPosition();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int dy : new int[]{0, 1, -1}) {
                BlockPos spot = feet.relative(direction).above(dy);
                BlockPos below = spot.below();
                if (!level.hasChunkAt(spot) || !level.getWorldBorder().isWithinBounds(spot)
                        || !level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                        || !level.getFluidState(spot).isEmpty()) continue;
                Vec3 pos = Vec3.atBottomCenterOf(spot);
                AABB box = player.getBoundingBox().move(pos.subtract(player.position()));
                if (level.noCollision(player, box) && !level.containsAnyLiquid(box)) return pos;
            }
        }
        return null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void armImbue(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity target
                && enemy(target) && !player.isSpectator() && !attackerTeam(player) && !player.getMainHandItem().isEmpty()
                && player.getMainHandItem().getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE)
                && SkillTreeServer.hasEquippedPassive(player, SkillTreeDefinitions.SPELL_IMBUE)) {
            SWINGS.put(player.getUUID(), target);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void confirmedDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (event.getAmount() <= 0 || !(target.level() instanceof ServerLevel level) || !enemy(target)) return;
        Entity source = event.getSource().getEntity();
        if (event.getSource() instanceof SpellDamageSource spell && spell.spell() != null && spell.spell().getSchoolType() != null) {
            ResourceLocation school = spell.spell().getSchoolType().getId();
            if (school != null) tuneRifts(level, source, target, Affinity.fromSchool(school.getPath()));
        }
        if (!(source instanceof ServerPlayer player) || event.getSource().getDirectEntity() != player
                || !CombatAbilities.isMeleeHit(event, player) || !SWINGS.remove(player.getUUID(), target)) return;

        Focus focus = focus(player);
        Affinity element = focus.element;
        double fraction = Mth.clamp(0.10 * focus.power, 0.02, 0.45);
        float extra = (float) Math.min(12, event.getAmount() * fraction * resistanceFactor(target, element));
        if (extra <= 0) return;
        event.setAmount(event.getAmount() + extra);
        particles(level, element.particle, target.position().add(0, 0.8, 0), 5);
        tuneRifts(level, player, target, element);
        if (!element.reacts() || Integration.applyAura == null) return;

        CompoundTag state = player.getPersistentData();
        int hits = Math.min(IMBUE_HITS, state.getInt(IMBUE_COUNT) + 1);
        if (hits == IMBUE_HITS && ready(player, IMBUE_READY)) {
            state.putInt(IMBUE_COUNT, 0);
            startCooldown(player, IMBUE_READY, IMBUE_REACTION_COOLDOWN);
            STRIKES.add(new ImbuedStrike(player, target, element, extra));
        } else {
            state.putInt(IMBUE_COUNT, hits);
        }
    }

    private static int startRift(ServerPlayer player) {
        if (!ready(player, RIFT_READY)) return tell(player, "Rift Convergence: " + readyText(player, RIFT_READY));
        ServerLevel level = player.serverLevel();
        Vec3 center = player.pick(12, 0, false).getLocation();
        if (!level.hasChunkAt(BlockPos.containing(center))) return tell(player, "Aim at a loaded area.");
        if (enemies(level, center, RIFT_RADIUS).isEmpty()) return tell(player, "Aim the rift near siege enemies.");

        Affinity element = focus(player).element;
        startCooldown(player, RIFT_READY, RIFT_DURATION + RIFT_COOLDOWN);
        CombatAbilities.directTreeCast(player, SkillTreeDefinitions.RIFT_CONVERGENCE, RIFT_DURATION, RIFT_COOLDOWN);
        RIFTS.put(player.getUUID(), new Rift(player, level, center, clock(player) + RIFT_DURATION, element));
        particles(level, ParticleTypes.PORTAL, center, 24);
        level.playSound(null, BlockPos.containing(center), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 0.8F);
        return tell(player, "Rift Convergence opened. Land a spell inside to tune its final burst.");
    }

    private static void tuneRifts(ServerLevel level, Entity attacker, LivingEntity target, Affinity element) {
        if (element == null || !(attacker instanceof LivingEntity ally) || enemy(ally)) return;
        for (Rift rift : RIFTS.values()) {
            if (rift.level == level && target.distanceToSqr(rift.center) <= RIFT_RADIUS * RIFT_RADIUS
                    && (ally == rift.owner || allied(rift.owner, ally))) rift.element = element;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        SWINGS.clear();
        if (!STRIKES.isEmpty()) {
            List<ImbuedStrike> queued = List.copyOf(STRIKES);
            STRIKES.clear();
            for (ImbuedStrike strike : queued) {
                if (strike.target.isAlive() && strike.target.level() == strike.owner.level()) {
                    applyAura(strike.target, strike.element, strike.owner, strike.amount, "spell_imbue");
                }
            }
        }
        Iterator<Rift> iterator = RIFTS.values().iterator();
        while (iterator.hasNext()) {
            Rift rift = iterator.next();
            if (rift.owner.isRemoved() || !rift.owner.isAlive() || rift.owner.level() != rift.level) {
                iterator.remove();
            } else if (clock(rift.owner) >= rift.expires) {
                iterator.remove();
                burst(rift);
            } else if (clock(rift.owner) % PULSE_PERIOD == 0) {
                pull(rift);
            }
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        SWINGS.clear();
        STRIKES.clear();
        RIFTS.clear();
    }

    @SubscribeEvent
    public static void keepCooldowns(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompoundTag old = event.getOriginal().getPersistentData();
        CompoundTag state = player.getPersistentData();
        for (String key : List.of(RELAY_READY, RIFT_READY, IMBUE_READY)) {
            if (old.contains(key)) state.putLong(key, old.getLong(key));
        }
    }

    private static void pull(Rift rift) {
        for (LivingEntity target : enemies(rift.level, rift.center, RIFT_RADIUS)) {
            if (!lightMob(target)) continue;
            Vec3 delta = rift.center.subtract(target.position());
            Vec3 motion = delta.normalize().scale(Math.min(0.32, delta.length() * 0.20));
            target.push(motion.x, Mth.clamp(motion.y, -0.08, 0.09), motion.z);
            target.hurtMarked = true;
        }
        particles(rift.level, rift.element.particle, rift.center, 10);
    }

    private static void burst(Rift rift) {
        Affinity element = rift.element;
        double baseDamage = Mth.clamp(5 * power(rift.owner, element), 2, 15);
        particles(rift.level, element.particle, rift.center, 36);
        rift.level.playSound(null, BlockPos.containing(rift.center), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 0.7F);
        int firstTargetBonus = SiegeSpecializations.riftBonus(rift.owner);
        boolean echoTriggered = false;
        for (LivingEntity target : enemies(rift.level, rift.center, RIFT_RADIUS)) {
            float damage = (float) ((baseDamage + firstTargetBonus) * resistanceFactor(target, element));
            boolean landed = damage > 0 && target.hurt(rift.level.damageSources().indirectMagic(rift.owner, rift.owner), damage);
            if (landed && firstTargetBonus > 0) {
                echoTriggered = true;
                firstTargetBonus = 0;
            }
            if (!landed || !target.isAlive()) continue;
            int slow = element == Affinity.CRYO && lightMob(target) ? 6 : 0;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slow > 0 ? 55 : 20, slow, false, true));
            if (element == Affinity.FIRE) target.setSecondsOnFire(3);
            applyAura(target, element, rift.owner, damage, "rift_convergence");
        }
        if (element == Affinity.LIGHTNING) {
            for (LivingEntity target : rift.level.getEntitiesOfClass(LivingEntity.class, new AABB(rift.center, rift.center).inflate(9),
                            target -> target.isAlive() && enemy(target) && target.distanceToSqr(rift.center) > RIFT_RADIUS * RIFT_RADIUS
                                    && target.distanceToSqr(rift.center) <= 81).stream()
                    .sorted(Comparator.comparingDouble(target -> target.distanceToSqr(rift.center))).limit(3).toList()) {
                float damage = (float) (4 * resistanceFactor(target, element));
                if (damage > 0 && target.hurt(rift.level.damageSources().indirectMagic(rift.owner, rift.owner), damage) && target.isAlive()) {
                    applyAura(target, element, rift.owner, damage, "rift_lightning");
                    particles(rift.level, element.particle, target.position().add(0, 0.8, 0), 10);
                }
            }
        }
        tell(rift.owner, "Rift Convergence burst: " + element.id + (echoTriggered ? " | Rift Echo triggered" : ""));
    }

    static boolean ownsRiftAt(ServerPlayer player, Vec3 position) {
        Rift rift = RIFTS.get(player.getUUID());
        return rift != null && rift.level == player.level() && position.distanceToSqr(rift.center) <= RIFT_RADIUS * RIFT_RADIUS;
    }

    private static List<LivingEntity> enemies(ServerLevel level, Vec3 center, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                        target -> target.isAlive() && enemy(target) && target.distanceToSqr(center) <= radius * radius)
                .stream().sorted(Comparator.comparingDouble(target -> target.distanceToSqr(center))).limit(TARGET_CAP).toList();
    }

    static boolean enemy(LivingEntity target) {
        if (target instanceof Player || target.getTags().contains("PVEDefender")
                || target.getTags().contains("PveNecromancerEcho")
                || target.getTeam() != null && "Defender".equals(target.getTeam().getName())) return false;
        if (target.getTags().contains("PVEEnemy") || target.getTags().contains("PVERecruitEnemy")
                || target.getTags().contains("PVECustomRecruitEnemy") || attackerTeam(target)) return true;
        return target instanceof net.minecraft.world.entity.monster.Enemy
                && !(target instanceof net.minecraft.world.entity.OwnableEntity owned && owned.getOwnerUUID() != null);
    }

    static boolean undead(LivingEntity target) {
        return CombatEchoes.isEcho(target) || target.getMobType() == net.minecraft.world.entity.MobType.UNDEAD
                || target.isInvertedHealAndHarm();
    }

    static boolean attackerTeam(LivingEntity target) {
        return target.getTeam() != null && "Attacker".equals(target.getTeam().getName());
    }

    static boolean allied(ServerPlayer owner, LivingEntity target) {
        if (target == owner || !target.isAlive() || enemy(target)) return false;
        if (target instanceof Player player) {
            return !player.isSpectator() && (owner.getTeam() == null || target.getTeam() == null || owner.isAlliedTo(target))
                    && !attackerTeam(target);
        }
        return target.getTags().contains("PVEDefender") || target.getTeam() != null && "Defender".equals(target.getTeam().getName());
    }

    static boolean lightMob(LivingEntity target) {
        return target instanceof Mob && target.getBbWidth() <= 1.65F && target.getBbHeight() <= 3.0F
                && !target.getTags().contains("PVEBoss") && !target.getTags().contains("PVELord")
                && !target.getTags().stream().anyMatch(tag -> tag.endsWith("Commander")
                || tag.equals("PVEPirateCaptain") || tag.equals("PVEHexboundArchon") || tag.equals("PVEDragonMarshal"));
    }

    private static Focus focus(ServerPlayer player) {
        Affinity best = Affinity.FIRE;
        double score = Double.NEGATIVE_INFINITY;
        for (Affinity element : Affinity.ALL) {
            double candidate = power(player, element);
            if (candidate > score) {
                best = element;
                score = candidate;
            }
        }
        return new Focus(best, score);
    }

    static double specializationSpellPower(ServerPlayer player) {
        return focus(player).power();
    }

    private static double power(ServerPlayer player, Affinity element) {
        double spellPower = attribute(player, element.power, 1);
        int cards = cardBonus(player.serverLevel(), element.id);
        return spellPower * (1 + Mth.clamp(cards, -85, 300) / 100.0);
    }

    private static double resistanceFactor(LivingEntity target, Affinity element) {
        // Iron's school resistance uses 1.0 as neutral.
        return Mth.clamp(2 - Utils.softCapFormula(attribute(target, element.resistance, 1)), 0, 2);
    }

    private static double attribute(LivingEntity entity, ResourceLocation id, double fallback) {
        var attribute = ForgeRegistries.ATTRIBUTES.getValue(id);
        if (attribute == null) return fallback;
        var instance = entity.getAttribute(attribute);
        return instance == null ? fallback : instance.getValue();
    }

    private static int cardBonus(ServerLevel level, String element) {
        try {
            return Integration.cardBonus == null ? 0 : (int) Integration.cardBonus.invoke(null, level, element);
        } catch (ReflectiveOperationException error) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not read Event Card elemental bonus", error);
            Integration.cardBonus = null;
            return 0;
        }
    }

    private static void applyAura(LivingEntity target, Affinity element, ServerPlayer caster, float damage, String reason) {
        if (!element.reacts() || Integration.applyAura == null) return;
        try {
            Integration.applyAura.invoke(null, target, element.id, caster, damage, 100, 0.7F, reason);
        } catch (ReflectiveOperationException error) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not apply a Siege Spell Reaction aura", error);
            Integration.applyAura = null;
        }
    }

    private static void particles(ServerLevel level, ParticleOptions type, Vec3 position, int count) {
        level.sendParticles(type, position.x, position.y, position.z, count, 0.65, 0.35, 0.65, 0.05);
    }

    private static long clock(ServerPlayer player) {
        return player.serverLevel().getServer().overworld().getGameTime();
    }

    private static boolean ready(ServerPlayer player, String key) {
        return clock(player) >= player.getPersistentData().getLong(key);
    }

    private static void startCooldown(ServerPlayer player, String key, int ticks) {
        player.getPersistentData().putLong(key, clock(player) + ticks);
    }

    private static String readyText(ServerPlayer player, String key) {
        long ticks = player.getPersistentData().getLong(key) - clock(player);
        return ticks <= 0 ? "ready" : (ticks + 19) / 20 + "s left";
    }

    private static int tell(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal(message), true);
        return 1;
    }

    private static final class Integration {
        private static Method cardBonus = find("com.rabpitz.siegeeventcard.CardElementBonuses", "playerDamageBonus",
                ServerLevel.class, String.class);
        private static Method applyAura = find("com.rabpitz.siegespellreaction.SiegeSpellReactionApi", "applyElement",
                LivingEntity.class, String.class, Entity.class, float.class, int.class, float.class, String.class);

        private static Method find(String owner, String method, Class<?>... args) {
            try {
                return Class.forName(owner).getMethod(method, args);
            } catch (ClassNotFoundException | NoSuchMethodException missing) {
                return null;
            }
        }
    }

    private enum Affinity {
        FIRE("fire", "irons_spellbooks", "fire", ParticleTypes.FLAME),
        CRYO("cryo", "irons_spellbooks", "ice", ParticleTypes.SNOWFLAKE),
        LIGHTNING("lightning", "irons_spellbooks", "lightning", ParticleTypes.ELECTRIC_SPARK),
        NATURE("nature", "irons_spellbooks", "nature", ParticleTypes.SPORE_BLOSSOM_AIR),
        BLOOD("blood", "irons_spellbooks", "blood", ParticleTypes.DAMAGE_INDICATOR),
        HOLY("holy", "irons_spellbooks", "holy", ParticleTypes.END_ROD),
        ENDER("ender", "irons_spellbooks", "ender", ParticleTypes.REVERSE_PORTAL),
        AQUA("aqua", "traveloptics", "aqua", ParticleTypes.BUBBLE_POP),
        ABYSSAL("abyssal", "cataclysm_spellbooks", "abyssal", ParticleTypes.SOUL_FIRE_FLAME),
        ELDRITCH("eldritch", "irons_spellbooks", "eldritch", ParticleTypes.SCULK_SOUL),
        TECHNOMANCY("technomancy", "cataclysm_spellbooks", "technomancy", ParticleTypes.ELECTRIC_SPARK),
        EVOCATION("evocation", "irons_spellbooks", "evocation", ParticleTypes.ENCHANT);

        private static final Affinity[] ALL = values();
        private final String id;
        private final String school;
        private final ResourceLocation power;
        private final ResourceLocation resistance;
        private final ParticleOptions particle;

        Affinity(String id, String namespace, String school, ParticleOptions particle) {
            this.id = id;
            this.school = school;
            this.power = new ResourceLocation(namespace, school + "_spell_power");
            this.resistance = new ResourceLocation(namespace, school + "_magic_resist");
            this.particle = particle;
        }

        boolean reacts() {
            return this != EVOCATION;
        }

        static Affinity fromSchool(String school) {
            for (Affinity element : ALL) {
                if (element.school.equals(school) || element.id.equals(school)) return element;
            }
            return null;
        }
    }

    private record ImbuedStrike(ServerPlayer owner, LivingEntity target, Affinity element, float amount) {}

    private record Focus(Affinity element, double power) {}

    private static final class Rift {
        final ServerPlayer owner;
        final ServerLevel level;
        final Vec3 center;
        final long expires;
        Affinity element;

        Rift(ServerPlayer owner, ServerLevel level, Vec3 center, long expires, Affinity element) {
            this.owner = owner;
            this.level = level;
            this.center = center;
            this.expires = expires;
            this.element = element;
        }
    }
}
