package arcadium.clientvisual.ui;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.HUD;
import arcadium.clientother.property.properties.IntProperty;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;

import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.module.modules.ClientTheme;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.Arrays;

public class GuiEditHUD extends GuiScreen {
    private List<DraggableElement> elements = new ArrayList<>();
    
    // Context Menu State
    private DraggableElement activeMenuElement = null;
    private int menuX = 0, menuY = 0;
    
    public GuiEditHUD() {
        HUD hud = (HUD) Arcadium.moduleManager.getModule(HUD.class);
        if (hud == null) return;
        
        // Ensure coordinates are initialized
        ScaledResolution sr = new ScaledResolution(net.minecraft.client.Minecraft.getMinecraft());
        if (hud.goldX.getValue() == -1) hud.goldX.setValue(sr.getScaledWidth() / 2 - 50);
        if (hud.goldY.getValue() == -1) hud.goldY.setValue(sr.getScaledHeight() / 2 + 30);
        
        // Dynamic width elements
        if (hud.showRageBot.getValue()) {
            elements.add(new DraggableElement("RageBot Indicator", hud.rageBotX, hud.rageBotY, () -> hud.getRageBotWidth(), () -> 22, () -> hud.drawRageBotIndicator(true), Arrays.asList(hud.rbShowSwap, hud.rbShowSilentAim)));
        }
        
        if (hud.showGold.getValue()) {
            elements.add(new DraggableElement("Gold Indicator", hud.goldX, hud.goldY, () -> hud.getGoldWidth(true), () -> 25, () -> hud.drawGoldIndicator(true), Arrays.asList(hud.goldShowText)));
        }
        
        if (hud.showZombiesInfo.getValue()) {
            elements.add(new DraggableElement("Zombies Info", hud.zombiesInfoX, hud.zombiesInfoY, () -> 250, () -> hud.getZombiesInfoHeight(true), () -> hud.drawZombiesInfoIndicator(true), Arrays.asList(hud.ziShowRound, hud.ziShowZombiesLeft, hud.ziShowDifficulty, hud.ziShowArea)));
        }
        
        if (hud.showTargetHUD.getValue()) {
            elements.add(new DraggableElement("TargetHUD", hud.targetHUDX, hud.targetHUDY, () -> 140, () -> hud.getTargetHUDHeight(), () -> hud.drawTargetHUD(true), Arrays.asList(hud.thShowName, hud.thShowHPText, hud.thShowHPBar)));
        }
        
        if (hud.showWatermark.getValue()) {
            elements.add(new DraggableElement("Watermark", hud.watermarkX, hud.watermarkY, () -> hud.getWatermarkWidth(), () -> 18, () -> hud.drawWatermark(true), Arrays.asList(hud.wmShowLogo, hud.wmShowFPS, hud.wmShowVersion, hud.wmShowUsername, hud.wmShowRole)));
        }
        
        if (hud.showPowerUp.getValue()) {
            elements.add(new DraggableElement("Power-Up Indicator", hud.powerUpX, hud.powerUpY, () -> hud.getPowerUpWidth(true), () -> 22, () -> hud.drawPowerUpIndicator(true), Arrays.asList(hud.puShowName, hud.puShowTime)));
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
            int elWidth = el.widthSupplier.get();
            int elHeight = el.heightSupplier.get();
            net.minecraft.client.gui.Gui.drawRect(x, y, x + elWidth, y + 1, -1); // Top
            net.minecraft.client.gui.Gui.drawRect(x, y + elHeight - 1, x + elWidth, y + elHeight, -1); // Bottom
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 1, y + elHeight, -1); // Left
            net.minecraft.client.gui.Gui.drawRect(x + elWidth - 1, y, x + elWidth, y + elHeight, -1); // Right
        }
        
        // Draw Context Menu
        if (activeMenuElement != null) {
            drawContextMenu(mouseX, mouseY);
        }
    }
    
    private void drawContextMenu(int mouseX, int mouseY) {
        if (activeMenuElement == null || activeMenuElement.properties == null || activeMenuElement.properties.isEmpty()) return;
        
        arcadium.clientvisual.font.UFontRenderer font = Arcadium.fontManager.getFont(18);
        int menuWidth = 120;
        int itemHeight = 16;
        int menuHeight = activeMenuElement.properties.size() * itemHeight + 6;
        
        // Ensure menu fits on screen
        int renderX = menuX;
        int renderY = menuY;
        if (renderX + menuWidth > this.width) renderX = this.width - menuWidth;
        if (renderY + menuHeight > this.height) renderY = this.height - menuHeight;
        
        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        
        // Background
        net.minecraft.client.gui.Gui.drawRect(renderX, renderY, renderX + menuWidth, renderY + menuHeight, new Color(20, 20, 20, 240).getRGB());
        // Top accent line
        net.minecraft.client.gui.Gui.drawRect(renderX, renderY, renderX + menuWidth, renderY + 2, themeColor);
        
        int currentY = renderY + 4;
        for (BooleanProperty prop : activeMenuElement.properties) {
            boolean hovered = mouseX >= renderX && mouseX <= renderX + menuWidth && mouseY >= currentY && mouseY < currentY + itemHeight;
            if (hovered) {
                net.minecraft.client.gui.Gui.drawRect(renderX, currentY, renderX + menuWidth, currentY + itemHeight, new Color(40, 40, 40, 150).getRGB());
            }
            
            font.drawString(prop.getName().replace(activeMenuElement.name.split(" ")[0], "").trim(), renderX + 5, currentY + 4, -1);
            
            // Minimalist Toggle Switch
            int switchX = renderX + menuWidth - 25;
            int switchY = currentY + 5;
            
            // Thin track
            net.minecraft.client.gui.Gui.drawRect(switchX, switchY + 2, switchX + 20, switchY + 4, new Color(45, 45, 45).getRGB());
            if (prop.getValue()) {
                net.minecraft.client.gui.Gui.drawRect(switchX, switchY + 2, switchX + 20, switchY + 4, themeColor);
                // Knob ON
                net.minecraft.client.gui.Gui.drawRect(switchX + 16, switchY, switchX + 20, switchY + 6, themeColor);
            } else {
                // Knob OFF
                net.minecraft.client.gui.Gui.drawRect(switchX, switchY, switchX + 4, switchY + 6, new Color(150, 150, 150).getRGB());
            }
            
            currentY += itemHeight;
        }
    }
    
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (activeMenuElement != null) {
            int menuWidth = 120;
            int itemHeight = 16;
            int menuHeight = activeMenuElement.properties.size() * itemHeight + 6;
            
            int renderX = menuX;
            int renderY = menuY;
            if (renderX + menuWidth > this.width) renderX = this.width - menuWidth;
            if (renderY + menuHeight > this.height) renderY = this.height - menuHeight;
            
            if (mouseX >= renderX && mouseX <= renderX + menuWidth && mouseY >= renderY && mouseY <= renderY + menuHeight) {
                // Clicked inside menu
                if (mouseButton == 0) { // Left click to toggle
                    int currentY = renderY + 4;
                    for (BooleanProperty prop : activeMenuElement.properties) {
                        if (mouseY >= currentY && mouseY < currentY + itemHeight) {
                            prop.setValue(!prop.getValue());
                            return; // Handled
                        }
                        currentY += itemHeight;
                    }
                }
                return; // Consume click inside menu
            } else {
                // Clicked outside, close menu
                activeMenuElement = null;
                if (mouseButton == 1 || mouseButton == 0) {
                    // fallthrough to let them click other things, or just return to consume?
                    // if it's left click, it might drag something. let it fallthrough.
                }
            }
        }
        
        for (DraggableElement el : elements) {
            if (el.mouseClicked(mouseX, mouseY, mouseButton)) {
                if (mouseButton == 1) { // Right click opens menu
                    if (el.properties != null && !el.properties.isEmpty()) {
                        activeMenuElement = el;
                        menuX = mouseX;
                        menuY = mouseY;
                    }
                }
                break; // Prevent dragging/clicking multiple elements at once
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
        Supplier<Integer> widthSupplier, heightSupplier;
        Runnable renderCallback;
        List<BooleanProperty> properties;
        
        boolean dragging = false;
        int dragOffsetX, dragOffsetY;
        
        public DraggableElement(String name, IntProperty xProp, IntProperty yProp, Supplier<Integer> widthSupplier, Supplier<Integer> heightSupplier, Runnable renderCallback, List<BooleanProperty> properties) {
            this.name = name;
            this.xProp = xProp;
            this.yProp = yProp;
            this.widthSupplier = widthSupplier;
            this.heightSupplier = heightSupplier;
            this.renderCallback = renderCallback;
            this.properties = properties;
        }
        
        public void update(int mouseX, int mouseY) {
            if (dragging) {
                xProp.setValue(mouseX - dragOffsetX);
                yProp.setValue(mouseY - dragOffsetY);
            }
        }
        
        public boolean mouseClicked(int mouseX, int mouseY, int button) {
            int x = xProp.getValue();
            int y = yProp.getValue();
            int w = widthSupplier.get();
            int h = heightSupplier.get();
            if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
                if (button == 0) { // Left click
                    dragging = true;
                    dragOffsetX = mouseX - x;
                    dragOffsetY = mouseY - y;
                }
                return true; // Clicked on element, return true for both right and left click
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
