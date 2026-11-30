package zomrat.clientvisual.skins.accessor;

import zomrat.clientvisual.skins.render.CustomizableModelPart;
import net.minecraft.util.ResourceLocation;

public interface IPlayerSkinLayers {
    CustomizableModelPart[] getSkinLayers();
    void setupSkinLayers(CustomizableModelPart[] layers);
    CustomizableModelPart getHeadLayers();
    void setupHeadLayers(CustomizableModelPart layer);
    ResourceLocation getLastSkinLocation();
    void setLastSkinLocation(ResourceLocation loc);
    void clearLayers();
}
