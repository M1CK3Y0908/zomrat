package zomrat.clientother.module.modules;

import zomrat.Zomrat;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.Render3DEvent;
import zomrat.clientother.module.Module;
import zomrat.clientvisual.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import java.awt.Color;

public class DownedESP extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public DownedESP() {
        super("DownedESP", false);
    }

    @EventTarget
    public void onRender(Render3DEvent event) {
        if (!this.isEnabled()) return;

        RenderUtil.enableRenderState();
        for (EntityPlayer player : mc.theWorld.playerEntities) {
            if (player == mc.thePlayer || player.isDead) continue;
            
            // In Hypixel Zombies, downed players are forced into a sleeping pose
            if (player.isPlayerSleeping()) {
                if (player.ignoreFrustumCheck || RenderUtil.isInViewFrustum(player.getEntityBoundingBox(), 0.1F)) {
                    Color color = new Color(255, 0, 0, 150); // Red for downed teammate
                    RenderUtil.drawEntityBoundingBox(player, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha(), 2.0F, 0.1F);
                }
            }
        }
        RenderUtil.disableRenderState();
    }
}
