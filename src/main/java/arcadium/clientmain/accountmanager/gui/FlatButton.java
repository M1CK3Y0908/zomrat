package arcadium.clientmain.accountmanager.gui;

import arcadium.Arcadium;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

public class FlatButton extends GuiButton {

    public FlatButton(int buttonId, int x, int y, int widthIn, int heightIn, String buttonText) {
        super(buttonId, x, y, widthIn, heightIn, buttonText);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (this.visible) {
            this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
            int color = !this.enabled ? 0x88333333 : (this.hovered ? 0xFF444444 : 0xFF222222);
            Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, color);
            
            // Draw slim border
            int borderColor = !this.enabled ? 0x44222222 : (this.hovered ? 0xFF666666 : 0xFF111111);
            Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + 1, borderColor);
            Gui.drawRect(this.xPosition, this.yPosition + this.height - 1, this.xPosition + this.width, this.yPosition + this.height, borderColor);
            Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + 1, this.yPosition + this.height, borderColor);
            Gui.drawRect(this.xPosition + this.width - 1, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, borderColor);
            
            arcadium.clientvisual.font.UFontRenderer font = Arcadium.fontManager.getFont(36);
            float textWidth = font.getStringWidth(this.displayString);
            float textHeight = font.getHeight();
            
            int textColor = !this.enabled ? 0xFFAAAAAA : 0xFFFFFFFF;
            
            // Center the text
            font.drawString(this.displayString, this.xPosition + this.width / 2.0f - textWidth / 2.0f, this.yPosition + this.height / 2.0f - textHeight / 2.0f + 1, textColor);
        }
    }
}
