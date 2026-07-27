package myau.ui.components;

import myau.Myau;
import myau.font.UFontRenderer;
import myau.property.properties.ModeProperty;
import myau.ui.Component;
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
        
        UFontRenderer font = Myau.fontManager.getFont(16);
        String mode = property.getModeString().replace("_", " ");
        mode = mode.substring(0, 1).toUpperCase() + mode.substring(1).toLowerCase();
        
        font.drawString(property.getName() + ": §9" + mode, x + 10, y + 4, -1);
    }

    public void update(int mousePosX, int mousePosY) {}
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
