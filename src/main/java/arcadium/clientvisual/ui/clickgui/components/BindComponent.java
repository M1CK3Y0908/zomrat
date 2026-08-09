package arcadium.clientvisual.ui.clickgui.components;

import arcadium.Arcadium;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientother.module.modules.GuiModule;
import arcadium.clientother.module.modules.ClientTheme;
import arcadium.clientvisual.ui.Component;
import arcadium.clientvisual.ui.clickgui.dataset.BindStage;
import arcadium.clientother.util.KeyBindUtil;
import arcadium.clientother.util.text.I18n;

import java.util.concurrent.atomic.AtomicInteger;

public class BindComponent implements Component {
    private boolean isBinding;
    private final ModuleComponent parentModule;
    private int offsetY;

    public BindComponent(ModuleComponent b, int offsetY) {
        this.parentModule = b;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;

        UFontRenderer font = Arcadium.fontManager.getFont(16);
        String text = isBinding ? I18n.get(BindStage.binding) : I18n.get(BindStage.bind) + ": " + KeyBindUtil.getKeyName(parentModule.mod.getKey());
        
        int color = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);
        font.drawString(text, x + 10, y + 4, color);
    }

    public void update(int mousePosX, int mousePosY) {}

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        
        boolean hovered = mousePosX > x && mousePosX < x + width && mousePosY > y && mousePosY < y + 18;
        
        boolean isExpanded = parentModule.panelExpand || parentModule.hideHeader;
        
        if (hovered && button == 0 && isExpanded) {
            isBinding = !isBinding;
        } else if (isBinding && isExpanded) {
            if (button == 0) {
                isBinding = false;
                return;
            }
            parentModule.mod.setKey(button - 100);
            isBinding = false;
        }
    }

    public void mouseReleased(int x, int y, int button) {}

    public void keyTyped(char chatTyped, int keyCode) {
        if (isBinding) {
            if (keyCode == 1) {
                isBinding = false;
                return;
            }
            if (keyCode == 11) { 
                if (parentModule.mod instanceof GuiModule) parentModule.mod.setKey(54);
                else parentModule.mod.setKey(0);
            } else {
                parentModule.mod.setKey(keyCode);
            }
            isBinding = false;
        }
    }

    public void setComponentStartAt(int newOffsetY) { this.offsetY = newOffsetY; }
    public int getHeight() { return 18; }
    public boolean isVisible() { return true; }
}
