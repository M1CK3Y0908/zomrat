package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientmisc.enums.ChatColors;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.property.properties.TextProperty;
import zomrat.clientvisual.ui.ClickGui;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.callback.GuiInput;
import zomrat.clientother.util.text.I18n;

import java.util.concurrent.atomic.AtomicInteger;

public class TextComponent implements Component {
    private final TextProperty property;
    private final ModuleComponent module;
    private int offsetY;

    public TextComponent(TextProperty property, ModuleComponent parentModule, int offsetY) {
        this.property = property;
        this.module = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        UFontRenderer font = Zomrat.fontManager.getFont(36);
        font.drawString(I18n.get(property.getName().replace("-", " ")) + ": " + ChatColors.formatColor(property.formatValue()), x + 10, y + 8, -1);
    }

    public void setComponentStartAt(int newOffsetY) { this.offsetY = newOffsetY; }
    public int getHeight() { return 36; }
    public void update(int mousePosX, int mousePosY) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (hovered && property.getDescription() != null) {
            zomrat.clientvisual.ui.ClickGui.currentTooltip = property.getDescription();
        }
    }

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;
        
        boolean isExpanded = module.panelExpand || module.hideHeader;
        
        if (mousePosX > x && mousePosX < x + width && mousePosY > y && mousePosY < y + 36 && button == 0 && isExpanded) {
            GuiInput.prompt(property.getName().replace("-", " "), property.getValue(), property::setValue, ClickGui.getInstance());
        }
    }

    public void mouseReleased(int x, int y, int button) {}
    public void keyTyped(char chatTyped, int keyCode) {}
    public boolean isVisible() { return property.isVisible(); }
}
