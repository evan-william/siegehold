package com.rabpitz.siegeeventcard;

import com.rabpitz.classskilltree.client.SkillTreeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

final class CompanionScreen extends Screen {
    private static final List<String> CLASSES = List.of("Random", "Warrior", "Archer", "Mage", "Rogue", "Creature");
    private static final List<String> TABS = List.of("Inventory", "Skills", "Activity");
    private CompanionPackets.State state = new CompanionPackets.State(List.of(), CompanionPackets.Detail.EMPTY, "Loading companions...");
    private int classIndex;
    private int tab;
    private int rosterOffset;
    private int detailOffset;
    private int x, y, w, h, rosterWidth;
    private String name = "";
    private UUID confirmRemove = CompanionPackets.NONE;

    private CompanionScreen() { super(Component.literal("Companions")); }

    static void open() {
        var screen = new CompanionScreen();
        Minecraft.getInstance().setScreen(screen);
        screen.send(CompanionPackets.Action.OPEN, CompanionPackets.NONE, -1);
    }

    static void receive(CompanionPackets.State update) {
        if (Minecraft.getInstance().screen instanceof CompanionScreen screen) {
            if (!screen.state.detail().id().equals(update.detail().id())) screen.detailOffset = 0;
            screen.state = update;
            screen.rebuildWidgets();
        }
    }

    @Override protected void init() {
        w = Math.min(600, width - 16);
        h = Math.min(350, height - 12);
        x = (width - w) / 2;
        y = (height - h) / 2;
        rosterWidth = Math.max(88, Math.min(148, w / 3));
        int left = x + 9;
        int right = x + rosterWidth + 13;
        int contentWidth = x + w - right - 10;
        var field = new EditBox(font, left, y + 29, rosterWidth - 12, 18, Component.literal("Companion name"));
        field.setMaxLength(16);
        field.setFilter(input -> input.matches("[A-Za-z0-9_]*"));
        field.setValue(name);
        field.setHint(Component.literal("Bot name"));
        field.setResponder(input -> name = input);
        addRenderableWidget(field);
        var pick = button(CLASSES.get(classIndex), left, y + 49, rosterWidth - 12, () -> {
            classIndex = (classIndex + 1) % CLASSES.size();
            rebuildWidgets();
        });
        pick.setTooltip(Tooltip.create(Component.literal("Click to choose a main class.")));
        button("Deploy new", left, y + 69, rosterWidth - 12,
                () -> send(CompanionPackets.Action.ADD, CompanionPackets.NONE, -1));

        var entries = state.entries();
        int rows = rosterRows();
        rosterOffset = Math.max(0, Math.min(rosterOffset, entries.size() - rows));
        for (int i = rosterOffset; i < Math.min(entries.size(), rosterOffset + rows); i++) {
            var entry = entries.get(i);
            var select = button((entry.online() ? "+ " : "- ") + entry.name(), left, y + 98 + (i - rosterOffset) * 19,
                    rosterWidth - 12, () -> {
                        confirmRemove = CompanionPackets.NONE;
                        send(CompanionPackets.Action.VIEW, entry.id(), -1);
                    });
            select.active = !entry.id().equals(state.detail().id());
            select.setTooltip(Tooltip.create(Component.literal(entry.name() + " / " + entry.path() + (entry.own() ? " / Your bot" : " / View only"))));
        }
        int tabWidth = contentWidth / 3;
        for (int i = 0; i < TABS.size(); i++) {
            int target = i;
            var selector = button(TABS.get(i), right + i * tabWidth, y + 29, tabWidth - 3, () -> {
                tab = target;
                detailOffset = 0;
                rebuildWidgets();
            });
            selector.active = i != tab;
        }
        var entry = selected();
        if (tab == 1 && entry != null && state.detail().tree() != null && !state.detail().tree().path.isBlank()) {
            button("Open Skill Tree", right, detailsY(), contentWidth, () ->
                    minecraft.setScreen(new SkillTreeScreen(state.detail().tree(), this, entry.name())));
        }
        if (entry != null && entry.own()) {
            int cell = contentWidth / 3;
            button(entry.online() ? "Leave" : "Deploy", right, y + h - 47, cell - 3,
                    () -> send(CompanionPackets.Action.TOGGLE, entry.id(), -1));
            button(entry.free() ? "Free" : "Follow", right + cell, y + h - 47, cell - 3,
                    () -> send(CompanionPackets.Action.MODE, entry.id(), -1));
            button(entry.id().equals(confirmRemove) ? "Confirm" : "Remove", right + cell * 2, y + h - 47, cell - 3, () -> {
                if (entry.id().equals(confirmRemove)) send(CompanionPackets.Action.REMOVE, entry.id(), -1);
                else { confirmRemove = entry.id(); rebuildWidgets(); }
            });
        }
        button("Refresh", left, y + h - 47, rosterWidth - 12,
                () -> send(CompanionPackets.Action.VIEW, state.detail().id(), -1));
    }

    private int rosterRows() { return Math.max(1, (h - 148) / 19); }
    private int detailsY() { return y + 68; }
    private int detailsX() { return x + rosterWidth + 13; }
    private int slotSize() { return Math.min(20, Math.max(17, (x + w - detailsX() - 10) / 9)); }
    private int inventoryRows() { return Math.max(1, (y + h - 51 - detailsY()) / slotSize()); }
    private int textTop() { return detailsY() + (tab == 1 ? 22 : 0); }
    private int rowHeight() { return tab == 1 ? 19 : 12; }
    private int detailRows() { return Math.max(0, (y + h - 50 - textTop()) / rowHeight()); }

    private CompanionPackets.Entry selected() {
        return state.entries().stream().filter(entry -> entry.id().equals(state.detail().id())).findFirst().orElse(null);
    }

    private Button button(String label, int bx, int by, int bw, Runnable run) {
        return addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(label, bw - 6)), ignored -> run.run())
                .bounds(bx, by, bw, 18).build());
    }

    private void send(CompanionPackets.Action action, UUID id, int slot) {
        CardNetwork.CHANNEL.sendToServer(new CompanionPackets.Request(action, id, name,
                CLASSES.get(classIndex).toLowerCase(java.util.Locale.ROOT), slot));
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int change = delta < 0 ? 1 : -1;
        if (mouseX < detailsX()) {
            rosterOffset = Math.max(0, Math.min(state.entries().size() - rosterRows(), rosterOffset + change));
            rebuildWidgets();
        } else {
            int maxScroll = tab == 0 ? (state.detail().items().size() + 8) / 9 - inventoryRows() : lines().size() - detailRows();
            detailOffset = Math.max(0, Math.min(maxScroll, detailOffset + change));
        }
        return true;
    }

    private List<String> lines() {
        if (tab != 1) return state.detail().history();
        var rows = new java.util.ArrayList<String>();
        var detail = state.detail();
        int baseSlots = detail.tree() != null && detail.tree().path.equals("creature") ? 4 : 3;
        for (int i = 0; i < detail.slots().size(); i++) {
            var slot = detail.slots().get(i);
            var hud = slot.hud();
            String kind = i < baseSlots ? "Class " + (i + 1) : "Tree " + (i - baseSlots + 1);
            String status = hud.state().name().toLowerCase(java.util.Locale.ROOT);
            if (hud.remaining() > 0) status += " " + ((hud.remaining() + 19) / 20) + "s";
            if (hud.threshold() > 0) status += " " + hud.count() + "/" + hud.threshold();
            rows.add(kind + "  |  " + slot.name() + "  |  " + status);
        }
        rows.addAll(detail.skills());
        return rows;
    }

    private int slotAt(double mouseX, double mouseY) {
        if (tab != 0 || mouseX < detailsX() || mouseY < detailsY() || mouseY >= y + h - 52) return -1;
        int column = (int) (mouseX - detailsX()) / slotSize();
        int row = (int) (mouseY - detailsY()) / slotSize();
        if (row >= inventoryRows()) return -1;
        int slot = (detailOffset + row) * 9 + column;
        return column < 9 && slot < state.detail().items().size() ? slot : -1;
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int slot = slotAt(mouseX, mouseY);
        var entry = selected();
        if (button == 1 && slot >= 0 && entry != null && entry.own() && !state.detail().items().get(slot).isEmpty()) {
            send(CompanionPackets.Action.ITEM, entry.id(), slot);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(x, y, x + w, y + h, 0xF0142027);
        graphics.fill(x, y, x + w, y + 2, 0xFF78BFAD);
        graphics.fill(x + rosterWidth + 4, y + 26, x + rosterWidth + 5, y + h - 25, 0xFF385561);
        graphics.drawString(font, "Companions", x + 9, y + 11, 0xFFF0C875);
        int contentWidth = x + w - detailsX() - 10;
        graphics.drawString(font, font.plainSubstrByWidth(state.detail().summary(), contentWidth), detailsX(), y + 53, 0xFFB9E8D8);
        int hovered = slotAt(mouseX, mouseY);
        if (tab == 0) {
            var items = state.detail().items();
            int size = slotSize();
            for (int i = detailOffset * 9; i < items.size(); i++) {
                int sx = detailsX() + i % 9 * size, sy = detailsY() + (i / 9 - detailOffset) * size;
                if (sy + size > y + h - 51) break;
                graphics.fill(sx, sy, sx + size - 1, sy + size - 1, i == hovered ? 0xFF355359 : 0xFF23333D);
                var item = items.get(i);
                graphics.renderItem(item, sx + 1, sy + 1);
                graphics.renderItemDecorations(font, item, sx + 1, sy + 1);
            }
        } else {
            var lines = lines();
            int start = Math.min(detailOffset, Math.max(0, lines.size() - detailRows()));
            for (int i = start; i < Math.min(lines.size(), start + detailRows()); i++) {
                int rowY = textTop() + (i - start) * rowHeight();
                int labelX = detailsX();
                if (tab == 1 && i < state.detail().slots().size()) {
                    var slot = state.detail().slots().get(i);
                    String icon = slot.hud().icon();
                    graphics.fill(labelX, rowY, labelX + 18, rowY + 18, 0xFF23333D);
                    if (!icon.isEmpty()) graphics.renderItem(SkillTreeScreen.iconStack(icon, icon), labelX + 1, rowY + 1);
                    labelX += 22;
                }
                graphics.drawString(font, font.plainSubstrByWidth(lines.get(i), contentWidth - (labelX - detailsX())),
                        labelX, rowY + (tab == 1 ? 5 : 0), 0xFFDFE6E9);
            }
        }
        var entry = selected();
        String status = state.message().isBlank() && tab == 0 && entry != null
                ? (entry.own() ? "Right-click an item to ask your bot to bring it." : "Viewing another player's companion.") : state.message();
        graphics.drawString(font, font.plainSubstrByWidth(status, w - 20), x + 9, y + h - 18, 0xFFBCD9CC);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (hovered >= 0 && !state.detail().items().get(hovered).isEmpty()) graphics.renderTooltip(font, state.detail().items().get(hovered), mouseX, mouseY);
        if (tab != 0 && mouseX >= detailsX() && mouseY >= textTop() && mouseY < textTop() + detailRows() * rowHeight()) {
            int start = Math.min(detailOffset, Math.max(0, lines().size() - detailRows()));
            int i = start + (mouseY - textTop()) / rowHeight();
            if (i < lines().size() && (tab == 1 || font.width(lines().get(i)) > contentWidth)) graphics.renderTooltip(font, Component.literal(lines().get(i)), mouseX, mouseY);
        }
    }
}
