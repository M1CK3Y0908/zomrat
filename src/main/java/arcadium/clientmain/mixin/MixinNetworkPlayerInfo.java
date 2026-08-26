package arcadium.clientmain.mixin;

import arcadium.clientmisc.cosmetics.CosmeticsManager;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetworkPlayerInfo.class)
public abstract class MixinNetworkPlayerInfo {

    @Shadow
    public abstract GameProfile getGameProfile();

    @Inject(method = "getLocationSkin", at = @At("HEAD"), cancellable = true)
    private void onGetLocationSkin(CallbackInfoReturnable<ResourceLocation> cir) {
        if (getGameProfile() != null && getGameProfile().getName() != null) {
            ResourceLocation customSkin = CosmeticsManager.getInstance().getCustomSkin(getGameProfile().getName());
            if (customSkin != null) {
                cir.setReturnValue(customSkin);
            }
        }
    }

    @Inject(method = "getLocationCape", at = @At("HEAD"), cancellable = true)
    private void onGetLocationCape(CallbackInfoReturnable<ResourceLocation> cir) {
        if (getGameProfile() != null && getGameProfile().getName() != null) {
            ResourceLocation customCape = CosmeticsManager.getInstance().getCustomCape(getGameProfile().getName());
            if (customCape != null) {
                cir.setReturnValue(customCape);
            }
        }
    }

    @Inject(method = "getSkinType", at = @At("HEAD"), cancellable = true)
    private void onGetSkinType(CallbackInfoReturnable<String> cir) {
        if (getGameProfile() != null && getGameProfile().getName() != null) {
            String customType = CosmeticsManager.getInstance().getCustomSkinType(getGameProfile().getName());
            if (customType != null) {
                cir.setReturnValue(customType);
            }
        }
    }
}
