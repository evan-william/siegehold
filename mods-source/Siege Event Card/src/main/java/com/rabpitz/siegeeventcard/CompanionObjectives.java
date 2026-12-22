package com.rabpitz.siegeeventcard;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;

final class CompanionObjectives {
    private static final WeakHashMap<ServerLevel, Sites> INDEX = new WeakHashMap<>();

    private static final WeakHashMap<ServerLevel, HuntIndex> HUNTS = new WeakHashMap<>();

    record Sites(long updated, UUID king, BlockPos gate, BlockPos alliance, List<UUID> merchants, List<BlockPos> patrol, java.util.Map<String, Integer> defenses) {}
    private record HuntIndex(long updated, List<UUID> enemies) {}

    private CompanionObjectives() {}

    static Sites sites(ServerLevel level) {
        var previous = INDEX.get(level);
        long now = level.getGameTime();
        if (previous != null && now - previous.updated() < 100) return previous;
        UUID king = null;
        BlockPos gate = null, alliance = null;
        var merchants = new ArrayList<UUID>();
        var defenses = new java.util.HashMap<String, Integer>();
        var patrol = new ArrayList<BlockPos>();
        for (var entity : level.getAllEntities()) {
            if (!entity.isAlive()) continue;
            var tags = entity.getTags();
            if (tags.contains("PVEBuilding") || tags.contains("PVEAirRepeller") || tags.contains("PVEEmeraldGenerator"))
                for (String tag : tags) if (tag.startsWith("PVE")) defenses.merge(tag, 1, Integer::sum);
            if (tags.contains("PVEKing")) king = entity.getUUID();
            if (tags.contains("PVEGate")) gate = entity.blockPosition();
            if (tags.contains("PVEAllianceSpot")) alliance = entity.blockPosition();
            if (tags.stream().anyMatch(tag -> tag.startsWith("PVEEnemySpawn") || tag.startsWith("PVEFlankerSpawn")))
                patrol.add(entity.blockPosition());
            if (entity instanceof AbstractVillager && tags.stream().anyMatch(tag -> tag.startsWith("PVE")
                    && (tag.contains("Merchant") || tag.endsWith("Master") || tag.contains("Quartermaster") || tag.equals("PVEAllianceEnvoy") || tag.equals("PVEShopNPC")))) {
                merchants.add(entity.getUUID());
            }
        }
        var current = new Sites(now, king, gate, alliance, List.copyOf(merchants), List.copyOf(patrol), java.util.Map.copyOf(defenses));
        INDEX.put(level, current);
        return current;
    }

    static LivingEntity urgentKing(CompanionPlayer bot, Sites map) {
        var level = bot.serverLevel();
        if (map.king() == null || !(level.getEntity(map.king()) instanceof LivingEntity king) || !king.isAlive()) return null;
        boolean wounded = king.getHealth() < king.getMaxHealth() * .42F;
        boolean recent = king.getLastHurtByMob() != null && king.tickCount - king.getLastHurtByMobTimestamp() < 80;
        if ((wounded || recent || map.gate() == null) && !level.getEntitiesOfClass(LivingEntity.class,
                king.getBoundingBox().inflate(11, 6, 11), mob -> mob.isAlive() && mob.getTags().contains("PVEEnemy")).isEmpty()) return king;
        return null;
    }

    static boolean hunt(CompanionPlayer bot, Sites sites) {
        var level = bot.serverLevel();
        var brain = CompanionActions.memory(bot);
        long now = level.getGameTime();
        UUID targetId = brain.hasUUID("HuntTarget") ? brain.getUUID("HuntTarget") : null;
        LivingEntity target = huntTarget(level, targetId);
        if (target != null && bot.blocked(target.blockPosition())) {
            brain.putUUID("HuntSkip", targetId);
            brain.putLong("HuntSkipUntil", now + 140);
            bot.stopWalking();
            target = null;
        }
        if (target == null && now >= brain.getLong("HuntScanAt")) {
            brain.putLong("HuntScanAt", now + 25);
            var index = HUNTS.get(level);
            if (index == null || now - index.updated() >= 35) {
                var enemies = new ArrayList<UUID>();
                for (var entity : level.getAllEntities()) {
                    if (entity instanceof LivingEntity mob && mob.isAlive() && mob.getTags().contains("PVEEnemy"))
                        enemies.add(mob.getUUID());
                }
                index = new HuntIndex(now, List.copyOf(enemies));
                HUNTS.put(level, index);
            }
            var skipped = brain.hasUUID("HuntSkip") && now < brain.getLong("HuntSkipUntil") ? brain.getUUID("HuntSkip") : null;
            double nearest = Double.POSITIVE_INFINITY;
            for (var id : index.enemies()) {
                if (id.equals(skipped)) continue;
                var candidate = huntTarget(level, id);
                if (candidate == null || bot.blocked(candidate.blockPosition())) continue;
                double distance = bot.distanceToSqr(candidate);
                if (distance < nearest) {
                    nearest = distance;
                    target = candidate;
                }
            }
        }
        if (target != null) {
            brain.putUUID("HuntTarget", target.getUUID());
            brain.putString("Task", "Hunting " + target.getName().getString());
            bot.walkTo(target.blockPosition());
            return true;
        }
        brain.remove("HuntTarget");
        if (sites.patrol().isEmpty()) return false;
        int next = Math.floorMod(brain.getInt("PatrolPoint"), sites.patrol().size());
        var goal = sites.patrol().get(next);
        if (!level.hasChunkAt(goal) || bot.blocked(goal) || bot.blockPosition().closerThan(goal, 4)) {
            brain.putInt("PatrolPoint", (next + 1) % sites.patrol().size());
            bot.pause(25 + bot.getRandom().nextInt(46));
            return true;
        }
        brain.putString("Task", "Patrolling enemy approach");
        bot.walkTo(goal);
        return true;
    }

    private static LivingEntity huntTarget(ServerLevel level, UUID id) {
        return id != null && level.getEntity(id) instanceof LivingEntity entity && entity.isAlive()
                && entity.getTags().contains("PVEEnemy") ? entity : null;
    }

    static BlockPos defensePosition(CompanionPlayer bot, SiegeCompanions.Bot entry, Sites sites) {
        if (sites.gate() == null) {
            if (sites.king() != null && bot.serverLevel().getEntity(sites.king()) instanceof LivingEntity king) return king.blockPosition();
            return sites.alliance();
        }
        BlockPos gate = sites.gate();
        Vec3 anchor = Vec3.atBottomCenterOf(gate);
        Vec3 inward = sites.alliance() == null ? new Vec3(1, 0, 0) : Vec3.atBottomCenterOf(sites.alliance()).subtract(anchor).multiply(1, 0, 1).normalize();
        if (inward.lengthSqr() < .01) inward = new Vec3(1, 0, 0);
        boolean ranged = entry.path.equals("archer") || entry.path.equals("mage");
        int side = Math.floorMod(entry.id.hashCode(), 7) - 3;
        var reserve = BlockPos.containing(anchor.add(inward.scale(ranged ? 12 : 3)).add(-inward.z * side, 0, inward.x * side));
        return safeFeet(bot.serverLevel(), reserve, 3);
    }

    static BlockPos safeFeet(ServerLevel level, BlockPos candidate, int horizontal) {
        for (var pos : BlockPos.withinManhattan(candidate, horizontal, 4, horizontal)) {
            if (level.hasChunkAt(pos) && level.getFluidState(pos).isEmpty() && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                    && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                    && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) return pos.immutable();
        }
        return candidate;
    }

    static boolean deliver(CompanionPlayer bot, SiegeCompanions.Bot entry, ServerPlayer owner) {
        var data = CompanionActions.memory(bot);
        if (!data.contains("Delivery")) return false;
        var order = data.getCompound("Delivery");
        long now = bot.serverLevel().getGameTime();
        if (now > order.getLong("Expires")) {
            data.remove("Delivery");
            SiegeCompanions.log(bot, entry, "Item request expired before a safe handoff");
            return false;
        }
        if (!owner.isAlive() || owner.isSpectator() || owner.serverLevel() != bot.serverLevel()) return false;
        var expected = ItemStack.of(order.getCompound("Stack"));
        int slot = order.getInt("Slot");
        var inventory = bot.getInventory();
        if (!ItemStack.matches(inventory.getItem(slot), expected)) {
            for (int i = 0; i < 41; i++) if (ItemStack.matches(inventory.getItem(i), expected)) { slot = i; break; }
        }
        if (expected.isEmpty() || !ItemStack.matches(inventory.getItem(slot), expected)) {
            data.remove("Delivery");
            SiegeCompanions.log(bot, entry, "Requested item changed before delivery");
            return false;
        }
        if (bot.distanceToSqr(owner) > 9 || !bot.hasLineOfSight(owner)) { bot.walkTo(owner.blockPosition()); return true; }
        bot.stopWalking();
        var dropped = new ItemEntity(bot.serverLevel(), bot.getX(), bot.getEyeY() - .35, bot.getZ(), expected.copy());
        dropped.setTarget(owner.getUUID());
        dropped.setThrower(bot.getUUID());
        dropped.setPickUpDelay(10);
        dropped.setDeltaMovement(owner.position().subtract(bot.position()).multiply(1, 0, 1).normalize().scale(.24).add(0, .18, 0));
        if (!bot.serverLevel().addFreshEntity(dropped)) return true;
        inventory.removeItemNoUpdate(slot);
        inventory.setChanged();
        data.remove("Delivery");
        SiegeCompanions.log(bot, entry, "Delivered " + expected.getHoverName().getString() + " to " + owner.getName().getString());
        CompanionActions.talk(bot, "delivery", owner.getName().getString());
        return true;
    }
}
