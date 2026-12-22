package com.rabpitz.siegeeventcard;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.gui.inscription_table.InscriptionTableMenu;
import io.redspace.ironsspellbooks.item.Scroll;
import io.redspace.ironsspellbooks.item.SpellBook;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

final class CompanionWorkshop {
    private record Inscription(int book, int scroll, int slot, SpellData spell, int value) {}

    private CompanionWorkshop() {}

    static boolean maintain(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        var plan = inscription(bot, entry, ItemStack.EMPTY);
        if (plan != null) {
            var block = ForgeRegistries.BLOCKS.getValue(ResourceLocation.tryParse("irons_spellbooks:inscription_table"));
            var table = block == null ? null : CompanionSupplies.nearby(bot, block);
            if (table != null && inscribe(bot, entry, table, plan)) return true;
        }
        return storage(bot, entry) || dropOverflow(bot, entry);
    }

    static int wantsMagic(CompanionPlayer bot, SiegeCompanions.Bot entry, ItemStack stack) {
        if (!entry.path.equals("mage") && !entry.path.equals("creature")) return 0;
        if (stack.getItem() instanceof SpellBook book) {
            int best = 0;
            for (int i = 0; i < 36; i++) if (bot.getInventory().getItem(i).getItem() instanceof SpellBook owned) best = Math.max(best, owned.getMaxSpellSlots());
            return book.getMaxSpellSlots() > best ? 36 : 0;
        }
        if (!(stack.getItem() instanceof Scroll)) return 0;
        var plan = inscription(bot, entry, stack);
        if (plan == null) return 0;
        int existing = CompanionActions.find(bot.getInventory(), item -> ItemStack.isSameItemSameTags(item, stack));
        return existing < 0 ? 25 + Math.min(14, plan.value()) : 0;
    }

    private static Inscription inscription(CompanionPlayer bot, SiegeCompanions.Bot entry, ItemStack offered) {
        if (!entry.path.equals("mage") && !entry.path.equals("creature")) return null;
        var inv = bot.getInventory();
        var progression = com.rabpitz.classprogression.server.ClassProgressionServer.progressionView(bot);
        String affinity = progression.affinity();
        Inscription best = null;
        for (int i = 0; i < 36; i++) {
            var book = inv.getItem(i);
            if (!(book.getItem() instanceof SpellBook spellBook)) continue;
            if (!ISpellContainer.isSpellContainer(book)) spellBook.initializeSpellContainer(book);
            if (!ISpellContainer.isSpellContainer(book)) continue;
            var spells = ISpellContainer.get(book);
            for (int j = 0; j < (offered.isEmpty() ? 36 : 1); j++) {
                var scroll = offered.isEmpty() ? inv.getItem(j) : offered;
                if (!(scroll.getItem() instanceof Scroll) || !ISpellContainer.isSpellContainer(scroll)) continue;
                var spell = ISpellContainer.get(scroll).getSpellAtIndex(0);
                if (spell == SpellData.EMPTY) continue;
                int slot = spells.getIndexForSpell(spell.getSpell());
                if (slot < 0) slot = spells.getNextAvailableIndex();
                if (slot < 0 || slot >= spells.getMaxSpellCount()) {
                    String newSchool = spell.getSpell().getSchoolType().getId().getPath();
                    if (!newSchool.equals(affinity)) continue;
                    slot = spells.getActiveSpells().stream().filter(old -> !old.isLocked() && old.getLevel() + 1 < spell.getLevel())
                            .min(java.util.Comparator.comparingInt(old -> old.getLevel()
                                    + (old.getSpell().getSchoolType().getId().getPath().equals(affinity) ? 6 : 0)))
                            .map(io.redspace.ironsspellbooks.api.spells.SpellSlot::index).orElse(-1);
                }
                if (slot < 0 || slot >= spells.getMaxSpellCount()) continue;
                var old = spells.getSpellAtIndex(slot);
                if (old != SpellData.EMPTY && (old.isLocked() || old.getLevel() >= spell.getLevel())) continue;
                String school = spell.getSpell().getSchoolType().getId().getPath();
                int value = spell.getLevel() - (old == SpellData.EMPTY ? 0 : old.getLevel()) + (school.equals(affinity) ? 5 : 0);
                if (best == null || value > best.value()) best = new Inscription(i, j, slot, spell, value);
            }
        }
        return best;
    }

    private static boolean inscribe(CompanionPlayer bot, SiegeCompanions.Bot entry, BlockPos table, Inscription plan) {
        if (bot.distanceToSqr(Vec3.atCenterOf(table)) > 9) { CompanionSupplies.walk(bot, table.above()); return true; }
        bot.stopWalking();
        if (!CompanionSupplies.useBlock(bot, table) || !(bot.containerMenu instanceof InscriptionTableMenu menu)) return false;
        try {
            moveToMenu(bot, menu, plan.book(), menu.getSpellBookSlot().index);
            moveToMenu(bot, menu, plan.scroll(), menu.getScrollSlot().index);
            if (!menu.getSpellBookSlot().hasItem() || !menu.getScrollSlot().hasItem()) return false;
            menu.clickMenuButton(bot, plan.slot());
            menu.clickMenuButton(bot, -1);
            var result = menu.getSpellBookSlot().getItem();
            if (result.isEmpty() || ISpellContainer.get(result).getSpellAtIndex(plan.slot()).getLevel() != plan.spell().getLevel()) return false;
            String spell = plan.spell().getSpell().getSpellResource().getPath();
            SiegeCompanions.log(bot, entry, "Inscribed " + spell + " Lv." + plan.spell().getLevel());
            CompanionActions.talk(bot, "supply", "inscribing " + spell.replace('_', ' '));
            return true;
        } finally {
            bot.closeContainer();
        }
    }

    private static void moveToMenu(CompanionPlayer bot, AbstractContainerMenu menu, int inventorySlot, int menuSlot) {
        menu.setCarried(bot.getInventory().removeItem(inventorySlot, 1));
        menu.clicked(menuSlot, 0, ClickType.PICKUP, bot);
        SiegeCompanions.give(bot, menu.getCarried());
        menu.setCarried(ItemStack.EMPTY);
    }

    private static boolean redundant(ItemStack spare, ItemStack best) {
        if (!ISpellContainer.isSpellContainer(spare)) return true;
        if (!ISpellContainer.isSpellContainer(best)) return false;
        var spells = ISpellContainer.get(best);
        for (var slot : ISpellContainer.get(spare).getActiveSpells()) {
            int index = spells.getIndexForSpell(slot.spellData().getSpell());
            if (index < 0 || spells.getSpellAtIndex(index).getLevel() < slot.spellData().getLevel()) return false;
        }
        return true;
    }

    static boolean storage(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        var inventory = bot.getInventory();
        var storage = bot.getEnderChestInventory();
        int fetch = -1, spare = -1, free = -1, openSlots = 0;
        boolean needArrows = entry.path.equals("archer") && inventory.countItem(Items.ARROW) < 8;
        boolean needFood = CompanionActions.find(inventory, ItemStack::isEdible) < 0;
        for (int i = 0; i < storage.getContainerSize(); i++) {
            var stack = storage.getItem(i);
            if (stack.isEmpty() && free < 0) free = i;
            else if (needArrows && stack.is(Items.ARROW) || needFood && stack.isEdible()) { fetch = i; break; }
        }
        int weapon = CompanionSupplies.bestWeapon(inventory);
        int bestBook = CompanionActions.bestBook(inventory);
        int spareBook = -1;
        int spareArmor = 0;
        for (int i = 0; i < 36; i++) {
            var stack = inventory.getItem(i);
            if (i != bestBook && bestBook >= 0 && stack.getItem() instanceof SpellBook && redundant(stack, inventory.getItem(bestBook))) spareBook = i;
            if (stack.getItem() instanceof ArmorItem armor) {
                if (CompanionSupplies.armorValue(stack) <= CompanionSupplies.armorValue(bot.getItemBySlot(armor.getEquipmentSlot()))) {
                    spareArmor++;
                    spare = i;
                }
                continue;
            }
            if (stack.isEmpty()) openSlots++;
            else if (spareArmor == 0 && (i != weapon && CompanionSupplies.weaponValue(stack) > 0
                    || stack.is(Items.ARROW) && inventory.countItem(Items.ARROW) > 96
                    || stack.isEdible() && inventory.countItem(stack.getItem()) > 48)) spare = i;
        }
        if (spareBook >= 0 && spareArmor < 3) spare = spareBook;
        if (fetch >= 0 && openSlots == 0) fetch = -1;
        if (fetch < 0 && (spare < 0 || openSlots > 9 && spareArmor < 3 && spareBook < 0)) return false;
        var chest = CompanionSupplies.nearby(bot, Blocks.ENDER_CHEST);
        if (fetch < 0 && (chest == null || free < 0)) {
            chest = CompanionSupplies.nearby(bot, Blocks.CHEST);
            if (chest == null) chest = CompanionSupplies.nearby(bot, Blocks.BARREL);
            if (chest == null) return false;
            if (bot.distanceToSqr(Vec3.atCenterOf(chest)) > 9) {
                CompanionSupplies.walk(bot, chest.above());
                return true;
            }
            bot.stopWalking();
            if (!CompanionSupplies.useBlock(bot, chest) || bot.containerMenu == bot.inventoryMenu) return false;
            try {
                if (!(bot.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu)) return false;
                String name = inventory.getItem(spare).getHoverName().getString();
                int before = inventory.getItem(spare).getCount();
                int source = menu.getRowCount() * 9 + (spare < 9 ? 27 + spare : spare - 9);
                menu.clicked(source, 0, ClickType.QUICK_MOVE, bot);
                if (inventory.getItem(spare).getCount() >= before) return false;
                SiegeCompanions.log(bot, entry, "Stored spare " + name + " at " + chest.toShortString());
                return true;
            } finally {
                bot.closeContainer();
            }
        }
        if (chest == null) return false;
        if (bot.distanceToSqr(Vec3.atCenterOf(chest)) > 9) { CompanionSupplies.walk(bot, chest.above()); return true; }
        bot.stopWalking();
        if (!CompanionSupplies.useBlock(bot, chest) || bot.containerMenu == bot.inventoryMenu) return false;
        try {
            if (fetch >= 0) {
                var item = storage.removeItemNoUpdate(fetch);
                String name = item.getHoverName().getString();
                SiegeCompanions.give(bot, item);
                SiegeCompanions.log(bot, entry, "Retrieved " + name + " from Ender Chest");
            } else {
                var item = inventory.removeItemNoUpdate(spare);
                storage.setItem(free, item);
                SiegeCompanions.log(bot, entry, "Stored spare " + item.getHoverName().getString() + " in Ender Chest");
            }
            storage.setChanged();
            inventory.setChanged();
            return true;
        } finally {
            bot.closeContainer();
        }
    }

    private static boolean dropOverflow(CompanionPlayer bot, SiegeCompanions.Bot entry) {
        var inv = bot.getInventory();
        if (inv.getFreeSlot() >= 0) return false;
        int junk = CompanionActions.find(inv, item -> !item.hasTag() && (item.is(Items.ROTTEN_FLESH) || item.is(Items.WHEAT_SEEDS)
                || item.is(Items.STRING) || item.is(Items.BONE)) && inv.countItem(item.getItem()) > item.getCount() + 8);
        if (junk < 0) return false;
        CompanionActions.select(bot, junk);
        var item = inv.getSelected();
        String name = item.getHoverName().getString();
        var drop = bot.drop(item.copy(), false, true);
        if (drop == null) return false;
        drop.setTarget(entry.owner);
        inv.removeItemNoUpdate(inv.selected);
        inv.setChanged();
        SiegeCompanions.log(bot, entry, "Dropped excess " + name);
        return true;
    }
}
