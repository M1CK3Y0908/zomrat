package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.FloatProperty;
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
