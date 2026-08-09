package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.util.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import java.awt.Color;

public class TeamESP extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public TeamESP() {
        super("TeamESP", false);
    }

    @EventTarget
    public void onRender(Render3DEvent event) {
        if (!this.isEnabled()) return;

        RenderUtil.enableRenderState();
        for (EntityPlayer player : mc.theWorld.playerEntities) {
            // Ignore ourselves and dead players
            if (player == mc.thePlayer || player.isDead || player.getHealth() <= 0) continue;
            
            // In Hypixel Zombies, living teammates have health > 0
            // We use standard ESP box for teammates
            if (player.ignoreFrustumCheck || RenderUtil.isInViewFrustum(player.getEntityBoundingBox(), 0.1F)) {
                Color color = new Color(0, 255, 0, 100); // Green for teammates
                RenderUtil.drawEntityBoundingBox(player, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha(), 1.5F, 0.1F);
            }
        }
        RenderUtil.disableRenderState();
    }
}
