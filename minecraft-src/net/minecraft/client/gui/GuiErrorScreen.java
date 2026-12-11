/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

public class GuiErrorScreen
extends GuiScreen {
    private String field_146313_a;
    private String field_146312_f;

    public GuiErrorScreen(String string, String string2) {
        this.field_146313_a = string;
        this.field_146312_f = string2;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.add(new GuiButton(0, this.width / 2 - 100, 140, I18n.format("gui.cancel", new Object[0])));
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawGradientRect(0, 0, this.width, this.height, -12574688, -11530224);
        this.drawCenteredString(this.fontRendererObj, this.field_146313_a, this.width / 2, 90, 0xFFFFFF);
        this.drawCenteredString(this.fontRendererObj, this.field_146312_f, this.width / 2, 110, 0xFFFFFF);
        super.drawScreen(n, n2, f);
    }

    @Override
    protected void keyTyped(char c, int n) {
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        this.mc.displayGuiScreen(null);
    }
}

