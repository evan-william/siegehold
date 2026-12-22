package com.rabpitz.classprogression.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class GearboxLoadouts {
    private static final String CUSTOM_PREFIX = "pve_equipment/";
    private static final java.util.Set<String> EXCLUDED_MAGE_BOX_SPELLS = java.util.Set.of(
            "traveloptics:lava_bomb", "traveloptics:gyro_slash", "traveloptics:extinction",
            "traveloptics:call_forth_the_dead_king", "irons_spellbooks:touch_dig",
            "cataclysm_spellbooks:meteor_spew");
    private static final int[] TOTEMS_BY_TIER = {1, 2, 2, 3, 4, 5};
    private static final Map<String, String> MAGE_ARMOR = Map.ofEntries(
            Map.entry("fire", "irons_spellbooks:pyromancer"),
            Map.entry("ice", "irons_spellbooks:cryomancer"),
            Map.entry("lightning", "irons_spellbooks:electromancer"),
            Map.entry("nature", "irons_spellbooks:plagued"),
            Map.entry("blood", "irons_spellbooks:cultist"),
            Map.entry("holy", "irons_spellbooks:priest"),
            Map.entry("ender", "irons_spellbooks:shadowwalker"),
            Map.entry("evocation", "irons_spellbooks:archevoker"),
            Map.entry("aqua", "somakespells:aquamancer"),
            Map.entry("abyssal", "cataclysm_spellbooks:abyssal_warlock"),
            Map.entry("eldritch", "somakespells:abyssium"),
            Map.entry("technomancy", "somakespells:ceranium")
    );
    private static final Map<String, List<String>> LEGACY = load("gearbox_loadouts.json",
            new TypeToken<Map<String, List<String>>>() {});
    private static final Map<String, List<SpellPreview>> LEGACY_SPELL_PREVIEW = load("legacy_spell_preview.json",
            new TypeToken<Map<String, List<SpellPreview>>>() {});
    private static final Map<String, Map<String, List<Blueprint>>> BLUEPRINTS = load("equipment_blueprints.json",
            new TypeToken<Map<String, Map<String, List<Blueprint>>>>() {});
    private static final Map<String, List<String>> ENDGAME_SPELLS = load("endgame_spells.json",
            new TypeToken<Map<String, List<String>>>() {});
    private static final Map<String, Map<String, List<String>>> MAGE_SPELL_PROFILES = load("mage_spell_profiles.json",
            new TypeToken<Map<String, Map<String, List<String>>>>() {});

    public static final String ARMOR_RANK_TAG = "PveGearboxArmorRank";
    public static final String ARMOR_FLOOR_TAG = "PveGearboxArmorFloor";
    public static final String TOUGHNESS_FLOOR_TAG = "PveGearboxToughnessFloor";

    private record Blueprint(String name, List<String> items) {}
    public record SpellPreview(String id, int level) {}

    private GearboxLoadouts() {}

    private static <T> T load(String name, TypeToken<T> type) {
        var resource = Objects.requireNonNull(GearboxLoadouts.class.getResourceAsStream(
                "/assets/classprogression/class_progression/" + name));
        try (var reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, type);
        } catch (java.io.IOException error) {
            throw new IllegalStateException("Cannot read gearbox catalog " + name, error);
        }
    }

    public static List<ClassEntry> offers(String path, String tier, String base, String affinity) {
        var entries = new ArrayList<ClassEntry>();
        for (ClassEntry original : ClassDataLoader.filter(path, tier)) {
            var rule = SubclassCatalog.box(original.id);
            if (rule != null && (rule.base().isBlank() || rule.base().equals(base))) entries.add(original);
        }
        boolean mage = "mage".equals(path);
        if (mage && SubclassCatalog.MageAffinity.find(affinity) == null) return entries;
        boolean advanced = SubclassCatalog.TIERS.indexOf(tier) >= 2;
        var owners = advanced ? SubclassCatalog.specializations(path, base, affinity).keySet() : java.util.Set.of(base);
        for (String owner : owners) {
            var options = BLUEPRINTS.getOrDefault(owner, Map.of()).getOrDefault(tier, List.of());
            for (int i = 0; i < options.size(); i++) {
                var option = options.get(i);
                String id = CUSTOM_PREFIX + owner + "/" + i + "/" + affinity;
                String label = mage ? SubclassCatalog.MageAffinity.find(affinity).title + " " + option.name() : option.name();
                entries.add(entry(id, label, path, tier, advanced ? owner : ""));
            }
        }
        return entries;
    }

    private static ClassEntry entry(String id, String name, String path, String tier, String specialty) {
        ClassEntry entry = new ClassEntry();
        entry.id = id;
        entry.name = name;
        entry.path = path;
        entry.tier = tier;
        entry.specialty = specialty;
        return entry;
    }

    public static String requiredSpecialty(ClassEntry entry) {
        if (entry.specialty != null) return entry.specialty;
        var rule = SubclassCatalog.box(entry.id);
        return rule == null ? "" : rule.special();
    }

    public static boolean matchesAffinity(ClassEntry entry, String affinity) {
        if (!"mage".equals(entry.path)) return true;
        if (SubclassCatalog.MageAffinity.find(affinity) == null) return false;
        if (custom(entry)) return entry.id.endsWith("/" + affinity);
        return !LEGACY.getOrDefault(entry.id, List.of()).isEmpty()
                && LEGACY.get(entry.id).stream().allMatch(id -> {
                    AbstractSpell spell = SpellRegistry.getSpell(id);
                    return spell != null && id.equals(spell.getSpellId()) && school(spell).equals(affinity);
                });
    }

    public static boolean available(ClassEntry entry, String affinity) {
        return !custom(entry) || !"mage".equals(entry.path) || !mageSpells(entry, affinity).isEmpty();
    }

    private static boolean custom(ClassEntry entry) {
        return entry.id.startsWith(CUSTOM_PREFIX);
    }

    private static String school(AbstractSpell spell) {
        return spell == null || spell.getSchoolType() == null ? "" : spell.getSchoolType().getId().getPath();
    }

    private static String[] address(ClassEntry entry) {
        return entry.id.split("/", -1);
    }

    public static String claimedName(String id, String tier) {
        if (id.startsWith("pve_loadout_") && id.contains("/")) {
            String original = id.substring(id.indexOf('/') + 1);
            return ClassDataLoader.get().classes.stream()
                    .filter(entry -> entry.id.equals(original)).map(entry -> entry.name)
                    .findFirst().orElse(original);
        }
        if (!id.startsWith(CUSTOM_PREFIX)) return id;
        String[] parts = id.split("/", -1);
        if (parts.length != 4) return id;
        try {
            return BLUEPRINTS.getOrDefault(parts[1], Map.of()).getOrDefault(tier, List.of())
                    .get(Integer.parseInt(parts[2])).name();
        } catch (IndexOutOfBoundsException | NumberFormatException invalid) {
            return id;
        }
    }

    public static List<String> items(ClassEntry entry) {
        if (!custom(entry)) return SubclassCatalog.box(entry.id).items();
        String[] parts = address(entry);
        Blueprint blueprint = BLUEPRINTS.get(parts[1]).get(entry.tier).get(Integer.parseInt(parts[2]));
        int tier = SubclassCatalog.TIERS.indexOf(entry.tier);
        var items = new ArrayList<String>();
        boolean mage = "mage".equals(entry.path);
        if (mage) items.add(mageBook(tier, parts[3], parts[1]));
        for (String id : blueprint.items()) {
            if (mage && id.startsWith("@affinity_")) {
                String armor = tier >= 5 && parts[3].equals("fire")
                        ? "ice_and_fire_spellbooks:fire_dragon_priest" : MAGE_ARMOR.get(parts[3]);
                items.add(armor + id.substring("@affinity".length()));
            }
            else items.add(id);
        }
        items.add("minecraft:cooked_beef");
        if (tier >= 2 && !requiredSpecialty(entry).equals("creature_lich")) items.add("minecraft:golden_apple");
        items.add("minecraft:totem_of_undying");
        return items;
    }

    public static int totemCount(ClassEntry entry) {
        int rank = SubclassCatalog.TIERS.indexOf(entry.tier);
        return custom(entry) && rank >= 0 ? TOTEMS_BY_TIER[rank] : 0;
    }

    private static String mageBook(int tier, String affinity, String owner) {
        if (tier >= 3) {
            String themed = switch (affinity) {
                case "fire" -> tier == 3 ? "irons_spellbooks:blaze_spell_book"
                        : tier == 4 ? "cataclysm_spellbooks:ignis_spell_book" : "somakespells:burning_magma_spell_book";
                case "ice" -> tier == 3 ? "irons_spellbooks:ice_spell_book" : "somakespells:frostvein_codex_spell_book";
                case "lightning" -> tier == 3 ? "somakespells:storm_scriptures_spell_book" : "somakespells:stormcaller_lexicon_spell_book";
                case "nature" -> tier == 3 ? "irons_spellbooks:druidic_spell_book" : "somakespells:verdant_testament_spell_book";
                case "blood" -> owner.equals("necromancer") ? "irons_spellbooks:necronomicon_spell_book"
                        : tier == 3 ? "irons_spellbooks:rotten_spell_book" : "somakespells:sanguine_testament_spell_book";
                case "holy" -> tier == 3 ? "irons_spellbooks:villager_spell_book" : "somakespells:dawnlit_gospel_spell_book";
                case "ender" -> tier == 3 ? "irons_spellbooks:illusioner_spell_book" : "somakespells:voidbound_codex_spell_book";
                case "evocation" -> tier == 3 ? "irons_spellbooks:evoker_spell_book" : "somakespells:invoker_canon_spell_book";
                case "aqua" -> tier == 3 ? "somakespells:aquamancer_spell_book" : "somakespells:tidebound_spell_book";
                case "abyssal" -> "cataclysm_spellbooks:abyss_spell_book";
                case "eldritch" -> tier == 3 ? "cataclysm_spellbooks:codex_of_malice_spell_book" : "somakespells:starless_grimoire_spell_book";
                case "technomancy" -> "somakespells:axiomatic_codex_spell_book";
                default -> "";
            };
            if (!themed.isBlank() && !item(themed, 1).isEmpty()) return themed;
        }
        return "irons_spellbooks:" + switch (tier) {
            case 0 -> "copper_spell_book";
            case 1 -> "iron_spell_book";
            case 2, 3 -> "diamond_spell_book";
            default -> "netherite_spell_book";
        };
    }

    private static List<AbstractSpell> mageSpells(ClassEntry entry, String affinity) {
        int tier = SubclassCatalog.TIERS.indexOf(entry.tier);
        var pool = SpellRegistry.getEnabledSpells().stream()
                .filter(spell -> affinity.equals(school(spell)) && spell.isEnabled() && spell.getMaxLevel() > 0)
                .filter(spell -> !spell.getSpellId().contains("debug") && !spell.getSpellId().contains("test"))
                .sorted(Comparator.comparing(AbstractSpell::getSpellId)).toList();
        if (pool.isEmpty()) return List.of();
        int count = Math.min(pool.size(), tier == 0 ? 2 : tier <= 2 ? 3 : tier <= 4 ? 4 : 5);
        var spells = new ArrayList<AbstractSpell>(count);
        if ("mage".equals(entry.path)) return distinctMageSpells(entry, affinity, tier, count, pool);
        if (tier >= 4) {
            List<String> preferred = ENDGAME_SPELLS.getOrDefault(affinity, List.of());
            int loadout = Integer.parseInt(address(entry)[2]);
            // Different weapons in the same affinity get different priority spells. SS retains the S picks.
            for (int i = 0; i < preferred.size() && spells.size() < count; i++) {
                String id = preferred.get((loadout + i) % preferred.size());
                pool.stream().filter(spell -> spell.getSpellId().equals(id)).findFirst().ifPresent(spells::add);
            }
            var fallback = pool.stream().sorted(Comparator.comparingInt(AbstractSpell::getMinRarity).reversed()
                    .thenComparing(AbstractSpell::getSpellId)).toList();
            for (AbstractSpell spell : fallback) {
                if (spells.size() >= count) break;
                if (!spells.contains(spell)) spells.add(spell);
            }
            return spells;
        }
        int start = Math.floorMod(Integer.parseInt(address(entry)[2]) * count + tier
                + requiredSpecialty(entry).hashCode(), pool.size());
        for (int i = 0; i < count; i++) spells.add(pool.get((start + i) % pool.size()));
        return spells;
    }

    private static List<AbstractSpell> distinctMageSpells(ClassEntry entry, String affinity, int tier,
                                                          int count, List<AbstractSpell> pool) {
        String[] address = address(entry);
        String owner = address[1];
        int loadout = Integer.parseInt(address[2]);
        int options = BLUEPRINTS.get(owner).get(entry.tier).size();
        String style = owner.equals("necromancer") ? "necromancer"
                : owner.equals("spellblade") || owner.equals(SubclassCatalog.MAGE_BLADE)
                || owner.equals("battlemage") ? "blade" : "caster";
        var profiles = MAGE_SPELL_PROFILES.getOrDefault(affinity, Map.of());
        var preferred = profiles.getOrDefault(style, profiles.getOrDefault("caster", List.of()));
        var rarity = Comparator.comparingInt(AbstractSpell::getMinRarity);
        var ranked = pool.stream().filter(spell -> !EXCLUDED_MAGE_BOX_SPELLS.contains(spell.getSpellId())).sorted((tier < 4 ? rarity : rarity.reversed())
                .thenComparing(AbstractSpell::getSpellId)).toList();
        if (ranked.isEmpty()) return List.of();
        count = Math.min(count, ranked.size());
        int minimum = ranked.stream().mapToInt(AbstractSpell::getMinRarity).min().orElse(0);
        int rarityCap = minimum + tier + 1;
        var byId = new java.util.HashMap<String, AbstractSpell>();
        for (var spell : ranked) byId.put(spell.getSpellId(), spell);

        var core = new java.util.LinkedHashSet<AbstractSpell>();
        for (int i = 0; i < preferred.size(); i++) {
            String id = preferred.get(tier < 4 ? i : preferred.size() - 1 - i);
            var spell = byId.get(id);
            if (spell != null && (tier >= 4 || spell.getMinRarity() <= rarityCap)) core.add(spell);
        }
        if (tier >= 4) for (String id : ENDGAME_SPELLS.getOrDefault(affinity, List.of())) {
            if (core.size() < count + options && byId.containsKey(id)) core.add(byId.get(id));
        }

        var eligible = new java.util.LinkedHashSet<>(core);
        for (var spell : ranked) {
            if (eligible.size() >= options + count && core.size() >= options + count) break;
            if (tier >= 4 || spell.getMinRarity() <= rarityCap || eligible.size() < Math.max(count, options))
                eligible.add(spell);
        }
        var ordered = new ArrayList<>(eligible);
        if (options <= 1 || ordered.size() <= 1) return List.copyOf(ordered.subList(0, Math.min(count, ordered.size())));

        // Reserve one signature pick per box. Shared staples can only use the remaining candidates.
        var signatures = new ArrayList<AbstractSpell>();
        if (!core.isEmpty()) signatures.add(core.iterator().next());
        var alternatives = ordered.stream().filter(core::contains).filter(spell -> !signatures.contains(spell)).toList();
        int offset = tier == 0 ? 0 : Math.floorMod(tier * 3 + owner.hashCode(), Math.max(1, alternatives.size()));
        for (int i = 0; i < alternatives.size() && signatures.size() < options; i++)
            signatures.add(alternatives.get((offset + i) % alternatives.size()));
        for (var spell : ordered) {
            if (signatures.size() == options) break;
            if (!signatures.contains(spell)) signatures.add(spell);
        }

        if (ordered.size() < options + count - 1) {
            // Small schools can still offer different sets by rotating the subset.
            int slots = Math.min(count, ordered.size() - 1);
            if (options <= ordered.size()) {
                var result = new ArrayList<AbstractSpell>(slots);
                for (int i = 0; i < slots; i++) result.add(ordered.get((loadout + i) % ordered.size()));
                return result;
            }
            // There are at most five blueprints. For small pools, enumerate the few possible sets.
            var combinations = new ArrayList<List<AbstractSpell>>();
            var candidateSets = new ArrayList<List<AbstractSpell>>();
            while (slots > 0 && combinations.size() < options) {
                candidateSets.clear();
                collectSpellSets(ordered, slots--, 0, options, new ArrayList<>(), candidateSets);
                if (candidateSets.size() > combinations.size()) combinations = new ArrayList<>(candidateSets);
            }
            return combinations.get(loadout % combinations.size());
        }

        var result = new ArrayList<AbstractSpell>(count);
        result.add(signatures.get(loadout));
        var shared = ordered.stream().filter(spell -> !signatures.contains(spell)).toList();
        var stylePicks = shared.stream().filter(core::contains).toList();
        if (count > 1 && !stylePicks.isEmpty()) result.add(stylePicks.get(loadout % stylePicks.size()));
        int window = Math.min(shared.size(), Math.max(count - 1, stylePicks.size()) + options - 1);
        for (int i = 0; i < window && result.size() < count; i++) {
            var spell = shared.get((2 * loadout + i) % window);
            if (!result.contains(spell)) result.add(spell);
        }
        return result;
    }

    private static void collectSpellSets(List<AbstractSpell> pool, int slots, int start, int limit,
                                         List<AbstractSpell> selected, List<List<AbstractSpell>> results) {
        if (results.size() >= limit) return;
        if (slots == 0) {
            results.add(List.copyOf(selected));
            return;
        }
        for (int i = start; i <= pool.size() - slots && results.size() < limit; i++) {
            selected.add(pool.get(i));
            collectSpellSets(pool, slots - 1, i + 1, limit, selected, results);
            selected.remove(selected.size() - 1);
        }
    }

    private static int gearboxSpellLevel(AbstractSpell spell, int tier) {
        return Math.min(tier == 5 ? 7 : tier + 1, spell.getMaxLevel());
    }

    public static List<SpellPreview> spellPreview(ClassEntry entry, String affinity) {
        if (!custom(entry)) {
            var preview = new java.util.LinkedHashSet<>(LEGACY_SPELL_PREVIEW.getOrDefault(entry.id, List.of()));
            if (!preview.isEmpty()) return List.copyOf(preview);
            var rule = SubclassCatalog.box(entry.id);
            if (rule != null) for (String id : rule.items()) addStackSpells(item(id, 1), preview);
            return List.copyOf(preview);
        }
        var box = build(entry, affinity);
        var contents = box.getTagElement("BlockEntityTag");
        if (contents == null) return List.of();
        var previews = new java.util.LinkedHashSet<SpellPreview>();
        var stacks = contents.getList("Items", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < stacks.size(); i++) addStackSpells(ItemStack.of(stacks.getCompound(i)), previews);
        return List.copyOf(previews);
    }

    private static void addStackSpells(ItemStack stack, java.util.Set<SpellPreview> preview) {
        if (stack.isEmpty()) return;
        var container = ISpellContainer.get(stack);
        if (container == null) return;
        for (var spell : container.getActiveSpells())
            preview.add(new SpellPreview(spell.getSpell().getSpellId(), spell.getLevel()));
    }

    public static List<String> spellIds(ClassEntry entry, String affinity) {
        if (custom(entry) && "mage".equals(entry.path)) {
            return mageSpells(entry, affinity).stream().map(AbstractSpell::getSpellId).toList();
        }
        if (custom(entry) && "creature".equals(entry.path) && items(entry).stream().anyMatch(id -> id.endsWith("_spell_book"))) {
            return creatureSpells(entry).stream().map(AbstractSpell::getSpellId).toList();
        }
        return LEGACY.getOrDefault(entry.id, List.of());
    }

    private static String creatureSchool(ClassEntry entry) {
        return switch (address(entry)[1]) {
            case "creature_angel", "creature_archangel" -> "holy";
            case "creature_demon", "creature_demon_lord" -> "fire";
            case "creature_lich" -> entry.name.startsWith("Grave Ledger") ? "abyssal"
                    : entry.name.startsWith("Frostbound Reliquary") ? "ice" : "blood";
            default -> "blood";
        };
    }

    private static List<AbstractSpell> creatureSpells(ClassEntry entry) {
        if (!entry.tier.equals("D") && !entry.tier.equals("C"))
            return mageSpells(entry, creatureSchool(entry));
        boolean starter=entry.tier.equals("D");
        List<String> simpleSpells = switch(address(entry)[1]){
            case "creature_angel" -> starter?List.of("wisp"):List.of("wisp","heal");
            case "creature_demon" -> starter?List.of("firebolt"):List.of("firebolt","flaming_barrage");
            default -> starter?List.of("blood_needles"):List.of("blood_needles","blood_step");
        };
        return simpleSpells.stream().map(id -> "irons_spellbooks:" + id).map(id -> {
                    AbstractSpell spell = SpellRegistry.getSpell(id);
                    return spell != null && spell.isEnabled() && id.equals(spell.getSpellId()) ? spell : null;
                }).filter(java.util.Objects::nonNull)
                .toList();
    }

    public static ItemStack build(ClassEntry entry, String affinity) {
        int tier = SubclassCatalog.TIERS.indexOf(entry.tier);
        List<String> ids = items(entry);
        var stacks = new ArrayList<ItemStack>(ids.size());
        boolean mage = "mage".equals(entry.path);
        if (mage) {
            List<AbstractSpell> spells = mageSpells(entry, affinity);
            if (spells.isEmpty()) return ItemStack.EMPTY;
            ItemStack book = item(ids.get(0), 1);
            if (book.isEmpty()) return ItemStack.EMPTY;
            var container = ISpellContainer.create(spells.size(), true, true);
            for (AbstractSpell spell : spells) {
                int level = gearboxSpellLevel(spell, tier);
                if (!container.addSpell(spell, level, true, book)) return ItemStack.EMPTY;
            }
            container.save(book);
            stacks.add(book);
        }
        for (String id : ids.subList(mage ? 1 : 0, ids.size())) {
            int count = switch (id) {
                case "minecraft:arrow", "spartanweaponry:bolt", "iceandfire:dragonbone_arrow" -> 48;
                case "minecraft:spectral_arrow", "minecraft:cooked_beef" -> 16;
                case "minecraft:cobweb", "minecraft:ender_pearl" -> tier >= 4 ? 8 : 4;
                case "minecraft:golden_apple" -> tier >= 4 ? 4 : 2;
                case "minecraft:enchanted_golden_apple" -> 2;
                default -> 1;
            };
            if (id.equals("minecraft:totem_of_undying")) {
                for (int i = 0; i < totemCount(entry); i++) stacks.add(new ItemStack(Items.TOTEM_OF_UNDYING));
            } else {
                ItemStack stack = item(id, count);
                if ("creature".equals(entry.path) && custom(entry) && !stack.isEmpty() && id.endsWith("_spell_book")) {
                    var spells = creatureSpells(entry);
                    if (spells.isEmpty()) return ItemStack.EMPTY;
                    var container = ISpellContainer.create(spells.size(), true, true);
                    for (AbstractSpell spell : spells)
                        if (!container.addSpell(spell, gearboxSpellLevel(spell, tier), true, stack))
                            return ItemStack.EMPTY;
                    container.save(stack);
                }
                improveEquipment(stack, tier);
                inheritArmorFloor(entry, stack, tier);
                stacks.add(stack);
            }
        }
        if (stacks.size() > 27 || stacks.stream().anyMatch(ItemStack::isEmpty)) return ItemStack.EMPTY;
        ListTag items = new ListTag();
        for (ItemStack stack : stacks) {
            CompoundTag tag = stack.save(new CompoundTag());
            tag.putByte("Slot", (byte) items.size());
            items.add(tag);
        }
        ItemStack box = new ItemStack(switch (entry.path) {
            case "warrior" -> Items.RED_SHULKER_BOX;
            case "archer" -> Items.GREEN_SHULKER_BOX;
            case "mage" -> Items.PURPLE_SHULKER_BOX;
            case "creature" -> Items.CYAN_SHULKER_BOX;
            default -> Items.BLACK_SHULKER_BOX;
        });
        box.setHoverName(Component.literal(entry.name + " Gearbox"));
        box.getOrCreateTagElement("BlockEntityTag").put("Items", items);
        return box;
    }

    static void improveEquipment(ItemStack stack, int rank) {
        if (rank >= 4 && stack.getItem() instanceof ArmorItem)
            stack.getOrCreateTag().putByte(ARMOR_RANK_TAG, (byte) rank);
        if (rank == 0 || !stack.isDamageableItem()) return;
        stack.enchant(Enchantments.UNBREAKING, Math.min(rank, 3));
        if (rank < 2) return;
        for (Enchantment combat : List.of(Enchantments.ALL_DAMAGE_PROTECTION, Enchantments.POWER_ARROWS,
                Enchantments.QUICK_CHARGE, Enchantments.SHARPNESS)) {
            if (!combat.canEnchant(stack)) continue;
            stack.enchant(combat, Math.min(rank - 1, combat.getMaxLevel()));
            break;
        }
    }

    public static ClassEntry previousBlueprint(ClassEntry entry) {
        if(!custom(entry))return null;
        int rank=SubclassCatalog.TIERS.indexOf(entry.tier);
        if(rank<4)return null;
        var address=address(entry);
        String tier=SubclassCatalog.TIERS.get(rank-1);
        var boxes=BLUEPRINTS.get(address[1]).getOrDefault(tier,List.of());
        int index=Integer.parseInt(address[2]);
        if(index>=boxes.size())return null;
        return entry(entry.id,boxes.get(index).name(),entry.path,tier,entry.specialty);
    }

    private static void inheritArmorFloor(ClassEntry entry,ItemStack stack,int rank) {
        if(rank<4||!(stack.getItem() instanceof ArmorItem armor))return;
        ClassEntry previous=previousBlueprint(entry);
        if(previous==null)return;
        EquipmentSlot slot=armor.getEquipmentSlot();
        double defense=0,toughness=0;
        boolean found=false;
        for(String id:items(previous)){
            ItemStack piece=item(id,1);
            if(!(piece.getItem() instanceof ArmorItem old)||old.getEquipmentSlot()!=slot)continue;
            improveEquipment(piece,rank-1);
            inheritArmorFloor(previous,piece,rank-1);
            defense=Math.max(defense,armorAddition(piece,slot,Attributes.ARMOR));
            toughness=Math.max(toughness,armorAddition(piece,slot,Attributes.ARMOR_TOUGHNESS));
            found=true;
        }
        if(found){
            stack.getOrCreateTag().putDouble(ARMOR_FLOOR_TAG,defense+1);
            stack.getOrCreateTag().putDouble(TOUGHNESS_FLOOR_TAG,toughness+1);
        }
    }

    public static double armorAddition(ItemStack stack,EquipmentSlot slot,Attribute attribute){
        return stack.getAttributeModifiers(slot).get(attribute).stream()
                .filter(modifier->modifier.getOperation()==AttributeModifier.Operation.ADDITION)
                .mapToDouble(AttributeModifier::getAmount).sum();
    }

    private static ItemStack item(String id, int count) {
        var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return item == null ? ItemStack.EMPTY : new ItemStack(item, count);
    }
}
