package com.rabpitz.classprogression.server;

import com.rabpitz.classprogression.data.ClassDataLoader;
import com.rabpitz.classprogression.data.ClassEntry;
import com.rabpitz.classprogression.data.GearboxLoadouts;
import com.rabpitz.classprogression.data.SubclassCatalog;
import io.redspace.ironsspellbooks.api.config.SpellConfigManager;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class GearboxAudit {
    private GearboxAudit() {}

    static int run(CommandSourceStack source) {
        // A dedicated server with no players has not yet triggered Iron's first datapack sync.
        if (source.getServer().getPlayerList().getPlayers().isEmpty())
            SpellConfigManager.onDatapackSync(new OnDatapackSyncEvent(source.getServer().getPlayerList(), null));
        var failures = new LinkedHashSet<String>();
        auditSkillUpgradeSync(failures);
        var checked = new HashSet<String>();
        int paths = 0;
        for (String role : ClassDataLoader.get().paths) {
            boolean mage = role.equals("mage");
            var affinities = mage ? java.util.Arrays.stream(SubclassCatalog.MageAffinity.values())
                    .map(affinity -> affinity.id).toList() : List.of("");
            for (String base : SubclassCatalog.bases(role).keySet()) {
                for (String tier : SubclassCatalog.TIERS) {
                    boolean advanced = SubclassCatalog.TIERS.indexOf(tier) >= 2;
                    for (String affinity : affinities) {
                        var specialties = advanced ? SubclassCatalog.specializations(role, base, affinity).keySet() : java.util.Set.of("");
                        var offers = SubclassCatalog.offers(role, tier, base, affinity);
                        for (String specialty : specialties) {
                            paths++;
                            if (mage) auditMageVariety(offers, base, specialty, affinity, tier, failures);
                            if (offers.stream().noneMatch(entry -> SubclassCatalog.unlocked(entry, specialty, affinity)
                                    && GearboxLoadouts.available(entry, affinity))) {
                                failures.add("No eligible gearbox for " + role + "/" + base + "/" + specialty + "/" + affinity + "/" + tier);
                            }
                        }
                        for (ClassEntry entry : offers) {
                            if (!checked.add(entry.id + "." + tier)) continue;
                            for (String id : GearboxLoadouts.items(entry)) {
                                var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
                                if (item == null || item == Items.AIR) failures.add(entry.id + ": unknown item " + id);
                            }
                            for (String id : GearboxLoadouts.spellIds(entry, affinity)) {
                                var spell = SpellRegistry.getSpell(id);
                                if (spell == null || !id.equals(spell.getSpellId())) {
                                    failures.add("Unknown or differently registered spell " + id
                                            + " (resolved to " + (spell == null ? "null" : spell.getSpellId()) + ")");
                                }
                            }
                            if (entry.function != null) {
                                if (source.getServer().getFunctions().get(new ResourceLocation(entry.function)).isEmpty())
                                    failures.add(entry.id + ": missing function " + entry.function);
                                if ("S".equals(tier) || "SS".equals(tier)) auditLegacy(source, entry, failures);
                                continue;
                            }
                            ItemStack box = GearboxLoadouts.build(entry, affinity);
                            var contents = box.getTagElement("BlockEntityTag");
                            if (box.isEmpty() || contents == null) {
                                failures.add(entry.id + ": failed to build " + tier);
                            } else {
                                var stacks = contents.getList("Items", Tag.TAG_COMPOUND);
                                int totems = 0;
                                boolean improved = false;
                                boolean daemon = GearboxLoadouts.requiredSpecialty(entry).equals("creature_demon_lord")
                                        && entry.id.startsWith("pve_equipment/");
                                boolean fireBook = false;
                                for (int i = 0; i < stacks.size(); i++) {
                                    ItemStack stack = ItemStack.of(stacks.getCompound(i));
                                    if (stack.is(Items.TOTEM_OF_UNDYING)) totems += stack.getCount();
                                    if (stack.isEnchanted() && stack.isDamageableItem()) improved = true;
                                    var itemId = daemon ? ForgeRegistries.ITEMS.getKey(stack.getItem()) : null;
                                    if (itemId != null && itemId.getPath().endsWith("_spell_book")) {
                                        var container = ISpellContainer.get(stack);
                                        fireBook |= container != null && !container.getActiveSpells().isEmpty()
                                                && container.getActiveSpells().stream().allMatch(slot ->
                                                    "fire".equals(slot.getSpell().getSchoolType().getId().getPath()));
                                    }
                                }
                                if (daemon && !fireBook) failures.add(entry.id + ": missing filled Fire spellbook at rank " + tier);
                                if (totems != GearboxLoadouts.totemCount(entry))
                                    failures.add(entry.id + ": incorrect Totem count at rank " + tier);
                                if (!"D".equals(tier) && !improved)
                                    failures.add(entry.id + ": missing equipment upgrades at rank " + tier);
                                if ("S".equals(tier) || "SS".equals(tier)) {
                                    auditEndgame(entry, stacks, failures);
                                    auditArmorProgression(entry, affinity, stacks, failures);
                                }
                                if ("creature".equals(role) && !advanced) auditCreatureStarter(entry, stacks, failures);
                                if (mage) {
                                    ItemStack book = ItemStack.of(stacks.getCompound(0));
                                    var container = ISpellContainer.get(book);
                                    if (container == null || container.getActiveSpells().isEmpty()
                                            || container.getActiveSpells().stream().anyMatch(spell -> !affinity.equals(
                                                    spell.getSpell().getSchoolType().getId().getPath()))) {
                                        failures.add(entry.id + ": empty or mixed-affinity spell book");
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        for(String path:ClassDataLoader.get().paths){
            if("mage".equals(path))continue;
            for(String rank:List.of("S","SS")){
                var refit=SubclassCatalog.buildRefit(path,rank);
                var contents=refit.getTagElement("BlockEntityTag");
                var entry=new ClassEntry();
                entry.id="refit/"+path+"/"+rank;
                entry.tier=rank;
                if(contents==null)failures.add(entry.id+": failed to build endgame refit");
                else auditEndgame(entry,contents.getList("Items",Tag.TAG_COMPOUND),failures);
            }
        }
        for (var spell : SpellRegistry.getEnabledSpells()) {
            if (spell.isEnabled() && spell.getSchoolType() != null) {
                source.sendSuccess(() -> Component.literal("PVE Spell Registry | " + spell.getSpellId() + " | "
                        + spell.getSchoolType().getId().getPath() + " | " + spell.getMinRarity() + " | "
                        + spell.getMaxLevel()), false);
            }
        }
        for (var affinity : SubclassCatalog.MageAffinity.values()) {
            for (String base : SubclassCatalog.startingBases("mage", affinity.id).keySet()) {
                for (String tier : SubclassCatalog.TIERS) {
                    for (var offer : SubclassCatalog.offers("mage", tier, base, affinity.id)) {
                        if (offer.function != null) continue;
                        var spells = GearboxLoadouts.spellPreview(offer, affinity.id);
                        source.sendSuccess(() -> Component.literal("PVE Mage Gearbox | " + affinity.id + " | "
                                + base + " | " + tier + " | " + offer.name + " | " + spells), false);
                    }
                }
            }
        }
        int testedPaths = paths;
        source.sendSuccess(() -> Component.literal("Gearbox audit checked " + checked.size() + " offers, "
                + testedPaths + " role/tier/affinity paths, " + failures.size() + " issues."), false);
        failures.forEach(issue -> source.sendFailure(Component.literal(issue)));
        return failures.isEmpty() ? 1 : 0;
    }

    private static void auditMageVariety(List<ClassEntry> offers, String base, String specialty, String affinity,
                                         String tier, Set<String> failures) {
        var sets = new HashSet<Set<String>>();
        for (var offer : offers) {
            if (offer.function != null || !SubclassCatalog.unlocked(offer, specialty, affinity)
                    || !GearboxLoadouts.available(offer, affinity)) continue;
            var ids = Set.copyOf(GearboxLoadouts.spellIds(offer, affinity));
            if (!sets.add(ids)) failures.add(affinity + "/" + base + "/" + specialty + "/" + tier
                    + ": repeated spell set " + offer.name + " " + ids);
        }
    }

    private static void auditSkillUpgradeSync(Set<String> failures) {
        var cases=java.util.Map.of("creature_archangel",4,"creature_lich",4,"necromancer",0,"holy_knight",3);
        for(var sample:cases.entrySet()){
            String specialty=sample.getKey();
            int slot=sample.getValue(),packed=0;
            for(int current=1;;current++){
                int tier=com.rabpitz.classprogression.data.SkillUpgrades.requiredTier(current,slot,specialty);
                if(tier<0)break;
                if(com.rabpitz.classprogression.data.SkillUpgrades.maxLevel(tier-1,slot,specialty)>=current+1
                        ||com.rabpitz.classprogression.data.SkillUpgrades.maxLevel(tier,slot,specialty)!=current+1)
                    failures.add(specialty+": inconsistent skill upgrade rank "+current);
                packed=com.rabpitz.classprogression.data.SkillUpgrades.upgrade(packed,slot,specialty);
                var packet=new com.rabpitz.classprogression.network.SyncProgressionPacket("creature","","",specialty,tier,"",packed);
                var buffer=new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
                try{
                    packet.encode(buffer);
                    var decoded=com.rabpitz.classprogression.network.SyncProgressionPacket.decode(buffer);
                    if(!packet.equals(decoded)
                            ||com.rabpitz.classprogression.data.SkillUpgrades.level(decoded.upgrades(),slot,specialty)!=current+1)
                        failures.add(specialty+": skill level was lost in sync at level "+(current+1));
                }finally{buffer.release();}
            }
        }
    }

    private static void auditCreatureStarter(ClassEntry entry, ListTag stacks, Set<String> failures) {
        boolean rankD = "D".equals(entry.tier);
        double armor = 0;
        for (int i = 0; i < stacks.size(); i++) {
            var stack = ItemStack.of(stacks.getCompound(i));
            if (stack.getItem() instanceof ArmorItem piece) {
                armor += piece.getDefense();
            }
            if (i == 0) {
                var attack = stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE);
                double damage = attack.stream().filter(mod -> mod.getOperation() == AttributeModifier.Operation.ADDITION)
                        .mapToDouble(AttributeModifier::getAmount).sum();
                if (damage > (rankD ? 8 : 10))
                    failures.add(entry.id + ": starter weapon damage exceeds rank " + entry.tier + " (" + damage + ")");
            }
            var itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (itemId == null || !itemId.getPath().endsWith("_spell_book")) continue;
            int slots = rankD ? 1 : 2;
            var container = ISpellContainer.get(stack);
            if (container == null || container.getActiveSpells().size() != slots
                    || container.getActiveSpells().stream().anyMatch(spell -> spell.getLevel() > slots))
                failures.add(entry.id + ": starter spellbook exceeds rank budget or is incomplete at " + entry.tier);
        }
        if (armor > (rankD ? 10 : 15))
            failures.add(entry.id + ": starter armor exceeds rank " + entry.tier + " (" + armor + ")");
    }

    private static void auditLegacy(CommandSourceStack source, ClassEntry entry, LinkedHashSet<String> failures) {
        var path = new ResourceLocation("rb", "functions/classes/kits/" + entry.id + ".mcfunction");
        var kit = source.getServer().getResourceManager().getResource(path);
        if (kit.isEmpty()) {
            failures.add(entry.id + ": missing endgame kit " + path);
            return;
        }
        try (var reader = kit.get().openAsReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("give @s ") || !line.contains("shulker_box{")) continue;
                var tag = TagParser.parseTag(line.substring(line.indexOf('{'), line.lastIndexOf('}') + 1));
                auditEndgame(entry, tag.getCompound("BlockEntityTag").getList("Items", Tag.TAG_COMPOUND), failures);
                return;
            }
            failures.add(entry.id + ": no shulker kit found");
        } catch (java.io.IOException | com.mojang.brigadier.exceptions.CommandSyntaxException invalid) {
            failures.add(entry.id + ": cannot read endgame kit: " + invalid.getMessage());
        }
    }

    private static void auditEndgame(ClassEntry entry, ListTag stacks, LinkedHashSet<String> failures) {
        int rank = "SS".equals(entry.tier) ? 5 : 4;
        Set<Integer> slots = new HashSet<>();
        var armorSlots = EnumSet.noneOf(EquipmentSlot.class);
        int totems = 0;
        for (int i = 0; i < stacks.size(); i++) {
            var saved = stacks.getCompound(i);
            int slot = saved.getByte("Slot");
            var stack = ItemStack.of(saved);
            if (stack.isEmpty() || slot < 0 || slot >= 27 || !slots.add(slot))
                failures.add(entry.id + ": invalid endgame item or slot " + saved.getString("id") + " / " + slot);
            if (stack.is(Items.TOTEM_OF_UNDYING)) totems += stack.getCount();
            if (stack.getItem() instanceof ArmorItem && saved.getString("id").startsWith("minecraft:"))
                failures.add(entry.id + ": vanilla armor at " + entry.tier + ": " + saved.getString("id"));
            if (!(stack.getItem() instanceof ArmorItem armor) || stack.getTag() == null
                    || stack.getTag().getByte(GearboxLoadouts.ARMOR_RANK_TAG) != rank) continue;
            EquipmentSlot equip = armor.getEquipmentSlot();
            armorSlots.add(equip);
            var attributes = stack.getAttributeModifiers(equip);
            double toughness = attributes.get(Attributes.ARMOR_TOUGHNESS)
                    .stream().filter(modifier -> modifier.getOperation() == AttributeModifier.Operation.ADDITION)
                    .mapToDouble(AttributeModifier::getAmount).sum();
            double protection = attributes.get(Attributes.ARMOR)
                    .stream().filter(modifier -> modifier.getOperation() == AttributeModifier.Operation.ADDITION)
                    .mapToDouble(AttributeModifier::getAmount).sum();
            int minimum = switch (equip) {
                case CHEST -> 8;
                case LEGS -> 6;
                default -> 3;
            };
            if (protection + 1e-6 < minimum + rank - 4)
                failures.add(entry.id + ": insufficient armor at " + entry.tier + " for " + equip + " (" + protection + ")");
            if (toughness + 1e-6 < rank)
                failures.add(entry.id + ": missing @" + entry.tier + " armor reinforcement for " + equip + " (" + toughness + ")");
        }
        if (totems != rank) failures.add(entry.id + ": expected " + rank + " endgame totems");
        if (armorSlots.size() != 4) failures.add(entry.id + ": incomplete reinforced armor set " + armorSlots);
    }

    private static void auditArmorProgression(ClassEntry entry,String affinity,ListTag stacks,Set<String> failures){
        ClassEntry previous=GearboxLoadouts.previousBlueprint(entry);
        if(previous==null)return;
        var contents=GearboxLoadouts.build(previous,affinity).getTagElement("BlockEntityTag");
        if(contents==null)return;
        var prior=contents.getList("Items",Tag.TAG_COMPOUND);
        for(int i=0;i<stacks.size();i++){
            var stack=ItemStack.of(stacks.getCompound(i));
            if(!(stack.getItem() instanceof ArmorItem armor))continue;
            var slot=armor.getEquipmentSlot();
            for(int j=0;j<prior.size();j++){
                var old=ItemStack.of(prior.getCompound(j));
                if(!(old.getItem() instanceof ArmorItem piece)||piece.getEquipmentSlot()!=slot)continue;
                double armorGain=GearboxLoadouts.armorAddition(stack,slot,Attributes.ARMOR)
                        -GearboxLoadouts.armorAddition(old,slot,Attributes.ARMOR);
                double toughnessGain=GearboxLoadouts.armorAddition(stack,slot,Attributes.ARMOR_TOUGHNESS)
                        -GearboxLoadouts.armorAddition(old,slot,Attributes.ARMOR_TOUGHNESS);
                if(armorGain<.999||toughnessGain<.999)
                    failures.add(entry.id+": "+slot+" failed "+previous.tier+" to "+entry.tier+" armor progression");
            }
        }
    }
}
