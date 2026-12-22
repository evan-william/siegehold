package com.rabpitz.classprogression.client;

import com.rabpitz.classprogression.data.SkillUpgrades;

import com.rabpitz.classprogression.data.SubclassCatalog;
import com.rabpitz.classprogression.network.SyncProgressionPacket;
import com.rabpitz.classprogression.data.ClassDataLoader;
import com.rabpitz.classprogression.data.ClassEntry;
import com.rabpitz.classprogression.data.GearboxLoadouts;
import com.rabpitz.classprogression.data.ClassProgressionData;
import com.rabpitz.classprogression.network.ClassProgressionNetwork;
import com.rabpitz.classprogression.network.SelectClassPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;

public class ClassProgressionScreen extends Screen {
    private static final List<String> TIERS = List.of("D", "C", "B", "A", "S", "SS");
    private static final int RANDOM_ROLL_TICKS = 44;
    private static final int LINE_H = 12;

    private final SyncProgressionPacket state;
    private final Random random = new Random();
    private final String lockedBase;
    private final String lockedSpecialty;
    private final String lockedAffinity;
    private final int highestClaimed;
    private boolean pathPicked;
    private String selectedBase = "";
    private String selectedSpecialty = "";
    private String selectedAffinity = "";
    private final String lockedPath;
    private final String chosenSummary;
    private String selectedPath = "warrior";
    private String selectedTier = "D";
    private String previewClassId = "";
    private final ScrollPane roles = new ScrollPane();
    private final ScrollPane ledger = new ScrollPane();
    private final ScrollPane detail = new ScrollPane();
    private final List<ScrollPane> panes = List.of(roles, ledger, detail);
    private ScrollPane draggingPane;
    private List<FormattedCharSequence> detailName = List.of();
    private List<FormattedCharSequence> detailPrice = List.of();
    private List<FormattedCharSequence> detailDoctrine = List.of();
    private boolean rollingRandom;
    private int rollingTicks;
    private int rollingPreviewIndex;
    private String rollingPath = "warrior";
    private String rollingTier = "D";
    private List<ClassEntry> rollingEntries = List.of();
    private List<ClassEntry> visibleEntries = List.of();

    private int frameX;
    private int frameY;
    private int frameW;
    private int frameH;
    private int roleX;
    private int roleW;
    private int tierY;
    private int inset;
    private int rowHeight;
    private int roleHeight;
    private boolean compact;
    private int chosenY;
    private int panelY;
    private int panelH;
    private int listX;
    private int listW;
    private int detailX;
    private int detailW;
    private Rect confirmRect = Rect.ZERO;
    private Rect cancelRect = Rect.ZERO;
    private Rect abilitiesRect = Rect.ZERO;
    private boolean showingLockedAbilities;
    private Rect randomRect = Rect.ZERO;
    private boolean openingSoundPlayed;

    public ClassProgressionScreen(SyncProgressionPacket state) {
        super(Component.literal("Class Progression"));
        this.state = state;
        lockedPath = clean(state.path());
        chosenSummary = state.chosenSummary();
        lockedBase = state.base();
        lockedSpecialty = state.specialty();
        lockedAffinity = state.affinity();
        highestClaimed = state.highestClaimed();
        selectedBase = lockedBase;
        selectedSpecialty = lockedSpecialty;
        selectedAffinity = lockedAffinity;
        pathPicked = !lockedPath.isEmpty();
        if (pathPicked) selectedPath = lockedPath;
        if (highestClaimed >= 2 && lockedBase.isEmpty()) selectedTier = "B";
        else selectedTier = TIERS.get(Math.min(TIERS.size() - 1, highestClaimed + 1));
    }

    @Override
    protected void init() {
        ClassProgressionData data = ClassDataLoader.get();
        if (!lockedPath.isEmpty()) {
            selectedPath = lockedPath;
        }
        if (!data.paths.contains(selectedPath) && !data.paths.isEmpty()) {
            selectedPath = data.paths.get(0);
        }
        layout();
        refreshEntries();
        draggingPane = null;
        if (!openingSoundPlayed) {
            openingSoundPlayed = true;
            playSound("open", 0.72F, 1.0F);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawScene(graphics);
        drawFrame(graphics);
        drawHeader(graphics);
        drawTierTabs(graphics, mouseX, mouseY);
        drawPanels(graphics);
        drawRoleTabs(graphics, mouseX, mouseY);
        drawClassList(graphics, mouseX, mouseY);
        drawClassDetail(graphics);
        drawButtons(graphics, mouseX, mouseY);
        drawRollOverlay(graphics);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!rollingRandom) {
            return;
        }
        rollingTicks++;
        if (!rollingEntries.isEmpty() && rollingTicks % 2 == 0) {
            rollingPreviewIndex = random.nextInt(rollingEntries.size());
        }
        if (rollingTicks >= RANDOM_ROLL_TICKS) {
            rollingRandom = false;
            playUiSound(1.7F, 0.8F);
            requestClass(rollingPath, rollingTier, "", true);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || rollingRandom) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        for (ScrollPane pane : panes) {
            if (pane.grab(mouseX, mouseY)) {
                draggingPane = pane;
                return true;
            }
        }

        ClassProgressionData data = ClassDataLoader.get();
        for (int i = 0; i < data.paths.size(); i++) {
            Rect rect = roleRect(i);
            String path = data.paths.get(i);
            if (roles.view.contains(mouseX, mouseY)
                    && rect.contains(mouseX, mouseY) && (lockedPath.isEmpty() || lockedPath.equals(path))) {
                if (pathPicked && selectedPath.equals(path)) return true;
                pathPicked = true;
                selectedPath = path;
                selectedBase = "";
                selectedSpecialty = "";
                selectedAffinity = "";
                selectedTier = "D";
                previewClassId = "";
                ledger.offset = 0;
                detail.offset = 0;
                playUiSound(1.15F, 0.45F);
                refreshEntries();
                return true;
            }
        }

        for (int i = 0; i < TIERS.size(); i++) {
            Rect rect = tierRect(i);
            if (rect.contains(mouseX, mouseY)) {
                if (choosingBase() || choosingAffinity() || migrating()) return true;
                selectedTier = TIERS.get(i);
                previewClassId = "";
                ledger.offset = 0;
                detail.offset = 0;
                playUiSound(1.25F, 0.45F);
                refreshEntries();
                return true;
            }
        }

        if (randomRect.contains(mouseX, mouseY)) {
            startRandomRoll();
            return true;
        }

        Optional<ClassEntry> row = rowAt(mouseX, mouseY);
        if (row.isPresent()) {
            showingLockedAbilities = false;
            previewClassId = row.get().id;
            detail.offset = 0;
            refreshDetail();
            playUiSound(1.05F, 0.35F);
            return true;
        }

        if (!lockedSpecialty.isEmpty() && abilitiesRect.contains(mouseX, mouseY)) {
            openSkillUpgrades();
            playUiSound(1.18F, 0.45F);
            return true;
        }

        if (confirmRect.contains(mouseX, mouseY)) {
            if (showingLockedAbilities) return true;
            previewEntry().ifPresent(entry -> {
                playUiSound(1.45F, 0.55F);
                applySelection(entry);
            });
            return true;
        }

        if (cancelRect.contains(mouseX, mouseY)) {
            if (showingLockedAbilities) {
                showingLockedAbilities = false;
                detail.offset = 0;
                refreshDetail();
                return true;
            }
            if (!selectedSpecialty.isEmpty() && lockedSpecialty.isEmpty()) selectedSpecialty = "";
            else if (!selectedBase.isEmpty() && lockedBase.isEmpty()) selectedBase = "";
            else if (!selectedAffinity.isEmpty() && lockedAffinity.isEmpty()) selectedAffinity = "";
            previewClassId = "";
            detail.offset = 0;
            ledger.offset = 0;
            refreshEntries();
            playUiSound(0.85F, 0.35F);
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (rollingRandom) return true;
        for (ScrollPane pane : panes) {
            if (pane.view.contains(mouseX, mouseY) || pane.track().contains(mouseX, mouseY)) {
                if (pane.maxOffset() > 0) {
                    double amount = -delta * (pane == ledger ? rowHeight : 22);
                    pane.scrollTo(pane.offset + (int) Math.copySign(Math.ceil(Math.abs(amount)), amount));
                }
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (button == 0 && draggingPane != null) {
            draggingPane.drag(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingPane != null) {
            draggingPane = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void layout() {
        frameW = Math.min(width - 12, 1320);
        frameH = Math.min(height - 12, 800);
        frameX = (width - frameW) / 2;
        frameY = (height - frameH) / 2;
        compact = frameW < 500 || frameH < 340;
        inset = compact ? 10 : 24;
        int gap = compact ? 7 : 14;
        int innerWidth = frameW - inset * 2 - gap * 2;
        roleW = Math.min(158, innerWidth * (compact ? 23 : 20) / 100);
        detailW = Math.min(370, innerWidth * (compact ? 37 : 32) / 100);
        listW = innerWidth - roleW - detailW;
        roleX = frameX + inset;
        listX = roleX + roleW + gap;
        detailX = listX + listW + gap;

        tierY = frameY + (compact ? 43 : 61);
        int tierHeight = compact ? 20 : 26;
        chosenY = tierY + tierHeight + 6;
        panelY = chosenY + (compact ? 18 : 23);
        int panelBottom = frameY + frameH - inset;
        panelH = panelBottom - panelY;
        rowHeight = compact ? 20 : 24;
        roleHeight = compact ? (roleW < 86 ? 36 : 32) : 45;

        int labelSpace = compact ? 23 : 29;
        int bodyTop = panelY + labelSpace;
        int railPadding = compact ? 6 : 10;
        roles.view = new Rect(roleX + railPadding, bodyTop, roleW - railPadding * 2 - 7, panelBottom - bodyTop - 7);
        ledger.view = new Rect(listX + railPadding, bodyTop, listW - railPadding * 2 - 7, panelBottom - bodyTop - 7);

        int buttonInset = compact ? 7 : 12;
        int buttonHeight = compact ? 18 : 24;
        int buttonGap = compact ? 4 : 6;
        int buttonWidth = detailW - buttonInset * 2;
        int buttonX = detailX + buttonInset;
        int bottomY = panelBottom - buttonInset - buttonHeight;
        confirmRect = new Rect(buttonX, bottomY - buttonHeight - buttonGap, buttonWidth, buttonHeight);
        int backWidth = lockedSpecialty.isEmpty() ? buttonWidth : (buttonWidth - buttonGap) / 2;
        cancelRect = new Rect(buttonX, bottomY, backWidth, buttonHeight);
        abilitiesRect = lockedSpecialty.isEmpty() ? Rect.ZERO
                : new Rect(buttonX + backWidth + buttonGap, bottomY, buttonWidth - backWidth - buttonGap, buttonHeight);
        detail.view = new Rect(detailX + railPadding, bodyTop, detailW - railPadding * 2 - 7, confirmRect.y - bodyTop - 7);

        int randomWidth = Math.min(144, Math.max(76, frameW / 6));
        randomRect = new Rect(frameX + frameW - inset - randomWidth, tierY, randomWidth, tierHeight);
        roles.setExtent(Math.max(0, ClassDataLoader.get().paths.size() * (roleHeight + 5) - 5));
    }

    private boolean migrating() {
        return highestClaimed >= 0 && lockedBase.isEmpty();
    }

    private boolean choosingBase() {
        return selectedBase.isEmpty();
    }

    private boolean choosingAffinity() {
        return "mage".equals(selectedPath) && selectedAffinity.isEmpty();
    }

    private boolean choosingSpecialty() {
        return !choosingBase() && selectedSpecialty.isEmpty()
                && (migrating() && highestClaimed >= 2 || "B".equals(selectedTier) && highestClaimed == 1);
    }

    private boolean nextClaim() {
        return TIERS.indexOf(selectedTier) == highestClaimed + 1 && !migrating();
    }

    private ClassEntry option(String id, String name, String tier) {
        ClassEntry choice = new ClassEntry();
        choice.id = id;
        choice.name = name;
        choice.path = selectedPath;
        choice.tier = tier;
        return choice;
    }

    private void refreshEntries() {
        if (!pathPicked) {
            visibleEntries = List.of();
        } else if (choosingAffinity()) {
            visibleEntries = java.util.Arrays.stream(SubclassCatalog.MageAffinity.values())
                    .map(affinity -> option(affinity.id, affinity.title, "D")).toList();
        } else if (choosingBase()) {
            var forms = new java.util.ArrayList<>(SubclassCatalog.startingBases(selectedPath, selectedAffinity).entrySet().stream()
                    .map(entry -> option(entry.getKey(), entry.getValue(), "D")).toList());
            visibleEntries = forms;
        } else if (choosingSpecialty()) {
            var affinity = SubclassCatalog.MageAffinity.find(selectedAffinity);
            var evolutions = new java.util.ArrayList<>(SubclassCatalog.specializations(selectedPath, selectedBase, selectedAffinity).entrySet().stream()
                    .sorted(java.util.Comparator.comparing(entry -> affinity == null || !affinity.recommendations.contains(entry.getKey())))
                    .map(entry -> option(entry.getKey(), entry.getValue().title(), "B")).toList());
            if ("creature_angel".equals(selectedBase)) evolutions.add(option("coming_virtues", "Virtues - Coming Soon", "B"));
            if ("creature_undead".equals(selectedBase)) evolutions.add(option("coming_revenant", "Revenant - Coming Soon", "B"));
            visibleEntries = evolutions;
        } else {
            var offers = new java.util.ArrayList<>(SubclassCatalog.offers(selectedPath, selectedTier, selectedBase, selectedAffinity));
            if (SubclassCatalog.refitAllowed(selectedPath, selectedTier, selectedBase, selectedSpecialty, selectedAffinity)) {
                offers.add(option(SubclassCatalog.REFIT, "Refit Gearbox", selectedTier));
            }
            offers.sort(java.util.Comparator.comparing(this::isLocked));
            visibleEntries = offers;
        }
        ledger.setExtent(visibleEntries.size() * rowHeight);
        refreshDetail();
    }

    private boolean isLocked(ClassEntry entry) {
        if (entry.id.startsWith("coming_")) return true;
        return !choosingAffinity() && !choosingBase() && !choosingSpecialty() && !SubclassCatalog.REFIT.equals(entry.id)
                && !SubclassCatalog.unlocked(entry, selectedSpecialty, selectedAffinity);
    }

    private boolean canConfirm(ClassEntry entry) {
        return !isLocked(entry) && (choosingAffinity() || choosingBase() || choosingSpecialty() || nextClaim());
    }

    private String heading() {
        if (!pathPicked) return "CHOOSE A PATH";
        if (choosingAffinity()) return "CHOOSE A MAGE AFFINITY";
        if (choosingBase()) return "creature".equals(selectedPath) ? "CHOOSE YOUR FORM" : "CHOOSE A SUBCLASS";
        if (choosingSpecialty()) return "creature".equals(selectedPath) ? "EVOLVE" : "CHOOSE A SPECIALIZATION";
        return "GEARBOXES";
    }

    private String entryName(ClassEntry entry) {
        return choosingAffinity() || choosingBase() || choosingSpecialty() || SubclassCatalog.REFIT.equals(entry.id)
                ? entry.name : entry.name + " Gearbox";
    }

    private void applySelection(ClassEntry entry) {
        if (!canConfirm(entry)) {
            playUiSound(0.55F, 0.5F);
            return;
        }
        if (choosingAffinity()) {
            selectedAffinity = entry.id;
            if (!lockedBase.isEmpty()) {
                requestClass(SubclassCatalog.AFFINITY, false);
                return;
            }
        } else if (choosingBase()) {
            selectedBase = entry.id;
            selectedTier = migrating() && highestClaimed >= 2 ? "B" : TIERS.get(Math.min(TIERS.size() - 1, highestClaimed + 1));
            if (migrating() && highestClaimed < 2) requestClass(SubclassCatalog.MIGRATE, false);
        } else if (choosingSpecialty()) {
            selectedSpecialty = entry.id;
            if (migrating()) requestClass(SubclassCatalog.MIGRATE, false);
        } else {
            requestClass(entry.id, false);
            return;
        }
        previewClassId = "";
        ledger.offset = 0;
        detail.offset = 0;
        refreshEntries();
    }

    private void refreshDetail() {
        Optional<ClassEntry> entry = previewEntry();
        int textWidth = Math.max(1, detail.view.w - 8);
        if (showingLockedAbilities) {
            var spec = SubclassCatalog.specialization(lockedPath, lockedBase, lockedSpecialty, lockedAffinity);
            if (spec != null) {
                detailName = font.split(Component.literal(spec.title()), textWidth);
                detailPrice = List.of();
                String body = spec.ability() + "\n" + spec.description() + " " + spec.bonus()
                        + combatKitPreview(lockedSpecialty);
                detailDoctrine = font.split(Component.literal(body), textWidth);
                detail.setExtent(42 + (detailName.size() + detailDoctrine.size()) * LINE_H);
                return;
            }
            showingLockedAbilities = false;
        }
        detailName = font.split(Component.literal(entry.map(this::entryName).orElse(heading())), textWidth);
        detailPrice = List.of();
        String body = pathPicked ? "Choose an entry to preview." : "Choose a role on the left.";
        if (entry.isPresent()) {
            ClassEntry value = entry.get();
            if (value.id.startsWith("coming_")) {
                body = "Not available yet.";
            } else if (choosingAffinity()) {
                body = "Choose a ranged Elementalist or a close-range Spellblade. Gearbox spells match your affinity.";
            } else if (choosingBase()) {
                List<String> specs = SubclassCatalog.specializations(selectedPath, value.id, selectedAffinity).values().stream()
                        .map(SubclassCatalog.Specialization::title).toList();
                body = "Available specializations at B: " + String.join(", ", specs)
                        + (migrating() ? ". Your earlier kit claims are kept." : ".");
            } else if (choosingSpecialty()) {
                var spec = SubclassCatalog.specialization(selectedPath, selectedBase, value.id, selectedAffinity);
                if (spec != null) {
                    body = spec.ability() + ": " + spec.description() + " " + spec.bonus();
                    body += combatKitPreview(value.id);
                    var lockedGear = SubclassCatalog.offers(selectedPath, "B", selectedBase, selectedAffinity).stream()
                            .filter(box -> !GearboxLoadouts.requiredSpecialty(box).isBlank()
                                    && SubclassCatalog.unlocked(box, value.id, selectedAffinity))
                            .limit(4).map(box -> box.name).toList();
                    if (!lockedGear.isEmpty()) body += " B gear: " + String.join(", ", lockedGear) + ".";
                }
            } else {
                detailPrice = font.split(Component.literal("Tier " + value.tier + " / " + tierCost(value.tier)), textWidth);
                boolean refit = SubclassCatalog.REFIT.equals(value.id);
                List<String> itemIds = refit ? SubclassCatalog.refitItems(selectedPath, selectedTier) : GearboxLoadouts.items(value);
                body = "";
                if (!refit) {
                    String required = GearboxLoadouts.requiredSpecialty(value);
                    if (!required.isBlank() && !required.equals(selectedSpecialty))
                        body += "Locked: requires " + SubclassCatalog.activeTitle(selectedPath, selectedBase, required, selectedAffinity) + ". ";
                    if (!GearboxLoadouts.matchesAffinity(value, selectedAffinity)) {
                        var affinity = SubclassCatalog.MageAffinity.find(selectedAffinity);
                        body += "Locked: its spells do not match your " + (affinity == null ? "" : affinity.title + " ") + "affinity. ";
                    }
                }
                if (!nextClaim()) body += TIERS.indexOf(selectedTier) <= highestClaimed ? "Already claimed tier. " : "Future tier. ";
                int totems = GearboxLoadouts.totemCount(value);
                body += "Contains: " + itemIds.stream()
                        .map(id -> id.equals("minecraft:totem_of_undying") && totems > 0
                                ? itemName(id) + " x" + totems : itemName(id))
                        .collect(java.util.stream.Collectors.joining(", ")) + ".";
                if (totems > 0 && SubclassCatalog.TIERS.indexOf(value.tier) > 0)
                    body += " Tier enchantments apply where supported by the equipment.";
                if (!refit) {
                    var spells = GearboxLoadouts.spellPreview(value, selectedAffinity);
                    if (!spells.isEmpty()) body += "\n\nSpells\n" + spells.stream().map(slot -> {
                        String id = slot.id();
                        var spell = io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(id);
                        String name = spell == null || !id.equals(spell.getSpellId()) ? id : spell.getDisplayName(minecraft.player).getString();
                        return name + " - Lv. " + slot.level();
                    }).collect(java.util.stream.Collectors.joining("\n"));
                }
            }
        }
        detailDoctrine = font.split(Component.literal(body), textWidth);
        detail.setExtent(42 + (detailName.size() + detailPrice.size() + detailDoctrine.size()) * LINE_H);
    }

    private String itemName(String id) {
        var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(id));
        return item == null || item == Items.AIR ? id : item.getDescription().getString();
    }

    private void drawScene(GuiGraphics graphics) {
        graphics.fill(0, 0, width, height, 0xFF090808);
        graphics.fillGradient(0, 0, width, height, 0xFF251B19, 0xFF07090C);
        int horizon = Math.max(90, height / 3);
        graphics.fill(0, horizon, width, horizon + 2, 0x553B2D28);
        for (int y = horizon + 18; y < height; y += 18) {
            graphics.fill(0, y, width, y + 1, 0x221A242A);
        }
        for (int x = 18; x < width; x += 36) {
            int offset = ((x / 36) & 1) * 9;
            graphics.fill(x, horizon + offset, x + 1, height, 0x181F292D);
        }
        drawBanner(graphics, Math.max(6, frameX - 58), 0, 44, height, 0xFF8C2F39);
        drawBanner(graphics, Math.min(width - 50, frameX + frameW + 14), 0, 44, height, 0xFF24556A);
    }

    private void drawFrame(GuiGraphics graphics) {
        fillBevel(graphics, frameX, frameY, frameW, frameH, 14, 0xF00A0C0E);
        fillBevel(graphics, frameX + 5, frameY + 5, frameW - 10, frameH - 10, 10, 0xEE111417);
        bevelBorder(graphics, frameX, frameY, frameW, frameH, 14, 0xFFB68A49);
        border(graphics, frameX + 7, frameY + 7, frameW - 14, frameH - 14, 0xFF44382A);
        drawCornerOrnament(graphics, frameX + 17, frameY + 17, 1, 1);
        drawCornerOrnament(graphics, frameX + frameW - 17, frameY + 17, -1, 1);
        drawCornerOrnament(graphics, frameX + 17, frameY + frameH - 17, 1, -1);
        drawCornerOrnament(graphics, frameX + frameW - 17, frameY + frameH - 17, -1, -1);
        graphics.fill(frameX + inset, tierY - 8, frameX + frameW - inset, tierY - 7, 0xFF80683F);
        graphics.fill(frameX + inset, panelY - 6, frameX + frameW - inset, panelY - 5, 0xFF342B23);
    }

    private void drawHeader(GuiGraphics graphics) {
        graphics.drawCenteredString(font, Component.literal("HALL OF OATHS"), width / 2, frameY + (compact ? 9 : 13), 0xFFFFD37A);
        graphics.drawCenteredString(font, Component.literal("CLASS PROGRESSION"), width / 2, frameY + (compact ? 22 : 32), 0xFF9FB5C0);
        if (rollingRandom) return;

        String path = lockedPath.isEmpty() ? "Path unbound" : "Bound to " + cap(lockedPath);
        String identity = SubclassCatalog.activeTitle(selectedPath, selectedBase, selectedSpecialty, selectedAffinity);
        String summary = identity.isBlank() ? chosenSummary : identity + (chosenSummary.isEmpty() ? "" : " | " + chosenSummary);
        if (summary.isEmpty()) summary = "No gearbox claimed";
        String tier = "RANK " + selectedTier;
        int summaryX = listX;
        int tierX = detailX + detailW - font.width(tier);
        graphics.drawString(font, fit(path, summaryX - roleX - 5), roleX, chosenY, lockedPath.isEmpty() ? 0xFF9BA8AC : pathColor(lockedPath));
        graphics.drawString(font, fit(summary, tierX - summaryX - 6), summaryX, chosenY, 0xFFCDBE9D);
        graphics.drawString(font, tier, tierX, chosenY, tierColor(selectedTier));
    }

    private void drawRoleTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        List<String> paths = ClassDataLoader.get().paths;
        graphics.drawCenteredString(font, compact ? "ROLES" : "ROLE CRESTS", roleX + roleW / 2, panelY + 9, 0xFFBDAA84);
        roles.clip(graphics);
        for (int i = 0; i < paths.size(); i++) {
            Rect rect = roleRect(i);
            if (rect.y >= roles.view.y + roles.view.h || rect.y + rect.h <= roles.view.y) continue;
            String path = paths.get(i);
            boolean selected = path.equals(selectedPath);
            boolean locked = !lockedPath.isEmpty() && !lockedPath.equals(path);
            drawPlate(graphics, rect, selected, roles.view.contains(mouseX, mouseY) && rect.contains(mouseX, mouseY) && !locked, locked, pathColor(path));
            int labelColor = locked ? 0xFF8997A0 : 0xFFF1E7D2;
            if (rect.w < 64) {
                renderRoleIcon(graphics, path, rect.x + (rect.w - 14) / 2, rect.y + 2, 14, locked);
                graphics.drawCenteredString(font, fit(cap(path), rect.w - 4), rect.x + rect.w / 2, rect.y + rect.h - font.lineHeight - 5, labelColor);
                continue;
            }
            int iconSize = compact ? 16 : 24;
            renderRoleIcon(graphics, path, rect.x + 4, rect.y + (rect.h - iconSize) / 2, iconSize, locked);
            int textX = rect.x + iconSize + 7;
            int textWidth = rect.x + rect.w - textX - 3;
            int bottomPadding = selected ? 6 : 4;
            int usableHeight = rect.h - 3 - bottomPadding;
            int twoLineHeight = font.lineHeight * 2 + 2;
            boolean showMotto = textWidth >= 67 && twoLineHeight <= usableHeight;
            int textHeight = showMotto ? twoLineHeight : font.lineHeight;
            int labelY = rect.y + 3 + Math.max(0, (usableHeight - textHeight) / 2);
            graphics.drawString(font, fit(cap(path), textWidth), textX, labelY, labelColor);
            if (showMotto) {
                graphics.drawString(font, fit(roleMotto(path), textWidth), textX, labelY + font.lineHeight + 2,
                        locked ? 0xFF8997A0 : pathColor(path));
            }
        }
        graphics.disableScissor();
        roles.drawBar(graphics, pathColor(selectedPath));
    }

    private void drawTierTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        ClassProgressionData data = ClassDataLoader.get();
        for (int i = 0; i < TIERS.size(); i++) {
            String tier = TIERS.get(i);
            Rect rect = tierRect(i);
            boolean selected = tier.equals(selectedTier);
            int cost = data.costs != null && data.costs.containsKey(tier) ? data.costs.get(tier) : 0;
            drawTierSeal(graphics, rect, tier, cost, selected, rect.contains(mouseX, mouseY));
        }

        drawButton(graphics, randomRect, rollingRandom ? "FATE TURNING" : "RANDOM GEARBOX", !choosingAffinity() && !choosingBase() && !choosingSpecialty() && nextClaim(), randomRect.contains(mouseX, mouseY), 0xFFD29B42);
    }

    private void drawPanels(GuiGraphics graphics) {
        fillBevel(graphics, roleX, panelY, roleW, panelH, 7, 0xD00D1113);
        bevelBorder(graphics, roleX, panelY, roleW, panelH, 7, 0xFF4C4030);
        fillBevel(graphics, listX, panelY, listW, panelH, 7, 0xE0151411);
        bevelBorder(graphics, listX, panelY, listW, panelH, 7, 0xFF80683F);
        fillBevel(graphics, detailX, panelY, detailW, panelH, 7, 0xDC0E1418);
        bevelBorder(graphics, detailX, panelY, detailW, panelH, 7, pathColor(selectedPath));
        graphics.fill(detailX + 4, panelY + 4, detailX + 7, panelY + panelH - 4, pathColor(selectedPath));
        graphics.drawString(font, fit(heading(), listW - 40), ledger.view.x, panelY + 9, 0xFFE2C98B);
        String count = Integer.toString(visibleEntries.size());
        if (listW >= 190) count += " CANDIDATES";
        graphics.drawString(font, count, listX + listW - 9 - font.width(count), panelY + 9, 0xFF99A6A9);
        graphics.drawCenteredString(font, "OATH SEAL", detailX + detailW / 2, panelY + 9, 0xFFE2C98B);
    }

    private void drawClassList(GuiGraphics graphics, int mouseX, int mouseY) {
        ledger.clip(graphics);
        for (int index = ledger.offset / rowHeight; index < visibleEntries.size(); index++) {
            Rect rect = rowRect(index);
            if (rect.y >= ledger.view.y + ledger.view.h) break;
            ClassEntry entry = visibleEntries.get(index);
            boolean selected = entry.id.equals(previewClassId);
            boolean hover = ledger.view.contains(mouseX, mouseY) && rect.contains(mouseX, mouseY);
            int background = selected ? 0xD03D3020 : hover ? 0xBB28241C : (index & 1) == 0 ? 0x991B1A17 : 0x77100F0E;
            fillBevel(graphics, rect.x, rect.y, rect.w, rect.h, 3, background);
            graphics.fill(rect.x + 2, rect.y + 3, rect.x + 4, rect.y + rect.h - 3, tierColor(entry.tier));
            String meta = isLocked(entry) ? "LOCKED" : "";
            int nameX = rect.x + 9;
            int metaX = rect.x + rect.w - font.width(meta) - 6;
            int nameWidth = metaX - nameX - (meta.isEmpty() ? 0 : 7);
            int textY = rect.y + (rect.h - font.lineHeight) / 2;
            graphics.drawString(font, fit(entryName(entry), nameWidth), nameX, textY, selected ? 0xFFFFE8A8 : isLocked(entry) ? 0xFF928E87 : 0xFFE5DED0);
            if (!meta.isEmpty()) graphics.drawString(font, meta, metaX, textY, selected ? tierColor(entry.tier) : 0xFF9EACB0);
        }
        if (visibleEntries.isEmpty()) {
            graphics.drawCenteredString(font, fit(pathPicked ? "No gearboxes in this tier." : "Pick a role crest.", ledger.view.w - 4),
                    ledger.view.x + ledger.view.w / 2, ledger.view.y + 8, 0xFF9CA9B0);
        }
        graphics.disableScissor();
        ledger.drawBar(graphics, 0xFF4ECDC4);
    }

    private void drawClassDetail(GuiGraphics graphics) {
        Rect view = detail.view;
        Optional<ClassEntry> selected = previewEntry();
        int x = view.x + 4;
        int y = view.y + 2 - detail.offset;
        detail.clip(graphics);
        renderRoleIcon(graphics, selectedPath, x, y, 20, false);
        graphics.drawString(font, fit(cap(selectedPath), view.w - 31), x + 25, y + 6, pathColor(selectedPath));
        y += 27;
        for (FormattedCharSequence line : detailName) {
            graphics.drawString(font, line, x, y, showingLockedAbilities || selected.isPresent() ? 0xFFFFE1A0 : 0xFF9CA9B0);
            y += LINE_H;
        }
        for (FormattedCharSequence line : detailPrice) {
            graphics.drawString(font, line, x, y, tierColor(selectedTier));
            y += LINE_H;
        }
        for (FormattedCharSequence line : detailDoctrine) {
            graphics.drawString(font, line, x, y + 4, 0xFFC2C7C5);
            y += LINE_H;
        }
        graphics.disableScissor();
        detail.drawBar(graphics, pathColor(selectedPath));
    }

    private void drawButtons(GuiGraphics graphics, int mouseX, int mouseY) {
        boolean canConfirm = !showingLockedAbilities && previewEntry().filter(this::canConfirm).isPresent();
        boolean canGoBack = showingLockedAbilities || previewEntry().isPresent() || lockedBase.isEmpty() && !selectedBase.isEmpty()
                || lockedSpecialty.isEmpty() && !selectedSpecialty.isEmpty();
        drawButton(graphics, confirmRect, "CONFIRM", canConfirm, confirmRect.contains(mouseX, mouseY), 0xFFD5AD54);
        drawButton(graphics, cancelRect, "BACK", canGoBack, cancelRect.contains(mouseX, mouseY), 0xFF8E4C4C);
        if (!lockedSpecialty.isEmpty())
            drawButton(graphics, abilitiesRect, "SKILLS", true, abilitiesRect.contains(mouseX, mouseY), 0xFF70C9E0);
    }

    private void drawRollOverlay(GuiGraphics graphics) {
        if (!rollingRandom || rollingEntries.isEmpty()) {
            return;
        }
        ClassEntry preview = rollingEntries.get(Math.floorMod(rollingPreviewIndex, rollingEntries.size()));
        int centerX = frameX + frameW / 2;
        int centerY = frameY + frameH / 2;
        graphics.fill(frameX + 8, frameY + 66, frameX + frameW - 8, frameY + frameH - 8, 0xD9050709);
        for (int i = 0; i < 8; i++) {
            int reach = 54 + i * 14;
            int color = (i & 1) == 0 ? 0x558F6A2E : 0x334A7183;
            graphics.fill(centerX - reach, centerY - 1, centerX - reach + 18, centerY + 1, color);
            graphics.fill(centerX + reach - 18, centerY - 1, centerX + reach, centerY + 1, color);
        }
        int overlayWidth = Math.min(460, frameW - 24);
        fillBevel(graphics, centerX - overlayWidth / 2, centerY - 63, overlayWidth, 126, 12, 0xF0151210);
        bevelBorder(graphics, centerX - overlayWidth / 2, centerY - 63, overlayWidth, 126, 12, tierColor(preview.tier));
        renderRoleIcon(graphics, rollingPath, centerX - 16, centerY - 57, 32, false);
        graphics.drawCenteredString(font, Component.literal("THE LOT IS TURNING"), centerX, centerY - 16, 0xFFD8C18C);
        graphics.drawCenteredString(font, Component.literal(fit(preview.name, overlayWidth - 24)), centerX, centerY + 9, tierColor(preview.tier));
        graphics.drawCenteredString(font, Component.literal(cap(rollingPath).toUpperCase(Locale.ROOT) + "  /  RANK " + rollingTier), centerX, centerY + 30, 0xFFBAC2C3);
    }

    private void startRandomRoll() {
        if (minecraft == null || minecraft.player == null || rollingRandom) {
            return;
        }
        if (choosingAffinity() || choosingBase() || choosingSpecialty() || !nextClaim()) return;
        rollingEntries = visibleEntries.stream().filter(entry -> !isLocked(entry)).toList();
        if (rollingEntries.isEmpty()) {
            playUiSound(0.55F, 0.5F);
            return;
        }
        rollingPath = selectedPath;
        rollingTier = selectedTier;
        rollingTicks = 0;
        rollingPreviewIndex = random.nextInt(rollingEntries.size());
        rollingRandom = true;
        playUiSound(0.9F, 0.8F);
    }

    private void requestClass(String classId, boolean random) {
        requestClass(selectedPath, selectedTier, classId, random);
    }

    private void requestClass(String path, String tier, String classId, boolean random) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        ClassProgressionNetwork.CHANNEL.sendToServer(new SelectClassPacket(path, tier, classId, random, selectedBase, selectedSpecialty, selectedAffinity));
    }

    private void openSkillUpgrades() {
        var specialization = SubclassCatalog.specialization(lockedPath, lockedBase, lockedSpecialty, lockedAffinity);
        if (specialization == null || highestClaimed < 2 || minecraft == null) return;
        var names = new java.util.ArrayList<>(List.of("Passive / " + specialization.ability(), "Skill 1", "Skill 2", "Ultimate"));
        var details = new java.util.ArrayList<>(List.of(specialization.description() + " " + specialization.bonus(),
                "", "", ""));
        var evolutions = new java.util.ArrayList<List<String>>();
        var passive = new java.util.ArrayList<String>();
        for (int level = 1; level <= 4; level++) {
            if ("dark_knight".equals(lockedSpecialty))
                passive.add("Lv." + level + " / " + (8 + 2 * (level - 1)) + "% outside Raven Eclipse. Ultimate slashes retain their own 20% chance.");
            else if ("great_knight".equals(lockedSpecialty))
                passive.add("Lv." + level + " / +" + (10 + 10 * level) + "% max health. Stacks with Warrior tier bonuses.");
            else if (List.of("sharpshooter", "volley_captain", "soul_duelist", "windblade", "trailwarden", "siege_marksman",
                    "arcane_artillerist", "assassin", "shadow_shinobi", "poisoner", "trapmaster").contains(lockedSpecialty))
                passive.add("Lv." + level + " / Visual upgrade. Passive gameplay values stay tied to class tier.");
            else
                passive.add("Lv." + level + " / Adds " + (level - 1)
                        + " potency ranks to this specialization's combat bonuses. Triggered effects gain an animated crest at Lv.2+.");
        }
        evolutions.add(passive);
        int slots = SkillUpgrades.slots(lockedSpecialty);
        if (slots == 5) { names.set(3, "Skill 3"); names.add("Ultimate"); details.add(""); }
        for (int i = 1; i < slots; i++) evolutions.add(List.of());
        try {
            Class<?> bridge = Class.forName("com.rabpitz.classskilltree.client.SkillTreeClient");
            String[][] skills = (String[][]) bridge.getMethod("specializationSkills", String.class).invoke(null, lockedSpecialty);
            if ("soul_duelist".equals(lockedSpecialty)) {
                long balance = (long) bridge.getMethod("soulBalance").invoke(null);
                if (balance >= 0) details.set(0, details.get(0) + "\n\nStored souls: " + balance
                        + "\nSoul Harvest Attack Damage: +" + String.format(java.util.Locale.ROOT, "%.1f", balance * .1));
            }
            for (int i = 0; i < Math.min(slots - 1, skills.length); i++) {
                names.set(i + 1, skills[i][0]);
                details.set(i + 1, skills[i][1]);
                evolutions.set(i + 1, java.util.Arrays.asList(skills[i]).subList(2, skills[i].length));
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // Base class details remain readable with a standalone Class Progression install.
        }
        minecraft.setScreen(new SpecializationUpgradeScreen(state, names, details, evolutions));
    }

    private static String combatKitPreview(String specialization) {
        try {
            return (String) Class.forName("com.rabpitz.classskilltree.client.SkillTreeClient")
                    .getMethod("specializationPreview", String.class).invoke(null, specialization);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return "";
        }
    }

    private Optional<ClassEntry> previewEntry() {
        if (previewClassId == null || previewClassId.isEmpty()) {
            return Optional.empty();
        }
        return visibleEntries.stream().filter(entry -> entry.id.equals(previewClassId)).findFirst();
    }

    private Optional<ClassEntry> rowAt(double mouseX, double mouseY) {
        if (!ledger.view.contains(mouseX, mouseY)) return Optional.empty();
        int index = ((int) (mouseY - ledger.view.y) + ledger.offset) / rowHeight;
        return index < visibleEntries.size() && rowRect(index).contains(mouseX, mouseY)
                ? Optional.of(visibleEntries.get(index)) : Optional.empty();
    }

    private Rect rowRect(int index) {
        Rect view = ledger.view;
        return new Rect(view.x, view.y + index * rowHeight - ledger.offset, view.w, rowHeight - 3);
    }

    private Rect roleRect(int index) {
        Rect view = roles.view;
        return new Rect(view.x, view.y + index * (roleHeight + 5) - roles.offset, view.w, roleHeight);
    }

    private Rect tierRect(int index) {
        int gap = compact ? 3 : 7;
        int available = randomRect.x - roleX - (compact ? 6 : 10) - gap * (TIERS.size() - 1);
        int left = roleX + index * gap + available * index / TIERS.size();
        int right = roleX + index * gap + available * (index + 1) / TIERS.size();
        return new Rect(left, tierY, right - left, randomRect.h);
    }

    private void drawTierSeal(GuiGraphics graphics, Rect rect, String tier, int cost, boolean selected, boolean hover) {
        int accent = tierColor(tier);
        int bg = selected ? 0xDD342A1D : hover ? 0xBB29241D : 0x99141210;
        fillBevel(graphics, rect.x, rect.y, rect.w, rect.h, 5, bg);
        bevelBorder(graphics, rect.x, rect.y, rect.w, rect.h, 5, selected ? accent : 0xFF554936);
        if (rect.w < 58) {
            graphics.drawCenteredString(font, Component.literal(tier), rect.x + rect.w / 2, rect.y + (rect.h - font.lineHeight) / 2, selected ? 0xFFFFEDB5 : accent);
            if (selected) graphics.fill(rect.x + 5, rect.y + rect.h - 4, rect.x + rect.w - 5, rect.y + rect.h - 2, accent);
            return;
        }
        graphics.fill(rect.x + rect.w / 2 - 1, rect.y + 4, rect.x + rect.w / 2 + 1, rect.y + rect.h - 4, selected ? accent : 0xFF3A3329);
        graphics.drawCenteredString(font, Component.literal(tier), rect.x + rect.w / 4, rect.y + (rect.h - font.lineHeight) / 2, selected ? 0xFFFFEDB5 : accent);
        String price = tier.equals("D") ? "FREE" : cost + "e";
        graphics.drawCenteredString(font, Component.literal(price), rect.x + rect.w * 3 / 4, rect.y + 9, selected ? 0xFFF1E7D2 : 0xFF9CA3A3);
    }

    private void drawPlate(GuiGraphics graphics, Rect rect, boolean selected, boolean hover, boolean locked, int accent) {
        int bg = locked ? 0x7710141B : selected ? 0xCC193246 : hover ? 0xAA182A3A : 0x8810141B;
        fillBevel(graphics, rect.x, rect.y, rect.w, rect.h, 5, bg);
        bevelBorder(graphics, rect.x, rect.y, rect.w, rect.h, 5, selected ? accent : 0xFF263647);
        if (selected) {
            graphics.fill(rect.x + 4, rect.y + rect.h - 5, rect.x + rect.w - 4, rect.y + rect.h - 2, accent);
        }
    }

    private void drawButton(GuiGraphics graphics, Rect rect, String label, boolean active, boolean hover, int accent) {
        int bg = !active ? 0x77333333 : hover ? 0xCC2B4356 : 0xCC172838;
        fillBevel(graphics, rect.x, rect.y, rect.w, rect.h, 5, bg);
        bevelBorder(graphics, rect.x, rect.y, rect.w, rect.h, 5, active ? accent : 0xFF555555);
        graphics.drawCenteredString(font, Component.literal(fit(label, rect.w - 6)), rect.x + rect.w / 2, rect.y + (rect.h - font.lineHeight) / 2, active ? 0xFFEAF2FF : 0xFF888888);
    }

    private void border(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x, y, x + w, y + 1, color);
        graphics.fill(x, y + h - 1, x + w, y + h, color);
        graphics.fill(x, y, x + 1, y + h, color);
        graphics.fill(x + w - 1, y, x + w, y + h, color);
    }

    private void playUiSound(float pitch, float volume) {
        playSound(volume, pitch);
    }

    private void playSound(String ignored, float volume, float pitch) {
        playSound(volume, pitch);
    }

    private void playSound(float volume, float pitch) {
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.get(), Math.min(volume, 0.6F), pitch);
        }
    }

    private void fillBevel(GuiGraphics graphics, int x, int y, int w, int h, int cut, int color) {
        int c = Math.max(0, Math.min(cut, Math.min(w, h) / 2));
        graphics.fill(x + c, y, x + w - c, y + h, color);
        graphics.fill(x, y + c, x + w, y + h - c, color);
        for (int i = 0; i < c; i++) {
            graphics.fill(x + c - i, y + i, x + w - c + i, y + h - i, color);
        }
    }

    private void bevelBorder(GuiGraphics graphics, int x, int y, int w, int h, int cut, int color) {
        graphics.fill(x + cut, y, x + w - cut, y + 1, color);
        graphics.fill(x + cut, y + h - 1, x + w - cut, y + h, color);
        graphics.fill(x, y + cut, x + 1, y + h - cut, color);
        graphics.fill(x + w - 1, y + cut, x + w, y + h - cut, color);
        for (int i = 0; i < cut; i++) {
            graphics.fill(x + cut - i - 1, y + i, x + cut - i, y + i + 1, color);
            graphics.fill(x + w - cut + i, y + i, x + w - cut + i + 1, y + i + 1, color);
            graphics.fill(x + cut - i - 1, y + h - i - 1, x + cut - i, y + h - i, color);
            graphics.fill(x + w - cut + i, y + h - i - 1, x + w - cut + i + 1, y + h - i, color);
        }
    }

    private void drawCornerOrnament(GuiGraphics graphics, int x, int y, int sx, int sy) {
        int color = 0xAAFFD166;
        graphics.fill(Math.min(x, x + sx * 18), Math.min(y, y + sy), Math.max(x, x + sx * 18) + 1, Math.max(y, y + sy) + 1, color);
        graphics.fill(Math.min(x, x + sx), Math.min(y, y + sy * 18), Math.max(x, x + sx) + 1, Math.max(y, y + sy * 18) + 1, color);
        graphics.fill(Math.min(x + sx * 5, x + sx * 11), Math.min(y + sy * 5, y + sy * 11),
                Math.max(x + sx * 5, x + sx * 11) + 1, Math.max(y + sy * 5, y + sy * 11) + 1, 0x663A7992);
    }

    private void drawBanner(GuiGraphics graphics, int x, int y, int w, int h, int color) {
        graphics.fill(x + 6, y, x + w - 6, y + h - 18, 0xAA111316);
        graphics.fill(x + 9, y, x + w - 9, y + h - 22, color & 0xCCFFFFFF);
        graphics.fill(x + 9, y + 8, x + 12, y + h - 28, 0x66E9C46A);
        graphics.fill(x + w - 12, y + 8, x + w - 9, y + h - 28, 0x553A241C);
        graphics.fill(x + 9, y + h - 22, x + w / 2, y + h - 8, color & 0xCCFFFFFF);
        graphics.fill(x + w / 2, y + h - 8, x + w - 9, y + h - 22, color & 0xCCFFFFFF);
    }

    private void renderRoleIcon(GuiGraphics graphics, String path, int x, int y, int size, boolean locked) {
        ItemStack stack = new ItemStack(roleItem(path));
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(size / 16.0F, size / 16.0F, 1.0F);
        graphics.renderItem(stack, 0, 0);
        graphics.pose().popPose();
        if (locked) graphics.fill(x, y, x + size, y + size, 0x7708090A);
    }

    private String fit(String text, int maxWidth) {
        if (maxWidth <= 0) return "";
        if (font.width(text) <= maxWidth) return text;
        String ellipsis = "...";
        return maxWidth < font.width(ellipsis) ? font.plainSubstrByWidth(text, maxWidth)
                : font.plainSubstrByWidth(text, maxWidth - font.width(ellipsis)) + ellipsis;
    }

    private String tierCost(String tier) {
        ClassProgressionData data = ClassDataLoader.get();
        int cost = data.costs == null ? 0 : data.costs.getOrDefault(tier, 0);
        return tier.equals("D") ? "NO TRIBUTE" : cost + " EMERALDS";
    }

    private static net.minecraft.world.item.Item roleItem(String path) {
        return switch (path) {
            case "warrior" -> Items.DIAMOND_SWORD;
            case "archer" -> Items.BOW;
            case "mage" -> Items.ENCHANTED_BOOK;
            case "rogue" -> Items.ENDER_EYE;
            case "creature" -> Items.SOUL_LANTERN;
            default -> Items.NETHER_STAR;
        };
    }

    private static String roleMotto(String path) {
        return switch (path) {
            case "warrior" -> "Hold the line";
            case "archer" -> "Rule the range";
            case "mage" -> "Command the arcane";
            case "rogue" -> "Own the shadow";
            case "creature" -> "Choose your form";
            default -> "Unwritten oath";
        };
    }

    private static String roleDoctrine(String path) {
        return switch (path) {
            case "warrior" -> "A frontline oath built around endurance, crushing melee pressure, royal formations, and battlefield control.";
            case "archer" -> "A ranged oath of distance, precision, projectile mastery, hunting marks, and overwhelming arrow formations.";
            case "mage" -> "An arcane oath that turns elemental spell schools, mana control, reactions, and grand invocations into siege weapons.";
            case "rogue" -> "A shadow oath focused on critical strikes, execution windows, poison, bleed, evasion, and rapid chained attacks.";
            case "creature" -> "Choose Angel or Undead. Virtues, Revenant, and Demon are coming soon.";
            default -> "This oath has not yet been written into the progression ledger.";
        };
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String cap(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }

    private static String clean(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z_]", "");
    }

    private static int tierColor(String tier) {
        return switch (tier) {
            case "S" -> 0xFFFFD166;
            case "SS" -> 0xFFFFA500;
            case "A" -> 0xFFFF6B6B;
            case "B" -> 0xFFC77DFF;
            case "C" -> 0xFF4D96FF;
            default -> 0xFF7AE582;
        };
    }

    private static int pathColor(String path) {
        return switch (path) {
            case "warrior" -> 0xFFFF6B4A;
            case "archer" -> 0xFF8BEF79;
            case "mage" -> 0xFF8BE9FD;
            case "rogue" -> 0xFFC77DFF;
            case "creature" -> 0xFF7DE9CB;
            default -> 0xFFFFFFFF;
        };
    }

    private static final class ScrollPane {
        private Rect view = Rect.ZERO;
        private int offset;
        private int extent;
        private double grabOffset;

        void setExtent(int extent) {
            this.extent = extent;
            scrollTo(offset);
        }

        int maxOffset() {
            return Math.max(0, extent - view.h);
        }

        void scrollTo(int y) {
            offset = clamp(y, 0, maxOffset());
        }

        Rect track() {
            return new Rect(view.x + view.w + 2, view.y, 6, view.h);
        }

        Rect thumb() {
            Rect rail = track();
            int size = Math.min(rail.h - 1, Math.max(10, rail.h * rail.h / extent));
            return new Rect(rail.x, rail.y + (rail.h - size) * offset / maxOffset(), rail.w, size);
        }

        boolean grab(double x, double y) {
            if (maxOffset() == 0 || !track().contains(x, y)) return false;
            Rect thumb = thumb();
            grabOffset = thumb.contains(x, y) ? y - thumb.y : thumb.h / 2.0;
            drag(y);
            return true;
        }

        void drag(double y) {
            if (maxOffset() == 0) return;
            Rect thumb = thumb();
            scrollTo((int) Math.round((y - track().y - grabOffset) * maxOffset() / (track().h - thumb.h)));
        }

        void clip(GuiGraphics graphics) {
            graphics.enableScissor(view.x, view.y, view.x + view.w, view.y + view.h);
        }

        void drawBar(GuiGraphics graphics, int color) {
            if (maxOffset() == 0 || view.h < 2) return;
            Rect rail = track();
            Rect thumb = thumb();
            graphics.fill(rail.x + 1, rail.y, rail.x + rail.w - 1, rail.y + rail.h, 0xFF172333);
            graphics.fill(thumb.x + 1, thumb.y, thumb.x + thumb.w - 1, thumb.y + thumb.h, color);
        }
    }

    private record Rect(int x, int y, int w, int h) {
        static final Rect ZERO = new Rect(0, 0, 0, 0);

        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }
}
