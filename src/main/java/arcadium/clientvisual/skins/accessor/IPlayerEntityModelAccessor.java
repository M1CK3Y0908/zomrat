package arcadium.clientvisual.skins.accessor;

import arcadium.clientvisual.skins.renderlayers.BodyLayerFeatureRenderer;
import arcadium.clientvisual.skins.renderlayers.HeadLayerFeatureRenderer;

public interface IPlayerEntityModelAccessor {
    HeadLayerFeatureRenderer getHeadLayer();
    BodyLayerFeatureRenderer getBodyLayer();
    boolean hasThinArms();
}
