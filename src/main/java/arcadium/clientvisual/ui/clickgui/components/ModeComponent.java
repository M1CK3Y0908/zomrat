package arcadium.clientvisual.ui.clickgui.components;

import arcadium.Arcadium;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientother.property.properties.ModeProperty;
import arcadium.clientvisual.ui.Component;
import arcadium.clientother.util.text.I18n;
import arcadium.clientother.util.render.Animation;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import java.util.concurrent.atomic.AtomicInteger;

public class ModeComponent implements Component {
    private final ModeProperty property;
    private final ModuleComponent parentModule;
    private int offsetY;
    private boolean expanded = false;
    private boolean isHovered = false;
    private int hoveredIndex = -1;
    
    private Animation dropAnim = new Animation(0, 0, 0.2f);
    private int lastMouseX = -1;
    private int lastMouseY = -1;

    public ModeComponent(ModeProperty desc, ModuleComponent parentModule, int offsetY) {
        this.property = desc;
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
        String currentMode = property.getModeString().replace("_", " ");
        currentMode = currentMode.substring(0, 1).toUpperCase() + currentMode.substring(1).toLowerCase();
        
        font.drawString(I18n.get(property.getName()), x + 10, y + (h - fontH) / 2.0f, -1);
        
        String displayMode = I18n.get(currentMode);
        
        int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), (parentModule.offsetY + offsetY) * 5L);
        
        int boxHeight = 24;
        int boxY = y + (h - boxHeight) / 2;
        int boxX = x + width - 120; // Slightly wider to fit text
        
        // Header background (using lighter color as requested)
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY, x + width - 10, boxY + boxHeight, isHovered ? new java.awt.Color(56, 56, 56, 255).getRGB() : new java.awt.Color(45, 45, 45, 255).getRGB());
        
        // Indicator on the top
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY - 2, x + width - 10, boxY, themeColor);
        
        float textWidth = font.getStringWidth(displayMode);
        float textX = boxX + (x + width - 10 - boxX) / 2.0f - textWidth / 2.0f;
        font.drawString(displayMode, textX, boxY + (boxHeight - font.getHeight()) / 2.0f, -1);

        dropAnim.update();
        dropAnim.setTarget(expanded ? 1 : 0);
        float animVal = dropAnim.getValue();

        if (animVal > 0.01f) {
            final int dropY = boxY + boxHeight;
            final String[] modes = property.getModes();
            final int totalDropHeight = (modes.length - 1) * boxHeight;
            final int currentDropHeight = (int)(totalDropHeight * animVal);

            arcadium.clientvisual.ui.ClickGui.overlayRenderHandler = () -> {
                double scrollOffset = parentModule.category.getAnimScroll();
                ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
                float customScale = arcadium.clientvisual.ui.ClickGui.getInstance().getCustomScale();
                double scale = sr.getScaleFactor() * customScale;

                GL11.glEnable(GL11.GL_SCISSOR_TEST);
                // Scissor box for sliding animation
                GL11.glScissor((int)(boxX * scale), 
                               Minecraft.getMinecraft().displayHeight - (int)((dropY - scrollOffset + currentDropHeight) * scale), 
                               (int)((width - 110) * scale), 
                               (int)(currentDropHeight * scale));

                GL11.glPushMatrix();
                GL11.glTranslatef(0, (float)-scrollOffset, 0);

                int currentY = dropY;
                
                hoveredIndex = -1;
                for (int i = 0; i < modes.length; i++) {
                    boolean isCurrent = modes[i].equalsIgnoreCase(property.getModeString());
                    if (isCurrent) continue;
                    
                    String m = modes[i].replace("_", " ");
                    m = m.substring(0, 1).toUpperCase() + m.substring(1).toLowerCase();
                    String displayM = I18n.get(m);
                    
                    boolean itemHovered = lastMouseX >= boxX && lastMouseX <= x + width - 10 && lastMouseY >= currentY && lastMouseY < currentY + boxHeight;
                    if (itemHovered && expanded) hoveredIndex = i;
                    
                    int itemBgColor = (itemHovered) ? new java.awt.Color(56, 56, 56, 255).getRGB() : new java.awt.Color(45, 45, 45, 255).getRGB();
                    
                    net.minecraft.client.gui.Gui.drawRect(boxX, currentY, x + width - 10, currentY + boxHeight, itemBgColor);
                    
                    float mWidth = font.getStringWidth(displayM);
                    float mX = boxX + (x + width - 10 - boxX) / 2.0f - mWidth / 2.0f;
                    font.drawString(displayM, mX, currentY + (boxHeight - font.getHeight()) / 2.0f, new java.awt.Color(170, 170, 170).getRGB());
                    
                    currentY += boxHeight;
                }
                
                GL11.glPopMatrix();
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
            };
        }
    }

    public void update(int mousePosX, int mousePosY) {
        lastMouseX = mousePosX;
        lastMouseY = mousePosY;
        
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + 36;
        if (hovered && property.getDescription() != null) {
            arcadium.clientvisual.ui.ClickGui.currentTooltip = property.getDescription();
        }
        
        int h = getHeight();
        int boxHeight = 24;
        int boxY = y + (h - boxHeight) / 2;
        int boxX = x + width - 120;
        isHovered = mousePosX >= boxX && mousePosX <= x + width - 10 && mousePosY >= boxY && mousePosY <= boxY + boxHeight;
    }

    public void setComponentStartAt(int newOffsetY) { this.offsetY = newOffsetY; }
    public int getHeight() { 
        return arcadium.Arcadium.fontManager.getFont(36).getHeight() * 2; 
    }

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        if (button != 0) return;
        
        int h = getHeight();
        int x = parentModule.category.getX() + 10;
        int y = parentModule.category.getY() + offsetY + 10;
        int width = parentModule.category.getWidth() - 20;
        int boxHeight = 24;
        int boxY = y + (h - boxHeight) / 2;
        int boxX = x + width - 120;
        
        // Click on the header
        if (mousePosX >= boxX && mousePosX <= x + width - 10 && mousePosY >= boxY && mousePosY <= boxY + boxHeight) {
            expanded = !expanded;
            if (expanded) {
                // Register global click handler
                arcadium.clientvisual.ui.ClickGui.overlayClickHandler = () -> {
                    if (!expanded) {
                        arcadium.clientvisual.ui.ClickGui.overlayClickHandler = null;
                        return false;
                    }
                    
                    int dropY = boxY + boxHeight;
                    int totalDropHeight = (property.getModes().length - 1) * boxHeight;
                    
                    // Did we click inside the expanded dropdown?
                    if (lastMouseX >= boxX && lastMouseX <= x + width - 10 && lastMouseY >= dropY && lastMouseY <= dropY + totalDropHeight) {
                        int clickedVisualIndex = (lastMouseY - dropY) / boxHeight;
                        
                        int actualIndex = -1;
                        int visualCount = 0;
                        for (int i = 0; i < property.getModes().length; i++) {
                            if (property.getModes()[i].equalsIgnoreCase(property.getModeString())) continue;
                            if (visualCount == clickedVisualIndex) {
                                actualIndex = i;
                                break;
                            }
                            visualCount++;
                        }
                        
                        if (actualIndex != -1) {
                            property.setValue(actualIndex);
                        }
                        expanded = false;
                        arcadium.clientvisual.ui.ClickGui.overlayClickHandler = null;
                        return true; // intercept
                    }
                    
                    // Did we click the header again? (Handled by normal mouseDown, so we ignore it here)
                    if (lastMouseX >= boxX && lastMouseX <= x + width - 10 && lastMouseY >= boxY && lastMouseY <= boxY + boxHeight) {
                        return false;
                    }
                    
                    // Clicked elsewhere - close it and intercept
                    expanded = false;
                    arcadium.clientvisual.ui.ClickGui.overlayClickHandler = null;
                    return true;
                };
            } else {
                arcadium.clientvisual.ui.ClickGui.overlayClickHandler = null;
            }
            return;
        }
    }

    public void mouseReleased(int x, int y, int button) {}
    public void keyTyped(char chatTyped, int keyCode) {}
    public boolean isVisible() { return property.isVisible(); }
}
