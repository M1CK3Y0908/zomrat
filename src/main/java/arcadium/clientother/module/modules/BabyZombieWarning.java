package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientmain.mixin.IAccessorRenderManager;
import arcadium.clientother.module.Module;
import arcadium.clientother.util.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.DynamicTexture;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public class BabyZombieWarning extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private ResourceLocation warningIcon = null;

    public BabyZombieWarning() {
        super("BabyZombieWarning", true, false);
    }

    private void loadTexture() {
        if (warningIcon == null) {
            try {
                InputStream is = getClass().getResourceAsStream("/assets/arcadium/img/icon/war.png");
                if (is != null) {
                    BufferedImage image = ImageIO.read(is);
                    DynamicTexture dynamicTexture = new DynamicTexture(image);
                    warningIcon = mc.getTextureManager().getDynamicTextureLocation("baby_zombie_warning", dynamicTexture);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled()) return;

        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity instanceof EntityZombie && !entity.isDead && ((EntityZombie) entity).isChild()) {
                double distance = mc.getRenderViewEntity().getDistanceToEntity(entity);
                if (distance > 100.0) continue; // Don't render if too far

                double x = RenderUtil.lerpDouble(entity.posX, entity.lastTickPosX, event.getPartialTicks())
                        - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX();
                double y = RenderUtil.lerpDouble(entity.posY, entity.lastTickPosY, event.getPartialTicks())
                        - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY()
                        + (double) entity.getEyeHeight();
                double z = RenderUtil.lerpDouble(entity.posZ, entity.lastTickPosZ, event.getPartialTicks())
                        - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ();

                GlStateManager.pushMatrix();
                // Render above head
                GlStateManager.translate(x, y + 0.5, z); 
                GlStateManager.rotate(mc.getRenderManager().playerViewY * -1.0F, 0.0F, 1.0F, 0.0F);
                float view = mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F;
                GlStateManager.rotate(mc.getRenderManager().playerViewX, view, 0.0F, 0.0F);
                
                // Scale according to distance like NameTags
                double scale = Math.pow(Math.min(Math.max(distance, 6.0), 128.0), 0.75) * 0.0075;
                GlStateManager.scale(-scale, -scale, 1.0);

                GlStateManager.disableLighting();
                GlStateManager.disableDepth();
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

                GlStateManager.enableTexture2D();
                
                if (warningIcon == null) loadTexture();
                if (warningIcon != null) {
                    mc.getTextureManager().bindTexture(warningIcon);
                    
                    // Draw 32x32 quad centered horizontally, bottom at origin
                    int size = 32;
                    Gui.drawModalRectWithCustomSizedTexture(-size / 2, -size, 0, 0, size, size, size, size);
                }

                GlStateManager.enableDepth();
                GlStateManager.enableLighting();
                GlStateManager.disableBlend();
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.popMatrix();
            }
        }
    }
}
