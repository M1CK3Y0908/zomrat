/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.resources.I18n;

public class GuiYesNo
extends GuiScreen {
    protected GuiYesNoCallback parentScreen;
    protected String messageLine1;
    private String messageLine2;
    private final List<String> field_175298_s = Lists.newArrayList();
    protected String confirmButtonText;
    protected String cancelButtonText;
    protected int parentButtonClickedId;
    private int ticksUntilEnable;

    public GuiYesNo(GuiYesNoCallback guiYesNoCallback, String string, String string2, int n) {
        this.parentScreen = guiYesNoCallback;
        this.messageLine1 = string;
        this.messageLine2 = string2;
        this.parentButtonClickedId = n;
        this.confirmButtonText = I18n.format("gui.yes", new Object[0]);
        this.cancelButtonText = I18n.format("gui.no", new Object[0]);
    }

    public GuiYesNo(GuiYesNoCallback guiYesNoCallback, String string, String string2, String string3, String string4, int n) {
        this.parentScreen = guiYesNoCallback;
        this.messageLine1 = string;
        this.messageLine2 = string2;
        this.confirmButtonText = string3;
        this.cancelButtonText = string4;
        this.parentButtonClickedId = n;
    }

    @Override
    public void initGui() {
        this.buttonList.add(new GuiOptionButton(0, this.width / 2 - 155, this.height / 6 + 96, this.confirmButtonText));
        this.buttonList.add(new GuiOptionButton(1, this.width / 2 - 155 + 160, this.height / 6 + 96, this.cancelButtonText));
        this.field_175298_s.clear();
        this.field_175298_s.addAll(this.fontRendererObj.listFormattedStringToWidth(this.messageLine2, this.width - 50));
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        this.parentScreen.confirmClicked(guiButton.id == 0, this.parentButtonClickedId);
    }

    @Override
    public void drawScreen(int n3, int n2, float f) {
        int n3;
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, this.messageLine1, this.width / 2, 70, 0xFFFFFF);
        int n4 = 90;
        for (String string : this.field_175298_s) {
            this.drawCenteredString(this.fontRendererObj, string, this.width / 2, n4, 0xFFFFFF);
            n4 += this.fontRendererObj.FONT_HEIGHT;
        }
        super.drawScreen(n3, n2, f);
    }

    public void setButtonDelay(int n) {
        this.ticksUntilEnable = n;
        for (GuiButton guiButton : this.buttonList) {
            guiButton.enabled = false;
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (--this.ticksUntilEnable == 0) {
            for (GuiButton guiButton : this.buttonList) {
                guiButton.enabled = true;
            }
        }
    }
}

