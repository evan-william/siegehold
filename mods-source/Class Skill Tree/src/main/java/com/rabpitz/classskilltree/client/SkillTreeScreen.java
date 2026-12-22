package com.rabpitz.classskilltree.client;

import com.rabpitz.classskilltree.data.SkillNode;
import com.rabpitz.classskilltree.data.SkillPassive;
import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import com.rabpitz.classskilltree.data.SkillTreeState;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import com.rabpitz.classskilltree.network.TogglePassivePacket;
import com.rabpitz.classskilltree.network.UnlockSkillPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class SkillTreeScreen extends Screen {
    private static final Map<String, Viewport> VIEWPORTS = new HashMap<>();
    private static final Map<String, Boolean> SKILL_SECTION = new HashMap<>();
    private static final int CANVAS_TOP = 81;
    private static final int BG = 0xFF050A12;
    private static final int PANEL = 0xDD08111F;
    private static final int PANEL_DARK = 0xEE050A12;
    private static final int PANEL_SOLID = 0xFF050A12;
    private static final int CYAN = 0xFF82F3FF;
    private static final int GOLD = 0xFFFFD166;
    private static final int GREEN = 0xFF84F28A;
    private static final int RED = 0xFFFF6B6B;
    private static final int LINE_STEP = 4;

    private SkillTreeState state;
    private final Screen returnScreen;
    private final String viewedOwner;
    private final Map<String, Viewport> companionViewports = new HashMap<>();
    private final String path;
    private final List<SkillNode> nodes;
    private final List<SkillNode> renderNodes;
    private final Map<String, SkillNode> byId = new HashMap<>();
    private final Map<String, ItemStack> iconCache = new HashMap<>();
    private final long openedAtMillis = System.currentTimeMillis();
    private List<Star> stars = List.of();

    private double panX;
    private double panY;
    private double zoom;
    private SkillNode hovered;
    private boolean dragging;
    private boolean passivePanel;
    private boolean skillSection;
    private int passiveScroll;
    private int passiveButtonX;
    private int passiveButtonY;
    private boolean openingSoundPlayed;

    public SkillTreeScreen(SkillTreeState state) {
        this(state, null, null);
    }

    public SkillTreeScreen(SkillTreeState state, Screen returnScreen, String viewedOwner) {
        super(Component.literal(viewedOwner == null ? "Class Skill Tree" : viewedOwner + " / Skill Tree"));
        this.returnScreen = returnScreen;
        this.viewedOwner = viewedOwner;
        this.state = state;
        this.path = cleanPath(state.path);
        this.nodes = this.path.isEmpty() ? List.of() : SkillTreeDefinitions.forPath(this.path);
        for (SkillNode node : nodes) {
            byId.put(node.id(), node);
            iconCache.put(node.id(), iconStack(node.icon(), dominantStat(node)));
        }
        this.renderNodes = new ArrayList<>(nodes);
        this.renderNodes.sort(Comparator.comparingInt(this::nodeLayer));
        if (!this.path.isEmpty()) {
            for (SkillPassive passive : SkillTreeDefinitions.passivesForPath(this.path)) {
                iconCache.put(passiveIconKey(passive), iconStack(passive.icon(), passive.id()));
            }
        }
    }

    boolean isViewingCompanion() { return viewedOwner != null; }

    boolean updateState(SkillTreeState next) {
        if (viewedOwner != null || !path.equals(cleanPath(next.path))) return false;
        state=next;
        return true;
    }

    @Override
    protected void init() {
        skillSection = SKILL_SECTION.getOrDefault(path, false);
        restoreViewport();
        ensureVisibleViewport();
        rebuildStars();
        if (!openingSoundPlayed) {
            openingSoundPlayed = true;
            playUiSound("open", 0.72F, 1.0F);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        drawBackdrop(g);
        hovered = null;

        if (path.isEmpty() || nodes.isEmpty()) {
            g.drawCenteredString(font, title, width / 2, 18, GOLD);
            g.drawCenteredString(font, Component.literal("Choose your Class Progression path first."), width / 2, height / 2, RED);
            super.render(g, mouseX, mouseY, partialTick);
            return;
        }

        g.enableScissor(0, CANVAS_TOP, width, Math.max(CANVAS_TOP+1,height-28));
        drawConnections(g);
        if (passivePanel) {
            hovered = null;
            g.fill(0, 50, width, height - 28, 0x99000000);
        } else {
            drawNodes(g, mouseX, mouseY>=CANVAS_TOP && mouseY<height-28 ? mouseY : -1);
        }
        g.disableScissor();
        drawHeader(g);
        drawSectionTab(g,"Attributes",width/2-88,!skillSection);
        drawSectionTab(g,"Skill Nodes",width/2+2,skillSection);
        drawPassiveButton(g, mouseX, mouseY);
        drawFooter(g);
        if (passivePanel) {
            drawPassivePanel(g, mouseX, mouseY);
        }

        super.render(g, mouseX, mouseY, partialTick);
        if (hovered != null && !passivePanel) {
            g.renderComponentTooltip(font, tooltip(hovered), mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        saveViewport();
        if (viewedOwner != null) minecraft.setScreen(returnScreen);
        else super.onClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            dragging = true;
            return true;
        }

        if (inside(mouseX, mouseY, passiveButtonX, passiveButtonY, 116, 24)) {
            passivePanel = !passivePanel;
            playUiSound("select", 0.55F, passivePanel ? 1.08F : 0.9F);
            return true;
        }

        if (passivePanel && handlePassiveClick(mouseX, mouseY)) {
            return true;
        }
        if (inside(mouseX,mouseY,width/2-88,57,178,19)) {
            selectSection(mouseX>=width/2);
            return true;
        }

        if (viewedOwner == null && !passivePanel && hovered != null && canUnlock(hovered)) {
            saveViewport();
            SkillTreeNetwork.CHANNEL.sendToServer(new UnlockSkillPacket(hovered.id()));
            playUiSound("confirm", 0.72F, 1.0F);
            return true;
        }

        dragging = true;
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        saveViewport();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging || button == 0 || button == 1) {
            panX += dragX;
            panY += dragY;
            saveViewport();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (passivePanel && inside(mouseX, mouseY, width - 318, 74, 292, height - 112)) {
            passiveScroll = Math.max(0, passiveScroll - (int) Math.signum(delta));
            return true;
        }
        double oldZoom = zoom;
        zoom = Math.max(0.38D, Math.min(1.65D, zoom + delta * 0.08D));
        double factor = zoom / oldZoom;
        panX = mouseX - (mouseX - panX) * factor;
        panY = mouseY - (mouseY - panY) * factor;
        saveViewport();
        return true;
    }

    private void drawBackdrop(GuiGraphics g) {
        g.fill(0, 0, width, height, BG);
        for (Star star : stars) {
            g.fill(star.x(), star.y(), star.x() + 2, star.y() + 2, star.color());
        }
        g.fill(0, 0, width, 58, 0xDD03070D);
        g.fill(0, height - 28, width, height, 0xDD03070D);
        int accent = pathColor(path);
        int cx = width / 2;
        int cy = height / 2;
        for (int r = 72; r <= Math.min(width, height); r += 54) {
            g.fill(cx - r, cy, cx - r + 7, cy + 1, accent & 0x44FFFFFF);
            g.fill(cx + r - 7, cy, cx + r, cy + 1, accent & 0x44FFFFFF);
            g.fill(cx, cy - r, cx + 1, cy - r + 7, accent & 0x44FFFFFF);
            g.fill(cx, cy + r - 7, cx + 1, cy + r, accent & 0x44FFFFFF);
        }
    }

    private void rebuildStars() {
        List<Star> cachedStars = new ArrayList<>(96);
        for (int i = 0; i < 96; i++) {
            int x = (i * 97 + 41) % Math.max(1, width);
            int y = (i * 53 + 29) % Math.max(1, height);
            int c = (i % 7 == 0) ? 0xFF6E95C4 : (i % 5 == 0 ? 0xFFCCB06D : 0xFF213246);
            cachedStars.add(new Star(x, y, c));
        }
        stars = cachedStars;
    }

    private void drawHeader(GuiGraphics g) {
        g.drawCenteredString(font, Component.literal((viewedOwner == null ? "" : viewedOwner + " / ") + cap(path) + " Tree"), width / 2, 10, pathColor(path));
        int x = 16;
        int y = 36;
        g.drawString(font, "Level " + state.level, x, y, 0xFFEADFBF);
        g.drawCenteredString(font, Component.literal("Points " + state.points), width / 2, y, CYAN);
        String xp="XP " + state.xp + " / " + state.xpToNext;
        g.drawString(font,xp,width-x-font.width(xp),y,GREEN);
        int fill = state.xpToNext <= 0 ? 0 : (int) ((width-2*x) * Math.min(1.0D, state.xp / (double) state.xpToNext));
        g.fill(x,49,width-x,53,0xFF101A2A);
        g.fill(x,49,x+fill,53,0xFF4ECDC4);
    }

    private void drawSectionTab(GuiGraphics g,String label,int x,boolean selected) {
        g.fill(x,57,x+86,75,selected?0xFF173744:0xFF111B29);
        g.fill(x,74,x+86,75,selected?CYAN:0xFF34485A);
        g.drawCenteredString(font,Component.literal(label),x+43,62,selected?CYAN:0xFFB8C7D9);
    }

    private boolean inSection(SkillNode node) {
        return node.isRoot() || (node.y()>0)==skillSection;
    }

    private void drawConnections(GuiGraphics g) {
        for (SkillNode node : nodes) {
            if (!inSection(node)) continue;
            for (String parentId : node.parents()) {
                SkillNode parent = byId.get(parentId);
                if (parent == null || !inSection(parent) || !connectionVisible(parent, node)) {
                    continue;
                }
                if (parent.isRoot() && (SkillTreeDefinitions.isPassiveNode(node.id()) || isPassiveRune(node))) {
                    continue;
                }
                int px=sx(parent.x()),py=sy(parent.y()),nx=sx(node.x()),ny=sy(node.y());
                int color=connectionColor(parent,node);
                if(parent.isRoot()){
                    int rail=sy(node.y() < -100 ? -125 : -42);
                    drawCleanLine(g,px,py,px,rail,0xFF426577,0);
                    drawCleanLine(g,px,rail,nx,rail,0xFF426577,0);
                    drawCleanLine(g,nx,rail,nx,ny,color,0);
                }else{
                    drawCleanLine(g,px,py,nx,ny,color,0);
                }
            }
        }
    }

    private void drawCleanLine(GuiGraphics g, int x1, int y1, int x2, int y2, int color, int thickness) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        if (dy <= 1) {
            int left = Math.min(x1, x2);
            int right = Math.max(x1, x2);
            g.fill(left, y1 - thickness, right + 1, y1 + thickness + 1, color);
            return;
        }
        if (dx <= 1) {
            int top = Math.min(y1, y2);
            int bottom = Math.max(y1, y2);
            g.fill(x1 - thickness, top, x1 + thickness + 1, bottom + 1, color);
            return;
        }

        int steps = Math.max(1, Math.max(dx, dy) / LINE_STEP);
        int lastX = x1;
        int lastY = y1;
        for (int i = 1; i <= steps; i++) {
            double t = i / (double) steps;
            int x = (int) Math.round(x1 + (x2 - x1) * t);
            int y = (int) Math.round(y1 + (y2 - y1) * t);
            drawLineChunk(g, lastX, lastY, x, y, color, thickness);
            lastX = x;
            lastY = y;
        }
    }

    private void drawLineChunk(GuiGraphics g, int x1, int y1, int x2, int y2, int color, int thickness) {
        int left = Math.min(x1, x2) - thickness;
        int top = Math.min(y1, y2) - thickness;
        int right = Math.max(x1, x2) + thickness + 1;
        int bottom = Math.max(y1, y2) + thickness + 1;
        g.fill(left, top, right, bottom, color);
    }

    private void drawNodes(GuiGraphics g, int mouseX, int mouseY) {
        for (SkillNode node : renderNodes) {
            if (!inSection(node)) continue;
            int x = sx(node.x());
            int y = sy(node.y());
            int size = nodeSize(node);
            if (!nodeVisible(x, y, size)) {
                continue;
            }
            int left = x - size / 2;
            int top = y - size / 2;
            boolean mouse = inside(mouseX, mouseY, left, top, size, size);
            if (mouse) {
                hovered = node;
            }
            boolean unlocked = state.unlocked.contains(node.id());
            boolean available = canUnlock(node);
            boolean secretHidden = hiddenSecret(node);
            int frame = secretHidden ? 0xFF202020 : unlocked ? GOLD : available ? GREEN : categoryColor(node, false);
            if (mouse) frame = 0xFFFFFFFF;
            int body = secretHidden ? 0xFF000000 : unlocked ? categoryColor(node, true) : available ? 0xFF172B21 : 0xFF080C14;
            drawFrame(g, left, top, size, frame, body, isMajor(node));
            if (secretHidden) {
                g.drawCenteredString(font, Component.literal("???"), x, y - 4, 0xFF5E5E5E);
            } else {
                drawItemIcon(g, node, x, y, size);
            }
            if (node.cost() > 1 && !unlocked && !secretHidden) {
                drawCostBadge(g, node.cost(), left + size - 7, top + size - 8);
            }
        }
    }

    private void drawFrame(GuiGraphics g, int left, int top, int size, int frame, int body, boolean major) {
        int cut = major ? 6 : 4;
        fillBevel(g, left - 3, top - 3, size + 6, size + 6, cut + 2, 0x88000000);
        if (major) {
            g.fill(left - 3, top, left, top + size, frame);
            g.fill(left + size, top, left + size + 3, top + size, frame);
            g.fill(left, top - 3, left + size, top, frame);
            g.fill(left, top + size, left + size, top + size + 3, frame);
        }
        fillBevel(g, left - 1, top - 1, size + 2, size + 2, cut, frame);
        fillBevel(g, left + 1, top + 1, size - 2, size - 2, Math.max(2, cut - 2), body);
        fillBevel(g, left + 5, top + 5, size - 10, size - 10, 2, 0xEE02050B);
    }

    private void drawItemIcon(GuiGraphics g, SkillNode node, int x, int y, int size) {
        ItemStack stack = nodeIcon(node);
        int iconSize = Math.min(16, Math.max(12, size - 12));
        float scale = iconSize / 16.0F;
        g.pose().pushPose();
        g.pose().translate(x - iconSize / 2.0F, y - iconSize / 2.0F, 40.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.renderItem(stack, 0, 0);
        g.pose().popPose();
    }

    public static ItemStack iconStack(String icon, String stat) {
        String key = (icon == null || icon.isBlank()) ? stat : icon;
        if (key.contains(":")) {
            try {
                var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(key));
                if (item != null) {
                    return new ItemStack(item);
                }
            } catch (RuntimeException ignored) {
            }
        }
        return new ItemStack(switch (key) {
            case "bow", "projectile_damage", "far_damage", "ranged_damage" -> Items.BOW;
            case "crossbow", "pierce_damage" -> Items.CROSSBOW;
            case "throw", "throw_damage" -> Items.TRIDENT;
            case "sword", "attack_damage", "melee_damage", "all_damage" -> Items.DIAMOND_SWORD;
            case "axe", "cleave_damage" -> Items.IRON_AXE;
            case "hammer", "stagger_damage", "knockback" -> Items.IRON_PICKAXE;
            case "shield", "armor", "resistance", "guard", "block" -> Items.SHIELD;
            case "armor_toughness", "plate" -> Items.DIAMOND_CHESTPLATE;
            case "heart", "max_health" -> Items.GOLDEN_APPLE;
            case "life_steal", "vampire" -> Items.GLISTERING_MELON_SLICE;
            case "boot", "speed", "evasion", "movement_speed" -> Items.FEATHER;
            case "mana", "max_mana" -> Items.AMETHYST_SHARD;
            case "mana_efficiency", "spell_efficiency" -> Items.LAPIS_LAZULI;
            case "spell_power", "magic_damage", "spell_damage" -> Items.ENCHANTED_BOOK;
            case "spell_resist", "ward" -> Items.TOTEM_OF_UNDYING;
            case "fire", "fire_power", "fire_spell_power" -> Items.BLAZE_ROD;
            case "ice", "frost_power", "ice_spell_power" -> Items.BLUE_ICE;
            case "lightning", "lightning_power" -> Items.LIGHTNING_ROD;
            case "void", "ender_power", "ender_spell_power" -> Items.ENDER_EYE;
            case "blood", "blood_power" -> Items.RED_DYE;
            case "holy", "holy_power", "holy_spell_power" -> Items.GLOWSTONE_DUST;
            case "healing_power", "healing_bonus" -> Items.GLISTERING_MELON_SLICE;
            case "aqua", "aqua_power", "aqua_spell_power" -> Items.PRISMARINE_CRYSTALS;
            case "eldritch", "eldritch_power", "eldritch_spell_power" -> Items.ECHO_SHARD;
            case "abyssal", "abyssal_power", "abyssal_spell_power" -> Items.NAUTILUS_SHELL;
            case "technomancy", "technomancy_power", "technomancy_spell_power" -> Items.REDSTONE;
            case "poison", "poison_damage" -> Items.SPIDER_EYE;
            case "nature", "nature_spell_power", "root" -> Items.OAK_LEAVES;
            case "snare", "web" -> Items.COBWEB;
            case "skull", "execute_damage", "boss_damage" -> Items.IRON_SWORD;
            case "crit_chance", "eye" -> Items.ENDER_EYE;
            case "crit_damage", "dagger" -> Items.SHEARS;
            case "fist", "attack_speed" -> Items.IRON_AXE;
            case "banner", "command" -> Items.BLUE_BANNER;
            case "shout", "horn" -> Items.GOAT_HORN;
            case "smoke", "burst" -> Items.GUNPOWDER;
            case "cannon" -> Items.TNT;
            case "coin", "loot" -> Items.EMERALD;
            case "star", "major", "keystone" -> Items.NETHER_STAR;
            case "dragon", "boss" -> Items.DRAGON_HEAD;
            case "scroll", "passive" -> Items.PAPER;
            case "crown", "king" -> Items.GOLDEN_HELMET;
            default -> Items.IRON_SWORD;
        });
    }

    private ItemStack nodeIcon(SkillNode node) {
        return iconCache.getOrDefault(node.id(), new ItemStack(Items.IRON_SWORD));
    }

    private ItemStack passiveIcon(SkillPassive passive) {
        return iconCache.getOrDefault(passiveIconKey(passive), new ItemStack(Items.PAPER));
    }

    private static String passiveIconKey(SkillPassive passive) {
        return "passive:" + passive.id();
    }

    private void drawCostBadge(GuiGraphics g, int cost, int x, int y) {
        String text = String.valueOf(cost);
        int w = Math.max(10, font.width(text) + 4);
        g.fill(x - 1, y - 1, x + w + 1, y + 10, 0xF005080E);
        g.fill(x - 1, y - 1, x + w + 1, y, GOLD);
        g.fill(x - 1, y + 9, x + w + 1, y + 10, GOLD);
        g.fill(x - 1, y, x, y + 9, GOLD);
        g.fill(x + w, y, x + w + 1, y + 9, GOLD);
        g.drawString(font, text, x + 2, y + 1, 0xFFFFF6C2, false);
    }

    private void drawPassiveButton(GuiGraphics g, int mouseX, int mouseY) {
        passiveButtonX = width - 136;
        passiveButtonY = 12;
        boolean mouse = inside(mouseX, mouseY, passiveButtonX, passiveButtonY, 116, 24);
        int frame = passivePanel || mouse ? GOLD : CYAN;
        g.fill(passiveButtonX - 1, passiveButtonY - 1, passiveButtonX + 117, passiveButtonY + 25, frame);
        g.fill(passiveButtonX, passiveButtonY, passiveButtonX + 116, passiveButtonY + 24, passivePanel ? 0xFF182B36 : 0xFF0A1320);
        g.renderItem(new ItemStack(Items.NETHER_STAR), passiveButtonX + 7, passiveButtonY + 4);
        g.drawString(font, ("creature".equals(state.path) ? "Skills " : "Passives ") + state.equippedPassives.size() + ("creature".equals(state.path) ? "/2" : "/3"), passiveButtonX + 28, passiveButtonY + 8, 0xFFEADFBF, false);
    }

    private void drawPassivePanel(GuiGraphics g, int mouseX, int mouseY) {
        int x = width - 326;
        int y = 48;
        int w = 304;
        int h = height - 80;
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 240.0F);
        g.fill(0, 0, width, height, 0xAA000000);
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, CYAN);
        g.fill(x, y, x + w, y + h, PANEL_SOLID);
        g.drawString(font, "Equipped Skills", x + 14, y + 13, GOLD, false);
        g.drawString(font, "creature".equals(state.path) ? "Equip up to 2 unlocked skills." : "Equip up to 3 unlocked skills.", x + 14, y + 27, 0xFFB8C7D9, false);

        int slotY = y + 48;
        int slotCount = "creature".equals(path) ? 2 : 3;
        for (int i = 0; i < slotCount; i++) {
            int sx = x + 14 + i * 94;
            g.fill(sx, slotY, sx + 84, slotY + 26, 0xFF101A2A);
            g.fill(sx, slotY, sx + 84, slotY + 1, GOLD);
            String id = i < state.equippedPassives.size() ? state.equippedPassives.get(i) : "";
            SkillPassive passive = id.isEmpty() ? null : SkillTreeDefinitions.passive(id).orElse(null);
            if (passive == null) {
                g.drawCenteredString(font, Component.literal("Empty"), sx + 42, slotY + 9, 0xFF708090);
            } else {
                g.renderItem(passiveIcon(passive), sx + 4, slotY + 5);
                g.drawString(font, trimTo(passive.title(), 8), sx + 23, slotY + 5, GREEN, false);
                g.drawString(font, cooldownLabel(passive.id()), sx + 23, slotY + 16, cooldownColor(passive.id()), false);
            }
        }

        String hoveredDescription = null;
        List<SkillPassive> passives = SkillTreeDefinitions.passivesForPath(path);
        int listY = y + 86;
        int rowH = 42;
        int maxRows = Math.max(1, (h - 98) / rowH);
        passiveScroll = Math.min(passiveScroll, Math.max(0, passives.size() - maxRows));
        for (int i = passiveScroll; i < passives.size() && i < passiveScroll + maxRows; i++) {
            SkillPassive passive = passives.get(i);
            int rowY = listY + (i - passiveScroll) * rowH;
            boolean unlocked = state.unlocked.contains(passive.id());
            boolean secretHidden = hiddenSecret(passive.id());
            boolean equipped = state.equippedPassives.contains(passive.id());
            boolean mouse = inside(mouseX, mouseY, x + 12, rowY, w - 24, rowH - 5);
            int frame = secretHidden ? 0xFF202020 : equipped ? GOLD : unlocked ? CYAN : 0xFF2D3A4D;
            g.fill(x + 12, rowY, x + w - 12, rowY + rowH - 5, secretHidden ? 0xFF030303 : mouse ? 0xFF16283A : 0xFF0C1522);
            g.fill(x + 12, rowY, x + w - 12, rowY + 1, frame);
            g.fill(x + 12, rowY + rowH - 6, x + w - 12, rowY + rowH - 5, frame);
            g.fill(x + 12, rowY, x + 13, rowY + rowH - 5, frame);
            g.fill(x + w - 13, rowY, x + w - 12, rowY + rowH - 5, frame);
            if (secretHidden) {
                g.drawString(font, "???", x + 23, rowY + 11, 0xFF777777, false);
                g.drawString(font, "Secret technique not obtained.", x + 43, rowY + 22, 0xFF777777, false);
            } else {
                g.renderItem(passiveIcon(passive), x + 20, rowY + 10);
                g.drawString(font, trimTo(passive.title(), equipped ? 24 : 30), x + 43, rowY + 8, unlocked ? (equipped ? GOLD : GREEN) : 0xFF7D8796, false);
                if (equipped) {
                    String cd = cooldownLabel(passive.id());
                    g.drawString(font, cd, x + w - 23 - font.width(cd), rowY + 8, cooldownColor(passive.id()), false);
                }
                String detail = passive.description();
                int descriptionWidth = w - 60;
                String shown = font.width(detail) <= descriptionWidth ? detail
                        : font.plainSubstrByWidth(detail, descriptionWidth - font.width("...")).stripTrailing() + "...";
                g.drawString(font, shown, x + 43, rowY + 22, 0xFFB8C7D9, false);
                if (mouse && ("creature".equals(path) || SkillTreeDefinitions.isSiegeAbility(passive.id())
                        || com.rabpitz.classskilltree.data.CombatAbilityCatalog.armed(passive))) {
                    hoveredDescription = detail;
                    if ("creature".equals(path) || SkillTreeDefinitions.isManualAbility(passive.id())) {
                        hoveredDescription += " Cast with " + (viewedOwner == null ? SkillTreeClient.equippedKey(passive.id()) : "the equipped slot") + ".";
                    } else if (com.rabpitz.classskilltree.data.CombatAbilityCatalog.armed(passive)) {
                        hoveredDescription += " Press " + (viewedOwner == null ? SkillTreeClient.equippedKey(passive.id()) : "the equipped slot")
                                + " to arm this skill before meeting its trigger.";
                    }
                    if (!unlocked) hoveredDescription += " Click to find its runes in the tree.";
                }
            }
        }
        g.pose().popPose();
        if (hoveredDescription != null) {
            g.renderTooltip(font, font.split(Component.literal(hoveredDescription), Math.min(230, width - 20)),
                    mouseX, mouseY);
        }
    }

    private boolean handlePassiveClick(double mouseX, double mouseY) {
        int x = width - 326;
        int y = 48;
        int w = 304;
        int h = height - 80;
        if (!inside(mouseX, mouseY, x, y, w, h)) {
            passivePanel = false;
            return true;
        }
        List<SkillPassive> passives = SkillTreeDefinitions.passivesForPath(path);
        int rowH = 42;
        int listY = y + 86;
        int maxRows = Math.max(1, (h - 98) / rowH);
        for (int i = passiveScroll; i < passives.size() && i < passiveScroll + maxRows; i++) {
            int rowY = listY + (i - passiveScroll) * rowH;
            if (inside(mouseX, mouseY, x + 12, rowY, w - 24, rowH - 5)) {
                SkillPassive passive = passives.get(i);
                if (viewedOwner != null && state.unlocked.contains(passive.id())) return true;
                if (state.unlocked.contains(passive.id())) {
                    SkillTreeNetwork.CHANNEL.sendToServer(new TogglePassivePacket(passive.id()));
                    playUiSound("confirm", 0.62F, state.equippedPassives.contains(passive.id()) ? 0.9F : 1.08F);
                } else if ("creature".equals(path) || SkillTreeDefinitions.isSiegeAbility(passive.id())) {
                    SkillNode node = byId.get(passive.id());
                    if (node != null) {
                        selectSection(true);
                        panX = width / 2.0D - node.x() * zoom;
                        panY = height / 2.0D - node.y() * zoom;
                        passivePanel = false;
                        playUiSound("confirm", 0.55F, 1.0F);
                    }
                } else {
                    playUiSound("error", 0.48F, 0.85F);
                }
                return true;
            }
        }
        return true;
    }

    private String cooldownLabel(String passiveId) {
        int seconds = cooldownSeconds(passiveId);
        return seconds <= 0 ? "Ready" : seconds + "s";
    }

    private int cooldownColor(String passiveId) {
        return cooldownSeconds(passiveId) <= 0 ? 0xFF72F1B8 : 0xFFFF9F6E;
    }

    private int cooldownSeconds(String passiveId) {
        int synced = state.passiveCooldowns.getOrDefault(passiveId, 0);
        if (synced <= 0) {
            return 0;
        }
        long elapsed = Math.max(0L, (System.currentTimeMillis() - openedAtMillis) / 1000L);
        return Math.max(0, synced - (int) elapsed);
    }

    private void playUiSound(String sound, float volume, float pitch) {
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.get(), Math.min(volume, 0.6F), pitch);
        }
    }

    private void fillBevel(GuiGraphics g, int x, int y, int w, int h, int cut, int color) {
        int c = Math.max(0, Math.min(cut, Math.min(w, h) / 2));
        g.fill(x + c, y, x + w - c, y + h, color);
        g.fill(x, y + c, x + w, y + h - c, color);
        for (int i = 0; i < c; i++) {
            g.fill(x + c - i, y + i, x + w - c + i, y + h - i, color);
        }
    }

    private void drawFooter(GuiGraphics g) {
        g.drawCenteredString(font, Component.literal(viewedOwner == null ? "Drag to pan | Wheel to zoom | Click lit nodes to unlock | Passives menu: top right" : "Read only | Drag to pan | Wheel to zoom | Esc to return"), width / 2, height - 19, 0xFF9BA8B8);
    }

    private List<Component> tooltip(SkillNode node) {
        List<Component> lines = new ArrayList<>();
        boolean unlocked = state.unlocked.contains(node.id());
        boolean available = canUnlock(node);
        if (hiddenSecret(node)) {
            lines.add(Component.literal("???").withStyle(s -> s.withColor(0xFF777777)));
            lines.add(Component.literal("Secret technique not obtained.").withStyle(s -> s.withColor(0xFF777777)));
            lines.add(Component.literal("Find its commander weapon first.").withStyle(s -> s.withColor(0xFFFFD166)));
            return lines;
        }
        int color = unlocked ? GOLD : available ? GREEN : 0xFF8A8F9C;
        lines.add(Component.literal(node.title()).withStyle(s -> s.withColor(color)));
        lines.add(Component.literal(node.description()).withStyle(s -> s.withColor(0xFFD8DEE9)));
        lines.add(Component.literal(unlocked ? "Unlocked" : "Cost: " + node.cost() + " point(s)").withStyle(s -> s.withColor(0xFFB8C7D9)));
        if (SkillTreeDefinitions.isPassiveNode(node.id())) {
            String key = viewedOwner == null ? SkillTreeClient.equippedKey(node.id()) : "";
            String hint = "Passive skill. Unlock it, then equip it from Passives.";
            if ("creature".equals(path) || SkillTreeDefinitions.isManualAbility(node.id()) || node.id().equals("rogue_kill_contract_passive")) {
                hint = "Active skill. Equip it, then press " + key + " to cast.";
            } else if (com.rabpitz.classskilltree.data.CombatAbilityCatalog.armed(SkillTreeDefinitions.PASSIVES.get(node.id()))) {
                hint = "Armed skill. Press " + key + " after equipping to start tracking its trigger.";
            }
            lines.add(Component.literal(hint).withStyle(s -> s.withColor(0xFFFFD166)));
        }
        node.stats().entrySet().stream()
                .filter(e -> Math.abs(e.getValue()) > 0.0001D)
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> lines.add(Component.literal(formatStat(e.getKey(), e.getValue())).withStyle(s -> s.withColor(0xFF8BE9FD))));
        if (!available && !unlocked) {
            lines.add(Component.literal("Requires connected node(s).").withStyle(s -> s.withColor(0xFFFF9F6E)));
        }
        return lines;
    }

    private String formatStat(String key, double value) {
        String label = switch (key) {
            case "max_health" -> "max health";
            case "attack_damage" -> "melee damage";
            case "attack_speed" -> "attack speed";
            case "movement_speed" -> "movement speed";
            case "projectile_damage" -> "projectile damage";
            case "far_damage" -> "long range damage";
            case "throw_damage" -> "throw damage";
            case "pierce_damage" -> "pierce damage";
            case "poison_damage" -> "poison damage";
            case "evasion" -> "evasion";
            case "mana_efficiency" -> "mana efficiency";
            case "spell_power" -> "spell power";
            case "fire_spell_power" -> "fire spell power";
            case "ice_spell_power" -> "ice spell power";
            case "lightning_spell_power" -> "lightning spell power";
            case "nature_spell_power" -> "nature spell power";
            case "blood_spell_power" -> "blood spell power";
            case "holy_spell_power" -> "holy spell power";
            case "ender_spell_power" -> "ender spell power";
            case "evocation_spell_power" -> "evocation spell power";
            case "aqua_spell_power" -> "aqua spell power";
            case "eldritch_spell_power" -> "eldritch spell power";
            case "abyssal_spell_power" -> "abyssal spell power";
            case "technomancy_spell_power" -> "technomancy spell power";
            case "healing_bonus" -> "healing bonus";
            case "max_mana" -> "max mana";
            default -> key.replace('_', ' ');
        };
        if (key.equals("armor") || key.equals("armor_toughness") || key.equals("luck") || key.equals("max_health") || key.equals("max_mana")) {
            return "+" + trim(value) + " " + label;
        }
        return "+" + trim(value * 100.0D) + "% " + label;
    }

    private int nodeSize(SkillNode node) {
        if (node.isRoot()) return 44;
        if (SkillTreeDefinitions.isPassiveNode(node.id())) return 34;
        if (isMajor(node)) return 36;
        if (node.cost() >= 3) return 25;
        return 20;
    }

    private int nodeLayer(SkillNode node) {
        if (node.isRoot()) return 3;
        if (SkillTreeDefinitions.isPassiveNode(node.id()) || isMajor(node)) return 2;
        return 1;
    }

    private boolean isMajor(SkillNode node) {
        return node.id().contains("_keystone") || node.cost() >= 5 || SkillTreeDefinitions.isPassiveNode(node.id());
    }

    private boolean isPassiveRune(SkillNode node) {
        return node.id().contains("_passive_rune_");
    }

    private boolean canUnlock(SkillNode node) {
        if (state.unlocked.contains(node.id()) || state.points < node.cost()) return false;
        if (hiddenSecret(node)) return false;
        for (String parent : node.parents()) {
            if (!state.unlocked.contains(parent)) return false;
        }
        return true;
    }

    private boolean hiddenSecret(SkillNode node) {
        return hiddenSecret(node.id());
    }

    private boolean hiddenSecret(String id) {
        return SkillTreeDefinitions.isSecretPassiveNode(id) && !state.secretTechniques.contains(id) && !state.unlocked.contains(id);
    }

    private int connectionColor(SkillNode parent, SkillNode child) {
        if (state.unlocked.contains(parent.id()) && state.unlocked.contains(child.id())) return GOLD;
        if (state.unlocked.contains(parent.id())) return CYAN;
        return 0xFF4B3526;
    }

    private int categoryColor(SkillNode node, boolean fill) {
        String key = dominantStat(node);
        if (key.contains("spell") || key.contains("mana") || key.contains("fire") || key.contains("frost") || key.contains("lightning") || key.contains("ender") || key.contains("holy")) return fill ? 0xFF17364A : 0xFF8BE9FD;
        if (key.contains("projectile") || key.contains("far") || key.contains("throw") || key.contains("pierce")) return fill ? 0xFF153A22 : 0xFF8BEF79;
        if (key.contains("crit") || key.contains("poison") || key.contains("evasion") || key.contains("execute")) return fill ? 0xFF321B46 : 0xFFC77DFF;
        if (key.contains("armor") || key.contains("toughness") || key.contains("knockback")) return fill ? 0xFF30343B : 0xFFC0C8D4;
        if (key.contains("health") || key.contains("life_steal")) return fill ? 0xFF3B1620 : 0xFFFF6B6B;
        return fill ? 0xFF4A2617 : 0xFFFFB86C;
    }

    private String dominantStat(SkillNode node) {
        return node.stats().entrySet().stream()
                .filter(e -> Math.abs(e.getValue()) > 0.0001D)
                .max(Comparator.comparingDouble(e -> Math.abs(e.getValue())))
                .map(Map.Entry::getKey)
                .orElse(node.icon());
    }

    private boolean connectionVisible(SkillNode a, SkillNode b) {
        int ax = sx(a.x());
        int ay = sy(a.y());
        int bx = sx(b.x());
        int by = sy(b.y());
        return Math.max(ax, bx) >= -140 && Math.min(ax, bx) <= width + 140 && Math.max(ay, by) >= -140 && Math.min(ay, by) <= height + 140;
    }

    private boolean nodeVisible(int x, int y, int size) {
        int margin = Math.max(120, size * 3);
        return x >= -margin && x <= width + margin && y >= -margin && y <= height + margin;
    }

    private void saveViewport() {
        if (!path.isEmpty()) {
            (viewedOwner == null ? VIEWPORTS : companionViewports).put(path + skillSection, new Viewport(panX, panY, zoom));
        }
    }

    private void selectSection(boolean skills) {
        if(skillSection==skills)return;
        saveViewport();
        skillSection=skills;
        if (viewedOwner == null) SKILL_SECTION.put(path, skills);
        restoreViewport();
        ensureVisibleViewport();
        hovered=null;
    }

    private void restoreViewport() {
        double startY=skillSection?height*.20:height-53;
        if(skillSection) startY=Math.max(CANVAS_TOP+24,startY);
        double startZoom=skillSection?Math.min(.68,Math.max(.38,(width-40)/1720.0))
                :Math.min(.63,Math.max(.38,(width-36)/2320.0));
        Viewport viewport=(viewedOwner == null ? VIEWPORTS : companionViewports).getOrDefault(path+skillSection,new Viewport(width/2.0,startY,startZoom));
        panX=viewport.panX;
        panY=viewport.panY;
        zoom=viewport.zoom;
    }

    private void ensureVisibleViewport() {
        if (nodes.isEmpty() || visibleNodeCount() > 0) {
            return;
        }
        SkillNode root = byId.getOrDefault(path + "_root", nodes.get(0));
        zoom = 0.44D;
        panX = width / 2.0D - root.x() * zoom;
        panY = skillSection ? CANVAS_TOP+24 : height-53;
        saveViewport();
    }

    private int visibleNodeCount() {
        int count = 0;
        for (SkillNode node : nodes) {
            if (!inSection(node)) continue;
            int x = sx(node.x());
            int y = sy(node.y());
            if (x >= -80 && x <= width + 80 && y >= -80 && y <= height + 80) {
                count++;
            }
        }
        return count;
    }

    private int sx(int x) {
        return (int) Math.round(panX + x * zoom);
    }

    private int sy(int y) {
        return (int) Math.round(panY + y * zoom);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private String trim(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.001D) return String.valueOf((int) Math.rint(value));
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private String trimTo(String value, int max) {
        if (value.length() <= max) return value;
        return value.substring(0, Math.max(0, max - 1)) + "...";
    }

    private static int pathColor(String path) {
        return switch (path) {
            case "warrior" -> 0xFFFF6B4A;
            case "archer" -> 0xFF8BEF79;
            case "mage" -> 0xFF8BE9FD;
            case "rogue" -> 0xFFC77DFF;
            default -> 0xFFFFFFFF;
        };
    }

    private static String cap(String value) {
        if (value == null || value.isEmpty()) return "";
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }

    private static String cleanPath(String value) {
        if (value == null) return "";
        String clean = value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z_]", "");
        if (clean.contains("warrior")) return "warrior";
        if (clean.contains("archer")) return "archer";
        if (clean.contains("mage") || clean.contains("wizard") || clean.contains("magician")) return "mage";
        if (clean.contains("rogue")) return "rogue";
        return clean;
    }

    private record Viewport(double panX, double panY, double zoom) {}
    private record Star(int x, int y, int color) {}
}
