package com.rabpitz.classprogression.server;

import com.rabpitz.classprogression.ClassProgression;
import com.rabpitz.classprogression.data.GearboxLoadouts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ClassProgression.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClassProgressionEvents {
    private static final UUID[] REINFORCEMENT_IDS = {
            UUID.fromString("c0100000-66f5-4400-a600-000000000001"),
            UUID.fromString("c0100000-66f5-4400-a600-000000000002"),
            UUID.fromString("c0100000-66f5-4400-a600-000000000003"),
            UUID.fromString("c0100000-66f5-4400-a600-000000000004")
    };

    private ClassProgressionEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void reinforceGearboxArmor(ItemAttributeModifierEvent event) {
        var tag = event.getItemStack().getTag();
        if (tag == null || !(event.getItemStack().getItem() instanceof ArmorItem armor)
                || armor.getEquipmentSlot() != event.getSlotType()) return;
        int rank = tag.getByte(GearboxLoadouts.ARMOR_RANK_TAG);
        if (rank != 4 && rank != 5) return;
        int slot = event.getSlotType().getIndex();
        int defense = switch (event.getSlotType()) {
            case CHEST -> 8;
            case LEGS -> 6;
            default -> 3;
        };
        addReinforcement(event, Attributes.ARMOR, REINFORCEMENT_IDS[slot], defense, rank == 5 ? 1 : 0,
                tag.getDouble(GearboxLoadouts.ARMOR_FLOOR_TAG));
        addReinforcement(event, Attributes.ARMOR_TOUGHNESS, REINFORCEMENT_IDS[slot], 3, rank - 3,
                tag.getDouble(GearboxLoadouts.TOUGHNESS_FLOOR_TAG));
    }

    private static void addReinforcement(ItemAttributeModifierEvent event, Attribute attribute, UUID id,
                                         double minimum, double bonus,double inheritedFloor) {
        double base = 0;
        for (AttributeModifier modifier : event.getModifiers().get(attribute)) {
            if (modifier.getOperation() == AttributeModifier.Operation.ADDITION) base += modifier.getAmount();
        }
        double amount = Math.max(Math.max(base,minimum)+bonus,inheritedFloor)-base;
        if (amount > 0)
            event.addModifier(attribute, new AttributeModifier(id, "Recruit PVE gearbox reinforcement",
                    amount, AttributeModifier.Operation.ADDITION));
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("pveclass")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("audit-gearboxes").requires(source -> source.getEntity() == null)
                        .executes(context -> GearboxAudit.run(context.getSource())))
                .then(Commands.literal("reset").then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("confirm").executes(context -> {
                            ServerPlayer target = EntityArgument.getPlayer(context, "player");
                            ClassProgressionServer.reset(target);
                            context.getSource().sendSuccess(() -> Component.literal("Class progression reset. Choose a new path at D with L."), false);
                            return 1;
                        })))));
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CompoundTag oldRoot = event.getOriginal().getPersistentData();
        CompoundTag oldPersisted = oldRoot.getCompound(Player.PERSISTED_NBT_TAG);
        if (!oldPersisted.isEmpty()) {
            CompoundTag newRoot = event.getEntity().getPersistentData();
            CompoundTag newPersisted = newRoot.getCompound(Player.PERSISTED_NBT_TAG);
            newPersisted.merge(oldPersisted);
            newRoot.put(Player.PERSISTED_NBT_TAG, newPersisted);
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            ClassProgressionServer.syncDatapackTags(player);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer target) {
            ClassProgressionServer.syncNameTag(viewer, target);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ClassProgressionServer.syncDatapackTags(player);
        }
    }
}
