package arcadium.clientother.module.modules;

import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.PercentProperty;

public class NoHurtCam extends Module {
    public final PercentProperty multiplier = new PercentProperty("multiplier", 0);

    public NoHurtCam() {
        super("NoHurtCam", false, true);
    }
}
