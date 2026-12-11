/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelGuardian;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderGuardian
extends RenderLiving<EntityGuardian> {
    private static final ResourceLocation GUARDIAN_TEXTURE = new ResourceLocation("textures/entity/guardian.png");
    private static final ResourceLocation GUARDIAN_ELDER_TEXTURE = new ResourceLocation("textures/entity/guardian_elder.png");
    private static final ResourceLocation GUARDIAN_BEAM_TEXTURE = new ResourceLocation("textures/entity/guardian_beam.png");
    int field_177115_a;

    public RenderGuardian(RenderManager renderManager) {
        super(renderManager, new ModelGuardian(), 0.5f);
        this.field_177115_a = ((ModelGuardian)this.mainModel).func_178706_a();
    }

    @Override
    public boolean shouldRender(EntityGuardian entityGuardian, ICamera iCamera, double d, double d2, double d3) {
        if (super.shouldRender(entityGuardian, iCamera, d, d2, d3)) {
            return true;
        }
        if (entityGuardian.hasTargetedEntity() && (\u2603 = entityGuardian.getTargetedEntity()) != null) {
            Vec3 vec3 = this.func_177110_a(\u2603, (double)\u2603.height * 0.5, 1.0f);
            \u2603 = this.func_177110_a(entityGuardian, entityGuardian.getEyeHeight(), 1.0f);
            if (iCamera.isBoundingBoxInFrustum(AxisAlignedBB.fromBounds(\u2603.xCoord, \u2603.yCoord, \u2603.zCoord, vec3.xCoord, vec3.yCoord, vec3.zCoord))) {
                return true;
            }
        }
        return false;
    }

    private Vec3 func_177110_a(EntityLivingBase entityLivingBase, double d, float f) {
        double d2 = entityLivingBase.lastTickPosX + (entityLivingBase.posX - entityLivingBase.lastTickPosX) * (double)f;
        \u2603 = d + entityLivingBase.lastTickPosY + (entityLivingBase.posY - entityLivingBase.lastTickPosY) * (double)f;
        \u2603 = entityLivingBase.lastTickPosZ + (entityLivingBase.posZ - entityLivingBase.lastTickPosZ) * (double)f;
        return new Vec3(d2, \u2603, \u2603);
    }

    @Override
    public void doRender(EntityGuardian entityGuardian, double d, double d2, double d3, float f, float f2) {
        if (this.field_177115_a != ((ModelGuardian)this.mainModel).func_178706_a()) {
            this.mainModel = new ModelGuardian();
            this.field_177115_a = ((ModelGuardian)this.mainModel).func_178706_a();
        }
        super.doRender(entityGuardian, d, d2, d3, f, f2);
        EntityLivingBase entityLivingBase = entityGuardian.getTargetedEntity();
        if (entityLivingBase != null) {
            float f3 = entityGuardian.func_175477_p(f2);
            Tessellator \u26032 = Tessellator.getInstance();
            WorldRenderer \u26033 = \u26032.getWorldRenderer();
            this.bindTexture(GUARDIAN_BEAM_TEXTURE);
            GL11.glTexParameterf((int)3553, (int)10242, (float)10497.0f);
            GL11.glTexParameterf((int)3553, (int)10243, (float)10497.0f);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            \u2603 = 240.0f;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, \u2603, \u2603);
            GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
            \u2603 = (float)entityGuardian.worldObj.getTotalWorldTime() + f2;
            \u2603 = \u2603 * 0.5f % 1.0f;
            \u2603 = entityGuardian.getEyeHeight();
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)d, (float)d2 + \u2603, (float)d3);
            Vec3 \u26034 = this.func_177110_a(entityLivingBase, (double)entityLivingBase.height * 0.5, f2);
            Vec3 \u26035 = this.func_177110_a(entityGuardian, \u2603, f2);
            Vec3 \u26036 = \u26034.subtract(\u26035);
            double \u26037 = \u26036.lengthVector() + 1.0;
            \u26036 = \u26036.normalize();
            \u2603 = (float)Math.acos(\u26036.yCoord);
            \u2603 = (float)Math.atan2(\u26036.zCoord, \u26036.xCoord);
            GlStateManager.rotate((1.5707964f + -\u2603) * 57.295776f, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(\u2603 * 57.295776f, 1.0f, 0.0f, 0.0f);
            boolean \u26038 = true;
            double \u26039 = (double)\u2603 * 0.05 * (1.0 - (double)(\u26038 & true) * 2.5);
            \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            \u2603 = f3 * f3;
            int \u260310 = 64 + (int)(\u2603 * 240.0f);
            int \u260311 = 32 + (int)(\u2603 * 192.0f);
            int \u260312 = 128 - (int)(\u2603 * 64.0f);
            double \u260313 = (double)\u26038 * 0.2;
            double \u260314 = \u260313 * 1.41;
            double \u260315 = 0.0 + Math.cos(\u26039 + 2.356194490192345) * \u260314;
            double \u260316 = 0.0 + Math.sin(\u26039 + 2.356194490192345) * \u260314;
            double \u260317 = 0.0 + Math.cos(\u26039 + 0.7853981633974483) * \u260314;
            double \u260318 = 0.0 + Math.sin(\u26039 + 0.7853981633974483) * \u260314;
            double \u260319 = 0.0 + Math.cos(\u26039 + 3.9269908169872414) * \u260314;
            double \u260320 = 0.0 + Math.sin(\u26039 + 3.9269908169872414) * \u260314;
            double \u260321 = 0.0 + Math.cos(\u26039 + 5.497787143782138) * \u260314;
            double \u260322 = 0.0 + Math.sin(\u26039 + 5.497787143782138) * \u260314;
            double \u260323 = 0.0 + Math.cos(\u26039 + Math.PI) * \u260313;
            double \u260324 = 0.0 + Math.sin(\u26039 + Math.PI) * \u260313;
            double \u260325 = 0.0 + Math.cos(\u26039 + 0.0) * \u260313;
            double \u260326 = 0.0 + Math.sin(\u26039 + 0.0) * \u260313;
            double \u260327 = 0.0 + Math.cos(\u26039 + 1.5707963267948966) * \u260313;
            double \u260328 = 0.0 + Math.sin(\u26039 + 1.5707963267948966) * \u260313;
            double \u260329 = 0.0 + Math.cos(\u26039 + 4.71238898038469) * \u260313;
            double \u260330 = 0.0 + Math.sin(\u26039 + 4.71238898038469) * \u260313;
            double \u260331 = \u26037;
            double \u260332 = 0.0;
            double \u260333 = 0.4999;
            double \u260334 = -1.0f + \u2603;
            double \u260335 = \u26037 * (0.5 / \u260313) + \u260334;
            \u26033.pos(\u260323, \u260331, \u260324).tex(0.4999, \u260335).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260323, 0.0, \u260324).tex(0.4999, \u260334).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260325, 0.0, \u260326).tex(0.0, \u260334).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260325, \u260331, \u260326).tex(0.0, \u260335).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260327, \u260331, \u260328).tex(0.4999, \u260335).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260327, 0.0, \u260328).tex(0.4999, \u260334).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260329, 0.0, \u260330).tex(0.0, \u260334).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260329, \u260331, \u260330).tex(0.0, \u260335).color(\u260310, \u260311, \u260312, 255).endVertex();
            double \u260336 = 0.0;
            if (entityGuardian.ticksExisted % 2 == 0) {
                \u260336 = 0.5;
            }
            \u26033.pos(\u260315, \u260331, \u260316).tex(0.5, \u260336 + 0.5).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260317, \u260331, \u260318).tex(1.0, \u260336 + 0.5).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260321, \u260331, \u260322).tex(1.0, \u260336).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26033.pos(\u260319, \u260331, \u260320).tex(0.5, \u260336).color(\u260310, \u260311, \u260312, 255).endVertex();
            \u26032.draw();
            GlStateManager.popMatrix();
        }
    }

    @Override
    protected void preRenderCallback(EntityGuardian entityGuardian, float f) {
        if (entityGuardian.isElder()) {
            GlStateManager.scale(2.35f, 2.35f, 2.35f);
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityGuardian entityGuardian) {
        return entityGuardian.isElder() ? GUARDIAN_ELDER_TEXTURE : GUARDIAN_TEXTURE;
    }
}

