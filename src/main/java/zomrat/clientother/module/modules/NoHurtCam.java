package zomrat.clientother.module.modules;

import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.PercentProperty;

public class NoHurtCam extends Module {
    public final PercentProperty multiplier = new PercentProperty("multiplier", 0);

    public NoHurtCam() {
        super("NoHurtCam", false, true);
    }
}
