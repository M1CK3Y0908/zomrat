package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientmisc.enums.ChatColors;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.property.properties.TextProperty;
import zomrat.clientvisual.ui.ClickGui;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.callback.GuiInput;
import zomrat.clientvisual.ui.clickgui.style.NeverloseAnim;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
import zomrat.clientother.util.text.I18n;

import java.util.concurrent.atomic.AtomicInteger;

public class TextComponent implements Component {
    private final TextProperty property;
    private final ModuleComponent module;
    private int offsetY;
    private boolean isHovered = false;
    private final NeverloseAnim nlHover = new NeverloseAnim(0.0F);

    public TextComponent(TextProperty property, ModuleComponent parentModule, int offsetY) {
        this.property = property;
        this.module = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;

        if (!NeverloseTheme.active()) {
            UFontRenderer font = Zomrat.fontManager.getFont(36);
            font.drawString(I18n.get(property.getName().replace("-", " ")) + ": "
                    + ChatColors.formatColor(property.formatValue()), x + 10, y + 8, -1);
            return;
        }

        int h = getHeight();
        nlHover.update();
        nlHover.set(isHovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        float hover = nlHover.get();

        UFontRenderer font = NeverloseTheme.smallFont();
        int chipW = 130;
        float chipX = x + width - 12.0F - chipW;
        float chipY = y + (h - 16) / 2.0F;

        NeverloseRender.textCenteredY(font, NeverloseRender.trim(font,
                I18n.get(property.getName().replace("-", " ")), chipX - (x + 12.0F) - 8.0F),
                x + 12.0F, y, y + h, NeverloseTheme.ITEM_TEXT);

        String value = ChatColors.formatColor(property.formatValue()).replaceAll("§.", "");
        NeverloseRender.chip(chipX, chipY, chipW, 16.0F, NeverloseRender.trim(font, value, chipW - 12.0F),
                font, NeverloseTheme.mix(NeverloseTheme.FIELD, NeverloseTheme.FIELD_HOVERED, hover),
                NeverloseTheme.mix(NeverloseTheme.SHEET_BORDER,
                        NeverloseTheme.withAlpha(NeverloseTheme.accent(), 0x77), hover),
                NeverloseTheme.ITEM_TEXT);
    }

    public void setComponentStartAt(int newOffsetY) { this.offsetY = newOffsetY; }

    public int getHeight() { return NeverloseTheme.settingRowHeight(); }

    public void update(int mousePosX, int mousePosY) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (hovered && property.getDescription() != null) {
            ClickGui.currentTooltip = property.getDescription();
        }
        isHovered = hovered;
    }

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;

        boolean isExpanded = module.panelExpand || module.hideHeader;

        if (mousePosX > x && mousePosX < x + width && mousePosY > y && mousePosY < y + getHeight()
                && button == 0 && isExpanded) {
            GuiInput.prompt(property.getName().replace("-", " "), property.getValue(), property::setValue, ClickGui.getInstance());
        }
    }

    public void mouseReleased(int x, int y, int button) {}

    public void keyTyped(char chatTyped, int keyCode) {}

    public boolean isVisible() { return property.isVisible(); }
}
