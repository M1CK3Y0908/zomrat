package arcadium.auth;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

public class GuiClientLogin extends GuiScreen {
    private GuiTextField usernameField;
    private GuiTextField passwordField;
    private String status = "Waiting for login...";

    @Override
    public void initGui() {
        int w = this.width / 2;
        int h = this.height / 2;
        
        Keyboard.enableRepeatEvents(true);
        this.buttonList.clear();
        
        this.buttonList.add(new GuiButton(0, w - 100, h + 30, "Login"));
        
        this.usernameField = new GuiTextField(1, this.fontRendererObj, w - 100, h - 50, 200, 20);
        this.usernameField.setMaxStringLength(50);
        this.usernameField.setFocused(true);

        this.passwordField = new GuiTextField(2, this.fontRendererObj, w - 100, h - 10, 200, 20);
        this.passwordField.setMaxStringLength(50);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            String u = usernameField.getText();
            String p = passwordField.getText();
            status = "Logging in...";
            
            new Thread(() -> {
                String result = WebClient.login(u, p);
                if (result.equals("SUCCESS")) {
                    status = "Success! Starting client...";
                    // Initialize client and enter main menu
                    mc.addScheduledTask(() -> {
                        new arcadium.Arcadium();
                        mc.displayGuiScreen(new GuiMainMenu());
                    });
                } else {
                    status = "Failed: " + result;
                }
            }).start();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_TAB) {
            if (this.usernameField.isFocused()) {
                this.usernameField.setFocused(false);
                this.passwordField.setFocused(true);
            } else {
                this.usernameField.setFocused(true);
                this.passwordField.setFocused(false);
            }
        } else if (keyCode == Keyboard.KEY_RETURN) {
            actionPerformed(this.buttonList.get(0));
        }
        this.usernameField.textboxKeyTyped(typedChar, keyCode);
        this.passwordField.textboxKeyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.usernameField.mouseClicked(mouseX, mouseY, mouseButton);
        this.passwordField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        
        this.drawCenteredString(this.fontRendererObj, "Arcadium Client Authentication", this.width / 2, this.height / 2 - 90, 16777215);
        this.drawCenteredString(this.fontRendererObj, status, this.width / 2, this.height / 2 - 70, 16777215);
        
        this.drawString(this.fontRendererObj, "Username", this.width / 2 - 100, this.height / 2 - 65, 10526880);
        this.usernameField.drawTextBox();
        
        this.drawString(this.fontRendererObj, "Password", this.width / 2 - 100, this.height / 2 - 25, 10526880);
        // Basic obfuscation for password field
        String realPass = passwordField.getText();
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < realPass.length(); i++) stars.append("*");
        passwordField.setText(stars.toString());
        passwordField.drawTextBox();
        passwordField.setText(realPass); // restore actual text
        
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
