/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 */
package net.minecraft.client.renderer.entity.layers;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public abstract class LayerArmorBase<T extends ModelBase>
implements LayerRenderer<EntityLivingBase> {
    protected static final ResourceLocation ENCHANTED_ITEM_GLINT_RES = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    protected T modelLeggings;
    protected T modelArmor;
    private final RendererLivingEntity<?> renderer;
    private float alpha = 1.0f;
    private float colorR = 1.0f;
    private float colorG = 1.0f;
    private float colorB = 1.0f;
    private boolean skipRenderGlint;
    private static final Map<String, ResourceLocation> ARMOR_TEXTURE_RES_MAP = Maps.newHashMap();

    public LayerArmorBase(RendererLivingEntity<?> rendererLivingEntity) {
        this.renderer = rendererLivingEntity;
        this.initArmor();
    }

    @Override
    public void doRenderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        this.renderLayer(entityLivingBase, f, f2, f3, f4, f5, f6, f7, 4);
        this.renderLayer(entityLivingBase, f, f2, f3, f4, f5, f6, f7, 3);
        this.renderLayer(entityLivingBase, f, f2, f3, f4, f5, f6, f7, 2);
        this.renderLayer(entityLivingBase, f, f2, f3, f4, f5, f6, f7, 1);
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }

    private void renderLayer(EntityLivingBase entityLivingBase, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n) {
        ItemStack itemStack = this.getCurrentArmor(entityLivingBase, n);
        if (itemStack == null || !(itemStack.getItem() instanceof ItemArmor)) {
            return;
        }
        ItemArmor \u26032 = (ItemArmor)itemStack.getItem();
        T \u26033 = this.getArmorModel(n);
        ((ModelBase)\u26033).setModelAttributes(this.renderer.getMainModel());
        ((ModelBase)\u26033).setLivingAnimations(entityLivingBase, f, f2, f3);
        this.setModelPartVisible(\u26033, n);
        boolean \u26034 = this.isSlotForLeggings(n);
        this.renderer.bindTexture(this.getArmorResource(\u26032, \u26034));
        switch (\u26032.getArmorMaterial()) {
            case LEATHER: {
                int n2 = \u26032.getColor(itemStack);
                float \u26035 = (float)(n2 >> 16 & 0xFF) / 255.0f;
                float \u26036 = (float)(n2 >> 8 & 0xFF) / 255.0f;
                float \u26037 = (float)(n2 & 0xFF) / 255.0f;
                GlStateManager.color(this.colorR * \u26035, this.colorG * \u26036, this.colorB * \u26037, this.alpha);
                ((ModelBase)\u26033).render(entityLivingBase, f, f2, f4, f5, f6, f7);
                this.renderer.bindTexture(this.getArmorResource(\u26032, \u26034, "overlay"));
            }
            case CHAIN: 
            case IRON: 
            case GOLD: 
            case DIAMOND: {
                GlStateManager.color(this.colorR, this.colorG, this.colorB, this.alpha);
                ((ModelBase)\u26033).render(entityLivingBase, f, f2, f4, f5, f6, f7);
            }
        }
        if (!this.skipRenderGlint && itemStack.isItemEnchanted()) {
            this.renderGlint(entityLivingBase, \u26033, f, f2, f3, f4, f5, f6, f7);
        }
    }

    public ItemStack getCurrentArmor(EntityLivingBase entityLivingBase, int n) {
        return entityLivingBase.getCurrentArmor(n - 1);
    }

    public T getArmorModel(int n) {
        return this.isSlotForLeggings(n) ? this.modelLeggings : this.modelArmor;
    }

    private boolean isSlotForLeggings(int n) {
        return n == 2;
    }

    private void renderGlint(EntityLivingBase entityLivingBase, T t, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        \u2603 = (float)entityLivingBase.ticksExisted + f3;
        this.renderer.bindTexture(ENCHANTED_ITEM_GLINT_RES);
        GlStateManager.enableBlend();
        GlStateManager.depthFunc(514);
        GlStateManager.depthMask(false);
        \u2603 = 0.5f;
        GlStateManager.color(\u2603, \u2603, \u2603, 1.0f);
        for (int i = 0; i < 2; ++i) {
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(768, 1);
            float f8 = 0.76f;
            GlStateManager.color(0.5f * f8, 0.25f * f8, 0.8f * f8, 1.0f);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            \u2603 = 0.33333334f;
            GlStateManager.scale(\u2603, \u2603, \u2603);
            GlStateManager.rotate(30.0f - (float)i * 60.0f, 0.0f, 0.0f, 1.0f);
            GlStateManager.translate(0.0f, \u2603 * (0.001f + (float)i * 0.003f) * 20.0f, 0.0f);
            GlStateManager.matrixMode(5888);
            ((ModelBase)t).render(entityLivingBase, f, f2, f4, f5, f6, f7);
        }
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888);
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
        GlStateManager.disableBlend();
    }

    private ResourceLocation getArmorResource(ItemArmor itemArmor, boolean bl) {
        return this.getArmorResource(itemArmor, bl, null);
    }

    private ResourceLocation getArmorResource(ItemArmor itemArmor, boolean bl, String string) {
        \u2603 = String.format("textures/models/armor/%s_layer_%d%s.png", itemArmor.getArmorMaterial().getName(), bl ? 2 : 1, string == null ? "" : String.format("_%s", string));
        ResourceLocation resourceLocation = ARMOR_TEXTURE_RES_MAP.get(\u2603);
        if (resourceLocation == null) {
            resourceLocation = new ResourceLocation(\u2603);
            ARMOR_TEXTURE_RES_MAP.put(\u2603, resourceLocation);
        }
        return resourceLocation;
    }

    protected abstract void initArmor();

    protected abstract void setModelPartVisible(T var1, int var2);
}

