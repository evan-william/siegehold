package com.rabpitz.siegeeventcard;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = SiegeEventCard.MOD_ID)
public final class CardEvents {
    private static final UUID MAX_HEALTH_ID = id("max_health");
    private static final UUID ATTACK_DAMAGE_ID = id("attack_damage");
    private static final UUID SPEED_ID = id("speed");
    private static final UUID ARMOR_ID = id("armor");
    private static final UUID KNOCKBACK_ID = id("knockback");
    private static final UUID ATTACK_SPEED_ID = id("attack_speed");
    private static final UUID MAX_MANA_ID = id("max_mana");
    private static final UUID MANA_REGEN_ID = id("mana_regen");
    private static final UUID COOLDOWN_ID = id("cooldown_reduction");
    private static final UUID CAST_SPEED_ID = id("cast_speed");

    private CardEvents() {
    }

    @SubscribeEvent
    public static void raidProjectile(net.minecraftforge.event.entity.ProjectileImpactEvent event) {
        if (event.getProjectile().level() instanceof ServerLevel && WarbrandSiege.defenderShot(event.getProjectile())
                && event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit
                && !WarbrandSiege.defenderTarget(hit.getEntity())) {
            event.setImpactResult(net.minecraftforge.event.entity.ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
            return;
        }
        RaidArtillery.impact(event);
    }

    @SubscribeEvent
    public static void defenderSiegeExplosion(net.minecraftforge.event.level.ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel)
                || !WarbrandSiege.defenderShot(event.getExplosion().getDirectSourceEntity())) return;
        event.getAffectedBlocks().clear();
        event.getAffectedEntities().removeIf(entity -> !WarbrandSiege.defenderTarget(entity));
    }

    @SubscribeEvent
    public static void protectMerchants(net.minecraftforge.event.entity.EntityStruckByLightningEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.npc.Villager villager
                && villager.level() instanceof ServerLevel
                && (villager.isNoAi() && villager.isInvulnerable()
                || villager.getTags().stream().anyMatch(tag -> tag.startsWith("PVE")
                        && (tag.equals("PVEShopNPC") || tag.contains("Merchant") || tag.contains("Quartermaster")
                        || tag.endsWith("Master"))))) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void raidStopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
        RaidTactics.clear(event.getServer().overworld());
    }

    @SubscribeEvent
    public static void raidEngineerDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity().level() instanceof ServerLevel level) {
            WarbrandSiege.removeVehicle(level, event.getEntity());
            RaidSpecialUnits.pirateCommanderDeath(level, event.getEntity());
        }
    }

    @SubscribeEvent
    public static void raidFriendlyFire(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) return;
        if ((WarbrandSiege.defenderShot(event.getSource().getEntity())
                || WarbrandSiege.defenderShot(event.getSource().getDirectEntity())) && !WarbrandSiege.defenderTarget(target)) {
            event.setCanceled(true);
            return;
        }
        if (RaidSpecialUnits.rejectsDamage(target, event.getSource()) || RaidSpecialUnits.parry(level, target, event.getSource())) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == target) return;
        if (RaidTactics.blocksFriendlyFire(level, attacker, target)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void raidFormationTarget(net.minecraftforge.event.entity.living.LivingChangeTargetEvent event) {
        if (event.getNewTarget() != null && event.getEntity().level() instanceof ServerLevel level
                && (RaidTactics.holdingFormation(level, event.getEntity())
                || WarbrandSiege.defender(event.getEntity()) && !WarbrandSiege.defenderTarget(event.getNewTarget())))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        RaidTactics.tick(level);
        if (level.getGameTime() % 40L == 0L) {
            CardSavedData data = CardSavedData.get(level);
            migrateLegacySpecialLawRewards(data);
            CardServer.setScore(level, "#SEC_WaveCapBonus", "PVE", Math.max(0, data.modifier(EffectType.WAVE_CAP_FLAT)));
            CardServer.setScore(level, "#SEC_ElitePressure", "PVE", Math.max(0, data.modifier(EffectType.NEXT_WAVE_ELITE_FLAT)));
            SpecialCardRuntime.enforceEternalNight(level, data);
        }
    }

    private static void migrateLegacySpecialLawRewards(CardSavedData data) {
        String marker = "__special_reward_policy_v1";
        if (data.appliedIds.contains(marker)) return;
        ArrayList<String> applied = new ArrayList<>(data.appliedIds);
        boolean changed = false;
        for (String id : applied) {
            EventCard card = CardRegistry.byId(id);
            if (card == null || card.deck() != CardDeck.SPECIAL) continue;
            for (CardEffect reward : CardRegistry.legacySpecialLawRewards(card)) {
                data.modifiers.merge(reward.type(), reward.amount(), Integer::sum);
                changed = true;
            }
        }
        data.appliedIds.add(marker);
        if (changed) data.modifierVersion++;
        data.setDirty();
    }

    @SubscribeEvent
    public static void livingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        LivingEntity entity = event.getEntity();
        WarbrandSiege.speed(entity);
        if (entity.tickCount % 20 == 0) {
            RaidTactics.refreshLeadership(entity);
            RaidBodies.refresh(entity, RaidTactics.officer(entity));
            RaidSpecialUnits.mountArmor(entity);
            DragonGuard.remember(level, entity);
            WarbrandSiege.tick(level, entity);
            if (entity instanceof Mob mob) RaidArtillery.refreshHullVisibility(level, mob);
        }
        if (entity.tickCount % 40 != 0) {
            return;
        }
        CardSavedData data = CardSavedData.get(level);
        if (entity instanceof ServerPlayer && data.modifier(EffectType.PLAYER_PERMANENT_SLOWNESS_LEVEL) > 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, Math.max(0, Math.min(9, data.modifier(EffectType.PLAYER_PERMANENT_SLOWNESS_LEVEL) - 1)), true, false));
        } else if (isEnemy(entity) && data.modifier(EffectType.ENEMY_PERMANENT_SLOWNESS_LEVEL) > 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, Math.max(0, Math.min(9, data.modifier(EffectType.ENEMY_PERMANENT_SLOWNESS_LEVEL) - 1)), true, false));
        }
        int version = data.modifierVersion;
        if (entity.getPersistentData().getInt("SEC_ModVer") == version) {
            return;
        }
        if (entity instanceof ServerPlayer player) {
            applyPlayer(player, data, version);
        } else if (isEnemy(entity)) {
            applyEnemy(entity, data, version);
        } else if (isDefenderRecruit(entity)) {
            applyRecruit(entity, data, version);
        }
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        if (SpecialCardRuntime.isSharing()) {
            return;
        }
        if (MutationRuntime.isReactiveDamage()) {
            return;
        }
        CardSavedData data = CardSavedData.get(level);
        DamageSource source = event.getSource();
        float amount = event.getAmount();
        String enemyDamageSignature = isEnemy(event.getEntity()) ? damageSignature(source) : null;
        if (source.getEntity() instanceof Player && enemyDamageSignature != null) {
            int bonus = data.modifier(EffectType.PLAYER_DAMAGE_PERCENT);
            if (source.getDirectEntity() != null && source.getDirectEntity() != source.getEntity()) {
                bonus += data.modifier(EffectType.PLAYER_PROJECTILE_DAMAGE_PERCENT);
            }
            String sig = enemyDamageSignature;
            if (isMagic(sig)) bonus += data.modifier(EffectType.PLAYER_MAGIC_DAMAGE_PERCENT);
            bonus += elementDamageBonus(data, sig);
            bonus += SpecialCardRuntime.weatherDamageBonus(data, sig);
            bonus += SpecialCardRuntime.blackSunPlayerElementBonus(data, sig);
            amount *= 1.0F + clamp(bonus, -85, 300) / 100.0F;
            if (SpecialCardRuntime.isRotatingChampion(data, source.getEntity())) amount *= 3.0F;
            SpecialCardRuntime.recordElementalDamage(data, sig, amount);
        }
        LivingEntity recruitAttacker = source.getEntity() instanceof LivingEntity living && isDefenderRecruit(living)
                ? living
                : null;
        if (recruitAttacker != null && enemyDamageSignature != null) {
            int bonus = data.modifier(EffectType.RECRUIT_DAMAGE_PERCENT);
            String sig = enemyDamageSignature;
            if (isMagic(sig)) bonus += data.modifier(EffectType.RECRUIT_MAGIC_DAMAGE_PERCENT);
            if (source.getDirectEntity() != null && source.getDirectEntity() != source.getEntity()) {
                bonus += data.modifier(EffectType.RECRUIT_PROJECTILE_DAMAGE_PERCENT);
            }
            amount *= 1.0F + clamp(bonus, -85, 300) / 100.0F;
            if (event.getEntity() instanceof ServerPlayer && SpecialCardRuntime.isRotatingChampion(data, event.getEntity())) amount *= 5.0F;
        }
        LivingEntity enemyAttacker = source.getEntity() instanceof LivingEntity living && isEnemy(living) ? living : null;
        if (enemyDamageSignature == null && isEnemyDamage(source)) {
            int wave = Math.max(0, Math.min(100, CardServer.score(level, "#Wave", "PVE")));
            amount *= 1.0F + wave * 0.05F;
            int bonus = data.modifier(EffectType.ENEMY_DAMAGE_PERCENT);
            bonus += SpecialCardRuntime.blackSunEnemyDamage(data);
            if (enemyAttacker != null && data.enragedFactions.contains(
                    SpecialCardRuntime.factionOf(level, enemyAttacker))) {
                bonus += 25;
            }
            if (enemyAttacker != null && isCommander(enemyAttacker)) {
                bonus += data.modifier(EffectType.COMMANDER_DAMAGE_PERCENT);
            }
            if (source.getDirectEntity() != null && source.getDirectEntity() != source.getEntity()) {
                bonus += data.modifier(EffectType.ENEMY_PROJECTILE_DAMAGE_PERCENT);
                bonus += SpecialCardRuntime.blackSunEnemyProjectile(data);
            }
            amount *= 1.0F + clamp(bonus, -85, 300) / 100.0F;
            if (enemyAttacker != null && SpecialCardRuntime.isJackpotEnemy(enemyAttacker)) amount *= 8.0F;
        }
        if (enemyDamageSignature != null) {
            String sig = enemyDamageSignature;
            int resist = 0;
            if (isMagic(sig)) {
                resist += data.modifier(EffectType.ENEMY_MAGIC_RESIST_PERCENT);
                resist += SpecialCardRuntime.mutationMagicResistance(event.getEntity(), sig);
                resist += SpecialCardRuntime.blackSunEnemyMagicResistance(data);
            }
            resist += elementResist(data, sig);
            resist += SpecialCardRuntime.adaptiveResistance(data, sig);
            if (resist != 0) {
                amount *= Math.max(0.15F, 1.0F - clamp(resist, -100, 85) / 100.0F);
            }
        }
        amount = MutationRuntime.modifyDamage(level, event.getEntity(), source, amount);
        if (DragonGuard.protects(level, event.getEntity())) amount *= .20F;
        if (RaidSpecialUnits.ward(level, event.getEntity(), source)) amount *= .15F;
        if (enemyAttacker != null && !isEnemy(event.getEntity())) {
            int lifesteal = data.modifier(EffectType.ENEMY_LIFESTEAL_PERCENT)
                    + SpecialCardRuntime.blackSunEnemyLifesteal(data);
            if (lifesteal > 0 && !enemyAttacker.isDeadOrDying()) {
                enemyAttacker.heal(Math.max(0.0F, amount) * clamp(lifesteal, 0, 75) / 100.0F);
            }
            SpecialCardRuntime.onEnemyDamageDealt(enemyAttacker, amount);
        }
        if (recruitAttacker != null && isEnemy(event.getEntity())) {
            int lifesteal = data.modifier(EffectType.RECRUIT_LIFESTEAL_PERCENT);
            if (lifesteal > 0 && !recruitAttacker.isDeadOrDying()) {
                recruitAttacker.heal(Math.max(0.0F, amount) * clamp(lifesteal, 0, 75) / 100.0F);
            }
        }
        if (source.getEntity() instanceof Player player && isEnemy(event.getEntity())) {
            int lifesteal = data.modifier(EffectType.PLAYER_LIFESTEAL_PERCENT);
            if (SpecialCardRuntime.isRotatingChampion(data, player)) lifesteal += 25;
            if (lifesteal > 0 && !player.isDeadOrDying()) {
                player.heal(Math.max(0.0F, amount) * clamp(lifesteal, 0, 75) / 100.0F);
            }
            if (player instanceof ServerPlayer serverPlayer) SpecialCardRuntime.recordPlayerDamage(data, serverPlayer, amount);
        }
        amount = SpecialCardRuntime.shareDamage(level, event.getEntity(), source, amount, data);
        event.setAmount(Math.max(0.0F, amount));
    }

    @SubscribeEvent
    public static void heal(LivingHealEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        CardSavedData data = CardSavedData.get(level);
        if (data.hasRule(SpecialRule.MORTAL_CROWN) && event.getEntity().getTags().contains("PVEKing")) {
            event.setCanceled(true);
            return;
        }
        if (SpecialCardRuntime.isSharing()) {
            return;
        }
        int modifier = event.getEntity() instanceof ServerPlayer
                ? data.modifier(EffectType.PLAYER_HEALING_PERCENT)
                : isEnemy(event.getEntity())
                ? data.modifier(EffectType.ENEMY_HEALING_PERCENT)
                : 0;
        if (modifier != 0) {
            event.setAmount(Math.max(0.0F, event.getAmount() * (1.0F + clamp(modifier, -100, 300) / 100.0F)));
        }
        event.setAmount(SpecialCardRuntime.shareHealing(level, event.getEntity(), event.getAmount(), data));
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void reduceSpellManaCost(SpellOnCastEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int reduction = clamp(CardSavedData.get(player.serverLevel())
                .modifier(EffectType.PLAYER_MANA_COST_REDUCTION_PERCENT), -200, 85);
        if (reduction == 0 || event.getManaCost() <= 0) {
            return;
        }
        double multiplier = 1.0D - reduction / 100.0D;
        event.setManaCost(Math.max(0, (int) Math.ceil(event.getManaCost() * multiplier)));
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CardServer.syncTo(player, CardSavedData.get(player.serverLevel()), "");
            ReputationNetwork.sync(player, false, "");
        }
    }

    @SubscribeEvent
    public static void openMerchant(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getTarget() instanceof AbstractVillager merchant)
                || !(player.level() instanceof ServerLevel level)) return;
        CardSavedData data = CardSavedData.get(level);
        if (!data.hasRule(SpecialRule.INFLATION) || data.inflationStartWave <= 0) return;
        int wave = Math.max(data.inflationStartWave, CardServer.score(level, "#Wave", "PVE"));
        int steps = Math.max(0, wave - data.inflationStartWave + 1);
        int oldSteps = merchant.getPersistentData().getInt("SEC_InflationPriceSteps");
        merchant.getOffers().forEach(offer -> {
            int base = Math.max(1, offer.getBaseCostA().getCount());
            int surcharge = Math.max(1, (int) Math.ceil(base * 0.05D * steps));
            int previousSurcharge = oldSteps <= 0 ? 0 : Math.max(1, (int) Math.ceil(base * 0.05D * oldSteps));
            int currentDiff = offer.getSpecialPriceDiff();

            // Vanilla rebuilds player-specific prices whenever the trade menu opens.
            // If the prior inflation is still present, only apply the difference;
            // otherwise reapply the complete current-wave surcharge.
            int adjustment = oldSteps > 0 && currentDiff >= previousSurcharge
                    ? surcharge - previousSurcharge
                    : surcharge;
            if (adjustment != 0) offer.addToSpecialPriceDiff(adjustment);
        });
        merchant.getPersistentData().putInt("SEC_InflationPriceSteps", steps);
    }

    private static void applyPlayer(ServerPlayer player, CardSavedData data, int version) {
        apply(player, Attributes.MAX_HEALTH, MAX_HEALTH_ID, "sec_player_health", data.modifier(EffectType.PLAYER_MAX_HEALTH_PERCENT));
        apply(player, Attributes.MOVEMENT_SPEED, SPEED_ID, "sec_player_speed", data.modifier(EffectType.PLAYER_SPEED_PERCENT));
        apply(player, Attributes.ARMOR, ARMOR_ID, "sec_player_armor", data.modifier(EffectType.PLAYER_ARMOR_PERCENT));
        apply(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID, "sec_player_attack_speed", data.modifier(EffectType.PLAYER_ATTACK_SPEED_PERCENT));
        apply(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, "sec_player_knockback", data.modifier(EffectType.PLAYER_KNOCKBACK_RESIST_PERCENT));
        applyOptional(player, "irons_spellbooks:max_mana", MAX_MANA_ID, "sec_player_max_mana", data.modifier(EffectType.PLAYER_MAX_MANA_PERCENT));
        applyOptional(player, "irons_spellbooks:mana_regen", MANA_REGEN_ID, "sec_player_mana_regen", data.modifier(EffectType.PLAYER_MANA_REGEN_PERCENT));
        applyOptionalAddition(player, "irons_spellbooks:cooldown_reduction", COOLDOWN_ID, "sec_player_cooldown", data.modifier(EffectType.PLAYER_COOLDOWN_REDUCTION_PERCENT));
        applyOptionalAddition(player, "irons_spellbooks:cast_time_reduction", CAST_SPEED_ID, "sec_player_cast_speed", data.modifier(EffectType.PLAYER_CAST_SPEED_PERCENT));
        player.getPersistentData().putInt("SEC_EventCritChancePercent",
                clamp(data.modifier(EffectType.PLAYER_CRIT_CHANCE_PERCENT), -95, 90));
        player.getPersistentData().putInt("SEC_EventCritDamagePercent",
                clamp(data.modifier(EffectType.PLAYER_CRIT_DAMAGE_PERCENT), -100, 500));
        capHealth(player);
        player.getPersistentData().putInt("SEC_ModVer", version);
    }

    private static void applyEnemy(LivingEntity entity, CardSavedData data, int version) {
        int health = data.modifier(EffectType.ENEMY_MAX_HEALTH_PERCENT) + SpecialCardRuntime.blackSunEnemyHealth(data);
        if (entity.level() instanceof ServerLevel level
                && data.enragedFactions.contains(SpecialCardRuntime.factionOf(level, entity))) {
            health += 20;
        }
        if (isCommander(entity)) {
            health += data.modifier(EffectType.COMMANDER_HEALTH_PERCENT);
        }
        apply(entity, Attributes.MAX_HEALTH, MAX_HEALTH_ID, "sec_enemy_health", health);
        // All enemy damage is handled once in LivingHurtEvent so spells and projectiles
        // receive the same modifier without double-dipping melee attribute damage.
        apply(entity, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_ID, "sec_enemy_damage", 0);
        apply(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, "sec_enemy_speed",
                data.modifier(EffectType.ENEMY_SPEED_PERCENT) + SpecialCardRuntime.blackSunEnemySpeed(data));
        apply(entity, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID, "sec_enemy_attack_speed", data.modifier(EffectType.ENEMY_ATTACK_SPEED_PERCENT));
        apply(entity, Attributes.ARMOR, ARMOR_ID, "sec_enemy_armor",
                data.modifier(EffectType.ENEMY_ARMOR_PERCENT) + SpecialCardRuntime.blackSunEnemyArmor(data));
        apply(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, "sec_enemy_knockback", data.modifier(EffectType.ENEMY_KNOCKBACK_RESIST_PERCENT));
        capHealth(entity);
        entity.getPersistentData().putInt("SEC_ModVer", version);
    }

    private static void applyRecruit(LivingEntity entity, CardSavedData data, int version) {
        apply(entity, Attributes.MAX_HEALTH, MAX_HEALTH_ID, "sec_recruit_health", data.modifier(EffectType.RECRUIT_HEALTH_PERCENT));
        apply(entity, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_ID, "sec_recruit_damage", 0);
        apply(entity, Attributes.ARMOR, ARMOR_ID, "sec_recruit_armor", data.modifier(EffectType.RECRUIT_RESISTANCE_PERCENT));
        apply(entity, Attributes.MOVEMENT_SPEED, SPEED_ID, "sec_recruit_speed", data.modifier(EffectType.RECRUIT_SPEED_PERCENT));
        apply(entity, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID, "sec_recruit_attack_speed", data.modifier(EffectType.RECRUIT_ATTACK_SPEED_PERCENT));
        apply(entity, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, "sec_recruit_knockback", data.modifier(EffectType.RECRUIT_KNOCKBACK_RESIST_PERCENT));
        capHealth(entity);
        entity.getPersistentData().putInt("SEC_ModVer", version);
    }

    private static void apply(LivingEntity entity, Attribute attribute, UUID id, String name, int percent) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        int clamped = clamp(percent, -90, 500);
        if (clamped != 0) {
            instance.addPermanentModifier(new AttributeModifier(id, name, clamped / 100.0D, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private static void applyOptional(LivingEntity entity, String attributeId, UUID id, String name, int percent) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(attributeId));
        if (attribute != null) {
            apply(entity, attribute, id, name, percent);
        }
    }

    private static void applyOptionalAddition(LivingEntity entity, String attributeId, UUID id, String name, int percent) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(attributeId));
        AttributeInstance instance = attribute == null ? null : entity.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        int clamped = clamp(percent, -90, 95);
        if (clamped != 0) {
            instance.addPermanentModifier(new AttributeModifier(id, name, clamped / 100.0D, AttributeModifier.Operation.ADDITION));
        }
    }

    private static void capHealth(LivingEntity entity) {
        if (entity.getHealth() > entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
        } else if (entity.getHealth() < entity.getMaxHealth() && !entity.getPersistentData().getBoolean("SEC_HealthFilled")) {
            entity.setHealth(entity.getMaxHealth());
            entity.getPersistentData().putBoolean("SEC_HealthFilled", true);
        }
    }

    private static boolean isEnemy(LivingEntity entity) {
        return entity.getTags().contains("PVEEnemy") || entity.getTags().contains("PVERecruitEnemy") || entity.getTeam() != null && "Attacker".equals(entity.getTeam().getName());
    }

    private static boolean isEnemyDamage(DamageSource source) {
        if (source.getEntity() instanceof LivingEntity living && isEnemy(living)) {
            return true;
        }
        Entity direct = source.getDirectEntity();
        return direct != null && (direct.getTags().contains("PVEEnemy")
                || direct.getTags().contains("PVEEnemyProjectile")
                || direct.getTags().contains("PVESiegeProjectile"));
    }

    private static boolean isDefenderRecruit(LivingEntity entity) {
        return !(entity instanceof Player) && (entity.getTags().contains("PVEDefender") || entity.getTeam() != null && "Defender".equals(entity.getTeam().getName()));
    }

    private static boolean isCommander(LivingEntity entity) {
        return entity.getTags().contains("PVEWarbrandCommander")
                || entity.getTags().contains("PVEDynastyCommander")
                || entity.getTags().contains("PVEPirateCaptain")
                || entity.getTags().contains("PVEHexboundArchon")
                || entity.getTags().contains("PVEDragonMarshal");
    }

    static String damageSignature(DamageSource source) {
        StringBuilder out = new StringBuilder(source.getMsgId()).append(' ');
        if (source instanceof SpellDamageSource spellSource) {
            AbstractSpell spell = spellSource.spell();
            if (spell != null) {
                if (spell.getSchoolType() != null && spell.getSchoolType().getId() != null) {
                    out.append(spell.getSchoolType().getId()).append(' ');
                }
                if (spell.getSpellResource() != null) {
                    out.append(spell.getSpellResource()).append(' ');
                }
                out.append(spell.getSpellId()).append(' ');
            }
        }
        source.typeHolder().unwrapKey().ifPresent(key -> out.append(key.location()).append(' '));
        if (source.getDirectEntity() != null) {
            ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(source.getDirectEntity().getType());
            out.append(id).append(' ');
        }
        return out.toString().toLowerCase(Locale.ROOT);
    }

    static boolean isMagic(String sig) {
        return sig.contains("spell") || sig.contains("magic") || sig.contains("irons_spellbooks") || sig.contains("traveloptics") || sig.contains("cataclysm_spellbooks") || sig.contains("somakespells");
    }

    private static int elementDamageBonus(CardSavedData data, String sig) {
        if (has(sig, "fire", "flame", "pyro", "magma")) return data.modifier(EffectType.PLAYER_FIRE_DAMAGE_PERCENT);
        if (has(sig, "ice", "frost", "cryo", "snow")) return data.modifier(EffectType.PLAYER_CRYO_DAMAGE_PERCENT);
        if (has(sig, "lightning", "thunder", "storm", "shock")) return data.modifier(EffectType.PLAYER_LIGHTNING_DAMAGE_PERCENT);
        if (has(sig, "holy", "radiant", "heal", "divine")) return data.modifier(EffectType.PLAYER_HOLY_DAMAGE_PERCENT);
        if (has(sig, "blood", "crimson")) return data.modifier(EffectType.PLAYER_BLOOD_DAMAGE_PERCENT);
        if (has(sig, "ender", "void", "rift")) return data.modifier(EffectType.PLAYER_ENDER_DAMAGE_PERCENT);
        if (has(sig, "nature", "poison", "root", "vine")) return data.modifier(EffectType.PLAYER_NATURE_DAMAGE_PERCENT);
        if (has(sig, "aqua", "water", "ocean", "tidal", "flood", "coral", "drown")) return data.modifier(EffectType.PLAYER_AQUA_DAMAGE_PERCENT);
        if (has(sig, "abyss", "kraken", "gravity")) return data.modifier(EffectType.PLAYER_ABYSSAL_DAMAGE_PERCENT);
        if (has(sig, "eldritch", "sculk", "sonic")) return data.modifier(EffectType.PLAYER_ELDRITCH_DAMAGE_PERCENT);
        if (has(sig, "techno", "laser", "orbital", "circuit")) return data.modifier(EffectType.PLAYER_TECHNO_DAMAGE_PERCENT);
        return 0;
    }

    private static int elementResist(CardSavedData data, String sig) {
        if (has(sig, "fire", "flame", "pyro", "magma")) return data.modifier(EffectType.ENEMY_FIRE_RESIST_PERCENT);
        if (has(sig, "ice", "frost", "cryo", "snow")) return data.modifier(EffectType.ENEMY_CRYO_RESIST_PERCENT);
        if (has(sig, "lightning", "thunder", "storm", "shock")) return data.modifier(EffectType.ENEMY_LIGHTNING_RESIST_PERCENT);
        if (has(sig, "holy", "radiant", "heal", "divine")) return data.modifier(EffectType.ENEMY_HOLY_RESIST_PERCENT);
        if (has(sig, "blood", "crimson")) return data.modifier(EffectType.ENEMY_BLOOD_RESIST_PERCENT);
        if (has(sig, "ender", "void", "rift")) return data.modifier(EffectType.ENEMY_ENDER_RESIST_PERCENT);
        if (has(sig, "nature", "poison", "root", "vine")) return data.modifier(EffectType.ENEMY_NATURE_RESIST_PERCENT);
        if (has(sig, "aqua", "water", "ocean", "tidal", "flood", "coral", "drown")) return data.modifier(EffectType.ENEMY_AQUA_RESIST_PERCENT);
        if (has(sig, "abyss", "kraken", "gravity")) return data.modifier(EffectType.ENEMY_ABYSSAL_RESIST_PERCENT);
        if (has(sig, "eldritch", "sculk", "sonic")) return data.modifier(EffectType.ENEMY_ELDRITCH_RESIST_PERCENT);
        if (has(sig, "techno", "laser", "orbital", "circuit")) return data.modifier(EffectType.ENEMY_TECHNO_RESIST_PERCENT);
        return 0;
    }

    private static boolean has(String sig, String... needles) {
        for (String needle : needles) {
            if (sig.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static UUID id(String name) {
        return UUID.nameUUIDFromBytes(("siege_event_card:" + name).getBytes(StandardCharsets.UTF_8));
    }
}
