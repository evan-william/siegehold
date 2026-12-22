package com.rabpitz.classprogression.data;

import com.google.gson.Gson;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SubclassCatalog {
    public static final String REFIT = "pve_refit";
    public static final String MIGRATE = "pve_migrate";
    public static final String AFFINITY = "pve_affinity";
    public static final String MAGE_CASTER = "mage_elementalist";
    public static final String MAGE_BLADE = "mage_spellblade";
    public enum MageAffinity {
        FIRE("Fire", "pyrostorm", "spellblade"), ICE("Ice", "tidefrost", "spellblade"),
        LIGHTNING("Lightning", "pyrostorm", "spellblade"), NATURE("Nature", "wildspeaker", "spellblade"),
        BLOOD("Blood", "bloodmancer", "necromancer"), HOLY("Holy", "lightweaver", "spellblade"),
        ENDER("Ender", "voidcaller", "spellblade"), EVOCATION("Evocation", "invoker", "necromancer"),
        AQUA("Aqua", "tidefrost", "spellblade"), ABYSSAL("Abyssal", "necromancer", "abyss_warlock", "voidcaller"),
        ELDRITCH("Eldritch", "voidcaller", "abyss_warlock"), TECHNOMANCY("Technomancy", "machinist", "arc_artillerist");

        public final String id;
        public final String title;
        public final List<String> recommendations;

        MageAffinity(String title, String... recommendations) {
            this.id = name().toLowerCase(java.util.Locale.ROOT);
            this.title = title;
            this.recommendations = List.of(recommendations);
        }

        public static MageAffinity find(String id) {
            for (MageAffinity affinity : values()) if (affinity.id.equals(id)) return affinity;
            return null;
        }
    }
    public static final List<String> TIERS = List.of("D", "C", "B", "A", "S", "SS");
    private static final SubclassCatalog INSTANCE = load();
    private Map<String, Map<String, String>> bases;
    private Map<String, Map<String, Map<String, Specialization>>> specializations;
    private Map<String, Box> boxes;

    public record Specialization(String title, String ability, String description, String bonus) {}
    public record Box(String base, String special, List<String> items) {}

    private static SubclassCatalog load() {
        try (InputStream data = SubclassCatalog.class.getResourceAsStream("/assets/classprogression/class_progression/subclasses.json")) {
            if (data == null) throw new IllegalStateException("Missing Recruit PVE subclass catalog");
            return new Gson().fromJson(new InputStreamReader(data, StandardCharsets.UTF_8), SubclassCatalog.class);
        } catch (IOException error) {
            throw new IllegalStateException("Could not load Recruit PVE subclasses", error);
        }
    }

    public static Map<String, String> bases(String path) {
        return new LinkedHashMap<>(INSTANCE.bases.getOrDefault(path, Map.of()));
    }

    public static Map<String, String> startingBases(String path, String affinity) {
        MageAffinity school = MageAffinity.find(affinity);
        if (!"mage".equals(path) || school == null) return bases(path);
        var choices = new LinkedHashMap<String, String>();
        choices.put(MAGE_CASTER, displayAffinity(school) + " Elementalist");
        choices.put(MAGE_BLADE, displayAffinity(school) + " Spellblade");
        return choices;
    }

    private static String displayAffinity(MageAffinity school) {
        return school == MageAffinity.ICE ? "Frost" : school.title;
    }

    public static boolean elementalMageBase(String base) {
        return MAGE_CASTER.equals(base) || MAGE_BLADE.equals(base);
    }

    public static Map<String, Specialization> specializations(String path, String base, String affinity) {
        MageAffinity school = MageAffinity.find(affinity);
        if (!"mage".equals(path) || !elementalMageBase(base)) return specializations(path, base);
        var choices = new LinkedHashMap<String, Specialization>();
        if (school == null) return choices;
        boolean blade = MAGE_BLADE.equals(base);
        String legacyId = blade ? "spellblade" : casterKit(school);
        Specialization kit = findMageKit(legacyId);
        choices.put(legacyId, new Specialization(displayAffinity(school) + (blade ? " Weapon Master" : " Warlock"),
                kit.ability(), kit.description(), kit.bonus()));
        if (!blade && (school == MageAffinity.BLOOD || school == MageAffinity.ABYSSAL))
            choices.put("necromancer", findMageKit("necromancer"));
        return choices;
    }

    private static String casterKit(MageAffinity school) {
        return switch (school) {
            case FIRE, LIGHTNING -> "pyrostorm";
            case ICE, AQUA -> "tidefrost";
            case NATURE -> "wildspeaker";
            case BLOOD -> "bloodmancer";
            case HOLY -> "lightweaver";
            case ENDER, ELDRITCH -> "voidcaller";
            case EVOCATION -> "invoker";
            case ABYSSAL -> "abyss_warlock";
            case TECHNOMANCY -> "arc_artillerist";
        };
    }

    private static Specialization findMageKit(String id) {
        for (var branch : INSTANCE.specializations.get("mage").values()) {
            if (branch.containsKey(id)) return branch.get(id);
        }
        throw new IllegalStateException("Missing mage combat kit " + id);
    }

    public static Specialization specialization(String path, String base, String id, String affinity) {
        if (!"mage".equals(path) || !elementalMageBase(base)) return specialization(path, base, id);
        return specializations(path, base, affinity).get(id);
    }

    public static String activeTitle(String path, String base, String special, String affinity) {
        if (!"mage".equals(path) || !elementalMageBase(base)) return activeTitle(path, base, special);
        Specialization spec = specialization(path, base, special, affinity);
        return spec == null ? startingBases(path, affinity).getOrDefault(base, "") : spec.title();
    }

    public static Map<String, Specialization> specializations(String path, String base) {
        return new LinkedHashMap<>(INSTANCE.specializations.getOrDefault(path, Map.of()).getOrDefault(base, Map.of()));
    }

    public static Specialization specialization(String path, String base, String id) {
        return INSTANCE.specializations.getOrDefault(path, Map.of()).getOrDefault(base, Map.of()).get(id);
    }

    public static Box box(String id) {
        return INSTANCE.boxes.get(id);
    }

    public static List<ClassEntry> offers(String path, String tier, String base, String affinity) {
        return GearboxLoadouts.offers(path, tier, base, affinity);
    }

    public static boolean unlocked(ClassEntry entry, String special, String affinity) {
        String owner = GearboxLoadouts.requiredSpecialty(entry);
        return (owner.isBlank() || owner.equals(special)) && GearboxLoadouts.matchesAffinity(entry, affinity);
    }

    public static boolean refitAllowed(String path, String tier, String base, String special, String affinity) {
        return !"mage".equals(path) && TIERS.indexOf(tier) >= 2 && specialization(path, base, special) != null
                && offers(path, tier, base, affinity).stream().noneMatch(entry -> unlocked(entry, special, affinity));
    }

    public static String activeTitle(String path, String base, String special) {
        Specialization spec = specialization(path, base, special);
        return spec == null ? bases(path).getOrDefault(base, "") : spec.title();
    }

    public static List<String> refitItems(String path, String tier) {
        String material = switch (tier) { case "B" -> "iron"; case "A" -> "diamond"; default -> "netherite"; };
        boolean endgame=tier.equals("S")||tier.equals("SS");
        List<String> ids = new ArrayList<>();
        switch (path) {
            case "warrior" -> {
                ids.add(endgame?"magistuarmory:netherite_zweihander":"minecraft:" + material + "_sword");
                ids.add("minecraft:shield");
            }
            case "archer" -> ids.addAll(List.of("minecraft:bow", "minecraft:crossbow", "minecraft:arrow"));
            case "mage" -> ids.add("irons_spellbooks:" + material + "_spell_book");
            case "rogue" -> ids.add("spartanweaponry:" + material + "_dagger");
            case "creature" -> ids.add("magistuarmory:"+material+"_estoc");
            default -> throw new IllegalArgumentException("Unknown PVE path");
        }
        String armor=endgame?switch(path){
            case "warrior" -> "fantasy_armor:crucible_knight";
            case "archer" -> "fantasy_armor:gilded_hunt";
            case "mage" -> "irons_spellbooks:netherite_mage";
            case "rogue" -> "fantasy_armor:dark_cover";
            default -> "fantasy_armor:silver_knight";
        }:"minecraft:"+material;
        for (String piece : List.of("helmet", "chestplate", "leggings", "boots")) {
            ids.add(armor+"_"+piece);
        }
        ids.add("minecraft:golden_carrot");
        if (!"B".equals(tier)) ids.add("minecraft:totem_of_undying");
        return ids;
    }

    public static ItemStack buildRefit(String path, String tier) {
        ListTag items = new ListTag();
        int rank=TIERS.indexOf(tier);
        for (String id : refitItems(path, tier)) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
            if (item == null || item == Items.AIR) return ItemStack.EMPTY;
            int count = switch (id) { case "minecraft:arrow" -> 64; case "minecraft:golden_carrot" -> 16; default -> 1; };
            int stacks=id.equals("minecraft:totem_of_undying")&&rank>=4?rank:1;
            for(int i=0;i<stacks;i++){
                ItemStack stack=new ItemStack(item,count);
                if(rank>=4)GearboxLoadouts.improveEquipment(stack,rank);
                CompoundTag entry=stack.save(new CompoundTag());
                entry.putByte("Slot", (byte) items.size());
                items.add(entry);
            }
        }
        ItemStack box = new ItemStack(Items.PURPLE_SHULKER_BOX);
        box.setHoverName(net.minecraft.network.chat.Component.literal("Tier " + tier + " Refit Gearbox"));
        box.getOrCreateTagElement("BlockEntityTag").put("Items", items);
        return box;
    }
}
