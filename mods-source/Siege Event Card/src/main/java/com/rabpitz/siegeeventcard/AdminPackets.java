package com.rabpitz.siegeeventcard;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

final class AdminPackets {
    static final int ENTER = 0, UNLOCK = 1, ACT = 2, LEAVE = 3;

    private AdminPackets() {}

    static void register(SimpleChannel channel, int id) {
        channel.registerMessage(id, Request.class, Request::encode, Request::decode, Request::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        channel.registerMessage(id + 1, State.class, State::encode, State::decode, State::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    record Request(int operation, String text, int number) {
        void encode(FriendlyByteBuf buf) {
            buf.writeByte(operation);
            buf.writeUtf(text, 96);
            buf.writeInt(number);
        }

        static Request decode(FriendlyByteBuf buf) {
            return new Request(buf.readUnsignedByte(), buf.readUtf(96), buf.readInt());
        }

        void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> SiegeAdmin.handle(context.getSender(), this));
            context.setPacketHandled(true);
        }
    }

    record State(int access, String message, List<SiegeAdmin.Button> buttons) {
        void encode(FriendlyByteBuf buf) {
            buf.writeByte(access);
            buf.writeUtf(message, 256);
            buf.writeVarInt(buttons.size());
            for (var button : buttons) {
                buf.writeUtf(button.id(), 96);
                buf.writeUtf(button.tab(), 48);
                buf.writeUtf(button.title(), 128);
                buf.writeUtf(button.hint(), 256);
                buf.writeBoolean(button.number());
            }
        }

        static State decode(FriendlyByteBuf buf) {
            int access = buf.readUnsignedByte();
            String message = buf.readUtf(256);
            int count = buf.readVarInt();
            if (count < 0 || count > 1200) throw new IllegalArgumentException("Invalid admin action count");
            var buttons = new ArrayList<SiegeAdmin.Button>(count);
            for (int i = 0; i < count; i++) {
                buttons.add(new SiegeAdmin.Button(buf.readUtf(96), buf.readUtf(48), buf.readUtf(128),
                        buf.readUtf(256), buf.readBoolean()));
            }
            return new State(access, message, buttons);
        }

        void handle(Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SiegeAdminScreen.receive(this)));
            context.setPacketHandled(true);
        }
    }
}
