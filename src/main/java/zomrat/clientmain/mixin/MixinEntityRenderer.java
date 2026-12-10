package zomrat.clientmain.mixin;

import zomrat.Zomrat;
import zomrat.clientmisc.data.Box;
import zomrat.clientmisc.event.EventManager;
import zomrat.clientmisc.event.impl.PickEvent;
import zomrat.clientmisc.event.impl.RaytraceEvent;
import zomrat.clientmisc.event.impl.Render3DEvent;
import zomrat.clientother.module.modules.ViewClip;
import zomrat.clientother.module.modules.NoHurtCam;
import zomrat.clientother.module.modules.PerspectiveFollowing;
import zomrat.clientother.module.modules.FreeLook;
import zomrat.clientother.module.modules.FreeCam;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;

@SideOnly(Side.CLIENT)
@Mixin(value = {EntityRenderer.class}, priority = 9999)
public abstract class MixinEntityRenderer {
    @Unique
    private Box<Integer> slot = null;
    @Unique
    private Box<ItemStack> using = null;
    @Unique
    private Box<Integer> useCount = null;
    @Shadow
    private Minecraft mc;
    @Shadow
    private float thirdPersonDistance;

    @Inject(
            method = {"updateCameraAndRender"},
            at = {@At("HEAD")}
    )
    private void updateCameraAndRender(float float1, long long2, CallbackInfo callbackInfo) {
        FreeCam.onRenderFrame();
    }

    @Redirect(
            method = "updateCameraAndRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;setAngles(FF)V"
            )
    )
    private void redirectSetAngles(EntityPlayerSP entityPlayerSP, float yaw, float pitch) {
        if (Zomrat.moduleManager != null) {
            FreeLook freeLook = (FreeLook) Zomrat.moduleManager.modules.get(FreeLook.class);
            if (freeLook != null && freeLook.isEnabled() && FreeLook.active) {
                FreeLook.handleMouseDelta(yaw, pitch, freeLook.invert.getValue());
                return;
            }

            FreeCam freeCam = (FreeCam) Zomrat.moduleManager.modules.get(FreeCam.class);
            if (freeCam != null && freeCam.isEnabled() && FreeCam.cameraEntity != null) {
                FreeCam.cameraEntity.rotationYaw += yaw;
                FreeCam.cameraEntity.rotationPitch = net.minecraft.util.MathHelper.clamp_float(FreeCam.cameraEntity.rotationPitch - pitch, -90.0F, 90.0F);
                FreeCam.cameraEntity.prevRotationYaw = FreeCam.cameraEntity.rotationYaw;
                FreeCam.cameraEntity.prevRotationPitch = FreeCam.cameraEntity.rotationPitch;
                FreeCam.cameraEntity.rotationYawHead = FreeCam.cameraEntity.rotationYaw;
                FreeCam.cameraEntity.prevRotationYawHead = FreeCam.cameraEntity.rotationYaw;
                return;
            }
        }
        entityPlayerSP.setAngles(yaw, pitch);
    }

    @Inject(
            method = {"updateCameraAndRender"},
            at = {@At("RETURN")}
    )
    private void postUpdateCameraAndRender(float float1, long long2, CallbackInfo callbackInfo) {
        if (this.slot != null) {
            this.mc.thePlayer.inventory.currentItem = this.slot.value;
            this.slot = null;
        }
        if (this.using != null) {
            ((IAccessorEntityPlayer) this.mc.thePlayer).setItemInUse(this.using.value);
            this.using = null;
        }
        if (this.useCount != null) {
            ((IAccessorEntityPlayer) this.mc.thePlayer).setItemInUseCount(this.useCount.value);
            this.useCount = null;
        }
    }

    @Inject(
            method = {"updateRenderer"},
            at = {@At("HEAD")}
    )
    private void updateRenderer(CallbackInfo callbackInfo) {

    }

    @Inject(
            method = {"updateRenderer"},
            at = {@At("RETURN")}
    )
    private void postUpdateRenderer(CallbackInfo callbackInfo) {
        if (this.slot != null) {
            this.mc.thePlayer.inventory.currentItem = this.slot.value;
            this.slot = null;
        }
    }

    @Inject(
            method = {"renderWorldPass"},
            at = {@At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/renderer/EntityRenderer;renderHand:Z",
                    shift = At.Shift.BEFORE
            )}
    )
    private void renderWorldPass(int integer, float float2, long long3, CallbackInfo callbackInfo) {
        EventManager.call(new Render3DEvent(float2));
    }

    @ModifyConstant(
            method = {"hurtCameraEffect"},
            constant = {@Constant(
                    floatValue = 14.0F,
                    ordinal = 0
            )}
    )
    private float hurtCameraEffect(float float1) {
        if (Zomrat.moduleManager == null) {
            return float1;
        } else {
            NoHurtCam noHurtCam = (NoHurtCam) Zomrat.moduleManager.modules.get(NoHurtCam.class);
            return noHurtCam.isEnabled() ? float1 * (float) noHurtCam.multiplier.getValue().intValue() / 100.0F : float1;
        }
    }

    @ModifyConstant(
            method = {"getMouseOver"},
            constant = {@Constant(
                    doubleValue = 3.0,
                    ordinal = 1
            )}
    )
    private double getMouseOver(double range) {
        PickEvent event = new PickEvent(range);
        EventManager.call(event);
        return event.getRange();
    }

    @ModifyVariable(
            method = {"getMouseOver"},
            at = @At("STORE"),
            name = {"d0"}
    )
    private double storeMouseOver(double range) {
        RaytraceEvent event = new RaytraceEvent(range);
        EventManager.call(event);
        return event.getRange();
    }

    @Inject(
            method = {"getMouseOver"},
            at = {@At(
                    value = "INVOKE",
                    target = "Ljava/util/List;size()I",
                    ordinal = 0
            )},
            locals = LocalCapture.CAPTURE_FAILSOFT
    )
    private void a(
            float float1,
            CallbackInfo callbackInfo,
            Entity entity,
            double double4,
            double double5,
            Vec3 vec36,
            boolean boolean7,
            int integer8,
            Vec3 vec39,
            Vec3 vec310,
            Vec3 vec311,
            float float12,
            List<Entity> list,
            double double14,
            int integer15
    ) {
    }

    @Redirect(
            method = {"orientCamera"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/Vec3;distanceTo(Lnet/minecraft/util/Vec3;)D"
            )
    )
    private double v(Vec3 vec31, Vec3 vec32) {
        if (Zomrat.moduleManager == null) {
            return vec31.distanceTo(vec32);
        } else {
            return Zomrat.moduleManager.modules.get(ViewClip.class).isEnabled() ? (double) this.thirdPersonDistance : vec31.distanceTo(vec32);
        }
    }

    @Redirect(
            method = "orientCamera",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;rotationYaw:F",
                    opcode = org.objectweb.asm.Opcodes.GETFIELD
            )
    )
    private float getOrientCameraYaw(Entity entity) {
        if (Zomrat.moduleManager != null) {
            FreeLook freeLook = (FreeLook) Zomrat.moduleManager.modules.get(FreeLook.class);
            if (freeLook != null && freeLook.isEnabled() && FreeLook.active) {
                return FreeLook.cameraYaw;
            }
        }
        return entity.rotationYaw;
    }

    @Redirect(
            method = "orientCamera",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;prevRotationYaw:F",
                    opcode = org.objectweb.asm.Opcodes.GETFIELD
            )
    )
    private float getOrientCameraPrevYaw(Entity entity) {
        if (Zomrat.moduleManager != null) {
            FreeLook freeLook = (FreeLook) Zomrat.moduleManager.modules.get(FreeLook.class);
            if (freeLook != null && freeLook.isEnabled() && FreeLook.active) {
                return FreeLook.prevCameraYaw;
            }
        }
        return entity.prevRotationYaw;
    }

    @Redirect(
            method = "orientCamera",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;rotationPitch:F",
                    opcode = org.objectweb.asm.Opcodes.GETFIELD
            )
    )
    private float getOrientCameraPitch(Entity entity) {
        if (Zomrat.moduleManager != null) {
            FreeLook freeLook = (FreeLook) Zomrat.moduleManager.modules.get(FreeLook.class);
            if (freeLook != null && freeLook.isEnabled() && FreeLook.active) {
                return FreeLook.cameraPitch;
            }
        }
        return entity.rotationPitch;
    }

    @Redirect(
            method = "orientCamera",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;prevRotationPitch:F",
                    opcode = org.objectweb.asm.Opcodes.GETFIELD
            )
    )
    private float getOrientCameraPrevPitch(Entity entity) {
        if (Zomrat.moduleManager != null) {
            FreeLook freeLook = (FreeLook) Zomrat.moduleManager.modules.get(FreeLook.class);
            if (freeLook != null && freeLook.isEnabled() && FreeLook.active) {
                return FreeLook.prevCameraPitch;
            }
        }
        return entity.prevRotationPitch;
    }

    @Inject(method = "orientCamera", at = @At("TAIL"))
    private void onOrientCameraTail(float partialTicks, CallbackInfo ci) {
        if (Zomrat.moduleManager != null) {
            zomrat.clientother.module.modules.MotionCamera motionCamera = (zomrat.clientother.module.modules.MotionCamera) Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.MotionCamera.class);
            if (motionCamera != null && motionCamera.isEnabled()) {
                motionCamera.applyCameraTransforms(partialTicks);
            }
        }
    }

    @Redirect(
            method = {"setupFog"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;getMaterial()Lnet/minecraft/block/material/Material;"
            )
    )
    private Material x(Block block) {
        if (Zomrat.moduleManager == null) {
            return block.getMaterial();
        } else {
            return Zomrat.moduleManager.modules.get(ViewClip.class).isEnabled() ? Material.air : block.getMaterial();
        }
    }

    @Redirect(
            method = {"updateFogColor"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityLivingBase;isPotionActive(Lnet/minecraft/potion/Potion;)Z"
            )
    )
    private boolean y(EntityLivingBase entityLivingBase, Potion potion) {

        return ((IAccessorEntityLivingBase) entityLivingBase).getActivePotionsMap().containsKey(potion.id);
    }

    @Redirect(
            method = {"setupFog"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityLivingBase;isPotionActive(Lnet/minecraft/potion/Potion;)Z"
            )
    )
    private boolean q(EntityLivingBase entityLivingBase, Potion potion) {

        return ((IAccessorEntityLivingBase) entityLivingBase).getActivePotionsMap().containsKey(potion.id);
    }

    @Redirect(
            method = {"setupCameraTransform"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;isPotionActive(Lnet/minecraft/potion/Potion;)Z"
            )
    )
    private boolean c(EntityPlayerSP entityPlayerSP, Potion potion) {

        return ((IAccessorEntityLivingBase) entityPlayerSP).getActivePotionsMap().containsKey(potion.id);
    }

    @Inject(
            method = "setupViewBobbing",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onSetupViewBobbing(float partialTicks, CallbackInfo ci) {
        if (Zomrat.moduleManager != null) {
            PerspectiveFollowing pf = (PerspectiveFollowing) Zomrat.moduleManager.modules.get(PerspectiveFollowing.class);
            if (pf != null && pf.isEnabled() && this.mc.getRenderViewEntity() instanceof net.minecraft.entity.player.EntityPlayer) {
                ci.cancel();
                net.minecraft.entity.player.EntityPlayer entityplayer = (net.minecraft.entity.player.EntityPlayer) this.mc.getRenderViewEntity();
                float f = entityplayer.distanceWalkedModified - entityplayer.prevDistanceWalkedModified;
                float f1 = -(entityplayer.distanceWalkedModified + f * partialTicks);
                float mult = pf.level.getValue();
                float f2 = (entityplayer.prevCameraYaw + (entityplayer.cameraYaw - entityplayer.prevCameraYaw) * partialTicks) * mult;
                float f3 = (entityplayer.prevCameraPitch + (entityplayer.cameraPitch - entityplayer.prevCameraPitch) * partialTicks) * mult;
                net.minecraft.client.renderer.GlStateManager.translate(net.minecraft.util.MathHelper.sin(f1 * (float) Math.PI) * f2 * 0.5F, -Math.abs(net.minecraft.util.MathHelper.cos(f1 * (float) Math.PI) * f2), 0.0F);
                net.minecraft.client.renderer.GlStateManager.rotate(net.minecraft.util.MathHelper.sin(f1 * (float) Math.PI) * f2 * 3.0F, 0.0F, 0.0F, 1.0F);
                net.minecraft.client.renderer.GlStateManager.rotate(Math.abs(net.minecraft.util.MathHelper.cos(f1 * (float) Math.PI - 0.2F) * f2) * 5.0F, 1.0F, 0.0F, 0.0F);
                net.minecraft.client.renderer.GlStateManager.rotate(f3, 1.0F, 0.0F, 0.0F);
            }
        }
    }
}
