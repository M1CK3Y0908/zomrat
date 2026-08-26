package arcadium.clientvisual.skins;

import arcadium.clientvisual.skins.accessor.IPlayerSkinLayers;
import arcadium.clientvisual.skins.opengl.NativeImage;
import arcadium.clientvisual.skins.render.CustomizableModelPart;
import arcadium.clientvisual.skins.render.SolidPixelWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

public class SkinUtil {

    public static boolean hasCustomSkin(AbstractClientPlayer player) {
        if (player == null) return false;
        return player.getLocationSkin() != null;
    }

    public static NativeImage getSkinTexture(ResourceLocation resource) {
        if (resource == null) return null;
        TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
        try {
            textureManager.bindTexture(resource);
            NativeImage skin = new NativeImage(64, 64, false);
            skin.downloadTexture(0, false);
            return skin;
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean setup3dLayers(AbstractClientPlayer player, IPlayerSkinLayers settings, boolean thinArms) {
        if (!SkinUtil.hasCustomSkin(player)) {
            return false;
        }
        ResourceLocation curSkinLoc = player.getLocationSkin();
        if (curSkinLoc == null) return false;

        NativeImage skin = SkinUtil.getSkinTexture(curSkinLoc);
        if (skin == null) return false;
        try {
            CustomizableModelPart[] layers = new CustomizableModelPart[5];
            layers[0] = SolidPixelWrapper.wrapBox(skin, 4, 12, 4, 0, 48, true, 0f); // Left leg
            layers[1] = SolidPixelWrapper.wrapBox(skin, 4, 12, 4, 0, 32, true, 0f); // Right leg
            if (thinArms) {
                layers[2] = SolidPixelWrapper.wrapBox(skin, 3, 12, 4, 48, 48, true, -2.5f); // Left arm slim
                layers[3] = SolidPixelWrapper.wrapBox(skin, 3, 12, 4, 40, 32, true, -2.5f); // Right arm slim
            } else {
                layers[2] = SolidPixelWrapper.wrapBox(skin, 4, 12, 4, 48, 48, true, -2.5f); // Left arm classic
                layers[3] = SolidPixelWrapper.wrapBox(skin, 4, 12, 4, 40, 32, true, -2.5f); // Right arm classic
            }
            layers[4] = SolidPixelWrapper.wrapBox(skin, 8, 12, 4, 16, 32, true, -0.8f); // Body / Jacket

            settings.setupSkinLayers(layers);
            settings.setupHeadLayers(SolidPixelWrapper.wrapBox(skin, 8, 8, 8, 32, 0, false, 0.6f)); // Head / Hat
            settings.setLastSkinLocation(curSkinLoc);
            return true;
        } catch (Exception ex) {
            return false;
        } finally {
            skin.close();
        }
    }
}
