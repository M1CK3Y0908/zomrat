package myau.mixin;

import myau.auth.GuiClientLogin;
import myau.auth.WebClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiMainMenu.class)
public class MixinGuiMainMenu {

    @Inject(method = "initGui", at = @At("HEAD"), cancellable = true)
    private void onInitGui(CallbackInfo ci) {
        if (!WebClient.isLoggedIn) {
            Minecraft.getMinecraft().displayGuiScreen(new GuiClientLogin());
            ci.cancel();
        }
    }
}
