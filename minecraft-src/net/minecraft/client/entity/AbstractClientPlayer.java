/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.client.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

public abstract class AbstractClientPlayer
extends EntityPlayer {
    private NetworkPlayerInfo playerInfo;

    public AbstractClientPlayer(World world, GameProfile gameProfile) {
        super(world, gameProfile);
    }

    @Override
    public boolean isSpectator() {
        NetworkPlayerInfo networkPlayerInfo = Minecraft.getMinecraft().getNetHandler().getPlayerInfo(this.getGameProfile().getId());
        return networkPlayerInfo != null && networkPlayerInfo.getGameType() == WorldSettings.GameType.SPECTATOR;
    }

    public boolean hasPlayerInfo() {
        return this.getPlayerInfo() != null;
    }

    protected NetworkPlayerInfo getPlayerInfo() {
        if (this.playerInfo == null) {
            this.playerInfo = Minecraft.getMinecraft().getNetHandler().getPlayerInfo(this.getUniqueID());
        }
        return this.playerInfo;
    }

    public boolean hasSkin() {
        NetworkPlayerInfo networkPlayerInfo = this.getPlayerInfo();
        return networkPlayerInfo != null && networkPlayerInfo.hasLocationSkin();
    }

    public ResourceLocation getLocationSkin() {
        NetworkPlayerInfo networkPlayerInfo = this.getPlayerInfo();
        return networkPlayerInfo == null ? DefaultPlayerSkin.getDefaultSkin(this.getUniqueID()) : networkPlayerInfo.getLocationSkin();
    }

    public ResourceLocation getLocationCape() {
        NetworkPlayerInfo networkPlayerInfo = this.getPlayerInfo();
        return networkPlayerInfo == null ? null : networkPlayerInfo.getLocationCape();
    }

    public static ThreadDownloadImageData getDownloadImageSkin(ResourceLocation resourceLocation, String string) {
        TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
        ITextureObject \u26032 = textureManager.getTexture(resourceLocation);
        if (\u26032 == null) {
            \u26032 = new ThreadDownloadImageData(null, String.format("http://skins.minecraft.net/MinecraftSkins/%s.png", StringUtils.stripControlCodes(string)), DefaultPlayerSkin.getDefaultSkin(AbstractClientPlayer.getOfflineUUID(string)), new ImageBufferDownload());
            textureManager.loadTexture(resourceLocation, \u26032);
        }
        return (ThreadDownloadImageData)\u26032;
    }

    public static ResourceLocation getLocationSkin(String string) {
        return new ResourceLocation("skins/" + StringUtils.stripControlCodes(string));
    }

    public String getSkinType() {
        NetworkPlayerInfo networkPlayerInfo = this.getPlayerInfo();
        return networkPlayerInfo == null ? DefaultPlayerSkin.getSkinType(this.getUniqueID()) : networkPlayerInfo.getSkinType();
    }

    public float getFovModifier() {
        float f = 1.0f;
        if (this.capabilities.isFlying) {
            f *= 1.1f;
        }
        IAttributeInstance \u26032 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        f = (float)((double)f * ((\u26032.getAttributeValue() / (double)this.capabilities.getWalkSpeed() + 1.0) / 2.0));
        if (this.capabilities.getWalkSpeed() == 0.0f || Float.isNaN(f) || Float.isInfinite(f)) {
            f = 1.0f;
        }
        if (this.isUsingItem() && this.getItemInUse().getItem() == Items.bow) {
            int n = this.getItemInUseDuration();
            float \u26033 = (float)n / 20.0f;
            \u26033 = \u26033 > 1.0f ? 1.0f : (\u26033 *= \u26033);
            f *= 1.0f - \u26033 * 0.15f;
        }
        return f;
    }
}

