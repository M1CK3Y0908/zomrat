package arcadium.clientmain.mixin;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.HUD;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetworkPlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiPlayerTabOverlay.class)
public class MixinGuiPlayerTabOverlay {
    @Inject(method = "drawPing", at = @At("HEAD"), cancellable = true)
    private void onDrawPing(int p_175245_1_, int p_175245_2_, int p_175245_3_, NetworkPlayerInfo networkPlayerInfoIn, CallbackInfo ci) {
        HUD hud = (HUD) Arcadium.moduleManager.getModule(HUD.class);
        if (hud != null && hud.isEnabled() && hud.showZombiesInfo.getValue()) {
            ci.cancel(); // Hide ping/kills in TAB
        }
    }
    
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void onGetPlayerName(NetworkPlayerInfo networkPlayerInfoIn, CallbackInfoReturnable<String> cir) {
        String originalName = cir.getReturnValue();
        if (originalName == null && networkPlayerInfoIn.getGameProfile() != null) {
            originalName = networkPlayerInfoIn.getGameProfile().getName();
        }
        
        if (originalName != null) {
            // Strip color codes to get the raw IGN for map lookup
            String rawName = net.minecraft.util.StringUtils.stripControlCodes(originalName);
            if (arcadium.clientmisc.auth.WsClient.getInstance() != null && arcadium.clientmisc.auth.WsClient.getInstance().syncedPlayers.containsKey(rawName)) {
                arcadium.clientmisc.auth.WsClient.ClientSyncData data = arcadium.clientmisc.auth.WsClient.getInstance().syncedPlayers.get(rawName);
                String role = data.role;
                String prefix = "";
                if ("Dev".equalsIgnoreCase(role) || "Developer".equalsIgnoreCase(role)) {
                    prefix = "\u00A7c[Dev] ";
                } else if ("Admin".equalsIgnoreCase(role)) {
                    prefix = "\u00A79[Admin] ";
                } else {
                    prefix = "\u00A7a[User] ";
                }
                cir.setReturnValue(prefix + "\u00A77[" + data.username + "]\u00A7r " + originalName);
            }
        }
    }
}

