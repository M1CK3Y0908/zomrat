package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.RenderLivingEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.FloatProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public class GhostTeammates extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final FloatProperty distance = new FloatProperty("Distance", 2.2F, 1.0F, 6.0F);

    public GhostTeammates() {
        super("GhostTeammates", false);
    }

    @EventTarget
    public void onRenderLiving(RenderLivingEvent event) {
        if (!isEnabled() || mc.thePlayer == null) return;

        if (event.getType() == EventType.PRE && event.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntity();
            // 排除自身与 FreeCam 相机替身
            if (player != mc.thePlayer && (FreeCam.cameraEntity == null || player != FreeCam.cameraEntity)) {
                if (!player.isPlayerSleeping() && mc.thePlayer.getDistanceToEntity(player) <= this.distance.getValue()) {
                    event.setCancelled(true);
                }
            }
        }
    }
}
