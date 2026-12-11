/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IChatComponent;

public class GuiDisconnected
extends GuiScreen {
    private String reason;
    private IChatComponent message;
    private List<String> multilineMessage;
    private final GuiScreen parentScreen;
    private int field_175353_i;

    public GuiDisconnected(GuiScreen guiScreen, String string, IChatComponent iChatComponent) {
        this.parentScreen = guiScreen;
        this.reason = I18n.format(string, new Object[0]);
        this.message = iChatComponent;
    }

    @Override
    protected void keyTyped(char c, int n) {
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.multilineMessage = this.fontRendererObj.listFormattedStringToWidth(this.message.getFormattedText(), this.width - 50);
        this.field_175353_i = this.multilineMessage.size() * this.fontRendererObj.FONT_HEIGHT;
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 2 + this.field_175353_i / 2 + this.fontRendererObj.FONT_HEIGHT, I18n.format("gui.toMenu", new Object[0])));
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (guiButton.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
        }
    }

    @Override
    public void drawScreen(int n3, int n2, float f) {
        int n3;
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, this.reason, this.width / 2, this.height / 2 - this.field_175353_i / 2 - this.fontRendererObj.FONT_HEIGHT * 2, 0xAAAAAA);
        int n4 = this.height / 2 - this.field_175353_i / 2;
        if (this.multilineMessage != null) {
            for (String string : this.multilineMessage) {
                this.drawCenteredString(this.fontRendererObj, string, this.width / 2, n4, 0xFFFFFF);
                n4 += this.fontRendererObj.FONT_HEIGHT;
            }
        }
        super.drawScreen(n3, n2, f);
    }
}

