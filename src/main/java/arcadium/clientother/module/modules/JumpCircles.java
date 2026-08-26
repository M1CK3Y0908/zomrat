package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class JumpCircles extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty maxRadius = new FloatProperty("MaxRadius", 2.0F, 0.5F, 5.0F);
    public final FloatProperty speed = new FloatProperty("Speed", 1.0F, 0.2F, 3.0F);
    public final FloatProperty lineWidth = new FloatProperty("LineWidth", 2.0F, 1.0F, 5.0F);

    private final List<Circle> circles = new CopyOnWriteArrayList<>();
    private boolean wasAirborne = false;

    public JumpCircles() {
        super("JumpCircles", false);
    }

    @Override
    public void onDisabled() {
        circles.clear();
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;
        if (event.getType() != EventType.PRE) return;

        if (mc.thePlayer.onGround && wasAirborne) {
            circles.add(new Circle(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ), System.currentTimeMillis()));
            wasAirborne = false;
        } else if (!mc.thePlayer.onGround) {
            wasAirborne = true;
        }

        long now = System.currentTimeMillis();
        circles.removeIf(c -> (now - c.time) > (long)(1000 * (maxRadius.getValue() / speed.getValue())));
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled() || mc.thePlayer == null || circles.isEmpty()) return;

        double renderPosX = mc.getRenderManager().viewerPosX;
        double renderPosY = mc.getRenderManager().viewerPosY;
        double renderPosZ = mc.getRenderManager().viewerPosZ;

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        GL11.glLineWidth(lineWidth.getValue());

        long now = System.currentTimeMillis();
        float maxR = maxRadius.getValue();
        float dur = 1000.0F * (maxR / speed.getValue());

        ClientTheme theme = ClientTheme.getInstance();

        for (Circle c : circles) {
            float elapsed = (float)(now - c.time);
            float progress = MathHelper.clamp_float(elapsed / dur, 0.0F, 1.0F);
            float currentRadius = maxR * progress;
            float alpha = (1.0F - progress);

            double x = c.pos.xCoord - renderPosX;
            double y = c.pos.yCoord - renderPosY + 0.02;
            double z = c.pos.zCoord - renderPosZ;

            GL11.glBegin(GL11.GL_LINE_STRIP);
            for (int i = 0; i <= 360; i += 5) {
                double rad = Math.toRadians(i);
                double px = x + Math.sin(rad) * currentRadius;
                double pz = z + Math.cos(rad) * currentRadius;

                int col = theme.getColor(now, (long)(i * 2.0));
                float r = (col >> 16 & 255) / 255.0F;
                float g = (col >> 8 & 255) / 255.0F;
                float b = (col & 255) / 255.0F;

                GL11.glColor4f(r, g, b, alpha);
                GL11.glVertex3d(px, y, pz);
            }
            GL11.glEnd();
        }

        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glPopMatrix();
    }

    private static class Circle {
        final Vec3 pos;
        final long time;

        Circle(Vec3 pos, long time) {
            this.pos = pos;
            this.time = time;
        }
    }
}
