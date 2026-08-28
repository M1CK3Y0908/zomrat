package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmain.mixin.IAccessorRenderManager;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.FloatProperty;
import arcadium.clientother.util.text.I18n;
import arcadium.clientother.zombies.features.LastMobTracker;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientvisual.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

public class LastMobWarning extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final BooleanProperty throughWalls = new BooleanProperty("Through Walls", true);
    public final FloatProperty scale = new FloatProperty("Scale", 1.0F, 0.5F, 2.0F);

    public LastMobWarning() {
        super("LastMobWarning", true);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled() || mc.theWorld == null || mc.thePlayer == null) return;

        EntityLivingBase lastMob = LastMobTracker.getInstance().getLastLivingMob();
        if (lastMob == null || lastMob.isDead || lastMob.getHealth() <= 0) return;

        IAccessorRenderManager rm = (IAccessorRenderManager) mc.getRenderManager();
        if (rm == null) return;

        UFontRenderer font = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;
        if (font == null) return;

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);

        double x = RenderUtil.lerpDouble(lastMob.posX, lastMob.lastTickPosX, event.getPartialTicks()) - rm.getRenderPosX();
        double y = RenderUtil.lerpDouble(lastMob.posY, lastMob.lastTickPosY, event.getPartialTicks()) - rm.getRenderPosY() + lastMob.height + 0.35;
        double z = RenderUtil.lerpDouble(lastMob.posZ, lastMob.lastTickPosZ, event.getPartialTicks()) - rm.getRenderPosZ();

        double distance = mc.getRenderViewEntity() != null ? mc.getRenderViewEntity().getDistanceToEntity(lastMob) : 0.0;
        if (distance > 128.0) return;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);

        // 强制对齐相机视角 (Billboard)
        float viewY = (FreeLook.active ? FreeLook.cameraYaw : mc.getRenderManager().playerViewY);
        float viewX = (FreeLook.active ? FreeLook.cameraPitch : mc.getRenderManager().playerViewX);
        GlStateManager.rotate(-viewY, 0.0F, 1.0F, 0.0F);
        float view = (mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F);
        GlStateManager.rotate(viewX, view, 0.0F, 0.0F);

        // 距离自适应缩放 (兼顾远近清晰度)
        double scaleFactor = Math.pow(Math.min(Math.max(distance, 4.0), 96.0), 0.75) * 0.0055 * (double) this.scale.getValue();
        GlStateManager.scale(-scaleFactor, -scaleFactor, 1.0);

        // GL 渲染状态隔离
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.enableTexture2D();

        if (this.throughWalls.getValue()) {
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        // 纯净文本 (无 emoji，无图标)
        String label = I18n.isChinese() ? "留怪保护" : "LAST MOB";

        int textW = font.getStringWidth(label);
        int padX = 7;
        int padY = 4;
        float cardW = textW + padX * 2;
        float cardH = font.getHeight() + padY * 2;
        float halfW = cardW / 2.0f;
        float halfH = cardH / 2.0f;

        // 1. ClickGUI 风格暗黑半透明底色卡片
        RenderUtil.drawRect(-halfW, -halfH, halfW, halfH, new Color(20, 20, 20, 220).getRGB());

        // 2. 顶部高亮线条 (严格联动 ClickGUI 主题变色)
        RenderUtil.drawRect(-halfW, -halfH, halfW, -halfH + 2.0f, themeColor);

        // 3. 微弱外轮廓边框
        RenderUtil.drawRect(-halfW, -halfH, -halfW + 1.0f, halfH, new Color(255, 255, 255, 25).getRGB());
        RenderUtil.drawRect(halfW - 1.0f, -halfH, halfW, halfH, new Color(255, 255, 255, 25).getRGB());
        RenderUtil.drawRect(-halfW, halfH - 1.0f, halfW, halfH, new Color(255, 255, 255, 25).getRGB());

        // 4. 纯净白色文本居中渲染
        font.drawString(label, -halfW + padX, -halfH + padY + 1.0f, 0xFFFFFFFF);

        if (this.throughWalls.getValue()) {
            GlStateManager.enableDepth();
            GlStateManager.depthMask(true);
        }

        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }
}
