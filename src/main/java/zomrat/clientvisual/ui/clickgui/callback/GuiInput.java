package zomrat.clientvisual.ui.clickgui.callback;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.render.Animation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.input.Keyboard;

import java.awt.Color;
import java.util.function.Consumer;

public class GuiInput extends GuiScreen {
    private final String title;
    private String inputText;
    private final Consumer<String> callback;
    private final GuiScreen caller;
    
    private final Animation openAnimation = new Animation(0, 0, 0.15f);
    
    private boolean hoveredConfirm;
    private boolean hoveredCancel;

    public GuiInput(String title, String defaultValue, Consumer<String> callback, GuiScreen caller) {
        this.title = title;
        this.inputText = defaultValue == null ? "" : defaultValue;
        this.callback = callback;
        this.caller = caller;
    }

    public static void prompt(String title, String defaultValue, Consumer<String> callback, GuiScreen caller) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiInput(title, defaultValue, callback, caller));
    }

    @Override
    public void initGui() {
        openAnimation.setValue(0);
        openAnimation.setTarget(1);
        Keyboard.enableRepeatEvents(true);
    }
    
    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        openAnimation.update();
        float anim = openAnimation.getValue();

        // Darken background
        drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, (int)(150 * anim)).getRGB());

        int boxWidth = 260;
        int boxHeight = 130;
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        int boxX = centerX - boxWidth / 2;
        int boxY = centerY - boxHeight / 2;

        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glTranslatef(centerX, centerY, 0);
        org.lwjgl.opengl.GL11.glScalef(anim, anim, 1);
        org.lwjgl.opengl.GL11.glTranslatef(-centerX, -centerY, 0);

        // Main Box
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + boxWidth, boxY + boxHeight, new Color(20, 20, 20, 240).getRGB());
        // Top highlight
        int themeColor = zomrat.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + boxWidth, boxY + 2, themeColor);

        UFontRenderer font24 = Zomrat.fontManager.getFont(24);
        UFontRenderer font18 = Zomrat.fontManager.getFont(18);

        // Title
        font24.drawString(title, boxX + boxWidth / 2f - font24.getStringWidth(title) / 2f, boxY + 15, -1);

        // Input Field
        int inputX = boxX + 20;
        int inputY = boxY + 50;
        int inputWidth = boxWidth - 40;
        int inputHeight = 25;
        
        net.minecraft.client.gui.Gui.drawRect(inputX, inputY, inputX + inputWidth, inputY + inputHeight, new Color(10, 10, 10, 255).getRGB());
        net.minecraft.client.gui.Gui.drawRect(inputX, inputY + inputHeight - 1, inputX + inputWidth, inputY + inputHeight, themeColor);

        // Blinking Cursor
        String display = inputText;
        if (System.currentTimeMillis() % 1000 < 500) {
            display += "_";
        }
        
        // Ensure text fits (basic scrolling/clipping could be added, but keeping it simple)
        font18.drawString(display, inputX + 5, inputY + 7, -1);

        // Buttons
        int btnWidth = 95;
        int btnHeight = 25;
        int confirmX = centerX - btnWidth - 10;
        int cancelX = centerX + 10;
        int btnY = boxY + boxHeight - 35;

        hoveredConfirm = mouseX >= confirmX && mouseX <= confirmX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight;
        hoveredCancel = mouseX >= cancelX && mouseX <= cancelX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight;

        // Confirm
        net.minecraft.client.gui.Gui.drawRect(confirmX, btnY, confirmX + btnWidth, btnY + btnHeight, hoveredConfirm ? new Color(50, 50, 50).getRGB() : new Color(30, 30, 30).getRGB());
        font18.drawString("Confirm", confirmX + btnWidth / 2f - font18.getStringWidth("Confirm") / 2f, btnY + 7, -1);

        // Cancel
        net.minecraft.client.gui.Gui.drawRect(cancelX, btnY, cancelX + btnWidth, btnY + btnHeight, hoveredCancel ? new Color(50, 50, 50).getRGB() : new Color(30, 30, 30).getRGB());
        font18.drawString("Cancel", cancelX + btnWidth / 2f - font18.getStringWidth("Cancel") / 2f, btnY + 7, -1);

        org.lwjgl.opengl.GL11.glPopMatrix();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0) {
            if (hoveredConfirm) {
                if (callback != null) callback.accept(inputText);
                this.mc.displayGuiScreen(caller);
            } else if (hoveredCancel) {
                this.mc.displayGuiScreen(caller);
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
            if (callback != null) callback.accept(inputText);
            this.mc.displayGuiScreen(caller);
        } else if (keyCode == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(caller);
        } else if (keyCode == Keyboard.KEY_BACK) {
            if (inputText.length() > 0) {
                inputText = inputText.substring(0, inputText.length() - 1);
            }
        } else if (ChatAllowedCharacters.isAllowedCharacter(typedChar) || typedChar == '.') {
            // Include '.' to support float values for sliders
            if (!ChatAllowedCharacters.isAllowedCharacter(typedChar) && typedChar == '.') {
                inputText += typedChar;
            } else if (ChatAllowedCharacters.isAllowedCharacter(typedChar)) {
                inputText += typedChar;
            }
        }
    }
}
