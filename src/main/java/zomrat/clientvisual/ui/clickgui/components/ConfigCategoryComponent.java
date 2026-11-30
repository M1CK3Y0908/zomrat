package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientmisc.config.ConfigManager;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.ui.ClickGui;
import zomrat.clientvisual.ui.clickgui.callback.GuiInput;

import java.awt.Color;
import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ConfigCategoryComponent extends CategoryComponent {
    private List<String> configs = new ArrayList<>();
    private int selectedConfigIndex = -1;

    public ConfigCategoryComponent(String category) {
        super(category, new ArrayList<>());
        refreshConfigs();
    }

    private void refreshConfigs() {
        configs = ConfigManager.getConfigs();
        if (selectedConfigIndex >= configs.size()) {
            selectedConfigIndex = configs.size() - 1;
        }
    }

    @Override
    public void update(int mouseX, int mouseY) {
        // No-op for custom rendering
    }

    @Override
    public void render(int mouseX, int mouseY) {
        UFontRenderer font = Zomrat.fontManager.getFont(36);
        int padding = 10;
        int listWidth = 360;
        
        // Draw Config List
        int listX = x + padding;
        int listY = y + padding;
        net.minecraft.client.gui.Gui.drawRect(listX, listY, listX + listWidth, y + height - padding, new Color(30, 30, 30, 255).getRGB());
        
        int currentY = listY + 5;
        for (int i = 0; i < configs.size(); i++) {
            String cfg = configs.get(i);
            if (i == selectedConfigIndex) {
                net.minecraft.client.gui.Gui.drawRect(listX + 2, currentY - 4, listX + listWidth - 2, currentY + 24, new Color(60, 60, 60, 255).getRGB());
            }
            font.drawString(cfg, listX + 5, currentY, -1);
            currentY += 30;
        }

        // Draw Buttons
        int btnX = listX + listWidth + padding;
        int btnWidth = width - listWidth - padding * 3;
        int btnY = listY;
        int btnHeight = 42;

        drawButton("Load", btnX, btnY, btnWidth, btnHeight, mouseX, mouseY);
        btnY += btnHeight + 4;
        drawButton("Save", btnX, btnY, btnWidth, btnHeight, mouseX, mouseY);
        btnY += btnHeight + 4;
        drawButton("New", btnX, btnY, btnWidth, btnHeight, mouseX, mouseY);
        btnY += btnHeight + 4;
        drawButton("Delete", btnX, btnY, btnWidth, btnHeight, mouseX, mouseY);
        btnY += btnHeight + 4;
        drawButton("Refresh", btnX, btnY, btnWidth, btnHeight, mouseX, mouseY);
    }

    private void drawButton(String text, int bx, int by, int bw, int bh, int mouseX, int mouseY) {
        boolean hovered = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
        net.minecraft.client.gui.Gui.drawRect(bx, by, bx + bw, by + bh, hovered ? new Color(50, 50, 50, 255).getRGB() : new Color(40, 40, 40, 255).getRGB());
        UFontRenderer font = Zomrat.fontManager.getFont(36);
        String display = zomrat.clientother.util.text.I18n.get(text);
        font.drawString(display, bx + (bw - font.getStringWidth(display)) / 2, by + 12, -1);
    }

    @Override
    public void mousePressed(int mouseX, int mouseY, int button) {
        if (button != 0) return;

        int padding = 10;
        int listWidth = 360;
        int listX = x + padding;
        int listY = y + padding;

        // Check list click
        if (mouseX >= listX && mouseX <= listX + listWidth && mouseY >= listY && mouseY <= y + height - padding) {
            int clickedIndex = (mouseY - listY - 5) / 30;
            if (clickedIndex >= 0 && clickedIndex < configs.size()) {
                selectedConfigIndex = clickedIndex;
            }
            return;
        }

        // Check buttons
        int btnX = listX + listWidth + padding;
        int btnWidth = width - listWidth - padding * 3;
        int btnY = listY;
        int btnHeight = 42;

        String[] buttons = {"Load", "Save", "New", "Delete", "Refresh"};
        for (String btn : buttons) {
            if (mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight) {
                handleButtonClick(btn);
                return;
            }
            btnY += btnHeight + 4;
        }
    }

    private void handleButtonClick(String btn) {
        try {
            switch (btn) {
                case "Load":
                    if (selectedConfigIndex != -1) {
                        ConfigManager.loadConfig(configs.get(selectedConfigIndex));
                    }
                    break;
                case "Save":
                    if (selectedConfigIndex != -1) {
                        ConfigManager.saveConfig(configs.get(selectedConfigIndex));
                    }
                    break;
                case "New":
                    GuiInput.prompt("New Config Name", "", (name) -> {
                        if (!name.isEmpty()) {
                            ConfigManager.saveConfig(name);
                            refreshConfigs();
                        }
                    }, ClickGui.getInstance());
                    break;
                case "Delete":
                    if (selectedConfigIndex != -1) {
                        ConfigManager.deleteConfig(configs.get(selectedConfigIndex));
                        refreshConfigs();
                    }
                    break;
                case "Refresh":
                    refreshConfigs();
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {}

    @Override
    public void keyTyped(char typedChar, int keyCode) {}

    @Override
    public void onScroll(int mouseX, int mouseY, int scrollDir) {}
}
