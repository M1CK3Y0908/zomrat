package arcadium.clientlua.gui;

import arcadium.Arcadium;
import arcadium.clientlua.LuaScript;
import arcadium.clientlua.ScriptManager;
import arcadium.clientlua.engine.LuaLogger;
import arcadium.clientother.property.Property;
import arcadium.clientother.property.properties.*;
import arcadium.clientother.module.modules.ClientTheme;
import arcadium.clientother.util.text.ChatUtil;
import arcadium.clientother.util.text.I18n;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientvisual.shaders.RQShader;
import arcadium.clientvisual.ui.ClickGui;
import arcadium.clientvisual.ui.Component;
import arcadium.clientvisual.ui.clickgui.callback.GuiInput;
import arcadium.clientvisual.ui.clickgui.components.*;
import arcadium.clientvisual.ui.clickgui.dataset.impl.FloatSlider;
import arcadium.clientvisual.ui.clickgui.dataset.impl.IntSlider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.List;

public class ScriptCategoryComponent extends CategoryComponent {

    public static class RightPaneCategory extends CategoryComponent {
        public RightPaneCategory() {
            super("ScriptSettings", new ArrayList<>());
        }

        public void setBounds(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    private int selectedScriptIndex = 0;
    private int currentTab = 0; // 0: Settings, 1: Console

    private final List<Component> dynamicSettingComponents = new ArrayList<>();
    private final RightPaneCategory rightPaneCategory = new RightPaneCategory();
    private LuaScript lastLoadedScript = null;

    private double leftScroll = 0;
    private double animLeftScroll = 0;
    private int totalLeftHeight = 0;

    private double rightScroll = 0;
    private double animRightScroll = 0;
    private int totalRightHeight = 0;

    public ScriptCategoryComponent(String category) {
        super(category, new ArrayList<>());
    }

    private void rebuildSettings(LuaScript script) {
        dynamicSettingComponents.clear();
        lastLoadedScript = script;
        if (script == null) return;

        ModuleComponent dummyParent = new ModuleComponent(script.getModule(), rightPaneCategory, 0);
        dummyParent.hideHeader = true;

        for (Property<?> prop : script.getProperties()) {
            if (prop instanceof BooleanProperty) {
                dynamicSettingComponents.add(new CheckBoxComponent((BooleanProperty) prop, dummyParent, 0));
            } else if (prop instanceof FloatProperty) {
                dynamicSettingComponents.add(new SliderComponent(new FloatSlider((FloatProperty) prop), dummyParent, 0));
            } else if (prop instanceof IntProperty) {
                dynamicSettingComponents.add(new SliderComponent(new IntSlider((IntProperty) prop), dummyParent, 0));
            } else if (prop instanceof ModeProperty) {
                dynamicSettingComponents.add(new ModeComponent((ModeProperty) prop, dummyParent, 0));
            } else if (prop instanceof ColorProperty) {
                dynamicSettingComponents.add(new ColorSliderComponent((ColorProperty) prop, dummyParent, 0));
            } else if (prop instanceof TextProperty) {
                dynamicSettingComponents.add(new TextComponent((TextProperty) prop, dummyParent, 0));
            }
        }
    }

    @Override
    public void update(int mouseX, int mouseY) {
        List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
        if (scripts.isEmpty()) {
            selectedScriptIndex = 0;
        } else if (selectedScriptIndex >= scripts.size()) {
            selectedScriptIndex = Math.max(0, scripts.size() - 1);
        }

        LuaScript currentScript = !scripts.isEmpty() && selectedScriptIndex >= 0 && selectedScriptIndex < scripts.size() ? scripts.get(selectedScriptIndex) : null;
        if (currentScript != lastLoadedScript) {
            rebuildSettings(currentScript);
        }

        int padding = 10;
        int leftWidth = 240;
        int rightX = x + padding + leftWidth + padding;
        int rightWidth = width - leftWidth - padding * 3;
        int rightY = y + padding;
        int rightH = height - padding * 2;

        int tabY = rightY + 8 + 64 + 8;
        int contentY = tabY + 24 + 8;
        int contentH = rightH - (contentY - rightY) - 8;

        rightPaneCategory.setBounds(rightX + 8, contentY, rightWidth - 16, contentH);

        int currentY = 0;
        for (Component c : dynamicSettingComponents) {
            c.setComponentStartAt(currentY);
            c.update(mouseX, (int) (mouseY + animRightScroll));
            currentY += c.getHeight();
        }
        totalRightHeight = currentY;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        UFontRenderer titleFont = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(24) : null;
        UFontRenderer smallFont = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(18) : null;
        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : 0xFF3B82F6;
        float scale = ClickGui.getInstance() != null ? ClickGui.getInstance().getCustomScale() : 1.0f;

        int padding = 10;
        int leftWidth = 250;

        int leftX = x + padding;
        int leftY = y + padding;
        int leftH = height - padding * 2;

        // Draw Left Panel Background
        Gui.drawRect(leftX, leftY, leftX + leftWidth, leftY + leftH, new Color(22, 22, 22, 255).getRGB());

        // Toolbar Buttons: [Refresh] [Folder] [New]
        int btnW = (leftWidth - 16 - 8) / 3;
        int btnH = 24;
        int btnY = leftY + 10;

        drawToolButton("Refresh", leftX + 8, btnY, btnW, btnH, mouseX, mouseY, smallFont, theme);
        drawToolButton("Folder", leftX + 8 + btnW + 4, btnY, btnW, btnH, mouseX, mouseY, smallFont, theme);
        drawToolButton("New", leftX + 8 + (btnW + 4) * 2, btnY, btnW, btnH, mouseX, mouseY, smallFont, theme);

        // Separator line
        Gui.drawRect(leftX + 8, btnY + btnH + 8, leftX + leftWidth - 8, btnY + btnH + 9, new Color(50, 50, 55).getRGB());

        // Left List Scissor Area
        int listStartY = btnY + btnH + 14;
        int listAreaH = leftH - (listStartY - leftY) - 8;
        int itemH = 44;

        List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
        totalLeftHeight = scripts.size() * (itemH + 6);
        int maxLeftScroll = Math.max(0, totalLeftHeight - listAreaH + 10);
        if (leftScroll > maxLeftScroll) leftScroll = maxLeftScroll;
        if (leftScroll < 0) leftScroll = 0;
        animLeftScroll += (leftScroll - animLeftScroll) * 0.2;

        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) ((leftX + 4) * scale), (int) (Minecraft.getMinecraft().displayHeight - (listStartY + listAreaH) * scale), (int) ((leftWidth - 8) * scale), (int) (listAreaH * scale));
        GL11.glPushMatrix();
        GL11.glTranslatef(0, (float) -animLeftScroll, 0);

        int currentItemY = listStartY;

        for (int i = 0; i < scripts.size(); i++) {
            LuaScript script = scripts.get(i);
            boolean isSelected = (i == selectedScriptIndex);
            boolean isHovered = mouseX >= leftX + 8 && mouseX <= leftX + leftWidth - 8 && (mouseY + animLeftScroll) >= currentItemY && (mouseY + animLeftScroll) <= currentItemY + itemH;

            renderScriptCard(leftX + 8, currentItemY, leftWidth - 16, itemH, script.getName(), "v" + script.getVersion() + " · " + script.getAuthor(), isSelected, isHovered, themeColor, smallFont);

            // Switch toggle
            int switchX = leftX + leftWidth - 44;
            int switchY = currentItemY + 13;
            renderToggleSwitch(switchX, switchY, 28, 16, script.isEnabled(), script.hasError(), themeColor, smallFont);

            currentItemY += itemH + 6;
        }

        if (scripts.isEmpty() && smallFont != null) {
            smallFont.drawString(I18n.get("No scripts loaded."), leftX + 16, listStartY + 16, new Color(140, 140, 140).getRGB());
        }

        GL11.glPopMatrix();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // Draw Right Panel Background
        int rightX = leftX + leftWidth + padding;
        int rightWidth = width - leftWidth - padding * 3;
        int rightY = leftY;
        int rightH = leftH;

        Gui.drawRect(rightX, rightY, rightX + rightWidth, rightY + rightH, new Color(22, 22, 22, 255).getRGB());

        renderLocalScriptDetails(rightX, rightY, rightWidth, rightH, mouseX, mouseY, themeColor, titleFont, smallFont, scale);
    }

    private void renderScriptCard(int cx, int cy, int cw, int ch, String title, String sub, boolean isSelected, boolean isHovered, int themeColor, UFontRenderer smallFont) {
        int itemBg = isSelected ? new Color(45, 45, 45).getRGB() : (isHovered ? new Color(35, 35, 35).getRGB() : new Color(28, 28, 28).getRGB());
        Gui.drawRect(cx, cy, cx + cw, cy + ch, itemBg);
        if (isSelected) {
            Gui.drawRect(cx, cy, cx + 3, cy + ch, themeColor);
        }
        if (smallFont != null) {
            smallFont.drawString(title, cx + 8, cy + 6, -1);
            smallFont.drawString(sub, cx + 8, cy + 24, new Color(140, 140, 140).getRGB());
        }
    }

    private void renderToggleSwitch(int sx, int sy, int sw, int sh, boolean enabled, boolean hasError, int themeColor, UFontRenderer smallFont) {
        if (hasError) {
            Gui.drawRect(sx, sy, sx + sw, sy + sh, new Color(220, 50, 50).getRGB());
            if (smallFont != null) smallFont.drawString("ERR", sx + 4, sy + 3, -1);
        } else if (enabled) {
            Gui.drawRect(sx, sy, sx + sw, sy + sh, themeColor);
            Gui.drawRect(sx + sw - 14, sy + 2, sx + sw - 2, sy + sh - 2, Color.WHITE.getRGB());
        } else {
            Gui.drawRect(sx, sy, sx + sw, sy + sh, new Color(40, 40, 40).getRGB());
            Gui.drawRect(sx + 2, sy + 2, sx + 14, sy + sh - 2, new Color(140, 140, 140).getRGB());
        }
    }

    private void renderLocalScriptDetails(int rightX, int rightY, int rightWidth, int rightH, int mouseX, int mouseY, int themeColor, UFontRenderer titleFont, UFontRenderer smallFont, float scale) {
        List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
        LuaScript selectedScript = !scripts.isEmpty() && selectedScriptIndex >= 0 && selectedScriptIndex < scripts.size() ? scripts.get(selectedScriptIndex) : null;
        if (selectedScript == null) {
            if (titleFont != null) titleFont.drawString(I18n.get("No scripts loaded."), rightX + 20, rightY + 30, new Color(170, 170, 170).getRGB());
            return;
        }

        int headerH = 64;
        Gui.drawRect(rightX + 8, rightY + 8, rightX + rightWidth - 8, rightY + 8 + headerH, new Color(30, 30, 30).getRGB());

        if (titleFont != null) {
            titleFont.drawString(selectedScript.getName() + " v" + selectedScript.getVersion(), rightX + 18, rightY + 14, themeColor);
        }
        if (smallFont != null) {
            smallFont.drawString(I18n.get("Author: ") + selectedScript.getAuthor() + " | " + (selectedScript.getFile() != null ? selectedScript.getFile().getName() : "Local"), rightX + 18, rightY + 34, new Color(160, 160, 160).getRGB());
            smallFont.drawString(selectedScript.getDescription(), rightX + 18, rightY + 48, new Color(200, 200, 200).getRGB());
        }

        int headerBtnW = 56;
        int headerBtnH = 22;
        int reloadBtnX = rightX + rightWidth - 8 - headerBtnW * 2 - 6;
        int deleteBtnX = rightX + rightWidth - 8 - headerBtnW;
        int headerBtnY = rightY + 14;

        ClientTheme theme = ClientTheme.getInstance();
        drawToolButton("Reload", reloadBtnX, headerBtnY, headerBtnW, headerBtnH, mouseX, mouseY, smallFont, theme);
        drawToolButton("Delete", deleteBtnX, headerBtnY, headerBtnW, headerBtnH, mouseX, mouseY, smallFont, theme);

        int tabY = rightY + 8 + headerH + 8;
        drawTabButton("Settings", rightX + 8, tabY, 90, 24, currentTab == 0, mouseX, mouseY, smallFont, theme);
        drawTabButton("Console", rightX + 8 + 96, tabY, 90, 24, currentTab == 1, mouseX, mouseY, smallFont, theme);

        int contentY = tabY + 24 + 8;
        int contentH = rightH - (contentY - rightY) - 8;

        if (currentTab == 0) {
            if (dynamicSettingComponents.isEmpty()) {
                if (smallFont != null) smallFont.drawString(I18n.get("This script has no configurable settings."), rightX + 20, contentY + 20, new Color(140, 140, 140).getRGB());
            } else {
                int maxRightScroll = Math.max(0, totalRightHeight - contentH + 20);
                if (rightScroll > maxRightScroll) rightScroll = maxRightScroll;
                if (rightScroll < 0) rightScroll = 0;
                animRightScroll += (rightScroll - animRightScroll) * 0.2;

                GL11.glEnable(GL11.GL_SCISSOR_TEST);
                GL11.glScissor((int) ((rightX + 4) * scale), (int) (Minecraft.getMinecraft().displayHeight - (contentY + contentH) * scale), (int) ((rightWidth - 8) * scale), (int) (contentH * scale));
                GL11.glPushMatrix();
                GL11.glTranslatef(0, (float) -animRightScroll, 0);

                java.util.concurrent.atomic.AtomicInteger offset = new java.util.concurrent.atomic.AtomicInteger(0);
                for (Component c : dynamicSettingComponents) {
                    c.draw(offset);
                }

                GL11.glPopMatrix();
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
            }
        } else {
            Gui.drawRect(rightX + 8, contentY, rightX + rightWidth - 8, contentY + contentH, new Color(16, 16, 16).getRGB());

            drawToolButton("Clear", rightX + rightWidth - 120, contentY + 6, 48, 18, mouseX, mouseY, smallFont, theme);
            drawToolButton("Copy", rightX + rightWidth - 64, contentY + 6, 48, 18, mouseX, mouseY, smallFont, theme);

            List<LuaLogger.LogEntry> logs = selectedScript.getLogger().getLogs();
            int logLineY = contentY + 28;
            int maxLines = (contentH - 36) / 14;

            if (smallFont != null) {
                for (int idx = Math.max(0, logs.size() - maxLines); idx < logs.size(); idx++) {
                    LuaLogger.LogEntry entry = logs.get(idx);
                    int logColor = entry.getType() == LuaLogger.LogEntry.Type.ERROR ? new Color(255, 80, 80).getRGB()
                            : (entry.getType() == LuaLogger.LogEntry.Type.WARN ? new Color(255, 200, 50).getRGB() : new Color(210, 210, 210).getRGB());
                    smallFont.drawString(entry.getFormatted(), rightX + 16, logLineY, logColor);
                    logLineY += 14;
                }
            }
        }
    }

    private void drawToolButton(String text, int bx, int by, int bw, int bh, int mouseX, int mouseY, UFontRenderer smallFont, ClientTheme theme) {
        boolean hovered = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;

        int bg = hovered ? new Color(50, 50, 50).getRGB() : new Color(38, 38, 38).getRGB();
        Gui.drawRect(bx, by, bx + bw, by + bh, bg);

        if (smallFont != null) {
            String label = I18n.get(text);
            smallFont.drawString(label, bx + (bw - smallFont.getStringWidth(label)) / 2, by + (bh - 8) / 2, hovered ? -1 : new Color(180, 180, 180).getRGB());
        }
    }

    private void drawTabButton(String text, int bx, int by, int bw, int bh, boolean isSelected, int mouseX, int mouseY, UFontRenderer smallFont, ClientTheme theme) {
        boolean hovered = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
        int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : 0xFF3B82F6;

        int bg = isSelected ? themeColor : (hovered ? new Color(45, 45, 45).getRGB() : new Color(30, 30, 30).getRGB());
        Gui.drawRect(bx, by, bx + bw, by + bh, bg);

        if (smallFont != null) {
            String label = I18n.get(text);
            smallFont.drawString(label, bx + (bw - smallFont.getStringWidth(label)) / 2, by + (bh - 8) / 2, isSelected ? -1 : (hovered ? new Color(220, 220, 220).getRGB() : new Color(150, 150, 150).getRGB()));
        }
    }

    @Override
    public void mousePressed(int mouseX, int mouseY, int button) {
        if (button != 0) return;

        int padding = 10;
        int leftWidth = 250;
        int leftX = x + padding;
        int leftY = y + padding;

        // Toolbar Buttons: [Refresh] [Folder] [New]
        int btnW = (leftWidth - 16 - 8) / 3;
        int btnH = 24;
        int btnY = leftY + 10;

        if (mouseY >= btnY && mouseY <= btnY + btnH) {
            if (mouseX >= leftX + 8 && mouseX <= leftX + 8 + btnW) {
                ScriptManager.getInstance().scanScripts();
                return;
            }
            if (mouseX >= leftX + 8 + btnW + 4 && mouseX <= leftX + 8 + (btnW + 4) + btnW) {
                ScriptManager.getInstance().openFolder();
                return;
            }
            if (mouseX >= leftX + 8 + (btnW + 4) * 2 && mouseX <= leftX + 8 + (btnW + 4) * 2 + btnW) {
                GuiInput.prompt(I18n.get("New Script Name"), "myscript.lua", (name) -> {
                    if (!name.isEmpty()) {
                        String authorName = arcadium.clientmisc.backend.WebClient.currentUsername != null && !arcadium.clientmisc.backend.WebClient.currentUsername.isEmpty()
                                ? arcadium.clientmisc.backend.WebClient.currentUsername : "ArcadiumUser";
                        int uid = arcadium.clientmisc.backend.WebClient.currentUid;
                        String authorDisplay = authorName + (uid > 0 ? " (UID: " + uid + ")" : "");
                        String template = "script.name = \"" + name.replace(".lua", "") + "\"\n"
                                + "script.author = \"" + authorDisplay + "\"\n"
                                + "script.version = \"1.0.0\"\n"
                                + "script.description = \"Created with Arcadium Client by " + authorName + "\"\n\n"
                                + "-- Write your custom module code here\n"
                                + "print(\"[" + name.replace(".lua", "") + "] Loaded successfully by " + authorDisplay + "\")\n";
                        ScriptManager.getInstance().createScript(name, template);
                    }
                }, ClickGui.getInstance());
                return;
            }
        }

        // Left List Items Clicks
        int listStartY = btnY + btnH + 14;
        int listAreaH = height - padding * 2 - (listStartY - leftY) - 8;
        int itemH = 44;
        int currentItemY = listStartY;

        if (mouseX >= leftX + 4 && mouseX <= leftX + leftWidth - 4 && mouseY >= listStartY && mouseY <= listStartY + listAreaH) {
            List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
            for (int i = 0; i < scripts.size(); i++) {
                LuaScript script = scripts.get(i);
                int switchX = leftX + leftWidth - 44;
                int switchY = currentItemY + 13;
                int switchW = 28;
                int switchH = 16;
                int testY = (int) (mouseY + animLeftScroll);

                if (mouseX >= switchX && mouseX <= switchX + switchW && testY >= switchY && testY <= switchY + switchH) {
                    script.setEnabled(!script.isEnabled());
                    return;
                }
                if (testY >= currentItemY && testY <= currentItemY + itemH) {
                    selectedScriptIndex = i;
                    return;
                }
                currentItemY += itemH + 6;
            }
            return;
        }

        // Right Pane Clicks
        handleRightClicks(mouseX, mouseY);
    }

    private void handleRightClicks(int mouseX, int mouseY) {
        int padding = 10;
        int leftWidth = 250;
        int rightX = x + padding + leftWidth + padding;
        int rightWidth = width - leftWidth - padding * 3;
        int rightY = y + padding;
        int headerH = 64;

        int headerBtnW = 56;
        int headerBtnH = 22;
        int reloadBtnX = rightX + rightWidth - 8 - headerBtnW * 2 - 6;
        int deleteBtnX = rightX + rightWidth - 8 - headerBtnW;
        int headerBtnY = rightY + 14;

        if (mouseY >= headerBtnY && mouseY <= headerBtnY + headerBtnH) {
            if (mouseX >= reloadBtnX && mouseX <= reloadBtnX + headerBtnW) {
                List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
                if (selectedScriptIndex >= 0 && selectedScriptIndex < scripts.size()) {
                    scripts.get(selectedScriptIndex).reload();
                }
                return;
            }
            if (mouseX >= deleteBtnX && mouseX <= deleteBtnX + headerBtnW) {
                List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
                if (selectedScriptIndex >= 0 && selectedScriptIndex < scripts.size()) {
                    ScriptManager.getInstance().deleteScript(scripts.get(selectedScriptIndex));
                }
                return;
            }
        }

        int tabY = rightY + 8 + headerH + 8;
        if (mouseY >= tabY && mouseY <= tabY + 24) {
            if (mouseX >= rightX + 8 && mouseX <= rightX + 8 + 90) currentTab = 0;
            else if (mouseX >= rightX + 8 + 96 && mouseX <= rightX + 8 + 96 + 90) currentTab = 1;
            return;
        }

        int contentY = tabY + 24 + 8;
        if (currentTab == 0) {
            int testMouseY = (int) (mouseY + animRightScroll);
            for (Component c : dynamicSettingComponents) {
                c.mouseDown(mouseX, testMouseY, 0);
            }
        } else {
            List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
            LuaScript selectedScript = !scripts.isEmpty() && selectedScriptIndex >= 0 && selectedScriptIndex < scripts.size() ? scripts.get(selectedScriptIndex) : null;
            if (selectedScript != null) {
                if (mouseX >= rightX + rightWidth - 120 && mouseX <= rightX + rightWidth - 72 && mouseY >= contentY + 6 && mouseY <= contentY + 24) {
                    selectedScript.getLogger().clear();
                    return;
                }
                if (mouseX >= rightX + rightWidth - 64 && mouseX <= rightX + rightWidth - 16 && mouseY >= contentY + 6 && mouseY <= contentY + 24) {
                    StringBuilder sb = new StringBuilder();
                    for (LuaLogger.LogEntry log : selectedScript.getLogger().getLogs()) {
                        sb.append(log.getFormatted()).append("\n");
                    }
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(sb.toString()), null);
                    ChatUtil.sendFormatted(I18n.get("Copied logs to clipboard."));
                    return;
                }
            }
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (currentTab == 0) {
            int testMouseY = (int) (mouseY + animRightScroll);
            for (Component c : dynamicSettingComponents) {
                c.mouseReleased(mouseX, testMouseY, button);
            }
        }
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
        if (currentTab == 0) {
            for (Component c : dynamicSettingComponents) {
                c.keyTyped(typedChar, keyCode);
            }
        }
    }

    @Override
    public void onScroll(int mouseX, int mouseY, int scrollDir) {
        int padding = 10;
        int leftWidth = 250;
        int leftX = x + padding;

        if (mouseX >= leftX && mouseX <= leftX + leftWidth) {
            leftScroll -= scrollDir * 24;
        } else {
            rightScroll -= scrollDir * 24;
        }
    }
}

