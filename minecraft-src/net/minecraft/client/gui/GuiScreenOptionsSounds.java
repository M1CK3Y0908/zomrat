/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class GuiScreenOptionsSounds
extends GuiScreen {
    private final GuiScreen field_146505_f;
    private final GameSettings game_settings_4;
    protected String field_146507_a = "Options";
    private String field_146508_h;

    public GuiScreenOptionsSounds(GuiScreen guiScreen, GameSettings gameSettings) {
        this.field_146505_f = guiScreen;
        this.game_settings_4 = gameSettings;
    }

    @Override
    public void initGui() {
        int n = 0;
        this.field_146507_a = I18n.format("options.sounds.title", new Object[0]);
        this.field_146508_h = I18n.format("options.off", new Object[0]);
        this.buttonList.add(new Button(SoundCategory.MASTER.getCategoryId(), this.width / 2 - 155 + n % 2 * 160, this.height / 6 - 12 + 24 * (n >> 1), SoundCategory.MASTER, true));
        n += 2;
        for (SoundCategory soundCategory : SoundCategory.values()) {
            if (soundCategory == SoundCategory.MASTER) continue;
            this.buttonList.add(new Button(soundCategory.getCategoryId(), this.width / 2 - 155 + n % 2 * 160, this.height / 6 - 12 + 24 * (n >> 1), soundCategory, false));
            ++n;
        }
        this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168, I18n.format("gui.done", new Object[0])));
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (!guiButton.enabled) {
            return;
        }
        if (guiButton.id == 200) {
            this.mc.gameSettings.saveOptions();
            this.mc.displayGuiScreen(this.field_146505_f);
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, this.field_146507_a, this.width / 2, 15, 0xFFFFFF);
        super.drawScreen(n, n2, f);
    }

    protected String getSoundVolume(SoundCategory soundCategory) {
        float f = this.game_settings_4.getSoundLevel(soundCategory);
        if (f == 0.0f) {
            return this.field_146508_h;
        }
        return (int)(f * 100.0f) + "%";
    }

    class Button
    extends GuiButton {
        private final SoundCategory field_146153_r;
        private final String field_146152_s;
        public float field_146156_o;
        public boolean field_146155_p;

        public Button(int n, int n2, int n3, SoundCategory soundCategory, boolean bl) {
            super(n, n2, n3, bl ? 310 : 150, 20, "");
            this.field_146156_o = 1.0f;
            this.field_146153_r = soundCategory;
            this.field_146152_s = I18n.format("soundCategory." + soundCategory.getCategoryName(), new Object[0]);
            this.displayString = this.field_146152_s + ": " + GuiScreenOptionsSounds.this.getSoundVolume(soundCategory);
            this.field_146156_o = GuiScreenOptionsSounds.this.game_settings_4.getSoundLevel(soundCategory);
        }

        @Override
        protected int getHoverState(boolean bl) {
            return 0;
        }

        @Override
        protected void mouseDragged(Minecraft minecraft, int n, int n2) {
            if (!this.visible) {
                return;
            }
            if (this.field_146155_p) {
                this.field_146156_o = (float)(n - (this.xPosition + 4)) / (float)(this.width - 8);
                this.field_146156_o = MathHelper.clamp_float(this.field_146156_o, 0.0f, 1.0f);
                minecraft.gameSettings.setSoundLevel(this.field_146153_r, this.field_146156_o);
                minecraft.gameSettings.saveOptions();
                this.displayString = this.field_146152_s + ": " + GuiScreenOptionsSounds.this.getSoundVolume(this.field_146153_r);
            }
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            this.drawTexturedModalRect(this.xPosition + (int)(this.field_146156_o * (float)(this.width - 8)), this.yPosition, 0, 66, 4, 20);
            this.drawTexturedModalRect(this.xPosition + (int)(this.field_146156_o * (float)(this.width - 8)) + 4, this.yPosition, 196, 66, 4, 20);
        }

        @Override
        public boolean mousePressed(Minecraft minecraft, int n, int n2) {
            if (super.mousePressed(minecraft, n, n2)) {
                this.field_146156_o = (float)(n - (this.xPosition + 4)) / (float)(this.width - 8);
                this.field_146156_o = MathHelper.clamp_float(this.field_146156_o, 0.0f, 1.0f);
                minecraft.gameSettings.setSoundLevel(this.field_146153_r, this.field_146156_o);
                minecraft.gameSettings.saveOptions();
                this.displayString = this.field_146152_s + ": " + GuiScreenOptionsSounds.this.getSoundVolume(this.field_146153_r);
                this.field_146155_p = true;
                return true;
            }
            return false;
        }

        @Override
        public void playPressSound(SoundHandler soundHandler) {
        }

        @Override
        public void mouseReleased(int n, int n2) {
            if (this.field_146155_p) {
                float f = this.field_146153_r == SoundCategory.MASTER ? 1.0f : GuiScreenOptionsSounds.this.game_settings_4.getSoundLevel(this.field_146153_r);
                GuiScreenOptionsSounds.this.mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0f));
            }
            this.field_146155_p = false;
        }
    }
}

