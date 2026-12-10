package zomrat.clientvisual.ui.accountmanager.gui;

import zomrat.clientvisual.ui.accountmanager.auth.SessionManager;
import zomrat.clientother.module.modules.ClientTheme;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.Session;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.io.IOException;

/*
 * This file is derived from https://github.com/ksyzov/AccountManager.
 * Originally licensed under the GNU LGPL.
 *
 * This modified version is licensed under the GNU GPL v3.
 */
public class GuiSessionLogin extends GuiScreen {
    private GuiScreen previousScreen;

    private String status = "Session Login";
    private GuiTextField sessionField;
    private ScaledResolution sr;

    public GuiSessionLogin(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        sr = new ScaledResolution(mc);

        int windowWidth = 340;
        int windowHeight = 160;
        int windowX = (sr.getScaledWidth() - windowWidth) / 2;
        int windowY = (sr.getScaledHeight() - windowHeight) / 2;

        sessionField = new GuiTextField(1, mc.fontRendererObj, windowX + 20, windowY + 58, windowWidth - 40, 22);
        sessionField.setMaxStringLength(32767);
        sessionField.setFocused(true);

        buttonList.clear();
        buttonList.add(new FlatButton(998, windowX + 20, windowY + windowHeight - 36, 145, 22, "Login", true));
        buttonList.add(new FlatButton(999, windowX + 175, windowY + windowHeight - 36, 145, 22, "Cancel"));

        super.initGui();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        super.onGuiClosed();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (this.previousScreen != null) {
            this.previousScreen.drawScreen(0, 0, partialTicks);
        }

        int windowWidth = 340;
        int windowHeight = 160;
        int windowX = (width - windowWidth) / 2;
        int windowY = (height - windowHeight) / 2;

        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : new java.awt.Color(0, 150, 255).getRGB();

        net.minecraft.client.gui.Gui.drawRect(0, 0, this.width, this.height, new java.awt.Color(0, 0, 0, 140).getRGB());

        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new java.awt.Color(16, 16, 16, 255).getRGB());
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 4, themeColor);
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY + 34, windowX + windowWidth, windowY + 35, new java.awt.Color(40, 40, 40).getRGB());

        zomrat.clientvisual.font.UFontRenderer font = zomrat.Zomrat.fontManager != null ? zomrat.Zomrat.fontManager.getFont(22) : null;
        zomrat.clientvisual.font.UFontRenderer smallFont = zomrat.Zomrat.fontManager != null ? zomrat.Zomrat.fontManager.getFont(18) : null;

        if (font != null) {
            String title = "Zomrat " + zomrat.clientother.util.text.I18n.get("Session Login");
            float titleY = (windowY + 4) + (30.0f - font.getHeight()) / 2.0f;
            font.drawString(title, windowX + 16, titleY, themeColor);
        }

        if (smallFont != null) {
            String prompt = (status != null && !status.equals("Session Login")) ? status : zomrat.clientother.util.text.I18n.get("Enter Token or IGN:UUID:Token below:");
            int pColor = (status != null && status.startsWith("§c")) ? new java.awt.Color(255, 100, 100).getRGB() : new java.awt.Color(180, 180, 190).getRGB();
            smallFont.drawString(prompt, windowX + 20, windowY + 42, pColor);
        }
        
        sessionField.drawTextBox();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 998) { // Login
            try {
                String username, uuid, token, session = sessionField.getText();
                if (session == null || session.trim().isEmpty()) {
                    status = "§cError: Input cannot be empty.";
                    return;
                }
                session = session.trim();

                if (session.contains(":")) {
                    String[] parts = session.split(":");
                    if (parts.length >= 3) {
                        username = parts[0];
                        uuid = parts[1];
                        token = parts[2];
                    } else {
                        status = "§cError: Invalid format (IGN:UUID:Token)";
                        return;
                    }
                } else {
                    status = "§cOffline mode requires IGN:UUID:Token format.";
                    return;
                }

                SessionManager.set(new Session(username, uuid, token, "mojang"));
                mc.displayGuiScreen(previousScreen);
            } catch (Exception e) {
                status = "§cError: Failed to set session.";
            }
        } else if (button.id == 999) { // Cancel
            mc.displayGuiScreen(previousScreen);
        }

        super.actionPerformed(button);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        sessionField.textboxKeyTyped(typedChar, keyCode);

        if (Keyboard.KEY_ESCAPE == keyCode) mc.displayGuiScreen(previousScreen);
        else if (Keyboard.KEY_RETURN == keyCode) {
            for (GuiButton btn : buttonList) {
                if (btn.id == 998) {
                    actionPerformed(btn);
                    break;
                }
            }
        } else super.keyTyped(typedChar, keyCode);
    }
}
