package com.rabpitz.siegeeventcard;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

public record EventCard(String id, String name, String rarity, String flavor, List<CardEffect> effects,
                        CardDeck deck, SpecialRule specialRule) {
    public EventCard(String id, String name, String rarity, String flavor, List<CardEffect> effects) {
        this(id, name, rarity, flavor, effects, CardDeck.NORMAL, SpecialRule.NONE);
    }

    public static EventCard special(String id, String name, String rarity, String flavor,
                                    SpecialRule rule, List<CardEffect> effects) {
        return new EventCard(id, name, rarity, flavor, effects, CardDeck.SPECIAL, rule);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(id);
        buf.writeUtf(name);
        buf.writeUtf(rarity);
        buf.writeUtf(flavor);
        buf.writeEnum(deck);
        buf.writeEnum(specialRule);
        buf.writeInt(effects.size());
        for (CardEffect effect : effects) {
            effect.encode(buf);
        }
    }

    public static EventCard decode(FriendlyByteBuf buf) {
        String id = buf.readUtf();
        String name = buf.readUtf();
        String rarity = buf.readUtf();
        String flavor = buf.readUtf();
        CardDeck deck = buf.readEnum(CardDeck.class);
        SpecialRule specialRule = buf.readEnum(SpecialRule.class);
        int count = buf.readInt();
        ArrayList<CardEffect> effects = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            effects.add(CardEffect.decode(buf));
        }
        return new EventCard(id, name, rarity, flavor, effects, deck, specialRule);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        tag.putString("name", name);
        tag.putString("rarity", rarity);
        tag.putString("flavor", flavor);
        tag.putString("deck", deck.name());
        tag.putString("specialRule", specialRule.name());
        ListTag list = new ListTag();
        for (CardEffect effect : effects) {
            list.add(effect.save());
        }
        tag.put("effects", list);
        return tag;
    }

    public static EventCard load(CompoundTag tag) {
        ArrayList<CardEffect> effects = new ArrayList<>();
        ListTag list = tag.getList("effects", 10);
        for (int i = 0; i < list.size(); i++) {
            CardEffect effect = CardEffect.load(list.getCompound(i));
            if (effect != null) {
                effects.add(effect);
            }
        }
        EventCard known = CardRegistry.byId(tag.getString("id"));
        if (known != null && effects.isEmpty()) {
            return known;
        }
        CardDeck deck = enumValue(CardDeck.class, tag.getString("deck"), CardDeck.NORMAL);
        SpecialRule rule = enumValue(SpecialRule.class, tag.getString("specialRule"), SpecialRule.NONE);
        return new EventCard(tag.getString("id"), tag.getString("name"), tag.getString("rarity"), tag.getString("flavor"), effects, deck, rule);
    }

    public List<String> effectLines() {
        ArrayList<String> lines = new ArrayList<>();
        if (deck == CardDeck.SPECIAL && specialRule != SpecialRule.NONE) {
            lines.add("SPECIAL: " + specialRule.description());
        }
        lines.addAll(effects.stream().map(CardEffect::describe).toList());
        return lines;
    }

    private static <T extends Enum<T>> T enumValue(Class<T> type, String value, T fallback) {
        try {
            return value == null || value.isBlank() ? fallback : Enum.valueOf(type, value);
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
