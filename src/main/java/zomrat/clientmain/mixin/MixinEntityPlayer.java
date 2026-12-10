package zomrat.clientmain.mixin;

import zomrat.clientvisual.capes.CapeHolder;
import zomrat.clientvisual.capes.sim.StickSimulation;
import zomrat.clientvisual.skins.accessor.IPlayerSkinLayers;
import zomrat.clientvisual.skins.render.CustomizableModelPart;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SideOnly(Side.CLIENT)
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer extends EntityLivingBase implements IPlayerSkinLayers, CapeHolder {

    public MixinEntityPlayer(World worldIn) {
        super(worldIn);
    }

    private StickSimulation stickSimulation;

    @Override
    public StickSimulation getSimulation() {
        if (this.stickSimulation == null) {
            this.stickSimulation = new StickSimulation();
        }
        return this.stickSimulation;
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void updateWaveyCape(CallbackInfo info) {
        if ((Object) this instanceof EntityPlayer) {
            simulate((EntityPlayer) (Object) this);
        }
    }

    private CustomizableModelPart headLayer;
    private CustomizableModelPart[] skinLayers;
    private ResourceLocation lastSkinLocation;

    @Override
    public CustomizableModelPart[] getSkinLayers() {
        return this.skinLayers;
    }

    @Override
    public void setupSkinLayers(CustomizableModelPart[] layers) {
        this.skinLayers = layers;
    }

    @Override
    public CustomizableModelPart getHeadLayers() {
        return this.headLayer;
    }

    @Override
    public void setupHeadLayers(CustomizableModelPart layer) {
        this.headLayer = layer;
    }

    @Override
    public ResourceLocation getLastSkinLocation() {
        return this.lastSkinLocation;
    }

    @Override
    public void setLastSkinLocation(ResourceLocation loc) {
        this.lastSkinLocation = loc;
    }

    @Override
    public void clearLayers() {
        this.skinLayers = null;
        this.headLayer = null;
        this.lastSkinLocation = null;
    }
}
