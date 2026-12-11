/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  tv.twitch.broadcast.IngestServer
 */
package net.minecraft.client.gui.stream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.stream.IngestServerTester;
import net.minecraft.util.EnumChatFormatting;
import tv.twitch.broadcast.IngestServer;

public class GuiIngestServers
extends GuiScreen {
    private final GuiScreen field_152309_a;
    private String field_152310_f;
    private ServerList field_152311_g;

    public GuiIngestServers(GuiScreen guiScreen) {
        this.field_152309_a = guiScreen;
    }

    @Override
    public void initGui() {
        this.field_152310_f = I18n.format("options.stream.ingest.title", new Object[0]);
        this.field_152311_g = new ServerList(this.mc);
        if (!this.mc.getTwitchStream().func_152908_z()) {
            this.mc.getTwitchStream().func_152909_x();
        }
        this.buttonList.add(new GuiButton(1, this.width / 2 - 155, this.height - 24 - 6, 150, 20, I18n.format("gui.done", new Object[0])));
        this.buttonList.add(new GuiButton(2, this.width / 2 + 5, this.height - 24 - 6, 150, 20, I18n.format("options.stream.ingest.reset", new Object[0])));
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        this.field_152311_g.handleMouseInput();
    }

    @Override
    public void onGuiClosed() {
        if (this.mc.getTwitchStream().func_152908_z()) {
            this.mc.getTwitchStream().func_152932_y().func_153039_l();
        }
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (!guiButton.enabled) {
            return;
        }
        if (guiButton.id == 1) {
            this.mc.displayGuiScreen(this.field_152309_a);
        } else {
            this.mc.gameSettings.streamPreferredServer = "";
            this.mc.gameSettings.saveOptions();
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawDefaultBackground();
        this.field_152311_g.drawScreen(n, n2, f);
        this.drawCenteredString(this.fontRendererObj, this.field_152310_f, this.width / 2, 20, 0xFFFFFF);
        super.drawScreen(n, n2, f);
    }

    class ServerList
    extends GuiSlot {
        public ServerList(Minecraft minecraft) {
            super(minecraft, GuiIngestServers.this.width, GuiIngestServers.this.height, 32, GuiIngestServers.this.height - 35, (int)((double)minecraft.fontRendererObj.FONT_HEIGHT * 3.5));
            this.setShowSelectionBox(false);
        }

        @Override
        protected int getSize() {
            return this.mc.getTwitchStream().func_152925_v().length;
        }

        @Override
        protected void elementClicked(int n, boolean bl, int n2, int n3) {
            this.mc.gameSettings.streamPreferredServer = this.mc.getTwitchStream().func_152925_v()[n].serverUrl;
            this.mc.gameSettings.saveOptions();
        }

        @Override
        protected boolean isSelected(int n) {
            return this.mc.getTwitchStream().func_152925_v()[n].serverUrl.equals(this.mc.gameSettings.streamPreferredServer);
        }

        @Override
        protected void drawBackground() {
        }

        @Override
        protected void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
            IngestServer ingestServer = this.mc.getTwitchStream().func_152925_v()[n];
            String \u26032 = ingestServer.serverUrl.replaceAll("\\{stream_key\\}", "");
            String \u26033 = (int)ingestServer.bitrateKbps + " kbps";
            String \u26034 = null;
            IngestServerTester \u26035 = this.mc.getTwitchStream().func_152932_y();
            if (\u26035 != null) {
                if (ingestServer == \u26035.func_153040_c()) {
                    \u26032 = (Object)((Object)EnumChatFormatting.GREEN) + \u26032;
                    \u26033 = (int)(\u26035.func_153030_h() * 100.0f) + "%";
                } else if (n < \u26035.func_153028_p()) {
                    if (ingestServer.bitrateKbps == 0.0f) {
                        \u26033 = (Object)((Object)EnumChatFormatting.RED) + "Down!";
                    }
                } else {
                    \u26033 = (Object)((Object)EnumChatFormatting.OBFUSCATED) + "1234" + (Object)((Object)EnumChatFormatting.RESET) + " kbps";
                }
            } else if (ingestServer.bitrateKbps == 0.0f) {
                \u26033 = (Object)((Object)EnumChatFormatting.RED) + "Down!";
            }
            n2 -= 15;
            if (this.isSelected(n)) {
                \u26034 = (Object)((Object)EnumChatFormatting.BLUE) + "(Preferred)";
            } else if (ingestServer.defaultServer) {
                \u26034 = (Object)((Object)EnumChatFormatting.GREEN) + "(Default)";
            }
            GuiIngestServers.this.drawString(GuiIngestServers.this.fontRendererObj, ingestServer.serverName, n2 + 2, n3 + 5, 0xFFFFFF);
            GuiIngestServers.this.drawString(GuiIngestServers.this.fontRendererObj, \u26032, n2 + 2, n3 + ((GuiIngestServers)GuiIngestServers.this).fontRendererObj.FONT_HEIGHT + 5 + 3, 0x303030);
            GuiIngestServers.this.drawString(GuiIngestServers.this.fontRendererObj, \u26033, this.getScrollBarX() - 5 - GuiIngestServers.this.fontRendererObj.getStringWidth(\u26033), n3 + 5, 0x808080);
            if (\u26034 != null) {
                GuiIngestServers.this.drawString(GuiIngestServers.this.fontRendererObj, \u26034, this.getScrollBarX() - 5 - GuiIngestServers.this.fontRendererObj.getStringWidth(\u26034), n3 + 5 + 3 + ((GuiIngestServers)GuiIngestServers.this).fontRendererObj.FONT_HEIGHT, 0x808080);
            }
        }

        @Override
        protected int getScrollBarX() {
            return super.getScrollBarX() + 15;
        }
    }
}

