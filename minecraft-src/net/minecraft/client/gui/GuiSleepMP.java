/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.network.play.client.C0BPacketEntityAction;

public class GuiSleepMP
extends GuiChat {
    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height - 40, I18n.format("multiplayer.stopSleeping", new Object[0])));
    }

    @Override
    protected void keyTyped(char c2, int n) {
        if (n == 1) {
            this.wakeFromSleep();
        } else if (n == 28 || n == 156) {
            String string = this.inputField.getText().trim();
            if (!string.isEmpty()) {
                this.mc.thePlayer.sendChatMessage(string);
            }
            this.inputField.setText("");
            this.mc.ingameGUI.getChatGUI().resetScroll();
        } else {
            char c2;
            super.keyTyped(c2, n);
        }
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (guiButton.id == 1) {
            this.wakeFromSleep();
        } else {
            super.actionPerformed(guiButton);
        }
    }

    private void wakeFromSleep() {
        NetHandlerPlayClient netHandlerPlayClient = this.mc.thePlayer.sendQueue;
        netHandlerPlayClient.addToSendQueue(new C0BPacketEntityAction(this.mc.thePlayer, C0BPacketEntityAction.Action.STOP_SLEEPING));
    }
}

