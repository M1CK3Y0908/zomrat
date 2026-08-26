package arcadium.clientmain.mixin;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.SkinLayers3D;
import arcadium.clientvisual.skins.SkinUtil;
import arcadium.clientvisual.skins.accessor.IPlayerEntityModelAccessor;
import arcadium.clientvisual.skins.accessor.IPlayerSkinLayers;
import arcadium.clientvisual.skins.renderlayers.BodyLayerFeatureRenderer;
import arcadium.clientvisual.skins.renderlayers.HeadLayerFeatureRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(RenderPlayer.class)
public abstract class MixinRenderPlayer extends RendererLivingEntity<AbstractClientPlayer> implements IPlayerEntityModelAccessor {

    @Shadow
    private boolean smallArms;

    private HeadLayerFeatureRenderer headLayer3D;
    private BodyLayerFeatureRenderer bodyLayer3D;

    public MixinRenderPlayer(RenderManager renderManagerIn, ModelBase modelBaseIn, float shadowSizeIn) {
        super(renderManagerIn, modelBaseIn, shadowSizeIn);
    }

    @Inject(method = "<init>*", at = @At("RETURN"))
    public void onCreate(CallbackInfo info) {
        this.headLayer3D = new HeadLayerFeatureRenderer((RenderPlayer) (Object) this);
        this.bodyLayer3D = new BodyLayerFeatureRenderer((RenderPlayer) (Object) this);
    }

    @Inject(method = "setModelVisibilities", at = @At("RETURN"))
    private void setModelProperties(AbstractClientPlayer abstractClientPlayer, CallbackInfo info) {
        SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
        if (mod == null || !mod.isEnabled()) {
            return;
        }
        ModelPlayer playerModel = getMainModel();
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        float lodDist = mod.renderDistanceLOD.getValue();
        if (mc.thePlayer.getPositionVector().squareDistanceTo(abstractClientPlayer.getPositionVector()) < lodDist * lodDist) {
            if (mod.enableHat.getValue()) playerModel.bipedHeadwear.showModel = false;
            if (mod.enableJacket.getValue()) playerModel.bipedBodyWear.showModel = false;
            if (mod.enableLeftSleeve.getValue()) playerModel.bipedLeftArmwear.showModel = false;
            if (mod.enableRightSleeve.getValue()) playerModel.bipedRightArmwear.showModel = false;
            if (mod.enableLeftPants.getValue()) playerModel.bipedLeftLegwear.showModel = false;
            if (mod.enableRightPants.getValue()) playerModel.bipedRightLegwear.showModel = false;
        } else {
            if (!abstractClientPlayer.isSpectator()) {
                playerModel.bipedHeadwear.showModel = true;
                playerModel.bipedBodyWear.showModel = true;
                playerModel.bipedLeftArmwear.showModel = true;
                playerModel.bipedRightArmwear.showModel = true;
                playerModel.bipedLeftLegwear.showModel = true;
                playerModel.bipedRightLegwear.showModel = true;
            }
        }
    }

    @Override
    public HeadLayerFeatureRenderer getHeadLayer() {
        return this.headLayer3D;
    }

    @Override
    public BodyLayerFeatureRenderer getBodyLayer() {
        return this.bodyLayer3D;
    }

    @Override
    public boolean hasThinArms() {
        return this.smallArms;
    }

    @Shadow
    public abstract ModelPlayer getMainModel();

    @Inject(method = "renderRightArm", at = @At("RETURN"))
    public void renderRightArm(AbstractClientPlayer player, CallbackInfo info) {
        renderFirstPersonArm(player, 3);
    }

    @Inject(method = "renderLeftArm", at = @At("RETURN"))
    public void renderLeftArm(AbstractClientPlayer player, CallbackInfo info) {
        renderFirstPersonArm(player, 2);
    }

    private void renderFirstPersonArm(AbstractClientPlayer player, int layerId) {
        SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
        if (mod == null || !mod.isEnabled()) return;
        if (layerId == 3 && !mod.enableRightSleeve.getValue()) return;
        if (layerId == 2 && !mod.enableLeftSleeve.getValue()) return;

        ModelPlayer modelplayer = getMainModel();
        float pixelScaling = mod.baseVoxelSize.getValue();
        IPlayerSkinLayers settings = (IPlayerSkinLayers) player;
        if (settings.getSkinLayers() == null && !setupModel(player, settings)) {
            return;
        }
        GlStateManager.pushMatrix();
        if (layerId == 3) {
            modelplayer.bipedRightArm.postRender(0.0625F);
        } else {
            modelplayer.bipedLeftArm.postRender(0.0625F);
        }
        GlStateManager.scale(0.0625, 0.0625, 0.0625);
        GlStateManager.scale(pixelScaling, pixelScaling, pixelScaling);
        if (!smallArms) {
            settings.getSkinLayers()[layerId].x = -0.998f * 16f;
        } else {
            settings.getSkinLayers()[layerId].x = -0.499f * 16f;
        }
        this.bindTexture(player.getLocationSkin());
        settings.getSkinLayers()[layerId].render(false);
        GlStateManager.popMatrix();
    }

    private boolean setupModel(AbstractClientPlayer abstractClientPlayerEntity, IPlayerSkinLayers settings) {
        if (!SkinUtil.hasCustomSkin(abstractClientPlayerEntity)) {
            return false;
        }
        ResourceLocation curSkin = abstractClientPlayerEntity.getLocationSkin();
        if (settings.getLastSkinLocation() == null || !settings.getLastSkinLocation().equals(curSkin)) {
            settings.setupSkinLayers(null);
            settings.setupHeadLayers(null);
        }
        return SkinUtil.setup3dLayers(abstractClientPlayerEntity, settings, smallArms);
    }
}
