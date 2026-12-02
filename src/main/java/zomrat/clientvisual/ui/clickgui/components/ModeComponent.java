package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.property.properties.ModeProperty;
import zomrat.clientvisual.ui.Component;
import zomrat.clientother.util.text.I18n;
import zomrat.clientvisual.render.Animation;
import zomrat.clientvisual.ui.clickgui.style.NeverloseAnim;
import zomrat.clientvisual.ui.clickgui.style.NeverloseIcons;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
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
    private final Animation hoverAnim = new Animation(0, 0, 0.2f);

    private final NeverloseAnim nlHover = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlLeft = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlRight = new NeverloseAnim(0.0F);

    public ModeComponent(ModeProperty desc, ModuleComponent parentModule, int offsetY) {
        this.property = desc;
        this.parentModule = parentModule;
        this.offsetY = offsetY;
    }

    private boolean neverlose() {
        return NeverloseTheme.active();
    }

    private int boxWidth() {
        return neverlose() ? 118 : 140;
    }

    private int boxHeight() {
        return neverlose() ? 18 : 24;
    }

    public void draw(AtomicInteger offset) {
        if (neverlose()) {
            drawNeverlose();
            return;
        }
        drawClassic();
    }

    // ------------------------------------------------------------------
    // Neverlose combo box
    // ------------------------------------------------------------------

    private void drawNeverlose() {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        int h = getHeight();

        nlHover.update();
        nlHover.set(isHovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlLeft.update();
        nlLeft.set(leftArrowHovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlRight.update();
        nlRight.set(rightArrowHovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);

        float hover = nlHover.get();
        float leftHover = nlLeft.get();
        float rightHover = nlRight.get();

        UFontRenderer font = NeverloseTheme.smallFont();

        int boxW = boxWidth();
        int boxH = boxHeight();
        float boxX = x + width - 12.0F - boxW;
        float boxY = y + (h - boxH) / 2.0F;

        // label
        NeverloseRender.textCenteredY(font, NeverloseRender.trim(font, I18n.get(property.getName()),
                boxX - (x + 12.0F) - 8.0F), x + 12.0F, y, y + h, NeverloseTheme.ITEM_TEXT);

        // field
        NeverloseRender.smoothRect(boxX, boxY, boxX + boxW, boxY + boxH, NeverloseTheme.RADIUS_FIELD,
                NeverloseTheme.mix(NeverloseTheme.FIELD, NeverloseTheme.FIELD_HOVERED, hover));
        NeverloseRender.outline(boxX, boxY, boxX + boxW, boxY + boxH, NeverloseTheme.RADIUS_FIELD,
                NeverloseTheme.mix(NeverloseTheme.SHEET_BORDER,
                        NeverloseTheme.withAlpha(NeverloseTheme.accent(), 0x77), hover));

        // stepper chevrons
        NeverloseRender.iconCentered(NeverloseIcons.ANGLE_LEFT, boxX + 3.0F, boxY, boxH,
                NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.TEXT, leftHover), 8);
        NeverloseRender.iconCentered(NeverloseIcons.ANGLE_RIGHT, boxX + boxW - 11.0F, boxY, boxH,
                NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.TEXT, rightHover), 8);

        String currentMode = property.getModeString().replace("_", " ");
        if (!currentMode.isEmpty()) {
            currentMode = currentMode.substring(0, 1).toUpperCase()
                    + (currentMode.length() > 1 ? currentMode.substring(1).toLowerCase() : "");
        }
        String displayMode = I18n.get(currentMode);
        NeverloseRender.textCenteredX(font, NeverloseRender.trim(font, displayMode, boxW - 26.0F),
                boxX + 12.0F, boxX + boxW - 12.0F, boxY + (boxH - font.getHeight()) / 2.0F,
                NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT, hover));
    }

    // ------------------------------------------------------------------
    // Classic
    // ------------------------------------------------------------------

    private void drawClassic() {
        hoverAnim.update();
        hoverAnim.setTarget(isHovered ? 1.0f : 0.0f);

        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        int h = getHeight();
        int fontH = font.getHeight();

        font.drawString(I18n.get(property.getName()), x + 10, y + (h - fontH) / 2.0f, -1);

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

        int bg = isHovered ? new Color(45, 45, 45).getRGB() : new Color(30, 30, 30).getRGB();
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + boxWidth, boxY + boxHeight, bg);
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY - 2, boxX + boxWidth, boxY, themeColor);

        int arrowColor = new Color(160, 160, 160).getRGB();
        int activeArrowColor = -1;

        font.drawString("<", boxX + 6, boxY + (boxHeight - fontH) / 2.0f, leftArrowHovered ? activeArrowColor : arrowColor);
        font.drawString(">", boxX + boxWidth - 12, boxY + (boxHeight - fontH) / 2.0f, rightArrowHovered ? activeArrowColor : arrowColor);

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
        int boxWidth = boxWidth();
        int boxHeight = boxHeight();
        int boxX = neverlose() ? x + width - 12 - boxWidth : x + width - 10 - boxWidth;
        int boxY = y + (h - boxHeight) / 2;

        isHovered = mousePosX >= boxX && mousePosX <= boxX + boxWidth && mousePosY >= boxY && mousePosY <= boxY + boxHeight;
        leftArrowHovered = mousePosX >= boxX && mousePosX <= boxX + 16 && mousePosY >= boxY && mousePosY <= boxY + boxHeight;
        rightArrowHovered = mousePosX >= boxX + boxWidth - 16 && mousePosX <= boxX + boxWidth && mousePosY >= boxY && mousePosY <= boxY + boxHeight;
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return NeverloseTheme.settingRowHeight();
    }

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        int h = getHeight();
        int boxWidth = boxWidth();
        int boxHeight = boxHeight();
        int boxX = neverlose() ? x + width - 12 - boxWidth : x + width - 10 - boxWidth;
        int boxY = y + (h - boxHeight) / 2;

        if (mousePosX >= boxX && mousePosX <= boxX + boxWidth && mousePosY >= boxY && mousePosY <= boxY + boxHeight) {
            if (mousePosX <= boxX + 16) {
                property.previousMode();
            } else if (mousePosX >= boxX + boxWidth - 16) {
                property.nextMode();
            } else {
                if (button == 0) property.nextMode();
                else if (button == 1) property.previousMode();
            }
        }
    }

    public void mouseReleased(int x, int y, int button) {}

    public void keyTyped(char chatTyped, int keyCode) {}

    public boolean isVisible() { return property.isVisible(); }
}
