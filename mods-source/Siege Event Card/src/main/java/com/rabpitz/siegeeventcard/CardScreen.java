package com.rabpitz.siegeeventcard;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public final class CardScreen extends Screen {
    private static final int INK = 0xFF07090E;
    private static final int PARCHMENT = 0xFFF0E2BD;
    private static final int MUTED = 0xFFB9B095;
    private static final int GOLD = 0xFFE5B94F;
    private static final int RED = 0xFFD6574D;

    private final SyncCardsPacket state;
    private final boolean playOpeningSound;
    private final int[] cardScroll = new int[4];
    private final int[] cardMaxScroll = new int[4];
    private int scroll;
    private int contentHeight;
    private int hoveredCard = -1;
    private Rect closeRect = Rect.ZERO;

    public CardScreen(SyncCardsPacket state) {
        this(state, 0, true);
    }

    public CardScreen(SyncCardsPacket state, int scroll, boolean playOpeningSound) {
        this(state, scroll, null, playOpeningSound);
    }

    public CardScreen(SyncCardsPacket state, int scroll, int[] cardScroll, boolean playOpeningSound) {
        super(Component.literal("Siege Event Cards"));
        this.state = state;
        this.scroll = Math.max(0, scroll);
        if (cardScroll != null) {
            System.arraycopy(cardScroll, 0, this.cardScroll, 0, Math.min(this.cardScroll.length, cardScroll.length));
        }
        this.playOpeningSound = playOpeningSound;
    }

    int scrollPosition() {
        return scroll;
    }

    int[] cardScrollPositions() {
        return cardScroll.clone();
    }

    @Override
    protected void init() {
        clearWidgets();
        closeRect = new Rect(width - 32, 12, 20, 20);
        if (playOpeningSound) play(state.cards().stream().allMatch(card -> card.deck() == CardDeck.SPECIAL) ? "special" : "open", 0.85F, 1.0F);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawBackdrop(g);
        drawHeader(g, mouseX, mouseY);
        if (state.active()) {
            drawDraft(g, mouseX, mouseY);
        } else {
            drawChronicle(g, mouseX, mouseY);
        }
        drawFooter(g);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        if (closeRect.contains(mouseX, mouseY)) {
            play("close", 0.7F, 1.0F);
            onClose();
            return true;
        }
        if (state.active() && mouseY >= 54 && mouseY < height - 54) {
            Layout layout = layout();
            for (int i = 0; i < state.cards().size() && i < 4; i++) {
                Rect card = layout.card(i);
                if (card.contains(mouseX, mouseY)) {
                    CardNetwork.CHANNEL.sendToServer(new VoteCardPacket(state.draftId(), state.cards().get(i).id()));
                    play("select", 0.85F, 1.0F + i * 0.04F);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int direction = -(int) Math.signum(delta);
        if (state.active()) {
            Layout layout = layout();
            for (int i = 0; i < state.cards().size() && i < 4; i++) {
                if (!layout.card(i).contains(mouseX, mouseY)) continue;
                int previous = cardScroll[i];
                cardScroll[i] = Mth.clamp(cardScroll[i] + direction * 22, 0, cardMaxScroll[i]);
                if (cardScroll[i] != previous) return true;
                break;
            }
        }
        int viewport = Math.max(80, height - 126);
        scroll = Mth.clamp(scroll + direction * 28, 0, Math.max(0, contentHeight - viewport));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void drawBackdrop(GuiGraphics g) {
        g.fillGradient(0, 0, width, height, 0xFF090A0F, 0xFF121019);
        for (int i = 0; i < 84; i++) {
            int x = Math.floorMod(i * 127 + 43, Math.max(1, width));
            int y = Math.floorMod(i * 61 + 19, Math.max(1, height));
            int color = i % 11 == 0 ? 0x554F89A8 : i % 7 == 0 ? 0x554D365C : 0x33202938;
            g.fill(x, y, x + 1, y + 1, color);
        }
        g.fillGradient(0, 0, width, 52, 0xEE050609, 0x99050609);
        g.fillGradient(0, height - 48, width, height, 0x66050609, 0xEE050609);
        drawRuneLine(g, 34, 50, width - 34, 0x886A5330);
    }

    private void drawHeader(GuiGraphics g, int mouseX, int mouseY) {
        boolean special = state.active() && !state.cards().isEmpty() && state.cards().stream().allMatch(card -> card.deck() == CardDeck.SPECIAL);
        String eyebrow = special ? "SPECIAL DECK" : state.active() ? "WAR COUNCIL" : "RUN CHRONICLE";
        int accent = special ? rarityColor(highestRarity()) : GOLD;
        g.drawCenteredString(font, Component.literal(eyebrow), width / 2, 10, accent);
        String heading = state.active() ? "FATE OF WAVE " + state.wave() : "THE LEDGER OF FATE";
        g.drawCenteredString(font, Component.literal(heading), width / 2, 25, PARCHMENT);
        if (state.active()) {
            g.drawCenteredString(font, Component.literal("Choose one law. Every defender must agree."), width / 2, 38, MUTED);
        }
        int closeColor = closeRect.contains(mouseX, mouseY) ? 0xFFFFFFFF : 0xFF9A8A70;
        drawDiamond(g, closeRect.x + 10, closeRect.y + 10, 10, closeColor, 0xCC171219);
        g.drawCenteredString(font, Component.literal("x"), closeRect.x + 10, closeRect.y + 7, closeColor);
    }

    private void drawDraft(GuiGraphics g, int mouseX, int mouseY) {
        Layout layout = layout();
        hoveredCard = -1;
        g.enableScissor(0, 54, width, height - 54);
        for (int i = 0; i < state.cards().size() && i < 4; i++) {
            Rect rect = layout.card(i);
            boolean hover = mouseY >= 54 && mouseY < height - 54 && rect.contains(mouseX, mouseY);
            if (hover) hoveredCard = i;
            drawCard(g, state.cards().get(i), rect, i, hover);
        }
        g.disableScissor();
        contentHeight = layout.contentHeight;
    }

    private void drawCard(GuiGraphics g, EventCard card, Rect r, int index, boolean hover) {
        int rarity = rarityColor(card.rarity());
        int pulse = pulseColor(rarity, index);
        beveled(g, r.x + 4, r.y + 6, r.w, r.h, 0x99000000, 0x00000000, 9);
        if (card.deck() == CardDeck.SPECIAL) drawSpecialAura(g, r, pulse);
        beveled(g, r.x, r.y, r.w, r.h, pulse, hover ? 0xF0201822 : 0xF0141219, 9);
        beveled(g, r.x + 3, r.y + 3, r.w - 6, r.h - 6, 0xFF4C402B, 0xED0B0C11, 7);
        drawCornerOrnaments(g, r, rarity);
        drawDiamond(g, r.x + r.w / 2, r.y + 17, 13, rarity, 0xFF111017);
        g.drawCenteredString(font, Component.literal(roman(index + 1)), r.x + r.w / 2, r.y + 14, PARCHMENT);

        int y = r.y + 34;
        if (card.deck() == CardDeck.SPECIAL) {
            int badgeW = Math.min(r.w - 28, font.width("SPECIAL LAW") + 20);
            ribbon(g, r.x + (r.w - badgeW) / 2, y, badgeW, 14, rarity);
            g.drawCenteredString(font, Component.literal("SPECIAL LAW"), r.x + r.w / 2, y + 3, 0xFF0A080B);
            y += 19;
        }
        List<String> titleLines = wrap(card.name(), r.w - 26, 2);
        for (String line : titleLines) {
            g.drawCenteredString(font, Component.literal(line), r.x + r.w / 2, y, PARCHMENT);
            y += 10;
        }
        g.drawCenteredString(font, Component.literal(card.rarity().toUpperCase()), r.x + r.w / 2, y + 2, rarity);
        y += 17;
        drawRuneLine(g, r.x + 14, y, r.x + r.w - 14, 0xAA6E6043);
        y += 7;

        int bodyTop = y;
        int bottom = r.y + r.h - 35;
        List<CardLine> body = new ArrayList<>();
        for (String line : wrap(card.flavor(), r.w - 30, 8)) body.add(new CardLine(line, MUTED, true, 10));
        body.add(CardLine.spacer(4));
        if (card.deck() == CardDeck.SPECIAL && card.specialRule() != SpecialRule.NONE) {
            for (String line : wrap(card.specialRule().description(), r.w - 30, 12)) body.add(new CardLine(line, 0xFFFFD87A, false, 10));
            body.add(CardLine.spacer(3));
        }
        for (CardEffect effect : card.effects()) {
            int color = effect.amount() < 0 || effect.type().name().startsWith("ENEMY_") || effect.type().name().startsWith("COMMANDER_") ? 0xFFFF8E82 : 0xFF86E7B1;
            for (String line : wrap(glyph(effect) + " " + effect.describe(), r.w - 30, 12)) body.add(new CardLine(line, color, false, 10));
            body.add(CardLine.spacer(2));
        }

        int bodyHeight = body.stream().mapToInt(CardLine::height).sum();
        int viewportHeight = Math.max(1, bottom - bodyTop);
        cardMaxScroll[index] = Math.max(0, bodyHeight - viewportHeight);
        cardScroll[index] = Mth.clamp(cardScroll[index], 0, cardMaxScroll[index]);
        int bodyY = bodyTop - cardScroll[index];
        g.enableScissor(r.x + 8, Math.max(0, bodyTop), r.x + r.w - 8, Math.min(height, bottom));
        for (CardLine line : body) {
            if (!line.text().isEmpty() && bodyY + line.height() > bodyTop && bodyY < bottom) {
                if (line.centered()) {
                    g.drawCenteredString(font, Component.literal(line.text()), r.x + r.w / 2, bodyY, line.color());
                } else {
                    g.drawString(font, line.text(), r.x + 12, bodyY, line.color(), false);
                }
            }
            bodyY += line.height();
        }
        g.disableScissor();
        drawCardScrollbar(g, r.x + r.w - 8, bodyTop, viewportHeight, bodyHeight, cardScroll[index], rarity);

        int votes = index < state.counts().length ? state.counts()[index] : 0;
        ribbon(g, r.x + 12, r.y + r.h - 28, r.w - 24, 18, hover ? rarity : 0xFF77613A);
        String vote = hover ? "VOTE FOR THIS CARD" : votes + (votes == 1 ? " VOTE" : " VOTES");
        g.drawCenteredString(font, Component.literal(vote), r.x + r.w / 2, r.y + r.h - 23, hover ? 0xFF09080B : PARCHMENT);
    }

    private void drawChronicle(GuiGraphics g, int mouseX, int mouseY) {
        int margin = Math.max(14, width / 18);
        int gap = 14;
        int panelW = width < 650 ? width - margin * 2 : (width - margin * 2 - gap) / 2;
        int x1 = margin;
        int x2 = width < 650 ? margin : x1 + panelW + gap;
        int y1 = 66 - scroll;
        int lawsHeight = sectionHeight(state.modifierLines(), panelW - 28, "ACTIVE LAWS");
        drawLedger(g, x1, y1, panelW, lawsHeight, "ACTIVE LAWS", state.modifierLines(), 0xFF8BC6D9);
        int historyY = width < 650 ? y1 + lawsHeight + gap : y1;
        int historyHeight = sectionHeight(state.history(), panelW - 28, "ENACTED FATES");
        drawLedger(g, x2, historyY, panelW, historyHeight, "ENACTED FATES", state.history(), GOLD);
        contentHeight = width < 650 ? lawsHeight + historyHeight + gap + 20 : Math.max(lawsHeight, historyHeight) + 20;
    }

    private void drawLedger(GuiGraphics g, int x, int y, int w, int h, String heading, List<String> lines, int accent) {
        beveled(g, x, y, w, h, 0xFF615234, 0xE7101015, 8);
        drawCornerOrnaments(g, new Rect(x, y, w, h), accent);
        ribbon(g, x + 18, y + 12, Math.min(w - 36, font.width(heading) + 30), 16, accent);
        g.drawString(font, heading, x + 29, y + 16, 0xFF09090D, false);
        int lineY = y + 40;
        if (lines.isEmpty()) {
            g.drawString(font, "No fate has been written here.", x + 14, lineY, MUTED, false);
            return;
        }
        for (String entry : lines) {
            g.fill(x + 14, lineY + 2, x + 17, lineY + 5, accent);
            for (String line : wrap(entry, w - 38, 8)) {
                g.drawString(font, line, x + 23, lineY, 0xFFE0D8C2, false);
                lineY += 10;
            }
            lineY += 5;
        }
    }

    private void drawFooter(GuiGraphics g) {
        if (!state.notice().isBlank()) g.drawCenteredString(font, Component.literal(fit(state.notice(), width - 24)), width / 2, height - 31, 0xFF9FD9E6);
        String line = state.active() ? (state.myVote().isBlank() ? "Your seal has not been placed." : "Your seal: " + state.myVote()) : "Press H during a sealed checkpoint to vote.";
        g.drawCenteredString(font, Component.literal(fit(line, width - 24)), width / 2, height - 17, state.myVote().isBlank() ? MUTED : GOLD);
    }

    private Layout layout() {
        int count = Math.min(4, state.cards().size());
        int columns = width >= 338 ? 2 : 1;
        int gap = width >= 820 ? 14 : 10;
        int usable = width - 28 - gap * (columns - 1);
        int cardW = Math.min(224, Math.max(150, usable / columns));
        int rows = Math.max(1, (count + columns - 1) / columns);
        int availableH = height - 120;
        int cardH = rows == 1 ? Mth.clamp(availableH, 190, 292) : Mth.clamp((availableH - gap) / rows, 154, 220);
        int totalW = columns * cardW + (columns - 1) * gap;
        int startX = (width - totalW) / 2;
        return new Layout(startX, 64 - scroll, cardW, cardH, gap, columns, rows, rows * cardH + (rows - 1) * gap);
    }

    private int sectionHeight(List<String> values, int wrapWidth, String heading) {
        int lines = 0;
        for (String value : values) lines += Math.max(1, wrap(value, wrapWidth, 8).size()) + 1;
        return Math.max(94, 54 + lines * 10);
    }

    private void drawSpecialAura(GuiGraphics g, Rect r, int color) {
        int alpha = 0x33000000 | (color & 0x00FFFFFF);
        g.fill(r.x - 4, r.y + 13, r.x, r.y + r.h - 13, alpha);
        g.fill(r.x + r.w, r.y + 13, r.x + r.w + 4, r.y + r.h - 13, alpha);
        g.fill(r.x + 13, r.y - 4, r.x + r.w - 13, r.y, alpha);
        g.fill(r.x + 13, r.y + r.h, r.x + r.w - 13, r.y + r.h + 4, alpha);
    }

    private void drawCardScrollbar(GuiGraphics g, int x, int y, int viewportHeight, int bodyHeight, int offset, int color) {
        if (bodyHeight <= viewportHeight || viewportHeight < 8) return;
        g.fill(x, y, x + 2, y + viewportHeight, 0x553F3A32);
        int thumbHeight = Math.max(10, viewportHeight * viewportHeight / bodyHeight);
        int maxOffset = Math.max(1, bodyHeight - viewportHeight);
        int thumbY = y + (viewportHeight - thumbHeight) * offset / maxOffset;
        g.fill(x, thumbY, x + 2, thumbY + thumbHeight, color);
    }

    private void drawCornerOrnaments(GuiGraphics g, Rect r, int color) {
        int s = Math.min(12, Math.max(7, r.w / 16));
        g.fill(r.x + 3, r.y + 3, r.x + 3 + s, r.y + 5, color);
        g.fill(r.x + 3, r.y + 3, r.x + 5, r.y + 3 + s, color);
        g.fill(r.x + r.w - 3 - s, r.y + 3, r.x + r.w - 3, r.y + 5, color);
        g.fill(r.x + r.w - 5, r.y + 3, r.x + r.w - 3, r.y + 3 + s, color);
        g.fill(r.x + 3, r.y + r.h - 5, r.x + 3 + s, r.y + r.h - 3, color);
        g.fill(r.x + 3, r.y + r.h - 3 - s, r.x + 5, r.y + r.h - 3, color);
        g.fill(r.x + r.w - 3 - s, r.y + r.h - 5, r.x + r.w - 3, r.y + r.h - 3, color);
        g.fill(r.x + r.w - 5, r.y + r.h - 3 - s, r.x + r.w - 3, r.y + r.h - 3, color);
    }

    private void beveled(GuiGraphics g, int x, int y, int w, int h, int border, int fill, int cut) {
        cut = Math.min(cut, Math.min(w, h) / 3);
        g.fill(x + cut, y, x + w - cut, y + h, border);
        g.fill(x, y + cut, x + w, y + h - cut, border);
        g.fill(x + cut - 1, y + 1, x + w - cut + 1, y + h - 1, fill);
        g.fill(x + 1, y + cut - 1, x + w - 1, y + h - cut + 1, fill);
    }

    private void ribbon(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 5, y, x + w - 5, y + h, color);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, color);
        g.fill(x, y + 4, x + w, y + h - 4, color);
    }

    private void drawDiamond(GuiGraphics g, int cx, int cy, int size, int border, int fill) {
        for (int i = 0; i < size; i++) {
            int half = Math.min(i, size - 1 - i);
            int y = cy - size / 2 + i;
            g.fill(cx - half - 1, y, cx + half + 2, y + 1, border);
            if (half > 1) g.fill(cx - half, y, cx + half + 1, y + 1, fill);
        }
    }

    private void drawRuneLine(GuiGraphics g, int x1, int y, int x2, int color) {
        int mid = (x1 + x2) / 2;
        g.fill(x1, y, mid - 10, y + 1, color);
        g.fill(mid + 10, y, x2, y + 1, color);
        drawDiamond(g, mid, y, 7, color, 0xFF0A090D);
    }

    private int pulseColor(int color, int slot) {
        double pulse = 0.78D + 0.22D * Math.sin((System.currentTimeMillis() + slot * 190L) / 320.0D);
        int r = (int) (((color >> 16) & 255) * pulse);
        int g = (int) (((color >> 8) & 255) * pulse);
        int b = (int) ((color & 255) * pulse);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private String highestRarity() {
        String best = "Common";
        for (EventCard card : state.cards()) if (rarityRank(card.rarity()) > rarityRank(best)) best = card.rarity();
        return best;
    }

    private static int rarityColor(String rarity) {
        return switch (rarity) {
            case "Infernal" -> 0xFFFF3B2F;
            case "Mythic" -> 0xFFFF64D8;
            case "Epic" -> 0xFFC78BFF;
            case "Rare" -> 0xFF5FC5FF;
            case "Uncommon" -> 0xFF75E98A;
            default -> 0xFFE8E1D1;
        };
    }

    private static int rarityRank(String rarity) {
        return switch (rarity) { case "Infernal" -> 5; case "Mythic" -> 4; case "Epic" -> 3; case "Rare" -> 2; case "Uncommon" -> 1; default -> 0; };
    }

    private String glyph(CardEffect effect) {
        return effect.amount() < 0 || effect.type().name().startsWith("ENEMY_") ? "!" : "+";
    }

    private List<String> wrap(String text, int maxWidth, int maxLines) {
        ArrayList<String> out = new ArrayList<>();
        if (text == null || text.isBlank()) return out;
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String next = line.length() == 0 ? word : line + " " + word;
            if (font.width(next) > maxWidth && line.length() > 0) {
                out.add(fit(line.toString(), maxWidth));
                line.setLength(0);
                if (out.size() >= maxLines) return out;
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0 && out.size() < maxLines) out.add(fit(line.toString(), maxWidth));
        return out;
    }

    private String fit(String text, int maxWidth) {
        if (font.width(text) <= maxWidth) return text;
        return font.plainSubstrByWidth(text, Math.max(8, maxWidth - font.width("..."))) + "...";
    }

    private void play(String sound, float volume, float pitch) {
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.get(), Math.min(volume, 0.6F), pitch);
        }
    }

    private static String roman(int value) {
        return switch (value) { case 1 -> "I"; case 2 -> "II"; case 3 -> "III"; default -> "IV"; };
    }

    private record Rect(int x, int y, int w, int h) {
        static final Rect ZERO = new Rect(0, 0, 0, 0);
        boolean contains(double px, double py) { return px >= x && px <= x + w && py >= y && py <= y + h; }
    }

    private record CardLine(String text, int color, boolean centered, int height) {
        static CardLine spacer(int height) { return new CardLine("", 0, false, height); }
    }

    private record Layout(int startX, int startY, int cardW, int cardH, int gap, int columns, int rows, int contentHeight) {
        Rect card(int index) { return new Rect(startX + index % columns * (cardW + gap), startY + index / columns * (cardH + gap), cardW, cardH); }
    }
}
