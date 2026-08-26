package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

public class TargetMarker extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty radius = new FloatProperty("Radius", 0.75F, 0.3F, 2.0F);
    public final BooleanProperty pillar = new BooleanProperty("Pillar", true);
    public final FloatProperty pillarHeight = new FloatProperty("PillarHeight", 1.2F, 0.5F, 3.0F);
    public final FloatProperty spinSpeed = new FloatProperty("SpinSpeed", 2.0F, 0.5F, 5.0F);

    public TargetMarker() {
        super("TargetMarker", false);
    }

    private EntityLivingBase resolveTarget() {
        Rage rage = (Rage) Arcadium.moduleManager.getModule(Rage.class);
        if (rage != null && rage.isEnabled() && rage.getTarget() != null && !rage.getTarget().isDead) {
            return rage.getTarget();
        }
        if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit instanceof EntityLivingBase) {
            return (EntityLivingBase) mc.objectMouseOver.entityHit;
        }
        return null;
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled() || mc.theWorld == null) return;
        EntityLivingBase target = resolveTarget();
        if (target == null || target == mc.thePlayer) return;

        double renderPosX = mc.getRenderManager().viewerPosX;
        double renderPosY = mc.getRenderManager().viewerPosY;
        double renderPosZ = mc.getRenderManager().viewerPosZ;

        float pTicks = event.getPartialTicks();
        double x = target.lastTickPosX + (target.posX - target.lastTickPosX) * pTicks - renderPosX;
        double y = target.lastTickPosY + (target.posY - target.lastTickPosY) * pTicks - renderPosY;
        double z = target.lastTickPosZ + (target.posZ - target.lastTickPosZ) * pTicks - renderPosZ;

        float r = radius.getValue();
        float h = pillarHeight.getValue();
        long now = System.currentTimeMillis();
        float rotOffset = (now * 0.1F * spinSpeed.getValue()) % 360.0F;

        ClientTheme theme = ClientTheme.getInstance();

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(2.0F);

        // Draw spinning disc on ground
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < 360; i += 10) {
            double angle = Math.toRadians(i + rotOffset);
            double px = x + Math.sin(angle) * r;
            double pz = z + Math.cos(angle) * r;

            int col = theme.getColor(now, (long)(i * 2.0));
            float red = (col >> 16 & 255) / 255.0F;
            float green = (col >> 8 & 255) / 255.0F;
            float blue = (col & 255) / 255.0F;

            GL11.glColor4f(red, green, blue, 0.85F);
            GL11.glVertex3d(px, y + 0.05, pz);
        }
        GL11.glEnd();

        // Draw pillar if enabled
        if (pillar.getValue()) {
            GL11.glBegin(GL11.GL_QUAD_STRIP);
            for (int i = 0; i <= 360; i += 15) {
                double angle = Math.toRadians(i + rotOffset);
                double px = x + Math.sin(angle) * r;
                double pz = z + Math.cos(angle) * r;

                int col = theme.getColor(now, (long)(i * 2.0));
                float red = (col >> 16 & 255) / 255.0F;
                float green = (col >> 8 & 255) / 255.0F;
                float blue = (col & 255) / 255.0F;

                GL11.glColor4f(red, green, blue, 0.35F);
                GL11.glVertex3d(px, y + 0.05, pz);

                GL11.glColor4f(red, green, blue, 0.0F);
                GL11.glVertex3d(px, y + 0.05 + h, pz);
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
}
