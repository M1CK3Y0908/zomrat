package myau.mixin;

import myau.Myau;
import myau.module.modules.HUD;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetworkPlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiPlayerTabOverlay.class)
public class MixinGuiPlayerTabOverlay {
    @Inject(method = "drawPing", at = @At("HEAD"), cancellable = true)
    private void onDrawPing(int p_175245_1_, int p_175245_2_, int p_175245_3_, NetworkPlayerInfo networkPlayerInfoIn, CallbackInfo ci) {
        HUD hud = (HUD) Myau.moduleManager.getModule(HUD.class);
        if (hud != null && hud.isEnabled() && hud.showZombiesInfo.getValue()) {
            ci.cancel(); // Hide ping/kills in TAB
        }
    }
}
