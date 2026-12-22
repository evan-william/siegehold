package com.rabpitz.siegeeventcard;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

final class DragonGuard {
    static final String TAG = "PVERaidDragonTank";
    static final String NAME = "entity.siege_event_card.drake_bulwark";
    static final double RADIUS = 5;
    private static final Map<ServerLevel, Set<UUID>> TANKS = new WeakHashMap<>();

    private DragonGuard() {}

    static void equip(ServerLevel level, Mob tank) {
        if (tank.addTag(TAG)) {
            tank.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            tank.setDropChance(EquipmentSlot.OFFHAND, 0);
            String[] parts = {"boots", "leggings", "chestplate", "helmet"};
            EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
            for (int i = 0; i < slots.length; i++) {
                var armor = ForgeRegistries.ITEMS.getValue(new ResourceLocation("iceandfire", "dragonsteel_lightning_" + parts[i]));
                if (armor != null && armor != Items.AIR) {
                    tank.setItemSlot(slots[i], new ItemStack(armor));
                    tank.setDropChance(slots[i], 0);
                }
            }
        }
        tank.setCustomName(Component.translatable(NAME).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        tank.setCustomNameVisible(true);
        remember(level, tank);
    }

    static void remember(ServerLevel level, LivingEntity entity) {
        if (entity.getTags().contains(TAG) && (RaidTactics.enemy(entity) || RaidSpecialUnits.allied(entity)))
            TANKS.computeIfAbsent(level, ignored -> new HashSet<>()).add(entity.getUUID());
    }

    static void clear(ServerLevel level) {
        TANKS.remove(level);
    }

    static boolean protects(ServerLevel level, LivingEntity ally) {
        Set<UUID> tanks = TANKS.get(level);
        if (tanks == null) return false;
        for (var it = tanks.iterator(); it.hasNext();) {
            if (!(level.getEntity(it.next()) instanceof LivingEntity tank) || !tank.isAlive()
                    || !tank.getTags().contains(TAG)) {
                it.remove();
                continue;
            }
            double x = tank.getX() - ally.getX();
            double z = tank.getZ() - ally.getZ();
            if (x * x + z * z <= RADIUS * RADIUS && Math.abs(tank.getY() - ally.getY()) <= 3.2
                    && RaidSpecialUnits.sameSide(level, tank, ally)) return true;
        }
        return false;
    }

    static int audit(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        var tank = EntityType.ZOMBIE.create(level);
        var recruit = EntityType.ZOMBIE.create(level);
        if (tank == null || recruit == null) return 0;
        Vec3 center = Vec3.atCenterOf(level.getSharedSpawnPos()).add(0, 18, 0);
        try {
            for (var unit : java.util.List.of(tank, recruit)) {
                unit.addTag("PVEEnemy");
                unit.addTag("PVERecruitEnemy");
                unit.getPersistentData().putInt("SEC_CivilFaction", 6);
                unit.setNoAi(true);
                unit.moveTo(center.x, center.y, center.z, 0, 0);
                level.addFreshEntity(unit);
            }
            equip(level, tank);
            if (!tank.getOffhandItem().is(Items.SHIELD) || tank.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                    || RaidBodies.height(tank, true) != 250) return 0;
            recruit.setPos(center.x + 4.5, center.y, center.z);
            recruit.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0);
            float before = recruit.getHealth();
            recruit.hurt(recruit.damageSources().generic(), 10);
            if (Math.abs(before - recruit.getHealth() - 2) > .01) return 0;
            recruit.setPos(center.x + 5.5, center.y, center.z);
            if (protects(level, recruit)) return 0;
            recruit.setPos(center.x + 4.5, center.y, center.z);
            tank.getPersistentData().putBoolean("SEC_CivilWar", true);
            recruit.getPersistentData().putBoolean("SEC_CivilWar", true);
            recruit.getPersistentData().putInt("SEC_CivilFaction", 4);
            if (protects(level, recruit)) return 0;
            tank.discard();
            recruit.getPersistentData().putInt("SEC_CivilFaction", 6);
            if (protects(level, recruit)) return 0;
            source.sendSuccess(() -> Component.literal("Dragon guard audit passed: 250 cm, equipment, 80% protection, boundary and civil-war filter."), false);
            return 1;
        } finally {
            tank.discard();
            recruit.discard();
        }
    }
}
