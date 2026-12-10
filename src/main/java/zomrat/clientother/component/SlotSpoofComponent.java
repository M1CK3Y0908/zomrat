package zomrat.clientother.component;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C09PacketHeldItemChange;

public class SlotSpoofComponent {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static int spoofedSlot = -1;
    private static boolean isSpoofed = false;

    public static void setSpoofedSlot(int slot) {
        if (mc.thePlayer == null || mc.getNetHandler() == null) return;
        if (slot < 0 || slot > 8) return;

        if (!isSpoofed || spoofedSlot != slot) {
            spoofedSlot = slot;
            isSpoofed = true;
            mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(slot));
        }
    }

    public static void resetSlot() {
        if (mc.thePlayer == null || mc.getNetHandler() == null) return;
        if (isSpoofed) {
            isSpoofed = false;
            int clientSlot = mc.thePlayer.inventory.currentItem;
            mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(clientSlot));
            spoofedSlot = -1;
        }
    }

    public static boolean isSpoofed() {
        return isSpoofed && spoofedSlot >= 0 && spoofedSlot <= 8;
    }

    public static int getServerSlot() {
        if (isSpoofed && spoofedSlot >= 0 && spoofedSlot <= 8) {
            return spoofedSlot;
        }
        return mc.thePlayer != null ? mc.thePlayer.inventory.currentItem : 0;
    }

    public static ItemStack getServerItemStack() {
        if (mc.thePlayer != null) {
            int slot = getServerSlot();
            return mc.thePlayer.inventory.getStackInSlot(slot);
        }
        return null;
    }
}
