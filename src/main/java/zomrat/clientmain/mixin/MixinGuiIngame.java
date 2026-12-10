package zomrat.clientmain.mixin;

import zomrat.Zomrat;
import zomrat.clientother.module.modules.HUD;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public class MixinGuiIngame {
    @Inject(method = "renderScoreboard", at = @At("HEAD"), cancellable = true)
    private void onRenderScoreboard(ScoreObjective objective, ScaledResolution scaledRes, CallbackInfo ci) {
        HUD hud = (HUD) Zomrat.moduleManager.getModule(HUD.class);
        if (hud != null && hud.isEnabled() && hud.showZombiesInfo.getValue()) {
            ci.cancel();
        }
    }
}
