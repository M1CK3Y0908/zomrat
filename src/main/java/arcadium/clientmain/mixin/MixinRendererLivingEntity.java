package arcadium.clientmain.mixin;

import arcadium.Arcadium;
import arcadium.clientmisc.event.EventManager;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientmisc.event.impl.RenderLivingEvent;
import arcadium.clientother.module.modules.ESP;
import arcadium.clientother.module.modules.NameTags;
import arcadium.clientother.module.modules.HurtColor;
import arcadium.clientvisual.skins.accessor.IPlayerEntityModelAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SideOnly(Side.CLIENT)
@Mixin(
        value = {RendererLivingEntity.class},
        priority = 9991
)
public abstract class MixinRendererLivingEntity<T extends EntityLivingBase> extends Render<T> {
    protected MixinRendererLivingEntity(RenderManager renderManager) {
        super(renderManager);
    }

    @Inject(
            method = {"doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void doRender(T entityLivingBase, double double2, double double3, double double4, float float5, float float6, CallbackInfo callbackInfo) {
        RenderLivingEvent event = new RenderLivingEvent(EventType.PRE, entityLivingBase);
        EventManager.call(event);
        if (event.isCancelled()) {
            callbackInfo.cancel();
        }
    }

    @Inject(
            method = {"doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V"},
            at = {@At("RETURN")}
    )
    private void postRender(T entityLivingBase, double double2, double double3, double double4, float float5, float float6, CallbackInfo callbackInfo) {
        EventManager.call(new RenderLivingEvent(EventType.POST, entityLivingBase));
    }

    @Inject(
            method = {"canRenderName(Lnet/minecraft/entity/EntityLivingBase;)Z"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void canRenderName(T entityLivingBase, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (Arcadium.moduleManager != null) {
            NameTags nameTags = (NameTags) Arcadium.moduleManager.modules.get(NameTags.class);
            if (nameTags.isEnabled() && nameTags.shouldRenderTags(entityLivingBase)) {
                callbackInfoReturnable.setReturnValue(false);
            } else {
                ESP esp = (ESP) Arcadium.moduleManager.modules.get(ESP.class);
                if (esp.isEnabled() && !esp.isOutlineEnabled()) {
                    callbackInfoReturnable.setReturnValue(false);
                }
            }
        }
    }

    @Inject(method = "renderModel", at = @At("TAIL"))
    protected void renderModelLayers(T entityLivingBase, float p_renderModel_2_, float p_renderModel_3_,
            float p_renderModel_4_, float p_renderModel_5_, float p_renderModel_6_, float p_renderModel_7_, CallbackInfo info) {
        if (!(this instanceof IPlayerEntityModelAccessor) || !(entityLivingBase instanceof AbstractClientPlayer)) {
            return;
        }
        boolean flag = !entityLivingBase.isInvisible();
        boolean flag1 = (!flag && !entityLivingBase.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer));
        if (flag || flag1) {
            IPlayerEntityModelAccessor playerRenderer = (IPlayerEntityModelAccessor) this;
            AbstractClientPlayer player = (AbstractClientPlayer) entityLivingBase;
            if (flag1) {
                GlStateManager.pushMatrix();
                GlStateManager.color(1.0F, 1.0F, 1.0F, 0.15F);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.alphaFunc(516, 0.003921569F);
            }
            if (playerRenderer.getHeadLayer() != null) {
                playerRenderer.getHeadLayer().doRenderLayer(player, p_renderModel_2_, p_renderModel_3_, 0.0F, p_renderModel_4_, p_renderModel_5_, p_renderModel_6_, p_renderModel_7_);
            }
            if (playerRenderer.getBodyLayer() != null) {
                playerRenderer.getBodyLayer().doRenderLayer(player, p_renderModel_2_, p_renderModel_3_, 0.0F, p_renderModel_4_, p_renderModel_5_, p_renderModel_6_, p_renderModel_7_);
            }
            if (flag1) {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.popMatrix();
                GlStateManager.depthMask(true);
            }
        }
    }

    @Inject(method = "getColorMultiplier(Lnet/minecraft/entity/EntityLivingBase;FF)I", at = @At("HEAD"), cancellable = true)
    protected void getColorMultiplier(T entitylivingbaseIn, float lightBrightness, float partialTickTime, CallbackInfoReturnable<Integer> cir) {
        if (Arcadium.moduleManager != null) {
            HurtColor hurtColor = (HurtColor) Arcadium.moduleManager.getModule(HurtColor.class);
            if (hurtColor != null && hurtColor.isEnabled() && (entitylivingbaseIn.hurtTime > 0 || entitylivingbaseIn.deathTime > 0)) {
                cir.setReturnValue(hurtColor.getColor());
            }
        }
    }
}
