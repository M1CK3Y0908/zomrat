package arcadium.clientother.module.modules;

import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.FloatProperty;

public class ItemPhysics extends Module {
    public static final FloatProperty rotateSpeed = new FloatProperty("RotateSpeed", 1.0F, 0.1F, 5.0F);

    public ItemPhysics() {
        super("ItemPhysics", false);
    }
}
