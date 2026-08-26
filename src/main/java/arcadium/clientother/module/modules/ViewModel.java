package arcadium.clientother.module.modules;

import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.FloatProperty;

public class ViewModel extends Module {
    public final FloatProperty posX = new FloatProperty("PosX", 0.0F, -2.0F, 2.0F);
    public final FloatProperty posY = new FloatProperty("PosY", 0.0F, -2.0F, 2.0F);
    public final FloatProperty posZ = new FloatProperty("PosZ", 0.0F, -2.0F, 2.0F);

    public final FloatProperty scaleX = new FloatProperty("ScaleX", 1.0F, 0.1F, 3.0F);
    public final FloatProperty scaleY = new FloatProperty("ScaleY", 1.0F, 0.1F, 3.0F);
    public final FloatProperty scaleZ = new FloatProperty("ScaleZ", 1.0F, 0.1F, 3.0F);

    public final FloatProperty rotX = new FloatProperty("RotX", 0.0F, -180.0F, 180.0F);
    public final FloatProperty rotY = new FloatProperty("RotY", 0.0F, -180.0F, 180.0F);
    public final FloatProperty rotZ = new FloatProperty("RotZ", 0.0F, -180.0F, 180.0F);

    public final FloatProperty swingSpeed = new FloatProperty("SwingSpeed", 1.0F, 0.2F, 3.0F);

    public ViewModel() {
        super("ViewModel", false);
    }
}
