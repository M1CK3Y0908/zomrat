package zomrat.clientvisual.ui.clickgui.components;

import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.ClickGui;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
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
    public int getHeight() { return height; }
    public double getAnimScroll() { return animScroll; }

    /** Vertical gap between two entries; the Neverlose menu spaces its cards a little wider. */
    protected int rowGap() {
        return isNeverlose() ? NeverloseTheme.MODULE_GAP : 4;
    }

    protected static boolean isNeverlose() {
        ClientTheme theme = ClientTheme.getInstance();
        return theme != null && theme.isNeverloseClickGui();
    }

    /** Effective ClickGui render scale, used for scissor rectangles. */
    protected static float renderScale() {
        ClickGui gui = ClickGui.getInstance();
        return gui == null ? 1.0F : gui.getCustomScale();
    }

    public void update(int mouseX, int mouseY) {
        if (isNeverlose()
                && !(this instanceof RageCategoryComponent)
                && !(this instanceof ThemeCategoryComponent)
                && !(this instanceof ConfigCategoryComponent)) {
            int pad = NeverloseTheme.PAD;
            int colGap = NeverloseTheme.COL_GAP;
            int colW = Math.max(120, (width - pad * 2 - colGap) / 2);
            int[] colY = new int[]{pad, pad};

            for (Component c : modulesInCategory) {
                if (c instanceof ModuleComponent) {
                    ModuleComponent mc = (ModuleComponent) c;
                    int col = colY[0] <= colY[1] ? 0 : 1;
                    mc.setNeverloseBounds(x + pad + col * (colW + colGap), colW);
                    mc.setComponentStartAt(colY[col]);
                    mc.update(mouseX, (int) (mouseY + animScroll));
                    colY[col] += mc.getHeight() + NeverloseTheme.GROUP_GAP;
                }
            }
            totalHeight = Math.max(colY[0], colY[1]) + pad;
            return;
        }

        int currentY = 0;
        for (Component c : modulesInCategory) {
            if (c instanceof ModuleComponent) {
                ((ModuleComponent) c).clearNeverloseBounds();
            }
            c.setComponentStartAt(currentY);
            c.update(mouseX, (int) (mouseY + animScroll));
            currentY += c.getHeight() + rowGap();
        }
        totalHeight = currentY;
    }

    public void render(int mouseX, int mouseY) {
        int maxScroll = Math.max(0, totalHeight - height + 20);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;

        animScroll += (scroll - animScroll) * 0.2;

        // The Neverlose content plate is painted by the ClickGui itself, so neither style draws
        // a background here any more (the old compact style did).
        // The Neverlose renderer already clips the whole content sheet in ClickGui.
        // Applying a second scaled scissor here can move the clip rectangle away from
        // the sheet on high-DPI displays and make the page appear empty.
        boolean clipHere = !isNeverlose();
        if (clipHere) {
            NeverloseRender.scissorStart(x, y, width, height, renderScale());
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, (float) -animScroll, 0.0F);

        AtomicInteger offset = new AtomicInteger(0);
        for (Component c : modulesInCategory) {
            c.draw(offset);
        }

        GL11.glPopMatrix();
        if (clipHere) {
            NeverloseRender.scissorEnd();
        }

        if (isNeverlose()) {
            drawScrollbar(maxScroll);
        }
    }

    /** Thin neverlose-style scroll indicator on the right edge of the sheet. */
    private void drawScrollbar(int maxScroll) {
        if (totalHeight <= height) return;
        float trackX = x + width - 3.0F;
        float top = y + 6.0F;
        float bottom = y + height - 6.0F;
        float ratio = height / (float) Math.max(1, totalHeight);
        float barHeight = Math.max(18.0F, (bottom - top) * ratio);
        float progress = maxScroll <= 0 ? 0.0F : (float) Math.min(1.0, Math.max(0.0, animScroll / maxScroll));
        float barY = top + (bottom - top - barHeight) * progress;

        NeverloseRender.smoothRect(trackX, top, trackX + 2.0F, bottom, 1.0F,
                NeverloseTheme.withAlpha(NeverloseTheme.SHEET_BORDER, 0x33));
        NeverloseRender.smoothRect(trackX, barY, trackX + 2.0F, barY + barHeight, 1.0F,
                NeverloseTheme.withAlpha(NeverloseTheme.accent(), 0xB4));
    }

    public void mousePressed(int mouseX, int mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            for (Component c : modulesInCategory) {
                c.mouseDown(mouseX, (int) (mouseY + animScroll), button);
            }
        }
    }

    public void mouseReleased(int mouseX, int mouseY, int button) {
        for (Component c : modulesInCategory) {
            c.mouseReleased(mouseX, (int) (mouseY + animScroll), button);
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
