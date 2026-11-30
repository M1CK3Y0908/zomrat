package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.render.Animation;
import zomrat.clientvisual.render.RenderUtil;
import zomrat.clientother.util.text.I18n;

import java.awt.Color;
import java.util.concurrent.atomic.AtomicInteger;

public class CheckBoxComponent implements Component {
    private final BooleanProperty property;
    private final ModuleComponent module;
    private int offsetY;
    private Animation toggleAnim = new Animation(0, 0, 0.2f);
    private boolean isHovered = false;
    private double hoverProgress = 0.0;
    private long lastFrameTime = System.currentTimeMillis();

    public CheckBoxComponent(BooleanProperty property, ModuleComponent parentModule, int offsetY) {
        this.property = property;
        this.module = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        toggleAnim.update();
        toggleAnim.setTarget(property.getValue() ? 1 : 0);
        
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        
        UFontRenderer font = Zomrat.fontManager.getFont(36);
        int h = getHeight();
        int fontH = font.getHeight();
        font.drawString(I18n.get(property.getName()), x + 10, y + (h - fontH) / 2.0f, -1);
        
        int width = module.category.getWidth() - 20;
        int clientColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), (module.offsetY + offsetY) * 5L);
        int boxSize = 18;
        int boxX = x + width - 10 - boxSize;
        int boxY = y + (h - boxSize) / 2;
        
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
        
        int rOff = (int)(30 + (56 - 30) * hoverProgress);
        int gOff = (int)(30 + (56 - 30) * hoverProgress);
        int bOff = (int)(30 + (56 - 30) * hoverProgress);
        
        Color offColor = new Color(rOff, gOff, bOff);
        Color onColor = new Color(clientColor);
        
        int r = (int) (offColor.getRed() + (onColor.getRed() - offColor.getRed()) * toggleAnim.getValue());
        int g = (int) (offColor.getGreen() + (onColor.getGreen() - offColor.getGreen()) * toggleAnim.getValue());
        int b = (int) (offColor.getBlue() + (onColor.getBlue() - offColor.getBlue()) * toggleAnim.getValue());
        int boxColor = new Color(r, g, b).getRGB();
        
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + boxSize, boxY + boxSize, boxColor);
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return zomrat.Zomrat.fontManager.getFont(36).getHeight() * 2;
    }

    public void update(int mousePosX, int mousePosY) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;
        boolean hovered = mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight();
        if (hovered) {
            String desc = I18n.getPropertyDescription(module.mod.getName(), property.getName());
            if (desc != null && !desc.isEmpty()) {
                zomrat.clientvisual.ui.ClickGui.currentTooltip = desc;
            }
        }
        
        int h = getHeight();
        int boxSize = 18;
        int boxX = x + width - 10 - boxSize;
        int boxY = y + (h - boxSize) / 2;
        isHovered = mousePosX >= boxX && mousePosX <= boxX + boxSize && mousePosY >= boxY && mousePosY <= boxY + boxSize;
    }

    public void mouseDown(int mousePosX, int mousePosY, int button) {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;
        if (mousePosX >= x && mousePosX <= x + width && mousePosY >= y && mousePosY <= y + getHeight() && button == 0) {
            property.setValue(!property.getValue());
        }
    }

    public void mouseReleased(int x, int y, int button) {}
    public void keyTyped(char chatTyped, int keyCode) {}
    public boolean isVisible() { return property.isVisible(); }
}
