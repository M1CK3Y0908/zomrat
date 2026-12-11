/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.IIconCreator;
import net.minecraft.client.renderer.texture.ITickableTextureObject;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TextureMap
extends AbstractTexture
implements ITickableTextureObject {
    private static final Logger logger = LogManager.getLogger();
    public static final ResourceLocation LOCATION_MISSING_TEXTURE = new ResourceLocation("missingno");
    public static final ResourceLocation locationBlocksTexture = new ResourceLocation("textures/atlas/blocks.png");
    private final List<TextureAtlasSprite> listAnimatedSprites = Lists.newArrayList();
    private final Map<String, TextureAtlasSprite> mapRegisteredSprites = Maps.newHashMap();
    private final Map<String, TextureAtlasSprite> mapUploadedSprites = Maps.newHashMap();
    private final String basePath;
    private final IIconCreator iconCreator;
    private int mipmapLevels;
    private final TextureAtlasSprite missingImage = new TextureAtlasSprite("missingno");

    public TextureMap(String string) {
        this(string, null);
    }

    public TextureMap(String string, IIconCreator iIconCreator) {
        this.basePath = string;
        this.iconCreator = iIconCreator;
    }

    private void initMissingImage() {
        int[] nArray = TextureUtil.missingTextureData;
        this.missingImage.setIconWidth(16);
        this.missingImage.setIconHeight(16);
        int[][] \u26032 = new int[this.mipmapLevels + 1][];
        \u26032[0] = nArray;
        this.missingImage.setFramesTextureData(Lists.newArrayList((Object[])new int[][][]{\u26032}));
    }

    @Override
    public void loadTexture(IResourceManager iResourceManager) throws IOException {
        if (this.iconCreator != null) {
            this.loadSprites(iResourceManager, this.iconCreator);
        }
    }

    public void loadSprites(IResourceManager iResourceManager, IIconCreator iIconCreator) {
        this.mapRegisteredSprites.clear();
        iIconCreator.registerSprites(this);
        this.initMissingImage();
        this.deleteGlTexture();
        this.loadTextureAtlas(iResourceManager);
    }

    public void loadTextureAtlas(IResourceManager iResourceManager) {
        Object \u260310;
        int n2 = Minecraft.getGLMaximumTextureSize();
        Stitcher \u26032 = new Stitcher(n2, n2, true, 0, this.mipmapLevels);
        this.mapUploadedSprites.clear();
        this.listAnimatedSprites.clear();
        int n = Integer.MAX_VALUE;
        int n3 = 1 << this.mipmapLevels;
        for (Map.Entry<String, TextureAtlasSprite> entry : this.mapRegisteredSprites.entrySet()) {
            TextureAtlasSprite object = entry.getValue();
            ResourceLocation resourceLocation = new ResourceLocation(object.getIconName());
            ResourceLocation resourceLocation2 = this.completeResourceLocation(resourceLocation, 0);
            try {
                IResource iResource = iResourceManager.getResource(resourceLocation2);
                BufferedImage[] \u26034 = new BufferedImage[1 + this.mipmapLevels];
                \u26034[0] = TextureUtil.readBufferedImage(iResource.getInputStream());
                TextureMetadataSection \u26035 = (TextureMetadataSection)iResource.getMetadata("texture");
                if (\u26035 != null) {
                    List<Integer> list = \u26035.getListMipmaps();
                    if (!list.isEmpty()) {
                        int n32 = \u26034[0].getWidth();
                        int n4 = \u26034[0].getHeight();
                        if (MathHelper.roundUpToPowerOfTwo(n32) != n32 || MathHelper.roundUpToPowerOfTwo(n4) != n4) {
                            throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                        }
                    }
                    for (int n4 : list) {
                        if (n4 <= 0 || n4 >= \u26034.length - 1 || \u26034[n4] != null) continue;
                        ResourceLocation \u26037 = this.completeResourceLocation(resourceLocation, n4);
                        try {
                            \u26034[n4] = TextureUtil.readBufferedImage(iResourceManager.getResource(\u26037).getInputStream());
                        }
                        catch (IOException \u26038) {
                            logger.error("Unable to load miplevel {} from: {}", new Object[]{n4, \u26037, \u26038});
                        }
                    }
                }
                \u260310 = (AnimationMetadataSection)iResource.getMetadata("animation");
                object.loadSprite(\u26034, (AnimationMetadataSection)\u260310);
            }
            catch (RuntimeException runtimeException) {
                logger.error("Unable to parse metadata from " + resourceLocation2, (Throwable)runtimeException);
                continue;
            }
            catch (IOException iOException) {
                logger.error("Using missing texture, unable to load " + resourceLocation2, (Throwable)iOException);
                continue;
            }
            n = Math.min(n, Math.min(object.getIconWidth(), object.getIconHeight()));
            int n5 = Math.min(Integer.lowestOneBit(object.getIconWidth()), Integer.lowestOneBit(object.getIconHeight()));
            if (n5 < n3) {
                logger.warn("Texture {} with size {}x{} limits mip level from {} to {}", new Object[]{resourceLocation2, object.getIconWidth(), object.getIconHeight(), MathHelper.calculateLogBaseTwo(n3), MathHelper.calculateLogBaseTwo(n5)});
                n3 = n5;
            }
            \u26032.addSprite(object);
        }
        \u2603 = Math.min(n, n3);
        \u2603 = MathHelper.calculateLogBaseTwo(\u2603);
        if (\u2603 < this.mipmapLevels) {
            logger.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", new Object[]{this.basePath, this.mipmapLevels, \u2603, \u2603});
            this.mipmapLevels = \u2603;
        }
        for (final TextureAtlasSprite textureAtlasSprite : this.mapRegisteredSprites.values()) {
            try {
                textureAtlasSprite.generateMipmaps(this.mipmapLevels);
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Applying mipmap");
                CrashReportCategory crashReportCategory = crashReport.makeCategory("Sprite being mipmapped");
                crashReportCategory.addCrashSectionCallable("Sprite name", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return textureAtlasSprite.getIconName();
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                crashReportCategory.addCrashSectionCallable("Sprite size", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return textureAtlasSprite.getIconWidth() + " x " + textureAtlasSprite.getIconHeight();
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                crashReportCategory.addCrashSectionCallable("Sprite frames", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return textureAtlasSprite.getFrameCount() + " frames";
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                crashReportCategory.addCrashSection("Mipmap levels", this.mipmapLevels);
                throw new ReportedException(crashReport);
            }
        }
        this.missingImage.generateMipmaps(this.mipmapLevels);
        \u26032.addSprite(this.missingImage);
        \u26032.doStitch();
        logger.info("Created: {}x{} {}-atlas", new Object[]{\u26032.getCurrentWidth(), \u26032.getCurrentHeight(), this.basePath});
        TextureUtil.allocateTextureImpl(this.getGlTextureId(), this.mipmapLevels, \u26032.getCurrentWidth(), \u26032.getCurrentHeight());
        HashMap hashMap = Maps.newHashMap(this.mapRegisteredSprites);
        for (TextureAtlasSprite textureAtlasSprite : \u26032.getStichSlots()) {
            String string = textureAtlasSprite.getIconName();
            hashMap.remove(string);
            this.mapUploadedSprites.put(string, textureAtlasSprite);
            try {
                TextureUtil.uploadTextureMipmap(textureAtlasSprite.getFrameTextureData(0), textureAtlasSprite.getIconWidth(), textureAtlasSprite.getIconHeight(), textureAtlasSprite.getOriginX(), textureAtlasSprite.getOriginY(), false, false);
            }
            catch (Throwable \u26039) {
                CrashReport crashReport = CrashReport.makeCrashReport(\u26039, "Stitching texture atlas");
                \u260310 = crashReport.makeCategory("Texture being stitched together");
                ((CrashReportCategory)\u260310).addCrashSection("Atlas path", this.basePath);
                ((CrashReportCategory)\u260310).addCrashSection("Sprite", textureAtlasSprite);
                throw new ReportedException(crashReport);
            }
            if (!textureAtlasSprite.hasAnimationMetadata()) continue;
            this.listAnimatedSprites.add(textureAtlasSprite);
        }
        for (TextureAtlasSprite textureAtlasSprite : hashMap.values()) {
            textureAtlasSprite.copyFrom(this.missingImage);
        }
    }

    private ResourceLocation completeResourceLocation(ResourceLocation resourceLocation, int n) {
        if (n == 0) {
            return new ResourceLocation(resourceLocation.getResourceDomain(), String.format("%s/%s%s", this.basePath, resourceLocation.getResourcePath(), ".png"));
        }
        return new ResourceLocation(resourceLocation.getResourceDomain(), String.format("%s/mipmaps/%s.%d%s", this.basePath, resourceLocation.getResourcePath(), n, ".png"));
    }

    public TextureAtlasSprite getAtlasSprite(String string) {
        TextureAtlasSprite textureAtlasSprite = this.mapUploadedSprites.get(string);
        if (textureAtlasSprite == null) {
            textureAtlasSprite = this.missingImage;
        }
        return textureAtlasSprite;
    }

    public void updateAnimations() {
        TextureUtil.bindTexture(this.getGlTextureId());
        for (TextureAtlasSprite textureAtlasSprite : this.listAnimatedSprites) {
            textureAtlasSprite.updateAnimation();
        }
    }

    public TextureAtlasSprite registerSprite(ResourceLocation resourceLocation) {
        if (resourceLocation == null) {
            throw new IllegalArgumentException("Location cannot be null!");
        }
        TextureAtlasSprite textureAtlasSprite = this.mapRegisteredSprites.get(resourceLocation);
        if (textureAtlasSprite == null) {
            textureAtlasSprite = TextureAtlasSprite.makeAtlasSprite(resourceLocation);
            this.mapRegisteredSprites.put(resourceLocation.toString(), textureAtlasSprite);
        }
        return textureAtlasSprite;
    }

    @Override
    public void tick() {
        this.updateAnimations();
    }

    public void setMipmapLevels(int n) {
        this.mipmapLevels = n;
    }

    public TextureAtlasSprite getMissingSprite() {
        return this.missingImage;
    }
}

