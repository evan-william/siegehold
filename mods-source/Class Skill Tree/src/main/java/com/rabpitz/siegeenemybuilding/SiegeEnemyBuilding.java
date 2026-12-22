package com.rabpitz.siegeenemybuilding;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import virtuoel.pehkui.api.ScaleData;
import virtuoel.pehkui.api.ScaleTypes;

import java.util.ArrayList;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

@Mod(SiegeEnemyBuilding.MODID)
public final class SiegeEnemyBuilding {
    public static final String MODID = "siege_enemy_building";
    private static final Map<UUID, CommanderState> COMMANDERS = new HashMap<>();
    private static final Map<UUID, DynastyCommanderState> DYNASTY_COMMANDERS = new HashMap<>();
    private static final Map<UUID, StructureCommanderState> DRAGON_COMMANDERS = new HashMap<>();
    private static final Map<UUID, StructureCommanderState> HEXBOUND_COMMANDERS = new HashMap<>();
    private static final Map<UUID, ActiveCastle> CASTLES = new HashMap<>();
    private static final Map<UUID, ActiveToriiGate> TORII_GATES = new HashMap<>();
    private static final Map<UUID, ActiveDragonAerie> DRAGON_AERIES = new HashMap<>();
    private static final Map<UUID, ActiveHexboundSpire> HEXBOUND_SPIRES = new HashMap<>();
    private static final Map<UUID, ActiveCastle> GATES = new HashMap<>();
    private static final Map<UUID, ActiveMachine> MACHINES = new HashMap<>();
    private static final List<PendingConstruction> PENDING_CONSTRUCTIONS = new ArrayList<>();
    private static final List<PendingToriiConstruction> PENDING_TORII_CONSTRUCTIONS = new ArrayList<>();
    private static final List<PendingFactionConstruction> PENDING_FACTION_CONSTRUCTIONS = new ArrayList<>();
    private static final List<Shell> SHELLS = new ArrayList<>();
    private static final List<TimedBlocks> TIMED_BLOCKS = new ArrayList<>();
    private static final Random RANDOM = new Random();
    private static final int MAX_ACTIVE_SHELLS = 48;
    private static final int MAX_TIMED_BLOCK_GROUPS = 140;
    private static final int MAX_MACHINE_TRACKS = 96;
    private static int forcedNextGeneralCastleLevel;

    public SiegeEnemyBuilding() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        DefenderStructureRuntime.registerCommands(event);
        event.getDispatcher().register(Commands.literal("siegeenemy_toggle_general_castle1")
                .requires(source -> source.hasPermission(2))
                .executes(context -> forceNextGeneralCastle(context.getSource(), 1)));
        event.getDispatcher().register(Commands.literal("siegeenemy_toggle_general_castle2")
                .requires(source -> source.hasPermission(2))
                .executes(context -> forceNextGeneralCastle(context.getSource(), 2)));
        event.getDispatcher().register(Commands.literal("siegeenemy_toggle_general_castle3")
                .requires(source -> source.hasPermission(2))
                .executes(context -> forceNextGeneralCastle(context.getSource(), 3)));
    }

    private static int forceNextGeneralCastle(CommandSourceStack source, int level) {
        forcedNextGeneralCastleLevel = level;
        source.sendSuccess(() -> Component.literal("Next Warbrand General castle forced to Lv." + level + " once.").withStyle(ChatFormatting.GOLD), true);
        return level;
    }

    @SubscribeEvent
    public void onInfernoTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Sniffer core && core.level() instanceof ServerLevel level)
            DefenderStructureRuntime.tickInfernoCore(core, level);
    }

    @SubscribeEvent
    public void serverTick(TickEvent.ServerTickEvent event) {
        DefenderStructureRuntime.serverTick(event);
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = event.getServer();
        long tick = server.overworld().getGameTime();
        Set<UUID> seenCommanders = new HashSet<>();
        Set<UUID> seenDynasty = new HashSet<>();
        Set<UUID> seenDragon = new HashSet<>();
        Set<UUID> seenHexbound = new HashSet<>();
        for (ServerLevel level : server.getAllLevels()) {
            if (tick % 60L == 0L) {
                scanWarbrandCommanders(level, tick, seenCommanders);
                scanDynastyCommanders(level, tick, seenDynasty);
                scanDragonCommanders(level, tick, seenDragon);
                scanHexboundCommanders(level, tick, seenHexbound);
            }
            tickPendingConstructions(level, tick);
            tickPendingToriiConstructions(level, tick);
            tickPendingFactionConstructions(level, tick);
            tickCastles(level, tick);
            tickToriiGates(level, tick);
            tickDragonAeries(level, tick);
            tickHexboundSpires(level, tick);
            tickShells(level);
            tickTimedBlocks(level, tick);
        }
        COMMANDERS.entrySet().removeIf(e -> tick - e.getValue().lastSeenTick > 80);
        DYNASTY_COMMANDERS.entrySet().removeIf(e -> tick - e.getValue().lastSeenTick > 100 && !TORII_GATES.containsKey(e.getKey()) && !hasPendingToriiConstruction(e.getKey()));
        DRAGON_COMMANDERS.entrySet().removeIf(e -> tick - e.getValue().lastSeenTick > 100 && !DRAGON_AERIES.containsKey(e.getKey()) && !hasPendingFactionConstruction(e.getKey()));
        HEXBOUND_COMMANDERS.entrySet().removeIf(e -> tick - e.getValue().lastSeenTick > 100 && !HEXBOUND_SPIRES.containsKey(e.getKey()) && !hasPendingFactionConstruction(e.getKey()));
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        DefenderStructureRuntime.onHurt(event);
        LivingEntity target = event.getEntity();
        if (target.getCommandSenderWorld().isClientSide || !(target.level() instanceof ServerLevel level)) {
            return;
        }
        if (target.getTags().contains("SEBReverseGate")) {
            ActiveCastle castle = GATES.get(target.getUUID());
            if (castle != null) {
                Entity attacker = event.getSource().getEntity();
                if (castle.allied && (attacker == null || !attacker.getTags().contains("PVEEnemy"))) {
                    event.setCanceled(true);
                    return;
                }
                event.setCanceled(true);
                float hp = target.getPersistentData().getFloat("SEBGateHp");
                hp -= Math.max(1.0F, event.getAmount());
                target.getPersistentData().putFloat("SEBGateHp", hp);
                target.setCustomName(Component.literal((castle.allied ? "Alliance Gate " : "Reverse Gate ")
                        + Math.max(0, Math.round(hp))).withStyle(castle.allied ? ChatFormatting.GREEN : ChatFormatting.RED, ChatFormatting.BOLD));
                level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0D, target.getZ(), 28, 0.65D, 0.9D, 0.65D, 0.08D);
                playGlobal(level, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.1F, 0.72F);
                if (hp <= 0.0F) {
                    destroyGate(level, castle, target.getUUID(), true);
                }
            }
        } else if (target.getTags().contains("SEBMachineCore")) {
            ActiveMachine machine = MACHINES.get(target.getUUID());
            if (machine != null) {
                event.setCanceled(true);
                machine.hp -= Math.max(1.0F, event.getAmount());
                target.setCustomName(Component.literal(machine.name + " " + Math.max(0, Math.round(machine.hp))).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
                level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0D, target.getZ(), 20, 0.75D, 0.55D, 0.75D, 0.07D);
                playGlobal(level, SoundEvents.ANVIL_LAND, 0.75F, 1.55F);
                if (machine.hp <= 0.0F) {
                    destroyMachine(level, machine, true);
                }
            }
        } else if (target.getTags().contains("SEBDynastyEcho")) {
            Entity attacker = event.getSource().getEntity();
            if (target.getTags().contains("SEBAllianceEcho")
                    && (attacker == null || !attacker.getTags().contains("PVEEnemy"))) {
                event.setCanceled(true);
                return;
            }
            event.setCanceled(true);
            int hp = Math.max(0, target.getPersistentData().getInt("SEBEchoHp") - 1);
            target.getPersistentData().putInt("SEBEchoHp", hp);
            target.setCustomName(Component.literal(target.getPersistentData().getString("SEBEchoName") + " " + hp).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0D, target.getZ(), 22, 0.45D, 0.65D, 0.45D, 0.08D);
            playGlobal(level, SoundEvents.AMETHYST_BLOCK_HIT, 0.95F, 0.78F);
            if (hp <= 0) {
                level.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY() + 1.0D, target.getZ(), 38, 0.55D, 0.8D, 0.55D, 0.08D);
                playGlobal(level, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.85F, 0.65F);
                target.discard();
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        DefenderStructureRuntime.onDeath(event);
        LivingEntity dead = event.getEntity();
        if (dead.level() instanceof ServerLevel level) {
            if (dead.getTags().contains("PVEWarbrandCommander")) {
                cleanupPendingConstruction(level, dead.getUUID());
                ActiveCastle castle = CASTLES.remove(dead.getUUID());
                if (castle != null) {
                    destroyCastle(level, castle, true);
                }
            } else if (dead.getTags().contains("PVEDynastyCommander")) {
                cleanupPendingToriiConstruction(level, dead.getUUID());
                ActiveToriiGate gate = TORII_GATES.remove(dead.getUUID());
                if (gate != null) {
                    destroyToriiGate(level, gate, true);
                }
                DYNASTY_COMMANDERS.remove(dead.getUUID());
            } else if (dead.getTags().contains("PVEDragonMarshal")) {
                cleanupPendingFactionConstruction(level, dead.getUUID());
                ActiveDragonAerie aerie = DRAGON_AERIES.remove(dead.getUUID());
                if (aerie != null) destroyDragonAerie(level, aerie, true);
                DRAGON_COMMANDERS.remove(dead.getUUID());
            } else if (dead.getTags().contains("PVEHexboundArchon")) {
                cleanupPendingFactionConstruction(level, dead.getUUID());
                ActiveHexboundSpire spire = HEXBOUND_SPIRES.remove(dead.getUUID());
                if (spire != null) destroyHexboundSpire(level, spire, true);
                HEXBOUND_COMMANDERS.remove(dead.getUUID());
            } else if (dead.getTags().contains("PVEKing")) {
                cleanupReverseSiege(level, true);
                cleanupToriiGates(level, true);
                cleanupDragonAeries(level, true);
                cleanupHexboundSpires(level, true);
            } else if (dead.getTags().contains("PVEGate") || dead.getTags().contains("PVEGateLure")) {
                cleanupMachines(level, true);
            }
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        DefenderStructureRuntime.interact(event);
    }

    private static void scanWarbrandCommanders(ServerLevel level, long tick, Set<UUID> seenCommanders) {
        HashSet<UUID> localSeen = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            AABB scan = player.getBoundingBox().inflate(220.0D);
            for (LivingEntity commander : level.getEntitiesOfClass(LivingEntity.class, scan, e -> e.isAlive() && e.getTags().contains("PVEWarbrandCommander"))) {
                if (!localSeen.add(commander.getUUID())) {
                    continue;
                }
                seenCommanders.add(commander.getUUID());
                CommanderState state = COMMANDERS.computeIfAbsent(commander.getUUID(), id -> new CommanderState(tick));
                state.lastSeenTick = tick;
                if (CASTLES.containsKey(commander.getUUID()) || hasPendingConstruction(commander.getUUID())) {
                    continue;
                }
                if (tick - state.firstSeenTick >= 400 && tick >= state.nextBuildAttemptTick) {
                    int forced = forcedNextGeneralCastleLevel;
                    if (isAllianceCommander(commander)) {
                        state.nextBuildAttemptTick = tick + 400;
                        startCastleConstruction(level, commander, 1 + RANDOM.nextInt(3), tick);
                    } else if (forced >= 1 && forced <= 3) {
                        forcedNextGeneralCastleLevel = 0;
                        state.nextBuildAttemptTick = tick + 400;
                        startCastleConstruction(level, commander, forced, tick);
                    } else if (!state.surveyAnnounced && RANDOM.nextInt(3) != 0) {
                        state.surveyAnnounced = true;
                        state.nextBuildAttemptTick = tick + 200;
                        announceEngineeringSurvey(level, commander);
                    } else {
                        state.nextBuildAttemptTick = tick + 400;
                        state.surveyAnnounced = false;
                        int levelPick = 1 + RANDOM.nextInt(3);
                        startCastleConstruction(level, commander, levelPick, tick);
                    }
                }
            }
        }
    }

    private static void scanDynastyCommanders(ServerLevel level, long tick, Set<UUID> seenDynasty) {
        HashSet<UUID> localSeen = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            AABB scan = player.getBoundingBox().inflate(240.0D);
            for (LivingEntity commander : level.getEntitiesOfClass(LivingEntity.class, scan, e -> e.isAlive() && e.getTags().contains("PVEDynastyCommander"))) {
                if (!localSeen.add(commander.getUUID())) {
                    continue;
                }
                seenDynasty.add(commander.getUUID());
                DynastyCommanderState state = DYNASTY_COMMANDERS.computeIfAbsent(commander.getUUID(), id -> new DynastyCommanderState(tick));
                state.lastSeenTick = tick;
                if (TORII_GATES.containsKey(commander.getUUID()) || hasPendingToriiConstruction(commander.getUUID())) {
                    continue;
                }
                if (tick - state.firstSeenTick >= 400L && tick >= state.nextBuildAttemptTick) {
                    state.nextBuildAttemptTick = tick + 600L;
                    startToriiConstruction(level, commander, tick);
                }
            }
        }
    }

    private static void scanDragonCommanders(ServerLevel level, long tick, Set<UUID> seen) {
        scanFactionStructureCommanders(level, tick, seen, "PVEDragonMarshal", StructureKind.DRAGON_AERIE,
                DRAGON_COMMANDERS, DRAGON_AERIES.keySet());
    }

    private static void scanHexboundCommanders(ServerLevel level, long tick, Set<UUID> seen) {
        scanFactionStructureCommanders(level, tick, seen, "PVEHexboundArchon", StructureKind.HEXBOUND_SPIRE,
                HEXBOUND_COMMANDERS, HEXBOUND_SPIRES.keySet());
    }

    private static void scanFactionStructureCommanders(ServerLevel level, long tick, Set<UUID> seen,
                                                        String commanderTag, StructureKind kind,
                                                        Map<UUID, StructureCommanderState> states,
                                                        Set<UUID> activeStructures) {
        HashSet<UUID> localSeen = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            AABB scan = player.getBoundingBox().inflate(240.0D);
            for (LivingEntity commander : level.getEntitiesOfClass(LivingEntity.class, scan,
                    entity -> entity.isAlive() && entity.getTags().contains(commanderTag))) {
                if (!localSeen.add(commander.getUUID())) continue;
                seen.add(commander.getUUID());
                StructureCommanderState state = states.computeIfAbsent(commander.getUUID(), id -> new StructureCommanderState(tick));
                state.lastSeenTick = tick;
                if (activeStructures.contains(commander.getUUID()) || hasPendingFactionConstruction(commander.getUUID())) continue;
                var data = commander.getPersistentData();
                String startKey = kind == StructureKind.DRAGON_AERIE ? "PVEDragonAerieFirstSeen" : "PVEHexSpireFirstSeen";
                if (!data.contains(startKey)) data.putLong(startKey, tick);
                long delay = kind == StructureKind.DRAGON_AERIE ? 2400L : 400L;
                if (tick - data.getLong(startKey) >= delay && tick >= state.nextBuildAttemptTick) {
                    state.nextBuildAttemptTick = tick + 800L;
                    startFactionConstruction(level, commander, kind, tick);
                }
            }
        }
    }

    private static void announceEngineeringSurvey(ServerLevel level, LivingEntity commander) {
        Vec3 pos = commander.position();
        boolean allied = isAllianceCommander(commander);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.literal(allied ? "[Alliance Engineering] " : "[Reverse Siege] ")
                    .withStyle(allied ? ChatFormatting.GREEN : ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                    .append(Component.literal("Warbrand engineers are surveying the battlefield.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        }
        runCommand(level, pos, "title @a title {\"text\":\"" + (allied ? "ALLIANCE ENGINEERS" : "ENEMY ENGINEERS") + "\",\"color\":\"" + (allied ? "green" : "dark_red") + "\",\"bold\":true}");
        runCommand(level, pos, "title @a subtitle {\"text\":\"" + (allied ? "Warbrand prepares a defender stronghold" : "They are measuring the ground for a reverse siege") + "\",\"color\":\"gold\",\"bold\":true}");
        playGlobal(level, SoundEvents.RAID_HORN.value(), 1.8F, 0.45F);
        playGlobal(level, SoundEvents.ANVIL_PLACE, 1.3F, 0.55F);
        playGlobal(level, SoundEvents.STONE_BREAK, 1.4F, 0.62F);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.4D, pos.z, 180, 8.0D, 2.4D, 8.0D, 0.08D);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, pos.x, pos.y + 1.8D, pos.z, 28, 5.0D, 1.8D, 5.0D, 0.02D);
    }

    private static void tickCastles(ServerLevel level, long tick) {
        Iterator<Map.Entry<UUID, ActiveCastle>> iterator = CASTLES.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveCastle castle = iterator.next().getValue();
            if (!castle.dimension.equals(level.dimension().location())) {
                continue;
            }
            Entity rawCommander = level.getEntity(castle.commander);
            if (!(rawCommander instanceof LivingEntity commander) || !commander.isAlive()) {
                destroyCastle(level, castle, true);
                iterator.remove();
                continue;
            }
            lockGeneralCommander(commander, castle.center, tick % 20L == 0L);
            if (tick >= castle.nextRefreshTick) {
                castle.nextRefreshTick = tick + 80;
                sendCastleToNewViewers(level, castle);
            }
            if (tick >= castle.nextSpawnTick) {
                castle.nextSpawnTick = tick + (castle.level == 1 ? 300 : castle.level == 2 ? 500 : 400);
                int count = castle.level == 1 ? 1 : castle.level == 2 ? 2 : 3;
                for (int i = 0; i < count && !castle.allied; i++) {
                    spawnGeneralPool(level, castle.spawnPoint.add((RANDOM.nextDouble() - 0.5D) * 5.0D, 0.0D, (RANDOM.nextDouble() - 0.5D) * 5.0D));
                }
            }
            if (!castle.allied && castle.level == 3 && tick % 100L == 0L) {
                applyMoraleDrop(level, castle.center);
            }
            for (Turret turret : castle.turrets) {
                tickTurret(level, castle, turret, tick);
            }
            for (ActiveMachine machine : new ArrayList<>(castle.machines)) {
                tickMachine(level, machine, tick);
            }
        }
    }

    private static boolean hasPendingConstruction(UUID commanderId) {
        for (PendingConstruction pending : PENDING_CONSTRUCTIONS) {
            if (pending.commander.equals(commanderId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPendingToriiConstruction(UUID commanderId) {
        for (PendingToriiConstruction pending : PENDING_TORII_CONSTRUCTIONS) {
            if (pending.commander.equals(commanderId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPendingFactionConstruction(UUID commanderId) {
        for (PendingFactionConstruction pending : PENDING_FACTION_CONSTRUCTIONS) {
            if (pending.commander.equals(commanderId)) return true;
        }
        return false;
    }

    private static void startCastleConstruction(ServerLevel level, LivingEntity commander, int castleLevel, long tick) {
        Vec3 anchor = constructionAnchor(level, commander);
        BlockPos floor = findFloor(level, blockAt(anchor));
        Vec3 buildPos = Vec3.atCenterOf(floor.above());
        lockGeneralCommander(commander, buildPos, true);
        commander.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 4, true, false));
        commander.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false));
        PendingConstruction pending = new PendingConstruction(level.dimension().location(), commander.getUUID(), castleLevel, buildPos, tick + 300L);
        buildConstructionPreview(level, pending);
        PENDING_CONSTRUCTIONS.add(pending);
        announceConstruction(level, commander, castleLevel, buildPos);
    }

    private static void startToriiConstruction(ServerLevel level, LivingEntity commander, long tick) {
        Vec3 anchor = constructionAnchor(level, commander);
        BlockPos floor = findFloor(level, blockAt(anchor));
        Vec3 buildPos = Vec3.atCenterOf(floor.above());
        lockGeneralCommander(commander, buildPos, true);
        commander.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 4, true, false));
        commander.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false));
        PendingToriiConstruction pending = new PendingToriiConstruction(level.dimension().location(), commander.getUUID(), buildPos, tick + 300L);
        buildToriiConstructionPreview(level, pending);
        PENDING_TORII_CONSTRUCTIONS.add(pending);
        announceToriiConstruction(level, commander, buildPos);
    }

    private static void startFactionConstruction(ServerLevel level, LivingEntity commander, StructureKind kind, long tick) {
        Vec3 anchor = constructionAnchor(level, commander);
        BlockPos floor = findFloor(level, blockAt(anchor));
        Vec3 buildPos = Vec3.atCenterOf(floor.above());
        lockGeneralCommander(commander, buildPos, true);
        commander.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 380, 4, true, false));
        commander.addEffect(new MobEffectInstance(MobEffects.GLOWING, 380, 0, true, false));
        PendingFactionConstruction pending = new PendingFactionConstruction(level.dimension().location(),
                commander.getUUID(), buildPos, tick + 300L, kind, isAllianceCommander(commander));
        buildFactionConstructionPreview(level, pending);
        PENDING_FACTION_CONSTRUCTIONS.add(pending);
        announceFactionConstruction(level, pending);
    }

    private static void tickPendingConstructions(ServerLevel level, long tick) {
        Iterator<PendingConstruction> iterator = PENDING_CONSTRUCTIONS.iterator();
        while (iterator.hasNext()) {
            PendingConstruction pending = iterator.next();
            if (!pending.dimension.equals(level.dimension().location())) {
                continue;
            }
            Entity raw = level.getEntity(pending.commander);
            if (!(raw instanceof LivingEntity commander) || !commander.isAlive()) {
                restoreBlocks(level, pending.previewBlocks);
                iterator.remove();
                continue;
            }
            if (tick >= pending.nextPulseTick) {
                pending.nextPulseTick = tick + 8L;
                pulseConstruction(level, commander, pending, tick);
            }
            if (tick >= pending.finishTick) {
                restoreBlocks(level, pending.previewBlocks);
                buildCastle(level, commander, pending.castleLevel, tick);
                iterator.remove();
            }
        }
    }

    private static void tickPendingToriiConstructions(ServerLevel level, long tick) {
        Iterator<PendingToriiConstruction> iterator = PENDING_TORII_CONSTRUCTIONS.iterator();
        while (iterator.hasNext()) {
            PendingToriiConstruction pending = iterator.next();
            if (!pending.dimension.equals(level.dimension().location())) {
                continue;
            }
            Entity raw = level.getEntity(pending.commander);
            if (!(raw instanceof LivingEntity commander) || !commander.isAlive()) {
                restoreBlocks(level, pending.previewBlocks);
                iterator.remove();
                continue;
            }
            if (tick >= pending.nextPulseTick) {
                pending.nextPulseTick = tick + 8L;
                pulseToriiConstruction(level, commander, pending, tick);
            }
            if (tick >= pending.finishTick) {
                restoreBlocks(level, pending.previewBlocks);
                buildToriiGate(level, commander, tick);
                iterator.remove();
            }
        }
    }

    private static void tickPendingFactionConstructions(ServerLevel level, long tick) {
        Iterator<PendingFactionConstruction> iterator = PENDING_FACTION_CONSTRUCTIONS.iterator();
        while (iterator.hasNext()) {
            PendingFactionConstruction pending = iterator.next();
            if (!pending.dimension.equals(level.dimension().location())) continue;
            Entity raw = level.getEntity(pending.commander);
            if (!(raw instanceof LivingEntity commander) || !commander.isAlive()) {
                restoreBlocks(level, pending.previewBlocks);
                iterator.remove();
                continue;
            }
            if (tick >= pending.nextPulseTick) {
                pending.nextPulseTick = tick + 8L;
                pulseFactionConstruction(level, commander, pending, tick);
            }
            if (tick >= pending.finishTick) {
                restoreBlocks(level, pending.previewBlocks);
                if (pending.kind == StructureKind.DRAGON_AERIE) buildDragonAerie(level, commander, pending.center, tick);
                else buildHexboundSpire(level, commander, pending.center, tick);
                iterator.remove();
            }
        }
    }

    private static void announceConstruction(ServerLevel level, LivingEntity commander, int castleLevel, Vec3 pos) {
        boolean allied = isAllianceCommander(commander);
        Component message = Component.literal(allied ? "[Alliance Engineering] " : "[Reverse Siege] ")
                .withStyle(allied ? ChatFormatting.GREEN : ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                .append(Component.literal("Warbrand engineers are constructing Castle Lv." + castleLevel
                        + (allied ? " at the Alliance Spot!" : " at their raid anchor!"))
                        .withStyle(allied ? ChatFormatting.GOLD : ChatFormatting.RED, ChatFormatting.BOLD));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
            player.displayClientMessage(Component.literal(allied ? "Alliance construction has begun. Defend the commander."
                    : "Enemy construction started. Stop the commander now.")
                    .withStyle(allied ? ChatFormatting.GREEN : ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
        }
        runCommand(level, pos, "title @a title {\"text\":\"" + (allied ? "ALLIANCE ENGINEERING" : "REVERSE SIEGE") + "\",\"color\":\"" + (allied ? "green" : "dark_red") + "\",\"bold\":true}");
        runCommand(level, pos, "title @a subtitle {\"text\":\"Warbrand engineers are raising a " + (allied ? "defender stronghold" : "hostile castle") + "\",\"color\":\"gold\",\"bold\":true}");
        playGlobal(level, SoundEvents.RAID_HORN.value(), 2.0F, 0.52F);
        playGlobal(level, SoundEvents.ANVIL_PLACE, 1.7F, 0.45F);
        playGlobal(level, SoundEvents.IRON_GOLEM_REPAIR, 1.4F, 0.58F);
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.5D, pos.z, 5, 2.0D, 1.0D, 2.0D, 0.0D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.4D, pos.z, 260, 9.0D, 3.2D, 9.0D, 0.08D);
    }

    private static void announceToriiConstruction(ServerLevel level, LivingEntity commander, Vec3 pos) {
        boolean allied = isAllianceCommander(commander);
        Component message = Component.literal(allied ? "[Alliance Engineering] " : "[Reverse Siege] ")
                .withStyle(allied ? ChatFormatting.GREEN : ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                .append(Component.literal(allied ? "Dynasty engineers are raising an allied Thunder Torii!"
                        : "Dynasty engineers are raising a Thunder Torii at their raid anchor!")
                        .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
            player.displayClientMessage(Component.literal(allied ? "An allied Dynasty shrine is taking shape."
                    : "Dynasty shrine construction started. Stop the commander now.").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
        }
        runCommand(level, pos, "title @a title {\"text\":\"" + (allied ? "ALLIANCE ENGINEERING" : "DYNASTY ENGINEERS") + "\",\"color\":\"" + (allied ? "green" : "light_purple") + "\",\"bold\":true}");
        runCommand(level, pos, "title @a subtitle {\"text\":\"" + (allied ? "A defender Thunder Torii rises at the Alliance Spot" : "A hostile Thunder Torii is being raised") + "\",\"color\":\"gold\",\"bold\":true}");
        playGlobal(level, SoundEvents.RAID_HORN.value(), 2.0F, 0.68F);
        playGlobal(level, SoundEvents.ANVIL_PLACE, 1.55F, 0.56F);
        playGlobal(level, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.45F);
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 1.5D, pos.z, 180, 8.0D, 3.0D, 8.0D, 0.08D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 1.0D, pos.z, 120, 7.0D, 2.2D, 7.0D, 0.14D);
    }

    private static void pulseConstruction(ServerLevel level, LivingEntity commander, PendingConstruction pending, long tick) {
        Vec3 pos = pending.center;
        int phase = (int) Math.max(0L, pending.finishTick - tick);
        if (pending.pulseCount % 5 == 0) {
            int seconds = Math.max(1, (phase + 19) / 20);
            boolean allied = isAllianceCommander(commander);
            runCommand(level, pos, "title @a title {\"text\":\"" + (allied ? "ALLIANCE ENGINEERING" : "REVERSE SIEGE") + "\",\"color\":\"" + (allied ? "green" : "dark_red") + "\",\"bold\":true}");
            runCommand(level, pos, "title @a subtitle {\"text\":\"" + (allied ? "Allied" : "Enemy") + " engineers finish construction in " + seconds + "s\",\"color\":\"gold\",\"bold\":true}");
        }
        lockGeneralCommander(commander, pos, true);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.4D, pos.z, 90, 7.5D, 2.6D, 7.5D, 0.06D);
        level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y + 1.0D, pos.z, 45, 6.0D, 1.5D, 6.0D, 0.12D);
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.0D, pos.z, 1, 1.0D, 0.5D, 1.0D, 0.0D);
        playGlobal(level, SoundEvents.ANVIL_LAND, 0.9F, 0.48F + RANDOM.nextFloat() * 0.16F);
        playGlobal(level, SoundEvents.STONE_BREAK, 1.15F, 0.65F + RANDOM.nextFloat() * 0.22F);
        if (pending.pulseCount++ % 2 == 0) {
            sendBlocks(level, pos, pending.previewBlocks, false);
            playGlobal(level, SoundEvents.BELL_BLOCK, 1.2F, 0.62F);
        }
    }

    private static void pulseToriiConstruction(ServerLevel level, LivingEntity commander, PendingToriiConstruction pending, long tick) {
        Vec3 pos = pending.center;
        int phase = (int) Math.max(0L, pending.finishTick - tick);
        if (pending.pulseCount % 5 == 0) {
            int seconds = Math.max(1, (phase + 19) / 20);
            boolean allied = isAllianceCommander(commander);
            runCommand(level, pos, "title @a title {\"text\":\"" + (allied ? "ALLIANCE TORII" : "THUNDER TORII") + "\",\"color\":\"light_purple\",\"bold\":true}");
            runCommand(level, pos, "title @a subtitle {\"text\":\"" + (allied ? "Allied" : "Dynasty") + " shrine opens in " + seconds + "s\",\"color\":\"gold\",\"bold\":true}");
        }
        lockGeneralCommander(commander, pos, true);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 1.3D, pos.z, 70, 8.5D, 3.0D, 8.5D, 0.16D);
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 1.1D, pos.z, 42, 6.5D, 2.0D, 6.5D, 0.06D);
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 2.0D, pos.z, 1, 1.2D, 0.7D, 1.2D, 0.0D);
        playGlobal(level, SoundEvents.ANVIL_LAND, 0.9F, 0.62F + RANDOM.nextFloat() * 0.12F);
        playGlobal(level, SoundEvents.AMETHYST_BLOCK_CHIME, 1.1F, 0.6F + RANDOM.nextFloat() * 0.2F);
        if (pending.pulseCount++ % 2 == 0) {
            sendBlocks(level, pos, pending.previewBlocks, false);
        }
    }

    private static Vec3 findSpawnBAnchor(ServerLevel level, Vec3 fallback) {
        return findSpawnAnchor(level, "PVEEnemySpawnB", fallback);
    }

    private static Vec3 constructionAnchor(ServerLevel level, LivingEntity commander) {
        if (isAllianceCommander(commander)) {
            return allianceSpot(level, commander.position());
        }
        runCommand(level, commander.position(), "function rb:pve/waves/refresh_indoor_spawns");
        if (commander.getTags().contains("SECRaidAnchorA") || commander.getTags().contains("SECTwinSecondary")) {
            return findSpawnAnchor(level, "PVEEnemySpawnA", commander.position());
        }
        if (commander.getTags().contains("SECRaidAnchorC")) {
            return findSpawnAnchor(level, "PVEEnemySpawnC", commander.position());
        }
        return findSpawnBAnchor(level, commander.position());
    }

    private static Vec3 allianceSpot(ServerLevel level, Vec3 fallback) {
        return findSpawnAnchor(level, "PVEAllianceSpot", fallback);
    }

    private static boolean isAllianceCommander(LivingEntity commander) {
        return commander.getTags().contains("SECAllianceCommander")
                || commander.getTags().contains("SECAllianceStructureAnchor");
    }

    private static Vec3 findSpawnAnchor(ServerLevel level, String tag, Vec3 fallback) {
        AABB area = new AABB(fallback.x - 420.0D, level.getMinBuildHeight(), fallback.z - 420.0D, fallback.x + 420.0D, level.getMaxBuildHeight(), fallback.z + 420.0D);
        Entity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity entity : level.getEntitiesOfClass(Entity.class, area, e -> e.getTags().contains(tag))) {
            double dist = entity.distanceToSqr(fallback);
            if (dist < bestDist) {
                bestDist = dist;
                best = entity;
            }
        }
        if (best != null) {
            return best.position();
        }
        return fallback;
    }

    private static void buildConstructionPreview(ServerLevel level, PendingConstruction pending) {
        int radius = pending.castleLevel == 1 ? 12 : pending.castleLevel == 2 ? 16 : 19;
        BlockPos floor = findFloor(level, blockAt(pending.center));
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                int edge = Math.max(Math.abs(x), Math.abs(z));
                if (edge == radius || edge == radius - 1 || (Math.abs(x) <= 2 && Math.abs(z + radius) <= 1) || RANDOM.nextDouble() < 0.045D) {
                    BlockState state = switch (RANDOM.nextInt(6)) {
                        case 0 -> Blocks.SCAFFOLDING.defaultBlockState();
                        case 1 -> Blocks.COBBLESTONE.defaultBlockState();
                        case 2 -> Blocks.OAK_PLANKS.defaultBlockState();
                        case 3 -> Blocks.GRAVEL.defaultBlockState();
                        case 4 -> Blocks.CHAIN.defaultBlockState();
                        default -> Blocks.STONE_BRICKS.defaultBlockState();
                    };
                    pending.previewBlocks.add(new FakeBlock(floor.offset(x, 1 + RANDOM.nextInt(2), z), state));
                }
            }
        }
        sendBlocks(level, pending.center, pending.previewBlocks, false);
    }

    private static void buildToriiConstructionPreview(ServerLevel level, PendingToriiConstruction pending) {
        BlockPos floor = findFloor(level, blockAt(pending.center));
        for (int x = -14; x <= 14; x++) {
            for (int z = -5; z <= 5; z++) {
                boolean frame = Math.abs(x) == 14 || Math.abs(z) == 5 || RANDOM.nextDouble() < 0.08D;
                if (frame) {
                    BlockState state = switch (RANDOM.nextInt(6)) {
                        case 0 -> Blocks.SCAFFOLDING.defaultBlockState();
                        case 1 -> Blocks.RED_CONCRETE.defaultBlockState();
                        case 2 -> Blocks.BLACKSTONE.defaultBlockState();
                        case 3 -> Blocks.GOLD_BLOCK.defaultBlockState();
                        case 4 -> Blocks.CHAIN.defaultBlockState();
                        default -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
                    };
                    pending.previewBlocks.add(new FakeBlock(floor.offset(x, 1 + RANDOM.nextInt(3), z), state));
                }
            }
        }
        sendBlocks(level, pending.center, pending.previewBlocks, false);
    }

    private static void buildFactionConstructionPreview(ServerLevel level, PendingFactionConstruction pending) {
        BlockPos floor = findFloor(level, blockAt(pending.center));
        int radius = pending.kind == StructureKind.DRAGON_AERIE ? 13 : 11;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                boolean frame = Math.abs(distance - radius) < 1.2D || Math.abs(x) <= 1 || Math.abs(z) <= 1;
                if (!frame || RANDOM.nextDouble() > 0.72D) continue;
                int y = 1 + RANDOM.nextInt(4);
                BlockState state;
                if (pending.kind == StructureKind.DRAGON_AERIE) {
                    state = switch (RANDOM.nextInt(5)) {
                        case 0 -> Blocks.SCAFFOLDING.defaultBlockState();
                        case 1 -> Blocks.BASALT.defaultBlockState();
                        case 2 -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                        case 3 -> Blocks.CHAIN.defaultBlockState();
                        default -> Blocks.BONE_BLOCK.defaultBlockState();
                    };
                } else {
                    state = switch (RANDOM.nextInt(5)) {
                        case 0 -> Blocks.SCAFFOLDING.defaultBlockState();
                        case 1 -> Blocks.OBSIDIAN.defaultBlockState();
                        case 2 -> Blocks.SCULK.defaultBlockState();
                        case 3 -> Blocks.AMETHYST_BLOCK.defaultBlockState();
                        default -> Blocks.CRYING_OBSIDIAN.defaultBlockState();
                    };
                }
                pending.previewBlocks.add(new FakeBlock(floor.offset(x, y, z), state));
            }
        }
        sendBlocks(level, pending.center, pending.previewBlocks, false);
    }

    private static void pulseFactionConstruction(ServerLevel level, LivingEntity commander,
                                                  PendingFactionConstruction pending, long tick) {
        pending.pulseCount++;
        lockGeneralCommander(commander, pending.center, true);
        if (pending.pulseCount % 5 == 0) {
            int seconds = Math.max(1, (int) ((pending.finishTick - tick + 19L) / 20L));
            String title = pending.allied ? "ALLIANCE ENGINEERING"
                    : pending.kind == StructureKind.DRAGON_AERIE ? "DRAGON ENGINEERING" : "HEXBOUND RITUAL";
            String subtitle = (pending.kind == StructureKind.DRAGON_AERIE ? "Dragon Aerie" : "Convergence Spire")
                    + " completes in " + seconds + "s";
            runCommand(level, pending.center, "title @a title {\"text\":\"" + title + "\",\"color\":\""
                    + (pending.allied ? "green" : pending.kind == StructureKind.DRAGON_AERIE ? "dark_red" : "dark_purple")
                    + "\",\"bold\":true}");
            runCommand(level, pending.center, "title @a subtitle {\"text\":\"" + subtitle
                    + "\",\"color\":\"gold\",\"bold\":true}");
        }
        ParticleOptions primary = pending.kind == StructureKind.DRAGON_AERIE ? ParticleTypes.FLAME : ParticleTypes.SCULK_SOUL;
        level.sendParticles(primary, pending.center.x, pending.center.y + 1.5D, pending.center.z,
                75, 8.0D, 3.0D, 8.0D, 0.08D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pending.center.x, pending.center.y + 0.4D,
                pending.center.z, 55, 9.0D, 2.5D, 9.0D, 0.05D);
        if (pending.pulseCount % 4 == 0) {
            playGlobal(level, pending.kind == StructureKind.DRAGON_AERIE ? SoundEvents.ANVIL_PLACE
                    : SoundEvents.AMETHYST_BLOCK_CHIME, 1.25F, pending.kind == StructureKind.DRAGON_AERIE ? 0.55F : 0.48F);
        }
    }

    private static void announceFactionConstruction(ServerLevel level, PendingFactionConstruction pending) {
        String structure = pending.kind == StructureKind.DRAGON_AERIE ? "Dragon Aerie" : "Hexbound Convergence Spire";
        String prefix = pending.allied ? "[Alliance Engineering] " : "[Reverse Siege] ";
        ChatFormatting color = pending.allied ? ChatFormatting.GREEN
                : pending.kind == StructureKind.DRAGON_AERIE ? ChatFormatting.DARK_RED : ChatFormatting.DARK_PURPLE;
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.literal(prefix).withStyle(color, ChatFormatting.BOLD)
                    .append(Component.literal(structure + " construction has begun at "
                            + (pending.allied ? "the Alliance Spot." : "its raid anchor.")).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        }
        playGlobal(level, SoundEvents.RAID_HORN.value(), 2.0F, pending.kind == StructureKind.DRAGON_AERIE ? 0.42F : 0.62F);
        playGlobal(level, pending.kind == StructureKind.DRAGON_AERIE ? SoundEvents.ENDER_DRAGON_GROWL
                : SoundEvents.SCULK_SHRIEKER_SHRIEK, 1.7F, 0.72F);
    }

    private static void buildToriiGate(ServerLevel level, LivingEntity commander, long tick) {
        BlockPos floor = findFloor(level, commander.blockPosition());
        Vec3 center = Vec3.atCenterOf(floor.above());
        ActiveToriiGate gate = new ActiveToriiGate(level.dimension().location(), commander.getUUID(), center, tick, isAllianceCommander(commander));
        buildToriiGateBlocks(gate, floor);
        TORII_GATES.put(commander.getUUID(), gate);
        sendBlocks(level, center, gate.blocks, false);
        lockGeneralCommander(commander, center, true);
        commander.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 999999, 1, true, false));
        commander.addEffect(new MobEffectInstance(MobEffects.GLOWING, 260, 0, true, false));
        announceToriiGate(level, commander, center);
    }

    private static void buildToriiGateBlocks(ActiveToriiGate gate, BlockPos base) {
        Direction facing = Direction.SOUTH;
        Vec3 forward = directionVector(facing);
        Vec3 right = sideVector(facing);
        List<BlockState> red = List.of(Blocks.RED_CONCRETE.defaultBlockState(), Blocks.RED_TERRACOTTA.defaultBlockState(), Blocks.CRIMSON_PLANKS.defaultBlockState());
        for (int x = -14; x <= 14; x++) {
            for (int z = -5; z <= 5; z++) {
                if (RANDOM.nextDouble() < 0.72D || Math.abs(x) <= 4 || Math.abs(z) == 5) {
                    BlockState floorState = switch (RANDOM.nextInt(5)) {
                        case 0 -> Blocks.POLISHED_BLACKSTONE.defaultBlockState();
                        case 1 -> Blocks.SMOOTH_STONE.defaultBlockState();
                        case 2 -> Blocks.RED_TERRACOTTA.defaultBlockState();
                        case 3 -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
                        default -> Blocks.GRAVEL.defaultBlockState();
                    };
                    gate.blocks.add(new FakeBlock(base.offset(x, 0, z), floorState));
                }
            }
        }
        for (int side : new int[] {-10, 10}) {
            for (int z = -2; z <= 2; z++) {
                for (int y = 1; y <= 16; y++) {
                    int thick = Math.abs(z) <= 1 ? 1 : 0;
                    for (int dx = -thick; dx <= thick; dx++) {
                        Vec3 p = Vec3.atCenterOf(base).add(right.scale(side + dx)).add(forward.scale(z)).add(0.0D, y, 0.0D);
                        BlockState state = y <= 2 || y >= 15 ? Blocks.BLACKSTONE.defaultBlockState() : red.get(RANDOM.nextInt(red.size()));
                        gate.blocks.add(new FakeBlock(blockAt(p), state));
                    }
                }
            }
            for (int y = 3; y <= 13; y += 2) {
                gate.blocks.add(new FakeBlock(blockAt(Vec3.atCenterOf(base).add(right.scale(side)).add(0.0D, y, 0.0D)), Blocks.GOLD_BLOCK.defaultBlockState()));
            }
        }
        for (int y = 14; y <= 18; y++) {
            int half = y == 18 ? 16 : y >= 16 ? 15 : 13;
            for (int x = -half; x <= half; x++) {
                for (int z = -3; z <= 3; z++) {
                    boolean edge = Math.abs(z) == 3 || Math.abs(x) >= half - 1 || y <= 15;
                    if (edge || RANDOM.nextDouble() < 0.76D) {
                        BlockState state = y == 18 || Math.abs(z) == 3 ? Blocks.BLACKSTONE.defaultBlockState() : red.get(RANDOM.nextInt(red.size()));
                        gate.blocks.add(new FakeBlock(blockAt(Vec3.atCenterOf(base).add(right.scale(x)).add(forward.scale(z)).add(0.0D, y, 0.0D)), state));
                    }
                }
            }
        }
        for (int x = -8; x <= 8; x++) {
            if (Math.abs(x) <= 3) {
                continue;
            }
            gate.blocks.add(new FakeBlock(blockAt(Vec3.atCenterOf(base).add(right.scale(x)).add(0.0D, 12.0D, 0.0D)), Blocks.DARK_OAK_FENCE.defaultBlockState()));
            if (x % 2 == 0) {
                gate.blocks.add(new FakeBlock(blockAt(Vec3.atCenterOf(base).add(right.scale(x)).add(0.0D, 11.0D, 0.0D)), Blocks.LANTERN.defaultBlockState()));
            }
        }
        for (int x = -5; x <= 5; x++) {
            for (int y = 1; y <= 10; y++) {
                if (Math.abs(x) == 5 || y == 10 || RANDOM.nextDouble() < 0.18D) {
                    gate.blocks.add(new FakeBlock(blockAt(Vec3.atCenterOf(base).add(right.scale(x)).add(0.0D, y, 0.0D)), RANDOM.nextDouble() < 0.55D ? Blocks.PURPLE_STAINED_GLASS.defaultBlockState() : Blocks.AMETHYST_BLOCK.defaultBlockState()));
                }
            }
        }
    }

    private static void announceToriiGate(ServerLevel level, LivingEntity commander, Vec3 center) {
        boolean allied = isAllianceCommander(commander);
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.literal(allied ? "[Alliance Engineering] " : "[Reverse Siege] ")
                    .withStyle(allied ? ChatFormatting.GREEN : ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                    .append(Component.literal("Dynasty Thunder Torii has opened. Echo shadows are crossing through.").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)));
            player.displayClientMessage(Component.literal(allied ? "Allied Dynasty Thunder Torii opened."
                    : "Dynasty Thunder Torii opened.").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
        }
        runCommand(level, center, "title @a title {\"text\":\"" + (allied ? "ALLIED THUNDER TORII" : "THUNDER TORII") + "\",\"color\":\"light_purple\",\"bold\":true}");
        runCommand(level, center, "title @a subtitle {\"text\":\"Echo shadows enter the field for the " + (allied ? "defenders" : "invaders") + "\",\"color\":\"gold\",\"bold\":true}");
        playGlobal(level, SoundEvents.RAID_HORN.value(), 2.0F, 0.82F);
        playGlobal(level, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.45F, 1.15F);
        playGlobal(level, SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, 0.55F);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 5.0D, center.z, 5, 3.0D, 2.0D, 3.0D, 0.0D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 4.0D, center.z, 260, 11.0D, 6.0D, 4.5D, 0.18D);
    }

    private static void tickToriiGates(ServerLevel level, long tick) {
        Iterator<Map.Entry<UUID, ActiveToriiGate>> iterator = TORII_GATES.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveToriiGate gate = iterator.next().getValue();
            if (!gate.dimension.equals(level.dimension().location())) {
                continue;
            }
            Entity rawCommander = level.getEntity(gate.commander);
            if (!(rawCommander instanceof LivingEntity commander) || !commander.isAlive()) {
                destroyToriiGate(level, gate, true);
                iterator.remove();
                continue;
            }
            lockGeneralCommander(commander, gate.center, tick % 20L == 0L);
            if (tick >= gate.nextRefreshTick) {
                gate.nextRefreshTick = tick + 80L;
                sendBlocks(level, gate.center, gate.blocks, false);
            }
            if (tick >= gate.nextRecruitSpawnTick && !gate.allied) {
                gate.nextRecruitSpawnTick = tick + 200L;
                spawnDynastyPool(level, gate.center.add(0.0D, 0.0D, 3.0D));
                level.sendParticles(ParticleTypes.PORTAL, gate.center.x, gate.center.y + 2.0D, gate.center.z, 90, 4.5D, 2.0D, 1.2D, 0.16D);
                playGlobal(level, SoundEvents.ENDERMAN_TELEPORT, 0.95F, 0.72F);
            }
            if (tick >= gate.nextEchoSpawnTick) {
                gate.nextEchoSpawnTick = tick + 200L;
                gate.echoes.removeIf(e -> !(level.getEntity(e.id) instanceof ArmorStand stand) || !stand.isAlive());
                if (gate.echoes.size() < 12) {
                    spawnDynastyEcho(level, gate, tick);
                }
            }
            if (tick >= gate.nextEchoAITick) {
                gate.nextEchoAITick = tick + 5L;
                tickDynastyEchoes(level, gate, tick);
            }
        }
    }

    private static void buildDragonAerie(ServerLevel level, LivingEntity commander, Vec3 requestedCenter, long tick) {
        BlockPos base = findFloor(level, blockAt(requestedCenter));
        Vec3 center = Vec3.atCenterOf(base.above());
        ActiveDragonAerie aerie = new ActiveDragonAerie(level.dimension().location(), commander.getUUID(), center,
                tick, isAllianceCommander(commander), dragonElement(commander));
        buildDragonAerieBlocks(aerie, base);
        DRAGON_AERIES.put(commander.getUUID(), aerie);
        sendBlocks(level, center, aerie.blocks, false);
        lockGeneralCommander(commander, center, true);
        announceStructureComplete(level, aerie.allied, "DRAGON AERIE", "The dragon brazier has awakened.", center,
                ChatFormatting.RED, SoundEvents.ENDER_DRAGON_GROWL);
    }

    private static void buildDragonAerieBlocks(ActiveDragonAerie aerie, BlockPos base) {
        for (int x = -13; x <= 13; x++) {
            for (int z = -13; z <= 13; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > 13.2D || d < 8.5D && RANDOM.nextDouble() > 0.72D) continue;
                BlockState floor = switch (RANDOM.nextInt(6)) {
                    case 0 -> Blocks.POLISHED_BASALT.defaultBlockState();
                    case 1 -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                    case 2 -> Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
                    case 3 -> Blocks.BLACKSTONE.defaultBlockState();
                    case 4 -> Blocks.MAGMA_BLOCK.defaultBlockState();
                    default -> Blocks.TUFF.defaultBlockState();
                };
                aerie.blocks.add(new FakeBlock(base.offset(x, 0, z), floor));
                if (d >= 11.8D && (x + z) % 3 != 0) {
                    aerie.blocks.add(new FakeBlock(base.offset(x, 1, z), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState()));
                }
            }
        }
        for (int[] corner : new int[][] {{-10, -10}, {10, -10}, {-10, 10}, {10, 10}}) {
            for (int y = 1; y <= 10; y++) {
                BlockState state = y % 3 == 0 ? Blocks.BONE_BLOCK.defaultBlockState() : Blocks.POLISHED_BASALT.defaultBlockState();
                aerie.blocks.add(new FakeBlock(base.offset(corner[0], y, corner[1]), state));
            }
            aerie.blocks.add(new FakeBlock(base.offset(corner[0], 11, corner[1]), Blocks.SOUL_CAMPFIRE.defaultBlockState()));
        }
        for (int side : new int[] {-1, 1}) {
            for (int length = 2; length <= 12; length++) {
                int width = Math.max(1, 7 - length / 2);
                int x = side * length;
                for (int z = -width; z <= width; z++) {
                    int y = 4 + Math.max(0, length - 7) / 2;
                    BlockState wing = Math.abs(z) == width ? Blocks.BONE_BLOCK.defaultBlockState()
                            : RANDOM.nextDouble() < 0.22D ? Blocks.RED_NETHER_BRICKS.defaultBlockState()
                            : Blocks.POLISHED_BLACKSTONE.defaultBlockState();
                    aerie.blocks.add(new FakeBlock(base.offset(x, y, z), wing));
                }
            }
        }
        for (int y = 1; y <= 5; y++) {
            int radius = Math.max(1, 4 - y / 2);
            for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
                if (Math.abs(x) == radius || Math.abs(z) == radius || y == 1) {
                    aerie.blocks.add(new FakeBlock(base.offset(x, y, z), y >= 4
                            ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()));
                }
            }
        }
        aerie.blocks.add(new FakeBlock(base.offset(0, 5, 0), dragonCoreBlock(aerie.element)));
        aerie.blocks.add(new FakeBlock(base.offset(0, 6, 0), aerie.element == DragonElement.ICE
                ? Blocks.SOUL_CAMPFIRE.defaultBlockState() : Blocks.CAMPFIRE.defaultBlockState()));
    }

    private static void tickDragonAeries(ServerLevel level, long tick) {
        Iterator<Map.Entry<UUID, ActiveDragonAerie>> iterator = DRAGON_AERIES.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveDragonAerie aerie = iterator.next().getValue();
            if (!aerie.dimension.equals(level.dimension().location())) continue;
            Entity raw = level.getEntity(aerie.commander);
            if (!(raw instanceof LivingEntity commander) || !commander.isAlive()) {
                destroyDragonAerie(level, aerie, true);
                iterator.remove();
                continue;
            }
            lockGeneralCommander(commander, aerie.center, tick % 20L == 0L);
            if (tick >= aerie.nextRefreshTick) {
                aerie.nextRefreshTick = tick + 80L;
                sendStructureToNewViewers(level, aerie.center, aerie.blocks, aerie.viewers);
            }
            if (tick >= aerie.nextAuraTick) {
                aerie.nextAuraTick = tick + 80L;
                applyDragonAerieAura(level, aerie);
            }
            if (tick >= aerie.nextBreathTick) {
                aerie.nextBreathTick = tick + 160L;
                LivingEntity target = aerie.allied ? nearestEnemy(level, aerie.center, 52.0D, false)
                        : nearestDefender(level, aerie.center, 52.0D, false);
                if (target != null) dragonBreathSweep(level, commander, aerie, target);
            }
        }
    }

    private static void applyDragonAerieAura(ServerLevel level, ActiveDragonAerie aerie) {
        AABB area = new AABB(aerie.center, aerie.center).inflate(30.0D, 14.0D, 30.0D);
        Set<UUID> affectedNow = new HashSet<>();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
            boolean friendly = aerie.allied ? isDefender(entity)
                    : entity.getTags().contains("PVEEnemy") && !entity.getTags().contains("SECAllianceAid");
            if (!friendly) continue;
            affectedNow.add(entity.getUUID());
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 110, 0, true, false));
            if (aerie.element == DragonElement.FIRE) entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 110, 0, true, false));
            if (aerie.element == DragonElement.ICE) entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 110, 0, true, false));
            if (aerie.element == DragonElement.LIGHTNING) entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 110, 0, true, false));
            applyDragonSpellResistance(entity, aerie, 0.35D);
        }
        for (UUID id : new HashSet<>(aerie.modifiedEntities)) {
            if (affectedNow.contains(id)) continue;
            Entity raw = findEntity(level.getServer(), id);
            if (raw instanceof LivingEntity living) removeDragonSpellResistance(living, aerie);
        }
        aerie.modifiedEntities.clear();
        aerie.modifiedEntities.addAll(affectedNow);
        level.sendParticles(dragonParticle(aerie.element), aerie.center.x, aerie.center.y + 6.0D, aerie.center.z,
                85, 9.0D, 4.0D, 9.0D, 0.08D);
    }

    private static void applyDragonSpellResistance(LivingEntity entity, ActiveDragonAerie aerie, double amount) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("irons_spellbooks:spell_resist"));
        if (attribute == null) return;
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        UUID modifierId = dragonResistanceModifierId(aerie);
        instance.removeModifier(modifierId);
        instance.addTransientModifier(new AttributeModifier(modifierId, "Dragon Aerie Elemental Resistance",
                amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private static void removeDragonSpellResistance(LivingEntity entity, ActiveDragonAerie aerie) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("irons_spellbooks:spell_resist"));
        if (attribute == null) return;
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) instance.removeModifier(dragonResistanceModifierId(aerie));
    }

    private static UUID dragonResistanceModifierId(ActiveDragonAerie aerie) {
        return UUID.nameUUIDFromBytes(("siege_enemy_building:dragon_aerie_resist:" + aerie.commander)
                .getBytes(StandardCharsets.UTF_8));
    }

    private static void dragonBreathSweep(ServerLevel level, LivingEntity commander, ActiveDragonAerie aerie, LivingEntity target) {
        Vec3 origin = aerie.center.add(0.0D, 7.0D, 0.0D);
        Vec3 destination = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        Vec3 delta = destination.subtract(origin);
        double length = Math.max(1.0D, delta.length());
        Vec3 direction = delta.normalize();
        for (double step = 0.0D; step <= length; step += 0.8D) {
            Vec3 point = origin.add(direction.scale(step));
            level.sendParticles(dragonParticle(aerie.element), point.x, point.y, point.z, 5, 0.42D, 0.42D, 0.42D, 0.025D);
        }
        AABB impact = new AABB(destination, destination).inflate(4.5D);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, impact, entity -> entity.isAlive()
                && (aerie.allied ? entity.getTags().contains("PVEEnemy") && !entity.getTags().contains("SECAllianceAid") : isDefender(entity)))) {
            victim.hurt(level.damageSources().mobAttack(commander), 14.0F);
            if (aerie.element == DragonElement.FIRE) victim.setSecondsOnFire(7);
            else if (aerie.element == DragonElement.ICE) victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
            else {
                net.minecraft.world.entity.LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) { bolt.moveTo(victim.position()); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
            }
        }
        level.sendParticles(ParticleTypes.EXPLOSION, destination.x, destination.y, destination.z, 9, 2.5D, 1.2D, 2.5D, 0.05D);
        playGlobal(level, aerie.element == DragonElement.LIGHTNING ? SoundEvents.LIGHTNING_BOLT_THUNDER
                : SoundEvents.ENDER_DRAGON_SHOOT, 2.2F, aerie.element == DragonElement.ICE ? 0.62F : 0.88F);
        fakeDragonImpact(level, destination, aerie.element, 4.5D, 100);
    }

    private static void fakeDragonImpact(ServerLevel level, Vec3 center, DragonElement element, double radius, int duration) {
        ArrayList<FakeBlock> blocks = new ArrayList<>();
        int r = (int) Math.ceil(radius);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (distance > radius || RANDOM.nextDouble() > 0.62D - distance * 0.035D) continue;
                BlockPos floor = findFloor(level, new BlockPos((int) Math.floor(center.x) + dx,
                        (int) Math.floor(center.y), (int) Math.floor(center.z) + dz));
                BlockState state = switch (element) {
                    case FIRE -> RANDOM.nextInt(3) == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                            : RANDOM.nextBoolean() ? Blocks.NETHERRACK.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
                    case ICE -> RANDOM.nextInt(3) == 0 ? Blocks.BLUE_ICE.defaultBlockState()
                            : RANDOM.nextBoolean() ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.SNOW_BLOCK.defaultBlockState();
                    case LIGHTNING -> RANDOM.nextInt(3) == 0 ? Blocks.YELLOW_CONCRETE.defaultBlockState()
                            : RANDOM.nextBoolean() ? Blocks.COAL_BLOCK.defaultBlockState() : Blocks.GLOWSTONE.defaultBlockState();
                };
                blocks.add(new FakeBlock(floor, state));
            }
        }
        sendBlocks(level, center, blocks, false);
        trimTimedBlocks(level);
        TIMED_BLOCKS.add(new TimedBlocks(level.dimension().location(), center, blocks, level.getGameTime() + duration));
    }

    private static void buildHexboundSpire(ServerLevel level, LivingEntity commander, Vec3 requestedCenter, long tick) {
        BlockPos base = findFloor(level, blockAt(requestedCenter));
        Vec3 center = Vec3.atCenterOf(base.above());
        ActiveHexboundSpire spire = new ActiveHexboundSpire(level.dimension().location(), commander.getUUID(), center,
                tick, isAllianceCommander(commander));
        buildHexboundSpireBlocks(spire, base);
        HEXBOUND_SPIRES.put(commander.getUUID(), spire);
        sendBlocks(level, center, spire.blocks, false);
        lockGeneralCommander(commander, center, true);
        announceStructureComplete(level, spire.allied, "CONVERGENCE SPIRE", "The elemental cycle has begun.", center,
                ChatFormatting.DARK_PURPLE, SoundEvents.SCULK_SHRIEKER_SHRIEK);
        rotateHexboundElement(level, spire, tick);
    }

    private static void buildHexboundSpireBlocks(ActiveHexboundSpire spire, BlockPos base) {
        for (int x = -11; x <= 11; x++) {
            for (int z = -11; z <= 11; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > 11.4D || d < 5.0D && RANDOM.nextDouble() > 0.66D) continue;
                BlockState state = switch (RANDOM.nextInt(6)) {
                    case 0 -> Blocks.OBSIDIAN.defaultBlockState();
                    case 1 -> Blocks.CRYING_OBSIDIAN.defaultBlockState();
                    case 2 -> Blocks.SCULK.defaultBlockState();
                    case 3 -> Blocks.POLISHED_BLACKSTONE.defaultBlockState();
                    case 4 -> Blocks.AMETHYST_BLOCK.defaultBlockState();
                    default -> Blocks.REINFORCED_DEEPSLATE.defaultBlockState();
                };
                spire.blocks.add(new FakeBlock(base.offset(x, 0, z), state));
                if (d >= 10.0D && (x + z) % 2 == 0) {
                    spire.blocks.add(new FakeBlock(base.offset(x, 1, z), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState()));
                }
            }
        }
        for (int y = 1; y <= 20; y++) {
            int radius = y <= 4 ? 4 : y <= 14 ? 3 : y <= 18 ? 2 : 1;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    boolean shell = Math.abs(x) == radius || Math.abs(z) == radius || y <= 2;
                    if (!shell) continue;
                    BlockState state = y % 5 == 0 ? Blocks.AMETHYST_BLOCK.defaultBlockState()
                            : (x + z + y) % 4 == 0 ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
                            : Blocks.OBSIDIAN.defaultBlockState();
                    spire.blocks.add(new FakeBlock(base.offset(x, y, z), state));
                }
            }
        }
        spire.blocks.add(new FakeBlock(base.offset(0, 21, 0), Blocks.SCULK_CATALYST.defaultBlockState()));
        spire.blocks.add(new FakeBlock(base.offset(0, 22, 0), Blocks.RESPAWN_ANCHOR.defaultBlockState()));
        for (int[] pylon : new int[][] {{-8, -8}, {8, -8}, {-8, 8}, {8, 8}}) {
            for (int y = 1; y <= 9; y++) {
                BlockState state = y == 9 ? Blocks.AMETHYST_CLUSTER.defaultBlockState()
                        : y % 3 == 0 ? Blocks.SCULK_CATALYST.defaultBlockState() : Blocks.CRYING_OBSIDIAN.defaultBlockState();
                spire.blocks.add(new FakeBlock(base.offset(pylon[0], y, pylon[1]), state));
            }
            for (int i = 1; i <= 7; i++) {
                int x = pylon[0] - Integer.signum(pylon[0]) * i;
                int z = pylon[1] - Integer.signum(pylon[1]) * i;
                spire.blocks.add(new FakeBlock(base.offset(x, 1 + i / 3, z), i % 2 == 0
                        ? Blocks.AMETHYST_BLOCK.defaultBlockState() : Blocks.PURPLE_STAINED_GLASS.defaultBlockState()));
            }
        }
        for (int angle = 0; angle < 360; angle += 8) {
            double radians = Math.toRadians(angle);
            int x = (int) Math.round(Math.cos(radians) * 13.0D);
            int z = (int) Math.round(Math.sin(radians) * 13.0D);
            spire.blocks.add(new FakeBlock(base.offset(x, 1, z), angle % 24 == 0
                    ? Blocks.AMETHYST_BLOCK.defaultBlockState() : Blocks.PURPLE_STAINED_GLASS.defaultBlockState()));
        }
    }

    private static void tickHexboundSpires(ServerLevel level, long tick) {
        Iterator<Map.Entry<UUID, ActiveHexboundSpire>> iterator = HEXBOUND_SPIRES.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveHexboundSpire spire = iterator.next().getValue();
            if (!spire.dimension.equals(level.dimension().location())) continue;
            Entity raw = level.getEntity(spire.commander);
            if (!(raw instanceof LivingEntity commander) || !commander.isAlive()) {
                destroyHexboundSpire(level, spire, true);
                iterator.remove();
                continue;
            }
            lockGeneralCommander(commander, spire.center, tick % 20L == 0L);
            if (tick >= spire.nextRefreshTick) {
                spire.nextRefreshTick = tick + 80L;
                sendStructureToNewViewers(level, spire.center, spire.blocks, spire.viewers);
            }
            if (tick >= spire.nextRotationTick) rotateHexboundElement(level, spire, tick);
            if (tick >= spire.nextEffectTick) {
                spire.nextEffectTick = tick + 20L;
                applyHexboundWeakening(level, spire);
            }
            if (tick >= spire.nextModifierRefreshTick) {
                spire.nextModifierRefreshTick = tick + 100L;
                applyHexboundElement(level, spire);
            }
            if (tick >= spire.nextBarrierTick) {
                spire.nextBarrierTick = tick + 5L;
                tickHexboundBarrier(level, spire);
            }
            level.sendParticles(hexParticle(spire.element), spire.center.x, spire.center.y + 14.0D, spire.center.z,
                    7, 4.0D, 6.0D, 4.0D, 0.025D);
        }
    }

    private static void rotateHexboundElement(ServerLevel level, ActiveHexboundSpire spire, long tick) {
        removeHexboundModifiers(level, spire);
        spire.elementIndex = (spire.elementIndex + 1) % HexElement.values().length;
        spire.element = HexElement.values()[spire.elementIndex];
        spire.nextRotationTick = tick + 500L;
        applyHexboundElement(level, spire);
        String favored = spire.allied ? "Defenders" : "Invaders";
        String suppressed = spire.allied ? "invaders" : "defenders";
        Component message = Component.literal("[Convergence Spire] ").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD)
                .append(Component.literal(spire.element.display + " convergence: ").withStyle(spire.element.color, ChatFormatting.BOLD))
                .append(Component.literal(favored + " gain +80% " + spire.element.display
                        + " spell power; " + suppressed + " lose 80%.").withStyle(ChatFormatting.GRAY));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
            player.displayClientMessage(Component.literal(spire.element.display + " CONVERGENCE")
                    .withStyle(spire.element.color, ChatFormatting.BOLD), true);
        }
        level.sendParticles(ParticleTypes.FLASH, spire.center.x, spire.center.y + 18.0D, spire.center.z,
                4, 1.0D, 2.0D, 1.0D, 0.0D);
        level.sendParticles(hexParticle(spire.element), spire.center.x, spire.center.y + 12.0D, spire.center.z,
                240, 9.0D, 8.0D, 9.0D, 0.12D);
        playGlobal(level, SoundEvents.BEACON_POWER_SELECT, 2.0F, 0.55F + spire.elementIndex * 0.035F);
        playGlobal(level, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.75F);
    }

    private static void applyHexboundElement(ServerLevel level, ActiveHexboundSpire spire) {
        Set<UUID> affectedNow = new HashSet<>();
        for (ServerLevel targetLevel : level.getServer().getAllLevels()) {
            for (Entity raw : targetLevel.getAllEntities()) {
                if (!(raw instanceof LivingEntity entity) || !entity.isAlive()) continue;
                boolean defender = isDefender(entity);
                boolean invader = entity.getTags().contains("PVEEnemy") && !entity.getTags().contains("SECAllianceAid");
                if (!defender && !invader) continue;
                double amount = spire.allied ? defender ? 0.80D : -0.80D : invader ? 0.80D : -0.80D;
                applyHexboundModifier(entity, spire, amount);
                affectedNow.add(entity.getUUID());
            }
        }
        for (UUID id : new HashSet<>(spire.modifiedEntities)) {
            if (affectedNow.contains(id)) continue;
            Entity raw = findEntity(level.getServer(), id);
            if (raw instanceof LivingEntity living) removeHexboundModifier(living, spire);
        }
        spire.modifiedEntities.clear();
        spire.modifiedEntities.addAll(affectedNow);
    }

    private static void applyHexboundModifier(LivingEntity entity, ActiveHexboundSpire spire, double amount) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(spire.element.attributeId));
        if (attribute == null) return;
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        UUID modifierId = hexModifierId(spire);
        instance.removeModifier(modifierId);
        instance.addTransientModifier(new AttributeModifier(modifierId, "Hexbound " + spire.element.display + " Convergence",
                amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private static void removeHexboundModifiers(ServerLevel level, ActiveHexboundSpire spire) {
        if (spire.element == null) return;
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(spire.element.attributeId));
        UUID modifierId = hexModifierId(spire);
        if (attribute != null) {
            for (UUID id : new HashSet<>(spire.modifiedEntities)) {
                Entity raw = findEntity(level.getServer(), id);
                if (raw instanceof LivingEntity living) {
                    AttributeInstance instance = living.getAttribute(attribute);
                    if (instance != null) instance.removeModifier(modifierId);
                }
            }
        }
        spire.modifiedEntities.clear();
    }

    private static void removeHexboundModifier(LivingEntity living, ActiveHexboundSpire spire) {
        if (spire.element == null) return;
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(spire.element.attributeId));
        if (attribute == null) return;
        AttributeInstance instance = living.getAttribute(attribute);
        if (instance != null) instance.removeModifier(hexModifierId(spire));
    }

    private static UUID hexModifierId(ActiveHexboundSpire spire) {
        return UUID.nameUUIDFromBytes(("siege_enemy_building:hex_spire:" + spire.commander + ":" + spire.element.name())
                .getBytes(StandardCharsets.UTF_8));
    }

    private static void applyHexboundWeakening(ServerLevel level, ActiveHexboundSpire spire) {
        AABB area = new AABB(spire.center, spire.center).inflate(18.0D, 12.0D, 18.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, living -> living.isAlive()
                && (spire.allied ? living.getTags().contains("PVEEnemy") && !living.getTags().contains("SECAllianceAid") : isDefender(living)))) {
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 45, 1, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 0, true, false));
        }
    }

    private static void tickHexboundBarrier(ServerLevel level, ActiveHexboundSpire spire) {
        AABB area = new AABB(spire.center, spire.center).inflate(14.0D, 18.0D, 14.0D);
        boolean reflected = false;
        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, area, Entity::isAlive)) {
            Entity owner = projectile.getOwner();
            boolean hostileProjectile = spire.allied ? owner != null && owner.getTags().contains("PVEEnemy")
                    : owner instanceof LivingEntity living && isDefender(living);
            if (!hostileProjectile || projectile.getPersistentData().getLong("SEBSpireBarrierUntil") > level.getGameTime()) continue;
            Vec3 away = projectile.position().subtract(spire.center);
            if (away.lengthSqr() < 0.01D) away = new Vec3(0.0D, 0.2D, 1.0D);
            projectile.setDeltaMovement(away.normalize().scale(Math.max(0.8D, projectile.getDeltaMovement().length())).add(0.0D, 0.18D, 0.0D));
            projectile.getPersistentData().putLong("SEBSpireBarrierUntil", level.getGameTime() + 20L);
            projectile.hurtMarked = true;
            reflected = true;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, projectile.getX(), projectile.getY(), projectile.getZ(),
                    18, 0.35D, 0.35D, 0.35D, 0.05D);
        }
        if (reflected && level.getGameTime() >= spire.nextBarrierSoundTick) {
            spire.nextBarrierSoundTick = level.getGameTime() + 20L;
            playGlobal(level, SoundEvents.SHIELD_BLOCK, 0.9F, 1.35F);
        }
    }

    private static void spawnDynastyEcho(ServerLevel level, ActiveToriiGate gate, long tick) {
        ArmorStand stand = EntityType.ARMOR_STAND.create(level);
        if (stand == null) {
            return;
        }
        int roll = RANDOM.nextInt(100);
        float scale = roll < 5 ? 0.6F : roll < 13 ? 3.0F : roll < 28 ? 2.0F : 1.0F;
        int hp = scale >= 3.0F ? 6 : scale >= 2.0F ? 4 : 2;
        String name = scale >= 3.0F ? "Oni Echo" : scale >= 2.0F ? "Giant Echo" : scale < 1.0F ? "Small Echo" : "Echo Shadow";
        Vec3 spawn = gate.center.add((RANDOM.nextDouble() - 0.5D) * 5.0D, 0.0D, (RANDOM.nextDouble() - 0.5D) * 2.0D);
        BlockPos floor = findFloor(level, blockAt(spawn));
        stand.moveTo(floor.getX() + 0.5D, floor.getY() + 1.0D, floor.getZ() + 0.5D, RANDOM.nextFloat() * 360.0F, 0.0F);
        stand.setNoGravity(true);
        stand.setSilent(true);
        stand.setShowArms(true);
        stand.setNoBasePlate(true);
        stand.getTags().add("SEBDynastyEcho");
        stand.getTags().add("SEBStructureHitbox");
        if (gate.allied) stand.getTags().add("SEBAllianceEcho");
        stand.getPersistentData().putUUID("SEBToriiOwner", gate.commander);
        stand.getPersistentData().putString("SEBEchoName", name);
        stand.getPersistentData().putInt("SEBEchoHp", hp);
        stand.setCustomName(Component.literal(name + " " + hp).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        stand.setCustomNameVisible(false);
        equipDynastyEcho(stand, scale);
        setPehkuiBaseScale(stand, scale);
        level.addFreshEntity(stand);
        gate.echoes.add(new DynastyEchoData(stand.getUUID(), scale, tick + 18L));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, stand.getX(), stand.getY() + 1.0D, stand.getZ(), scale >= 2.0F ? 70 : 36, 0.45D * scale, 0.7D * scale, 0.45D * scale, 0.12D);
        level.sendParticles(ParticleTypes.PORTAL, stand.getX(), stand.getY() + 1.1D, stand.getZ(), 40, 0.35D * scale, 0.6D * scale, 0.35D * scale, 0.14D);
        playGlobal(level, SoundEvents.ILLUSIONER_MIRROR_MOVE, scale >= 2.0F ? 1.15F : 0.85F, scale >= 2.0F ? 0.42F : 0.78F);
    }

    private static void equipDynastyEcho(ArmorStand stand, float scale) {
        String color = switch (RANDOM.nextInt(6)) {
            case 0 -> "red";
            case 1 -> "blue";
            case 2 -> "white";
            case 3 -> "gold";
            case 4 -> "iron";
            default -> "amethyst";
        };
        String light = "amethyst".equals(color) ? "" : "_light";
        stand.setItemSlot(EquipmentSlot.HEAD, itemStack("samurai_dynasty:" + color + "_samurai_helmet" + light, new ItemStack(Items.IRON_HELMET)));
        stand.setItemSlot(EquipmentSlot.CHEST, itemStack("samurai_dynasty:" + color + "_samurai_chestplate" + light, new ItemStack(Items.IRON_CHESTPLATE)));
        stand.setItemSlot(EquipmentSlot.LEGS, itemStack("samurai_dynasty:" + color + "_samurai_leggings" + light, new ItemStack(Items.IRON_LEGGINGS)));
        stand.setItemSlot(EquipmentSlot.FEET, itemStack("samurai_dynasty:" + color + "_samurai_boots" + light, new ItemStack(Items.IRON_BOOTS)));
        stand.setItemSlot(EquipmentSlot.MAINHAND, itemStack(scale >= 2.0F ? "samurai_dynasty:naginata" : "samurai_dynasty:katana", new ItemStack(Items.IRON_SWORD)));
        stand.setRightArmPose(new net.minecraft.core.Rotations(scale >= 2.0F ? -35.0F : -25.0F, 0.0F, 0.0F));
    }

    private static void tickDynastyEchoes(ServerLevel level, ActiveToriiGate gate, long tick) {
        Iterator<DynastyEchoData> iterator = gate.echoes.iterator();
        while (iterator.hasNext()) {
            DynastyEchoData data = iterator.next();
            Entity raw = level.getEntity(data.id);
            if (!(raw instanceof ArmorStand stand) || !stand.isAlive()) {
                iterator.remove();
                continue;
            }
            LivingEntity target = data.target == null ? null : (level.getEntity(data.target) instanceof LivingEntity living && living.isAlive() && living.distanceToSqr(stand) <= 64.0D * 64.0D ? living : null);
            if (target == null && tick >= data.nextTargetScanTick) {
                data.nextTargetScanTick = tick + 20L;
                target = gate.allied ? nearestEnemy(level, stand.position(), 60.0D, true)
                        : nearestDefender(level, stand.position(), 60.0D, true);
                data.target = target == null ? null : target.getUUID();
            }
            if (target == null) {
                if (tick % 20L == 0L) {
                    level.sendParticles(ParticleTypes.PORTAL, stand.getX(), stand.getY() + 1.0D, stand.getZ(), 2, 0.16D, 0.25D, 0.16D, 0.02D);
                }
                continue;
            }
            faceEntity(stand, target);
            double reach = data.scale >= 3.0F ? 4.8D : data.scale >= 2.0F ? 3.7D : 2.4D;
            if (stand.distanceTo(target) > reach) {
                moveArmorStandToward(level, stand, target.position(), data.scale >= 3.0F ? 0.20D : data.scale >= 2.0F ? 0.27D : data.scale < 1.0F ? 0.58D : 0.42D);
            }
            if (tick < data.nextAttackTick || stand.distanceTo(target) > reach + 0.8D) {
                continue;
            }
            data.nextAttackTick = tick + (data.scale >= 2.0F ? 34L : 22L);
            dynastyEchoSlash(level, stand, target, data.scale);
        }
    }

    private static void dynastyEchoSlash(ServerLevel level, ArmorStand stand, LivingEntity target, float scale) {
        Vec3 from = stand.position().add(0.0D, Math.max(0.8D, scale * 0.9D), 0.0D);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
        slashLine(level, from, to, scale >= 2.0F ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.SWEEP_ATTACK);
        float damage = scale >= 3.0F ? 16.0F : scale >= 2.0F ? 10.0F : scale < 1.0F ? 3.5F : 5.5F;
        target.hurt(level.damageSources().generic(), damage);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, scale >= 2.0F ? 2 : 0, true, false));
        Vec3 away = target.position().subtract(stand.position());
        if (away.lengthSqr() < 0.01D) {
            away = new Vec3(1.0D, 0.0D, 0.0D);
        }
        away = away.normalize();
        target.push(away.x * (scale >= 2.0F ? 0.7D : 0.35D), scale >= 2.0F ? 0.28D : 0.12D, away.z * (scale >= 2.0F ? 0.7D : 0.35D));
        target.hurtMarked = true;
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), scale >= 2.0F ? 36 : 16, 0.4D, 0.35D, 0.4D, 0.09D);
        playGlobal(level, scale >= 2.0F ? SoundEvents.LIGHTNING_BOLT_THUNDER : SoundEvents.PLAYER_ATTACK_SWEEP, scale >= 2.0F ? 0.75F : 0.65F, scale >= 2.0F ? 1.65F : 1.25F);
    }

    private static void buildCastle(ServerLevel level, LivingEntity commander, int castleLevel, long tick) {
        BlockPos floor = findFloor(level, commander.blockPosition());
        if (floor == null) {
            return;
        }
        BlockPos base = floor;
        Vec3 center = Vec3.atCenterOf(base.above());
        int sizeX = castleLevel == 1 ? 20 : castleLevel == 2 ? 28 : 32;
        int sizeZ = castleLevel == 1 ? 20 : castleLevel == 2 ? 28 : 32;
        if (castleLevel == 3) {
            sizeZ = 23;
        }
        int floors = castleLevel;
        ActiveCastle castle = new ActiveCastle(level.dimension().location(), commander.getUUID(), castleLevel, center, tick, isAllianceCommander(commander));
        buildCastleBlocks(level, castle, base, sizeX, sizeZ, floors);
        createGates(level, castle, base, sizeX, sizeZ);
        createTurrets(castle, base, sizeX, sizeZ);
        CASTLES.put(commander.getUUID(), castle);
        sendBlocks(level, center, castle.blocks, false);
        for (Gate gate : castle.gates) {
            spawnGateHitbox(level, castle, gate);
            sendBlocks(level, gate.center, gate.blocks, false);
        }
        moveCommanderIntoCastle(level, commander, castle, base, floors);
        if (castleLevel == 3 && !castle.allied) {
            spawnLevelThreeGuards(level, castle);
            createLevelThreeMachine(level, castle, base, sizeX, sizeZ);
        }
        announceCastle(level, commander, castleLevel);
    }

    private static void buildCastleBlocks(ServerLevel level, ActiveCastle castle, BlockPos base, int sizeX, int sizeZ, int floors) {
        int halfX = sizeX / 2;
        int halfZ = sizeZ / 2;
        int height = floors * 5 + 2;
        for (int x = -halfX; x <= halfX; x++) {
            for (int z = -halfZ; z <= halfZ; z++) {
                double edgeNoise = RANDOM.nextDouble();
                boolean edge = Math.abs(x) >= halfX - 1 || Math.abs(z) >= halfZ - 1;
                boolean nearNorthGate = Math.abs(x) <= 2 && Math.abs(z + halfZ) <= 1;
                boolean nearSouthGate = castle.level >= 2 && Math.abs(x) <= 2 && Math.abs(z - halfZ) <= 1;
                boolean nearWestGate = castle.level >= 3 && Math.abs(z) <= 2 && Math.abs(x + halfX) <= 1;
                boolean nearEastGate = castle.level >= 3 && Math.abs(z) <= 2 && Math.abs(x - halfX) <= 1;
                boolean nearGate = nearNorthGate || nearSouthGate || nearWestGate || nearEastGate;
                if (!edge || nearGate) {
                    castle.blocks.add(new FakeBlock(base.offset(x, 0, z), randomFloorState()));
                    if (!nearGate && RANDOM.nextDouble() < 0.055D) {
                        castle.blocks.add(new FakeBlock(base.offset(x, 1, z), randomDecorState()));
                    }
                    continue;
                }
                for (int y = 0; y <= height; y++) {
                    if (y == height && (x + z) % 2 != 0) {
                        continue;
                    }
                    if (edgeNoise < 0.96D || y < 2) {
                        castle.blocks.add(new FakeBlock(base.offset(x, y, z), randomWallState()));
                    }
                }
            }
        }
        buildRoof(castle, base, halfX, halfZ, height);
        for (int f = 1; f < floors; f++) {
            int y = f * 5;
            for (int x = -halfX + 2; x <= halfX - 2; x++) {
                for (int z = -halfZ + 2; z <= halfZ - 2; z++) {
                    castle.blocks.add(new FakeBlock(base.offset(x, y, z), randomFloorState()));
                }
            }
        }
        buildStairs(castle, base, floors, halfX, halfZ);
        buildCastleDecor(castle, base, halfX, halfZ, height);
    }

    private static void buildRoof(ActiveCastle castle, BlockPos base, int halfX, int halfZ, int height) {
        int roofY = height;
        for (int x = -halfX + 2; x <= halfX - 2; x++) {
            for (int z = -halfZ + 2; z <= halfZ - 2; z++) {
                if (RANDOM.nextDouble() < 0.88D) {
                    castle.blocks.add(new FakeBlock(base.offset(x, roofY, z), RANDOM.nextDouble() < 0.25D ? Blocks.SMOOTH_STONE.defaultBlockState() : randomFloorState()));
                }
            }
        }
        for (int x = -halfX + 1; x <= halfX - 1; x += 2) {
            castle.blocks.add(new FakeBlock(base.offset(x, roofY + 1, -halfZ + 1), randomWallState()));
            castle.blocks.add(new FakeBlock(base.offset(x, roofY + 1, halfZ - 1), randomWallState()));
        }
        for (int z = -halfZ + 1; z <= halfZ - 1; z += 2) {
            castle.blocks.add(new FakeBlock(base.offset(-halfX + 1, roofY + 1, z), randomWallState()));
            castle.blocks.add(new FakeBlock(base.offset(halfX - 1, roofY + 1, z), randomWallState()));
        }
    }

    private static void buildStairs(ActiveCastle castle, BlockPos base, int floors, int halfX, int halfZ) {
        for (int f = 0; f < floors - 1; f++) {
            int yBase = f * 5;
            for (int i = 0; i < 6; i++) {
                castle.blocks.add(new FakeBlock(base.offset(-4 + i, yBase + i / 2, -2 + i), Blocks.OAK_STAIRS.defaultBlockState()));
                castle.blocks.add(new FakeBlock(base.offset(-4 + i, yBase + i / 2, -1 + i), Blocks.STONE_BRICK_STAIRS.defaultBlockState()));
            }
            int ladderX = halfX - 4;
            int ladderZ = -halfZ + 4;
            for (int y = yBase + 1; y <= yBase + 5; y++) {
                castle.blocks.add(new FakeBlock(base.offset(ladderX, y, ladderZ), Blocks.LADDER.defaultBlockState()));
                castle.blocks.add(new FakeBlock(base.offset(ladderX + 1, y, ladderZ), Blocks.OAK_PLANKS.defaultBlockState()));
                if (y % 2 == 0) {
                    castle.blocks.add(new FakeBlock(base.offset(ladderX - 1, y, ladderZ), Blocks.CHAIN.defaultBlockState()));
                }
            }
            castle.blocks.add(new FakeBlock(base.offset(ladderX, yBase + 5, ladderZ + 1), Blocks.OAK_PLANKS.defaultBlockState()));
            castle.blocks.add(new FakeBlock(base.offset(ladderX + 1, yBase + 5, ladderZ + 1), Blocks.OAK_PLANKS.defaultBlockState()));
        }
    }

    private static void buildCastleDecor(ActiveCastle castle, BlockPos base, int halfX, int halfZ, int height) {
        for (int floor = 0; floor < castle.level; floor++) {
            int y = floor * 5 + 1;
            int decorCount = 16 + castle.level * 5;
            for (int i = 0; i < decorCount; i++) {
                int x = RANDOM.nextInt(Math.max(1, halfX * 2 - 8)) - halfX + 4;
                int z = RANDOM.nextInt(Math.max(1, halfZ * 2 - 8)) - halfZ + 4;
                if (Math.abs(x) < 3 && Math.abs(z) < 3) {
                    continue;
                }
                BlockPos p = base.offset(x, y, z);
                castle.blocks.add(new FakeBlock(p, randomDecorState()));
                if (RANDOM.nextDouble() < 0.24D) {
                    castle.blocks.add(new FakeBlock(p.above(), RANDOM.nextBoolean() ? Blocks.LANTERN.defaultBlockState() : Blocks.CHAIN.defaultBlockState()));
                }
            }
        }
        for (int x = -halfX; x <= halfX; x += 4) {
            castle.blocks.add(new FakeBlock(base.offset(x, height + 1, -halfZ), Blocks.STONE_BRICK_WALL.defaultBlockState()));
            castle.blocks.add(new FakeBlock(base.offset(x, height + 1, halfZ), Blocks.STONE_BRICK_WALL.defaultBlockState()));
        }
        for (int z = -halfZ; z <= halfZ; z += 4) {
            castle.blocks.add(new FakeBlock(base.offset(-halfX, height + 1, z), Blocks.STONE_BRICK_WALL.defaultBlockState()));
            castle.blocks.add(new FakeBlock(base.offset(halfX, height + 1, z), Blocks.STONE_BRICK_WALL.defaultBlockState()));
        }
    }

    private static void createGates(ServerLevel level, ActiveCastle castle, BlockPos base, int sizeX, int sizeZ) {
        int halfX = sizeX / 2;
        int halfZ = sizeZ / 2;
        addGate(castle, base, Direction.NORTH, new BlockPos(base.getX(), base.getY() + 1, base.getZ() - halfZ), castle.level == 1 ? 180 : castle.level == 2 ? 240 : 300);
        if (castle.level >= 2) {
            addGate(castle, base, Direction.SOUTH, new BlockPos(base.getX(), base.getY() + 1, base.getZ() + halfZ), castle.level == 2 ? 240 : 300);
        }
        if (castle.level >= 3) {
            addGate(castle, base, Direction.WEST, new BlockPos(base.getX() - halfX, base.getY() + 1, base.getZ()), 300);
            addGate(castle, base, Direction.EAST, new BlockPos(base.getX() + halfX, base.getY() + 1, base.getZ()), 300);
        }
    }

    private static void addGate(ActiveCastle castle, BlockPos base, Direction direction, BlockPos center, float hp) {
        Gate gate = new Gate(direction, center, hp);
        boolean northSouth = direction == Direction.NORTH || direction == Direction.SOUTH;
        for (int w = -2; w <= 2; w++) {
            for (int y = 0; y <= 4; y++) {
                BlockPos p = northSouth ? center.offset(w, y, 0) : center.offset(0, y, w);
                gate.blocks.add(new FakeBlock(p, y == 4 ? Blocks.DARK_OAK_LOG.defaultBlockState() : (RANDOM.nextBoolean() ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState())));
            }
        }
        buildGateArchAndBalcony(castle, direction, center);
        castle.gates.add(gate);
    }

    private static void buildGateArchAndBalcony(ActiveCastle castle, Direction direction, BlockPos center) {
        boolean northSouth = direction == Direction.NORTH || direction == Direction.SOUTH;
        Vec3 forward = directionVector(direction);
        Vec3 right = sideVector(direction);
        for (int w = -4; w <= 4; w++) {
            for (int y = 5; y <= 7; y++) {
                boolean archOpen = Math.abs(w) <= 1 && y <= 6;
                if (!archOpen) {
                    Vec3 p = Vec3.atCenterOf(center).add(right.scale(w)).add(0.0D, y - 1.0D, 0.0D);
                    castle.blocks.add(new FakeBlock(blockAt(p), y == 7 ? Blocks.STONE_BRICK_WALL.defaultBlockState() : randomWallState()));
                }
            }
        }
        for (int out = 1; out <= 3; out++) {
            for (int w = -4; w <= 4; w++) {
                if (Math.abs(w) <= 3 || out <= 2) {
                    Vec3 p = Vec3.atCenterOf(center).add(forward.scale(out)).add(right.scale(w)).add(0.0D, 4.4D, 0.0D);
                    castle.blocks.add(new FakeBlock(blockAt(p), Math.abs(w) == 4 ? Blocks.STONE_BRICK_WALL.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState()));
                }
            }
        }
        for (int w = -4; w <= 4; w += 2) {
            Vec3 p = Vec3.atCenterOf(center).add(forward.scale(3)).add(right.scale(w)).add(0.0D, 5.5D, 0.0D);
            castle.blocks.add(new FakeBlock(blockAt(p), Blocks.IRON_BARS.defaultBlockState()));
        }
    }

    private static void createTurrets(ActiveCastle castle, BlockPos base, int sizeX, int sizeZ) {
        int halfX = sizeX / 2;
        int halfZ = sizeZ / 2;
        int roofY = base.getY() + castle.level * 5 + 2;
        if (castle.level == 1) {
            addTurret(castle, new Vec3(base.getX(), roofY, base.getZ()), TurretKind.CANNON, Direction.NORTH, 15.0D, 200, true);
        } else if (castle.level == 2) {
            addTurret(castle, new Vec3(base.getX() - 5, base.getY() + 7, base.getZ() - halfZ - 5), TurretKind.BALLISTA, Direction.NORTH, 20.0D, 400, true);
            addTurret(castle, new Vec3(base.getX() + 5, base.getY() + 7, base.getZ() - halfZ - 5), TurretKind.BALLISTA, Direction.NORTH, 20.0D, 400, true);
            addTurret(castle, new Vec3(base.getX() - 5, base.getY() + 7, base.getZ() + halfZ + 5), TurretKind.BALLISTA, Direction.SOUTH, 20.0D, 400, true);
            addTurret(castle, new Vec3(base.getX() + 5, base.getY() + 7, base.getZ() + halfZ + 5), TurretKind.BALLISTA, Direction.SOUTH, 20.0D, 400, true);
        } else {
            addTurret(castle, new Vec3(base.getX() - 5, roofY + 4, base.getZ()), TurretKind.CANNON, Direction.WEST, 15.0D, 200, true);
            addTurret(castle, new Vec3(base.getX() + 5, roofY + 4, base.getZ()), TurretKind.CANNON, Direction.EAST, 15.0D, 200, true);
            for (Gate gate : castle.gates) {
                Vec3 outside = outsideOfGate(gate, 5.5D).add(0.0D, 6.0D, 0.0D);
                Vec3 side = sideVector(gate.direction).scale(3.5D);
                addTurret(castle, outside.add(side), TurretKind.BALLISTA, gate.direction, 20.0D, 400, true);
                addTurret(castle, outside.subtract(side), TurretKind.BALLISTA, gate.direction, 20.0D, 400, true);
            }
        }
    }

    private static void addTurret(ActiveCastle castle, Vec3 pos, TurretKind kind, Direction facing, double range, int reloadTicks, boolean support) {
        Turret turret = new Turret(pos, kind, facing, range, reloadTicks);
        castle.turrets.add(turret);
        if (support) {
            buildTurretSupport(castle, turret);
        }
    }

    private static void buildTurretSupport(ActiveCastle castle, Turret turret) {
        if (turret.kind == TurretKind.CANNON) {
            buildCannonCarriage(castle, turret);
            return;
        }
        int height = turret.kind == TurretKind.CANNON ? 2 : 6;
        BlockPos base = blockAt(turret.pos).below(height);
        int radius = turret.kind == TurretKind.CANNON ? 1 : 2;
        for (int y = 0; y <= height; y++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    boolean edge = Math.abs(x) == radius || Math.abs(z) == radius;
                    boolean corner = Math.abs(x) == radius && Math.abs(z) == radius;
                    if (y == height || edge || (turret.kind == TurretKind.BALLISTA && y % 2 == 0 && !corner)) {
                        BlockState state = y == height ? Blocks.SMOOTH_STONE.defaultBlockState() : randomWallState();
                        castle.blocks.add(new FakeBlock(base.offset(x, y, z), state));
                    }
                }
            }
        }
        Vec3 forward = directionVector(turret.facing);
        Vec3 right = sideVector(turret.facing);
        BlockState body = turret.kind == TurretKind.CANNON ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
        BlockState tip = turret.kind == TurretKind.CANNON ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState();
        if (turret.kind == TurretKind.BALLISTA) {
            for (int i = -2; i <= 2; i++) {
                castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(right.scale(i)).add(0.0D, -0.2D, 0.0D)), Blocks.DARK_OAK_PLANKS.defaultBlockState()));
                castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(right.scale(i)).add(forward.scale(1.6D)).add(0.0D, 0.15D, 0.0D)), Blocks.IRON_BARS.defaultBlockState()));
            }
            for (int i = -4; i <= 4; i++) {
                if (Math.abs(i) >= 2) {
                    castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(right.scale(i)).add(forward.scale(1.1D)).add(0.0D, 0.65D, 0.0D)), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()));
                    castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(right.scale(i)).add(forward.scale(2.0D)).add(0.0D, 0.35D, 0.0D)), Blocks.DARK_OAK_PLANKS.defaultBlockState()));
                }
            }
            for (int i = -2; i <= 2; i += 4) {
                castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(right.scale(i)).add(forward.scale(0.7D)).add(0.0D, 0.55D, 0.0D)), Blocks.CHAIN.defaultBlockState()));
                castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(right.scale(i)).add(forward.scale(2.2D)).add(0.0D, 0.55D, 0.0D)), Blocks.CHAIN.defaultBlockState()));
            }
        } else {
            for (int i = -1; i <= 1; i++) {
                castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(right.scale(i * 0.8D))), Blocks.STONE_BRICKS.defaultBlockState()));
            }
        }
        for (int i = 0; i <= (turret.kind == TurretKind.CANNON ? 4 : 5); i++) {
            BlockState state = i >= 3 ? tip : body;
            castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(forward.scale(i * 0.85D)).add(0.0D, i > 0 ? 0.12D : 0.0D, 0.0D)), state));
        }
        if (turret.kind == TurretKind.BALLISTA) {
            for (int x = -2; x <= 2; x++) {
                castle.blocks.add(new FakeBlock(base.offset(x, height + 1, -2), Blocks.STONE_BRICK_WALL.defaultBlockState()));
                castle.blocks.add(new FakeBlock(base.offset(x, height + 1, 2), Blocks.STONE_BRICK_WALL.defaultBlockState()));
            }
            for (int z = -2; z <= 2; z++) {
                castle.blocks.add(new FakeBlock(base.offset(-2, height + 1, z), Blocks.STONE_BRICK_WALL.defaultBlockState()));
                castle.blocks.add(new FakeBlock(base.offset(2, height + 1, z), Blocks.STONE_BRICK_WALL.defaultBlockState()));
            }
        }
    }

    private static void buildCannonCarriage(ActiveCastle castle, Turret turret) {
        Vec3 forward = directionVector(turret.facing);
        Vec3 right = sideVector(turret.facing);
        for (int z = -1; z <= 2; z++) {
            for (int x = -1; x <= 1; x++) {
                Vec3 p = turret.pos.add(right.scale(x)).add(forward.scale(z)).add(0.0D, -0.8D, 0.0D);
                castle.blocks.add(new FakeBlock(blockAt(p), Math.abs(x) == 1 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()));
            }
        }
        for (int x : new int[] {-2, 2}) {
            for (int z : new int[] {-1, 2}) {
                castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(right.scale(x)).add(forward.scale(z)).add(0.0D, -0.9D, 0.0D)), Blocks.BLACKSTONE.defaultBlockState()));
            }
        }
        for (int i = 0; i <= 6; i++) {
            BlockState state = i >= 5 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
            castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(forward.scale(i * 0.8D)).add(0.0D, 0.15D + i * 0.03D, 0.0D)), state));
            if (i <= 3) {
                castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(forward.scale(i * 0.8D)).add(right.scale(0.6D)).add(0.0D, -0.15D, 0.0D)), Blocks.IRON_BARS.defaultBlockState()));
                castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(forward.scale(i * 0.8D)).add(right.scale(-0.6D)).add(0.0D, -0.15D, 0.0D)), Blocks.IRON_BARS.defaultBlockState()));
            }
        }
        castle.blocks.add(new FakeBlock(blockAt(turret.pos.add(forward.scale(5.5D)).add(0.0D, 0.2D, 0.0D)), Blocks.IRON_BLOCK.defaultBlockState()));
    }

    private static void spawnGateHitbox(ServerLevel level, ActiveCastle castle, Gate gate) {
        Vec3 front = outsideOfGate(gate, 3.0D);
        Sheep sheep = createSheepHitbox(level, front, castle.allied ? "Alliance Gate" : "Reverse Gate", gate.hp,
                castle.allied ? DyeColor.LIME : DyeColor.RED,
                castle.allied ? ChatFormatting.GREEN : ChatFormatting.RED, "SEBReverseGate");
        if (sheep == null) {
            return;
        }
        gate.hitbox = sheep.getUUID();
        GATES.put(sheep.getUUID(), castle);
    }

    private static void moveCommanderIntoCastle(ServerLevel level, LivingEntity commander, ActiveCastle castle, BlockPos base, int floors) {
        double y = base.getY() + 1.02D;
        commander.teleportTo(castle.center.x, y, castle.center.z);
        lockGeneralCommander(commander, new Vec3(castle.center.x, y, castle.center.z), true);
        commander.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 999999, 1, true, false));
        commander.addEffect(new MobEffectInstance(MobEffects.GLOWING, 260, 0, true, false));
    }

    private static void lockGeneralCommander(LivingEntity commander, Vec3 pos, boolean teleport) {
        if (teleport || commander.distanceToSqr(pos) > 9.0D || Math.abs(commander.getY() - pos.y) > 1.25D) {
            commander.teleportTo(pos.x, pos.y, pos.z);
        }
        commander.setNoGravity(false);
        commander.setDeltaMovement(0.0D, Math.min(0.0D, commander.getDeltaMovement().y), 0.0D);
        commander.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 255, true, true));
        commander.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 1, true, false));
        if (commander instanceof Mob mob) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
    }

    private static void tickTurret(ServerLevel level, ActiveCastle castle, Turret turret, long tick) {
        LivingEntity target = turret.target == null ? null : (level.getEntity(turret.target) instanceof LivingEntity living && living.isAlive() && living.distanceToSqr(turret.pos) <= turret.range * turret.range ? living : null);
        if (target == null && tick >= turret.nextTargetScanTick) {
            turret.nextTargetScanTick = tick + 40 + RANDOM.nextInt(41);
            target = castle.allied ? nearestEnemy(level, turret.pos, turret.range, true)
                    : nearestDefender(level, turret.pos, turret.range, true);
            turret.target = target == null ? null : target.getUUID();
        }
        if (target == null) {
            restoreBlocks(level, turret.visualBlocks);
            turret.visualBlocks.clear();
            return;
        }
        if (tick >= turret.nextVisualTick) {
            turret.nextVisualTick = tick + 40;
            restoreBlocks(level, turret.visualBlocks);
            turret.visualBlocks.clear();
            buildTurretVisual(turret, target.position());
            sendBlocks(level, turret.pos, turret.visualBlocks, false);
        }
        if (tick >= turret.nextFireTick) {
            turret.nextFireTick = tick + turret.reloadTicks;
            fireTurret(level, turret, target);
        }
    }

    private static void buildTurretVisual(Turret turret, Vec3 target) {
        Vec3 dir = target.subtract(turret.pos);
        if (dir.horizontalDistanceSqr() < 0.01D) {
            dir = new Vec3(0.0D, 0.0D, 1.0D);
        }
        Vec3 f = new Vec3(dir.x, 0.0D, dir.z).normalize();
        Vec3 right = new Vec3(-f.z, 0.0D, f.x);
        BlockState body = turret.kind == TurretKind.CANNON ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
        BlockState tip = turret.kind == TurretKind.CANNON ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState();
        for (int i = 0; i <= (turret.kind == TurretKind.CANNON ? 4 : 5); i++) {
            Vec3 p = turret.pos.add(f.scale(i * 0.82D)).add(0.0D, i == 0 ? 0.0D : 0.15D, 0.0D);
            turret.visualBlocks.add(new FakeBlock(blockAt(p), i >= 3 ? tip : body));
        }
    }

    private static void fireTurret(ServerLevel level, Turret turret, LivingEntity target) {
        Vec3 start = turret.pos.add(0.0D, 0.45D, 0.0D);
        Vec3 aim = target.position().add(0.0D, Math.max(0.8D, target.getBbHeight() * 0.55D), 0.0D);
        if (aim.y < start.y - 4.0D) {
            return;
        }
        Vec3 velocity = aim.subtract(start);
        if (velocity.lengthSqr() < 0.01D) {
            return;
        }
        velocity = velocity.normalize().scale(turret.kind == TurretKind.CANNON ? 1.25D : 1.75D);
        trimShells(level);
        SHELLS.add(new Shell(level.dimension().location(), start, velocity, turret.kind, target.getUUID()));
        playGlobal(level, turret.kind == TurretKind.CANNON ? SoundEvents.GENERIC_EXPLODE : SoundEvents.CROSSBOW_SHOOT, turret.kind == TurretKind.CANNON ? 1.0F : 0.9F, turret.kind == TurretKind.CANNON ? 1.7F : 0.72F);
        level.sendParticles(turret.kind == TurretKind.CANNON ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CRIT, start.x, start.y, start.z, 30, 0.35D, 0.22D, 0.35D, 0.08D);
    }

    private static void trimShells(ServerLevel level) {
        ResourceLocation dimension = level.dimension().location();
        while (SHELLS.size() >= MAX_ACTIVE_SHELLS) {
            Shell old = SHELLS.remove(0);
            if (old.dimension.equals(dimension)) {
                restoreBlocks(level, old.visual);
            }
        }
    }

    private static void tickShells(ServerLevel level) {
        Iterator<Shell> iterator = SHELLS.iterator();
        while (iterator.hasNext()) {
            Shell shell = iterator.next();
            if (!shell.dimension.equals(level.dimension().location())) {
                continue;
            }
            shell.age++;
            shell.velocity = shell.velocity.add(0.0D, shell.kind == TurretKind.CANNON ? -0.035D : -0.015D, 0.0D);
            shell.pos = shell.pos.add(shell.velocity);
            if (shell.age % 4 == 0) {
                restoreBlocks(level, shell.visual);
                shell.visual.clear();
                shell.visual.add(new FakeBlock(blockAt(shell.pos), shell.kind == TurretKind.CANNON ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.IRON_BARS.defaultBlockState()));
                sendBlocks(level, shell.pos, shell.visual, false);
                level.sendParticles(shell.kind == TurretKind.CANNON ? ParticleTypes.SMOKE : ParticleTypes.CRIT, shell.pos.x, shell.pos.y, shell.pos.z, 4, 0.12D, 0.12D, 0.12D, 0.02D);
            }
            Entity target = shell.target == null ? null : level.getEntity(shell.target);
            boolean hitTarget = target != null && target.isAlive() && target.distanceToSqr(shell.pos) < (shell.kind == TurretKind.CANNON ? 4.0D : 2.0D);
            boolean hitGround = level.getBlockState(blockAt(shell.pos)).isSolidRender(level, blockAt(shell.pos)) || shell.age > 55;
            if (hitTarget || hitGround) {
                restoreBlocks(level, shell.visual);
                explodeShell(level, shell.pos, shell.kind);
                iterator.remove();
            }
        }
    }

    private static void explodeShell(ServerLevel level, Vec3 pos, TurretKind kind) {
        double radius = kind == TurretKind.CANNON ? 3.0D : 1.8D;
        float damage = kind == TurretKind.CANNON ? 9.0F : 6.0F;
        fakeScorch(level, pos, kind == TurretKind.CANNON ? 4.0D : 2.2D, 150);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 0.25D, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 0.5D, pos.z, 90, 2.8D, 1.2D, 2.8D, 0.08D);
        playGlobal(level, SoundEvents.GENERIC_EXPLODE, 1.4F, kind == TurretKind.CANNON ? 0.72F : 1.15F);
        AABB area = new AABB(pos.x - radius, pos.y - 2.0D, pos.z - radius, pos.x + radius, pos.y + 3.5D, pos.z + radius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isDefender(e))) {
            entity.hurt(level.damageSources().explosion(null, null), damage);
            Vec3 away = entity.position().subtract(pos);
            if (away.lengthSqr() < 0.01D) {
                away = new Vec3(RANDOM.nextDouble() - 0.5D, 0.0D, RANDOM.nextDouble() - 0.5D);
            }
            away = away.normalize();
            entity.push(away.x * 0.8D, 0.35D, away.z * 0.8D);
            entity.hurtMarked = true;
        }
    }

    private static void createLevelThreeMachine(ServerLevel level, ActiveCastle castle, BlockPos base, int sizeX, int sizeZ) {
        LivingEntity gate = nearestMainGate(level, castle.center, 180.0D);
        boolean ram = gate != null;
        Vec3 start = ram ? machineStartFacingTarget(castle.center, gate.position(), sizeX, sizeZ) : castle.center.add(0.0D, 0.0D, -(sizeZ / 2.0D + 6.0D));
        Vec3 targetPos = ram ? gate.position() : castle.center.add(0.0D, 0.0D, -45.0D);
        Vec3 ramForward = ram ? horizontalOrDefault(targetPos.subtract(start)) : new Vec3(0.0D, 0.0D, -1.0D);
        Vec3 destination = ram ? targetPos.subtract(ramForward.scale(9.0D)) : targetPos;
        start = withY(start, castle.center.y);
        destination = withY(destination, castle.center.y);
        targetPos = withY(targetPos, castle.center.y);
        ActiveMachine machine = new ActiveMachine(level.dimension().location(), ram ? "Siege Ram" : "Moving Cannon", start, destination, ram, ram ? 500.0F : 400.0F);
        machine.visualY = castle.center.y;
        machine.facing = ramForward;
        if (ram) {
            machine.ramIdlePos = destination;
            machine.ramImpactPos = targetPos.subtract(ramForward.scale(4.0D));
        }
        Sheep core = createSheepHitbox(level, start, machine.name, machine.hp, ram ? DyeColor.BROWN : DyeColor.GRAY, ChatFormatting.DARK_RED, "SEBMachineCore");
        if (core != null) {
            machine.hitbox = core.getUUID();
            MACHINES.put(core.getUUID(), machine);
        }
        castle.machines.add(machine);
    }

    private static Vec3 machineStartFacingTarget(Vec3 center, Vec3 target, int sizeX, int sizeZ) {
        Vec3 delta = target.subtract(center);
        if (Math.abs(delta.x) > Math.abs(delta.z)) {
            return center.add(delta.x >= 0.0D ? sizeX / 2.0D + 7.0D : -sizeX / 2.0D - 7.0D, 0.0D, 0.0D);
        }
        return center.add(0.0D, 0.0D, delta.z >= 0.0D ? sizeZ / 2.0D + 7.0D : -sizeZ / 2.0D - 7.0D);
    }

    private static void tickMachine(ServerLevel level, ActiveMachine machine, long tick) {
        if (machine.destroyed) {
            return;
        }
        if (!machine.dimension.equals(level.dimension().location())) {
            return;
        }
        if (machine.ramMode && machine.ramIdlePos != null && machine.pos.distanceToSqr(machine.ramIdlePos) <= 2.5D) {
            tickRamCycle(level, machine, tick);
            return;
        }
        if (tick >= machine.nextMoveTick) {
            machine.nextMoveTick = tick + 10;
            Vec3 dir = machine.destination.subtract(machine.pos);
            if (dir.horizontalDistanceSqr() > 2.0D) {
                Vec3 step = new Vec3(dir.x, 0.0D, dir.z).normalize().scale(1.0D);
                machine.pos = machine.pos.add(step);
                machine.facing = step.normalize();
                if (machine.moveCounter++ % 3 == 0) {
                    playGlobal(level, SoundEvents.ANVIL_LAND, 0.35F, 0.62F);
                }
            }
            if (machine.hitbox != null && level.getEntity(machine.hitbox) instanceof LivingEntity hitbox) {
                moveMachineHitbox(hitbox, machine);
            }
            restoreBlocks(level, machine.blocks);
            machine.blocks.clear();
            buildMachineBlocks(machine);
            sendBlocks(level, machine.pos, machine.blocks, false);
            if (machine.moveCounter % 4 == 0) {
                addMachineTracks(level, machine);
            }
        }
        if (!machine.ramMode && tick >= machine.nextAttackTick) {
            machine.nextAttackTick = tick + 200;
            LivingEntity target = nearestDefender(level, machine.pos, 15.0D, true);
            if (target != null) {
                Turret turret = new Turret(machine.pos.add(0.0D, 2.0D, 0.0D), TurretKind.CANNON, directionFromVector(target.position().subtract(machine.pos)), 15.0D, 200);
                fireTurret(level, turret, target);
            }
        }
    }

    private static void tickRamCycle(ServerLevel level, ActiveMachine machine, long tick) {
        if (tick < machine.nextMoveTick) {
            return;
        }
        machine.nextMoveTick = tick + 6L;
        Vec3 forward = horizontalOrDefault(machine.facing);
        int cycle = machine.ramCycleTick++ % 56;
        double offset;
        if (cycle < 24) {
            offset = -4.0D * (cycle / 24.0D);
        } else if (cycle < 33) {
            offset = -4.0D + 9.0D * ((cycle - 24) / 9.0D);
        } else if (cycle < 45) {
            offset = 5.0D - 5.0D * ((cycle - 33) / 12.0D);
        } else {
            offset = 0.0D;
        }
        machine.pos = withY(machine.ramIdlePos.add(forward.scale(offset)), machine.visualY);
        if (machine.hitbox != null && level.getEntity(machine.hitbox) instanceof LivingEntity hitbox) {
            moveMachineHitbox(hitbox, machine);
        }
        if (cycle % 4 == 0 || cycle == 24 || cycle == 33 || cycle == 45) {
            restoreBlocks(level, machine.blocks);
            machine.blocks.clear();
            buildMachineBlocks(machine);
            sendBlocks(level, machine.pos, machine.blocks, false);
        }
        if (cycle % 20 == 0) {
            addMachineTracks(level, machine);
        }
        if (cycle == 33) {
            LivingEntity gate = nearestMainGate(level, machine.ramImpactPos == null ? machine.pos : machine.ramImpactPos, 6.5D);
            if (gate != null) {
                gate.hurt(level.damageSources().generic(), 45.0F);
                Vec3 impact = machine.ramImpactPos == null ? machine.pos : machine.ramImpactPos;
                playGlobal(level, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 2.0F, 0.45F);
                playGlobal(level, SoundEvents.GENERIC_EXPLODE, 1.25F, 0.72F);
                level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y + 1.2D, impact.z, 4, 0.7D, 0.5D, 0.7D, 0.0D);
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, impact.x, impact.y + 0.8D, impact.z, 70, 1.5D, 0.8D, 1.5D, 0.08D);
            }
        }
    }

    private static void buildMachineBlocks(ActiveMachine machine) {
        BlockPos base = blockAt(machine.pos);
        Vec3 forward = horizontalOrDefault(machine.facing);
        Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
        BlockState wood = Blocks.DARK_OAK_LOG.defaultBlockState();
        BlockState wheel = Blocks.BLACKSTONE.defaultBlockState();
        for (int x = -2; x <= 2; x += 2) {
            for (int z = -3; z <= 3; z += 2) {
                machine.blocks.add(new FakeBlock(blockAt(machine.pos.add(right.scale(x)).add(forward.scale(z)).add(0.0D, 1.0D, 0.0D)), wood));
            }
        }
        for (int z = -3; z <= 3; z++) {
            machine.blocks.add(new FakeBlock(blockAt(machine.pos.add(forward.scale(z)).add(0.0D, 1.0D, 0.0D)), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()));
        }
        for (int x : new int[] {-2, 2}) {
            for (int z : new int[] {-2, 2}) {
                machine.blocks.add(new FakeBlock(blockAt(machine.pos.add(right.scale(x)).add(forward.scale(z))), wheel));
            }
        }
        if (machine.ramMode) {
            for (int z = -4; z <= 4; z += 1) {
                machine.blocks.add(new FakeBlock(blockAt(machine.pos.add(forward.scale(z)).add(0.0D, 2.0D, 0.0D)), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState()));
            }
        } else {
            machine.blocks.add(new FakeBlock(blockAt(machine.pos.add(forward.scale(1)).add(0.0D, 2.0D, 0.0D)), Blocks.BLACKSTONE.defaultBlockState()));
            machine.blocks.add(new FakeBlock(blockAt(machine.pos.add(forward.scale(2)).add(0.0D, 2.0D, 0.0D)), Blocks.DEEPSLATE.defaultBlockState()));
            machine.blocks.add(new FakeBlock(blockAt(machine.pos.add(forward.scale(3)).add(0.0D, 2.0D, 0.0D)), Blocks.DEEPSLATE.defaultBlockState()));
        }
    }

    private static void addMachineTracks(ServerLevel level, ActiveMachine machine) {
        Vec3 forward = horizontalOrDefault(machine.facing);
        Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
        ArrayList<FakeBlock> newTracks = new ArrayList<>();
        for (int side : new int[] {-2, 2}) {
            BlockPos floor = findFloor(level, blockAt(machine.pos.add(right.scale(side))));
            FakeBlock track = new FakeBlock(floor, RANDOM.nextBoolean() ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.GRAVEL.defaultBlockState());
            machine.tracks.add(track);
            newTracks.add(track);
        }
        while (machine.tracks.size() > MAX_MACHINE_TRACKS) {
            FakeBlock old = machine.tracks.remove(0);
            restoreBlockPackets(level, List.of(old));
        }
        sendBlocks(level, machine.pos, newTracks, false);
    }

    private static void spawnLevelThreeGuards(ServerLevel level, ActiveCastle castle) {
        for (int i = 0; i < 3; i++) {
            Vec3 pos = castle.center.add((i - 1) * 4.0D, 1.0D + i * 3.0D, (RANDOM.nextDouble() - 0.5D) * 4.0D);
            spawnFunctionAt(level, pos, "rb:pve/waves/recruit_raid/commanders/warbrand/spawn_juggernaut");
        }
    }

    private static void spawnGeneralPool(ServerLevel level, Vec3 pos) {
        runCommand(level, pos, "summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,NoGravity:1b,Tags:[\"PVEEnemySpawnC\",\"SEBTempSpawn\"]}");
        spawnFunctionAt(level, pos, "rb:pve/waves/recruit_raid/pool_general");
        runCommand(level, pos, "kill @e[type=armor_stand,tag=SEBTempSpawn,distance=..3]");
    }

    private static void spawnDynastyPool(ServerLevel level, Vec3 pos) {
        runCommand(level, pos, "summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,NoGravity:1b,Tags:[\"PVEEnemySpawnC\",\"SEBTempSpawn\"]}");
        spawnFunctionAt(level, pos, "rb:pve/waves/recruit_raid/pool_japanese");
        runCommand(level, pos, "kill @e[type=armor_stand,tag=SEBTempSpawn,distance=..5]");
    }

    private static void spawnFunctionAt(ServerLevel level, Vec3 pos, String functionId) {
        runCommand(level, pos, "summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,NoGravity:1b,Tags:[\"PVEEnemySpawn\",\"PVEEnemySpawnC\",\"SEBTempSpawn\"]}");
        runCommand(level, pos, "function " + functionId);
        runCommand(level, pos, "kill @e[type=armor_stand,tag=SEBTempSpawn,distance=..5]");
    }

    private static void runCommand(ServerLevel level, Vec3 pos, String command) {
        CommandSourceStack source = level.getServer().createCommandSourceStack().withLevel(level).withPosition(pos).withPermission(4).withSuppressedOutput();
        level.getServer().getCommands().performPrefixedCommand(source, command);
    }

    private static void slashLine(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions particle) {
        Vec3 diff = to.subtract(from);
        int steps = Math.max(4, (int) Math.ceil(diff.length() * 3.0D));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.add(diff.scale(i / (double) steps));
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
        }
    }

    private static void faceEntity(ArmorStand stand, LivingEntity target) {
        Vec3 delta = target.position().subtract(stand.position());
        float yaw = (float) (Math.atan2(delta.z, delta.x) * (180.0D / Math.PI)) - 90.0F;
        stand.setYRot(yaw);
        stand.setYHeadRot(yaw);
    }

    private static void moveArmorStandToward(ServerLevel level, ArmorStand stand, Vec3 target, double speed) {
        Vec3 move = target.subtract(stand.position());
        if (move.horizontalDistanceSqr() < 0.05D) {
            return;
        }
        Vec3 step = new Vec3(move.x, 0.0D, move.z).normalize().scale(speed);
        Vec3 next = stand.position().add(step);
        BlockPos floor = findFloor(level, blockAt(next));
        stand.teleportTo(next.x, floor.getY() + 1.0D, next.z);
        if (stand.tickCount % 6 == 0) {
            level.sendParticles(ParticleTypes.PORTAL, next.x, floor.getY() + 1.2D, next.z, 3, 0.12D, 0.25D, 0.12D, 0.02D);
        }
    }

    private static ItemStack itemStack(String id, ItemStack fallback) {
        var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return item == null ? fallback.copy() : new ItemStack(item);
    }

    private static void setPehkuiBaseScale(Entity entity, float target) {
        ScaleData data = ScaleTypes.BASE.getScaleData(entity);
        data.setScale(target);
        data.setScaleTickDelay(10);
        data.setTargetScale(target);
    }

    private static void announceCastle(ServerLevel level, LivingEntity commander, int castleLevel) {
        boolean allied = isAllianceCommander(commander);
        Component msg = Component.literal(allied ? "[Alliance Engineering] " : "[Reverse Siege] ")
                .withStyle(allied ? ChatFormatting.GREEN : ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                .append(Component.literal("Warbrand Commander has raised Castle Lv." + castleLevel + "!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(msg);
            player.displayClientMessage(Component.literal(allied ? "An allied stronghold now guards the Alliance Spot."
                    : castleLevel == 3 ? "Your army morale has dropped..." : "Enemy engineers have fortified the field.")
                    .withStyle(allied ? ChatFormatting.GREEN : castleLevel == 3 ? ChatFormatting.DARK_RED : ChatFormatting.GOLD), true);
        }
        playGlobal(level, SoundEvents.RAID_HORN.value(), 1.8F, castleLevel == 3 ? 0.55F : 0.72F);
        playGlobal(level, SoundEvents.ANVIL_PLACE, 1.2F, 0.58F);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, commander.getX(), commander.getY() + 1.0D, commander.getZ(), 240, 10.0D, 3.0D, 10.0D, 0.08D);
        level.sendParticles(ParticleTypes.FLASH, commander.getX(), commander.getY() + 2.0D, commander.getZ(), 4, 2.0D, 0.8D, 2.0D, 0.0D);
    }

    private static void applyMoraleDrop(ServerLevel level, Vec3 center) {
        AABB area = new AABB(center.x - 72.0D, center.y - 20.0D, center.z - 72.0D, center.x + 72.0D, center.y + 32.0D, center.z + 72.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isDefender(e))) {
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, true, false));
        }
    }

    private static void destroyGate(ServerLevel level, ActiveCastle castle, UUID gateId, boolean particles) {
        Gate found = null;
        for (Gate gate : castle.gates) {
            if (gateId.equals(gate.hitbox)) {
                found = gate;
                break;
            }
        }
        if (found != null) {
            found.destroyed = true;
            restoreBlocks(level, found.blocks);
            if (particles) {
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, found.center.x, found.center.y + 1.0D, found.center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                playGlobal(level, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, 0.65F);
            }
        }
        Entity hitbox = level.getEntity(gateId);
        if (hitbox != null) {
            hitbox.discard();
        }
        GATES.remove(gateId);
    }

    private static void destroyCastle(ServerLevel level, ActiveCastle castle, boolean announce) {
        restoreBlocks(level, castle.blocks);
        for (Gate gate : castle.gates) {
            restoreBlocks(level, gate.blocks);
            if (gate.hitbox != null && level.getEntity(gate.hitbox) != null) {
                level.getEntity(gate.hitbox).discard();
                GATES.remove(gate.hitbox);
            }
        }
        for (Turret turret : castle.turrets) {
            restoreBlocks(level, turret.visualBlocks);
        }
        for (ActiveMachine machine : new ArrayList<>(castle.machines)) {
            destroyMachine(level, machine, false);
        }
        if (announce) {
            for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                player.displayClientMessage(Component.literal("Reverse Castle collapsed. Morale restored.").withStyle(ChatFormatting.GREEN), true);
            }
            playGlobal(level, SoundEvents.GENERIC_EXPLODE, 1.4F, 0.6F);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, castle.center.x, castle.center.y + 2.0D, castle.center.z, 220, 12.0D, 5.0D, 12.0D, 0.1D);
        }
    }

    private static void destroyToriiGate(ServerLevel level, ActiveToriiGate gate, boolean announce) {
        restoreBlocks(level, gate.blocks);
        for (DynastyEchoData echo : new ArrayList<>(gate.echoes)) {
            Entity raw = level.getEntity(echo.id);
            if (raw != null) {
                raw.discard();
            }
        }
        gate.echoes.clear();
        if (announce) {
            for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                player.displayClientMessage(Component.literal("Dynasty Thunder Torii collapsed.").withStyle(ChatFormatting.GREEN), true);
            }
            playGlobal(level, SoundEvents.GENERIC_EXPLODE, 1.25F, 0.7F);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, gate.center.x, gate.center.y + 3.0D, gate.center.z, 220, 10.0D, 5.0D, 5.0D, 0.09D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, gate.center.x, gate.center.y + 4.0D, gate.center.z, 120, 8.0D, 4.0D, 3.0D, 0.14D);
        }
    }

    private static void destroyDragonAerie(ServerLevel level, ActiveDragonAerie aerie, boolean announce) {
        for (UUID id : new HashSet<>(aerie.modifiedEntities)) {
            Entity raw = findEntity(level.getServer(), id);
            if (raw instanceof LivingEntity living) removeDragonSpellResistance(living, aerie);
        }
        aerie.modifiedEntities.clear();
        restoreBlocks(level, aerie.blocks);
        if (announce) {
            announceStructureCollapse(level, aerie.allied ? "Alliance Dragon Aerie" : "Dragon Aerie", aerie.center,
                    ParticleTypes.FLAME, SoundEvents.ENDER_DRAGON_HURT);
        }
    }

    private static void destroyHexboundSpire(ServerLevel level, ActiveHexboundSpire spire, boolean announce) {
        removeHexboundModifiers(level, spire);
        restoreBlocks(level, spire.blocks);
        if (announce) {
            announceStructureCollapse(level, spire.allied ? "Alliance Convergence Spire" : "Convergence Spire", spire.center,
                    ParticleTypes.SCULK_SOUL, SoundEvents.SCULK_SHRIEKER_SHRIEK);
        }
    }

    private static void destroyMachine(ServerLevel level, ActiveMachine machine, boolean explode) {
        machine.destroyed = true;
        restoreBlocks(level, machine.blocks);
        restoreBlocks(level, machine.tracks);
        if (machine.hitbox != null) {
            Entity hitbox = level.getEntity(machine.hitbox);
            if (hitbox != null) {
                hitbox.discard();
            }
            MACHINES.remove(machine.hitbox);
        }
        if (explode) {
            explodeShell(level, machine.pos, TurretKind.CANNON);
        }
    }

    private static void cleanupReverseSiege(ServerLevel level, boolean announce) {
        Iterator<Map.Entry<UUID, ActiveCastle>> iterator = CASTLES.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveCastle castle = iterator.next().getValue();
            if (!castle.dimension.equals(level.dimension().location())) {
                continue;
            }
            destroyCastle(level, castle, announce);
            iterator.remove();
        }
        cleanupMachines(level, false);
        cleanupTimedBlocks(level);
    }

    private static void cleanupToriiGates(ServerLevel level, boolean announce) {
        Iterator<Map.Entry<UUID, ActiveToriiGate>> iterator = TORII_GATES.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveToriiGate gate = iterator.next().getValue();
            if (!gate.dimension.equals(level.dimension().location())) {
                continue;
            }
            destroyToriiGate(level, gate, announce);
            iterator.remove();
        }
        Iterator<PendingToriiConstruction> pendingIterator = PENDING_TORII_CONSTRUCTIONS.iterator();
        while (pendingIterator.hasNext()) {
            PendingToriiConstruction pending = pendingIterator.next();
            if (pending.dimension.equals(level.dimension().location())) {
                restoreBlocks(level, pending.previewBlocks);
                pendingIterator.remove();
            }
        }
    }

    private static void cleanupDragonAeries(ServerLevel level, boolean announce) {
        Iterator<Map.Entry<UUID, ActiveDragonAerie>> iterator = DRAGON_AERIES.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveDragonAerie aerie = iterator.next().getValue();
            if (!aerie.dimension.equals(level.dimension().location())) continue;
            destroyDragonAerie(level, aerie, announce);
            iterator.remove();
        }
        cleanupPendingFactionConstructions(level, StructureKind.DRAGON_AERIE);
    }

    private static void cleanupHexboundSpires(ServerLevel level, boolean announce) {
        Iterator<Map.Entry<UUID, ActiveHexboundSpire>> iterator = HEXBOUND_SPIRES.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveHexboundSpire spire = iterator.next().getValue();
            if (!spire.dimension.equals(level.dimension().location())) continue;
            destroyHexboundSpire(level, spire, announce);
            iterator.remove();
        }
        cleanupPendingFactionConstructions(level, StructureKind.HEXBOUND_SPIRE);
    }

    private static void cleanupMachines(ServerLevel level, boolean announce) {
        for (ActiveMachine machine : new ArrayList<>(MACHINES.values())) {
            if (machine.dimension.equals(level.dimension().location())) {
                destroyMachine(level, machine, false);
            }
        }
        if (announce) {
            for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                player.displayClientMessage(Component.literal("Enemy siege machines are falling apart.").withStyle(ChatFormatting.GREEN), true);
            }
        }
    }

    private static void cleanupTimedBlocks(ServerLevel level) {
        ResourceLocation dimension = level.dimension().location();
        Iterator<TimedBlocks> iterator = TIMED_BLOCKS.iterator();
        while (iterator.hasNext()) {
            TimedBlocks timed = iterator.next();
            if (timed.dimension.equals(dimension)) {
                restoreBlocks(level, timed.blocks);
                iterator.remove();
            }
        }
    }

    private static void cleanupPendingConstruction(ServerLevel level, UUID commanderId) {
        Iterator<PendingConstruction> iterator = PENDING_CONSTRUCTIONS.iterator();
        while (iterator.hasNext()) {
            PendingConstruction pending = iterator.next();
            if (pending.commander.equals(commanderId) && pending.dimension.equals(level.dimension().location())) {
                restoreBlocks(level, pending.previewBlocks);
                iterator.remove();
            }
        }
    }

    private static void cleanupPendingToriiConstruction(ServerLevel level, UUID commanderId) {
        Iterator<PendingToriiConstruction> iterator = PENDING_TORII_CONSTRUCTIONS.iterator();
        while (iterator.hasNext()) {
            PendingToriiConstruction pending = iterator.next();
            if (pending.commander.equals(commanderId) && pending.dimension.equals(level.dimension().location())) {
                restoreBlocks(level, pending.previewBlocks);
                iterator.remove();
            }
        }
    }

    private static void cleanupPendingFactionConstruction(ServerLevel level, UUID commanderId) {
        Iterator<PendingFactionConstruction> iterator = PENDING_FACTION_CONSTRUCTIONS.iterator();
        while (iterator.hasNext()) {
            PendingFactionConstruction pending = iterator.next();
            if (pending.commander.equals(commanderId) && pending.dimension.equals(level.dimension().location())) {
                restoreBlocks(level, pending.previewBlocks);
                iterator.remove();
            }
        }
    }

    private static void cleanupPendingFactionConstructions(ServerLevel level, StructureKind kind) {
        Iterator<PendingFactionConstruction> iterator = PENDING_FACTION_CONSTRUCTIONS.iterator();
        while (iterator.hasNext()) {
            PendingFactionConstruction pending = iterator.next();
            if (pending.kind == kind && pending.dimension.equals(level.dimension().location())) {
                restoreBlocks(level, pending.previewBlocks);
                iterator.remove();
            }
        }
    }

    private static LivingEntity nearestDefender(ServerLevel level, Vec3 center, double radius, boolean noDeepDownShot) {
        AABB area = new AABB(center.x - radius, center.y - radius, center.z - radius, center.x + radius, center.y + radius, center.z + radius);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isDefender(e))) {
            if (noDeepDownShot && entity.getY() < center.y - 5.0D) {
                continue;
            }
            double dist = entity.distanceToSqr(center);
            if (dist < bestDist) {
                bestDist = dist;
                best = entity;
            }
        }
        return best;
    }

    private static LivingEntity nearestEnemy(ServerLevel level, Vec3 center, double radius, boolean noDeepDownShot) {
        AABB area = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e.getTags().contains("PVEEnemy") && !e.getTags().contains("SECAllianceAid"))) {
            if (noDeepDownShot && entity.getY() < center.y - 5.0D) continue;
            double dist = entity.distanceToSqr(center);
            if (dist < bestDist) {
                bestDist = dist;
                best = entity;
            }
        }
        return best;
    }

    private static LivingEntity nearestMainGate(ServerLevel level, Vec3 center, double radius) {
        AABB area = new AABB(center.x - radius, center.y - 40.0D, center.z - radius, center.x + radius, center.y + 40.0D, center.z + radius);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && (e.getTags().contains("PVEGate") || e.getTags().contains("PVEGateLure")))) {
            double dist = entity.distanceToSqr(center);
            if (dist < bestDist) {
                bestDist = dist;
                best = entity;
            }
        }
        return best;
    }

    private static boolean isDefender(LivingEntity entity) {
        return entity.getTeam() != null && "Defender".equals(entity.getTeam().getName()) || entity.getTags().contains("PVEDefender") || entity.getTags().contains("PVEKing");
    }

    private static Entity findEntity(MinecraftServer server, UUID id) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity != null) return entity;
        }
        return null;
    }

    private static DragonElement dragonElement(LivingEntity commander) {
        if (commander.getTags().contains("PVEIceDragonMarshal")) return DragonElement.ICE;
        if (commander.getTags().contains("PVELightningDragonMarshal")) return DragonElement.LIGHTNING;
        return DragonElement.FIRE;
    }

    private static BlockState dragonCoreBlock(DragonElement element) {
        return switch (element) {
            case FIRE -> Blocks.MAGMA_BLOCK.defaultBlockState();
            case ICE -> Blocks.BLUE_ICE.defaultBlockState();
            case LIGHTNING -> Blocks.LIGHTNING_ROD.defaultBlockState();
        };
    }

    private static ParticleOptions dragonParticle(DragonElement element) {
        return switch (element) {
            case FIRE -> ParticleTypes.FLAME;
            case ICE -> ParticleTypes.SNOWFLAKE;
            case LIGHTNING -> ParticleTypes.ELECTRIC_SPARK;
        };
    }

    private static ParticleOptions hexParticle(HexElement element) {
        if (element == null) return ParticleTypes.REVERSE_PORTAL;
        return switch (element) {
            case FIRE -> ParticleTypes.FLAME;
            case ICE -> ParticleTypes.SNOWFLAKE;
            case LIGHTNING, TECHNOMANCY -> ParticleTypes.ELECTRIC_SPARK;
            case NATURE -> ParticleTypes.COMPOSTER;
            case BLOOD -> ParticleTypes.DAMAGE_INDICATOR;
            case HOLY -> ParticleTypes.END_ROD;
            case ENDER -> ParticleTypes.REVERSE_PORTAL;
            case EVOCATION -> ParticleTypes.WITCH;
            case AQUA -> ParticleTypes.SPLASH;
            case ELDRITCH -> ParticleTypes.SCULK_SOUL;
            case ABYSSAL -> ParticleTypes.SQUID_INK;
        };
    }

    private static void announceStructureComplete(ServerLevel level, boolean allied, String title, String subtitle,
                                                   Vec3 center, ChatFormatting color, SoundEvent sound) {
        String prefix = allied ? "ALLIANCE " : "";
        String titleColor = allied ? "green" : color.getName();
        runCommand(level, center, "title @a title {\"text\":\"" + prefix + title + "\",\"color\":\"" + titleColor + "\",\"bold\":true}");
        runCommand(level, center, "title @a subtitle {\"text\":\"" + subtitle + "\",\"color\":\"gold\",\"bold\":true}");
        Component message = Component.literal("[" + (allied ? "Alliance Structure" : "Reverse Siege") + "] ")
                .withStyle(allied ? ChatFormatting.GREEN : color, ChatFormatting.BOLD)
                .append(Component.literal(title + " is operational.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) player.sendSystemMessage(message);
        playGlobal(level, SoundEvents.RAID_HORN.value(), 2.0F, allied ? 0.72F : 0.45F);
        playGlobal(level, sound, 2.2F, 0.72F);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 5.0D, center.z, 5, 2.0D, 3.0D, 2.0D, 0.0D);
    }

    private static void announceStructureCollapse(ServerLevel level, String structure, Vec3 center,
                                                  ParticleOptions particle, SoundEvent sound) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.displayClientMessage(Component.literal(structure + " has collapsed.").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), true);
        }
        playGlobal(level, sound, 1.7F, 0.62F);
        playGlobal(level, SoundEvents.GENERIC_EXPLODE, 1.45F, 0.58F);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x, center.y + 5.0D, center.z,
                260, 11.0D, 7.0D, 11.0D, 0.1D);
        level.sendParticles(particle, center.x, center.y + 5.0D, center.z, 180, 10.0D, 6.0D, 10.0D, 0.12D);
    }

    private static void sendStructureToNewViewers(ServerLevel level, Vec3 center, List<FakeBlock> blocks, Set<UUID> viewers) {
        double viewSq = 220.0D * 220.0D;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center.x, center.y, center.z) > viewSq) {
                viewers.remove(player.getUUID());
                continue;
            }
            if (viewers.add(player.getUUID())) sendBlocksToPlayer(player, level, blocks, false);
        }
    }

    private static Sheep createSheepHitbox(ServerLevel level, Vec3 pos, String name, float hp, DyeColor color, ChatFormatting nameColor, String tag) {
        Sheep sheep = EntityType.SHEEP.create(level);
        if (sheep == null) {
            return null;
        }
        moveHitboxToGround(level, sheep, pos);
        sheep.setNoAi(true);
        sheep.setSilent(true);
        sheep.setPersistenceRequired();
        sheep.setInvisible(true);
        sheep.setGlowingTag(true);
        sheep.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 999999, 0, true, false));
        sheep.setColor(color);
        sheep.getTags().add(tag);
        sheep.getTags().add("SEBStructureHitbox");
        sheep.getPersistentData().putFloat("SEBStructureHp", hp);
        if ("SEBReverseGate".equals(tag)) {
            sheep.getPersistentData().putFloat("SEBGateHp", hp);
        }
        sheep.setCustomName(Component.literal(name + " " + Math.round(hp)).withStyle(nameColor, ChatFormatting.BOLD));
        sheep.setCustomNameVisible(true);
        if (sheep.getAttribute(Attributes.MAX_HEALTH) != null) {
            sheep.getAttribute(Attributes.MAX_HEALTH).setBaseValue(2048.0D);
        }
        sheep.setHealth(sheep.getMaxHealth());
        level.addFreshEntity(sheep);
        return sheep;
    }

    private static void moveHitboxToGround(ServerLevel level, LivingEntity hitbox, Vec3 pos) {
        BlockPos floor = findFloor(level, blockAt(pos));
        hitbox.teleportTo(floor.getX() + 0.5D, floor.getY() + 1.0D, floor.getZ() + 0.5D);
    }

    private static void moveMachineHitbox(LivingEntity hitbox, ActiveMachine machine) {
        hitbox.teleportTo(machine.pos.x, machine.visualY, machine.pos.z);
    }

    private static BlockPos findFloor(ServerLevel level, BlockPos start) {
        for (int y = start.getY() + 3; y >= start.getY() - 10 && y > level.getMinBuildHeight(); y--) {
            BlockPos pos = new BlockPos(start.getX(), y, start.getZ());
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                return pos;
            }
        }
        return start.below();
    }

    private static void fakeScorch(ServerLevel level, Vec3 center, double radius, int duration) {
        ArrayList<FakeBlock> blocks = new ArrayList<>();
        int r = (int) Math.ceil(radius);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz > radius * radius || RANDOM.nextDouble() > 0.45D) {
                    continue;
                }
                BlockPos floor = findFloor(level, new BlockPos((int) Math.floor(center.x) + dx, (int) Math.floor(center.y), (int) Math.floor(center.z) + dz));
                blocks.add(new FakeBlock(floor, RANDOM.nextBoolean() ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.COAL_BLOCK.defaultBlockState()));
            }
        }
        sendBlocks(level, center, blocks, false);
        trimTimedBlocks(level);
        TIMED_BLOCKS.add(new TimedBlocks(level.dimension().location(), center, blocks, level.getGameTime() + duration));
    }

    private static void trimTimedBlocks(ServerLevel level) {
        ResourceLocation dimension = level.dimension().location();
        while (TIMED_BLOCKS.size() >= MAX_TIMED_BLOCK_GROUPS) {
            TimedBlocks old = TIMED_BLOCKS.remove(0);
            if (old.dimension.equals(dimension)) {
                restoreBlocks(level, old.blocks);
            }
        }
    }

    private static void tickTimedBlocks(ServerLevel level, long tick) {
        Iterator<TimedBlocks> iterator = TIMED_BLOCKS.iterator();
        ResourceLocation dimension = level.dimension().location();
        while (iterator.hasNext()) {
            TimedBlocks timed = iterator.next();
            if (!timed.dimension.equals(dimension)) {
                continue;
            }
            if (tick >= timed.restoreTick) {
                restoreBlocks(level, timed.blocks);
                iterator.remove();
            } else if (tick % 120L == 0L) {
                sendBlocks(level, timed.center, timed.blocks, false);
            }
        }
    }

    private static void sendCastleToNewViewers(ServerLevel level, ActiveCastle castle) {
        double viewSq = 192.0D * 192.0D;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(castle.center.x, castle.center.y, castle.center.z) > viewSq) {
                castle.viewers.remove(player.getUUID());
                continue;
            }
            if (!castle.viewers.add(player.getUUID())) {
                continue;
            }
            sendBlocksToPlayer(player, level, castle.blocks, false);
            for (Gate gate : castle.gates) {
                if (!gate.destroyed) {
                    sendBlocksToPlayer(player, level, gate.blocks, false);
                }
            }
            for (Turret turret : castle.turrets) {
                sendBlocksToPlayer(player, level, turret.visualBlocks, false);
            }
            for (ActiveMachine machine : castle.machines) {
                sendBlocksToPlayer(player, level, machine.blocks, false);
                sendBlocksToPlayer(player, level, machine.tracks, false);
            }
        }
    }

    private static void sendBlocks(ServerLevel level, Vec3 center, List<FakeBlock> blocks, boolean restore) {
        if (blocks.isEmpty()) {
            return;
        }
        double viewSq = 192.0D * 192.0D;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center.x, center.y, center.z) > viewSq) {
                continue;
            }
            for (FakeBlock block : blocks) {
                player.connection.send(new ClientboundBlockUpdatePacket(block.pos, restore ? level.getBlockState(block.pos) : block.state));
            }
        }
    }

    private static void sendBlocksToPlayer(ServerPlayer player, ServerLevel level, List<FakeBlock> blocks, boolean restore) {
        if (blocks.isEmpty()) {
            return;
        }
        for (FakeBlock block : blocks) {
            player.connection.send(new ClientboundBlockUpdatePacket(block.pos, restore ? level.getBlockState(block.pos) : block.state));
        }
    }

    private static void restoreBlocks(ServerLevel level, List<FakeBlock> blocks) {
        if (blocks.isEmpty()) return;
        restoreBlockPackets(level, blocks);
        blocks.clear();
    }

    private static void restoreBlockPackets(ServerLevel level, List<FakeBlock> blocks) {
        if (blocks.isEmpty()) {
            return;
        }
        double sx = 0.0D;
        double sy = 0.0D;
        double sz = 0.0D;
        for (FakeBlock block : blocks) {
            sx += block.pos.getX() + 0.5D;
            sy += block.pos.getY() + 0.5D;
            sz += block.pos.getZ() + 0.5D;
        }
        sendBlocks(level, new Vec3(sx / blocks.size(), sy / blocks.size(), sz / blocks.size()), blocks, true);
    }

    public static boolean auditTrackRestore(ServerLevel level) {
        var fixture=new FakeBlock(level.getSharedSpawnPos(),Blocks.GRAVEL.defaultBlockState());
        restoreBlockPackets(level,List.of(fixture));
        var active=new ArrayList<>(List.of(fixture));
        restoreBlocks(level,active);
        return active.isEmpty();
    }

    private static void playGlobal(ServerLevel level, SoundEvent sound, float volume, float pitch) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.playNotifySound(sound, SoundSource.MASTER, volume, pitch);
        }
    }

    private static BlockPos blockAt(Vec3 pos) {
        return new BlockPos((int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
    }

    private static Vec3 outsideOfGate(Gate gate, double distance) {
        return gate.center.add(directionVector(gate.direction).scale(distance));
    }

    private static Vec3 directionVector(Direction direction) {
        return switch (direction) {
            case NORTH -> new Vec3(0.0D, 0.0D, -1.0D);
            case SOUTH -> new Vec3(0.0D, 0.0D, 1.0D);
            case EAST -> new Vec3(1.0D, 0.0D, 0.0D);
            case WEST -> new Vec3(-1.0D, 0.0D, 0.0D);
        };
    }

    private static Vec3 sideVector(Direction direction) {
        Vec3 forward = directionVector(direction);
        return new Vec3(-forward.z, 0.0D, forward.x);
    }

    private static Direction directionFromVector(Vec3 vector) {
        if (Math.abs(vector.x) > Math.abs(vector.z)) {
            return vector.x >= 0.0D ? Direction.EAST : Direction.WEST;
        }
        return vector.z >= 0.0D ? Direction.SOUTH : Direction.NORTH;
    }

    private static Vec3 horizontalOrDefault(Vec3 vector) {
        Vec3 flat = new Vec3(vector.x, 0.0D, vector.z);
        if (flat.lengthSqr() < 0.001D) {
            return new Vec3(0.0D, 0.0D, 1.0D);
        }
        return flat.normalize();
    }

    private static Vec3 withY(Vec3 vector, double y) {
        return new Vec3(vector.x, y, vector.z);
    }

    private static Vec3 normalizeGround(ServerLevel level, Vec3 pos) {
        BlockPos floor = findFloor(level, blockAt(pos));
        return Vec3.atCenterOf(floor.above());
    }

    private static BlockState randomWallState() {
        return switch (RANDOM.nextInt(7)) {
            case 0 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            case 1 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case 2 -> Blocks.COBBLESTONE.defaultBlockState();
            case 3 -> Blocks.ANDESITE.defaultBlockState();
            case 4 -> Blocks.STONE_BRICK_WALL.defaultBlockState();
            case 5 -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }

    private static BlockState randomFloorState() {
        return switch (RANDOM.nextInt(6)) {
            case 0 -> Blocks.OAK_PLANKS.defaultBlockState();
            case 1 -> Blocks.SPRUCE_PLANKS.defaultBlockState();
            case 2 -> Blocks.STONE_BRICKS.defaultBlockState();
            case 3 -> Blocks.SMOOTH_STONE.defaultBlockState();
            case 4 -> Blocks.GRAVEL.defaultBlockState();
            default -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        };
    }

    private static BlockState randomDecorState() {
        return switch (RANDOM.nextInt(8)) {
            case 0 -> Blocks.BARREL.defaultBlockState();
            case 1 -> Blocks.CHEST.defaultBlockState();
            case 2 -> Blocks.CRAFTING_TABLE.defaultBlockState();
            case 3 -> Blocks.LANTERN.defaultBlockState();
            case 4 -> Blocks.CHAIN.defaultBlockState();
            case 5 -> Blocks.IRON_BARS.defaultBlockState();
            case 6 -> Blocks.OAK_FENCE.defaultBlockState();
            default -> Blocks.CAMPFIRE.defaultBlockState();
        };
    }

    private enum Direction {
        NORTH, SOUTH, EAST, WEST
    }

    private enum TurretKind {
        CANNON, BALLISTA
    }

    private enum StructureKind {
        DRAGON_AERIE, HEXBOUND_SPIRE
    }

    private enum DragonElement {
        FIRE, ICE, LIGHTNING
    }

    private enum HexElement {
        FIRE("Fire", ChatFormatting.RED, "irons_spellbooks:fire_spell_power"),
        ICE("Cryo", ChatFormatting.AQUA, "irons_spellbooks:ice_spell_power"),
        LIGHTNING("Lightning", ChatFormatting.YELLOW, "irons_spellbooks:lightning_spell_power"),
        NATURE("Nature", ChatFormatting.GREEN, "irons_spellbooks:nature_spell_power"),
        BLOOD("Blood", ChatFormatting.DARK_RED, "irons_spellbooks:blood_spell_power"),
        HOLY("Holy", ChatFormatting.GOLD, "irons_spellbooks:holy_spell_power"),
        ENDER("Ender", ChatFormatting.DARK_PURPLE, "irons_spellbooks:ender_spell_power"),
        EVOCATION("Evocation", ChatFormatting.LIGHT_PURPLE, "irons_spellbooks:evocation_spell_power"),
        AQUA("Aqua", ChatFormatting.BLUE, "traveloptics:aqua_spell_power"),
        ELDRITCH("Eldritch", ChatFormatting.DARK_AQUA, "irons_spellbooks:eldritch_spell_power"),
        ABYSSAL("Abyssal", ChatFormatting.DARK_BLUE, "cataclysm_spellbooks:abyssal_spell_power"),
        TECHNOMANCY("Technomancy", ChatFormatting.WHITE, "cataclysm_spellbooks:technomancy_spell_power");

        final String display;
        final ChatFormatting color;
        final String attributeId;

        HexElement(String display, ChatFormatting color, String attributeId) {
            this.display = display;
            this.color = color;
            this.attributeId = attributeId;
        }
    }

    private static final class CommanderState {
        final long firstSeenTick;
        long lastSeenTick;
        long nextBuildAttemptTick;
        boolean surveyAnnounced;

        CommanderState(long tick) {
            this.firstSeenTick = tick;
            this.lastSeenTick = tick;
            this.nextBuildAttemptTick = tick + 400;
        }
    }

    private static final class DynastyCommanderState {
        final long firstSeenTick;
        long lastSeenTick;
        long nextBuildAttemptTick;

        DynastyCommanderState(long tick) {
            this.firstSeenTick = tick;
            this.lastSeenTick = tick;
            this.nextBuildAttemptTick = tick + 400L;
        }
    }

    private static final class StructureCommanderState {
        final long firstSeenTick;
        long lastSeenTick;
        long nextBuildAttemptTick;

        StructureCommanderState(long tick) {
            this.firstSeenTick = tick;
            this.lastSeenTick = tick;
            this.nextBuildAttemptTick = tick + 400L;
        }
    }

    private static final class PendingConstruction {
        final ResourceLocation dimension;
        final UUID commander;
        final int castleLevel;
        final Vec3 center;
        final long finishTick;
        final List<FakeBlock> previewBlocks = new ArrayList<>();
        long nextPulseTick;
        int pulseCount;

        PendingConstruction(ResourceLocation dimension, UUID commander, int castleLevel, Vec3 center, long finishTick) {
            this.dimension = dimension;
            this.commander = commander;
            this.castleLevel = castleLevel;
            this.center = center;
            this.finishTick = finishTick;
            this.nextPulseTick = finishTick - 300L;
        }
    }

    private static final class PendingToriiConstruction {
        final ResourceLocation dimension;
        final UUID commander;
        final Vec3 center;
        final long finishTick;
        final List<FakeBlock> previewBlocks = new ArrayList<>();
        long nextPulseTick;
        int pulseCount;

        PendingToriiConstruction(ResourceLocation dimension, UUID commander, Vec3 center, long finishTick) {
            this.dimension = dimension;
            this.commander = commander;
            this.center = center;
            this.finishTick = finishTick;
            this.nextPulseTick = finishTick - 300L;
        }
    }

    private static final class PendingFactionConstruction {
        final ResourceLocation dimension;
        final UUID commander;
        final Vec3 center;
        final long finishTick;
        final StructureKind kind;
        final boolean allied;
        final List<FakeBlock> previewBlocks = new ArrayList<>();
        long nextPulseTick;
        int pulseCount;

        PendingFactionConstruction(ResourceLocation dimension, UUID commander, Vec3 center, long finishTick,
                                   StructureKind kind, boolean allied) {
            this.dimension = dimension;
            this.commander = commander;
            this.center = center;
            this.finishTick = finishTick;
            this.kind = kind;
            this.allied = allied;
            this.nextPulseTick = finishTick - 300L;
        }
    }

    private static final class ActiveCastle {
        final UUID commander;
        final ResourceLocation dimension;
        final int level;
        final Vec3 center;
        final boolean allied;
        final List<FakeBlock> blocks = new ArrayList<>();
        final List<Gate> gates = new ArrayList<>();
        final List<Turret> turrets = new ArrayList<>();
        final List<ActiveMachine> machines = new ArrayList<>();
        final Set<UUID> viewers = new HashSet<>();
        Vec3 spawnPoint;
        long nextRefreshTick;
        long nextSpawnTick;

        ActiveCastle(ResourceLocation dimension, UUID commander, int level, Vec3 center, long tick, boolean allied) {
            this.dimension = dimension;
            this.commander = commander;
            this.level = level;
            this.center = center;
            this.allied = allied;
            this.spawnPoint = center;
            this.nextRefreshTick = tick + 10;
            this.nextSpawnTick = tick + 140;
        }
    }

    private static final class ActiveToriiGate {
        final ResourceLocation dimension;
        final UUID commander;
        final Vec3 center;
        final boolean allied;
        final List<FakeBlock> blocks = new ArrayList<>();
        final List<DynastyEchoData> echoes = new ArrayList<>();
        long nextRefreshTick;
        long nextRecruitSpawnTick;
        long nextEchoSpawnTick;
        long nextEchoAITick;

        ActiveToriiGate(ResourceLocation dimension, UUID commander, Vec3 center, long tick, boolean allied) {
            this.dimension = dimension;
            this.commander = commander;
            this.center = center;
            this.allied = allied;
            this.nextRefreshTick = tick + 20L;
            this.nextRecruitSpawnTick = tick + 120L;
            this.nextEchoSpawnTick = tick + 120L;
            this.nextEchoAITick = tick + 5L;
        }
    }

    private static final class ActiveDragonAerie {
        final ResourceLocation dimension;
        final UUID commander;
        final Vec3 center;
        final boolean allied;
        final DragonElement element;
        final List<FakeBlock> blocks = new ArrayList<>();
        final Set<UUID> viewers = new HashSet<>();
        final Set<UUID> modifiedEntities = new HashSet<>();
        long nextRefreshTick;
        long nextAuraTick;
        long nextBreathTick;

        ActiveDragonAerie(ResourceLocation dimension, UUID commander, Vec3 center, long tick,
                          boolean allied, DragonElement element) {
            this.dimension = dimension;
            this.commander = commander;
            this.center = center;
            this.allied = allied;
            this.element = element;
            this.nextRefreshTick = tick + 20L;
            this.nextAuraTick = tick + 20L;
            this.nextBreathTick = tick + 100L;
        }
    }

    private static final class ActiveHexboundSpire {
        final ResourceLocation dimension;
        final UUID commander;
        final Vec3 center;
        final boolean allied;
        final List<FakeBlock> blocks = new ArrayList<>();
        final List<RelativeFakeBlock> template = new ArrayList<>();
        final Set<UUID> viewers = new HashSet<>();
        final Set<UUID> modifiedEntities = new HashSet<>();
        HexElement element;
        int elementIndex = -1;
        long nextRefreshTick;
        long nextRotationTick;
        long nextEffectTick;
        long nextModifierRefreshTick;
        long nextBarrierTick;
        long nextBarrierSoundTick;

        ActiveHexboundSpire(ResourceLocation dimension, UUID commander, Vec3 center, long tick, boolean allied) {
            this.dimension = dimension;
            this.commander = commander;
            this.center = center;
            this.allied = allied;
            this.nextRefreshTick = tick + 20L;
            this.nextRotationTick = tick;
            this.nextEffectTick = tick + 20L;
            this.nextModifierRefreshTick = tick + 100L;
            this.nextBarrierTick = tick + 5L;
            this.nextBarrierSoundTick = tick;
        }
    }

    private static final class DynastyEchoData {
        final UUID id;
        final float scale;
        long nextAttackTick;
        long nextTargetScanTick;
        UUID target;

        DynastyEchoData(UUID id, float scale, long nextAttackTick) {
            this.id = id;
            this.scale = scale;
            this.nextAttackTick = nextAttackTick;
            this.nextTargetScanTick = nextAttackTick;
        }
    }

    private static final class Gate {
        final Direction direction;
        final Vec3 center;
        final float hp;
        final List<FakeBlock> blocks = new ArrayList<>();
        UUID hitbox;
        boolean destroyed;

        Gate(Direction direction, BlockPos center, float hp) {
            this.direction = direction;
            this.center = Vec3.atCenterOf(center);
            this.hp = hp;
        }
    }

    private static final class Turret {
        final Vec3 pos;
        final TurretKind kind;
        final Direction facing;
        final double range;
        final int reloadTicks;
        final List<FakeBlock> visualBlocks = new ArrayList<>();
        UUID target;
        long nextFireTick;
        long nextVisualTick;
        long nextTargetScanTick;

        Turret(Vec3 pos, TurretKind kind, Direction facing, double range, int reloadTicks) {
            this.pos = pos;
            this.kind = kind;
            this.facing = facing;
            this.range = range;
            this.reloadTicks = reloadTicks;
        }
    }

    private static final class ActiveMachine {
        final String name;
        final ResourceLocation dimension;
        Vec3 pos;
        final Vec3 destination;
        final boolean ramMode;
        float hp;
        final List<FakeBlock> blocks = new ArrayList<>();
        final List<FakeBlock> tracks = new ArrayList<>();
        UUID hitbox;
        Vec3 facing = new Vec3(0.0D, 0.0D, 1.0D);
        double visualY;
        Vec3 ramIdlePos;
        Vec3 ramImpactPos;
        long nextMoveTick;
        long nextAttackTick;
        int moveCounter;
        int ramCycleTick;
        boolean destroyed;

        ActiveMachine(ResourceLocation dimension, String name, Vec3 pos, Vec3 destination, boolean ramMode, float hp) {
            this.dimension = dimension;
            this.name = name;
            this.pos = pos;
            this.destination = destination;
            this.ramMode = ramMode;
            this.hp = hp;
        }
    }

    private static final class Shell {
        final ResourceLocation dimension;
        Vec3 pos;
        Vec3 velocity;
        final TurretKind kind;
        final UUID target;
        final List<FakeBlock> visual = new ArrayList<>();
        int age;

        Shell(ResourceLocation dimension, Vec3 pos, Vec3 velocity, TurretKind kind, UUID target) {
            this.dimension = dimension;
            this.pos = pos;
            this.velocity = velocity;
            this.kind = kind;
            this.target = target;
        }
    }

    private static final class TimedBlocks {
        final ResourceLocation dimension;
        final Vec3 center;
        final List<FakeBlock> blocks;
        final long restoreTick;

        TimedBlocks(ResourceLocation dimension, Vec3 center, List<FakeBlock> blocks, long restoreTick) {
            this.dimension = dimension;
            this.center = center;
            this.blocks = blocks;
            this.restoreTick = restoreTick;
        }
    }

    private record FakeBlock(BlockPos pos, BlockState state) {
    }

    private record RelativeFakeBlock(BlockPos offset, BlockState state) {
    }
}
