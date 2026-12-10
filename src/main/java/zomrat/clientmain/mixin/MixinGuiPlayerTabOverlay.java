package zomrat.clientmain.mixin;

import zomrat.Zomrat;
import zomrat.clientother.module.modules.HUD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetworkPlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(GuiPlayerTabOverlay.class)
public class MixinGuiPlayerTabOverlay {
    @Inject(method = "drawPing", at = @At("HEAD"), cancellable = true)
    private void onDrawPing(int p_175245_1_, int p_175245_2_, int p_175245_3_, NetworkPlayerInfo networkPlayerInfoIn, CallbackInfo ci) {
        HUD hud = (HUD) Zomrat.moduleManager.getModule(HUD.class);
        if (hud != null && hud.isEnabled() && hud.showZombiesInfo.getValue()) {
            ci.cancel(); // Hide ping/kills in TAB
        }
    }

    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void onGetPlayerName(NetworkPlayerInfo networkPlayerInfoIn, CallbackInfoReturnable<String> cir) {
        if (networkPlayerInfoIn == null) return;
        String originalName = cir.getReturnValue();

        String ign = null;
        if (networkPlayerInfoIn.getGameProfile() != null) {
            ign = networkPlayerInfoIn.getGameProfile().getName();
        }
        if (ign == null && originalName != null) {
            ign = net.minecraft.util.StringUtils.stripControlCodes(originalName);
        }
        if (ign == null || ign.isEmpty()) return;

        String syncUsername = null;
        String syncRole = null;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && ign.equalsIgnoreCase(mc.thePlayer.getName()) && zomrat.clientmisc.backend.WebClient.isLoggedIn) {
            syncUsername = zomrat.clientmisc.backend.WebClient.currentUsername;
            syncRole = zomrat.clientmisc.backend.WebClient.currentRole;
        } else if (zomrat.clientmisc.backend.WsClient.getInstance() != null) {
            Map<String, zomrat.clientmisc.backend.WsClient.ClientSyncData> map = zomrat.clientmisc.backend.WsClient.getInstance().syncedPlayers;
            if (map.containsKey(ign)) {
                zomrat.clientmisc.backend.WsClient.ClientSyncData data = map.get(ign);
                syncUsername = data.username;
                syncRole = data.role;
            } else {
                for (Map.Entry<String, zomrat.clientmisc.backend.WsClient.ClientSyncData> entry : map.entrySet()) {
                    if (entry.getKey().equalsIgnoreCase(ign)) {
                        syncUsername = entry.getValue().username;
                        syncRole = entry.getValue().role;
                        break;
                    }
                }
            }
        }

        if (syncUsername != null && !syncUsername.isEmpty()) {
            String role = syncRole != null ? syncRole : "User";
            String prefix;
            if ("Dev".equalsIgnoreCase(role) || "Developer".equalsIgnoreCase(role)) {
                prefix = "\u00A7c[Dev] ";
            } else if ("Admin".equalsIgnoreCase(role)) {
                prefix = "\u00A79[Admin] ";
            } else {
                prefix = "\u00A7a[User] ";
            }
            String display = (originalName != null ? originalName : ign);
            cir.setReturnValue(prefix + "\u00A77[" + syncUsername + "]\u00A7r " + display);
        }
    }
}
