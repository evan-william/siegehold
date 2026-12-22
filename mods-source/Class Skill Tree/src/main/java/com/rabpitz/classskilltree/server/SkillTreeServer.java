package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.SpecializationData;
import com.rabpitz.classskilltree.data.SkillNode;
import com.rabpitz.classskilltree.data.SkillPassive;
import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import com.rabpitz.classskilltree.data.SkillTreeState;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import com.rabpitz.classskilltree.network.SyncSkillTreePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class SkillTreeServer {
    private static final String TAG = "ClassSkillTree";
    private static final String PROGRESSION_TAG = "ClassProgression";
    private static final String PATH_KEY = "path";
    private static final String LEVEL_KEY = "level";
    private static final String XP_KEY = "xp";
    private static final String POINTS_KEY = "points";
    private static final String UNLOCKED_KEY = "unlocked";
    private static final String EQUIPPED_KEY = "equippedPassives";
    private static final String SECRET_KEY = "secretTechniques";
    private static final List<String> TIERS = List.of("D", "C", "B", "A", "S", "SS");

    private SkillTreeServer() {}

    public static void requestSync(ServerPlayer player) {
        if (player instanceof net.minecraftforge.common.util.FakePlayer) return;
        ensureProgressionPath(player);
        CombatAbilities.equipmentChanged(player, equippedPassives(data(player)));
        String path = path(player);
        if (path.isBlank()) {
            SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncSkillTreePacket(new SkillTreeState("", 1, 0, xpToNext(1), 0, Set.of(), List.of())));
            return;
        }
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncSkillTreePacket(readState(player)));
    }

    public static void syncPath(ServerPlayer player, String path) {
        applyPath(player, path, true);
        requestSync(player);
    }

    public static void reset(ServerPlayer player) {
        player.getPersistentData().remove(TAG);
        requestSync(player);
    }

    public static void addXp(ServerPlayer player, int amount) {
        ensureProgressionPath(player);
        String path = path(player);
        if (path.isBlank()) return;
        CompoundTag data = data(player);
        int level = Math.max(1, data.getInt(LEVEL_KEY));
        int xp = data.getInt(XP_KEY) + Math.max(0, amount);
        int points = data.getInt(POINTS_KEY);
        boolean gained = false;
        while (xp >= xpToNext(level)) {
            xp -= xpToNext(level);
            level++;
            points++;
            gained = true;
        }
        data.putInt(LEVEL_KEY, level);
        data.putInt(XP_KEY, xp);
        data.putInt(POINTS_KEY, points);
        player.getPersistentData().put(TAG, data);
        if (gained) {
            player.displayClientMessage(Component.literal("Skill point gained. Press K when you want to spend it.").withStyle(ChatFormatting.AQUA), true);
            player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.75F, 1.15F);
        }
    }

    public static void addLevels(ServerPlayer player, int amount) {
        ensureProgressionPath(player);
        String path = path(player);
        if (path.isBlank()) {
            deny(player, "Choose a class progression first.");
            return;
        }

        int levels = Math.max(1, amount);
        CompoundTag data = data(player);
        data.putInt(LEVEL_KEY, Math.max(1, data.getInt(LEVEL_KEY)) + levels);
        data.putInt(POINTS_KEY, data.getInt(POINTS_KEY) + levels);
        ensureRootUnlock(data, path);
        player.getPersistentData().put(TAG, data);
        player.displayClientMessage(Component.literal("Skill tree level +" + levels + ".").withStyle(ChatFormatting.GREEN), false);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.15F);
        requestSync(player);
    }

    public static void addPoints(ServerPlayer player, int amount) {
        ensureProgressionPath(player);
        String path = path(player);
        if (path.isBlank()) {
            deny(player, "Choose a class progression first.");
            return;
        }

        int points = Math.max(1, amount);
        CompoundTag data = data(player);
        data.putInt(POINTS_KEY, data.getInt(POINTS_KEY) + points);
        ensureRootUnlock(data, path);
        player.getPersistentData().put(TAG, data);
        player.displayClientMessage(Component.literal("Skill points +" + points + ".").withStyle(ChatFormatting.GREEN), false);
        player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.25F);
        requestSync(player);
    }

    public static void unlock(ServerPlayer player, String nodeId) {
        SkillNode node = SkillTreeDefinitions.node(nodeId).orElse(null);
        if (node == null) return;
        ensureProgressionPath(player);
        CompoundTag data = data(player);
        String path = cleanPath(data.getString(PATH_KEY));
        if (!node.path().equals(path)) return;
        if ("creature".equals(path) && CreatureCombat.form(player).isEmpty()) return;
        Set<String> unlocked = unlocked(data);
        if (unlocked.contains(nodeId)) return;
        if (SkillTreeDefinitions.isSecretPassiveNode(nodeId) && !secretTechniques(data).contains(nodeId)) {
            deny(player, "Secret technique not obtained.");
            return;
        }
        if (!unlocked.containsAll(node.parents())) {
            deny(player, "Unlock the connected nodes first.");
            return;
        }
        int points = data.getInt(POINTS_KEY);
        if (points < node.cost()) {
            deny(player, "Not enough skill points.");
            return;
        }
        points -= node.cost();
        unlocked.add(nodeId);
        data.putInt(POINTS_KEY, points);
        writeUnlocked(data, unlocked);
        player.getPersistentData().put(TAG, data);
        boolean major = SkillTreeDefinitions.isPassiveNode(nodeId) || nodeId.contains("_keystone") || node.cost() >= 5;
        player.level().playSound(null, player.blockPosition(), major ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, major ? 1.0F : 0.8F, major ? 1.0F : 1.25F);
        if (SkillTreeDefinitions.isPassiveNode(nodeId)) {
            SkillPassive passive = SkillTreeDefinitions.passive(nodeId).orElse(null);
            if (passive != null) {
                player.displayClientMessage(Component.literal("Passive unlocked: " + passive.title()).withStyle(ChatFormatting.GOLD), false);
            }
        }
        requestSync(player);
    }

    public static void togglePassive(ServerPlayer player, String passiveId) {
        SkillPassive passive = SkillTreeDefinitions.passive(passiveId).orElse(null);
        if (passive == null) return;
        ensureProgressionPath(player);
        CompoundTag data = data(player);
        String path = cleanPath(data.getString(PATH_KEY));
        if (!passive.path().equals(path)) return;
        if ("creature".equals(path) && CreatureCombat.form(player).isEmpty()) return;
        Set<String> unlocked = unlocked(data);
        if (!unlocked.contains(passiveId)) {
            deny(player, "Unlock this passive node first.");
            return;
        }
        List<String> equipped = equippedPassives(data);
        if (equipped.contains(passiveId)) {
            if ("warrior_aldous_passive".equals(passiveId)) {
                deny(player, "Aldous is a special skill and cannot be deactivated.");
                return;
            }
            equipped.remove(passiveId);
            player.displayClientMessage(Component.literal("Unequipped passive: " + passive.title()).withStyle(ChatFormatting.GRAY), true);
        } else {
            if (equipped.size() >= ("creature".equals(path) ? 2 : 3)) {
                deny(player, "Creature".equalsIgnoreCase(path) ? "Only two Creature skills can be equipped." : "Only three passives can be active at once.");
                return;
            }
            if (conflictsWithEquipped(passiveId, equipped)) {
                deny(player, "This passive conflicts with one you already equipped. Unequip the other one first.");
                return;
            }
            equipped.add(passiveId);
            player.displayClientMessage(Component.literal("Equipped passive: " + passive.title()).withStyle(ChatFormatting.GREEN), true);
        }
        writeEquipped(data, equipped);
        player.getPersistentData().put(TAG, data);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.75F, 1.35F);
        requestSync(player);
    }

    public static boolean hasEquippedPassive(ServerPlayer player, String passiveId) {
        ensureProgressionPath(player);
        return equippedPassives(data(player)).contains(passiveId);
    }

    static boolean hasCreatureNode(ServerPlayer player, String node) {
        var list=data(player).getList(UNLOCKED_KEY, net.minecraft.nbt.Tag.TAG_STRING);
        for(int i=0;i<list.size();i++) if(node.equals(list.getString(i))) return true;
        return false;
    }

    public static boolean unlockSecretTechnique(ServerPlayer player, String passiveId, String techniqueTitle) {
        SkillPassive passive = SkillTreeDefinitions.passive(passiveId).orElse(null);
        if (passive == null) return false;
        ensureProgressionPath(player);
        CompoundTag data = data(player);
        String path = cleanPath(data.getString(PATH_KEY));
        if (!passive.path().equals(path)) return false;
        Set<String> secrets = secretTechniques(data);
        if (!secrets.add(passiveId)) return false;
        writeSecrets(data, secrets);
        player.getPersistentData().put(TAG, data);
        Component message = Component.literal(player.getName().getString() + " has Obtained Secret Technique: " + techniqueTitle).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
        if (player.getServer() != null) {
            player.getServer().getPlayerList().broadcastSystemMessage(message, false);
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 0.85F);
        requestSync(player);
        return true;
    }

    public static List<String> equippedPassives(ServerPlayer player) {
        ensureProgressionPath(player);
        return equippedPassives(data(player));
    }

    private static boolean conflictsWithEquipped(String passiveId, List<String> equipped) {
        return ("warrior_golem_heart_passive".equals(passiveId) && equipped.contains("warrior_fire_giant_passive"))
                || ("warrior_fire_giant_passive".equals(passiveId) && equipped.contains("warrior_golem_heart_passive"))
                || ("warrior_kingdom_emperor_passive".equals(passiveId) && (equipped.contains("warrior_golem_heart_passive") || equipped.contains("warrior_fire_giant_passive")))
                || ("warrior_golem_heart_passive".equals(passiveId) && equipped.contains("warrior_kingdom_emperor_passive"))
                || ("warrior_fire_giant_passive".equals(passiveId) && equipped.contains("warrior_kingdom_emperor_passive"))
                || ("warrior_ice_field_passive".equals(passiveId) && equipped.contains("warrior_hell_passive"))
                || ("warrior_hell_passive".equals(passiveId) && equipped.contains("warrior_ice_field_passive"));
    }

    public static Map<String, Double> stats(ServerPlayer player) {
        ensureProgressionPath(player);
        CompoundTag data = data(player);
        String path = cleanPath(data.getString(PATH_KEY));
        if (path.isBlank()) return Map.of();
        Map<String, Double> stats = new LinkedHashMap<>(SkillTreeDefinitions.totalStats(path, unlocked(data)));
        tierBonus(player, path).forEach((key, value) -> stats.merge(key, value, Double::sum));
        specializationBonus(player).forEach((key, value) -> stats.merge(key, value, Double::sum));
        return stats;
    }

    public static void recalcStats(ServerPlayer player) {
        ensureProgressionPath(player);
    }

    private static Map<String, Double> specializationBonus(ServerPlayer player) {
        String id = SiegeSpecializations.specialization(player);
        int rank = id.equals("great_knight") ? SiegeSpecializations.rank(player) : SiegeSpecializations.passiveRank(player);
        if (id.equals("great_knight") && rank > 0) {
            Map<String, Double> bonuses = new LinkedHashMap<>(SpecializationData.bonuses(id, rank));
            bonuses.put("knight_discipline_max_health_percent", WarriorRework.knightHealth(player));
            return bonuses;
        }
        return SpecializationData.bonuses(id, rank);
    }

    public static SkillTreeDefinitions.StatBlock totalStats(ServerPlayer player) {
        ensureProgressionPath(player);
        CompoundTag data = data(player);
        String path = cleanPath(data.getString(PATH_KEY));
        if (path.isBlank()) return SkillTreeDefinitions.StatBlock.empty();
        return SkillTreeDefinitions.StatBlock.from(stats(player));
    }

    public static int aldousStacks(ServerPlayer player) {
        return Math.max(0, player.getPersistentData().getInt("CSTAldousStacks"));
    }

    public static SkillTreeState readState(ServerPlayer player) {
        ensureProgressionPath(player);
        CompoundTag data = data(player);
        String path = cleanPath(data.getString(PATH_KEY));
        int level = Math.max(1, data.getInt(LEVEL_KEY));
        List<String> equipped = equippedPassives(data);
        String tier = progressionTier(player);
        String specialization = SiegeSpecializations.specialization(player);
        if ("creature".equals(path) && specialization.isBlank()) specialization=CreatureCombat.form(player);
        return new SkillTreeState(path, level, data.getInt(XP_KEY), xpToNext(level), data.getInt(POINTS_KEY), unlocked(data),
                secretTechniques(data), equipped, aldousStacks(player), passiveCooldowns(player, equipped),
                tier, progressionClassId(player, tier), specialization, specializationBonus(player));
    }

    public static String path(ServerPlayer player) {
        ensureProgressionPath(player);
        return cleanPath(data(player).getString(PATH_KEY));
    }

    public static int xpToNext(int level) {
        int base = 110 + Math.max(0, level - 1) * 36;
        return Math.max(1, (base + 2) / 3);
    }

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(TAG)) root.put(TAG, new CompoundTag());
        CompoundTag data = root.getCompound(TAG);
        if (!data.contains(LEVEL_KEY)) data.putInt(LEVEL_KEY, 1);
        String clean = cleanPath(data.getString(PATH_KEY));
        if (!data.contains(UNLOCKED_KEY) && validPath(clean)) {
            ListTag unlocked = new ListTag();
            unlocked.add(StringTag.valueOf(clean + "_root"));
            data.put(UNLOCKED_KEY, unlocked);
        }
        if (!data.contains(EQUIPPED_KEY)) data.put(EQUIPPED_KEY, new ListTag());
        if (!data.contains(SECRET_KEY)) data.put(SECRET_KEY, new ListTag());
        return data;
    }

    private static void ensureProgressionPath(ServerPlayer player) {
        CompoundTag data = data(player);
        String current = cleanPath(data.getString(PATH_KEY));
        String imported = cleanPath(progressionPath(player));

        if (validPath(imported)) {
            applyPath(player, imported, !current.isBlank() && !current.equals(imported));
            return;
        }

        if (validPath(current)) {
            data.putString(PATH_KEY, current);
            ensureRootUnlock(data, current);
            player.getPersistentData().put(TAG, data);
            return;
        }

        if (!current.isBlank()) {
            data.putString(PATH_KEY, "");
            data.put(UNLOCKED_KEY, new ListTag());
            data.put(EQUIPPED_KEY, new ListTag());
            player.getPersistentData().put(TAG, data);
        }
    }

    private static String progressionPath(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        String path = progressionPathFrom(persisted);
        if (!path.isBlank()) return path;
        path = progressionPathFrom(root);
        if (!path.isBlank()) return path;
        return progressionPathFromTags(player);
    }

    private static Map<String, Double> tierBonus(ServerPlayer player, String path) {
        String tier = progressionTier(player);
        return SkillTreeDefinitions.tierBonus(path, tier, progressionClassId(player, tier));
    }

    private static String progressionTier(ServerPlayer player) {
        CompoundTag progression = progressionData(player);
        for (int i = TIERS.size() - 1; i >= 0; i--) {
            String tier = TIERS.get(i);
            if (progression.contains("chosen_" + tier)) {
                return tier;
            }
        }
        int index = Math.max(0, Math.min(TIERS.size() - 1, progression.getInt("unlockedTier")));
        return TIERS.get(index);
    }

    private static String progressionClassId(ServerPlayer player, String tier) {
        CompoundTag progression = progressionData(player);
        String cleanTier = tier == null ? progressionTier(player) : tier.toUpperCase(Locale.ROOT);
        if (progression.contains("chosen_" + cleanTier)) {
            return progression.getString("chosen_" + cleanTier);
        }
        for (int i = TIERS.size() - 1; i >= 0; i--) {
            String key = "chosen_" + TIERS.get(i);
            if (progression.contains(key)) {
                return progression.getString(key);
            }
        }
        return "";
    }

    private static CompoundTag progressionData(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.contains(PROGRESSION_TAG)) return persisted.getCompound(PROGRESSION_TAG);
        if (root.contains(PROGRESSION_TAG)) return root.getCompound(PROGRESSION_TAG);
        return new CompoundTag();
    }

    private static String progressionPathFromTags(ServerPlayer player) {
        for (String tag : player.getTags()) {
            String path = cleanPath(tag);
            if (validPath(path)) return path;
            if (path.contains("warrior")) return "warrior";
            if (path.contains("archer")) return "archer";
            if (path.contains("mage") || path.contains("wizard")) return "mage";
            if (path.contains("rogue")) return "rogue";
        }
        return "";
    }

    private static String progressionPathFrom(CompoundTag holder) {
        if (!holder.contains(PROGRESSION_TAG)) return "";
        CompoundTag progression = holder.getCompound(PROGRESSION_TAG);
        String path = progression.getString(PATH_KEY);
        if (!path.isBlank()) return path;
        path = progression.getString("classPath");
        if (!path.isBlank()) return path;
        path = progression.getString("selectedPath");
        if (!path.isBlank()) return path;
        path = progression.getString("role");
        if (!path.isBlank()) return path;
        return progression.getString("class");
    }

    private static void applyPath(ServerPlayer player, String path, boolean resetOnChange) {
        String clean = cleanPath(path);
        if (!validPath(clean)) return;

        CompoundTag data = data(player);
        String previous = cleanPath(data.getString(PATH_KEY));
        boolean changed = !previous.isBlank() && !previous.equals(clean);

        data.putString(PATH_KEY, clean);
        if (resetOnChange && changed) {
            data.putInt(LEVEL_KEY, 1);
            data.putInt(XP_KEY, 0);
            data.putInt(POINTS_KEY, 0);
            data.put(UNLOCKED_KEY, new ListTag());
            data.put(EQUIPPED_KEY, new ListTag());
            data.put(SECRET_KEY, new ListTag());
        }

        if (!data.contains(LEVEL_KEY) || data.getInt(LEVEL_KEY) < 1) data.putInt(LEVEL_KEY, 1);
        if (!data.contains(XP_KEY)) data.putInt(XP_KEY, 0);
        if (!data.contains(POINTS_KEY)) data.putInt(POINTS_KEY, 0);
        if (!data.contains(EQUIPPED_KEY)) data.put(EQUIPPED_KEY, new ListTag());
        if (!data.contains(SECRET_KEY)) data.put(SECRET_KEY, new ListTag());
        ensureRootUnlock(data, clean);
        player.getPersistentData().put(TAG, data);
    }

    private static void ensureRootUnlock(CompoundTag data, String path) {
        String rootId = path + "_root";
        ListTag unlocked = data.getList(UNLOCKED_KEY, 8);
        for (int i = 0; i < unlocked.size(); i++) {
            if (rootId.equals(unlocked.getString(i))) {
                data.put(UNLOCKED_KEY, unlocked);
                return;
            }
        }
        unlocked.add(StringTag.valueOf(rootId));
        data.put(UNLOCKED_KEY, unlocked);
    }

    private static String cleanPath(String path) {
        if (path == null) return "";
        String clean = path.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z_]", "");
        if (clean.contains("warrior")) return "warrior";
        if (clean.contains("archer")) return "archer";
        if (clean.contains("mage") || clean.contains("wizard") || clean.contains("magician")) return "mage";
        if (clean.contains("rogue")) return "rogue";
        return clean;
    }

    private static boolean validPath(String path) {
        String clean = cleanPath(path);
        return !clean.isBlank() && !SkillTreeDefinitions.nodesForPath(clean).isEmpty();
    }

    private static Set<String> unlocked(CompoundTag data) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        ListTag list = data.getList(UNLOCKED_KEY, 8);
        for (int i = 0; i < list.size(); i++) set.add(list.getString(i));
        String path = cleanPath(data.getString(PATH_KEY));
        if (validPath(path)) set.add(path + "_root");
        return set;
    }

    private static void writeUnlocked(CompoundTag data, Set<String> unlocked) {
        ListTag list = new ListTag();
        for (String id : unlocked) list.add(StringTag.valueOf(id));
        data.put(UNLOCKED_KEY, list);
    }

    private static Set<String> secretTechniques(CompoundTag data) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        ListTag list = data.getList(SECRET_KEY, 8);
        for (int i = 0; i < list.size(); i++) set.add(list.getString(i));
        return set;
    }

    private static void writeSecrets(CompoundTag data, Set<String> secrets) {
        ListTag list = new ListTag();
        for (String id : secrets) list.add(StringTag.valueOf(id));
        data.put(SECRET_KEY, list);
    }

    private static List<String> equippedPassives(CompoundTag data) {
        ArrayList<String> out = new ArrayList<>();
        ListTag list = data.getList(EQUIPPED_KEY, 8);
        Set<String> unlocked = unlocked(data);
        String path = cleanPath(data.getString(PATH_KEY));
        for (int i = 0; i < list.size() && out.size() < 3; i++) {
            String id = list.getString(i);
            SkillPassive passive = SkillTreeDefinitions.passive(id).orElse(null);
            if (passive != null && passive.path().equals(path) && unlocked.contains(id) && !out.contains(id) && !conflictsWithEquipped(id, out)) out.add(id);
        }
        return out;
    }

    private static Map<String, Integer> passiveCooldowns(ServerPlayer player, List<String> equipped) {
        Map<String, Integer> out = new LinkedHashMap<>();
        CompoundTag tag = player.getPersistentData();
        for (String id : equipped) {
            if (id.startsWith("creature_")) {
                out.put(id, CreatureCombat.universalCooldownSeconds(player,id));
                continue;
            }
            if (SkillTreeDefinitions.isSiegeAbility(id)) {
                out.put(id, SiegeClassSkills.cooldownSeconds(player, id));
                continue;
            }
            String key = cooldownKey(id);
            int seconds = 0;
            if (!key.isBlank()) {
                int ticks = Math.max(0, tag.getInt(key) - cooldownNow(player));
                if (ticks > 12000) {
                    tag.remove(key);
                    ticks = 0;
                }
                seconds = (ticks + 19) / 20;
            }
            out.put(id, seconds);
        }
        return out;
    }

    private static String cooldownKey(String passiveId) {
        return switch (passiveId) {
            case "warrior_last_stand_passive" -> "CST_cd_last_stand";
            case "warrior_paladin_vow_passive" -> "CST_cd_paladin_vow";
            case "warrior_golems_vow_passive" -> "CST_cd_golems_vow";
            case "warrior_mountain_blood_passive" -> "CST_cd_mountain_blood";
            case "warrior_heaven_splitter_passive" -> "CST_cd_heaven_splitter";
            case "warrior_castle_rook_passive" -> "CST_cd_castle_rook";
            case "warrior_kingdom_emperor_passive" -> "CST_cd_kingdom_emperor";
            case "warrior_banner_of_last_war_passive" -> "CST_cd_banner_of_last_war";
            case "warrior_blazing_lion_passive" -> "CST_cd_blazing_lion";
            case "warrior_kingbreaker_duel_passive" -> "CST_cd_kingbreaker_duel";
            case "warrior_blade_colossus_passive" -> "CST_cd_blade_colossus";
            case "warrior_ice_field_passive" -> "CST_cd_ice_field";
            case "warrior_hell_passive" -> "CST_cd_hell";
            case "warrior_frost_monarch_passive" -> "CST_cd_frost_monarch";
            case "warrior_general_quake_passive" -> "CST_cd_general_quake";
            case "warrior_musou_no_hitotachi_passive" -> "CST_cd_musou_no_hitotachi";
            case "archer_fire_work_show_passive" -> "CST_cd_fire_work_show";
            case "archer_constellation_hunt_passive" -> "CST_cd_constellation_hunt";
            case "archer_arrow_domain_passive" -> "CST_cd_arrow_domain";
            case "archer_heavenly_pin_passive" -> "CST_cd_heavenly_pin";
            case "archer_royal_formation_passive" -> "CST_cd_royal_formation";
            case "archer_arrow_cloud_passive" -> "CST_cd_arrow_cloud";
            case "archer_trappers_snare_passive" -> "CST_cd_trap_snare";
            case "mage_meteor_memory_passive" -> "CST_cd_meteor_memory";
            case "mage_radiant_ward_passive" -> "CST_cd_radiant_ward";
            case "mage_mana_implosion_passive" -> "CST_cd_mana_implosion";
            case "mage_mana_well_passive" -> "CST_cd_mana_well";
            case "mage_arcane_surge_passive" -> "CST_cd_arcane_surge_release";
            case "mage_pyroclast_overload_passive" -> "CST_cd_pyroclast";
            case "mage_cryo_lock_passive" -> "CST_cd_cryo_lock";
            case "mage_storm_conduit_passive" -> "CST_cd_storm_conduit";
            case "mage_blood_pact_passive" -> "CST_cd_blood_pact";
            case "mage_chrono_reversal_passive" -> "CST_cd_chrono_reversal";
            case "mage_spellguard_passive" -> "CST_cd_spellguard";
            case "mage_phoenix_master_passive" -> "CST_cd_phoenix_master";
            case "mage_dire_wolf_passive" -> "CST_cd_dire_wolf";
            case "mage_frost_leviathan_passive" -> "CST_cd_frost_leviathan";
            case "mage_crimson_seraph_passive" -> "CST_cd_crimson_seraph";
            case "mage_solar_archangel_passive" -> "CST_cd_solar_archangel";
            case "mage_void_reaper_passive" -> "CST_cd_void_reaper";
            case "mage_worldroot_titan_passive" -> "CST_cd_worldroot_titan";
            case "mage_royal_evoker_court_passive" -> "CST_cd_royal_evoker_court";
            case "mage_ocean_emperor_passive" -> "CST_cd_ocean_emperor";
            case "mage_sculk_moon_horror_passive" -> "CST_cd_sculk_moon_horror";
            case "mage_abyss_kraken_passive" -> "CST_cd_abyss_kraken";
            case "mage_orbital_cannon_passive" -> "CST_cd_orbital_cannon";
            case "mage_grimoire_aegis_passive" -> "CST_cd_grimoire_aegis";
            case "mage_grand_archivum_passive" -> "CST_cd_grand_archivum";
            case "rogue_specter_recall_passive" -> "CST_cd_specter_recall";
            case "rogue_smoke_veil_passive" -> "CST_cd_smoke_veil";
            case "rogue_evasive_dodge_passive" -> "CST_cd_evasive_dodge";
            case "rogue_executor_passive" -> "CST_cd_executor";
            case "rogue_kill_all_at_once_passive" -> "CST_cd_kill_all_at_once";
            case "rogue_final_whisper_passive" -> "CST_cd_final_whisper";
            case "rogue_pirate_armada_passive" -> "CST_cd_pirate_armada";
            case "rogue_pirates_graveyard_passive" -> "CST_cd_pirates_graveyard";
            case "rogue_afterimage_massacre_passive" -> "CST_cd_afterimage_massacre";
            case "rogue_kill_contract_passive" -> "CST_cd_kill_contract";
            case "rogue_dazzling_cut_passive" -> "CST_cd_dazzling_cut";
            case "rogue_thorned_rose_passive" -> "CST_cd_thorned_rose";
            case "rogue_shadow_theatre_passive" -> "CST_cd_shadow_theatre";
            case "rogue_saboteurs_mark_passive" -> "CST_cd_saboteurs_mark";
            case "rogue_time_freeze_passive" -> "CST_cd_time_freeze";
            case "rogue_thunder_bite_passive" -> "CST_cd_thunder_bite";
            case "rogue_ninjutsu_passive" -> "CST_cd_ninjutsu";
            case "rogue_mirror_self_passive" -> "CST_cd_mirror_self";
            default -> "";
        };
    }

    private static int cooldownNow(ServerPlayer player) {
        long time = player.serverLevel().getGameTime();
        return time > Integer.MAX_VALUE - 12000L ? Integer.MAX_VALUE - 12000 : (int) time;
    }

    private static void writeEquipped(CompoundTag data, List<String> equipped) {
        ListTag list = new ListTag();
        for (String id : equipped) list.add(StringTag.valueOf(id));
        data.put(EQUIPPED_KEY, list);
    }

    private static void deny(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal(message).withStyle(ChatFormatting.RED), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.55F, 0.7F);
    }
}
