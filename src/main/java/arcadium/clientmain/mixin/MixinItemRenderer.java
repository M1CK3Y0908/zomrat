package arcadium.clientmain.mixin;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.ViewModel;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(ItemRenderer.class)
public abstract class MixinItemRenderer {

    @Inject(
            method = "renderItemInFirstPerson",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms$TransformType;)V"
            )
    )
    private void onRenderItemPre(float partialTicks, CallbackInfo ci) {
        if (Arcadium.moduleManager == null) return;

        // ViewModel 矩阵变换
        ViewModel vm = (ViewModel) Arcadium.moduleManager.getModule(ViewModel.class);
        if (vm != null && vm.isEnabled()) {
            GlStateManager.translate(vm.posX.getValue(), vm.posY.getValue(), vm.posZ.getValue());
            GlStateManager.scale(vm.scaleX.getValue(), vm.scaleY.getValue(), vm.scaleZ.getValue());
            GlStateManager.rotate(vm.rotX.getValue(), 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(vm.rotY.getValue(), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(vm.rotZ.getValue(), 0.0F, 0.0F, 1.0F);
        }
    }
}
