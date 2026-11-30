package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.module.modules.Rage;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import zomrat.clientvisual.font.UFontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import zomrat.clientother.util.text.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RageCategoryComponent extends CategoryComponent {
    
    private int currentTabIndex = 0;
    private int tabScroll = 0;
    private double animTabScroll = 0;
    private double animTabY = 0;
    private double animTabW = 36;
    private double expandProgress = 0.0;
    private long lastFrameTime = System.currentTimeMillis();
    private double[] tabHoverProgress = new double[14];
    
    private String[] tabs = {"global", "pistol", "rifle", "shotgun", "flame", "soaker", "sniper", "rocket", "dart", "rainbow", "goldDigger", "zapper", "elder", "dbarrel"};
    private ItemStack[] tabIcons = {
        new ItemStack(Items.diamond_sword), // General
        new ItemStack(Items.wooden_hoe),    // Pistol
        new ItemStack(Items.stone_hoe),     // Rifle
        new ItemStack(Items.iron_hoe),      // Shotgun
        new ItemStack(Items.golden_hoe),    // Flame
        new ItemStack(Items.diamond_hoe),   // Soaker
        new ItemStack(Items.wooden_shovel), // Sniper
        new ItemStack(Items.stone_shovel),  // Rocket
        new ItemStack(Items.iron_shovel),   // Dart
        new ItemStack(Items.golden_shovel), // Rainbow
        new ItemStack(Items.golden_pickaxe),// GoldDigger
        new ItemStack(Items.diamond_pickaxe),// Zapper
        new ItemStack(Items.shears),        // Elder
        new ItemStack(Items.flint_and_steel)// DBarrel
    };
    
    private ModuleComponent settingsComponent;
    private Module rbMod;
    
    public RageCategoryComponent(String category, List<Module> modules) {
        super(category, modules);
        this.modulesInCategory.clear();
        
        rbMod = Zomrat.moduleManager.getModule(Rage.class);
        if (rbMod != null) {
            settingsComponent = new ModuleComponent(rbMod, this, 0);
            settingsComponent.hideHeader = true;
            rebuildSettings();
            this.modulesInCategory.add(settingsComponent);
        }
    }
    

    
    @Override
    public int getX() {
        return super.x + (int)animTabW;
    }
    
    @Override
    public int getWidth() {
        return super.width - (int)animTabW;
    }
    
    private void rebuildSettings() {
        if (settingsComponent == null) return;
        settingsComponent.settings.clear();
        
        String prefix = tabs[currentTabIndex];
        
        if (Zomrat.propertyManager.properties.containsKey(rbMod.getClass())) {
            for (Property<?> baseProperty : Zomrat.propertyManager.properties.get(rbMod.getClass())) {
                String pName = baseProperty.getName();
                
                boolean isWeaponSpecific = pName.endsWith("Range") || pName.endsWith("Smooth") || pName.endsWith("Delay") 
                        || pName.endsWith("Hitbox") || pName.endsWith("Prediction") || pName.endsWith("SwapRange");
                
                if (isWeaponSpecific) {
                    if (pName.equals("FireDelay(ms)") || pName.equals("PredictDelay(ms)") 
                            || pName.equals("SwapDelay(ms)") || pName.equals("Prediction")) {
                        isWeaponSpecific = false;
                    }
                }

                boolean shouldAdd = false;
                if (currentTabIndex == 0) {
                    if (!isWeaponSpecific || pName.startsWith("global")) {
                        shouldAdd = true;
                    }
                } else {
                    if (isWeaponSpecific && pName.toLowerCase().startsWith(prefix.toLowerCase())) {
                        shouldAdd = true;
                    }
                }

                if (shouldAdd) {
                    if (baseProperty instanceof BooleanProperty) {
                        settingsComponent.settings.add(new CheckBoxComponent((BooleanProperty) baseProperty, settingsComponent, 0));
                    } else if (baseProperty instanceof FloatProperty) {
                        settingsComponent.settings.add(new SliderComponent(new zomrat.clientvisual.ui.clickgui.dataset.impl.FloatSlider((FloatProperty) baseProperty), settingsComponent, 0));
                    } else if (baseProperty instanceof ModeProperty) {
                        settingsComponent.settings.add(new ModeComponent((ModeProperty) baseProperty, settingsComponent, 0));
                    } else if (baseProperty instanceof TextProperty) {
                        settingsComponent.settings.add(new TextComponent((TextProperty) baseProperty, settingsComponent, 0));
                    }
                }
            }
        }
        
        if (currentTabIndex == 0) {
            settingsComponent.settings.add(new BindComponent(settingsComponent, 0));
        }
    }
    
    @Override
    public void render(int mouseX, int mouseY) {
        int maxScroll = Math.max(0, totalHeight - height + 20);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;
        animScroll += (scroll - animScroll) * 0.2;
        
        int themeScaleSetting = zomrat.clientother.module.modules.ClientTheme.getInstance().clickGuiScale.getValue();
        float userScale = 1.0f;
        if (themeScaleSetting == 0) userScale = 0.5f;
        else if (themeScaleSetting == 1) userScale = 1.0f;
        else if (themeScaleSetting == 2) userScale = 1.5f;
        else if (themeScaleSetting == 3) userScale = 2.0f;
        
        UFontRenderer font = Zomrat.fontManager.getFont(36);
        
        boolean hoveredLeftPanel = mouseX >= x && mouseX <= x + Math.max(36, animTabW) && mouseY >= y && mouseY <= y + height;
        
        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastFrameTime;
        lastFrameTime = currentTime;
        if (deltaTime > 100) deltaTime = 100;
        if (deltaTime < 0) deltaTime = 0;
        
        double progressDelta = deltaTime / 300.0;
        
        if (hoveredLeftPanel) {
            expandProgress += progressDelta;
        } else {
            expandProgress -= progressDelta;
        }
        expandProgress = Math.max(0.0, Math.min(1.0, expandProgress));
        
        // Exaggerated non-linear easing (Ease In Out Quint)
        double easedProgress = expandProgress < 0.5 ? 
                               16 * Math.pow(expandProgress, 5) : 
                               1 - Math.pow(-2 * expandProgress + 2, 5) / 2;
        
        animTabW = 36 + (180 - 36) * easedProgress;
        int tabW = (int)animTabW;
        int textAlpha = (int)(255 * easedProgress);
        
        int tabH = font.getHeight() * 2;
        int totalTabsH = tabH * tabs.length + 15;
        
        int maxTabScroll = Math.max(0, totalTabsH - height);
        if (tabScroll > maxTabScroll) tabScroll = maxTabScroll;
        if (tabScroll < 0) tabScroll = 0;
        animTabScroll += (tabScroll - animTabScroll) * 0.2;
        
        ClientTheme theme = ClientTheme.getInstance();

        // --- DRAW LEFT PANEL (TABS) ---
        net.minecraft.client.gui.Gui.drawRect(x, y, x + tabW, y + height, new Color(30, 30, 30, 255).getRGB());
        
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * userScale), Minecraft.getMinecraft().displayHeight - (int) ((y + height) * userScale), (int) (tabW * userScale), (int) (height * userScale));
        
        GL11.glPushMatrix();
        GL11.glTranslatef(0, (float)-animTabScroll, 0);
        
        double targetTabY = y + currentTabIndex * tabH;
        if (animTabY == 0) animTabY = targetTabY;
        animTabY += (targetTabY - animTabY) * 0.2;
        
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        
        // Selection Indicator and Highlight
        net.minecraft.client.gui.Gui.drawRect(x, (int)animTabY, x + tabW, (int)animTabY + tabH, new Color(65, 65, 65, 255).getRGB());
        net.minecraft.client.gui.Gui.drawRect(x, (int)animTabY, x + 2, (int)animTabY + tabH, clientColor);
        
        for (int i = 0; i < tabs.length; i++) {
            String tab = tabs[i];
            String displayTab = zomrat.clientother.util.text.I18n.get(tab);
            ItemStack icon = tabIcons[i];
            
            int btnY = y + i * tabH;
            
            int adjustedMouseY = mouseY + (int)animTabScroll;
            boolean hovered = mouseX >= x && mouseX <= x + tabW && mouseY >= y && mouseY <= y + height && adjustedMouseY >= btnY && adjustedMouseY < btnY + tabH;
            
            if (hovered) {
                tabHoverProgress[i] += progressDelta;
            } else {
                tabHoverProgress[i] -= progressDelta;
            }
            tabHoverProgress[i] = Math.max(0.0, Math.min(1.0, tabHoverProgress[i]));
            
            if (i != currentTabIndex && tabHoverProgress[i] > 0) {
                int r = (int)(30 + (56 - 30) * tabHoverProgress[i]);
                int g = (int)(30 + (56 - 30) * tabHoverProgress[i]);
                int b = (int)(30 + (56 - 30) * tabHoverProgress[i]);
                net.minecraft.client.gui.Gui.drawRect(x, btnY, x + tabW, btnY + tabH, new Color(r, g, b, 255).getRGB());
            }

            int textWidth = font.getStringWidth(displayTab);
            int contentWidth = 20 + textWidth; 
            int contentX = x + 10; // Left aligned with 10px margin (centered for 36px)
            int textY = btnY + (tabH - font.getHeight()) / 2;
            
            GL11.glPushMatrix();
            RenderHelper.enableGUIStandardItemLighting();
            int iconY = textY + (font.getHeight() - 16) / 2 - 2; // Shifted up by 2px
            Minecraft.getMinecraft().getRenderItem().renderItemAndEffectIntoGUI(icon, contentX, iconY);
            RenderHelper.disableStandardItemLighting();
            GL11.glPopMatrix();
            
            if (textAlpha > 5) {
                int shift = (ClientTheme.getInstance().fontMode.getValue() == 0) ? 0 : 2;
                int baseColor = i == currentTabIndex ? 0xFFFFFF : new Color(170, 170, 170).getRGB();
                int finalColor = (baseColor & 0x00FFFFFF) | (textAlpha << 24);
                font.drawString(displayTab, contentX + 20, textY - shift, finalColor);
            }
        }
        
        GL11.glPopMatrix();
        
        // --- DRAW RIGHT PANEL (MODULES) ---
        int rightX = getX();
        int rightW = getWidth();
        
        GL11.glScissor((int) (rightX * userScale), Minecraft.getMinecraft().displayHeight - (int) ((y + height) * userScale), (int) (rightW * userScale), (int) (height * userScale));
        
        GL11.glPushMatrix();
        GL11.glTranslatef(0, (float)-animScroll, 0);
        
        AtomicInteger offset = new AtomicInteger(0);
        for (zomrat.clientvisual.ui.Component c : modulesInCategory) {
            c.draw(offset);
        }
        
        GL11.glPopMatrix();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }
    
    @Override
    public void mousePressed(int mouseX, int mouseY, int button) {
        int tabW = (int)animTabW;
        
        if (mouseX >= x && mouseX <= x + tabW && mouseY >= y && mouseY <= y + height) {
            UFontRenderer font = Zomrat.fontManager.getFont(36);
            int tabH = font.getHeight() * 2;
            
            int adjustedMouseY = mouseY + (int)animTabScroll;
            if (adjustedMouseY >= y) {
                int clickedTab = (adjustedMouseY - y) / tabH;
                
                if (clickedTab >= 0 && clickedTab < tabs.length && clickedTab != currentTabIndex) {
                    currentTabIndex = clickedTab;
                    rebuildSettings();
                    
                    int tabTop = clickedTab * tabH;
                    int tabBottom = tabTop + tabH;
                    if (tabTop < tabScroll) {
                        tabScroll = tabTop;
                    } else if (tabBottom > tabScroll + height) {
                        tabScroll = tabBottom - height;
                    }
                }
            }
            return;
        }
        
        if (mouseX > x + tabW) {
            for (zomrat.clientvisual.ui.Component c : modulesInCategory) {
                c.mouseDown(mouseX, (int)(mouseY + animScroll), button);
            }
        }
    }
    
    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        int tabW = (int)animTabW;
        if (mouseX > x + tabW) {
            for (zomrat.clientvisual.ui.Component c : modulesInCategory) {
                c.mouseReleased(mouseX, (int)(mouseY + animScroll), state);
            }
        }
    }
    
    @Override
    public void onScroll(int mouseX, int mouseY, int scrollDir) {
        int tabW = (int)animTabW;
        if (mouseX >= x && mouseX <= x + tabW) {
            tabScroll -= scrollDir * 30;
        } else {
            scroll -= scrollDir * 30;
        }
    }
    
    @Override
    public void update(int mouseX, int mouseY) {
        int currentY = 0; // Removed extra top margin
        for (zomrat.clientvisual.ui.Component c : modulesInCategory) {
            c.setComponentStartAt(currentY);
            c.update(mouseX, (int)(mouseY + animScroll));
            currentY += c.getHeight() + 4;
        }
        totalHeight = currentY + 15; // 15px bottom margin
    }
}
