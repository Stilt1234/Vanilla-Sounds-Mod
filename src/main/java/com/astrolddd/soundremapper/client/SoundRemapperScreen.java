package com.astrolddd.soundremapper.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SoundRemapperScreen extends Screen {
    private static final int PANEL_WIDTH = 220;
    private static final int PANEL_HEIGHT = 230;
    private static final int ROW_HEIGHT = 26;
    private static final int SEARCH_HEIGHT = 18;
    private static final int HEADER_HEIGHT = 36;
    private static final int FOOTER_HEIGHT = 22;
    private static final int RESET_WIDTH = 54;
    private static final int RESET_HEIGHT = 16;

    private final List<SoundRemapperCatalog.SoundItem> sourceSounds = SoundRemapperCatalog.sourceSounds();
    private final List<SoundRemapperCatalog.SoundItem> targetSounds = SoundRemapperCatalog.currentTargets();
    private final List<SoundRemapperCatalog.SoundItem> filteredSource = new ArrayList<>();
    private final List<SoundRemapperCatalog.SoundItem> filteredTarget = new ArrayList<>();

    private TextFieldWidget sourceSearch;
    private TextFieldWidget targetSearch;
    private String sourceQuery = "";
    private String targetQuery = "";
    private int sourceScroll;
    private int targetScroll;
    private SoundRemapperCatalog.SoundItem draggedSound;
    private boolean resourcePackWarning;

    public SoundRemapperScreen() {
        super(Text.literal("Sound Remapper"));
    }

    @Override
    protected void init() {
        int leftX = leftX();
        int rightX = rightX();
        int panelY = panelY();

        sourceSearch = new TextFieldWidget(textRenderer, leftX + 8, panelY + 23, PANEL_WIDTH - 16, SEARCH_HEIGHT, Text.literal("Search sounds"));
        sourceSearch.setPlaceholder(Text.literal("Search sounds"));
        sourceSearch.setText(sourceQuery);
        sourceSearch.setChangedListener(value -> {
            sourceQuery = value;
            sourceScroll = 0;
            refreshFilters();
        });

        targetSearch = new TextFieldWidget(textRenderer, rightX + 8, panelY + 23, PANEL_WIDTH - 16, SEARCH_HEIGHT, Text.literal("Search current"));
        targetSearch.setPlaceholder(Text.literal("Search current"));
        targetSearch.setText(targetQuery);
        targetSearch.setChangedListener(value -> {
            targetQuery = value;
            targetScroll = 0;
            refreshFilters();
        });

        addSelectableChild(sourceSearch);
        addSelectableChild(targetSearch);
        refreshFilters();
        resourcePackWarning = SoundRemapperCatalog.hasEnabledResourcePackWithSounds();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        drawWindow(context, mouseX, mouseY);
        drawPanels(context, mouseX, mouseY, delta);
        drawAssignments(context);
        drawDraggedSound(context, mouseX, mouseY);
    }

    private void drawWindow(DrawContext context, int mouseX, int mouseY) {
        int x = windowX();
        int y = topY();
        int w = windowWidth();
        int h = windowHeight();

        context.fill(x, y, x + w, y + h, 0xE015171B);
        context.drawBorder(x, y, w, h, 0xFF7A8799);
        context.fill(x + w / 2 - 1, y + HEADER_HEIGHT + 3, x + w / 2 + 1, y + h - FOOTER_HEIGHT - 6, 0xFF4F5967);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, y + 7, 0xFFFFFFFF);
        drawResetButton(context, mouseOverResetButton(mouseX, mouseY));

        if (resourcePackWarning) {
            String warning = "Resource pack sounds active";
            int warningWidth = textRenderer.getWidth(warning) + 12;
            int warningX = x + w - warningWidth - 7;
            context.fill(warningX, y + 5, warningX + warningWidth, y + 20, 0xFF5B3214);
            context.drawBorder(warningX, y + 5, warningWidth, 15, 0xFFFFB351);
            context.drawTextWithShadow(textRenderer, warning, warningX + 6, y + 9, 0xFFFFDCAA);
        }
    }

    private void drawPanels(DrawContext context, int mouseX, int mouseY, float delta) {
        drawPanel(context, leftX(), panelY(), "Provided sounds", filteredSource, sourceScroll, true, mouseX, mouseY);
        drawPanel(context, rightX(), panelY(), "Current game sounds", filteredTarget, targetScroll, false, mouseX, mouseY);
        sourceSearch.render(context, mouseX, mouseY, delta);
        targetSearch.render(context, mouseX, mouseY, delta);
    }

    private void drawResetButton(DrawContext context, boolean hovered) {
        int x = resetButtonX();
        int y = resetButtonY();
        context.fill(x, y, x + RESET_WIDTH, y + RESET_HEIGHT, hovered ? 0xFF673035 : 0xFF3A2227);
        context.drawBorder(x, y, RESET_WIDTH, RESET_HEIGHT, hovered ? 0xFFFF8F8F : 0xFFB85E66);
        context.drawCenteredTextWithShadow(textRenderer, "Reset", x + RESET_WIDTH / 2, y + 4, 0xFFFFD7D7);
    }

    private void drawPanel(DrawContext context, int x, int y, String heading, List<SoundRemapperCatalog.SoundItem> items, int scroll, boolean source, int mouseX, int mouseY) {
        context.drawTextWithShadow(textRenderer, heading, x + 8, y + 2, 0xFFE8EEF8);

        int listX = x + 8;
        int listY = y + 46;
        int listW = PANEL_WIDTH - 16;
        int listH = PANEL_HEIGHT - 54;
        context.fill(listX, listY, listX + listW, listY + listH, 0xFF0D1014);
        context.drawBorder(listX, listY, listW, listH, 0xFF404957);

        context.enableScissor(listX, listY, listX + listW, listY + listH);
        int maxVisible = listH / ROW_HEIGHT;
        for (int i = 0; i < maxVisible && scroll + i < items.size(); i++) {
            SoundRemapperCatalog.SoundItem item = items.get(scroll + i);
            int rowY = listY + i * ROW_HEIGHT;
            boolean hovered = mouseX >= listX && mouseX < listX + listW && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            int color = hovered ? 0xFF26384C : 0xFF161C24;
            if (item.equals(draggedSound)) {
                color = 0xFF315139;
            }
            context.fill(listX + 1, rowY + 1, listX + listW - 1, rowY + ROW_HEIGHT - 1, color);

            Identifier replacement = source ? null : SoundRemapperAssignments.getReplacement(item.id());
            String displayLabel = item.label();
            int labelX = listX + 6;
            if (replacement != null) {
                context.fill(listX + 6, rowY + 7, listX + 12, rowY + 13, 0xFFFF3B30);
                labelX = listX + 16;
                displayLabel = item.label() + " -> " + sourceLabel(replacement);
            }

            context.drawTextWithShadow(textRenderer, trim(displayLabel, listW - (replacement == null ? 12 : 22)), labelX, rowY + 4, source ? 0xFFCDEBFF : 0xFFFFE2C2);
            context.drawTextWithShadow(textRenderer, trim(item.id().toString(), listW - 12), listX + 6, rowY + 15, 0xFF9BA7B7);
        }
        context.disableScissor();

        if (items.size() > maxVisible) {
            int barH = Math.max(18, listH * maxVisible / items.size());
            int maxScroll = Math.max(1, items.size() - maxVisible);
            int barY = listY + (listH - barH) * scroll / maxScroll;
            context.fill(listX + listW - 4, barY, listX + listW - 1, barY + barH, 0xFF8EA0B8);
        }
    }

    private void drawAssignments(DrawContext context) {
        int x = rightX() + 8;
        int y = topY() + HEADER_HEIGHT + PANEL_HEIGHT + 4;
        int w = PANEL_WIDTH - 16;
        Map<Identifier, Identifier> assignments = SoundRemapperAssignments.all();
        String summary = assignments.isEmpty() ? "No remaps yet" : assignments.size() + " remap(s) saved";
        context.fill(x, y, x + w, y + 13, 0xFF172114);
        context.drawTextWithShadow(textRenderer, summary, x + 5, y + 3, 0xFFB8F5B4);
    }

    private void drawDraggedSound(DrawContext context, int mouseX, int mouseY) {
        if (draggedSound == null) {
            return;
        }

        int w = Math.max(86, textRenderer.getWidth(draggedSound.label()) + 18);
        context.fill(mouseX + 8, mouseY + 8, mouseX + 8 + w, mouseY + 28, 0xF02A3F56);
        context.drawBorder(mouseX + 8, mouseY + 8, w, 20, 0xFFBFD7FF);
        context.drawTextWithShadow(textRenderer, draggedSound.label(), mouseX + 17, mouseY + 14, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (button == 0 && mouseOverResetButton(mouseX, mouseY)) {
            SoundRemapperAssignments.clearAll();
            refreshFilters();
            return true;
        }

        if (button == 0 && isInSourceList(mouseX, mouseY)) {
            draggedSound = itemAt(filteredSource, sourceScroll, mouseY);
            return draggedSound != null;
        }

        if (button == 1 && isInTargetList(mouseX, mouseY)) {
            SoundRemapperCatalog.SoundItem target = itemAt(filteredTarget, targetScroll, mouseY);
            if (target != null) {
                SoundRemapperAssignments.remove(target.id());
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggedSound != null) {
            SoundRemapperCatalog.SoundItem target = isInTargetList(mouseX, mouseY) ? itemAt(filteredTarget, targetScroll, mouseY) : null;
            if (target != null) {
                SoundRemapperAssignments.set(target.id(), draggedSound.id());
            }
            draggedSound = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isInSourceList(mouseX, mouseY)) {
            sourceScroll = scroll(sourceScroll, filteredSource.size(), verticalAmount);
            return true;
        }

        if (isInTargetList(mouseX, mouseY)) {
            targetScroll = scroll(targetScroll, filteredTarget.size(), verticalAmount);
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private int scroll(int current, int size, double amount) {
        int maxVisible = listHeight() / ROW_HEIGHT;
        int maxScroll = Math.max(0, size - maxVisible);
        int next = current - (int) Math.signum(amount) * 3;
        return Math.max(0, Math.min(maxScroll, next));
    }

    private void refreshFilters() {
        filteredSource.clear();
        filteredTarget.clear();
        sourceSounds.stream().filter(sound -> sound.matches(sourceQuery)).forEach(filteredSource::add);
        targetSounds.stream().filter(sound -> sound.matches(targetQuery) || replacementMatches(sound, targetQuery)).forEach(filteredTarget::add);
    }

    private boolean replacementMatches(SoundRemapperCatalog.SoundItem target, String query) {
        Identifier replacement = SoundRemapperAssignments.getReplacement(target.id());
        return replacement != null && sourceLabel(replacement).toLowerCase(java.util.Locale.ROOT).contains(query.toLowerCase(java.util.Locale.ROOT));
    }

    private String sourceLabel(Identifier id) {
        for (SoundRemapperCatalog.SoundItem sound : sourceSounds) {
            if (sound.id().equals(id)) {
                return sound.label();
            }
        }
        return id.toString();
    }

    private SoundRemapperCatalog.SoundItem itemAt(List<SoundRemapperCatalog.SoundItem> items, int scroll, double mouseY) {
        int index = (int) ((mouseY - listY()) / ROW_HEIGHT) + scroll;
        if (index < 0 || index >= items.size()) {
            return null;
        }
        return items.get(index);
    }

    private boolean isInSourceList(double mouseX, double mouseY) {
        return isInList(mouseX, mouseY, leftX());
    }

    private boolean isInTargetList(double mouseX, double mouseY) {
        return isInList(mouseX, mouseY, rightX());
    }

    private boolean isInList(double mouseX, double mouseY, int panelX) {
        int x = panelX + 8;
        int y = listY();
        return mouseX >= x && mouseX < x + PANEL_WIDTH - 16 && mouseY >= y && mouseY < y + listHeight();
    }

    private String trim(String value, int maxWidth) {
        if (textRenderer.getWidth(value) <= maxWidth) {
            return value;
        }

        String ellipsis = "...";
        for (int length = value.length() - 1; length > 0; length--) {
            String candidate = value.substring(0, length) + ellipsis;
            if (textRenderer.getWidth(candidate) <= maxWidth) {
                return candidate;
            }
        }
        return ellipsis;
    }

    private int windowWidth() {
        return PANEL_WIDTH * 2 + 42;
    }

    private int windowHeight() {
        return HEADER_HEIGHT + PANEL_HEIGHT + FOOTER_HEIGHT;
    }

    private int windowX() {
        return (width - windowWidth()) / 2;
    }

    private int leftX() {
        return windowX() + 10;
    }

    private int rightX() {
        return leftX() + PANEL_WIDTH + 22;
    }

    private int topY() {
        return Math.max(8, (height - windowHeight()) / 2);
    }

    private int panelY() {
        return topY() + HEADER_HEIGHT;
    }

    private int listY() {
        return panelY() + 46;
    }

    private int listHeight() {
        return PANEL_HEIGHT - 54;
    }

    private int resetButtonX() {
        return windowX() + 8;
    }

    private int resetButtonY() {
        return topY() + 6;
    }

    private boolean mouseOverResetButton(double mouseX, double mouseY) {
        return mouseX >= resetButtonX() && mouseX < resetButtonX() + RESET_WIDTH
                && mouseY >= resetButtonY() && mouseY < resetButtonY() + RESET_HEIGHT;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
