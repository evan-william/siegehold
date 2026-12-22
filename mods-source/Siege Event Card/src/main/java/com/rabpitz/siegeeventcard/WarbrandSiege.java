package com.rabpitz.siegeeventcard;

import com.talhanation.recruits.entities.SiegeEngineerEntity;
import com.talhanation.siegeweapons.entities.CatapultEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

final class WarbrandSiege {
    static final String ENGINEER = "PVEWarbrandSiegeEngineer";
    private static final String DEFENDER = "PVEDefenderSiegeEngineer";
    private static final String DEFENDER_VEHICLE = "PVEDefenderSiegeVehicle";
    private static final String VEHICLE = "PVEWarbrandSiegeVehicle";
    private static final String BALLISTA = "PVEWarbrandBallista";

    private WarbrandSiege() {}

    static int spawn(CommandSourceStack source, boolean ballista) {
        return spawn(source, ballista, false);
    }

    static int spawnDefender(CommandSourceStack source, boolean ballista) {
        return spawn(source, ballista, true);
    }

    private static int spawn(CommandSourceStack source, boolean ballista, boolean defender) {
        ServerLevel level = source.getLevel();
        var engineerType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("recruits", "siege_engineer"));
        var vehicleType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("siegeweapons", ballista ? "ballista" : "catapult"));
        if (engineerType == null || vehicleType == null
                || !(engineerType.create(level) instanceof SiegeEngineerEntity engineer)) return 0;
        Entity vehicle = vehicleType.create(level);
        if (vehicle == null) return 0;
        Vec3 origin = source.getPosition();
        Vec3 at = defender ? origin : origin.add(ballista ? 3.5 : -3.5, 0, 0);
        vehicle.moveTo(at.x, at.y, at.z, source.getRotation().y, 0);
        if (defender) {
            boolean clear = !level.getBlockCollisions(vehicle, vehicle.getBoundingBox()).iterator().hasNext();
            if (!clear) {
                for (Vec3 offset : java.util.List.of(new Vec3(0, .75, 0), new Vec3(2.5, 0, 0),
                        new Vec3(-2.5, 0, 0), new Vec3(0, 0, 2.5), new Vec3(0, 0, -2.5))) {
                    at = origin.add(offset);
                    vehicle.moveTo(at.x, at.y, at.z, source.getRotation().y, 0);
                    if (!level.getBlockCollisions(vehicle, vehicle.getBoundingBox()).iterator().hasNext()) {
                        clear = true;
                        break;
                    }
                }
                if (!clear) return 0;
            }
        } else if (!level.noCollision(vehicle, vehicle.getBoundingBox())) {
            at = origin.add(0, 0, ballista ? 4 : -4);
            vehicle.moveTo(at.x, at.y, at.z, source.getRotation().y, 0);
            if (!level.noCollision(vehicle, vehicle.getBoundingBox())) return 0;
        }
        engineer.moveTo(at.x, at.y, at.z, source.getRotation().y, 0);
        if (defender) {
            engineer.addTag("PVEDefender");
            engineer.addTag("PVEBoughtUnit");
            engineer.addTag(DEFENDER);
            vehicle.addTag(DEFENDER_VEHICLE);
        } else {
            engineer.addTag("PVEEnemy");
            engineer.addTag("PVERecruitEnemy");
            engineer.addTag("PVECustomRecruitEnemy");
        }
        engineer.addTag("PVERanged");
        engineer.addTag(ENGINEER);
        if (ballista) {
            engineer.addTag(BALLISTA);
            vehicle.addTag(BALLISTA);
        }
        engineer.setCustomName(Component.literal((defender ? "Defender " : "Warbrand ")
                + (ballista ? "Ballista Engineer" : "Catapult Engineer")));
        engineer.setCustomNameVisible(true);
        engineer.setPersistenceRequired();
        engineer.setCanPickUpLoot(false);
        engineer.setHunger(100);
        engineer.setListen(false);
        engineer.setAggroState(1);
        engineer.setFollowState(0);
        engineer.setShouldRanged(true);
        engineer.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHAINMAIL_HELMET));
        engineer.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE));
        engineer.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHAINMAIL_LEGGINGS));
        engineer.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_BOOTS));
        vehicle.addTag(VEHICLE);
        engineer.getPersistentData().putUUID(VEHICLE, vehicle.getUUID());
        refill(engineer, ballista);
        if (!level.addFreshEntity(vehicle) || !level.addFreshEntity(engineer) || !engineer.startRiding(vehicle, true)) {
            vehicle.discard();
            engineer.discard();
            return 0;
        }
        var team = level.getScoreboard().getPlayerTeam(defender ? "Defender" : "Attacker");
        if (team != null) level.getScoreboard().addPlayerToTeam(engineer.getScoreboardName(), team);
        if (!defender) RaidSpecialUnits.alignSupply(level, engineer);
        if (defender) return 1;
        if (!RaidSpecialUnits.extraSupply() && CardServer.score(level, "#SpawnQueueActive", "PVE") == 1) {
            int slots = CardServer.score(level, "#RecruitRaidCount", "PVE");
            if (slots > 0) CardServer.setScore(level, "#RecruitRaidCount", "PVE", slots - 1);
        }
        return 1;
    }

    static boolean defender(Entity entity) {
        return entity != null && entity.getTags().contains(DEFENDER);
    }

    static boolean defenderShot(Entity source) {
        if (source instanceof net.minecraft.world.entity.projectile.Projectile projectile)
            source = projectile.getOwner();
        return source != null && (defender(source) || source.getTags().contains(DEFENDER_VEHICLE));
    }

    static boolean defenderTarget(Entity target) {
        return target instanceof LivingEntity living && !(living instanceof net.minecraft.world.entity.player.Player)
                && SpecialCardRuntime.isEnemy(living) && !RaidSpecialUnits.allied(living)
                && !living.getTags().contains("PVEDefender");
    }

    static void tick(ServerLevel level, LivingEntity unit) {
        if (!(unit instanceof SiegeEngineerEntity engineer) || !unit.getTags().contains(ENGINEER)) return;
        var data = engineer.getPersistentData();
        Entity vehicle = data.hasUUID(VEHICLE) ? level.getEntity(data.getUUID(VEHICLE)) : null;
        if (vehicle == null) return;
        if (!engineer.isAlive() || !engineer.getTags().contains("PVEEnemy") && !RaidSpecialUnits.allied(engineer) && !defender(engineer)) {
            vehicle.discard();
            return;
        }
        if (!vehicle.isAlive() || CardServer.score(level, "#Active", "PVE") != 1) {
            engineer.setShouldStrategicFire(false);
            engineer.setShouldRanged(false);
            if (vehicle instanceof CatapultEntity catapult) {
                if (engineer.getShouldMovePos()) engineer.catapultController.reset();
                catapult.setTriggering(false);
            }
            engineer.setShouldMovePos(false);
            return;
        }
        if (engineer.getVehicle() != vehicle && engineer.distanceToSqr(vehicle) < 9) engineer.startRiding(vehicle, true);
        boolean ballista = engineer.getTags().contains(BALLISTA);
        refill(engineer, ballista);
        LivingEntity target = RaidTactics.target(level, engineer, 96, 0);
        int range = ballista ? 34 : 42;
        boolean fire = target != null && engineer.distanceToSqr(target) <= range * range
                && (!ballista || engineer.hasLineOfSight(target));
        engineer.setShouldRanged(fire && ballista);
        engineer.setShouldStrategicFire(fire && ballista);
        if (!fire) {
            if (vehicle instanceof CatapultEntity catapult) {
                if (target == null && engineer.getShouldMovePos()) engineer.catapultController.reset();
                catapult.setTriggering(false);
            }
            engineer.setTarget(null);
            engineer.setShouldMovePos(target != null);
            if (target != null) {
                Vec3 delta = target.position().subtract(vehicle.position()).multiply(1, 0, 1);
                Vec3 advance = delta.normalize().scale(Math.min(delta.length(), Math.max(ballista ? 4 : 13, delta.length() - range + 8)));
                if (delta.lengthSqr() < range * range) {
                    Vec3 across = new Vec3(-delta.z, 0, delta.x).normalize();
                    advance = advance.add(across.scale((engineer.getId() % 2 == 0 ? 1 : -1) * 7));
                }
                BlockPos destination = BlockPos.containing(vehicle.position().add(advance));
                if (!destination.equals(engineer.getMovePos())) engineer.setMovePos(destination);
            }
            return;
        }
        boolean hadMovementOrder = engineer.getShouldMovePos();
        engineer.setShouldMovePos(false);
        if (!ballista && vehicle instanceof CatapultEntity catapult) {
            if (hadMovementOrder) engineer.catapultController.reset();
            engineer.setTarget(null);
            operateCatapult(engineer, catapult, target);
            return;
        }
        if (engineer.getTarget() != target) engineer.setTarget(target);
        engineer.setStrategicFirePos(BlockPos.containing(target.getEyePosition().add(0, -.28, 0)));
    }

    private static void operateCatapult(SiegeEngineerEntity engineer, CatapultEntity catapult, LivingEntity target) {
        if (catapult.getControllingPassenger() != engineer) return;
        Vec3 aim = target.position().add(target.getDeltaMovement().multiply(7, 0, 7)).subtract(catapult.position());
        float yaw = (float) Math.toDegrees(Math.atan2(-aim.x, aim.z));
        catapult.setYRot(yaw);
        engineer.getLookControl().setLookAt(target, 45, 45);
        float range = com.talhanation.recruits.entities.IRangedRecruit.calcCatapultRange((float) aim.horizontalDistance(), (float) aim.y);
        catapult.setRange(net.minecraft.util.Mth.clamp(range, 0, 100));
        if (catapult.getState() == CatapultEntity.CatapultState.LOADED) {
            var loader = new com.talhanation.recruits.compat.siegeweapons.Catapult(catapult, engineer);
            int projectile = loader.getProjectileIndex(engineer);
            if (projectile != 0) loader.loadProjectileWithIndex(projectile);
        }
        catapult.setTriggering(true);
    }

    static void speed(LivingEntity unit) {
        Entity vehicle = unit.getVehicle();
        if (!(unit instanceof SiegeEngineerEntity engineer) || engineer.isNoAi()
                || !unit.getTags().contains(ENGINEER) || vehicle == null) return;
        Vec3 movement = vehicle.getDeltaMovement();
        double speed = movement.horizontalDistance();
        if (speed > .035 && speed < .40) {
            double boost = Math.min(1.30, .40 / speed);
            vehicle.setDeltaMovement(movement.x * boost, movement.y, movement.z * boost);
        }
    }

    static void removeVehicle(ServerLevel level, LivingEntity engineer) {
        if (!engineer.getTags().contains(ENGINEER)) return;
        var data = engineer.getPersistentData();
        Entity vehicle = data.hasUUID(VEHICLE) ? level.getEntity(data.getUUID(VEHICLE)) : null;
        if (vehicle != null) vehicle.discard();
    }

    static int audit(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        var found = new java.util.ArrayList<SiegeEngineerEntity>();
        Vec3 origin = source.getPosition();
        try {
            for (boolean ballista : new boolean[]{true, false}) {
                if (spawn(source.withPosition(origin.add(0, 5, ballista ? 6 : -6)), ballista) != 1) {
                    source.sendFailure(Component.literal("Native siege audit failed: spawn or mount."));
                    return 0;
                }
                var engineer = level.getEntitiesOfClass(SiegeEngineerEntity.class,
                        new net.minecraft.world.phys.AABB(origin, origin).inflate(15),
                        unit -> unit.getTags().contains(ENGINEER) && !found.contains(unit)).stream().findFirst().orElse(null);
                if (engineer == null || engineer.getVehicle() == null) return 0;
                found.add(engineer);
                String expected = ballista ? "ballista" : "catapult";
                var vehicleType = ForgeRegistries.ENTITY_TYPES.getKey(engineer.getVehicle().getType());
                if (vehicleType == null || !vehicleType.equals(new ResourceLocation("siegeweapons", expected))) return 0;
                engineer.getInventory().clearContent();
                refill(engineer, ballista);
                if (engineer.getInventory().getItem(0).getCount() != 12) return 0;
                if (!ballista) {
                    var catapult = (CatapultEntity) engineer.getVehicle();
                    if (catapult.getControllingPassenger() != engineer) return 0;
                    var sight = net.minecraft.world.entity.EntityType.PIG.create(level);
                    if (sight == null) return 0;
                    sight.setPos(catapult.getX() + 10, catapult.getY(), catapult.getZ());
                    int fired = 0;
                    try {
                        for (int tick = 0; tick < 500 && fired < 2; tick++) {
                            if (tick % 5 == 0) operateCatapult(engineer, catapult, sight);
                            var state = catapult.getState();
                            catapult.tick();
                            if (state == CatapultEntity.CatapultState.SHOOTING
                                    && catapult.getState() == CatapultEntity.CatapultState.SHOT) fired++;
                        }
                    } finally {
                        sight.discard();
                    }
                    if (fired != 2 || engineer.getInventory().getItem(0).getCount() != 10) {
                        source.sendFailure(Component.literal("Catapult audit fired " + fired + " times, state "
                                + catapult.getState() + ", ammo " + engineer.getInventory().getItem(0).getCount()));
                        return 0;
                    }
                }
                RaidBodies.refresh(engineer, false);
                int height = engineer.getPersistentData().getInt("PVERaidHeightCm");
                if (height < 160 || height > 200) return 0;
                RaidBodies.refresh(engineer, true);
                if (engineer.getPersistentData().getInt("PVERaidHeightCm") != 200) return 0;
            }
            source.sendSuccess(() -> Component.literal("Native siege audit passed: mount, ammo refill, native Catapult load and fire, and Recruit height."), false);
            return 1;
        } finally {
            for (SiegeEngineerEntity engineer : found) {
                removeVehicle(level, engineer);
                engineer.discard();
            }
        }
    }

    private static void refill(SiegeEngineerEntity engineer, boolean ballista) {
        Item ammunition = ballista ? ForgeRegistries.ITEMS.getValue(new ResourceLocation("siegeweapons", "ballista_projectile_item"))
                : Items.COBBLESTONE;
        if (ammunition == null || ammunition == Items.AIR) return;
        SimpleContainer inventory = engineer.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack existing = inventory.getItem(slot);
            if (existing.is(ammunition) || existing.isEmpty()) {
                if (existing.getCount() < 4) inventory.setItem(slot, new ItemStack(ammunition, 12));
                return;
            }
        }
    }
}
