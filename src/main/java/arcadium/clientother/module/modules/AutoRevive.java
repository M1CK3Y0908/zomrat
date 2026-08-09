package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.UpdateEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.util.KeyBindUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public class AutoRevive extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private boolean isReviving = false;

    public AutoRevive() {
        super("AutoRevive", false);
    }

    public void onDisabled() {
        if (isReviving) {
            KeyBindUtil.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
            isReviving = false;
        }
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        if (!this.isEnabled()) return;

        boolean foundDowned = false;
        for (EntityPlayer player : mc.theWorld.playerEntities) {
            if (player == mc.thePlayer || player.isDead) continue;

            // Check if teammate is downed (sleeping pose) and close enough to revive
            if (player.isPlayerSleeping() && mc.thePlayer.getDistanceToEntity(player) <= 3.0f) {
                foundDowned = true;
                break;
            }
        }

        if (foundDowned) {
            if (!isReviving) {
                // Press shift to revive in Zombies
                KeyBindUtil.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
                isReviving = true;
            }
        } else {
            if (isReviving) {
                // Release shift
                KeyBindUtil.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
                isReviving = false;
            }
        }
    }
}
