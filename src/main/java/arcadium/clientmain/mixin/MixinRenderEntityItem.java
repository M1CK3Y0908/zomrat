package arcadium.clientmain.mixin;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.ItemPhysics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Random;

@Mixin(RenderEntityItem.class)
public abstract class MixinRenderEntityItem extends Render<EntityItem> {

    @Shadow
    private Random field_177079_e;

    protected MixinRenderEntityItem(RenderManager renderManager) {
        super(renderManager);
    }

    @Shadow
    protected abstract int func_177078_a(ItemStack stack);

    /**
     * @author Arcadium
     * @reason 3D ItemPhysics implementation
     */
    @Overwrite
    public void doRender(EntityItem entity, double x, double y, double z, float entityYaw, float partialTicks) {
        ItemPhysics itemPhysics = (ItemPhysics) Arcadium.moduleManager.getModule(ItemPhysics.class);
        if (itemPhysics == null || !itemPhysics.isEnabled()) {
            // Default 1.8.9 item rendering
            renderVanilla(entity, x, y, z, entityYaw, partialTicks);
            return;
        }

        renderPhysics(entity, x, y, z, partialTicks);
    }

    private void renderVanilla(EntityItem entity, double x, double y, double z, float entityYaw, float partialTicks) {
        ItemStack itemstack = entity.getEntityItem();
        if (itemstack != null && itemstack.getItem() != null) {
            this.field_177079_e.setSeed(187L);
            boolean flag = false;

            if (this.bindEntityTexture(entity)) {
                this.renderManager.renderEngine.getTexture(this.getEntityTexture(entity)).setBlurMipmap(false, false);
                flag = true;
            }

            GlStateManager.enableRescaleNormal();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.pushMatrix();
            IBakedModel ibakedmodel = Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getItemModel(itemstack);
            int i = this.func_177078_a(itemstack);
            float f = MathHelper.sin(((float)entity.getAge() + partialTicks) / 10.0F + entity.hoverStart) * 0.1F + 0.1F;
            float f1 = ibakedmodel.getItemCameraTransforms().getTransform(ItemCameraTransforms.TransformType.GROUND).scale.y;
            GlStateManager.translate((float)x, (float)y + f + 0.25F * f1, (float)z);

            if (flag || this.renderManager.options != null) {
                float f2 = (((float)entity.getAge() + partialTicks) / 20.0F + entity.hoverStart) * (180F / (float)Math.PI);
                GlStateManager.rotate(f2, 0.0F, 1.0F, 0.0F);
            }

            if (!ibakedmodel.isGui3d()) {
                float f3 = -0.0F * (float)(i - 1) * 0.5F;
                float f4 = -0.0F * (float)(i - 1) * 0.5F;
                float f5 = -0.046875F * (float)(i - 1) * 0.5F;
                GlStateManager.translate(f3, f4, f5);
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            for (int j = 0; j < i; ++j) {
                GlStateManager.pushMatrix();
                if (j > 0) {
                    if (ibakedmodel.isGui3d()) {
                        float f7 = (this.field_177079_e.nextFloat() * 2.0F - 1.0F) * 0.15F;
                        float f9 = (this.field_177079_e.nextFloat() * 2.0F - 1.0F) * 0.15F;
                        float f11 = (this.field_177079_e.nextFloat() * 2.0F - 1.0F) * 0.15F;
                        GlStateManager.translate(f7, f9, f11);
                    } else {
                        float f8 = (this.field_177079_e.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                        float f10 = (this.field_177079_e.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
                        GlStateManager.translate(f8, f10, 0.0F);
                    }
                }
                Minecraft.getMinecraft().getRenderItem().renderItem(itemstack, ibakedmodel);
                GlStateManager.popMatrix();
            }

            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
            this.bindEntityTexture(entity);
            if (flag) {
                this.renderManager.renderEngine.getTexture(this.getEntityTexture(entity)).restoreLastBlurMipmap();
            }
        }
    }

    private void renderPhysics(EntityItem entity, double x, double y, double z, float partialTicks) {
        ItemStack itemstack = entity.getEntityItem();
        if (itemstack == null || itemstack.getItem() == null) return;

        this.field_177079_e.setSeed(187L);
        boolean flag = false;
        if (this.bindEntityTexture(entity)) {
            this.renderManager.renderEngine.getTexture(this.getEntityTexture(entity)).setBlurMipmap(false, false);
            flag = true;
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.pushMatrix();

        IBakedModel ibakedmodel = Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getItemModel(itemstack);
        int count = this.func_177078_a(itemstack);

        float speed = ItemPhysics.rotateSpeed.getValue();
        double rotSpeed = ((double) entity.getAge() + partialTicks) * speed * 2.0;

        // Position on ground or falling
        GlStateManager.translate((float) x, (float) y + 0.05F, (float) z);

        if (entity.onGround) {
            // Lay flat on ground with subtle resting rotation
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(entity.rotationYaw, 0.0F, 0.0F, 1.0F);
        } else {
            // Tumbling 3D in mid-air
            double motionX = entity.motionX;
            double motionY = entity.motionY;
            double motionZ = entity.motionZ;
            double moveSpeed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
            
            GlStateManager.rotate((float) rotSpeed * 30.0F, 1.0F, 0.0F, 0.5F);
            GlStateManager.rotate((float) (rotSpeed * 20.0F + moveSpeed * 100.0), 0.0F, 1.0F, 0.0F);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        for (int j = 0; j < count; ++j) {
            GlStateManager.pushMatrix();
            if (j > 0) {
                float f7 = (this.field_177079_e.nextFloat() * 2.0F - 1.0F) * 0.05F;
                float f9 = (this.field_177079_e.nextFloat() * 2.0F - 1.0F) * 0.05F;
                float f11 = (this.field_177079_e.nextFloat() * 2.0F - 1.0F) * 0.05F;
                GlStateManager.translate(f7, f9, f11);
            }
            Minecraft.getMinecraft().getRenderItem().renderItem(itemstack, ibakedmodel);
            GlStateManager.popMatrix();
        }

        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        this.bindEntityTexture(entity);
        if (flag) {
            this.renderManager.renderEngine.getTexture(this.getEntityTexture(entity)).restoreLastBlurMipmap();
        }
    }
}
