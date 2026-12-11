/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.commons.io.IOUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class TextureUtil {
    private static final Logger logger = LogManager.getLogger();
    private static final IntBuffer dataBuffer = GLAllocation.createDirectIntBuffer(0x400000);
    public static final DynamicTexture missingTexture = new DynamicTexture(16, 16);
    public static final int[] missingTextureData = missingTexture.getTextureData();
    private static final int[] mipmapBuffer;

    public static int glGenTextures() {
        return GlStateManager.generateTexture();
    }

    public static void deleteTexture(int n) {
        GlStateManager.deleteTexture(n);
    }

    public static int uploadTextureImage(int n, BufferedImage bufferedImage) {
        return TextureUtil.uploadTextureImageAllocate(n, bufferedImage, false, false);
    }

    public static void uploadTexture(int n, int[] nArray, int n2, int n3) {
        TextureUtil.bindTexture(n);
        TextureUtil.uploadTextureSub(0, nArray, n2, n3, 0, 0, false, false, false);
    }

    public static int[][] generateMipmapData(int n, int n2, int[][] nArray) {
        int[][] nArrayArray = new int[n + 1][];
        nArrayArray[0] = nArray[0];
        if (n > 0) {
            int n3;
            boolean bl = false;
            for (n3 = 0; n3 < nArray.length; ++n3) {
                if (nArray[0][n3] >> 24 != 0) continue;
                bl = true;
                break;
            }
            for (n3 = 1; n3 <= n; ++n3) {
                int[] nArray2;
                if (nArray[n3] != null) {
                    nArrayArray[n3] = nArray[n3];
                    continue;
                }
                int[] nArray3 = nArrayArray[n3 - 1];
                nArray2 = new int[nArray3.length >> 2];
                int \u26032 = n2 >> n3;
                int \u26033 = nArray2.length / \u26032;
                int \u26034 = \u26032 << 1;
                for (int i = 0; i < \u26032; ++i) {
                    for (\u2603 = 0; \u2603 < \u26033; ++\u2603) {
                        \u2603 = 2 * (i + \u2603 * \u26034);
                        nArray2[i + \u2603 * \u26032] = TextureUtil.blendColors(nArray3[\u2603 + 0], nArray3[\u2603 + 1], nArray3[\u2603 + 0 + \u26034], nArray3[\u2603 + 1 + \u26034], bl);
                    }
                }
                nArrayArray[n3] = nArray2;
            }
        }
        return nArrayArray;
    }

    private static int blendColors(int n5, int n2, int n3, int n4, boolean bl) {
        int n5;
        if (!bl) {
            int n6 = TextureUtil.blendColorComponent(n5, n2, n3, n4, 24);
            \u2603 = TextureUtil.blendColorComponent(n5, n2, n3, n4, 16);
            \u2603 = TextureUtil.blendColorComponent(n5, n2, n3, n4, 8);
            \u2603 = TextureUtil.blendColorComponent(n5, n2, n3, n4, 0);
            return n6 << 24 | \u2603 << 16 | \u2603 << 8 | \u2603;
        }
        TextureUtil.mipmapBuffer[0] = n5;
        TextureUtil.mipmapBuffer[1] = n2;
        TextureUtil.mipmapBuffer[2] = n3;
        TextureUtil.mipmapBuffer[3] = n4;
        float \u26032 = 0.0f;
        float \u26033 = 0.0f;
        float \u26034 = 0.0f;
        float \u26035 = 0.0f;
        for (\u2603 = 0; \u2603 < 4; ++\u2603) {
            if (mipmapBuffer[\u2603] >> 24 == 0) continue;
            \u26032 += (float)Math.pow((float)(mipmapBuffer[\u2603] >> 24 & 0xFF) / 255.0f, 2.2);
            \u26033 += (float)Math.pow((float)(mipmapBuffer[\u2603] >> 16 & 0xFF) / 255.0f, 2.2);
            \u26034 += (float)Math.pow((float)(mipmapBuffer[\u2603] >> 8 & 0xFF) / 255.0f, 2.2);
            \u26035 += (float)Math.pow((float)(mipmapBuffer[\u2603] >> 0 & 0xFF) / 255.0f, 2.2);
        }
        \u2603 = (int)(Math.pow(\u26032 /= 4.0f, 0.45454545454545453) * 255.0);
        \u2603 = (int)(Math.pow(\u26033 /= 4.0f, 0.45454545454545453) * 255.0);
        \u2603 = (int)(Math.pow(\u26034 /= 4.0f, 0.45454545454545453) * 255.0);
        \u2603 = (int)(Math.pow(\u26035 /= 4.0f, 0.45454545454545453) * 255.0);
        if (\u2603 < 96) {
            \u2603 = 0;
        }
        return \u2603 << 24 | \u2603 << 16 | \u2603 << 8 | \u2603;
    }

    private static int blendColorComponent(int n, int n2, int n3, int n4, int n5) {
        float f = (float)Math.pow((float)(n >> n5 & 0xFF) / 255.0f, 2.2);
        \u2603 = (float)Math.pow((float)(n2 >> n5 & 0xFF) / 255.0f, 2.2);
        \u2603 = (float)Math.pow((float)(n3 >> n5 & 0xFF) / 255.0f, 2.2);
        \u2603 = (float)Math.pow((float)(n4 >> n5 & 0xFF) / 255.0f, 2.2);
        \u2603 = (float)Math.pow((double)(f + \u2603 + \u2603 + \u2603) * 0.25, 0.45454545454545453);
        return (int)((double)\u2603 * 255.0);
    }

    public static void uploadTextureMipmap(int[][] nArray, int n, int n2, int n3, int n4, boolean bl, boolean bl2) {
        for (int i = 0; i < nArray.length; ++i) {
            int[] nArray2 = nArray[i];
            TextureUtil.uploadTextureSub(i, nArray2, n >> i, n2 >> i, n3 >> i, n4 >> i, bl, bl2, nArray.length > 1);
        }
    }

    private static void uploadTextureSub(int n, int[] nArray, int n2, int n3, int n4, int n5, boolean bl, boolean bl2, boolean bl3) {
        int n6 = 0x400000 / n2;
        TextureUtil.setTextureBlurMipmap(bl, bl3);
        TextureUtil.setTextureClamped(bl2);
        for (\u2603 = 0; \u2603 < n2 * n3; \u2603 += n2 * \u2603) {
            \u2603 = \u2603 / n2;
            \u2603 = Math.min(n6, n3 - \u2603);
            \u2603 = n2 * \u2603;
            TextureUtil.copyToBufferPos(nArray, \u2603, \u2603);
            GL11.glTexSubImage2D((int)3553, (int)n, (int)n4, (int)(n5 + \u2603), (int)n2, (int)\u2603, (int)32993, (int)33639, (IntBuffer)dataBuffer);
        }
    }

    public static int uploadTextureImageAllocate(int n, BufferedImage bufferedImage, boolean bl, boolean bl2) {
        TextureUtil.allocateTexture(n, bufferedImage.getWidth(), bufferedImage.getHeight());
        return TextureUtil.uploadTextureImageSub(n, bufferedImage, 0, 0, bl, bl2);
    }

    public static void allocateTexture(int n, int n2, int n3) {
        TextureUtil.allocateTextureImpl(n, 0, n2, n3);
    }

    public static void allocateTextureImpl(int n, int n2, int n3, int n4) {
        TextureUtil.deleteTexture(n);
        TextureUtil.bindTexture(n);
        if (n2 >= 0) {
            GL11.glTexParameteri((int)3553, (int)33085, (int)n2);
            GL11.glTexParameterf((int)3553, (int)33082, (float)0.0f);
            GL11.glTexParameterf((int)3553, (int)33083, (float)n2);
            GL11.glTexParameterf((int)3553, (int)34049, (float)0.0f);
        }
        for (\u2603 = 0; \u2603 <= n2; ++\u2603) {
            GL11.glTexImage2D((int)3553, (int)\u2603, (int)6408, (int)(n3 >> \u2603), (int)(n4 >> \u2603), (int)0, (int)32993, (int)33639, (IntBuffer)null);
        }
    }

    public static int uploadTextureImageSub(int n, BufferedImage bufferedImage, int n2, int n3, boolean bl, boolean bl2) {
        TextureUtil.bindTexture(n);
        TextureUtil.uploadTextureImageSubImpl(bufferedImage, n2, n3, bl, bl2);
        return n;
    }

    private static void uploadTextureImageSubImpl(BufferedImage bufferedImage, int n, int n2, boolean bl, boolean bl2) {
        int n3 = bufferedImage.getWidth();
        \u2603 = bufferedImage.getHeight();
        \u2603 = 0x400000 / n3;
        int[] \u26032 = new int[\u2603 * n3];
        TextureUtil.setTextureBlurred(bl);
        TextureUtil.setTextureClamped(bl2);
        for (\u2603 = 0; \u2603 < n3 * \u2603; \u2603 += n3 * \u2603) {
            \u2603 = \u2603 / n3;
            \u2603 = Math.min(\u2603, \u2603 - \u2603);
            \u2603 = n3 * \u2603;
            bufferedImage.getRGB(0, \u2603, n3, \u2603, \u26032, 0, n3);
            TextureUtil.copyToBuffer(\u26032, \u2603);
            GL11.glTexSubImage2D((int)3553, (int)0, (int)n, (int)(n2 + \u2603), (int)n3, (int)\u2603, (int)32993, (int)33639, (IntBuffer)dataBuffer);
        }
    }

    private static void setTextureClamped(boolean bl) {
        if (bl) {
            GL11.glTexParameteri((int)3553, (int)10242, (int)10496);
            GL11.glTexParameteri((int)3553, (int)10243, (int)10496);
        } else {
            GL11.glTexParameteri((int)3553, (int)10242, (int)10497);
            GL11.glTexParameteri((int)3553, (int)10243, (int)10497);
        }
    }

    private static void setTextureBlurred(boolean bl) {
        TextureUtil.setTextureBlurMipmap(bl, false);
    }

    private static void setTextureBlurMipmap(boolean bl, boolean bl2) {
        if (bl) {
            GL11.glTexParameteri((int)3553, (int)10241, (int)(bl2 ? 9987 : 9729));
            GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        } else {
            GL11.glTexParameteri((int)3553, (int)10241, (int)(bl2 ? 9986 : 9728));
            GL11.glTexParameteri((int)3553, (int)10240, (int)9728);
        }
    }

    private static void copyToBuffer(int[] nArray, int n) {
        TextureUtil.copyToBufferPos(nArray, 0, n);
    }

    private static void copyToBufferPos(int[] nArray, int n, int n2) {
        int[] nArray2 = nArray;
        if (Minecraft.getMinecraft().gameSettings.anaglyph) {
            nArray2 = TextureUtil.updateAnaglyph(nArray);
        }
        dataBuffer.clear();
        dataBuffer.put(nArray2, n, n2);
        dataBuffer.position(0).limit(n2);
    }

    static void bindTexture(int n) {
        GlStateManager.bindTexture(n);
    }

    public static int[] readImageData(IResourceManager iResourceManager, ResourceLocation resourceLocation) throws IOException {
        BufferedImage bufferedImage = TextureUtil.readBufferedImage(iResourceManager.getResource(resourceLocation).getInputStream());
        int \u26032 = bufferedImage.getWidth();
        int \u26033 = bufferedImage.getHeight();
        int[] \u26034 = new int[\u26032 * \u26033];
        bufferedImage.getRGB(0, 0, \u26032, \u26033, \u26034, 0, \u26032);
        return \u26034;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static BufferedImage readBufferedImage(InputStream inputStream) throws IOException {
        try {
            BufferedImage bufferedImage = ImageIO.read(inputStream);
            return bufferedImage;
        }
        finally {
            IOUtils.closeQuietly((InputStream)inputStream);
        }
    }

    public static int[] updateAnaglyph(int[] nArray) {
        int[] nArray2;
        nArray2 = new int[nArray.length];
        for (int i = 0; i < nArray.length; ++i) {
            nArray2[i] = TextureUtil.anaglyphColor(nArray[i]);
        }
        return nArray2;
    }

    public static int anaglyphColor(int n) {
        \u2603 = n >> 24 & 0xFF;
        \u2603 = n >> 16 & 0xFF;
        \u2603 = n >> 8 & 0xFF;
        \u2603 = n & 0xFF;
        \u2603 = (\u2603 * 30 + \u2603 * 59 + \u2603 * 11) / 100;
        \u2603 = (\u2603 * 30 + \u2603 * 70) / 100;
        \u2603 = (\u2603 * 30 + \u2603 * 70) / 100;
        return \u2603 << 24 | \u2603 << 16 | \u2603 << 8 | \u2603;
    }

    public static void processPixelValues(int[] nArray, int n, int n2) {
        int[] nArray2 = new int[n];
        int \u26032 = n2 / 2;
        for (int i = 0; i < \u26032; ++i) {
            System.arraycopy(nArray, i * n, nArray2, 0, n);
            System.arraycopy(nArray, (n2 - 1 - i) * n, nArray, i * n, n);
            System.arraycopy(nArray2, 0, nArray, (n2 - 1 - i) * n, n);
        }
    }

    static {
        int n = -16777216;
        \u2603 = -524040;
        int[] \u26032 = new int[]{-524040, -524040, -524040, -524040, -524040, -524040, -524040, -524040};
        int[] \u26033 = new int[]{-16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216, -16777216};
        \u2603 = \u26032.length;
        for (\u2603 = 0; \u2603 < 16; ++\u2603) {
            System.arraycopy(\u2603 < \u2603 ? \u26032 : \u26033, 0, missingTextureData, 16 * \u2603, \u2603);
            System.arraycopy(\u2603 < \u2603 ? \u26033 : \u26032, 0, missingTextureData, 16 * \u2603 + \u2603, \u2603);
        }
        missingTexture.updateDynamicTexture();
        mipmapBuffer = new int[4];
    }
}

