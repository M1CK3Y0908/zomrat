package zomrat.clientother.module.modules;

import zomrat.Zomrat;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.Render3DEvent;
import zomrat.clientmisc.event.impl.UpdateEvent;
import zomrat.clientmisc.event.types.EventType;
import zomrat.clientother.management.RotationState;
import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.FloatProperty;
import zomrat.clientvisual.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class BulletTrails extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    // Removed red, green, blue properties
    public final FloatProperty fadeTime = new FloatProperty("FadeTime(s)", 1.0f, 0.1f, 5.0f);
    public final FloatProperty thickness = new FloatProperty("Thickness", 1.5f, 0.5f, 5.0f);
    public final BooleanProperty glow = new BooleanProperty("Glow", true);

    private final List<Trail> trails = new ArrayList<>();
    private boolean wasUsingItem = false;

    public BulletTrails() {
        super("BulletTrails", false);
    }

    private boolean isHoldingWeapon() {
        ItemStack heldItem = mc.thePlayer.getHeldItem();
        if (heldItem == null) return false;
        Item item = heldItem.getItem();
        return item == net.minecraft.init.Items.wooden_hoe ||
               item == net.minecraft.init.Items.stone_hoe ||
               item == net.minecraft.init.Items.iron_hoe ||
               item == net.minecraft.init.Items.golden_hoe ||
               item == net.minecraft.init.Items.golden_shovel ||
               item == net.minecraft.init.Items.diamond_pickaxe;
    }

    private float lastXp = 0;
    private int lastXpLevel = 0;

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null) return;
        if (event.getType() != EventType.POST) return;

        float currentXp = mc.thePlayer.experience;
        int currentXpLevel = mc.thePlayer.experienceLevel;

        // Check if ammo decreased (XP dropped)
        boolean xpDropped = false;
        
        // Either the level dropped (e.g. 30 -> 29) or the sub-level progress dropped
        if (currentXpLevel < lastXpLevel) {
            xpDropped = true;
        } else if (currentXpLevel == lastXpLevel && currentXp < lastXp) {
            xpDropped = true;
        }

        if (xpDropped && isHoldingWeapon()) {
            spawnTrail();
        }

        lastXp = currentXp;
        lastXpLevel = currentXpLevel;
    }

    /**
     * Legacy method for manual triggering, no longer needed since we hook the packet directly.
     */
    public void onRageFire() {
        // Handled by PacketEvent now!
    }

    private void spawnTrail() {
        float yaw = RotationState.isActived() ? RotationState.getSmoothedYaw() : mc.thePlayer.rotationYaw;
        float pitch = RotationState.isActived() ? RotationState.getRotationPitch() : mc.thePlayer.rotationPitch;

        Vec3 eyePos = mc.thePlayer.getPositionEyes(1.0f);

        // Calculate look vector
        float f = (float) Math.cos(-yaw * 0.017453292F - (float) Math.PI);
        float f1 = (float) Math.sin(-yaw * 0.017453292F - (float) Math.PI);
        float f2 = (float) -Math.cos(-pitch * 0.017453292F);
        float f3 = (float) Math.sin(-pitch * 0.017453292F);
        Vec3 lookVec = new Vec3(f1 * f2, f3, f * f2);

        Vec3 endPos = eyePos.addVector(lookVec.xCoord * 50.0, lookVec.yCoord * 50.0, lookVec.zCoord * 50.0);

        // Stop trail at block collision if any
        MovingObjectPosition mop = mc.theWorld.rayTraceBlocks(eyePos, endPos, false, false, true);
        if (mop != null) {
            endPos = mop.hitVec;
        }

        trails.add(new Trail(eyePos, endPos, System.currentTimeMillis()));
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!this.isEnabled() || trails.isEmpty()) return;

        long currentTime = System.currentTimeMillis();
        long fadeMs = (long) (this.fadeTime.getValue() * 1000L);

        RenderUtil.enableRenderState();
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(this.thickness.getValue());
        GlStateManager.disableDepth(); // Fix GL ERROR 1282

        if (this.glow.getValue()) {
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        } else {
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        }

        Iterator<Trail> iterator = trails.iterator();
        while (iterator.hasNext()) {
            Trail trail = iterator.next();
            long timeDiff = currentTime - trail.startTime;

            if (timeDiff > fadeMs) {
                iterator.remove();
                continue;
            }

            float alpha = 1.0f - ((float) timeDiff / fadeMs);

            double renderPosX = mc.getRenderManager().viewerPosX;
            double renderPosY = mc.getRenderManager().viewerPosY;
            double renderPosZ = mc.getRenderManager().viewerPosZ;

            GlStateManager.pushMatrix();
            GlStateManager.translate(-renderPosX, -renderPosY, -renderPosZ);

            int themeColor = ClientTheme.getInstance().getColor(currentTime, 0L);
            float r = (themeColor >> 16 & 255) / 255.0f;
            float g = (themeColor >> 8 & 255) / 255.0f;
            float b = (themeColor & 255) / 255.0f;
            
            GlStateManager.color(r, g, b, alpha);

            GL11.glBegin(GL11.GL_LINES);
            GL11.glVertex3d(trail.start.xCoord, trail.start.yCoord, trail.start.zCoord);
            GL11.glVertex3d(trail.end.xCoord, trail.end.yCoord, trail.end.zCoord);
            GL11.glEnd();

            GlStateManager.popMatrix();
        }

        GlStateManager.enableDepth(); // Fix GL ERROR 1282
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        RenderUtil.disableRenderState();
        GlStateManager.resetColor();
    }

    private static class Trail {
        public final Vec3 start;
        public final Vec3 end;
        public final long startTime;

        public Trail(Vec3 start, Vec3 end, long startTime) {
            this.start = start;
            this.end = end;
            this.startTime = startTime;
        }
    }
}
