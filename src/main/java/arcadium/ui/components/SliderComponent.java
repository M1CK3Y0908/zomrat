package arcadium.ui.components;

import arcadium.Arcadium;
import arcadium.font.UFontRenderer;
import arcadium.module.modules.ClientTheme;
import arcadium.ui.ClickGui;
import arcadium.ui.Component;
import arcadium.ui.callback.GuiInput;
import arcadium.ui.dataset.Slider;
import arcadium.util.RenderUtil;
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

    public SliderComponent(Slider slider, ModuleComponent parentModule, int offsetY) {
        this.slider = slider;
        this.parentModule = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        UFontRenderer font = Arcadium.fontManager.getFont(16);
        font.drawString(slider.getName(), x + 10, y + 2, -1);
        String valStr = slider.getValueColorString();
        font.drawString(valStr, x + width - 10 - font.getStringWidth(valStr), y + 2, -1);

        int sliderY = y + 15;
        int sliderBgColor = new Color(30, 30, 30, 200).getRGB();
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);
        
        // Background track (thicker)
        net.minecraft.client.gui.Gui.drawRect(x + 10, sliderY, x + width - 10, sliderY + 5, sliderBgColor);
        
        // Filled track
        if (sliderWidth > 0) {
            net.minecraft.client.gui.Gui.drawRect(x + 10, sliderY, x + 10 + (int)sliderWidth, sliderY + 5, clientColor);
        }
        
        // Modern handle (small square)
        int handleX = x + 10 + (int)sliderWidth;
        net.minecraft.client.gui.Gui.drawRect(handleX - 3, sliderY - 2, handleX + 3, sliderY + 7, new Color(20, 20, 20).getRGB()); // Shadow/Outline
        net.minecraft.client.gui.Gui.drawRect(handleX - 2, sliderY - 1, handleX + 2, sliderY + 6, clientColor); // Inner handle
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return 22;
    }

    public void update(int mousePosX, int mousePosY) {
        int x = parentModule.category.getX() + 10;
        int width = parentModule.category.getWidth() - 20;
        int maxSliderWidth = width - 20;

        double d = Math.min(maxSliderWidth, Math.max(0, mousePosX - (x + 10)));
        this.sliderWidth = maxSliderWidth * (slider.getInput() - slider.getMin()) / (slider.getMax() - slider.getMin());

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

        boolean hoveredSlider = mouseX >= x + 10 && mouseX <= x + width - 10 && mouseY >= y + 10 && mouseY <= y + 22;
        boolean hoveredText = mouseX >= x + 10 && mouseX <= x + width - 10 && mouseY >= y && mouseY <= y + 10;
        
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
