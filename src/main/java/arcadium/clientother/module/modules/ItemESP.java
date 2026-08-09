package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.util.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItem;

import java.awt.Color;

public class ItemESP extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public ItemESP() {
        super("ItemESP", false);
    }

    @EventTarget
    public void onRender(Render3DEvent event) {
        if (!this.isEnabled()) return;

        RenderUtil.enableRenderState();
        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity instanceof EntityItem) {
                if (entity.ignoreFrustumCheck || RenderUtil.isInViewFrustum(entity.getEntityBoundingBox(), 0.1F)) {
                    Color color = new Color(255, 255, 0, 150); // Yellow for items
                    RenderUtil.drawEntityBoundingBox(entity, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha(), 1.5F, 0.1F);
                }
            } else if (entity instanceof EntityArmorStand) {
                // In Hypixel, powerups might be represented by armor stands holding items or having custom names
                if (entity.hasCustomName() && entity.getCustomNameTag().contains(" ")) {
                    if (entity.ignoreFrustumCheck || RenderUtil.isInViewFrustum(entity.getEntityBoundingBox(), 0.1F)) {
                        Color color = new Color(0, 255, 255, 150); // Cyan for powerup armor stands
                        RenderUtil.drawEntityBoundingBox(entity, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha(), 1.5F, 0.1F);
                    }
                }
            }
        }
        RenderUtil.disableRenderState();
    }
}
