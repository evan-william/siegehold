package com.rabpitz.siegeeventcard;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/** Server-owned player. It has no remote peer or credentials. */
final class CompanionPlayer extends ServerPlayer {
    final LocalConnection localConnection;
    private Path path;
    private BlockPos destination, routeAnchor;
    private long nextRoute;
    private long nextGate;
    private BlockPos blockedGoal;
    private long retryAt;
    private double closestRange;
    private long pauseUntil;

    boolean blocked(BlockPos goal) {
        return blockedGoal != null && serverLevel().getGameTime() < retryAt && blockedGoal.closerThan(goal, 3);
    }

    void pause(int ticks) {
        stopWalking();
        pauseUntil = serverLevel().getGameTime() + ticks;
    }

    boolean paused() { return serverLevel().getGameTime() < pauseUntil; }
    private long checkProgress;
    private int stalled;
    private BlockPos routedGoal;
    private Zombie pathProbe;
    private PathFinder pathFinder;

    CompanionPlayer(ServerLevel level, GameProfile profile) {
        super(level.getServer(), level, profile);
        localConnection = new LocalConnection();
        entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7f);
    }

    @Override
    protected int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getIpAddress() {
        return "127.0.0.1";
    }

    void stopWalking() {
        destination = null;
        path = null;
        zza = 0;
        xxa = 0;
        setJumping(false);
        setSprinting(false);
    }

    void walkTo(BlockPos goal) {
        if (goal == null || blocked(goal)) { stopWalking(); return; }
        if (destination == null || !routeAnchor.closerThan(goal, 3)) {
            routeAnchor = goal.immutable();
            path = null;
            closestRange = Math.sqrt(blockPosition().distSqr(goal));
            checkProgress = serverLevel().getGameTime() + 24;
            routedGoal = null;
            stalled = 0;
        }
        pauseUntil = 0;
        destination = goal;
    }

    int meleeCharge() { return attackStrengthTicker; }

    void meleeCharge(int ticks) { attackStrengthTicker = ticks; }


    void jumpForStrike() {
        if (onGround() && !isInWater() && !isPassenger()) {
            setSprinting(false);
            jumpFromGround();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (connection == null || isRemoved()) return;
        if (tickCount % 10 == 0) serverLevel().getChunkSource().move(this);
        if (isAlive() && !isPassenger() && !isSpectator() && !CompanionActions.incapacitated(this)) steer();
        else stopWalking();
        doTick();
    }

    @Override
    protected void checkFallDamage(double dy, boolean grounded, BlockState floor, BlockPos floorPos) {
        doCheckFallDamage(0, dy, 0, grounded);
    }

    private void steer() {
        zza = 0;
        xxa = 0;
        setJumping(false);
        if (destination == null) return;
        ServerLevel level = serverLevel();
        long now = level.getGameTime();
        if (now >= checkProgress) {
            double distance = Math.sqrt(blockPosition().distSqr(destination));
            if (distance + .6 < closestRange) {
                closestRange = distance;
                stalled = 0;
            } else {
                stalled++;
                path = null;
                if (stalled >= 4) {
                    blockedGoal = destination;
                    retryAt = now + 180;
                    stopWalking();
                    return;
                }
            }
            checkProgress = now + 20;
        }
        if (now >= nextRoute && (path == null || path.isDone() || routedGoal == null)) {
            nextRoute = now + 18;
            if (pathProbe == null || pathProbe.level() != level) {
                pathProbe = EntityType.ZOMBIE.create(level);
                var walking = new WalkNodeEvaluator();
                walking.setCanFloat(true);
                walking.setCanPassDoors(true);
                walking.setCanOpenDoors(true);
                pathFinder = new PathFinder(walking, 640);
            }
            BlockPos goal = routeGoal();
            if (pathProbe == null || !level.hasChunkAt(goal)) { path = null; return; }
            pathProbe.moveTo(getX(), getY(), getZ());
            BlockPos from = blockPosition();
            path = pathFinder.findPath(new PathNavigationRegion(level, from.offset(-38, -14, -38), from.offset(38, 14, 38)),
                    pathProbe, Set.of(goal), 36, 1, 1);
            routedGoal = goal;
        }
        if (path == null || path.isDone()) {
            if (now >= nextGate) {
                nextGate = now + 12;
                Vec3 heading = Vec3.atBottomCenterOf(destination).subtract(position());
                for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    if (heading.x * direction.getStepX() + heading.z * direction.getStepZ() <= 0) continue;
                    if (tryDoor(blockPosition().relative(direction))) {
                        nextRoute = now;
                        break;
                    }
                }
            }
            setSprinting(false);
            return;
        }
        Vec3 next = path.getNextEntityPos(this);
        while (next.distanceToSqr(position()) < .48) {
            path.advance();
            if (path.isDone()) return;
            next = path.getNextEntityPos(this);
        }
        Vec3 movement = next.subtract(position());
        if (movement.lengthSqr() < 3) tryDoor(BlockPos.containing(next));
        float yaw = (float) Math.toDegrees(Math.atan2(-movement.x, movement.z));
        float speed = movement.horizontalDistanceSqr() < .8 ? .57F : .88F;
        float current = getYRot();
        float relative = (float) Math.toRadians(yaw - current);
        zza = (float) Math.cos(relative) * speed;
        xxa = -(float) Math.sin(relative) * speed;
        if (!CompanionActions.hasCombatLook(this)) {
            setYRot(yaw);
            setYHeadRot(yaw);
            zza = speed;
            xxa = 0;
        }
        setSprinting(stalled == 0 && !isUsingItem() && getFoodData().getFoodLevel() > 7 && zza > .65F && distanceToSqr(Vec3.atBottomCenterOf(destination)) > 25);
        setJumping(isInWater() || onGround() && movement.y > .45 && movement.horizontalDistanceSqr() < 1.8);
    }

    private BlockPos routeGoal() {
        Vec3 direction = Vec3.atBottomCenterOf(destination).subtract(position());
        if (direction.lengthSqr() < 32 * 32 && stalled < 2) return destination;
        double angle = stalled < 2 ? 0 : (stalled % 2 == 0 ? .65 : -.65);
        double step = Math.min(stalled > 1 ? 16 : 28, Math.max(4, direction.horizontalDistance()));
        Vec3 lateral = direction.multiply(1, 0, 1).normalize().yRot((float) angle).scale(step);
        BlockPos waypoint = BlockPos.containing(position().add(lateral.x, Math.max(-4, Math.min(4, direction.y)), lateral.z));
        return CompanionObjectives.safeFeet(serverLevel(), waypoint, 2);
    }

    boolean tryDoor(BlockPos pos) {
        var level = serverLevel();
        var state = level.getBlockState(pos);
        boolean door = state.is(net.minecraft.tags.BlockTags.WOODEN_DOORS)
                && !state.getValue(net.minecraft.world.level.block.DoorBlock.OPEN);
        boolean gate = state.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock
                && !state.getValue(net.minecraft.world.level.block.FenceGateBlock.OPEN);
        if (!door && !gate) return false;
        var hit = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false);
        return gameMode.useItemOn(this, level, getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND, hit).consumesAction();
    }

    static final class LocalConnection extends Connection {
        private final EmbeddedChannel localChannel;

        LocalConnection() {
            super(PacketFlow.SERVERBOUND);
            localChannel = new EmbeddedChannel(this);
        }

        @Override
        public void send(Packet<?> packet, PacketSendListener listener) {
            // There is no client to receive a packet. No outbound buffer is retained.
        }

        void release() {
            localChannel.finishAndReleaseAll();
        }
    }
}
