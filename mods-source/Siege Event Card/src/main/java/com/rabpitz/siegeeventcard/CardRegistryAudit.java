package com.rabpitz.siegeeventcard;

import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class CardRegistryAudit {
    private CardRegistryAudit() {
    }

    public static void main(String[] args) {
        String summary = CardServer.auditSummary();
        if (!summary.endsWith("PASS.")) {
            throw new IllegalStateException(summary);
        }
        simulateDrafts();
        simulateSpecialExhaustion();
        System.out.println(summary);
        System.out.println("Draft simulation: PASS (5,000 deterministic four-card drafts across both decks). ");
    }

    private static void simulateDrafts() {
        int simulations = 0;
        int normalSlots = 0;
        int randomSpecials = 0;
        for (int wave = 1; wave <= 100; wave++) {
            for (int seed = 0; seed < 50; seed++) {
                List<EventCard> draft = CardRegistry.pickDraft(seed * 9182736451L, wave, List.of());
                if (draft.size() != 4) {
                    throw new IllegalStateException("Draft size " + draft.size() + " at wave " + wave + ", seed " + seed);
                }
                Set<String> ids = new HashSet<>();
                Set<String> domains = new HashSet<>();
                for (EventCard card : draft) {
                    if (!ids.add(card.id())) {
                        throw new IllegalStateException("Duplicate card in draft: " + card.id());
                    }
                    domains.add(card.deck() == CardDeck.SPECIAL ? "__special__" : domain(card.id()));
                    if (card.effects().isEmpty() || card.effects().stream().anyMatch(effect -> effect.amount() == 0)) {
                        throw new IllegalStateException("Invalid rolled effects: " + card.id());
                    }
                    if (card.deck() == CardDeck.SPECIAL
                            && card.effects().stream().filter(CardRegistryAudit::isPositiveDefenderReward).count() < 5) {
                        throw new IllegalStateException("Special law lacks its positive reward package: " + card.id());
                    }
                    if (card.deck() == CardDeck.NORMAL && ("Infernal".equals(card.rarity()) && wave < 24
                            || "Mythic".equals(card.rarity()) && wave < 12
                            || "Epic".equals(card.rarity()) && wave < 6)) {
                        throw new IllegalStateException("Locked rarity appeared at wave " + wave + ": " + card.name());
                    }
                }
                boolean specialMilestone = wave % 10 == 0;
                if (specialMilestone && draft.stream().anyMatch(card -> card.deck() != CardDeck.SPECIAL)) {
                    throw new IllegalStateException("Normal card appeared in special milestone at wave " + wave);
                }
                if (!specialMilestone && draft.stream().filter(card -> card.deck() == CardDeck.NORMAL).count() != domains.stream().filter(domain -> !"__special__".equals(domain)).count()) {
                    throw new IllegalStateException("Draft domains are not distinct at wave " + wave + ", seed " + seed);
                }
                if (!specialMilestone) {
                    normalSlots += draft.size();
                    randomSpecials += (int) draft.stream().filter(card -> card.deck() == CardDeck.SPECIAL).count();
                }
                simulations++;
            }
        }
        if (simulations != 5000) {
            throw new IllegalStateException("Unexpected simulation count: " + simulations);
        }
        double specialRate = randomSpecials / (double) Math.max(1, normalSlots);
        if (specialRate < 0.005D || specialRate > 0.015D) {
            throw new IllegalStateException("Random special rate outside 1% tolerance: " + specialRate);
        }
    }

    private static void simulateSpecialExhaustion() {
        ArrayList<String> selected = new ArrayList<>();
        for (int wave = 10; wave <= 100; wave += 10) {
            List<EventCard> draft = CardRegistry.pickDraft(0xBADC0FFEE0DDF00DL + wave, wave, selected);
            for (EventCard card : draft) {
                if (selected.contains(card.id())) {
                    throw new IllegalStateException("Selected special returned: " + card.id());
                }
            }
            if (!draft.isEmpty()) selected.add(draft.get(0).id());
        }
        ArrayList<String> allSpecials = new ArrayList<>();
        for (EventCard card : CardRegistry.all()) {
            if (card.deck() == CardDeck.SPECIAL) allSpecials.add(card.id());
        }
        if (!CardRegistry.pickDraft(42L, 100, allSpecials).isEmpty()) {
            throw new IllegalStateException("Exhausted special deck still produced cards");
        }
    }

    private static String domain(String id) {
        int split = id.indexOf('_');
        return split < 0 ? id : id.substring(0, split);
    }

    private static boolean isPositiveDefenderReward(CardEffect effect) {
        if (effect.amount() <= 0) return false;
        String type = effect.type().name();
        return type.startsWith("PLAYER_") || type.startsWith("RECRUIT_")
                || effect.type() == EffectType.REWARD_EMERALD_PERCENT
                || effect.type() == EffectType.SKILL_TREE_POINTS;
    }
}
