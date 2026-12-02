package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientvisual.ui.ClickGui;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.callback.GuiInput;
import zomrat.clientvisual.ui.clickgui.dataset.Slider;
import zomrat.clientvisual.ui.clickgui.style.NeverloseAnim;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
import zomrat.clientother.util.text.I18n;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.atomic.AtomicInteger;
import java.awt.Color;

public class SliderComponent implements Component {
    private final Slider slider;
    private final ModuleComponent parentModule;
    private int offsetY;
    private boolean dragging = false;
    private double animatedSliderWidth = -1.0;
    private boolean isHovered = false;
    private double hoverProgress = 0.0;
    private long lastFrameTime = System.currentTimeMillis();

    private final NeverloseAnim nlHover = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlKnob = new NeverloseAnim(0.0F);

    public SliderComponent(Slider slider, ModuleComponent parentModule, int offsetY) {
        this.slider = slider;
        this.parentModule = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        if (NeverloseTheme.active()) {
            drawNeverlose();
            return;
        }
        drawClassic();
    }

    // ------------------------------------------------------------------
    // Neverlose
    // ------------------------------------------------------------------

    private void drawNeverlose() {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        int h = getHeight();

        nlHover.update();
        nlHover.set(isHovered || dragging ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlKnob.update();
        nlKnob.set(isHovered || dragging ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        float hover = nlHover.get();
        float knob = nlKnob.get();

        if (hover > 0.01F) {
            NeverloseRender.smoothRect(x + 2, y + 1, x + width - 2, y + h - 1,
                    NeverloseTheme.RADIUS_CHIP, NeverloseTheme.alpha(NeverloseTheme.HOVER, hover * 0.6F));
        }

        UFontRenderer font = NeverloseTheme.smallFont();
        UFontRenderer tiny = NeverloseTheme.tinyFont();

        int maxSliderWidth = (width - 20) / 2;
        int sliderStartX = x + width - 10 - maxSliderWidth;
        int sliderEndX = sliderStartX + maxSliderWidth;

        String valueStr = slider.getValueString();
        NeverloseRender.textCenteredY(font, NeverloseRender.trim(font, I18n.get(slider.getName()),
                sliderStartX - (x + 12.0F) - NeverloseRender.textWidth(tiny, valueStr) - 16.0F),
                x + 12.0F, y, y + h, NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT, hover * 0.7F));
        NeverloseRender.textRight(tiny, valueStr, sliderStartX - 8.0F, y + (h - tiny.getHeight()) / 2.0F,
                NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.ITEM_TEXT, hover));

        int accent = NeverloseTheme.accent((parentModule.offsetY + offsetY) * 5L);

        // animated fill (kept from the old slider feel, quadratic follow)
        double range = slider.getMax() - slider.getMin();
        double targetWidth = range > 0 ? (maxSliderWidth * (slider.getInput() - slider.getMin()) / range) : 0.0;
        targetWidth = Math.max(0.0, Math.min((double) maxSliderWidth, targetWidth));
        long now = System.currentTimeMillis();
        long deltaTime = now - lastFrameTime;
        lastFrameTime = now;
        if (deltaTime > 100) deltaTime = 100;
        if (deltaTime < 0) deltaTime = 0;

        if (animatedSliderWidth < 0) {
            animatedSliderWidth = targetWidth;
        } else {
            double diff = targetWidth - animatedSliderWidth;
            if (Math.abs(diff) > 0.05) {
                double deltaFactor = Math.max(0.1, Math.min(4.0, deltaTime / 16.6667));
                double step = 1.0 - Math.pow(1.0 - 0.35, deltaFactor);
                animatedSliderWidth += diff * Math.max(0.0, Math.min(1.0, step));
            } else {
                animatedSliderWidth = targetWidth;
            }
        }

        float trackY = y + h / 2.0F - 2.0F;
        float trackH = 4.0F;

        // rail
        NeverloseRender.smoothRect(sliderStartX, trackY, sliderEndX, trackY + trackH, 2.0F,
                NeverloseTheme.SLIDER_TRACK);

        float fillEnd = sliderStartX + (float) animatedSliderWidth;
        if (fillEnd > sliderStartX + 0.5F) {
            // soft glow of the accent, then the fill itself
            NeverloseRender.smoothRect(sliderStartX - 1.0F, trackY - 1.5F, fillEnd + 1.0F, trackY + trackH + 1.5F,
                    2.5F, NeverloseTheme.withAlpha(accent, 0x33));
            NeverloseRender.smoothRect(sliderStartX, trackY, fillEnd, trackY + trackH, 2.0F, accent);
        }

        // knob
        float knobRadius = 3.0F + 1.0F * knob;
        NeverloseRender.circle(fillEnd, trackY + trackH / 2.0F, knobRadius, 0xFFFFFFFF);
        NeverloseRender.circle(fillEnd, trackY + trackH / 2.0F, knobRadius + 1.2F,
                NeverloseTheme.withAlpha(accent, (int) (70 + 90 * knob)));
    }

    // ------------------------------------------------------------------
    // Classic
    // ------------------------------------------------------------------

    private void drawClassic() {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        int h = getHeight();
        int fontH = font.getHeight();
        float textY = y + (h - fontH) / 2.0f;

        font.drawString(I18n.get(slider.getName()), x + 10, textY, -1);

        int maxSliderWidth = (width - 20) / 2;
        int sliderStartX = x + width - 10 - maxSliderWidth;

        String valStr = slider.getValueString();
        float valX = sliderStartX - 5 - font.getStringWidth(valStr);
        font.drawString(valStr, valX, textY, new java.awt.Color(170, 170, 170).getRGB());

        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastFrameTime;
        lastFrameTime = currentTime;
        if (deltaTime > 100) deltaTime = 100;
        if (deltaTime < 0) deltaTime = 0;

        if (isHovered) {
            hoverProgress += deltaTime / 250.0;
        } else {
            hoverProgress -= deltaTime / 250.0;
        }
        hoverProgress = Math.max(0.0, Math.min(1.0, hoverProgress));

        // Quadratic easing on hover
        double easedHover = 1.0 - (1.0 - hoverProgress) * (1.0 - hoverProgress);
        int rBg = (int) (30 + (56 - 30) * easedHover);
        int gBg = (int) (30 + (56 - 30) * easedHover);
        int bBg = (int) (30 + (56 - 30) * easedHover);

        int sliderY = y + (h - fontH) / 2;
        int sliderH = fontH;
        int sliderBgColor = new Color(rBg, gBg, bBg, 255).getRGB();
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);

        double range = slider.getMax() - slider.getMin();
        double targetWidth = range > 0 ? (maxSliderWidth * (slider.getInput() - slider.getMin()) / range) : 0.0;
        targetWidth = Math.max(0.0, Math.min((double) maxSliderWidth, targetWidth));

        if (animatedSliderWidth < 0) {
            animatedSliderWidth = targetWidth;
        } else {
            double diff = targetWidth - animatedSliderWidth;
            if (Math.abs(diff) > 0.05) {
                double deltaFactor = Math.max(0.1, Math.min(4.0, deltaTime / 16.6667));
                double step = 1.0 - Math.pow(1.0 - 0.35, deltaFactor);
                step = Math.max(0.0, Math.min(1.0, step));
                animatedSliderWidth += diff * step;
            } else {
                animatedSliderWidth = targetWidth;
            }
        }

        net.minecraft.client.gui.Gui.drawRect(sliderStartX, sliderY, sliderStartX + maxSliderWidth, sliderY + sliderH, sliderBgColor);

        if (animatedSliderWidth > 0) {
            int fillWidth = (int) Math.round(animatedSliderWidth);
            fillWidth = Math.max(0, Math.min(maxSliderWidth, fillWidth));
            if (fillWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect(sliderStartX, sliderY, sliderStartX + fillWidth, sliderY + sliderH, clientColor);
            }
        }
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return NeverloseTheme.settingRowHeight();
    }

    public void update(int mousePosX, int mousePosY) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (hovered) {
            String desc = I18n.getPropertyDescription(parentModule.mod.getName(), slider.getName());
            if (desc != null && !desc.isEmpty()) {
                ClickGui.currentTooltip = desc;
            }
        }

        int maxSliderWidth = (width - 20) / 2;
        int sliderStartX = x + width - 10 - maxSliderWidth;

        double d = Math.min(maxSliderWidth, Math.max(0, mousePosX - sliderStartX));
        this.isHovered = mousePosX >= sliderStartX && mousePosX <= x + width - 10 && mousePosY >= y && mousePosY <= y + getHeight();

        if (this.dragging) {
            if (d == 0.0D) {
                this.slider.setValue(this.slider.getMin());
            } else {
                double rawValue = d / maxSliderWidth * (this.slider.getMax() - this.slider.getMin()) + this.slider.getMin();
                double inc = this.slider.getIncrement();
                if (inc > 0) rawValue = Math.round(rawValue / inc) * inc;
                double n = roundToPrecision(rawValue, 2);
                n = Math.max(this.slider.getMin(), Math.min(this.slider.getMax(), n));
                this.slider.setValue(n);
            }
        }
    }

    private static double roundToPrecision(double v, int precision) {
        if (precision < 0) return 0.0D;
        BigDecimal bd = new BigDecimal(v);
        bd = bd.setScale(precision, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public void mouseDown(int mouseX, int mouseY, int button) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        int maxSliderWidth = (width - 20) / 2;
        int sliderStartX = x + width - 10 - maxSliderWidth;

        boolean hoveredSlider = mouseX >= sliderStartX && mouseX <= x + width - 10 && mouseY >= y && mouseY <= y + getHeight();
        boolean hoveredText = mouseX >= x + 10 && mouseX <= sliderStartX - 5 && mouseY >= y && mouseY <= y + getHeight();

        boolean isExpanded = parentModule.panelExpand || parentModule.hideHeader;

        if (hoveredText && button == 0 && isExpanded) {
            GuiInput.prompt(slider.getName().replace("-", " "), slider.getValueString(), slider::setValueString, ClickGui.getInstance());
            return;
        }

        if (hoveredSlider && isExpanded && button == 0) {
            this.dragging = true;
        }
    }

    public void mouseReleased(int x, int y, int button) {
        this.dragging = false;
    }

    public void keyTyped(char chatTyped, int keyCode) {}

    public boolean isVisible() { return slider.isVisible(); }
}
