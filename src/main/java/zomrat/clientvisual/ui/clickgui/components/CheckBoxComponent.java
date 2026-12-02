package zomrat.clientvisual.ui.clickgui.components;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientvisual.ui.Component;
import zomrat.clientvisual.ui.clickgui.style.NeverloseAnim;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
import zomrat.clientother.util.text.I18n;

import java.awt.Color;
import java.util.concurrent.atomic.AtomicInteger;

public class CheckBoxComponent implements Component {
    private final BooleanProperty property;
    private final ModuleComponent module;
    private int offsetY;
    private AnimationHolder legacyHover;

    private final NeverloseAnim nlHover = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlToggle = new NeverloseAnim(0.0F);
    private boolean isHovered = false;

    public CheckBoxComponent(BooleanProperty property, ModuleComponent parentModule, int offsetY) {
        this.property = property;
        this.module = parentModule;
        this.offsetY = offsetY;
    }

    public void draw(AtomicInteger offset) {
        if (NeverloseTheme.active()) {
            drawNeverlose();
            return;
        }
        drawClassic();
    }

    // ------------------------------------------------------------------
    // Neverlose
    // ------------------------------------------------------------------

    private void drawNeverlose() {
        int x = module.category.getX() + 10;
        int y = module.category.getY() + offsetY + 10;
        int width = module.category.getWidth() - 20;
        int h = getHeight();

        nlHover.update();
        nlHover.set(isHovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlToggle.update();
        nlToggle.set(property.getValue() ? 1.0F : 0.0F, NeverloseTheme.ANIM_TOGGLE);

        float hover = nlHover.get();
        float toggle = nlToggle.get();

        if (hover > 0.01F) {
            NeverloseRender.smoothRect(x + 2, y + 1, x + width - 2, y + h - 1,
                    NeverloseTheme.RADIUS_CHIP, NeverloseTheme.alpha(NeverloseTheme.HOVER, hover * 0.75F));
        }

        UFontRenderer font = NeverloseTheme.smallFont();
        int accent = NeverloseTheme.accent(offsetY * 5L);
        float toggleX = x + width - 10.0F - NeverloseTheme.TOGGLE_W;
        String label = NeverloseRender.trim(font, I18n.get(property.getName()), toggleX - (x + 12.0F) - 8.0F);
        NeverloseRender.textCenteredY(font, label, x + 12.0F, y, y + h,
                NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT, Math.max(hover, toggle * 0.4F)));

        NeverloseRender.toggle(toggleX, y + (h - NeverloseTheme.TOGGLE_H) / 2.0F, toggle, accent);
    }

    // ------------------------------------------------------------------
    // Classic
    // ------------------------------------------------------------------

    private void drawClassic() {
        if (legacyHover == null) legacyHover = new AnimationHolder();
        legacyHover.update(property.getValue(), isHovered);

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

        int rOff = (int) (30 + (56 - 30) * legacyHover.hoverProgress);
        Color offColor = new Color(rOff, rOff, rOff);
        Color onColor = new Color(clientColor);

        int r = (int) (offColor.getRed() + (onColor.getRed() - offColor.getRed()) * legacyHover.toggleProgress);
        int g = (int) (offColor.getGreen() + (onColor.getGreen() - offColor.getGreen()) * legacyHover.toggleProgress);
        int b = (int) (offColor.getBlue() + (onColor.getBlue() - offColor.getBlue()) * legacyHover.toggleProgress);
        net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + boxSize, boxY + boxSize, new Color(r, g, b).getRGB());
    }

    /** Keeps the original exponential hover/toggle feel for the classic style. */
    private static final class AnimationHolder {
        double hoverProgress = 0.0;
        double toggleProgress = 0.0;
        long lastFrameTime = System.currentTimeMillis();

        void update(boolean toggled, boolean hovered) {
            long now = System.currentTimeMillis();
            long delta = now - lastFrameTime;
            lastFrameTime = now;
            if (delta > 100) delta = 100;
            if (delta < 0) delta = 0;
            hoverProgress += (hovered ? delta / 300.0 : -delta / 300.0);
            hoverProgress = Math.max(0.0, Math.min(1.0, hoverProgress));
            double target = toggled ? 1.0 : 0.0;
            toggleProgress += (target - toggleProgress) * Math.min(1.0, delta / 60.0 + 0.15);
        }
    }

    public void setComponentStartAt(int newOffsetY) {
        this.offsetY = newOffsetY;
    }

    public int getHeight() {
        return NeverloseTheme.settingRowHeight();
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
        isHovered = hovered;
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
