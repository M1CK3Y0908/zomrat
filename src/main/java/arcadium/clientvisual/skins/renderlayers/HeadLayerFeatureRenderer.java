package arcadium.clientvisual.skins.renderlayers;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.SkinLayers3D;
import arcadium.clientvisual.skins.SkinUtil;
import arcadium.clientvisual.skins.accessor.IPlayerEntityModelAccessor;
import arcadium.clientvisual.skins.accessor.IPlayerSkinLayers;
import arcadium.clientvisual.skins.render.CustomizableModelPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.HashSet;
import java.util.Set;

public class HeadLayerFeatureRenderer implements LayerRenderer<AbstractClientPlayer> {
    private final Set<Item> hideHeadLayers = new HashSet<>();
    private final boolean thinArms;
    private static final Minecraft mc = Minecraft.getMinecraft();
    private final RenderPlayer playerRenderer;

    public HeadLayerFeatureRenderer(RenderPlayer playerRenderer) {
        this.thinArms = ((IPlayerEntityModelAccessor) playerRenderer).hasThinArms();
        this.playerRenderer = playerRenderer;
        hideHeadLayers.add(Items.skull);
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        SkinLayers3D mod = (SkinLayers3D) Arcadium.moduleManager.getModule(SkinLayers3D.class);
        if (mod == null || !mod.isEnabled() || player.isInvisible() || !mod.enableHat.getValue()) {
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

        ItemStack itemStack = player.getEquipmentInSlot(1);
        if (itemStack != null && hideHeadLayers.contains(itemStack.getItem())) {
            return;
        }

        boolean isWearingHat = player.isWearing(EnumPlayerModelParts.HAT);
        if (!isWearingHat && mc.thePlayer != null && (player == mc.thePlayer || player.getName().equalsIgnoreCase(mc.thePlayer.getName()))) {
            isWearingHat = mc.gameSettings.getModelParts().contains(EnumPlayerModelParts.HAT);
        }
        if (!isWearingHat) {
            return;
        }

        IPlayerSkinLayers settings = (IPlayerSkinLayers) player;
        if (settings.getLastSkinLocation() == null || !settings.getLastSkinLocation().equals(curSkinLoc)) {
            settings.setupSkinLayers(null);
            settings.setupHeadLayers(null);
        }

        if (settings.getHeadLayers() == null && !SkinUtil.setup3dLayers(player, settings, thinArms)) {
            return;
        }

        renderCustomHelmet(settings, player, mod);
    }

    public void renderCustomHelmet(IPlayerSkinLayers settings, AbstractClientPlayer player, SkinLayers3D mod) {
        CustomizableModelPart headPart = settings.getHeadLayers();
        if (headPart == null || playerRenderer.getMainModel().bipedHead.isHidden) {
            return;
        }
        float voxelSize = mod.headVoxelSize.getValue();

        playerRenderer.bindTexture(player.getLocationSkin());
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(516, 0.003921569F);
        GlStateManager.enableDepth();

        GlStateManager.pushMatrix();
        if (player.isSneaking()) {
            GlStateManager.translate(0.0F, 0.2F, 0.0F);
        }
        playerRenderer.getMainModel().bipedHead.postRender(0.0625F);
        GlStateManager.scale(0.0625, 0.0625, 0.0625);
        GlStateManager.scale(voxelSize, voxelSize, voxelSize);

        boolean tintRed = player.hurtTime > 0 || player.deathTime > 0;
        headPart.render(tintRed);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
