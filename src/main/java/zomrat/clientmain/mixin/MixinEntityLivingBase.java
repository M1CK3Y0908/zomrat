package zomrat.clientmain.mixin;

import zomrat.Zomrat;
import zomrat.clientmisc.event.EventManager;
import zomrat.clientmisc.event.impl.StrafeEvent;
import zomrat.clientother.management.RotationState;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@SideOnly(Side.CLIENT)
@Mixin(value = {EntityLivingBase.class}, priority = 9999)
public abstract class MixinEntityLivingBase extends MixinEntity {
    @ModifyVariable(
            method = {"jump"},
            at = @At("STORE"),
            ordinal = 0
    )
    private float jump(float float1) {
        return (Entity) ((Object) this) instanceof EntityPlayerSP && RotationState.isActived()
                ? RotationState.getSmoothedYaw() * (float) (Math.PI / 180.0)
                : float1;
    }

    @Redirect(
            method = {"moveEntityWithHeading"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityLivingBase;moveFlying(FFF)V"
            )
    )
    private void moveEntityWithHeading(EntityLivingBase entityLivingBase, float float2, float float3, float float4) {
        if ((Entity) ((Object) this) instanceof EntityPlayerSP) {
            StrafeEvent event = new StrafeEvent(float2, float3, float4);
            EventManager.call(event);
            float2 = event.getStrafe();
            float3 = event.getForward();
            float4 = event.getFriction();
            boolean actived = RotationState.isActived();
            float yaw = this.rotationYaw;
            if (actived) {
                this.rotationYaw = RotationState.getSmoothedYaw();
            }
            entityLivingBase.moveFlying(float2, float3, float4);
            if (actived) {
                this.rotationYaw = yaw;
            }
        } else {
            entityLivingBase.moveFlying(float2, float3, float4);
        }
    }

    @ModifyVariable(
            method = {"moveEntityWithHeading"},
            name = {"f3"},
            at = @At("STORE")
    )
    private float moveEntityWithHeading(float float1) {
        return float1;
    }

    @org.spongepowered.asm.mixin.injection.Inject(method = "getArmSwingAnimationEnd", at = @At("HEAD"), cancellable = true)
    private void onGetArmSwingAnimationEnd(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Integer> cir) {
        if ((Entity) ((Object) this) instanceof EntityPlayerSP && Zomrat.moduleManager != null) {
            zomrat.clientother.module.modules.ViewModel vm = (zomrat.clientother.module.modules.ViewModel) Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.ViewModel.class);
            if (vm != null && vm.isEnabled()) {
                int base = 6;
                EntityLivingBase self = (EntityLivingBase) (Object) this;
                if (self.isPotionActive(net.minecraft.potion.Potion.digSpeed)) {
                    base = 6 - (1 + self.getActivePotionEffect(net.minecraft.potion.Potion.digSpeed).getAmplifier());
                } else if (self.isPotionActive(net.minecraft.potion.Potion.digSlowdown)) {
                    base = 6 + (1 + self.getActivePotionEffect(net.minecraft.potion.Potion.digSlowdown).getAmplifier()) * 2;
                }
                float speed = Math.max(0.1F, vm.swingSpeed.getValue());
                int adjusted = Math.max(1, (int) Math.round(base / speed));
                cir.setReturnValue(adjusted);
            }
        }
    }
}
