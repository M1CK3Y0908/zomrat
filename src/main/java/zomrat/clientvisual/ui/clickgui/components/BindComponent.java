package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.module.modules.GuiModule;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.dataset.BindStage;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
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

    private boolean neverlose() {
        return NeverloseTheme.active();
    }

    /** x/y/width of the bind chip; shared by draw and hit-testing. */
    private int[] chipBounds(int x, int y, int width, int fontHeight) {
        int chipH = neverlose() ? 16 : fontHeight + 4;
        int chipY = neverlose() ? y + (getHeight() - chipH) / 2 : y + 6;
        int chipW = neverlose() ? 70 : 64;
        int chipX = x + width - 10 - chipW;
        return new int[]{chipX, chipY, chipW, chipH};
    }

    public void draw(AtomicInteger offset) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        if (neverlose()) {
            drawNeverlose(x, y, width);
            return;
        }

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        String text = isBinding ? I18n.get(BindStage.binding) : I18n.get(BindStage.bind) + ": " + KeyBindUtil.getKeyName(parentModule.mod.getKey());

        int color = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);
        font.drawString(text, x + 10, y + 8, isBinding ? color : new Color(200, 200, 200).getRGB());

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

    private void drawNeverlose(int x, int y, int width) {
        UFontRenderer small = NeverloseTheme.smallFont();
        int h = getHeight();
        int accent = NeverloseTheme.accent(offsetY * 5L);

        boolean isHold = parentModule.mod.isHold();
        String keyName = KeyBindUtil.getKeyName(parentModule.mod.getKey());
        String bindLabel = isBinding ? I18n.get(BindStage.binding) : keyName;

        NeverloseRender.textCenteredY(small, I18n.get(BindStage.bind), x + 12.0F, y, y + h, NeverloseTheme.ITEM_TEXT);

        int[] chip = chipBounds(x, y, width, small.getHeight());
        int chipX = chip[0], chipY = chip[1], chipW = chip[2], chipH = chip[3];

        // key chip (click to bind)
        int chipBg = isBinding ? NeverloseTheme.withAlpha(accent, 0x55)
                : NeverloseTheme.mix(NeverloseTheme.FIELD, NeverloseTheme.FIELD_HOVERED, 0.0F);
        NeverloseRender.chip(chipX, chipY, chipW, chipH, NeverloseRender.trim(small, bindLabel, chipW - 10.0F),
                small, chipBg, isBinding ? accent : NeverloseTheme.SHEET_BORDER,
                isBinding ? 0xFFFFFFFF : NeverloseTheme.ITEM_TEXT);

        // hold indicator chip
        int holdW = 44;
        int holdX = chipX - 6 - holdW;
        int holdBg = isHold ? NeverloseTheme.withAlpha(accent, 0x4A)
                : NeverloseTheme.withAlpha(NeverloseTheme.FIELD, 0xCC);
        NeverloseRender.chip(holdX, chipY, holdW, chipH, I18n.get(isHold ? "ON" : "OFF"),
                NeverloseTheme.tinyFont(), holdBg,
                isHold ? NeverloseTheme.withAlpha(accent, 0xAA) : NeverloseTheme.SHEET_BORDER,
                isHold ? accent : NeverloseTheme.MUTED);

        // "Hold" caption before the chip
        NeverloseRender.textRight(NeverloseTheme.tinyFont(), I18n.get("Hold"), holdX - 6.0F,
                y + (h - NeverloseTheme.tinyFont().getHeight()) / 2.0F, NeverloseTheme.CAPTION);
    }

    public void update(int mousePosX, int mousePosY) {}

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        boolean isExpanded = parentModule.panelExpand || parentModule.hideHeader;
        if (!isExpanded) return;

        UFontRenderer small = NeverloseTheme.smallFont();
        int[] chip = chipBounds(x, y, width, small.getHeight());
        int chipX = chip[0], chipY = chip[1], chipW = chip[2], chipH = chip[3];
        int holdW = 44;
        int holdX = chipX - 6 - holdW;

        boolean hoveredHold = mousePosX >= holdX && mousePosX <= holdX + holdW
                && mousePosY >= chipY && mousePosY <= chipY + chipH;
        boolean hoveredBind = neverlose()
                ? (mousePosX >= chipX && mousePosX <= chipX + chipW && mousePosY >= chipY && mousePosY <= chipY + chipH)
                : (mousePosX >= x && mousePosX < x + width && mousePosY >= y && mousePosY <= y + getHeight());

        if (isBinding) {
            if (button == 0 && hoveredBind) {
                isBinding = false;
                return;
            }
            if (button == 1) {
                parentModule.mod.setKey(0);
                isBinding = false;
                return;
            }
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
            if (keyCode == 1) {
                isBinding = false;
                return;
            }
            if (keyCode == 14 || keyCode == 211) {
                if (parentModule.mod instanceof GuiModule) parentModule.mod.setKey(54);
                else parentModule.mod.setKey(0);
            } else {
                parentModule.mod.setKey(keyCode);
            }
            isBinding = false;
        }
    }

    public void setComponentStartAt(int newOffsetY) { this.offsetY = newOffsetY; }

    public int getHeight() { return neverlose() ? NeverloseTheme.SETTING_H : 36; }

    public boolean isVisible() { return true; }
}
