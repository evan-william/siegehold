package com.rabpitz.classskilltree.client;

import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.network.CombatPackets.State;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

public final class CombatHud {
    private static final int TILE = 19;
    private static final int GAP = 2;
    private static final int GROUP_GAP = 6;
    private static final int BAR_WIDTH = (TILE + GAP) * 6 - GAP + GROUP_GAP;
    private static final int[] MEDALLION = {6,4,3,2,1,1,0,0,0,0,0,0,0,1,1,2,3,4,6};
    private static final ItemStack[] ICONS = new ItemStack[6];
    private static List<CombatPackets.Slot> slots = List.of();
    private static Level currentLevel;
    private static long receivedAt;
    private static boolean visible;
    private static long souls = -1;
    private static boolean echoDraw;
    private static boolean creature;
    static boolean creature() { return creature; }

    private CombatHud() {}

    public static void receive(CombatPackets.Hud hud) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        changeLevel(level);
        for (int i = 0; i < ICONS.length; i++) {
            String icon = hud.slots().get(i).icon();
            if (slots.isEmpty() || !icon.equals(slots.get(i).icon())) {
                ICONS[i] = icon.isEmpty() ? ItemStack.EMPTY : SkillTreeScreen.iconStack(icon, icon);
            }
        }
        slots = hud.slots();
        souls = hud.souls();
        echoDraw = hud.echoDraw();
        creature = hud.creature();
        visible = slots.stream().anyMatch(s -> s.state() != State.LOCKED && s.state() != State.EMPTY);
        receivedAt = level.getGameTime();
    }

    static boolean echoDrawActive() { return echoDraw; }

    static long soulBalance() { return souls; }

    static boolean tick(Level level) {
        CombatAssetEffects.tick(level);
        boolean changed = currentLevel != level;
        changeLevel(level);
        return changed;
    }

    private static void changeLevel(Level level) {
        if (currentLevel == level) return;
        currentLevel = level;
        slots = List.of();
        visible = false;
        souls = -1;
        echoDraw = false;
        creature = false;
        Arrays.fill(ICONS, ItemStack.EMPTY);
    }

    static void draw(GuiGraphics gui, int width, int height) {
        var mc = Minecraft.getInstance();
        if (!visible || mc.player == null || mc.player.isSpectator() || mc.options.hideGui || width < BAR_WIDTH + 8) return;
        int start = (width - BAR_WIDTH) / 2;
        int hearts = Mth.ceil((mc.player.getMaxHealth() + mc.player.getAbsorptionAmount()) / 20F);
        int y = height - 68 - Math.max(0, hearts - 1) * 5 - (mc.player.isPassenger() ? 10 : 0);
        long now = mc.player.level().getGameTime();
        gui.drawManaged(() -> {
            drawSlots(gui, start, y, now);
            if (souls >= 0)
                gui.drawCenteredString(mc.font, "Souls " + souls, start + 28, y - 19, 0xFF92E8F8);
        });
    }

    private static void drawSlots(GuiGraphics gui, int start, int y, long now) {
        for (int i = 0; i < slots.size(); i++) {
            var slot = slots.get(i);
            int x = start + i * (TILE + GAP) + (i >= (creature ? 4 : 3) ? GROUP_GAP : 0);
            int rgb = switch (slot.state()) {
                case ARMED -> (now / 6 & 1) == 0 ? 0x67EBFF : 0x479EBD;
                case ACTIVE -> (now / 6 & 1) == 0 ? 0xFFD46E : 0xBDA243;
                case PASSIVE -> 0x78E794;
                case COOLDOWN, LOCKED, EMPTY -> 0x506278;
                case READY -> slot.color();
            };
            drawMedallion(gui, x, y, rgb, slot.state() == State.LOCKED || slot.state() == State.EMPTY);
            if (slot.state() == State.LOCKED) {
                drawLock(gui, x + 6, y + 5);
            } else if (!ICONS[i].isEmpty()) {
                gui.pose().pushPose();
                gui.pose().translate(x + 3, y + 2, 0);
                gui.pose().scale(.84F, .84F, 1);
                gui.renderItem(ICONS[i], 0, 0);
                gui.pose().popPose();
            }
            int remaining = Math.max(0, slot.remaining() - (int) Math.max(0L, now - receivedAt));
            if (slot.state() == State.COOLDOWN && remaining > 0) {
                int shade = Mth.ceil((TILE - 2) * Math.min(1F, (float) remaining / Math.max(1, slot.total())));
                for (int row = TILE - 1 - shade; row < TILE - 1; row++) {
                    int inset = MEDALLION[row] + 1;
                    gui.fill(x + inset, y + row, x + TILE - inset, y + row + 1, 0xAE050910);
                }
            }
            if (slot.state() == State.PASSIVE) {
                gui.fill(x + TILE - 6, y + 2, x + TILE - 2, y + 6, 0xFF132C23);
                gui.fill(x + TILE - 5, y + 3, x + TILE - 3, y + 5, 0xFF8BFAAA);
            } else if (slot.state() != State.EMPTY) {
                drawBadge(gui, (creature ? SkillTreeClient.creatureKey(i) : SkillTreeClient.combatKey(i)), x + TILE / 2, y - 7, rgb);
            }
            String status = remaining > 0 && (creature || slot.threshold() == 0)
                    ? ((remaining + 19) / 20) + "s"
                    : slot.threshold() > 0 ? slot.count() + "/" + slot.threshold() : "";
            if (!status.isEmpty()) drawBadge(gui, status, x + TILE / 2, y + 11, 0xFFFFFF);
        }
    }

    private static void drawMedallion(GuiGraphics gui, int x, int y, int rgb, boolean ghost) {
        for (int row = 0; row < TILE; row++) {
            int inset = MEDALLION[row];
            int tone = row >= 11 ? (rgb & 0xFEFEFE) >>> 1 : rgb;
            gui.fill(x + inset, y + row, x + TILE - inset, y + row + 1, 0xFF000000 | tone);
            if (row > 0 && row < TILE - 1) {
                int edge = Math.max(inset + 1, Math.max(MEDALLION[row - 1], MEDALLION[row + 1]));
                int center = ghost ? 0xE1111721 : row < 8 ? 0xF4263541 : 0xF4111D28;
                gui.fill(x + edge, y + row, x + TILE - edge, y + row + 1, center);
            }
        }
    }

    private static void drawLock(GuiGraphics gui, int x, int y) {
        gui.renderOutline(x + 1, y, 5, 5, 0xFF8396AD);
        gui.fill(x, y + 4, x + 7, y + 9, 0xFF8396AD);
        gui.fill(x + 3, y + 5, x + 4, y + 7, 0xFF101B2A);
    }

    private static void drawBadge(GuiGraphics gui, String value, int center, int top, int color) {
        if (value.isEmpty()) return;
        var font = Minecraft.getInstance().font;
        float scale = Mth.clamp((float) (TILE - 3) / Math.max(1, font.width(value)), .47F, .75F);
        String shown = font.plainSubstrByWidth(value, (int) ((TILE - 2) / scale));
        if (shown.isEmpty()) return;
        int half = Mth.ceil(font.width(shown) * scale / 2F);
        gui.fill(center - half, top, center + half, top + 7, 0xF20A111D);
        gui.fill(center - half - 1, top + 1, center + half + 1, top + 6, 0xF20A111D);
        gui.pose().pushPose();
        gui.pose().translate(center, top, 0);
        gui.pose().scale(scale, scale, 1);
        gui.drawCenteredString(font, shown, 0, 0, color);
        gui.pose().popPose();
    }
}
