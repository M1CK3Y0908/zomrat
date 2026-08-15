package arcadium.clientvisual.ui;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.HUD;
import arcadium.clientother.property.properties.IntProperty;
import arcadium.clientother.util.text.I18n;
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
        if (hud.threatIndicatorX.getValue() == -1) hud.threatIndicatorX.setValue(sr.getScaledWidth() / 2 - hud.getThreatIndicatorWidth(true) / 2);
        if (hud.threatIndicatorY.getValue() == -1) hud.threatIndicatorY.setValue(20);
        if (hud.luckyChestX.getValue() == -1) hud.luckyChestX.setValue(sr.getScaledWidth() - hud.getLuckyChestWidth(true) - 10);
        if (hud.luckyChestY.getValue() == -1) hud.luckyChestY.setValue(50);
        if (hud.reviveBeaconX.getValue() == -1) hud.reviveBeaconX.setValue(sr.getScaledWidth() / 2 - hud.getReviveBeaconWidth(true) / 2);
        if (hud.reviveBeaconY.getValue() == -1) hud.reviveBeaconY.setValue(sr.getScaledHeight() / 2 + 65);
        if (hud.escapeHazardX.getValue() == -1) hud.escapeHazardX.setValue(sr.getScaledWidth() / 2 - hud.getEscapeHazardWidth(true) / 2);
        if (hud.escapeHazardY.getValue() == -1) hud.escapeHazardY.setValue(72);
        
        // Dynamic width elements
        if (hud.showRage.getValue()) {
            elements.add(new DraggableElement("Rage Indicator", hud.rageX, hud.rageY, () -> hud.getRageWidth(), () -> 24, () -> hud.drawRageIndicator(true), Arrays.asList(hud.rbShowSwap, hud.rbShowSilentAim)));
        }
        
        if (hud.showGold.getValue()) {
            elements.add(new DraggableElement("Gold Indicator", hud.goldX, hud.goldY, () -> hud.getGoldWidth(true), () -> 24, () -> hud.drawGoldIndicator(true), Arrays.asList(hud.goldShowText)));
        }
        
        if (hud.showZombiesInfo.getValue()) {
            elements.add(new DraggableElement("Zombies Info", hud.zombiesInfoX, hud.zombiesInfoY, () -> 250, () -> hud.getZombiesInfoHeight(true), () -> hud.drawZombiesInfoIndicator(true), Arrays.asList(hud.ziShowRound, hud.ziShowZombiesLeft, hud.ziShowDifficulty, hud.ziShowArea)));
        }
        
        if (hud.showTargetHUD.getValue()) {
            elements.add(new DraggableElement("TargetHUD", hud.targetHUDX, hud.targetHUDY, () -> 140, () -> hud.getTargetHUDHeight(), () -> hud.drawTargetHUD(true), Arrays.asList(hud.thShowName, hud.thShowHPText, hud.thShowHPBar)));
        }
        
        if (hud.showWatermark.getValue()) {
            elements.add(new DraggableElement("Watermark", hud.watermarkX, hud.watermarkY, () -> hud.getWatermarkWidth(), () -> 20, () -> hud.drawWatermark(true), Arrays.asList(hud.wmShowLogo, hud.wmShowFPS, hud.wmShowVersion, hud.wmShowUsername, hud.wmShowRole)));
        }
        
        if (hud.showPowerUp.getValue()) {
            elements.add(new DraggableElement("Power-Up Indicator", hud.powerUpX, hud.powerUpY, () -> hud.getPowerUpWidth(true), () -> 24, () -> hud.drawPowerUpIndicator(true), Arrays.asList(hud.puShowName, hud.puShowTime)));
        }

        if (hud.showThreatIndicator.getValue()) {
            elements.add(new DraggableElement("Threat Indicator", hud.threatIndicatorX, hud.threatIndicatorY, () -> hud.getThreatIndicatorWidth(true), () -> hud.getThreatIndicatorHeight(), () -> hud.drawThreatIndicator(true), Arrays.asList(hud.tiShowName, hud.tiShowThreatLevel, hud.tiShowDistance, hud.tiShowDirection, hud.tiShowHPText, hud.tiShowHPBar)));
        }

        if (hud.showLuckyChest.getValue()) {
            elements.add(new DraggableElement("Lucky Chest Indicator", hud.luckyChestX, hud.luckyChestY, () -> hud.getLuckyChestWidth(true), () -> 24, () -> hud.drawLuckyChestIndicator(true), Arrays.asList(hud.lcShowRoom, hud.lcShowDistance, hud.lcShowDirection)));
        }

        if (hud.showReviveBeacon.getValue()) {
            elements.add(new DraggableElement("Revive Beacon Indicator", hud.reviveBeaconX, hud.reviveBeaconY, () -> hud.getReviveBeaconWidth(true), () -> 24, () -> hud.drawReviveBeaconIndicator(true), Arrays.asList(hud.reviveShowName, hud.reviveShowDistance, hud.reviveShowDirection, hud.reviveShowTimer)));
        }

        if (hud.showEscapeHazard.getValue()) {
            elements.add(new DraggableElement("Escape & Hazard Indicator", hud.escapeHazardX, hud.escapeHazardY, () -> hud.getEscapeHazardWidth(true), () -> 24, () -> hud.drawEscapeHazardIndicator(true), Arrays.asList(hud.ehShowEscapeTimer, hud.ehShowHazardAlert)));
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
        int menuWidth = 130;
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
            
            String label = I18n.get(prop.getName());
            if (label == null || label.equals(prop.getName())) {
                label = prop.getName().replace(activeMenuElement.name.split(" ")[0], "").trim();
            }
            font.drawString(label, renderX + 5, currentY + 4, -1);
            
            // Minimalist Toggle Switch
            int switchX = renderX + menuWidth - 25;
            int switchY = currentY + 5;
            
            // Thin track
            net.minecraft.client.gui.Gui.drawRect(switchX, switchY + 2, switchX + 20, switchY + 4, new Color(30, 30, 30).getRGB());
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
            int menuWidth = 130;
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
    
    public static class DraggableElement {
        public String name;
        public IntProperty xProp;
        public IntProperty yProp;
        public Supplier<Integer> widthSupplier;
        public Supplier<Integer> heightSupplier;
        public Runnable renderCallback;
        public List<BooleanProperty> properties;
        
        private boolean isDragging = false;
        private int dragOffsetX = 0;
        private int dragOffsetY = 0;
        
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
            if (isDragging) {
                xProp.setValue(mouseX - dragOffsetX);
                yProp.setValue(mouseY - dragOffsetY);
            }
        }
        
        public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
            int x = xProp.getValue();
            int y = yProp.getValue();
            int width = widthSupplier.get();
            int height = heightSupplier.get();
            
            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
                if (mouseButton == 0) {
                    isDragging = true;
                    dragOffsetX = mouseX - x;
                    dragOffsetY = mouseY - y;
                    return true;
                } else if (mouseButton == 1) {
                    return true; // Context menu
                }
            }
            return false;
        }
        
        public void mouseReleased(int mouseX, int mouseY, int state) {
            if (state == 0) {
                isDragging = false;
            }
        }
    }
}
