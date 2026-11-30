package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.property.properties.BoundsProperty;
import zomrat.clientother.util.text.I18n;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.ui.ClickGui;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.callback.GuiInput;

import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.atomic.AtomicInteger;

public class BoundsComponent implements Component {
    private final BoundsProperty property;
    private final ModuleComponent parentModule;
    private int offsetY;
    private int draggingHandle = 0; // 0 = none, 1 = min, 2 = max
    private double animatedMinFill = -1.0;
    private double animatedMaxFill = -1.0;
    private boolean isHovered = false;
    private double hoverProgress = 0.0;
    private long lastFrameTime = System.currentTimeMillis();

    public BoundsComponent(BoundsProperty property, ModuleComponent parentModule, int offsetY) {
        this.property = property;
        this.parentModule = parentModule;
        this.offsetY = offsetY;
    }

    @Override
    public void draw(AtomicInteger offset) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        int h = getHeight();
        int fontH = font.getHeight();
        float textY = y + (h - fontH) / 2.0f;

        font.drawString(I18n.get(property.getName()), x + 10, textY, -1);

        int maxSliderWidth = (width - 20) / 2;
        int sliderStartX = x + width - 10 - maxSliderWidth;

        String valStr = String.format("%.1f - %.1f", property.getMin(), property.getMax());
        float valX = sliderStartX - 5 - font.getStringWidth(valStr);
        font.drawString(valStr, valX, textY, new Color(170, 170, 170).getRGB());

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

        // 1. Background track
        net.minecraft.client.gui.Gui.drawRect(sliderStartX, sliderY, sliderStartX + maxSliderWidth, sliderY + sliderH, sliderBgColor);

        // 2. Filled track with quadratic easing animation
        float totalRange = property.getMaximum() - property.getMinimum();
        double targetMinFill = 0.0;
        double targetMaxFill = 0.0;
        if (totalRange > 0) {
            float minPct = (property.getMin() - property.getMinimum()) / totalRange;
            float maxPct = (property.getMax() - property.getMinimum()) / totalRange;
            targetMinFill = maxSliderWidth * minPct;
            targetMaxFill = maxSliderWidth * maxPct;
        }

        // Animate Min Fill with Quadratic Easing
        if (animatedMinFill < 0) {
            animatedMinFill = targetMinFill;
        } else {
            double diffMin = targetMinFill - animatedMinFill;
            if (Math.abs(diffMin) > 0.05) {
                double deltaFactor = Math.max(0.1, Math.min(4.0, deltaTime / 16.6667));
                double stepMin = 1.0 - Math.pow(1.0 - 0.35, deltaFactor);
                stepMin = Math.max(0.0, Math.min(1.0, stepMin));
                animatedMinFill += diffMin * stepMin;
            } else {
                animatedMinFill = targetMinFill;
            }
        }

        // Animate Max Fill with Quadratic Easing
        if (animatedMaxFill < 0) {
            animatedMaxFill = targetMaxFill;
        } else {
            double diffMax = targetMaxFill - animatedMaxFill;
            if (Math.abs(diffMax) > 0.05) {
                double deltaFactor = Math.max(0.1, Math.min(4.0, deltaTime / 16.6667));
                double stepMax = 1.0 - Math.pow(1.0 - 0.35, deltaFactor);
                stepMax = Math.max(0.0, Math.min(1.0, stepMax));
                animatedMaxFill += diffMax * stepMax;
            } else {
                animatedMaxFill = targetMaxFill;
            }
        }

        int startFillX = sliderStartX + (int) Math.round(animatedMinFill);
        int endFillX = sliderStartX + (int) Math.round(animatedMaxFill);
        if (endFillX > startFillX) {
            net.minecraft.client.gui.Gui.drawRect(startFillX, sliderY, endFillX, sliderY + sliderH, clientColor);
        }
    }

    @Override
    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    @Override
    public int getHeight() {
        return Zomrat.fontManager.getFont(36).getHeight() * 2;
    }

    @Override
    public void update(int mousePosX, int mousePosY) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (hovered) {
            String desc = I18n.getPropertyDescription(parentModule.mod.getName(), property.getName());
            if (desc != null && !desc.isEmpty()) {
                ClickGui.currentTooltip = desc;
            }
        }

        int maxSliderWidth = (width - 20) / 2;
        int sliderStartX = x + width - 10 - maxSliderWidth;
        this.isHovered = mousePosX >= sliderStartX && mousePosX <= x + width - 10 && mousePosY >= y && mousePosY <= y + getHeight();

        if (this.draggingHandle != 0) {
            double d = Math.min(maxSliderWidth, Math.max(0, mousePosX - sliderStartX));
            float totalRange = property.getMaximum() - property.getMinimum();
            float rawValue = (float) (d / maxSliderWidth * totalRange + property.getMinimum());
            float precisionValue = (float) roundToPrecision(rawValue, 1);

            if (draggingHandle == 1) {
                property.setMin(precisionValue);
            } else if (draggingHandle == 2) {
                property.setMax(precisionValue);
            }
        }
    }

    private static double roundToPrecision(double v, int precision) {
        if (precision < 0) return 0.0D;
        BigDecimal bd = new BigDecimal(v);
        bd = bd.setScale(precision, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    @Override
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
            GuiInput.prompt(property.getName().replace("-", " "), String.format("%.1f - %.1f", property.getMin(), property.getMax()), str -> property.parseString(str), ClickGui.getInstance());
            return;
        }

        if (hoveredSlider && isExpanded && button == 0) {
            float totalRange = property.getMaximum() - property.getMinimum();
            if (totalRange > 0) {
                float minPct = (property.getMin() - property.getMinimum()) / totalRange;
                float maxPct = (property.getMax() - property.getMinimum()) / totalRange;
                int minX = sliderStartX + (int) (maxSliderWidth * minPct);
                int maxX = sliderStartX + (int) (maxSliderWidth * maxPct);

                // Determine whether user clicked closer to min handle or max handle
                double distToMin = Math.abs(mouseX - minX);
                double distToMax = Math.abs(mouseX - maxX);
                if (distToMin <= distToMax) {
                    this.draggingHandle = 1;
                } else {
                    this.draggingHandle = 2;
                }
            }
        }
    }

    @Override
    public void mouseReleased(int x, int y, int button) {
        this.draggingHandle = 0;
    }

    @Override
    public void keyTyped(char chatTyped, int keyCode) {}

    @Override
    public boolean isVisible() {
        return property.isVisible();
    }
}
