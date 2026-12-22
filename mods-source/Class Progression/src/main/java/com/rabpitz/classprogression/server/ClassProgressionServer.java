package com.rabpitz.classprogression.server;

import com.rabpitz.classprogression.data.ClassDataLoader;
import com.rabpitz.classprogression.data.ClassEntry;
import com.rabpitz.classprogression.data.GearboxLoadouts;
import com.rabpitz.classprogression.data.SubclassCatalog;
import com.rabpitz.classprogression.data.SkillUpgrades;
import com.rabpitz.classprogression.network.ClassProgressionNetwork;
import com.rabpitz.classprogression.network.ClassNameTagPacket;
import net.minecraftforge.network.PacketDistributor;
import com.rabpitz.classprogression.network.SyncProgressionPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class ClassProgressionServer {
    private static final String DATA_KEY = "ClassProgression";
    private static final List<String> TIERS = List.of("D", "C", "B", "A", "S", "SS");

    private ClassProgressionServer() {
    }

    public static void selectClass(ServerPlayer player, String path, String tier, String classId, boolean random,
                                   String base, String specialty, String affinity) {
        if (!player.isAlive() || player.isSpectator()) return;
        CompoundTag state = getProgression(player).copy();
        String currentPath = state.getString("path");
        String currentBase = state.getString("subclass");
        String currentSpecialty = state.getString("specialization");
        String currentAffinity = state.getString("affinity");
        boolean mage = "mage".equals(path);
        boolean affinityValid = mage ? SubclassCatalog.MageAffinity.find(affinity) != null
                && (currentAffinity.isEmpty() || currentAffinity.equals(affinity)) : affinity.isEmpty();
        if (!affinityValid) {
            deny(player, "Choose a valid affinity for your class.");
            return;
        }
        if (SubclassCatalog.AFFINITY.equals(classId) && !random && mage && path.equals(currentPath)
                && !currentBase.isEmpty() && currentAffinity.isEmpty()) {
            state.putString("affinity", affinity);
            saveProgression(player, state);
            sendView(player);
            return;
        }
        if (!SubclassCatalog.bases(path).containsKey(base)
                || (!currentPath.isEmpty() && !currentPath.equals(path))
                || (!currentBase.isEmpty() && !currentBase.equals(base))
                || (mage && currentBase.isEmpty() && !SubclassCatalog.startingBases(path, affinity).containsKey(base))
                || (!currentSpecialty.isEmpty() && !currentSpecialty.equals(specialty))) {
            deny(player, "That path or specialization is locked.");
            return;
        }
        int highest = highestClaimed(state);
        if (SubclassCatalog.MIGRATE.equals(classId) && !random) {
            if (highest < 0 || !currentBase.isEmpty()
                    || (highest >= 2 && SubclassCatalog.specialization(path, base, specialty, affinity) == null)
                    || (highest < 2 && !specialty.isEmpty())) {
                deny(player, "This class cannot be migrated again.");
                return;
            }
            state.putString("subclass", base);
            state.putString("specialization", specialty);
            state.putString("affinity", affinity);
            saveProgression(player, state);
            mirrorSkillTreePath(player, path);
            denyOrConfirm(player, "Your class has been migrated. Your tier, gear, and earlier claims were preserved.", ChatFormatting.GREEN);
            sendView(player);
            return;
        }

        int tierIndex = TIERS.indexOf(tier);
        if (tierIndex < 0 || tierIndex != highest + 1 || state.contains("chosen_" + tier)
                || (highest >= 0 && currentBase.isEmpty())) {
            deny(player, "Choose the next unclaimed tier or finish migration first.");
            return;
        }
        if ((tierIndex < 2 && !specialty.isEmpty())
                || (tierIndex >= 2 && SubclassCatalog.specialization(path, base, specialty, affinity) == null)
                || (tierIndex > 2 && currentSpecialty.isEmpty())) {
            deny(player, "Choose a specialization before claiming this tier.");
            return;
        }
        List<ClassEntry> unlocked = SubclassCatalog.offers(path, tier, base, affinity).stream()
                .filter(entry -> SubclassCatalog.unlocked(entry, specialty, affinity))
                .filter(entry -> GearboxLoadouts.available(entry, affinity)).toList();
        ClassEntry selected = random && !unlocked.isEmpty()
                ? unlocked.get(player.getRandom().nextInt(unlocked.size()))
                : unlocked.stream().filter(e -> e.id.equals(classId)).findFirst().orElse(null);
        ItemStack refit = ItemStack.EMPTY;
        Optional<CommandFunction> function = Optional.empty();
        if (selected != null && selected.function == null) {
            refit = GearboxLoadouts.build(selected, affinity);
            if (refit.isEmpty()) {
                deny(player, "This gearbox contains unavailable equipment or spells.");
                return;
            }
        } else if (selected != null) {
            function = player.server.getFunctions().get(new ResourceLocation(selected.function));
            if (function.isEmpty()) {
                deny(player, "This gearbox is unavailable because its kit function is missing.");
                return;
            }
        } else if ((SubclassCatalog.REFIT.equals(classId) || random) && SubclassCatalog.refitAllowed(path, tier, base, specialty, affinity)) {
            refit = SubclassCatalog.buildRefit(path, tier);
            if (refit.isEmpty()) {
                deny(player, "This refit contains an unavailable item.");
                return;
            }
        } else {
            deny(player, "That gearbox is locked for your specialization.");
            return;
        }

        int cost = ClassDataLoader.get().costs == null ? 0 : ClassDataLoader.get().costs.getOrDefault(tier, 0);
        if (tierIndex > state.getInt("unlockedTier") && !payEmeralds(player, cost)) {
            deny(player, "Need " + cost + " emeralds to unlock tier " + tier + ".");
            return;
        }

        // Forge handles this request on the server thread. Inventory and the claim live in the same player save.
        state.putInt("unlockedTier", Math.max(tierIndex, state.getInt("unlockedTier")));
        state.putString("path", path);
        state.putString("subclass", base);
        state.putString("specialization", specialty);
        state.putString("affinity", affinity);
        state.putString("chosen_" + tier, selected == null ? SubclassCatalog.REFIT : selected.id);
        saveProgression(player, state);
        clearExistingClassState(player);
        if (function.isPresent()) {
            player.server.getFunctions().execute(function.get(), player.createCommandSourceStack().withPermission(4).withSuppressedOutput());
        } else {
            runSilentCommand(player, "team join Defender @s");
            if (!player.addItem(refit)) player.drop(refit, false);
            runSilentCommand(player, "function rb:classes/common/finish");
            String label = selected == null ? "Refit" : selected.name;
            runSilentCommand(player, "execute at @s run playsound minecraft:ui.toast.challenge_complete master @a[distance=..80] ~ ~ ~ 1.2 1.15");
            player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Rank " + tier + " / Gearbox Claimed").withStyle(ChatFormatting.YELLOW)));
            player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(label).withStyle(ChatFormatting.GOLD)));
            player.server.getPlayerList().broadcastSystemMessage(Component.literal(player.getGameProfile().getName()
                    + " claimed the " + label + " Gearbox").withStyle(ChatFormatting.GOLD), false);
        }
        mirrorSkillTreePath(player, path);
        syncDatapackTags(player);
        String boxName = selected == null ? "Refit Gearbox" : selected.name + " Gearbox";
        denyOrConfirm(player, SubclassCatalog.activeTitle(path, base, specialty, affinity) + " - Rank " + tier + " - " + boxName + " claimed.", ChatFormatting.GOLD);
        sendView(player);
    }

    public static void upgradeSkill(ServerPlayer player, int slot, int expected, String specialization) {
        if (!player.isAlive() || player.isSpectator() || slot < 0 || slot >= SkillUpgrades.SLOTS) return;
        CompoundTag state = getProgression(player).copy();
        int packed = state.getInt(SkillUpgrades.KEY);
        if (specialization.isEmpty() || !specialization.equals(state.getString("specialization"))
                || slot >= SkillUpgrades.slots(specialization)) {
            deny(player, "Your active specialization has changed. Skill list refreshed.");
        } else {
            int level=SkillUpgrades.level(packed,slot,specialization);
            int required=SkillUpgrades.requiredTier(level,slot,specialization);
            if(level!=expected){
                deny(player,"This skill is already level "+level+". Skill list refreshed.");
            }else if(required<0){
                deny(player,"This skill is already mastered.");
            }else if(highestClaimed(state)<required){
                deny(player,"Claim a Rank "+TIERS.get(required)+" gearbox to unlock this upgrade.");
            }else if(payEmeralds(player,SkillUpgrades.price(level))){
                state.putInt(SkillUpgrades.KEY, SkillUpgrades.upgrade(packed, slot, specialization));
                saveProgression(player, state);
                player.playNotifySound(SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.85F, 1.1F);
                denyOrConfirm(player, "Skill upgraded to level " + (level + 1) + ".", ChatFormatting.GREEN);
            } else {
                deny(player, "Need " + SkillUpgrades.price(level) + " emeralds for this upgrade.");
            }
        }
        sendView(player);
    }

    private static int highestClaimed(CompoundTag state) {
        for (int i = TIERS.size() - 1; i >= 0; i--) {
            if (state.contains("chosen_" + TIERS.get(i))) return i;
        }
        return -1;
    }

    private static void sendView(ServerPlayer player) {
        ClassProgressionNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), progressionView(player));
    }

    public static void reset(ServerPlayer player) {
        saveProgression(player, new CompoundTag());
        clearExistingClassState(player);
        player.removeTag("PVEStartClassGiven");
        player.removeTag("PVEManualClassGiven");
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.remove("PveSpecializationRuntime");
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        try {
            Class.forName("com.rabpitz.classskilltree.server.SiegeSpecializations")
                    .getMethod("clearTransient", ServerPlayer.class).invoke(null, player);
        } catch (ReflectiveOperationException | LinkageError ignored) {
        }
        notifySkillTree(player, "");
    }

    public static void syncDatapackTags(ServerPlayer player) {
        CompoundTag progression = getProgression(player);
        for (String tier : TIERS) {
            if (progression.contains("chosen_" + tier)) {
                player.addTag("PVEManualClassGiven");
                return;
            }
        }
    }

    public static SyncProgressionPacket progressionView(ServerPlayer player) {
        CompoundTag progression = getProgression(player);
        String path = progression.getString("path");
        StringBuilder summary = new StringBuilder();
        for (String tier : TIERS) {
            String key = "chosen_" + tier;
            if (!progression.contains(key)) {
                continue;
            }
            String classId = progression.getString(key);
            ClassDataLoader.get().classes.stream()
                    .filter(entry -> entry.id.equals(classId))
                    .findFirst()
                    .ifPresentOrElse(entry -> {
                        if (summary.length() > 0) {
                            summary.append(" | ");
                        }
                        summary.append(tier).append(": ").append(entry.name);
                    }, () -> {
                        if (summary.length() > 0) {
                            summary.append(" | ");
                        }
                        summary.append(tier).append(": ").append(GearboxLoadouts.claimedName(classId, tier));
                    });
        }
        return new SyncProgressionPacket(path, summary.toString(), progression.getString("subclass"),
                progression.getString("specialization"), highestClaimed(progression), progression.getString("affinity"), progression.getInt(SkillUpgrades.KEY));
    }

    private static void clearExistingClassState(ServerPlayer player) {
        List<String> classTags = player.getTags().stream()
                .filter(tag -> tag.startsWith("Class"))
                .toList();
        classTags.forEach(player::removeTag);

        runSilentCommand(player, "effect clear @s minecraft:health_boost");
        runSilentCommand(player, "effect clear @s magistuarmory:laceration");
        runSilentCommand(player, "effect clear @s minecraft:slowness");
    }

    private static void runSilentCommand(ServerPlayer player, String command) {
        player.server.getCommands().performPrefixedCommand(
                player.createCommandSourceStack().withPermission(4).withSuppressedOutput(),
                command
        );
    }

    private static boolean payEmeralds(ServerPlayer player, int cost) {
        if (cost <= 0) {
            return true;
        }
        int available = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.EMERALD)) {
                available += stack.getCount();
            } else if (stack.is(Items.EMERALD_BLOCK)) {
                available += stack.getCount() * 9;
            }
        }
        if (available < cost) {
            return false;
        }

        int remaining = cost;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) {
                break;
            }
            if (stack.is(Items.EMERALD)) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
            }
        }
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) {
                break;
            }
            if (stack.is(Items.EMERALD_BLOCK)) {
                int blocks = Math.min(stack.getCount(), (remaining + 8) / 9);
                stack.shrink(blocks);
                remaining -= blocks * 9;
                if (remaining < 0) {
                    ItemStack change = new ItemStack(Items.EMERALD, -remaining);
                    if (!player.getInventory().add(change) && !change.isEmpty()) player.drop(change, false);
                    remaining = 0;
                }
            }
        }
        player.getInventory().setChanged();
        return true;
    }

    private static void deny(ServerPlayer player, String message) {
        denyOrConfirm(player, message, ChatFormatting.RED);
    }

    private static void denyOrConfirm(ServerPlayer player, String message, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("[Class Progression] " + message).withStyle(color));
    }

    private static CompoundTag getProgression(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag progression = persisted.contains(DATA_KEY) ? persisted.getCompound(DATA_KEY) : root.getCompound(DATA_KEY);
        if (!progression.contains("unlockedTier")) {
            progression.putInt("unlockedTier", 0);
        }
        return progression;
    }

    public static void syncNameTag(ServerPlayer viewer, ServerPlayer target) {
        ClassProgressionNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                nameTag(target, getProgression(target)));
    }

    static ClassNameTagPacket nameTag(ServerPlayer player, CompoundTag progression) {
        String path = progression.getString("path");
        String title = SubclassCatalog.activeTitle(path, progression.getString("subclass"),
                progression.getString("specialization"), progression.getString("affinity"));
        if (title.isEmpty() && highestClaimed(progression) >= 0 && ClassDataLoader.get().paths.contains(path)) {
            title = path.substring(0, 1).toUpperCase(Locale.ROOT) + path.substring(1);
        }
        return new ClassNameTagPacket(player.getUUID(), path, title);
    }

    private static void saveProgression(ServerPlayer player, CompoundTag progression) {
        CompoundTag previous = getProgression(player);
        ClassNameTagPacket before = nameTag(player, previous);
        String previousSpecialization = previous.getString("specialization");
        int previousRank = highestClaimed(previous);
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag saved = progression.copy();
        persisted.put(DATA_KEY, saved.copy());
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        root.put(DATA_KEY, saved.copy());
        ClassNameTagPacket after = nameTag(player, saved);
        if (!after.equals(before)) {
            ClassProgressionNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), after);
        }
        if ("great_knight".equals(saved.getString("specialization"))
                && (!"great_knight".equals(previousSpecialization) || previousRank != highestClaimed(saved))) {
            player.displayClientMessage(Component.literal("Knight Discipline | Always Active").withStyle(ChatFormatting.GOLD), true);
        }
    }

    private static void mirrorSkillTreePath(ServerPlayer player, String path) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag skillTree = root.getCompound("ClassSkillTree");
        String previous = clean(skillTree.getString("path"));
        boolean changed = !previous.isEmpty() && !previous.equals(path);

        skillTree.putString("path", path);
        if (!skillTree.contains("level") || skillTree.getInt("level") < 1) skillTree.putInt("level", 1);
        if (!skillTree.contains("xp")) skillTree.putInt("xp", 0);
        if (!skillTree.contains("points")) skillTree.putInt("points", 0);
        if (changed) {
            skillTree.remove("unlocked");
            skillTree.remove("equippedPassives");
        }
        root.put("ClassSkillTree", skillTree.copy());
        persisted.put("ClassSkillTree", skillTree.copy());
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        notifySkillTree(player, path);
    }

    private static void notifySkillTree(ServerPlayer player, String path) {
        try {
            Class<?> server = Class.forName("com.rabpitz.classskilltree.server.SkillTreeServer");
            server.getMethod("syncPath", ServerPlayer.class, String.class).invoke(null, player, path);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // The skill tree addon is optional during class progression tests.
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z_]", "");
    }

}
