/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.texture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TextureCompass
extends TextureAtlasSprite {
    public double currentAngle;
    public double angleDelta;
    public static String locationSprite;

    public TextureCompass(String string) {
        super(string);
        locationSprite = string;
    }

    @Override
    public void updateAnimation() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld != null && minecraft.thePlayer != null) {
            this.updateCompass(minecraft.theWorld, minecraft.thePlayer.posX, minecraft.thePlayer.posZ, minecraft.thePlayer.rotationYaw, false, false);
        } else {
            this.updateCompass(null, 0.0, 0.0, 0.0, true, false);
        }
    }

    public void updateCompass(World world, double d, double d2, double d3, boolean bl, boolean bl2) {
        if (this.framesTextureData.isEmpty()) {
            return;
        }
        double \u26034 = 0.0;
        if (world != null && !bl) {
            BlockPos blockPos = world.getSpawnPoint();
            double \u26032 = (double)blockPos.getX() - d;
            double \u26033 = (double)blockPos.getZ() - d2;
            \u26034 = -(((d3 %= 360.0) - 90.0) * Math.PI / 180.0 - Math.atan2(\u26033, \u26032));
            if (!world.provider.isSurfaceWorld()) {
                \u26034 = Math.random() * 3.1415927410125732 * 2.0;
            }
        }
        if (bl2) {
            this.currentAngle = \u26034;
        } else {
            double d4;
            for (d4 = \u26034 - this.currentAngle; d4 < -Math.PI; d4 += Math.PI * 2) {
            }
            while (d4 >= Math.PI) {
                d4 -= Math.PI * 2;
            }
            d4 = MathHelper.clamp_double(d4, -1.0, 1.0);
            this.angleDelta += d4 * 0.1;
            this.angleDelta *= 0.8;
            this.currentAngle += this.angleDelta;
        }
        int n = (int)((this.currentAngle / (Math.PI * 2) + 1.0) * (double)this.framesTextureData.size()) % this.framesTextureData.size();
        while (n < 0) {
            n = (n + this.framesTextureData.size()) % this.framesTextureData.size();
        }
        if (n != this.frameCounter) {
            this.frameCounter = n;
            TextureUtil.uploadTextureMipmap((int[][])this.framesTextureData.get(this.frameCounter), this.width, this.height, this.originX, this.originY, false, false);
        }
    }
}

