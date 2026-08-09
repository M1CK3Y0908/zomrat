package arcadium.clientvisual.ui.clickgui.components;

import arcadium.Arcadium;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientother.module.modules.ClientTheme;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientvisual.ui.Component;
import arcadium.clientother.util.render.Animation;
import arcadium.clientother.util.render.RenderUtil;
import arcadium.clientother.util.text.I18n;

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
        font.drawString(I18n.get(property.getName()), x + 10, y + 5, -1);
        
        int switchX = module.category.getX() + module.category.getWidth() - 35;
        int switchY = y + 4;
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (module.offsetY + offsetY) * 5L);
        
        // Minimalist thin track
        net.minecraft.client.gui.Gui.drawRect(switchX, switchY + 4, switchX + 20, switchY + 6, new Color(45, 45, 45).getRGB());
        if (toggleAnim.getValue() > 0.01f) {
            net.minecraft.client.gui.Gui.drawRect(switchX, switchY + 4, switchX + (int)(20 * toggleAnim.getValue()), switchY + 6, clientColor);
        }
        
        // Sleek knob block
        int knobX = switchX + (int)(16 * toggleAnim.getValue()); // track is 20px, knob is 4px wide
        int knobColor = property.getValue() ? clientColor : new Color(150, 150, 150).getRGB();
        net.minecraft.client.gui.Gui.drawRect(knobX, switchY + 2, knobX + 4, switchY + 8, knobColor);
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return 18;
    }

    public void update(int mousePosX, int mousePosY) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (hovered && property.getDescription() != null) {
            arcadium.clientvisual.ui.ClickGui.currentTooltip = property.getDescription();
        }
    }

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
