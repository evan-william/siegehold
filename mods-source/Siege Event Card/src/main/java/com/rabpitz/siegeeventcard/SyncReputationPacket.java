package com.rabpitz.siegeeventcard;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record SyncReputationPacket(boolean open, int activeAlliance, int offerFaction, int wave,
                                   List<FactionState> factions, List<String> history, String notice) {
    public static SyncReputationPacket from(CardSavedData data, boolean open, int wave, String notice) {
        ArrayList<FactionState> factions = new ArrayList<>();
        for (SiegeFaction faction : SiegeFaction.values()) {
            int value = ReputationRuntime.reputation(data, faction);
            factions.add(new FactionState(faction.id(), faction.displayName(), faction.commanderName(),
                    value, relation(value, data.enragedFactions.contains(faction.id())),
                    data.enragedFactions.contains(faction.id())));
        }
        return new SyncReputationPacket(open, data.activeAlliance, data.allianceOffer, wave,
                factions, List.copyOf(data.reputationHistory), notice == null ? "" : notice);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(open);
        buf.writeInt(activeAlliance);
        buf.writeInt(offerFaction);
        buf.writeInt(wave);
        buf.writeInt(factions.size());
        for (FactionState faction : factions) faction.encode(buf);
        buf.writeInt(history.size());
        for (String line : history) buf.writeUtf(line);
        buf.writeUtf(notice);
    }

    public static SyncReputationPacket decode(FriendlyByteBuf buf) {
        boolean open = buf.readBoolean();
        int active = buf.readInt();
        int offer = buf.readInt();
        int wave = buf.readInt();
        int count = Math.max(0, Math.min(16, buf.readInt()));
        ArrayList<FactionState> factions = new ArrayList<>();
        for (int i = 0; i < count; i++) factions.add(FactionState.decode(buf));
        int historyCount = Math.max(0, Math.min(100, buf.readInt()));
        ArrayList<String> history = new ArrayList<>();
        for (int i = 0; i < historyCount; i++) history.add(buf.readUtf());
        return new SyncReputationPacket(open, active, offer, wave, factions, history, buf.readUtf());
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> CardClient.receiveReputation(this));
        context.get().setPacketHandled(true);
    }

    private static String relation(int value, boolean enraged) {
        if (enraged || value <= -600) return "Enraged";
        if (value <= -201) return "Hostile";
        if (value <= 199) return "Neutral";
        if (value <= 499) return "Respected";
        if (value <= 749) return "Trusted";
        return "Alliance Eligible";
    }

    public record FactionState(int id, String name, String commander, int reputation, String relation,
                               boolean enraged) {
        void encode(FriendlyByteBuf buf) {
            buf.writeInt(id);
            buf.writeUtf(name);
            buf.writeUtf(commander);
            buf.writeInt(reputation);
            buf.writeUtf(relation);
            buf.writeBoolean(enraged);
        }

        static FactionState decode(FriendlyByteBuf buf) {
            return new FactionState(buf.readInt(), buf.readUtf(), buf.readUtf(), buf.readInt(),
                    buf.readUtf(), buf.readBoolean());
        }
    }
}
