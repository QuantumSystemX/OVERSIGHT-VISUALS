package dev.oversight.visuals.gui;

import dev.oversight.visuals.utility.XrayController;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class XraySettingsScreen extends Screen {
    private final Screen parent;
    private EditBox blockInput;
    private List<String> visibleBlocks = new ArrayList<>();
    private int listTop;
    private int scrollOffset;

    public XraySettingsScreen(Screen parent) {
        super(Component.literal("OVERSIGHT Xray Settings"));
        this.parent = parent;
    }

    @Override protected void init() {
        int panelWidth = Math.min(430, width - 32);
        int left = (width - panelWidth) / 2;
        int top = Math.max(20, (height - 360) / 2);
        blockInput = new EditBox(font, left + 18, top + 64, panelWidth - 112, 20, Component.literal("minecraft:diamond_ore"));
        blockInput.setMaxLength(96);
        blockInput.setHint(Component.literal("minecraft:diamond_ore"));
        addRenderableWidget(blockInput);
        addRenderableWidget(Button.builder(Component.literal("Добавить"), button -> {
            if (XrayController.add(blockInput.getValue())) {
                blockInput.setValue("");
                refreshList();
            }
        }).bounds(left + panelWidth - 86, top + 64, 68, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"), button -> onClose())
                .bounds(left + panelWidth - 98, top + 326, 80, 20).build());
        refreshList();
    }

    private void refreshList() {
        visibleBlocks = new ArrayList<>(XrayController.blocks());
        visibleBlocks.sort(String::compareTo);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Avoid Screen's background blur: Minecraft 1.21.11 allows blur only once per frame.
        graphics.fill(0, 0, width, height, 0xD0100E18);
        int panelWidth = Math.min(430, width - 32);
        int left = (width - panelWidth) / 2;
        int top = Math.max(20, (height - 360) / 2);
        graphics.fill(left, top, left + panelWidth, top + 360, 0xF0171520);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFF9B5CFF);
        graphics.drawCenteredString(font, "XRAY · СПИСОК БЛОКОВ", width / 2, top + 18, 0xFFF2EEFA);
        graphics.drawString(font, "Добавь ID блока или удали его из списка ниже.", left + 18, top + 43, 0xFFAAA4B8);
        listTop = top + 98;
        int maxRows = Math.min(10, Math.max(0, (top + 312 - listTop) / 21));
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, visibleBlocks.size() - maxRows)));
        for (int i = 0; i < Math.min(maxRows, visibleBlocks.size() - scrollOffset); i++) {
            int y = listTop + i * 21;
            graphics.fill(left + 14, y, left + panelWidth - 14, y + 19, 0xFF242331);
            graphics.drawString(font, visibleBlocks.get(scrollOffset + i), left + 22, y + 6, 0xFFF2EEFA);
            graphics.drawString(font, "×", left + panelWidth - 30, y + 5, 0xFFFF72B6);
        }
        if (visibleBlocks.size() > maxRows) {
            graphics.drawString(font, "Колесо мыши — прокрутка списка (" + visibleBlocks.size() + ")", left + 18, top + 305, 0xFFAAA4B8);
        }
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        int panelWidth = Math.min(430, width - 32);
        int left = (width - panelWidth) / 2;
        int top = Math.max(20, (height - 360) / 2);
        int maxRows = Math.min(10, Math.max(0, (top + 312 - (top + 98)) / 21));
        if (event.button() == 0 && event.x() >= left + panelWidth - 40 && event.x() <= left + panelWidth - 12) {
            int row = (int) ((event.y() - (top + 98)) / 21);
            if (row >= 0 && row < Math.min(maxRows, visibleBlocks.size())) {
                XrayController.remove(visibleBlocks.get(scrollOffset + row));
                refreshList();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxRows = Math.min(10, Math.max(0, (height - 360) / 21));
        int maxScroll = Math.max(0, visibleBlocks.size() - maxRows);
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(verticalAmount) * 2));
        return true;
    }

    @Override public void onClose() {
        minecraft.setScreen(parent);
    }
}
