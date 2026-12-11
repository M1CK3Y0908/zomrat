/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity.layers;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelWitch;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderWitch;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class LayerHeldItemWitch
implements LayerRenderer<EntityWitch> {
    private final RenderWitch witchRenderer;

    public LayerHeldItemWitch(RenderWitch renderWitch) {
        this.witchRenderer = renderWitch;
    }

    @Override
    public void doRenderLayer(EntityWitch entityWitch2, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        EntityWitch entityWitch2;
        ItemStack itemStack = entityWitch2.getHeldItem();
        if (itemStack == null) {
            return;
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f);
        GlStateManager.pushMatrix();
        if (this.witchRenderer.getMainModel().isChild) {
            GlStateManager.translate(0.0f, 0.625f, 0.0f);
            GlStateManager.rotate(-20.0f, -1.0f, 0.0f, 0.0f);
            float f8 = 0.5f;
            GlStateManager.scale(f8, f8, f8);
        }
        ((ModelWitch)this.witchRenderer.getMainModel()).villagerNose.postRender(0.0625f);
        GlStateManager.translate(-0.0625f, 0.53125f, 0.21875f);
        Item \u26032 = itemStack.getItem();
        Minecraft \u26033 = Minecraft.getMinecraft();
        if (\u26032 instanceof ItemBlock && \u26033.getBlockRendererDispatcher().isRenderTypeChest(Block.getBlockFromItem(\u26032), itemStack.getMetadata())) {
            GlStateManager.translate(0.0f, 0.0625f, -0.25f);
            GlStateManager.rotate(30.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(-5.0f, 0.0f, 1.0f, 0.0f);
            float f9 = 0.375f;
            GlStateManager.scale(f9, -f9, f9);
        } else if (\u26032 == Items.bow) {
            GlStateManager.translate(0.0f, 0.125f, -0.125f);
            GlStateManager.rotate(-45.0f, 0.0f, 1.0f, 0.0f);
            float f10 = 0.625f;
            GlStateManager.scale(f10, -f10, f10);
            GlStateManager.rotate(-100.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(-20.0f, 0.0f, 1.0f, 0.0f);
        } else if (\u26032.isFull3D()) {
            if (\u26032.shouldRotateAroundWhenRendering()) {
                GlStateManager.rotate(180.0f, 0.0f, 0.0f, 1.0f);
                GlStateManager.translate(0.0f, -0.0625f, 0.0f);
            }
            this.witchRenderer.transformHeldFull3DItemLayer();
            GlStateManager.translate(0.0625f, -0.125f, 0.0f);
            float f11 = 0.625f;
            GlStateManager.scale(f11, -f11, f11);
            GlStateManager.rotate(0.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(0.0f, 0.0f, 1.0f, 0.0f);
        } else {
            GlStateManager.translate(0.1875f, 0.1875f, 0.0f);
            float f12 = 0.875f;
            GlStateManager.scale(f12, f12, f12);
            GlStateManager.rotate(-20.0f, 0.0f, 0.0f, 1.0f);
            GlStateManager.rotate(-60.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(-30.0f, 0.0f, 0.0f, 1.0f);
        }
        GlStateManager.rotate(-15.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(40.0f, 0.0f, 0.0f, 1.0f);
        \u26033.getItemRenderer().renderItem(entityWitch2, itemStack, ItemCameraTransforms.TransformType.THIRD_PERSON);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}

