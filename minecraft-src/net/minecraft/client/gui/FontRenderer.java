/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.ibm.icu.text.ArabicShaping
 *  com.ibm.icu.text.ArabicShapingException
 *  com.ibm.icu.text.Bidi
 *  org.apache.commons.io.IOUtils
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.gui;

import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;

public class FontRenderer
implements IResourceManagerReloadListener {
    private static final ResourceLocation[] unicodePageLocations = new ResourceLocation[256];
    private int[] charWidth = new int[256];
    public int FONT_HEIGHT = 9;
    public Random fontRandom = new Random();
    private byte[] glyphWidth = new byte[65536];
    private int[] colorCode = new int[32];
    private final ResourceLocation locationFontTexture;
    private final TextureManager renderEngine;
    private float posX;
    private float posY;
    private boolean unicodeFlag;
    private boolean bidiFlag;
    private float red;
    private float blue;
    private float green;
    private float alpha;
    private int textColor;
    private boolean randomStyle;
    private boolean boldStyle;
    private boolean italicStyle;
    private boolean underlineStyle;
    private boolean strikethroughStyle;

    public FontRenderer(GameSettings gameSettings, ResourceLocation resourceLocation, TextureManager textureManager, boolean bl) {
        this.locationFontTexture = resourceLocation;
        this.renderEngine = textureManager;
        this.unicodeFlag = bl;
        textureManager.bindTexture(this.locationFontTexture);
        for (int i = 0; i < 32; ++i) {
            \u2603 = (i >> 3 & 1) * 85;
            \u2603 = (i >> 2 & 1) * 170 + \u2603;
            \u2603 = (i >> 1 & 1) * 170 + \u2603;
            \u2603 = (i >> 0 & 1) * 170 + \u2603;
            if (i == 6) {
                \u2603 += 85;
            }
            if (gameSettings.anaglyph) {
                \u2603 = (\u2603 * 30 + \u2603 * 59 + \u2603 * 11) / 100;
                \u2603 = (\u2603 * 30 + \u2603 * 70) / 100;
                \u2603 = (\u2603 * 30 + \u2603 * 70) / 100;
                \u2603 = \u2603;
                \u2603 = \u2603;
                \u2603 = \u2603;
            }
            if (i >= 16) {
                \u2603 /= 4;
                \u2603 /= 4;
                \u2603 /= 4;
            }
            this.colorCode[i] = (\u2603 & 0xFF) << 16 | (\u2603 & 0xFF) << 8 | \u2603 & 0xFF;
        }
        this.readGlyphSizes();
    }

    @Override
    public void onResourceManagerReload(IResourceManager iResourceManager) {
        this.readFontTexture();
    }

    private void readFontTexture() {
        try {
            BufferedImage bufferedImage = TextureUtil.readBufferedImage(Minecraft.getMinecraft().getResourceManager().getResource(this.locationFontTexture).getInputStream());
        }
        catch (IOException iOException) {
            throw new RuntimeException(iOException);
        }
        int n = bufferedImage.getWidth();
        \u2603 = bufferedImage.getHeight();
        int[] \u26032 = new int[n * \u2603];
        bufferedImage.getRGB(0, 0, n, \u2603, \u26032, 0, n);
        \u2603 = \u2603 / 16;
        \u2603 = n / 16;
        \u2603 = 1;
        float \u26033 = 8.0f / (float)\u2603;
        for (\u2603 = 0; \u2603 < 256; ++\u2603) {
            int n2;
            \u2603 = \u2603 % 16;
            \u2603 = \u2603 / 16;
            if (\u2603 == 32) {
                this.charWidth[\u2603] = 3 + \u2603;
            }
            for (n2 = \u2603 - 1; n2 >= 0; --n2) {
                \u2603 = \u2603 * \u2603 + n2;
                boolean bl = true;
                for (int i = 0; i < \u2603 && bl; ++i) {
                    \u2603 = (\u2603 * \u2603 + i) * n;
                    if ((\u26032[\u2603 + \u2603] >> 24 & 0xFF) == 0) continue;
                    bl = false;
                }
                if (!bl) break;
            }
            this.charWidth[\u2603] = (int)(0.5 + (double)((float)(++n2) * \u26033)) + \u2603;
        }
    }

    private void readGlyphSizes() {
        InputStream inputStream = null;
        try {
            inputStream = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation("font/glyph_sizes.bin")).getInputStream();
            inputStream.read(this.glyphWidth);
        }
        catch (IOException \u26032) {
            try {
                throw new RuntimeException(\u26032);
            }
            catch (Throwable throwable) {
                IOUtils.closeQuietly(inputStream);
                throw throwable;
            }
        }
        IOUtils.closeQuietly((InputStream)inputStream);
    }

    private float renderChar(char c, boolean bl) {
        if (c == ' ') {
            return 4.0f;
        }
        int n = "\u00c0\u00c1\u00c2\u00c8\u00ca\u00cb\u00cd\u00d3\u00d4\u00d5\u00da\u00df\u00e3\u00f5\u011f\u0130\u0131\u0152\u0153\u015e\u015f\u0174\u0175\u017e\u0207\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000\u00c7\u00fc\u00e9\u00e2\u00e4\u00e0\u00e5\u00e7\u00ea\u00eb\u00e8\u00ef\u00ee\u00ec\u00c4\u00c5\u00c9\u00e6\u00c6\u00f4\u00f6\u00f2\u00fb\u00f9\u00ff\u00d6\u00dc\u00f8\u00a3\u00d8\u00d7\u0192\u00e1\u00ed\u00f3\u00fa\u00f1\u00d1\u00aa\u00ba\u00bf\u00ae\u00ac\u00bd\u00bc\u00a1\u00ab\u00bb\u2591\u2592\u2593\u2502\u2524\u2561\u2562\u2556\u2555\u2563\u2551\u2557\u255d\u255c\u255b\u2510\u2514\u2534\u252c\u251c\u2500\u253c\u255e\u255f\u255a\u2554\u2569\u2566\u2560\u2550\u256c\u2567\u2568\u2564\u2565\u2559\u2558\u2552\u2553\u256b\u256a\u2518\u250c\u2588\u2584\u258c\u2590\u2580\u03b1\u03b2\u0393\u03c0\u03a3\u03c3\u03bc\u03c4\u03a6\u0398\u03a9\u03b4\u221e\u2205\u2208\u2229\u2261\u00b1\u2265\u2264\u2320\u2321\u00f7\u2248\u00b0\u2219\u00b7\u221a\u207f\u00b2\u25a0\u0000".indexOf(c);
        if (n != -1 && !this.unicodeFlag) {
            return this.renderDefaultChar(n, bl);
        }
        return this.renderUnicodeChar(c, bl);
    }

    private float renderDefaultChar(int n, boolean bl) {
        int n2 = n % 16 * 8;
        \u2603 = n / 16 * 8;
        boolean \u26032 = bl;
        this.renderEngine.bindTexture(this.locationFontTexture);
        \u2603 = this.charWidth[n];
        float \u26033 = (float)\u2603 - 0.01f;
        GL11.glBegin((int)5);
        GL11.glTexCoord2f((float)((float)n2 / 128.0f), (float)((float)\u2603 / 128.0f));
        GL11.glVertex3f((float)(this.posX + (float)\u26032), (float)this.posY, (float)0.0f);
        GL11.glTexCoord2f((float)((float)n2 / 128.0f), (float)(((float)\u2603 + 7.99f) / 128.0f));
        GL11.glVertex3f((float)(this.posX - (float)\u26032), (float)(this.posY + 7.99f), (float)0.0f);
        GL11.glTexCoord2f((float)(((float)n2 + \u26033 - 1.0f) / 128.0f), (float)((float)\u2603 / 128.0f));
        GL11.glVertex3f((float)(this.posX + \u26033 - 1.0f + (float)\u26032), (float)this.posY, (float)0.0f);
        GL11.glTexCoord2f((float)(((float)n2 + \u26033 - 1.0f) / 128.0f), (float)(((float)\u2603 + 7.99f) / 128.0f));
        GL11.glVertex3f((float)(this.posX + \u26033 - 1.0f - (float)\u26032), (float)(this.posY + 7.99f), (float)0.0f);
        GL11.glEnd();
        return \u2603;
    }

    private ResourceLocation getUnicodePageLocation(int n) {
        if (unicodePageLocations[n] == null) {
            FontRenderer.unicodePageLocations[n] = new ResourceLocation(String.format("textures/font/unicode_page_%02x.png", n));
        }
        return unicodePageLocations[n];
    }

    private void loadGlyphTexture(int n) {
        this.renderEngine.bindTexture(this.getUnicodePageLocation(n));
    }

    private float renderUnicodeChar(char c, boolean bl) {
        if (this.glyphWidth[c] == 0) {
            return 0.0f;
        }
        int n = c / 256;
        this.loadGlyphTexture(n);
        \u2603 = this.glyphWidth[c] >>> 4;
        \u2603 = this.glyphWidth[c] & 0xF;
        float \u26032 = \u2603;
        float \u26033 = \u2603 + 1;
        float \u26034 = (float)(c % 16 * 16) + \u26032;
        float \u26035 = (c & 0xFF) / 16 * 16;
        float \u26036 = \u26033 - \u26032 - 0.02f;
        float \u26037 = bl ? 1.0f : 0.0f;
        GL11.glBegin((int)5);
        GL11.glTexCoord2f((float)(\u26034 / 256.0f), (float)(\u26035 / 256.0f));
        GL11.glVertex3f((float)(this.posX + \u26037), (float)this.posY, (float)0.0f);
        GL11.glTexCoord2f((float)(\u26034 / 256.0f), (float)((\u26035 + 15.98f) / 256.0f));
        GL11.glVertex3f((float)(this.posX - \u26037), (float)(this.posY + 7.99f), (float)0.0f);
        GL11.glTexCoord2f((float)((\u26034 + \u26036) / 256.0f), (float)(\u26035 / 256.0f));
        GL11.glVertex3f((float)(this.posX + \u26036 / 2.0f + \u26037), (float)this.posY, (float)0.0f);
        GL11.glTexCoord2f((float)((\u26034 + \u26036) / 256.0f), (float)((\u26035 + 15.98f) / 256.0f));
        GL11.glVertex3f((float)(this.posX + \u26036 / 2.0f - \u26037), (float)(this.posY + 7.99f), (float)0.0f);
        GL11.glEnd();
        return (\u26033 - \u26032) / 2.0f + 1.0f;
    }

    public int drawStringWithShadow(String string, float f, float f2, int n) {
        return this.drawString(string, f, f2, n, true);
    }

    public int drawString(String string, int n, int n2, int n3) {
        return this.drawString(string, n, n2, n3, false);
    }

    public int drawString(String string2, float f, float f2, int n, boolean bl) {
        int \u26032;
        GlStateManager.enableAlpha();
        this.resetStyles();
        if (bl) {
            \u26032 = this.renderString(string2, f + 1.0f, f2 + 1.0f, n, true);
            \u26032 = Math.max(\u26032, this.renderString(string2, f, f2, n, false));
        } else {
            String string2;
            \u26032 = this.renderString(string2, f, f2, n, false);
        }
        return \u26032;
    }

    private String bidiReorder(String string2) {
        try {
            Bidi bidi = new Bidi(new ArabicShaping(8).shape(string2), 127);
            bidi.setReorderingMode(0);
            return bidi.writeReordered(2);
        }
        catch (ArabicShapingException arabicShapingException) {
            String string2;
            return string2;
        }
    }

    private void resetStyles() {
        this.randomStyle = false;
        this.boldStyle = false;
        this.italicStyle = false;
        this.underlineStyle = false;
        this.strikethroughStyle = false;
    }

    private void renderStringAtPos(String string, boolean bl) {
        for (int i = 0; i < string.length(); ++i) {
            WorldRenderer \u26034;
            int \u26032;
            char \u26033 = string.charAt(i);
            if (\u26033 == '\u00a7' && i + 1 < string.length()) {
                \u26032 = "0123456789abcdefklmnor".indexOf(string.toLowerCase(Locale.ENGLISH).charAt(i + 1));
                if (\u26032 < 16) {
                    this.randomStyle = false;
                    this.boldStyle = false;
                    this.strikethroughStyle = false;
                    this.underlineStyle = false;
                    this.italicStyle = false;
                    if (\u26032 < 0 || \u26032 > 15) {
                        \u26032 = 15;
                    }
                    if (bl) {
                        \u26032 += 16;
                    }
                    this.textColor = n = this.colorCode[\u26032];
                    GlStateManager.color((float)(n >> 16) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f, this.alpha);
                } else if (\u26032 == 16) {
                    this.randomStyle = true;
                } else if (\u26032 == 17) {
                    this.boldStyle = true;
                } else if (\u26032 == 18) {
                    this.strikethroughStyle = true;
                } else if (\u26032 == 19) {
                    this.underlineStyle = true;
                } else if (\u26032 == 20) {
                    this.italicStyle = true;
                } else if (\u26032 == 21) {
                    this.randomStyle = false;
                    this.boldStyle = false;
                    this.strikethroughStyle = false;
                    this.underlineStyle = false;
                    this.italicStyle = false;
                    GlStateManager.color(this.red, this.blue, this.green, this.alpha);
                }
                ++i;
                continue;
            }
            \u26032 = "\u00c0\u00c1\u00c2\u00c8\u00ca\u00cb\u00cd\u00d3\u00d4\u00d5\u00da\u00df\u00e3\u00f5\u011f\u0130\u0131\u0152\u0153\u015e\u015f\u0174\u0175\u017e\u0207\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000\u00c7\u00fc\u00e9\u00e2\u00e4\u00e0\u00e5\u00e7\u00ea\u00eb\u00e8\u00ef\u00ee\u00ec\u00c4\u00c5\u00c9\u00e6\u00c6\u00f4\u00f6\u00f2\u00fb\u00f9\u00ff\u00d6\u00dc\u00f8\u00a3\u00d8\u00d7\u0192\u00e1\u00ed\u00f3\u00fa\u00f1\u00d1\u00aa\u00ba\u00bf\u00ae\u00ac\u00bd\u00bc\u00a1\u00ab\u00bb\u2591\u2592\u2593\u2502\u2524\u2561\u2562\u2556\u2555\u2563\u2551\u2557\u255d\u255c\u255b\u2510\u2514\u2534\u252c\u251c\u2500\u253c\u255e\u255f\u255a\u2554\u2569\u2566\u2560\u2550\u256c\u2567\u2568\u2564\u2565\u2559\u2558\u2552\u2553\u256b\u256a\u2518\u250c\u2588\u2584\u258c\u2590\u2580\u03b1\u03b2\u0393\u03c0\u03a3\u03c3\u03bc\u03c4\u03a6\u0398\u03a9\u03b4\u221e\u2205\u2208\u2229\u2261\u00b1\u2265\u2264\u2320\u2321\u00f7\u2248\u00b0\u2219\u00b7\u221a\u207f\u00b2\u25a0\u0000".indexOf(\u26033);
            if (this.randomStyle && \u26032 != -1) {
                int n = this.getCharWidth(\u26033);
                while (n != this.getCharWidth(\u2603 = "\u00c0\u00c1\u00c2\u00c8\u00ca\u00cb\u00cd\u00d3\u00d4\u00d5\u00da\u00df\u00e3\u00f5\u011f\u0130\u0131\u0152\u0153\u015e\u015f\u0174\u0175\u017e\u0207\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000\u00c7\u00fc\u00e9\u00e2\u00e4\u00e0\u00e5\u00e7\u00ea\u00eb\u00e8\u00ef\u00ee\u00ec\u00c4\u00c5\u00c9\u00e6\u00c6\u00f4\u00f6\u00f2\u00fb\u00f9\u00ff\u00d6\u00dc\u00f8\u00a3\u00d8\u00d7\u0192\u00e1\u00ed\u00f3\u00fa\u00f1\u00d1\u00aa\u00ba\u00bf\u00ae\u00ac\u00bd\u00bc\u00a1\u00ab\u00bb\u2591\u2592\u2593\u2502\u2524\u2561\u2562\u2556\u2555\u2563\u2551\u2557\u255d\u255c\u255b\u2510\u2514\u2534\u252c\u251c\u2500\u253c\u255e\u255f\u255a\u2554\u2569\u2566\u2560\u2550\u256c\u2567\u2568\u2564\u2565\u2559\u2558\u2552\u2553\u256b\u256a\u2518\u250c\u2588\u2584\u258c\u2590\u2580\u03b1\u03b2\u0393\u03c0\u03a3\u03c3\u03bc\u03c4\u03a6\u0398\u03a9\u03b4\u221e\u2205\u2208\u2229\u2261\u00b1\u2265\u2264\u2320\u2321\u00f7\u2248\u00b0\u2219\u00b7\u221a\u207f\u00b2\u25a0\u0000".charAt(\u26032 = this.fontRandom.nextInt("\u00c0\u00c1\u00c2\u00c8\u00ca\u00cb\u00cd\u00d3\u00d4\u00d5\u00da\u00df\u00e3\u00f5\u011f\u0130\u0131\u0152\u0153\u015e\u015f\u0174\u0175\u017e\u0207\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000\u00c7\u00fc\u00e9\u00e2\u00e4\u00e0\u00e5\u00e7\u00ea\u00eb\u00e8\u00ef\u00ee\u00ec\u00c4\u00c5\u00c9\u00e6\u00c6\u00f4\u00f6\u00f2\u00fb\u00f9\u00ff\u00d6\u00dc\u00f8\u00a3\u00d8\u00d7\u0192\u00e1\u00ed\u00f3\u00fa\u00f1\u00d1\u00aa\u00ba\u00bf\u00ae\u00ac\u00bd\u00bc\u00a1\u00ab\u00bb\u2591\u2592\u2593\u2502\u2524\u2561\u2562\u2556\u2555\u2563\u2551\u2557\u255d\u255c\u255b\u2510\u2514\u2534\u252c\u251c\u2500\u253c\u255e\u255f\u255a\u2554\u2569\u2566\u2560\u2550\u256c\u2567\u2568\u2564\u2565\u2559\u2558\u2552\u2553\u256b\u256a\u2518\u250c\u2588\u2584\u258c\u2590\u2580\u03b1\u03b2\u0393\u03c0\u03a3\u03c3\u03bc\u03c4\u03a6\u0398\u03a9\u03b4\u221e\u2205\u2208\u2229\u2261\u00b1\u2265\u2264\u2320\u2321\u00f7\u2248\u00b0\u2219\u00b7\u221a\u207f\u00b2\u25a0\u0000".length())))) {
                }
                \u26033 = \u2603;
            }
            float f = this.unicodeFlag ? 0.5f : 1.0f;
            char c = \u2603 = (\u26033 == '\u0000' || \u26032 == -1 || this.unicodeFlag) && bl ? (char)'\u0001' : '\u0000';
            if (\u2603 != '\u0000') {
                this.posX -= f;
                this.posY -= f;
            }
            \u2603 = this.renderChar(\u26033, this.italicStyle);
            if (\u2603 != '\u0000') {
                this.posX += f;
                this.posY += f;
            }
            if (this.boldStyle) {
                this.posX += f;
                if (\u2603 != '\u0000') {
                    this.posX -= f;
                    this.posY -= f;
                }
                this.renderChar(\u26033, this.italicStyle);
                this.posX -= f;
                if (\u2603 != '\u0000') {
                    this.posX += f;
                    this.posY += f;
                }
                \u2603 += 1.0f;
            }
            if (this.strikethroughStyle) {
                Tessellator tessellator = Tessellator.getInstance();
                \u26034 = tessellator.getWorldRenderer();
                GlStateManager.disableTexture2D();
                \u26034.begin(7, DefaultVertexFormats.POSITION);
                \u26034.pos(this.posX, this.posY + (float)(this.FONT_HEIGHT / 2), 0.0).endVertex();
                \u26034.pos(this.posX + \u2603, this.posY + (float)(this.FONT_HEIGHT / 2), 0.0).endVertex();
                \u26034.pos(this.posX + \u2603, this.posY + (float)(this.FONT_HEIGHT / 2) - 1.0f, 0.0).endVertex();
                \u26034.pos(this.posX, this.posY + (float)(this.FONT_HEIGHT / 2) - 1.0f, 0.0).endVertex();
                tessellator.draw();
                GlStateManager.enableTexture2D();
            }
            if (this.underlineStyle) {
                tessellator = Tessellator.getInstance();
                \u26034 = tessellator.getWorldRenderer();
                GlStateManager.disableTexture2D();
                \u26034.begin(7, DefaultVertexFormats.POSITION);
                int \u26035 = this.underlineStyle ? -1 : 0;
                \u26034.pos(this.posX + (float)\u26035, this.posY + (float)this.FONT_HEIGHT, 0.0).endVertex();
                \u26034.pos(this.posX + \u2603, this.posY + (float)this.FONT_HEIGHT, 0.0).endVertex();
                \u26034.pos(this.posX + \u2603, this.posY + (float)this.FONT_HEIGHT - 1.0f, 0.0).endVertex();
                \u26034.pos(this.posX + (float)\u26035, this.posY + (float)this.FONT_HEIGHT - 1.0f, 0.0).endVertex();
                tessellator.draw();
                GlStateManager.enableTexture2D();
            }
            this.posX += (float)((int)\u2603);
        }
    }

    private int renderStringAligned(String string2, int n, int n2, int n3, int n4, boolean bl) {
        String string2;
        if (this.bidiFlag) {
            int n5 = this.getStringWidth(this.bidiReorder(string2));
            n = n + n3 - n5;
        }
        return this.renderString(string2, n, n2, n4, bl);
    }

    private int renderString(String string2, float f, float f2, int n2, boolean bl) {
        int n2;
        if (string2 == null) {
            return 0;
        }
        if (this.bidiFlag) {
            String string2 = this.bidiReorder(string2);
        }
        if ((n2 & 0xFC000000) == 0) {
            n2 |= 0xFF000000;
        }
        if (bl) {
            n2 = (n2 & 0xFCFCFC) >> 2 | n2 & 0xFF000000;
        }
        this.red = (float)(n2 >> 16 & 0xFF) / 255.0f;
        this.blue = (float)(n2 >> 8 & 0xFF) / 255.0f;
        this.green = (float)(n2 & 0xFF) / 255.0f;
        this.alpha = (float)(n2 >> 24 & 0xFF) / 255.0f;
        GlStateManager.color(this.red, this.blue, this.green, this.alpha);
        this.posX = f;
        this.posY = f2;
        this.renderStringAtPos(string2, bl);
        return (int)this.posX;
    }

    public int getStringWidth(String string) {
        if (string == null) {
            return 0;
        }
        int n = 0;
        boolean \u26032 = false;
        for (\u2603 = 0; \u2603 < string.length(); ++\u2603) {
            char c = string.charAt(\u2603);
            int \u26033 = this.getCharWidth(c);
            if (\u26033 < 0 && \u2603 < string.length() - 1) {
                if ((c = string.charAt(++\u2603)) == 'l' || c == 'L') {
                    \u26032 = true;
                } else if (c == 'r' || c == 'R') {
                    \u26032 = false;
                }
                \u26033 = 0;
            }
            n += \u26033;
            if (!\u26032 || \u26033 <= 0) continue;
            ++n;
        }
        return n;
    }

    public int getCharWidth(char c) {
        if (c == '\u00a7') {
            return -1;
        }
        if (c == ' ') {
            return 4;
        }
        int n = "\u00c0\u00c1\u00c2\u00c8\u00ca\u00cb\u00cd\u00d3\u00d4\u00d5\u00da\u00df\u00e3\u00f5\u011f\u0130\u0131\u0152\u0153\u015e\u015f\u0174\u0175\u017e\u0207\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000\u00c7\u00fc\u00e9\u00e2\u00e4\u00e0\u00e5\u00e7\u00ea\u00eb\u00e8\u00ef\u00ee\u00ec\u00c4\u00c5\u00c9\u00e6\u00c6\u00f4\u00f6\u00f2\u00fb\u00f9\u00ff\u00d6\u00dc\u00f8\u00a3\u00d8\u00d7\u0192\u00e1\u00ed\u00f3\u00fa\u00f1\u00d1\u00aa\u00ba\u00bf\u00ae\u00ac\u00bd\u00bc\u00a1\u00ab\u00bb\u2591\u2592\u2593\u2502\u2524\u2561\u2562\u2556\u2555\u2563\u2551\u2557\u255d\u255c\u255b\u2510\u2514\u2534\u252c\u251c\u2500\u253c\u255e\u255f\u255a\u2554\u2569\u2566\u2560\u2550\u256c\u2567\u2568\u2564\u2565\u2559\u2558\u2552\u2553\u256b\u256a\u2518\u250c\u2588\u2584\u258c\u2590\u2580\u03b1\u03b2\u0393\u03c0\u03a3\u03c3\u03bc\u03c4\u03a6\u0398\u03a9\u03b4\u221e\u2205\u2208\u2229\u2261\u00b1\u2265\u2264\u2320\u2321\u00f7\u2248\u00b0\u2219\u00b7\u221a\u207f\u00b2\u25a0\u0000".indexOf(c);
        if (c > '\u0000' && n != -1 && !this.unicodeFlag) {
            return this.charWidth[n];
        }
        if (this.glyphWidth[c] != 0) {
            \u2603 = this.glyphWidth[c] >>> 4;
            \u2603 = this.glyphWidth[c] & 0xF;
            if (\u2603 > 7) {
                \u2603 = 15;
                \u2603 = 0;
            }
            return (++\u2603 - \u2603) / 2 + 1;
        }
        return 0;
    }

    public String trimStringToWidth(String string, int n) {
        return this.trimStringToWidth(string, n, false);
    }

    public String trimStringToWidth(String string, int n, boolean bl) {
        StringBuilder stringBuilder = new StringBuilder();
        int \u26032 = 0;
        int \u26033 = bl ? string.length() - 1 : 0;
        int \u26034 = bl ? -1 : 1;
        boolean \u26035 = false;
        boolean \u26036 = false;
        for (int i = \u26033; i >= 0 && i < string.length() && \u26032 < n; i += \u26034) {
            char c = string.charAt(i);
            int \u26037 = this.getCharWidth(c);
            if (\u26035) {
                \u26035 = false;
                if (c == 'l' || c == 'L') {
                    \u26036 = true;
                } else if (c == 'r' || c == 'R') {
                    \u26036 = false;
                }
            } else if (\u26037 < 0) {
                \u26035 = true;
            } else {
                \u26032 += \u26037;
                if (\u26036) {
                    ++\u26032;
                }
            }
            if (\u26032 > n) break;
            if (bl) {
                stringBuilder.insert(0, c);
                continue;
            }
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    private String trimStringNewline(String string) {
        while (string != null && string.endsWith("\n")) {
            string = string.substring(0, string.length() - 1);
        }
        return string;
    }

    public void drawSplitString(String string2, int n, int n2, int n3, int n4) {
        this.resetStyles();
        this.textColor = n4;
        String string2 = this.trimStringNewline(string2);
        this.renderSplitString(string2, n, n2, n3, false);
    }

    private void renderSplitString(String string, int n, int n2, int n3, boolean bl) {
        List<String> list = this.listFormattedStringToWidth(string, n3);
        for (String string2 : list) {
            this.renderStringAligned(string2, n, n2, n3, this.textColor, bl);
            n2 += this.FONT_HEIGHT;
        }
    }

    public int splitStringWidth(String string, int n) {
        return this.FONT_HEIGHT * this.listFormattedStringToWidth(string, n).size();
    }

    public void setUnicodeFlag(boolean bl) {
        this.unicodeFlag = bl;
    }

    public boolean getUnicodeFlag() {
        return this.unicodeFlag;
    }

    public void setBidiFlag(boolean bl) {
        this.bidiFlag = bl;
    }

    public List<String> listFormattedStringToWidth(String string, int n) {
        return Arrays.asList(this.wrapFormattedStringToWidth(string, n).split("\n"));
    }

    String wrapFormattedStringToWidth(String string, int n) {
        \u2603 = this.sizeStringToWidth(string, n);
        if (string.length() <= \u2603) {
            return string;
        }
        String string2 = string.substring(0, \u2603);
        char \u26032 = string.charAt(\u2603);
        boolean \u26033 = \u26032 == ' ' || \u26032 == '\n';
        \u2603 = FontRenderer.getFormatFromString(string2) + string.substring(\u2603 + (\u26033 ? 1 : 0));
        return string2 + "\n" + this.wrapFormattedStringToWidth(\u2603, n);
    }

    private int sizeStringToWidth(String string, int n) {
        int \u26033;
        \u2603 = string.length();
        \u2603 = 0;
        \u26033 = -1;
        boolean \u26032 = false;
        for (int i = 0; i < \u2603; ++i) {
            char c = string.charAt(i);
            switch (c) {
                case '\u00a7': {
                    char c2;
                    if (i >= \u2603 - 1) break;
                    if ((c2 = string.charAt(++i)) == 'l' || c2 == 'L') {
                        \u26032 = true;
                        break;
                    }
                    if (c2 != 'r' && c2 != 'R' && !FontRenderer.isFormatColor(c2)) break;
                    \u26032 = false;
                    break;
                }
                case '\n': {
                    --i;
                    break;
                }
                case ' ': {
                    \u26033 = i;
                }
                default: {
                    \u2603 += this.getCharWidth(c);
                    if (!\u26032) break;
                    ++\u2603;
                }
            }
            if (c == '\n') {
                \u26033 = ++i;
                break;
            }
            if (\u2603 > n) break;
        }
        if (i != \u2603 && \u26033 != -1 && \u26033 < i) {
            return \u26033;
        }
        return i;
    }

    private static boolean isFormatColor(char c) {
        return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F';
    }

    private static boolean isFormatSpecial(char c) {
        return c >= 'k' && c <= 'o' || c >= 'K' && c <= 'O' || c == 'r' || c == 'R';
    }

    public static String getFormatFromString(String string) {
        String \u26032;
        \u26032 = "";
        int n = -1;
        \u2603 = string.length();
        while ((n = string.indexOf(167, n + 1)) != -1) {
            if (n >= \u2603 - 1) continue;
            char c = string.charAt(n + 1);
            if (FontRenderer.isFormatColor(c)) {
                \u26032 = "\u00a7" + c;
                continue;
            }
            if (!FontRenderer.isFormatSpecial(c)) continue;
            \u26032 = \u26032 + "\u00a7" + c;
        }
        return \u26032;
    }

    public boolean getBidiFlag() {
        return this.bidiFlag;
    }

    public int getColorCode(char c) {
        return this.colorCode["0123456789abcdef".indexOf(c)];
    }
}

