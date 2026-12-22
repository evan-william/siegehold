package com.rabpitz.siegeenemybuilding;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.rabpitz.classskilltree.network.OpenObservatoryPacket;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = SiegeEnemyBuilding.MODID)
public final class DefenderBuildingRuntime {
    private static final String ADVANCED = "PVEAdvancedBuilding";
    private static final String GATEWRIGHT = "PVEGatewrightWorkshop";
    private static final String OBSERVATORY = "PVESiegeObservatory";
    private static final String BATTERY = "PVEArcaneBattery";
    private static final String HOSPITAL = "PVEFieldHospital";
    private static final int GATE_REPAIR_INTERVAL = 100;
    private static final int GATE_DAMAGE_LOCK = 160;
    private static final int PLATING_DURATION = 500;
    private static final int METAL_FATIGUE_DURATION = 200;
    private static final int HOSPITAL_TARGET_COOLDOWN = 400;
    private static final int BATTERY_EMERGENCY_COOLDOWN = 1800;
    private static final UUID BATTERY_REGEN_ID = UUID.fromString("9e79e2a2-cda8-46a5-aeff-5198f048756b");
    private static final Set<MobEffect> LIGHT_DEBUFFS = Set.of(
            MobEffects.MOVEMENT_SLOWDOWN, MobEffects.WEAKNESS, MobEffects.POISON,
            MobEffects.BLINDNESS, MobEffects.CONFUSION, MobEffects.DIG_SLOWDOWN
    );

    private DefenderBuildingRuntime() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("defenderbuilding")
                .then(Commands.literal("observatory")
                        .then(Commands.argument("tab", StringArgumentType.word())
                                .executes(ctx -> showObservatory(ctx.getSource(), StringArgumentType.getString(ctx, "tab")))))
                .then(Commands.literal("status")
                        .executes(ctx -> showNearestStatus(ctx.getSource()))));
    }

    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        long tick = server.overworld().getGameTime();
        if (tick % 20L != 0L) return;

        for (ServerLevel level : server.getAllLevels()) {
            List<LivingEntity> cores = loadedLiving(level, entity -> entity.isAlive() && entity.getTags().contains(ADVANCED));
            for (LivingEntity core : cores) {
                initialize(core);
                if (core.getTags().contains(GATEWRIGHT)) tickGatewright(level, core, tick);
                if (core.getTags().contains(BATTERY)) tickBattery(level, core, tick);
                if (core.getTags().contains(HOSPITAL)) tickHospital(level, core, tick);
                if (core.getTags().contains(OBSERVATORY)) tickObservatory(level, core, tick);
            }
            refreshBatteryRegen(level, cores);
            guideEnemiesToBuildings(level, cores, tick);
            guideDefendersToPriority(level, tick);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) return;
        long tick = level.getGameTime();

        if (target.getTags().contains(ADVANCED)) {
            Entity attacker = event.getSource().getEntity();
            if (attacker == null || (!(attacker instanceof net.minecraft.world.entity.player.Player)
                    && !attacker.getTags().contains("PVEEnemy"))) {
                event.setCanceled(true);
                return;
            }
            target.getPersistentData().putLong("DB_LastDamage", tick);
        }

        if (isGate(target)) {
            target.getPersistentData().putLong("DB_LastGateDamage", tick);
            long platedUntil = target.getPersistentData().getLong("DB_PlatingUntil");
            if (platedUntil > tick) {
                float multiplier = event.getSource().is(DamageTypeTags.IS_PROJECTILE) ? 0.25F : 0.50F;
                event.setAmount(Math.max(0.25F, event.getAmount() * multiplier));
                target.setDeltaMovement(0.0D, 0.0D, 0.0D);
                level.sendParticles(ParticleTypes.WAX_ON, target.getX(), target.getY() + 1.0D, target.getZ(), 12,
                        0.7D, 0.8D, 0.7D, 0.02D);
            }
        }
    }

    @SubscribeEvent
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)
                || !(event.getTarget() instanceof LivingEntity core) || !core.getTags().contains(ADVANCED)
                || !(player.level() instanceof ServerLevel level)) return;
        event.setCanceled(true);
        initialize(core);

        if (core.getTags().contains(GATEWRIGHT)) interactGatewright(level, player, core);
        else if (core.getTags().contains(OBSERVATORY)) interactObservatory(level, player, core);
        else if (core.getTags().contains(BATTERY)) interactBattery(level, player, core);
        else if (core.getTags().contains(HOSPITAL)) interactHospital(level, player, core);
    }

    private static void initialize(LivingEntity core) {
        CompoundTag tag = core.getPersistentData();
        if (tag.getBoolean("DB_Initialized")) return;
        double hp = core.getTags().contains(GATEWRIGHT) ? 320.0D
                : core.getTags().contains(OBSERVATORY) ? 260.0D
                : core.getTags().contains(BATTERY) ? 280.0D : 300.0D;
        AttributeInstance maxHealth = core.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) maxHealth.setBaseValue(hp);
        core.setHealth((float) hp);
        core.setInvulnerable(false);
        core.setSilent(true);
        core.setNoGravity(true);
        tag.putBoolean("DB_Initialized", true);
        if (core.getTags().contains(GATEWRIGHT)) {
            tag.putInt("DB_RepairStock", 100);
            tag.putInt("DB_PlatingWave", -1);
        }
        if (core.getTags().contains(OBSERVATORY)) tag.putInt("DB_ObservatoryLevel", 1);
        if (core.getTags().contains(BATTERY)) {
            tag.putInt("DB_BatteryLevel", 1);
            tag.putFloat("DB_StoredMana", 0.0F);
        }
        if (core.getTags().contains(HOSPITAL)) tag.putInt("DB_MedicalCharges", 12);
        updateName(core);
    }

    private static void tickGatewright(ServerLevel level, LivingEntity core, long tick) {
        CompoundTag data = core.getPersistentData();
        if (tick % GATE_REPAIR_INTERVAL != 0L || data.getInt("DB_RepairStock") <= 0) return;
        LivingEntity gate = nearestGate(level, core, 20.0D);
        if (gate == null) return;
        List<LivingEntity> parts = level.getEntitiesOfClass(LivingEntity.class, gate.getBoundingBox().inflate(3.0D),
                e -> e.isAlive() && isGate(e));
        boolean repaired = false;
        for (LivingEntity part : parts) {
            if (part.getHealth() >= part.getMaxHealth()
                    || tick - part.getPersistentData().getLong("DB_LastGateDamage") < GATE_DAMAGE_LOCK
                    || (part.getPersistentData().getLong("DB_PlatingUntil") <= tick
                    && part.getPersistentData().getLong("DB_MetalFatigueUntil") > tick)) continue;
            part.heal(Math.max(1.0F, part.getMaxHealth() * 0.01F));
            repaired = true;
        }
        if (!repaired) return;
        data.putInt("DB_RepairStock", data.getInt("DB_RepairStock") - 1);
        updateName(core);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, gate.getX(), gate.getY() + 1.0D, gate.getZ(), 18,
                0.8D, 0.7D, 0.8D, 0.05D);
        level.playSound(null, gate.blockPosition(), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.BLOCKS, 1.0F, 0.9F);
    }

    private static void interactGatewright(ServerLevel level, ServerPlayer player, LivingEntity core) {
        ItemStack held = player.getMainHandItem();
        int refill = held.is(Items.IRON_INGOT) ? 10 : held.is(Items.IRON_BLOCK) ? 90 : held.is(Items.EMERALD) ? 25 : 0;
        if (refill > 0) {
            held.shrink(1);
            CompoundTag data = core.getPersistentData();
            data.putInt("DB_RepairStock", Math.min(300, data.getInt("DB_RepairStock") + refill));
            updateName(core);
            player.displayClientMessage(Component.literal("Repair Stock +" + refill).withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, core.blockPosition(), SoundEvents.IRON_GOLEM_REPAIR, SoundSource.BLOCKS, 1.0F, 1.15F);
            return;
        }
        if (player.isCrouching() && held.isEmpty()) {
            LivingEntity gate = nearestGate(level, core, 20.0D);
            if (gate == null) {
                player.displayClientMessage(Component.literal("No living gate within 20 blocks.").withStyle(ChatFormatting.RED), true);
                return;
            }
            int wave = score(level, "#Wave", "PVE");
            CompoundTag data = core.getPersistentData();
            if (data.getInt("DB_PlatingWave") == wave) {
                player.displayClientMessage(Component.literal("Iron Plating was already used this wave.").withStyle(ChatFormatting.RED), true);
                return;
            }
            long now = level.getGameTime();
            data.putInt("DB_PlatingWave", wave);
            for (LivingEntity gatePart : level.getEntitiesOfClass(LivingEntity.class, gate.getBoundingBox().inflate(3.0D),
                    e -> e.isAlive() && isGate(e))) {
                gatePart.getPersistentData().putLong("DB_PlatingUntil", now + PLATING_DURATION);
                gatePart.getPersistentData().putLong("DB_MetalFatigueUntil", now + PLATING_DURATION + METAL_FATIGUE_DURATION);
            }
            announce(level, "IRON PLATING", "Gate damage reduced for 25 seconds", ChatFormatting.AQUA);
            level.playSound(null, gate.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.8F, 0.65F);
            return;
        }
        sendStatus(player, core);
    }

    private static void tickObservatory(ServerLevel level, LivingEntity core, long tick) {
        if (tick % 40L == 0L) {
            level.sendParticles(ParticleTypes.ENCHANT, core.getX(), core.getY() + 3.1D, core.getZ(), 8,
                    1.4D, 0.35D, 1.4D, 0.02D);
        }
    }

    private static void interactObservatory(ServerLevel level, ServerPlayer player, LivingEntity core) {
        CompoundTag data = core.getPersistentData();
        ItemStack held = player.getMainHandItem();
        if (held.is(Items.EMERALD_BLOCK) && data.getInt("DB_ObservatoryLevel") < 3) {
            int current = Math.max(1, data.getInt("DB_ObservatoryLevel"));
            int required = current == 1 ? 14 : 22;
            if (!consume(player, Items.EMERALD_BLOCK, required)) {
                player.displayClientMessage(Component.literal("Observatory upgrade requires " + required + " emerald blocks.")
                        .withStyle(ChatFormatting.RED), true);
                return;
            }
            data.putInt("DB_ObservatoryLevel", current + 1);
            updateName(core);
            announce(level, "OBSERVATORY UPGRADED", "Tactical scan level " + (current + 1) + " online", ChatFormatting.GOLD);
            return;
        }
        if (player.isCrouching() && held.isEmpty()) {
            markObservatoryTarget(level, player, core);
            return;
        }
        openObservatoryScreen(level, player, core);
    }

    private static void markObservatoryTarget(ServerLevel level, ServerPlayer player, LivingEntity core) {
        long now = level.getGameTime();
        var data = core.getPersistentData();
        long ready = data.getLong("DB_MarkReady");
        if (ready > now) {
            player.sendSystemMessage(Component.literal("Priority scan ready in " + ((ready - now + 19) / 20) + "s."));
            return;
        }
        LivingEntity target = priorityTarget(level, core);
        if (target == null) {
            player.sendSystemMessage(Component.literal("No priority target in scan range."));
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0, true, false));
        target.addTag("PVEPriorityTarget");
        data.putLong("DB_MarkReady", now + 1200L);
        announce(level, "PRIORITY TARGET", target.getDisplayName().getString() + " marked for 15 seconds", ChatFormatting.GOLD);
    }

    private static void openObservatoryScreen(ServerLevel level, ServerPlayer player, LivingEntity core) {
        int wave = score(level, "#Wave", "PVE");
        int faction = score(level, "#RecruitRaidFaction", "PVE");
        int scanLevel = Math.max(1, core.getPersistentData().getInt("DB_ObservatoryLevel"));
        boolean raid = score(level, "#RecruitRaidActive", "PVE") == 1;
        List<LivingEntity> visible = level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(96), LivingEntity::isAlive);
        List<LivingEntity> hostiles = visible.stream().filter(e -> e.getTags().contains("PVEEnemy")).toList();
        var mutationCounts = new java.util.TreeMap<String, Integer>();
        List<String> factionLines = new java.util.ArrayList<>();
        factionLines.add("Raid signature  |  " + (faction == 0 ? "Unconfirmed" : factionName(faction)));
        factionLines.add("Raid status  |  " + (raid ? "ACTIVE" : "No raid underway"));
        factionLines.add("Raid cap  |  " + score(level, "#RecruitRaidCap", "PVE") + "   Spawned  |  " + score(level, "#RecruitRaidCount", "PVE"));
        int ranged = 0, siege = 0, flying = 0, specialCount = 0;
        for (LivingEntity enemy : hostiles) {
            var tags = enemy.getTags();
            ranged += tags.contains("PVERanged") ? 1 : 0;
            siege += tags.contains("PVESiege") ? 1 : 0;
            flying += tags.contains("PVEFlying") ? 1 : 0;
            String mutation = enemy.getPersistentData().getString("SEC_Mutation");
            if (!mutation.isBlank()) mutationCounts.merge(mutation, 1, Integer::sum);
            boolean officer = isCommander(enemy);
            specialCount += officer || tags.contains("PVEBoss") ? 1 : 0;
            if ((officer || tags.contains("PVEBoss") || tags.contains("PVEPriorityTarget")) && factionLines.size() < 18)
                factionLines.add(enemy.getDisplayName().getString() + "  |  " + Math.round(enemy.getHealth()) + "/"
                        + Math.round(enemy.getMaxHealth()) + " HP  |  " + Math.round(core.distanceTo(enemy)) + " blocks");
        }
        if (factionLines.size() == 3) factionLines.add("No hostile commanders or marked bosses in scan range.");
        List<String> mutationLines = new java.util.ArrayList<>();
        mutationLines.add("Scan level " + scanLevel + "/3  |  Range 96 blocks");
        mutationLines.add(mutationCounts.values().stream().mapToInt(Integer::intValue).sum() + " mutated enemies  |  "
                + mutationCounts.size() + " distinct signatures");
        if (scanLevel >= 2) mutationCounts.entrySet().stream().limit(24)
                .forEach(entry -> mutationLines.add(entry.getKey() + "  |  " + entry.getValue()));
        else mutationLines.add("Upgrade to Lv.2 with 14 emerald blocks to identify mutation types.");
        if (scanLevel == 2) mutationLines.add("Upgrade to Lv.3 with 22 emerald blocks to reveal the strongest hostile.");
        long markReady = Math.max(0L, core.getPersistentData().getLong("DB_MarkReady") - level.getGameTime());
        List<String> battlefield = new java.util.ArrayList<>(List.of(
                "Hostiles in range  |  " + hostiles.size(),
                "Ranged  " + ranged + "   Siege  " + siege + "   Airborne  " + flying + "   Officers / bosses  " + specialCount,
                "Defender buildings  |  " + visible.stream().filter(e -> e.getTags().contains("PVEBuilding")).count(),
                "Allied troops  |  " + visible.stream().filter(e -> isDefender(e) && !(e instanceof ServerPlayer)
                        && !e.getTags().contains("PVEBuilding") && !e.getTags().contains("PVEKing")).count(),
                "Central gate  |  " + score(level, "Gate", "GateTracker") + " HP",
                "Side gate  |  " + score(level, "SideGate", "GateTracker") + " HP",
                "King  |  " + score(level, "#KingHealth", "PVE") + " HP",
                "Priority scan  |  " + (markReady == 0 ? "READY" : (markReady + 19) / 20 + "s")));
        if (scanLevel == 3) hostiles.stream().max(Comparator.comparingDouble(LivingEntity::getMaxHealth))
                .ifPresent(e -> battlefield.add("Strongest  |  " + e.getDisplayName().getString() + "  " + Math.round(e.getHealth())
                        + "/" + Math.round(e.getMaxHealth()) + " HP"));
        int next = score(level, "#NextWave", "PVE");
        var packet = new OpenObservatoryPacket(
                List.of("Wave  " + wave + " / " + score(level, "#MaxWave", "PVE"),
                        hostiles.isEmpty() ? "Next wave  |  " + (next > 0 ? (next + 19) / 20 + "s" : "Awaiting deployment")
                                : "Current wave  |  Combat ongoing",
                        "Enemy cap  |  " + score(level, "#EnemyCap", "PVE") + "   Threat  |  " + score(level, "#Threat", "PVE"),
                        "Difficulty  |  " + score(level, "#Difficulty", "PVE"),
                        "Random event  |  " + (score(level, "#EventRolling", "RB_Event") == 1 ? "ROLLING" : "Dormant"),
                        "Spawn queue  |  " + (score(level, "#SpawnQueueActive", "PVE") == 1 ? "ACTIVE" : "Idle"),
                        "Team treasury  |  " + score(level, "#TeamEmeralds", "PVE_Bank") + " emeralds"),
                factionLines, mutationLines, battlefield);
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    private static void showObservatoryMenu(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("========== SIEGE OBSERVATORY ==========").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        player.sendSystemMessage(Component.empty().append(tab("NEXT WAVE", "next", ChatFormatting.AQUA))
                .append(Component.literal("  "))
                .append(tab("FACTION INTEL", "faction", ChatFormatting.RED))
                .append(Component.literal("  "))
                .append(tab("MUTATION SCAN", "mutation", ChatFormatting.LIGHT_PURPLE))
                .append(Component.literal("  "))
                .append(tab("BATTLEFIELD", "battlefield", ChatFormatting.GREEN)));
        player.sendSystemMessage(Component.literal("Crouch + empty-hand interact: Mark Priority Target (60s cooldown)")
                .withStyle(ChatFormatting.GRAY));
    }

    private static Component tab(String text, String command, ChatFormatting color) {
        return Component.literal("[" + text + "]").withStyle(style -> style.withColor(color).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/defenderbuilding observatory " + command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Open " + text))));
    }

    private static int showObservatory(CommandSourceStack source, String tab) {
        if (!(source.getEntity() instanceof ServerPlayer player)) return 0;
        ServerLevel level = player.serverLevel();
        LivingEntity core = nearestCore(level, player, OBSERVATORY, 24.0D);
        if (core == null) {
            source.sendFailure(Component.literal("No Siege Observatory within 24 blocks."));
            return 0;
        }
        switch (tab.toLowerCase(Locale.ROOT)) {
            case "refresh" -> openObservatoryScreen(level, player, core);
            case "mark" -> {
                markObservatoryTarget(level, player, core);
                openObservatoryScreen(level, player, core);
            }
            case "next" -> {
                int wave = score(level, "#Wave", "PVE");
                int cap = score(level, "#EnemyCap", "PVE");
                boolean eventRolling = score(level, "#EventRolling", "RB_Event") == 1;
                boolean raidActive = score(level, "#RecruitRaidActive", "PVE") == 1;
                source.sendSuccess(() -> Component.literal("Next Wave Intel: Wave " + (wave + 1) + ", estimated cap " + cap
                        + ". Random event " + (eventRolling ? "is rolling" : "is dormant") + "; Recruit Raid "
                        + (raidActive ? "active" : "not locked") + ".").withStyle(ChatFormatting.AQUA), false);
            }
            case "faction" -> {
                int faction = score(level, "#RecruitRaidFaction", "PVE");
                String name = factionName(faction);
                source.sendSuccess(() -> Component.literal("Faction Intel: " + (faction == 0 ? "No raid signature locked yet." : name))
                        .withStyle(ChatFormatting.RED), false);
            }
            case "mutation" -> {
                LivingEntity observatory = nearestCore(level, player, OBSERVATORY, 24.0D);
                int scanLevel = observatory == null ? 1 : Math.max(1, observatory.getPersistentData().getInt("DB_ObservatoryLevel"));
                List<String> mutations = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(96.0D),
                                e -> e.isAlive() && e.getTags().contains("PVEEnemy") && e.getPersistentData().contains("SEC_Mutation"))
                        .stream().map(e -> e.getPersistentData().getString("SEC_Mutation")).filter(s -> !s.isBlank()).distinct().limit(8).toList();
                String scan = mutations.isEmpty() ? "No mutation signatures detected."
                        : scanLevel >= 2 ? String.join(", ", mutations) : mutations.size() + " mutation signatures detected; upgrade to identify them.";
                source.sendSuccess(() -> Component.literal("Mutation Scan: " + scan)
                        .withStyle(ChatFormatting.LIGHT_PURPLE), false);
            }
            case "battlefield" -> {
                int enemies = loadedLiving(level, e -> e.isAlive() && e.getTags().contains("PVEEnemy")).size();
                int commanders = loadedLiving(level, e -> e.isAlive() && isCommander(e)).size();
                int hostileBuildings = loadedLiving(level, e -> e.isAlive()
                        && (e.getTags().contains("SEBReverseGate") || e.getTags().contains("SEBMachineCore"))).size();
                source.sendSuccess(() -> Component.literal("Battlefield: " + enemies + " enemies, " + commanders + " commanders, "
                        + hostileBuildings + " hostile siege structures.").withStyle(ChatFormatting.GREEN), false);
            }
            default -> showObservatoryMenu(player);
        }
        return 1;
    }

    private static void tickBattery(ServerLevel level, LivingEntity core, long tick) {
        CompoundTag data = core.getPersistentData();
        if (tick % 80L == 0L) {
            float stored = data.getFloat("DB_StoredMana");
            float capacity = batteryCapacity(data.getInt("DB_BatteryLevel"));
            if (stored < capacity) {
                for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, core.getBoundingBox().inflate(14.0D), p -> p.isAlive())) {
                    MagicData magic = MagicData.getPlayerMagicData(player);
                    float max = maxMana(player);
                    if (max <= 0.0F || magic.getMana() < max * 0.80F || magic.isCasting() || player.hurtTime > 0) continue;
                    float amount = Math.min(max * 0.01F, capacity - stored);
                    if (amount <= 0.0F) break;
                    magic.addMana(-amount);
                    stored += amount;
                    player.getPersistentData().putLong("DB_LastBatteryAbsorb", tick);
                }
                data.putFloat("DB_StoredMana", stored);
                updateName(core);
            }
        }
        if (tick % 40L == 0L && data.getFloat("DB_StoredMana") > 0.0F
                && tick >= data.getLong("DB_EmergencyReady")) {
            List<ServerPlayer> casters = batteryCasters(level, core);
            if (!casters.isEmpty()) {
                double average = casters.stream().mapToDouble(p -> MagicData.getPlayerMagicData(p).getMana() / Math.max(1.0F, maxMana(p))).average().orElse(1.0D);
                if (average < 0.20D) {
                    dischargeBattery(level, core, casters, false);
                    data.putLong("DB_EmergencyReady", tick + BATTERY_EMERGENCY_COOLDOWN);
                    announce(level, "EMERGENCY DISCHARGE", "Arcane reserves restored the party", ChatFormatting.LIGHT_PURPLE);
                }
            }
        }
    }

    private static void interactBattery(ServerLevel level, ServerPlayer player, LivingEntity core) {
        ItemStack held = player.getMainHandItem();
        CompoundTag data = core.getPersistentData();
        if (held.is(Items.EMERALD_BLOCK) && data.getInt("DB_BatteryLevel") < 3) {
            int required = data.getInt("DB_BatteryLevel") == 1 ? 16 : 24;
            if (!consume(player, Items.EMERALD_BLOCK, required)) {
                player.displayClientMessage(Component.literal("Upgrade requires " + required + " emerald blocks.").withStyle(ChatFormatting.RED), true);
                return;
            }
            data.putInt("DB_BatteryLevel", data.getInt("DB_BatteryLevel") + 1);
            updateName(core);
            announce(level, "ARCANE BATTERY UPGRADED", "Capacity expanded to " + (int) batteryCapacity(data.getInt("DB_BatteryLevel")), ChatFormatting.LIGHT_PURPLE);
            return;
        }
        if (player.isCrouching() && held.isEmpty()) {
            List<ServerPlayer> casters = batteryCasters(level, core);
            if (!dischargeBattery(level, core, casters, true)) {
                player.displayClientMessage(Component.literal("Battery has no usable mana or no caster needs it.").withStyle(ChatFormatting.GRAY), true);
            }
            return;
        }
        sendStatus(player, core);
    }

    private static boolean dischargeBattery(ServerLevel level, LivingEntity core, List<ServerPlayer> players, boolean manual) {
        float stored = core.getPersistentData().getFloat("DB_StoredMana");
        if (stored <= 0.0F || players.isEmpty()) return false;
        long now = level.getGameTime();
        List<ServerPlayer> eligible = players.stream().filter(p -> now - p.getPersistentData().getLong("DB_LastBatteryAbsorb") >= 100L).toList();
        double totalMissing = eligible.stream().mapToDouble(p -> Math.max(0.0F, maxMana(p) - MagicData.getPlayerMagicData(p).getMana())).sum();
        if (totalMissing <= 0.0D) return false;
        float spent = 0.0F;
        for (ServerPlayer player : eligible) {
            MagicData magic = MagicData.getPlayerMagicData(player);
            float missing = Math.max(0.0F, maxMana(player) - magic.getMana());
            float share = (float) Math.min(missing, stored * (missing / totalMissing));
            magic.addMana(share);
            spent += share;
        }
        core.getPersistentData().putFloat("DB_StoredMana", Math.max(0.0F, stored - spent));
        updateName(core);
        level.sendParticles(ParticleTypes.ENCHANT, core.getX(), core.getY() + 2.0D, core.getZ(), 70, 3.0D, 1.5D, 3.0D, 0.08D);
        level.playSound(null, core.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.4F, manual ? 1.15F : 0.75F);
        return spent > 0.0F;
    }

    private static void tickHospital(ServerLevel level, LivingEntity core, long tick) {
        CompoundTag data = core.getPersistentData();
        int wave = score(level, "#Wave", "PVE");
        if (data.getInt("DB_LastWave") != wave) {
            data.putInt("DB_LastWave", wave);
            data.putInt("DB_MedicalCharges", Math.min(12, data.getInt("DB_MedicalCharges") + 6));
            updateName(core);
        }
        if (data.getInt("DB_MedicalCharges") <= 0) return;
        LivingEntity patient = hospitalPatient(level, core, tick);
        if (patient == null) return;
        CompoundTag patientData = patient.getPersistentData();
        int bleedTier = patientData.getInt("CSTBleedTier");
        int cost = bleedTier >= 4 ? 2 : 1;
        if (data.getInt("DB_MedicalCharges") < cost) return;
        data.putInt("DB_MedicalCharges", data.getInt("DB_MedicalCharges") - cost);
        patientData.putLong("DB_HospitalCooldownUntil", tick + HOSPITAL_TARGET_COOLDOWN);
        boolean critical = patient.getHealth() < patient.getMaxHealth() * 0.20F;
        patient.heal(Math.min(6.0F, patient.getMaxHealth() - patient.getHealth()));
        patient.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, true, true));
        if (critical) {
            patient.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1, true, true));
        }
        removeOneDebuff(patient);
        if (bleedTier > 0) {
            int reduced = Math.max(0, bleedTier - (cost == 2 ? 3 : 1));
            if (reduced == 0) {
                patientData.remove("CSTBleedTier");
                patientData.remove("CSTBleedExpire");
            } else patientData.putInt("CSTBleedTier", reduced);
        }
        updateName(core);
        level.sendParticles(ParticleTypes.HEART, patient.getX(), patient.getY() + patient.getBbHeight() * 0.65D, patient.getZ(), 12,
                0.45D, 0.45D, 0.45D, 0.04D);
        level.playSound(null, patient.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.8F, 1.45F);
    }

    private static void interactHospital(ServerLevel level, ServerPlayer player, LivingEntity core) {
        ItemStack held = player.getMainHandItem();
        int refill = held.is(Items.EMERALD) ? 3 : held.is(Items.POTION) ? 2 : held.getItem().isEdible() ? 1 : 0;
        CompoundTag data = core.getPersistentData();
        if (refill > 0 && data.getInt("DB_MedicalCharges") < 24) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            data.putInt("DB_MedicalCharges", Math.min(24, data.getInt("DB_MedicalCharges") + refill));
            updateName(core);
            player.displayClientMessage(Component.literal("Medical Charges +" + refill).withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, core.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.1F);
            return;
        }
        sendStatus(player, core);
    }

    private static LivingEntity hospitalPatient(ServerLevel level, LivingEntity core, long tick) {
        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(10.0D),
                e -> e.isAlive() && isDefender(e) && e != core && !e.getTags().contains("PVEBuilding")
                        && e.getHealth() < e.getMaxHealth() * 0.60F
                        && e.getPersistentData().getLong("DB_HospitalCooldownUntil") <= tick);
        return candidates.stream().min(Comparator.comparingInt(DefenderBuildingRuntime::triageRank)
                .thenComparingDouble(e -> e.getHealth() / Math.max(1.0F, e.getMaxHealth()))).orElse(null);
    }

    private static int triageRank(LivingEntity entity) {
        if (entity instanceof ServerPlayer) return 0;
        if (entity.getTags().contains("PVEKing")) return 1;
        if (entity.getTags().contains("PVEAllianceCommander")) return 2;
        if (entity.getTags().contains("PVEBoss") || entity.getTags().contains("PVEElite")) return 3;
        return 4;
    }

    private static void removeOneDebuff(LivingEntity entity) {
        for (MobEffect effect : LIGHT_DEBUFFS) {
            if (entity.hasEffect(effect)) {
                entity.removeEffect(effect);
                return;
            }
        }
    }

    private static void guideEnemiesToBuildings(ServerLevel level, List<LivingEntity> cores, long tick) {
        if (cores.isEmpty() || tick % 40L != 0L) return;
        for (LivingEntity core : cores) {
            List<Mob> nearby = level.getEntitiesOfClass(Mob.class, core.getBoundingBox().inflate(18.0D),
                    mob -> mob.isAlive() && mob.getTags().contains("PVEEnemy") && !mob.getTags().contains("PVEFlying"));
            for (Mob mob : nearby) {
                LivingEntity current = mob.getTarget();
                if (current == null || (!current.getTags().contains("PVEKing") && !current.getTags().contains("PVEDefender"))
                        || mob.distanceToSqr(core) + 9.0D < mob.distanceToSqr(current)) {
                    mob.setTarget(core);
                }
            }
        }
    }

    private static void refreshBatteryRegen(ServerLevel level, List<LivingEntity> cores) {
        Attribute manaRegen = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("irons_spellbooks", "mana_regen"));
        if (manaRegen == null) return;
        for (ServerPlayer player : level.players()) {
            AttributeInstance instance = player.getAttribute(manaRegen);
            if (instance == null) continue;
            instance.removeModifier(BATTERY_REGEN_ID);
            boolean empowered = cores.stream().anyMatch(core -> core.isAlive() && core.getTags().contains(BATTERY)
                    && core.getPersistentData().getInt("DB_BatteryLevel") >= 3 && core.distanceToSqr(player) <= 324.0D);
            if (empowered) {
                instance.addTransientModifier(new AttributeModifier(BATTERY_REGEN_ID, "defender_building:arcane_battery_regen",
                        0.10D, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    private static void guideDefendersToPriority(ServerLevel level, long tick) {
        if (tick % 20L != 0L) return;
        List<LivingEntity> marked = loadedLiving(level, e -> e.isAlive() && e.getTags().contains("PVEPriorityTarget")
                && e.hasEffect(MobEffects.GLOWING));
        for (LivingEntity target : marked) {
            for (Mob defender : level.getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(42.0D),
                    e -> e.isAlive() && e.getTags().contains("PVEDefender") && !e.getTags().contains("PVEBuilding"))) {
                defender.setTarget(target);
            }
        }
        for (LivingEntity expired : loadedLiving(level, e -> e.getTags().contains("PVEPriorityTarget") && !e.hasEffect(MobEffects.GLOWING))) {
            expired.removeTag("PVEPriorityTarget");
        }
    }

    private static LivingEntity priorityTarget(ServerLevel level, LivingEntity core) {
        return level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(80.0D),
                        e -> e.isAlive() && e.getTags().contains("PVEEnemy"))
                .stream().max(Comparator.<LivingEntity>comparingInt(e -> isCommander(e) ? 3 : e.getTags().contains("PVEBoss") ? 2 : e.getTags().contains("PVEElite") ? 1 : 0)
                        .thenComparingDouble(e -> e.getMaxHealth())).orElse(null);
    }

    private static LivingEntity nearestGate(ServerLevel level, LivingEntity core, double range) {
        return level.getEntitiesOfClass(LivingEntity.class, core.getBoundingBox().inflate(range),
                        e -> e.isAlive() && isGate(e))
                .stream().min(Comparator.comparingDouble(core::distanceToSqr)).orElse(null);
    }

    private static LivingEntity nearestCore(ServerLevel level, LivingEntity origin, String tag, double range) {
        return level.getEntitiesOfClass(LivingEntity.class, origin.getBoundingBox().inflate(range),
                        e -> e.isAlive() && e.getTags().contains(tag))
                .stream().min(Comparator.comparingDouble(origin::distanceToSqr)).orElse(null);
    }

    private static boolean isGate(LivingEntity entity) {
        return entity.getTags().contains("PVEGate") || entity.getTags().contains("PVESideGate")
                || entity.getTags().contains("PVEGateLure") || entity.getTags().contains("PVESideGateLure");
    }

    private static boolean isDefender(LivingEntity entity) {
        return entity instanceof ServerPlayer player && "Defender".equals(player.getTeam() == null ? "" : player.getTeam().getName())
                || entity.getTags().contains("PVEDefender") || entity.getTags().contains("PVEKing");
    }

    private static boolean isCommander(LivingEntity entity) {
        return entity.getTags().stream().anyMatch(tag -> tag.contains("Commander") || tag.contains("Captain")
                || tag.contains("Archon") || tag.contains("Marshal"));
    }

    private static List<ServerPlayer> batteryCasters(ServerLevel level, LivingEntity core) {
        int batteryLevel = Math.max(1, core.getPersistentData().getInt("DB_BatteryLevel"));
        double radius = batteryLevel == 1 ? 14.0D : batteryLevel == 2 ? 17.0D : 20.0D;
        return level.getEntitiesOfClass(ServerPlayer.class, core.getBoundingBox().inflate(radius), ServerPlayer::isAlive);
    }

    private static float maxMana(ServerPlayer player) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("irons_spellbooks", "max_mana"));
        AttributeInstance instance = attribute == null ? null : player.getAttribute(attribute);
        return instance == null ? 0.0F : (float) instance.getValue();
    }

    private static float batteryCapacity(int level) {
        return level >= 3 ? 6000.0F : level == 2 ? 3500.0F : 1500.0F;
    }

    private static boolean consume(ServerPlayer player, Item item, int amount) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) if (stack.is(item)) count += stack.getCount();
        if (count < amount) return false;
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.is(item)) continue;
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
            if (remaining <= 0) return true;
        }
        return true;
    }

    private static void updateName(LivingEntity core) {
        CompoundTag data = core.getPersistentData();
        if (core.getTags().contains(GATEWRIGHT)) {
            core.setCustomName(Component.literal("Gatewright Workshop | Stock " + data.getInt("DB_RepairStock")).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        } else if (core.getTags().contains(OBSERVATORY)) {
            int level = Math.max(1, data.getInt("DB_ObservatoryLevel"));
            core.setCustomName(Component.literal("Siege Observatory Lv." + level).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        } else if (core.getTags().contains(BATTERY)) {
            int level = Math.max(1, data.getInt("DB_BatteryLevel"));
            core.setCustomName(Component.literal("Arcane Battery Lv." + level + " | " + Math.round(data.getFloat("DB_StoredMana"))
                    + "/" + Math.round(batteryCapacity(level))).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        } else if (core.getTags().contains(HOSPITAL)) {
            core.setCustomName(Component.literal("Field Hospital | Charges " + data.getInt("DB_MedicalCharges")).withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        }
        core.setCustomNameVisible(true);
    }

    private static void sendStatus(ServerPlayer player, LivingEntity core) {
        CompoundTag data = core.getPersistentData();
        if (core.getTags().contains(GATEWRIGHT)) {
            player.sendSystemMessage(Component.literal("Gatewright Workshop: " + data.getInt("DB_RepairStock") + "/300 Repair Stock. "
                    + "Feed iron/emerald; crouch + empty hand activates plating.").withStyle(ChatFormatting.AQUA));
        } else if (core.getTags().contains(OBSERVATORY)) showObservatoryMenu(player);
        else if (core.getTags().contains(BATTERY)) {
            int level = Math.max(1, data.getInt("DB_BatteryLevel"));
            player.sendSystemMessage(Component.literal("Arcane Battery Lv." + level + ": " + Math.round(data.getFloat("DB_StoredMana"))
                    + "/" + Math.round(batteryCapacity(level)) + " mana. Crouch + empty hand discharges.").withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (core.getTags().contains(HOSPITAL)) {
            player.sendSystemMessage(Component.literal("Field Hospital: " + data.getInt("DB_MedicalCharges")
                    + "/24 Medical Charges. Refill with food, potions, or emeralds.").withStyle(ChatFormatting.GREEN));
        }
    }

    private static int showNearestStatus(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) return 0;
        LivingEntity core = nearestCore(player.serverLevel(), player, ADVANCED, 12.0D);
        if (core == null) {
            source.sendFailure(Component.literal("No advanced defender building within 12 blocks."));
            return 0;
        }
        sendStatus(player, core);
        return 1;
    }

    private static int score(ServerLevel level, String holder, String objectiveName) {
        var objective = level.getScoreboard().getObjective(objectiveName);
        return objective == null ? 0 : level.getScoreboard().getOrCreatePlayerScore(holder, objective).getScore();
    }

    private static String factionName(int id) {
        return switch (id) {
            case 1 -> "Warbrand";
            case 2 -> "Dynasty";
            case 3 -> "Mixed Front";
            case 4 -> "Pirate Armada";
            case 5 -> "Hexbound";
            case 6 -> "Dragon Host";
            default -> "Unknown";
        };
    }

    private static void announce(ServerLevel level, String title, String subtitle, ChatFormatting color) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.literal("[Defense] ").withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD)
                    .append(Component.literal(title + ": " + subtitle).withStyle(color)));
            player.displayClientMessage(Component.literal(title + " - " + subtitle).withStyle(color, ChatFormatting.BOLD), true);
        }
    }

    private static List<LivingEntity> loadedLiving(ServerLevel level, java.util.function.Predicate<LivingEntity> filter) {
        List<LivingEntity> result = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof LivingEntity living && filter.test(living)) result.add(living);
        }
        return result;
    }
}
