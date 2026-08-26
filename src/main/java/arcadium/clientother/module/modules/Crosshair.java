package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.AttackEvent;
import arcadium.clientmisc.event.impl.Render2DEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.ColorProperty;
import arcadium.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

public class Crosshair extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty length = new FloatProperty("Length", 4.0F, 1.0F, 15.0F);
    public final FloatProperty thickness = new FloatProperty("Thickness", 1.5F, 0.5F, 5.0F);
    public final FloatProperty gap = new FloatProperty("Gap", 2.5F, 0.0F, 10.0F);
    public final BooleanProperty centerDot = new BooleanProperty("CenterDot", true);
    public final BooleanProperty dynamicSpread = new BooleanProperty("DynamicSpread", true);
    public final BooleanProperty hitMarker = new BooleanProperty("HitMarker", true);
    public final BooleanProperty useTheme = new BooleanProperty("UseTheme", true);
    public final ColorProperty color = new ColorProperty("Color", 0xFFFFFF);

    private long lastHitTime = 0L;

    public Crosshair() {
        super("Crosshair", false);
    }

    @EventTarget
    public void onAttack(AttackEvent event) {
        if (!isEnabled()) return;
        lastHitTime = System.currentTimeMillis();
    }

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;

        ScaledResolution sr = new ScaledResolution(mc);
        float cx = sr.getScaledWidth() / 2.0F;
        float cy = sr.getScaledHeight() / 2.0F;

        float spread = 0.0F;
        if (dynamicSpread.getValue()) {
            double speed = Math.hypot(mc.thePlayer.motionX, mc.thePlayer.motionZ);
            spread = (float) (speed * 12.0);
            if (!mc.thePlayer.onGround) spread += 2.5F;
            if (mc.thePlayer.isSprinting()) spread += 1.5F;
        }

        float len = length.getValue();
        float thick = thickness.getValue();
        float g = gap.getValue() + spread;

        int rgb = useTheme.getValue() ? ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0) : color.getValue();
        int col = 0xFF000000 | rgb;

        // Center dot
        if (centerDot.getValue()) {
            drawRect(cx - 0.75F, cy - 0.75F, cx + 0.75F, cy + 0.75F, col);
        }

        // Top
        drawRect(cx - thick / 2.0F, cy - g - len, cx + thick / 2.0F, cy - g, col);
        // Bottom
        drawRect(cx - thick / 2.0F, cy + g, cx + thick / 2.0F, cy + g + len, col);
        // Left
        drawRect(cx - g - len, cy - thick / 2.0F, cx - g, cy + thick / 2.0F, col);
        // Right
        drawRect(cx + g, cy - thick / 2.0F, cx + g + len, cy + thick / 2.0F, col);

        // HitMarker
        if (hitMarker.getValue()) {
            long elapsed = System.currentTimeMillis() - lastHitTime;
            if (elapsed < 300) {
                float alpha = 1.0F - (elapsed / 300.0F);
                int hitCol = ((int)(alpha * 255) << 24) | 0xFF3333;
                float hitSize = 5.0F;
                float hitGap = 3.0F;

                GL11.glPushMatrix();
                GL11.glEnable(GL11.GL_LINE_SMOOTH);
                GL11.glLineWidth(1.5F);
                drawHitLine(cx - hitGap - hitSize, cy - hitGap - hitSize, cx - hitGap, cy - hitGap, hitCol);
                drawHitLine(cx + hitGap, cy - hitGap, cx + hitGap + hitSize, cy - hitGap - hitSize, hitCol);
                drawHitLine(cx - hitGap - hitSize, cy + hitGap + hitSize, cx - hitGap, cy + hitGap, hitCol);
                drawHitLine(cx + hitGap, cy + hitGap, cx + hitGap + hitSize, cy + hitGap + hitSize, hitCol);
                GL11.glDisable(GL11.GL_LINE_SMOOTH);
                GL11.glPopMatrix();
            }
        }
    }

    private static void drawRect(float left, float top, float right, float bottom, int color) {
        Gui.drawRect((int) left, (int) top, (int) right, (int) bottom, color);
    }

    private static void drawHitLine(float x1, float y1, float x2, float y2, int color) {
        float a = ((color >> 24) & 255) / 255.0F;
        float r = ((color >> 16) & 255) / 255.0F;
        float g = ((color >> 8) & 255) / 255.0F;
        float b = (color & 255) / 255.0F;

        GL11.glColor4f(r, g, b, a);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x2, y2);
        GL11.glEnd();
    }
}
