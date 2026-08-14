package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Vec3;

public class FlameTrail extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty distance = new FloatProperty("distance", 2.0f, 0.5f, 5.0f);
    public final FloatProperty amount = new FloatProperty("amount", 1.0f, 1.0f, 10.0f);
    public final BooleanProperty movingOnly = new BooleanProperty("moving-only", false);

    public FlameTrail() {
        super("FlameTrail", false);
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled() || mc.thePlayer == null || mc.theWorld == null) return;
        if (event.getType() != EventType.PRE) return;

        if (movingOnly.getValue() && mc.thePlayer.movementInput != null &&
                mc.thePlayer.movementInput.moveForward == 0.0f && mc.thePlayer.movementInput.moveStrafe == 0.0f) {
            return;
        }

        Vec3 vec = mc.thePlayer.getLookVec();
        double dist = distance.getValue().doubleValue();
        double x = mc.thePlayer.posX - vec.xCoord * dist;
        double y = mc.thePlayer.posY + ((double) mc.thePlayer.getEyeHeight() - 0.2D);
        double z = mc.thePlayer.posZ - vec.zCoord * dist;

        int count = amount.getValue().intValue();
        for (int i = 0; i < count; i++) {
            mc.theWorld.spawnParticle(EnumParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D, new int[0]);
        }
    }
}
