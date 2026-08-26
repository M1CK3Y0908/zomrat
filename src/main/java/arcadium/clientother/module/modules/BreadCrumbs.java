package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BreadCrumbs extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty fadeTime = new FloatProperty("FadeTime", 2.0F, 0.5F, 10.0F);
    public final FloatProperty lineWidth = new FloatProperty("Thickness", 2.0F, 1.0F, 5.0F);

    private final List<BreadCrumbPoint> crumbs = new CopyOnWriteArrayList<>();

    public BreadCrumbs() {
        super("BreadCrumbs", false);
    }

    @Override
    public void onEnabled() {
        crumbs.clear();
    }

    @Override
    public void onDisabled() {
        crumbs.clear();
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;
        if (event.getType() != EventType.PRE) return;

        double distSq = mc.thePlayer.getDistanceSq(mc.thePlayer.lastTickPosX, mc.thePlayer.lastTickPosY, mc.thePlayer.lastTickPosZ);
        if (distSq > 0.001) {
            crumbs.add(new BreadCrumbPoint(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + 0.1, mc.thePlayer.posZ), System.currentTimeMillis()));
        }

        long now = System.currentTimeMillis();
        long maxLife = (long)(fadeTime.getValue() * 1000.0F);
        crumbs.removeIf(p -> (now - p.time) > maxLife);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled() || mc.thePlayer == null || crumbs.size() < 2) return;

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
        long maxLife = (long)(fadeTime.getValue() * 1000.0F);
        ClientTheme theme = ClientTheme.getInstance();

        GL11.glBegin(GL11.GL_LINE_STRIP);
        for (int i = 0; i < crumbs.size(); i++) {
            BreadCrumbPoint p = crumbs.get(i);
            float age = (float)(now - p.time);
            float alpha = Math.max(0.0F, Math.min(1.0F, 1.0F - (age / (float) maxLife)));

            double x = p.pos.xCoord - renderPosX;
            double y = p.pos.yCoord - renderPosY;
            double z = p.pos.zCoord - renderPosZ;

            int col = theme.getColor(now, (long)(i * 15L));
            float r = (col >> 16 & 255) / 255.0F;
            float g = (col >> 8 & 255) / 255.0F;
            float b = (col & 255) / 255.0F;

            GL11.glColor4f(r, g, b, alpha);
            GL11.glVertex3d(x, y, z);
        }
        GL11.glEnd();

        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glPopMatrix();
    }

    private static class BreadCrumbPoint {
        final Vec3 pos;
        final long time;

        BreadCrumbPoint(Vec3 pos, long time) {
            this.pos = pos;
            this.time = time;
        }
    }
}
