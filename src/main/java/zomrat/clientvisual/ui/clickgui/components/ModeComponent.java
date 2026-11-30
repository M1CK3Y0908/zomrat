package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.property.properties.ModeProperty;
import zomrat.clientvisual.ui.Component;
import zomrat.clientother.util.text.I18n;
import zomrat.clientvisual.render.Animation;
import zomrat.clientother.module.modules.ClientTheme;
import java.awt.Color;
import java.util.concurrent.atomic.AtomicInteger;

public class ModeComponent implements Component {
    private final ModeProperty property;
    private final ModuleComponent parentModule;
    private int offsetY;
    private boolean isHovered = false;
    private boolean leftArrowHovered = false;
    private boolean rightArrowHovered = false;
    private Animation hoverAnim = new Animation(0, 0, 0.2f);

    public ModeComponent(ModeProperty desc, ModuleComponent parentModule, int offsetY) {
        this.property = desc;
        this.parentModule = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        hoverAnim.update();
        hoverAnim.setTarget(isHovered ? 1.0f : 0.0f);

        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        int h = getHeight();
        int fontH = font.getHeight();

        // 1. Property Name (Left aligned)
        font.drawString(I18n.get(property.getName()), x + 10, y + (h - fontH) / 2.0f, -1);

        // 2. Current Mode String formatting
        String currentMode = property.getModeString().replace("_", " ");
        if (!currentMode.isEmpty()) {
            currentMode = currentMode.substring(0, 1).toUpperCase() + (currentMode.length() > 1 ? currentMode.substring(1).toLowerCase() : "");
        }
        String displayMode = I18n.get(currentMode);

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);

        int boxWidth = 140;
        int boxHeight = 24;
        int boxX = x + width - 10 - boxWidth;
        int boxY = y + (h - boxHeight) / 2;

        // 3. Draw Selector Container Box
        int bg = isHovered ? new Color(45, 45, 45).getRGB() : new Color(30, 30, 30).getRGB();
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + boxWidth, boxY + boxHeight, bg);
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY - 2, boxX + boxWidth, boxY, themeColor);

        // 4. Arrow buttons and centered text
        int arrowW = 16;
        int arrowColor = new Color(160, 160, 160).getRGB();
        int activeArrowColor = -1;

        // Left arrow <
        font.drawString("<", boxX + 6, boxY + (boxHeight - fontH) / 2.0f, leftArrowHovered ? activeArrowColor : arrowColor);

        // Right arrow >
        font.drawString(">", boxX + boxWidth - 12, boxY + (boxHeight - fontH) / 2.0f, rightArrowHovered ? activeArrowColor : arrowColor);

        // Center Mode Text
        float textWidth = font.getStringWidth(displayMode);
        float textX = boxX + (boxWidth - textWidth) / 2.0f;
        font.drawString(displayMode, textX, boxY + (boxHeight - fontH) / 2.0f, isHovered ? -1 : new Color(220, 220, 220).getRGB());
    }

    public void update(int mousePosX, int mousePosY) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        boolean rowHovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (rowHovered) {
            String desc = I18n.getPropertyDescription(parentModule.mod.getName(), property.getName());
            if (desc != null && !desc.isEmpty()) {
                zomrat.clientvisual.ui.ClickGui.currentTooltip = desc;
            }
        }

        int h = getHeight();
        int boxWidth = 140;
        int boxHeight = 24;
        int boxX = x + width - 10 - boxWidth;
        int boxY = y + (h - boxHeight) / 2;

        isHovered = mousePosX >= boxX && mousePosX <= boxX + boxWidth && mousePosY >= boxY && mousePosY <= boxY + boxHeight;
        leftArrowHovered = mousePosX >= boxX && mousePosX <= boxX + 22 && mousePosY >= boxY && mousePosY <= boxY + boxHeight;
        rightArrowHovered = mousePosX >= boxX + boxWidth - 22 && mousePosX <= boxX + boxWidth && mousePosY >= boxY && mousePosY <= boxY + boxHeight;
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return zomrat.Zomrat.fontManager.getFont(36).getHeight() * 2;
    }

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        int h = getHeight();
        int boxWidth = 140;
        int boxHeight = 24;
        int boxX = x + width - 10 - boxWidth;
        int boxY = y + (h - boxHeight) / 2;

        if (mousePosX >= boxX && mousePosX <= boxX + boxWidth && mousePosY >= boxY && mousePosY <= boxY + boxHeight) {
            if (mousePosX <= boxX + 22) {
                // Clicked left arrow
                property.previousMode();
            } else if (mousePosX >= boxX + boxWidth - 22) {
                // Clicked right arrow
                property.nextMode();
            } else {
                // Clicked center: Left click = next, Right click = prev
                if (button == 0) {
                    property.nextMode();
                } else if (button == 1) {
                    property.previousMode();
                }
            }
        }
    }

    public void mouseReleased(int x, int y, int button) {}
    public void keyTyped(char chatTyped, int keyCode) {}
    public boolean isVisible() { return property.isVisible(); }
}

