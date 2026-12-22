package com.rabpitz.siegeeventcard;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = SiegeEventCard.MOD_ID)
public final class SpecialCardRuntime {
    private static final Random RANDOM = new Random();
    private static final ArrayList<PendingRevive> REVIVES = new ArrayList<>();
    private static final ThreadLocal<Boolean> SHARING = ThreadLocal.withInitial(() -> false);
    private static final String[] WEATHER_ELEMENTS = {
            "Fire", "Cryo", "Lightning", "Blood", "Holy", "Ender",
            "Nature", "Aqua", "Abyssal", "Eldritch", "Technomancy"
    };

    private SpecialCardRuntime() {
    }

    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ServerLevel level = event.getServer().overworld();
        long tick = level.getGameTime();
        CardSavedData data = CardSavedData.get(level);
        tickRevives(level, tick);
        ReputationRuntime.tick(level, data, tick);
        if (tick % 20L != 0L || CardServer.score(level, "#Active", "PVE") != 1) return;
        data.validateRuleMask();

        CardServer.setScore(level, "#SEC_TotalWar", "PVE", data.hasRule(SpecialRule.TOTAL_WAR) ? 1 : 0);
        CardServer.setScore(level, "#SEC_TwinCommand", "PVE", data.hasRule(SpecialRule.TWIN_COMMAND) ? 1 : 0);
        CardServer.setScore(level, "#SEC_ApocalypseChoir", "PVE", data.hasRule(SpecialRule.APOCALYPSE_CHOIR) ? 1 : 0);
        CardServer.setScore(level, "#SEC_OverlappingFronts", "PVE", data.hasRule(SpecialRule.OVERLAPPING_FRONTS) ? 1 : 0);
        CardServer.setScore(level, "#SEC_ElementalBirth", "PVE", data.hasRule(SpecialRule.ELEMENTAL_BIRTH) ? 1 : 0);
        CardServer.setScore(level, "#SEC_Diplomation", "PVE", data.hasRule(SpecialRule.DIPLOMATION) ? 1 : 0);
        CardServer.setScore(level, "#SEC_AlliedFaction", "PVE", data.activeAlliance);
        if (CardServer.score(level, "#RecruitRaidActive", "PVE") != 1) {
            CardServer.setScore(level, "#SEC_MultiFactionRaid", "PVE", 0);
            CardServer.setScore(level, "#SEC_TwinRaidActive", "PVE", 0);
            CardServer.setScore(level, "#SEC_CivilWarRaid", "PVE", 0);
        }
        if (data.hasRule(SpecialRule.TOTAL_WAR)) CardServer.setScore(level, "#NextWave", "PVE", 0);
        updateWaveStates(level, data);
        if (data.hasRule(SpecialRule.BLACK_SUN)) tickBlackSun(level, data);
        if (data.hasRule(SpecialRule.SUDDEN_DEATH)) tickSuddenDeath(level, data);
        if (data.hasRule(SpecialRule.OVERLAPPING_FRONTS)) tickOverlappingFronts(level, data, tick);
        if (data.hasRule(SpecialRule.TWIN_COMMAND) || data.hasRule(SpecialRule.CIVIL_WAR) || data.forcedRaidMode != 0) {
            tickRecruitRaidModes(level, data);
        }
        tickFactionSurrender(level, data);
        if (data.hasRule(SpecialRule.APOCALYPSE_CHOIR)) tickApocalypseChoir(level, data);
        if (data.hasRule(SpecialRule.DEBT_OF_DAWN)) tickDebtOfDawn(level, data, tick);
    }

    @SubscribeEvent
    public static void livingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        LivingEntity entity = event.getEntity();
        CardSavedData data = CardSavedData.get(level);
        if (entity.tickCount % 20 == 0 && data.hasRule(SpecialRule.MORTAL_CROWN) && entity.getTags().contains("PVEKing")) {
            entity.removeEffect(MobEffects.REGENERATION);
        }
        if (entity instanceof ServerPlayer player && entity.tickCount % 20 == 0) {
            tickChampionPlayer(player, data);
        }
        if (entity instanceof AbstractRecruitEntity recruit
                && recruit.getTags().contains("PVEBetrayedRecruit") && entity.tickCount % 20 == 0) {
            enforceBetrayedEnemyState(level, recruit);
        }
        if (entity.getTags().contains("SECSurrenderPending")) {
            if (entity instanceof Mob mob) {
                mob.setTarget(null);
                mob.getNavigation().stop();
            }
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 255, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 255, true, false));
        }
        if (entity.tickCount % 20 == 0 && entity instanceof AbstractRecruitEntity recruit && isDefenderRecruit(recruit)) {
            if (CardServer.score(level, "#SEC_CivilWarRaid", "PVE") == 1) {
                recruit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, true, true));
                recruit.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 1, true, true));
                recruit.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 50, 1, true, false));
            }
        }
        if (!isEnemy(entity) || entity.getTags().contains("SECGraveMarker")) return;
        if (data.hasRule(SpecialRule.SUDDEN_DEATH) && CardServer.score(level, "#Wave", "PVE") >= 50) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 1, true, true));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, true, true));
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, true));
        }
        applyJackpotState(level, entity, data);
        tickBurdenAggro(level, entity, data);
        if (entity.tickCount % 20 == 0 && data.hasRule(SpecialRule.CIVIL_WAR)
                && entity.getTags().contains("PVERecruitEnemy")
                && !entity.getPersistentData().getBoolean("SEC_CivilWar")
                && CardServer.score(level, "#SEC_CivilWarRaid", "PVE") == 1) {
            inheritCivilFaction(level, entity);
        }
        tickCivilWarAggro(level, entity, data);
        if (data.hasRule(SpecialRule.RELENTLESS_PURSUIT) && entity.tickCount % 20 == 0) {
            tickRelentlessPursuit(level, entity);
        }
        if (data.hasRule(SpecialRule.RULE_OF_THREE) && !entity.getPersistentData().getBoolean("SEC_MutationChecked")) {
            entity.getPersistentData().putBoolean("SEC_MutationChecked", true);
            if (++data.mutationSpawnCounter % 3 == 0) {
                MutationRuntime.apply(level, entity, data.mutationSpawnCounter / 3,
                        Math.max(1, CardServer.score(level, "#Wave", "PVE")));
            }
            data.setDirty();
        }
        MutationRuntime.tick(level, entity);
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        ReputationRuntime.onHurt(event);
        if (!(event.getEntity().level() instanceof ServerLevel level) || !isEnemy(event.getEntity())) return;
        CardSavedData data = CardSavedData.get(level);
        if (!data.hasRule(SpecialRule.RELENTLESS_PURSUIT)) return;
        resetRelentlessPursuit(event.getEntity(), level.getGameTime());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void surrenderTruceDamage(LivingHurtEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (event.getEntity().getTags().contains("SECSurrenderPending")
                || attacker != null && attacker.getTags().contains("SECSurrenderPending")) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void diplomationPersuasion(LivingHurtEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)
                || !(event.getEntity() instanceof AbstractRecruitEntity recruit)
                || !(event.getSource().getEntity() instanceof ServerPlayer player)
                || event.getSource().getDirectEntity() != player) return;
        CardSavedData data = CardSavedData.get(level);
        if (!data.hasRule(SpecialRule.DIPLOMATION)
                || CardServer.score(level, "#RecruitRaidActive", "PVE") != 1
                || !recruit.getTags().contains("PVERecruitEnemy")
                || !isEnemy(recruit) || isCommander(recruit) || recruit.getTags().contains("PVEKing")
                || recruit.getTags().contains("SECSurrenderPending")
                || !player.isCrouching() || !player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()
                || recruit.getHealth() > recruit.getMaxHealth() * 0.40F) return;

        event.setCanceled(true);
        long now = level.getGameTime();
        long readyAt = recruit.getPersistentData().getLong("SEC_DiplomationNextAttempt");
        if (readyAt > now) {
            long seconds = Math.max(1L, (readyAt - now + 19L) / 20L);
            player.sendSystemMessage(Component.literal("[Diplomation] ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    .append(Component.literal("You cannot persuade " + recruit.getDisplayName().getString()
                            + " again for " + seconds + "s.").withStyle(ChatFormatting.GRAY)));
            return;
        }
        recruit.getPersistentData().putLong("SEC_DiplomationNextAttempt", now + 600L);
        int faction = factionOf(level, recruit);
        LivingEntity commander = newestCommander(level, faction);
        if (commander != null && commander.isAlive()) {
            player.sendSystemMessage(Component.literal("[Diplomation] ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    .append(Component.literal(recruit.getDisplayName().getString() + " rejects you while "
                            + factionName(faction) + "'s commander still lives.").withStyle(ChatFormatting.RED)));
            return;
        }
        double chance = persuasionChance(recruit);
        if (RANDOM.nextDouble() >= chance) {
            player.sendSystemMessage(Component.literal("[Diplomation] ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    .append(Component.literal(recruit.getDisplayName().getString() + " rejected your persuasion at "
                                    + Math.round(chance * 100.0D) + "% chance.")
                            .withStyle(ChatFormatting.RED)));
            return;
        }
        SiegeFaction origin = SiegeFaction.byId(faction);
        if (!convertToDefender(level, recruit, player)) {
            player.sendSystemMessage(Component.literal("[Diplomation] Your command roster cannot accept another recruit.")
                    .withStyle(ChatFormatting.RED));
        } else {
            ReputationRuntime.onPersuaded(level, origin);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void diplomationBetrayal(LivingHurtEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)
                || !(event.getEntity() instanceof AbstractRecruitEntity recruit)
                || !isDefenderRecruit(recruit) || recruit.getTags().contains("PVEKing")
                || recruit.getTags().contains("SECAllianceAid")
                || !(event.getSource().getEntity() instanceof LivingEntity attacker) || !isEnemy(attacker)) return;
        CardSavedData data = CardSavedData.get(level);
        if (!data.hasRule(SpecialRule.DIPLOMATION)
                || CardServer.score(level, "#RecruitRaidActive", "PVE") != 1) return;
        float projectedHealth = recruit.getHealth() - Math.max(0.0F, event.getAmount());
        if (projectedHealth > recruit.getMaxHealth() * 0.30F) return;
        long now = level.getGameTime();
        long readyAt = recruit.getPersistentData().getLong("SEC_DiplomationNextBetrayal");
        if (readyAt > now) return;
        recruit.getPersistentData().putLong("SEC_DiplomationNextBetrayal", now + 600L);
        if (RANDOM.nextDouble() < 0.10D) convertToEnemy(level, recruit, attacker);
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        ReputationRuntime.onDeath(event);
        LivingEntity dead = event.getEntity();
        CardSavedData data = CardSavedData.get(level);
        if (MutationRuntime.onDeath(event)) return;
        if (data.hasRule(SpecialRule.ROTATING_CHAMPION) && dead instanceof ServerPlayer player
                && player.getUUID().toString().equals(data.rotatingChampion)) {
            punishChampionDeath(level, data, player);
        }
        if (data.hasRule(SpecialRule.SOUL_RELAY) && isEnemy(dead)) {
            relaySoul(level, dead);
        }
        if (!data.hasRule(SpecialRule.GRAVE_BUSTER) || !isEnemy(dead) || dead.getMobType() != MobType.UNDEAD
                || dead.getTags().contains("SECGraveMarker")) return;
        int life = dead.getPersistentData().getInt("SEC_GraveLife");
        double chance = life == 0 ? 0.30D : life == 1 ? 0.10D : 0.0D;
        if (chance <= 0.0D || RANDOM.nextDouble() >= chance) return;
        scheduleRevive(level, dead, life + 1);
    }

    static boolean isSharing() {
        return SHARING.get();
    }

    static float shareDamage(ServerLevel level, LivingEntity target, net.minecraft.world.damagesource.DamageSource source, float amount, CardSavedData data) {
        if (!data.hasRule(SpecialRule.SHARED_WOUNDS) || !(target instanceof ServerPlayer) || isSharing()) return amount;
        List<ServerPlayer> party = activeParty(level);
        if (party.size() <= 1) return amount;
        float share = amount / party.size();
        SHARING.set(true);
        try {
            for (ServerPlayer player : party) {
                if (player != target && player.isAlive()) player.hurt(source, share);
            }
        } finally {
            SHARING.set(false);
        }
        return share;
    }

    static float shareHealing(ServerLevel level, LivingEntity target, float amount, CardSavedData data) {
        if (!data.hasRule(SpecialRule.SHARED_WOUNDS) || !(target instanceof ServerPlayer) || isSharing()) return amount;
        List<ServerPlayer> party = activeParty(level);
        if (party.size() <= 1) return amount;
        float share = amount / party.size();
        SHARING.set(true);
        try {
            for (ServerPlayer player : party) {
                if (player != target && player.isAlive()) player.heal(share);
            }
        } finally {
            SHARING.set(false);
        }
        return share;
    }

    static void recordElementalDamage(CardSavedData data, String signature, float damage) {
        if (!data.hasRule(SpecialRule.ADAPTIVE_CARAPACE) || damage <= 0.0F) return;
        String element = elementKey(signature);
        if (element.isEmpty()) return;
        int before = data.adaptiveDamage.getOrDefault(element, 0);
        int after = Math.min(12000, before + Math.max(1, Math.round(damage)));
        data.adaptiveDamage.put(element, after);
        if (before / 200 != after / 200) data.modifierVersion++;
        data.setDirty();
    }

    static int adaptiveResistance(CardSavedData data, String signature) {
        if (!data.hasRule(SpecialRule.ADAPTIVE_CARAPACE)) return 0;
        String element = elementKey(signature);
        return element.isEmpty() ? 0 : Math.min(60, data.adaptiveDamage.getOrDefault(element, 0) / 200);
    }

    static int mutationMagicResistance(LivingEntity entity, String signature) {
        return MutationRuntime.magicResistance(entity, signature);
    }

    static void onEnemyDamageDealt(LivingEntity attacker, float amount) {
        MutationRuntime.onEnemyDamageDealt(attacker, amount);
    }

    static void recordPlayerDamage(CardSavedData data, ServerPlayer player, float amount) {
        if (!data.hasRule(SpecialRule.CHAMPIONS_BURDEN) || amount <= 0.0F) return;
        String id = player.getUUID().toString();
        data.playerDamage.merge(id, Math.max(1, Math.round(amount)), (a, b) -> Math.min(2_000_000_000, a + b));
        data.setDirty();
    }

    static int weatherDamageBonus(CardSavedData data, String signature) {
        if (!data.hasRule(SpecialRule.ARCANE_WEATHER)) return 0;
        String element = elementKey(signature);
        if (element.isEmpty()) return 0;
        if (element.equalsIgnoreCase(data.weatherBoost)) return 50;
        if (element.equalsIgnoreCase(data.weatherPenalty)) return -35;
        return 0;
    }

    static int blackSunPlayerElementBonus(CardSavedData data, String signature) {
        if (!data.hasRule(SpecialRule.BLACK_SUN)) return 0;
        String element = elementKey(signature);
        if (element.isEmpty()) return 0;
        boolean nightElement = has(element, "ender", "blood", "eldritch", "abyssal");
        boolean dayElement = has(element, "fire", "holy", "nature", "lightning");
        if (data.blackSunPhase == 1) return nightElement ? 50 : dayElement || "aqua".equals(element) ? -25 : 0;
        if (data.blackSunPhase == 2) return dayElement ? 50 : nightElement ? -25 : 0;
        return 0;
    }

    static int blackSunEnemyDamage(CardSavedData data) {
        return data.hasRule(SpecialRule.BLACK_SUN) && data.blackSunPhase == 1 ? 60 : 0;
    }

    static int blackSunEnemyProjectile(CardSavedData data) {
        return data.hasRule(SpecialRule.BLACK_SUN) && data.blackSunPhase == 2 ? 40 : 0;
    }

    static int blackSunEnemyLifesteal(CardSavedData data) {
        return data.hasRule(SpecialRule.BLACK_SUN) && data.blackSunPhase == 1 ? 20 : 0;
    }

    static int blackSunEnemyMagicResistance(CardSavedData data) {
        return data.hasRule(SpecialRule.BLACK_SUN) && data.blackSunPhase == 2 ? 35 : 0;
    }

    static int blackSunEnemyHealth(CardSavedData data) {
        return data.hasRule(SpecialRule.BLACK_SUN) && data.blackSunPhase == 2 ? 80 : 0;
    }

    static int blackSunEnemyArmor(CardSavedData data) {
        return data.hasRule(SpecialRule.BLACK_SUN) && data.blackSunPhase == 2 ? 50 : 0;
    }

    static int blackSunEnemySpeed(CardSavedData data) {
        return data.hasRule(SpecialRule.BLACK_SUN) && data.blackSunPhase == 1 ? 35 : 0;
    }

    static boolean isRotatingChampion(CardSavedData data, Entity entity) {
        return entity != null && !data.rotatingChampion.isEmpty() && entity.getStringUUID().equals(data.rotatingChampion);
    }

    static boolean isJackpotEnemy(Entity entity) {
        return entity != null && entity.getPersistentData().getBoolean("SEC_JackpotEnemy");
    }

    static int inflationRewardPercent(CardSavedData data, int wave) {
        return data.hasRule(SpecialRule.INFLATION) && data.inflationStartWave > 0
                ? Math.max(0, wave - data.inflationStartWave + 1) * 5 : 0;
    }

    static boolean isJackpotWave(CardSavedData data, int wave) {
        return data.hasRule(SpecialRule.JACKPOT_WAVE) && data.jackpotWave == wave;
    }

    static boolean checkDebtCheckpoint(ServerLevel level, CardSavedData data, int wave) {
        if (!data.hasRule(SpecialRule.DEBT_OF_DAWN) || wave <= 0 || wave % 3 != 0
                || data.appliedIds.contains("debt_gate_" + wave)) return false;
        CardServer.setScore(level, "#SEC_CanStart", "PVE", 0);
        CardServer.setScore(level, "#NextWave", "PVE", 20);
        if (data.debtWave != wave) {
            int partySize = Math.max(1, activeParty(level).size());
            int perPlayer = Math.min(24, 6 + wave / 3 * 2);
            data.debtWave = wave;
            data.debtCost = partySize * perPlayer;
            data.debtPaid = 0;
            data.debtDeadline = level.getGameTime() + 400L;
            data.setDirty();
            announceDebt(level, data);
        }
        return true;
    }

    static int payDebt(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        if (!data.hasRule(SpecialRule.DEBT_OF_DAWN) || data.debtWave <= 0 || data.debtDeadline <= level.getGameTime()) {
            player.sendSystemMessage(Component.literal("[Debt of Dawn] No tribute is currently being collected.").withStyle(ChatFormatting.GRAY));
            return 0;
        }
        int needed = Math.max(0, data.debtCost - data.debtPaid);
        int paid = removeEmeralds(player, needed);
        if (paid <= 0) {
            player.sendSystemMessage(Component.literal("[Debt of Dawn] You have no emeralds to contribute.").withStyle(ChatFormatting.RED));
            return 0;
        }
        data.debtPaid += paid;
        data.setDirty();
        String progress = data.debtPaid + "/" + data.debtCost;
        for (ServerPlayer member : level.getServer().getPlayerList().getPlayers()) {
            member.sendSystemMessage(Component.literal("[Debt of Dawn] ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                    .append(Component.literal(player.getGameProfile().getName() + " paid " + paid + " emeralds. Tribute: " + progress).withStyle(ChatFormatting.YELLOW)));
        }
        level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.2F, 0.8F);
        if (data.debtPaid >= data.debtCost) resolveDebt(level, data, true);
        return paid;
    }

    static String debtStatus(ServerLevel level) {
        CardSavedData data = CardSavedData.get(level);
        if (data.debtWave <= 0) return "No Debt of Dawn tribute is active.";
        long seconds = Math.max(0L, (data.debtDeadline - level.getGameTime() + 19L) / 20L);
        return "Debt of Dawn wave " + data.debtWave + ": " + data.debtPaid + "/" + data.debtCost + " emeralds, " + seconds + "s remaining.";
    }

    static void activateRule(ServerLevel level, CardSavedData data, EventCard card) {
        if (card.deck() != CardDeck.SPECIAL || card.specialRule() == SpecialRule.NONE) return;
        setRule(level, data, card.specialRule(), true);
    }

    static void setRule(ServerLevel level, CardSavedData data, SpecialRule rule, boolean enabled) {
        if (!enabled) {
            data.deactivateRule(rule);
            enforceEternalNight(level, data);
            return;
        }
        if (data.hasRule(rule)) {
            enforceEternalNight(level, data);
            return;
        }
        data.activateRule(rule);
        if (rule == SpecialRule.LAST_CARD_STANDING) data.draftInterval = 1;
        if (rule == SpecialRule.OVERLAPPING_FRONTS) {
            data.lastOverlappingWave = CardServer.score(level, "#Wave", "PVE");
            data.overlappingDeadline = level.getGameTime() + 3600L;
        }
        if (rule == SpecialRule.INFLATION) {
            data.inflationStartWave = Math.max(1, CardServer.score(level, "#Wave", "PVE"));
        }
        if (rule == SpecialRule.BLACK_SUN) {
            data.blackSunPhase = 0;
            data.lastBlackSunWave = 0;
        }
        data.setDirty();
        enforceEternalNight(level, data);
    }

    static void enforceEternalNight(ServerLevel level, CardSavedData data) {
        if (!data.hasRule(SpecialRule.ETERNAL_NIGHT) || data.hasRule(SpecialRule.BLACK_SUN)) return;
        long time = level.getDayTime();
        long daylight = Math.floorMod(time, 24000);
        if (daylight != 18000L) level.setDayTime(time - daylight + 18000L);
    }

    static int auditRules(net.minecraft.commands.CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        long previous = level.getDayTime();
        var offered = java.util.EnumSet.noneOf(SpecialRule.class);
        CardRegistry.all().forEach(card -> offered.add(card.specialRule()));
        try {
            int count = 0;
            for (SpecialRule rule : SpecialRule.values()) {
                if (rule == SpecialRule.NONE) continue;
                var trial = new CardSavedData();
                setRule(level, trial, rule, true);
                if (!offered.contains(rule) || !trial.hasRule(rule)
                        || !CardSavedData.load(trial.save(new CompoundTag())).hasRule(rule)) {
                    source.sendFailure(Component.literal("Special law audit failed: " + rule));
                    return 0;
                }
                setRule(level, trial, rule, false);
                if (trial.hasRule(rule)) return 0;
                count++;
            }
            var night = new CardSavedData();
            level.setDayTime(6000);
            setRule(level, night, SpecialRule.ETERNAL_NIGHT, true);
            if (level.getDayTime() != 18000) return 0;
            level.setDayTime(7000);
            enforceEternalNight(level, night);
            if (level.getDayTime() != 18000) return 0;
            setRule(level, night, SpecialRule.BLACK_SUN, true);
            level.setDayTime(6000);
            enforceEternalNight(level, night);
            if (level.getDayTime() != 6000) return 0;
            setRule(level, night, SpecialRule.BLACK_SUN, false);
            if (level.getDayTime() != 18000) return 0;
            setRule(level, night, SpecialRule.ETERNAL_NIGHT, false);
            level.setDayTime(8000);
            enforceEternalNight(level, night);
            if (level.getDayTime() != 8000) return 0;
            int checked = count;
            source.sendSuccess(() -> Component.literal("Special law audit passed: " + checked
                    + " registered rule toggles, save round trips and Eternal Night/Black Sun transitions."), false);
            return 1;
        } finally {
            level.setDayTime(previous);
        }
    }

    static void reset(ServerLevel level) {
        Iterator<PendingRevive> iterator = REVIVES.iterator();
        while (iterator.hasNext()) {
            PendingRevive pending = iterator.next();
            if (!pending.dimension.equals(level.dimension().location())) continue;
            sendBlocks(level, pending.floor, pending.blocks, true);
            CardServer.run(level, pending.floor.getX(), pending.floor.getY(), pending.floor.getZ(),
                    "kill @e[type=minecraft:marker,tag=" + pending.markerTag + "]");
            iterator.remove();
        }
        CardServer.run(level, 0.0D, 90.0D, 0.0D, "kill @e[type=minecraft:marker,tag=SECGraveMarker]");
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof LivingEntity living)) continue;
            removeAttribute(living, Attributes.MAX_HEALTH, "jackpot_health");
            removeAttribute(living, Attributes.ARMOR, "jackpot_armor");
            removeAttribute(living, Attributes.MOVEMENT_SPEED, "jackpot_speed");
            removeAttribute(living, Attributes.ATTACK_SPEED, "jackpot_attack_speed");
            removeAttribute(living, Attributes.MAX_HEALTH, "rotating_health");
            removeAttribute(living, Attributes.ARMOR, "rotating_armor");
            removeAttribute(living, Attributes.ATTACK_SPEED, "rotating_attack_speed");
            removeAttribute(living, Attributes.MOVEMENT_SPEED, "rotating_speed");
            removeAttribute(living, Attributes.MOVEMENT_SPEED, "relentless_speed");
            MutationRuntime.resetEntity(living);
            living.getPersistentData().remove("SEC_RelentlessLastHit");
            living.getPersistentData().remove("SEC_RelentlessStacks");
            if (living.getHealth() > living.getMaxHealth()) living.setHealth(living.getMaxHealth());
        }
    }

    private static void tickRelentlessPursuit(ServerLevel level, LivingEntity entity) {
        CompoundTag tag = entity.getPersistentData();
        long now = level.getGameTime();
        if (!tag.contains("SEC_RelentlessLastHit")) {
            tag.putLong("SEC_RelentlessLastHit", now);
            tag.putInt("SEC_RelentlessStacks", 0);
            return;
        }
        long elapsed = Math.max(0L, now - tag.getLong("SEC_RelentlessLastHit"));
        int stacks = Math.min(10, (int) (elapsed / 100L));
        int previous = tag.getInt("SEC_RelentlessStacks");
        if (stacks == previous) return;
        tag.putInt("SEC_RelentlessStacks", stacks);
        if (stacks <= 0) {
            removeAttribute(entity, Attributes.MOVEMENT_SPEED, "relentless_speed");
            return;
        }
        addAttribute(entity, Attributes.MOVEMENT_SPEED, "relentless_speed", stacks * 0.08D);
        level.sendParticles(ParticleTypes.CLOUD, entity.getX(), entity.getY() + 0.25D, entity.getZ(),
                Math.min(18, 4 + stacks), 0.35D, 0.15D, 0.35D, 0.02D);
    }

    private static void resetRelentlessPursuit(LivingEntity entity, long now) {
        entity.getPersistentData().putLong("SEC_RelentlessLastHit", now);
        entity.getPersistentData().putInt("SEC_RelentlessStacks", 0);
        removeAttribute(entity, Attributes.MOVEMENT_SPEED, "relentless_speed");
    }

    private static void tickDebtOfDawn(ServerLevel level, CardSavedData data, long tick) {
        if (!data.hasRule(SpecialRule.DEBT_OF_DAWN) || data.debtWave <= 0) return;
        if (data.debtPaid >= data.debtCost) {
            resolveDebt(level, data, true);
            return;
        }
        if (tick >= data.debtDeadline) {
            resolveDebt(level, data, false);
            return;
        }
        long remaining = data.debtDeadline - tick;
        if (remaining == 200L || remaining == 100L) announceDebt(level, data);
    }

    private static void announceDebt(ServerLevel level, CardSavedData data) {
        long seconds = Math.max(0L, (data.debtDeadline - level.getGameTime() + 19L) / 20L);
        CardServer.title(level, "DEBT OF DAWN", data.debtPaid + "/" + data.debtCost + " emeralds - " + seconds + "s remain");
        Component pay = Component.literal("[PAY THE REMAINING TRIBUTE]")
                .withStyle(style -> style.withColor(ChatFormatting.GREEN).withBold(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/siegeeventcard debt pay"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                Component.literal("Contribute as many emeralds as the party still owes."))));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.literal("[Debt of Dawn] ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                    .append(Component.literal("The party owes " + (data.debtCost - data.debtPaid) + " emeralds. ").withStyle(ChatFormatting.YELLOW))
                    .append(pay));
        }
        playGlobalSound(level, SoundEvents.BELL_BLOCK, 2.0F, 0.65F);
    }

    private static void resolveDebt(ServerLevel level, CardSavedData data, boolean paid) {
        int wave = data.debtWave;
        if (wave <= 0) return;
        data.appliedIds.add("debt_gate_" + wave);
        if (paid) {
            CardServer.title(level, "DAWN'S DEBT PAID", "The war council accepts the party's tribute.");
            CardServer.broadcastState(level, data, "Debt of Dawn paid at wave " + wave + ".");
            playGlobalSound(level, SoundEvents.PLAYER_LEVELUP, 2.0F, 0.85F);
        } else {
            data.debtFailureStacks++;
            data.addModifier(EffectType.ENEMY_MAX_HEALTH_PERCENT, 8);
            data.addModifier(EffectType.ENEMY_DAMAGE_PERCENT, 6);
            data.addModifier(EffectType.ENEMY_SPEED_PERCENT, 3);
            CardServer.title(level, "THE DEBT WAS NOT PAID", "The horde permanently inherits the unpaid tribute.");
            CardServer.broadcastState(level, data, "Debt failure " + data.debtFailureStacks + ": enemy HP +8%, damage +6%, speed +3%.");
            playGlobalSound(level, SoundEvents.WITHER_SPAWN, 2.2F, 0.7F);
        }
        data.debtWave = 0;
        data.debtCost = 0;
        data.debtPaid = 0;
        data.debtDeadline = 0L;
        data.setDirty();
        CardServer.setScore(level, "#SEC_CanStart", "PVE", 1);
        CardServer.run(level, 0.0D, 90.0D, 0.0D, "function rb:pve/waves/start_next");
    }

    private static int removeEmeralds(ServerPlayer player, int requested) {
        int remaining = Math.max(0, requested);
        int removed = 0;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(Items.EMERALD)) continue;
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            removed += take;
            remaining -= take;
        }
        if (removed > 0) player.containerMenu.broadcastChanges();
        return removed;
    }

    private static void playGlobalSound(ServerLevel level, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.playNotifySound(sound, SoundSource.MASTER, volume, pitch);
        }
    }

    private static void updateWaveStates(ServerLevel level, CardSavedData data) {
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave <= 0 || wave == data.lastSpecialStateWave) return;
        data.lastSpecialStateWave = wave;
        ArrayList<String> notices = new ArrayList<>();
        if (data.hasRule(SpecialRule.ARCANE_WEATHER)) {
            int first = Math.floorMod((int) (level.getSeed() ^ wave * 7919L), WEATHER_ELEMENTS.length);
            int second = Math.floorMod(first + 1 + RANDOM.nextInt(WEATHER_ELEMENTS.length - 1), WEATHER_ELEMENTS.length);
            data.weatherBoost = WEATHER_ELEMENTS[first];
            data.weatherPenalty = WEATHER_ELEMENTS[second];
            notices.add("Arcane Weather: " + data.weatherBoost + " +50%, " + data.weatherPenalty + " -35%");
        }
        if (data.hasRule(SpecialRule.ROTATING_CHAMPION)) {
            List<ServerPlayer> players = activeParty(level);
            data.rotatingChampion = players.isEmpty() ? "" : players.get(Math.floorMod(wave * 13, players.size())).getUUID().toString();
            data.rotatingChampionName = players.isEmpty() ? "" : playerName(level, data.rotatingChampion);
            if (!players.isEmpty()) notices.add("Rotating Champion: " + data.rotatingChampionName);
        }
        if (data.hasRule(SpecialRule.CHAMPIONS_BURDEN) && !data.playerDamage.isEmpty()) {
            data.burdenChampion = data.playerDamage.entrySet().stream().max(java.util.Map.Entry.comparingByValue()).map(java.util.Map.Entry::getKey).orElse("");
            data.burdenChampionName = playerName(level, data.burdenChampion);
            if (!data.burdenChampion.isBlank()) notices.add("Champion's Burden: " + data.burdenChampionName);
        }
        if (data.hasRule(SpecialRule.JACKPOT_WAVE)) {
            boolean jackpot = RANDOM.nextInt(10) == 0;
            data.jackpotWave = jackpot ? wave : 0;
            if (jackpot) {
                notices.add("JACKPOT WAVE: enemies x8, emerald reward x10");
                CardServer.title(level, "JACKPOT WAVE", "Eightfold enemies. Tenfold emeralds.");
                level.playSound(null, BlockPos.ZERO, SoundEvents.WITHER_SPAWN, SoundSource.MASTER, 2.5F, 1.35F);
            }
        }
        data.modifierVersion++;
        data.setDirty();
        if (!notices.isEmpty()) {
            CardServer.broadcastState(level, data, String.join(" | ", notices));
            if (data.hasRule(SpecialRule.ARCANE_WEATHER)) CardServer.title(level, "ARCANE WEATHER", data.weatherBoost + " rises; " + data.weatherPenalty + " is suppressed.");
        }
    }

    private static void tickBlackSun(ServerLevel level, CardSavedData data) {
        if (!data.hasRule(SpecialRule.BLACK_SUN)) return;
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave <= 0) return;
        int phase = wave % 2 == 1 ? 1 : 2;
        level.setDayTime(phase == 1 ? 18000L : 6000L);
        if (data.lastBlackSunWave == wave && data.blackSunPhase == phase) return;
        data.lastBlackSunWave = wave;
        data.blackSunPhase = phase;
        data.modifierVersion++;
        data.setDirty();
        if (phase == 1) {
            CardServer.title(level, "BLACK NIGHT", "The horde gains +60% damage, +35% speed and 20% lifesteal.");
            CardServer.broadcastState(level, data, "Black Sun: Black Night empowers dark elements; the horde becomes swift and vampiric.");
            playGlobalSound(level, SoundEvents.WITHER_SPAWN, 2.4F, 0.58F);
        } else {
            CardServer.title(level, "WHITE SUN", "The horde gains +80% HP, +50% armor, +40% projectile damage and 35% magic resistance.");
            CardServer.broadcastState(level, data, "Black Sun: White Sun empowers radiant elements; the horde becomes a siege wall.");
            playGlobalSound(level, SoundEvents.BEACON_ACTIVATE, 2.2F, 0.62F);
        }
    }

    private static void tickSuddenDeath(ServerLevel level, CardSavedData data) {
        if (!data.hasRule(SpecialRule.SUDDEN_DEATH) || CardServer.score(level, "#Wave", "PVE") < 50) return;
        CardServer.setScore(level, "#NextWave", "PVE", 0);
        CardServer.setScore(level, "#SEC_CanStart", "PVE", 1);
    }

    private static void tickChampionPlayer(ServerPlayer player, CardSavedData data) {
        boolean champion = isRotatingChampion(data, player);
        setChampionAttribute(player, Attributes.MAX_HEALTH, "rotating_health", champion ? 1.0D : 0.0D);
        setChampionAttribute(player, Attributes.ARMOR, "rotating_armor", champion ? 1.0D : 0.0D);
        setChampionAttribute(player, Attributes.ATTACK_SPEED, "rotating_attack_speed", champion ? 0.50D : 0.0D);
        setChampionAttribute(player, Attributes.MOVEMENT_SPEED, "rotating_speed", champion ? 0.30D : 0.0D);
        if (champion) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50, 1, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 50, 1, true, true));
        }
    }

    private static void setChampionAttribute(LivingEntity entity, net.minecraft.world.entity.ai.attributes.Attribute attribute, String key, double amount) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        UUID id = UUID.nameUUIDFromBytes(("siege_event_card:" + key).getBytes(StandardCharsets.UTF_8));
        instance.removeModifier(id);
        if (amount != 0.0D) instance.addPermanentModifier(new AttributeModifier(id, key, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        if (entity.getHealth() > entity.getMaxHealth()) entity.setHealth(entity.getMaxHealth());
    }

    private static void punishChampionDeath(ServerLevel level, CardSavedData data, ServerPlayer champion) {
        data.championFailureStacks++;
        data.rotatingChampion = "";
        data.rotatingChampionName = "";
        data.addModifier(EffectType.PLAYER_MAX_HEALTH_PERCENT, -30);
        data.addModifier(EffectType.PLAYER_DAMAGE_PERCENT, -30);
        data.addModifier(EffectType.PLAYER_ARMOR_PERCENT, -25);
        data.addModifier(EffectType.PLAYER_SPEED_PERCENT, -15);
        data.addModifier(EffectType.PLAYER_HEALING_PERCENT, -35);
        CardServer.title(level, "THE CHAMPION HAS FALLEN", champion.getGameProfile().getName() + " has permanently cursed the party.");
        CardServer.broadcastState(level, data, "Champion failure " + data.championFailureStacks + ": permanent party debuff applied.");
    }

    private static void applyJackpotState(ServerLevel level, LivingEntity entity, CardSavedData data) {
        if (!data.hasRule(SpecialRule.JACKPOT_WAVE) || entity.getPersistentData().getBoolean("SEC_JackpotEnemy")
                || data.jackpotWave != CardServer.score(level, "#Wave", "PVE")) return;
        entity.getPersistentData().putBoolean("SEC_JackpotEnemy", true);
        addAttribute(entity, Attributes.MAX_HEALTH, "jackpot_health", 7.0D);
        addAttribute(entity, Attributes.ARMOR, "jackpot_armor", 2.0D);
        addAttribute(entity, Attributes.MOVEMENT_SPEED, "jackpot_speed", 1.0D);
        addAttribute(entity, Attributes.ATTACK_SPEED, "jackpot_attack_speed", 1.0D);
        entity.setHealth(entity.getMaxHealth());
        entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, true, true));
    }

    private static void tickBurdenAggro(ServerLevel level, LivingEntity entity, CardSavedData data) {
        if (!data.hasRule(SpecialRule.CHAMPIONS_BURDEN) || data.burdenChampion.isBlank() || entity.tickCount % 40 != 0 || !(entity instanceof Mob mob)) return;
        ServerPlayer target = playerById(level, data.burdenChampion);
        if (target != null && target.isAlive() && target.distanceToSqr(entity) <= 64.0D * 64.0D && RANDOM.nextInt(4) != 0) {
            mob.setTarget(target);
        }
    }

    private static void tickCivilWarAggro(ServerLevel level, LivingEntity entity, CardSavedData data) {
        if (!data.hasRule(SpecialRule.CIVIL_WAR) || !entity.getPersistentData().getBoolean("SEC_CivilWar")
                || entity.tickCount % 60 != 0 || !(entity instanceof Mob mob)) return;
        int faction = entity.getPersistentData().getInt("SEC_CivilFaction");
        double range = isCommander(entity) ? 14.0D : 24.0D;
        LivingEntity rival = level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(range), other ->
                other != entity && other.isAlive() && other.getPersistentData().getBoolean("SEC_CivilWar")
                        && other.getPersistentData().getInt("SEC_CivilFaction") != faction).stream()
                .min((a, b) -> Double.compare(entity.distanceToSqr(a), entity.distanceToSqr(b))).orElse(null);
        if (rival != null) mob.setTarget(rival);
        if (rival != null) {
            if (!isCommander(entity)) mob.getNavigation().moveTo(rival, 1.05D);
            if (entity.distanceToSqr(rival) <= 7.0D) mob.doHurtTarget(rival);
        }
    }

    private static void relaySoul(ServerLevel level, LivingEntity dead) {
        LivingEntity receiver = level.getEntitiesOfClass(LivingEntity.class, dead.getBoundingBox().inflate(18.0D), entity ->
                entity != dead && entity.isAlive() && isEnemy(entity) && !entity.getTags().contains("SECGraveMarker")).stream()
                .min((a, b) -> Double.compare(dead.distanceToSqr(a), dead.distanceToSqr(b))).orElse(null);
        if (receiver == null) return;
        float transfer = dead.getMaxHealth() * 0.20F;
        receiver.heal(transfer);
        Vec3 from = dead.position().add(0.0D, dead.getBbHeight() * 0.5D, 0.0D);
        Vec3 to = receiver.position().add(0.0D, receiver.getBbHeight() * 0.5D, 0.0D);
        for (int i = 0; i <= 16; i++) {
            Vec3 point = from.lerp(to, i / 16.0D);
            level.sendParticles(ParticleTypes.SOUL, point.x, point.y, point.z, 2, 0.08D, 0.08D, 0.08D, 0.01D);
        }
        level.playSound(null, receiver.blockPosition(), SoundEvents.SOUL_SAND_HIT, SoundSource.HOSTILE, 1.2F, 0.75F);
    }

    private static void tickOverlappingFronts(ServerLevel level, CardSavedData data, long tick) {
        if (!data.hasRule(SpecialRule.OVERLAPPING_FRONTS) || data.draftActive) return;
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave <= 0 || wave >= 100) return;
        if (wave != data.lastOverlappingWave) {
            data.lastOverlappingWave = wave;
            data.overlappingDeadline = tick + 3600L;
            data.setDirty();
            return;
        }
        if (data.overlappingDeadline <= 0L) {
            data.overlappingDeadline = tick + 3600L;
            data.setDirty();
            return;
        }
        if (tick < data.overlappingDeadline) return;
        for (Entity entity : level.getAllEntities()) {
            if (entity.getTags().contains("PVEEnemy")) entity.addTag("SECOldWave");
        }
        int gate = CardServer.checkpoint(level.getServer().createCommandSourceStack().withLevel(level).withPermission(4));
        if (gate != 0) CardServer.run(level, 0.0D, 90.0D, 0.0D, "function rb:pve/waves/start_next_actual");
        data.overlappingDeadline = tick + 3600L;
        data.setDirty();
        CardServer.title(level, "FRONTS COLLIDE", "The next wave has arrived before the last one died.");
    }

    private static void tickRecruitRaidModes(ServerLevel level, CardSavedData data) {
        if ((!data.hasRule(SpecialRule.TWIN_COMMAND) && !data.hasRule(SpecialRule.CIVIL_WAR) && data.forcedRaidMode == 0)
                || CardServer.score(level, "#RecruitRaidActive", "PVE") != 1) return;
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave <= 0 || data.lastTwinWave == wave) return;
        CardServer.run(level, 0.0D, 90.0D, 0.0D, "function rb:pve/waves/refresh_indoor_spawns");
        data.lastTwinWave = wave;
        data.setDirty();
        CardServer.setScore(level, "#SEC_MultiFactionRaid", "PVE", 0);
        CardServer.setScore(level, "#SEC_TwinRaidActive", "PVE", 0);
        CardServer.setScore(level, "#SEC_CivilWarRaid", "PVE", 0);
        int forcedMode = data.forcedRaidMode;
        data.forcedRaidMode = 0;
        data.setDirty();
        int roll = RANDOM.nextInt(100);
        boolean civil = forcedMode == 3 || forcedMode == 0 && data.hasRule(SpecialRule.CIVIL_WAR) && roll < 30;
        boolean twin = forcedMode == 2 || forcedMode == 0 && data.hasRule(SpecialRule.TWIN_COMMAND)
                && (data.hasRule(SpecialRule.CIVIL_WAR) ? roll >= 30 && roll < 60 : roll < 30);
        if (!civil && !twin) return;
        CardServer.setScore(level, "#SEC_MultiFactionRaid", "PVE", 1);
        CardServer.setScore(level, "#SEC_TwinRaidActive", "PVE", twin ? 1 : 0);
        CardServer.setScore(level, "#SEC_CivilWarRaid", "PVE", civil ? 1 : 0);
        int primary = CardServer.score(level, "#RecruitRaidFaction", "PVE");
        int secondary = chooseSecondFaction(data, primary, wave, civil);
        if (secondary < 0) {
            CardServer.setScore(level, "#SEC_MultiFactionRaid", "PVE", 0);
            CardServer.setScore(level, "#SEC_TwinRaidActive", "PVE", 0);
            CardServer.setScore(level, "#SEC_CivilWarRaid", "PVE", 0);
            CardServer.broadcastState(level, data,
                    "Twin Command deferred: no second legal faction is available at this wave.");
            return;
        }
        int tertiary = civil ? chooseThirdFaction(data, primary, secondary, wave) : -1;
        ArrayList<LivingEntity> soldiers = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living && living.isAlive() && living.getTags().contains("PVERecruitEnemy")
                    && !living.getTags().contains("SECOldWave") && !isCommander(living)) soldiers.add(living);
        }
        Collections.shuffle(soldiers, RANDOM);
        int replace = Math.max(1, soldiers.size() * (civil ? 2 : 1) / (civil ? 3 : 2));
        for (int i = 0; i < Math.min(replace, soldiers.size()); i++) soldiers.get(i).discard();
        HashSet<UUID> primaryEntities = new HashSet<>();
        for (LivingEntity soldier : soldiers) if (soldier.isAlive() && !soldier.isRemoved()) primaryEntities.add(soldier.getUUID());
        LivingEntity primaryCommander = newestCommander(level, primary);
        if (primaryCommander != null) primaryEntities.add(primaryCommander.getUUID());
        tagFaction(level, primary, "B", primaryEntities, civil);
        int secondaryCount = civil ? Math.max(1, replace / 2) : replace;
        spawnFaction(level, secondary, secondaryCount, "A", civil);
        if (civil) spawnFaction(level, tertiary, Math.max(1, replace - secondaryCount), "C", true);
        CardServer.setScore(level, "#RecruitRaidFaction", "PVE", primary);
        CardServer.title(level, civil ? "CIVIL WAR" : "TWIN COMMAND",
                civil ? factionName(primary) + ", " + factionName(secondary) + " and " + factionName(tertiary) + " have opened three fronts."
                        : factionName(primary) + " and " + factionName(secondary) + " have united.");
        if (civil) {
            CardServer.broadcastState(level, data,
                    "Civil War morale collapse: defender recruits suffer Slowness II, Weakness II and Mining Fatigue II for this raid.");
        }
        level.playSound(null, BlockPos.ZERO, SoundEvents.RAID_HORN.get(), SoundSource.MASTER, 3.0F, 0.72F);
        CardServer.run(level, 0.0D, 90.0D, 0.0D, "function rb:pve/music/play_recruit_raid_multi");
    }

    private static void tickFactionSurrender(ServerLevel level, CardSavedData data) {
        boolean raidActive = CardServer.score(level, "#RecruitRaidActive", "PVE") == 1;
        if (!data.hasRule(SpecialRule.DIPLOMATION) || !raidActive) {
            if (data.surrenderRaidWave != 0 || data.surrenderOfferFaction != 0
                    || !data.surrenderInitialCounts.isEmpty()) {
                clearSurrenderState(level, data);
            }
            return;
        }
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave <= 0) return;
        if (data.surrenderRaidWave != wave) {
            clearSurrenderTruce(level);
            data.surrenderRaidWave = wave;
            data.surrenderOfferFaction = 0;
            data.surrenderInitialCounts.clear();
            data.surrenderCheckedFactions.clear();
            data.setDirty();
        }
        java.util.LinkedHashMap<Integer, ArrayList<AbstractRecruitEntity>> survivors = raidFactionSurvivors(level);
        boolean countChanged = false;
        for (java.util.Map.Entry<Integer, ArrayList<AbstractRecruitEntity>> entry : survivors.entrySet()) {
            int observed = entry.getValue().size() + (hasLivingRaidCommander(level, entry.getKey()) ? 1 : 0);
            int previous = data.surrenderInitialCounts.getOrDefault(entry.getKey(), 0);
            if (observed > previous) {
                data.surrenderInitialCounts.put(entry.getKey(), observed);
                countChanged = true;
            }
        }
        if (countChanged) data.setDirty();
        if (CardServer.score(level, "#RecruitRaidCount", "PVE") > 0) return;
        if (data.surrenderInitialCounts.isEmpty()) {
            data.setDirty();
            return;
        }
        if (data.surrenderOfferFaction != 0) return;

        for (java.util.Map.Entry<Integer, ArrayList<AbstractRecruitEntity>> entry : survivors.entrySet()) {
            int faction = entry.getKey();
            ArrayList<AbstractRecruitEntity> units = entry.getValue();
            if (units.isEmpty() || data.surrenderCheckedFactions.contains(faction)
                    || hasLivingRaidCommander(level, faction)) continue;
            int initial = data.surrenderInitialCounts.getOrDefault(faction, units.size() + 1);
            int remainingLimit = Math.max(1, (initial + 2) / 3);
            if (units.size() > remainingLimit) continue;
            int wounded = 0;
            for (AbstractRecruitEntity unit : units) {
                if (unit.getHealth() <= unit.getMaxHealth() * 0.40F) wounded++;
            }
            if (wounded * 100 < units.size() * 80) continue;
            data.surrenderCheckedFactions.add(faction);
            data.setDirty();
            if (RANDOM.nextInt(100) < 30) {
                openSurrenderOffer(level, data, faction, units);
            }
            return;
        }
    }

    private static void openSurrenderOffer(ServerLevel level, CardSavedData data, int faction,
                                           List<AbstractRecruitEntity> survivors) {
        data.surrenderOfferFaction = faction;
        for (AbstractRecruitEntity recruit : survivors) {
            recruit.addTag("SECSurrenderPending");
            recruit.setTarget(null);
            recruit.getNavigation().stop();
        }
        data.setDirty();
        String factionName = factionName(faction);
        CardServer.title(level, "FACTION SURRENDER", factionName + " asks the defenders for mercy.");
        level.playSound(null, BlockPos.ZERO, SoundEvents.RAID_HORN.get(), SoundSource.MASTER, 2.8F, 0.55F);
        Component accept = Component.literal("[ACCEPT SURRENDER]").withStyle(style -> style
                .withColor(ChatFormatting.GREEN).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                        "/siegeeventcard diplomacy surrender accept"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        Component.literal("Recruit all surviving soldiers and gain +100 reputation."))));
        Component reject = Component.literal("[REJECT]").withStyle(style -> style
                .withColor(ChatFormatting.RED).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                        "/siegeeventcard diplomacy surrender reject"))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        Component.literal("Continue the battle and lose 80 reputation."))));
        Component offer = Component.literal("[Diplomation] ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                .append(Component.literal(factionName + " offers " + survivors.size()
                        + " surviving soldiers. ").withStyle(ChatFormatting.YELLOW))
                .append(accept).append(Component.literal("  ")).append(reject);
        broadcast(level, offer);
    }

    public static int tryTriggerSurrender(net.minecraft.commands.CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        CardSavedData data = CardSavedData.get(level);
        if (!data.hasRule(SpecialRule.DIPLOMATION)) {
            return surrenderCheckFailed(source, "Diplomation is not active.");
        }
        if (CardServer.score(level, "#RecruitRaidActive", "PVE") != 1) {
            return surrenderCheckFailed(source, "No Recruit Raid is active.");
        }
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave <= 0) {
            return surrenderCheckFailed(source, "The siege wave is not active.");
        }
        if (CardServer.score(level, "#RecruitRaidCount", "PVE") > 0) {
            return surrenderCheckFailed(source, "Recruit Raid units are still spawning.");
        }
        if (data.surrenderOfferFaction != 0) {
            SiegeFaction pending = SiegeFaction.byId(data.surrenderOfferFaction);
            return surrenderCheckFailed(source, (pending == null ? "A faction" : pending.displayName())
                    + " already has a surrender offer awaiting judgment.");
        }
        if (data.surrenderRaidWave != wave || data.surrenderInitialCounts.isEmpty()) {
            return surrenderCheckFailed(source, "Surrender tracking has not captured this Recruit Raid yet; wait one second and retry.");
        }

        java.util.LinkedHashMap<Integer, ArrayList<AbstractRecruitEntity>> survivors = raidFactionSurvivors(level);
        String closestFailure = "No eligible hostile faction survivors remain.";
        for (java.util.Map.Entry<Integer, Integer> initialEntry : data.surrenderInitialCounts.entrySet()) {
            int faction = initialEntry.getKey();
            SiegeFaction siegeFaction = SiegeFaction.byId(faction);
            if (siegeFaction == null) continue;
            if (hasLivingRaidCommander(level, faction)) {
                closestFailure = siegeFaction.displayName() + " commander is still alive.";
                continue;
            }
            ArrayList<AbstractRecruitEntity> units = survivors.getOrDefault(faction, new ArrayList<>());
            if (units.isEmpty()) {
                closestFailure = siegeFaction.displayName() + " has no surviving soldiers to surrender.";
                continue;
            }
            int initial = Math.max(initialEntry.getValue(), units.size() + 1);
            int remainingLimit = Math.max(1, (initial + 2) / 3);
            if (units.size() > remainingLimit) {
                closestFailure = siegeFaction.displayName() + " still has " + units.size() + "/" + initial
                        + " units; it must fall to " + remainingLimit + " or fewer.";
                continue;
            }
            int wounded = 0;
            for (AbstractRecruitEntity unit : units) {
                if (unit.getHealth() <= unit.getMaxHealth() * 0.40F) wounded++;
            }
            int requiredWounded = (units.size() * 80 + 99) / 100;
            if (wounded < requiredWounded) {
                closestFailure = siegeFaction.displayName() + " has only " + wounded + "/" + units.size()
                        + " survivors at 40% HP or lower; at least " + requiredWounded + " are required.";
                continue;
            }

            data.surrenderCheckedFactions.add(faction);
            data.setDirty();
            source.sendSuccess(() -> Component.literal("[Surrender Test] Conditions met for "
                    + siegeFaction.displayName() + "; opening the real party-wide surrender vote.")
                    .withStyle(ChatFormatting.GREEN), false);
            openSurrenderOffer(level, data, faction, units);
            return 1;
        }
        return surrenderCheckFailed(source, closestFailure);
    }

    private static int surrenderCheckFailed(net.minecraft.commands.CommandSourceStack source, String detail) {
        source.sendFailure(Component.literal("[Surrender Test] Conditions not met for a surrender: " + detail));
        return 0;
    }

    public static int respondToSurrender(ServerPlayer player, boolean accept) {
        ServerLevel level = player.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        int factionId = data.surrenderOfferFaction;
        SiegeFaction faction = SiegeFaction.byId(factionId);
        if (faction == null || CardServer.score(level, "#RecruitRaidActive", "PVE") != 1) {
            player.sendSystemMessage(Component.literal("[Diplomation] No faction surrender is awaiting judgment.")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        ArrayList<AbstractRecruitEntity> survivors = raidFactionSurvivors(level)
                .getOrDefault(factionId, new ArrayList<>());
        data.surrenderOfferFaction = 0;
        if (!accept) {
            for (AbstractRecruitEntity recruit : survivors) recruit.removeTag("SECSurrenderPending");
            data.setDirty();
            ReputationRuntime.adjust(level, data, faction, -80, "faction surrender rejected");
            CardServer.title(level, "SURRENDER REJECTED", faction.displayName() + " returns to the battle in desperation.");
            level.playSound(null, BlockPos.ZERO, SoundEvents.RAID_HORN.get(), SoundSource.MASTER, 2.2F, 0.72F);
            broadcast(level, Component.literal("[Diplomation] ").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                    .append(Component.literal(player.getGameProfile().getName() + " rejected "
                            + faction.displayName() + "'s surrender. Reputation -80.").withStyle(ChatFormatting.RED)));
            return 1;
        }

        List<ServerPlayer> players = activeParty(level);
        if (players.isEmpty()) players = List.of(player);
        players = new ArrayList<>(players);
        players.sort(java.util.Comparator.comparing(member -> member.getUUID().toString()));
        survivors.sort(java.util.Comparator.comparing(recruit -> recruit.getUUID().toString()));
        int recruited = 0;
        for (int i = 0; i < survivors.size(); i++) {
            AbstractRecruitEntity recruit = survivors.get(i);
            recruit.removeTag("SECSurrenderPending");
            if (convertToDefender(level, recruit, players.get(i % players.size()), false, true)) recruited++;
        }
        data.setDirty();
        ReputationRuntime.adjust(level, data, faction, 100, "faction surrender accepted");
        CardServer.title(level, "SURRENDER ACCEPTED", recruited + " soldiers have sworn themselves to the defenders.");
        level.playSound(null, BlockPos.ZERO, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 2.3F, 0.82F);
        broadcast(level, Component.literal("[Diplomation] ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                .append(Component.literal(player.getGameProfile().getName() + " accepted "
                        + faction.displayName() + "'s surrender. " + recruited
                        + " survivors were divided across " + players.size() + " player(s). Reputation +100.")
                        .withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD)));
        return 1;
    }

    private static java.util.LinkedHashMap<Integer, ArrayList<AbstractRecruitEntity>> raidFactionSurvivors(ServerLevel level) {
        java.util.LinkedHashMap<Integer, ArrayList<AbstractRecruitEntity>> result = new java.util.LinkedHashMap<>();
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof AbstractRecruitEntity recruit) || !recruit.isAlive()
                    || !isEnemy(recruit) || !recruit.getTags().contains("PVERecruitEnemy")
                    || recruit.getTags().contains("SECOldWave") || recruit.getTags().contains("SECAllianceAid")
                    || isCommander(recruit)) continue;
            int faction = factionOf(level, recruit);
            if (SiegeFaction.byId(faction) != null) {
                result.computeIfAbsent(faction, ignored -> new ArrayList<>()).add(recruit);
            }
        }
        return result;
    }

    private static boolean hasLivingRaidCommander(ServerLevel level, int faction) {
        LivingEntity commander = newestCommander(level, faction);
        return commander != null && !commander.getTags().contains("SECAllianceCommander")
                && isEnemy(commander);
    }

    private static void clearSurrenderState(ServerLevel level, CardSavedData data) {
        clearSurrenderTruce(level);
        data.surrenderRaidWave = 0;
        data.surrenderOfferFaction = 0;
        data.surrenderInitialCounts.clear();
        data.surrenderCheckedFactions.clear();
        data.setDirty();
    }

    private static void clearSurrenderTruce(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) entity.removeTag("SECSurrenderPending");
    }

    private static double persuasionChance(AbstractRecruitEntity recruit) {
        double ratio = recruit.getHealth() / Math.max(1.0F, recruit.getMaxHealth());
        if (ratio <= 0.01D) return 0.50D;
        if (ratio <= 0.05D) return 0.30D;
        if (ratio <= 0.10D) return 0.25D;
        if (ratio <= 0.20D) return 0.20D;
        if (ratio <= 0.30D) return 0.15D;
        return 0.10D;
    }

    private static void tickApocalypseChoir(ServerLevel level, CardSavedData data) {
        if (!data.hasRule(SpecialRule.APOCALYPSE_CHOIR)) return;
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave <= 0 || wave % 10 != 0 || data.lastApocalypseWave == wave) return;
        data.lastApocalypseWave = wave;
        data.setDirty();
        int missing = 0;
        for (int faction : new int[]{1, 2, 4, 5, 6}) if (newestCommander(level, faction) == null) missing++;
        ArrayList<LivingEntity> removable = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living && isEnemy(living) && !isCommander(living)
                    && !living.getTags().contains("PVERare") && !living.getTags().contains("PVEBoss")) removable.add(living);
        }
        Collections.shuffle(removable, RANDOM);
        for (int i = 0; i < Math.min(missing, removable.size()); i++) removable.get(i).discard();
        int oldFaction = CardServer.score(level, "#RecruitRaidFaction", "PVE");
        for (int faction : new int[]{1, 2, 4, 5, 6}) {
            if (newestCommander(level, faction) != null) continue;
            CardServer.setScore(level, "#RecruitRaidFaction", "PVE", faction);
            CardServer.run(level, 0.0D, 90.0D, 0.0D, "function " + commanderFunction(faction));
        }
        CardServer.setScore(level, "#RecruitRaidFaction", "PVE", oldFaction);
        CardServer.title(level, "APOCALYPSE CHOIR", "Every faction commander has answered the tenth horn.");
    }

    private static void scheduleRevive(ServerLevel level, LivingEntity dead, int nextLife) {
        CompoundTag snapshot = new CompoundTag();
        dead.saveWithoutId(snapshot);
        snapshot.remove("UUID");
        snapshot.remove("DeathTime");
        snapshot.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).toString());
        snapshot.putInt("SEC_GraveLife", nextLife);
        BlockPos floor = findFloor(level, dead.blockPosition());
        ArrayList<FakeBlock> blocks = graveBlocks(floor);
        sendBlocks(level, floor, blocks, false);
        String markerTag = "SECGrave_" + UUID.randomUUID().toString().replace("-", "");
        CardServer.run(level, floor.getX() + 0.5D, floor.getY() + 1.0D, floor.getZ() + 0.5D,
                "summon minecraft:marker ~ ~ ~ {Tags:[\"PVEEnemy\",\"SECGraveMarker\",\"" + markerTag + "\"]}");
        REVIVES.add(new PendingRevive(level.dimension().location(), level.getGameTime() + 200L, floor, snapshot, blocks, markerTag));
        level.playSound(null, floor, SoundEvents.SOUL_SAND_BREAK, SoundSource.HOSTILE, 1.4F, 0.55F);
        level.sendParticles(ParticleTypes.SOUL, floor.getX() + 0.5D, floor.getY() + 1.2D, floor.getZ() + 0.5D, 40, 0.8D, 0.9D, 0.8D, 0.02D);
    }

    private static void tickRevives(ServerLevel level, long tick) {
        Iterator<PendingRevive> iterator = REVIVES.iterator();
        while (iterator.hasNext()) {
            PendingRevive pending = iterator.next();
            if (!pending.dimension.equals(level.dimension().location())) continue;
            if (tick % 10L == 0L) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pending.floor.getX() + 0.5D, pending.floor.getY() + 1.2D, pending.floor.getZ() + 0.5D, 6, 0.5D, 0.8D, 0.5D, 0.01D);
            if (tick < pending.reviveTick) continue;
            sendBlocks(level, pending.floor, pending.blocks, true);
            CardServer.run(level, pending.floor.getX(), pending.floor.getY(), pending.floor.getZ(),
                    "kill @e[type=minecraft:marker,tag=" + pending.markerTag + ",limit=1]");
            ResourceLocation id = ResourceLocation.tryParse(pending.snapshot.getString("id"));
            EntityType<?> type = id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            Entity created = type == null ? null : type.create(level);
            if (created instanceof LivingEntity living) {
                CompoundTag copy = pending.snapshot.copy();
                copy.remove("UUID");
                living.load(copy);
                living.moveTo(pending.floor.getX() + 0.5D, pending.floor.getY() + 1.0D, pending.floor.getZ() + 0.5D, living.getYRot(), living.getXRot());
                living.getPersistentData().putInt("SEC_GraveLife", copy.getInt("SEC_GraveLife"));
                living.setHealth(living.getMaxHealth());
                level.addFreshEntity(living);
                level.sendParticles(ParticleTypes.SOUL, living.getX(), living.getY() + 1.0D, living.getZ(), 100, 1.4D, 1.5D, 1.4D, 0.05D);
                level.playSound(null, living.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.6F);
            }
            iterator.remove();
        }
    }

    private static ArrayList<FakeBlock> graveBlocks(BlockPos floor) {
        ArrayList<FakeBlock> blocks = new ArrayList<>();
        blocks.add(new FakeBlock(floor.above(), Blocks.MOSSY_COBBLESTONE.defaultBlockState()));
        blocks.add(new FakeBlock(floor.above(2), Blocks.STONE_BRICK_WALL.defaultBlockState()));
        blocks.add(new FakeBlock(floor.north().above(), Blocks.SOUL_SAND.defaultBlockState()));
        blocks.add(new FakeBlock(floor.south().above(), Blocks.COBBLESTONE.defaultBlockState()));
        return blocks;
    }

    private static void sendBlocks(ServerLevel level, BlockPos center, List<FakeBlock> blocks, boolean restore) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(Vec3.atCenterOf(center)) > 128.0D * 128.0D) continue;
            for (FakeBlock block : blocks) {
                BlockState state = restore ? level.getBlockState(block.pos) : block.state;
                player.connection.send(new ClientboundBlockUpdatePacket(block.pos, state));
            }
        }
    }

    private static BlockPos findFloor(ServerLevel level, BlockPos origin) {
        for (int dy = 4; dy >= -12; dy--) {
            BlockPos pos = origin.offset(0, dy, 0);
            if (!level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()) return pos;
        }
        return origin.below();
    }

    private static void addAttribute(LivingEntity entity, net.minecraft.world.entity.ai.attributes.Attribute attribute, String key, double amount) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        UUID id = UUID.nameUUIDFromBytes(("siege_event_card:" + key).getBytes(StandardCharsets.UTF_8));
        instance.removeModifier(id);
        instance.addPermanentModifier(new AttributeModifier(id, key, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private static void removeAttribute(LivingEntity entity, net.minecraft.world.entity.ai.attributes.Attribute attribute, String key) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(UUID.nameUUIDFromBytes(("siege_event_card:" + key).getBytes(StandardCharsets.UTF_8)));
    }

    private static List<ServerPlayer> activeParty(ServerLevel level) {
        ArrayList<ServerPlayer> players = new ArrayList<>();
        for (ServerPlayer player : level.players()) if (!player.isSpectator() && player.isAlive()) players.add(player);
        return players;
    }

    private static String elementKey(String sig) {
        String s = sig.toLowerCase(Locale.ROOT);
        if (has(s, "fire", "flame", "pyro", "magma")) return "fire";
        if (has(s, "ice", "frost", "cryo", "snow")) return "cryo";
        if (has(s, "lightning", "thunder", "storm", "shock")) return "lightning";
        if (has(s, "blood", "crimson")) return "blood";
        if (has(s, "holy", "radiant", "divine")) return "holy";
        if (has(s, "ender", "void", "rift")) return "ender";
        if (has(s, "nature", "poison", "root", "vine")) return "nature";
        if (has(s, "aqua", "water", "ocean", "tidal", "flood")) return "aqua";
        if (has(s, "abyss", "kraken", "gravity")) return "abyssal";
        if (has(s, "eldritch", "sculk", "sonic")) return "eldritch";
        if (has(s, "techno", "laser", "orbital", "circuit")) return "technomancy";
        return "";
    }

    private static boolean has(String text, String... values) {
        for (String value : values) if (text.contains(value)) return true;
        return false;
    }

    private static int chooseSecondFaction(CardSavedData data, int primary, int wave, boolean civil) {
        ArrayList<Integer> factions = availableFactions(data, wave, civil);
        factions.remove(Integer.valueOf(primary));
        if (factions.isEmpty()) return -1;
        return factions.get(RANDOM.nextInt(factions.size()));
    }

    private static int chooseThirdFaction(CardSavedData data, int primary, int secondary, int wave) {
        ArrayList<Integer> factions = availableFactions(data, wave, true);
        factions.remove(Integer.valueOf(primary));
        factions.remove(Integer.valueOf(secondary));
        return factions.get(RANDOM.nextInt(factions.size()));
    }

    private static ArrayList<Integer> availableFactions(CardSavedData data, int wave, boolean civil) {
        ArrayList<Integer> factions = new ArrayList<>(List.of(1, 4));
        if (civil || wave >= 20) factions.add(2);
        if (civil || wave >= 30) factions.add(6);
        if (civil || wave >= 40) factions.add(5);
        factions.remove(Integer.valueOf(data.activeAlliance));
        return factions;
    }

    private static void spawnFaction(ServerLevel level, int faction, int count, String anchorName, boolean civil) {
        HashSet<UUID> before = new HashSet<>();
        for (Entity entity : level.getAllEntities()) if (isEnemyEntity(entity)) before.add(entity.getUUID());
        CardServer.setScore(level, "#RecruitRaidFaction", "PVE", faction);
        String commander = commanderFunction(faction);
        if (!commander.isEmpty()) CardServer.run(level, 0.0D, 90.0D, 0.0D, "function " + commander);
        for (int i = 0; i < count; i++) CardServer.run(level, 0.0D, 90.0D, 0.0D, "function rb:pve/waves/recruit_raid/spawn_one");
        HashSet<UUID> created = new HashSet<>();
        for (Entity entity : level.getAllEntities()) if (isEnemyEntity(entity) && !before.contains(entity.getUUID())) created.add(entity.getUUID());
        tagFaction(level, faction, anchorName, created, civil);
    }

    private static void tagFaction(ServerLevel level, int faction, String anchorName, java.util.Set<UUID> only, boolean civil) {
        Vec3 anchor = raidAnchor(level, anchorName);
        int offset = 0;
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof LivingEntity living) || !isEnemy(living) || only != null && !only.contains(entity.getUUID())
                    || !living.getTags().contains("PVERecruitEnemy") && !isCommander(living)) continue;
            living.getPersistentData().putInt("SEC_CivilFaction", faction);
            living.getPersistentData().putBoolean("SEC_CivilWar", civil);
            if (civil) {
                living.addTag("SECCivilWar");
                assignCivilTeam(level, living, faction);
            }
            if (isCommander(living)) {
                living.removeTag("SECTwinSecondary");
                living.removeTag("SECRaidAnchorA");
                living.removeTag("SECRaidAnchorB");
                living.removeTag("SECRaidAnchorC");
                living.addTag("SECRaidAnchor" + anchorName);
                if ("A".equals(anchorName)) living.addTag("SECTwinSecondary");
            }
            if (anchor != null && only != null) {
                double x = anchor.x + (offset % 5 - 2) * 1.25D;
                double z = anchor.z + (offset / 5 % 5 - 2) * 1.25D;
                living.teleportTo(x, anchor.y, z);
                offset++;
            }
        }
    }

    private static void inheritCivilFaction(ServerLevel level, LivingEntity entity) {
        LivingEntity source = level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(64.0D), other ->
                        other != entity && other.isAlive() && other.getPersistentData().getBoolean("SEC_CivilWar"))
                .stream().min((a, b) -> {
                    int commanderOrder = Boolean.compare(!isCommander(a), !isCommander(b));
                    return commanderOrder != 0 ? commanderOrder : Double.compare(entity.distanceToSqr(a), entity.distanceToSqr(b));
                }).orElse(null);
        if (source == null) return;
        int faction = source.getPersistentData().getInt("SEC_CivilFaction");
        entity.getPersistentData().putInt("SEC_CivilFaction", faction);
        entity.getPersistentData().putBoolean("SEC_CivilWar", true);
        entity.addTag("SECCivilWar");
        assignCivilTeam(level, entity, faction);
    }

    private static void assignCivilTeam(ServerLevel level, LivingEntity entity, int faction) {
        net.minecraft.world.scores.Scoreboard scoreboard = level.getScoreboard();
        String teamName = "SECFaction" + faction;
        net.minecraft.world.scores.PlayerTeam team = scoreboard.getPlayerTeam(teamName);
        if (team == null) team = scoreboard.addPlayerTeam(teamName);
        team.setAllowFriendlyFire(false);
        scoreboard.addPlayerToTeam(entity.getScoreboardName(), team);
    }

    static Vec3 raidAnchor(ServerLevel level, String name) {
        if (CardServer.score(level, "#GateBreached", "PVE") >= 1) {
            String indoor = "PVEEnemySpawn" + name + "Indoor";
            for (Entity entity : level.getAllEntities()) if (entity.getTags().contains(indoor)) return entity.position();
        }
        String tag = "PVEEnemySpawn" + name;
        for (Entity entity : level.getAllEntities()) if (entity.getTags().contains(tag)) return entity.position();
        return null;
    }

    private static boolean isDefenderRecruit(LivingEntity entity) {
        return entity instanceof AbstractRecruitEntity
                && (entity.getTags().contains("PVEDefender")
                || entity.getTeam() != null && "Defender".equals(entity.getTeam().getName()))
                && !isEnemy(entity);
    }

    private static boolean convertToDefender(ServerLevel level, AbstractRecruitEntity recruit, ServerPlayer player) {
        return convertToDefender(level, recruit, player, true, false);
    }

    private static boolean convertToDefender(ServerLevel level, AbstractRecruitEntity recruit, ServerPlayer player,
                                             boolean announce, boolean forceOwnership) {
        int originFaction = factionOf(level, recruit);
        if (!recruit.hire(player, null, false)) {
            if (!forceOwnership) return false;
            recruit.setIsOwned(true);
            recruit.setOwnerUUID(java.util.Optional.of(player.getUUID()));
            recruit.setUpkeepUUID(java.util.Optional.of(player.getUUID()));
        }
        clearEnemyIdentity(recruit);
        recruit.addTag("PVEDefender");
        recruit.addTag("PVEPersuadedRecruit");
        recruit.getPersistentData().putUUID("SEC_DiplomationMaster", player.getUUID());
        recruit.getPersistentData().putInt("SEC_DiplomationOriginFaction", originFaction);
        recruit.getPersistentData().remove("SEC_CivilFaction");
        recruit.getPersistentData().remove("SEC_CivilWar");
        recruit.getPersistentData().remove("SEC_DiplomationBetrayalChecked");
        recruit.setTarget(null);
        recruit.getNavigation().stop();
        net.minecraft.world.scores.Scoreboard scoreboard = level.getScoreboard();
        net.minecraft.world.scores.PlayerTeam defender = player.getTeam() instanceof net.minecraft.world.scores.PlayerTeam playerTeam
                ? playerTeam : null;
        if (defender == null) {
            defender = scoreboard.getPlayerTeam("Defender");
            if (defender == null) defender = scoreboard.addPlayerTeam("Defender");
        }
        scoreboard.addPlayerToTeam(recruit.getScoreboardName(), defender);
        if (announce) {
            Component message = Component.literal("[Diplomation] ").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    .append(Component.literal(recruit.getDisplayName().getString() + " has joined "
                            + player.getGameProfile().getName() + " and the defenders!").withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD));
            broadcast(level, message);
            level.playSound(null, recruit.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.35F, 1.2F);
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, recruit.getX(), recruit.getY() + 1.0D, recruit.getZ(),
                42, 0.75D, 1.0D, 0.75D, 0.05D);
        return true;
    }

    private static void convertToEnemy(ServerLevel level, AbstractRecruitEntity recruit, LivingEntity attacker) {
        convertToEnemy(level, recruit, factionOf(level, attacker));
    }

    private static void convertToEnemy(ServerLevel level, AbstractRecruitEntity recruit, int faction) {
        String name = recruit.getDisplayName().getString();
        SiegeFaction origin = SiegeFaction.byId(recruit.getPersistentData().getInt("SEC_DiplomationOriginFaction"));
        recruit.setTarget(null);
        recruit.getNavigation().stop();
        if (recruit.isOwned()) recruit.disband(null, false, false);
        removeFromCurrentTeam(level, recruit);
        recruit.setIsOwned(false);
        recruit.setOwnerUUID(java.util.Optional.empty());
        recruit.setUpkeepUUID(java.util.Optional.empty());
        recruit.setProtectUUID(java.util.Optional.empty());
        recruit.setMountUUID(java.util.Optional.empty());
        recruit.setGroupUUID(null);
        recruit.setShouldProtect(false);
        recruit.setShouldFollow(false);
        recruit.setIsFollowing(false);
        recruit.setShouldHoldPos(false);
        recruit.setShouldMovePos(false);
        recruit.setShouldBlock(false);
        recruit.setFollowState(0);
        recruit.setAggroState(0);
        recruit.clearUpkeepPos();
        recruit.clearUpkeepEntity();
        recruit.needsTeamUpdate = false;
        recruit.needsGroupUpdate = false;
        clearDefenderIdentity(recruit);
        recruit.addTag("PVEEnemy");
        recruit.addTag("PVERecruitEnemy");
        recruit.addTag("PVEBetrayedRecruit");
        recruit.getPersistentData().remove("SEC_DiplomationMaster");
        recruit.getPersistentData().remove("SECAllianceOwner");
        recruit.setInvulnerable(false);
        recruit.setColor((byte) 12);
        recruit.removeEffect(MobEffects.GLOWING);
        ReputationRuntime.onRecruitBetrayed(level, origin);
        if (CardServer.score(level, "#SEC_CivilWarRaid", "PVE") == 1 && faction > 0) {
            recruit.getPersistentData().putInt("SEC_CivilFaction", faction);
            recruit.getPersistentData().putBoolean("SEC_CivilWar", true);
            recruit.addTag("SECCivilWar");
            assignCivilTeam(level, recruit, faction);
        } else {
            net.minecraft.world.scores.Scoreboard scoreboard = level.getScoreboard();
            net.minecraft.world.scores.PlayerTeam attackerTeam = scoreboard.getPlayerTeam("Attacker");
            if (attackerTeam == null) attackerTeam = scoreboard.addPlayerTeam("Attacker");
            scoreboard.addPlayerToTeam(recruit.getScoreboardName(), attackerTeam);
        }
        recruit.setColor((byte) 12);
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, recruit.getBoundingBox().inflate(48.0D), other ->
                        other != recruit && other.isAlive() && (other instanceof ServerPlayer || isDefenderRecruit(other)
                        || other.getTags().contains("PVEKing")))
                .stream().min((a, b) -> Double.compare(recruit.distanceToSqr(a), recruit.distanceToSqr(b))).orElse(null);
        recruit.setTarget(target);
        if (target != null) recruit.getNavigation().moveTo(target, 1.08D);
        Component message = Component.literal("[Diplomation] ").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                .append(Component.literal(name + " has betrayed the defenders and joined the enemy side!")
                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        broadcast(level, message);
        level.playSound(null, recruit.blockPosition(), SoundEvents.RAID_HORN.get(), SoundSource.HOSTILE, 1.6F, 0.55F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, recruit.getX(), recruit.getY() + 1.0D, recruit.getZ(),
                48, 0.8D, 1.0D, 0.8D, 0.04D);
    }

    private static void enforceBetrayedEnemyState(ServerLevel level, AbstractRecruitEntity recruit) {
        clearDefenderIdentity(recruit);
        recruit.addTag("PVEEnemy");
        recruit.addTag("PVERecruitEnemy");
        recruit.addTag("PVEBetrayedRecruit");
        recruit.setIsOwned(false);
        recruit.setOwnerUUID(java.util.Optional.empty());
        recruit.setUpkeepUUID(java.util.Optional.empty());
        recruit.setProtectUUID(java.util.Optional.empty());
        recruit.setMountUUID(java.util.Optional.empty());
        recruit.setGroupUUID(null);
        recruit.setShouldProtect(false);
        recruit.setShouldFollow(false);
        recruit.setIsFollowing(false);
        recruit.setShouldHoldPos(false);
        recruit.setShouldMovePos(false);
        recruit.setShouldBlock(false);
        recruit.needsTeamUpdate = false;
        recruit.needsGroupUpdate = false;
        recruit.setInvulnerable(false);
        recruit.setColor((byte) 12);

        if (recruit.getPersistentData().getBoolean("SEC_CivilWar")) {
            int faction = recruit.getPersistentData().getInt("SEC_CivilFaction");
            if (faction > 0) assignCivilTeam(level, recruit, faction);
            return;
        }
        net.minecraft.world.scores.Scoreboard scoreboard = level.getScoreboard();
        net.minecraft.world.scores.PlayerTeam attackerTeam = scoreboard.getPlayerTeam("Attacker");
        if (attackerTeam == null) attackerTeam = scoreboard.addPlayerTeam("Attacker");
        if (recruit.getTeam() != attackerTeam) {
            removeFromCurrentTeam(level, recruit);
            scoreboard.addPlayerToTeam(recruit.getScoreboardName(), attackerTeam);
        }
    }

    private static void removeFromCurrentTeam(ServerLevel level, AbstractRecruitEntity recruit) {
        net.minecraft.world.scores.Scoreboard scoreboard = level.getScoreboard();
        net.minecraft.world.scores.PlayerTeam currentTeam = scoreboard.getPlayersTeam(recruit.getScoreboardName());
        if (currentTeam != null) scoreboard.removePlayerFromTeam(recruit.getScoreboardName(), currentTeam);
    }

    private static void clearDefenderIdentity(AbstractRecruitEntity recruit) {
        recruit.removeTag("PVEDefender");
        recruit.removeTag("PVEPersuadedRecruit");
        recruit.removeTag("PVEAllyEvent");
        recruit.removeTag("SECAllianceAid");
        recruit.removeTag("SECAllianceCommander");
        recruit.getPersistentData().remove("SEC_DiplomationMaster");
        recruit.getPersistentData().remove("SECAllianceOwner");
        recruit.getPersistentData().remove("SECAllianceFaction");
    }

    static int forceRandomBetrayal(net.minecraft.commands.CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        ArrayList<AbstractRecruitEntity> candidates = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof AbstractRecruitEntity recruit && recruit.isAlive()
                    && isDefenderRecruit(recruit) && !recruit.getTags().contains("PVEKing")
                    && !recruit.getTags().contains("SECAllianceAid")) {
                candidates.add(recruit);
            }
        }
        if (candidates.isEmpty()) {
            source.sendFailure(Component.literal("No eligible defender recruit found; Kings and alliance aid are excluded."));
            return 0;
        }
        AbstractRecruitEntity recruit = candidates.get(RANDOM.nextInt(candidates.size()));
        int faction = CardServer.score(level, "#RecruitRaidFaction", "PVE");
        if (faction < 1 || faction > 6) faction = 1;
        String name = recruit.getDisplayName().getString();
        convertToEnemy(level, recruit, faction);
        Component confirmation = Component.literal("[Siege Test] Forced betrayal: " + name + ".")
                .withStyle(ChatFormatting.YELLOW);
        if (source.getEntity() instanceof ServerPlayer player) player.sendSystemMessage(confirmation);
        else source.sendSuccess(() -> confirmation, false);
        return 1;
    }
    private static void clearEnemyIdentity(AbstractRecruitEntity recruit) {
        for (String tag : new HashSet<>(recruit.getTags())) {
            if (tag.equals("PVEEnemy") || tag.equals("PVERecruitEnemy") || tag.equals("PVECustomRecruitEnemy")
                    || tag.equals("PVERare") || tag.equals("PVEBoss") || tag.equals("PVESiege")
                    || tag.equals("SECCivilWar") || tag.equals("SECOldWave")
                    || tag.startsWith("PVEWarbrand") || tag.startsWith("PVEGeneral")
                    || tag.startsWith("PVEDynasty") || tag.startsWith("PVEPirate")
                    || tag.startsWith("PVEHexbound") || tag.startsWith("PVEDragon")) {
                recruit.removeTag(tag);
            }
        }
    }

    static int factionOf(ServerLevel level, LivingEntity entity) {
        CompoundTag tag = entity.getPersistentData();
        if (tag.contains("SEC_CivilFaction")) return tag.getInt("SEC_CivilFaction");
        java.util.Set<String> tags = entity.getTags();
        if (containsPrefix(tags, "PVEWarbrand") || containsPrefix(tags, "PVEGeneral")) return 1;
        if (containsPrefix(tags, "PVEDynasty")) return 2;
        if (containsPrefix(tags, "PVEPirate")) return 4;
        if (containsPrefix(tags, "PVEHexbound")) return 5;
        if (containsPrefix(tags, "PVEDragon")) return 6;
        return CardServer.score(level, "#RecruitRaidFaction", "PVE");
    }

    private static boolean containsPrefix(java.util.Set<String> tags, String prefix) {
        for (String tag : tags) if (tag.startsWith(prefix)) return true;
        return false;
    }

    private static void broadcast(ServerLevel level, Component message) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) player.sendSystemMessage(message);
    }

    private static boolean isEnemyEntity(Entity entity) {
        return entity instanceof LivingEntity living && isEnemy(living)
                && (living.getTags().contains("PVERecruitEnemy") || isCommander(living));
    }

    private static ServerPlayer playerById(ServerLevel level, String id) {
        try {
            return level.getServer().getPlayerList().getPlayer(UUID.fromString(id));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static String playerName(ServerLevel level, String id) {
        ServerPlayer player = playerById(level, id);
        return player == null ? "Unknown Defender" : player.getGameProfile().getName();
    }

    static String commanderFunction(int faction) {
        return switch (faction) {
            case 1 -> "rb:pve/waves/recruit_raid/commanders/warbrand/spawn";
            case 2 -> "rb:pve/waves/recruit_raid/commanders/dynasty/spawn";
            case 4 -> "rb:pve/waves/recruit_raid/commanders/pirate/spawn";
            case 5 -> "rb:pve/waves/recruit_raid/commanders/hexbound/spawn";
            case 6 -> "rb:pve/waves/recruit_raid/commanders/dragon/spawn";
            default -> "";
        };
    }

    static LivingEntity newestCommander(ServerLevel level, int faction) {
        String tag = switch (faction) { case 1 -> "PVEWarbrandCommander"; case 2 -> "PVEDynastyCommander"; case 4 -> "PVEPirateCaptain"; case 5 -> "PVEHexboundArchon"; case 6 -> "PVEDragonMarshal"; default -> ""; };
        if (tag.isEmpty()) return null;
        for (Entity entity : level.getAllEntities()) if (entity instanceof LivingEntity living && living.isAlive() && living.getTags().contains(tag)) return living;
        return null;
    }

    static String factionName(int faction) {
        return switch (faction) { case 1 -> "Warbrand"; case 2 -> "Dynasty"; case 4 -> "Pirate Armada"; case 5 -> "Hexbound"; case 6 -> "Dragon Marshal"; default -> "Unknown"; };
    }

    static boolean isEnemy(LivingEntity entity) {
        return entity.getTags().contains("PVEEnemy") || entity.getTags().contains("PVERecruitEnemy")
                || entity.getTeam() != null && "Attacker".equals(entity.getTeam().getName());
    }

    static boolean isCommander(LivingEntity entity) {
        return entity.getTags().contains("PVEWarbrandCommander") || entity.getTags().contains("PVEDynastyCommander")
                || entity.getTags().contains("PVEPirateCaptain") || entity.getTags().contains("PVEHexboundArchon")
                || entity.getTags().contains("PVEDragonMarshal");
    }

    private record FakeBlock(BlockPos pos, BlockState state) {}
    private record PendingRevive(ResourceLocation dimension, long reviveTick, BlockPos floor, CompoundTag snapshot,
                                 List<FakeBlock> blocks, String markerTag) {}
}
