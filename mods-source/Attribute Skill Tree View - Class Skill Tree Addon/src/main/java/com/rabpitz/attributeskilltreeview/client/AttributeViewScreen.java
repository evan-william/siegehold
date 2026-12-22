package com.rabpitz.attributeskilltreeview.client;

import com.rabpitz.attributeskilltreeview.compat.SkillTreeSnapshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class AttributeViewScreen extends Screen {
    private static final int BG = 0xF20B0C12;
    private static final int PANEL = 0xE8171A22;
    private static final int PANEL_SOFT = 0xD51D222C;
    private static final int LINE = 0xFF765B34;
    private static final int CYAN = 0xFF69C7FF;
    private static final int GOLD = 0xFFFFCF68;
    private static final int GREEN = 0xFF77F27A;
    private static final int RED = 0xFFFF6B6B;
    private static final int WHITE = 0xFFE8F1FF;
    private static final int MUTED = 0xFF8EA2B8;

    private SkillTreeSnapshot snapshot = SkillTreeSnapshot.empty();
    private int statRefreshTicks;

    @Override
    public void tick(){
        super.tick();
        if(++statRefreshTicks%10==0)snapshot=SkillTreeSnapshot.read();
    }
    private int scroll;
    private int contentHeight;
    private int contentViewportH;
    private Rect refreshRect = Rect.ZERO;
    private Rect closeRect = Rect.ZERO;
    private Rect attributesRect = Rect.ZERO;
    private Rect reputationRect = Rect.ZERO;
    private boolean openingSoundPlayed;

    public AttributeViewScreen() {
        super(Component.literal("Skill Tree Attributes"));
    }

    @Override
    protected void init() {
        this.snapshot = SkillTreeSnapshot.read();
        requestEventCardRefresh();
        int panelW = Math.max(160, Math.min(520, this.width - 16));
        int x = this.width / 2 - panelW / 2;
        int y = this.height - 64;
        refreshRect = new Rect(x, y, Math.min(120, Math.max(84, panelW / 3)), 24);
        closeRect = new Rect(x + panelW - refreshRect.w, y, refreshRect.w, 24);
        reputationRect = new Rect(Math.max(10, x + 10), 78, 38, 38);
        if (!openingSoundPlayed) {
            openingSoundPlayed = true;
            playUiSound("open", 0.7F, 1.0F);
        }
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gui);
        gui.fill(0, 0, this.width, this.height, 0xE8000000);
        drawStars(gui);

        int margin = this.width < 520 ? 8 : 24;
        int outerX = margin;
        int outerY = 14;
        int outerW = this.width - margin * 2;
        int outerH = this.height - 50;
        fillBevel(gui, outerX, outerY, outerW, outerH, 10, BG);
        bevelFrame(gui, outerX, outerY, outerW, outerH, 10, LINE);

        drawCentered(gui, fit("KINGDOM CHARACTER LEDGER", outerW - 36), this.width / 2, outerY + 15, GOLD);
        drawCentered(gui, fit("Attributes, passive techniques, war laws and faction standing", outerW - 36),
                this.width / 2, outerY + 34, WHITE);
        gui.fill(outerX + 20, outerY + 50, outerX + outerW - 20, outerY + 53, LINE);

        int railX = outerX + 10;
        int railY = outerY + 66;
        boolean wideRail = outerW >= 620;
        int railW = wideRail ? 112 : 38;
        attributesRect = new Rect(railX, railY, railW, 38);
        reputationRect = new Rect(railX, railY + 46, railW, 38);
        drawLedgerTab(gui, attributesRect, "A", "Attributes", true, wideRail, mouseX, mouseY);
        drawLedgerTab(gui, reputationRect, "R", "Reputation", false, wideRail, mouseX, mouseY);

        int contentX = railX + railW + 12;
        int contentY = outerY + 68;
        int contentW = Math.max(96, outerX + outerW - 12 - contentX);
        int viewportH = Math.max(28, outerH - 122);
        contentViewportH = viewportH;
        gui.enableScissor(contentX, contentY, contentX + contentW, contentY + viewportH);
        int y = contentY - scroll;
        if (!snapshot.loaded || snapshot.path.isBlank()) {
            y = drawEmpty(gui, contentX, y, contentW);
        } else {
            y = drawHeader(gui, contentX, y, contentW);
            y += 12;
            y = drawTierBonus(gui, contentX, y, contentW);
            if (!snapshot.specializationTitle.isBlank()) {
                y += 12;
                y = drawSpecialization(gui, contentX, y, contentW);
            }
            y += 12;
            y = drawPassives(gui, contentX, y, contentW);
            y += 12;
            y = drawWaveCards(gui, contentX, y, contentW);
            y += 12;
            y = drawStats(gui, contentX, y, contentW);
        }
        gui.disableScissor();

        contentHeight = Math.max(0, y - (contentY - scroll));
        scroll = Mth.clamp(scroll, 0, Math.max(0, contentHeight - contentViewportH));
        drawScrollbar(gui, contentX + contentW - 6, contentY, viewportH);
        drawRpgButton(gui, refreshRect, "Refresh", refreshRect.contains(mouseX, mouseY), CYAN);
        drawRpgButton(gui, closeRect, "Close", closeRect.contains(mouseX, mouseY), GOLD);
        if (!wideRail) {
            if (attributesRect.contains(mouseX, mouseY)) {
                gui.renderTooltip(this.font, Component.literal("Attributes"), mouseX, mouseY);
            } else if (reputationRect.contains(mouseX, mouseY)) {
                gui.renderTooltip(this.font, Component.literal("Reputation"), mouseX, mouseY);
            }
        }
        super.render(gui, mouseX, mouseY, partialTick);
    }

    private int drawEmpty(GuiGraphics gui, int x, int y, int w) {
        fillBevel(gui, x, y, w, 124, 6, PANEL);
        frame(gui, x, y, w, 124, LINE);
        drawCentered(gui, "No Skill Tree Data", x + w / 2, y + 22, RED);
        drawCentered(gui, "Open or refresh Class Skill Tree once, then return here.", x + w / 2, y + 48, WHITE);
        drawCentered(gui, "If the Skill Tree mod is not installed, this addon stays safely idle.", x + w / 2, y + 68, MUTED);
        return y + 140;
    }

    private int drawHeader(GuiGraphics gui, int x, int y, int w) {
        boolean stacked = w < 430;
        int h = stacked ? 126 : 92;
        fillBevel(gui, x, y, w, h, 6, PANEL);
        frame(gui, x, y, w, h, LINE);
        drawText(gui, "Current Class", x + 18, y + 14, GOLD);
        drawText(gui, fit((snapshot.specializationTitle.isBlank() ? titleCase(snapshot.path) : snapshot.specializationTitle) + " / Tier " + snapshot.progressionTier,
                stacked ? w - 36 : Math.max(100, w / 2 - 34)), x + 18, y + 34, CYAN);
        drawText(gui, "Level " + snapshot.level + "  |  Points " + snapshot.points, x + 18, y + 54, WHITE);

        int barX = stacked ? x + 18 : x + Math.min(260, w / 2);
        int barW = stacked ? Math.max(40, w - 36) : Math.max(80, w - (barX - x) - 22);
        int labelY = stacked ? y + 78 : y + 18;
        int barY = stacked ? y + 99 : y + 43;
        drawText(gui, fit("XP " + snapshot.xp + " / " + Math.max(1, snapshot.xpToNext), barW), barX, labelY, GREEN);
        gui.fill(barX, barY, barX + barW, barY + 10, 0xFF243246);
        int fill = Mth.clamp((int) (barW * (snapshot.xp / (float) Math.max(1, snapshot.xpToNext))), 0, barW);
        gui.fill(barX, barY, barX + fill, barY + 10, CYAN);
        return y + h;
    }

    private int drawTierBonus(GuiGraphics gui, int x, int y, int w) {
        List<Map.Entry<String, Double>> entries = new ArrayList<>(snapshot.tierBonus.entrySet());
        entries.sort(Comparator.comparing(entry -> group(entry.getKey()) + entry.getKey()));
        int rows = Math.max(1, entries.size());
        int h = 46 + rows * 22;
        fillBevel(gui, x, y, w, h, 6, PANEL_SOFT);
        frame(gui, x, y, w, h, LINE);
        drawText(gui, "Tier Bonus", x + 14, y + 12, GOLD);
        int rowY = y + 34;
        if (entries.isEmpty()) {
            drawText(gui, "Tier D has no bonus. Upgrade to C or higher to unlock class-tier attributes.", x + 18, rowY, MUTED);
            return y + h;
        }
        int nameW = Math.max(150, w / 2 - 24);
        for (Map.Entry<String, Double> entry : entries) {
            String name = fit(tierDisplayName(entry.getKey()), nameW);
            String value = creatureStatus(entry.getKey(),entry.getValue());
            if (value == null) value = formatValue(entry.getKey(), entry.getValue());
            drawText(gui, name, x + 18, rowY, WHITE);
            drawRight(gui, value, x + w - 22, rowY, entry.getValue() >= 0 ? GREEN : RED);
            rowY += 22;
        }
        return y + h;
    }

    private int drawSpecialization(GuiGraphics gui, int x, int y, int w) {
        var description = font.split(Component.literal(snapshot.specializationDescription), Math.max(30, w - 34));
        int height = 45 + description.size() * 12 + snapshot.specializationBonus.size() * 20;
        fillBevel(gui, x, y, w, height, 6, PANEL_SOFT);
        frame(gui, x, y, w, height, LINE);
        String section="creature".equals(snapshot.path)?"Innate Passive":"Specialization";
        drawText(gui, fit(section+" / "+snapshot.specializationTitle, w - 28), x + 14, y + 12, GOLD);
        int row = y + 32;
        for (var line : description) {
            gui.drawString(font, line, x + 16, row, WHITE);
            row += 12;
        }
        row += 5;
        var bonuses = new java.util.TreeMap<>(snapshot.specializationBonus);
        for (var bonus : bonuses.entrySet()) {
            drawText(gui, fit(tierDisplayName(bonus.getKey()), Math.max(30, w - 95)), x + 16, row, WHITE);
            drawRight(gui, formatValue(bonus.getKey(), bonus.getValue()), x + w - 18, row, GREEN);
            row += 20;
        }
        return y + height;
    }

    private int drawPassives(GuiGraphics gui, int x, int y, int w) {
        boolean creature="creature".equals(snapshot.path);
        int h = 46 + Math.max(1, snapshot.equippedPassives.size()) * 22;
        fillBevel(gui, x, y, w, h, 6, PANEL_SOFT);
        frame(gui, x, y, w, h, LINE);
        drawText(gui, creature?"Equipped Skills":"Equipped Passive Skills", x + 14, y + 12, GOLD);
        int rowY = y + 34;
        if (snapshot.equippedPassives.isEmpty()) {
            drawText(gui, fit(creature?"Equip up to 2 Creature skills in the Skill Tree."
                    :"No passive skill equipped. Use the Skill Tree passive manager to equip up to 3.", w - 32), x + 14, rowY, MUTED);
        } else {
            for (String id : snapshot.equippedPassives) {
                String title = snapshot.passiveTitles.getOrDefault(id, SkillTreeSnapshot.cleanId(id));
                drawText(gui, "- " + fit(title, w - 42), x + 18, rowY, GREEN);
                rowY += 22;
            }
        }
        return y + h;
    }

    private int drawWaveCards(GuiGraphics gui, int x, int y, int w) {
        List<String> lines = eventCardLines();
        int rows = Math.max(1, lines.size());
        int h = 46 + rows * 22;
        fillBevel(gui, x, y, w, h, 6, PANEL_SOFT);
        frame(gui, x, y, w, h, LINE);
        drawText(gui, "Wave Card Modifiers", x + 14, y + 12, GOLD);
        int rowY = y + 34;
        if (lines.isEmpty()) {
            drawText(gui, fit("No permanent wave card buffs are active yet.", w - 32), x + 18, rowY, MUTED);
            return y + h;
        }
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int color = line.contains("Enemy") ? RED : line.contains("Reward") ? GOLD : GREEN;
            drawText(gui, fit(line, w - 36), x + 18, rowY, color);
            rowY += 22;
        }
        return y + h;
    }

    private int drawStats(GuiGraphics gui, int x, int y, int w) {
        List<Map.Entry<String, Double>> entries = new ArrayList<>(snapshot.stats.entrySet());
        entries.sort(Comparator.comparing(entry -> group(entry.getKey()) + entry.getKey()));
        int rows = Math.max(1, entries.size());
        int h = 46 + rows * 24;
        fillBevel(gui, x, y, w, h, 6, PANEL);
        frame(gui, x, y, w, h, LINE);
        drawText(gui, "Current Attributes", x + 14, y + 12, GOLD);
        int rowY = y + 36;
        if (entries.isEmpty()) {
            drawText(gui, "No bonuses unlocked yet.", x + 18, rowY, MUTED);
            return y + h;
        }
        int nameW = Math.max(130, w / 2 - 36);
        for (Map.Entry<String, Double> entry : entries) {
            String name = fit(displayName(entry.getKey()), nameW);
            String value = creatureStatus(entry.getKey(),entry.getValue());
            if (value == null) value = formatValue(entry.getKey(), entry.getValue());
            int color = entry.getValue() == 0?MUTED:entry.getValue() < 0 || entry.getKey().equals("creature_lockdown") && entry.getValue()>0 ? RED : GREEN;
            gui.fill(x + 12, rowY - 4, x + w - 12, rowY + 15, rowY % 48 == 0 ? 0x551B2A3F : 0x331B2A3F);
            drawText(gui, name, x + 20, rowY, WHITE);
            drawRight(gui, value, x + w - 22, rowY, color);
            rowY += 24;
        }
        return y + h;
    }

    private static String creatureStatus(String key,double value) {
        if(key.endsWith("_seconds"))return String.format(java.util.Locale.ROOT,"%.1fs",value);
        return switch(key){
            case "creature_lockdown" -> value>0?"Active / Output -100%":"Inactive";
            case "creature_last_health" -> "1 HP";
            case "creature_holy_slash_count" -> (int)value+"/7";
            case "creature_summon_count" -> Integer.toString((int)value);
            case "creature_sun_immunity","daemon_fire_immunity","daemon_effect_immunity" -> "Immune";
            case "daemon_ember_count" -> Integer.toString((int)value);
            case "soul_orb_healing" -> (int)value+" HP";
            default -> null;
        };
    }

    private void drawScrollbar(GuiGraphics gui, int x, int y, int viewportH) {
        int max = Math.max(0, contentHeight - viewportH);
        gui.fill(x, y, x + 4, y + viewportH, 0x88233448);
        if (max <= 0) {
            gui.fill(x, y, x + 4, y + viewportH, CYAN);
            return;
        }
        int thumbH = Math.max(28, viewportH * viewportH / Math.max(viewportH, contentHeight));
        int thumbY = y + (viewportH - thumbH) * scroll / max;
        gui.fill(x, thumbY, x + 4, thumbY + thumbH, CYAN);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int max = Math.max(0, contentHeight - contentViewportH);
        scroll = Mth.clamp(scroll - (int) (delta * 24), 0, max);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && refreshRect.contains(mouseX, mouseY)) {
            SkillTreeSnapshot.requestRefresh();
            requestEventCardRefresh();
            this.snapshot = SkillTreeSnapshot.read();
            playUiSound("confirm", 0.62F, 1.08F);
            return true;
        }
        if (button == 0 && closeRect.contains(mouseX, mouseY)) {
            playUiSound("close", 0.55F, 0.94F);
            this.onClose();
            return true;
        }
        if (button == 0 && reputationRect.contains(mouseX, mouseY)) {
            openReputation();
            playUiSound("confirm", 0.52F, 0.92F);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void drawLedgerTab(GuiGraphics gui, Rect rect, String glyph, String label, boolean active,
                               boolean wide, int mouseX, int mouseY) {
        boolean hover = rect.contains(mouseX, mouseY);
        int accent = active ? GOLD : 0xFF695F50;
        fillBevel(gui, rect.x, rect.y, rect.w, rect.h, 5, hover ? 0xEE35303A : 0xDD171A22);
        bevelFrame(gui, rect.x, rect.y, rect.w, rect.h, 5, hover ? WHITE : accent);
        if (wide) {
            drawCentered(gui, glyph, rect.x + 17, rect.y + 14, active ? GOLD : MUTED);
            drawText(gui, label, rect.x + 31, rect.y + 14, active ? WHITE : MUTED);
        } else {
            drawCentered(gui, glyph, rect.x + rect.w / 2, rect.y + 14, active ? GOLD : MUTED);
        }
    }

    private void drawStars(GuiGraphics gui) {
        for (int i = 0; i < 90; i++) {
            int x = Math.floorMod(i * 97, Math.max(1, this.width));
            int y = Math.floorMod(i * 53, Math.max(1, this.height));
            int color = (i % 5 == 0) ? 0xFF79F4FF : 0x667CA2C6;
            gui.fill(x, y, x + 1 + (i % 3 == 0 ? 1 : 0), y + 1 + (i % 4 == 0 ? 1 : 0), color);
        }
    }

    private static void requestEventCardRefresh() {
        try {
            Class<?> client = Class.forName("com.rabpitz.siegeeventcard.CardClient");
            Method request = client.getMethod("requestRefresh");
            request.invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private static void openReputation() {
        try {
            Class<?> client = Class.forName("com.rabpitz.siegeeventcard.CardClient");
            Method request = client.getMethod("openReputation");
            request.invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private static List<String> eventCardLines() {
        try {
            Class<?> client = Class.forName("com.rabpitz.siegeeventcard.CardClient");
            Method method = client.getMethod("attributeLines");
            Object result = method.invoke(null);
            if (result instanceof List<?> raw) {
                ArrayList<String> lines = new ArrayList<>();
                for (Object item : raw) {
                    if (item != null) {
                        lines.add(item.toString());
                    }
                }
                return lines;
            }
        } catch (Throwable ignored) {
        }
        return List.of();
    }

    private static void frame(GuiGraphics gui, int x, int y, int w, int h, int color) {
        gui.fill(x, y, x + w, y + 2, color);
        gui.fill(x, y + h - 2, x + w, y + h, color);
        gui.fill(x, y, x + 2, y + h, color);
        gui.fill(x + w - 2, y, x + w, y + h, color);
    }

    private static void fillBevel(GuiGraphics gui, int x, int y, int w, int h, int cut, int color) {
        int c = Math.max(0, Math.min(cut, Math.min(w, h) / 2));
        gui.fill(x + c, y, x + w - c, y + h, color);
        gui.fill(x, y + c, x + w, y + h - c, color);
        for (int i = 0; i < c; i++) {
            gui.fill(x + c - i, y + i, x + w - c + i, y + h - i, color);
        }
    }

    private static void bevelFrame(GuiGraphics gui, int x, int y, int w, int h, int cut, int color) {
        gui.fill(x + cut, y, x + w - cut, y + 2, color);
        gui.fill(x + cut, y + h - 2, x + w - cut, y + h, color);
        gui.fill(x, y + cut, x + 2, y + h - cut, color);
        gui.fill(x + w - 2, y + cut, x + w, y + h - cut, color);
        for (int i = 0; i < cut; i++) {
            gui.fill(x + cut - i - 1, y + i, x + cut - i + 1, y + i + 2, color);
            gui.fill(x + w - cut + i - 1, y + i, x + w - cut + i + 1, y + i + 2, color);
            gui.fill(x + cut - i - 1, y + h - i - 2, x + cut - i + 1, y + h - i, color);
            gui.fill(x + w - cut + i - 1, y + h - i - 2, x + w - cut + i + 1, y + h - i, color);
        }
    }

    private void drawRpgButton(GuiGraphics gui, Rect rect, String label, boolean hover, int accent) {
        fillBevel(gui, rect.x, rect.y, rect.w, rect.h, 5, hover ? 0xEE223A4C : 0xDD101B29);
        bevelFrame(gui, rect.x, rect.y, rect.w, rect.h, 5, hover ? 0xFFFFFFFF : accent);
        drawCentered(gui, label, rect.x + rect.w / 2, rect.y + 8, WHITE);
    }

    private void playUiSound(String sound, float volume, float pitch) {
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.get(), Math.min(volume, 0.6F), pitch);
        }
    }

    private record Rect(int x, int y, int w, int h) {
        private static final Rect ZERO = new Rect(0, 0, 0, 0);

        private boolean contains(double px, double py) {
            return px >= x && px <= x + w && py >= y && py <= y + h;
        }
    }

    private void drawText(GuiGraphics gui, String text, int x, int y, int color) {
        gui.drawString(this.font, text, x, y, color, false);
    }

    private void drawCentered(GuiGraphics gui, String text, int x, int y, int color) {
        gui.drawString(this.font, text, x - this.font.width(text) / 2, y, color, false);
    }

    private void drawRight(GuiGraphics gui, String text, int x, int y, int color) {
        gui.drawString(this.font, text, x - this.font.width(text), y, color, false);
    }

    private String fit(String text, int maxWidth) {
        if (this.font.width(text) <= maxWidth) {
            return text;
        }
        return this.font.plainSubstrByWidth(text, Math.max(12, maxWidth - this.font.width("..."))) + "...";
    }

    private static String titleCase(String text) {
        if (text == null || text.isBlank()) {
            return "No Class";
        }
        String[] parts = text.replace('_', ' ').split(" ");
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }

    private static String displayName(String key) {
        String daemonLabel=switch(key){
            case "royal_aegis_reduction_percent" -> "Royal Aegis Damage Reduction";
            case "royal_aegis_seconds" -> "Royal Aegis Remaining";
            case "daemon_damage_reduction_percent" -> "Current Damage Reduction";
            case "daemon_fire_spell_percent" -> "Fire Spell Damage";
            case "daemon_non_axe_percent" -> "Non-Axe Weapon Damage";
            case "daemon_combust_percent" -> "Combustion Chance";
            case "daemon_brand_combust_percent" -> "Soulbrand Combustion Chance";
            case "daemon_fire_immunity" -> "Fire & Fire Spell Immunity";
            case "daemon_effect_immunity" -> "Harmful Effect Immunity";
            case "daemon_reap_chance_percent" -> "Soul Rip Chance";
            case "daemon_reap_damage_percent" -> "Soul Rip Damage (% Max HP)";
            case "daemon_ember_count" -> "Orbiting Fireballs";
            case "daemon_ember_seconds" -> "Ember Harvest";
            case "daemon_soulbrand_seconds" -> "Soulbrand";
            case "daemon_gaze_seconds" -> "Possession Gaze";
            default -> null;
        };
        if(daemonLabel!=null)return daemonLabel;
        return switch (key) {
            case "max_health" -> "Max Health";
            case "armor" -> "Armor";
            case "armor_toughness" -> "Armor Toughness";
            case "movement_speed" -> "Move Speed";
            case "max_health_percent" -> "Max Health";
            case "armor_percent" -> "Armor";
            case "attack_damage" -> "Melee Damage";
            case "attack_speed" -> "Attack Speed";
            case "all_damage" -> "All Damage";
            case "projectile_damage" -> "Projectile Damage";
            case "magic_damage" -> "Magic Damage";
            case "spell_power" -> "Spell Power";
            case "fire_spell_power" -> "Fire Spell Power";
            case "ice_spell_power" -> "Ice Spell Power";
            case "lightning_spell_power" -> "Lightning Spell Power";
            case "nature_spell_power" -> "Nature Spell Power";
            case "holy_spell_power" -> "Holy Spell Power";
            case "ender_spell_power" -> "Ender Spell Power";
            case "blood_spell_power" -> "Blood Spell Power";
            case "evocation_spell_power" -> "Evocation Spell Power";
            case "aqua_spell_power" -> "Aqua Spell Power";
            case "eldritch_spell_power" -> "Eldritch Spell Power";
            case "abyssal_spell_power" -> "Abyssal Spell Power";
            case "technomancy_spell_power" -> "Technomancy Spell Power";
            case "fire_magic_resist" -> "Fire Magic Resist";
            case "ice_magic_resist" -> "Ice Magic Resist";
            case "lightning_magic_resist" -> "Lightning Magic Resist";
            case "nature_magic_resist" -> "Nature Magic Resist";
            case "holy_magic_resist" -> "Holy Magic Resist";
            case "ender_magic_resist" -> "Ender Magic Resist";
            case "blood_magic_resist" -> "Blood Magic Resist";
            case "evocation_magic_resist" -> "Evocation Magic Resist";
            case "aqua_magic_resist" -> "Aqua Magic Resist";
            case "eldritch_magic_resist" -> "Eldritch Magic Resist";
            case "abyssal_magic_resist" -> "Abyssal Magic Resist";
            case "technomancy_magic_resist" -> "Technomancy Magic Resist";
            case "fire_damage" -> "Fire Spell Damage";
            case "ice_damage" -> "Ice Spell Damage";
            case "lightning_damage" -> "Lightning Damage";
            case "holy_damage" -> "Holy Damage";
            case "blood_damage" -> "Blood Damage";
            case "ender_damage" -> "Ender Damage";
            case "crit_chance" -> "Critical Chance";
            case "crit_damage" -> "Critical Damage";
            case "lifesteal", "life_steal" -> "Lifesteal";
            case "boss_damage" -> "Boss Damage";
            case "execute_damage" -> "Execute Damage";
            case "poison_damage" -> "Poison Damage";
            case "throw_damage" -> "Throw Damage";
            case "pierce_damage" -> "Pierce Damage";
            case "evasion" -> "Evasion";
            case "mana_efficiency" -> "Mana Efficiency";
            case "mana_regen_speed" -> "Mana Regen Speed";
            case "max_mana" -> "Max Mana";
            case "mana_regen" -> "Mana Regen";
            case "cast_time_reduction" -> "Cast Time Reduction";
            case "guardian_wall_armor" -> "Guardian Wall Armor";
            case "guardian_wall_toughness" -> "Guardian Wall Toughness";
            case "colossus_attack_speed" -> "Colossus Attack Speed";
            case "knockback_resist" -> "Knockback Resist";
            case "siege_health_per_recruit" -> "Health Per Recruit";
            case "siege_speed_per_recruit" -> "Speed Per Recruit";
            case "siege_attack_speed_per_recruit" -> "Attack Speed Per Recruit";
            case "recruit_strength" -> "Recruit Strength";
            case "recruit_speed" -> "Recruit Speed";
            case "recruit_resistance" -> "Recruit Resistance";
            case "anchor_slowness" -> "Anchor Slowness";
            case "golem_slam" -> "Golem Slam Interval";
            case "blazing_lion_cooldown" -> "Blazing Lion Cooldown";
            case "fire_resistance" -> "Fire Resistance";
            case "permanent_slowness" -> "Permanent Slowness";
            case "skirmisher_evade_chance" -> "Skirmisher Evade Chance";
            case "magic_arrow_interval" -> "Magic Arrow Interval";
            case "ricochet_chance" -> "Ricochet Chance";
            case "scatter_arrows" -> "Scatter Arrows";
            case "sniper_per_block" -> "Sniper Per Block";
            case "chain_slash_damage" -> "Chain Slash Damage";
            case "kill_all_cooldown" -> "Kill All Cooldown";
            case "bleed_chance" -> "Bleed Chance";
            case "bleed_max_tier" -> "Bleed Max Tier";
            case "pyroclast_chains" -> "Pyroclast Chains";
            case "pyroclast_cooldown" -> "Pyroclast Cooldown";
            case "cryo_slow_level" -> "Cryo Slow Level";
            case "cryo_slow_duration" -> "Cryo Slow Duration";
            case "cryo_lock_cooldown" -> "Cryo Lock Cooldown";
            case "storm_chain_targets" -> "Storm Chain Targets";
            case "storm_stun_duration" -> "Storm Stun Duration";
            case "storm_conduit_cooldown" -> "Storm Conduit Cooldown";
            case "blood_pact_cooldown" -> "Blood Pact Cooldown";
            case "holy_pulse_interval" -> "Holy Pulse Interval";
            case "holy_pulse_regen" -> "Holy Pulse Regen";
            case "void_echo_damage" -> "Void Echo Damage";
            case "nature_kill_mana" -> "Nature Kill Mana";
            case "evocation_cooldown_refund" -> "Evocation Cooldown Refund";
            case "arcane_surge_magic_stack" -> "Arcane Surge Magic Stack";
            case "arcane_surge_normal_stack" -> "Arcane Surge Normal Stack";
            case "arcane_surge_cooldown" -> "Arcane Surge Cooldown";
            case "mana_well_refill" -> "Mana Well Refill";
            case "mana_well_cooldown" -> "Mana Well Cooldown";
            case "spellguard_duration" -> "Spellguard Duration";
            case "spellguard_cooldown" -> "Spellguard Cooldown";
            case "elemental_roulette_damage" -> "Elemental Roulette Damage";
            case "meteor_memory_damage" -> "Meteor Memory Damage";
            case "meteor_memory_cooldown" -> "Meteor Memory Cooldown";
            case "radiant_ward_duration" -> "Radiant Ward Duration";
            case "radiant_ward_cooldown" -> "Radiant Ward Cooldown";
            case "time_reversal_seconds" -> "Time Reversal";
            case "chrono_reversal_cooldown" -> "Chrono Reversal Cooldown";
            case "night_ender_damage" -> "Night Ender Damage";
            case "day_ender_damage" -> "Day Ender Damage";
            case "day_magic_damage" -> "Day Magic Damage";
            case "solar_day_fire_holy" -> "Solar Day Fire/Holy";
            case "solar_night_ender_blood" -> "Solar Night Ender/Blood";
            case "solar_mismatched_magic" -> "Solar Mismatched Magic";
            case "mana_implosion_refill" -> "Mana Implosion Refill";
            case "mana_implosion_cooldown" -> "Mana Implosion Cooldown";
            case "phoenix_fire_casts" -> "Phoenix Fire Casts";
            case "phoenix_damage" -> "Phoenix Damage";
            case "phoenix_cooldown" -> "Phoenix Cooldown";
            case "dire_wolf_lightning_casts" -> "Dire Wolf Lightning Casts";
            case "dire_wolf_damage" -> "Dire Wolf Damage";
            case "dire_wolf_cooldown" -> "Dire Wolf Cooldown";
            case "grimoire_bookshelves" -> "Grimoire Bookshelves";
            case "grimoire_duration" -> "Grimoire Duration";
            case "grimoire_cooldown" -> "Grimoire Cooldown";
            case "grand_archivum_magic_damage" -> "Grand Archivum Magic Damage";
            case "grand_archivum_mana_regen" -> "Grand Archivum Mana Regen";
            case "grand_archivum_duration" -> "Grand Archivum Duration";
            case "grand_archivum_cooldown" -> "Grand Archivum Cooldown";
            case "aldous_nerf" -> "Aldous Nerf";
            case "damage_stack" -> "Damage Stack";
            case "damage_stack_bonus" -> "Damage Stack Bonus";
            default -> titleCase(key);
        };
    }

    private String tierDisplayName(String key) {
        if ("SS".equalsIgnoreCase(snapshot.progressionTier)) {
            String element = key.replace("_spell_power", "").replace("_magic_resist", "");
            if (key.endsWith("_spell_power") && !element.equals(key)) {
                return "SS " + titleCase(element) + " Buff";
            }
            if (key.endsWith("_magic_resist") && !element.equals(key)) {
                return "SS " + titleCase(element) + " Blessing";
            }
        }
        return displayName(key);
    }

    private static String group(String key) {
        if (key.contains("mana") || key.contains("magic") || key.contains("spell") || key.contains("fire") || key.contains("ice") || key.contains("holy") || key.contains("blood") || key.contains("ender") || key.contains("lightning")) {
            return "2";
        }
        if (key.contains("damage") || key.contains("crit") || key.contains("throw") || key.contains("pierce") || key.contains("poison") || key.contains("slash") || key.contains("bleed")) {
            return "1";
        }
        return "0";
    }

    private static String formatValue(String key, double value) {
        boolean percent = key.endsWith("_damage")
                || key.equals("crit_chance")
                || key.equals("crit_damage")
                || key.equals("lifesteal")
                || key.equals("life_steal")
                || key.equals("boss_damage")
                || key.equals("execute_damage")
                || key.equals("all_damage")
                || key.equals("attack_speed")
                || key.equals("movement_speed")
                || key.endsWith("_percent")
                || key.endsWith("_spell_power")
                || key.endsWith("_magic_resist")
                || key.equals("spell_power")
                || key.equals("spell_resist")
                || key.equals("cast_time_reduction")
                || key.equals("mana_regen_speed")
                || key.equals("guardian_wall_armor")
                || key.equals("guardian_wall_toughness")
                || key.equals("colossus_attack_speed")
                || key.equals("knockback_resist")
                || key.equals("siege_speed_per_recruit")
                || key.equals("siege_attack_speed_per_recruit")
                || key.equals("skirmisher_evade_chance")
                || key.equals("ricochet_chance")
                || key.equals("sniper_per_block")
                || key.equals("chain_slash_damage")
                || key.equals("bleed_chance")
                || key.equals("void_echo_damage")
                || key.equals("evocation_cooldown_refund")
                || key.equals("arcane_surge_magic_stack")
                || key.equals("arcane_surge_normal_stack")
                || key.equals("mana_well_refill")
                || key.equals("elemental_roulette_damage")
                || key.equals("meteor_memory_damage")
                || key.equals("night_ender_damage")
                || key.equals("day_ender_damage")
                || key.equals("day_magic_damage")
                || key.equals("solar_day_fire_holy")
                || key.equals("solar_night_ender_blood")
                || key.equals("solar_mismatched_magic")
                || key.equals("mana_implosion_refill")
                || key.equals("phoenix_damage")
                || key.equals("dire_wolf_damage")
                || key.equals("grand_archivum_magic_damage")
                || key.equals("grand_archivum_mana_regen")
                || key.equals("evasion")
                || key.equals("mana_efficiency")
                || key.equals("aldous_nerf")
                || key.equals("damage_stack_bonus");
        if (key.equals("damage_stack")) {
            return String.valueOf((int) Math.rint(value));
        }
        if (percent) {
            return signed(value * 100.0D) + "%";
        }
        return signed(value);
    }

    private static String signed(double value) {
        String sign = value >= 0 ? "+" : "";
        if (Math.abs(value - Math.rint(value)) < 0.001D) {
            return sign + (int) Math.rint(value);
        }
        return sign + String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
