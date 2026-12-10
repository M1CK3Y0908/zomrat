package zomrat.clientmain.mixin;

import zomrat.Zomrat;
import zomrat.clientother.module.modules.Chams;
import zomrat.clientother.module.modules.FreeCam;
import zomrat.clientother.module.modules.FreeLook;
import zomrat.clientother.module.modules.ViewClip;

import net.minecraft.client.renderer.chunk.SetVisibility;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SideOnly(Side.CLIENT)
@Mixin(value = {VisGraph.class}, priority = 9999)
public abstract class MixinVisGraph {
    @Inject(
            method = {"func_178606_a"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void func_178606_a(CallbackInfo callbackInfo) {
        if (Zomrat.moduleManager != null) {
            if (Zomrat.moduleManager.modules.get(Chams.class).isEnabled()
                    || Zomrat.moduleManager.modules.get(ViewClip.class).isEnabled()
                    || Zomrat.moduleManager.modules.get(FreeCam.class).isEnabled()
                    || Zomrat.moduleManager.modules.get(FreeLook.class).isEnabled()) {
                callbackInfo.cancel();
            }
        }
    }

    @Inject(
            method = {"computeVisibility"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void computeVisibility(CallbackInfoReturnable<SetVisibility> callbackInfoReturnable) {
        if (Zomrat.moduleManager != null) {
            if (Zomrat.moduleManager.modules.get(Chams.class).isEnabled()
                    || Zomrat.moduleManager.modules.get(ViewClip.class).isEnabled()
                    || Zomrat.moduleManager.modules.get(FreeCam.class).isEnabled()
                    || Zomrat.moduleManager.modules.get(FreeLook.class).isEnabled()) {
                SetVisibility setVisibility = new SetVisibility();
                setVisibility.setAllVisible(true);
                callbackInfoReturnable.setReturnValue(setVisibility);
            }
        }
    }
}
