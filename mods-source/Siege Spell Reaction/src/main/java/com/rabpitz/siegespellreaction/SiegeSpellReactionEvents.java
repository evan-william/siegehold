package com.rabpitz.siegespellreaction;

import io.redspace.ironsspellbooks.api.events.SpellDamageEvent;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class SiegeSpellReactionEvents {
    private static final int DEFAULT_AURA_TICKS = 160;
    private static final int REACTION_COOLDOWN_TICKS = 36;
    private static final int TARGET_REACTION_LOCK_TICKS = 10;
    private static final int REACTION_STATUS_SUPPRESS_TICKS = 120;
    private static final int MAX_REACTIONS_PER_TICK = 28;
    private static final String AFFINITY_KEY = "SSR_EnemyAffinity";
    private static final Element[] ENEMY_AFFINITIES = Element.values();
    private static final Map<UUID, EnumMap<Element, Aura>> AURAS = new HashMap<>();
    private static final Map<String, Long> REACTION_COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Long> TARGET_REACTION_LOCKS = new HashMap<>();
    private static final ThreadLocal<Boolean> REACTION_DAMAGE = ThreadLocal.withInitial(() -> false);
    private static long reactionCounterTick = -1L;
    private static int reactionsThisTick;

    private SiegeSpellReactionEvents() {
    }

    @SubscribeEvent
    public static void onSpellDamage(SpellDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || target instanceof Player && !canEnemyApplyAffinity(target, event.getSpellDamageSource().getEntity())) {
            return;
        }
        SpellDamageSource source = event.getSpellDamageSource();
        Element element = elementFromSpell(source);
        if (element == null) {
            return;
        }
        applyElement(target, element, source.getEntity(), event.getAmount(), DEFAULT_AURA_TICKS, 1.0f, "spell");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (Boolean.TRUE.equals(REACTION_DAMAGE.get()) || event.getEntity().level().isClientSide) {
            return;
        }
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (target instanceof Player) {
            applyEnemyAffinityHit(event, target, source.getEntity());
            return;
        }
        if (source instanceof SpellDamageSource) {
            return;
        }
        Element element = Element.fromText(damageTypeSignature(source));
        if (element != null) {
            applyElement(target, element, source.getEntity(), event.getAmount(), DEFAULT_AURA_TICKS / 2, 0.75f, "hurt");
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        FakeBlockVisuals.tick(event);
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        long now = event.getServer().overworld().getGameTime();
        if (reactionCounterTick != now) {
            reactionCounterTick = now;
            reactionsThisTick = 0;
        }
        AURAS.values().removeIf(auras -> {
            auras.values().removeIf(aura -> aura.expireTick <= now);
            return auras.isEmpty();
        });
        REACTION_COOLDOWNS.entrySet().removeIf(entry -> entry.getValue() <= now);
        TARGET_REACTION_LOCKS.entrySet().removeIf(entry -> entry.getValue() <= now);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level) || entity.tickCount % 30 != 0 || !isPveEnemy(entity)
                || score(level, "#SEC_ElementalBirth", "PVE") != 1) return;
        Element affinity = enemyAffinity(entity);
        ensureAffinityIdentity(entity, affinity);
        ParticleOptions particle = switch (affinity) {
            case FIRE -> ParticleTypes.FLAME;
            case CRYO -> ParticleTypes.SNOWFLAKE;
            case LIGHTNING, TECHNOMANCY -> ParticleTypes.ELECTRIC_SPARK;
            case NATURE -> ParticleTypes.SPORE_BLOSSOM_AIR;
            case BLOOD -> ParticleTypes.DAMAGE_INDICATOR;
            case HOLY -> ParticleTypes.END_ROD;
            case ENDER, ABYSSAL -> ParticleTypes.REVERSE_PORTAL;
            case AQUA -> ParticleTypes.BUBBLE_POP;
            case ELDRITCH -> ParticleTypes.SCULK_SOUL;
        };
        level.sendParticles(particle, entity.getX(), entity.getY() + entity.getBbHeight() + 0.2D, entity.getZ(), 5, 0.28D, 0.15D, 0.28D, 0.01D);
    }

    public static boolean applyElement(LivingEntity target, Element element, Entity source, float baseDamage, int durationTicks, float strength, String reason) {
        if (Boolean.TRUE.equals(REACTION_DAMAGE.get())) {
            return false;
        }
        if (!(target.level() instanceof ServerLevel level) || target.isDeadOrDying()) {
            return false;
        }
        long now = level.getGameTime();
        resetReactionBudget(now);
        EnumMap<Element, Aura> auras = AURAS.computeIfAbsent(target.getUUID(), ignored -> new EnumMap<>(Element.class));
        auras.entrySet().removeIf(entry -> entry.getValue().expireTick <= now);
        loadPersistentAuras(target, auras, now);
        syncAmbientAuras(target, source, auras, now, Math.max(0.45f, strength * 0.75f), reason);

        Aura matched = bestMatch(element, auras, now);
        if (matched != null) {
            String pair = pairKey(element, matched.element);
            String cooldownKey = target.getUUID() + ":" + pair;
            long readyTick = REACTION_COOLDOWNS.getOrDefault(cooldownKey, 0L);
            long targetReadyTick = TARGET_REACTION_LOCKS.getOrDefault(target.getUUID(), 0L);
            if (now >= readyTick && now >= targetReadyTick && reactionsThisTick < MAX_REACTIONS_PER_TICK) {
                REACTION_COOLDOWNS.put(cooldownKey, now + REACTION_COOLDOWN_TICKS);
                TARGET_REACTION_LOCKS.put(target.getUUID(), now + TARGET_REACTION_LOCK_TICKS);
                reactionsThisTick++;
                auras.remove(matched.element);
                auras.remove(element);
                savePersistentAuras(target, auras);
                triggerReaction(level, target, source, element, matched.element, Math.max(1.0f, baseDamage), Math.max(strength, matched.strength));
                return true;
            }
        }

        auras.put(element, new Aura(element, source == null ? null : source.getUUID(), now + Math.max(20, durationTicks), strength, reason));
        savePersistentAuras(target, auras);
        auraParticles(level, target, element);
        return false;
    }

    private static String damageTypeSignature(DamageSource source) {
        StringBuilder out = new StringBuilder();
        out.append(source.getMsgId());
        source.typeHolder().unwrapKey().ifPresent(key -> out.append(' ').append(key.location()));
        return out.toString().toLowerCase(Locale.ROOT);
    }

    private static void resetReactionBudget(long now) {
        if (reactionCounterTick != now) {
            reactionCounterTick = now;
            reactionsThisTick = 0;
        }
    }

    private static void applyEnemyAffinityHit(LivingHurtEvent event, LivingEntity target, Entity attacker) {
        if (!canEnemyApplyAffinity(target, attacker) || !(attacker instanceof LivingEntity living)) {
            return;
        }
        Element affinity = enemyAffinity(living);
        ensureAffinityIdentity(living, affinity);
        float original = Math.max(0.0F, event.getAmount());
        double resisted = matchingResistance(target, affinity);
        float elementalBonus = (float) (original * 0.05D * Math.max(0.0D, 1.0D - resisted));
        if (elementalBonus > 0.0F) {
            event.setAmount(original + elementalBonus);
        }
        applyElement(target, affinity, living, Math.max(1.0F, elementalBonus), DEFAULT_AURA_TICKS, 0.60F, "elemental_birth");
        if (target instanceof ServerPlayer player && target.level() instanceof ServerLevel level) {
            long now = level.getGameTime();
            if (target.getPersistentData().getLong("SSR_AffinityNoticeUntil") <= now) {
                player.displayClientMessage(Component.literal("Elemental Affliction: ")
                        .withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(affinityDisplayName(affinity).toUpperCase(Locale.ROOT))
                                .withStyle(affinityColor(affinity), ChatFormatting.BOLD)), true);
                target.getPersistentData().putLong("SSR_AffinityNoticeUntil", now + 20L);
            }
        }
    }

    private static boolean canEnemyApplyAffinity(LivingEntity target, Entity attacker) {
        return target instanceof Player && attacker instanceof LivingEntity living && isPveEnemy(living)
                && target.level() instanceof ServerLevel level && score(level, "#SEC_ElementalBirth", "PVE") == 1;
    }

    private static Element enemyAffinity(LivingEntity enemy) {
        String stored = enemy.getPersistentData().getString(AFFINITY_KEY);
        try {
            if (!stored.isBlank()) return Element.valueOf(stored);
        } catch (IllegalArgumentException ignored) {
        }
        int seed = enemy.getUUID().hashCode() ^ enemy.getId() * 31;
        Element affinity = ENEMY_AFFINITIES[Math.floorMod(seed, ENEMY_AFFINITIES.length)];
        enemy.getPersistentData().putString(AFFINITY_KEY, affinity.name());
        return affinity;
    }

    private static void ensureAffinityIdentity(LivingEntity enemy, Element affinity) {
        String marker = "[" + affinityDisplayName(affinity).toUpperCase(Locale.ROOT) + "-BORN]";
        Component current = enemy.hasCustomName() ? enemy.getCustomName() : enemy.getType().getDescription();
        String plain = current == null ? enemy.getType().getDescription().getString() : current.getString();
        if (!plain.startsWith(marker + " ")) {
            for (Element element : Element.values()) {
                plain = plain.replace("[" + affinityDisplayName(element).toUpperCase(Locale.ROOT) + "-BORN] ", "");
            }
            enemy.setCustomName(Component.literal(marker + " ").withStyle(affinityColor(affinity))
                    .append(Component.literal(plain).withStyle(ChatFormatting.RED)));
        }
        enemy.setCustomNameVisible(true);
    }

    private static String affinityDisplayName(Element element) {
        return switch (element) {
            case FIRE -> "Fire";
            case CRYO -> "Cryo";
            case LIGHTNING -> "Lightning";
            case NATURE -> "Nature";
            case BLOOD -> "Blood";
            case HOLY -> "Holy";
            case ENDER -> "Ender";
            case AQUA -> "Aqua";
            case ABYSSAL -> "Abyssal";
            case ELDRITCH -> "Eldritch";
            case TECHNOMANCY -> "Technomancy";
        };
    }

    private static ChatFormatting affinityColor(Element element) {
        return switch (element) {
            case FIRE -> ChatFormatting.GOLD;
            case CRYO -> ChatFormatting.AQUA;
            case LIGHTNING -> ChatFormatting.YELLOW;
            case NATURE -> ChatFormatting.GREEN;
            case BLOOD -> ChatFormatting.DARK_RED;
            case HOLY -> ChatFormatting.WHITE;
            case ENDER -> ChatFormatting.DARK_PURPLE;
            case AQUA -> ChatFormatting.BLUE;
            case ABYSSAL -> ChatFormatting.DARK_AQUA;
            case ELDRITCH -> ChatFormatting.LIGHT_PURPLE;
            case TECHNOMANCY -> ChatFormatting.GRAY;
        };
    }

    private static double matchingResistance(LivingEntity target, Element element) {
        String id = switch (element) {
            case FIRE -> "irons_spellbooks:fire_magic_resist";
            case CRYO -> "irons_spellbooks:ice_magic_resist";
            case LIGHTNING -> "irons_spellbooks:lightning_magic_resist";
            case NATURE -> "irons_spellbooks:nature_magic_resist";
            case BLOOD -> "irons_spellbooks:blood_magic_resist";
            case HOLY -> "irons_spellbooks:holy_magic_resist";
            case ENDER -> "irons_spellbooks:ender_magic_resist";
            case AQUA -> "traveloptics:aqua_magic_resist";
            case ABYSSAL -> "cataclysm_spellbooks:abyssal_magic_resist";
            case ELDRITCH -> "irons_spellbooks:eldritch_magic_resist";
            case TECHNOMANCY -> "cataclysm_spellbooks:technomancy_magic_resist";
        };
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(id));
        return attribute == null || target.getAttribute(attribute) == null
                ? 0.0D
                : Mth.clamp(target.getAttributeValue(attribute), -1.0D, 0.95D);
    }

    private static int score(ServerLevel level, String holder, String objectiveName) {
        var objective = level.getScoreboard().getObjective(objectiveName);
        return objective == null ? 0 : level.getScoreboard().getOrCreatePlayerScore(holder, objective).getScore();
    }

    private static boolean isPveEnemy(LivingEntity entity) {
        return entity.getTags().contains("PVEEnemy") || entity.getTags().contains("PVERecruitEnemy")
                || entity.getTeam() != null && "Attacker".equals(entity.getTeam().getName());
    }

    private static boolean isDefenderSide(LivingEntity entity) {
        return entity instanceof Player || entity.getTags().contains("PVEDefender")
                || entity.getTeam() != null && "Defender".equals(entity.getTeam().getName());
    }

    private static void syncAmbientAuras(LivingEntity target, Entity source, EnumMap<Element, Aura> auras, long now, float strength, String reason) {
        addAmbient(target, source, auras, now, Element.FIRE, target.isOnFire() || target.getRemainingFireTicks() > 0, strength, reason + "_burning");
        addAmbient(target, source, auras, now, Element.CRYO, target.getTicksFrozen() > 0 || target.isFullyFrozen() || hasEffectId(target, "chilled") || hasEffectId(target, "frozen"), strength, reason + "_frozen");
        addAmbient(target, source, auras, now, Element.NATURE, target.hasEffect(MobEffects.POISON) || hasEffectId(target, "poison") || hasEffectId(target, "acid"), strength, reason + "_poison");
        addAmbient(target, source, auras, now, Element.BLOOD, hasEffectId(target, "bleed") || hasEffectId(target, "blood"), strength, reason + "_bleed");
        addAmbient(target, source, auras, now, Element.ABYSSAL, target.hasEffect(MobEffects.WITHER) || hasEffectId(target, "abyss") || hasEffectId(target, "curse"), strength, reason + "_abyss");
        addAmbient(target, source, auras, now, Element.ELDRITCH, hasEffectId(target, "sculk") || hasEffectId(target, "eldritch") || hasEffectId(target, "silence"), strength, reason + "_eldritch");
    }

    private static void addAmbient(LivingEntity target, Entity source, EnumMap<Element, Aura> auras, long now, Element element, boolean present, float strength, String reason) {
        if (!present || isAmbientSuppressed(target, element, now)) {
            return;
        }
        Aura old = auras.get(element);
        long expire = now + 120;
        if (old == null || old.expireTick < expire) {
            auras.put(element, new Aura(element, source == null ? null : source.getUUID(), expire, strength, reason));
        }
    }

    private static boolean isAmbientSuppressed(LivingEntity target, Element element, long now) {
        return target.getPersistentData().getLong("SSR_SuppressAmbient_" + element.name()) > now;
    }

    private static void suppressAmbient(LivingEntity target, Element element, int ticks) {
        if (target.level() instanceof ServerLevel level) {
            target.getPersistentData().putLong("SSR_SuppressAmbient_" + element.name(), level.getGameTime() + ticks);
        }
    }

    private static boolean hasEffectId(LivingEntity target, String needle) {
        for (MobEffectInstance effect : target.getActiveEffects()) {
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect());
            if (id != null && id.toString().toLowerCase(Locale.ROOT).contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static void loadPersistentAuras(LivingEntity target, EnumMap<Element, Aura> auras, long now) {
        var tag = target.getPersistentData();
        for (Element element : Element.values()) {
            String prefix = "SSR_Aura_" + element.name();
            long expire = tag.getLong(prefix + "_Expire");
            if (expire > now && !auras.containsKey(element)) {
                auras.put(element, new Aura(element, null, expire, tag.getFloat(prefix + "_Strength"), tag.getString(prefix + "_Reason")));
            }
        }
    }

    private static void savePersistentAuras(LivingEntity target, EnumMap<Element, Aura> auras) {
        var tag = target.getPersistentData();
        for (Element element : Element.values()) {
            String prefix = "SSR_Aura_" + element.name();
            Aura aura = auras.get(element);
            if (aura == null) {
                tag.remove(prefix + "_Expire");
                tag.remove(prefix + "_Strength");
                tag.remove(prefix + "_Reason");
            } else {
                tag.putLong(prefix + "_Expire", aura.expireTick);
                tag.putFloat(prefix + "_Strength", aura.strength);
                tag.putString(prefix + "_Reason", aura.reason == null ? "" : aura.reason);
            }
        }
    }

    private static Aura bestMatch(Element incoming, EnumMap<Element, Aura> auras, long now) {
        return auras.values().stream()
                .filter(aura -> aura.element != incoming && aura.expireTick > now && reactionName(incoming, aura.element) != null)
                .max(Comparator.comparingDouble(aura -> aura.strength))
                .orElse(null);
    }

    private static Element elementFromSpell(SpellDamageSource source) {
        if (source == null) {
            return null;
        }
        AbstractSpell spell = source.spell();
        if (spell == null) {
            return null;
        }
        SchoolType school = spell.getSchoolType();
        String schoolId = school == null || school.getId() == null ? "" : school.getId().toString();
        String spellId = spell.getSpellResource() == null ? spell.getSpellId() : spell.getSpellResource().toString();
        Element schoolElement = Element.fromText(schoolId);
        return schoolElement != null ? schoolElement : Element.fromText(spellId + " " + spell.getSpellId());
    }

    private static void triggerReaction(ServerLevel level, LivingEntity target, Entity source, Element a, Element b, float baseDamage, float strength) {
        String name = reactionName(a, b);
        if (name == null) {
            return;
        }
        Vec3 center = target.position().add(0.0, target.getBbHeight() * 0.55, 0.0);
        float damage = baseDamage * damageMultiplier(name) * strength;
        announce(level, center, name);
        playReactionSound(level, center, name);
        visuals(level, target, source, a, b, name);
        applyReactionEffects(level, target, source, name, damage);
    }

    private static void applyReactionEffects(ServerLevel level, LivingEntity target, Entity source, String reaction, float damage) {
        double radius = radius(reaction);
        List<LivingEntity> victims = nearbyEnemies(level, target, source, radius);
        if (!victims.contains(target)) {
            victims.add(0, target);
        }
        for (LivingEntity victim : victims) {
            suppressReactionStatusAuras(victim, reaction);
            switch (reaction) {
                case "Frozen Prison", "Deep Freeze" -> {
                    suppressAmbient(victim, Element.CRYO, REACTION_STATUS_SUPPRESS_TICKS);
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, reaction.equals("Deep Freeze") ? 8 : 5));
                    victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
                    pushToward(victim, target.position(), 0.32);
                }
                case "Overload" -> {
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 8));
                    pushAway(victim, target.position(), 0.85, 0.38);
                }
                case "Steam Burst", "Deep Madness", "Mind Rift" -> {
                    victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 55, 0));
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 55, 2));
                }
                case "Superconduct", "Abyssal Burn", "Rot", "Meltdown" -> {
                    victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 2));
                    victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                }
                case "Wildfire Bloom", "Burning", "Hemoburn", "Searing Blood" -> {
                    suppressAmbient(victim, Element.FIRE, REACTION_STATUS_SUPPRESS_TICKS);
                    suppressAmbient(victim, Element.ABYSSAL, REACTION_STATUS_SUPPRESS_TICKS);
                    victim.setSecondsOnFire(5);
                    victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                }
                case "Permafrost Roots", "Stormgrowth", "Briar Hemorrhage", "Sculk Growth" -> {
                    suppressAmbient(victim, Element.NATURE, REACTION_STATUS_SUPPRESS_TICKS);
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 6));
                    victim.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                }
                case "EMP Overload", "Conductive Circuit", "System Frost", "Corrupted Signal", "Glitch Warp" -> {
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 10));
                    victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 3));
                    if (victim instanceof Mob mob) {
                        mob.getNavigation().stop();
                    }
                }
                case "Solar Flare", "Judgment Bolt", "Banish", "Exorcism", "Divine Firewall", "Revelation" -> {
                    victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
                    if (victim.getMobType() == net.minecraft.world.entity.MobType.UNDEAD) {
                        damage *= 1.6f;
                    }
                }
                case "Event Horizon", "Drown Below", "Old One's Grasp", "Singularity Engine", "Hemorift" -> {
                    pushToward(victim, target.position(), 0.72);
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 7));
                }
                case "Blood Drown", "Blood Surge", "Frenzy Horror", "Frostbite Wound", "Crimson Judgment" -> {
                    suppressAmbient(victim, Element.ABYSSAL, REACTION_STATUS_SUPPRESS_TICKS);
                    victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 90, 1));
                    victim.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 70, 0));
                }
                case "Sanctuary Bloom", "Bloom" -> {
                    suppressAmbient(victim, Element.NATURE, REACTION_STATUS_SUPPRESS_TICKS);
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 4));
                    victim.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 0));
                }
                default -> {
                }
            }
            reactionDamage(victim, source, damage);
        }
    }

    private static void suppressReactionStatusAuras(LivingEntity victim, String reaction) {
        suppressAmbient(victim, Element.FIRE, REACTION_STATUS_SUPPRESS_TICKS);
        suppressAmbient(victim, Element.NATURE, REACTION_STATUS_SUPPRESS_TICKS);
        suppressAmbient(victim, Element.BLOOD, REACTION_STATUS_SUPPRESS_TICKS);
        suppressAmbient(victim, Element.ABYSSAL, REACTION_STATUS_SUPPRESS_TICKS);
        if (reaction.contains("Frost") || reaction.contains("Freeze") || reaction.contains("Frozen") || reaction.contains("Melt")) {
            suppressAmbient(victim, Element.CRYO, REACTION_STATUS_SUPPRESS_TICKS);
        }
    }

    private static void reactionDamage(LivingEntity victim, Entity source, float amount) {
        if (victim.level().isClientSide || victim.isDeadOrDying()) {
            return;
        }
        REACTION_DAMAGE.set(true);
        try {
            DamageSource damageSource = source instanceof Player player ? victim.damageSources().playerAttack(player) : victim.damageSources().magic();
            victim.invulnerableTime = 0;
            victim.hurt(damageSource, Math.min(amount, victim.getMaxHealth() * 0.35f + 28.0f));
        } finally {
            REACTION_DAMAGE.set(false);
        }
    }

    private static List<LivingEntity> nearbyEnemies(ServerLevel level, LivingEntity target, Entity source, double radius) {
        AABB box = target.getBoundingBox().inflate(radius);
        List<LivingEntity> out = new ArrayList<>();
        boolean enemySide = isPveEnemy(target);
        boolean defenderSide = isDefenderSide(target);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (entity == target || entity.isDeadOrDying()) {
                continue;
            }
            if (source != null && entity.getUUID().equals(source.getUUID())) {
                continue;
            }
            if (enemySide && !isPveEnemy(entity) || defenderSide && !isDefenderSide(entity)) {
                continue;
            }
            out.add(entity);
        }
        return out;
    }

    private static void visuals(ServerLevel level, LivingEntity target, Entity source, Element a, Element b, String reaction) {
        Vec3 p = target.position().add(0, target.getBbHeight() * 0.55, 0);
        switch (reaction) {
            case "Melt Shatter", "Frozen Prison", "Deep Freeze", "Chrono Frost", "System Frost" -> {
                burst(level, p, ParticleTypes.SNOWFLAKE, 90, 0.7, 0.11);
                burst(level, p, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), 55, 0.9, 0.16);
                FakeBlockVisuals.patch(level, target.position(), 3.8, 90, FakeBlockVisuals.icePalette());
            }
            case "Steam Burst" -> {
                burst(level, p, ParticleTypes.CLOUD, 120, 1.4, 0.08);
                burst(level, p, ParticleTypes.LARGE_SMOKE, 80, 1.1, 0.05);
                FakeBlockVisuals.patch(level, target.position(), 3.6, 70, Blocks.WATER, Blocks.SMOOTH_STONE, Blocks.LIGHT_GRAY_CONCRETE);
            }
            case "Overload", "Electro-Charged", "Superconduct", "Stormgrowth", "Blood Surge", "Judgment Bolt", "Phase Surge", "EMP Overload", "Conductive Circuit" -> {
                burst(level, p, ParticleTypes.ELECTRIC_SPARK, 150, 1.2, 0.24);
                burst(level, p, ParticleTypes.FLASH, 8, 0.5, 0.02);
                FakeBlockVisuals.patch(level, target.position(), 4.4, 100, FakeBlockVisuals.lightningPalette());
            }
            case "Wildfire Bloom", "Hemoburn", "Solar Flare", "Abyssal Burn", "Overheat" -> {
                burst(level, p, ParticleTypes.FLAME, 150, 1.2, 0.12);
                burst(level, p, ParticleTypes.LAVA, 36, 0.8, 0.09);
                FakeBlockVisuals.patch(level, target.position(), 4.5, 100, FakeBlockVisuals.firePalette());
            }
            case "Permafrost Roots", "Bloom", "Briar Hemorrhage", "Sanctuary Bloom", "Rot", "Sculk Growth" -> {
                burst(level, p, ParticleTypes.HAPPY_VILLAGER, 80, 1.0, 0.08);
                burst(level, p, ParticleTypes.SPORE_BLOSSOM_AIR, 110, 1.6, 0.03);
                FakeBlockVisuals.patch(level, target.position(), 4.0, 100, Blocks.MOSS_BLOCK, Blocks.ROOTED_DIRT, Blocks.FLOWERING_AZALEA_LEAVES);
            }
            case "Riftflame", "Hemorift", "Exorcism", "Event Horizon", "Glitch Warp" -> {
                burst(level, p, ParticleTypes.REVERSE_PORTAL, 180, 1.5, 0.11);
                burst(level, p, ParticleTypes.DRAGON_BREATH, 90, 1.2, 0.06);
                FakeBlockVisuals.patch(level, target.position(), 4.5, 90, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.BLACK_CONCRETE);
            }
            case "Drown Below", "Deep Madness" -> {
                burst(level, p, ParticleTypes.BUBBLE_POP, 140, 1.3, 0.05);
                burst(level, p, ParticleTypes.DRIPPING_WATER, 90, 1.2, 0.03);
                FakeBlockVisuals.patch(level, target.position(), 4.8, 100, Blocks.WATER, Blocks.PRISMARINE, Blocks.DARK_PRISMARINE);
            }
            case "Mind Rift", "Old One's Grasp", "Corrupted Signal" -> {
                burst(level, p, ParticleTypes.SCULK_SOUL, 140, 1.3, 0.07);
                burst(level, p, ParticleTypes.SONIC_BOOM, 10, 0.6, 0.0);
                FakeBlockVisuals.patch(level, target.position(), 4.4, 100, Blocks.SCULK, Blocks.SCULK_CATALYST, Blocks.BLACKSTONE);
            }
            case "Singularity Engine" -> {
                burst(level, p, ParticleTypes.PORTAL, 160, 1.4, 0.12);
                burst(level, p, ParticleTypes.ELECTRIC_SPARK, 100, 1.0, 0.18);
                FakeBlockVisuals.patch(level, target.position(), 5.0, 110, Blocks.CRYING_OBSIDIAN, Blocks.GILDED_BLACKSTONE, Blocks.LIGHTNING_ROD);
            }
            default -> burst(level, p, ParticleTypes.WITCH, 90, 1.0, 0.08);
        }
        if (source != null) {
            FakeBlockVisuals.line(level, source.position(), target.position(), 1.1, 55, paletteFor(a, b));
        }
    }

    private static net.minecraft.world.level.block.Block[] paletteFor(Element a, Element b) {
        if (a == Element.FIRE || b == Element.FIRE) return FakeBlockVisuals.firePalette();
        if (a == Element.CRYO || b == Element.CRYO) return FakeBlockVisuals.icePalette();
        if (a == Element.LIGHTNING || b == Element.LIGHTNING || a == Element.TECHNOMANCY || b == Element.TECHNOMANCY) return FakeBlockVisuals.lightningPalette();
        if (a == Element.AQUA || b == Element.AQUA) return new net.minecraft.world.level.block.Block[]{Blocks.WATER, Blocks.PRISMARINE, Blocks.DARK_PRISMARINE};
        if (a == Element.ELDRITCH || b == Element.ELDRITCH) return new net.minecraft.world.level.block.Block[]{Blocks.SCULK, Blocks.SCULK_CATALYST, Blocks.BLACKSTONE};
        return new net.minecraft.world.level.block.Block[]{Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.BLACKSTONE};
    }

    private static void auraParticles(ServerLevel level, LivingEntity target, Element element) {
        Vec3 p = target.position().add(0, target.getBbHeight() + 0.15, 0);
        ParticleOptions particle = switch (element) {
            case FIRE -> ParticleTypes.FLAME;
            case CRYO -> ParticleTypes.SNOWFLAKE;
            case LIGHTNING, TECHNOMANCY -> ParticleTypes.ELECTRIC_SPARK;
            case NATURE -> ParticleTypes.SPORE_BLOSSOM_AIR;
            case BLOOD -> ParticleTypes.DAMAGE_INDICATOR;
            case HOLY -> ParticleTypes.END_ROD;
            case ENDER, ABYSSAL -> ParticleTypes.REVERSE_PORTAL;
            case AQUA -> ParticleTypes.BUBBLE_POP;
            case ELDRITCH -> ParticleTypes.SCULK_SOUL;
        };
        burst(level, p, particle, 18, 0.35, 0.02);
    }

    private static void burst(ServerLevel level, Vec3 pos, ParticleOptions particle, int count, double spread, double speed) {
        level.sendParticles(particle, pos.x, pos.y, pos.z, count, spread, spread * 0.65, spread, speed);
    }

    private static void playReactionSound(ServerLevel level, Vec3 pos, String reaction) {
        String id = switch (reaction) {
            case "Melt Shatter", "Frozen Prison", "Deep Freeze", "System Frost" -> "minecraft:block.glass.break";
            case "Steam Burst", "Overheat" -> "minecraft:block.fire.extinguish";
            case "Overload", "Abyssal Burn", "Singularity Engine" -> "minecraft:entity.generic.explode";
            case "Electro-Charged", "Superconduct", "Judgment Bolt", "EMP Overload", "Conductive Circuit" -> "minecraft:entity.lightning_bolt.thunder";
            case "Riftflame", "Phase Surge", "Event Horizon", "Glitch Warp", "Hemorift" -> "minecraft:entity.enderman.teleport";
            case "Solar Flare", "Sanctuary Bloom", "Banish", "Exorcism", "Divine Firewall", "Revelation" -> "minecraft:block.beacon.activate";
            case "Mind Rift", "Old One's Grasp", "Deep Madness", "Sculk Growth", "Corrupted Signal" -> "minecraft:entity.warden.sonic_boom";
            default -> "minecraft:entity.evoker.cast_spell";
        };
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation(id));
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, 3.2f, 0.72f + level.random.nextFloat() * 0.18f);
    }

    private static void announce(ServerLevel level, Vec3 pos, String reaction) {
        AABB box = new AABB(BlockPos.containing(pos)).inflate(72.0);
        Component message = Component.literal("Reaction: " + reaction);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, box)) {
            player.displayClientMessage(message, true);
        }
    }

    private static void pushAway(LivingEntity entity, Vec3 center, double horizontal, double vertical) {
        Vec3 delta = entity.position().subtract(center);
        if (delta.lengthSqr() < 0.01) {
            delta = new Vec3(entity.getRandom().nextDouble() - 0.5, 0, entity.getRandom().nextDouble() - 0.5);
        }
        Vec3 push = delta.normalize().scale(horizontal).add(0, vertical, 0);
        entity.push(push.x, push.y, push.z);
        entity.hurtMarked = true;
    }

    private static void pushToward(LivingEntity entity, Vec3 center, double strength) {
        Vec3 delta = center.subtract(entity.position());
        if (delta.lengthSqr() < 0.01) {
            return;
        }
        Vec3 push = delta.normalize().scale(strength).add(0, 0.08, 0);
        entity.push(push.x, push.y, push.z);
        entity.hurtMarked = true;
    }

    private static double radius(String reaction) {
        return switch (reaction) {
            case "Event Horizon", "Singularity Engine", "Drown Below", "Old One's Grasp" -> 6.0;
            case "Overload", "Solar Flare", "Banish", "EMP Overload", "Divine Firewall" -> 5.0;
            case "Wildfire Bloom", "Bloom", "Sanctuary Bloom", "Sculk Growth" -> 4.5;
            default -> 3.8;
        };
    }

    private static float damageMultiplier(String reaction) {
        return switch (reaction) {
            case "Melt Shatter", "Overload", "Solar Flare", "Event Horizon", "Singularity Engine" -> 0.85f;
            case "Abyssal Burn", "Deep Freeze", "Judgment Bolt", "Banish", "Old One's Grasp" -> 0.75f;
            case "Steam Burst", "Frozen Prison", "Electro-Charged", "Bloom", "Conductive Circuit" -> 0.55f;
            default -> 0.65f;
        };
    }

    private static String pairKey(Element a, Element b) {
        return a.ordinal() < b.ordinal() ? a.name() + "+" + b.name() : b.name() + "+" + a.name();
    }

    private static String reactionName(Element a, Element b) {
        String key = pairKey(a, b);
        return switch (key) {
            case "FIRE+CRYO" -> "Melt Shatter";
            case "FIRE+AQUA" -> "Steam Burst";
            case "FIRE+LIGHTNING" -> "Overload";
            case "FIRE+NATURE" -> "Wildfire Bloom";
            case "FIRE+BLOOD" -> "Hemoburn";
            case "FIRE+HOLY" -> "Solar Flare";
            case "FIRE+ENDER" -> "Riftflame";
            case "FIRE+ABYSSAL" -> "Abyssal Burn";
            case "FIRE+TECHNOMANCY" -> "Overheat";
            case "CRYO+AQUA" -> "Frozen Prison";
            case "CRYO+LIGHTNING" -> "Superconduct";
            case "CRYO+NATURE" -> "Permafrost Roots";
            case "CRYO+BLOOD" -> "Frostbite Wound";
            case "CRYO+ENDER" -> "Chrono Frost";
            case "CRYO+ABYSSAL" -> "Deep Freeze";
            case "CRYO+TECHNOMANCY" -> "System Frost";
            case "LIGHTNING+AQUA" -> "Electro-Charged";
            case "LIGHTNING+NATURE" -> "Stormgrowth";
            case "LIGHTNING+BLOOD" -> "Blood Surge";
            case "LIGHTNING+HOLY" -> "Judgment Bolt";
            case "LIGHTNING+ENDER" -> "Phase Surge";
            case "LIGHTNING+TECHNOMANCY" -> "EMP Overload";
            case "NATURE+AQUA" -> "Bloom";
            case "NATURE+BLOOD" -> "Briar Hemorrhage";
            case "NATURE+HOLY" -> "Sanctuary Bloom";
            case "NATURE+ABYSSAL" -> "Rot";
            case "NATURE+ELDRITCH" -> "Sculk Growth";
            case "BLOOD+HOLY" -> "Crimson Judgment";
            case "BLOOD+ENDER" -> "Hemorift";
            case "BLOOD+ABYSSAL" -> "Blood Drown";
            case "BLOOD+ELDRITCH" -> "Frenzy Horror";
            case "HOLY+ENDER" -> "Exorcism";
            case "HOLY+ABYSSAL" -> "Banish";
            case "HOLY+ELDRITCH" -> "Revelation";
            case "HOLY+TECHNOMANCY" -> "Divine Firewall";
            case "ENDER+ABYSSAL" -> "Event Horizon";
            case "ENDER+ELDRITCH" -> "Mind Rift";
            case "ENDER+TECHNOMANCY" -> "Glitch Warp";
            case "AQUA+ABYSSAL" -> "Drown Below";
            case "AQUA+TECHNOMANCY" -> "Conductive Circuit";
            case "AQUA+ELDRITCH" -> "Deep Madness";
            case "ABYSSAL+ELDRITCH" -> "Old One's Grasp";
            case "ELDRITCH+TECHNOMANCY" -> "Corrupted Signal";
            case "ABYSSAL+TECHNOMANCY" -> "Singularity Engine";
            default -> null;
        };
    }

    private record Aura(Element element, UUID source, long expireTick, float strength, String reason) {
    }
}
