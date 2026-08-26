package arcadium.clientvisual.skins.renderlayers;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.SkinLayers3D;
import arcadium.clientvisual.skins.SkinUtil;
import arcadium.clientvisual.skins.accessor.IPlayerEntityModelAccessor;
import arcadium.clientvisual.skins.accessor.IPlayerSkinLayers;
import arcadium.clientvisual.skins.render.CustomizableModelPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class BodyLayerFeatureRenderer implements LayerRenderer<AbstractClientPlayer> {
    private final RenderPlayer playerRenderer;
    private final boolean thinArms;
    private static final Minecraft mc = Minecraft.getMinecraft();
    private final List<Layer> bodyLayers = new ArrayList<>();

    public BodyLayerFeatureRenderer(RenderPlayer playerRenderer) {
        this.playerRenderer = playerRenderer;
        this.thinArms = ((IPlayerEntityModelAccessor) playerRenderer).hasThinArms();

        bodyLayers.add(new Layer(0, false, EnumPlayerModelParts.LEFT_PANTS_LEG, Shape.LEGS, () -> playerRenderer.getMainModel().bipedLeftLeg, () -> {
            SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
            return mod != null && mod.isEnabled() && mod.enableLeftPants.getValue();
        }));
        bodyLayers.add(new Layer(1, false, EnumPlayerModelParts.RIGHT_PANTS_LEG, Shape.LEGS, () -> playerRenderer.getMainModel().bipedRightLeg, () -> {
            SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
            return mod != null && mod.isEnabled() && mod.enableRightPants.getValue();
        }));
        bodyLayers.add(new Layer(2, false, EnumPlayerModelParts.LEFT_SLEEVE, thinArms ? Shape.ARMS_SLIM : Shape.ARMS, () -> playerRenderer.getMainModel().bipedLeftArm, () -> {
            SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
            return mod != null && mod.isEnabled() && mod.enableLeftSleeve.getValue();
        }));
        bodyLayers.add(new Layer(3, true, EnumPlayerModelParts.RIGHT_SLEEVE, thinArms ? Shape.ARMS_SLIM : Shape.ARMS, () -> playerRenderer.getMainModel().bipedRightArm, () -> {
            SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
            return mod != null && mod.isEnabled() && mod.enableRightSleeve.getValue();
        }));
        bodyLayers.add(new Layer(4, false, EnumPlayerModelParts.JACKET, Shape.BODY, () -> playerRenderer.getMainModel().bipedBody, () -> {
            SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
            return mod != null && mod.isEnabled() && mod.enableJacket.getValue();
        }));
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
        if (mod == null || !mod.isEnabled() || player.isInvisible()) {
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        ResourceLocation curSkinLoc = player.getLocationSkin();
        if (curSkinLoc == null) {
            return;
        }
        float lodDist = mod.renderDistanceLOD.getValue();
        if (mc.thePlayer.getPositionVector().squareDistanceTo(player.getPositionVector()) > lodDist * lodDist) {
            return;
        }

        IPlayerSkinLayers settings = (IPlayerSkinLayers) player;
        if (settings.getLastSkinLocation() == null || !settings.getLastSkinLocation().equals(curSkinLoc)) {
            settings.setupSkinLayers(null);
            settings.setupHeadLayers(null);
        }

        if (settings.getSkinLayers() == null && !SkinUtil.setup3dLayers(player, settings, thinArms)) {
            return;
        }

        renderLayers(player, settings.getSkinLayers(), mod);
    }

    public void renderLayers(AbstractClientPlayer player, CustomizableModelPart[] layers, SkinLayers3D mod) {
        if (layers == null) return;
        float baseVoxel = mod.baseVoxelSize.getValue();
        float heightScaling = 1.035f;
        boolean redTint = player.hurtTime > 0 || player.deathTime > 0;

        playerRenderer.bindTexture(player.getLocationSkin());
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(516, 0.003921569F);
        GlStateManager.enableDepth();

        for (Layer layer : bodyLayers) {
            boolean isWearing = player.isWearing(layer.modelPart);
            if (!isWearing && mc.thePlayer != null && (player == mc.thePlayer || player.getName().equalsIgnoreCase(mc.thePlayer.getName()))) {
                isWearing = mc.gameSettings.getModelParts().contains(layer.modelPart);
            }

            if (isWearing && layer.configGetter.get()) {
                GlStateManager.pushMatrix();
                if (player.isSneaking()) {
                    GlStateManager.translate(0.0F, 0.2F, 0.0F);
                }
                layer.vanillaGetter.get().postRender(0.0625F);

                if (layer.shape == Shape.ARMS) {
                    layers[layer.layersId].x = 0.998f * 16;
                } else if (layer.shape == Shape.ARMS_SLIM) {
                    layers[layer.layersId].x = 0.499f * 16;
                }

                float widthScaling = (layer.shape == Shape.BODY) ? mod.bodyVoxelWidth.getValue() : baseVoxel;

                if (layer.mirrored) {
                    layers[layer.layersId].x *= -1;
                }
                GlStateManager.scale(0.0625, 0.0625, 0.0625);
                GlStateManager.scale(widthScaling, heightScaling, baseVoxel);
                layers[layer.layersId].y = layer.shape.yOffsetMagicValue;

                layers[layer.layersId].render(redTint);
                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }

    private static class Layer {
        int layersId;
        boolean mirrored;
        EnumPlayerModelParts modelPart;
        Shape shape;
        Supplier<ModelRenderer> vanillaGetter;
        Supplier<Boolean> configGetter;

        public Layer(int layersId, boolean mirrored, EnumPlayerModelParts modelPart, Shape shape,
                     Supplier<ModelRenderer> vanillaGetter, Supplier<Boolean> configGetter) {
            this.layersId = layersId;
            this.mirrored = mirrored;
            this.modelPart = modelPart;
            this.shape = shape;
            this.vanillaGetter = vanillaGetter;
            this.configGetter = configGetter;
        }
    }

    private enum Shape {
        HEAD(0), BODY(0.6f), LEGS(-0.2f), ARMS(0.4f), ARMS_SLIM(0.4f);

        private final float yOffsetMagicValue;

        Shape(float yOffsetMagicValue) {
            this.yOffsetMagicValue = yOffsetMagicValue;
        }
    }
}
