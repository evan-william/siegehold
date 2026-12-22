package com.rabpitz.siegeeventcard;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class ReputationScreen extends Screen {
    private static final int BG = 0xF20B0C12;
    private static final int PANEL = 0xEB151923;
    private static final int PANEL_ALT = 0xE71D2230;
    private static final int GOLD = 0xFFFFCF68;
    private static final int IVORY = 0xFFF1E7CF;
    private static final int MUTED = 0xFFA8A090;
    private static final int GREEN = 0xFF71E6A0;
    private static final int RED = 0xFFFF6868;
    private static final int BLUE = 0xFF69C7FF;
    private SyncReputationPacket state;
    private int selectedFaction;
    private int factionScroll;
    private int detailsScroll;
    private int factionContentHeight;
    private int factionViewportHeight;
    private int detailsContentHeight;
    private int detailsViewportHeight;
    private Area factionViewport = Area.ZERO;
    private Area detailsViewport = Area.ZERO;
    private long betrayArmedUntil;
    private final ArrayList<ActionButton> buttons = new ArrayList<>();

    public ReputationScreen(SyncReputationPacket state) {
        super(Component.literal("Kingdom Reputation"));
        this.state = state;
        this.selectedFaction = state.activeAlliance() != 0 ? state.activeAlliance()
                : state.offerFaction() != 0 ? state.offerFaction()
                : state.factions().isEmpty() ? 0 : state.factions().get(0).id();
    }

    public void update(SyncReputationPacket next) {
        this.state = next;
        if (find(selectedFaction) == null && !next.factions().isEmpty()) selectedFaction = next.factions().get(0).id();
    }

    @Override
    protected void init() {
        play(0.45F, 0.82F);
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        gui.fill(0, 0, width, height, 0xE5000000);
        drawBackdrop(gui);
        buttons.clear();
        int margin = width < 620 ? 8 : 22;
        int x = margin;
        int y = 12;
        int w = width - margin * 2;
        int h = height - 24;
        panel(gui, x, y, w, h, BG, GOLD);
        centered(gui, fit("KINGDOM WAR LEDGER", w - 32), width / 2, y + 13, GOLD);
        centered(gui, fit("Faction Reputation and Forbidden Alliances", w - 32), width / 2, y + 29, IVORY);
        gui.fill(x + 16, y + 46, x + w - 16, y + 48, 0xFF6D5630);

        int bodyY = y + 58;
        int footerH = 34;
        int bodyH = Math.max(60, h - 58 - footerH);
        int listW = Mth.clamp(w / 3, 122, 245);
        drawFactionList(gui, x + 12, bodyY, listW, bodyH, mouseX, mouseY);
        drawDetails(gui, x + 20 + listW, bodyY, Math.max(130, w - listW - 32), bodyH, mouseX, mouseY);

        ActionButton attributes = new ActionButton(x + 14, y + h - 28, 118, 20, "Attributes", "attributes", 0);
        ActionButton close = new ActionButton(x + w - 100, y + h - 28, 86, 20, "Close", "close", 0);
        drawButton(gui, attributes, mouseX, mouseY, BLUE);
        drawButton(gui, close, mouseX, mouseY, GOLD);
        super.render(gui, mouseX, mouseY, partialTick);
    }

    private void drawFactionList(GuiGraphics gui, int x, int y, int w, int h, int mouseX, int mouseY) {
        panel(gui, x, y, w, h, PANEL, 0xFF765B34);
        text(gui, "FACTIONS", x + 12, y + 10, GOLD);

        int viewportY = y + 28;
        int viewportH = Math.max(12, h - 70);
        factionViewport = new Area(x + 4, viewportY, w - 8, viewportH);
        factionViewportHeight = viewportH;
        int rowH = 47;
        int rowStep = rowH + 6;
        factionContentHeight = state.factions().size() * rowStep;
        factionScroll = Mth.clamp(factionScroll, 0, Math.max(0, factionContentHeight - factionViewportHeight));

        gui.enableScissor(factionViewport.x, factionViewport.y,
                factionViewport.x + factionViewport.w, factionViewport.y + factionViewport.h);
        int rowY = viewportY - factionScroll;
        for (SyncReputationPacket.FactionState faction : state.factions()) {
            boolean visible = rowY + rowH > viewportY && rowY < viewportY + viewportH;
            if (visible) {
                boolean selected = faction.id() == selectedFaction;
                int accent = factionColor(faction);
                gui.fill(x + 7, rowY, x + w - 9, rowY + rowH, selected ? 0xE0313444 : 0xB51D212C);
                gui.fill(x + 7, rowY, x + 10, rowY + rowH, accent);
                text(gui, fit(faction.name(), w - 38), x + 16, rowY + 7, selected ? IVORY : 0xFFD2CAB8);
                text(gui, fit(faction.relation(), w - 64), x + 16, rowY + 22, accent);
                right(gui, Integer.toString(faction.reputation()), x + w - 16, rowY + 22, accent);
                int barW = Math.max(12, w - 35);
                gui.fill(x + 16, rowY + 37, x + 16 + barW, rowY + 41, 0xFF35323A);
                int fill = Mth.clamp((faction.reputation() + 1000) * barW / 2000, 0, barW);
                gui.fill(x + 16, rowY + 37, x + 16 + fill, rowY + 41, accent);
                buttons.add(new ActionButton(x + 7, Math.max(rowY, viewportY), w - 16,
                        Math.min(rowY + rowH, viewportY + viewportH) - Math.max(rowY, viewportY),
                        faction.name(), "select", faction.id()));
            }
            rowY += rowStep;
        }
        gui.disableScissor();
        drawScrollbar(gui, x + w - 7, viewportY, viewportH,
                factionScroll, factionContentHeight, factionViewportHeight, BLUE);

        int legendY = y + h - 35;
        text(gui, fit("Pact threshold", w - 46), x + 12, legendY, MUTED);
        right(gui, "750", x + w - 12, legendY, GOLD);
        text(gui, fit("One active pact maximum", w - 24), x + 12, legendY + 15, MUTED);
    }
    private void drawDetails(GuiGraphics gui, int x, int y, int w, int h, int mouseX, int mouseY) {
        panel(gui, x, y, w, h, PANEL_ALT, 0xFF765B34);
        SyncReputationPacket.FactionState faction = find(selectedFaction);
        detailsViewport = new Area(x + 3, y + 3, Math.max(1, w - 6), Math.max(1, h - 6));
        detailsViewportHeight = detailsViewport.h;
        if (faction == null) {
            centered(gui, fit("No faction record is available.", w - 28), x + w / 2, y + 30, MUTED);
            detailsContentHeight = detailsViewportHeight;
            detailsScroll = 0;
            return;
        }

        detailsScroll = Mth.clamp(detailsScroll, 0, Math.max(0, detailsContentHeight - detailsViewportHeight));
        gui.enableScissor(detailsViewport.x, detailsViewport.y,
                detailsViewport.x + detailsViewport.w, detailsViewport.y + detailsViewport.h);

        int documentTop = y + 12 - detailsScroll;
        int cursor = documentTop;
        int accent = factionColor(faction);
        text(gui, fit(faction.name().toUpperCase(), w - 32), x + 16, cursor, accent);
        cursor += 16;
        text(gui, fit(faction.commander(), w - 32), x + 16, cursor, IVORY);
        cursor += 16;
        String badge = state.activeAlliance() == faction.id() ? "ACTIVE ALLIANCE"
                : state.offerFaction() == faction.id() ? "ALLIANCE OFFER"
                : faction.enraged() ? "PERMANENTLY ENRAGED" : faction.relation();
        text(gui, fit(badge, w - 32), x + 16, cursor, accent);
        cursor += 18;
        gui.fill(x + 14, cursor, x + w - 14, cursor + 2, 0xFF665137);
        cursor += 12;

        List<String> information = new ArrayList<>();
        information.add("Reputation: " + faction.reputation() + " / 1000");
        information.add("Relation: " + faction.relation());
        if (state.activeAlliance() == faction.id()) {
            information.add("Recruit raid aid chance: 60%");
            information.add("Aid force: 50% of enemy cap plus commander");
            information.add("Below 250 reputation: pact breaks on the next recruit raid");
        } else if (faction.reputation() >= 750 && !faction.enraged()) {
            information.add("Eligible to send or receive an alliance request");
        } else if (!faction.enraged()) {
            information.add("Next alliance threshold: " + Math.max(0, 750 - faction.reputation()));
        }
        for (String line : information) {
            for (net.minecraft.util.FormattedCharSequence wrapped : font.split(Component.literal(line), Math.max(60, w - 38))) {
                gui.drawString(font, wrapped, x + 16, cursor, line.startsWith("Below") ? RED : IVORY, false);
                cursor += 12;
            }
            cursor += 3;
        }

        cursor += 4;
        int innerW = Math.max(88, w - 32);
        boolean twoColumns = innerW >= 210;
        int half = Math.max(88, (innerW - 8) / 2);
        if (state.activeAlliance() == faction.id()) {
            String betray = System.currentTimeMillis() < betrayArmedUntil ? "Confirm Betrayal" : "Betray for Loot";
            if (twoColumns) {
                addAction(gui, x + 16, cursor, half, "Break Pact", "break", faction.id(), mouseX, mouseY, GOLD);
                addAction(gui, x + 24 + half, cursor, half, betray, "betray", faction.id(), mouseX, mouseY, RED);
                cursor += 29;
            } else {
                addAction(gui, x + 16, cursor, innerW, "Break Pact", "break", faction.id(), mouseX, mouseY, GOLD);
                cursor += 27;
                addAction(gui, x + 16, cursor, innerW, betray, "betray", faction.id(), mouseX, mouseY, RED);
                cursor += 29;
            }
        } else if (state.offerFaction() == faction.id()) {
            if (twoColumns) {
                addAction(gui, x + 16, cursor, half, "Accept Pact", "accept", faction.id(), mouseX, mouseY, GREEN);
                addAction(gui, x + 24 + half, cursor, half, "Take Tribute", "reject", faction.id(), mouseX, mouseY, GOLD);
                cursor += 29;
            } else {
                addAction(gui, x + 16, cursor, innerW, "Accept Pact", "accept", faction.id(), mouseX, mouseY, GREEN);
                cursor += 27;
                addAction(gui, x + 16, cursor, innerW, "Take Tribute", "reject", faction.id(), mouseX, mouseY, GOLD);
                cursor += 29;
            }
        } else if (state.activeAlliance() == 0 && faction.reputation() >= 750 && !faction.enraged()) {
            addAction(gui, x + 16, cursor, Math.min(190, innerW), "Send Alliance Request", "request",
                    faction.id(), mouseX, mouseY, BLUE);
            cursor += 29;
        }

        cursor += 5;
        text(gui, "REPUTATION RECORD", x + 16, cursor, GOLD);
        cursor += 15;
        gui.fill(x + 14, cursor, x + w - 14, cursor + 2, 0xFF665137);
        cursor += 10;
        if (state.history().isEmpty()) {
            text(gui, "No diplomatic history yet.", x + 16, cursor, MUTED);
            cursor += 16;
        } else {
            for (String entry : state.history()) {
                for (net.minecraft.util.FormattedCharSequence line : font.split(Component.literal(entry), Math.max(60, w - 38))) {
                    gui.drawString(font, line, x + 16, cursor, IVORY, false);
                    cursor += 12;
                }
                cursor += 4;
            }
        }

        detailsContentHeight = Math.max(detailsViewportHeight, cursor - documentTop + 12);
        gui.disableScissor();
        detailsScroll = Mth.clamp(detailsScroll, 0, Math.max(0, detailsContentHeight - detailsViewportHeight));
        drawScrollbar(gui, x + w - 7, y + 8, Math.max(12, h - 16),
                detailsScroll, detailsContentHeight, detailsViewportHeight, GOLD);
    }
    private void addAction(GuiGraphics gui, int x, int y, int w, String label, String action, int faction,
                           int mouseX, int mouseY, int accent) {
        ActionButton button = new ActionButton(x, y, w, 21, label, action, faction);
        boolean fullyVisible = y >= detailsViewport.y && y + button.h <= detailsViewport.y + detailsViewport.h;
        drawButton(gui, button, mouseX, mouseY, accent, fullyVisible);
    }

    private void drawButton(GuiGraphics gui, ActionButton button, int mouseX, int mouseY, int accent) {
        drawButton(gui, button, mouseX, mouseY, accent, true);
    }

    private void drawButton(GuiGraphics gui, ActionButton button, int mouseX, int mouseY, int accent,
                            boolean interactive) {
        boolean hover = interactive && button.contains(mouseX, mouseY);
        gui.fill(button.x, button.y, button.x + button.w, button.y + button.h, hover ? 0xFF343A49 : 0xFF202633);
        gui.fill(button.x, button.y, button.x + button.w, button.y + 1, hover ? IVORY : accent);
        gui.fill(button.x, button.y + button.h - 1, button.x + button.w, button.y + button.h, accent);
        centered(gui, fit(button.label, button.w - 8), button.x + button.w / 2, button.y + 7, IVORY);
        if (interactive) buttons.add(button);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        for (ActionButton action : buttons) {
            if (!action.contains(mouseX, mouseY)) continue;
            play(0.42F, 1.05F);
            switch (action.action) {
                case "select" -> {
                    selectedFaction = action.faction;
                    detailsScroll = 0;
                    betrayArmedUntil = 0L;
                }
                case "close" -> onClose();
                case "attributes" -> openAttributes();
                case "betray" -> {
                    if (System.currentTimeMillis() >= betrayArmedUntil) {
                        betrayArmedUntil = System.currentTimeMillis() + 5000L;
                    } else {
                        send(action.action, action.faction);
                        betrayArmedUntil = 0L;
                    }
                }
                default -> send(action.action, action.faction);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int amount = (int) (delta * 22);
        if (factionViewport.contains(mouseX, mouseY)) {
            factionScroll = Mth.clamp(factionScroll - amount, 0,
                    Math.max(0, factionContentHeight - factionViewportHeight));
        } else {
            detailsScroll = Mth.clamp(detailsScroll - amount, 0,
                    Math.max(0, detailsContentHeight - detailsViewportHeight));
        }
        return true;
    }

    private void send(String action, int faction) {
        CardNetwork.CHANNEL.sendToServer(new ReputationActionPacket(action, faction));
    }

    private void openAttributes() {
        try {
            Class<?> client = Class.forName("com.rabpitz.attributeskilltreeview.client.AttributeViewClient");
            Method method = client.getMethod("openScreen");
            method.invoke(null);
        } catch (Throwable ignored) {
            onClose();
        }
    }

    private SyncReputationPacket.FactionState find(int id) {
        for (SyncReputationPacket.FactionState faction : state.factions()) if (faction.id() == id) return faction;
        return null;
    }

    private static int factionColor(SyncReputationPacket.FactionState faction) {
        if (faction.enraged() || faction.reputation() < -200) return RED;
        if (faction.reputation() >= 750) return GOLD;
        if (faction.reputation() >= 200) return GREEN;
        return MUTED;
    }

    private void drawBackdrop(GuiGraphics gui) {
        for (int i = 0; i < 72; i++) {
            int px = Math.floorMod(i * 131, Math.max(1, width));
            int py = Math.floorMod(i * 71, Math.max(1, height));
            gui.fill(px, py, px + 1, py + 1, i % 7 == 0 ? 0xAAFFCF68 : 0x554F637B);
        }
    }

    private static void panel(GuiGraphics gui, int x, int y, int w, int h, int fill, int border) {
        gui.fill(x + 4, y, x + w - 4, y + h, fill);
        gui.fill(x, y + 4, x + w, y + h - 4, fill);
        gui.fill(x + 4, y, x + w - 4, y + 2, border);
        gui.fill(x + 4, y + h - 2, x + w - 4, y + h, border);
        gui.fill(x, y + 4, x + 2, y + h - 4, border);
        gui.fill(x + w - 2, y + 4, x + w, y + h - 4, border);
    }

    private void text(GuiGraphics gui, String value, int x, int y, int color) {
        gui.drawString(font, value, x, y, color, false);
    }

    private void centered(GuiGraphics gui, String value, int x, int y, int color) {
        gui.drawString(font, value, x - font.width(value) / 2, y, color, false);
    }

    private void right(GuiGraphics gui, String value, int x, int y, int color) {
        gui.drawString(font, value, x - font.width(value), y, color, false);
    }

    private String fit(String value, int maxWidth) {
        if (font.width(value) <= maxWidth) return value;
        return font.plainSubstrByWidth(value, Math.max(12, maxWidth - font.width("..."))) + "...";
    }

    private void drawScrollbar(GuiGraphics gui, int x, int y, int h, int value,
                               int contentH, int viewportH, int accent) {
        int trackH = Math.max(8, h);
        int max = Math.max(0, contentH - viewportH);
        gui.fill(x, y, x + 3, y + trackH, 0x9935323A);
        if (max <= 0) {
            gui.fill(x, y, x + 3, y + trackH, 0xAA665B4D);
            return;
        }
        int thumbH = Mth.clamp(trackH * viewportH / Math.max(viewportH, contentH), 14, trackH);
        int thumbY = y + (trackH - thumbH) * Mth.clamp(value, 0, max) / max;
        gui.fill(x, thumbY, x + 3, thumbY + thumbH, accent);
    }

    private void play(float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.playSound(SoundEvents.UI_BUTTON_CLICK.get(), volume, pitch);
    }

    private record Area(int x, int y, int w, int h) {
        private static final Area ZERO = new Area(0, 0, 0, 0);

        boolean contains(double px, double py) {
            return px >= x && px <= x + w && py >= y && py <= y + h;
        }
    }

    private record ActionButton(int x, int y, int w, int h, String label, String action, int faction) {
        boolean contains(double px, double py) {
            return px >= x && px <= x + w && py >= y && py <= y + h;
        }
    }
}
