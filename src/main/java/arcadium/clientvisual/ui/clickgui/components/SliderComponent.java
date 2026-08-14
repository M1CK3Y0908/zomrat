package arcadium.clientvisual.ui.clickgui.components;

import arcadium.Arcadium;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientother.module.modules.ClientTheme;
import arcadium.clientvisual.ui.ClickGui;
import arcadium.clientvisual.ui.Component;
import arcadium.clientvisual.ui.clickgui.callback.GuiInput;
import arcadium.clientvisual.ui.clickgui.dataset.Slider;
import arcadium.clientother.util.render.RenderUtil;
import arcadium.clientother.util.text.I18n;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.atomic.AtomicInteger;
import java.awt.Color;

public class SliderComponent implements Component {
    private final Slider slider;
    private final ModuleComponent parentModule;
    private int offsetY;
    private boolean dragging = false;
    private double sliderWidth;
    private boolean isHovered = false;
    private double hoverProgress = 0.0;
    private long lastFrameTime = System.currentTimeMillis();

    public SliderComponent(Slider slider, ModuleComponent parentModule, int offsetY) {
        this.slider = slider;
        this.parentModule = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        UFontRenderer font = Arcadium.fontManager.getFont(36);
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
            hoverProgress += deltaTime / 300.0;
        } else {
            hoverProgress -= deltaTime / 300.0;
        }
        hoverProgress = Math.max(0.0, Math.min(1.0, hoverProgress));
        
        int rBg = (int)(30 + (56 - 30) * hoverProgress);
        int gBg = (int)(30 + (56 - 30) * hoverProgress);
        int bBg = (int)(30 + (56 - 30) * hoverProgress);
        
        int sliderY = y + (h - fontH) / 2;
        int sliderH = fontH;
        int sliderBgColor = new Color(rBg, gBg, bBg, 255).getRGB();
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);
        
        // Background track (thickness same as text)
        net.minecraft.client.gui.Gui.drawRect(sliderStartX, sliderY, sliderStartX + maxSliderWidth, sliderY + sliderH, sliderBgColor);
        
        // Filled track
        if (sliderWidth > 0) {
            net.minecraft.client.gui.Gui.drawRect(sliderStartX, sliderY, sliderStartX + (int)sliderWidth, sliderY + sliderH, clientColor);
        }
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return arcadium.Arcadium.fontManager.getFont(36).getHeight() * 2;
    }

    public void update(int mousePosX, int mousePosY) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (hovered && arcadium.clientother.module.Description.getPropertyDescription(parentModule.mod.getName(), slider.getName()) != null) {
            arcadium.clientvisual.ui.ClickGui.currentTooltip = arcadium.clientother.module.Description.getPropertyDescription(parentModule.mod.getName(), slider.getName());
        }

        int maxSliderWidth = (width - 20) / 2;
        int sliderStartX = x + width - 10 - maxSliderWidth;

        double d = Math.min(maxSliderWidth, Math.max(0, mousePosX - sliderStartX));
        this.sliderWidth = maxSliderWidth * (slider.getInput() - slider.getMin()) / (slider.getMax() - slider.getMin());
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
