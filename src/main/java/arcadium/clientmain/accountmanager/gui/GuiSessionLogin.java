package arcadium.clientmain.accountmanager.gui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import arcadium.clientmain.accountmanager.auth.SessionManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.Session;
import org.apache.commons.io.IOUtils;
import org.lwjgl.input.Keyboard;

import java.awt.*;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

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

        int windowWidth = 320;
        int windowHeight = 150;
        int windowX = (sr.getScaledWidth() - windowWidth) / 2;
        int windowY = (sr.getScaledHeight() - windowHeight) / 2;

        sessionField = new GuiTextField(1, mc.fontRendererObj, windowX + 20, windowY + 60, windowWidth - 40, 20);
        sessionField.setMaxStringLength(32767);
        sessionField.setFocused(true);

        buttonList.add(new FlatButton(998, windowX + windowWidth / 2 - 100, windowY + windowHeight - 40, 200, 20, "Login"));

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

        int windowWidth = 320;
        int windowHeight = 150;
        int windowX = (width - windowWidth) / 2;
        int windowY = (height - windowHeight) / 2;

        net.minecraft.client.gui.Gui.drawRect(0, 0, this.width, this.height, new java.awt.Color(0, 0, 0, 150).getRGB());
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new java.awt.Color(16, 16, 16, 255).getRGB());
        
        int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 4, themeColor);

        arcadium.clientvisual.font.UFontRenderer font = arcadium.Arcadium.fontManager.getFont(36);
        float sWidth = font.getStringWidth(status);
        font.drawString(status, width / 2.0f - sWidth / 2.0f, windowY + 16, Color.WHITE.getRGB());
        
        sessionField.drawTextBox();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        //login button
        if (button.id == 998) {
            try {
                String username, uuid, token, session = sessionField.getText();

                if (session.contains(":")) { //if fully formatted string (ign:uuid:token)
                    //split string to data
                    username = session.split(":")[0];
                    uuid = session.split(":")[1];
                    token = session.split(":")[2];
                } else { //if only token
                    //make request
                    HttpURLConnection c = (HttpURLConnection) new URL("https://api.minecraftservices.com/minecraft/profile/").openConnection();
                    c.setRequestProperty("Content-type", "application/json");
                    c.setRequestProperty("Authorization", "Bearer " + sessionField.getText());
                    c.setDoOutput(true);

                    //get json
                    JsonObject json = new JsonParser().parse(IOUtils.toString(c.getInputStream())).getAsJsonObject();

                    //get data
                    username = json.get("name").getAsString();
                    uuid = json.get("id").getAsString();
                    token = session;
                }

                SessionManager.set(new Session(username, uuid, token, "mojang"));
                mc.displayGuiScreen(previousScreen);
            } catch (IOException IOException){
                if(IOException.getMessage().contains("401")){
                    status = "§cError: Invalid session.";
                }  else {
                    IOException.printStackTrace();
                }
            } catch(Exception e) {
                status = "§cError: Couldn't set session (check mc logs)";
                e.printStackTrace();
            }
        }

        super.actionPerformed(button);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        sessionField.textboxKeyTyped(typedChar, keyCode);

        if (Keyboard.KEY_ESCAPE == keyCode) mc.displayGuiScreen(previousScreen);
        else super.keyTyped(typedChar, keyCode);
    }
}
