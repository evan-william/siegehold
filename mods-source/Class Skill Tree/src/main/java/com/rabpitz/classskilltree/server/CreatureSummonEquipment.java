package com.rabpitz.classskilltree.server;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;

final class CreatureSummonEquipment {
    record Roster(int melee,int archers,int mages) {
        int count(){return melee+archers+mages;}
    }
    private static final Roster[] HOST={new Roster(2,1,0),new Roster(3,1,0),new Roster(3,3,0),new Roster(3,3,2)};
    private static final Roster[] LEGION={new Roster(3,2,1),new Roster(5,3,2),new Roster(8,5,3),new Roster(10,6,4)};
    private static final String[] HOLY_ARMOR={"hero","sunset_wings","silver_knight","spark_of_dawn"};
    private static final String[] HOLY_BLADE={"hero_claymore","sunset_wings_claymore","royal_greatsword","spark_of_dawn_polearm"};
    private static final String[] UNDEAD_ARMOR={"fog_guard","eclipse_soldier","dark_cover","grave_sentinel"};
    private static final String[] UNDEAD_BLADE={"old_blade","infected_sharp_sword","cursed_blade","dark_cover_sword"};
    private static final EquipmentSlot[] ARMOR={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    private static final String[] SUFFIX={"helmet","chestplate","leggings","boots"};

    private CreatureSummonEquipment(){}

    static Roster roster(boolean holy,int stage){return (holy?HOST:LEGION)[stage];}

    static void equip(AbstractRecruitEntity unit,boolean holy,boolean archer,boolean mage,int stage){
        String armor=(holy?HOLY_ARMOR:UNDEAD_ARMOR)[stage];
        for(int i=0;i<ARMOR.length;i++){
            ItemStack piece=i==0
                    ?ItemStack.EMPTY
                    :stack("fantasy_armor",armor+"_"+SUFFIX[i]);
            if((holy||stage>=2)&&!piece.isEmpty()&&piece.isDamageableItem())
                piece.enchant(Enchantments.ALL_DAMAGE_PROTECTION,holy?stage+1:stage-1);
            unit.setItemSlot(ARMOR[i],piece);
        }
        ItemStack weapon;
        if(archer){
            weapon=new ItemStack(Items.BOW);
            if(holy||stage>=1)weapon.enchant(Enchantments.POWER_ARROWS,holy?stage+2:stage);
            unit.getInventory().addItem(new ItemStack(Items.ARROW,48));
        }else if(mage){
            weapon=spellbook(holy,stage);
        }else{
            weapon=stack("fantasy_weapons","weapon_"+(holy?HOLY_BLADE:UNDEAD_BLADE)[stage]);
            if(holy||stage>=2)weapon.enchant(Enchantments.SHARPNESS,holy?stage+1:stage-1);
            if(holy) unit.setItemSlot(EquipmentSlot.OFFHAND,
                    stack("magistuarmory",(stage>=2?"netherite":"steel")+"_heatershield"));
        }
        unit.setItemSlot(EquipmentSlot.MAINHAND,weapon);
    }

    private static ItemStack spellbook(boolean holy,int stage){
        String spellId=holy?"irons_spellbooks:guiding_bolt":"irons_spellbooks:blood_needles";
        var spell=SpellRegistry.getSpell(spellId);
        if(spell==null||!spellId.equals(spell.getSpellId()))return new ItemStack(Items.IRON_SWORD);
        ItemStack book=stack("irons_spellbooks",holy?"villager_spell_book":"rotten_spell_book");
        if(book.isEmpty())return new ItemStack(Items.IRON_SWORD);
        var container=ISpellContainer.create(1,true,true);
        container.addSpell(spell,Math.min(holy?5:stage+1,spell.getMaxLevel()),true,book);
        container.save(book);
        return book;
    }

    static ItemStack demonBook(int stage) {
        String id=stage>=2?"irons_spellbooks:flaming_barrage":"irons_spellbooks:firebolt";
        var spell=SpellRegistry.getSpell(id);
        ItemStack book=stack("irons_spellbooks","villager_spell_book");
        if(spell==null||!id.equals(spell.getSpellId())||book.isEmpty())return new ItemStack(Items.BLAZE_ROD);
        var container=ISpellContainer.create(1,true,true);
        container.addSpell(spell,Math.min(stage+1,spell.getMaxLevel()),true,book);
        container.save(book);
        return book;
    }

    private static ItemStack stack(String namespace,String id){
        Item item=ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace,id));
        return item==null?ItemStack.EMPTY:new ItemStack(item);
    }
}
