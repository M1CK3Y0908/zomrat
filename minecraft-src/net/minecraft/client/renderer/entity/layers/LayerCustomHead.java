/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.client.renderer.entity.layers;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StringUtils;

public class LayerCustomHead
implements LayerRenderer<EntityLivingBase> {
    private final ModelRenderer field_177209_a;

    public LayerCustomHead(ModelRenderer modelRenderer) {
        this.field_177209_a = modelRenderer;
    }

    @Override
    public void doRenderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        float f8;
        ItemStack itemStack = entityLivingBase.getCurrentArmor(3);
        if (itemStack == null || itemStack.getItem() == null) {
            return;
        }
        Item \u26032 = itemStack.getItem();
        Minecraft \u26033 = Minecraft.getMinecraft();
        GlStateManager.pushMatrix();
        if (entityLivingBase.isSneaking()) {
            GlStateManager.translate(0.0f, 0.2f, 0.0f);
        }
        boolean bl = \u2603 = entityLivingBase instanceof EntityVillager || entityLivingBase instanceof EntityZombie && ((EntityZombie)entityLivingBase).isVillager();
        if (!\u2603 && entityLivingBase.isChild()) {
            f8 = 2.0f;
            \u2603 = 1.4f;
            GlStateManager.scale(\u2603 / f8, \u2603 / f8, \u2603 / f8);
            GlStateManager.translate(0.0f, 16.0f * f7, 0.0f);
        }
        this.field_177209_a.postRender(0.0625f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        if (\u26032 instanceof ItemBlock) {
            f8 = 0.625f;
            GlStateManager.translate(0.0f, -0.25f, 0.0f);
            GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f);
            GlStateManager.scale(f8, -f8, -f8);
            if (\u2603) {
                GlStateManager.translate(0.0f, 0.1875f, 0.0f);
            }
            \u26033.getItemRenderer().renderItem(entityLivingBase, itemStack, ItemCameraTransforms.TransformType.HEAD);
        } else if (\u26032 == Items.skull) {
            f8 = 1.1875f;
            GlStateManager.scale(f8, -f8, -f8);
            if (\u2603) {
                GlStateManager.translate(0.0f, 0.0625f, 0.0f);
            }
            GameProfile \u26034 = null;
            if (itemStack.hasTagCompound()) {
                NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
                if (nBTTagCompound.hasKey("SkullOwner", 10)) {
                    \u26034 = NBTUtil.readGameProfileFromNBT(nBTTagCompound.getCompoundTag("SkullOwner"));
                } else if (nBTTagCompound.hasKey("SkullOwner", 8) && !StringUtils.isNullOrEmpty(\u2603 = nBTTagCompound.getString("SkullOwner"))) {
                    \u26034 = TileEntitySkull.updateGameprofile(new GameProfile(null, \u2603));
                    nBTTagCompound.setTag("SkullOwner", NBTUtil.writeGameProfile(new NBTTagCompound(), \u26034));
                }
            }
            TileEntitySkullRenderer.instance.renderSkull(-0.5f, 0.0f, -0.5f, EnumFacing.UP, 180.0f, itemStack.getMetadata(), \u26034, -1);
        }
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return true;
    }
}

