package com.rabpitz.siegespellreaction;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;

final class FakeBlockVisuals {
    private static final int MAX_ACTIVE_FAKE_BLOCKS = 4096;
    private static final int MAX_RESTORES_PER_TICK = 512;
    private static final LinkedHashMap<BlockKey, FakeBlock> FAKE_BLOCKS = new LinkedHashMap<>();
    private static final Random RANDOM = new Random(73491L);

    private FakeBlockVisuals() {
    }

    static void patch(ServerLevel level, Vec3 center, double radius, int lifetimeTicks, Block... palette) {
        if (palette.length == 0) {
            return;
        }
        int max = Math.min(72, Math.max(10, (int) (radius * radius * 1.75)));
        BlockPos origin = BlockPos.containing(center);
        int placed = 0;
        int r = Mth.ceil(radius);
        for (int dx = -r; dx <= r && placed < max; dx++) {
            for (int dz = -r; dz <= r && placed < max; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius || RANDOM.nextFloat() < 0.24f) {
                    continue;
                }
                BlockPos pos = findSurface(level, origin.offset(dx, 0, dz));
                if (pos == null) {
                    continue;
                }
                Block fake = palette[RANDOM.nextInt(palette.length)];
                show(level, pos, fake.defaultBlockState(), lifetimeTicks + RANDOM.nextInt(18));
                placed++;
            }
        }
    }

    static void line(ServerLevel level, Vec3 start, Vec3 end, double width, int lifetimeTicks, Block... palette) {
        Vec3 delta = end.subtract(start);
        int steps = Math.min(18, Math.max(4, Mth.ceil(delta.length() * 1.15)));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = start.add(delta.scale(i / (double) steps));
            patch(level, p, width, lifetimeTicks, palette);
        }
    }

    private static BlockPos findSurface(ServerLevel level, BlockPos around) {
        BlockPos.MutableBlockPos cursor = around.mutable();
        for (int y = around.getY(); y >= around.getY() - 7; y--) {
            cursor.set(around.getX(), y, around.getZ());
            BlockState floor = level.getBlockState(cursor);
            BlockState above = level.getBlockState(cursor.above());
            boolean solidFloor = !floor.isAir() && !floor.getCollisionShape(level, cursor).isEmpty();
            boolean clearTop = above.isAir() || above.getCollisionShape(level, cursor.above()).isEmpty();
            if (solidFloor && clearTop) {
                return cursor.immutable();
            }
        }
        return null;
    }

    private static void show(ServerLevel level, BlockPos pos, BlockState fake, int lifetimeTicks) {
        sendBlockUpdate(level, pos, fake);
        FAKE_BLOCKS.put(new BlockKey(level.dimension(), pos.asLong()), new FakeBlock(level, pos, level.getGameTime() + lifetimeTicks));
        trim();
    }

    static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || FAKE_BLOCKS.isEmpty()) {
            return;
        }
        int restored = 0;
        Iterator<FakeBlock> it = FAKE_BLOCKS.values().iterator();
        while (it.hasNext()) {
            FakeBlock fake = it.next();
            if (fake.level.getGameTime() < fake.expireTick) {
                continue;
            }
            sendBlockUpdate(fake.level, fake.pos, fake.level.getBlockState(fake.pos));
            it.remove();
            restored++;
            if (restored >= MAX_RESTORES_PER_TICK) {
                break;
            }
        }
    }

    private static void trim() {
        while (FAKE_BLOCKS.size() > MAX_ACTIVE_FAKE_BLOCKS) {
            Iterator<FakeBlock> it = FAKE_BLOCKS.values().iterator();
            FakeBlock fake = it.next();
            sendBlockUpdate(fake.level, fake.pos, fake.level.getBlockState(fake.pos));
            it.remove();
        }
    }

    private static void sendBlockUpdate(ServerLevel level, BlockPos pos, BlockState state) {
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(96.0));
        if (players.isEmpty()) return;
        ClientboundBlockUpdatePacket packet = new ClientboundBlockUpdatePacket(pos, state);
        for (ServerPlayer player : players) {
            player.connection.send(packet);
        }
    }

    static Block[] firePalette() {
        return new Block[]{Blocks.MAGMA_BLOCK, Blocks.NETHERRACK, Blocks.BLACKSTONE, Blocks.BASALT};
    }

    static Block[] icePalette() {
        return new Block[]{Blocks.ICE, Blocks.PACKED_ICE, Blocks.SNOW_BLOCK, Blocks.BLUE_ICE};
    }

    static Block[] lightningPalette() {
        return new Block[]{Blocks.YELLOW_CONCRETE, Blocks.BLACKSTONE, Blocks.CRYING_OBSIDIAN, Blocks.GLOWSTONE};
    }

    private record BlockKey(ResourceKey<Level> dimension, long position) {
    }

    private record FakeBlock(ServerLevel level, BlockPos pos, long expireTick) {
    }
}
