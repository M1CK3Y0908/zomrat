/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.entity.layers;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class LayerHeldItem
implements LayerRenderer<EntityLivingBase> {
    private final RendererLivingEntity<?> livingEntityRenderer;

    public LayerHeldItem(RendererLivingEntity<?> rendererLivingEntity) {
        this.livingEntityRenderer = rendererLivingEntity;
    }

    @Override
    public void doRenderLayer(EntityLivingBase entityLivingBase2, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        EntityLivingBase entityLivingBase2;
        ItemStack itemStack = entityLivingBase2.getHeldItem();
        if (itemStack == null) {
            return;
        }
        GlStateManager.pushMatrix();
        if (this.livingEntityRenderer.getMainModel().isChild) {
            float f8 = 0.5f;
            GlStateManager.translate(0.0f, 0.625f, 0.0f);
            GlStateManager.rotate(-20.0f, -1.0f, 0.0f, 0.0f);
            GlStateManager.scale(f8, f8, f8);
        }
        ((ModelBiped)this.livingEntityRenderer.getMainModel()).postRenderArm(0.0625f);
        GlStateManager.translate(-0.0625f, 0.4375f, 0.0625f);
        if (entityLivingBase2 instanceof EntityPlayer && ((EntityPlayer)entityLivingBase2).fishEntity != null) {
            itemStack = new ItemStack(Items.fishing_rod, 0);
        }
        Item \u26032 = itemStack.getItem();
        Minecraft \u26033 = Minecraft.getMinecraft();
        if (\u26032 instanceof ItemBlock && Block.getBlockFromItem(\u26032).getRenderType() == 2) {
            GlStateManager.translate(0.0f, 0.1875f, -0.3125f);
            GlStateManager.rotate(20.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(45.0f, 0.0f, 1.0f, 0.0f);
            float f9 = 0.375f;
            GlStateManager.scale(-f9, -f9, f9);
        }
        if (entityLivingBase2.isSneaking()) {
            GlStateManager.translate(0.0f, 0.203125f, 0.0f);
        }
        \u26033.getItemRenderer().renderItem(entityLivingBase2, itemStack, ItemCameraTransforms.TransformType.THIRD_PERSON);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}

