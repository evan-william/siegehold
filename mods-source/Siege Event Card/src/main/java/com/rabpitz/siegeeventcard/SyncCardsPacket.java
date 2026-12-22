package com.rabpitz.siegeeventcard;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public record SyncCardsPacket(boolean active, int wave, UUID draftId, List<EventCard> cards, int[] counts, String myVote, List<String> voteLines, List<String> history, List<String> modifierLines, List<String> statusLines, String notice) {
    public static SyncCardsPacket from(CardSavedData data, String playerName, String notice) {
        UUID draftId = data.draftId();
        List<EventCard> cards = data.draftCards();
        int[] counts = new int[] {0, 0, 0, 0};
        ArrayList<String> voteLines = new ArrayList<>();
        String myVote = "";
        for (Map.Entry<String, Integer> entry : data.votes.entrySet()) {
            int index = entry.getValue();
            if (index >= 0 && index < counts.length) {
                counts[index]++;
            }
            String cardName = index >= 0 && index < cards.size() ? cards.get(index).name() : "?";
            voteLines.add(entry.getKey() + " -> " + cardName);
            if (entry.getKey().equals(playerName)) {
                myVote = cardName;
            }
        }
        return new SyncCardsPacket(data.draftActive, data.draftWave, draftId, cards, counts, myVote, voteLines, List.copyOf(data.history), modifierLines(data), statusLines(data), notice == null ? "" : notice);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(active);
        buf.writeInt(wave);
        buf.writeUUID(draftId);
        buf.writeInt(cards.size());
        for (EventCard card : cards) {
            card.encode(buf);
        }
        buf.writeInt(counts.length);
        for (int count : counts) {
            buf.writeInt(count);
        }
        buf.writeUtf(myVote);
        writeStrings(buf, voteLines);
        writeStrings(buf, history);
        writeStrings(buf, modifierLines);
        writeStrings(buf, statusLines);
        buf.writeUtf(notice);
    }

    public static SyncCardsPacket decode(FriendlyByteBuf buf) {
        boolean active = buf.readBoolean();
        int wave = buf.readInt();
        UUID draftId = buf.readUUID();
        int cardCount = buf.readInt();
        ArrayList<EventCard> cards = new ArrayList<>();
        for (int i = 0; i < cardCount; i++) {
            cards.add(EventCard.decode(buf));
        }
        int countLength = buf.readInt();
        int[] counts = new int[Math.max(0, countLength)];
        for (int i = 0; i < counts.length; i++) {
            counts[i] = buf.readInt();
        }
        String myVote = buf.readUtf();
        List<String> voteLines = readStrings(buf);
        List<String> history = readStrings(buf);
        List<String> modifierLines = readStrings(buf);
        List<String> statusLines = readStrings(buf);
        String notice = buf.readUtf();
        return new SyncCardsPacket(active, wave, draftId, cards, counts, myVote, voteLines, history, modifierLines, statusLines, notice);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> CardClient.receive(this));
        ctx.get().setPacketHandled(true);
    }

    private static void writeStrings(FriendlyByteBuf buf, List<String> values) {
        buf.writeInt(values.size());
        for (String value : values) {
            buf.writeUtf(value);
        }
    }

    private static List<String> readStrings(FriendlyByteBuf buf) {
        int count = buf.readInt();
        ArrayList<String> values = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            values.add(buf.readUtf());
        }
        return values;
    }

    private static List<String> modifierLines(CardSavedData data) {
        ArrayList<String> lines = new ArrayList<>();
        for (SpecialRule rule : data.activeRulesView()) {
            lines.add("[Special Rule] " + rule.name().replace('_', ' ') + ": " + rule.description());
        }
        lines.addAll(statusLines(data));
        for (Map.Entry<String, Integer> entry : data.adaptiveDamage.entrySet()) {
            int resistance = Math.min(60, entry.getValue() / 200);
            if (resistance > 0) lines.add("[Adaptive Carapace] " + entry.getKey() + " resistance +" + resistance + "%");
        }
        for (Map.Entry<EffectType, Integer> entry : data.modifiers.entrySet()) {
            if (entry.getValue() == 0) {
                continue;
            }
            String prefix = entry.getKey().name().startsWith("ENEMY_")
                    || entry.getKey() == EffectType.COMMANDER_DAMAGE_PERCENT
                    || entry.getKey() == EffectType.COMMANDER_HEALTH_PERCENT
                    || entry.getKey() == EffectType.WAVE_CAP_FLAT
                    || entry.getKey() == EffectType.NEXT_WAVE_ELITE_FLAT
                    ? "[Wave Card Enemy] "
                    : entry.getKey().name().startsWith("RECRUIT_")
                    ? "[Wave Card Recruit] "
                    : entry.getKey() == EffectType.SKILL_TREE_POINTS || entry.getKey() == EffectType.REWARD_EMERALD_PERCENT
                    ? "[Wave Card Reward] "
                    : "[Wave Card Buff] ";
            lines.add(prefix + new CardEffect(entry.getKey(), entry.getValue()).describe());
        }
        SiegeFaction alliance = SiegeFaction.byId(data.activeAlliance);
        if (alliance != null) {
            lines.add("[Alliance] " + alliance.displayName() + ": "
                    + ReputationRuntime.reputation(data, alliance) + " reputation");
        }
        for (SiegeFaction faction : SiegeFaction.values()) {
            int value = ReputationRuntime.reputation(data, faction);
            if (value != 0 || data.enragedFactions.contains(faction.id())) {
                lines.add("[Faction Reputation] " + faction.displayName() + " "
                        + value + (data.enragedFactions.contains(faction.id()) ? " [ENRAGED]" : ""));
            }
        }
        return lines;
    }

    private static List<String> statusLines(CardSavedData data) {
        ArrayList<String> lines = new ArrayList<>();
        if (data.hasRule(SpecialRule.ARCANE_WEATHER) && !data.weatherBoost.isBlank()) {
            lines.add("[Arcane Weather] " + data.weatherBoost + " +50% | " + data.weatherPenalty + " -35%");
        }
        if (data.hasRule(SpecialRule.ROTATING_CHAMPION) && !data.rotatingChampion.isBlank()) {
            lines.add("[Rotating Champion] " + data.rotatingChampionName + ": damage x3, enemy damage received x5");
        }
        if (data.championFailureStacks > 0) {
            lines.add("[Champion's Curse] Permanent failure stacks: " + data.championFailureStacks);
        }
        if (data.hasRule(SpecialRule.CHAMPIONS_BURDEN) && !data.burdenChampion.isBlank()) {
            lines.add("[Champion's Burden] " + data.burdenChampionName + " is marked and hunted");
        }
        if (data.jackpotWave > 0) {
            lines.add("[Jackpot Wave " + data.jackpotWave + "] Enemy HP/damage x8 | emerald reward x10");
        }
        if (data.hasRule(SpecialRule.SUDDEN_DEATH)) {
            lines.add("[Sudden Death] Activates at wave 50: no downtime, permanent Berserk enemies");
        }
        if (data.hasRule(SpecialRule.RULE_OF_THREE)) {
            lines.add("[Rule of Three] Every third enemy receives 1 of 30 mutations at tier I-III");
            lines.add("[Mutation Tiers] III begins at wave 25 and becomes increasingly likely at later waves");
        }
        if (data.hasRule(SpecialRule.INFLATION) && data.inflationStartWave > 0) {
            lines.add("[Inflation] Prices/rewards +5% each wave since wave " + data.inflationStartWave);
        }
        if (data.hasRule(SpecialRule.BLACK_SUN)) {
            if (data.blackSunPhase == 1) {
                lines.add("[Black Sun - Black Night] Enemy damage +60%, speed +35%, lifesteal +20%");
                lines.add("[Black Sun Elements] Ender/Blood/Eldritch/Abyssal +50%; Fire/Holy/Nature/Aqua -25%");
            } else if (data.blackSunPhase == 2) {
                lines.add("[Black Sun - White Sun] Enemy HP +80%, armor +50%, projectile +40%, magic resistance +35%");
                lines.add("[Black Sun Elements] Fire/Holy/Nature/Lightning +50%; Ender/Blood/Eldritch/Abyssal -25%");
            }
        }
        return lines;
    }
}
