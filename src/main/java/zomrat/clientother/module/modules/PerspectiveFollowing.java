package zomrat.clientother.module.modules;

import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.UpdateEvent;
import zomrat.clientmisc.event.types.EventType;
import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;

public class PerspectiveFollowing extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty level = new FloatProperty("multiplier", 4.0f, 0.0f, 25.0f);
    private boolean originalBobbing;

    public PerspectiveFollowing() {
        super("PerspectiveFollowing", false);
    }

    @Override
    public void onEnabled() {
        if (mc.gameSettings != null) {
            this.originalBobbing = mc.gameSettings.viewBobbing;
            if (!this.originalBobbing) {
                mc.gameSettings.viewBobbing = true;
            }
        }
    }

    @Override
    public void onDisabled() {
        if (mc.gameSettings != null) {
            mc.gameSettings.viewBobbing = this.originalBobbing;
        }
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null) return;
        if (event.getType() != EventType.PRE) return;

        if (mc.gameSettings != null && !mc.gameSettings.viewBobbing) {
            mc.gameSettings.viewBobbing = true;
        }
    }
}
