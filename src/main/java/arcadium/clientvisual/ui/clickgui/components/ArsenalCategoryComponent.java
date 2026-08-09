package arcadium.clientvisual.ui.clickgui.components;

import arcadium.Arcadium;
import arcadium.clientother.module.Module;
import arcadium.clientother.module.modules.RageBot;
import arcadium.clientother.property.Property;
import arcadium.clientother.property.properties.*;
import arcadium.clientvisual.ui.clickgui.dataset.impl.*;
import arcadium.clientother.util.render.RenderUtil;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientother.module.modules.ClientTheme;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.Minecraft;

import java.awt.Color;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ArsenalCategoryComponent extends CategoryComponent {
    private String[] tabs = {"Default", "Pistol", "Rifle", "Shotgun", "Flame", "Rainbow", "Electric", "DBarrel", "Miner", "Sniper"};
    private int currentTabIndex = 0;
    private ModuleComponent settingsComponent;
    private Module rbMod;
    
    private double animTabX = 0;
    private double tabScroll = 0;
    private double animTabScroll = 0;

    public ArsenalCategoryComponent(String category, List<Module> modules) {
        super(category, modules);
        this.modulesInCategory.clear();

        rbMod = Arcadium.moduleManager.getModule(RageBot.class);
        if (rbMod != null) {
            settingsComponent = new ModuleComponent(rbMod, this, 40);
            settingsComponent.hideHeader = true;
            this.modulesInCategory.add(settingsComponent);
            rebuildSettings();
        }
    }

    private void rebuildSettings() {
        if (settingsComponent == null) return;
        settingsComponent.settings.clear();
        String prefix = tabs[currentTabIndex];

        for (Property<?> baseProperty : Arcadium.propertyManager.properties.get(rbMod.getClass())) {
            String pName = baseProperty.getName();
            
            if (pName.startsWith(prefix) && (pName.endsWith("Range") || pName.endsWith("Smooth") || pName.endsWith("Delay") 
                    || pName.endsWith("AimPos") || pName.endsWith("Predict") || pName.endsWith("SwapRange"))) {
                
                if (pName.equals("FireDelay(ms)") || pName.equals("PredictDelay(ms)") 
                        || pName.equals("SwapDelay(ms)") || pName.equals("Prediction")) {
                    continue;
                }

                if (baseProperty instanceof BooleanProperty) {
                    settingsComponent.settings.add(new CheckBoxComponent((BooleanProperty) baseProperty, settingsComponent, 0));
                } else if (baseProperty instanceof FloatProperty) {
                    settingsComponent.settings.add(new SliderComponent(new FloatSlider((FloatProperty) baseProperty), settingsComponent, 0));
                } else if (baseProperty instanceof IntProperty) {
                    settingsComponent.settings.add(new SliderComponent(new IntSlider((IntProperty) baseProperty), settingsComponent, 0));
                } else if (baseProperty instanceof PercentProperty) {
                    settingsComponent.settings.add(new SliderComponent(new PercentageSlider((PercentProperty) baseProperty), settingsComponent, 0));
                } else if (baseProperty instanceof ModeProperty) {
                    settingsComponent.settings.add(new ModeComponent((ModeProperty) baseProperty, settingsComponent, 0));
                }
            }
        }
    }
    
    @Override
    public void render(int mouseX, int mouseY) {
        int maxScroll = Math.max(0, totalHeight - height + 20);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;
        
        animScroll += (scroll - animScroll) * 0.2;
        
        ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
        double scale = sr.getScaleFactor();
        
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * scale), (int) ((sr.getScaledHeight() - (y + height)) * scale), (int) (width * scale), (int) (height * scale));
        
        GL11.glPushMatrix();
        GL11.glTranslatef(0, (float)-animScroll, 0);

        // Draw tabs
        UFontRenderer font = Arcadium.fontManager.getFont(18);
        int tabX = x + 10;
        int tabY = y + 10;
        int tabW = width - 20;
        int tabH = 30;
        
        int singleTabWidth = 70;
        int totalTabsW = singleTabWidth * tabs.length;
        int maxTabScroll = Math.max(0, totalTabsW - tabW);
        if (tabScroll > maxTabScroll) tabScroll = maxTabScroll;
        if (tabScroll < 0) tabScroll = 0;
        animTabScroll += (tabScroll - animTabScroll) * 0.2;
        
        net.minecraft.client.gui.Gui.drawRect(tabX, tabY, tabX + tabW, tabY + tabH, new Color(30, 30, 30, 255).getRGB());
        
        // Setup inner scissor for tabs to prevent overflow
        GL11.glScissor((int) (tabX * scale), (int) ((sr.getScaledHeight() - (tabY + tabH - (int)animScroll)) * scale), (int) (tabW * scale), (int) (tabH * scale));
        
        GL11.glPushMatrix();
        GL11.glTranslatef((float)-animTabScroll, 0, 0);
        
        double targetTabX = tabX + currentTabIndex * singleTabWidth;
        if (animTabX == 0) animTabX = targetTabX;
        animTabX += (targetTabX - animTabX) * 0.2;
        
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        net.minecraft.client.gui.Gui.drawRect((int)animTabX, tabY + tabH - 2, (int)animTabX + singleTabWidth, tabY + tabH, clientColor);
        
        for (int i = 0; i < tabs.length; i++) {
            String tab = tabs[i];
            int textWidth = font.getStringWidth(tab);
            int textX = tabX + i * singleTabWidth + (singleTabWidth - textWidth) / 2;
            int textY = tabY + 8;
            font.drawString(tab, textX, textY, i == currentTabIndex ? -1 : new Color(170, 170, 170).getRGB());
        }
        
        GL11.glPopMatrix();
        
        // Restore scissor for the main area
        GL11.glScissor((int) (x * scale), (int) ((sr.getScaledHeight() - (y + height)) * scale), (int) (width * scale), (int) (height * scale));

        AtomicInteger offset = new AtomicInteger(0);
        for (arcadium.clientvisual.ui.Component c : modulesInCategory) {
            c.draw(offset);
        }
        
        GL11.glPopMatrix();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }
    
    @Override
    public void mousePressed(int mouseX, int mouseY, int button) {
        int tabX = x + 10;
        int tabY = y + 10 - (int)animScroll;
        int tabW = width - 20;
        int tabH = 30;
        int singleTabWidth = 70;
        
        if (mouseX >= tabX && mouseX <= tabX + tabW && mouseY >= tabY && mouseY <= tabY + tabH) {
            int adjustedMouseX = mouseX + (int)animTabScroll;
            int clickedTab = (adjustedMouseX - tabX) / singleTabWidth;
            if (clickedTab >= 0 && clickedTab < tabs.length && clickedTab != currentTabIndex) {
                currentTabIndex = clickedTab;
                rebuildSettings();
                
                // Auto scroll to bring clicked tab into view
                int tabLeft = clickedTab * singleTabWidth;
                int tabRight = tabLeft + singleTabWidth;
                if (tabLeft < tabScroll) {
                    tabScroll = tabLeft;
                } else if (tabRight > tabScroll + tabW) {
                    tabScroll = tabRight - tabW;
                }
            }
            return;
        }
        
        super.mousePressed(mouseX, mouseY, button);
    }
    
    @Override
    public void onScroll(int mouseX, int mouseY, int scrollDir) {
        int tabX = x + 10;
        int tabY = y + 10 - (int)animScroll;
        int tabW = width - 20;
        int tabH = 30;
        if (mouseX >= tabX && mouseX <= tabX + tabW && mouseY >= tabY && mouseY <= tabY + tabH) {
            tabScroll -= scrollDir * 40;
        } else {
            super.onScroll(mouseX, mouseY, scrollDir);
        }
    }
    
    @Override
    public void update(int mouseX, int mouseY) {
        int currentY = 45; // Offset for tabs
        for (arcadium.clientvisual.ui.Component c : modulesInCategory) {
            c.setComponentStartAt(currentY);
            c.update(mouseX, (int)(mouseY + animScroll));
            currentY += c.getHeight() + 4;
        }
        totalHeight = currentY;
    }
}
