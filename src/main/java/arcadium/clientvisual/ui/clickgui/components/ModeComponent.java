package arcadium.clientvisual.ui.clickgui.components;

import arcadium.Arcadium;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientother.property.properties.ModeProperty;
import arcadium.clientvisual.ui.Component;
import arcadium.clientother.util.text.I18n;
import java.util.concurrent.atomic.AtomicInteger;

public class ModeComponent implements Component {
    private final ModeProperty property;
    private final ModuleComponent parentModule;
    private int offsetY;

    public ModeComponent(ModeProperty desc, ModuleComponent parentModule, int offsetY) {
        this.property = desc;
        this.parentModule = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        
        UFontRenderer font = Arcadium.fontManager.getFont(16);
        String mode = property.getModeString().replace("_", " ");
        mode = mode.substring(0, 1).toUpperCase() + mode.substring(1).toLowerCase();
        
        font.drawString(I18n.get(property.getName()), x + 10, y + 4, -1);
        
        String displayMode = I18n.get(mode);
        float modeWidth = font.getStringWidth(displayMode);
        float valX = x + width - 10 - modeWidth;
        
        int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);
        
        // Sleek dark background
        net.minecraft.client.gui.Gui.drawRect((int)valX - 6, y + 2, (int)(valX + modeWidth) + 6, y + 15, new java.awt.Color(25, 25, 25, 255).getRGB());
        // Highlight indicator at bottom
        net.minecraft.client.gui.Gui.drawRect((int)valX - 6, y + 14, (int)(valX + modeWidth) + 6, y + 15, themeColor);
        
        font.drawString(displayMode, valX, y + 4, -1);
    }

    public void update(int mousePosX, int mousePosY) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (hovered && property.getDescription() != null) {
            arcadium.clientvisual.ui.ClickGui.currentTooltip = property.getDescription();
        }
    }
    public void setComponentStartAt(int newOffsetY) { this.offsetY = newOffsetY; }
    public int getHeight() { return 18; }

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        if (mousePosX > x && mousePosX < x + width && mousePosY > y && mousePosY < y + 18) {
            if (button == 0) property.nextMode();
            else if (button == 1) property.previousMode();
        }
    }

    public void mouseReleased(int x, int y, int button) {}
    public void keyTyped(char chatTyped, int keyCode) {}
    public boolean isVisible() { return property.isVisible(); }
}
