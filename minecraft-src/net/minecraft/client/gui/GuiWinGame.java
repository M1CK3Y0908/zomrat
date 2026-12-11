/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.commons.io.Charsets
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Random;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiWinGame
extends GuiScreen {
    private static final Logger logger = LogManager.getLogger();
    private static final ResourceLocation MINECRAFT_LOGO = new ResourceLocation("textures/gui/title/minecraft.png");
    private static final ResourceLocation VIGNETTE_TEXTURE = new ResourceLocation("textures/misc/vignette.png");
    private int field_146581_h;
    private List<String> field_146582_i;
    private int field_146579_r;
    private float field_146578_s = 0.5f;

    @Override
    public void updateScreen() {
        MusicTicker musicTicker = this.mc.getMusicTicker();
        SoundHandler \u26032 = this.mc.getSoundHandler();
        if (this.field_146581_h == 0) {
            musicTicker.func_181557_a();
            musicTicker.func_181558_a(MusicTicker.MusicType.CREDITS);
            \u26032.resumeSounds();
        }
        \u26032.update();
        ++this.field_146581_h;
        float \u26033 = (float)(this.field_146579_r + this.height + this.height + 24) / this.field_146578_s;
        if ((float)this.field_146581_h > \u26033) {
            this.sendRespawnPacket();
        }
    }

    @Override
    protected void keyTyped(char c, int n) {
        if (n == 1) {
            this.sendRespawnPacket();
        }
    }

    private void sendRespawnPacket() {
        this.mc.thePlayer.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.PERFORM_RESPAWN));
        this.mc.displayGuiScreen(null);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return true;
    }

    @Override
    public void initGui() {
        if (this.field_146582_i != null) {
            return;
        }
        this.field_146582_i = Lists.newArrayList();
        try {
            int n;
            String \u26038 = "";
            \u2603 = "" + (Object)((Object)EnumChatFormatting.WHITE) + (Object)((Object)EnumChatFormatting.OBFUSCATED) + (Object)((Object)EnumChatFormatting.GREEN) + (Object)((Object)EnumChatFormatting.AQUA);
            int \u26032 = 274;
            InputStream \u26033 = this.mc.getResourceManager().getResource(new ResourceLocation("texts/end.txt")).getInputStream();
            BufferedReader \u26034 = new BufferedReader(new InputStreamReader(\u26033, Charsets.UTF_8));
            Random \u26035 = new Random(8124371L);
            while ((\u26038 = \u26034.readLine()) != null) {
                \u26038 = \u26038.replaceAll("PLAYERNAME", this.mc.getSession().getUsername());
                while (\u26038.contains(\u2603)) {
                    n = \u26038.indexOf(\u2603);
                    String \u26036 = \u26038.substring(0, n);
                    String \u26037 = \u26038.substring(n + \u2603.length());
                    \u26038 = \u26036 + (Object)((Object)EnumChatFormatting.WHITE) + (Object)((Object)EnumChatFormatting.OBFUSCATED) + "XXXXXXXX".substring(0, \u26035.nextInt(4) + 3) + \u26037;
                }
                this.field_146582_i.addAll(this.mc.fontRendererObj.listFormattedStringToWidth(\u26038, \u26032));
                this.field_146582_i.add("");
            }
            \u26033.close();
            for (n = 0; n < 8; ++n) {
                this.field_146582_i.add("");
            }
            \u26033 = this.mc.getResourceManager().getResource(new ResourceLocation("texts/credits.txt")).getInputStream();
            \u26034 = new BufferedReader(new InputStreamReader(\u26033, Charsets.UTF_8));
            while ((\u26038 = \u26034.readLine()) != null) {
                \u26038 = \u26038.replaceAll("PLAYERNAME", this.mc.getSession().getUsername());
                \u26038 = \u26038.replaceAll("\t", "    ");
                this.field_146582_i.addAll(this.mc.fontRendererObj.listFormattedStringToWidth(\u26038, \u26032));
                this.field_146582_i.add("");
            }
            \u26033.close();
            this.field_146579_r = this.field_146582_i.size() * 12;
        }
        catch (Exception exception) {
            logger.error("Couldn't load credits", (Throwable)exception);
        }
    }

    private void drawWinGameScreen(int n, int n2, float f) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        int \u26033 = this.width;
        float \u26034 = 0.0f - ((float)this.field_146581_h + f) * 0.5f * this.field_146578_s;
        float \u26035 = (float)this.height - ((float)this.field_146581_h + f) * 0.5f * this.field_146578_s;
        float \u26036 = 0.015625f;
        float \u26037 = ((float)this.field_146581_h + f - 0.0f) * 0.02f;
        float \u26038 = (float)(this.field_146579_r + this.height + this.height + 24) / this.field_146578_s;
        float \u26039 = (\u26038 - 20.0f - ((float)this.field_146581_h + f)) * 0.005f;
        if (\u26039 < \u26037) {
            \u26037 = \u26039;
        }
        if (\u26037 > 1.0f) {
            \u26037 = 1.0f;
        }
        \u26037 *= \u26037;
        \u26037 = \u26037 * 96.0f / 255.0f;
        \u26032.pos(0.0, this.height, this.zLevel).tex(0.0, \u26034 * \u26036).color(\u26037, \u26037, \u26037, 1.0f).endVertex();
        \u26032.pos(\u26033, this.height, this.zLevel).tex((float)\u26033 * \u26036, \u26034 * \u26036).color(\u26037, \u26037, \u26037, 1.0f).endVertex();
        \u26032.pos(\u26033, 0.0, this.zLevel).tex((float)\u26033 * \u26036, \u26035 * \u26036).color(\u26037, \u26037, \u26037, 1.0f).endVertex();
        \u26032.pos(0.0, 0.0, this.zLevel).tex(0.0, \u26035 * \u26036).color(\u26037, \u26037, \u26037, 1.0f).endVertex();
        tessellator.draw();
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        int n3;
        this.drawWinGameScreen(n, n2, f);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        int \u26033 = 274;
        int \u26034 = this.width / 2 - \u26033 / 2;
        int \u26035 = this.height + 50;
        float \u26036 = -((float)this.field_146581_h + f) * this.field_146578_s;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, \u26036, 0.0f);
        this.mc.getTextureManager().bindTexture(MINECRAFT_LOGO);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.drawTexturedModalRect(\u26034, \u26035, 0, 0, 155, 44);
        this.drawTexturedModalRect(\u26034 + 155, \u26035, 0, 45, 155, 44);
        int \u26037 = \u26035 + 200;
        for (n3 = 0; n3 < this.field_146582_i.size(); ++n3) {
            if (n3 == this.field_146582_i.size() - 1 && (\u2603 = (float)\u26037 + \u26036 - (float)(this.height / 2 - 6)) < 0.0f) {
                GlStateManager.translate(0.0f, -\u2603, 0.0f);
            }
            if ((float)\u26037 + \u26036 + 12.0f + 8.0f > 0.0f && (float)\u26037 + \u26036 < (float)this.height) {
                String string = this.field_146582_i.get(n3);
                if (string.startsWith("[C]")) {
                    this.fontRendererObj.drawStringWithShadow(string.substring(3), \u26034 + (\u26033 - this.fontRendererObj.getStringWidth(string.substring(3))) / 2, \u26037, 0xFFFFFF);
                } else {
                    this.fontRendererObj.fontRandom.setSeed((long)n3 * 4238972211L + (long)(this.field_146581_h / 4));
                    this.fontRendererObj.drawStringWithShadow(string, \u26034, \u26037, 0xFFFFFF);
                }
            }
            \u26037 += 12;
        }
        GlStateManager.popMatrix();
        this.mc.getTextureManager().bindTexture(VIGNETTE_TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(0, 769);
        n3 = this.width;
        \u2603 = this.height;
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        \u26032.pos(0.0, \u2603, this.zLevel).tex(0.0, 1.0).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        \u26032.pos(n3, \u2603, this.zLevel).tex(1.0, 1.0).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        \u26032.pos(n3, 0.0, this.zLevel).tex(1.0, 0.0).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        \u26032.pos(0.0, 0.0, this.zLevel).tex(0.0, 0.0).color(1.0f, 1.0f, 1.0f, 1.0f).endVertex();
        tessellator.draw();
        GlStateManager.disableBlend();
        super.drawScreen(n, n2, f);
    }
}

