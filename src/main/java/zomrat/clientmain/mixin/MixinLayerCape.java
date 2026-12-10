package zomrat.clientmain.mixin;

import zomrat.clientmisc.cosmetics.CosmeticsManager;
import zomrat.clientvisual.capes.CapeHolder;
import zomrat.clientvisual.capes.SmoothCapeRenderer;
import zomrat.clientvisual.capes.WaveyCapes;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerCape;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@SideOnly(Side.CLIENT)
@Mixin(LayerCape.class)
public class MixinLayerCape {

    @Shadow
    @Final
    private RenderPlayer playerRenderer;

    /**
     * @author zomrat
     * @reason Built-in WaveyCapes smooth cape simulation and custom cosmetics rendering
     */
    @Overwrite
    public void doRenderLayer(AbstractClientPlayer entitylivingbaseIn, float p_177141_2_, float p_177141_3_, float partialTicks, float p_177141_5_, float p_177141_6_, float p_177141_7_, float scale) {
        ResourceLocation customCape = CosmeticsManager.getInstance().getCustomCape(entitylivingbaseIn.getName());
        ResourceLocation capeLocation = customCape != null ? customCape : entitylivingbaseIn.getLocationCape();

        if (capeLocation != null && !entitylivingbaseIn.isInvisible() && entitylivingbaseIn.isWearing(EnumPlayerModelParts.CAPE)) {
            try {
                if (entitylivingbaseIn instanceof CapeHolder) {
                    ((CapeHolder) entitylivingbaseIn).updateSimulation(entitylivingbaseIn, WaveyCapes.PART_COUNT);
                }

                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                this.playerRenderer.bindTexture(capeLocation);
                GlStateManager.pushMatrix();
                SmoothCapeRenderer.INSTANCE.renderSmoothCape(this.playerRenderer, entitylivingbaseIn, partialTicks);
                GlStateManager.popMatrix();
            } catch (Throwable ignored) {
            }
        }
    }
}





