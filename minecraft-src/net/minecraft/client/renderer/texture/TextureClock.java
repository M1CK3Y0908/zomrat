/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.texture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.util.MathHelper;

public class TextureClock
extends TextureAtlasSprite {
    private double currentAngle;
    private double angleDelta;

    public TextureClock(String string) {
        super(string);
    }

    @Override
    public void updateAnimation() {
        double d;
        if (this.framesTextureData.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        double \u26032 = 0.0;
        if (minecraft.theWorld != null && minecraft.thePlayer != null) {
            \u26032 = minecraft.theWorld.getCelestialAngle(1.0f);
            if (!minecraft.theWorld.provider.isSurfaceWorld()) {
                \u26032 = Math.random();
            }
        }
        for (d = \u26032 - this.currentAngle; d < -0.5; d += 1.0) {
        }
        while (d >= 0.5) {
            d -= 1.0;
        }
        d = MathHelper.clamp_double(d, -1.0, 1.0);
        this.angleDelta += d * 0.1;
        this.angleDelta *= 0.8;
        this.currentAngle += this.angleDelta;
        int \u26033 = (int)((this.currentAngle + 1.0) * (double)this.framesTextureData.size()) % this.framesTextureData.size();
        while (\u26033 < 0) {
            \u26033 = (\u26033 + this.framesTextureData.size()) % this.framesTextureData.size();
        }
        if (\u26033 != this.frameCounter) {
            this.frameCounter = \u26033;
            TextureUtil.uploadTextureMipmap((int[][])this.framesTextureData.get(this.frameCounter), this.width, this.height, this.originX, this.originY, false, false);
        }
    }
}

