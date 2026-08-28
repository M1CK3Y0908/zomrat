package arcadium.clientother.module.modules;

import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.PacketEvent;
import arcadium.clientmisc.event.types.EventType;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.zombies.engine.ZombiesDetectionEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.BlockPos;

public class HologramFixer extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final BooleanProperty onlyInZombies = new BooleanProperty("Only in Zombies", true);
    public final BooleanProperty excludeSword = new BooleanProperty("Exclude Sword", true);

    public HologramFixer() {
        super("HologramFixer", true);
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || mc.thePlayer == null || mc.theWorld == null) return;

        if (event.getType() == EventType.SEND && event.getPacket() instanceof C02PacketUseEntity) {
            C02PacketUseEntity packet = (C02PacketUseEntity) event.getPacket();

            // 1. 忽略攻击行为 (ATTACK 正常放行)
            if (packet.getAction() == C02PacketUseEntity.Action.ATTACK) {
                return;
            }

            // 2. 检查是否仅在 Zombies 生效
            if (onlyInZombies.getValue() && !ZombiesDetectionEngine.getInstance().getHudData().inZombiesGame) {
                return;
            }

            // 3. 检查手持物品 (排除剑类近战格挡)
            ItemStack heldItem = mc.thePlayer.inventory.getCurrentItem();
            if (excludeSword.getValue() && heldItem != null && heldItem.getItem() instanceof ItemSword) {
                return;
            }

            // 4. 检查交互目标是否为全息隐形盔甲架 (EntityArmorStand)
            Entity clicked = packet.getEntityFromWorld(mc.theWorld);
            if (clicked instanceof EntityArmorStand) {
                // 取消实体交互包，替换为右键使用物品包 (开火)
                event.setCancelled(true);
                mc.getNetHandler().getNetworkManager().sendPacket(
                        new C08PacketPlayerBlockPlacement(new BlockPos(-1, -1, -1), 255, heldItem, 0.0F, 0.0F, 0.0F)
                );
            }
        }
    }
}
