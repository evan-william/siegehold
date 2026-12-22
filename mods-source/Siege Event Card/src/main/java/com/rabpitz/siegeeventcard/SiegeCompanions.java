package com.rabpitz.siegeeventcard;

import com.mojang.authlib.GameProfile;
import com.rabpitz.classprogression.data.SubclassCatalog;
import com.rabpitz.classprogression.server.ClassProgressionServer;
import com.rabpitz.classskilltree.server.RecruitRoster;
import com.rabpitz.classskilltree.server.SkillTreeServer;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = SiegeEventCard.MOD_ID)
public final class SiegeCompanions {
    static final String PLAYER_TAG = "PVEServerCompanion";
    private static final String LEGACY_TAG = "PVECompanionBot";
    private static final String[] PATHS = {"warrior", "archer", "rogue", "mage", "creature"};
    private static final int ONLINE_CAP = 4;
    private static final int HISTORY_CAP = 36;
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(SiegeCompanions.class);

    private SiegeCompanions() {}

    static final class Bot {
        final UUID id;
        final UUID owner;
        final String name;
        final String path;
        final ArrayDeque<String> history = new ArrayDeque<>();
        boolean legacy;
        boolean online;
        boolean free;

        Bot(UUID id, UUID owner, String name, String path, boolean legacy) {
            this.id = id;
            this.owner = owner;
            this.name = name;
            this.path = path;
            this.legacy = legacy;
        }
    }

    private static final class Roster extends SavedData {
        final Map<UUID, Bot> bots = new LinkedHashMap<>();
        boolean stopping;

        static Roster get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(Roster::load, Roster::new, "siege_companions");
        }

        static Roster load(CompoundTag nbt) {
            var roster = new Roster();
            var entries = nbt.getList("Bots", Tag.TAG_COMPOUND);
            for (int i = 0; i < entries.size(); i++) {
                var entry = entries.getCompound(i);
                if (!entry.hasUUID("Id") || !entry.hasUUID("Owner") || !validName(entry.getString("Name"))) continue;
                boolean legacy = !entry.getBoolean("PlayerBacked");
                String path = legacy ? switch (entry.getString("Role")) {
                    case "ARCHER" -> "archer";
                    case "SKIRMISHER" -> "rogue";
                    default -> "warrior";
                } : entry.getString("Path");
                var bot = new Bot(entry.getUUID("Id"), entry.getUUID("Owner"), entry.getString("Name"), path, legacy);
                bot.online = entry.getBoolean("Online");
                bot.free = entry.getBoolean("Free");
                var history = entry.getList("History", Tag.TAG_STRING);
                for (int j = 0; j < Math.min(HISTORY_CAP, history.size()); j++) bot.history.addLast(history.getString(j));
                roster.bots.put(bot.id, bot);
            }
            return roster;
        }

        @Override
        public CompoundTag save(CompoundTag nbt) {
            var entries = new ListTag();
            for (Bot bot : bots.values()) {
                var entry = new CompoundTag();
                entry.putUUID("Id", bot.id);
                entry.putUUID("Owner", bot.owner);
                entry.putString("Name", bot.name);
                entry.putString("Path", bot.path);
                if (bot.legacy) entry.putString("Role", switch (bot.path) { case "archer" -> "ARCHER"; case "rogue" -> "SKIRMISHER"; default -> "GUARD"; });
                entry.putBoolean("PlayerBacked", !bot.legacy);
                entry.putBoolean("Online", bot.online);
                entry.putBoolean("Free", bot.free);
                var history = new ListTag();
                bot.history.forEach(line -> history.add(StringTag.valueOf(line)));
                entry.put("History", history);
                entries.add(entry);
            }
            nbt.put("Bots", entries);
            return nbt;
        }
    }

    private static boolean validName(String name) {
        return name.matches("[A-Za-z0-9_]{3,16}");
    }

    static List<CompanionPackets.Entry> entries(ServerPlayer viewer) {
        return Roster.get(viewer.serverLevel()).bots.values().stream()
                .filter(entry -> entry.owner.equals(viewer.getUUID()) || live(viewer.serverLevel(), entry.id) != null)
                .sorted(Comparator.comparing((Bot entry) -> !entry.owner.equals(viewer.getUUID())).thenComparing(entry -> entry.name))
                .map(entry -> new CompanionPackets.Entry(entry.id, entry.name, entry.path, entry.owner.equals(viewer.getUUID()),
                        live(viewer.serverLevel(), entry.id) != null, entry.free)).toList();
    }

    static CompanionPackets.Detail detail(ServerPlayer viewer, UUID id) {
        var entry = Roster.get(viewer.serverLevel()).bots.get(id);
        if (entry == null) return CompanionPackets.Detail.EMPTY;
        CompanionPlayer bot = live(viewer.serverLevel(), id);
        if (bot == null && !viewer.getUUID().equals(entry.owner)) return CompanionPackets.Detail.EMPTY;
        if (bot == null) return new CompanionPackets.Detail(id, entry.name + (entry.legacy ? " / Available for migration" : " / Offline"),
                List.of(), List.of(), List.copyOf(entry.history), List.of(), null);
        var items = new ArrayList<ItemStack>(41);
        for (int i = 0; i < 41; i++) items.add(bot.getInventory().getItem(i).copy());
        var progression = ClassProgressionServer.progressionView(bot);
        var tree = SkillTreeServer.readState(bot);
        var skills = new ArrayList<String>();
        String task = CompanionActions.memory(bot).getString("Task");
        if (!task.isBlank()) skills.add(abbreviate("Current task / " + task, 256));
        String budget = CompanionBudget.summary(bot);
        if (!budget.isEmpty()) skills.add(abbreviate(budget, 256));
        var attributes = net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE;
        skills.add(String.format(java.util.Locale.ROOT, "HP %.1f/%.1f / Attack %.1f / Armor %d / XP Lv.%d",
                bot.getHealth(), bot.getMaxHealth(), bot.getAttributeValue(attributes), bot.getArmorValue(), bot.experienceLevel));
        skills.add("Tree level " + tree.level + " / XP " + tree.xp + "/" + tree.xpToNext + " / Points " + tree.points);
        if (!progression.chosenSummary().isBlank()) skills.add(abbreviate(progression.chosenSummary(), 256));
        String status = entry.name + " / " + summary(bot) + " / " + (entry.free ? "Free" : "Follow");
        return new CompanionPackets.Detail(id, abbreviate(status, 256), List.copyOf(items), List.copyOf(skills), List.copyOf(entry.history),
                com.rabpitz.classskilltree.server.CombatAbilities.companionSkills(bot), tree);
    }

    static String mode(ServerPlayer owner, UUID id) {
        var roster = Roster.get(owner.serverLevel());
        var entry = roster.bots.get(id);
        if (entry == null || !entry.owner.equals(owner.getUUID())) return "Only the owner can change this mode.";
        entry.free = !entry.free;
        var bot = live(owner.serverLevel(), id);
        if (bot != null) {
            bot.stopWalking();
            CompanionActions.memory(bot).remove("SupplyWalkUntil");
            log(bot, entry, entry.free ? "Switched to Free" : "Switched to Follow");
        }
        roster.setDirty();
        return entry.name + " / " + (entry.free ? "Free" : "Follow");
    }

    static String requestItem(ServerPlayer owner, UUID id, int slot, ItemStack shown) {
        var entry = Roster.get(owner.serverLevel()).bots.get(id);
        if (entry == null || !entry.owner.equals(owner.getUUID())) return "Only the owner can request items.";
        var bot = live(owner.serverLevel(), id);
        if (bot == null || bot.serverLevel() != owner.serverLevel() || !bot.isAlive()) return "Companion unavailable.";
        if (slot < 0 || slot >= 41 || shown.isEmpty() || !ItemStack.matches(shown, bot.getInventory().getItem(slot))) return "That slot changed. Try the refreshed inventory.";
        var memory = CompanionActions.memory(bot);
        var delivery = new CompoundTag();
        delivery.putInt("Slot", slot);
        delivery.put("Stack", shown.save(new CompoundTag()));
        delivery.putLong("Expires", owner.serverLevel().getGameTime() + 20 * 90);
        memory.put("Delivery", delivery);
        log(bot, entry, "Owner requested " + shown.getHoverName().getString());
        return entry.name + " will bring " + shown.getHoverName().getString() + " when safe.";
    }

    static String act(ServerPlayer admin, String action) {
        ServerLevel level = admin.serverLevel();
        if (action.equals("companion_refresh")) return "Companion roster refreshed.";
        if (action.startsWith("companion_add:")) return add(admin, action.substring("companion_add:".length()).strip(), "random");
        String[] parts = action.split("_", 4);
        if (parts.length < 3) return "Unknown companion action.";
        Bot entry;
        try {
            entry = Roster.get(level).bots.get(UUID.fromString(parts[2]));
        } catch (IllegalArgumentException failure) {
            return "Invalid companion ID.";
        }
        if (entry == null || !entry.owner.equals(admin.getUUID())) return "Companion unavailable.";
        CompanionPlayer bot = live(level, entry.id);
        if (parts[1].equals("toggle")) {
            if (bot == null) return deploy(level, entry);
            park(bot, entry, false, "Left the game");
            return entry.name + " left the game. Progress saved.";
        }
        if (parts[1].equals("forget")) {
            if (bot != null) park(bot, entry, false, "Removed from companion roster");
            var roster = Roster.get(level);
            roster.bots.remove(entry.id);
            roster.setDirty();
            if (entry.legacy && level.getEntity(entry.id) instanceof AbstractRecruitEntity recruit) recruit.discard();
            return entry.name + " removed from the roster.";
        }
        return "Unknown companion action.";
    }

    static String add(ServerPlayer admin, String name, String requestedClass) {
        ServerLevel level = admin.serverLevel();
        var roster = Roster.get(level);
        if (!validName(name)) return "Use a name of 3-16 letters, numbers, or underscores.";
        if (nameTaken(level, name) || roster.bots.values().stream().anyMatch(entry -> entry.name.equalsIgnoreCase(name)))
            return "That name is already in use. Deploy a saved companion from the roster.";
        String path = requestedClass;
        if (path.equals("random")) path = PATHS[admin.getRandom().nextInt(PATHS.length)];
        if (!java.util.Arrays.asList(PATHS).contains(path)) return "Choose a valid main class.";
        if (roster.bots.values().stream().filter(bot -> bot.owner.equals(admin.getUUID())).count() >= 4) return "Four saved slots per owner.";
        var entry = new Bot(UUID.randomUUID(), admin.getUUID(), name, path, false);
        roster.bots.put(entry.id, entry);
        String result = deploy(level, entry);
        if (!entry.online) roster.bots.remove(entry.id);
        roster.setDirty();
        return result;
    }

    private static boolean nameTaken(ServerLevel level, String name) {
        return level.getServer().getPlayerList().getPlayerByName(name) != null;
    }

    private static CompanionPlayer live(ServerLevel level, UUID id) {
        return level.getServer().getPlayerList().getPlayer(id) instanceof CompanionPlayer player ? player : null;
    }

    static String deploy(ServerLevel level, Bot entry) {
        var server = level.getServer();
        var players = server.getPlayerList();
        if (nameTaken(level, entry.name)) return "A player is already using that name.";
        if (players.getPlayers().stream().filter(CompanionPlayer.class::isInstance).count() >= ONLINE_CAP) return "Four companions are already online.";
        if (server.isDedicatedServer() && players.getPlayerCount() >= players.getMaxPlayers()) return "The server is full.";
        BlockPos origin = null;
        for (Entity entity : level.getAllEntities()) {
            if (entity.getTags().contains("PVEAllianceSpot")) { origin = entity.blockPosition(); break; }
        }
        if (origin == null) return "Alliance Spot is missing or its chunk is unloaded. Load or set the marker first.";
        Vec3 spawn = findSpawn(level, origin);
        if (spawn == null) return "No safe floor near Alliance Spot.";
        Entity legacy = entry.legacy ? level.getEntity(entry.id) : null;
        if (entry.legacy && !(legacy instanceof AbstractRecruitEntity)) return "Load the old companion's chunk before migrating its inventory.";
        boolean wasOnline = entry.online;
        var player = new CompanionPlayer(level, new GameProfile(entry.id, entry.name));
        player.moveTo(spawn.x, spawn.y, spawn.z, 0, 0);
        player.addTag(PLAYER_TAG);
        try {
            // Let vanilla own game registration, player data, joins, TAB entries and entity tracking.
            if (legacy != null) legacy.discard();
            players.placeNewPlayer(player.localConnection, player);
            if (level.getEntity(entry.id) != player && player.serverLevel().getEntity(entry.id) != player)
                throw new IllegalStateException("Companion never entered entity tracking");
            player.teleportTo(level, spawn.x, spawn.y, spawn.z, 0, 0);
            player.setRespawnPosition(level.dimension(), BlockPos.containing(spawn), 0, true, false);
            player.addTag(PLAYER_TAG);
            RecruitRoster.syncCompanion(player);
            player.setGameMode(GameType.SURVIVAL);
            if (!player.isAlive()) player.setHealth(player.getMaxHealth());
            var board = level.getScoreboard();
            var defender = board.getPlayerTeam("Defender");
            if (defender == null) defender = board.addPlayerTeam("Defender");
            board.addPlayerToTeam(player.getScoreboardName(), defender);
            if (legacy instanceof AbstractRecruitEntity recruit) {
                for (int i = 0; i < recruit.getInventory().getContainerSize(); i++) give(player, recruit.getInventory().getItem(i).copy());
                entry.legacy = false;
            }
            if (!player.getPersistentData().getBoolean("SEC_CompanionStarter")) {
                give(player, new ItemStack(Items.BREAD, 8));
                if (entry.path.equals("archer")) {
                    give(player, new ItemStack(Items.BOW));
                    give(player, new ItemStack(Items.ARROW, 24));
                } else give(player, new ItemStack(Items.STONE_SWORD));
                player.getPersistentData().putBoolean("SEC_CompanionStarter", true);
            }
            entry.online = true;
            log(player, entry, "Joined at Alliance Spot");
            return entry.name + " joined the game at Alliance Spot.";
        } catch (RuntimeException | LinkageError failure) {
            LOGGER.error("Could not deploy companion {}", entry.name, failure);
            if (players.getPlayer(entry.id) == player) players.remove(player);
            player.localConnection.release();
            if (legacy instanceof AbstractRecruitEntity recruit) {
                recruit.revive();
                level.addFreshEntity(recruit);
            }
            entry.online = wasOnline;
            return "Companion could not join. See the server log.";
        }
    }

    private static Vec3 findSpawn(ServerLevel level, BlockPos origin) {
        for (BlockPos pos : BlockPos.withinManhattan(origin, 5, 2, 5)) {
            if (!level.hasChunkAt(pos) || !level.getFluidState(pos).isEmpty()) continue;
            var floor = level.getBlockState(pos.below());
            if (!floor.isFaceSturdy(level, pos.below(), Direction.UP)) continue;
            Vec3 bottom = Vec3.atBottomCenterOf(pos);
            if (level.noCollision(EntityType.PLAYER.getDimensions().makeBoundingBox(bottom))) return bottom;
        }
        return null;
    }

    private static void park(CompanionPlayer player, Bot entry, boolean preserveOnline, String reason) {
        player.stopWalking();
        player.stopUsingItem();
        if (!preserveOnline) entry.online = false;
        log(player, entry, reason);
        try {
            player.connection.onDisconnect(Component.literal(reason));
        } finally {
            player.localConnection.release();
        }
    }

    private static String summary(CompanionPlayer bot) {
        var state = ClassProgressionServer.progressionView(bot);
        String title = state.path().isBlank() ? "Choosing " + bot.getName().getString() + "'s class"
                : SubclassCatalog.activeTitle(state.path(), state.base(), state.specialty(), state.affinity());
        String rank = state.highestClaimed() < 0 ? "Unranked" : "Rank " + SubclassCatalog.TIERS.get(state.highestClaimed());
        return title + " / " + rank + " / " + (CompanionActions.incapacitated(bot) ? "Downed" : Math.round(bot.getHealth()) + " HP");
    }

    static void give(ServerPlayer player, ItemStack stack) {
        if (!stack.isEmpty() && !player.getInventory().add(stack) && !stack.isEmpty()) player.drop(stack, false);
    }

    private static String abbreviate(String text, int length) {
        return text.length() <= length ? text : text.substring(0, length - 3) + "...";
    }

    static void log(CompanionPlayer player, Bot entry, String event) {
        entry.history.addFirst("Day " + (player.serverLevel().getDayTime() / 24000 + 1) + " / " + abbreviate(event, 200));
        while (entry.history.size() > HISTORY_CAP) entry.history.removeLast();
        Roster.get(player.serverLevel()).setDirty();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer real) || real instanceof CompanionPlayer) return;
        var level = real.getServer().overworld();
        var roster = Roster.get(level);
        for (Bot entry : roster.bots.values()) {
            var bot = live(level, entry.id);
            if (bot != null && entry.name.equalsIgnoreCase(real.getGameProfile().getName())) park(bot, entry, false, "Name now used by a joining player");
        }
        level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
            if (roster.stopping || real.hasDisconnected()) return;
            for (Bot entry : roster.bots.values()) {
                if (entry.online && entry.owner.equals(real.getUUID()) && live(level, entry.id) == null && real.serverLevel() == level) deploy(level, entry);
            }
        }));
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer real) || real instanceof CompanionPlayer) return;
        var level = real.getServer().overworld();
        var roster = Roster.get(level);
        if (roster.stopping) return;
        var owner = real.getUUID();
        level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
            if (roster.stopping || level.getServer().getPlayerList().getPlayer(owner) != null) return;
            for (Bot entry : roster.bots.values()) {
                if (!entry.owner.equals(owner)) continue;
                var bot = live(level, entry.id);
                if (bot != null) park(bot, entry, true, "Owner disconnected");
            }
        }));
    }

    @SubscribeEvent
    public static void stop(ServerStoppingEvent event) {
        var level = event.getServer().overworld();
        if (level == null) return;
        var roster = Roster.get(level);
        roster.stopping = true;
        for (Bot entry : roster.bots.values()) {
            var bot = live(level, entry.id);
            if (bot != null) park(bot, entry, true, "Server stopping");
        }
    }

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.getEntity().getTags().contains(LEGACY_TAG)) return;
        var entry = Roster.get(level).bots.get(event.getEntity().getUUID());
        if (entry == null || !entry.legacy) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof CompanionPlayer bot) {
            var entry = Roster.get(level).bots.get(bot.getUUID());
            if (entry != null) {
                CompanionActions.memory(bot).putLong("DeathTick", level.getGameTime());
                log(bot, entry, "Died: " + event.getSource().getMsgId());
            }
        } else if (event.getSource().getEntity() instanceof CompanionPlayer bot && event.getEntity().getTags().contains("PVEEnemy")) {
            var entry = Roster.get(level).bots.get(bot.getUUID());
            if (entry != null) CompanionActions.defeated(bot, entry, event.getEntity());
        }
    }

    @SubscribeEvent
    public static void friendlyFire(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof CompanionPlayer && event.getEntity().level() instanceof ServerLevel
                && !event.getEntity().getTags().contains("PVEEnemy")) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void projectile(ProjectileImpactEvent event) {
        if (event.getProjectile().getOwner() instanceof CompanionPlayer && event.getProjectile().level() instanceof ServerLevel
                && event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit
                && !hit.getEntity().getTags().contains("PVEEnemy")) event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 5 != 0) return;
        var level = event.getServer().overworld();
        var roster = Roster.get(level);
        for (Bot entry : roster.bots.values()) {
            var bot = live(level, entry.id);
            if (bot == null) continue;
            if (!bot.localConnection.isConnected()) {
                park(bot, entry, false, "Disconnected");
                continue;
            }
            if (!bot.isAlive() && bot.serverLevel().getGameTime() - CompanionActions.memory(bot).getLong("DeathTick") >= 40) {
                park(bot, entry, false, "Left after death");
                continue;
            }
            var owner = event.getServer().getPlayerList().getPlayer(entry.owner);
            CompanionActions.think(bot, entry, owner);
        }
    }
}
