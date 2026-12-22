package com.rabpitz.siegeeventcard;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public final class ReputationRuntime {
    public static final int MIN_REPUTATION = -1000;
    public static final int MAX_REPUTATION = 1000;
    public static final int ALLIANCE_THRESHOLD = 750;
    private static final Random RANDOM = new Random();
    private static final Queue<PendingAid> AID_QUEUE = new ArrayDeque<>();
    private static final String[] BETRAYAL_LOOT = {
            "minecraft:golden_apple", "minecraft:enchanted_golden_apple", "minecraft:cooked_beef",
            "minecraft:cooked_porkchop", "minecraft:cooked_salmon", "minecraft:honey_bottle",
            "irons_spellbooks:legendary_ink", "irons_spellbooks:ancient_knowledge_fragment",
            "irons_spellbooks:divine_soulshard", "iceandfire:ghost_ingot", "iceandfire:hydra_heart",
            "traveloptics:eldritch_echo", "enemyexpansion:phantom_eye"
    };

    private ReputationRuntime() {
    }

    public static void tick(ServerLevel level, CardSavedData data, long tick) {
        tickAidQueue(level, data, tick);
        if (tick % 20L != 0L) return;
        updateOffer(level, data);
        tickAllianceRaid(level, data);
        tickAllianceUnits(level, data, tick);
    }

    public static int reputation(CardSavedData data, SiegeFaction faction) {
        return faction == null ? 0 : data.factionReputation.getOrDefault(faction.id(), 0);
    }

    public static void setReputation(ServerLevel level, CardSavedData data, SiegeFaction faction, int value, String reason) {
        if (faction == null) return;
        int previous = reputation(data, faction);
        int next = Math.max(MIN_REPUTATION, Math.min(MAX_REPUTATION, value));
        data.factionReputation.put(faction.id(), next);
        addHistory(data, faction.displayName() + ": " + signed(next - previous) + " (" + reason + ") -> " + next);
        if (next <= -600) data.enragedFactions.add(faction.id());
        data.setDirty();
        ReputationNetwork.broadcast(level, faction.displayName() + " reputation is now " + next + ".");
    }

    public static void adjust(ServerLevel level, CardSavedData data, SiegeFaction faction, int amount, String reason) {
        if (faction == null || amount == 0) return;
        setReputation(level, data, faction, reputation(data, faction) + amount, reason);
    }

    public static int requestAlliance(ServerPlayer player, SiegeFaction faction) {
        ServerLevel level = player.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        if (!data.hasRule(SpecialRule.DIPLOMATION)) return notice(player, "Diplomation has not been enacted.", ChatFormatting.RED);
        if (faction == null) return notice(player, "Unknown faction.", ChatFormatting.RED);
        if (data.activeAlliance != 0) return notice(player, "Only one alliance may bind the kingdom at a time.", ChatFormatting.RED);
        if (data.enragedFactions.contains(faction.id())) return notice(player, faction.displayName() + " is permanently Enraged.", ChatFormatting.DARK_RED);
        if (reputation(data, faction) < ALLIANCE_THRESHOLD) {
            return notice(player, faction.displayName() + " requires " + ALLIANCE_THRESHOLD + " reputation.", ChatFormatting.RED);
        }
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave < data.allianceOfferCooldownWave) {
            return notice(player, "The envoy will reconsider in " + (data.allianceOfferCooldownWave - wave) + " wave(s).", ChatFormatting.RED);
        }
        data.allianceOffer = faction.id();
        data.setDirty();
        announceOffer(level, faction, "Your envoy has secured an audience.");
        return 1;
    }

    public static int acceptAlliance(ServerPlayer player, SiegeFaction faction) {
        ServerLevel level = player.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        if (faction == null || data.allianceOffer != faction.id()) return notice(player, "That faction has no active offer.", ChatFormatting.RED);
        if (data.activeAlliance != 0) return notice(player, "The kingdom is already bound to another faction.", ChatFormatting.RED);
        data.activeAlliance = faction.id();
        data.allianceOffer = 0;
        data.factionReputation.put(faction.id(), Math.max(800, reputation(data, faction)));
        addHistory(data, faction.displayName() + ": ALLIANCE FORGED");
        data.setDirty();
        CardServer.title(level, "ALLIANCE FORGED", faction.commanderName() + " has sworn banners to the defenders.");
        playGlobal(level, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 2.4F, 0.72F);
        CardServer.broadcastState(level, data, faction.displayName() + " is now the kingdom's active alliance.");
        ReputationNetwork.broadcast(level, faction.displayName() + " alliance accepted.");
        return 1;
    }

    public static int rejectAlliance(ServerPlayer player, SiegeFaction faction) {
        ServerLevel level = player.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        if (faction == null || data.allianceOffer != faction.id()) return notice(player, "That faction has no active offer.", ChatFormatting.RED);
        for (ServerPlayer member : activePlayers(level)) give(member, "minecraft:emerald", 32);
        data.factionReputation.put(faction.id(), Math.max(350, reputation(data, faction) - 250));
        data.allianceOffer = 0;
        data.allianceOfferCooldownWave = CardServer.score(level, "#Wave", "PVE") + 10;
        addHistory(data, faction.displayName() + ": offer rejected; tribute accepted");
        data.setDirty();
        CardServer.title(level, "TRIBUTE ACCEPTED", "The alliance was refused. Its envoys will remember.");
        CardServer.broadcastState(level, data, faction.displayName() + " alliance rejected for tribute.");
        ReputationNetwork.broadcast(level, faction.displayName() + " alliance offer rejected.");
        return 1;
    }

    public static int breakAlliance(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        SiegeFaction faction = SiegeFaction.byId(data.activeAlliance);
        if (faction == null) return notice(player, "No active alliance exists.", ChatFormatting.RED);
        cleanupAid(level);
        data.allianceAidWave = 0;
        data.allianceAidDeployed = false;
        data.allianceGiftFaction = 0;
        data.activeAlliance = 0;
        data.allianceOffer = 0;
        data.factionReputation.put(faction.id(), 150);
        data.allianceOfferCooldownWave = CardServer.score(level, "#Wave", "PVE") + 12;
        addHistory(data, faction.displayName() + ": alliance peacefully dissolved");
        data.setDirty();
        CardServer.title(level, "PACT DISSOLVED", faction.displayName() + " withdraws without bloodshed.");
        CardServer.broadcastState(level, data, faction.displayName() + " alliance ended.");
        ReputationNetwork.broadcast(level, faction.displayName() + " alliance peacefully dissolved.");
        return 1;
    }

    public static int betrayAlliance(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        SiegeFaction faction = SiegeFaction.byId(data.activeAlliance);
        if (faction == null) return notice(player, "No active alliance exists.", ChatFormatting.RED);
        cleanupAid(level);
        data.allianceAidWave = 0;
        data.allianceAidDeployed = false;
        data.allianceGiftFaction = 0;
        data.activeAlliance = 0;
        data.allianceOffer = 0;
        data.factionReputation.put(faction.id(), MIN_REPUTATION);
        data.enragedFactions.add(faction.id());
        data.brokenFactionPending = faction.id();
        addHistory(data, faction.displayName() + ": BETRAYED; permanently Enraged");
        rewardBetrayal(level);
        data.setDirty();
        CardServer.title(level, "FORBIDDEN TREACHERY", faction.commanderName() + " swears vengeance upon the kingdom.");
        playGlobal(level, SoundEvents.WITHER_SPAWN, 2.2F, 0.52F);
        CardServer.broadcastState(level, data, faction.displayName() + " was betrayed. The faction is permanently Enraged.");
        ReputationNetwork.broadcast(level, faction.displayName() + " was betrayed.");
        return 1;
    }

    public static void onPersuaded(ServerLevel level, SiegeFaction faction) {
        adjust(level, CardSavedData.get(level), faction, 30, "enemy persuaded");
    }

    public static void onRecruitBetrayed(ServerLevel level, SiegeFaction origin) {
        if (origin != null) adjust(level, CardSavedData.get(level), origin, -25, "a sworn recruit defected");
    }

    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer)) return;
        LivingEntity target = event.getEntity();
        if (!target.getTags().contains("SECAllianceAid")) return;
        SiegeFaction faction = SiegeFaction.byId(target.getPersistentData().getInt("SECAllianceFaction"));
        if (faction == null) return;
        int penalty = Math.max(1, Math.round(event.getAmount() / Math.max(1.0F, target.getMaxHealth()) * 30.0F));
        adjust(level, CardSavedData.get(level), faction, -penalty, "friendly fire");
    }

    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        LivingEntity dead = event.getEntity();
        CardSavedData data = CardSavedData.get(level);
        if (dead.getTags().contains("SECAllianceAid")) {
            SiegeFaction faction = SiegeFaction.byId(dead.getPersistentData().getInt("SECAllianceFaction"));
            adjust(level, data, faction, dead.getTags().contains("SECAllianceCommander") ? -120 : -6,
                    dead.getTags().contains("SECAllianceCommander") ? "allied commander slain" : "allied soldier slain");
            return;
        }
        if (data.allianceAidWave > 0 && SpecialCardRuntime.isCommander(dead)) {
            SiegeFaction ally = SiegeFaction.byId(data.activeAlliance);
            if (ally != null) adjust(level, data, ally, 100, "rival commander defeated together");
        }
    }

    public static void reset(CardSavedData data) {
        data.factionReputation.clear();
        data.reputationHistory.clear();
        data.enragedFactions.clear();
        data.activeAlliance = 0;
        data.allianceOffer = 0;
        data.allianceOfferCooldownWave = 0;
        data.lastAllianceRaidWave = 0;
        data.lastAllianceOfferWave = 0;
        data.allianceAidWave = 0;
        data.allianceAidDeployed = false;
        data.brokenFactionPending = 0;
        data.allianceAidRotation = 0;
        data.allianceGiftFaction = 0;
        data.allianceGiftWave = 0;
        data.forcedRaidMode = 0;
        data.forceAllianceAid = false;
        data.forcedNormalRarity = "";
        data.forcedSpecialRarity = "";
        data.forcedSpecialRule = "";
        data.surrenderRaidWave = 0;
        data.surrenderOfferFaction = 0;
        data.surrenderInitialCounts.clear();
        data.surrenderCheckedFactions.clear();
        AID_QUEUE.clear();
    }

    private static void updateOffer(ServerLevel level, CardSavedData data) {
        if (!data.hasRule(SpecialRule.DIPLOMATION) || data.activeAlliance != 0 || data.allianceOffer != 0) return;
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (wave <= 0 || wave == data.lastAllianceOfferWave || wave < data.allianceOfferCooldownWave) return;
        data.lastAllianceOfferWave = wave;
        data.setDirty();
        ArrayList<SiegeFaction> eligible = new ArrayList<>();
        for (SiegeFaction faction : SiegeFaction.values()) {
            if (!data.enragedFactions.contains(faction.id()) && reputation(data, faction) >= ALLIANCE_THRESHOLD) eligible.add(faction);
        }
        if (!eligible.isEmpty() && RANDOM.nextInt(100) < 35) {
            SiegeFaction faction = eligible.get(RANDOM.nextInt(eligible.size()));
            data.allianceOffer = faction.id();
            data.setDirty();
            announceOffer(level, faction, faction.commanderName() + " requests a formal pact.");
        }
    }

    private static void tickAllianceRaid(ServerLevel level, CardSavedData data) {
        boolean raidActive = CardServer.score(level, "#RecruitRaidActive", "PVE") == 1;
        int wave = CardServer.score(level, "#Wave", "PVE");
        if (!raidActive) {
            if (data.allianceAidWave > 0) {
                SiegeFaction faction = SiegeFaction.byId(data.activeAlliance);
                if (data.allianceAidDeployed && faction != null && hasLivingAllianceCommander(level, faction)) {
                    adjust(level, data, faction, 75, "allied commander survived the raid");
                }
                if (data.allianceAidDeployed) offerAllianceGift(level, data, faction, data.allianceAidWave);
                cleanupAid(level);
                data.allianceAidWave = 0;
                data.allianceAidDeployed = false;
                data.setDirty();
            }
            return;
        }
        if (wave <= 0 || data.lastAllianceRaidWave == wave) return;
        data.lastAllianceRaidWave = wave;
        data.setDirty();
        SiegeFaction broken = SiegeFaction.byId(data.brokenFactionPending);
        if (broken != null) {
            data.brokenFactionPending = 0;
            data.setDirty();
            CardServer.title(level, "VENGEANCE MARCHES", broken.commanderName() + " answers your betrayal in blood.");
            int brokenCount = Math.max(6, Math.min(50, CardServer.score(level, "#EnemyCap", "PVE") / 2));
            queueAid(level, data, broken, brokenCount, true);
            return;
        }
        SiegeFaction faction = SiegeFaction.byId(data.activeAlliance);
        if (faction == null) return;
        int reputation = reputation(data, faction);
        if (reputation < 250) {
            breakForWar(level, data, faction);
            return;
        }
        if (!data.forceAllianceAid && RANDOM.nextInt(100) >= 60) return;
        data.forceAllianceAid = false;
        int count = Math.max(6, Math.min(50, CardServer.score(level, "#EnemyCap", "PVE") / 2));
        data.allianceAidWave = wave;
        data.allianceAidDeployed = false;
        data.allianceGiftFaction = 0;
        data.allianceAidRotation++;
        data.setDirty();
        queueAid(level, data, faction, count, false);
    }

    private static void breakForWar(ServerLevel level, CardSavedData data, SiegeFaction faction) {
        cleanupAid(level);
        data.allianceAidWave = 0;
        data.allianceAidDeployed = false;
        data.allianceGiftFaction = 0;
        data.activeAlliance = 0;
        data.allianceOffer = 0;
        data.factionReputation.put(faction.id(), Math.min(-600, reputation(data, faction)));
        data.enragedFactions.add(faction.id());
        addHistory(data, faction.displayName() + ": THE PACT WAS BROKEN");
        data.setDirty();
        CardServer.title(level, "THE PACT IS BROKEN", faction.commanderName() + " turns every banner against you.");
        playGlobal(level, SoundEvents.WITHER_SPAWN, 2.4F, 0.48F);
        int count = Math.max(6, Math.min(50, CardServer.score(level, "#EnemyCap", "PVE") / 2));
        queueAid(level, data, faction, count, true);
    }

    private static void queueAid(ServerLevel level, CardSavedData data, SiegeFaction faction, int count, boolean hostile) {
        Vec3 anchor = hostile ? SpecialCardRuntime.raidAnchor(level, "B") : allianceAnchor(level);
        if (anchor == null && hostile) anchor = new Vec3(0.0D, 90.0D, 0.0D);
        if (anchor == null) {
            CardServer.broadcastState(level, data,
                    "Alliance aid could not deploy: place the Alliance Spot marker from /function rb:get_all_tools.");
            data.forceAllianceAid = false;
            data.allianceAidWave = 0;
            data.allianceAidDeployed = false;
            data.setDirty();
            return;
        }
        long startTick = level.getGameTime() + (hostile ? 0L : 200L);
        AID_QUEUE.add(new PendingAid(level.dimension().location(), faction, count, hostile, anchor,
                startTick, data.allianceAidRotation));
        if (!hostile) {
            CardServer.broadcastState(level, data, faction.displayName()
                    + " answered the pact. Reinforcements arrive in 10 seconds.");
        }
    }

    private static void tickAidQueue(ServerLevel level, CardSavedData data, long tick) {
        if (AID_QUEUE.isEmpty() || tick % 4L != 0L) return;
        PendingAid pending = AID_QUEUE.peek();
        if (pending == null || !pending.dimension.equals(level.dimension().location())) return;
        if (!pending.hostile && CardServer.score(level, "#RecruitRaidActive", "PVE") != 1) {
            AID_QUEUE.remove();
            return;
        }
        if (tick < pending.startTick) return;
        if (!pending.announced) {
            pending.announced = true;
            announceAid(level, pending);
            return;
        }
        if (!pending.commanderSpawned) {
            pending.commanderSpawned = true;
            spawnOne(level, data, pending, true);
            return;
        }
        int batch = Math.min(2, pending.remaining);
        for (int i = 0; i < batch; i++) spawnOne(level, data, pending, false);
        pending.remaining -= batch;
        if (pending.remaining <= 0) AID_QUEUE.remove();
    }

    private static void spawnOne(ServerLevel level, CardSavedData data, PendingAid pending, boolean commander) {
        Set<UUID> before = new HashSet<>();
        for (Entity entity : level.getAllEntities()) before.add(entity.getUUID());
        int previousFaction = CardServer.score(level, "#RecruitRaidFaction", "PVE");
        boolean isolatedAllianceSpawn = !pending.hostile && isolateAllianceSpawnMarkers(level, pending.anchor);
        try {
            CardServer.setScore(level, "#RecruitRaidFaction", "PVE", pending.faction.id());
            String function = commander ? SpecialCardRuntime.commanderFunction(pending.faction.id())
                    : "rb:pve/waves/recruit_raid/spawn_one";
            if (!function.isBlank()) {
                CardServer.run(level, pending.anchor.x, pending.anchor.y, pending.anchor.z, "function " + function);
            }
        } finally {
            CardServer.setScore(level, "#RecruitRaidFaction", "PVE", previousFaction);
            if (isolatedAllianceSpawn) restoreAllianceSpawnMarkers(level, pending.anchor);
        }
        int index = Math.max(0, pending.initialCount - pending.remaining + (commander ? 0 : 1));
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof LivingEntity living) || before.contains(entity.getUUID())) continue;
            double x = pending.anchor.x + (index % 5 - 2) * 1.35D;
            double z = pending.anchor.z + ((index / 5) % 5 - 2) * 1.35D;
            teleportSpawnTree(living, before, x, pending.anchor.y, z);
            living.getPersistentData().putInt("SECAllianceFaction", pending.faction.id());
            if (pending.hostile) {
                living.addTag("PVEBrokenAlliance");
                living.getPersistentData().putBoolean("SECEnragedFaction", true);
                continue;
            }
            convertToAlliance(level, living, pending, SpecialCardRuntime.isCommander(living));
            data.allianceAidDeployed = true;
            data.setDirty();
        }
    }

    static boolean isolateAllianceSpawnMarkers(ServerLevel level, Vec3 anchor) {
        String allianceSelector = "@e[tag=PVEAllianceSpot,sort=nearest,limit=1,distance=..8]";
        boolean hasAllianceSpot = false;
        for (Entity entity : level.getAllEntities()) {
            if (entity.getTags().contains("PVEAllianceSpot") && entity.distanceToSqr(anchor) <= 64.0D) {
                hasAllianceSpot = true;
                break;
            }
        }
        if (!hasAllianceSpot) return false;

        // Recover cleanly if a previous server interruption happened during the short marker swap.
        restoreAllianceSpawnMarkers(level, anchor);
        parkSpawnTag(level, anchor, "PVEEnemySpawn", "SECAidRestoreSpawn");
        parkSpawnTag(level, anchor, "PVEEnemySpawnA", "SECAidRestoreSpawnA");
        parkSpawnTag(level, anchor, "PVEEnemySpawnB", "SECAidRestoreSpawnB");
        parkSpawnTag(level, anchor, "PVEEnemySpawnC", "SECAidRestoreSpawnC");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag " + allianceSelector + " add SECAidTempAnchor");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor,limit=1] add PVEEnemySpawn");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor,limit=1] add PVEEnemySpawnA");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor,limit=1] add PVEEnemySpawnB");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor,limit=1] add PVEEnemySpawnC");
        return true;
    }

    private static void parkSpawnTag(ServerLevel level, Vec3 anchor, String spawnTag, String restoreTag) {
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=" + spawnTag + "] add " + restoreTag);
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=" + restoreTag + "] remove " + spawnTag);
    }

    static void restoreAllianceSpawnMarkers(ServerLevel level, Vec3 anchor) {
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor] remove PVEEnemySpawn");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor] remove PVEEnemySpawnA");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor] remove PVEEnemySpawnB");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor] remove PVEEnemySpawnC");
        restoreSpawnTag(level, anchor, "PVEEnemySpawn", "SECAidRestoreSpawn");
        restoreSpawnTag(level, anchor, "PVEEnemySpawnA", "SECAidRestoreSpawnA");
        restoreSpawnTag(level, anchor, "PVEEnemySpawnB", "SECAidRestoreSpawnB");
        restoreSpawnTag(level, anchor, "PVEEnemySpawnC", "SECAidRestoreSpawnC");
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=SECAidTempAnchor] remove SECAidTempAnchor");
    }

    private static void restoreSpawnTag(ServerLevel level, Vec3 anchor, String spawnTag, String restoreTag) {
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=" + restoreTag + "] add " + spawnTag);
        CardServer.run(level, anchor.x, anchor.y, anchor.z, "tag @e[tag=" + restoreTag + "] remove " + restoreTag);
    }

    private static void teleportSpawnTree(LivingEntity living, Set<UUID> before, double x, double y, double z) {
        Entity root = living.getRootVehicle();
        if (root != living && !before.contains(root.getUUID())) root.teleportTo(x, y, z);
        living.teleportTo(x, y, z);
    }

    private static void convertToAlliance(ServerLevel level, LivingEntity living, PendingAid pending, boolean commander) {
        for (String tag : new HashSet<>(living.getTags())) {
            if (tag.equals("PVEEnemy") || tag.equals("PVERecruitEnemy") || tag.equals("PVECustomRecruitEnemy")
                    || tag.equals("PVESiege") || tag.equals("PVEBoss") || tag.equals("PVERare")
                    || tag.equals("SECCivilWar") || tag.equals("SECOldWave")) living.removeTag(tag);
        }
        living.addTag("PVEDefender");
        living.addTag("SECAllianceAid");
        if (commander || SpecialCardRuntime.isCommander(living)) {
            living.addTag("SECAllianceCommander");
            living.addTag("SECAllianceStructureAnchor");
        }
        living.getPersistentData().remove("SEC_CivilFaction");
        living.getPersistentData().remove("SEC_CivilWar");
        if (living instanceof Mob mob) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        List<ServerPlayer> players = activePlayers(level);
        if (living instanceof AbstractRecruitEntity recruit && !players.isEmpty()) {
            int index = Math.floorMod(pending.initialCount - pending.remaining + pending.rotation, players.size());
            ServerPlayer owner = players.get(index);
            recruit.hire(owner, null, false);
            recruit.getPersistentData().putUUID("SECAllianceOwner", owner.getUUID());
        }
        net.minecraft.world.scores.Scoreboard scoreboard = level.getScoreboard();
        net.minecraft.world.scores.PlayerTeam team = scoreboard.getPlayerTeam("Defender");
        if (team == null) team = scoreboard.addPlayerTeam("Defender");
        team.setAllowFriendlyFire(false);
        scoreboard.addPlayerToTeam(living.getScoreboardName(), team);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, living.getX(), living.getY() + 1.0D, living.getZ(),
                18, 0.45D, 0.8D, 0.45D, 0.02D);
    }

    private static void tickAllianceUnits(ServerLevel level, CardSavedData data, long tick) {
        if (data.allianceAidWave <= 0) return;
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof LivingEntity living) || !living.isAlive() || !living.getTags().contains("SECAllianceAid")
                    || RaidSpecialUnits.controlled(living)) continue;
            LivingEntity target = nearestEnemy(level, living, 56.0D);
            if (target != null && living instanceof Mob mob) {
                mob.setTarget(target);
                if (living.distanceToSqr(target) > 16.0D) mob.getNavigation().moveTo(target, 1.12D);
            }
            if (target != null && living.getTags().contains("SECAllianceCommander") && tick % 160L == Math.floorMod(living.getId(), 160)) {
                commanderStrike(level, living, target);
            }
        }
    }

    private static void commanderStrike(ServerLevel level, LivingEntity commander, LivingEntity target) {
        SiegeFaction faction = SiegeFaction.byId(commander.getPersistentData().getInt("SECAllianceFaction"));
        if (faction == null) return;
        float base = commander.getAttributeValue(Attributes.ATTACK_DAMAGE) > 0
                ? (float) commander.getAttributeValue(Attributes.ATTACK_DAMAGE) : 10.0F;
        float damage = Math.max(12.0F, Math.min(60.0F, base * 1.75F));
        switch (faction) {
            case WARBRAND -> {
                for (LivingEntity enemy : enemiesAround(level, target.position(), 5.0D)) {
                    enemy.hurt(level.damageSources().mobAttack(commander), damage);
                    enemy.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
                }
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                        target.getX(), target.getY(), target.getZ(), 90, 3.0D, 0.5D, 3.0D, 0.12D);
                level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.2F, 0.62F);
            }
            case DYNASTY -> {
                net.minecraft.world.entity.LightningBolt bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(target.position());
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                target.hurt(level.damageSources().mobAttack(commander), damage * 2.5F);
                level.playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 2.6F, 0.88F);
            }
            case PIRATE -> {
                for (LivingEntity enemy : enemiesAround(level, target.position(), 4.0D)) {
                    enemy.hurt(level.damageSources().mobAttack(commander), damage * 1.4F);
                    enemy.knockback(1.3D, commander.getX() - enemy.getX(), commander.getZ() - enemy.getZ());
                }
                level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.8D, target.getZ(), 12, 2.0D, 1.0D, 2.0D, 0.08D);
                level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.5F, 0.48F);
            }
            case HEXBOUND -> {
                for (LivingEntity enemy : enemiesAround(level, target.position(), 4.5D)) {
                    enemy.hurt(level.damageSources().indirectMagic(commander, commander), damage * 1.5F);
                    enemy.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.WEAKNESS, 100, 2));
                }
                level.sendParticles(ParticleTypes.SCULK_SOUL, target.getX(), target.getY() + 1.0D, target.getZ(), 100, 2.4D, 1.5D, 2.4D, 0.05D);
                level.playSound(null, target.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.PLAYERS, 2.2F, 0.82F);
            }
            case DRAGON -> {
                for (LivingEntity enemy : enemiesAround(level, target.position(), 5.0D)) {
                    enemy.hurt(level.damageSources().mobAttack(commander), damage * 1.65F);
                    enemy.setSecondsOnFire(6);
                }
                level.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + 1.0D, target.getZ(), 140, 3.0D, 1.5D, 3.0D, 0.09D);
                level.playSound(null, target.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 2.4F, 1.15F);
            }
        }
    }

    private static LivingEntity nearestEnemy(ServerLevel level, LivingEntity origin, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, origin.getBoundingBox().inflate(radius),
                        entity -> entity.isAlive() && SpecialCardRuntime.isEnemy(entity)
                                && !entity.getTags().contains("SECAllianceAid"))
                .stream().min(Comparator.comparingDouble(origin::distanceToSqr)).orElse(null);
    }

    private static List<LivingEntity> enemiesAround(ServerLevel level, Vec3 center, double radius) {
        AABB area = new AABB(center, center).inflate(radius);
        return level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && SpecialCardRuntime.isEnemy(entity)
                        && !entity.getTags().contains("SECAllianceAid"));
    }

    private static boolean hasLivingAllianceCommander(ServerLevel level, SiegeFaction faction) {
        for (Entity entity : level.getAllEntities()) {
            if (entity.isAlive() && entity.getTags().contains("SECAllianceCommander")
                    && entity.getPersistentData().getInt("SECAllianceFaction") == faction.id()) return true;
        }
        return false;
    }

    private static void cleanupAid(ServerLevel level) {
        AID_QUEUE.removeIf(pending -> pending.dimension.equals(level.dimension().location()));
        for (Entity entity : level.getAllEntities()) if (entity.getTags().contains("SECAllianceAid")
                && !RaidSpecialUnits.isShip(entity)) entity.discard();
    }

    private static Vec3 allianceAnchor(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) {
            if (entity.getTags().contains("PVEAllianceSpot")) return entity.position();
        }
        return null;
    }

    private static void offerAllianceGift(ServerLevel level, CardSavedData data, SiegeFaction faction, int wave) {
        if (faction == null || data.activeAlliance != faction.id() || wave <= 0
                || data.allianceGiftWave == wave || reputation(data, faction) >= MAX_REPUTATION) return;
        data.allianceGiftFaction = faction.id();
        data.allianceGiftWave = wave;
        data.setDirty();
        Component accept = Component.literal("[GIFT 64 EMERALDS]")
                .withStyle(style -> style.withColor(ChatFormatting.GREEN).withBold(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                                "/siegeeventcard reputation gift accept"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                Component.literal("Give a partner gift: +120 " + faction.displayName() + " reputation"))));
        Component reject = Component.literal("[NOT NOW]")
                .withStyle(style -> style.withColor(ChatFormatting.RED).withBold(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                                "/siegeeventcard reputation gift reject"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                Component.literal("Keep the emeralds. No reputation penalty."))));
        Component message = Component.literal("[Alliance] ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                .append(Component.literal(faction.displayName() + " stood beside the defenders. Offer 64 emeralds as a partner gift and thanks? ")
                        .withStyle(ChatFormatting.YELLOW))
                .append(accept).append(Component.literal("  ")).append(reject);
        for (ServerPlayer player : activePlayers(level)) player.sendSystemMessage(message);
        playGlobal(level, SoundEvents.VILLAGER_CELEBRATE, 1.4F, 1.05F);
    }

    public static int respondToAllianceGift(ServerPlayer player, boolean accept) {
        ServerLevel level = player.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        SiegeFaction faction = SiegeFaction.byId(data.allianceGiftFaction);
        if (faction == null) return notice(player, "There is no pending alliance gift.", ChatFormatting.RED);
        if (accept && !consumeEmeralds(player, 64)) {
            return notice(player, "You need 64 emeralds to send this partner gift.", ChatFormatting.RED);
        }
        data.allianceGiftFaction = 0;
        data.setDirty();
        if (!accept) {
            CardServer.broadcastState(level, data, "The alliance gift was respectfully declined. No reputation was lost.");
            return 1;
        }
        adjust(level, data, faction, 120, "partner gift after alliance aid");
        CardServer.title(level, "PARTNER GIFT SENT", faction.displayName() + " receives 64 emeralds with honor.");
        CardServer.broadcastState(level, data,
                player.getGameProfile().getName() + " sent " + faction.displayName() + " a 64 emerald partner gift.");
        playGlobal(level, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 2.0F, 1.08F);
        return 1;
    }

    private static boolean consumeEmeralds(ServerPlayer player, int amount) {
        int available = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.EMERALD)) available += stack.getCount();
        }
        if (available < amount) return false;
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.is(Items.EMERALD) || remaining <= 0) continue;
            int remove = Math.min(remaining, stack.getCount());
            stack.shrink(remove);
            remaining -= remove;
        }
        player.getInventory().setChanged();
        return true;
    }

    private static void announceAid(ServerLevel level, PendingAid pending) {
        CardServer.title(level, pending.hostile ? "BROKEN ALLIANCE" : "THE PACT ANSWERS",
                pending.hostile ? pending.faction.displayName() + " marches beside your enemies."
                        : pending.faction.commanderName() + " has arrived to aid the defenders.");
        float pitch = pending.hostile ? 0.62F : 0.92F;
        CardServer.run(level, pending.anchor.x, pending.anchor.y, pending.anchor.z,
                "execute as @a at @s run playsound war_horns:viking3 master @s ~ ~ ~ 4.0 " + pitch);
        level.sendParticles(pending.hostile ? ParticleTypes.ANGRY_VILLAGER : ParticleTypes.FIREWORK,
                pending.anchor.x, pending.anchor.y + 1.0D, pending.anchor.z, 120, 3.0D, 2.0D, 3.0D, 0.08D);
        CardServer.broadcastState(level, CardSavedData.get(level), pending.hostile
                ? pending.faction.displayName() + " vengeance force has arrived."
                : pending.faction.displayName() + " alliance aid has entered the battlefield.");
    }

    private static void rewardBetrayal(ServerLevel level) {
        for (ServerPlayer player : activePlayers(level)) {
            give(player, "minecraft:emerald_block", 8);
            give(player, "minecraft:diamond", 24);
            give(player, "minecraft:golden_apple", 16);
            for (int i = 0; i < 8; i++) {
                String id = BETRAYAL_LOOT[RANDOM.nextInt(BETRAYAL_LOOT.length)];
                give(player, id, id.contains("cooked_") ? 16 + RANDOM.nextInt(17) : 1 + RANDOM.nextInt(4));
            }
        }
    }

    private static void give(ServerPlayer player, String id, int amount) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        Item item = key == null ? null : ForgeRegistries.ITEMS.getValue(key);
        if (item == null || amount <= 0) return;
        int remaining = amount;
        while (remaining > 0) {
            ItemStack stack = new ItemStack(item, Math.min(remaining, item.getMaxStackSize()));
            remaining -= stack.getCount();
            if (!player.getInventory().add(stack)) player.drop(stack, false);
        }
    }

    private static List<ServerPlayer> activePlayers(ServerLevel level) {
        ArrayList<ServerPlayer> players = new ArrayList<>();
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (!player.isSpectator()) players.add(player);
        }
        players.sort(Comparator.comparing(player -> player.getUUID().toString()));
        return players;
    }

    private static void announceOffer(ServerLevel level, SiegeFaction faction, String subtitle) {
        CardServer.title(level, faction.displayName().toUpperCase(Locale.ROOT) + " ENVOYS ARRIVE", subtitle);
        playGlobal(level, SoundEvents.RAID_HORN.get(), 2.2F, 0.95F);
        CardServer.broadcastState(level, CardSavedData.get(level),
                faction.displayName() + " offers an alliance. Open Reputation from Attribute View.");
        ReputationNetwork.broadcast(level, faction.displayName() + " sent an alliance offer.");
    }

    private static void playGlobal(ServerLevel level, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.playNotifySound(sound, SoundSource.MASTER, volume, pitch);
        }
    }

    private static int notice(ServerPlayer player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("[Reputation] " + text).withStyle(color));
        return 0;
    }

    private static void addHistory(CardSavedData data, String line) {
        data.reputationHistory.add(0, line);
        while (data.reputationHistory.size() > 40) data.reputationHistory.remove(data.reputationHistory.size() - 1);
    }

    private static String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }

    private static final class PendingAid {
        final ResourceLocation dimension;
        final SiegeFaction faction;
        final int initialCount;
        final boolean hostile;
        final Vec3 anchor;
        final long startTick;
        final int rotation;
        int remaining;
        boolean announced;
        boolean commanderSpawned;

        PendingAid(ResourceLocation dimension, SiegeFaction faction, int count, boolean hostile,
                   Vec3 anchor, long startTick, int rotation) {
            this.dimension = dimension;
            this.faction = faction;
            this.initialCount = count;
            this.remaining = count;
            this.hostile = hostile;
            this.anchor = anchor;
            this.startTick = startTick;
            this.rotation = rotation;
        }
    }
}
