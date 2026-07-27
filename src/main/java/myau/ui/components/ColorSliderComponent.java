package myau.ui.components;

import myau.Myau;
import myau.enums.ChatColors;
import myau.font.UFontRenderer;
import myau.property.properties.ColorProperty;
import myau.ui.Component;
import myau.util.RenderUtil;
import net.minecraft.client.gui.Gui;
import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class ColorSliderComponent implements Component {
    private final ModuleComponent parentModule;
    private final ColorProperty property;
    private int offsetY;
    private boolean draggingHue, draggingSat, draggingBri;
    private float hue, saturation, brightness;

    public ColorSliderComponent(ColorProperty property, ModuleComponent parentModule, int offsetY) {
        this.parentModule = parentModule;
        this.offsetY = offsetY;
        this.property = property;
        Color c = new Color(property.getValue());
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        hue = hsb[0]; saturation = hsb[1]; brightness = hsb[2];
    }

    public void draw(java.util.concurrent.atomic.AtomicInteger offset) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        UFontRenderer font = Myau.fontManager.getFont(16);
        font.drawString(property.getName().replace("-", " ") + ": " + ChatColors.formatColor(property.formatValue()), x + 10, y + 2, -1);

        if (!draggingHue && !draggingSat && !draggingBri) {
            Color color = new Color(property.getValue());
            float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
            hue = hsb[0]; saturation = hsb[1]; brightness = hsb[2];
        }

        int previewColor = Color.HSBtoRGB(hue, saturation, brightness);
        
        net.minecraft.client.gui.Gui.drawRect(x + width - 18, y, x + width - 4, y + 14, new Color(40, 40, 40).getRGB());
        net.minecraft.client.gui.Gui.drawRect(x + width - 17, y + 1, x + width - 5, y + 13, previewColor);

        int baseY = y + 16;
        int satY = baseY + 8;
        int briY = satY + 8;
        
        int barX = x + 10;
        int barWidth = width - 30;

        drawHueBar(barX, baseY, barWidth);
        drawPointer(barX, baseY, barWidth, hue);
        
        drawGradientRect(barX, satY, barX + barWidth, satY + 4, Color.WHITE.getRGB(), Color.getHSBColor(hue, 1f, 1f).getRGB());
        drawPointer(barX, satY, barWidth, saturation);
        
        drawGradientRect(barX, briY, barX + barWidth, briY + 4, Color.BLACK.getRGB(), Color.getHSBColor(hue, saturation, 1f).getRGB());
        drawPointer(barX, briY, barWidth, brightness);
    }

    private void drawHueBar(int x, int y, int width) {
        for (int i = 0; i < width; i++) {
            float h = (float) i / (float) width;
            int color = Color.HSBtoRGB(h, 1f, 1f);
            Gui.drawRect(x + i, y, x + i + 1, y + 4, color);
        }
    }

    private void drawPointer(int x, int y, int width, float value) {
        int posX = x + (int) (width * value);
        net.minecraft.client.gui.Gui.drawRect(posX - 3, y - 2, posX + 3, y + 6, new Color(255, 255, 255).getRGB());
        net.minecraft.client.gui.Gui.drawRect(posX - 2, y - 1, posX + 2, y + 5, new Color(50, 50, 50).getRGB());
    }

    public void update(int mouseX, int mouseY) {
        int barX = parentModule.category.getX() + 20;
        int barWidth = parentModule.category.getWidth() - 50;
        boolean changed = false;

        if (draggingHue) { hue = getSliderValue(mouseX, barX, barWidth); changed = true; }
        if (draggingSat) { saturation = getSliderValue(mouseX, barX, barWidth); changed = true; }
        if (draggingBri) { brightness = getSliderValue(mouseX, barX, barWidth); changed = true; }

        if (changed) {
            int signed = Color.HSBtoRGB(hue, saturation, brightness);
            property.setValue(new Color(signed).getRGB());
        }
    }

    private float getSliderValue(int mouseX, int startX, int width) {
        double d = Math.min(width, Math.max(0, mouseX - startX));
        return (float) roundToPrecision(d / width, 3);
    }

    private static double roundToPrecision(double v, int precision) {
        BigDecimal bd = new BigDecimal(v);
        bd = bd.setScale(precision, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public void mouseDown(int mouseX, int mouseY, int button) {
        boolean isExpanded = parentModule.panelExpand || parentModule.hideHeader;
        if (button != 0 || !isExpanded) return;
        int y = parentModule.category.getY() + offsetY + 10;
        int baseY = y + 16;
        if (isHovered(mouseX, mouseY, baseY)) draggingHue = true;
        else if (isHovered(mouseX, mouseY, baseY + 8)) draggingSat = true;
        else if (isHovered(mouseX, mouseY, baseY + 16)) draggingBri = true;
    }

    public void mouseReleased(int x, int y, int button) {
        draggingHue = draggingSat = draggingBri = false;
    }

    private boolean isHovered(int mx, int my, int sliderY) {
        int startX = parentModule.category.getX() + 20;
        int endX = startX + parentModule.category.getWidth() - 50;
        return mx >= startX && mx <= endX && my >= sliderY - 2 && my <= sliderY + 6;
    }

    public boolean isVisible() { return property.isVisible(); }
    public void keyTyped(char chatTyped, int keyCode) {}
    public void setComponentStartAt(int newOffsetY) { offsetY = newOffsetY; }
    public int getHeight() { return 42; }

    private void drawGradientRect(int left, int top, int right, int bottom, int startColor, int endColor) {
        float sa = (float) (startColor >> 24 & 255) / 255.0F;
        float sr = (float) (startColor >> 16 & 255) / 255.0F;
        float sg = (float) (startColor >> 8 & 255) / 255.0F;
        float sb = (float) (startColor & 255) / 255.0F;
        float ea = (float) (endColor >> 24 & 255) / 255.0F;
        float er = (float) (endColor >> 16 & 255) / 255.0F;
        float eg = (float) (endColor >> 8 & 255) / 255.0F;
        float eb = (float) (endColor & 255) / 255.0F;
        net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.WorldRenderer world = tessellator.getWorldRenderer();
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_BLEND);
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_ALPHA_TEST);
        org.lwjgl.opengl.GL11.glBlendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA);
        org.lwjgl.opengl.GL11.glShadeModel(org.lwjgl.opengl.GL11.GL_SMOOTH);
        world.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_COLOR);
        world.pos(right, top, 0).color(er, eg, eb, ea).endVertex();
        world.pos(left, top, 0).color(sr, sg, sb, sa).endVertex();
        world.pos(left, bottom, 0).color(sr, sg, sb, sa).endVertex();
        world.pos(right, bottom, 0).color(er, eg, eb, ea).endVertex();
        tessellator.draw();
        org.lwjgl.opengl.GL11.glShadeModel(org.lwjgl.opengl.GL11.GL_FLAT);
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_BLEND);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_ALPHA_TEST);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
    }
}
