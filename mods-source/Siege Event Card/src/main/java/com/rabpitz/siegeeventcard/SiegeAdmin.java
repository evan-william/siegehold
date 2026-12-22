package com.rabpitz.siegeeventcard;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.network.PacketDistributor;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.BiFunction;

final class SiegeAdmin {
    static final int LOCKED = 0, OPEN = 1;
    static final int PASSWORD_ROUNDS = 120_000;
    private static final Map<ServerPlayer, Session> SESSIONS = new WeakHashMap<>();
    private static final Map<String, Action> ACTIONS = new LinkedHashMap<>();
    private static final Map<Integer, String> EVENTS = loadEvents();

    record Button(String id, String tab, String title, String hint, boolean number) {}
    private record Action(Button button, BiFunction<ServerPlayer, Integer, String> perform) {}
    private record Credential(UUID owner, byte[] salt, byte[] hash) {}
    private static final class Session {
        Credential credential;
        long nextAttempt;
        long nextAction;
        long nextSave;
        long expires;
    }

    static {
        action("save", "Run", "Save world now", "Writes scoreboard, player data and active card state.", false,
                (p, n) -> p.getServer().saveEverything(true, false, true) ? "World saved." : "Save did not complete.");
        function("pause", "Run", "Pause siege", "pve/admin/pause");
        function("resume", "Run", "Resume siege", "pve/admin/resume");
        action("next_wave", "Run", "Set next wave", "Pause first. Valid range is 1-100.", true, (p, n) -> {
            if (n < 1 || n > 100) return "Enter a wave number from 1 to 100.";
            ServerLevel level = p.serverLevel();
            if (CardServer.score(level, "#Active", "PVE") == 1
                    || CardServer.score(level, "#SpawnQueueActive", "PVE") != 0
                    || CardSavedData.get(level).draftActive) return "Pause after the current spawn queue and card vote finish.";
            CardServer.setScore(level, "#Wave", "PVE", n - 1);
            CardServer.setScore(level, "#NextWave", "PVE", 20);
            CardServer.setScore(level, "#WaveRewarded", "PVE", 1);
            return "Next wave set to " + n + ". Resume to continue.";
        });
        for (String mode : List.of("survival", "creative", "adventure", "spectator"))
            action("mode_" + mode, "Tools", pretty(mode), "Changes your own game mode.", false,
                    (p, n) -> { p.setGameMode(GameType.byName(mode)); return "Game mode: " + mode; });
        function("tools", "Tools", "Get all setup tools", "get_all_tools");
        for (String marker : List.of("enemy_spawn_a","enemy_spawn_b","enemy_spawn_c","enemy_spawn_d",
                "enemy_spawn_a_indoor","enemy_spawn_b_indoor","enemy_spawn_c_indoor","enemy_spawn_d_indoor",
                "defender_spawn","gate","side_gate","king","alliance_spot","side_extra_spawn","flanker_extra_spawn",
                "auto_sell_loot","path_a","path_b","path_c"))
            function("marker_" + marker, "Markers", "Set " + pretty(marker), "pve/markers/set_" + marker);
        for (int tier = 1; tier <= 5; tier++) {
            int value = tier;
            action("difficulty_" + tier, "Run", List.of("Easy", "Normal", "Hard", "Insane", "Professional").get(tier - 1),
                    "Sets siege and Minecraft difficulty.", false, (p, n) -> {
                        CardServer.setScore(p.serverLevel(), "#Difficulty", "PVE", value);
                        CardServer.setScore(p.serverLevel(), "Difficulty", "PVE", value);
                        run(p, "difficulty " + (value == 1 ? "easy" : value == 2 ? "normal" : "hard"));
                        return "Difficulty updated.";
                    });
        }
        for (String rarity : List.of("common","uncommon","rare","epic","mythic","infernal")) {
            command("normal_" + rarity, "Cards", "Next normal / " + pretty(rarity), "siegeeventcard force normal " + rarity);
            command("special_" + rarity, "Cards", "Next special / " + pretty(rarity), "siegeeventcard force special " + rarity);
        }
        for (int interval = 1; interval <= 3; interval++)
            command("card_interval_" + interval, "Cards", "Draft every " + interval + " wave(s)", "siegeeventcard interval " + interval);
        for (SpecialRule rule : SpecialRule.values()) {
            if (rule == SpecialRule.NONE) continue;
            String name = rule.name().toLowerCase(Locale.ROOT);
            action("law_" + name, "Special laws", "Enable " + pretty(name), rule.description(), false,
                    (p, n) -> law(p, rule, true));
            action("clear_" + name, "Special laws", "Disable " + pretty(name), rule.description(), false,
                    (p, n) -> law(p, rule, false));
            command("draft_" + name, "Special laws", "Queue card / " + pretty(name), "siegeeventcard force card " + name);
        }
        for (String mode : List.of("normal","twin","civil_war","alliance_aid"))
            command("raid_" + mode, "Raid", "Next raid / " + pretty(mode), "siegeeventcard force raid " + mode);
        for (String faction : List.of("general","dynasty","pirate","hexbound","dragon"))
            function("faction_" + faction, "Raid", "Force next wave / " + pretty(faction), "pve/waves/recruit_raid/force/" + faction);
        action("faction_mixed", "Raid", "Force next wave / Mixed", "An alliance can change the eligible faction.", false,
                (p, n) -> score(p, "#RecruitRaidForceFaction", "PVE", 3, "Queued a mixed raid."));
        for (SiegeFaction faction : SiegeFaction.values()) {
            action("offer_" + faction.commandName(), "Diplomacy", "Offer alliance / " + faction.displayName(),
                    "Creates an alliance offer for the party.", false, (p, n) -> diplomacy(p, faction, 0, 0));
            action("ally_" + faction.commandName(), "Diplomacy", "Set alliance / " + faction.displayName(),
                    "Changes the current allied faction.", false, (p, n) -> diplomacy(p, faction, 1, 0));
            action("rep_" + faction.commandName(), "Diplomacy", "Set reputation / " + faction.displayName(),
                    "Enter a number between -1000 and 1000.", true, (p, n) -> diplomacy(p, faction, 2, n));
        }
        function("break_alliance", "Diplomacy", "Break active alliance", "test/break_active_alliance");
        function("betray_alliance", "Diplomacy", "Betray active alliance", "test/betray_active_alliance");
        command("surrender", "Diplomacy", "Test surrender", "siegeeventcard diplomacy surrender try");
        var rares = List.of("Ice Spider","Rare Wither","Ice Dragon Slayer","Fire Dragon Slayer",
                "Mutant Wither","Mutant Ender Dragon","Siege Battleram");
        for (int i = 0; i < rares.size(); i++) {
            int value = i + 1;
            action("rare_" + value, "Rare enemies", "Next wave / " + rares.get(i), "Runs the rare spawn after the wave queue.", false,
                    (p, n) -> score(p, "#AdminRare", "PVE", value, "Queued " + rares.get(value - 1) + "."));
        }
        action("rare_clear", "Rare enemies", "Clear queued rare", "Removes your override.", false,
                (p, n) -> score(p, "#AdminRare", "PVE", 0, "Rare override cleared."));
        List<String> paces = List.of("normal","fast","ultra","madness");
        int[] intervals = {18000, 12000, 6000, 3600};
        for (int i = 0; i < paces.size(); i++) {
            String pace = paces.get(i);
            int ticks = intervals[i];
            action("events_" + pace, "Events", "Random event pace / " + pretty(pace), "Changes the automatic event interval.", false,
                    (p, n) -> {
                        run(p, "function rb:pve/events/cancel_roll");
                        CardServer.setScore(p.serverLevel(), "#EventInterval", "RB_EventInterval", ticks);
                        CardServer.setScore(p.serverLevel(), "#EventEnabled", "RB_EventEnabled", 1);
                        CardServer.setScore(p.serverLevel(), "#EventTimer", "RB_Event", 0);
                        return "Event pace updated.";
                    });
        }
        function("events_on", "Events", "Enable random events", "pve/admin/events_on");
        function("events_off", "Events", "Disable random events", "pve/admin/events_off");
        action("event_clear", "Events", "Clear queued event", "Clears the named next-wave event.", false,
                (p, n) -> score(p, "#AdminNextEvent", "RB_Event", 0, "Queued event cleared."));
        EVENTS.forEach((id, title) -> {
            action("event_now_" + id, "Events now", title, "Runs the event immediately using siege spawn markers.", false,
                    (p, n) -> {
                        if (CardServer.score(p.serverLevel(), "#Active", "PVE") != 1) return "Resume the siege first.";
                        if (!hasFunction(p, "pve/admin/fire_event")) return "Updated PVE datapack is missing.";
                        CardServer.setScore(p.serverLevel(), "#AdminDispatchEvent", "RB_Event", id);
                        run(p, "function rb:pve/admin/fire_event");
                        return "Started " + title + ".";
                    });
            action("event_next_" + id, "Next event", title, "Runs when the next wave starts.", false,
                    (p, n) -> score(p, "#AdminNextEvent", "RB_Event", id, "Queued " + title + "."));
        });
    }

    private SiegeAdmin() {}

    static void handle(ServerPlayer player, AdminPackets.Request request) {
        if (player == null || player.getServer() == null) return;
        if (player instanceof CompanionPlayer) return;
        if (!player.hasPermissions(2) && !player.getServer().isSingleplayerOwner(player.getGameProfile())) return;
        Session session = SESSIONS.computeIfAbsent(player, ignored -> new Session());
        long now = System.nanoTime();
        if (request.operation() == AdminPackets.ENTER) {
            session.expires = 0;
            if (session.credential == null) session.credential = credential(player);
            if (authorized(player, session)) reply(player, LOCKED, "Enter the server's admin password.", false);
            else {
                SESSIONS.remove(player);
                if (session.credential == null) player.sendSystemMessage(
                        Component.literal("Siege Admin is not configured for this world."));
            }
            return;
        }
        if (!authorized(player, session)) {
            SESSIONS.remove(player);
            return;
        }
        if (request.operation() == AdminPackets.LEAVE) {
            session.expires = 0;
            return;
        }
        if (request.operation() == AdminPackets.UNLOCK) {
            if (session.nextAttempt != 0 && now - session.nextAttempt < 0) return;
            session.nextAttempt = now + 3_000_000_000L;
            if (!verify(session.credential, request.text())) {
                reply(player, LOCKED, "Incorrect password. Wait 3 seconds to try again.", false);
                return;
            }
            session.expires = now + 900_000_000_000L;
            reply(player, OPEN, status(player), true);
            return;
        }
        if (now - session.expires >= 0 || session.expires == 0) {
            reply(player, LOCKED, "Session expired. Enter the password again.", false);
            return;
        }
        if (request.operation() != AdminPackets.ACT || session.nextAction != 0 && now - session.nextAction < 0) return;
        Action action = ACTIONS.get(request.text());
        if (action == null) return;
        session.nextAction = now + 200_000_000L;
        if (player.serverLevel() != player.getServer().overworld()
                || player.serverLevel().getScoreboard().getObjective("PVE") == null) {
            reply(player, OPEN, "Open this panel in the Recruit PVE overworld.", false);
            return;
        }
        if (action.button().id().equals("save")) {
            if (session.nextSave != 0 && now - session.nextSave < 0) {
                reply(player, OPEN, "Wait 15 seconds between manual saves.", false);
                return;
            }
            session.nextSave = now + 15_000_000_000L;
        }
        reply(player, OPEN, action.perform().apply(player, request.number()) + "  " + status(player), false);
    }

    private static boolean authorized(ServerPlayer player, Session session) {
        return session.credential != null && session.credential.owner().equals(player.getUUID())
                && (player.hasPermissions(2) || player.getServer().isSingleplayerOwner(player.getGameProfile()));
    }

    private static Credential credential(ServerPlayer player) {
        var file = player.getServer().getWorldPath(LevelResource.ROOT).resolve("siege-admin.properties");
        if (!Files.isRegularFile(file)) return null;
        Properties props = new Properties();
        try (var stream = Files.newInputStream(file)) {
            props.load(stream);
            byte[] salt = HexFormat.of().parseHex(props.getProperty("salt", ""));
            byte[] hash = HexFormat.of().parseHex(props.getProperty("hash", ""));
            if (salt.length != 16 || hash.length != 32) return null;
            return new Credential(UUID.fromString(props.getProperty("owner", "")), salt, hash);
        } catch (java.io.IOException | IllegalArgumentException ex) {
            return null;
        }
    }

    private static boolean verify(Credential credential, String password) {
        if (password.isEmpty()) return false;
        var key = new PBEKeySpec(password.toCharArray(), credential.salt(), PASSWORD_ROUNDS, 256);
        try {
            return MessageDigest.isEqual(credential.hash(),
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(key).getEncoded());
        } catch (java.security.GeneralSecurityException ex) {
            return false;
        } finally {
            key.clearPassword();
        }
    }

    private static String law(ServerPlayer player, SpecialRule rule, boolean active) {
        CardSavedData data = CardSavedData.get(player.serverLevel());
        SpecialCardRuntime.setRule(player.serverLevel(), data, rule, active);
        CardServer.broadcastState(player.serverLevel(), data, "");
        return pretty(rule.name().toLowerCase(Locale.ROOT)) + (active ? " enabled." : " disabled.");
    }

    private static String diplomacy(ServerPlayer p, SiegeFaction faction, int type, int amount) {
        ServerLevel level = p.serverLevel();
        CardSavedData data = CardSavedData.get(level);
        if (type == 2) {
            if (amount < -1000 || amount > 1000) return "Enter reputation between -1000 and 1000.";
            data.factionReputation.put(faction.id(), amount);
            if (amount > -600) data.enragedFactions.remove(faction.id());
        } else if (type == 1) {
            data.activeAlliance = faction.id();
            data.allianceOffer = 0;
            data.enragedFactions.remove(faction.id());
            data.factionReputation.merge(faction.id(), 800, Math::max);
        } else {
            data.allianceOffer = faction.id();
            data.factionReputation.merge(faction.id(), 750, Math::max);
        }
        data.modifierVersion++;
        data.setDirty();
        CardServer.broadcastState(level, data, "");
        ReputationNetwork.broadcast(level, "");
        return "Diplomacy updated for " + faction.displayName() + ".";
    }

    private static String score(ServerPlayer p, String holder, String objective, int value, String message) {
        CardServer.setScore(p.serverLevel(), holder, objective, value);
        return message;
    }

    private static String status(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        return "Wave " + CardServer.score(level, "#Wave", "PVE")
                + (CardServer.score(level, "#Active", "PVE") == 1 ? " / Active" : " / Paused");
    }

    private static void action(String id, String tab, String title, String hint, boolean number,
                               BiFunction<ServerPlayer, Integer, String> perform) {
        ACTIONS.put(id, new Action(new Button(id, tab, title, hint, number), perform));
    }

    private static void function(String id, String tab, String title, String path) {
        action(id, tab, title, "", false, (p, n) -> hasFunction(p, path)
                ? commandResult(p, "function rb:" + path) : "Updated PVE function is missing.");
    }

    private static void command(String id, String tab, String title, String command) {
        action(id, tab, title, "", false, (p, n) -> commandResult(p, command));
    }

    private static String commandResult(ServerPlayer player, String command) {
        return run(player, command) > 0 ? "Action sent." : "Action unavailable in the current siege state.";
    }

    private static boolean hasFunction(ServerPlayer p, String path) {
        return p.getServer().getFunctions().get(new ResourceLocation("rb", path)).isPresent();
    }

    private static int run(ServerPlayer p, String command) {
        CommandSourceStack source = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
        return p.getServer().getCommands().performPrefixedCommand(source, command);
    }

    private static String pretty(String value) {
        if (value.isEmpty()) return value;
        return Character.toUpperCase(value.charAt(0)) + value.substring(1).replace('_', ' ');
    }

    private static Map<Integer, String> loadEvents() {
        var stream = SiegeAdmin.class.getResourceAsStream("/assets/siege_event_card/admin_events.json");
        if (stream == null) return Map.of();
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, new TypeToken<LinkedHashMap<Integer, String>>() {}.getType());
        } catch (java.io.IOException ex) {
            throw new java.io.UncheckedIOException(ex);
        }
    }

    static int audit(CommandSourceStack source) {
        var functions = source.getServer().getFunctions();
        for (int id = 1; id <= 325; id++) {
            String path = String.format(Locale.ROOT, "pve/events/event_%02d", id);
            if (!EVENTS.containsKey(id) || functions.get(new ResourceLocation("rb", path)).isEmpty()) {
                source.sendFailure(Component.literal("Siege admin audit failed: " + path));
                return 0;
            }
        }
        var copy = CardSavedData.load(CardSavedData.get(source.getLevel()).save(new net.minecraft.nbt.CompoundTag()));
        if (!copy.activeRulesView().equals(CardSavedData.get(source.getLevel()).activeRulesView())) {
            source.sendFailure(Component.literal("Siege admin audit failed: active laws were lost on save."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Siege admin audit passed: " + ACTIONS.size()
                + " actions, " + EVENTS.size() + " registered events, active laws serialized."), false);
        return 1;
    }

    private static void reply(ServerPlayer player, int state, String text, boolean includeActions) {
        var list = new ArrayList<Button>();
        if (includeActions) {
            ACTIONS.values().forEach(a -> list.add(a.button()));
        }
        CardNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new AdminPackets.State(state, text, list));
    }
}
