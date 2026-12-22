package com.rabpitz.classprogression.client;

import com.rabpitz.classprogression.data.SkillUpgrades;
import com.rabpitz.classprogression.data.SubclassCatalog;
import com.rabpitz.classprogression.network.ClassProgressionNetwork;
import com.rabpitz.classprogression.network.SyncProgressionPacket;
import com.rabpitz.classprogression.network.UpgradeSkillPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

import java.util.List;

final class SpecializationUpgradeScreen extends Screen {
    private SyncProgressionPacket state;
    private final List<String> titles;
    private final List<String> descriptions;
    private final List<List<String>> evolutions;
    private int rowX;
    private int panelWidth;
    private int top;
    private int rowStep;
    private int detailTop;
    private int detailBottom;
    private int selected;
    private int scroll;
    private boolean nextFirst;
    private GuiEventListener observedFocus;
    private List<FormattedCharSequence> detail = List.of();
    private final Button[] inspectButtons = new Button[SkillUpgrades.SLOTS];
    private final Button[] upgradeButtons = new Button[SkillUpgrades.SLOTS];

    SpecializationUpgradeScreen(SyncProgressionPacket state, List<String> titles, List<String> descriptions, List<List<String>> evolutions) {
        super(Component.literal(SubclassCatalog.activeTitle(state.path(), state.base(), state.specialty(), state.affinity()) + " Skills"));
        this.state = state;
        this.titles = titles;
        this.descriptions = descriptions;
        this.evolutions = evolutions;
    }

    void update(SyncProgressionPacket data) {
        state = data;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        panelWidth = Math.min(420, width - 14);
        rowX = (width - panelWidth) / 2;
        top = Math.max(5, (height - 268) / 2);
        int slots = SkillUpgrades.slots(state.specialty());
        rowStep = Math.max(13, Math.min(23, (height - top - 91) / slots));
        int controlWidth = Math.min(116, panelWidth / 3);
        detailTop = top + 30 + rowStep * slots;
        detailBottom = height - 29;
        for (int slot = 0; slot < slots; slot++) {
            String specialty = state.specialty();
            int current = SkillUpgrades.level(state.upgrades(), slot, specialty);
            boolean allowed = current < SkillUpgrades.maxLevel(state.highestClaimed(), slot, specialty);
            int required=SkillUpgrades.requiredTier(current,slot,specialty);
            String action = required < 0 ? "Mastered"
                    : !allowed ? "Claim Rank " + SubclassCatalog.TIERS.get(required)
                    : "Upgrade - " + SkillUpgrades.price(current) + " em.";
            int chosen = slot;
            int y = top + 24 + slot * rowStep;
            var inspect = Button.builder(Component.literal(font.plainSubstrByWidth(
                            titles.get(slot) + "  Lv." + current, panelWidth - controlWidth - 14)),
                            button -> select(chosen))
                    .pos(rowX, y).size(panelWidth - controlWidth - 6, rowStep - 3).build();
            inspectButtons[slot] = inspect;
            addRenderableWidget(inspect);
            var upgrade = Button.builder(Component.literal(action), button -> {
                        button.active = false;
                        ClassProgressionNetwork.CHANNEL.sendToServer(new UpgradeSkillPacket(chosen, current, state.specialty()));
                    }).pos(rowX + panelWidth - controlWidth,y).size(controlWidth, rowStep - 3).build();
            upgradeButtons[slot] = upgrade;
            upgrade.active = allowed;
            addRenderableWidget(upgrade);
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), button -> onClose())
                .pos(width / 2 - 45, height - 24).size(90, 19).build());
        select(selected);
    }

    private String skillDetails(int slot, int rank) {
        if (slot == 0 && state.specialty().equals("necromancer")) {
            String[] ranges = {"3 to 50%", "5 to 65%", "7 to 70%", "9 to 80%", "12 to 100%"};
            return descriptions.get(slot) + "\n\nCurrent: " + ranges[rank - 1]
                    + (rank < ranges.length ? "\n\nNext: " + ranges[rank] : "");
        }
        if (slot == 0) return descriptions.get(slot) + (rank >= 2
                ? "\n\nUpgrade: passive procs show the evolution cue wherever the passive has a visible trigger." : "");
        List<String> steps = evolutions.get(slot);
        if (steps.size() < 4) return descriptions.get(slot);
        String current = "Current: " + steps.get(rank - 1);
        if (rank >= steps.size()) return descriptions.get(slot) + "\n\n" + current;
        String next = "Next: " + steps.get(rank);
        return descriptions.get(slot) + "\n\n" + (nextFirst ? next + "\n\n" + current : current + "\n\n" + next);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(rowX - 5, top - 3, rowX + panelWidth + 5, height - 2, 0xED151923);
        graphics.drawCenteredString(font, title, width / 2, top + 1, 0xFFFFDC85);
        graphics.drawCenteredString(font, "Rank " + SubclassCatalog.TIERS.get(state.highestClaimed()) + "  /  Select or hover a skill",
                width / 2, top + 12, 0xFFC6D8E5);
        GuiEventListener focus = getFocused();
        if (focus != observedFocus) {
            observedFocus = focus;
            for (int i = 0; i < inspectButtons.length; i++) {
                if (focus != null && (focus == inspectButtons[i] || focus == upgradeButtons[i])) {
                    select(i);
                    break;
                }
            }
        }
        if (nextFirst != hasShiftDown()) {
            nextFirst = hasShiftDown();
            select(selected);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
        if (detailTop+9>=detailBottom) return;
        graphics.fill(rowX,detailTop,rowX+panelWidth,detailBottom,0xFA0B0F1A);
        graphics.fill(rowX,detailTop,rowX+panelWidth,detailTop+1,0xFF927145);
        graphics.enableScissor(rowX+6,detailTop+5,rowX+panelWidth-6,detailBottom-4);
        int lineHeight=font.lineHeight+2;
        for (int i=0;i<detail.size();i++) {
            int y=detailTop+7+i*lineHeight-scroll;
            if (y+lineHeight>=detailTop+5 && y<detailBottom-4)
                graphics.drawString(font,detail.get(i),rowX+9,y,0xFFE1E6F0);
        }
        graphics.disableScissor();
        int max=maxScroll();
        if (max>0) {
            int lane=detailBottom-detailTop-12;
            int thumb=Math.max(7,lane*lane/(lane+max));
            int y=detailTop+6+(lane-thumb)*scroll/max;
            graphics.fill(rowX+panelWidth-5,y,rowX+panelWidth-3,y+thumb,0xFFD5AA67);
        }
    }

    private void select(int slot) {
        selected=slot;
        scroll=0;
        int current=SkillUpgrades.level(state.upgrades(),slot,state.specialty());
        detail=font.split(Component.literal(skillDetails(slot,current)),Math.max(20,panelWidth-23));
    }

    private int maxScroll() {
        return Math.max(0,detail.size()*(font.lineHeight+2)-Math.max(0,detailBottom-detailTop-12));
    }

    @Override
    public void mouseMoved(double x, double y) {
        super.mouseMoved(x, y);
        if (x < rowX || x >= rowX + panelWidth) return;
        for (int i = 0; i < inspectButtons.length; i++) {
            Button row = inspectButtons[i];
            if (row != null && y >= row.getY() && y < row.getY() + row.getHeight()) {
                if (i != selected) select(i);
                return;
            }
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        int step = switch (key) {
            case GLFW.GLFW_KEY_PAGE_UP -> -(detailBottom - detailTop - 12);
            case GLFW.GLFW_KEY_PAGE_DOWN -> detailBottom - detailTop - 12;
            case GLFW.GLFW_KEY_UP -> -(font.lineHeight + 2);
            case GLFW.GLFW_KEY_DOWN -> font.lineHeight + 2;
            default -> 0;
        };
        if (step != 0 && maxScroll() > 0) {
            scroll = Math.max(0, Math.min(maxScroll(), scroll + step));
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double x,double y,double delta) {
        if (x>=rowX && x<rowX+panelWidth && y>=detailTop && y<detailBottom) {
            scroll=Math.max(0,Math.min(maxScroll(),scroll-(int)(delta*30)));
            return true;
        }
        return super.mouseScrolled(x,y,delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(new ClassProgressionScreen(state));
    }
}
