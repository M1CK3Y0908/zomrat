package arcadium.ui.components;

import arcadium.Arcadium;
import arcadium.font.UFontRenderer;
import arcadium.module.modules.ClientTheme;
import arcadium.property.properties.BooleanProperty;
import arcadium.ui.Component;
import arcadium.util.Animation;
import arcadium.util.RenderUtil;

import java.awt.Color;
import java.util.concurrent.atomic.AtomicInteger;

public class CheckBoxComponent implements Component {
    private final BooleanProperty property;
    private final ModuleComponent module;
    private int offsetY;
    private Animation toggleAnim = new Animation(0, 0, 0.2f);

    public CheckBoxComponent(BooleanProperty property, ModuleComponent parentModule, int offsetY) {
        this.property = property;
        this.module = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        toggleAnim.update();
        toggleAnim.setTarget(property.getValue() ? 1 : 0);
        
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        
        UFontRenderer font = Arcadium.fontManager.getFont(16);
        font.drawString(property.getName(), x + 10, y + 5, -1);
        
        int switchX = module.category.getX() + module.category.getWidth() - 35;
        int switchY = y + 4;
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (module.offsetY + offsetY) * 5L);
        
        net.minecraft.client.gui.Gui.drawRect(switchX, switchY, switchX + 20, switchY + 10, new Color(40, 40, 40).getRGB());
        if (toggleAnim.getValue() > 0.01f) {
            net.minecraft.client.gui.Gui.drawRect(switchX, switchY, switchX + (int)(20 * toggleAnim.getValue()), switchY + 10, clientColor);
        }
        int knobX = switchX + (int)(10 * toggleAnim.getValue());
        net.minecraft.client.gui.Gui.drawRect(knobX, switchY, knobX + 10, switchY + 10, -1);
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return 18;
    }

    public void update(int mousePosX, int mousePosY) {}

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;
        if (mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + 18 && button == 0) {
            property.setValue(!property.getValue());
        }
    }

    public void mouseReleased(int x, int y, int button) {}
    public void keyTyped(char chatTyped, int keyCode) {}
    public boolean isVisible() { return property.isVisible(); }
}
