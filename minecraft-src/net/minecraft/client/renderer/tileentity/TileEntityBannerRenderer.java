/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.client.renderer.tileentity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBanner;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.LayeredColorMaskTexture;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class TileEntityBannerRenderer
extends TileEntitySpecialRenderer<TileEntityBanner> {
    private static final Map<String, TimedBannerTexture> DESIGNS = Maps.newHashMap();
    private static final ResourceLocation BANNERTEXTURES = new ResourceLocation("textures/entity/banner_base.png");
    private ModelBanner bannerModel = new ModelBanner();

    @Override
    public void renderTileEntityAt(TileEntityBanner tileEntityBanner, double d, double d2, double d3, float f, int n) {
        float \u26035;
        boolean bl = tileEntityBanner.getWorld() != null;
        \u2603 = !bl || tileEntityBanner.getBlockType() == Blocks.standing_banner;
        int \u26032 = bl ? tileEntityBanner.getBlockMetadata() : 0;
        long \u26033 = bl ? tileEntityBanner.getWorld().getTotalWorldTime() : 0L;
        GlStateManager.pushMatrix();
        float \u26034 = 0.6666667f;
        if (\u2603) {
            GlStateManager.translate((float)d + 0.5f, (float)d2 + 0.75f * \u26034, (float)d3 + 0.5f);
            float f2 = (float)(\u26032 * 360) / 16.0f;
            GlStateManager.rotate(-f2, 0.0f, 1.0f, 0.0f);
            this.bannerModel.bannerStand.showModel = true;
        } else {
            int n2 = \u26032;
            \u26035 = 0.0f;
            if (n2 == 2) {
                \u26035 = 180.0f;
            }
            if (n2 == 4) {
                \u26035 = 90.0f;
            }
            if (n2 == 5) {
                \u26035 = -90.0f;
            }
            GlStateManager.translate((float)d + 0.5f, (float)d2 - 0.25f * \u26034, (float)d3 + 0.5f);
            GlStateManager.rotate(-\u26035, 0.0f, 1.0f, 0.0f);
            GlStateManager.translate(0.0f, -0.3125f, -0.4375f);
            this.bannerModel.bannerStand.showModel = false;
        }
        BlockPos blockPos = tileEntityBanner.getPos();
        \u26035 = (float)(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13) + (float)\u26033 + f;
        this.bannerModel.bannerSlate.rotateAngleX = (-0.0125f + 0.01f * MathHelper.cos(\u26035 * (float)Math.PI * 0.02f)) * (float)Math.PI;
        GlStateManager.enableRescaleNormal();
        ResourceLocation \u26036 = this.func_178463_a(tileEntityBanner);
        if (\u26036 != null) {
            this.bindTexture(\u26036);
            GlStateManager.pushMatrix();
            GlStateManager.scale(\u26034, -\u26034, -\u26034);
            this.bannerModel.renderBanner();
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.popMatrix();
    }

    private ResourceLocation func_178463_a(TileEntityBanner tileEntityBanner) {
        String string = tileEntityBanner.getPatternResourceLocation();
        if (string.isEmpty()) {
            return null;
        }
        TimedBannerTexture \u26032 = DESIGNS.get(string);
        if (\u26032 == null) {
            if (DESIGNS.size() >= 256) {
                long l = System.currentTimeMillis();
                Iterator<String> \u26033 = DESIGNS.keySet().iterator();
                while (\u26033.hasNext()) {
                    String string2 = \u26033.next();
                    TimedBannerTexture timedBannerTexture = DESIGNS.get(string2);
                    if (l - timedBannerTexture.systemTime <= 60000L) continue;
                    Minecraft.getMinecraft().getTextureManager().deleteTexture(timedBannerTexture.bannerTexture);
                    \u26033.remove();
                }
                if (DESIGNS.size() >= 256) {
                    return null;
                }
            }
            List<TileEntityBanner.EnumBannerPattern> list = tileEntityBanner.getPatternList();
            List<EnumDyeColor> \u26035 = tileEntityBanner.getColorList();
            ArrayList arrayList = Lists.newArrayList();
            for (TileEntityBanner.EnumBannerPattern enumBannerPattern : list) {
                arrayList.add("textures/entity/banner/" + enumBannerPattern.getPatternName() + ".png");
            }
            \u26032 = new TimedBannerTexture();
            \u26032.bannerTexture = new ResourceLocation(string);
            Minecraft.getMinecraft().getTextureManager().loadTexture(\u26032.bannerTexture, new LayeredColorMaskTexture(BANNERTEXTURES, arrayList, \u26035));
            DESIGNS.put(string, \u26032);
        }
        \u26032.systemTime = System.currentTimeMillis();
        return \u26032.bannerTexture;
    }

    static class TimedBannerTexture {
        public long systemTime;
        public ResourceLocation bannerTexture;

        private TimedBannerTexture() {
        }
    }
}

