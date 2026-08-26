package arcadium.clientmain.mixin;

import arcadium.clientmisc.cosmetics.CosmeticsManager;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class MixinAbstractClientPlayer {

    @Inject(method = "getLocationSkin", at = @At("HEAD"), cancellable = true)
    private void onGetLocationSkin(CallbackInfoReturnable<ResourceLocation> cir) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        ResourceLocation customSkin = CosmeticsManager.getInstance().getCustomSkin(player.getName());
        if (customSkin != null) {
            cir.setReturnValue(customSkin);
        }
    }

    @Inject(method = "getLocationCape", at = @At("HEAD"), cancellable = true)
    private void onGetLocationCape(CallbackInfoReturnable<ResourceLocation> cir) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        ResourceLocation customCape = CosmeticsManager.getInstance().getCustomCape(player.getName());
        if (customCape != null) {
            cir.setReturnValue(customCape);
        }
    }

    @Inject(method = "getSkinType", at = @At("HEAD"), cancellable = true)
    private void onGetSkinType(CallbackInfoReturnable<String> cir) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        String customType = CosmeticsManager.getInstance().getCustomSkinType(player.getName());
        if (customType != null) {
            cir.setReturnValue(customType);
        }
    }
}
