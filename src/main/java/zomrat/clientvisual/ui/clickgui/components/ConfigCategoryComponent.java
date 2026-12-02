package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientmisc.config.ConfigManager;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.ui.ClickGui;
import zomrat.clientvisual.ui.clickgui.callback.GuiInput;
import zomrat.clientvisual.ui.clickgui.style.NeverloseAnim;
import zomrat.clientvisual.ui.clickgui.style.NeverloseIcons;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ConfigCategoryComponent extends CategoryComponent {
    private static final String[] BUTTONS = {"Load", "Save", "New", "Delete", "Refresh"};
    private static final String[] BUTTON_ICONS = {
            NeverloseIcons.FOLDER_OPEN, NeverloseIcons.SAVE, NeverloseIcons.PLUS,
            NeverloseIcons.TRASH, NeverloseIcons.REFRESH
    };

    private List<String> configs = new ArrayList<>();
    private int selectedConfigIndex = -1;
    private final NeverloseAnim[] buttonHover = new NeverloseAnim[BUTTONS.length];
    private int hoveredConfig = -1;

    public ConfigCategoryComponent(String category) {
        super(category, new ArrayList<>());
        for (int i = 0; i < buttonHover.length; i++) {
            buttonHover[i] = new NeverloseAnim(0.0F);
        }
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

    private int listWidth() {
        return NeverloseTheme.active() ? 320 : 360;
    }

    private int buttonY(int index) {
        return y + NeverloseTheme.PAD + index * 36;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (NeverloseTheme.active()) {
            renderNeverlose(mouseX, mouseY);
            return;
        }

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        int padding = 10;
        int listWidth = listWidth();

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

        int btnX = listX + listWidth + padding;
        int btnWidth = width - listWidth - padding * 3;
        int btnY = listY;
        int btnHeight = 42;

        for (String btn : BUTTONS) {
            drawButtonClassic(btn, btnX, btnY, btnWidth, btnHeight, mouseX, mouseY);
            btnY += btnHeight + 4;
        }
    }

    private void renderNeverlose(int mouseX, int mouseY) {
        UFontRenderer small = NeverloseTheme.smallFont();
        UFontRenderer tiny = NeverloseTheme.tinyFont();
        int accent = NeverloseTheme.accent();

        int padding = NeverloseTheme.PAD;
        int listW = listWidth();
        float listX = x + padding;
        float listY = y + padding;
        float listH = height - padding * 2.0F;

        // config list plate
        NeverloseRender.smoothRect(listX, listY, listX + listW, listY + listH, NeverloseTheme.RADIUS_SHEET,
                NeverloseTheme.withAlpha(NeverloseTheme.PANEL, 0xCC));
        NeverloseRender.outline(listX, listY, listX + listW, listY + listH, NeverloseTheme.RADIUS_SHEET,
                NeverloseTheme.withAlpha(NeverloseTheme.SHEET_BORDER, 0x66));

        // section caption
        NeverloseRender.text(tiny, zomrat.clientother.util.text.I18n.get("Presets"), listX + 12.0F, listY + 8.0F, NeverloseTheme.CAPTION);

        float rowTop = listY + 24.0F;
        float rowH = 24.0F;
        NeverloseRender.scissorStart(listX, rowTop - 2, listW, listH - 28.0F, renderScale());

        hoveredConfig = -1;
        for (int i = 0; i < configs.size(); i++) {
            float ry = rowTop + i * (rowH + 2.0F);
            if (ry + rowH > listY + listH) break;

            boolean hovered = mouseX >= listX + 4 && mouseX <= listX + listW - 4
                    && mouseY >= ry && mouseY <= ry + rowH;
            if (hovered) hoveredConfig = i;

            boolean selected = i == selectedConfigIndex;
            if (selected) {
                NeverloseRender.smoothRect(listX + 4, ry, listX + listW - 4, ry + rowH,
                        NeverloseTheme.RADIUS_CHIP, NeverloseTheme.CARD);
                NeverloseRender.smoothRect(listX + 4, ry + 5, listX + 6.5F, ry + rowH - 5, 1.25F, accent);
            } else if (hovered) {
                NeverloseRender.smoothRect(listX + 4, ry, listX + listW - 4, ry + rowH,
                        NeverloseTheme.RADIUS_CHIP, NeverloseTheme.HOVER);
            }

            NeverloseRender.textCenteredY(small, NeverloseRender.trim(small, configs.get(i), listW - 50.0F),
                    listX + 16.0F, ry, ry + rowH,
                    selected ? accent : (hovered ? NeverloseTheme.TEXT : NeverloseTheme.ITEM_TEXT));
        }

        if (configs.isEmpty()) {
            NeverloseRender.textCenteredY(tiny, zomrat.clientother.util.text.I18n.get("No configs"),
                    listX + 4, rowTop, rowTop + rowH, NeverloseTheme.MUTED);
        }

        NeverloseRender.scissorEnd();

        // action buttons
        float btnX = listX + listW + padding;
        float btnW = width - listW - padding * 3.0F;
        float btnH = 30.0F;

        for (int i = 0; i < BUTTONS.length; i++) {
            float by = buttonY(i);
            boolean hovered = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= by && mouseY <= by + btnH;
            buttonHover[i].update();
            buttonHover[i].set(hovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
            float hover = buttonHover[i].get();

            NeverloseRender.smoothRect(btnX, by, btnX + btnW, by + btnH, NeverloseTheme.RADIUS_FIELD,
                    NeverloseTheme.mix(NeverloseTheme.ACTION, NeverloseTheme.ACTION_HOVERED, hover));
            NeverloseRender.outline(btnX, by, btnX + btnW, by + btnH, NeverloseTheme.RADIUS_FIELD,
                    NeverloseTheme.mix(NeverloseTheme.SHEET_BORDER,
                            NeverloseTheme.withAlpha(accent, 0x66), hover * 0.8F));

            NeverloseRender.iconCentered(BUTTON_ICONS[i], btnX + 8.0F, by, btnH,
                    NeverloseTheme.mix(NeverloseTheme.MUTED, accent, hover), 12);
            NeverloseRender.textCenteredY(small, zomrat.clientother.util.text.I18n.get(BUTTONS[i]),
                    btnX + 28.0F, by, by + btnH,
                    NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT, hover));
        }
    }

    private void drawButtonClassic(String text, int bx, int by, int bw, int bh, int mouseX, int mouseY) {
        boolean hovered = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
        net.minecraft.client.gui.Gui.drawRect(bx, by, bx + bw, by + bh,
                hovered ? new Color(50, 50, 50, 255).getRGB() : new Color(40, 40, 40, 255).getRGB());
        UFontRenderer font = Zomrat.fontManager.getFont(36);
        String display = zomrat.clientother.util.text.I18n.get(text);
        font.drawString(display, bx + (bw - font.getStringWidth(display)) / 2, by + 12, -1);
    }

    @Override
    public void mousePressed(int mouseX, int mouseY, int button) {
        if (button != 0) return;

        int padding = NeverloseTheme.active() ? NeverloseTheme.PAD : 10;
        int listWidth = listWidth();
        int listX = x + padding;
        int listY = y + padding;

        if (mouseX >= listX && mouseX <= listX + listWidth && mouseY >= listY && mouseY <= y + height - padding) {
            if (NeverloseTheme.active()) {
                if (hoveredConfig >= 0 && hoveredConfig < configs.size()) {
                    selectedConfigIndex = hoveredConfig;
                }
                return;
            }
            int clickedIndex = (mouseY - listY - 5) / 30;
            if (clickedIndex >= 0 && clickedIndex < configs.size()) {
                selectedConfigIndex = clickedIndex;
            }
            return;
        }

        int btnX = listX + listWidth + padding;
        int btnWidth = width - listWidth - padding * 3;

        for (int i = 0; i < BUTTONS.length; i++) {
            int btnY = NeverloseTheme.active() ? buttonY(i) : (listY + i * 46);
            int btnHeight = NeverloseTheme.active() ? 30 : 42;
            if (mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight) {
                handleButtonClick(BUTTONS[i]);
                return;
            }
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
