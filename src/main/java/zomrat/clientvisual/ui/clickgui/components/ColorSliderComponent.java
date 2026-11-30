package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientmisc.enums.ChatColors;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.property.properties.ColorProperty;
import zomrat.clientvisual.ui.Component;
import net.minecraft.client.gui.Gui;
import java.awt.Color;

public class ColorSliderComponent implements Component {
    private final ModuleComponent parentModule;
    private final ColorProperty property;
    private int offsetY;
    private boolean dragging2D, draggingHue;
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

        UFontRenderer font = Zomrat.fontManager.getFont(36);
        font.drawString(zomrat.clientother.util.text.I18n.get(property.getName().replace("-", " ")) + ": " + ChatColors.formatColor(property.formatValue()), x + 10, y + 4, -1);

        if (!dragging2D && !draggingHue) {
            Color color = new Color(property.getValue());
            float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
            hue = hsb[0]; saturation = hsb[1]; brightness = hsb[2];
        }

        int previewColor = Color.HSBtoRGB(hue, saturation, brightness);
        
        net.minecraft.client.gui.Gui.drawRect(x + width - 36, y, x + width - 8, y + 28, new Color(40, 40, 40).getRGB());
        net.minecraft.client.gui.Gui.drawRect(x + width - 34, y + 2, x + width - 10, y + 26, previewColor);

        int pickerY = y + 32;
        int pickerHeight = 160;
        int pickerX = x + 10;
        int hueWidth = 20;
        int hueX = x + width - 10 - hueWidth;
        int hueY = pickerY;
        int hueHeight = pickerHeight;
        int pickerWidth = width - 20 - hueWidth - 10;

        // Draw 2D Color Picker (Saturation and Brightness)
        draw2DPicker(pickerX, pickerY, pickerWidth, pickerHeight, hue);

        // Draw 2D Pointer
        int pointerX = pickerX + (int) (saturation * pickerWidth);
        int pointerY = pickerY + (int) ((1f - brightness) * pickerHeight);
        
        // Draw crosshair or circle outline
        Gui.drawRect(pointerX - 2, pointerY - 2, pointerX + 2, pointerY + 2, Color.WHITE.getRGB());
        Gui.drawRect(pointerX - 1, pointerY - 1, pointerX + 1, pointerY + 1, Color.BLACK.getRGB());

        // Draw Hue Bar (Vertical)
        drawHueBar(hueX, hueY, hueWidth, hueHeight);

        // Draw Hue Pointer
        int huePointerY = hueY + (int) (hue * hueHeight);
        Gui.drawRect(hueX - 2, huePointerY - 2, hueX + hueWidth + 2, huePointerY + 2, Color.WHITE.getRGB());
        Gui.drawRect(hueX - 1, huePointerY - 1, hueX + hueWidth + 1, huePointerY + 1, Color.BLACK.getRGB());
    }

    private void draw2DPicker(int left, int top, int width, int height, float hue) {
        int right = left + width;
        int bottom = top + height;
        
        int colorTopLeft = Color.WHITE.getRGB();
        int colorTopRight = Color.getHSBColor(hue, 1f, 1f).getRGB();
        int colorBottomLeft = Color.BLACK.getRGB();
        int colorBottomRight = Color.BLACK.getRGB();

        float tl_a = (float) (colorTopLeft >> 24 & 255) / 255.0F;
        float tl_r = (float) (colorTopLeft >> 16 & 255) / 255.0F;
        float tl_g = (float) (colorTopLeft >> 8 & 255) / 255.0F;
        float tl_b = (float) (colorTopLeft & 255) / 255.0F;

        float tr_a = (float) (colorTopRight >> 24 & 255) / 255.0F;
        float tr_r = (float) (colorTopRight >> 16 & 255) / 255.0F;
        float tr_g = (float) (colorTopRight >> 8 & 255) / 255.0F;
        float tr_b = (float) (colorTopRight & 255) / 255.0F;

        float bl_a = (float) (colorBottomLeft >> 24 & 255) / 255.0F;
        float bl_r = (float) (colorBottomLeft >> 16 & 255) / 255.0F;
        float bl_g = (float) (colorBottomLeft >> 8 & 255) / 255.0F;
        float bl_b = (float) (colorBottomLeft & 255) / 255.0F;

        float br_a = (float) (colorBottomRight >> 24 & 255) / 255.0F;
        float br_r = (float) (colorBottomRight >> 16 & 255) / 255.0F;
        float br_g = (float) (colorBottomRight >> 8 & 255) / 255.0F;
        float br_b = (float) (colorBottomRight & 255) / 255.0F;

        net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.WorldRenderer world = tessellator.getWorldRenderer();
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_BLEND);
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_ALPHA_TEST);
        org.lwjgl.opengl.GL11.glBlendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA);
        org.lwjgl.opengl.GL11.glShadeModel(org.lwjgl.opengl.GL11.GL_SMOOTH);
        
        world.begin(7, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_COLOR);
        world.pos(right, top, 0).color(tr_r, tr_g, tr_b, tr_a).endVertex();
        world.pos(left, top, 0).color(tl_r, tl_g, tl_b, tl_a).endVertex();
        world.pos(left, bottom, 0).color(bl_r, bl_g, bl_b, bl_a).endVertex();
        world.pos(right, bottom, 0).color(br_r, br_g, br_b, br_a).endVertex();
        tessellator.draw();
        
        org.lwjgl.opengl.GL11.glShadeModel(org.lwjgl.opengl.GL11.GL_FLAT);
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_BLEND);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_ALPHA_TEST);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
    }

    private void drawHueBar(int x, int y, int width, int height) {
        for (int i = 0; i < height; i++) {
            float h = (float) i / (float) height;
            int color = Color.HSBtoRGB(h, 1f, 1f);
            Gui.drawRect(x, y + i, x + width, y + i + 1, color);
        }
    }

    public void update(int mouseX, int mouseY) {
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + 30;
        if (hovered) {
            String desc = zomrat.clientother.util.text.I18n.getPropertyDescription(parentModule.mod.getName(), property.getName());
            if (desc != null && !desc.isEmpty()) {
                zomrat.clientvisual.ui.ClickGui.currentTooltip = desc;
            }
        }

        int pickerY = y + 32;
        int pickerHeight = 160;
        int pickerX = x + 10;
        int hueWidth = 20;
        int hueX = x + width - 10 - hueWidth;
        int hueY = pickerY;
        int hueHeight = pickerHeight;
        int pickerWidth = width - 20 - hueWidth - 10;

        boolean changed = false;

        if (dragging2D) {
            saturation = getSliderValue(mouseX, pickerX, pickerWidth);
            brightness = 1f - getSliderValue(mouseY, pickerY, pickerHeight);
            changed = true;
        }

        if (draggingHue) {
            hue = getSliderValue(mouseY, hueY, hueHeight);
            changed = true;
        }

        if (changed) {
            int signed = Color.HSBtoRGB(hue, saturation, brightness);
            property.setValue(new Color(signed).getRGB());
        }
    }

    private float getSliderValue(int mouseCoord, int startCoord, int length) {
        double d = Math.min(length, Math.max(0, mouseCoord - startCoord));
        return (float) (d / length);
    }

    public void mouseDown(int mouseX, int mouseY, int button) {
        boolean isExpanded = parentModule.panelExpand || parentModule.hideHeader;
        if (button != 0 || !isExpanded) return;
        
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;

        int pickerY = y + 32;
        int pickerHeight = 160;
        int pickerX = x + 10;
        int hueWidth = 20;
        int hueX = x + width - 10 - hueWidth;
        int hueY = pickerY;
        int hueHeight = pickerHeight;
        int pickerWidth = width - 20 - hueWidth - 10;

        if (mouseX >= pickerX && mouseX <= pickerX + pickerWidth && mouseY >= pickerY && mouseY <= pickerY + pickerHeight) {
            dragging2D = true;
        } else if (mouseX >= hueX && mouseX <= hueX + hueWidth && mouseY >= hueY && mouseY <= hueY + hueHeight) {
            draggingHue = true;
        }
    }

    public void mouseReleased(int x, int y, int button) {
        dragging2D = draggingHue = false;
    }

    public boolean isVisible() { return property.isVisible(); }
    public void keyTyped(char chatTyped, int keyCode) {}
    public void setComponentStartAt(int newOffsetY) { offsetY = newOffsetY; }
    public int getHeight() { return 200; } // Reduced from 230 to 200
}
