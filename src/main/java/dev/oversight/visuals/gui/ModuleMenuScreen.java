package dev.oversight.visuals.gui;

import dev.oversight.visuals.module.Category;
import dev.oversight.visuals.module.Module;
import dev.oversight.visuals.module.ModuleManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ModuleMenuScreen extends Screen {
    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 270;
    private static final int BACKGROUND = 0xF0141420;
    private static final int SIDEBAR = 0xF01B1B2A;
    private static final int ACCENT = 0xFF9B5CFF;
    private static final int TEXT = 0xFFF2EEFA;
    private static final int MUTED = 0xFFAAA4B8;

    private final ModuleManager moduleManager;
    private Category selectedCategory = Category.VISUALS;
    private int panelLeft;
    private int panelTop;

    public ModuleMenuScreen(ModuleManager moduleManager) {
        super(Component.literal("OVERSIGHT VISUALS"));
        this.moduleManager = moduleManager;
    }

    @Override
    protected void init() {
        panelLeft = (width - PANEL_WIDTH) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);

        int left = panelLeft;
        int top = panelTop;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        graphics.fill(left, top, right, bottom, BACKGROUND);
        graphics.fill(left, top, left + 132, bottom, SIDEBAR);
        graphics.fill(left, top, right, top + 3, ACCENT);

        graphics.drawString(font, "OVERSIGHT", left + 16, top + 15, TEXT, false);
        graphics.drawString(font, "VISUALS  /  CLIENT", left + 16, top + 29, MUTED, false);

        int categoryY = top + 57;
        for (Category category : Category.values()) {
            int rowTop = categoryY;
            int rowBottom = rowTop + 23;
            boolean selected = category == selectedCategory;
            boolean hovered = mouseX >= left + 9 && mouseX <= left + 123
                    && mouseY >= rowTop && mouseY <= rowBottom;

            if (selected) {
                graphics.fill(left + 8, rowTop, left + 124, rowBottom, 0xFF352447);
                graphics.fill(left + 8, rowTop, left + 11, rowBottom, ACCENT);
            } else if (hovered) {
                graphics.fill(left + 8, rowTop, left + 124, rowBottom, 0xFF292535);
            }

            graphics.drawString(font, category.getDisplayName(), left + 19, rowTop + 7,
                    selected ? TEXT : MUTED, false);
            categoryY += 26;
        }

        int contentLeft = left + 151;
        graphics.drawString(font, selectedCategory.getDisplayName(), contentLeft, top + 20, TEXT, false);
        graphics.drawString(font, "MODULES", contentLeft, top + 39, MUTED, false);

        List<Module> modules = moduleManager.getByCategory(selectedCategory).stream().toList();
        if (modules.isEmpty()) {
            graphics.drawString(font, "No modules in this category yet.",
                    contentLeft, top + 82, MUTED, false);
            graphics.drawString(font, "The module system is ready for implementation.",
                    contentLeft, top + 97, MUTED, false);
        } else {
            int moduleY = top + 61;
            for (Module module : modules) {
                int rowRight = right - 16;
                graphics.fill(contentLeft - 7, moduleY - 5, rowRight, moduleY + 25, 0xFF242331);
                graphics.drawString(font, module.getName(), contentLeft, moduleY + 2, TEXT, false);
                String state = module.isEnabled() ? "ON" : "OFF";
                int stateColor = module.isEnabled() ? ACCENT : MUTED;
                graphics.drawString(font, state, rowRight - 28, moduleY + 2, stateColor, false);
                if (!module.getDescription().isBlank()) {
                    graphics.drawString(font, module.getDescription(), contentLeft, moduleY + 14, MUTED, false);
                }
                moduleY += 36;
            }
        }

        graphics.drawString(font, "RIGHT SHIFT  ·  CLOSE", left + 16, bottom - 18, MUTED, false);
        graphics.drawString(font, "v0.1.0", right - 48, bottom - 18, MUTED, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        int categoryY = panelTop + 57;
        for (Category category : Category.values()) {
            if (mouseX >= panelLeft + 8 && mouseX <= panelLeft + 124
                    && mouseY >= categoryY && mouseY <= categoryY + 23) {
                selectedCategory = category;
                return true;
            }
            categoryY += 26;
        }

        int contentLeft = panelLeft + 151;
        int moduleY = panelTop + 61;
        for (Module module : moduleManager.getByCategory(selectedCategory)) {
            if (mouseX >= contentLeft - 7 && mouseX <= panelLeft + PANEL_WIDTH - 16
                    && mouseY >= moduleY - 5 && mouseY <= moduleY + 25) {
                module.toggle();
                return true;
            }
            moduleY += 36;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
