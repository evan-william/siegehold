package com.rabpitz.classskilltree.network;

import com.rabpitz.classskilltree.client.CombatHud;
import com.rabpitz.classskilltree.data.CombatAbilityCatalog;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.server.CombatAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public final class CombatPackets {
    public static final int VERDICT_SHAKE = 68;
    public static final int KNIGHT_COMBO_POSE = 72;
    public static final int KNIGHT_CROWN_POSE = 73;
    public static final int KNIGHT_SWING_POSE = 74;
    public static final int KNIGHT_COMBO_TRAIL = 53;
    public static final int KNIGHT_CROWN_ORBIT = 54;
    public static final int HELLGATE_SKY = 69;
    public static final int INFERNO_TOWER_BEAM = 75;
    private CombatPackets() {}

    public static void register(int id) {
        var channel = SkillTreeNetwork.CHANNEL;
        channel.registerMessage(id, Input.class, Input::encode, Input::decode, Input::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        channel.registerMessage(id + 1, Hud.class, Hud::encode, Hud::decode, Hud::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        channel.registerMessage(id + 2, Cue.class, Cue::encode, Cue::decode, Cue::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        channel.registerMessage(id + 3, March.class, March::encode, March::decode, March::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        channel.registerMessage(id + 5, CreatureLook.class, CreatureLook::encode, CreatureLook::decode,
                CreatureLook::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        channel.registerMessage(id + 4, CueBatch.class, CueBatch::encode, CueBatch::decode, CueBatch::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public record CreatureLook(java.util.UUID id, int form, boolean lockdown, int hits, int summons, int tier,
                               long flightEnd, long empowerEnd, long sanctuaryEnd, long verdictEnd, long overrideEnd) {
        public CreatureLook(java.util.UUID id,int form,boolean lockdown) {
            this(id,form,lockdown,0,0,0,0,0,0,0,0);
        }
        void encode(FriendlyByteBuf buf) {
            buf.writeUUID(id); buf.writeByte(form); buf.writeBoolean(lockdown);
            buf.writeByte(hits);buf.writeByte(summons);buf.writeByte(tier);
            buf.writeVarLong(flightEnd);buf.writeVarLong(empowerEnd);buf.writeVarLong(sanctuaryEnd);
            buf.writeVarLong(verdictEnd);buf.writeVarLong(overrideEnd);
        }
        static CreatureLook decode(FriendlyByteBuf buf) {
            return new CreatureLook(buf.readUUID(),buf.readUnsignedByte(),buf.readBoolean(),
                    buf.readUnsignedByte(),buf.readUnsignedByte(),buf.readUnsignedByte(),
                    buf.readVarLong(),buf.readVarLong(),buf.readVarLong(),buf.readVarLong(),buf.readVarLong());
        }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var context=ctx.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    com.rabpitz.classskilltree.client.CreatureAppearance.accept(this)));
            context.setPacketHandled(true);
        }
    }

    public record CueBatch(List<Cue> cues) {
        void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(cues.size());
            for (Cue cue : cues) cue.encode(buffer);
        }

        static CueBatch decode(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            if (count < 1 || count > 32) throw new IllegalArgumentException("Invalid combat batch size: " + count);
            var cues = new java.util.ArrayList<Cue>(count);
            for (int i = 0; i < count; i++) cues.add(Cue.decode(buffer));
            return new CueBatch(List.copyOf(cues));
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    cues.forEach(com.rabpitz.classskilltree.client.CombatAssetEffects::receive)));
            context.setPacketHandled(true);
        }
    }

    public record March(int musicTicks, int stormTicks) {
        void encode(FriendlyByteBuf buffer) {
            buffer.writeVarInt(musicTicks);
            buffer.writeVarInt(stormTicks);
        }

        static March decode(FriendlyByteBuf buffer) { return new March(buffer.readVarInt(), buffer.readVarInt()); }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    com.rabpitz.classskilltree.client.NecromancerPresentation.receive(this)));
            context.setPacketHandled(true);
        }
    }

    public record Input(int slot, int lateral) {
        public Input(int slot) { this(slot, 0); }
        void encode(FriendlyByteBuf buf) { buf.writeByte(slot); buf.writeByte(lateral); }
        static Input decode(FriendlyByteBuf buf) { return new Input(buf.readByte(), Integer.signum(buf.readByte())); }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                var player = context.getSender();
                if (player == null) return;
                if (slot == -1) CombatAbilities.requestHud(player);
                else if (slot >= 0 && slot < 8) CombatAbilities.press(player, slot, lateral);
            });
            context.setPacketHandled(true);
        }
    }

    public enum State { LOCKED, EMPTY, READY, PASSIVE, ARMED, ACTIVE, COOLDOWN }
    public record Slot(String icon, State state, int remaining, int total, int count, int threshold, int color) {
        void write(FriendlyByteBuf buf) {
            buf.writeUtf(icon, 120);
            buf.writeEnum(state);
            buf.writeVarInt(remaining);
            buf.writeVarInt(total);
            buf.writeVarInt(count);
            buf.writeVarInt(threshold);
            buf.writeInt(color);
        }
        static Slot read(FriendlyByteBuf buf) {
            return new Slot(buf.readUtf(120), buf.readEnum(State.class), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readInt());
        }
    }

    public record Hud(List<Slot> slots, long souls, boolean echoDraw, boolean creature) {
        public Hud(List<Slot> slots, long souls, boolean echoDraw) {
            this(slots, souls, echoDraw, false);
        }
        void encode(FriendlyByteBuf buf) { slots.forEach(slot -> slot.write(buf)); buf.writeVarLong(souls); buf.writeBoolean(echoDraw); buf.writeBoolean(creature); }
        static Hud decode(FriendlyByteBuf buf) {
            return new Hud(List.of(Slot.read(buf), Slot.read(buf), Slot.read(buf), Slot.read(buf), Slot.read(buf), Slot.read(buf)), buf.readVarLong(), buf.readBoolean(), buf.readBoolean());
        }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CombatHud.receive(this)));
            context.setPacketHandled(true);
        }
    }

    public static void auditCueRoundTrip() {
        var rows = new java.util.ArrayList<Cue>();
        for (int tier = -1; tier < 4; tier++)
            for (int stage = 0; stage < 5; stage++)
                rows.add(new Cue(rows.size() + 1, new Vec3(1, 2, 3), 78F, 1.2F, Motif.NAIL_CROSSBOW,
                        CombatAbilityCatalog.Tone.GOLD, 18, 18, 34, Motion.TRAJECTORY, 2, 0, stage, 9, -20F, tier));
        FriendlyByteBuf buffer = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try {
            new CueBatch(rows).encode(buffer);
            if (!CueBatch.decode(buffer).cues.equals(rows) || buffer.isReadable())
                throw new IllegalStateException("Tier, stage, pitch or phase changed across the visual batch");
        } finally {
            buffer.release();
        }
    }

    public enum Motion { FORM, WALL, WAVE, RISE, SLASH, FALL, BURST, BOLT, ASCEND, SHEAR, LINK, ORBIT, PULL, FAN, COLLAPSE,
        HOLY_SLASH, HOLY_STRIKE, DOOM_SLASH, DOOM_DIVE, PACK_RUSH, SIGNATURE, TRAJECTORY }

    public record Cue(int id, Vec3 point, float yaw, float radius, Motif motif,
                      CombatAbilityCatalog.Tone tone, int remaining, int total, int phase, Motion motion, int followEntity, int visualId, int evolution, int actor, float pitch, int tier) {
        public Cue(int id, Vec3 point, float yaw, float radius, Motif motif,
                   CombatAbilityCatalog.Tone tone, int remaining, int total, int phase, Motion motion,
                   int followEntity, int visualId, int evolution, int actor, float pitch) {
            this(id, point, yaw, radius, motif, tone, remaining, total, phase, motion,
                    followEntity, visualId, evolution, actor, pitch, -1);
        }
        public Cue(int id, Vec3 point, float yaw, float radius, Motif motif,
                   CombatAbilityCatalog.Tone tone, int remaining, int total, int phase, Motion motion,
                   int followEntity, int visualId, int evolution, int actor) {
            this(id, point, yaw, radius, motif, tone, remaining, total, phase, motion, followEntity, visualId, evolution, actor, 0);
        }
        public Cue(int id, Vec3 point, float yaw, float radius, Motif motif, CombatAbilityCatalog.Tone tone,
                   int remaining, int total, int phase, Motion motion, int followEntity, int visualId, int evolution) {
            this(id,point,yaw,radius,motif,tone,remaining,total,phase,motion,followEntity,visualId,evolution,0);
        }
        public Cue(int id, Vec3 point, float yaw, float radius, Motif motif, CombatAbilityCatalog.Tone tone,
                   int remaining, int total, int phase, Motion motion, int followEntity, int visualId) {
            this(id, point, yaw, radius, motif, tone, remaining, total, phase, motion, followEntity, visualId, 0);
        }
        public Cue(int id, Vec3 point, float yaw, float radius, Motif motif, CombatAbilityCatalog.Tone tone,
                   int remaining, int total, int phase, Motion motion, int followEntity) {
            this(id, point, yaw, radius, motif, tone, remaining, total, phase, motion, followEntity, 0);
        }
        void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(id);
            buf.writeDouble(point.x);
            buf.writeDouble(point.y);
            buf.writeDouble(point.z);
            buf.writeFloat(yaw);
            buf.writeFloat(radius);
            buf.writeEnum(motif);
            buf.writeEnum(tone);
            buf.writeVarInt(remaining);
            buf.writeVarInt(total);
            buf.writeByte(phase);
            buf.writeEnum(motion);
            buf.writeVarInt(followEntity);
            buf.writeByte(visualId);
            buf.writeByte(tier < 0 ? evolution : 0x80 | tier << 4 | evolution & 15);
            buf.writeVarInt(actor);
            if (motion == Motion.TRAJECTORY) buf.writeFloat(pitch);
        }
        static Cue decode(FriendlyByteBuf buf) {
            int id = buf.readVarInt();
            Vec3 point = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            float yaw = buf.readFloat();
            float radius = buf.readFloat();
            Motif motif = buf.readEnum(Motif.class);
            CombatAbilityCatalog.Tone tone = buf.readEnum(CombatAbilityCatalog.Tone.class);
            int remaining = buf.readVarInt(), total = buf.readVarInt(), phase = buf.readByte();
            Motion motion = buf.readEnum(Motion.class);
            int follow = buf.readVarInt(), visual = buf.readUnsignedByte(), stage = buf.readUnsignedByte(), actor = buf.readVarInt();
            return new Cue(id, point, yaw, radius, motif, tone, remaining, total, phase, motion, follow, visual,
                    (stage & 0x80) == 0 ? stage : stage & 15, actor,
                    motion == Motion.TRAJECTORY ? buf.readFloat() : 0F, (stage & 0x80) == 0 ? -1 : (stage >>> 4) & 3);
        }
        void handle(Supplier<NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.rabpitz.classskilltree.client.CombatAssetEffects.receive(this)));
            context.setPacketHandled(true);
        }
    }
}
