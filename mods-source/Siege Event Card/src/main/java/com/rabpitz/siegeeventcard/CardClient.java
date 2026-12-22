package com.rabpitz.siegeeventcard;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.ArrayList;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD, modid = SiegeEventCard.MOD_ID)
public final class CardClient {
    public static final KeyMapping OPEN = new KeyMapping("key.siege_event_card.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.siege_event_card");
    private static final KeyMapping ADMIN = new KeyMapping("key.siege_event_card.admin", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F8, "key.categories.siege_event_card");
    private static final KeyMapping COMPANIONS = new KeyMapping("key.siege_event_card.companions", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F7, "key.categories.siege_event_card");
    private static boolean openPending;
    private static SyncCardsPacket last;
    private static SyncReputationPacket reputation;

    private CardClient() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
        event.register(ADMIN);
        event.register(COMPANIONS);
        MinecraftForge.EVENT_BUS.register(new RuntimeEvents());
    }

    public static void requestOpen() {
        openPending = true;
        CardNetwork.CHANNEL.sendToServer(new RequestCardsPacket());
    }

    public static void requestRefresh() {
        CardNetwork.CHANNEL.sendToServer(new RequestCardsPacket());
    }

    public static void openReputation() {
        CardNetwork.CHANNEL.sendToServer(new RequestReputationPacket());
    }

    public static void receive(SyncCardsPacket packet) {
        boolean sameDraft = last != null && last.draftId().equals(packet.draftId());
        last = packet;
        Minecraft mc = Minecraft.getInstance();
        if (openPending) {
            openPending = false;
            mc.setScreen(new CardScreen(packet));
        } else if (mc.screen instanceof CardScreen current) {
            mc.setScreen(new CardScreen(packet, sameDraft ? current.scrollPosition() : 0,
                    sameDraft ? current.cardScrollPositions() : null, false));
        }
    }

    public static SyncCardsPacket last() {
        return last;
    }

    public static List<String> attributeLines() {
        return last == null ? List.of() : last.modifierLines();
    }

    public static void receiveReputation(SyncReputationPacket packet) {
        reputation = packet;
        Minecraft mc = Minecraft.getInstance();
        if (packet.open()) {
            mc.setScreen(new ReputationScreen(packet));
        } else if (mc.screen instanceof ReputationScreen screen) {
            screen.update(packet);
        }
    }

    public static List<String> reputationAttributeLines() {
        if (reputation == null) return List.of();
        ArrayList<String> lines = new ArrayList<>();
        for (SyncReputationPacket.FactionState faction : reputation.factions()) {
            String marker = reputation.activeAlliance() == faction.id() ? " [ALLIED]" : "";
            lines.add(faction.name() + ": " + faction.reputation() + " (" + faction.relation() + ")" + marker);
        }
        return lines;
    }

    private static final class RuntimeEvents {
        @SubscribeEvent
        public void logout(ClientPlayerNetworkEvent.LoggingOut event) {
            openPending = false;
            last = null;
            reputation = null;
        }

        @SubscribeEvent
        public void clientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            while (OPEN.consumeClick()) {
                requestOpen();
            }
        }

        @SubscribeEvent
        public void adminKey(InputEvent.Key event) {
            Minecraft mc = Minecraft.getInstance();
            if (event.getAction() != GLFW.GLFW_PRESS || mc.screen != null || mc.player == null || mc.getConnection() == null) return;
            if (COMPANIONS.matches(event.getKey(), event.getScanCode())) CompanionScreen.open();
            else if (ADMIN.matches(event.getKey(), event.getScanCode()))
                CardNetwork.CHANNEL.sendToServer(new AdminPackets.Request(AdminPackets.ENTER, "", 0));
        }

        @SubscribeEvent
        public void renderSpecialStatus(RenderGuiOverlayEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            SyncCardsPacket state = last;
            if (state == null || mc.options.hideGui || mc.screen instanceof CardScreen) return;
            int lawCount = 0;
            for (String line : state.modifierLines()) if (line.startsWith("[Special Rule]")) lawCount++;
            if (lawCount == 0) return;
            int right = mc.getWindow().getGuiScaledWidth() - 8;
            int y = 8;
            String header = "SPECIAL LAWS: " + lawCount;
            int width = mc.font.width(header) + 12;
            event.getGuiGraphics().fill(right - width, y, right, y + 14, 0xC0181226);
            event.getGuiGraphics().drawString(mc.font, header, right - width + 6, y + 3, 0xFFFFC95C, false);
            y += 16;
            int selectedLaw = Math.floorMod((int) (System.currentTimeMillis() / 2500L), lawCount);
            int lawIndex = 0;
            for (String line : state.modifierLines()) {
                if (!line.startsWith("[Special Rule]")) continue;
                if (lawIndex++ != selectedLaw) continue;
                String law = line.substring("[Special Rule] ".length());
                int colon = law.indexOf(':');
                if (colon > 0) law = "ACTIVE: " + law.substring(0, colon);
                int lawWidth = mc.font.width(law) + 10;
                event.getGuiGraphics().fill(right - lawWidth, y, right, y + 12, 0xC0291738);
                event.getGuiGraphics().drawString(mc.font, law, right - lawWidth + 5, y + 2, 0xFFFF8FE8, false);
                y += 13;
                break;
            }
            for (String status : state.statusLines()) {
                String shown = status.length() > 54 ? status.substring(0, 51) + "..." : status;
                int lineWidth = mc.font.width(shown) + 10;
                event.getGuiGraphics().fill(right - lineWidth, y, right, y + 12, 0xB0101820);
                event.getGuiGraphics().drawString(mc.font, shown, right - lineWidth + 5, y + 2, 0xFFE8EEF3, false);
                y += 13;
                if (y > 86) break;
            }
        }
    }
}
