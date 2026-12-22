package com.rabpitz.siegeeventcard;

import com.rabpitz.classskilltree.data.SkillTreeState;
import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.server.CombatAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Supplier;

final class CompanionPackets {
    static final UUID NONE = new UUID(0, 0);
    enum Action { OPEN, VIEW, ADD, TOGGLE, MODE, REMOVE, ITEM }
    private static final WeakHashMap<ServerPlayer, Session> SESSIONS = new WeakHashMap<>();
    private static final class Session {
        long nextRequest;
        long expires;
        Detail detail;
    }

    record Entry(UUID id, String name, String path, boolean own, boolean online, boolean free) {
        void encode(FriendlyByteBuf buf) {
            buf.writeUUID(id); buf.writeUtf(name, 16); buf.writeUtf(path, 32);
            buf.writeBoolean(own); buf.writeBoolean(online); buf.writeBoolean(free);
        }
        static Entry decode(FriendlyByteBuf buf) {
            return new Entry(buf.readUUID(), buf.readUtf(16), buf.readUtf(32), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
        }
    }

    record Detail(UUID id, String summary, List<ItemStack> items, List<String> skills, List<String> history,
                  List<CombatAbilities.CompanionSlot> slots, SkillTreeState tree) {
        static final Detail EMPTY = new Detail(NONE, "", List.of(), List.of(), List.of(), List.of(), null);
        void encode(FriendlyByteBuf buf) {
            buf.writeUUID(id); buf.writeUtf(summary, 256);
            buf.writeCollection(items, FriendlyByteBuf::writeItem);
            buf.writeCollection(skills, (b, line) -> b.writeUtf(line, 256));
            buf.writeCollection(history, (b, line) -> b.writeUtf(line, 256));
            buf.writeCollection(slots, (b, slot) -> {
                var hud = slot.hud();
                b.writeUtf(slot.name(), 256);
                b.writeUtf(hud.icon(), 120);
                b.writeEnum(hud.state());
                b.writeVarInt(hud.remaining());
                b.writeVarInt(hud.total());
                b.writeVarInt(hud.count());
                b.writeVarInt(hud.threshold());
                b.writeInt(hud.color());
            });
            buf.writeNullable(tree, (b, snapshot) -> snapshot.encode(b));
        }
        static Detail decode(FriendlyByteBuf buf) {
            return new Detail(buf.readUUID(), buf.readUtf(256),
                    buf.readCollection(FriendlyByteBuf.limitValue(java.util.ArrayList::new, 41), FriendlyByteBuf::readItem),
                    buf.readCollection(FriendlyByteBuf.limitValue(java.util.ArrayList::new, 12), b -> b.readUtf(256)),
                    buf.readCollection(FriendlyByteBuf.limitValue(java.util.ArrayList::new, 64), b -> b.readUtf(256)),
                    buf.readCollection(FriendlyByteBuf.limitValue(java.util.ArrayList::new, 6), CompanionPackets::readSlot),
                    buf.readNullable(SkillTreeState::decode));
        }
    }

    private static CombatAbilities.CompanionSlot readSlot(FriendlyByteBuf b) {
        String name = b.readUtf(256);
        return new CombatAbilities.CompanionSlot(name, new CombatPackets.Slot(b.readUtf(120),
                b.readEnum(CombatPackets.State.class), b.readVarInt(), b.readVarInt(), b.readVarInt(),
                b.readVarInt(), b.readInt()));
    }

    record State(List<Entry> entries, Detail detail, String message) {
        void encode(FriendlyByteBuf buf) {
            buf.writeCollection(entries, (b, entry) -> entry.encode(b)); detail.encode(buf); buf.writeUtf(message, 256);
        }
        static State decode(FriendlyByteBuf buf) {
            return new State(buf.readCollection(FriendlyByteBuf.limitValue(java.util.ArrayList::new, 20), Entry::decode),
                    Detail.decode(buf), buf.readUtf(256));
        }
        void handle(Supplier<NetworkEvent.Context> supplier) {
            var context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CompanionScreen.receive(this)));
            context.setPacketHandled(true);
        }
    }

    record Request(Action action, UUID id, String name, String path, int slot) {
        void encode(FriendlyByteBuf buf) {
            buf.writeEnum(action); buf.writeUUID(id); buf.writeUtf(name, 16); buf.writeUtf(path, 32); buf.writeVarInt(slot);
        }
        static Request decode(FriendlyByteBuf buf) {
            return new Request(buf.readEnum(Action.class), buf.readUUID(), buf.readUtf(16), buf.readUtf(32), buf.readVarInt());
        }
        void handle(Supplier<NetworkEvent.Context> supplier) {
            var context = supplier.get();
            context.enqueueWork(() -> CompanionPackets.handle(context.getSender(), this));
            context.setPacketHandled(true);
        }
    }

    static void register(SimpleChannel channel, int id) {
        channel.registerMessage(id, Request.class, Request::encode, Request::decode, Request::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        channel.registerMessage(id + 1, State.class, State::encode, State::decode, State::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private static void handle(ServerPlayer sender, Request request) {
        if (sender == null || sender instanceof CompanionPlayer || sender.getServer() == null) return;
        var level = sender.serverLevel();
        if (level != sender.getServer().overworld() || level.getScoreboard().getObjective("PVE") == null) {
            if (request.action() == Action.OPEN) channelReply(sender, new State(List.of(), Detail.EMPTY, "Open Companions in the Recruit PVE overworld."));
            return;
        }
        var session = SESSIONS.computeIfAbsent(sender, key -> new Session());
        long now = level.getGameTime();
        if (now < session.nextRequest) return;
        session.nextRequest = now + 3;
        if (request.action() != Action.OPEN && now > session.expires) return;
        session.expires = now + 20 * 120;
        String message = switch (request.action()) {
            case OPEN, VIEW -> "";
            case ADD -> SiegeCompanions.add(sender, request.name(), request.path());
            case TOGGLE -> SiegeCompanions.act(sender, "companion_toggle_" + request.id());
            case REMOVE -> SiegeCompanions.act(sender, "companion_forget_" + request.id());
            case MODE -> SiegeCompanions.mode(sender, request.id());
            case ITEM -> {
                var shown = session.detail;
                if (shown == null || !shown.id().equals(request.id()) || request.slot() < 0 || request.slot() >= shown.items().size())
                    yield "Open the inventory again before requesting an item.";
                yield SiegeCompanions.requestItem(sender, request.id(), request.slot(), shown.items().get(request.slot()));
            }
        };
        var entries = SiegeCompanions.entries(sender);
        UUID selected = entries.stream().filter(entry -> request.action() == Action.ADD
                ? entry.own() && entry.name().equalsIgnoreCase(request.name()) : entry.id().equals(request.id())).map(Entry::id).findFirst()
                .orElseGet(() -> entries.isEmpty() ? NONE : entries.get(0).id());
        session.detail = SiegeCompanions.detail(sender, selected);
        channelReply(sender, new State(entries, session.detail, message));
    }

    private static void channelReply(ServerPlayer sender, State state) {
        CardNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), state);
    }
}
