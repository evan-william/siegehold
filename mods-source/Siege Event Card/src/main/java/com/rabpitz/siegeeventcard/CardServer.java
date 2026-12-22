package com.rabpitz.siegeeventcard;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Objective;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CardServer {
    private CardServer() {
    }

    public static int checkpoint(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        int wave = score(level, "#Wave", "PVE");
        setScore(level, "#SEC_CanStart", "PVE", 1);
        CardSavedData data = CardSavedData.get(level);
        grantWaveRewardBonus(level, data, wave);
        if (SpecialCardRuntime.checkDebtCheckpoint(level, data, wave)) {
            return 0;
        }
        boolean specialMilestone = wave > 0 && wave % 10 == 0;
        if (wave <= 0 || wave % data.draftInterval != 0 && !specialMilestone) {
            return 1;
        }
        if (data.appliedIds.contains("wave_gate_" + wave)) {
            return 1;
        }
        setScore(level, "#SEC_CanStart", "PVE", 0);
        setScore(level, "#NextWave", "PVE", 20);
        if (!data.draftActive || data.draftWave != wave) {
            beginDraft(level, data, wave);
        } else {
            remind(level, data);
        }
        return 0;
    }

    public static void requestOpen(ServerPlayer player) {
        CardSavedData data = CardSavedData.get(player.serverLevel());
        syncTo(player, data, data.draftActive ? "" : "Not the time yet. " + intervalDescription(data.draftInterval) + ".");
    }

    public static void vote(ServerPlayer player, int cardIndex) {
        CardSavedData data = CardSavedData.get(player.serverLevel());
        List<EventCard> cards = data.draftCards();
        if (!data.draftActive || cardIndex < 0 || cardIndex >= cards.size()) {
            syncTo(player, data, "No card is available in that slot.");
            return;
        }
        vote(player, data.draftId(), cards.get(cardIndex).id());
    }

    public static void vote(ServerPlayer player, UUID draftId, String cardId) {
        ServerLevel level = player.serverLevel().getServer().overworld();
        CardSavedData data = CardSavedData.get(level);
        if (player.isSpectator()) {
            syncTo(player, data, "Spectators can view the draft. Active players vote.");
            return;
        }
        if (!data.draftActive || !data.draftId().equals(draftId)) {
            syncTo(player, data, "The draft changed. Choose a card from the refreshed list.");
            return;
        }
        List<EventCard> cards = data.draftCards();
        for (int i = 0; i < cards.size(); i++) {
            EventCard card = cards.get(i);
            if (card.id().equals(cardId)) {
                data.votes.put(player.getGameProfile().getName(), i);
                data.setDirty();
                tryResolve(level, data);
                if (data.draftActive) {
                    broadcastState(level, data, player.getGameProfile().getName() + " voted for " + card.name()
                            + ". Waiting for all active players to agree.");
                }
                return;
            }
        }
        syncTo(player, data, "That card is no longer available.");
    }

    public static void syncTo(ServerPlayer player, CardSavedData data, String notice) {
        CardNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), SyncCardsPacket.from(data, player.getGameProfile().getName(), notice));
    }

    public static void broadcastState(ServerLevel level, CardSavedData data, String notice) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            syncTo(player, data, notice);
        }
    }

    public static void reset(ServerLevel level) {
        RaidTactics.clear(level);
        SpecialCardRuntime.reset(level);
        CardSavedData data = CardSavedData.get(level);
        data.draftActive = false;
        data.draftWave = 0;
        data.draftIds.clear();
        data.draftCardData.clear();
        data.votes.clear();
        data.appliedIds.clear();
        data.history.clear();
        data.modifiers.clear();
        data.clearRules();
        data.adaptiveDamage.clear();
        data.mutationSpawnCounter = 0;
        data.lastOverlappingWave = 0;
        data.overlappingDeadline = 0L;
        data.lastTwinWave = 0;
        data.lastApocalypseWave = 0;
        data.lastSpecialStateWave = 0;
        data.jackpotWave = 0;
        data.inflationStartWave = 0;
        data.championFailureStacks = 0;
        data.debtWave = 0;
        data.debtCost = 0;
        data.debtPaid = 0;
        data.debtFailureStacks = 0;
        data.debtDeadline = 0L;
        data.blackSunPhase = 0;
        data.lastBlackSunWave = 0;
        data.weatherBoost = "";
        data.weatherPenalty = "";
        data.rotatingChampion = "";
        data.burdenChampion = "";
        data.rotatingChampionName = "";
        data.burdenChampionName = "";
        data.playerDamage.clear();
        ReputationRuntime.reset(data);
        data.modifierVersion++;
        data.lastRewardBonusWave = 0;
        data.setDirty();
        setScore(level, "#SEC_CanStart", "PVE", 1);
        setScore(level, "#SEC_WaveCapBonus", "PVE", 0);
        setScore(level, "#SEC_ElitePressure", "PVE", 0);
        setScore(level, "#SEC_TotalWar", "PVE", 0);
        setScore(level, "#SEC_TwinCommand", "PVE", 0);
        setScore(level, "#SEC_ApocalypseChoir", "PVE", 0);
        setScore(level, "#SEC_OverlappingFronts", "PVE", 0);
        setScore(level, "#SEC_ElementalBirth", "PVE", 0);
        setScore(level, "#SEC_MultiFactionRaid", "PVE", 0);
        setScore(level, "#SEC_TwinRaidActive", "PVE", 0);
        setScore(level, "#SEC_CivilWarRaid", "PVE", 0);
        setScore(level, "#SEC_Diplomation", "PVE", 0);
        setScore(level, "#SEC_AlliedFaction", "PVE", 0);
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            entity.removeTag("SECOldWave");
            entity.removeTag("SECCivilWar");
            entity.removeTag("SECRaidAnchorA");
            entity.removeTag("SECRaidAnchorB");
            entity.removeTag("SECRaidAnchorC");
            entity.removeTag("SECAllianceAid");
            entity.removeTag("SECAllianceCommander");
            entity.removeTag("PVEBrokenAlliance");
            entity.removeTag("SECSurrenderPending");
            entity.getPersistentData().remove("SEC_CivilFaction");
            entity.getPersistentData().remove("SEC_CivilWar");
            entity.getPersistentData().remove("SEC_JackpotEnemy");
            entity.getPersistentData().remove("SEC_DiplomationNextAttempt");
            entity.getPersistentData().remove("SEC_DiplomationNextBetrayal");
            entity.getPersistentData().remove("SEC_DiplomationBetrayalChecked");
            entity.getPersistentData().remove("SEC_DiplomationOriginFaction");
            entity.getPersistentData().remove("SECAllianceFaction");
            entity.getPersistentData().remove("SECAllianceOwner");
            entity.getPersistentData().remove("SEC_EventCritChancePercent");
            entity.getPersistentData().remove("SEC_EventCritDamagePercent");
            if (entity instanceof net.minecraft.world.entity.npc.AbstractVillager merchant) {
                merchant.getOffers().forEach(net.minecraft.world.item.trading.MerchantOffer::resetSpecialPriceDiff);
                merchant.getPersistentData().remove("SEC_InflationPriceSteps");
            }
        }
        broadcastState(level, data, "Event card run state reset.");
    }

    public static int setInterval(CommandSourceStack source, int interval) {
        CardSavedData data = CardSavedData.get(source.getLevel());
        data.draftInterval = Math.max(1, Math.min(3, interval));
        data.setDirty();
        String message = "Fate Card interval set. " + intervalDescription(data.draftInterval) + ".";
        source.sendSuccess(() -> Component.literal(message).withStyle(ChatFormatting.GOLD), true);
        broadcastState(source.getLevel(), data, message);
        return data.draftInterval;
    }

    static void applyImmediateReward(ServerLevel level, EventCard card) {
        int points = card.effects().stream().filter(e -> e.type() == EffectType.SKILL_TREE_POINTS).mapToInt(CardEffect::amount).sum();
        if (points > 0) {
            for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                run(level, player.position().x, player.position().y, player.position().z, "execute as " + player.getScoreboardName() + " run skilltree add_points " + points);
            }
        }
    }

    public static String auditSummary() {
        ArrayList<String> errors = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        HashSet<String> names = new HashSet<>();
        HashSet<String> cinderProfiles = new HashSet<>();
        HashSet<EffectType> seenEffects = new HashSet<>();
        LinkedHashMap<String, Integer> rarities = new LinkedHashMap<>();
        LinkedHashMap<String, Integer> normalRarities = new LinkedHashMap<>();
        LinkedHashMap<String, Integer> specialRarities = new LinkedHashMap<>();
        int effectCount = 0;
        for (EventCard card : CardRegistry.all()) {
            if (!ids.add(card.id())) errors.add("duplicate id " + card.id());
            if (!names.add(card.name())) errors.add("duplicate name " + card.name());
            rarities.merge(card.rarity(), 1, Integer::sum);
            (card.deck() == CardDeck.SPECIAL ? specialRarities : normalRarities).merge(card.rarity(), 1, Integer::sum);
            if (card.id().startsWith("cinder_") && !card.id().startsWith("cinder_special")) {
                String signature = card.effects().stream().map(effect -> effect.type().name()).sorted().toList().toString();
                cinderProfiles.add(signature);
            }
            if (card.effects().isEmpty()) errors.add("empty effects " + card.id());
            for (CardEffect effect : card.effects()) {
                effectCount++;
                seenEffects.add(effect.type());
                if (effect.amount() == 0) errors.add("zero effect " + card.id() + ":" + effect.type());
                handlerFor(effect.type());
            }
        }
        if (CardRegistry.scenarioProfileCount() != 200) errors.add("scenario profile count " + CardRegistry.scenarioProfileCount());
        if (cinderProfiles.size() != 200) errors.add("distinct mechanic profiles " + cinderProfiles.size());
        if (CardRegistry.all().size() < 4000) errors.add("registry too small " + CardRegistry.all().size());
        for (EffectType required : List.of(
                EffectType.PLAYER_FIRE_DAMAGE_PERCENT, EffectType.PLAYER_CRYO_DAMAGE_PERCENT,
                EffectType.PLAYER_LIGHTNING_DAMAGE_PERCENT, EffectType.PLAYER_BLOOD_DAMAGE_PERCENT,
                EffectType.PLAYER_HOLY_DAMAGE_PERCENT, EffectType.PLAYER_ENDER_DAMAGE_PERCENT,
                EffectType.PLAYER_NATURE_DAMAGE_PERCENT, EffectType.PLAYER_AQUA_DAMAGE_PERCENT,
                EffectType.PLAYER_ABYSSAL_DAMAGE_PERCENT, EffectType.PLAYER_ELDRITCH_DAMAGE_PERCENT,
                EffectType.PLAYER_TECHNO_DAMAGE_PERCENT, EffectType.PLAYER_CRIT_CHANCE_PERCENT,
                EffectType.PLAYER_CRIT_DAMAGE_PERCENT, EffectType.PLAYER_MANA_COST_REDUCTION_PERCENT,
                EffectType.RECRUIT_ATTACK_SPEED_PERCENT, EffectType.RECRUIT_LIFESTEAL_PERCENT,
                EffectType.ENEMY_FIRE_RESIST_PERCENT, EffectType.ENEMY_CRYO_RESIST_PERCENT,
                EffectType.ENEMY_LIGHTNING_RESIST_PERCENT, EffectType.ENEMY_BLOOD_RESIST_PERCENT,
                EffectType.ENEMY_HOLY_RESIST_PERCENT, EffectType.ENEMY_ENDER_RESIST_PERCENT,
                EffectType.ENEMY_NATURE_RESIST_PERCENT, EffectType.ENEMY_AQUA_RESIST_PERCENT,
                EffectType.ENEMY_ABYSSAL_RESIST_PERCENT, EffectType.ENEMY_ELDRITCH_RESIST_PERCENT,
                EffectType.ENEMY_TECHNO_RESIST_PERCENT)) {
            if (!seenEffects.contains(required)) errors.add("missing elemental effect " + required);
        }
        for (String rarity : List.of("Common", "Uncommon", "Rare", "Epic", "Mythic", "Infernal")) {
            if (!rarities.containsKey(rarity)) errors.add("missing rarity " + rarity);
        }
        Map<String, Integer> expectedNormal = Map.of(
                "Common", 1280, "Uncommon", 1040, "Rare", 802,
                "Epic", 522, "Mythic", 282, "Infernal", 82);
        if (!normalRarities.equals(expectedNormal)) errors.add("normal rarity counts " + normalRarities);
        return "Siege Event Card audit: " + CardRegistry.all().size() + " cards, " + names.size()
                + " unique names, 200 requested profiles / " + cinderProfiles.size() + " distinct mechanics, "
                + effectCount + " effects, " + errors.size() + " errors, normal rarities " + normalRarities
                + ", special rarities " + specialRarities
                + (errors.isEmpty() ? ". PASS." : ". FAIL: " + errors.subList(0, Math.min(8, errors.size())));
    }

    private static String handlerFor(EffectType type) {
        return switch (type) {
            case ENEMY_MAX_HEALTH_PERCENT, ENEMY_SPEED_PERCENT,
                    ENEMY_ARMOR_PERCENT, ENEMY_KNOCKBACK_RESIST_PERCENT, ENEMY_ATTACK_SPEED_PERCENT,
                    PLAYER_MAX_HEALTH_PERCENT, PLAYER_ARMOR_PERCENT, PLAYER_SPEED_PERCENT,
                    PLAYER_ATTACK_SPEED_PERCENT, PLAYER_KNOCKBACK_RESIST_PERCENT,
                    PLAYER_MAX_MANA_PERCENT, PLAYER_MANA_REGEN_PERCENT,
                    PLAYER_COOLDOWN_REDUCTION_PERCENT, PLAYER_CAST_SPEED_PERCENT,
                    RECRUIT_HEALTH_PERCENT, RECRUIT_RESISTANCE_PERCENT,
                    RECRUIT_SPEED_PERCENT, RECRUIT_ATTACK_SPEED_PERCENT, RECRUIT_KNOCKBACK_RESIST_PERCENT,
                    COMMANDER_HEALTH_PERCENT -> "attribute";
            case ENEMY_MAGIC_RESIST_PERCENT, ENEMY_FIRE_RESIST_PERCENT, ENEMY_CRYO_RESIST_PERCENT,
                    ENEMY_LIGHTNING_RESIST_PERCENT, ENEMY_HOLY_RESIST_PERCENT, ENEMY_BLOOD_RESIST_PERCENT,
                    ENEMY_ENDER_RESIST_PERCENT, ENEMY_NATURE_RESIST_PERCENT, ENEMY_AQUA_RESIST_PERCENT,
                    ENEMY_ABYSSAL_RESIST_PERCENT, ENEMY_ELDRITCH_RESIST_PERCENT, ENEMY_TECHNO_RESIST_PERCENT,
                    ENEMY_DAMAGE_PERCENT, ENEMY_PROJECTILE_DAMAGE_PERCENT, ENEMY_LIFESTEAL_PERCENT, ENEMY_HEALING_PERCENT,
                    PLAYER_DAMAGE_PERCENT, PLAYER_PROJECTILE_DAMAGE_PERCENT, PLAYER_MAGIC_DAMAGE_PERCENT,
                    PLAYER_FIRE_DAMAGE_PERCENT, PLAYER_CRYO_DAMAGE_PERCENT, PLAYER_LIGHTNING_DAMAGE_PERCENT,
                    PLAYER_HOLY_DAMAGE_PERCENT, PLAYER_BLOOD_DAMAGE_PERCENT, PLAYER_ENDER_DAMAGE_PERCENT,
                    PLAYER_NATURE_DAMAGE_PERCENT, PLAYER_AQUA_DAMAGE_PERCENT, PLAYER_ABYSSAL_DAMAGE_PERCENT,
                    PLAYER_ELDRITCH_DAMAGE_PERCENT, PLAYER_TECHNO_DAMAGE_PERCENT, PLAYER_LIFESTEAL_PERCENT,
                    PLAYER_HEALING_PERCENT, PLAYER_CRIT_CHANCE_PERCENT, PLAYER_CRIT_DAMAGE_PERCENT,
                    PLAYER_MANA_COST_REDUCTION_PERCENT, RECRUIT_DAMAGE_PERCENT, RECRUIT_MAGIC_DAMAGE_PERCENT,
                    RECRUIT_PROJECTILE_DAMAGE_PERCENT, RECRUIT_LIFESTEAL_PERCENT, COMMANDER_DAMAGE_PERCENT -> "combat";
            case PLAYER_PERMANENT_SLOWNESS_LEVEL, ENEMY_PERMANENT_SLOWNESS_LEVEL -> "periodic_effect";
            case WAVE_CAP_FLAT, NEXT_WAVE_ELITE_FLAT, ALWAYS_NIGHT -> "wave_state";
            case REWARD_EMERALD_PERCENT, SKILL_TREE_POINTS -> "reward";
        };
    }

    private static void beginDraft(ServerLevel level, CardSavedData data, int wave) {
        data.draftActive = true;
        data.draftWave = wave;
        data.draftId = UUID.randomUUID();
        data.draftIds.clear();
        data.draftCardData.clear();
        data.votes.clear();
        long seed = level.getSeed() ^ level.getGameTime() ^ (wave * 92821L);
        ArrayList<EventCard> draft = new ArrayList<>(CardRegistry.pickDraft(seed, wave, data.appliedIds));
        boolean specialDraft = wave > 0 && wave % 10 == 0;
        if (!data.forcedSpecialRule.isBlank()) {
            try {
                SpecialRule forcedRule = SpecialRule.valueOf(data.forcedSpecialRule);
                insertForced(draft, CardRegistry.pickForcedRule(seed + 7L, wave, data.appliedIds, forcedRule));
            } catch (IllegalArgumentException ignored) {
            }
            data.forcedSpecialRule = "";
        }
        if (specialDraft && !data.forcedSpecialRarity.isBlank()) {
            insertForced(draft, CardRegistry.pickForced(seed + 11L, wave, data.appliedIds,
                    CardDeck.SPECIAL, data.forcedSpecialRarity));
            data.forcedSpecialRarity = "";
        } else if (!specialDraft) {
            if (!data.forcedNormalRarity.isBlank()) {
                insertForced(draft, CardRegistry.pickForced(seed + 17L, wave, data.appliedIds,
                        CardDeck.NORMAL, data.forcedNormalRarity));
                data.forcedNormalRarity = "";
            }
            if (!data.forcedSpecialRarity.isBlank()) {
                insertForced(draft, CardRegistry.pickForced(seed + 23L, wave, data.appliedIds,
                        CardDeck.SPECIAL, data.forcedSpecialRarity));
                data.forcedSpecialRarity = "";
            }
        }
        for (EventCard card : draft) {
            data.draftIds.add(card.id());
            data.draftCardData.add(card);
        }
        if (data.draftCardData.isEmpty()) {
            data.draftActive = false;
            data.appliedIds.add("wave_gate_" + wave);
            data.setDirty();
            setScore(level, "#SEC_CanStart", "PVE", 1);
            title(level, "SPECIAL DECK EXHAUSTED", "Every unique special fate has already been enacted.");
            run(level, 0.0D, 90.0D, 0.0D, "function rb:pve/waves/start_next_actual");
            return;
        }
        data.setDirty();
        boolean special = data.draftCardData.stream().allMatch(card -> card.deck() == CardDeck.SPECIAL);
        title(level, special ? "SPECIAL FATE DECK" : "FATE CARDS", "Press H. The next wave waits for a unanimous vote.");
        level.playSound(null, 0.0D, 90.0D, 0.0D, SoundEvents.RAID_HORN.get(), SoundSource.MASTER, 2.0F, 0.65F);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.literal("[Fate Cards] ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                    .append(Component.literal("Wave " + wave + " is sealed. Press H and choose the same card to continue.").withStyle(ChatFormatting.YELLOW)));
        }
        broadcastState(level, data, "Choose a card to release wave " + (wave + 1) + ".");
    }

    private static void insertForced(ArrayList<EventCard> draft, EventCard forced) {
        if (forced == null) return;
        draft.removeIf(card -> card.id().equals(forced.id()));
        if (draft.size() >= 4) draft.remove(0);
        draft.add(0, forced);
    }

    private static void remind(ServerLevel level, CardSavedData data) {
        if (level.getGameTime() % 100L != 0L) {
            return;
        }
        title(level, "FATE STILL SEALED", "Press H. All players must agree.");
        broadcastState(level, data, "Waiting for unanimous vote.");
    }

    private static void tryResolve(ServerLevel level, CardSavedData data) {
        List<ServerPlayer> players = activePlayers(level.getServer());
        Integer chosen = agreedPlayerVote(players, data.votes);
        List<EventCard> cards = data.draftCards();
        if (chosen == null || chosen < 0 || chosen >= cards.size()) {
            return;
        }
        EventCard card = cards.get(chosen);
        if (card == null) {
            return;
        }
        for (ServerPlayer player : players) {
            if (player instanceof CompanionPlayer) data.votes.put(player.getGameProfile().getName(), chosen);
        }
        if (data.hasRule(SpecialRule.LAST_CARD_STANDING)) {
            for (int i = 0; i < cards.size(); i++) {
                if (i != chosen) applyRejectedCard(data, cards.get(i));
            }
        }
        data.addModifiers(card);
        SpecialCardRuntime.activateRule(level, data, card);
        data.appliedIds.add("wave_gate_" + data.draftWave);
        data.appliedIds.add(card.id());
        data.history.add("Wave " + data.draftWave + ": " + card.name() + " - " + card.effectLines());
        data.draftActive = false;
        data.draftWave = 0;
        data.draftIds.clear();
        data.draftCardData.clear();
        data.votes.clear();
        data.setDirty();
        applyImmediateReward(level, card);
        title(level, card.name().toUpperCase(), card.deck() == CardDeck.SPECIAL ? "A special law now governs the entire run." : "The run has changed permanently.");
        level.playSound(null, 0.0D, 90.0D, 0.0D, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 2.0F, 0.85F);
        setScore(level, "#SEC_CanStart", "PVE", 1);
        run(level, 0.0D, 90.0D, 0.0D, "function rb:pve/waves/start_next_actual");
        broadcastState(level, data, card.name() + " has been enacted.");
    }

    static Integer agreedPlayerVote(List<ServerPlayer> players, java.util.Map<String, Integer> votes) {
        Integer chosen = null;
        for (ServerPlayer player : players) {
            if (player instanceof CompanionPlayer) continue;
            Integer vote = votes.get(player.getGameProfile().getName());
            if (vote == null || chosen != null && !chosen.equals(vote)) return null;
            chosen = vote;
        }
        return chosen;
    }

    private static void grantWaveRewardBonus(ServerLevel level, CardSavedData data, int wave) {
        int percent = data.modifier(EffectType.REWARD_EMERALD_PERCENT)
                + (data.hasRule(SpecialRule.TOTAL_WAR) ? 100 : 0)
                + SpecialCardRuntime.inflationRewardPercent(data, wave)
                + (SpecialCardRuntime.isJackpotWave(data, wave) ? 900 : 0);
        if (percent <= 0 || wave <= 0 || data.lastRewardBonusWave == wave) {
            return;
        }
        int baseReward = Math.max(0, score(level, "#WaveReward", "PVE"));
        if (baseReward <= 0) {
            return;
        }
        int bonus = Math.max(1, Math.round(baseReward * percent / 100.0F));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            run(level, player.position().x, player.position().y, player.position().z, "give " + player.getScoreboardName() + " minecraft:emerald " + bonus);
        }
        data.lastRewardBonusWave = wave;
        data.setDirty();
    }

    private static List<ServerPlayer> activePlayers(MinecraftServer server) {
        ArrayList<ServerPlayer> players = new ArrayList<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.isSpectator()) {
                players.add(player);
            }
        }
        return players;
    }

    static int score(ServerLevel level, String holder, String objectiveName) {
        Objective objective = level.getScoreboard().getObjective(objectiveName);
        if (objective == null) {
            return 0;
        }
        return level.getScoreboard().getOrCreatePlayerScore(holder, objective).getScore();
    }

    static void setScore(ServerLevel level, String holder, String objectiveName, int value) {
        run(level, 0.0D, 90.0D, 0.0D, "scoreboard players set " + holder + " " + objectiveName + " " + value);
    }

    static void run(ServerLevel level, double x, double y, double z, String command) {
        CommandSourceStack source = level.getServer().createCommandSourceStack().withLevel(level).withPosition(new net.minecraft.world.phys.Vec3(x, y, z)).withPermission(4).withSuppressedOutput();
        level.getServer().getCommands().performPrefixedCommand(source, command);
    }

    static void title(ServerLevel level, String title, String subtitle) {
        run(level, 0.0D, 90.0D, 0.0D, "title @a title {\"text\":\"" + escape(title) + "\",\"color\":\"gold\",\"bold\":true}");
        run(level, 0.0D, 90.0D, 0.0D, "title @a subtitle {\"text\":\"" + escape(subtitle) + "\",\"color\":\"yellow\"}");
    }

    private static void applyRejectedCard(CardSavedData data, EventCard rejected) {
        for (CardEffect effect : rejected.effects()) {
            EffectType target = rejectedEnemyEffect(effect.type());
            int value = Math.max(1, Math.abs(effect.amount()) / 2);
            data.addModifier(target, value);
        }
        data.history.add("Rejected fate empowered the enemy: " + rejected.name());
    }

    private static EffectType rejectedEnemyEffect(EffectType type) {
        return switch (type) {
            case PLAYER_FIRE_DAMAGE_PERCENT -> EffectType.ENEMY_FIRE_RESIST_PERCENT;
            case PLAYER_CRYO_DAMAGE_PERCENT -> EffectType.ENEMY_CRYO_RESIST_PERCENT;
            case PLAYER_LIGHTNING_DAMAGE_PERCENT -> EffectType.ENEMY_LIGHTNING_RESIST_PERCENT;
            case PLAYER_HOLY_DAMAGE_PERCENT -> EffectType.ENEMY_HOLY_RESIST_PERCENT;
            case PLAYER_BLOOD_DAMAGE_PERCENT -> EffectType.ENEMY_BLOOD_RESIST_PERCENT;
            case PLAYER_ENDER_DAMAGE_PERCENT -> EffectType.ENEMY_ENDER_RESIST_PERCENT;
            case PLAYER_NATURE_DAMAGE_PERCENT -> EffectType.ENEMY_NATURE_RESIST_PERCENT;
            case PLAYER_AQUA_DAMAGE_PERCENT -> EffectType.ENEMY_AQUA_RESIST_PERCENT;
            case PLAYER_ABYSSAL_DAMAGE_PERCENT -> EffectType.ENEMY_ABYSSAL_RESIST_PERCENT;
            case PLAYER_ELDRITCH_DAMAGE_PERCENT -> EffectType.ENEMY_ELDRITCH_RESIST_PERCENT;
            case PLAYER_TECHNO_DAMAGE_PERCENT -> EffectType.ENEMY_TECHNO_RESIST_PERCENT;
            case PLAYER_ARMOR_PERCENT, RECRUIT_RESISTANCE_PERCENT, ENEMY_ARMOR_PERCENT -> EffectType.ENEMY_ARMOR_PERCENT;
            case PLAYER_MAX_HEALTH_PERCENT, RECRUIT_HEALTH_PERCENT, ENEMY_MAX_HEALTH_PERCENT, COMMANDER_HEALTH_PERCENT -> EffectType.ENEMY_MAX_HEALTH_PERCENT;
            case PLAYER_SPEED_PERCENT, RECRUIT_SPEED_PERCENT, ENEMY_SPEED_PERCENT -> EffectType.ENEMY_SPEED_PERCENT;
            case PLAYER_ATTACK_SPEED_PERCENT, PLAYER_CRIT_CHANCE_PERCENT, RECRUIT_ATTACK_SPEED_PERCENT,
                    ENEMY_ATTACK_SPEED_PERCENT -> EffectType.ENEMY_ATTACK_SPEED_PERCENT;
            case PLAYER_PROJECTILE_DAMAGE_PERCENT, RECRUIT_PROJECTILE_DAMAGE_PERCENT, ENEMY_PROJECTILE_DAMAGE_PERCENT -> EffectType.ENEMY_PROJECTILE_DAMAGE_PERCENT;
            case PLAYER_MAGIC_DAMAGE_PERCENT, RECRUIT_MAGIC_DAMAGE_PERCENT, ENEMY_MAGIC_RESIST_PERCENT -> EffectType.ENEMY_MAGIC_RESIST_PERCENT;
            case PLAYER_LIFESTEAL_PERCENT, RECRUIT_LIFESTEAL_PERCENT, ENEMY_LIFESTEAL_PERCENT -> EffectType.ENEMY_LIFESTEAL_PERCENT;
            case PLAYER_CRIT_DAMAGE_PERCENT -> EffectType.ENEMY_DAMAGE_PERCENT;
            case PLAYER_MANA_COST_REDUCTION_PERCENT -> EffectType.ENEMY_MAGIC_RESIST_PERCENT;
            case PLAYER_HEALING_PERCENT, ENEMY_HEALING_PERCENT -> EffectType.ENEMY_HEALING_PERCENT;
            case PLAYER_KNOCKBACK_RESIST_PERCENT, RECRUIT_KNOCKBACK_RESIST_PERCENT, ENEMY_KNOCKBACK_RESIST_PERCENT -> EffectType.ENEMY_KNOCKBACK_RESIST_PERCENT;
            default -> EffectType.ENEMY_DAMAGE_PERCENT;
        };
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String intervalDescription(int interval) {
        return switch (interval) {
            case 1 -> "The next fate opens after every cleared wave";
            case 2 -> "The next fate opens after every second cleared wave";
            default -> "The next fate opens after every third cleared wave";
        };
    }
}
