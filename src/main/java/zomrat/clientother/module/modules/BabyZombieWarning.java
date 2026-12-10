package zomrat.clientother.module.modules;

import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.Render3DEvent;
import zomrat.clientmain.mixin.IAccessorRenderManager;
import zomrat.clientother.module.Module;
import zomrat.clientvisual.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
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
                InputStream is = getClass().getResourceAsStream("/assets/zomrat/img/icon/war.png");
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
        if (!isEnabled() || mc.theWorld == null || mc.thePlayer == null) return;

        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity == null || entity == mc.thePlayer || entity.isDead) continue;

            boolean isBaby = false;
            if (entity instanceof EntityZombie && ((EntityZombie) entity).isChild()) {
                isBaby = true;
            } else if (entity instanceof EntityPigZombie && ((EntityPigZombie) entity).isChild()) {
                isBaby = true;
            } else if (entity instanceof net.minecraft.entity.monster.EntityEndermite || entity instanceof net.minecraft.entity.monster.EntitySilverfish) {
                isBaby = true;
            } else {
                String name = entity.getCustomNameTag();
                if (name != null && !name.trim().isEmpty()) {
                    String clean = StringUtils.stripControlCodes(name).toLowerCase();
                    if (clean.contains("baby") || clean.contains("li'l") || clean.contains("lil") 
                            || clean.contains("endermite") || clean.contains("silverfish")
                            || clean.contains("小僵尸") || clean.contains("末影螨") || clean.contains("蠹虫") || clean.contains("幼年")) {
                        isBaby = true;
                    }
                }
            }

            if (isBaby) {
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
                GlStateManager.translate(x, y + 0.5, z); 
                GlStateManager.rotate(mc.getRenderManager().playerViewY * -1.0F, 0.0F, 1.0F, 0.0F);
                float view = mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F;
                GlStateManager.rotate(mc.getRenderManager().playerViewX, view, 0.0F, 0.0F);
                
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
