/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity;

import java.util.Random;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class RenderEntityItem
extends Render<EntityItem> {
    private final RenderItem itemRenderer;
    private Random field_177079_e = new Random();

    public RenderEntityItem(RenderManager renderManager, RenderItem renderItem) {
        super(renderManager);
        this.itemRenderer = renderItem;
        this.shadowSize = 0.15f;
        this.shadowOpaque = 0.75f;
    }

    private int func_177077_a(EntityItem entityItem, double d, double d2, double d3, float f, IBakedModel iBakedModel) {
        float f2;
        ItemStack itemStack = entityItem.getEntityItem();
        Item \u26032 = itemStack.getItem();
        if (\u26032 == null) {
            return 0;
        }
        boolean \u26033 = iBakedModel.isGui3d();
        int \u26034 = this.func_177078_a(itemStack);
        float \u26035 = 0.25f;
        float \u26036 = MathHelper.sin(((float)entityItem.getAge() + f) / 10.0f + entityItem.hoverStart) * 0.1f + 0.1f;
        float \u26037 = iBakedModel.getItemCameraTransforms().getTransform((ItemCameraTransforms.TransformType)ItemCameraTransforms.TransformType.GROUND).scale.y;
        GlStateManager.translate((float)d, (float)d2 + \u26036 + 0.25f * \u26037, (float)d3);
        if (\u26033 || this.renderManager.options != null) {
            f2 = (((float)entityItem.getAge() + f) / 20.0f + entityItem.hoverStart) * 57.295776f;
            GlStateManager.rotate(f2, 0.0f, 1.0f, 0.0f);
        }
        if (!\u26033) {
            f2 = -0.0f * (float)(\u26034 - 1) * 0.5f;
            \u2603 = -0.0f * (float)(\u26034 - 1) * 0.5f;
            \u2603 = -0.046875f * (float)(\u26034 - 1) * 0.5f;
            GlStateManager.translate(f2, \u2603, \u2603);
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        return \u26034;
    }

    private int func_177078_a(ItemStack itemStack) {
        int n = 1;
        if (itemStack.stackSize > 48) {
            n = 5;
        } else if (itemStack.stackSize > 32) {
            n = 4;
        } else if (itemStack.stackSize > 16) {
            n = 3;
        } else if (itemStack.stackSize > 1) {
            n = 2;
        }
        return n;
    }

    @Override
    public void doRender(EntityItem entityItem, double d, double d2, double d3, float f, float f2) {
        ItemStack itemStack = entityItem.getEntityItem();
        this.field_177079_e.setSeed(187L);
        boolean \u26032 = false;
        if (this.bindEntityTexture(entityItem)) {
            this.renderManager.renderEngine.getTexture(this.getEntityTexture(entityItem)).setBlurMipmap(false, false);
            \u26032 = true;
        }
        GlStateManager.enableRescaleNormal();
        GlStateManager.alphaFunc(516, 0.1f);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.pushMatrix();
        IBakedModel \u26033 = this.itemRenderer.getItemModelMesher().getItemModel(itemStack);
        int \u26034 = this.func_177077_a(entityItem, d, d2, d3, f2, \u26033);
        for (int i = 0; i < \u26034; ++i) {
            float \u26035;
            if (\u26033.isGui3d()) {
                GlStateManager.pushMatrix();
                if (i > 0) {
                    \u26035 = (this.field_177079_e.nextFloat() * 2.0f - 1.0f) * 0.15f;
                    \u26036 = (this.field_177079_e.nextFloat() * 2.0f - 1.0f) * 0.15f;
                    \u26037 = (this.field_177079_e.nextFloat() * 2.0f - 1.0f) * 0.15f;
                    GlStateManager.translate(\u26035, \u26036, \u26037);
                }
                GlStateManager.scale(0.5f, 0.5f, 0.5f);
                \u26033.getItemCameraTransforms().applyTransform(ItemCameraTransforms.TransformType.GROUND);
                this.itemRenderer.renderItem(itemStack, \u26033);
                GlStateManager.popMatrix();
                continue;
            }
            GlStateManager.pushMatrix();
            \u26033.getItemCameraTransforms().applyTransform(ItemCameraTransforms.TransformType.GROUND);
            this.itemRenderer.renderItem(itemStack, \u26033);
            GlStateManager.popMatrix();
            \u26035 = \u26033.getItemCameraTransforms().ground.scale.x;
            float \u26036 = \u26033.getItemCameraTransforms().ground.scale.y;
            float \u26037 = \u26033.getItemCameraTransforms().ground.scale.z;
            GlStateManager.translate(0.0f * \u26035, 0.0f * \u26036, 0.046875f * \u26037);
        }
        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        this.bindEntityTexture(entityItem);
        if (\u26032) {
            this.renderManager.renderEngine.getTexture(this.getEntityTexture(entityItem)).restoreLastBlurMipmap();
        }
        super.doRender(entityItem, d, d2, d3, f, f2);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityItem entityItem) {
        return TextureMap.locationBlocksTexture;
    }
}

