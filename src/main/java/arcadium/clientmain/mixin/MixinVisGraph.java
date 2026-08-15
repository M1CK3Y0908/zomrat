package arcadium.clientmain.mixin;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.Chams;
import arcadium.clientother.module.modules.FreeCam;
import arcadium.clientother.module.modules.FreeLook;
import arcadium.clientother.module.modules.ViewClip;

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
        if (Arcadium.moduleManager != null) {
            if (Arcadium.moduleManager.modules.get(Chams.class).isEnabled()
                    || Arcadium.moduleManager.modules.get(ViewClip.class).isEnabled()
                    || Arcadium.moduleManager.modules.get(FreeCam.class).isEnabled()
                    || Arcadium.moduleManager.modules.get(FreeLook.class).isEnabled()) {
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
        if (Arcadium.moduleManager != null) {
            if (Arcadium.moduleManager.modules.get(Chams.class).isEnabled()
                    || Arcadium.moduleManager.modules.get(ViewClip.class).isEnabled()
                    || Arcadium.moduleManager.modules.get(FreeCam.class).isEnabled()
                    || Arcadium.moduleManager.modules.get(FreeLook.class).isEnabled()) {
                SetVisibility setVisibility = new SetVisibility();
                setVisibility.setAllVisible(true);
                callbackInfoReturnable.setReturnValue(setVisibility);
            }
        }
    }
}
