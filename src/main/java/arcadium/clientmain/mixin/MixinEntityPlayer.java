package arcadium.clientmain.mixin;

import arcadium.clientvisual.skins.accessor.IPlayerSkinLayers;
import arcadium.clientvisual.skins.render.CustomizableModelPart;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;

@SideOnly(Side.CLIENT)
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer extends EntityLivingBase implements IPlayerSkinLayers {

    public MixinEntityPlayer(World worldIn) {
        super(worldIn);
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
