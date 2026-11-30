package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.module.modules.GuiModule;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.dataset.BindStage;
import zomrat.clientother.util.KeyBindUtil;
import zomrat.clientother.util.text.I18n;
import net.minecraft.client.gui.Gui;

import java.awt.Color;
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
        int width = parentModule.category.getWidth() - 20;

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        String text = isBinding ? I18n.get(BindStage.binding) : I18n.get(BindStage.bind) + ": " + KeyBindUtil.getKeyName(parentModule.mod.getKey());
        
        int color = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);
        font.drawString(text, x + 10, y + 8, isBinding ? color : new Color(200, 200, 200).getRGB());

        // Draw Hold button on right side
        boolean isHold = parentModule.mod.isHold();
        String holdText = I18n.get("Hold") + ": " + (isHold ? I18n.get("ON") : I18n.get("OFF"));
        float holdTextW = font.getStringWidth(holdText);
        int holdW = (int) holdTextW + 16;
        int holdH = font.getHeight() + 4;
        int holdX = x + width - 10 - holdW;
        int holdY = y + 6;

        int bgCol = isHold ? color : new Color(35, 35, 35, 255).getRGB();
        Gui.drawRect(holdX, holdY, holdX + holdW, holdY + holdH, bgCol);
        font.drawString(holdText, holdX + 8, holdY + 2, isHold ? -1 : new Color(160, 160, 160).getRGB());
    }

    public void update(int mousePosX, int mousePosY) {}

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        
        boolean isExpanded = parentModule.panelExpand || parentModule.hideHeader;
        if (!isExpanded) return;

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        String holdText = I18n.get("Hold") + ": " + (parentModule.mod.isHold() ? I18n.get("ON") : I18n.get("OFF"));
        int holdW = (int) font.getStringWidth(holdText) + 16;
        int holdH = font.getHeight() + 4;
        int holdX = x + width - 10 - holdW;
        int holdY = y + 6;

        boolean hoveredHold = mousePosX >= holdX && mousePosX <= holdX + holdW && mousePosY >= holdY && mousePosY <= holdY + holdH;
        boolean hoveredBind = mousePosX >= x && mousePosX < holdX && mousePosY >= y && mousePosY <= y + 36;

        if (isBinding) {
            // Mouse button click while binding
            if (button == 0 && hoveredBind) {
                // Clicking bind area again cancels
                isBinding = false;
                return;
            }
            if (button == 1) {
                // Right click clears bind
                parentModule.mod.setKey(0);
                isBinding = false;
                return;
            }
            // Bind mouse button (2=MMB -> -98, 3=MOUSE4 -> -97, 4=MOUSE5 -> -96, etc.)
            parentModule.mod.setKey(button - 100);
            isBinding = false;
            return;
        }

        if (hoveredHold && button == 0) {
            parentModule.mod.setHold(!parentModule.mod.isHold());
            return;
        }

        if (hoveredBind && button == 0) {
            isBinding = true;
        }
    }

    public void mouseReleased(int x, int y, int button) {}

    public void keyTyped(char chatTyped, int keyCode) {
        if (isBinding) {
            if (keyCode == 1) { // ESC cancels
                isBinding = false;
                return;
            }
            if (keyCode == 14 || keyCode == 211) { // Backspace or Delete clears bind
                if (parentModule.mod instanceof GuiModule) parentModule.mod.setKey(54);
                else parentModule.mod.setKey(0);
            } else {
                parentModule.mod.setKey(keyCode);
            }
            isBinding = false;
        }
    }

    public void setComponentStartAt(int newOffsetY) { this.offsetY = newOffsetY; }
    public int getHeight() { return 36; }
    public boolean isVisible() { return true; }
}
