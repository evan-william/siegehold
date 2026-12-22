package com.rabpitz.siegeeventcard;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class CardSavedData extends SavedData {
    private static final String NAME = "siege_event_card_state";

    boolean draftActive;
    int draftWave;
    UUID draftId;
    static final UUID NO_DRAFT = new UUID(0, 0);
    int modifierVersion;
    int lastRewardBonusWave;
    int draftInterval = 3;
    final ArrayList<String> draftIds = new ArrayList<>();
    final ArrayList<EventCard> draftCardData = new ArrayList<>();
    final LinkedHashMap<String, Integer> votes = new LinkedHashMap<>();
    final ArrayList<String> appliedIds = new ArrayList<>();
    final ArrayList<String> history = new ArrayList<>();
    final LinkedHashMap<EffectType, Integer> modifiers = new LinkedHashMap<>();
    private final EnumSet<SpecialRule> activeRules = EnumSet.noneOf(SpecialRule.class);
    private final Set<SpecialRule> activeRulesView = Collections.unmodifiableSet(activeRules);
    private long activeRuleMask;
    final LinkedHashMap<String, Integer> adaptiveDamage = new LinkedHashMap<>();
    int mutationSpawnCounter;
    int lastOverlappingWave;
    long overlappingDeadline;
    int lastTwinWave;
    int lastApocalypseWave;
    int lastSpecialStateWave;
    int jackpotWave;
    int inflationStartWave;
    int championFailureStacks;
    int debtWave;
    int debtCost;
    int debtPaid;
    int debtFailureStacks;
    int blackSunPhase;
    int lastBlackSunWave;
    long debtDeadline;
    String weatherBoost = "";
    String weatherPenalty = "";
    String rotatingChampion = "";
    String burdenChampion = "";
    String rotatingChampionName = "";
    String burdenChampionName = "";
    final LinkedHashMap<String, Integer> playerDamage = new LinkedHashMap<>();
    final LinkedHashMap<Integer, Integer> factionReputation = new LinkedHashMap<>();
    final ArrayList<String> reputationHistory = new ArrayList<>();
    final HashSet<Integer> enragedFactions = new HashSet<>();
    int activeAlliance;
    int allianceOffer;
    int allianceOfferCooldownWave;
    int lastAllianceRaidWave;
    int lastAllianceOfferWave;
    int allianceAidWave;
    boolean allianceAidDeployed;
    int brokenFactionPending;
    int allianceAidRotation;
    int allianceGiftFaction;
    int allianceGiftWave;
    int forcedRaidMode;
    boolean forceAllianceAid;
    String forcedNormalRarity = "";
    String forcedSpecialRarity = "";
    String forcedSpecialRule = "";
    int surrenderRaidWave;
    int surrenderOfferFaction;
    final LinkedHashMap<Integer, Integer> surrenderInitialCounts = new LinkedHashMap<>();
    final HashSet<Integer> surrenderCheckedFactions = new HashSet<>();

    public static CardSavedData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().getLevel(Level.OVERWORLD);
        ServerLevel storageLevel = overworld == null ? level : overworld;
        return storageLevel.getDataStorage().computeIfAbsent(CardSavedData::load, CardSavedData::new, NAME);
    }

    public static CardSavedData load(CompoundTag tag) {
        CardSavedData data = new CardSavedData();
        data.draftActive = tag.getBoolean("draftActive");
        data.draftWave = tag.getInt("draftWave");
        if (tag.hasUUID("draftId")) data.draftId = tag.getUUID("draftId");
        data.modifierVersion = tag.getInt("modifierVersion");
        data.lastRewardBonusWave = tag.getInt("lastRewardBonusWave");
        data.draftInterval = tag.contains("draftInterval", Tag.TAG_INT)
                ? Math.max(1, Math.min(3, tag.getInt("draftInterval")))
                : 3;
        loadStringList(tag, "draftIds", data.draftIds);
        ListTag draftCards = tag.getList("draftCards", 10);
        for (int i = 0; i < draftCards.size(); i++) {
            data.draftCardData.add(EventCard.load(draftCards.getCompound(i)));
        }
        loadStringList(tag, "appliedIds", data.appliedIds);
        loadStringList(tag, "history", data.history);
        ListTag ruleList = tag.getList("activeRules", Tag.TAG_COMPOUND);
        for (int i = 0; i < ruleList.size(); i++) {
            try {
                SpecialRule rule = SpecialRule.valueOf(ruleList.getCompound(i).getString("value"));
                if (rule != SpecialRule.NONE) data.activeRules.add(rule);
            } catch (IllegalArgumentException ignored) {
            }
        }
        data.rebuildRuleMask();
        data.mutationSpawnCounter = tag.getInt("mutationSpawnCounter");
        data.lastOverlappingWave = tag.getInt("lastOverlappingWave");
        data.overlappingDeadline = tag.getLong("overlappingDeadline");
        data.lastTwinWave = tag.getInt("lastTwinWave");
        data.lastApocalypseWave = tag.getInt("lastApocalypseWave");
        data.lastSpecialStateWave = tag.getInt("lastSpecialStateWave");
        data.jackpotWave = tag.getInt("jackpotWave");
        data.inflationStartWave = tag.getInt("inflationStartWave");
        data.championFailureStacks = tag.getInt("championFailureStacks");
        data.debtWave = tag.getInt("debtWave");
        data.debtCost = tag.getInt("debtCost");
        data.debtPaid = tag.getInt("debtPaid");
        data.debtFailureStacks = tag.getInt("debtFailureStacks");
        data.blackSunPhase = tag.getInt("blackSunPhase");
        data.lastBlackSunWave = tag.getInt("lastBlackSunWave");
        data.debtDeadline = tag.getLong("debtDeadline");
        data.weatherBoost = tag.getString("weatherBoost");
        data.weatherPenalty = tag.getString("weatherPenalty");
        data.rotatingChampion = tag.getString("rotatingChampion");
        data.burdenChampion = tag.getString("burdenChampion");
        data.rotatingChampionName = tag.getString("rotatingChampionName");
        data.burdenChampionName = tag.getString("burdenChampionName");
        ListTag damageList = tag.getList("playerDamage", Tag.TAG_COMPOUND);
        for (int i = 0; i < damageList.size(); i++) {
            CompoundTag entry = damageList.getCompound(i);
            data.playerDamage.put(entry.getString("player"), entry.getInt("damage"));
        }
        ListTag adaptiveList = tag.getList("adaptiveDamage", Tag.TAG_COMPOUND);
        for (int i = 0; i < adaptiveList.size(); i++) {
            CompoundTag entry = adaptiveList.getCompound(i);
            data.adaptiveDamage.put(entry.getString("element"), entry.getInt("damage"));
        }
        ListTag voteList = tag.getList("votes", 10);
        for (int i = 0; i < voteList.size(); i++) {
            CompoundTag vote = voteList.getCompound(i);
            data.votes.put(vote.getString("player"), vote.getInt("card"));
        }
        ListTag modList = tag.getList("modifiers", 10);
        for (int i = 0; i < modList.size(); i++) {
            CompoundTag mod = modList.getCompound(i);
            try {
                data.modifiers.put(EffectType.valueOf(mod.getString("type")), mod.getInt("amount"));
            } catch (IllegalArgumentException ignored) {
            }
        }
        ListTag reputationList = tag.getList("factionReputation", Tag.TAG_COMPOUND);
        for (int i = 0; i < reputationList.size(); i++) {
            CompoundTag entry = reputationList.getCompound(i);
            data.factionReputation.put(entry.getInt("faction"), entry.getInt("value"));
        }
        loadStringList(tag, "reputationHistory", data.reputationHistory);
        int[] enraged = tag.getIntArray("enragedFactions");
        for (int faction : enraged) data.enragedFactions.add(faction);
        data.activeAlliance = tag.getInt("activeAlliance");
        data.allianceOffer = tag.getInt("allianceOffer");
        data.allianceOfferCooldownWave = tag.getInt("allianceOfferCooldownWave");
        data.lastAllianceRaidWave = tag.getInt("lastAllianceRaidWave");
        data.lastAllianceOfferWave = tag.getInt("lastAllianceOfferWave");
        data.allianceAidWave = tag.getInt("allianceAidWave");
        data.allianceAidDeployed = tag.getBoolean("allianceAidDeployed");
        data.brokenFactionPending = tag.getInt("brokenFactionPending");
        data.allianceAidRotation = tag.getInt("allianceAidRotation");
        data.allianceGiftFaction = tag.getInt("allianceGiftFaction");
        data.allianceGiftWave = tag.getInt("allianceGiftWave");
        data.forcedRaidMode = tag.getInt("forcedRaidMode");
        data.forceAllianceAid = tag.getBoolean("forceAllianceAid");
        data.forcedNormalRarity = tag.getString("forcedNormalRarity");
        data.forcedSpecialRarity = tag.getString("forcedSpecialRarity");
        data.forcedSpecialRule = tag.getString("forcedSpecialRule");
        data.surrenderRaidWave = tag.getInt("surrenderRaidWave");
        data.surrenderOfferFaction = tag.getInt("surrenderOfferFaction");
        ListTag surrenderCounts = tag.getList("surrenderInitialCounts", Tag.TAG_COMPOUND);
        for (int i = 0; i < surrenderCounts.size(); i++) {
            CompoundTag entry = surrenderCounts.getCompound(i);
            data.surrenderInitialCounts.put(entry.getInt("faction"), entry.getInt("count"));
        }
        for (int faction : tag.getIntArray("surrenderCheckedFactions")) {
            data.surrenderCheckedFactions.add(faction);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("draftActive", draftActive);
        tag.putInt("draftWave", draftWave);
        if (draftActive) tag.putUUID("draftId", draftId());
        tag.putInt("modifierVersion", modifierVersion);
        tag.putInt("lastRewardBonusWave", lastRewardBonusWave);
        tag.putInt("draftInterval", draftInterval);
        saveStringList(tag, "draftIds", draftIds);
        ListTag draftCards = new ListTag();
        for (EventCard card : draftCardData) {
            draftCards.add(card.save());
        }
        tag.put("draftCards", draftCards);
        saveStringList(tag, "appliedIds", appliedIds);
        saveStringList(tag, "history", history);
        ArrayList<String> rules = new ArrayList<>();
        for (SpecialRule rule : activeRules) rules.add(rule.name());
        saveStringList(tag, "activeRules", rules);
        tag.putInt("mutationSpawnCounter", mutationSpawnCounter);
        tag.putInt("lastOverlappingWave", lastOverlappingWave);
        tag.putLong("overlappingDeadline", overlappingDeadline);
        tag.putInt("lastTwinWave", lastTwinWave);
        tag.putInt("lastApocalypseWave", lastApocalypseWave);
        tag.putInt("lastSpecialStateWave", lastSpecialStateWave);
        tag.putInt("jackpotWave", jackpotWave);
        tag.putInt("inflationStartWave", inflationStartWave);
        tag.putInt("championFailureStacks", championFailureStacks);
        tag.putInt("debtWave", debtWave);
        tag.putInt("debtCost", debtCost);
        tag.putInt("debtPaid", debtPaid);
        tag.putInt("debtFailureStacks", debtFailureStacks);
        tag.putInt("blackSunPhase", blackSunPhase);
        tag.putInt("lastBlackSunWave", lastBlackSunWave);
        tag.putLong("debtDeadline", debtDeadline);
        tag.putString("weatherBoost", weatherBoost);
        tag.putString("weatherPenalty", weatherPenalty);
        tag.putString("rotatingChampion", rotatingChampion);
        tag.putString("burdenChampion", burdenChampion);
        tag.putString("rotatingChampionName", rotatingChampionName);
        tag.putString("burdenChampionName", burdenChampionName);
        ListTag damageList = new ListTag();
        for (Map.Entry<String, Integer> entry : playerDamage.entrySet()) {
            CompoundTag item = new CompoundTag();
            item.putString("player", entry.getKey());
            item.putInt("damage", entry.getValue());
            damageList.add(item);
        }
        tag.put("playerDamage", damageList);
        ListTag adaptiveList = new ListTag();
        for (Map.Entry<String, Integer> entry : adaptiveDamage.entrySet()) {
            CompoundTag item = new CompoundTag();
            item.putString("element", entry.getKey());
            item.putInt("damage", entry.getValue());
            adaptiveList.add(item);
        }
        tag.put("adaptiveDamage", adaptiveList);
        ListTag voteList = new ListTag();
        for (Map.Entry<String, Integer> entry : votes.entrySet()) {
            CompoundTag vote = new CompoundTag();
            vote.putString("player", entry.getKey());
            vote.putInt("card", entry.getValue());
            voteList.add(vote);
        }
        tag.put("votes", voteList);
        ListTag modList = new ListTag();
        for (Map.Entry<EffectType, Integer> entry : modifiers.entrySet()) {
            CompoundTag mod = new CompoundTag();
            mod.putString("type", entry.getKey().name());
            mod.putInt("amount", entry.getValue());
            modList.add(mod);
        }
        tag.put("modifiers", modList);
        ListTag reputationList = new ListTag();
        for (Map.Entry<Integer, Integer> entry : factionReputation.entrySet()) {
            CompoundTag item = new CompoundTag();
            item.putInt("faction", entry.getKey());
            item.putInt("value", entry.getValue());
            reputationList.add(item);
        }
        tag.put("factionReputation", reputationList);
        saveStringList(tag, "reputationHistory", reputationHistory);
        tag.putIntArray("enragedFactions", enragedFactions.stream().mapToInt(Integer::intValue).toArray());
        tag.putInt("activeAlliance", activeAlliance);
        tag.putInt("allianceOffer", allianceOffer);
        tag.putInt("allianceOfferCooldownWave", allianceOfferCooldownWave);
        tag.putInt("lastAllianceRaidWave", lastAllianceRaidWave);
        tag.putInt("lastAllianceOfferWave", lastAllianceOfferWave);
        tag.putInt("allianceAidWave", allianceAidWave);
        tag.putBoolean("allianceAidDeployed", allianceAidDeployed);
        tag.putInt("brokenFactionPending", brokenFactionPending);
        tag.putInt("allianceAidRotation", allianceAidRotation);
        tag.putInt("allianceGiftFaction", allianceGiftFaction);
        tag.putInt("allianceGiftWave", allianceGiftWave);
        tag.putInt("forcedRaidMode", forcedRaidMode);
        tag.putBoolean("forceAllianceAid", forceAllianceAid);
        tag.putString("forcedNormalRarity", forcedNormalRarity);
        tag.putString("forcedSpecialRarity", forcedSpecialRarity);
        tag.putString("forcedSpecialRule", forcedSpecialRule);
        tag.putInt("surrenderRaidWave", surrenderRaidWave);
        tag.putInt("surrenderOfferFaction", surrenderOfferFaction);
        ListTag surrenderCounts = new ListTag();
        for (Map.Entry<Integer, Integer> entry : surrenderInitialCounts.entrySet()) {
            CompoundTag item = new CompoundTag();
            item.putInt("faction", entry.getKey());
            item.putInt("count", entry.getValue());
            surrenderCounts.add(item);
        }
        tag.put("surrenderInitialCounts", surrenderCounts);
        tag.putIntArray("surrenderCheckedFactions", surrenderCheckedFactions.stream().mapToInt(Integer::intValue).toArray());
        return tag;
    }

    UUID draftId() {
        if (!draftActive) return NO_DRAFT;
        if (draftId == null) {
            draftId = UUID.randomUUID();
            // An older draft may contain votes recorded against a stale client slot.
            votes.clear();
            setDirty();
        }
        return draftId;
    }

    List<EventCard> draftCards() {
        if (!draftCardData.isEmpty()) {
            return new ArrayList<>(draftCardData);
        }
        ArrayList<EventCard> cards = new ArrayList<>();
        for (String id : draftIds) {
            EventCard card = CardRegistry.byId(id);
            if (card != null) {
                cards.add(card);
            }
        }
        return cards;
    }

    void addModifiers(EventCard card) {
        for (CardEffect effect : card.effects()) {
            if (effect.type() == EffectType.SKILL_TREE_POINTS) {
                continue;
            }
            modifiers.merge(effect.type(), effect.amount(), Integer::sum);
        }
        modifierVersion++;
        setDirty();
    }

    int modifier(EffectType type) {
        return modifiers.getOrDefault(type, 0);
    }

    boolean hasRule(SpecialRule rule) {
        return rule != null && rule != SpecialRule.NONE && (activeRuleMask & ruleBit(rule)) != 0L;
    }

    Set<SpecialRule> activeRulesView() {
        return activeRulesView;
    }

    void activateRule(SpecialRule rule) {
        if (rule != null && rule != SpecialRule.NONE && activeRules.add(rule)) {
            activeRuleMask |= ruleBit(rule);
            modifierVersion++;
            setDirty();
        }
    }

    void deactivateRule(SpecialRule rule) {
        if (rule != null && rule != SpecialRule.NONE && activeRules.remove(rule)) {
            activeRuleMask &= ~ruleBit(rule);
            modifierVersion++;
            setDirty();
        }
    }

    void clearRules() {
        if (!activeRules.isEmpty() || activeRuleMask != 0L) {
            activeRules.clear();
            activeRuleMask = 0L;
        }
    }

    void validateRuleMask() {
        long savedRuleMask = computeRuleMask();
        if (activeRuleMask != savedRuleMask) activeRuleMask = savedRuleMask;
    }

    private void rebuildRuleMask() {
        activeRuleMask = computeRuleMask();
    }

    private long computeRuleMask() {
        long mask = 0L;
        for (SpecialRule rule : activeRules) mask |= ruleBit(rule);
        return mask;
    }

    private static long ruleBit(SpecialRule rule) {
        return 1L << rule.ordinal();
    }

    void addModifier(EffectType type, int amount) {
        if (amount != 0) {
            modifiers.merge(type, amount, Integer::sum);
            modifierVersion++;
            setDirty();
        }
    }

    private static void saveStringList(CompoundTag tag, String key, List<String> values) {
        ListTag list = new ListTag();
        for (String value : values) {
            CompoundTag item = new CompoundTag();
            item.putString("value", value);
            list.add(item);
        }
        tag.put(key, list);
    }

    private static void loadStringList(CompoundTag tag, String key, List<String> output) {
        ListTag list = tag.getList(key, 10);
        for (int i = 0; i < list.size(); i++) {
            output.add(list.getCompound(i).getString("value"));
        }
    }
}
