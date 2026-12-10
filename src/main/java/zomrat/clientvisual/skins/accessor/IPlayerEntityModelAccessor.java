package zomrat.clientvisual.skins.accessor;

import zomrat.clientvisual.skins.renderlayers.BodyLayerFeatureRenderer;
import zomrat.clientvisual.skins.renderlayers.HeadLayerFeatureRenderer;

public interface IPlayerEntityModelAccessor {
    HeadLayerFeatureRenderer getHeadLayer();
    BodyLayerFeatureRenderer getBodyLayer();
    boolean hasThinArms();
}
