package com.rabpitz.siegeenemybuilding;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = SiegeEnemyBuilding.MODID)
public final class LifeSaverPedestal {
    static final String TAG = "PVELifeSaverPedestal";
    private static final String LINK = "PVE_LifeSaver";
    private static final String OWNER = "PVE_LifeSaverOwner";
    private static final String NAME = "PVE_LifeSaverName";
    private static final String PAYMENT = "PVE_LifeSaverPayment";
    private static final String CHARGE = "PVE_LifeSaverCharge";
    private static final int EMERALDS = 300;
    private static final int TOTEMS = 2;

    private LifeSaverPedestal() {}

    static String status(LivingEntity core) {
        CompoundTag data = core.getPersistentData();
        return owner(data) + " | " + progress(data);
    }

    private static String owner(CompoundTag data) {
        String name = data.getString(NAME);
        return name.isEmpty() ? "Unbound" : name;
    }

    static void updateDisplay(ServerLevel level, LivingEntity core) {
        TextDisplay label = null;
        for (var passenger : core.getPassengers()) {
            if (passenger instanceof TextDisplay text && passenger.getTags().contains("PVELifeSaverLabel")) {
                label = text;
                break;
            }
        }
        if (label == null) {
            label = EntityType.TEXT_DISPLAY.create(level);
            if (label == null) return;
            label.addTag("PVELifeSaverLabel");
            label.setPos(core.getX(), core.getY() + core.getBbHeight(), core.getZ());
            if (!level.addFreshEntity(label) || !label.startRiding(core, true)) {
                label.discard();
                return;
            }
        }
        CompoundTag data = core.getPersistentData();
        Component line = Component.literal("Life Saver Pedestal  " + (int) Math.ceil(core.getHealth()) + "/500 HP")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                .append(Component.literal("\n" + owner(data)).withStyle(ChatFormatting.WHITE))
                .append(Component.literal("\n" + progress(data)).withStyle(active(data) ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        String json = Component.Serializer.toJson(line);
        if (json.equals(label.getPersistentData().getString("PVELifeSaverText"))) return;
        label.getPersistentData().putString("PVELifeSaverText", json);
        CompoundTag nbt = label.saveWithoutId(new CompoundTag());
        nbt.putString("text", json);
        nbt.putString("billboard", "center");
        nbt.putInt("line_width", 240);
        nbt.putBoolean("shadow", true);
        label.load(nbt);
        core.setCustomNameVisible(false);
    }

    @SubscribeEvent
    public static void clickPedestal(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        if (!level.getBlockState(event.getPos()).is(Blocks.CRYING_OBSIDIAN)) return;
        for (LivingEntity core : level.getEntitiesOfClass(LivingEntity.class, new AABB(event.getPos().above()),
                e -> e.isAlive() && e.getTags().contains(TAG) && e.blockPosition().below().equals(event.getPos()))) {
            open(player, core);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
    }

    private static String progress(CompoundTag data) {
        if (active(data)) return "Active";
        int charge = data.getInt(CHARGE);
        return data.getString(PAYMENT).equals("totem") ? charge + "/" + TOTEMS + " totems"
                : charge + "/" + EMERALDS + " emeralds";
    }

    private static boolean active(CompoundTag data) {
        return data.getInt(CHARGE) >= (data.getString(PAYMENT).equals("totem") ? TOTEMS : EMERALDS);
    }

    static void open(ServerPlayer player, LivingEntity core) {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new Menu(id, inventory, player, core),
                Component.literal("Life Saver Pedestal")));
    }

    private static CompoundTag playerData(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return data.getCompound(Player.PERSISTED_NBT_TAG);
    }

    private static LivingEntity resolve(ServerPlayer player, CompoundTag link) {
        ResourceLocation dimension = ResourceLocation.tryParse(link.getString("Dimension"));
        if (dimension == null || !link.hasUUID("Id")) return null;
        ServerLevel level = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, dimension));
        if (level == null) return null;
        BlockPos pos = BlockPos.of(link.getLong("Position"));
        if (!level.hasChunkAt(pos)) level.getChunk(pos);
        return level.getEntity(link.getUUID("Id")) instanceof LivingEntity core
                && core.isAlive() && core.getTags().contains(TAG) ? core : null;
    }

    private static boolean owns(CompoundTag data, ServerPlayer player) {
        return data.hasUUID(OWNER) && data.getUUID(OWNER).equals(player.getUUID());
    }

    private static void bind(ServerPlayer player, LivingEntity core) {
        CompoundTag data = core.getPersistentData();
        if (data.hasUUID(OWNER)) return;
        CompoundTag playerData = playerData(player);
        LivingEntity previous = resolve(player, playerData.getCompound(LINK));
        if (previous != null && previous != core && owns(previous.getPersistentData(), player)) {
            player.sendSystemMessage(Component.literal("Unbind your current Life Saver Pedestal first."));
            return;
        }
        CompoundTag link = new CompoundTag();
        link.putUUID("Id", core.getUUID());
        link.putString("Dimension", player.serverLevel().dimension().location().toString());
        link.putLong("Position", core.blockPosition().asLong());
        playerData.put(LINK, link);
        data.putUUID(OWNER, player.getUUID());
        data.putString(NAME, player.getGameProfile().getName());
    }

    private static void unbind(ServerPlayer player, LivingEntity core) {
        CompoundTag data = core.getPersistentData();
        if (!owns(data, player)) return;
        CompoundTag saved = playerData(player);
        CompoundTag link = saved.getCompound(LINK);
        if (link.hasUUID("Id") && link.getUUID("Id").equals(core.getUUID())) saved.remove(LINK);
        data.remove(OWNER);
        data.remove(NAME);
    }

    private static void deposit(ServerPlayer player, CompoundTag data, boolean totems) {
        if (!owns(data, player) || active(data)) return;
        String payment = totems ? "totem" : "emerald";
        int current = data.getInt(CHARGE);
        if (current > 0 && !data.getString(PAYMENT).equals(payment)) {
            player.sendSystemMessage(Component.literal("Finish the current charge using " + data.getString(PAYMENT) + "s."));
            return;
        }
        Item currency = totems ? Items.TOTEM_OF_UNDYING : Items.EMERALD;
        int remaining = (totems ? TOTEMS : EMERALDS) - current;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining == 0) break;
            if (!stack.is(currency)) continue;
            int amount = Math.min(remaining, stack.getCount());
            stack.shrink(amount);
            remaining -= amount;
            current += amount;
        }
        if (current == data.getInt(CHARGE)) {
            player.sendSystemMessage(Component.literal("No " + payment + "s in your inventory."));
            return;
        }
        data.putInt(CHARGE, current);
        data.putString(PAYMENT, payment);
        player.getInventory().setChanged();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void save(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CompoundTag saved = playerData(player);
        if (!saved.contains(LINK)) return;
        LivingEntity core = resolve(player, saved.getCompound(LINK));
        if (core == null) return;
        CompoundTag data = core.getPersistentData();
        if (!owns(data, player) || !active(data) || !(core.level() instanceof ServerLevel level)) return;
        Vec3 landing = safeLanding(level, core, player);
        if (landing == null) return;

        data.remove(CHARGE);
        data.remove(PAYMENT);
        updateDisplay(level, core);
        event.setCanceled(true);
        player.stopRiding();
        player.setHealth(1.0F);
        player.clearFire();
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        player.teleportTo(level, landing.x, landing.y, landing.z, player.getYRot(), 0);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
        level.broadcastEntityEvent(player, (byte) 35);
        level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.2F, 1.0F);
        player.server.getPlayerList().broadcastSystemMessage(Component.literal(
                player.getGameProfile().getName() + " was saved by their Life Saver Pedestal!").withStyle(ChatFormatting.GOLD), false);
    }

    private static Vec3 safeLanding(ServerLevel level, LivingEntity core, ServerPlayer player) {
        BlockPos center = core.blockPosition();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int distance = 1; distance <= 3; distance++) {
                BlockPos pos = center.relative(side, distance);
                Vec3 feet = Vec3.atBottomCenterOf(pos);
                if (level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos)
                        && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                        && level.getFluidState(pos).isEmpty() && level.getFluidState(pos.above()).isEmpty()
                        && level.noCollision(player, player.getBoundingBox().move(feet.subtract(player.position())))) return feet;
            }
        }
        return null;
    }

    private static final class Menu extends ChestMenu {
        private final SimpleContainer buttons;
        private final ServerPlayer player;
        private final LivingEntity core;

        Menu(int id, Inventory inventory, ServerPlayer player, LivingEntity core) {
            this(id, inventory, player, core, new SimpleContainer(27));
        }

        private Menu(int id, Inventory inventory, ServerPlayer player, LivingEntity core, SimpleContainer buttons) {
            super(MenuType.GENERIC_9x3, id, inventory, buttons, 3);
            this.buttons = buttons;
            this.player = player;
            this.core = core;
            refresh();
        }

        private void refresh() {
            CompoundTag data = core.getPersistentData();
            buttons.clearContent();
            button(4, Items.RESPAWN_ANCHOR, status(core));
            if (!data.hasUUID(OWNER)) {
                button(11, Items.LIME_DYE, "Yes, bind this pedestal to me");
                button(15, Items.GRAY_DYE, "Cancel");
            } else if (owns(data, player)) {
                if (!active(data)) {
                    button(11, Items.EMERALD, "Deposit emeralds (300 total)");
                    button(13, Items.TOTEM_OF_UNDYING, "Deposit totems (2 total)");
                }
                button(15, Items.RED_DYE, "Unbind");
            }
        }

        private void button(int slot, Item item, String text) {
            ItemStack stack = new ItemStack(item);
            stack.setHoverName(Component.literal(text));
            buttons.setItem(slot, stack);
        }

        @Override
        public boolean stillValid(Player viewer) {
            return viewer == player && core.isAlive() && player.level() == core.level() && player.distanceToSqr(core) <= 64;
        }

        @Override
        public void clicked(int slot, int button, ClickType click, Player viewer) {
            if (!stillValid(viewer) || click != ClickType.PICKUP || button != 0
                    || slot < 0 || slot >= buttons.getContainerSize() || buttons.getItem(slot).isEmpty()) return;
            CompoundTag data = core.getPersistentData();
            if (slot == 15 && !data.hasUUID(OWNER)) {
                player.closeContainer();
                return;
            }
            if (slot == 11 && !data.hasUUID(OWNER)) bind(player, core);
            else if (slot == 11) deposit(player, data, false);
            else if (slot == 13) deposit(player, data, true);
            else if (slot == 15) unbind(player, core);
            refresh();
            updateDisplay(player.serverLevel(), core);
            broadcastChanges();
        }
    }
}
