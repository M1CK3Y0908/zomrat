package myau.ui;

import myau.Myau;
import myau.module.modules.HUD;
import myau.property.properties.IntProperty;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class GuiEditHUD extends GuiScreen {
    private List<DraggableElement> elements = new ArrayList<>();
    
    public GuiEditHUD() {
        HUD hud = (HUD) Myau.moduleManager.getModule(HUD.class);
        if (hud == null) return;
        
        // Ensure coordinates are initialized
        ScaledResolution sr = new ScaledResolution(net.minecraft.client.Minecraft.getMinecraft());
        if (hud.goldX.getValue() == -1) hud.goldX.setValue(sr.getScaledWidth() / 2 - 50);
        if (hud.goldY.getValue() == -1) hud.goldY.setValue(sr.getScaledHeight() / 2 + 30);
        
        // This makes it extremely easy to add future indicators
        // Just add them to this list with their dimensions and render method!
        if (hud.showRageBot.getValue()) {
            elements.add(new DraggableElement("RageBot Indicator", hud.rageBotX, hud.rageBotY, 90, 22, () -> hud.drawRageBotIndicator(true)));
        }
        
        if (hud.showGold.getValue()) {
            elements.add(new DraggableElement("Gold Indicator", hud.goldX, hud.goldY, 100, 25, () -> hud.drawGoldIndicator(true)));
        }
        
        if (hud.showZombiesInfo.getValue()) {
            elements.add(new DraggableElement("Zombies Info", hud.zombiesInfoX, hud.zombiesInfoY, 200, 85, () -> hud.drawZombiesInfoIndicator(true)));
        }
        
        if (hud.showTargetHUD.getValue()) {
            elements.add(new DraggableElement("TargetHUD", hud.targetHUDX, hud.targetHUDY, 140, 45, () -> hud.drawTargetHUD(true)));
        }
        
        if (hud.showWatermark.getValue()) {
            elements.add(new DraggableElement("Watermark", hud.watermarkX, hud.watermarkY, 150, 18, () -> hud.drawWatermark(true)));
        }
    }
    
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Draw a dark overlay so elements stand out
        drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, 100).getRGB());
        
        for (DraggableElement el : elements) {
            el.update(mouseX, mouseY);
            el.renderCallback.run();
            
            // Draw a white bounding box to indicate it is draggable
            int x = el.xProp.getValue();
            int y = el.yProp.getValue();
            net.minecraft.client.gui.Gui.drawRect(x, y, x + el.width, y + 1, -1); // Top
            net.minecraft.client.gui.Gui.drawRect(x, y + el.height - 1, x + el.width, y + el.height, -1); // Bottom
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 1, y + el.height, -1); // Left
            net.minecraft.client.gui.Gui.drawRect(x + el.width - 1, y, x + el.width, y + el.height, -1); // Right
        }
    }
    
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        for (DraggableElement el : elements) {
            if (el.mouseClicked(mouseX, mouseY, mouseButton)) {
                break; // Prevent dragging multiple elements at once if they overlap
            }
        }
    }
    
    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        for (DraggableElement el : elements) {
            el.mouseReleased(mouseX, mouseY, state);
        }
    }
    
    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
    
    private static class DraggableElement {
        String name;
        IntProperty xProp, yProp;
        int width, height;
        Runnable renderCallback;
        
        boolean dragging = false;
        int dragOffsetX, dragOffsetY;
        
        public DraggableElement(String name, IntProperty xProp, IntProperty yProp, int width, int height, Runnable renderCallback) {
            this.name = name;
            this.xProp = xProp;
            this.yProp = yProp;
            this.width = width;
            this.height = height;
            this.renderCallback = renderCallback;
        }
        
        public void update(int mouseX, int mouseY) {
            if (dragging) {
                xProp.setValue(mouseX - dragOffsetX);
                yProp.setValue(mouseY - dragOffsetY);
            }
        }
        
        public boolean mouseClicked(int mouseX, int mouseY, int button) {
            if (button == 0) { // Left click
                int x = xProp.getValue();
                int y = yProp.getValue();
                if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
                    dragging = true;
                    dragOffsetX = mouseX - x;
                    dragOffsetY = mouseY - y;
                    return true;
                }
            }
            return false;
        }
        
        public void mouseReleased(int mouseX, int mouseY, int button) {
            if (button == 0) {
                dragging = false;
            }
        }
    }
}
