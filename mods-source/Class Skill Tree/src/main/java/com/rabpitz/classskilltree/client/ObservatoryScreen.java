package com.rabpitz.classskilltree.client;

import com.rabpitz.classskilltree.network.OpenObservatoryPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.List;

public final class ObservatoryScreen extends Screen {
    private static final String[] TABS = {"Waves", "Factions", "Mutations", "Defense"};
    private static final int[] ACCENTS = {0xFF69E5FF, 0xFFFF7777, 0xFFD58BFF, 0xFF72E68D};
    private List<List<String>> pages;
    private int selected, scroll, overflow;
    private int x, y, w, h;

    public ObservatoryScreen(OpenObservatoryPacket packet) {
        super(Component.literal("Siege Observatory"));
        update(packet);
    }

    void update(OpenObservatoryPacket packet) {
        pages = List.of(packet.nextWave(), packet.faction(), packet.mutations(), packet.battlefield());
    }

    @Override
    protected void init() {
        w = Math.min(620, width - 18);
        h = Math.min(360, height - 18);
        x = (width - w) / 2;
        y = (height - h) / 2;
        int footer = y + h - 29;
        addRenderableWidget(Button.builder(Component.literal("Refresh"), ignored ->
                minecraft.player.connection.sendCommand("defenderbuilding observatory refresh"))
                .bounds(x + 12, footer, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Mark target"), ignored ->
                minecraft.player.connection.sendCommand("defenderbuilding observatory mark"))
                .bounds(x + 89, footer, 77, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float frame) {
        renderBackground(g);
        g.fillGradient(x, y, x + w, y + h, 0xFF142231, 0xFF080F18);
        g.fill(x, y, x + w, y + 2, 0xFFBC945A);
        g.drawString(font, title, x + 13, y + 12, 0xFFF8D495, false);
        int tabW = (w - 26) / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            int left = x + 13 + i * tabW;
            g.fill(left, y + 29, left + tabW - 3, y + 52, i == selected ? 0xFF263C51 : 0xFF101C28);
            if (i == selected) g.fill(left, y + 50, left + tabW - 3, y + 52, ACCENTS[i]);
            g.drawCenteredString(font, TABS[i], left + (tabW - 3) / 2, y + 36, i == selected ? ACCENTS[i] : 0xFFBCC7D4);
        }
        int top = y + 59;
        int bottom = y + h - 37;
        int inner = w - 51;
        int content = 0;
        for (String line : pages.get(selected)) content += Math.max(1, font.split(Component.literal(line), inner).size()) * 12 + 8;
        overflow = Math.max(0, content - Math.max(0, bottom - top));
        scroll = Mth.clamp(scroll, 0, overflow);
        if (top < bottom) {
            g.enableScissor(x + 12, top, x + w - 12, bottom);
            int cursor = top - scroll;
            for (String line : pages.get(selected)) {
                var lines = font.split(Component.literal(line), inner);
                int row = lines.size() * 12 + 8;
                if (cursor + row > top && cursor < bottom) {
                    g.fill(x + 13, cursor, x + w - 21, cursor + row - 3, 0xFF152433);
                    g.fill(x + 13, cursor, x + 15, cursor + row - 3, ACCENTS[selected]);
                    int lineY = cursor + 5;
                    for (var text : lines) {
                        g.drawString(font, text, x + 22, lineY, 0xFFE1EBF4, false);
                        lineY += 12;
                    }
                }
                cursor += row;
            }
            g.disableScissor();
            if (overflow > 0) {
                int thumb = Math.max(10, (bottom - top) * (bottom - top) / content);
                int pos = top + scroll * (bottom - top - thumb) / overflow;
                g.fill(x + w - 17, top, x + w - 14, bottom, 0xFF253543);
                g.fill(x + w - 17, pos, x + w - 14, pos + thumb, ACCENTS[selected]);
            }
        }
        super.render(g, mouseX, mouseY, frame);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tabW = (w - 26) / TABS.length;
        if (button == 0 && mouseY >= y + 29 && mouseY < y + 52
                && mouseX >= x + 13 && mouseX < x + 13 + tabW * TABS.length) {
            selected = (int) (mouseX - x - 13) / tabW;
            scroll = 0;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scroll = Mth.clamp(scroll - (int) (delta * 24), 0, overflow);
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
