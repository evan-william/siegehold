package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.ClassSkillTree;
import com.rabpitz.classskilltree.network.RecruitLookPacket;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import virtuoel.pehkui.api.ScaleTypes;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ClassSkillTree.MOD_ID)
public final class RecruitRoster {
    private static final String SKIN = "PVERecruitRosterSkin";
    private static final String GROUP = "PVERecruitRosterGroup";
    private static final String HEIGHT = "PVERecruitHeightCm";
    private static final String FEMALE = "PVEVoiceFemale";
    private static final String MALE = "PVEVoiceMale";
    private static final Set<String> SPECIAL = Set.of("PVERaidCaptain", "PVERaidDragonTank", "PVEWarbrandSiegeEngineer",
            "PVEDynastyEmperor", "PVERaidBard", "PVEHexboundWardProtector", "PVEPirateCannonCrew",
            "PVEDynastyHwachaCrew", "PVEPirateElite", "PVEElite", "PVESpecialUnit");
    private static final Map<String, List<String>> SKINS = loadSkins();
    private static final List<String> COMPANION_SKINS = SKINS.entrySet().stream()
            .filter(group -> !group.getKey().startsWith("defender") && group.getKey().endsWith("/normal"))
            .flatMap(group -> group.getValue().stream()).filter(path -> net.minecraft.resources.ResourceLocation.tryParse(
                    "classskilltree:textures/recruit_roster/" + path + ".png") != null).sorted().toList();

    private RecruitRoster() {}

    public static void syncCompanion(ServerPlayer player) {
        if (COMPANION_SKINS.isEmpty()) return;
        int index = Math.floorMod(player.getUUID().hashCode(), COMPANION_SKINS.size());
        player.getPersistentData().putString(SKIN, COMPANION_SKINS.get(index));
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), packet(player));
    }

    private static Map<String, List<String>> loadSkins() {
        try (var stream = RecruitRoster.class.getResourceAsStream("/assets/classskilltree/recruit_roster.txt")) {
            if (stream == null) throw new IllegalStateException("Recruit roster is missing");
            try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                Map<String, List<String>> result = new HashMap<>();
                reader.lines().forEach(line -> {
                    var parts = line.split("=", 2);
                    result.put(parts[0], List.of(parts[1].split(",")));
                });
                return Map.copyOf(result);
            }
        } catch (java.io.IOException failure) {
            throw new java.io.UncheckedIOException(failure);
        }
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof AbstractRecruitEntity unit)
            assign(level, unit);
    }

    @SubscribeEvent
    public static void tick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof AbstractRecruitEntity unit) || !(unit.level() instanceof ServerLevel level)
                || (level.getGameTime() + unit.getId()) % 40 != 0 || !assign(level, unit)) return;
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> unit), packet(unit));
    }

    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer viewer)) return;
        var target = event.getTarget();
        if (target instanceof AbstractRecruitEntity unit && assign(viewer.serverLevel(), unit))
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> unit), packet(unit));
        if (target.getPersistentData().contains(SKIN))
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), packet(target));
    }

    @SubscribeEvent
    public static void untrack(PlayerEvent.StopTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget().getPersistentData().contains(SKIN)) {
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), new RecruitLookPacket(event.getTarget().getUUID(), ""));
        }
    }

    private static RecruitLookPacket packet(net.minecraft.world.entity.Entity unit) {
        return new RecruitLookPacket(unit.getUUID(), unit.getPersistentData().getString(SKIN));
    }

    private static boolean assign(ServerLevel level, AbstractRecruitEntity unit) {
        var tags = unit.getTags();
        var data = unit.getPersistentData();
        boolean enemy = tags.contains("PVEEnemy") && (tags.contains("PVERecruitEnemy")
                || isCommander(tags));
        boolean ally = tags.contains("SECAllianceAid") || tags.contains("SECAllianceCommander");
        boolean defender = tags.contains("PVEDefender") || unit.getTeam() != null && unit.getTeam().getName().equals("Defender");
        if (!enemy && !ally && !defender) return false;
        boolean king = tags.contains("PVEKing");
        if (defender && !enemy && !ally && !king && !data.contains(HEIGHT) && ModList.get().isLoaded("pehkui")) {
            int height = 150 + Math.floorMod(Long.hashCode(unit.getUUID().getMostSignificantBits()), 61);
            var scale = ScaleTypes.BASE.getScaleData(unit);
            scale.setScaleTickDelay(0);
            scale.setScale(height / 180F);
            scale.setTargetScale(height / 180F);
            unit.refreshDimensions();
            data.putInt(HEIGHT, height);
        }
        UUID id = unit.getUUID();
        boolean companion = tags.contains("PVECompanionBot");
        String faction = companion ? switch (Math.floorMod(id.hashCode(), 5)) {
            case 0 -> "general";
            case 1 -> "dynasty";
            case 2 -> "pirate";
            case 3 -> "hexbound";
            default -> "dragon";
        } : enemy || ally ? faction(level, unit) : "defender";
        boolean commander = !faction.equals("defender") && isCommander(tags);
        boolean special = !commander && (tags.stream().anyMatch(SPECIAL::contains)
                || data.contains("PVERaidSpecialKind") || tags.stream().anyMatch(t ->
                        t.startsWith("PVE") && (t.endsWith("Captain") || t.contains("Juggernaut") || t.endsWith("Champion"))));
        boolean female = tags.contains(FEMALE) || !tags.contains(MALE) && (id.hashCode() & 1) == 0;
        if (commander) female = faction.equals("dynasty");
        String role = commander ? "commander" : special ? "special" : "normal";
        String gender = female ? "female" : "male";
        String group = king ? "king" : faction.equals("defender") ? faction : faction + "/" + gender + "/" + role;
        if (group.equals(data.getString(GROUP))) return false;
        List<String> candidates = SKINS.get(group);
        if (candidates == null) return false;
        if (companion) candidates = candidates.stream().filter(path -> net.minecraft.resources.ResourceLocation.tryParse(
                "classskilltree:textures/recruit_roster/" + path + ".png") != null).toList();
        if (candidates.isEmpty()) return false;
        data.putString(GROUP, group);
        data.putString(SKIN, candidates.get(Math.floorMod(Long.hashCode(id.getLeastSignificantBits()), candidates.size())));
        if (!faction.equals("defender")) {
            unit.removeTag(female ? MALE : FEMALE);
            unit.addTag(female ? FEMALE : MALE);
        }
        return true;
    }

    private static boolean isCommander(Set<String> tags) {
        return tags.contains("SECAllianceCommander") || tags.contains("PVEWarbrandCommander")
                || tags.contains("PVEDynastyCommander") || tags.contains("PVEPirateCaptain")
                || tags.contains("PVEDragonMarshal") || tags.contains("PVEHexboundArchon");
    }

    private static String faction(ServerLevel level, AbstractRecruitEntity unit) {
        var data = unit.getPersistentData();
        for (String key : List.of("SECAllianceFaction", "SEC_CivilFaction", "PVERaidOriginFaction")) {
            String faction = faction(data.getInt(key));
            if (faction != null) return faction;
        }
        for (String tag : unit.getTags()) {
            if (tag.startsWith("PVEDynasty") || tag.startsWith("PVEJapanese")) return "dynasty";
            if (tag.startsWith("PVEPirate")) return "pirate";
            if (tag.startsWith("PVEDragon") || tag.equals("PVERaidDragonTank")) return "dragon";
            if (tag.startsWith("PVEHexbound")) return "hexbound";
            if (tag.startsWith("PVEWarbrand") || tag.startsWith("PVEGeneral")) return "general";
        }
        var scoreboard = level.getScoreboard();
        var objective = scoreboard.getObjective("PVE");
        String current = objective != null && scoreboard.hasPlayerScore("#RecruitRaidFaction", objective)
                ? faction(scoreboard.getOrCreatePlayerScore("#RecruitRaidFaction", objective).getScore()) : null;
        return current == null ? "general" : current;
    }

    private static String faction(int id) {
        return switch (id) {
            case 1 -> "general";
            case 2 -> "dynasty";
            case 4 -> "pirate";
            case 5 -> "hexbound";
            case 6 -> "dragon";
            default -> null;
        };
    }
}
