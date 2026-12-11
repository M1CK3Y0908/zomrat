/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.renderer.texture;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LayeredColorMaskTexture
extends AbstractTexture {
    private static final Logger LOG = LogManager.getLogger();
    private final ResourceLocation textureLocation;
    private final List<String> field_174949_h;
    private final List<EnumDyeColor> field_174950_i;

    public LayeredColorMaskTexture(ResourceLocation resourceLocation, List<String> list, List<EnumDyeColor> list2) {
        this.textureLocation = resourceLocation;
        this.field_174949_h = list;
        this.field_174950_i = list2;
    }

    @Override
    public void loadTexture(IResourceManager iResourceManager) throws IOException {
        this.deleteGlTexture();
        try {
            BufferedImage bufferedImage = TextureUtil.readBufferedImage(iResourceManager.getResource(this.textureLocation).getInputStream());
            int \u26032 = bufferedImage.getType();
            if (\u26032 == 0) {
                \u26032 = 6;
            }
            bufferedImage2 = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), \u26032);
            Graphics \u26033 = bufferedImage2.getGraphics();
            \u26033.drawImage(bufferedImage, 0, 0, null);
            for (int i = 0; i < 17 && i < this.field_174949_h.size() && i < this.field_174950_i.size(); ++i) {
                BufferedImage bufferedImage2;
                String string = this.field_174949_h.get(i);
                MapColor \u26034 = this.field_174950_i.get(i).getMapColor();
                if (string == null || (\u2603 = TextureUtil.readBufferedImage(\u2603 = iResourceManager.getResource(new ResourceLocation(string)).getInputStream())).getWidth() != bufferedImage2.getWidth() || \u2603.getHeight() != bufferedImage2.getHeight() || \u2603.getType() != 6) continue;
                for (int j = 0; j < \u2603.getHeight(); ++j) {
                    for (\u2603 = 0; \u2603 < \u2603.getWidth(); ++\u2603) {
                        \u2603 = \u2603.getRGB(\u2603, j);
                        if ((\u2603 & 0xFF000000) == 0) continue;
                        \u2603 = (\u2603 & 0xFF0000) << 8 & 0xFF000000;
                        \u2603 = bufferedImage.getRGB(\u2603, j);
                        \u2603 = MathHelper.func_180188_d(\u2603, \u26034.colorValue) & 0xFFFFFF;
                        \u2603.setRGB(\u2603, j, \u2603 | \u2603);
                    }
                }
                bufferedImage2.getGraphics().drawImage(\u2603, 0, 0, null);
            }
        }
        catch (IOException iOException) {
            LOG.error("Couldn't load layered image", (Throwable)iOException);
            return;
        }
        TextureUtil.uploadTextureImage(this.getGlTextureId(), bufferedImage2);
    }
}

