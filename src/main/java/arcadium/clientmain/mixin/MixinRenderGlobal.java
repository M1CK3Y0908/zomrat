package arcadium.clientmain.mixin;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.HighLight;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal {
    @Inject(method = "drawSelectionBox", at = @At("HEAD"), cancellable = true)
    private void onDrawSelectionBox(EntityPlayer player, MovingObjectPosition movingObjectPositionIn, int execute, float partialTicks, CallbackInfo ci) {
        if (Arcadium.moduleManager != null) {
            HighLight highLight = (HighLight) Arcadium.moduleManager.getModule(HighLight.class);
            if (highLight != null && highLight.isEnabled()) {
                ci.cancel();
            }
        }
    }
}
