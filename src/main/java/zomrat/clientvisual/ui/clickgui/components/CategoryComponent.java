package zomrat.clientvisual.ui.clickgui.components;

import zomrat.clientother.module.Module;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class CategoryComponent {
    public ArrayList<Component> modulesInCategory = new ArrayList<>();
    protected String categoryName;
    protected int x, y, width, height;
    protected double scroll = 0;
    protected double animScroll = 0;
    protected int totalHeight = 0;

    public CategoryComponent(String category, List<Module> modules) {
        this.categoryName = category;
        for (Module mod : modules) {
            this.modulesInCategory.add(new ModuleComponent(mod, this, 0));
        }
    }

    public void setLocation(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public String getName() {
        return categoryName;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public double getAnimScroll() { return animScroll; }

    public void update(int mouseX, int mouseY) {
        int currentY = 0;
        for (Component c : modulesInCategory) {
            c.setComponentStartAt(currentY);
            c.update(mouseX, (int)(mouseY + animScroll));
            currentY += c.getHeight() + 4;
        }
        totalHeight = currentY;
    }

    public void render(int mouseX, int mouseY) {
        int maxScroll = Math.max(0, totalHeight - height + 20);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;
        
        animScroll += (scroll - animScroll) * 0.2;

        if (zomrat.clientother.module.modules.ClientTheme.getInstance().isCompactClickGui()) {
            RenderUtil.drawRoundedRect(x, y, x + width, y + height, 9, new java.awt.Color(18, 21, 28, 220).getRGB());
        }
        
        int themeScaleSetting = zomrat.clientother.module.modules.ClientTheme.getInstance().clickGuiScale.getValue();
        float userScale = 1.0f;
        if (themeScaleSetting == 0) userScale = 0.5f;
        else if (themeScaleSetting == 1) userScale = 1.0f;
        else if (themeScaleSetting == 2) userScale = 1.5f;
        else if (themeScaleSetting == 3) userScale = 2.0f;
        
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * userScale), Minecraft.getMinecraft().displayHeight - (int) ((y + height) * userScale), (int) (width * userScale), (int) (height * userScale));
        
        GL11.glPushMatrix();
        GL11.glTranslatef(0, (float)-animScroll, 0);
        
        AtomicInteger offset = new AtomicInteger(0);
        for (Component c : modulesInCategory) {
            c.draw(offset);
        }
        
        GL11.glPopMatrix();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public void mousePressed(int mouseX, int mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            for (Component c : modulesInCategory) {
                c.mouseDown(mouseX, (int)(mouseY + animScroll), button);
            }
        }
    }

    public void mouseReleased(int mouseX, int mouseY, int button) {
        for (Component c : modulesInCategory) {
            c.mouseReleased(mouseX, (int)(mouseY + animScroll), button);
        }
    }

    public void keyTyped(char typedChar, int keyCode) {
        for (Component c : modulesInCategory) {
            c.keyTyped(typedChar, keyCode);
        }
    }

    public void onScroll(int mouseX, int mouseY, int scrollDir) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            scroll -= scrollDir * 25;
        }
    }
}
