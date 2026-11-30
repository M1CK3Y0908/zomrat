package zomrat.clientlua.gui;

import zomrat.Zomrat;
import zomrat.clientlua.LuaScript;
import zomrat.clientlua.ScriptManager;
import zomrat.clientlua.engine.LuaLogger;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import zomrat.clientother.util.text.ChatUtil;
import zomrat.clientother.util.text.I18n;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.ui.ClickGui;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.callback.GuiInput;
import zomrat.clientvisual.ui.clickgui.components.*;
import zomrat.clientvisual.ui.clickgui.dataset.impl.FloatSlider;
import zomrat.clientvisual.ui.clickgui.dataset.impl.IntSlider;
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

    private double consoleScroll = 0;
    private double animConsoleScroll = 0;

    public ScriptCategoryComponent(String category) {
        super(category, new ArrayList<>());
    }

    private void rebuildSettings(LuaScript script) {
        dynamicSettingComponents.clear();
        lastLoadedScript = script;
        if (script == null || script.getModule() == null) return;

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
        int listWidth = 320;
        int rightX = x + padding + listWidth + padding;
        int rightWidth = width - listWidth - padding * 3;
        int rightY = y + padding;
        int rightH = height - padding * 2;

        int headerH = 68;
        int tabY = rightY + headerH + 6;
        int contentY = tabY + 36 + 6;
        int contentH = rightH - (contentY - rightY);

        rightPaneCategory.setBounds(rightX, contentY, rightWidth, contentH);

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
        UFontRenderer font36 = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(36) : null;
        UFontRenderer font18 = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(18) : null;
        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : 0xFF3B82F6;

        int themeScaleSetting = ClientTheme.getInstance().clickGuiScale.getValue();
        float userScale = 1.0f;
        if (themeScaleSetting == 0) userScale = 0.5f;
        else if (themeScaleSetting == 1) userScale = 1.0f;
        else if (themeScaleSetting == 2) userScale = 1.5f;
        else if (themeScaleSetting == 3) userScale = 2.0f;

        int padding = 10;
        int listWidth = 320;

        int listX = x + padding;
        int listY = y + padding;
        int listH = height - padding * 2;

        // 1. Left Script Management Toolbar ([新建] [打开目录] [刷新])
        int toolBarH = 34;
        int toolBtnW1 = 98;
        int toolBtnW2 = 108;
        int toolBtnW3 = 98;

        drawCleanButton("New", listX + 2, listY, toolBtnW1, toolBarH, mouseX, mouseY, font18);
        drawCleanButton("Folder", listX + 2 + toolBtnW1 + 4, listY, toolBtnW2, toolBarH, mouseX, mouseY, font18);
        drawCleanButton("Refresh", listX + 2 + toolBtnW1 + 4 + toolBtnW2 + 4, listY, toolBtnW3, toolBarH, mouseX, mouseY, font18);

        // 2. Left Script List Container
        int scrollListY = listY + toolBarH + 6;
        int scrollListH = listH - toolBarH - 6;
        Gui.drawRect(listX, scrollListY, listX + listWidth, scrollListY + scrollListH, new Color(30, 30, 30, 255).getRGB());

        List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
        int itemH = 44;
        totalLeftHeight = scripts.size() * (itemH + 2);
        int maxLeftScroll = Math.max(0, totalLeftHeight - scrollListH + 10);
        if (leftScroll > maxLeftScroll) leftScroll = maxLeftScroll;
        if (leftScroll < 0) leftScroll = 0;
        animLeftScroll += (leftScroll - animLeftScroll) * 0.25;

        // Scissor test for Left List
        int scissorX = (int) (listX * userScale);
        int scissorY = Minecraft.getMinecraft().displayHeight - (int) ((scrollListY + scrollListH) * userScale);
        int scissorW = (int) (listWidth * userScale);
        int scissorH = (int) (scrollListH * userScale);

        if (scissorW > 0 && scissorH > 0) {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(scissorX, scissorY, scissorW, scissorH);
            GL11.glPushMatrix();
            GL11.glTranslatef(0, (float) -animLeftScroll, 0);

            int currentY = scrollListY + 4;
            for (int i = 0; i < scripts.size(); i++) {
                LuaScript script = scripts.get(i);
                boolean isSelected = (i == selectedScriptIndex);
                boolean isHovered = mouseX >= listX && mouseX <= listX + listWidth && (mouseY + animLeftScroll) >= currentY && (mouseY + animLeftScroll) <= currentY + itemH;

                // Item Background (Solid clean block, NO lines)
                int bg = isSelected ? new Color(60, 60, 60, 255).getRGB() : (isHovered ? new Color(42, 42, 42, 255).getRGB() : new Color(30, 30, 30, 255).getRGB());
                Gui.drawRect(listX + 2, currentY, listX + listWidth - 2, currentY + itemH, bg);

                if (font36 != null) {
                    font36.drawString(script.getName(), listX + 10, currentY + 7, -1);
                }
                if (font18 != null) {
                    String sub = "v" + script.getVersion() + " · " + script.getAuthor();
                    font18.drawString(sub, listX + 10, currentY + 26, new Color(160, 160, 160).getRGB());
                }

                // Status Badge on right of item
                int badgeW = 42;
                int badgeH = 22;
                int badgeX = listX + listWidth - badgeW - 8;
                int badgeY = currentY + (itemH - badgeH) / 2;

                String badgeText;
                int badgeBg;
                int badgeFg = Color.WHITE.getRGB();

                if (script.hasError()) {
                    badgeText = "ERR";
                    badgeBg = new Color(180, 45, 45, 255).getRGB();
                } else if (script.isUnsigned()) {
                    badgeText = "DEV";
                    badgeBg = new Color(170, 120, 20, 255).getRGB();
                } else if (script.isEnabled()) {
                    badgeText = "ON";
                    badgeBg = themeColor;
                } else {
                    badgeText = "OFF";
                    badgeBg = new Color(48, 48, 48, 255).getRGB();
                    badgeFg = new Color(160, 160, 160).getRGB();
                }

                Gui.drawRect(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, badgeBg);
                if (font18 != null) {
                    int tw = font18.getStringWidth(badgeText);
                    font18.drawString(badgeText, badgeX + (badgeW - tw) / 2, badgeY + 5, badgeFg);
                }

                currentY += itemH + 2;
            }

            if (scripts.isEmpty() && font36 != null) {
                font36.drawString(I18n.get("No scripts loaded."), listX + 16, scrollListY + 16, new Color(140, 140, 140).getRGB());
            }

            GL11.glPopMatrix();
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }

        // 3. Right Details & Actions Container
        int rightX = listX + listWidth + padding;
        int rightWidth = width - listWidth - padding * 3;
        int rightY = listY;
        int rightH = listH;

        renderRightPanel(rightX, rightY, rightWidth, rightH, mouseX, mouseY, themeColor, font36, font18, userScale);
    }

    private void renderRightPanel(int rightX, int rightY, int rightWidth, int rightH, int mouseX, int mouseY, int themeColor, UFontRenderer font36, UFontRenderer font18, float userScale) {
        List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
        LuaScript selectedScript = !scripts.isEmpty() && selectedScriptIndex >= 0 && selectedScriptIndex < scripts.size() ? scripts.get(selectedScriptIndex) : null;

        int headerH = 68;

        // Header Card (Clean solid background, NO lines)
        Gui.drawRect(rightX, rightY, rightX + rightWidth, rightY + headerH, new Color(30, 30, 30, 255).getRGB());

        if (selectedScript != null) {
            if (font36 != null) {
                font36.drawString(selectedScript.getName() + " v" + selectedScript.getVersion(), rightX + 12, rightY + 10, -1);
            }
            if (font18 != null) {
                font18.drawString(I18n.get("Author: ") + selectedScript.getAuthor() + " | " + (selectedScript.getFile() != null ? selectedScript.getFile().getName() : "Local"), rightX + 12, rightY + 32, new Color(160, 160, 160).getRGB());
                font18.drawString(selectedScript.getDescription(), rightX + 12, rightY + 49, new Color(200, 200, 200).getRGB());
            }

            // Top-right Action Buttons
            int btnW = 68;
            int btnH = 26;
            int btnY = rightY + 10;
            int curBtnX = rightX + rightWidth - btnW - 8;

            drawCleanButton("Delete", curBtnX, btnY, btnW, btnH, mouseX, mouseY, font18);
            curBtnX -= (btnW + 6);

            drawCleanButton("Reload", curBtnX, btnY, btnW, btnH, mouseX, mouseY, font18);
            curBtnX -= (btnW + 6);

            if (selectedScript.isUnsigned()) {
                drawCleanButton("Sign", curBtnX, btnY, btnW, btnH, mouseX, mouseY, font18);
            }
        } else {
            if (font36 != null) {
                font36.drawString(I18n.get("No script selected"), rightX + 12, rightY + 24, new Color(160, 160, 160).getRGB());
            }
        }

        // Navigation Tabs: Symmetrically divide rightWidth 50% / 50%
        int tabY = rightY + headerH + 6;
        int tabH = 36;
        int halfTabW = (rightWidth - 6) / 2;

        drawTabSolidButton("Settings", rightX, tabY, halfTabW, tabH, currentTab == 0, mouseX, mouseY, font36);
        drawTabSolidButton("Console", rightX + halfTabW + 6, tabY, rightWidth - halfTabW - 6, tabH, currentTab == 1, mouseX, mouseY, font36);

        // Content Area
        int contentY = tabY + tabH + 6;
        int contentH = rightH - (contentY - rightY);

        if (selectedScript == null) {
            Gui.drawRect(rightX, contentY, rightX + rightWidth, contentY + contentH, new Color(25, 25, 25, 255).getRGB());
            return;
        }

        if (currentTab == 0) {
            // Tab 0: Settings / Properties
            if (selectedScript.hasError()) {
                Gui.drawRect(rightX, contentY, rightX + rightWidth, contentY + Math.min(contentH, 120), new Color(42, 22, 22, 255).getRGB());
                if (font36 != null) {
                    font36.drawString("Script Error", rightX + 14, contentY + 12, new Color(255, 80, 80).getRGB());
                }
                if (font18 != null) {
                    font18.drawString(selectedScript.getLastError(), rightX + 14, contentY + 38, new Color(220, 190, 190).getRGB());
                    font18.drawString("Click [Console] tab above to inspect full error stack trace and copy logs.", rightX + 14, contentY + 58, new Color(170, 150, 150).getRGB());
                }
            } else if (selectedScript.isUnsigned()) {
                Gui.drawRect(rightX, contentY, rightX + rightWidth, contentY + Math.min(contentH, 100), new Color(40, 34, 20, 255).getRGB());
                if (font36 != null) {
                    font36.drawString("Unsigned Development Script", rightX + 14, contentY + 12, new Color(240, 180, 40).getRGB());
                }
                if (font18 != null) {
                    font18.drawString("This local script is unsigned. Click [Sign] above to add valid digital signature.", rightX + 14, contentY + 38, new Color(210, 200, 170).getRGB());
                }
            } else if (dynamicSettingComponents.isEmpty()) {
                Gui.drawRect(rightX, contentY, rightX + rightWidth, contentY + contentH, new Color(25, 25, 25, 255).getRGB());
                if (font36 != null) {
                    font36.drawString(I18n.get("This script has no configurable settings."), rightX + 16, contentY + 24, new Color(140, 140, 140).getRGB());
                }
            } else {
                int maxRightScroll = Math.max(0, totalRightHeight - contentH + 20);
                if (rightScroll > maxRightScroll) rightScroll = maxRightScroll;
                if (rightScroll < 0) rightScroll = 0;
                animRightScroll += (rightScroll - animRightScroll) * 0.25;

                int rightScissorX = (int) (rightX * userScale);
                int rightScissorY = Minecraft.getMinecraft().displayHeight - (int) ((contentY + contentH) * userScale);
                int rightScissorW = (int) (rightWidth * userScale);
                int rightScissorH = (int) (contentH * userScale);

                if (rightScissorW > 0 && rightScissorH > 0) {
                    GL11.glEnable(GL11.GL_SCISSOR_TEST);
                    GL11.glScissor(rightScissorX, rightScissorY, rightScissorW, rightScissorH);
                    GL11.glPushMatrix();
                    GL11.glTranslatef(0, (float) -animRightScroll, 0);

                    java.util.concurrent.atomic.AtomicInteger offset = new java.util.concurrent.atomic.AtomicInteger(0);
                    for (Component c : dynamicSettingComponents) {
                        c.draw(offset);
                    }

                    GL11.glPopMatrix();
                    GL11.glDisable(GL11.GL_SCISSOR_TEST);
                }
            }
        } else {
            // Tab 1: Console / Output Logs
            Gui.drawRect(rightX, contentY, rightX + rightWidth, contentY + contentH, new Color(22, 22, 22, 255).getRGB());

            // Top action bar in console
            int barH = 34;
            Gui.drawRect(rightX, contentY, rightX + rightWidth, contentY + barH, new Color(30, 30, 30, 255).getRGB());
            if (font18 != null) {
                font18.drawString("Console Logs", rightX + 10, contentY + 11, new Color(160, 160, 160).getRGB());
            }

            int copyBtnW = 76;
            int clearBtnW = 56;
            int curCBtnX = rightX + rightWidth - copyBtnW - 8;
            drawCleanButton("Copy", curCBtnX, contentY + 4, copyBtnW, 26, mouseX, mouseY, font18);
            curCBtnX -= (clearBtnW + 6);
            drawCleanButton("Clear", curCBtnX, contentY + 4, clearBtnW, 26, mouseX, mouseY, font18);

            // Log rendering with scroll & copy
            List<LuaLogger.LogEntry> logs = selectedScript.getLogger().getLogs();
            int logLineH = 16;
            int totalConsoleHeight = logs.size() * logLineH;
            int logViewY = contentY + barH;
            int logViewH = contentH - barH;

            int maxConsoleScroll = Math.max(0, totalConsoleHeight - logViewH + 10);
            if (consoleScroll > maxConsoleScroll) consoleScroll = maxConsoleScroll;
            if (consoleScroll < 0) consoleScroll = 0;
            animConsoleScroll += (consoleScroll - animConsoleScroll) * 0.25;

            int conScissorX = (int) (rightX * userScale);
            int conScissorY = Minecraft.getMinecraft().displayHeight - (int) ((logViewY + logViewH) * userScale);
            int conScissorW = (int) (rightWidth * userScale);
            int conScissorH = (int) (logViewH * userScale);

            if (conScissorW > 0 && conScissorH > 0) {
                GL11.glEnable(GL11.GL_SCISSOR_TEST);
                GL11.glScissor(conScissorX, conScissorY, conScissorW, conScissorH);
                GL11.glPushMatrix();
                GL11.glTranslatef(0, (float) -animConsoleScroll, 0);

                int logLineY = logViewY + 4;

                if (logs.isEmpty()) {
                    if (font18 != null) {
                        font18.drawString("No console logs captured yet.", rightX + 12, logLineY, new Color(110, 110, 110).getRGB());
                    }
                } else {
                    for (int idx = 0; idx < logs.size(); idx++) {
                        LuaLogger.LogEntry entry = logs.get(idx);
                        boolean lineHovered = mouseX >= rightX && mouseX <= rightX + rightWidth && (mouseY + animConsoleScroll) >= logLineY && (mouseY + animConsoleScroll) <= logLineY + logLineH;

                        if (lineHovered) {
                            Gui.drawRect(rightX, logLineY, rightX + rightWidth, logLineY + logLineH, new Color(38, 38, 38, 255).getRGB());
                        }

                        int logColor = entry.getType() == LuaLogger.LogEntry.Type.ERROR ? new Color(255, 80, 80).getRGB()
                                : (entry.getType() == LuaLogger.LogEntry.Type.WARN ? new Color(240, 180, 50).getRGB() : new Color(210, 210, 210).getRGB());

                        if (font18 != null) {
                            font18.drawString(entry.getFormatted(), rightX + 10, logLineY + 2, logColor);
                        }
                        logLineY += logLineH;
                    }
                }

                GL11.glPopMatrix();
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
            }
        }
    }

    private void drawCleanButton(String text, int bx, int by, int bw, int bh, int mouseX, int mouseY, UFontRenderer font) {
        boolean hovered = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
        Gui.drawRect(bx, by, bx + bw, by + bh, hovered ? new Color(50, 50, 50, 255).getRGB() : new Color(40, 40, 40, 255).getRGB());

        if (font != null) {
            String label = I18n.get(text);
            int tw = font.getStringWidth(label);
            font.drawString(label, bx + (bw - tw) / 2, by + (bh - font.getHeight()) / 2, hovered ? -1 : new Color(200, 200, 200).getRGB());
        }
    }

    private void drawTabSolidButton(String text, int bx, int by, int bw, int bh, boolean isSelected, int mouseX, int mouseY, UFontRenderer font) {
        boolean hovered = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
        int bg = isSelected ? new Color(60, 60, 60, 255).getRGB() : (hovered ? new Color(45, 45, 45, 255).getRGB() : new Color(35, 35, 35, 255).getRGB());
        Gui.drawRect(bx, by, bx + bw, by + bh, bg);

        if (font != null) {
            String label = I18n.get(text);
            int tw = font.getStringWidth(label);
            font.drawString(label, bx + (bw - tw) / 2, by + (bh - font.getHeight()) / 2, isSelected ? -1 : (hovered ? new Color(220, 220, 220).getRGB() : new Color(160, 160, 160).getRGB()));
        }
    }

    @Override
    public void mousePressed(int mouseX, int mouseY, int button) {
        if (button != 0) return;

        int padding = 10;
        int listWidth = 320;
        int listX = x + padding;
        int listY = y + padding;
        int listH = height - padding * 2;
        int toolBarH = 34;

        // 1. Check Left Management Buttons ([New] [Folder] [Refresh])
        int toolBtnW1 = 98;
        int toolBtnW2 = 108;
        int toolBtnW3 = 98;

        // New
        if (mouseX >= listX + 2 && mouseX <= listX + 2 + toolBtnW1 && mouseY >= listY && mouseY <= listY + toolBarH) {
            GuiInput.prompt(I18n.get("New Script Name"), "myscript.lua", (name) -> {
                if (name != null && !name.trim().isEmpty()) {
                    String cleanName = name.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
                    String authorName = zomrat.clientmisc.backend.WebClient.currentUsername != null && !zomrat.clientmisc.backend.WebClient.currentUsername.isEmpty()
                            ? zomrat.clientmisc.backend.WebClient.currentUsername : "ZomratUser";
                    int uid = zomrat.clientmisc.backend.WebClient.currentUid;
                    String authorDisplay = authorName + (uid > 0 ? " (UID: " + uid + ")" : "");
                    String template = "script.name = \"" + cleanName.replace(".lua", "") + "\"\n"
                            + "script.author = \"" + authorDisplay + "\"\n"
                            + "script.version = \"1.0.0\"\n"
                            + "script.description = \"Created with Zomrat Client by " + authorName + "\"\n\n"
                            + "-- Write your custom module logic here\n"
                            + "local myToggle = script:addBoolean(\"Enabled\", true)\n\n"
                            + "script:on(\"update\", function(event)\n"
                            + "    if myToggle:get() and player.isMoving() then\n"
                            + "        -- update action\n"
                            + "    end\n"
                            + "end)\n\n"
                            + "print(\"[\" .. \"" + cleanName.replace(".lua", "") + "\" .. \"] Loaded successfully by " + authorDisplay + "\")\n";
                    LuaScript created = ScriptManager.getInstance().createScript(cleanName, template);
                    List<LuaScript> allScripts = ScriptManager.getInstance().getScripts();
                    if (created != null) {
                        for (int idx = 0; idx < allScripts.size(); idx++) {
                            if (allScripts.get(idx) == created) {
                                selectedScriptIndex = idx;
                                break;
                            }
                        }
                    }
                }
            }, ClickGui.getInstance());
            return;
        }

        // Folder
        int fX = listX + 2 + toolBtnW1 + 4;
        if (mouseX >= fX && mouseX <= fX + toolBtnW2 && mouseY >= listY && mouseY <= listY + toolBarH) {
            ScriptManager.getInstance().openFolder();
            return;
        }

        // Refresh
        int rX = fX + toolBtnW2 + 4;
        if (mouseX >= rX && mouseX <= rX + toolBtnW3 && mouseY >= listY && mouseY <= listY + toolBarH) {
            ScriptManager.getInstance().scanScripts();
            return;
        }

        // 2. Check Left List Clicks
        int scrollListY = listY + toolBarH + 6;
        int scrollListH = listH - toolBarH - 6;
        if (mouseX >= listX && mouseX <= listX + listWidth && mouseY >= scrollListY && mouseY <= scrollListY + scrollListH) {
            List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
            int itemH = 44;
            int currentY = scrollListY + 4;

            for (int i = 0; i < scripts.size(); i++) {
                LuaScript script = scripts.get(i);
                int testY = (int) (mouseY + animLeftScroll);

                int badgeW = 42;
                int badgeH = 22;
                int badgeX = listX + listWidth - badgeW - 8;
                int badgeY = currentY + (itemH - badgeH) / 2;

                if (mouseX >= badgeX && mouseX <= badgeX + badgeW && testY >= badgeY && testY <= badgeY + badgeH) {
                    if (!script.hasError() && !script.isUnsigned()) {
                        script.setEnabled(!script.isEnabled());
                    }
                    selectedScriptIndex = i;
                    return;
                }

                if (testY >= currentY && testY <= currentY + itemH) {
                    selectedScriptIndex = i;
                    return;
                }

                currentY += itemH + 2;
            }
            return;
        }

        // 3. Check Right Pane Clicks
        handleRightPaneClicks(mouseX, mouseY);
    }

    private void handleRightPaneClicks(int mouseX, int mouseY) {
        int padding = 10;
        int listWidth = 320;
        int rightX = x + padding + listWidth + padding;
        int rightWidth = width - listWidth - padding * 3;
        int rightY = y + padding;
        int headerH = 68;

        List<LuaScript> scripts = ScriptManager.getInstance().getScripts();
        LuaScript selectedScript = !scripts.isEmpty() && selectedScriptIndex >= 0 && selectedScriptIndex < scripts.size() ? scripts.get(selectedScriptIndex) : null;

        // Header Buttons
        if (selectedScript != null) {
            int btnW = 68;
            int btnH = 26;
            int btnY = rightY + 10;
            int curBtnX = rightX + rightWidth - btnW - 8;

            // Delete
            if (mouseX >= curBtnX && mouseX <= curBtnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH) {
                ScriptManager.getInstance().deleteScript(selectedScript);
                if (selectedScriptIndex >= ScriptManager.getInstance().getScripts().size()) {
                    selectedScriptIndex = Math.max(0, ScriptManager.getInstance().getScripts().size() - 1);
                }
                return;
            }
            curBtnX -= (btnW + 6);

            // Reload
            if (mouseX >= curBtnX && mouseX <= curBtnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH) {
                ScriptManager.getInstance().reloadScript(selectedScript);
                rebuildSettings(selectedScript);
                return;
            }
            curBtnX -= (btnW + 6);

            // Sign
            if (selectedScript.isUnsigned() && mouseX >= curBtnX && mouseX <= curBtnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH) {
                boolean ok = ScriptManager.getInstance().signScript(selectedScript);
                if (ok) {
                    ChatUtil.sendFormatted("Script [" + selectedScript.getName() + "] signed successfully.");
                    rebuildSettings(selectedScript);
                }
                return;
            }
        }

        // Tab Row (50% / 50% split)
        int tabY = rightY + headerH + 6;
        int tabH = 36;
        int halfTabW = (rightWidth - 6) / 2;

        if (mouseY >= tabY && mouseY <= tabY + tabH) {
            if (mouseX >= rightX && mouseX <= rightX + halfTabW) {
                currentTab = 0;
                return;
            }
            if (mouseX >= rightX + halfTabW + 6 && mouseX <= rightX + rightWidth) {
                currentTab = 1;
                return;
            }
        }

        // Content Clicks
        int contentY = tabY + tabH + 6;
        if (selectedScript != null) {
            if (currentTab == 0) {
                if (!selectedScript.hasError() && !selectedScript.isUnsigned()) {
                    int testMouseY = (int) (mouseY + animRightScroll);
                    for (Component c : dynamicSettingComponents) {
                        c.mouseDown(mouseX, testMouseY, 0);
                    }
                }
            } else {
                // Console Actions
                int copyBtnW = 76;
                int clearBtnW = 56;
                int curCBtnX = rightX + rightWidth - copyBtnW - 8;

                // Copy All
                if (mouseX >= curCBtnX && mouseX <= curCBtnX + copyBtnW && mouseY >= contentY + 4 && mouseY <= contentY + 30) {
                    StringBuilder sb = new StringBuilder();
                    for (LuaLogger.LogEntry log : selectedScript.getLogger().getLogs()) {
                        sb.append(log.getFormatted()).append("\n");
                    }
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(sb.toString()), null);
                    ChatUtil.sendFormatted(I18n.get("Copied logs to clipboard."));
                    return;
                }
                curCBtnX -= (clearBtnW + 6);

                // Clear
                if (mouseX >= curCBtnX && mouseX <= curCBtnX + clearBtnW && mouseY >= contentY + 4 && mouseY <= contentY + 30) {
                    selectedScript.getLogger().clear();
                    return;
                }

                // Click line to copy single line
                int barH = 34;
                int logViewY = contentY + barH;
                int logLineH = 16;
                List<LuaLogger.LogEntry> logs = selectedScript.getLogger().getLogs();
                int testY = (int) (mouseY + animConsoleScroll);
                int clickedLogIdx = (testY - logViewY - 4) / logLineH;
                if (clickedLogIdx >= 0 && clickedLogIdx < logs.size()) {
                    String lineText = logs.get(clickedLogIdx).getFormatted();
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(lineText), null);
                    ChatUtil.sendFormatted(I18n.get("Copied log line: ") + lineText);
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
        int listWidth = 320;
        int listX = x + padding;

        if (mouseX >= listX && mouseX <= listX + listWidth) {
            leftScroll -= scrollDir * 24;
        } else {
            if (currentTab == 0) {
                rightScroll -= scrollDir * 24;
            } else {
                consoleScroll -= scrollDir * 24;
            }
        }
    }
}
