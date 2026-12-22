package com.rabpitz.siegeeventcard;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

final class SiegeAdminScreen extends Screen {
    private static final int TOP = 15;
    private static final int BODY = 119;
    private static final int ROW = 22;
    private static final List<String> TABS = List.of("Run", "Tools", "Markers", "Cards", "Special laws",
            "Diplomacy", "Raid", "Rare enemies", "Events", "Events now", "Next event");
    private boolean unlocked;
    private String status;
    private String tab = "Run";
    private List<SiegeAdmin.Button> options = List.of();
    private String query = "";
    private EditBox password;
    private EditBox filter;
    private EditBox number;
    private String numberText = "";
    private int page;
    private int pageCount = 1;
    private int left;
    private int panelWidth;
    private final java.util.ArrayList<Button> rows = new java.util.ArrayList<>();
    private List<SiegeAdmin.Button> visible = List.of();
    private Button previous;
    private Button next;

    private SiegeAdminScreen(AdminPackets.State state) {
        super(Component.literal("Siege Admin"));
        unlocked = state.access() == SiegeAdmin.OPEN;
        options = state.buttons();
        status = state.message();
    }

    static void receive(AdminPackets.State state) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof SiegeAdminScreen screen) screen.update(state);
        else if (state.access() == SiegeAdmin.LOCKED) mc.setScreen(new SiegeAdminScreen(state));
    }

    private void update(AdminPackets.State state) {
        status = state.message();
        if (unlocked != (state.access() == SiegeAdmin.OPEN)) {
            unlocked = state.access() == SiegeAdmin.OPEN;
            options = state.buttons();
            rebuildWidgets();
        } else if (!state.buttons().isEmpty()) {
            options = state.buttons();
            updateRows();
        }
    }

    @Override
    protected void init() {
        left = Math.max(12, (width - 660) / 2);
        panelWidth = width - left * 2;
        rows.clear();
        password = null;
        if (!unlocked) {
            int inside = Math.min(250, panelWidth - 30);
            password = new EditBox(font, (width - inside) / 2, height / 2 - 14, inside, 22, Component.literal("Password"));
            password.setMaxLength(96);
            password.setFormatter((text, ignored) -> FormattedCharSequence.forward("*".repeat(text.length()), net.minecraft.network.chat.Style.EMPTY));
            password.setHint(Component.literal("Password"));
            addRenderableWidget(password);
            setInitialFocus(password);
            addRenderableWidget(button("Unlock", (width - 88) / 2, height / 2 + 16, 88, this::unlock));
            return;
        }
        int columns = panelWidth >= 462 ? 6 : 4;
        int tabWidth = (panelWidth - 16) / columns;
        for (int i = 0; i < TABS.size(); i++) {
            String label = TABS.get(i);
            Button selector = button(label, left + 8 + i % columns * tabWidth, 34 + i / columns * 20, tabWidth - 3, () -> {
                tab = label;
                query = "";
                page = 0;
                rebuildWidgets();
            });
            selector.active = !tab.equals(label);
            addRenderableWidget(selector);
        }
        int inputY = 39 + ((TABS.size() + columns - 1) / columns) * 20;
        int numberWidth = Math.min(92, panelWidth / 3);
        filter = new EditBox(font, left + 9, inputY, panelWidth - 24 - numberWidth, 19, Component.literal("Filter actions"));
        filter.setMaxLength(64);
        filter.setValue(query);
        filter.setHint(Component.literal("Filter " + tab.toLowerCase(Locale.ROOT)));
        filter.setResponder(text -> { query = text; page = 0; updateRows(); });
        addRenderableWidget(filter);
        number = new EditBox(font, left + panelWidth - 8 - numberWidth, inputY, numberWidth, 19, Component.literal("Number"));
        number.setMaxLength(5);
        number.setFilter(text -> text.matches("-?[0-9]*"));
        number.setValue(numberText);
        number.setHint(Component.literal("Number"));
        number.setResponder(text -> numberText = text);
        addRenderableWidget(number);

        int gridTop = Math.max(BODY, inputY + 23);
        int perPage = Math.max(1, (height - gridTop - 46) / ROW);
        int gridColumns = panelWidth >= 462 ? 2 : 1;
        int cellWidth = (panelWidth - 16) / gridColumns;
        for (int i = 0; i < perPage * gridColumns; i++) {
            int index = i;
            Button row = button("", left + 8 + i % gridColumns * cellWidth, gridTop + i / gridColumns * ROW,
                    cellWidth - 4, () -> activate(index));
            rows.add(addRenderableWidget(row));
        }
        previous = addRenderableWidget(button("<", left + 8, height - 42, 28, () -> step(-1)));
        next = addRenderableWidget(button(">", left + 42, height - 42, 28, () -> step(1)));
        addRenderableWidget(button("Close", left + panelWidth - 67, height - 42, 60, this::onClose));
        updateRows();
    }

    private Button button(String text, int x, int y, int w, Runnable click) {
        return Button.builder(Component.literal(text), ignored -> click.run()).bounds(x, y, w, 18).build();
    }

    private void updateRows() {
        if (rows.isEmpty() || previous == null || next == null) return;
        String term = query.toLowerCase(Locale.ROOT).strip();
        var matches = options.stream().filter(a -> a.tab().equals(tab))
                .filter(a -> a.title().toLowerCase(Locale.ROOT).contains(term) || a.id().contains(term)).toList();
        pageCount = Math.max(1, (matches.size() + rows.size() - 1) / rows.size());
        page = Math.min(page, pageCount - 1);
        int start = page * rows.size();
        visible = matches.subList(start, Math.min(matches.size(), start + rows.size()));
        for (int i = 0; i < rows.size(); i++) {
            Button row = rows.get(i);
            row.visible = i < visible.size();
            if (!row.visible) continue;
            var action = visible.get(i);
            String label = action.title();
            if (font.width(label) > row.getWidth() - 10)
                label = font.plainSubstrByWidth(label, row.getWidth() - 24) + "...";
            row.setMessage(Component.literal(label));
            row.setTooltip(Tooltip.create(Component.literal(action.title() + (action.hint().isBlank() ? "" : "\n" + action.hint()))));
        }
        previous.active = page > 0;
        next.active = page < pageCount - 1;
    }

    private void step(int amount) {
        page = Math.max(0, Math.min(pageCount - 1, page + amount));
        updateRows();
    }

    private void activate(int index) {
        if (index >= visible.size()) return;
        var action = visible.get(index);
        int value = 0;
        if (action.number()) {
            try { value = Integer.parseInt(numberText); }
            catch (NumberFormatException ex) { status = "Enter a number first."; return; }
        }
        send(AdminPackets.ACT, action.id(), value);
    }

    private void unlock() {
        if (password == null) return;
        String value = password.getValue();
        password.setValue("");
        if (!value.isEmpty()) send(AdminPackets.UNLOCK, value, 0);
    }

    private static void send(int op, String text, int number) {
        CardNetwork.CHANNEL.sendToServer(new AdminPackets.Request(op, text, number));
    }

    @Override
    public void onClose() {
        send(AdminPackets.LEAVE, "", 0);
        super.onClose();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (!unlocked && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            unlock();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        if (!unlocked || delta == 0) return super.mouseScrolled(x, y, delta);
        step(delta < 0 ? 1 : -1);
        return true;
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        gui.fill(left, TOP - 5, width - left, height - 9, 0xED111A26);
        gui.fill(left, TOP - 5, width - left, TOP - 3, 0xFFDEB76B);
        gui.drawCenteredString(font, getTitle(), width / 2, TOP + 3, 0xFFF4D696);
        if (unlocked) {
            gui.drawString(font, tab + "   " + (page + 1) + " / " + pageCount, left + 80, height - 36, 0xFFCCD8E3);
            gui.drawString(font, font.plainSubstrByWidth(status, panelWidth - 16), left + 8, height - 19, 0xFF96E0C4);
        } else {
            gui.drawCenteredString(font, font.plainSubstrByWidth(status, panelWidth - 14), width / 2, height / 2 - 29, 0xFFD3DDE7);
        }
        super.render(gui, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
