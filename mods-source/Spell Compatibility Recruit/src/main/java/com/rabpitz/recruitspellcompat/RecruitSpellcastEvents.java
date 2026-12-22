package com.rabpitz.recruitspellcompat;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.IPresetSpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RecruitSpellcastEvents {
    private static final String DATA_KEY = "RecruitSpellCompat";
    private static final String MANA_KEY = "Mana";
    private static final String MANA_CAPACITY_KEY = "ManaCapacity";
    private static final String NEXT_CAST_TICK_KEY = "NextCastTick";
    private static final String COOLDOWNS_KEY = "SpellCooldowns";
    private static final String SUMMON_OWNER_KEY = "RSCRecruitSummonOwner";
    private static final String SUMMON_EXPIRES_KEY = "RSCRecruitSummonExpires";
    private static final int SCAN_INTERVAL = 5;
    private static final float MINIMUM_EFFECTIVE_MANA = 1500.0F;
    private static final int SUMMON_CLAIM_WINDOW_TICKS = 60;
    private static final Map<UUID, PendingCast> ACTIVE_CASTS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SUMMON_CLAIM_UNTIL = new ConcurrentHashMap<>();

    private RecruitSpellcastEvents() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!RecruitSpellCompatConfig.ENABLED.get()) {
            return;
        }

        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide) {
            return;
        }

        cleanupTaggedSummon(entity, (ServerLevel) level);

        if (!(entity instanceof AbstractRecruitEntity recruit)) {
            return;
        }

        claimDelayedSummons(recruit, (ServerLevel) level);
        if (continuePendingCast(recruit, (ServerLevel) level)) {
            regenMana(recruit);
            return;
        }
        if (recruit.tickCount % SCAN_INTERVAL != 0) {
            regenMana(recruit);
            return;
        }

        regenMana(recruit);
        tryCastFromEquippedBook(recruit, (ServerLevel) level);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        // Reserved for future global cleanup. Entity-local cleanup is cheaper and works on dedicated servers.
    }

    private static void tryCastFromEquippedBook(AbstractRecruitEntity recruit, ServerLevel level) {
        LivingEntity target = acquireTarget(recruit, level);
        if (target == null) {
            return;
        }

        CompoundTag data = getCompatData(recruit);
        if (recruit.tickCount < data.getInt(NEXT_CAST_TICK_KEY)) {
            return;
        }

        Optional<SpellChoice> choice = pickSpell(recruit, target, data);
        if (choice.isEmpty()) {
            return;
        }

        SpellChoice selected = choice.get();
        AbstractSpell spell = selected.spell();
        int levelValue = selected.level();
        int manaCost = getRecruitManaCost(spell, levelValue);

        float mana = data.getFloat(MANA_KEY);
        if (mana < manaCost) {
            return;
        }

        lockAimAt(recruit, target);

        CastAttempt castAttempt = beginCast(level, recruit, target, selected);
        if (castAttempt == CastAttempt.FAILED) {
            int retryDelay = Math.max(20, RecruitSpellCompatConfig.MIN_CAST_INTERVAL_TICKS.get() / 2);
            data.putInt(NEXT_CAST_TICK_KEY, recruit.tickCount + retryDelay);
            saveCompatData(recruit, data);
            return;
        }

        data.putFloat(MANA_KEY, Math.max(0.0F, mana - manaCost));
        setCooldowns(recruit, data, spell, selected.isLikelySummon());
        saveCompatData(recruit, data);

        if (selected.isLikelySummon()) {
            openSummonClaimWindow(level, recruit);
        }
    }

    private static CastAttempt beginCast(ServerLevel level, AbstractRecruitEntity recruit, LivingEntity target, SpellChoice selected) {
        AbstractSpell spell = selected.spell();
        int spellLevel = selected.level();
        try {
            MagicData magicData = MagicData.getPlayerMagicData(recruit);
            magicData.setMana(Math.max(magicData.getMana(), getEffectiveMaxMana(recruit)));
            magicData.setPlayerCastingItem(selected.stack());
            magicData.setAdditionalCastData(new TargetEntityCastData(target));

            if (!spell.checkPreCastConditions(level, spellLevel, recruit, magicData)) {
                magicData.resetAdditionalCastData();
                return CastAttempt.FAILED;
            }

            spell.onServerPreCast(level, spellLevel, recruit, magicData);
            spell.playSound(spell.getCastStartSound(), recruit);

            int castDuration = Math.max(0, spell.getEffectiveCastTime(spellLevel, recruit));
            if (spell.getCastType() != CastType.INSTANT && castDuration > 0) {
                syncCastAnimation(recruit, spell, Math.min(castDuration, 20), true);
                finishCast(level, recruit, target, selected, magicData);
                syncCastAnimation(recruit, spell, 0, false);
                return CastAttempt.COMPLETED;
            }

            finishCast(level, recruit, target, selected, magicData);
            return CastAttempt.COMPLETED;
        } catch (Throwable throwable) {
            RecruitSpellCompat.LOGGER.warn("Recruit {} failed to cast {}", recruit.getStringUUID(), spell.getSpellId(), throwable);
            MagicData.getPlayerMagicData(recruit).resetCastingState();
            MagicData.getPlayerMagicData(recruit).resetAdditionalCastData();
            return CastAttempt.FAILED;
        }
    }

    private static boolean continuePendingCast(AbstractRecruitEntity recruit, ServerLevel level) {
        PendingCast pending = ACTIVE_CASTS.get(recruit.getUUID());
        if (pending == null) {
            return false;
        }

        Entity rawTarget = level.getEntity(pending.targetId());
        LivingEntity target = rawTarget instanceof LivingEntity living && isValidTarget(recruit, living)
                ? living
                : acquireTarget(recruit, level);
        if (target == null) {
            cancelPendingCast(recruit);
            return false;
        }
        if (!target.getUUID().equals(pending.targetId())) {
            pending = pending.withTargetId(target.getUUID());
            ACTIVE_CASTS.put(recruit.getUUID(), pending);
        }

        SpellChoice selected = pending.choice();
        MagicData magicData = MagicData.getPlayerMagicData(recruit);
        try {
            recruit.getNavigation().stop();
            lockAimAt(recruit, target);
            magicData.setPlayerCastingItem(selected.stack());
            magicData.setAdditionalCastData(new TargetEntityCastData(target));
            selected.spell().onServerCastTick(level, selected.level(), recruit, magicData);
            magicData.handleCastDuration();

            int remaining = pending.remainingTicks() - 1;
            if (remaining > 0) {
                ACTIVE_CASTS.put(recruit.getUUID(), pending.withRemainingTicks(remaining));
                return true;
            }

            finishCast(level, recruit, target, selected, magicData);
            ACTIVE_CASTS.remove(recruit.getUUID());
            syncCastAnimation(recruit, selected.spell(), 0, false);
            if (selected.isLikelySummon()) {
                openSummonClaimWindow(level, recruit);
            }
            return true;
        } catch (Throwable throwable) {
            RecruitSpellCompat.LOGGER.warn("Recruit {} failed while charging {}", recruit.getStringUUID(), selected.spell().getSpellId(), throwable);
            cancelPendingCast(recruit);
            return false;
        }
    }

    private static void finishCast(ServerLevel level, AbstractRecruitEntity recruit, LivingEntity target, SpellChoice selected, MagicData magicData) {
        AbstractSpell spell = selected.spell();
        lockAimAt(recruit, target);
        magicData.setAdditionalCastData(new TargetEntityCastData(target));
        spell.onCast(level, selected.level(), recruit, CastSource.MOB, magicData);
        spell.onServerCastComplete(level, selected.level(), recruit, magicData, false);
        spell.playSound(spell.getCastFinishSound(), recruit);
        magicData.resetCastingState();
        magicData.resetAdditionalCastData();
        RecruitBattleVoices.onSpellCompleted(recruit, spell);
    }

    private static void cancelPendingCast(AbstractRecruitEntity recruit) {
        PendingCast pending = ACTIVE_CASTS.remove(recruit.getUUID());
        if (pending != null) {
            syncCastAnimation(recruit, pending.choice().spell(), 0, false);
        }
        MagicData magicData = MagicData.getPlayerMagicData(recruit);
        magicData.resetCastingState();
        magicData.resetAdditionalCastData();
    }

    private static void syncCastAnimation(AbstractRecruitEntity recruit, AbstractSpell spell, int duration, boolean casting) {
        String animation = spell.getCastStartAnimation().getForPlayer()
                .map(Object::toString)
                .orElse("irons_spellbooks:long_cast");
        RecruitSpellCompatNetwork.CHANNEL.send(
                PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> recruit),
                new RecruitCastAnimationPacket(recruit.getId(), casting, duration, animation)
        );
    }

    private static Optional<SpellChoice> pickSpell(AbstractRecruitEntity recruit, LivingEntity target, CompoundTag data) {
        List<SpellChoice> choices = new ArrayList<>();
        collectSpells(recruit, target, data, recruit.getMainHandItem(), InteractionHand.MAIN_HAND, choices);
        collectSpells(recruit, target, data, recruit.getOffhandItem(), InteractionHand.OFF_HAND, choices);

        if (choices.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(choices.get(recruit.getRandom().nextInt(choices.size())));
    }

    private static void collectSpells(AbstractRecruitEntity recruit, LivingEntity target, CompoundTag data, ItemStack stack, InteractionHand hand, List<SpellChoice> choices) {
        if (!ensureSpellContainer(stack)) {
            return;
        }

        ISpellContainer container = ISpellContainer.get(stack);
        CompoundTag cooldowns = data.getCompound(COOLDOWNS_KEY);
        for (SpellSlot slot : container.getActiveSpells()) {
            if (slot == null) {
                continue;
            }

            AbstractSpell spell = slot.getSpell();
            if (spell == null) {
                continue;
            }

            String spellId = spell.getSpellId();
            if (isBlacklisted(spellId)) {
                continue;
            }
            if (recruit.tickCount < cooldowns.getInt(spellId)) {
                continue;
            }

            int spellLevel = Math.max(1, slot.getLevel());
            boolean likelySummon = isLikelySummonSpell(spellId);
            if (likelySummon) {
                if (!RecruitSpellCompatConfig.ALLOW_SUMMON_SPELLS.get()) {
                    continue;
                }
                if (countOwnedSummons(recruit, target) >= RecruitSpellCompatConfig.MAX_SUMMONS_PER_RECRUIT.get()) {
                    continue;
                }
            }

            choices.add(new SpellChoice(stack, hand, spell, spellLevel, likelySummon));
        }
    }

    private static boolean isValidTarget(AbstractRecruitEntity recruit, LivingEntity target) {
        if (target == null || !target.isAlive() || target == recruit) {
            return false;
        }
        double range = RecruitSpellCompatConfig.MAX_CAST_RANGE.get();
        if (recruit.distanceToSqr(target) > range * range) {
            return false;
        }
        return !RecruitSpellCompatConfig.REQUIRE_LINE_OF_SIGHT.get() || recruit.hasLineOfSight(target);
    }

    private static LivingEntity acquireTarget(AbstractRecruitEntity recruit, ServerLevel level) {
        LivingEntity current = recruit.getTarget();
        if (isValidTarget(recruit, current) && isHostileTarget(recruit, current)) {
            return current;
        }

        double range = RecruitSpellCompatConfig.MAX_CAST_RANGE.get();
        AABB searchArea = recruit.getBoundingBox().inflate(range);
        LivingEntity nearest = level.getEntitiesOfClass(LivingEntity.class, searchArea,
                        candidate -> isValidTarget(recruit, candidate) && isHostileTarget(recruit, candidate))
                .stream()
                .min(Comparator.comparingDouble(recruit::distanceToSqr))
                .orElse(null);
        if (nearest != null) {
            recruit.setTarget(nearest);
        }
        return nearest;
    }

    private static boolean isHostileTarget(AbstractRecruitEntity recruit, LivingEntity target) {
        if (target == recruit || recruit.isAlliedTo(target)) {
            return false;
        }
        try {
            return recruit.shouldAttack(target);
        } catch (Throwable ignored) {
            return recruit.getTarget() == target;
        }
    }

    private static void lockAimAt(AbstractRecruitEntity recruit, LivingEntity target) {
        Vec3 origin = recruit.getEyePosition();
        Vec3 destination = target.getEyePosition();
        double dx = destination.x - origin.x;
        double dy = destination.y - origin.y;
        double dz = destination.z - origin.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(dy, horizontal) * Mth.RAD_TO_DEG);

        recruit.getLookControl().setLookAt(destination.x, destination.y, destination.z, 360.0F, 360.0F);
        recruit.setYRot(yaw);
        recruit.setYHeadRot(yaw);
        recruit.yBodyRot = yaw;
        recruit.setXRot(Mth.clamp(pitch, -90.0F, 90.0F));
    }

    private static void regenMana(AbstractRecruitEntity recruit) {
        CompoundTag data = getCompatData(recruit);
        float maxMana = getEffectiveMaxMana(recruit);
        float current = data.contains(MANA_KEY) ? data.getFloat(MANA_KEY) : maxMana;
        float previousCapacity = data.contains(MANA_CAPACITY_KEY) ? data.getFloat(MANA_CAPACITY_KEY) : 0.0F;
        if (previousCapacity < maxMana) {
            current = maxMana;
        }
        float regenPerTick = RecruitSpellCompatConfig.MANA_REGEN_PER_SECOND.get().floatValue() / 20.0F;
        data.putFloat(MANA_KEY, Mth.clamp(current + regenPerTick, 0.0F, maxMana));
        data.putFloat(MANA_CAPACITY_KEY, maxMana);
        saveCompatData(recruit, data);
    }

    private static float getEffectiveMaxMana(AbstractRecruitEntity recruit) {
        float configuredMax = RecruitSpellCompatConfig.MAX_MANA.get().floatValue();
        int equippedSpellCost = Math.max(
                getHighestSpellCost(recruit.getMainHandItem()),
                getHighestSpellCost(recruit.getOffhandItem())
        );
        return Math.max(MINIMUM_EFFECTIVE_MANA, Math.max(configuredMax, equippedSpellCost));
    }

    private static int getHighestSpellCost(ItemStack stack) {
        if (!ensureSpellContainer(stack)) {
            return 0;
        }
        int highest = 0;
        for (SpellSlot slot : ISpellContainer.get(stack).getActiveSpells()) {
            if (slot != null && slot.getSpell() != null) {
                highest = Math.max(highest, getRecruitManaCost(slot.getSpell(), Math.max(1, slot.getLevel())));
            }
        }
        return highest;
    }

    private static boolean ensureSpellContainer(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (!ISpellContainer.isSpellContainer(stack) && stack.getItem() instanceof IPresetSpellContainer preset) {
            preset.initializeSpellContainer(stack);
        }
        return ISpellContainer.isSpellContainer(stack);
    }

    private static int getRecruitManaCost(AbstractSpell spell, int spellLevel) {
        double cost = spell.getManaCost(spellLevel) * RecruitSpellCompatConfig.MANA_COST_MULTIPLIER.get();
        return Math.max(0, Mth.ceil(cost));
    }

    private static void setCooldowns(AbstractRecruitEntity recruit, CompoundTag data, AbstractSpell spell, boolean likelySummon) {
        int min = RecruitSpellCompatConfig.MIN_CAST_INTERVAL_TICKS.get();
        int max = Math.max(min, RecruitSpellCompatConfig.MAX_CAST_INTERVAL_TICKS.get());
        int globalDelay = recruit.getRandom().nextIntBetweenInclusive(min, max);
        data.putInt(NEXT_CAST_TICK_KEY, recruit.tickCount + globalDelay);

        int spellCooldown = Math.max(spell.getSpellCooldown(), globalDelay);
        if (likelySummon) {
            spellCooldown = Mth.ceil(spellCooldown * RecruitSpellCompatConfig.SUMMON_COOLDOWN_MULTIPLIER.get());
        }
        CompoundTag cooldowns = data.getCompound(COOLDOWNS_KEY);
        cooldowns.putInt(spell.getSpellId(), recruit.tickCount + spellCooldown);
        data.put(COOLDOWNS_KEY, cooldowns);
    }

    private static boolean isBlacklisted(String spellId) {
        for (String value : RecruitSpellCompatConfig.BLACKLISTED_SPELLS.get()) {
            if (spellId.equals(value)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isLikelySummonSpell(String spellId) {
        String id = spellId.toLowerCase(Locale.ROOT);
        return id.contains("summon")
                || id.contains("raise")
                || id.contains("minion")
                || id.contains("wisp")
                || id.contains("portal")
                || id.contains("dead")
                || id.contains("skeleton")
                || id.contains("fang");
    }

    private static void tagFreshSummons(ServerLevel level, AbstractRecruitEntity recruit) {
        AABB area = recruit.getBoundingBox().inflate(12.0);
        long expiresAt = level.getGameTime() + RecruitSpellCompatConfig.SUMMON_LIFETIME_TICKS.get();
        int maxNewTags = Math.max(0, RecruitSpellCompatConfig.MAX_SUMMONS_PER_RECRUIT.get());
        int tagged = 0;

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, candidate -> isFreshSummonCandidate(recruit, candidate))) {
            if (tagged >= maxNewTags) {
                break;
            }
            CompoundTag data = entity.getPersistentData();
            assignSummoner(entity, recruit);
            data.putUUID(SUMMON_OWNER_KEY, recruit.getUUID());
            data.putLong(SUMMON_EXPIRES_KEY, expiresAt);
            entity.addTag("RecruitSpellSummon");
            copyTeam(recruit, entity);
            if (entity instanceof Mob mob && isValidTarget(recruit, recruit.getTarget())) {
                mob.setTarget(recruit.getTarget());
            }
            tagged++;
        }
    }

    private static boolean isFreshSummonCandidate(AbstractRecruitEntity recruit, LivingEntity candidate) {
        if (candidate == recruit || candidate instanceof Player || candidate instanceof AbstractRecruitEntity) {
            return false;
        }
        if (!candidate.isAlive() || candidate.tickCount > 20) {
            return false;
        }
        if (candidate.getPersistentData().hasUUID(SUMMON_OWNER_KEY)) {
            return false;
        }
        if (candidate instanceof IMagicSummon summon) {
            Entity currentSummoner = summon.getSummoner();
            return currentSummoner == null || currentSummoner == recruit;
        }
        return hasSummonerSetter(candidate);
    }

    private static boolean hasSummonerSetter(LivingEntity entity) {
        try {
            entity.getClass().getMethod("setSummoner", LivingEntity.class);
            return true;
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }

    private static void assignSummoner(LivingEntity summon, LivingEntity recruit) {
        try {
            summon.getClass().getMethod("setSummoner", LivingEntity.class).invoke(summon, recruit);
        } catch (ReflectiveOperationException ignored) {
            // Some IMagicSummon implementations receive their owner in the constructor and expose no setter.
        }
    }

    private static void openSummonClaimWindow(ServerLevel level, AbstractRecruitEntity recruit) {
        SUMMON_CLAIM_UNTIL.put(recruit.getUUID(), level.getGameTime() + SUMMON_CLAIM_WINDOW_TICKS);
        tagFreshSummons(level, recruit);
    }

    private static void claimDelayedSummons(AbstractRecruitEntity recruit, ServerLevel level) {
        Long claimUntil = SUMMON_CLAIM_UNTIL.get(recruit.getUUID());
        if (claimUntil == null) {
            return;
        }
        if (!recruit.isAlive() || level.getGameTime() > claimUntil) {
            SUMMON_CLAIM_UNTIL.remove(recruit.getUUID());
            return;
        }
        tagFreshSummons(level, recruit);
    }

    private static void copyTeam(AbstractRecruitEntity recruit, Entity entity) {
        if (recruit.getTeam() instanceof PlayerTeam team) {
            recruit.level().getScoreboard().addPlayerToTeam(entity.getScoreboardName(), team);
        }
    }

    private static int countOwnedSummons(AbstractRecruitEntity recruit, LivingEntity target) {
        AABB area = recruit.getBoundingBox().minmax(target.getBoundingBox()).inflate(48.0);
        UUID owner = recruit.getUUID();
        return recruit.level().getEntitiesOfClass(LivingEntity.class, area, candidate -> {
            CompoundTag data = candidate.getPersistentData();
            return data.hasUUID(SUMMON_OWNER_KEY) && owner.equals(data.getUUID(SUMMON_OWNER_KEY));
        }).size();
    }

    private static void cleanupTaggedSummon(LivingEntity entity, ServerLevel level) {
        CompoundTag data = entity.getPersistentData();
        if (!data.hasUUID(SUMMON_OWNER_KEY)) {
            return;
        }
        long expiresAt = data.getLong(SUMMON_EXPIRES_KEY);
        if (expiresAt > 0L && level.getGameTime() >= expiresAt) {
            entity.discard();
        }
    }

    private static CompoundTag getCompatData(AbstractRecruitEntity recruit) {
        CompoundTag persistent = recruit.getPersistentData();
        return persistent.getCompound(DATA_KEY);
    }

    private static void saveCompatData(AbstractRecruitEntity recruit, CompoundTag data) {
        recruit.getPersistentData().put(DATA_KEY, data);
    }

    private record SpellChoice(ItemStack stack, InteractionHand hand, AbstractSpell spell, int level, boolean isLikelySummon) {
    }

    private record PendingCast(SpellChoice choice, UUID targetId, int remainingTicks) {
        private PendingCast withRemainingTicks(int ticks) {
            return new PendingCast(choice, targetId, ticks);
        }

        private PendingCast withTargetId(UUID id) {
            return new PendingCast(choice, id, remainingTicks);
        }
    }

    private enum CastAttempt {
        FAILED,
        STARTED,
        COMPLETED
    }
}
