/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.client.renderer.texture.TextureClock;
import net.minecraft.client.renderer.texture.TextureCompass;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.data.AnimationFrame;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;

public class TextureAtlasSprite {
    private final String iconName;
    protected List<int[][]> framesTextureData = Lists.newArrayList();
    protected int[][] interpolatedFrameData;
    private AnimationMetadataSection animationMetadata;
    protected boolean rotated;
    protected int originX;
    protected int originY;
    protected int width;
    protected int height;
    private float minU;
    private float maxU;
    private float minV;
    private float maxV;
    protected int frameCounter;
    protected int tickCounter;
    private static String locationNameClock = "builtin/clock";
    private static String locationNameCompass = "builtin/compass";

    protected TextureAtlasSprite(String string) {
        this.iconName = string;
    }

    protected static TextureAtlasSprite makeAtlasSprite(ResourceLocation resourceLocation) {
        String string = resourceLocation.toString();
        if (locationNameClock.equals(string)) {
            return new TextureClock(string);
        }
        if (locationNameCompass.equals(string)) {
            return new TextureCompass(string);
        }
        return new TextureAtlasSprite(string);
    }

    public static void setLocationNameClock(String string) {
        locationNameClock = string;
    }

    public static void setLocationNameCompass(String string) {
        locationNameCompass = string;
    }

    public void initSprite(int n, int n2, int n3, int n4, boolean bl) {
        this.originX = n3;
        this.originY = n4;
        this.rotated = bl;
        float f = (float)((double)0.01f / (double)n);
        \u2603 = (float)((double)0.01f / (double)n2);
        this.minU = (float)n3 / (float)((double)n) + f;
        this.maxU = (float)(n3 + this.width) / (float)((double)n) - f;
        this.minV = (float)n4 / (float)n2 + \u2603;
        this.maxV = (float)(n4 + this.height) / (float)n2 - \u2603;
    }

    public void copyFrom(TextureAtlasSprite textureAtlasSprite) {
        this.originX = textureAtlasSprite.originX;
        this.originY = textureAtlasSprite.originY;
        this.width = textureAtlasSprite.width;
        this.height = textureAtlasSprite.height;
        this.rotated = textureAtlasSprite.rotated;
        this.minU = textureAtlasSprite.minU;
        this.maxU = textureAtlasSprite.maxU;
        this.minV = textureAtlasSprite.minV;
        this.maxV = textureAtlasSprite.maxV;
    }

    public int getOriginX() {
        return this.originX;
    }

    public int getOriginY() {
        return this.originY;
    }

    public int getIconWidth() {
        return this.width;
    }

    public int getIconHeight() {
        return this.height;
    }

    public float getMinU() {
        return this.minU;
    }

    public float getMaxU() {
        return this.maxU;
    }

    public float getInterpolatedU(double d) {
        float f = this.maxU - this.minU;
        return this.minU + f * (float)d / 16.0f;
    }

    public float getMinV() {
        return this.minV;
    }

    public float getMaxV() {
        return this.maxV;
    }

    public float getInterpolatedV(double d) {
        float f = this.maxV - this.minV;
        return this.minV + f * ((float)d / 16.0f);
    }

    public String getIconName() {
        return this.iconName;
    }

    public void updateAnimation() {
        ++this.tickCounter;
        if (this.tickCounter >= this.animationMetadata.getFrameTimeSingle(this.frameCounter)) {
            int n = this.animationMetadata.getFrameIndex(this.frameCounter);
            \u2603 = this.animationMetadata.getFrameCount() == 0 ? this.framesTextureData.size() : this.animationMetadata.getFrameCount();
            this.frameCounter = (this.frameCounter + 1) % \u2603;
            this.tickCounter = 0;
            \u2603 = this.animationMetadata.getFrameIndex(this.frameCounter);
            if (n != \u2603 && \u2603 >= 0 && \u2603 < this.framesTextureData.size()) {
                TextureUtil.uploadTextureMipmap(this.framesTextureData.get(\u2603), this.width, this.height, this.originX, this.originY, false, false);
            }
        } else if (this.animationMetadata.isInterpolate()) {
            this.updateAnimationInterpolated();
        }
    }

    private void updateAnimationInterpolated() {
        double d = 1.0 - (double)this.tickCounter / (double)this.animationMetadata.getFrameTimeSingle(this.frameCounter);
        int \u26032 = this.animationMetadata.getFrameIndex(this.frameCounter);
        if (\u26032 != (\u2603 = this.animationMetadata.getFrameIndex((this.frameCounter + 1) % (\u2603 = this.animationMetadata.getFrameCount() == 0 ? this.framesTextureData.size() : this.animationMetadata.getFrameCount()))) && \u2603 >= 0 && \u2603 < this.framesTextureData.size()) {
            int[][] nArray = this.framesTextureData.get(\u26032);
            \u2603 = this.framesTextureData.get(\u2603);
            if (this.interpolatedFrameData == null || this.interpolatedFrameData.length != nArray.length) {
                this.interpolatedFrameData = new int[nArray.length][];
            }
            for (int i = 0; i < nArray.length; ++i) {
                if (this.interpolatedFrameData[i] == null) {
                    this.interpolatedFrameData[i] = new int[nArray[i].length];
                }
                if (i >= \u2603.length || \u2603[i].length != nArray[i].length) continue;
                for (\u2603 = 0; \u2603 < nArray[i].length; ++\u2603) {
                    \u2603 = nArray[i][\u2603];
                    \u2603 = \u2603[i][\u2603];
                    \u2603 = (int)((double)((\u2603 & 0xFF0000) >> 16) * d + (double)((\u2603 & 0xFF0000) >> 16) * (1.0 - d));
                    \u2603 = (int)((double)((\u2603 & 0xFF00) >> 8) * d + (double)((\u2603 & 0xFF00) >> 8) * (1.0 - d));
                    \u2603 = (int)((double)(\u2603 & 0xFF) * d + (double)(\u2603 & 0xFF) * (1.0 - d));
                    this.interpolatedFrameData[i][\u2603] = \u2603 & 0xFF000000 | \u2603 << 16 | \u2603 << 8 | \u2603;
                }
            }
            TextureUtil.uploadTextureMipmap(this.interpolatedFrameData, this.width, this.height, this.originX, this.originY, false, false);
        }
    }

    public int[][] getFrameTextureData(int n) {
        return this.framesTextureData.get(n);
    }

    public int getFrameCount() {
        return this.framesTextureData.size();
    }

    public void setIconWidth(int n) {
        this.width = n;
    }

    public void setIconHeight(int n) {
        this.height = n;
    }

    public void loadSprite(BufferedImage[] bufferedImageArray, AnimationMetadataSection animationMetadataSection2) throws IOException {
        AnimationMetadataSection animationMetadataSection2;
        this.resetSprite();
        int n = bufferedImageArray[0].getWidth();
        \u2603 = bufferedImageArray[0].getHeight();
        this.width = n;
        this.height = \u2603;
        int[][] \u26032 = new int[bufferedImageArray.length][];
        for (n2 = 0; n2 < bufferedImageArray.length; ++n2) {
            BufferedImage bufferedImage = bufferedImageArray[n2];
            if (bufferedImage == null) continue;
            if (n2 > 0 && (bufferedImage.getWidth() != n >> n2 || bufferedImage.getHeight() != \u2603 >> n2)) {
                throw new RuntimeException(String.format("Unable to load miplevel: %d, image is size: %dx%d, expected %dx%d", n2, bufferedImage.getWidth(), bufferedImage.getHeight(), n >> n2, \u2603 >> n2));
            }
            \u26032[n2] = new int[bufferedImage.getWidth() * bufferedImage.getHeight()];
            bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), \u26032[n2], 0, bufferedImage.getWidth());
        }
        if (animationMetadataSection2 == null) {
            if (\u2603 != n) {
                throw new RuntimeException("broken aspect ratio and not an animation");
            }
            this.framesTextureData.add(\u26032);
        } else {
            int n2 = \u2603 / n;
            \u2603 = n;
            \u2603 = n;
            this.height = this.width;
            if (animationMetadataSection2.getFrameCount() > 0) {
                for (int n3 : animationMetadataSection2.getFrameIndexSet()) {
                    if (n3 >= n2) {
                        throw new RuntimeException("invalid frameindex " + n3);
                    }
                    this.allocateFrameTextureData(n3);
                    this.framesTextureData.set(n3, TextureAtlasSprite.getFrameTextureData(\u26032, \u2603, \u2603, n3));
                }
                this.animationMetadata = animationMetadataSection2;
            } else {
                ArrayList arrayList = Lists.newArrayList();
                for (int i = 0; i < n2; ++i) {
                    this.framesTextureData.add(TextureAtlasSprite.getFrameTextureData(\u26032, \u2603, \u2603, i));
                    arrayList.add(new AnimationFrame(i, -1));
                }
                this.animationMetadata = new AnimationMetadataSection(arrayList, this.width, this.height, animationMetadataSection2.getFrameTime(), animationMetadataSection2.isInterpolate());
            }
        }
    }

    public void generateMipmaps(int n) {
        ArrayList arrayList = Lists.newArrayList();
        for (int i = 0; i < this.framesTextureData.size(); ++i) {
            final int[][] nArray = this.framesTextureData.get(i);
            if (nArray == null) continue;
            try {
                arrayList.add(TextureUtil.generateMipmapData(n, this.width, nArray));
                continue;
            }
            catch (Throwable \u26032) {
                CrashReport crashReport = CrashReport.makeCrashReport(\u26032, "Generating mipmaps for frame");
                CrashReportCategory \u26033 = crashReport.makeCategory("Frame being iterated");
                \u26033.addCrashSection("Frame index", i);
                \u26033.addCrashSectionCallable("Frame sizes", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        StringBuilder stringBuilder = new StringBuilder();
                        for (int[] nArray2 : nArray) {
                            if (stringBuilder.length() > 0) {
                                stringBuilder.append(", ");
                            }
                            stringBuilder.append(nArray2 == null ? "null" : Integer.valueOf(nArray2.length));
                        }
                        return stringBuilder.toString();
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                throw new ReportedException(crashReport);
            }
        }
        this.setFramesTextureData(arrayList);
    }

    private void allocateFrameTextureData(int n) {
        if (this.framesTextureData.size() > n) {
            return;
        }
        for (\u2603 = this.framesTextureData.size(); \u2603 <= n; ++\u2603) {
            this.framesTextureData.add(null);
        }
    }

    private static int[][] getFrameTextureData(int[][] nArray, int n, int n2, int n3) {
        int[][] nArrayArray = new int[nArray.length][];
        for (int i = 0; i < nArray.length; ++i) {
            int[] nArray2 = nArray[i];
            if (nArray2 == null) continue;
            nArrayArray[i] = new int[(n >> i) * (n2 >> i)];
            System.arraycopy(nArray2, n3 * nArrayArray[i].length, nArrayArray[i], 0, nArrayArray[i].length);
        }
        return nArrayArray;
    }

    public void clearFramesTextureData() {
        this.framesTextureData.clear();
    }

    public boolean hasAnimationMetadata() {
        return this.animationMetadata != null;
    }

    public void setFramesTextureData(List<int[][]> list) {
        this.framesTextureData = list;
    }

    private void resetSprite() {
        this.animationMetadata = null;
        this.setFramesTextureData(Lists.newArrayList());
        this.frameCounter = 0;
        this.tickCounter = 0;
    }

    public String toString() {
        return "TextureAtlasSprite{name='" + this.iconName + '\'' + ", frameCount=" + this.framesTextureData.size() + ", rotated=" + this.rotated + ", x=" + this.originX + ", y=" + this.originY + ", height=" + this.height + ", width=" + this.width + ", u0=" + this.minU + ", u1=" + this.maxU + ", v0=" + this.minV + ", v1=" + this.maxV + '}';
    }
}

