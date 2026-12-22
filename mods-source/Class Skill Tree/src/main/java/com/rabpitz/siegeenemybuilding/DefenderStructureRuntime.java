package com.rabpitz.siegeenemybuilding;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import com.rabpitz.classskilltree.server.WarriorRework;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;

@Mod.EventBusSubscriber(modid = com.rabpitz.classskilltree.ClassSkillTree.MOD_ID)
public final class DefenderStructureRuntime {
    public static final String RUNTIME = "PVERuntimeBuilding";
    private static final String TYPE_KEY = "DB_StructureType";
    private static final String SNAPSHOT_KEY = "DB_TerrainSnapshot";
    private static final String DEPLOYED = "DB_RuntimeDeployed";
    private static final String LEGACY_MANAGED = "PVELegacyTerrainManaged";
    private static final String RESTORE_PENDING = "PVELegacyRestorePending";
    private static final String INFERNO_BLUEPRINT = "DB_InfernoBlueprintV2";
    private static final int INFERNO_RAMP_TICKS = 160;
    private static final int INFERNO_DAMAGE_INTERVAL = 10;
    private static final ResourceKey<DamageType> INFERNO_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation("classskilltree", "inferno_beam"));
    private static final Random RANDOM = new Random();
    private static final Map<UUID, LegacyCapture> LEGACY_CAPTURES = new HashMap<>();
    private static final Map<String, StructureType> ITEM_TYPES = new HashMap<>();
    private static final Map<String, TrapType> TRAP_ITEMS = new HashMap<>();
    private static final Map<ServerLevel, Placement> PLACEMENTS = new WeakHashMap<>();
    private static final String CONTRACT_KEY = "DB_OriginalContract";
    private static final String PLACER_KEY = "DB_ContractPlacer";
    private static final String CREATIVE_KEY = "DB_ContractCreative";

    private record Placement(long tick, BlockPos pos, String tag, UUID placer, ItemStack stack, boolean creative) {}

    static {
        for (StructureType type : StructureType.values()) {
            if (!type.legacy) ITEM_TYPES.put(type.itemTag, type);
        }
        for (TrapType type : TrapType.values()) TRAP_ITEMS.put(type.itemTag, type);
    }

    private DefenderStructureRuntime() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void rememberContract(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getItemStack().is(Items.ARMOR_STAND)) return;
        ServerLevel level = player.serverLevel();
        var entityTag = event.getItemStack().getTagElement("EntityTag");
        if (entityTag == null) return;
        var tags = entityTag.getList("Tags", Tag.TAG_STRING);
        for (int i = 0; i < tags.size(); i++) {
            String tag = tags.getString(i);
            if (!ITEM_TYPES.containsKey(tag) && !TRAP_ITEMS.containsKey(tag)) continue;
            var context = new net.minecraft.world.item.context.BlockPlaceContext(player, event.getHand(), event.getItemStack(), event.getHitVec());
            PLACEMENTS.put(level, new Placement(level.getGameTime(), context.getClickedPos(), tag,
                    player.getUUID(), event.getItemStack().copyWithCount(1), player.getAbilities().instabuild));
            return;
        }
    }

    @SubscribeEvent
    public static void captureContract(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ArmorStand marker)) return;
        Placement placement = PLACEMENTS.get(level);
        if (placement == null || placement.tick() != level.getGameTime() || !placement.pos().equals(marker.blockPosition())
                || !marker.getTags().contains(placement.tag())) return;
        PLACEMENTS.remove(level);
        var data = marker.getPersistentData();
        data.put(CONTRACT_KEY, placement.stack().save(new CompoundTag()));
        data.putUUID(PLACER_KEY, placement.placer());
        data.putBoolean(CREATIVE_KEY, placement.creative());
    }

    private static void rejectPlacement(ServerLevel level, ArmorStand marker, String itemTag, String name, String reason) {
        var data = marker.getPersistentData();
        if (data.getBoolean(CREATIVE_KEY)) {
            notifyNearby(level, marker.position(), reason, ChatFormatting.RED);
            marker.discard();
            return;
        }
        ItemStack contract = ItemStack.of(data.getCompound(CONTRACT_KEY));
        if (contract.isEmpty()) {
            contract = new ItemStack(Items.ARMOR_STAND);
            contract.setHoverName(Component.literal(name));
            var entity = contract.getOrCreateTagElement("EntityTag");
            var tags = new ListTag();
            tags.add(net.minecraft.nbt.StringTag.valueOf(itemTag));
            entity.put("Tags", tags);
            entity.putBoolean("Invisible", true);
            entity.putBoolean("Marker", true);
            entity.putBoolean("NoGravity", true);
        }
        ServerPlayer placer = data.hasUUID(PLACER_KEY) ? level.getServer().getPlayerList().getPlayer(data.getUUID(PLACER_KEY)) : null;
        if (data.hasUUID("DB_ContractCompanion") && level.getEntity(data.getUUID("DB_ContractCompanion"))
                instanceof com.talhanation.recruits.entities.AbstractRecruitEntity companion && companion.isAlive()) {
            contract = companion.getInventory().addItem(contract);
            if (!contract.isEmpty()) companion.spawnAtLocation(contract);
        } else if (placer != null) {
            placer.getInventory().add(contract);
            if (!contract.isEmpty()) placer.drop(contract, false, true);
            placer.displayClientMessage(Component.literal(reason + " Contract returned.").withStyle(ChatFormatting.RED), false);
        } else {
            ItemEntity drop = new ItemEntity(level, marker.getX(), marker.getY() + 0.35, marker.getZ(), contract);
            if (data.hasUUID(PLACER_KEY)) drop.setTarget(data.getUUID(PLACER_KEY));
            drop.setDefaultPickUpDelay();
            if (!level.addFreshEntity(drop)) return;
            notifyNearby(level, marker.position(), reason + " Contract dropped.", ChatFormatting.RED);
        }
        marker.discard();
    }

    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("defenderstructure")
                .then(Commands.literal("soul")
                        .then(Commands.literal("recall").executes(ctx -> useNearestMonolith(ctx.getSource().getPlayerOrException(), 0)))
                        .then(Commands.literal("aegis").executes(ctx -> useNearestMonolith(ctx.getSource().getPlayerOrException(), 1)))
                        .then(Commands.literal("rupture").executes(ctx -> useNearestMonolith(ctx.getSource().getPlayerOrException(), 2))))
                .then(Commands.literal("legacy_capture").requires(source -> source.hasPermission(2))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 12))
                                .then(Commands.argument("down", IntegerArgumentType.integer(0, 8))
                                        .then(Commands.argument("up", IntegerArgumentType.integer(1, 24))
                                                .executes(ctx -> captureLegacy(ctx.getSource(),
                                                        IntegerArgumentType.getInteger(ctx, "radius"),
                                                        IntegerArgumentType.getInteger(ctx, "down"),
                                                        IntegerArgumentType.getInteger(ctx, "up")))))))
                .then(Commands.literal("legacy_bind").requires(source -> source.hasPermission(2))
                        .executes(ctx -> bindLegacy(ctx.getSource())))
                .then(Commands.literal("audit").requires(source -> source.hasPermission(2)).executes(ctx -> audit(ctx.getSource().getPlayerOrException())))
                .then(Commands.literal("audit-pedestal")
                        .requires(source -> source.getEntity() == null && source.hasPermission(2)
                                && source.getServer().getPlayerList().getPlayers().isEmpty())
                        .executes(ctx -> {
                            try {
                                return auditPedestal(ctx.getSource());
                            } catch (RuntimeException | LinkageError failure) {
                                org.slf4j.LoggerFactory.getLogger(DefenderStructureRuntime.class).error("Pedestal audit failed", failure);
                                return 0;
                            }
                        }))
                .then(Commands.literal("audit-emplacements")
                        .requires(source -> source.getEntity() == null && source.hasPermission(2)
                                && source.getServer().getPlayerList().getPlayers().isEmpty())
                        .executes(ctx -> auditEmplacements(ctx.getSource()))));
    }

    public static void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        long tick = server.overworld().getGameTime();
        for (ServerLevel level : server.getAllLevels()) {
            processPendingRestores(level, tick);
            if (tick % 10L == 0L) tickChapelMages(level, tick);
            if (tick % 10L == 0L) processDeploymentMarkers(level);
            if (tick % 5L == 0L) tickTraps(level, tick);
            if (tick % 20L == 0L) {
                tickStructures(level, tick);
                for (LivingEntity skyhook : loaded(level, LivingEntity.class, core ->
                        core.isAlive() && core.getTags().contains("PVEAirRepeller") && !core.getTags().contains(RUNTIME)))
                    tickAirRepeller(level, skyhook);
            }
        }
    }

    public static void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) return;
        if (target.getPersistentData().getLong("DB_LastLightWard") > level.getGameTime()
                && event.getSource().getEntity() instanceof LivingEntity source && source.getTags().contains("PVEEnemy"))
            event.setAmount(event.getAmount() * (sanctuaryObjective(target) ? .35F : .55F));
        if (!target.getTags().contains(RUNTIME)) return;
        Entity attacker = event.getSource().getEntity();
        if (attacker == null || (!(attacker instanceof net.minecraft.world.entity.player.Player)
                && !attacker.getTags().contains("PVEEnemy"))) {
            event.setCanceled(true);
            return;
        }
        target.getPersistentData().putLong("DB_LastDamage", target.level().getGameTime());
    }

    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        LivingEntity dead = event.getEntity();
        if (dead.getTags().contains(RUNTIME)) {
            if (dead.getTags().contains(LifeSaverPedestal.TAG)) {
                for (Entity passenger : dead.getPassengers()) {
                    if (passenger.getTags().contains("PVELifeSaverLabel")) passenger.discard();
                }
            }
            restoreTerrain(level, dead);
            cleanupLinkedUnits(level, dead.getUUID());
            return;
        }
        if (dead.getTags().contains(LEGACY_MANAGED)) {
            queueLegacyRestore(level, dead);
        }
        if (isDefenderElite(dead)) recordLastAlliedElite(level, dead);
        if (dead.getTags().contains("PVEEnemy")) addSoulCharge(level, dead);
    }

    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)
                || !(event.getTarget() instanceof LivingEntity core) || !core.getTags().contains(RUNTIME)) return;
        StructureType type = typeOf(core);
        if (type == null) return;
        if (type == StructureType.SOUL_MONOLITH) {
            event.setCanceled(true);
            showSoulMenu(player, core);
        } else if (type == StructureType.MUSTER_BELL) {
            event.setCanceled(true);
            startMuster(player, core);
        } else if (type == StructureType.LIFE_SAVER) {
            event.setCanceled(true);
            LifeSaverPedestal.open(player, core);
        }
    }

    private static void processDeploymentMarkers(ServerLevel level) {
        for (ArmorStand marker : loaded(level, ArmorStand.class, stand -> stand.isAlive() && !stand.getTags().isEmpty())) {
            StructureType structure = null;
            TrapType trap = null;
            for (String entityTag : marker.getTags()) {
                if (structure == null) structure = ITEM_TYPES.get(entityTag);
                if (trap == null) trap = TRAP_ITEMS.get(entityTag);
            }
            if (structure != null) deployStructure(level, marker, structure);
            else if (trap != null) deployTrap(level, marker, trap);
        }
    }

    private static void deployStructure(ServerLevel level, ArmorStand marker, StructureType type) {
        BlockPos center = probeGround(level, marker.blockPosition(), type.radius);
        if (center == null) {
            rejectPlacement(level, marker, type.itemTag, type.display, "Placement rejected: water, lava, or terrain slope is too steep.");
            return;
        }
        if ((type == StructureType.ARCANE_BATTERY || type == StructureType.SOUL_MONOLITH)
                && hasTypeWithin(level, center, type, 40.0D)) {
            rejectPlacement(level, marker, type.itemTag, type.display, type.display + " requires 40 blocks of separation.");
            return;
        }
        if (type == StructureType.GATEWRIGHT && nearestGate(level, Vec3.atCenterOf(center), 20.0D) == null) {
            rejectPlacement(level, marker, type.itemTag, type.display, "Gatewright Workshop must be within 20 blocks of a living gate.");
            return;
        }

        Sniffer core = EntityType.SNIFFER.create(level);
        if (core == null) return;
        core.moveTo(center.getX() + 0.5D, center.getY() + 1.0D, center.getZ() + 0.5D, marker.getYRot(), 0.0F);
        configureCore(level, core, type);
        Map<BlockPos, BlockState> blueprint = buildBlueprint(level, center, type);
        if (isInferno(type) && blueprint.keySet().stream().anyMatch(pos -> !canPlaceInfernoBlock(level, pos))) {
            rejectPlacement(level, marker, type.itemTag, type.display, "Placement rejected: clear the space above the Inferno Tower.");
            return;
        }
        if (isInferno(type)) core.getPersistentData().putBoolean(INFERNO_BLUEPRINT, true);
        if (marker.getPersistentData().hasUUID("DB_ContractCompanion")) {
            core.getPersistentData().putUUID("DB_ContractCompanion", marker.getPersistentData().getUUID("DB_ContractCompanion"));
        }
        if (!level.addFreshEntity(core)) {
            rejectPlacement(level, marker, type.itemTag, type.display, "Placement rejected: the structure could not spawn.");
            return;
        }
        placeWithSnapshot(level, core, blueprint);
        marker.discard();
        announce(level, type.display.toUpperCase(Locale.ROOT), "Defender structure deployed", type.color);
        level.playSound(null, center, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.6F, 0.72F);
    }

    private static int auditPedestal(net.minecraft.commands.CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos center = BlockPos.containing(source.getPosition());
        ArmorStand marker = EntityType.ARMOR_STAND.create(level);
        if (marker == null) throw new IllegalStateException("Audit marker missing.");
        marker.moveTo(center.getX() + .5, center.getY(), center.getZ() + .5);
        deployStructure(level, marker, StructureType.LIFE_SAVER);
        LivingEntity core = level.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(3),
                        e -> e.getTags().contains(LifeSaverPedestal.TAG))
                .stream().findFirst().orElseThrow(() -> new IllegalStateException("Audit pedestal did not deploy."));
        var attacker = EntityType.ZOMBIE.create(level);
        if (attacker == null) throw new IllegalStateException("Audit attacker missing.");
        try {
            LifeSaverPedestal.updateDisplay(level, core);
            if (core.getHealth() != 500 || core.getPassengers().size() != 1)
                throw new IllegalStateException("Audit pedestal health or label missing.");
            attacker.addTag("PVEEnemy");
            attacker.moveTo(core.getX() + 3, core.getY(), core.getZ());
            if (!level.addFreshEntity(attacker)) throw new IllegalStateException("Audit attacker could not spawn.");
            guideEnemies(level, core, 0L);
            if (attacker.getTarget() != core)
                throw new IllegalStateException("Audit enemy did not target pedestal.");
            if (!core.hurt(level.damageSources().mobAttack(attacker), 5) || core.getHealth() >= 500 || !core.isAlive())
                throw new IllegalStateException("Audit enemy did not damage pedestal. HP: " + core.getHealth());
            core.hurt(level.damageSources().mobAttack(attacker), 10_000);
            if (core.isAlive() || core.isVehicle() || !level.getBlockState(center.below()).is(Blocks.STONE))
                throw new IllegalStateException("Audit pedestal destruction did not clear its label and restore terrain.");
            source.sendSuccess(() -> Component.literal("Pedestal audit passed: deploy, 500 HP, enemy targeting, damage and terrain cleanup."), false);
            return 1;
        } finally {
            attacker.discard();
            if (core.isAlive()) {
                for (Entity passenger : core.getPassengers()) passenger.discard();
                restoreTerrain(level, core);
                core.discard();
            }
        }
    }

    private static int auditEmplacements(net.minecraft.commands.CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos origin = BlockPos.containing(source.getPosition());
        var target = EntityType.ZOMBIE.create(level);
        var objective = EntityType.SHEEP.create(level);
        var inferno = EntityType.SNIFFER.create(level);
        var sanctuary = EntityType.SNIFFER.create(level);
        var trap = EntityType.ARMOR_STAND.create(level);
        if (target == null || objective == null || inferno == null || sanctuary == null || trap == null) return 0;
        try {
            Vec3 start = Vec3.atBottomCenterOf(origin);
            inferno.setPos(start);
            sanctuary.setPos(start.add(-5, 0, 0));
            target.setPos(start.add(7, 0, 0));
            objective.setPos(start.add(-7, 0, 0));
            trap.setPos(start.add(7, 0, 0));
            target.addTag("PVEEnemy");
            objective.addTag("PVEGate");
            objective.setHealth(3);
            if (!level.addFreshEntity(target) || !level.addFreshEntity(objective)) throw new IllegalStateException("Audit targets unavailable");
            long now = level.getGameTime();
            configureCore(level, inferno, StructureType.INFERNO_3);
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
            target.setHealth(100);
            long firstBeamTick = now + Math.floorMod(-now - inferno.getId(), 6);
            tickInferno(level, inferno, 3, firstBeamTick);
            float healthAfterFirstTick = target.getHealth();
            if (healthAfterFirstTick >= 100 || inferno.getPersistentData().getInt("DB_InfernoHeat") != 1)
                throw new IllegalStateException("Inferno did not lock or deal opening damage");
            for (int elapsed = 1; elapsed < INFERNO_DAMAGE_INTERVAL; elapsed++) {
                tickInferno(level, inferno, 3, firstBeamTick + elapsed);
                if (target.getHealth() != healthAfterFirstTick)
                    throw new IllegalStateException("Inferno damaged its target before the tenth tick");
            }
            tickInferno(level, inferno, 3, firstBeamTick + INFERNO_DAMAGE_INTERVAL);
            if (target.getHealth() >= healthAfterFirstTick
                    || inferno.getPersistentData().getInt("DB_InfernoHeat") != INFERNO_DAMAGE_INTERVAL + 1)
                throw new IllegalStateException("Inferno failed to pulse while maintaining lock and heat");
            for (StructureType tier : List.of(StructureType.INFERNO_1, StructureType.INFERNO_2, StructureType.INFERNO_3)) {
                Map<BlockPos, BlockState> plan = buildBlueprint(level, origin.below(), tier);
                if (plan.isEmpty() || plan.keySet().stream().anyMatch(pos -> pos.getY() < origin.getY()))
                    throw new IllegalStateException("Inferno blueprint replaces floor");
                int rank = tier.tier;
                int minimum = rank == 1 ? 1 : rank == 2 ? 5 : 10;
                int maximum = rank == 1 ? 300 : rank == 2 ? 500 : 800;
                if (infernoDamage(rank, 0) != minimum || infernoDamage(rank, INFERNO_RAMP_TICKS) != maximum
                        || infernoDamage(rank, 80) <= minimum || infernoDamage(rank, 80) >= maximum)
                    throw new IllegalStateException("Inferno damage curve mismatch");
            }
            tickSanctuary(level, sanctuary, now);
            if (objective.getHealth() <= 3 || objective.getPersistentData().getLong("DB_LastLightWard") <= now)
                throw new IllegalStateException("Sanctuary did not heal and shield the damaged gate");
            deployTrap(level, trap, TrapType.REARMING_BOMB);
            triggerTrap(level, trap, TrapType.REARMING_BOMB, List.of(target), now);
            if (trap.isRemoved() || trap.getPersistentData().getLong("DB_TrapReady") != now + 1800)
                throw new IllegalStateException("Reusable bomb did not enter its rearming cooldown");
            source.sendSuccess(() -> Component.literal("Emplacements audit passed: Inferno lock and heat, Sanctuary gate heal and ward, reusable bomb cooldown."), false);
            return 1;
        } catch (RuntimeException | LinkageError failure) {
            org.slf4j.LoggerFactory.getLogger(DefenderStructureRuntime.class).error("Emplacements audit failed", failure);
            return 0;
        } finally {
            if (trap.getTags().contains("PVERuntimeTrap")) removeTrap(level, trap);
            target.discard();
            objective.discard();
            inferno.discard();
            sanctuary.discard();
        }
    }

    private static void configureCore(ServerLevel level, Sniffer core, StructureType type) {
        core.addTag(RUNTIME);
        core.addTag(type.coreTag);
        core.addTag("PVEBuilding");
        if (type.advanced) core.addTag("PVEAdvancedBuilding");
        core.addTag("PVEDefender");
        core.getPersistentData().putString(TYPE_KEY, type.name());
        core.getPersistentData().putBoolean(DEPLOYED, true);
        core.getPersistentData().putBoolean("DB_Blueprint20261211", true);
        core.setInvisible(true);
        core.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
        core.setNoAi(true);
        core.setNoGravity(true);
        core.setPersistenceRequired();
        core.setSilent(true);
        AttributeInstance maxHealth = core.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) maxHealth.setBaseValue(type.hp);
        core.setHealth((float) type.hp);
        core.setCustomName(Component.literal(type.display + "  " + (int) type.hp + " HP").withStyle(type.color, ChatFormatting.BOLD));
        core.setCustomNameVisible(true);
        if (level.getScoreboard().getPlayerTeam("Defender") != null) {
            level.getScoreboard().addPlayerToTeam(core.getScoreboardName(), level.getScoreboard().getPlayerTeam("Defender"));
        }
        if (type.campCap > 0) core.getPersistentData().putLong("DB_NextCampSpawn", level.getGameTime() + 600L);
        if (type == StructureType.MUSTER_BELL) core.getPersistentData().putLong("DB_BellReady", level.getGameTime());
        if (type == StructureType.SOUL_MONOLITH) core.getPersistentData().putInt("DB_SoulCharge", 0);
    }

    private static void tickStructures(ServerLevel level, long tick) {
        List<LivingEntity> cores = loaded(level, LivingEntity.class, entity -> entity.isAlive() && entity.getTags().contains(RUNTIME));
        for (LivingEntity core : cores) {
            StructureType type = typeOf(core);
            if (type == null) continue;
            if (type.legacy) {
                migrateLegacyCore(level, core, type);
                continue;
            }
            if (type == StructureType.LIFE_SAVER || type == StructureType.OBSERVATORY) refreshBlueprint(level, core, type);
            if (type == StructureType.LIFE_SAVER) LifeSaverPedestal.updateDisplay(level, core);
            else if (!type.advanced) updateCoreName(core, type, tick);
            if (type.campCap > 0) tickCamp(level, core, type, tick);
            switch (type) {
                case ARCHER_1, ARCHER_2, ARCHER_3 -> tickArcherTower(level, core, type, tick);
                case WIZARD_1, WIZARD_2, WIZARD_3 -> tickWizardTower(level, core, type, tick);
                case HYMN_1, HYMN_2, HYMN_3 -> tickHymn(level, core, type);
                case MORTAR_1, MORTAR_2, MORTAR_3 -> tickMortar(level, core, type, tick);
                case GIANT_XBOW, FIRE_XBOW, ICE_XBOW -> tickXbow(level, core, type, tick);
                case AIR_REPELLER -> tickAirRepeller(level, core);
                case ITEM_COLLECTOR -> tickCollector(level, core);
                case GENERATOR_1, GENERATOR_2, GENERATOR_3 -> tickGenerator(level, core, type, tick);
                case SANCTUARY -> tickSanctuary(level, core, tick);
                case MUSTER_BELL -> tickMuster(level, core, tick);
                case SOUL_MONOLITH -> tickMonolith(level, core);
                case BASTION -> tickBastionAura(level, core);
                default -> {
                }
            }
            guideEnemies(level, core, tick);
        }
    }

    private static void migrateLegacyCore(ServerLevel level, LivingEntity core, StructureType type) {
        BlockPos markerPos = core.blockPosition();
        float yaw = core.getYRot();
        restoreTerrain(level, core);
        cleanupLinkedUnits(level, core.getUUID());
        core.discard();

        ArmorStand marker = EntityType.ARMOR_STAND.create(level);
        if (marker == null) return;
        marker.moveTo(markerPos.getX() + 0.5D, markerPos.getY(), markerPos.getZ() + 0.5D, yaw, 0.0F);
        marker.addTag(type.itemTag);
        marker.setInvisible(true);
        marker.setNoGravity(true);
        level.addFreshEntity(marker);
        notifyNearby(level, Vec3.atCenterOf(markerPos), type.display + " restored to its original legacy design.", ChatFormatting.GREEN);
    }

    private static void updateCoreName(LivingEntity core, StructureType type, long tick) {
        String extra = "";
        CompoundTag data = core.getPersistentData();
        if (type == StructureType.SANCTUARY) {
            long until = data.getLong("DB_SanctuaryUntil");
            extra = until > tick ? " | Ward " + ((until - tick + 19) / 20) + "s"
                    : data.contains("DB_SanctuaryWave") && data.getInt("DB_SanctuaryWave") == score((ServerLevel) core.level(), "#Wave", "PVE")
                    ? " | Spent this wave" : " | Ready";
        } else if (type == StructureType.SOUL_MONOLITH) extra = " | Soul " + data.getInt("DB_SoulCharge") + "/100";
        else if (type == StructureType.MUSTER_BELL) {
            long left = Math.max(0L, data.getLong("DB_BellReady") - tick);
            extra = left == 0L ? " | READY" : " | " + ((left + 19L) / 20L) + "s";
        } else if (type.campCap > 0) extra = " | Units " + linkedCount((ServerLevel) core.level(), core.getUUID()) + "/" + type.campCap;
        Component name = Component.literal(type.display + "  " + Mth.ceil(core.getHealth()) + "/" + Mth.ceil(core.getMaxHealth()) + " HP" + extra)
                .withStyle(type.color, ChatFormatting.BOLD);
        if (!name.equals(core.getCustomName())) core.setCustomName(name);
    }

    private static void guideEnemies(ServerLevel level, LivingEntity core, long tick) {
        if (tick % 40L != 0L) return;
        for (Mob enemy : level.getEntitiesOfClass(Mob.class, core.getBoundingBox().inflate(24.0D),
                mob -> mob.isAlive() && mob.getTags().contains("PVEEnemy"))) {
            LivingEntity target = enemy.getTarget();
            if (target == null || !target.isAlive() || enemy.distanceToSqr(core) < enemy.distanceToSqr(target) * 0.72D) {
                enemy.setTarget(core);
                enemy.getNavigation().moveTo(core, 1.0D);
            }
        }
    }

    private static void tickArcherTower(ServerLevel level, LivingEntity core, StructureType type, long tick) {
        int tier = type.tier;
        if (tick % Math.max(20, 48 - tier * 6) != 0L) return;
        LivingEntity target = nearestEnemy(level, core.position(), 34.0D + tier * 6.0D);
        if (target == null) return;
        target.hurt(level.damageSources().arrow(null, core), 4.0F + tier * 2.5F);
        beam(level, core.position().add(0, 4.5, 0), target.position().add(0, target.getBbHeight() * 0.5, 0), net.minecraft.core.particles.ParticleTypes.CRIT);
        level.playSound(null, core.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.BLOCKS, 1.1F, 0.8F + tier * 0.1F);
    }

    private static void tickWizardTower(ServerLevel level, LivingEntity core, StructureType type, long tick) {
        if (tick % Math.max(30, 70 - type.tier * 8) != 0L) return;
        LivingEntity target = nearestEnemy(level, core.position(), 30.0D + type.tier * 5.0D);
        if (target == null) return;
        target.hurt(level.damageSources().magic(), 6.0F + type.tier * 3.0F);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, Math.min(2, type.tier - 1)));
        beam(level, core.position().add(0, 5.0, 0), target.position().add(0, 1.0, 0), net.minecraft.core.particles.ParticleTypes.ENCHANT);
        level.playSound(null, target.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.BLOCKS, 1.25F, 1.25F);
    }

    private static void tickHymn(ServerLevel level, LivingEntity core, StructureType type) {
        int duration = 50;
        int amp = Math.max(0, type.tier - 1);
        for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(9.0D + type.tier * 2.0D), DefenderStructureRuntime::isDefender)) {
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, duration, Math.min(1, amp), true, false));
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, Math.min(1, amp), true, false));
        }
    }

    private static void tickMortar(ServerLevel level, LivingEntity core, StructureType type, long tick) {
        int interval = Math.max(80, 180 - type.tier * 25);
        if (tick % interval != 0L) return;
        LivingEntity target = nearestEnemy(level, core.position(), 48.0D);
        if (target == null) return;
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.5D, target.getZ(), 4, 1.1D, 0.4D, 1.1D, 0.05D);
        for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.0D + type.tier), e -> e.isAlive() && e.getTags().contains("PVEEnemy"))) {
            enemy.hurt(level.damageSources().explosion(null), 9.0F + type.tier * 5.0F);
        }
        level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.8F, 0.72F);
    }

    private static void tickXbow(ServerLevel level, LivingEntity core, StructureType type, long tick) {
        if (tick % 55L != 0L) return;
        LivingEntity target = nearestEnemy(level, core.position(), 52.0D);
        if (target == null) return;
        float damage = type == StructureType.GIANT_XBOW ? 18.0F : 15.0F;
        target.hurt(level.damageSources().arrow(null, core), damage);
        if (type == StructureType.FIRE_XBOW) target.setSecondsOnFire(7);
        if (type == StructureType.ICE_XBOW) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
        beam(level, core.position().add(0, 2.6, 0), target.position().add(0, 1.0, 0),
                type == StructureType.FIRE_XBOW ? net.minecraft.core.particles.ParticleTypes.FLAME : net.minecraft.core.particles.ParticleTypes.SNOWFLAKE);
        level.playSound(null, core.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.BLOCKS, 1.5F, 0.62F);
    }

    private static void tickAirRepeller(ServerLevel level, LivingEntity core) {
        for (LivingEntity craft : level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(38, 48, 38),
                e -> e.isAlive() && e.getTags().contains("PVEEnemy") && e.getTags().contains("PVERaidSpecialAir")
                        && e.position().subtract(core.position()).horizontalDistanceSqr() <= 38 * 38)) {
            craft.getPersistentData().putLong("PVESkyhookUntil", level.getGameTime() + 22);
            craft.getPersistentData().putLong("PVESkyhookOrigin", core.blockPosition().asLong());
        }
    }

    static void tickInfernoCore(Sniffer core, ServerLevel level) {
        if (!core.isAlive() || !core.getTags().contains(RUNTIME)) return;
        StructureType type = typeOf(core);
        if (!isInferno(type)) return;

        long tick = level.getGameTime();
        if (!core.getPersistentData().getBoolean(INFERNO_BLUEPRINT) && tick % 20 == 0)
            refreshInfernoBlueprint(level, core, type);
        tickInferno(level, core, type.tier, tick);
    }

    private static boolean isInferno(StructureType type) {
        return type == StructureType.INFERNO_1 || type == StructureType.INFERNO_2 || type == StructureType.INFERNO_3;
    }

    private static void tickInferno(ServerLevel level, LivingEntity core, int tier, long tick) {
        CompoundTag data = core.getPersistentData();
        double range = 16 + tier * 5;
        Vec3 from = core.position().add(0, infernoCrownHeight(tier) + .25, 0);
        LivingEntity target = data.hasUUID("DB_InfernoLock")
                && level.getEntity(data.getUUID("DB_InfernoLock")) instanceof LivingEntity locked
                && infernoTarget(level, core, from, locked, range) ? locked : null;
        int heat = target != null && data.contains("DB_InfernoLastTick", Tag.TAG_LONG)
                && data.getLong("DB_InfernoLastTick") == tick - 1 ? data.getInt("DB_InfernoHeat") : 0;
        if (target == null) {
            boolean lostLock = data.hasUUID("DB_InfernoLock");
            data.remove("DB_InfernoLock");
            data.remove("DB_InfernoHeat");
            if (!lostLock && Math.floorMod(tick + core.getId(), 6) != 0) return;

            double nearest = range * range;
            for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(range),
                    e -> e.isAlive() && e.getTags().contains("PVEEnemy"))) {
                double distance = core.distanceToSqr(candidate);
                if (distance <= nearest && infernoTarget(level, core, from, candidate, range)) {
                    nearest = distance;
                    target = candidate;
                }
            }
            if (target == null) return;
            data.putUUID("DB_InfernoLock", target.getUUID());
        }
        data.putLong("DB_InfernoLastTick", tick);
        data.putInt("DB_InfernoHeat", Math.min(INFERNO_RAMP_TICKS, heat + 1));
        Vec3 end = target.getEyePosition();
        if (heat == 0 || tick >= data.getLong("DB_InfernoNextDamage")) {
            var damageType = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(INFERNO_DAMAGE);
            data.putLong("DB_InfernoNextDamage", tick + INFERNO_DAMAGE_INTERVAL);
            target.hurt(new DamageSource(damageType, core, core), infernoDamage(tier, heat));
        }

        if ((heat == 0 || Math.floorMod(tick + core.getId(), 20) == 0) && !target.fireImmune() && target.isAlive())
            target.setSecondsOnFire(2);
        if (heat == 0 || Math.floorMod(tick + core.getId(), 4) == 0) {
            Tone tone = tier == 3 ? Tone.CYAN : heat >= 80 || tier == 2 ? Tone.GOLD : Tone.ORANGE;
            float width = .08F + .12F * heat / INFERNO_RAMP_TICKS;
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> core),
                    new CombatPackets.Cue(core.getId(), from, 0F, width, Motif.PYRE, tone, 6, 6,
                            CombatPackets.INFERNO_TOWER_BEAM, CombatPackets.Motion.LINK, target.getId(), 0));
            level.sendParticles(tier == 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                    end.x, end.y, end.z, heat >= 80 ? 4 : 2, .15, .15, .15, .025);
        }
        if (heat == 0 || heat == 80 || heat == INFERNO_RAMP_TICKS - 1)
            level.playSound(null, core.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 1.2F, .65F + heat / 200F);
    }

    private static float infernoDamage(int tier, int heat) {
        int minimum = tier == 1 ? 1 : tier == 2 ? 5 : 10;
        int maximum = tier == 1 ? 300 : tier == 2 ? 500 : 800;
        float charge = Mth.clamp(heat / (float) INFERNO_RAMP_TICKS, 0, 1);
        return Mth.lerp(charge * charge * charge, minimum, maximum);
    }

    private static boolean infernoTarget(ServerLevel level, LivingEntity core, Vec3 from, LivingEntity enemy, double range) {
        if (!enemy.isAlive() || !enemy.getTags().contains("PVEEnemy") || enemy.distanceToSqr(core) > range * range)
            return false;
        BlockPos center = core.blockPosition();
        ClipContext sight = new ClipContext(from, enemy.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, core) {
            @Override
            public VoxelShape getBlockShape(BlockState state, BlockGetter world, BlockPos pos) {
                if (!state.isAir() && Math.abs(pos.getX() - center.getX()) <= 3
                        && Math.abs(pos.getZ() - center.getZ()) <= 3 && pos.getY() >= center.getY()
                        && pos.getY() <= center.getY() + 9 && isInfernoStructureBlock(level, core, state, pos)) {
                    return Shapes.empty();
                }
                return super.getBlockShape(state, world, pos);
            }
        };
        return level.clip(sight).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private static boolean isInfernoStructureBlock(ServerLevel level, LivingEntity core, BlockState state, BlockPos pos) {
        ListTag snapshots = core.getPersistentData().getList(SNAPSHOT_KEY, Tag.TAG_COMPOUND);
        long key = pos.asLong();
        for (int i = 0; i < snapshots.size(); i++) {
            CompoundTag saved = snapshots.getCompound(i);
            if (saved.getLong("Pos") == key) {
                BlockState placed = NbtUtils.readBlockState(level.registryAccess().lookupOrThrow(Registries.BLOCK),
                        saved.getCompound("Placed"));
                return sameInfernoBlock(state, placed);
            }
        }
        return false;
    }

    private static void tickCollector(ServerLevel level, LivingEntity core) {
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, core.getBoundingBox().inflate(50.0D), Entity::isAlive)) {
            Vec3 pull = core.position().add(0, 1, 0).subtract(item.position());
            if (pull.lengthSqr() < 2.0D) continue;
            item.setDeltaMovement(pull.normalize().scale(0.42D));
            item.hurtMarked = true;
        }
    }

    private static void tickGenerator(ServerLevel level, LivingEntity core, StructureType type, long tick) {
        int interval = type.tier == 1 ? 600 : type.tier == 2 ? 500 : 400;
        if (tick % interval == 0L) level.addFreshEntity(new ItemEntity(level, core.getX(), core.getY() + 1.0D, core.getZ(), new ItemStack(Items.EMERALD)));
    }

    private static void tickCamp(ServerLevel level, LivingEntity core, StructureType type, long tick) {
        CompoundTag data = core.getPersistentData();
        if (tick < data.getLong("DB_NextCampSpawn") || linkedCount(level, core.getUUID()) >= type.campCap) return;
        data.putLong("DB_NextCampSpawn", tick + 600L);
        spawnCampUnit(level, core, type);
    }

    private static void spawnCampUnit(ServerLevel level, LivingEntity core, StructureType type) {
        UnitKind kind;
        if (type == StructureType.BASTION) {
            int roll = RANDOM.nextInt(100);
            kind = roll < 38 ? UnitKind.RECRUIT : roll < 68 ? UnitKind.KNIGHT : roll < 90 ? UnitKind.ARCHER : roll < 96 ? UnitKind.HEALER : UnitKind.CAPTAIN;
        } else if (type == StructureType.RECRUIT_CAMP) kind = RANDOM.nextInt(4) == 0 ? UnitKind.ARCHER : UnitKind.RECRUIT;
        else if (type == StructureType.MAGE_CHAPEL) kind = switch (RANDOM.nextInt(3)) {
            case 0 -> UnitKind.FIRE_MAGE;
            case 1 -> UnitKind.FROST_MAGE;
            default -> UnitKind.THUNDER_MAGE;
        };
        else if (type == StructureType.CAVALRY_STABLE) kind = UnitKind.CAVALRY;
        else kind = RANDOM.nextInt(100) < 8 ? UnitKind.JUGGERNAUT : UnitKind.GUARDIAN;

        ResourceLocation id = new ResourceLocation("recruits", kind == UnitKind.ARCHER ? "bowman" : kind == UnitKind.CAVALRY ? "horseman" : kind == UnitKind.GUARDIAN || kind == UnitKind.JUGGERNAUT || kind == UnitKind.CAPTAIN || kind == UnitKind.KNIGHT ? "recruit_shieldman" : "recruit");
        EntityType<?> entityType = ForgeRegistries.ENTITY_TYPES.getValue(id);
        if (entityType == null) return;
        Entity made = entityType.create(level);
        if (!(made instanceof Mob unit)) return;
        BlockPos spawn = findCampSpawn(level, core.blockPosition(), Math.max(5, type.radius - 2));
        unit.moveTo(spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, RANDOM.nextFloat() * 360.0F, 0.0F);
        unit.addTag("PVEDefender");
        unit.addTag("PVEBoughtUnit");
        unit.addTag(kind.tag);
        if (kind == UnitKind.HEALER) {
            unit.addTag("PVEHolyMage");
            unit.addTag("PVENewMage");
        } else if (isElementMage(kind)) {
            String element = kind == UnitKind.FIRE_MAGE ? "fire" : kind == UnitKind.FROST_MAGE ? "frost" : "thunder";
            unit.addTag("PVEMage");
            unit.addTag("PVEChapelElementMage");
            unit.getPersistentData().putString("DB_MageElement", element);
            unit.getPersistentData().putLong("DB_NextMageCast", level.getGameTime() + 40L);
            unit.addTag("PVENewMage");
        }
        unit.getPersistentData().putUUID("DB_CampCore", core.getUUID());
        String origin = switch (type) {
            case BASTION -> "Bastion";
            case RECRUIT_CAMP -> "Camp";
            case MAGE_CHAPEL -> "Chapel";
            case CAVALRY_STABLE -> "Stable";
            case SHIELD_BARRACKS -> "Barracks";
            default -> "Defender";
        };
        unit.setCustomName(Component.literal(origin + " " + kind.display).withStyle(kind.color));
        unit.setCustomNameVisible(true);
        unit.setPersistenceRequired();
        setBase(unit, Attributes.MAX_HEALTH, kind.hp);
        setBase(unit, Attributes.ATTACK_DAMAGE, kind.damage);
        setBase(unit, Attributes.FOLLOW_RANGE, 48.0D);
        unit.setHealth((float) kind.hp);
        equipUnit(unit, kind);
        if (level.getScoreboard().getPlayerTeam("Defender") != null) level.getScoreboard().addPlayerToTeam(unit.getScoreboardName(), level.getScoreboard().getPlayerTeam("Defender"));
        level.addFreshEntity(unit);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, unit.getX(), unit.getY() + 0.5D, unit.getZ(), 18, 0.4D, 0.5D, 0.4D, 0.04D);
        level.playSound(null, core.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.BLOCKS, 0.9F, 1.1F);
    }

    private static void tickChapelMages(ServerLevel level, long tick) {
        for (Mob mage : loaded(level, Mob.class, unit -> unit.isAlive() && unit.getTags().contains("PVEChapelElementMage"))) {
            CompoundTag data = mage.getPersistentData();
            if (tick < data.getLong("DB_NextMageCast")) continue;
            LivingEntity target = nearestEnemy(level, mage.position(), 28.0D);
            if (target == null) continue;
            String element = data.getString("DB_MageElement");
            data.putLong("DB_NextMageCast", tick + (element.equals("thunder") ? 70L : 60L));
            target.hurt(level.damageSources().magic(), element.equals("thunder") ? 6.0F : 5.0F);
            Vec3 from = mage.position().add(0.0D, 1.35D, 0.0D);
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
            if (element.equals("fire")) {
                target.setSecondsOnFire(5);
                beam(level, from, to, net.minecraft.core.particles.ParticleTypes.FLAME);
                level.playSound(null, mage.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 1.15F);
            } else if (element.equals("frost")) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                target.setTicksFrozen(Math.max(target.getTicksFrozen(), 100));
                beam(level, from, to, net.minecraft.core.particles.ParticleTypes.SNOWFLAKE);
                level.playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.9F, 1.45F);
            } else {
                net.minecraft.world.entity.LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(target.getX(), target.getY(), target.getZ());
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                beam(level, from, to, net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK);
                level.playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2F, 1.25F);
            }
        }
    }

    private static void equipUnit(Mob unit, UnitKind kind) {
        Item main = item(kind == UnitKind.ARCHER ? "magistuarmory:longbow"
                : kind == UnitKind.CAVALRY ? "magistuarmory:iron_pike"
                : kind == UnitKind.JUGGERNAUT ? "born_in_chaos_v1:darkwarblade"
                : isElementMage(kind) || kind == UnitKind.HEALER ? "irons_spellbooks:gold_spell_book"
                : kind == UnitKind.GUARDIAN ? "magistuarmory:iron_morgenstern" : "minecraft:iron_sword", Items.IRON_SWORD);
        unit.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(main));
        if (kind == UnitKind.GUARDIAN || kind == UnitKind.CAPTAIN || kind == UnitKind.KNIGHT) unit.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        if (isElementMage(kind)) {
            String prefix = kind == UnitKind.FIRE_MAGE ? "fire" : kind == UnitKind.FROST_MAGE ? "ice" : "lightning";
            unit.setItemSlot(EquipmentSlot.HEAD, new ItemStack(item("ice_and_fire_spellbooks:" + prefix + "_dragon_priest_helmet", Items.GOLDEN_HELMET)));
            unit.setItemSlot(EquipmentSlot.CHEST, new ItemStack(item("ice_and_fire_spellbooks:" + prefix + "_dragon_priest_chestplate", Items.GOLDEN_CHESTPLATE)));
            unit.setItemSlot(EquipmentSlot.LEGS, new ItemStack(item("ice_and_fire_spellbooks:" + prefix + "_dragon_priest_leggings", Items.GOLDEN_LEGGINGS)));
            unit.setItemSlot(EquipmentSlot.FEET, new ItemStack(item("ice_and_fire_spellbooks:" + prefix + "_dragon_priest_boots", Items.GOLDEN_BOOTS)));
        } else if (kind != UnitKind.RECRUIT && kind != UnitKind.ARCHER && kind != UnitKind.HEALER) {
            unit.setItemSlot(EquipmentSlot.HEAD, new ItemStack(item("magistuarmory:armet", Items.IRON_HELMET)));
            unit.setItemSlot(EquipmentSlot.CHEST, new ItemStack(item("magistuarmory:knight_chestplate", Items.IRON_CHESTPLATE)));
            unit.setItemSlot(EquipmentSlot.LEGS, new ItemStack(item("magistuarmory:knight_leggings", Items.IRON_LEGGINGS)));
            unit.setItemSlot(EquipmentSlot.FEET, new ItemStack(item("magistuarmory:knight_boots", Items.IRON_BOOTS)));
        }
    }

    private static boolean isElementMage(UnitKind kind) {
        return kind == UnitKind.FIRE_MAGE || kind == UnitKind.FROST_MAGE || kind == UnitKind.THUNDER_MAGE;
    }

    private static void tickBastionAura(ServerLevel level, LivingEntity core) {
        for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(9.0D), DefenderStructureRuntime::isDefender)) {
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 0, true, false));
            AttributeInstance kb = ally.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (kb != null && kb.getBaseValue() < 0.2D) kb.setBaseValue(0.2D);
        }
    }

    private static void addSoulCharge(ServerLevel level, LivingEntity dead) {
        List<LivingEntity> monoliths = loaded(level, LivingEntity.class, entity -> entity.isAlive() && typeOf(entity) == StructureType.SOUL_MONOLITH && entity.distanceToSqr(dead) <= 48.0D * 48.0D);
        if (monoliths.isEmpty()) return;
        monoliths.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(dead)));
        LivingEntity core = monoliths.get(0);
        CompoundTag data = core.getPersistentData();
        int gain = isBoss(dead) ? 12 : isElite(dead) ? 4 : 1;
        data.putInt("DB_SoulCharge", Math.min(100, data.getInt("DB_SoulCharge") + gain));
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, dead.getX(), dead.getY() + 0.7D, dead.getZ(), Math.min(20, gain * 2), 0.4D, 0.5D, 0.4D, 0.05D);
    }

    private static void recordLastAlliedElite(ServerLevel level, LivingEntity dead) {
        CompoundTag stored = new CompoundTag();
        dead.saveWithoutId(stored);
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(dead.getType());
        if (id == null) return;
        stored.putString("id", id.toString());
        stored.remove("UUID");
        stored.remove("Pos");
        stored.remove("Motion");
        for (LivingEntity monolith : loaded(level, LivingEntity.class,
                entity -> entity.isAlive() && typeOf(entity) == StructureType.SOUL_MONOLITH
                        && entity.distanceToSqr(dead) <= 48.0D * 48.0D)) {
            monolith.getPersistentData().put("DB_LastElite", stored.copy());
        }
    }

    private static void tickMonolith(ServerLevel level, LivingEntity core) {
        if (core.getPersistentData().getInt("DB_SoulCharge") >= 100) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, core.getX(), core.getY() + 2.2D, core.getZ(), 6, 0.7D, 0.5D, 0.7D, 0.02D);
        }
    }

    private static void showSoulMenu(ServerPlayer player, LivingEntity core) {
        int charge = core.getPersistentData().getInt("DB_SoulCharge");
        player.sendSystemMessage(Component.literal("Soul Anchor: " + charge + "/100").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        if (charge < 100) return;
        player.sendSystemMessage(Component.literal("[Soul Recall]").withStyle(ChatFormatting.GREEN)
                .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/defenderstructure soul recall"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Revive the last allied elite at 60% HP"))))
                .append(Component.literal("  [Aegis Communion]").withStyle(ChatFormatting.GOLD)
                        .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/defenderstructure soul aegis"))))
                .append(Component.literal("  [Soul Rupture]").withStyle(ChatFormatting.LIGHT_PURPLE)
                        .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/defenderstructure soul rupture")))));
    }

    private static int useNearestMonolith(ServerPlayer player, int choice) {
        if (!(player.level() instanceof ServerLevel level)) return 0;
        LivingEntity core = nearestCore(level, player.position(), StructureType.SOUL_MONOLITH, 12.0D);
        if (core == null || core.getPersistentData().getInt("DB_SoulCharge") < 100) {
            player.displayClientMessage(Component.literal("No full Soul Anchor Monolith within 12 blocks.").withStyle(ChatFormatting.RED), true);
            return 0;
        }
        boolean used = choice == 0 ? soulRecall(level, core) : choice == 1 ? soulAegis(level, core) : soulRupture(level, core);
        if (!used) return 0;
        core.getPersistentData().putInt("DB_SoulCharge", 0);
        level.playSound(null, core.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 1.45F, 0.72F);
        return 1;
    }

    private static boolean soulRecall(ServerLevel level, LivingEntity core) {
        CompoundTag data = core.getPersistentData();
        if (!data.contains("DB_LastElite", Tag.TAG_COMPOUND)) return false;
        CompoundTag stored = data.getCompound("DB_LastElite").copy();
        Entity restored = EntityType.loadEntityRecursive(stored, level, entity -> {
            entity.moveTo(core.getX() + 2.0D, core.getY() + 1.0D, core.getZ(), entity.getYRot(), entity.getXRot());
            return entity;
        });
        if (!(restored instanceof LivingEntity living)) return false;
        living.setHealth(Math.max(1.0F, living.getMaxHealth() * 0.60F));
        living.addTag("PVEDefender");
        living.removeTag("PVEEnemy");
        if (level.getScoreboard().getPlayerTeam("Defender") != null) level.getScoreboard().addPlayerToTeam(living.getScoreboardName(), level.getScoreboard().getPlayerTeam("Defender"));
        level.addFreshEntity(restored);
        announce(level, "SOUL RECALL", "An allied elite returns at 60% health", ChatFormatting.GREEN);
        return true;
    }

    private static boolean soulAegis(ServerLevel level, LivingEntity core) {
        for (LivingEntity ally : loaded(level, LivingEntity.class, entity -> entity.isAlive() && isDefender(entity))) {
            ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 3));
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 0));
        }
        announce(level, "AEGIS COMMUNION", "The defender host is shielded for 15 seconds", ChatFormatting.GOLD);
        return true;
    }

    private static boolean soulRupture(ServerLevel level, LivingEntity core) {
        for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(14.0D), e -> e.isAlive() && e.getTags().contains("PVEEnemy"))) {
            float damage = enemy.getMobType() == MobType.UNDEAD ? 52.0F : 32.0F;
            enemy.hurt(level.damageSources().magic(), damage);
            Vec3 push = enemy.position().subtract(core.position()).normalize().scale(1.2D);
            enemy.push(push.x, 0.35D, push.z);
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM, core.getX(), core.getY() + 1.5D, core.getZ(), 8, 2.2D, 1.0D, 2.2D, 0.0D);
        announce(level, "SOUL RUPTURE", "Stored souls erupt across 14 blocks", ChatFormatting.LIGHT_PURPLE);
        return true;
    }

    private static void tickSanctuary(ServerLevel level, LivingEntity core, long tick) {
        CompoundTag data = core.getPersistentData();
        int wave = score(level, "#Wave", "PVE");
        boolean active = data.getLong("DB_SanctuaryUntil") > tick;
        if (!active && data.contains("DB_SanctuaryWave") && data.getInt("DB_SanctuaryWave") == wave) return;
        var nearby = level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(40),
                e -> e.isAlive() && (sanctuaryObjective(e) || isDefender(e) && !e.getTags().contains("PVEBuilding")));
        if (!active && nearby.stream().anyMatch(e -> sanctuaryObjective(e) ? e.getHealth() <= e.getMaxHealth() * .55F
                        : e instanceof ServerPlayer && e.distanceToSqr(core) <= 20 * 20 && e.getHealth() <= e.getMaxHealth() * .30F)) {
            data.putInt("DB_SanctuaryWave", wave);
            data.putLong("DB_SanctuaryUntil", tick + 360L);
            announce(level, "SANCTUARY OF LAST LIGHT", "An emergency ward shields the defense", ChatFormatting.YELLOW);
            level.playSound(null, core.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.8F, 1.25F);
            active = true;
        }
        if (!active) return;
        for (LivingEntity ally : nearby) {
            boolean objective = sanctuaryObjective(ally);
            if (!objective && ally.distanceToSqr(core) > 20 * 20) continue;
            ally.getPersistentData().putLong("DB_LastLightWard", tick + 25);
            ally.heal(objective ? Math.min(14, ally.getMaxHealth() * .035F) : Math.min(4, ally.getMaxHealth() * .08F));
            ally.removeEffect(MobEffects.POISON);
            ally.removeEffect(MobEffects.WITHER);
            ally.removeEffect(MobEffects.WEAKNESS);
            ally.getPersistentData().remove("CST_BleedTier");
            ally.getPersistentData().remove("CSTBleedTier");
            clearElementalAuras(ally);
        }
        for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(18),
                e -> e.isAlive() && e.getTags().contains("PVEEnemy") && e.getMobType() == MobType.UNDEAD)) {
            enemy.setSecondsOnFire(3);
            enemy.hurt(level.damageSources().indirectMagic(core, core), 7);
            Vec3 push = enemy.position().subtract(core.position()).multiply(1, 0, 1).normalize();
            enemy.push(push.x * 1.1, .24, push.z * 1.1);
        }
        ring(level, core.position(), 20, net.minecraft.core.particles.ParticleTypes.END_ROD, 28);
    }

    private static boolean sanctuaryObjective(LivingEntity e) {
        return e.getTags().contains("PVEKing") || e.getTags().contains("PVEGate") || e.getTags().contains("PVESideGate");
    }

    private static void startMuster(ServerPlayer player, LivingEntity core) {
        long tick = core.level().getGameTime();
        CompoundTag data = core.getPersistentData();
        if (tick < data.getLong("DB_BellReady")) {
            player.displayClientMessage(Component.literal("Grand Muster Bell is still recharging.").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (data.getLong("DB_MusterComplete") > tick) return;
        data.putLong("DB_MusterStart", tick);
        data.putLong("DB_MusterComplete", tick + 100L);
        announce((ServerLevel) core.level(), "GRAND MUSTER", "The defender host is being called to formation", ChatFormatting.GOLD);
    }

    private static void tickMuster(ServerLevel level, LivingEntity core, long tick) {
        CompoundTag data = core.getPersistentData();
        long complete = data.getLong("DB_MusterComplete");
        if (complete <= 0L) return;
        long start = data.getLong("DB_MusterStart");
        if (tick < complete) {
            float progress = Mth.clamp((tick - start) / 100.0F, 0.0F, 1.0F);
            level.playSound(null, core.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.2F + progress, 0.55F + progress * 0.7F);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, core.getX(), core.getY() + 2.0D, core.getZ(), 8, 1.0D, 1.2D, 1.0D, 0.03D);
            return;
        }
        musterDefenders(level, core, tick);
        data.remove("DB_MusterComplete");
        data.remove("DB_MusterStart");
        data.putLong("DB_BellReady", tick + 4800L);
    }

    private static void musterDefenders(ServerLevel level, LivingEntity core, long tick) {
        List<LivingEntity> recruits = loaded(level, LivingEntity.class, entity -> entity.isAlive() && isDefender(entity)
                && !entity.getTags().contains("PVEKing") && !entity.getTags().contains(RUNTIME)
                && !entity.getTags().contains("PVEBuilding") && !entity.getTags().contains("PVEGate"));
        int index = 0;
        for (LivingEntity recruit : recruits) {
            if (recruit.getPersistentData().getLong("DB_AntiRecallUntil") > tick) continue;
            double radius = 4.0D + (index / 16) * 2.4D;
            double angle = Math.toRadians((index * 137.5D) % 360.0D);
            BlockPos desired = BlockPos.containing(core.getX() + Math.cos(angle) * radius, core.getY(), core.getZ() + Math.sin(angle) * radius);
            BlockPos safe = findSafeSpawn(level, desired, 3);
            recruit.teleportTo(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D);
            recruit.getPersistentData().putLong("DB_AntiRecallUntil", tick + 200L);
            index++;
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FIREWORK, core.getX(), core.getY() + 4.0D, core.getZ(), 80, 2.0D, 3.0D, 2.0D, 0.12D);
        level.playSound(null, core.blockPosition(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 2.0F, 0.8F);
        announce(level, "MUSTER COMPLETE", index + " defenders answer the Grand Bell", ChatFormatting.AQUA);
    }

    private static void tickTraps(ServerLevel level, long tick) {
        for (ArmorStand trap : loaded(level, ArmorStand.class, stand -> stand.isAlive() && stand.getTags().contains("PVERuntimeTrap"))) {
            TrapType type;
            try {
                type = TrapType.valueOf(trap.getPersistentData().getString("DB_TrapType"));
            } catch (IllegalArgumentException ignored) {
                trap.discard();
                continue;
            }
            if (type.uses == 0) {
                long left = trap.getPersistentData().getLong("DB_TrapReady") - tick;
                var name = Component.literal(type.display + (left > 0 ? " | Recharging " + (left + 19) / 20 + "s" : " | ARMED"))
                        .withStyle(left > 0 ? ChatFormatting.YELLOW : ChatFormatting.GREEN, ChatFormatting.BOLD);
                if (!name.equals(trap.getCustomName())) trap.setCustomName(name);
                if (tick % 20 == 0) level.sendParticles(left > 0 ? net.minecraft.core.particles.ParticleTypes.SMOKE
                        : net.minecraft.core.particles.ParticleTypes.FLAME, trap.getX(), trap.getY() + .22, trap.getZ(), 4, .18, .12, .18, .01);
                if (left > 0) continue;
            }
            List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(trap.position(), trap.position()).inflate(type.triggerRadius, 1.8D, type.triggerRadius),
                    e -> e.isAlive() && e.getTags().contains("PVEEnemy") && type.matches(e));
            if (type == TrapType.MUTANT_SNARE) enemies.sort(Comparator.comparingDouble(trap::distanceToSqr));
            if (enemies.isEmpty()) continue;
            triggerTrap(level, trap, type, enemies, tick);
        }
    }

    private static void deployTrap(ServerLevel level, ArmorStand marker, TrapType type) {
        BlockPos ground = findSurface(level, marker.blockPosition());
        if (ground == null) {
            rejectPlacement(level, marker, type.itemTag, type.display, "Trap placement rejected: no solid floor was found.");
            return;
        }
        BlockPos plate = ground.above();
        if (!level.getBlockState(plate).canBeReplaced()) {
            rejectPlacement(level, marker, type.itemTag, type.display, "Trap placement rejected: that exact block is occupied.");
            return;
        }
        CompoundTag data = marker.getPersistentData();
        data.putString("DB_TrapType", type.name());
        data.putInt("DB_Uses", type.uses);
        data.put("DB_TrapOld", NbtUtils.writeBlockState(level.getBlockState(plate)));
        data.put("DB_TrapPlaced", NbtUtils.writeBlockState(type.plate.defaultBlockState()));
        data.putLong("DB_TrapX", plate.getX());
        data.putLong("DB_TrapY", plate.getY());
        data.putLong("DB_TrapZ", plate.getZ());
        level.setBlock(plate, type.plate.defaultBlockState(), 3);
        marker.addTag("PVERuntimeTrap");
        marker.removeTag(type.itemTag);
        marker.setInvisible(true);
        marker.setNoGravity(true);
        marker.moveTo(plate.getX() + 0.5D, plate.getY(), plate.getZ() + 0.5D);
        marker.setCustomName(Component.literal(type.display + (type.uses == 0 ? " | Reusable" : " | " + type.uses + (type.uses == 1 ? " use" : " uses"))).withStyle(type.color, ChatFormatting.BOLD));
        marker.setCustomNameVisible(true);
        level.playSound(null, plate, SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, SoundSource.BLOCKS, 1.2F, 0.8F);
    }

    private static void triggerTrap(ServerLevel level, ArmorStand trap, TrapType type, List<LivingEntity> enemies, long tick) {
        LivingEntity primary = enemies.get(0);
        switch (type) {
            case BOMB, REARMING_BOMB -> damageArea(level, trap.position(), 7.0D, 72.0F, true);
            case MUTANT_SNARE -> {
                primary.hurt(level.damageSources().magic(), 85.0F);
                if (primary.isAlive()) {
                    Vec3 pull = trap.position().subtract(primary.position()).multiply(1, 0, 1);
                    Vec3 destination = primary.position().add(pull.normalize().scale(Math.min(3.0D, pull.length())));
                    if (level.noCollision(primary, primary.getBoundingBox().move(destination.subtract(primary.position())))) {
                        primary.teleportTo(destination.x, destination.y, destination.z);
                    }
                    WarriorRework.stun(primary, 600);
                }
            }
            case RECRUIT_AMBUSH -> enemies.stream().limit(6).forEach(enemy -> {
                enemy.hurt(level.damageSources().cactus(), 48.0F);
                enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 180, 1));
                WarriorRework.stun(enemy, 60);
            });
            case LAUNCH_PAD -> enemies.forEach(enemy -> {
                enemy.hurt(level.damageSources().flyIntoWall(), 14.0F);
                enemy.push(0.0D, 2.15D, 0.0D);
            });
            case ARMOR_BREAKER -> enemies.forEach(enemy -> {
                enemy.hurt(level.damageSources().cactus(), 16.0F);
                enemy.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                enemy.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                enemy.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
                enemy.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            });
            case WEB_CASKET -> enemies.stream().limit(5).forEach(enemy -> {
                enemy.hurt(level.damageSources().cactus(), isBoss(enemy) ? 8.0F : 16.0F);
                enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, isBoss(enemy) ? 40 : 140, isBoss(enemy) ? 3 : 10));
                enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 2));
            });
            case SPIKE_PLATE -> {
                primary.hurt(level.damageSources().cactus(), 30.0F);
                primary.getPersistentData().putInt("CST_BleedTier", Math.min(10, primary.getPersistentData().getInt("CST_BleedTier") + 2));
            }
            case TAR_BASIN -> enemies.forEach(enemy -> {
                enemy.hurt(level.damageSources().cactus(), 10.0F);
                enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 180, 4));
                enemy.getPersistentData().remove("CST_WindstringSpeed");
            });
            case FROST_RUNE -> enemies.forEach(enemy -> {
                enemy.hurt(level.damageSources().freeze(), 18.0F);
                enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, enemy == primary ? 140 : 80, enemy == primary ? 10 : 2));
            });
            case FLAME_GUTTER -> enemies.forEach(enemy -> {
                enemy.setSecondsOnFire(10);
                enemy.hurt(level.damageSources().onFire(), 20.0F);
            });
            case THUNDER_CONDUCTOR -> enemies.stream().limit(8).forEach(enemy -> {
                enemy.hurt(level.damageSources().lightningBolt(), 26.0F);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, enemy.getX(), enemy.getY() + 1.0D, enemy.getZ(), 20, 0.35D, 0.6D, 0.35D, 0.1D);
            });
            case HOLY_SEAL -> enemies.forEach(enemy -> enemy.hurt(level.damageSources().magic(), enemy.getMobType() == MobType.UNDEAD ? 70.0F : 16.0F));
        }
        level.playSound(null, trap.blockPosition(), type.sound, SoundSource.BLOCKS, 1.6F, 0.85F);
        level.sendParticles(type.particle, trap.getX(), trap.getY() + 0.4D, trap.getZ(), 36, 1.0D, 0.5D, 1.0D, 0.08D);
        if (type.uses == 0) {
            trap.getPersistentData().putLong("DB_TrapReady", tick + 1_800L);
            return;
        }
        int uses = trap.getPersistentData().getInt("DB_Uses") - 1;
        trap.getPersistentData().putInt("DB_Uses", uses);
        if (uses <= 0) removeTrap(level, trap);
        else trap.setCustomName(Component.literal(type.display + " | " + uses + " uses").withStyle(type.color, ChatFormatting.BOLD));
    }

    private static void removeTrap(ServerLevel level, ArmorStand trap) {
        CompoundTag data = trap.getPersistentData();
        BlockPos pos = new BlockPos((int) data.getLong("DB_TrapX"), (int) data.getLong("DB_TrapY"), (int) data.getLong("DB_TrapZ"));
        BlockState placed = NbtUtils.readBlockState(level.registryAccess().lookupOrThrow(Registries.BLOCK), data.getCompound("DB_TrapPlaced"));
        if (level.getBlockState(pos).is(placed.getBlock())) {
            BlockState old = NbtUtils.readBlockState(level.registryAccess().lookupOrThrow(Registries.BLOCK), data.getCompound("DB_TrapOld"));
            level.setBlock(pos, old, 3);
        }
        trap.discard();
    }

    private static Map<BlockPos, BlockState> buildBlueprint(ServerLevel level, BlockPos center, StructureType type) {
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        if (!isInferno(type)) {
            if (isCampStructure(type)) squareFoundation(level, blocks, center, type.radius, type.foundation);
            else foundation(level, blocks, center, type.radius, type.foundation);
        }
        switch (type) {
            case ARCHER_1, ARCHER_2, ARCHER_3 -> tower(blocks, center, 2 + type.tier, 4 + type.tier, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState());
            case WIZARD_1, WIZARD_2, WIZARD_3 -> arcaneTower(blocks, center, type.tier);
            case HYMN_1, HYMN_2, HYMN_3 -> hymnSpire(blocks, center, type.tier);
            case MORTAR_1, MORTAR_2, MORTAR_3 -> mortar(blocks, center, type.tier);
            case GIANT_XBOW, FIRE_XBOW, ICE_XBOW -> xbow(blocks, center, type);
            case AIR_REPELLER -> repeller(blocks, center);
            case INFERNO_1, INFERNO_2, INFERNO_3 -> inferno(blocks, center, type.tier);
            case ITEM_COLLECTOR -> collector(blocks, center);
            case GENERATOR_1, GENERATOR_2, GENERATOR_3 -> generator(blocks, center, type.tier);
            case GATEWRIGHT -> gatewright(blocks, center);
            case OBSERVATORY -> observatory(blocks, center);
            case ARCANE_BATTERY -> battery(blocks, center);
            case FIELD_HOSPITAL -> hospital(blocks, center);
            case LIFE_SAVER -> altar(blocks, center);
            case SOUL_MONOLITH -> soulMonolith(blocks, center);
            case SANCTUARY -> sanctuary(blocks, center);
            case MUSTER_BELL -> musterBell(blocks, center);
            case BASTION -> bastion(blocks, center);
            case RECRUIT_CAMP -> recruitCamp(blocks, center);
            case MAGE_CHAPEL -> mageChapel(blocks, center);
            case CAVALRY_STABLE -> cavalryStable(blocks, center);
            case SHIELD_BARRACKS -> shieldBarracks(blocks, center);
        }
        blocks.remove(center.above());
        blocks.remove(center.above(2));
        return blocks;
    }

    private static void foundation(ServerLevel level, Map<BlockPos, BlockState> out, BlockPos center, int radius, BlockState material) {
        int y = center.getY();
        for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
            if (x * x + z * z > (radius + 0.65D) * (radius + 0.65D) && radius > 3) continue;
            BlockPos top = center.offset(x, 0, z);
            out.put(top, ((x + z) & 3) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : material);
            for (int down = 1; down <= 5 && level.getBlockState(top.below(down)).canBeReplaced(); down++) out.put(top.below(down), Blocks.COBBLESTONE.defaultBlockState());
        }
    }

    private static void squareFoundation(ServerLevel level, Map<BlockPos, BlockState> out, BlockPos center, int radius, BlockState material) {
        for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
            BlockPos top = center.offset(x, 0, z);
            out.put(top, ((x * 3 + z) & 7) == 0 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : material);
            for (int down = 1; down <= 5 && level.getBlockState(top.below(down)).canBeReplaced(); down++) {
                out.put(top.below(down), Blocks.COBBLESTONE.defaultBlockState());
            }
        }
    }

    private static boolean isCampStructure(StructureType type) {
        return type == StructureType.BASTION || type == StructureType.RECRUIT_CAMP
                || type == StructureType.MAGE_CHAPEL || type == StructureType.CAVALRY_STABLE
                || type == StructureType.SHIELD_BARRACKS;
    }

    private static void tower(Map<BlockPos, BlockState> out, BlockPos c, int r, int h, BlockState wall, BlockState floor) {
        for (int y = 1; y <= h; y++) for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            boolean edge = Math.abs(x) == r || Math.abs(z) == r;
            if (edge && !(z == -r && x == 0 && y <= 2)) out.put(c.offset(x, y, z), ((x + z + y) % 7 == 0 ? Blocks.MOSSY_STONE_BRICKS : wall.getBlock()).defaultBlockState());
            if (y == h) out.put(c.offset(x, y, z), floor);
        }
        for (int x = -r; x <= r; x += 2) for (int z : new int[]{-r, r}) out.put(c.offset(x, h + 1, z), wall);
        for (int z = -r; z <= r; z += 2) for (int x : new int[]{-r, r}) out.put(c.offset(x, h + 1, z), wall);
    }

    private static void arcaneTower(Map<BlockPos, BlockState> out, BlockPos c, int tier) {
        tower(out, c, 2 + tier, 5 + tier, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        out.put(c.above(7 + tier), Blocks.AMETHYST_BLOCK.defaultBlockState());
        for (int[] d : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) out.put(c.offset(d[0], 2, d[1]), Blocks.SEA_LANTERN.defaultBlockState());
    }

    private static void hymnSpire(Map<BlockPos, BlockState> out, BlockPos c, int tier) {
        int r = 2 + tier;
        for (int y = 1; y <= 5 + tier; y++) for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            if (Math.abs(x) + Math.abs(z) == r) out.put(c.offset(x, y, z), (y % 3 == 0 ? Blocks.GOLD_BLOCK : Blocks.QUARTZ_BRICKS).defaultBlockState());
        }
        out.put(c.above(6 + tier), Blocks.BELL.defaultBlockState());
    }

    private static void mortar(Map<BlockPos, BlockState> out, BlockPos c, int tier) {
        int r = 2 + tier;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (Math.abs(x) == r || Math.abs(z) == r) out.put(c.offset(x, 1, z), Blocks.STONE_BRICK_WALL.defaultBlockState());
        for (int y = 1; y <= 3; y++) out.put(c.offset(0, y, 0), Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        out.put(c.offset(0, 4, 0), Blocks.DISPENSER.defaultBlockState());
    }

    private static void xbow(Map<BlockPos, BlockState> out, BlockPos c, StructureType type) {
        BlockState accent = type == StructureType.FIRE_XBOW ? Blocks.REDSTONE_BLOCK.defaultBlockState() : type == StructureType.ICE_XBOW ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState();
        for (int x = -3; x <= 3; x++) out.put(c.offset(x, 1, 0), x == 0 ? accent : Blocks.DARK_OAK_LOG.defaultBlockState());
        for (int z = -2; z <= 2; z++) out.put(c.offset(0, 1, z), Blocks.IRON_BLOCK.defaultBlockState());
        out.put(c.offset(0, 2, -3), Blocks.DISPENSER.defaultBlockState());
    }

    private static void repeller(Map<BlockPos, BlockState> out, BlockPos c) {
        for (int y = 1; y <= 5; y++) out.put(c.above(y), y == 5 ? Blocks.LIGHTNING_ROD.defaultBlockState() : Blocks.COPPER_BLOCK.defaultBlockState());
        for (int[] d : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) out.put(c.offset(d[0], 1, d[1]), Blocks.IRON_BARS.defaultBlockState());
    }

    private static void collector(Map<BlockPos, BlockState> out, BlockPos c) {
        for (int[] d : new int[][]{{2, 2}, {-2, 2}, {2, -2}, {-2, -2}}) for (int y = 1; y <= 3; y++) out.put(c.offset(d[0], y, d[1]), Blocks.COPPER_BLOCK.defaultBlockState());
        out.put(c.above(), Blocks.HOPPER.defaultBlockState());
        out.put(c.above(2), Blocks.ENDER_CHEST.defaultBlockState());
    }

    private static void generator(Map<BlockPos, BlockState> out, BlockPos c, int tier) {
        for (int y = 1; y <= 2 + tier; y++) out.put(c.above(y), y == 2 + tier ? Blocks.EMERALD_BLOCK.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState());
        for (int[] d : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) out.put(c.offset(d[0], 1, d[1]), Blocks.CUT_COPPER.defaultBlockState());
    }

    private static void gatewright(Map<BlockPos, BlockState> out, BlockPos c) {
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.abs(x) == 3 || Math.abs(z) == 3) out.put(c.offset(x, 1, z), Blocks.SPRUCE_LOG.defaultBlockState());
        for (int y = 1; y <= 4; y++) out.put(c.offset(3, y, 3), Blocks.CHAIN.defaultBlockState());
        out.put(c.offset(2, 1, 0), Blocks.ANVIL.defaultBlockState());
        out.put(c.offset(-2, 1, 0), Blocks.SMITHING_TABLE.defaultBlockState());
        out.put(c.offset(0, 1, 2), Blocks.BLAST_FURNACE.defaultBlockState());
        out.put(c.offset(0, 2, 2), Blocks.CAMPFIRE.defaultBlockState());
        out.put(c.offset(3, 5, 3), Blocks.IRON_BLOCK.defaultBlockState());
    }

    private static void altar(Map<BlockPos, BlockState> out, BlockPos c) {
        out.put(c, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for (Direction direction : Direction.Plane.HORIZONTAL)
            out.put(c.relative(direction), Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.StairBlock.FACING, direction.getOpposite()));
        for (int x : new int[]{-2, 2}) for (int z : new int[]{-2, 2}) {
            out.put(c.offset(x, 0, z), Blocks.GILDED_BLACKSTONE.defaultBlockState());
            out.put(c.offset(x, 1, z), Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
            out.put(c.offset(x, 2, z), Blocks.SOUL_LANTERN.defaultBlockState());
        }
    }

    private static void observatory(Map<BlockPos, BlockState> out, BlockPos c) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            int radius = x*x + z*z;
            if (radius > 21) continue;
            if (radius >= 13) out.put(c.offset(x, 0, z), Blocks.WAXED_CUT_COPPER.defaultBlockState());
            if (radius >= 15) out.put(c.offset(x, 5, z), Blocks.TINTED_GLASS.defaultBlockState());
            if (radius >= 6 && radius <= 13) out.put(c.offset(x, 6, z), Blocks.CYAN_STAINED_GLASS.defaultBlockState());
            if (radius <= 5) out.put(c.offset(x, 7, z), Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState());
        }
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-2, 2})
            for (int y = 1; y <= 4; y++) out.put(c.offset(x, y, z), Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState());
        out.put(c.offset(1, 1, 1), Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        out.put(c.offset(-1, 2, -2), Blocks.LANTERN.defaultBlockState());
        out.put(c.offset(0, 8, 0), Blocks.LIGHTNING_ROD.defaultBlockState());
        for (int i = 0; i < 5; i++) out.put(c.offset(0, 7+i/2, -i),
                i == 4 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.WAXED_CUT_COPPER.defaultBlockState());
    }

    private static int infernoCrownHeight(int tier) {
        return 4 + tier * 2;
    }

    private static void inferno(Map<BlockPos, BlockState> out, BlockPos center, int tier) {
        int crown = infernoCrownHeight(tier);
        BlockState brick = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState frame = Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState();
        BlockState trim = (tier == 1 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.GILDED_BLACKSTONE).defaultBlockState();
        BlockState light = (tier == 3 ? Blocks.SEA_LANTERN : Blocks.SHROOMLIGHT).defaultBlockState();

        for (int y = 3; y < crown; y++) out.put(center.above(y), y % 2 == 0 ? light : brick);
        out.put(center.above(crown), light);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos pier = center.relative(side, 2);
            out.put(pier.above(), trim);
            out.put(pier.above(2), frame);
            out.put(pier.above(3), brick);
            out.put(center.relative(side).above(3), trim);
            out.put(center.relative(side).above(crown - 1), brick);
            out.put(center.relative(side).above(crown - 2), Blocks.NETHER_BRICK_FENCE.defaultBlockState());
            if (tier >= 2) {
                BlockPos brace = pier.relative(side.getClockWise());
                out.put(brace.above(), brick);
                out.put(brace.above(2), Blocks.CHAIN.defaultBlockState());
                out.put(brace.above(3), trim);
                out.put(pier.above(4), Blocks.CHAIN.defaultBlockState());
                out.put(pier.above(5), frame);
                out.put(center.relative(side).relative(side.getClockWise()).above(crown - 2), light);
            }
            if (tier == 3) {
                out.put(center.relative(side, 3).above(), trim);
                out.put(pier.above(6), trim);
                out.put(pier.above(7), Blocks.CRYING_OBSIDIAN.defaultBlockState());
                out.put(center.relative(side).above(crown - 3), light);
                out.put(center.relative(side).above(crown - 2), Blocks.CHAIN.defaultBlockState());
            }
        }
    }

    private static boolean sameInfernoBlock(BlockState current, BlockState placed) {
        return current.equals(placed) || (current.is(placed.getBlock())
                && (placed.is(Blocks.POLISHED_BLACKSTONE_BRICK_WALL) || placed.is(Blocks.NETHER_BRICK_FENCE)));
    }

    private static boolean canPlaceInfernoBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !level.isOutsideBuildHeight(pos) && state.canBeReplaced() && state.getFluidState().isEmpty()
                && !state.hasBlockEntity();
    }

    private static void refreshInfernoBlueprint(ServerLevel level, LivingEntity core, StructureType type) {
        CompoundTag data = core.getPersistentData();
        BlockPos center = core.blockPosition().below();
        if (!level.hasChunkAt(center.offset(-3, 0, -3)) || !level.hasChunkAt(center.offset(3, 0, 3))
                || !level.hasChunkAt(center.offset(-3, 0, 3)) || !level.hasChunkAt(center.offset(3, 0, -3))) return;

        ListTag before = data.getList(SNAPSHOT_KEY, Tag.TAG_COMPOUND);
        if (!before.isEmpty()) {
            var lookup = level.registryAccess().lookupOrThrow(Registries.BLOCK);
            var next = buildBlueprint(level, center, type);
            for (int i = before.size() - 1; i >= 0; i--) {
                CompoundTag saved = before.getCompound(i);
                BlockPos pos = BlockPos.of(saved.getLong("Pos"));
                BlockState placed = NbtUtils.readBlockState(lookup, saved.getCompound("Placed"));
                BlockState current = level.getBlockState(pos);
                boolean emptyCampfire = current.hasBlockEntity() && level.getBlockEntity(pos)
                        instanceof net.minecraft.world.level.block.entity.CampfireBlockEntity campfire
                        && campfire.getItems().stream().allMatch(ItemStack::isEmpty);
                if (sameInfernoBlock(current, placed) && (!current.hasBlockEntity() || emptyCampfire))
                    level.setBlock(pos, NbtUtils.readBlockState(lookup, saved.getCompound("Old")), 3);
                else next.remove(pos);
            }
            next.keySet().removeIf(pos -> !canPlaceInfernoBlock(level, pos));
            placeWithSnapshot(level, core, next);
        }
        data.putBoolean(INFERNO_BLUEPRINT, true);
    }

    private static void refreshBlueprint(ServerLevel level, LivingEntity core, StructureType type) {
        var data = core.getPersistentData();
        if (data.getBoolean("DB_Blueprint20261211")) return;
        BlockPos center = core.blockPosition().below();
        var next = buildBlueprint(level, center, type);
        ListTag before = data.getList(SNAPSHOT_KEY, Tag.TAG_COMPOUND);
        if (!before.isEmpty()) {
            var lookup = level.registryAccess().lookupOrThrow(Registries.BLOCK);
            for (int i = before.size() - 1; i >= 0; i--) {
                CompoundTag saved = before.getCompound(i);
                BlockPos pos = BlockPos.of(saved.getLong("Pos"));
                BlockState placed = NbtUtils.readBlockState(lookup, saved.getCompound("Placed"));
                if (level.getBlockState(pos).equals(placed) && !level.getBlockState(pos).hasBlockEntity())
                    level.setBlock(pos, NbtUtils.readBlockState(lookup, saved.getCompound("Old")), 3);
                else next.remove(pos);
            }
            next.entrySet().removeIf(e -> level.getBlockState(e.getKey()).hasBlockEntity()
                    || (e.getKey().getY() > center.getY() && !level.getBlockState(e.getKey()).canBeReplaced()));
            placeWithSnapshot(level, core, next);
        }
        data.putBoolean("DB_Blueprint20261211", true);
    }

    private static void battery(Map<BlockPos, BlockState> out, BlockPos c) {
        out.put(c.above(), Blocks.RESPAWN_ANCHOR.defaultBlockState());
        out.put(c.above(2), Blocks.BEACON.defaultBlockState());
        for (int[] d : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
            for (int y = 1; y <= 4; y++) out.put(c.offset(d[0], y, d[1]), y == 4 ? Blocks.LIGHTNING_ROD.defaultBlockState() : Blocks.COPPER_BLOCK.defaultBlockState());
            int sx = Integer.signum(d[0]), sz = Integer.signum(d[1]);
            for (int i = 1; i < 3; i++) out.put(c.offset(sx * i, 1, sz * i), Blocks.REDSTONE_WIRE.defaultBlockState());
        }
    }

    private static void hospital(Map<BlockPos, BlockState> out, BlockPos c) {
        for (int x = -4; x <= 4; x++) for (int z = -3; z <= 3; z++) {
            if (Math.abs(x) == 4 || Math.abs(z) == 3) out.put(c.offset(x, 3, z), ((x + z) & 1) == 0 ? Blocks.WHITE_WOOL.defaultBlockState() : Blocks.RED_WOOL.defaultBlockState());
        }
        for (int[] p : new int[][]{{-3, -2}, {-3, 1}, {2, -2}, {2, 1}}) {
            out.put(c.offset(p[0], 1, p[1]), Blocks.WHITE_CARPET.defaultBlockState());
            out.put(c.offset(p[0] + 1, 1, p[1]), Blocks.BARREL.defaultBlockState());
        }
        for (int[] d : new int[][]{{-4, -3}, {-4, 3}, {4, -3}, {4, 3}}) for (int y = 1; y <= 3; y++) out.put(c.offset(d[0], y, d[1]), Blocks.OAK_FENCE.defaultBlockState());
    }

    private static void soulMonolith(Map<BlockPos, BlockState> out, BlockPos c) {
        for (int y = 1; y <= 6; y++) {
            BlockState shell = y % 2 == 0 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) out.put(c.offset(d[0], y, d[1]), shell);
            if (y >= 3) out.put(c.above(y), shell);
        }
        for (int[] d : new int[][]{{1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) {
            out.put(c.offset(d[0], 1, d[1]), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            out.put(c.offset(d[0], 6, d[1]), Blocks.CRYING_OBSIDIAN.defaultBlockState());
        }
        out.put(c.above(7), Blocks.SOUL_LANTERN.defaultBlockState());
        for (int[] d : new int[][]{{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
            out.put(c.offset(d[0], 1, d[1]), Blocks.SOUL_SAND.defaultBlockState());
            out.put(c.offset(d[0], 2, d[1]), Blocks.SOUL_FIRE.defaultBlockState());
        }
    }

    private static void sanctuary(Map<BlockPos, BlockState> out, BlockPos c) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (x * x + z * z >= 12 && x * x + z * z <= 20) out.put(c.offset(x, 1, z), ((x + z) & 1) == 0 ? Blocks.QUARTZ_BRICKS.defaultBlockState() : Blocks.GOLD_BLOCK.defaultBlockState());
        for (int y = 1; y <= 6; y++) out.put(c.above(y), y == 6 ? Blocks.BEACON.defaultBlockState() : Blocks.QUARTZ_PILLAR.defaultBlockState());
    }

    private static void musterBell(Map<BlockPos, BlockState> out, BlockPos c) {
        for (int y = 1; y <= 5; y++) for (int x : new int[]{-2, 2}) out.put(c.offset(x, y, 0), Blocks.DARK_OAK_LOG.defaultBlockState());
        for (int x = -2; x <= 2; x++) out.put(c.offset(x, 5, 0), Blocks.DARK_OAK_LOG.defaultBlockState());
        for (int y = 1; y <= 3; y++) out.put(c.above(y), Blocks.DARK_OAK_FENCE.defaultBlockState());
        out.put(c.offset(0, 4, 0), Blocks.BELL.defaultBlockState());
        for (int r = 3; r <= 7; r += 2) for (int i = 0; i < 24; i++) {
            double a = Math.PI * 2.0D * i / 24.0D;
            out.put(c.offset(Mth.floor(Math.cos(a) * r), 1, Mth.floor(Math.sin(a) * r)), Blocks.SMOOTH_STONE.defaultBlockState());
        }
    }

    private static void bastion(Map<BlockPos, BlockState> out, BlockPos c) {
        int r = 12;
        campWall(out, c, r, 6, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        for (int[] d : new int[][]{{-9, -9}, {9, -9}, {-9, 9}, {9, 9}}) {
            campTower(out, c, d[0], d[1], 2, 9, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState());
        }
        for (int i = -r; i <= r; i++) {
            out.put(c.offset(i, 0, 0), Math.floorMod(i, 4) == 0 ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState());
            out.put(c.offset(0, 0, i), Math.floorMod(i, 4) == 0 ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState());
        }
        for (int[] d : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}}) {
            for (int y = 1; y <= 5; y++) out.put(c.offset(d[0], y, d[1]), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
        }
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            if (Math.abs(x) + Math.abs(z) <= 6) out.put(c.offset(x, 6, z), ((x + z) & 1) == 0 ? Blocks.DARK_OAK_SLAB.defaultBlockState() : Blocks.STONE_BRICK_SLAB.defaultBlockState());
        }
        for (int[] d : new int[][]{{-7, -4}, {7, 4}, {-4, 7}, {4, -7}}) {
            out.put(c.offset(d[0], 1, d[1]), Blocks.BARREL.defaultBlockState());
            out.put(c.offset(d[0] + Integer.signum(d[0]), 1, d[1]), Blocks.CHEST.defaultBlockState());
            out.put(c.offset(d[0], 2, d[1]), Blocks.LANTERN.defaultBlockState());
        }
        clearCampLanes(out, c, r);
    }

    private static void recruitCamp(Map<BlockPos, BlockState> out, BlockPos c) {
        int r = 7;
        campWall(out, c, r, 4, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState());
        for (int[] d : new int[][]{{-5, -5}, {5, -5}, {-5, 5}, {5, 5}}) {
            campTower(out, c, d[0], d[1], 1, 6, Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.DARK_OAK_SLAB.defaultBlockState());
        }
        for (int[] d : new int[][]{{-4, -3}, {4, -3}, {-4, 3}, {4, 3}}) {
            for (int y = 1; y <= 3; y++) for (int x = -1; x <= 1; x++) {
                out.put(c.offset(d[0] + x, y, d[1]), y == 3 ? (((x + d[0]) & 1) == 0 ? Blocks.BLUE_WOOL : Blocks.WHITE_WOOL).defaultBlockState() : Blocks.OAK_FENCE.defaultBlockState());
            }
            out.put(c.offset(d[0], 1, d[1] - Integer.signum(d[1])), Blocks.BARREL.defaultBlockState());
        }
        for (int[] d : new int[][]{{-3, -5}, {3, 5}}) {
            out.put(c.offset(d[0], 1, d[1]), Blocks.CAMPFIRE.defaultBlockState());
            out.put(c.offset(d[0] + 1, 1, d[1]), Blocks.HAY_BLOCK.defaultBlockState());
        }
        clearCampLanes(out, c, r);
    }

    private static void mageChapel(Map<BlockPos, BlockState> out, BlockPos c) {
        int r = 8;
        campWall(out, c, r, 5, Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.CALCITE.defaultBlockState());
        int[][] towers = {{-6, -6}, {6, -6}, {-6, 6}, {6, 6}};
        BlockState[] crowns = {Blocks.RED_NETHER_BRICKS.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState(),
                Blocks.CUT_COPPER.defaultBlockState(), Blocks.AMETHYST_BLOCK.defaultBlockState()};
        for (int i = 0; i < towers.length; i++) {
            campTower(out, c, towers[i][0], towers[i][1], 2, 8, Blocks.QUARTZ_BRICKS.defaultBlockState(), crowns[i]);
            out.put(c.offset(towers[i][0], 9, towers[i][1]), i == 2 ? Blocks.LIGHTNING_ROD.defaultBlockState() : Blocks.END_ROD.defaultBlockState());
        }
        for (int[] d : new int[][]{{-4, -3}, {4, -3}, {-4, 3}, {4, 3}}) {
            out.put(c.offset(d[0], 1, d[1]), Blocks.BOOKSHELF.defaultBlockState());
            out.put(c.offset(d[0], 2, d[1]), Blocks.CHISELED_BOOKSHELF.defaultBlockState());
            out.put(c.offset(d[0] - Integer.signum(d[0]), 1, d[1]), Blocks.ENCHANTING_TABLE.defaultBlockState());
        }
        out.put(c.offset(-3, 0, -2), Blocks.MAGMA_BLOCK.defaultBlockState());
        out.put(c.offset(3, 0, -2), Blocks.PACKED_ICE.defaultBlockState());
        out.put(c.offset(3, 0, 3), Blocks.CUT_COPPER.defaultBlockState());
        clearCampLanes(out, c, r);
    }

    private static void cavalryStable(Map<BlockPos, BlockState> out, BlockPos c) {
        int r = 8;
        campWall(out, c, r, 4, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState());
        for (int[] d : new int[][]{{-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) {
            campTower(out, c, d[0], d[1], 2, 6, Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.DARK_OAK_SLAB.defaultBlockState());
        }
        for (int side : new int[]{-1, 1}) for (int bay = -4; bay <= 4; bay += 4) {
            int z = side * 5;
            for (int x = bay - 1; x <= bay + 1; x++) out.put(c.offset(x, 4, z), Blocks.SPRUCE_SLAB.defaultBlockState());
            for (int y = 1; y <= 3; y++) {
                out.put(c.offset(bay - 1, y, z), Blocks.SPRUCE_FENCE.defaultBlockState());
                out.put(c.offset(bay + 1, y, z), Blocks.SPRUCE_FENCE.defaultBlockState());
            }
            out.put(c.offset(bay, 1, z - side), Blocks.HAY_BLOCK.defaultBlockState());
        }
        for (int[] d : new int[][]{{-5, -2}, {5, 2}, {-2, 5}, {2, -5}}) out.put(c.offset(d[0], 1, d[1]), Blocks.WATER_CAULDRON.defaultBlockState());
        clearCampLanes(out, c, r);
    }

    private static void shieldBarracks(Map<BlockPos, BlockState> out, BlockPos c) {
        int r = 8;
        campWall(out, c, r, 5, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        for (int[] d : new int[][]{{-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) {
            campTower(out, c, d[0], d[1], 2, 7, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState());
        }
        for (int[] d : new int[][]{{-4, -3}, {4, -3}, {-4, 3}, {4, 3}}) {
            out.put(c.offset(d[0], 1, d[1]), Blocks.SMITHING_TABLE.defaultBlockState());
            out.put(c.offset(d[0] - Integer.signum(d[0]), 1, d[1]), Blocks.ANVIL.defaultBlockState());
            out.put(c.offset(d[0], 2, d[1]), Blocks.IRON_BARS.defaultBlockState());
        }
        for (int i = -5; i <= 5; i += 2) {
            if (Math.abs(i) <= 1) continue;
            out.put(c.offset(i, 1, -6), Blocks.IRON_BARS.defaultBlockState());
            out.put(c.offset(-6, 1, i), Blocks.IRON_BARS.defaultBlockState());
        }
        clearCampLanes(out, c, r);
    }

    private static void campWall(Map<BlockPos, BlockState> out, BlockPos c, int r, int h, BlockState wall, BlockState accent) {
        for (int y = 1; y <= h; y++) {
            for (int i = -r; i <= r; i++) {
                putCampWall(out, c, i, y, -r, r, wall, accent);
                putCampWall(out, c, i, y, r, r, wall, accent);
                putCampWall(out, c, -r, y, i, r, wall, accent);
                putCampWall(out, c, r, y, i, r, wall, accent);
            }
        }
        for (int i = -r + 2; i <= r - 2; i += 3) {
            out.put(c.offset(i, h + 1, -r), wall);
            out.put(c.offset(i, h + 1, r), wall);
            out.put(c.offset(-r, h + 1, i), wall);
            out.put(c.offset(r, h + 1, i), wall);
        }
    }

    private static void putCampWall(Map<BlockPos, BlockState> out, BlockPos c, int x, int y, int z, int r, BlockState wall, BlockState accent) {
        boolean gate = y <= 3 && ((Math.abs(z) == r && Math.abs(x) <= 1) || (Math.abs(x) == r && Math.abs(z) <= 1));
        if (gate) return;
        int weather = Math.floorMod(x * 31 + z * 17 + y * 7, 13);
        BlockState state = weather == 0 && wall.is(Blocks.STONE_BRICKS) ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                : weather == 1 && wall.is(Blocks.STONE_BRICKS) ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
                : weather == 2 ? accent : wall;
        out.put(c.offset(x, y, z), state);
    }

    private static void campTower(Map<BlockPos, BlockState> out, BlockPos c, int cx, int cz, int radius, int height, BlockState wall, BlockState roof) {
        for (int y = 1; y <= height; y++) for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
            boolean edge = Math.abs(x) == radius || Math.abs(z) == radius;
            if (edge) out.put(c.offset(cx + x, y, cz + z), Math.floorMod(x + z + y, 9) == 0 && wall.is(Blocks.STONE_BRICKS)
                    ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState() : wall);
            if (y == height) out.put(c.offset(cx + x, y, cz + z), roof);
        }
        for (int x = -radius; x <= radius; x += 2) for (int z : new int[]{-radius, radius}) out.put(c.offset(cx + x, height + 1, cz + z), wall);
        for (int z = -radius; z <= radius; z += 2) for (int x : new int[]{-radius, radius}) out.put(c.offset(cx + x, height + 1, cz + z), wall);
    }

    private static void clearCampLanes(Map<BlockPos, BlockState> out, BlockPos c, int r) {
        for (int i = -r; i <= r; i++) for (int width = -1; width <= 1; width++) for (int y = 1; y <= 3; y++) {
            out.remove(c.offset(i, y, width));
            out.remove(c.offset(width, y, i));
        }
    }

    private static void placeWithSnapshot(ServerLevel level, LivingEntity core, Map<BlockPos, BlockState> blueprint) {
        ListTag snapshots = new ListTag();
        for (Map.Entry<BlockPos, BlockState> entry : blueprint.entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState placed = entry.getValue();
            CompoundTag saved = new CompoundTag();
            saved.putLong("Pos", pos.asLong());
            saved.put("Old", NbtUtils.writeBlockState(level.getBlockState(pos)));
            saved.put("Placed", NbtUtils.writeBlockState(placed));
            snapshots.add(saved);
            level.setBlock(pos, placed, 3);
        }
        core.getPersistentData().put(SNAPSHOT_KEY, snapshots);
    }

    private static void restoreTerrain(ServerLevel level, LivingEntity core) {
        boolean inferno = isInferno(typeOf(core));
        ListTag snapshots = core.getPersistentData().getList(SNAPSHOT_KEY, Tag.TAG_COMPOUND);
        for (int i = snapshots.size() - 1; i >= 0; i--) {
            CompoundTag saved = snapshots.getCompound(i);
            BlockPos pos = BlockPos.of(saved.getLong("Pos"));
            BlockState placed = NbtUtils.readBlockState(level.registryAccess().lookupOrThrow(Registries.BLOCK), saved.getCompound("Placed"));
            BlockState current = level.getBlockState(pos);
            if (!(inferno ? sameInfernoBlock(current, placed) : current.equals(placed))) continue;
            BlockState old = NbtUtils.readBlockState(level.registryAccess().lookupOrThrow(Registries.BLOCK), saved.getCompound("Old"));
            level.setBlock(pos, old, 3);
        }
        level.playSound(null, core.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.5F, 0.62F);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, core.getX(), core.getY() + 1.0D, core.getZ(), 60, 2.0D, 1.5D, 2.0D, 0.08D);
    }

    private static int captureLegacy(net.minecraft.commands.CommandSourceStack source, int radius, int down, int up) {
        Entity marker = source.getEntity();
        if (marker == null) return 0;
        ServerLevel level = source.getLevel();
        BlockPos center = marker.blockPosition();
        Map<BlockPos, BlockState> before = new LinkedHashMap<>();
        for (int x = -radius; x <= radius; x++) for (int y = -down; y <= up; y++) for (int z = -radius; z <= radius; z++) {
            BlockPos pos = center.offset(x, y, z);
            before.put(pos, level.getBlockState(pos));
        }
        UUID coreId = level.getEntitiesOfClass(LivingEntity.class, marker.getBoundingBox().inflate(4.0D),
                        e -> e.isAlive() && e.getTags().contains("PVEBuilding") && !e.getTags().contains(RUNTIME))
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(marker))).map(Entity::getUUID).orElse(null);
        LEGACY_CAPTURES.put(marker.getUUID(), new LegacyCapture(center, before, coreId));
        return before.size();
    }

    private static int bindLegacy(net.minecraft.commands.CommandSourceStack source) {
        Entity marker = source.getEntity();
        if (marker == null) return 0;
        ServerLevel level = source.getLevel();
        LegacyCapture capture = LEGACY_CAPTURES.remove(marker.getUUID());
        if (capture == null) return 0;
        Entity capturedCore = capture.coreId() == null ? null : level.getEntity(capture.coreId());
        LivingEntity core = capturedCore instanceof LivingEntity living && living.isAlive() ? living : null;
        if (core == null) return 0;
        ListTag snapshots = new ListTag();
        for (Map.Entry<BlockPos, BlockState> entry : capture.before().entrySet()) {
            BlockState placed = level.getBlockState(entry.getKey());
            if (placed.equals(entry.getValue())) continue;
            CompoundTag saved = new CompoundTag();
            saved.putLong("Pos", entry.getKey().asLong());
            saved.put("Old", NbtUtils.writeBlockState(entry.getValue()));
            saved.put("Placed", NbtUtils.writeBlockState(placed));
            snapshots.add(saved);
        }
        core.getPersistentData().put(SNAPSHOT_KEY, snapshots);
        core.addTag(LEGACY_MANAGED);
        return snapshots.size();
    }

    private static void queueLegacyRestore(ServerLevel level, LivingEntity core) {
        ListTag snapshots = core.getPersistentData().getList(SNAPSHOT_KEY, Tag.TAG_COMPOUND);
        if (snapshots.isEmpty()) return;
        ArmorStand pending = EntityType.ARMOR_STAND.create(level);
        if (pending == null) return;
        pending.moveTo(core.getX(), core.getY(), core.getZ(), 0.0F, 0.0F);
        pending.setInvisible(true);
        pending.setNoGravity(true);
        pending.setInvulnerable(true);
        pending.addTag(RESTORE_PENDING);
        pending.getPersistentData().put(SNAPSHOT_KEY, snapshots.copy());
        pending.getPersistentData().putLong("DB_RestoreAt", level.getGameTime() + 40L);
        level.addFreshEntity(pending);
    }

    private static void processPendingRestores(ServerLevel level, long tick) {
        if (tick % 5L != 0L) return;
        for (ArmorStand pending : loaded(level, ArmorStand.class,
                e -> e.isAlive() && e.getTags().contains(RESTORE_PENDING)
                        && e.getPersistentData().getLong("DB_RestoreAt") <= tick)) {
            restoreSnapshot(level, pending.getPersistentData().getList(SNAPSHOT_KEY, Tag.TAG_COMPOUND), pending.blockPosition());
            pending.discard();
        }
    }

    private static void restoreSnapshot(ServerLevel level, ListTag snapshots, BlockPos soundPos) {
        for (int i = snapshots.size() - 1; i >= 0; i--) {
            CompoundTag saved = snapshots.getCompound(i);
            BlockPos pos = BlockPos.of(saved.getLong("Pos"));
            BlockState placed = NbtUtils.readBlockState(level.registryAccess().lookupOrThrow(Registries.BLOCK), saved.getCompound("Placed"));
            if (!level.getBlockState(pos).equals(placed) && !level.getBlockState(pos).isAir()) continue;
            BlockState old = NbtUtils.readBlockState(level.registryAccess().lookupOrThrow(Registries.BLOCK), saved.getCompound("Old"));
            level.setBlock(pos, old, 3);
        }
        level.playSound(null, soundPos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.4F, 0.68F);
    }

    private record LegacyCapture(BlockPos center, Map<BlockPos, BlockState> before, UUID coreId) {
    }

    private static BlockPos probeGround(ServerLevel level, BlockPos near, int radius) {
        List<Integer> heights = new ArrayList<>();
        int sample = Math.max(2, radius);
        for (int x = -sample; x <= sample; x += Math.max(1, sample / 2)) for (int z = -sample; z <= sample; z += Math.max(1, sample / 2)) {
            BlockPos surface = findSurface(level, near.offset(x, 0, z));
            if (surface == null || level.getFluidState(surface.above()).isSource()) return null;
            heights.add(surface.getY());
        }
        heights.sort(Integer::compareTo);
        if (heights.isEmpty() || heights.get(heights.size() - 1) - heights.get(0) > Math.max(3, radius / 2)) return null;
        int median = heights.get(heights.size() / 2);
        return new BlockPos(near.getX(), median, near.getZ());
    }

    private static BlockPos findSurface(ServerLevel level, BlockPos near) {
        int min = Math.max(level.getMinBuildHeight(), near.getY() - 10);
        int max = Math.min(level.getMaxBuildHeight() - 2, near.getY() + 8);
        for (int y = max; y >= min; y--) {
            BlockPos pos = new BlockPos(near.getX(), y, near.getZ());
            if (level.getBlockState(pos).isCollisionShapeFullBlock(level, pos) && level.getBlockState(pos.above()).canBeReplaced()) return pos;
        }
        return null;
    }

    private static BlockPos findSafeSpawn(ServerLevel level, BlockPos center, int radius) {
        for (int i = 0; i < 32; i++) {
            int x = RANDOM.nextInt(radius * 2 + 1) - radius;
            int z = RANDOM.nextInt(radius * 2 + 1) - radius;
            BlockPos surface = findSurface(level, center.offset(x, 2, z));
            if (surface != null && level.getBlockState(surface.above()).canBeReplaced() && level.getBlockState(surface.above(2)).canBeReplaced()) return surface.above();
        }
        return center.above();
    }

    private static BlockPos findCampSpawn(ServerLevel level, BlockPos center, int radius) {
        for (int i = 0; i < 48; i++) {
            int x = RANDOM.nextInt(radius * 2 + 1) - radius;
            int z = RANDOM.nextInt(radius * 2 + 1) - radius;
            if (Math.abs(x) <= 1 || Math.abs(z) <= 1) continue;
            BlockPos floor = center.offset(x, 0, z);
            if (level.getBlockState(floor).isCollisionShapeFullBlock(level, floor)
                    && level.getBlockState(floor.above()).canBeReplaced()
                    && level.getBlockState(floor.above(2)).canBeReplaced()) {
                return floor.above();
            }
        }
        return center.offset(2, 1, 2);
    }

    private static void cleanupLinkedUnits(ServerLevel level, UUID coreId) {
        for (LivingEntity entity : loaded(level, LivingEntity.class, living -> living.getPersistentData().hasUUID("DB_CampCore") && living.getPersistentData().getUUID("DB_CampCore").equals(coreId))) {
            entity.getPersistentData().remove("DB_CampCore");
        }
    }

    private static int linkedCount(ServerLevel level, UUID coreId) {
        return loaded(level, LivingEntity.class, living -> living.isAlive() && living.getPersistentData().hasUUID("DB_CampCore") && living.getPersistentData().getUUID("DB_CampCore").equals(coreId)).size();
    }

    private static StructureType typeOf(LivingEntity core) {
        String name = core.getPersistentData().getString(TYPE_KEY);
        if (!name.isEmpty()) try {
            return StructureType.valueOf(name);
        } catch (IllegalArgumentException ignored) {
        }
        for (StructureType type : StructureType.values()) if (core.getTags().contains(type.coreTag)) return type;
        return null;
    }

    private static LivingEntity nearestCore(ServerLevel level, Vec3 pos, StructureType type, double radius) {
        return loaded(level, LivingEntity.class, entity -> entity.isAlive() && typeOf(entity) == type && entity.position().distanceToSqr(pos) <= radius * radius)
                .stream().min(Comparator.comparingDouble(entity -> entity.position().distanceToSqr(pos))).orElse(null);
    }

    private static boolean hasTypeWithin(ServerLevel level, BlockPos pos, StructureType type, double radius) {
        return nearestCore(level, Vec3.atCenterOf(pos), type, radius) != null;
    }

    private static LivingEntity nearestEnemy(ServerLevel level, Vec3 center, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius), e -> e.isAlive() && e.getTags().contains("PVEEnemy"))
                .stream().min(Comparator.comparingDouble(e -> e.position().distanceToSqr(center))).orElse(null);
    }

    private static LivingEntity nearestGate(ServerLevel level, Vec3 center, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius), e -> e.isAlive()
                        && (e.getTags().contains("PVEGate") || e.getTags().contains("PVEGateLure") || e.getTags().contains("PVESideGate")))
                .stream().min(Comparator.comparingDouble(e -> e.position().distanceToSqr(center))).orElse(null);
    }

    private static void damageArea(ServerLevel level, Vec3 center, double radius, float damage, boolean fire) {
        for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius), e -> e.isAlive() && e.getTags().contains("PVEEnemy"))) {
            enemy.hurt(level.damageSources().explosion(null), damage);
            if (fire) enemy.setSecondsOnFire(5);
        }
    }

    private static void clearElementalAuras(LivingEntity entity) {
        List<String> keys = entity.getPersistentData().getAllKeys().stream()
                .filter(key -> key.startsWith("SSR_Aura_") || key.startsWith("SSR_Element"))
                .toList();
        keys.forEach(entity.getPersistentData()::remove);
    }

    private static boolean isDefender(LivingEntity entity) {
        return entity.getTags().contains("PVEDefender") || entity.getTeam() != null && "Defender".equals(entity.getTeam().getName());
    }

    private static boolean isBoss(LivingEntity entity) {
        return entity.getTags().stream().anyMatch(tag -> tag.contains("Commander") || tag.contains("Boss")) || entity.getMaxHealth() >= 180.0F;
    }

    private static boolean isElite(LivingEntity entity) {
        return isBoss(entity) || entity.getTags().stream().anyMatch(tag -> tag.contains("Elite") || tag.contains("Captain") || tag.contains("Juggernaut")) || entity.getMaxHealth() >= 70.0F;
    }

    private static boolean isDefenderElite(LivingEntity entity) {
        return isDefender(entity) && isElite(entity);
    }

    private static Item item(String id, Item fallback) {
        Item found = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return found == null || found == Items.AIR ? fallback : found;
    }

    private static void setBase(LivingEntity entity, net.minecraft.world.entity.ai.attributes.Attribute attribute, double value) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    private static int score(ServerLevel level, String owner, String objective) {
        var obj = level.getScoreboard().getObjective(objective);
        return obj == null ? 0 : level.getScoreboard().getOrCreatePlayerScore(owner, obj).getScore();
    }

    private static void beam(ServerLevel level, Vec3 from, Vec3 to, net.minecraft.core.particles.ParticleOptions particle) {
        Vec3 delta = to.subtract(from);
        int steps = Math.max(4, Mth.ceil(delta.length() * 2.0D));
        for (int i = 0; i <= steps; i++) {
            Vec3 point = from.add(delta.scale(i / (double) steps));
            level.sendParticles(particle, point.x, point.y, point.z, 1, 0, 0, 0, 0);
        }
    }

    private static void ring(ServerLevel level, Vec3 center, double radius, net.minecraft.core.particles.ParticleOptions particle, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0D * i / points;
            level.sendParticles(particle, center.x + Math.cos(angle) * radius, center.y + 0.3D, center.z + Math.sin(angle) * radius, 1, 0, 0.02D, 0, 0);
        }
    }

    private static void notifyNearby(ServerLevel level, Vec3 pos, String message, ChatFormatting color) {
        for (ServerPlayer player : level.players()) if (player.position().distanceToSqr(pos) <= 64.0D * 64.0D) player.sendSystemMessage(Component.literal(message).withStyle(color));
    }

    private static void announce(ServerLevel level, String title, String subtitle, ChatFormatting color) {
        for (ServerPlayer player : level.players()) {
            player.displayClientMessage(Component.literal(title).withStyle(color, ChatFormatting.BOLD), true);
            player.sendSystemMessage(Component.literal("[Defense] ").withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD)
                    .append(Component.literal(title + " - " + subtitle).withStyle(color)));
        }
    }

    private static int audit(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        int structures = loaded(level, LivingEntity.class, e -> e.getTags().contains(RUNTIME)).size();
        int traps = loaded(level, ArmorStand.class, e -> e.getTags().contains("PVERuntimeTrap")).size();
        player.sendSystemMessage(Component.literal("Defender runtime audit: " + structures + " structures, " + traps + " traps.").withStyle(ChatFormatting.AQUA));
        return structures + traps;
    }

    private static <T extends Entity> List<T> loaded(ServerLevel level, Class<T> type, Predicate<T> predicate) {
        Map<UUID, T> found = new LinkedHashMap<>();
        for (ServerPlayer player : level.players()) {
            AABB area = player.getBoundingBox().inflate(256.0D);
            for (T entity : level.getEntitiesOfClass(type, area, predicate)) found.put(entity.getUUID(), entity);
        }
        return new ArrayList<>(found.values());
    }

    private enum StructureType {
        ARCHER_1("PVEArcherTower_Item", "PVEArcherTower", "Archer Tower Lvl 1", 110, 3, 1, false, 0, ChatFormatting.AQUA, true),
        ARCHER_2("PVEArcherTowerLv2_Item", "PVEArcherTower", "Archer Tower Lvl 2", 170, 4, 2, false, 0, ChatFormatting.AQUA, true),
        ARCHER_3("PVEArcherTowerLv3_Item", "PVEArcherTower", "Archer Tower Lvl 3", 230, 5, 3, false, 0, ChatFormatting.GOLD, true),
        WIZARD_1("PVEWizardTower_Item", "PVEWizardTower", "Wizard Tower Lvl 1", 140, 3, 1, false, 0, ChatFormatting.GOLD, true),
        WIZARD_2("PVEWizardTowerLv2_Item", "PVEWizardTower", "Wizard Tower Lvl 2", 200, 4, 2, false, 0, ChatFormatting.AQUA, true),
        WIZARD_3("PVEWizardTowerLv3_Item", "PVEWizardTower", "Wizard Tower Lvl 3", 270, 5, 3, false, 0, ChatFormatting.DARK_PURPLE, true),
        HYMN_1("PVEHymnSpire_Item", "PVEHymnSpire", "Battle Hymn Spire Lvl 1", 130, 3, 1, false, 0, ChatFormatting.LIGHT_PURPLE, true),
        HYMN_2("PVEHymnSpireLv2_Item", "PVEHymnSpire", "Battle Hymn Spire Lvl 2", 180, 4, 2, false, 0, ChatFormatting.AQUA, true),
        HYMN_3("PVEHymnSpireLv3_Item", "PVEHymnSpire", "Battle Hymn Spire Lvl 3", 240, 5, 3, false, 0, ChatFormatting.GOLD, true),
        MORTAR_1("PVEMortar_Item", "PVEMortar", "Mortar Lvl 1", 150, 3, 1, false, 0, ChatFormatting.GOLD, true),
        MORTAR_2("PVEMortarLv2_Item", "PVEMortar", "Mortar Lvl 2", 220, 4, 2, false, 0, ChatFormatting.AQUA, true),
        MORTAR_3("PVEMortarLv3_Item", "PVEMortar", "Mortar Lvl 3", 300, 5, 3, false, 0, ChatFormatting.DARK_RED, true),
        GIANT_XBOW("PVEGiantXbow_Item", "PVEXbow", "Giant Xbow", 240, 4, 1, false, 0, ChatFormatting.DARK_GREEN, true),
        FIRE_XBOW("PVEFireXbow_Item", "PVEXbow", "Fire Xbow", 285, 4, 1, false, 0, ChatFormatting.RED, true),
        ICE_XBOW("PVEIceXbow_Item", "PVEXbow", "Ice Xbow", 285, 4, 1, false, 0, ChatFormatting.AQUA, true),
        INFERNO_1("PVEInfernoTower1_Item", "PVEInfernoTower1", "Inferno Tower Lv.1", 220, 3, 1, false, 0, ChatFormatting.RED),
        INFERNO_2("PVEInfernoTower2_Item", "PVEInfernoTower2", "Inferno Tower Lv.2", 330, 3, 2, false, 0, ChatFormatting.GOLD),
        INFERNO_3("PVEInfernoTower3_Item", "PVEInfernoTower3", "Inferno Tower Lv.3", 480, 3, 3, false, 0, ChatFormatting.AQUA),
        AIR_REPELLER("PVEAirRepeller_Item", "PVEAirRepeller", "Skyhook Air Repeller", 170, 3, 1, false, 0, ChatFormatting.AQUA, true),
        ITEM_COLLECTOR("PVEItemCollector_Item", "PVEItemCollector", "Field Item Collector", 170, 3, 1, false, 0, ChatFormatting.GREEN, true),
        GENERATOR_1("PVEEmeraldGeneratorLv1_Item", "PVEEmeraldGenerator", "Emerald Generator Lvl 1", 160, 3, 1, false, 0, ChatFormatting.GREEN, true),
        GENERATOR_2("PVEEmeraldGeneratorLv2_Item", "PVEEmeraldGenerator", "Emerald Generator Lvl 2", 220, 3, 2, false, 0, ChatFormatting.AQUA, true),
        GENERATOR_3("PVEEmeraldGeneratorLv3_Item", "PVEEmeraldGenerator", "Emerald Generator Lvl 3", 300, 3, 3, false, 0, ChatFormatting.GOLD, true),
        GATEWRIGHT("PVEGatewrightWorkshop_Item", "PVEGatewrightWorkshop", "Gatewright Workshop", 320, 4, 1, true, 0, ChatFormatting.AQUA),
        OBSERVATORY("PVESiegeObservatory_Item", "PVESiegeObservatory", "Siege Observatory", 260, 4, 1, true, 0, ChatFormatting.GOLD),
        ARCANE_BATTERY("PVEArcaneBattery_Item", "PVEArcaneBattery", "Arcane Battery", 280, 4, 1, true, 0, ChatFormatting.LIGHT_PURPLE),
        LIFE_SAVER("PVELifeSaverPedestal_Item", LifeSaverPedestal.TAG, "Life Saver Pedestal", 500, 2, 1, false, 0, ChatFormatting.AQUA),
        FIELD_HOSPITAL("PVEFieldHospital_Item", "PVEFieldHospital", "Field Hospital", 300, 5, 1, true, 0, ChatFormatting.GREEN),
        SOUL_MONOLITH("PVESoulAnchorMonolith_Item", "PVESoulAnchorMonolith", "Soul Anchor Monolith", 420, 4, 1, false, 0, ChatFormatting.DARK_AQUA),
        SANCTUARY("PVESanctuaryLastLight_Item", "PVESanctuaryLastLight", "Sanctuary of Last Light", 480, 5, 1, false, 0, ChatFormatting.YELLOW),
        MUSTER_BELL("PVEGrandMusterBell_Item", "PVEGrandMusterBell", "Grand Muster Bell", 360, 7, 1, false, 0, ChatFormatting.GOLD),
        BASTION("PVEDefenderBastion_Item", "PVEDefenderBastion", "Defender's Bastion", 850, 12, 1, false, 25, ChatFormatting.BLUE),
        RECRUIT_CAMP("PVERecruitCamp_Item", "PVERecruitCamp", "Defender Recruit Camp", 280, 7, 1, false, 8, ChatFormatting.GREEN),
        MAGE_CHAPEL("PVEMageChapel_Item", "PVEMageChapel", "Mage Chapel", 360, 8, 1, false, 8, ChatFormatting.LIGHT_PURPLE),
        CAVALRY_STABLE("PVECavalryStable_Item", "PVECavalryStable", "Cavalry Stable", 400, 8, 1, false, 8, ChatFormatting.AQUA),
        SHIELD_BARRACKS("PVEShieldBarracks_Item", "PVEShieldBarracks", "Shield Barracks", 440, 8, 1, false, 8, ChatFormatting.GRAY);

        private final String itemTag;
        private final String coreTag;
        private final String display;
        private final double hp;
        private final int radius;
        private final int tier;
        private final boolean advanced;
        private final int campCap;
        private final ChatFormatting color;
        private final boolean legacy;
        private final BlockState foundation = Blocks.STONE_BRICKS.defaultBlockState();

        StructureType(String itemTag, String coreTag, String display, double hp, int radius, int tier, boolean advanced, int campCap, ChatFormatting color) {
            this(itemTag, coreTag, display, hp, radius, tier, advanced, campCap, color, false);
        }

        StructureType(String itemTag, String coreTag, String display, double hp, int radius, int tier, boolean advanced, int campCap, ChatFormatting color, boolean legacy) {
            this.itemTag = itemTag;
            this.coreTag = coreTag;
            this.display = display;
            this.hp = hp;
            this.radius = radius;
            this.tier = tier;
            this.advanced = advanced;
            this.campCap = campCap;
            this.color = color;
            this.legacy = legacy;
        }
    }

    private enum TrapType {
        MUTANT_SNARE("PVEMutantSnareTrap_Item", "Mutant Trap", 1, 6.0D, Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE, ChatFormatting.DARK_PURPLE, SoundEvents.IRON_TRAPDOOR_CLOSE, net.minecraft.core.particles.ParticleTypes.PORTAL),
        RECRUIT_AMBUSH("PVERecruitAmbushTrap_Item", "Recruit Ambush", 1, 3.5D, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, ChatFormatting.GOLD, SoundEvents.CHAIN_PLACE, net.minecraft.core.particles.ParticleTypes.CRIT),
        REARMING_BOMB("PVERearmingBombTrap_Item", "Rearming Bomb", 0, 1.5D, Blocks.STONE_PRESSURE_PLATE, ChatFormatting.RED, SoundEvents.GENERIC_EXPLODE, net.minecraft.core.particles.ParticleTypes.EXPLOSION),
        BOMB("PVEBombTrap_Item", "Bomb Trap", 1, 1.1D, Blocks.STONE_PRESSURE_PLATE, ChatFormatting.RED, SoundEvents.GENERIC_EXPLODE, net.minecraft.core.particles.ParticleTypes.EXPLOSION),
        LAUNCH_PAD("PVELaunchPadTrap_Item", "Launch Pad", 1, 1.4D, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, ChatFormatting.AQUA, SoundEvents.FIREWORK_ROCKET_LAUNCH, net.minecraft.core.particles.ParticleTypes.CLOUD),
        ARMOR_BREAKER("PVEArmorBreakerTrap_Item", "Armor Breaker", 1, 1.1D, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, ChatFormatting.DARK_RED, SoundEvents.ITEM_BREAK, net.minecraft.core.particles.ParticleTypes.CRIT),
        WEB_CASKET("PVEWebCasketTrap_Item", "Web Casket", 1, 1.5D, Blocks.OAK_PRESSURE_PLATE, ChatFormatting.WHITE, SoundEvents.SPIDER_AMBIENT, net.minecraft.core.particles.ParticleTypes.POOF),
        SPIKE_PLATE("PVESpikePlateTrap_Item", "Spike Plate", 5, 1.1D, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, ChatFormatting.DARK_RED, SoundEvents.PLAYER_ATTACK_CRIT, net.minecraft.core.particles.ParticleTypes.DAMAGE_INDICATOR),
        TAR_BASIN("PVETarBasinTrap_Item", "Tar Basin", 1, 1.8D, Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE, ChatFormatting.DARK_GRAY, SoundEvents.SLIME_SQUISH, net.minecraft.core.particles.ParticleTypes.SQUID_INK),
        FROST_RUNE("PVEFrostRuneTrap_Item", "Frost Rune", 1, 2.2D, Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, ChatFormatting.AQUA, SoundEvents.GLASS_BREAK, net.minecraft.core.particles.ParticleTypes.SNOWFLAKE),
        FLAME_GUTTER("PVEFlameGutterTrap_Item", "Flame Gutter", 1, 2.5D, Blocks.STONE_PRESSURE_PLATE, ChatFormatting.RED, SoundEvents.FIRECHARGE_USE, net.minecraft.core.particles.ParticleTypes.FLAME),
        THUNDER_CONDUCTOR("PVEThunderConductorTrap_Item", "Thunder Conductor", 1, 3.5D, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, ChatFormatting.YELLOW, SoundEvents.LIGHTNING_BOLT_THUNDER, net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK),
        HOLY_SEAL("PVEHolySealTrap_Item", "Holy Seal", 1, 2.8D, Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, ChatFormatting.GOLD, SoundEvents.BEACON_ACTIVATE, net.minecraft.core.particles.ParticleTypes.END_ROD);

        private final String itemTag;
        private final String display;
        private final int uses;
        private final double triggerRadius;
        private final Block plate;
        private final ChatFormatting color;
        private final net.minecraft.sounds.SoundEvent sound;
        private final net.minecraft.core.particles.ParticleOptions particle;

        boolean matches(LivingEntity enemy) {
            if (this == MUTANT_SNARE) return enemy.getTags().contains("PVEMutant")
                    || ForgeRegistries.ENTITY_TYPES.getKey(enemy.getType()).getPath().contains("mutant");
            if (this == RECRUIT_AMBUSH) return ForgeRegistries.ENTITY_TYPES.getKey(enemy.getType()).getNamespace().equals("recruits");
            return true;
        }

        TrapType(String itemTag, String display, int uses, double triggerRadius, Block plate, ChatFormatting color,
                 net.minecraft.sounds.SoundEvent sound, net.minecraft.core.particles.ParticleOptions particle) {
            this.itemTag = itemTag;
            this.display = display;
            this.uses = uses;
            this.triggerRadius = triggerRadius;
            this.plate = plate;
            this.color = color;
            this.sound = sound;
            this.particle = particle;
        }
    }

    private enum UnitKind {
        RECRUIT("PVERecruit", "Recruit", 24, 3.0, ChatFormatting.GREEN),
        KNIGHT("PVEKnight", "Knight", 36, 6.0, ChatFormatting.BLUE),
        ARCHER("PVEArcher", "Archer", 27, 4.0, ChatFormatting.DARK_GREEN),
        HEALER("PVEHolyMage", "Healer", 30, 3.0, ChatFormatting.YELLOW),
        CAPTAIN("PVECaptain", "Captain", 55, 8.0, ChatFormatting.GOLD),
        FIRE_MAGE("PVEFireChapelMage", "Fire Mage", 32, 4.0, ChatFormatting.RED),
        FROST_MAGE("PVEFrostChapelMage", "Frost Mage", 32, 4.0, ChatFormatting.AQUA),
        THUNDER_MAGE("PVEThunderChapelMage", "Thunder Mage", 32, 4.0, ChatFormatting.YELLOW),
        CAVALRY("PVECavalry", "Cavalry", 36, 7.0, ChatFormatting.AQUA),
        GUARDIAN("PVEGuardian", "Guardian", 42, 6.0, ChatFormatting.GRAY),
        JUGGERNAUT("PVEJuggernaut", "Metal Juggernaut", 96, 10.0, ChatFormatting.DARK_RED);

        private final String tag;
        private final String display;
        private final double hp;
        private final double damage;
        private final ChatFormatting color;

        UnitKind(String tag, String display, double hp, double damage, ChatFormatting color) {
            this.tag = tag;
            this.display = display;
            this.hp = hp;
            this.damage = damage;
            this.color = color;
        }
    }
}
