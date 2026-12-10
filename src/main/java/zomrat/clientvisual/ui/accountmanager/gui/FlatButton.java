package zomrat.clientvisual.ui.accountmanager.gui;

import zomrat.Zomrat;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.util.text.I18n;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.shaders.RQShader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

import java.awt.Color;

public class FlatButton extends GuiButton {
    private boolean isPrimary = false;
    private float hoverProgress = 0.0f;
    private long lastTime = System.currentTimeMillis();

    public FlatButton(int buttonId, int x, int y, int widthIn, int heightIn, String buttonText) {
        super(buttonId, x, y, widthIn, heightIn, buttonText);
    }

    public FlatButton(int buttonId, int x, int y, int widthIn, int heightIn, String buttonText, boolean isPrimary) {
        super(buttonId, x, y, widthIn, heightIn, buttonText);
        this.isPrimary = isPrimary;
    }

    public void setPrimary(boolean primary) {
        this.isPrimary = primary;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (!this.visible) return;

        long now = System.currentTimeMillis();
        float delta = (now - lastTime) / 1000.0f;
        lastTime = now;

        this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;

        if (this.hovered && this.enabled) {
            hoverProgress = Math.min(1.0f, hoverProgress + delta * 6.0f);
        } else {
            hoverProgress = Math.max(0.0f, hoverProgress - delta * 6.0f);
        }

        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme != null ? theme.getColor(now, 0) : new Color(0, 150, 255).getRGB();

        int bgColor;
        if (!this.enabled) {
            bgColor = new Color(25, 25, 25, 220).getRGB();
        } else if (isPrimary) {
            bgColor = themeColor;
        } else {
            int shade = (int)(35 + 25 * hoverProgress);
            bgColor = new Color(shade, shade, shade, 255).getRGB();
        }
        Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, bgColor);

        int borderColor = !this.enabled ? 0x44222222 : (this.hovered ? themeColor : 0xFF353535);
        Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + 1, borderColor);
        Gui.drawRect(this.xPosition, this.yPosition + this.height - 1, this.xPosition + this.width, this.yPosition + this.height, borderColor);
        Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + 1, this.yPosition + this.height, borderColor);
        Gui.drawRect(this.xPosition + this.width - 1, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, borderColor);

        String translatedText = I18n.get(this.displayString);
        if (translatedText == null) translatedText = this.displayString;

        if (Zomrat.fontManager != null) {
            int maxWidth = Math.max(10, this.width - 8);
            
            // Determine best initial font size according to button height
            int targetSize = Math.max(12, Math.min(22, this.height - 2));
            UFontRenderer font = Zomrat.fontManager.getFont(targetSize);
            
            // Dynamically scale down font if text is wider than available button width
            while (targetSize > 10 && font.getStringWidth(translatedText) > maxWidth) {
                targetSize -= 2;
                font = Zomrat.fontManager.getFont(targetSize);
            }
            
            float textWidth = font.getStringWidth(translatedText);
            float textHeight = font.getHeight();
            int textColor;
            if (!this.enabled) {
                textColor = new Color(110, 110, 110).getRGB();
            } else if (isPrimary) {
                textColor = 0xFFFFFFFF;
            } else {
                int gray = (int)(190 + 65 * hoverProgress);
                textColor = new Color(gray, gray, gray).getRGB();
            }
            
            float drawX = this.xPosition + (this.width - textWidth) / 2.0f;
            float drawY = this.yPosition + (this.height - textHeight) / 2.0f;
            font.drawString(translatedText, drawX, drawY, textColor);
        }
    }
}

