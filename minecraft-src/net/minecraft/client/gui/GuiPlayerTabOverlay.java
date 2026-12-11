/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.ComparisonChain
 *  com.google.common.collect.Ordering
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.client.gui;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldSettings;

public class GuiPlayerTabOverlay
extends Gui {
    private static final Ordering<NetworkPlayerInfo> field_175252_a = Ordering.from((Comparator)new PlayerComparator());
    private final Minecraft mc;
    private final GuiIngame guiIngame;
    private IChatComponent footer;
    private IChatComponent header;
    private long lastTimeOpened;
    private boolean isBeingRendered;

    public GuiPlayerTabOverlay(Minecraft minecraft, GuiIngame guiIngame) {
        this.mc = minecraft;
        this.guiIngame = guiIngame;
    }

    public String getPlayerName(NetworkPlayerInfo networkPlayerInfo) {
        if (networkPlayerInfo.getDisplayName() != null) {
            return networkPlayerInfo.getDisplayName().getFormattedText();
        }
        return ScorePlayerTeam.formatPlayerName(networkPlayerInfo.getPlayerTeam(), networkPlayerInfo.getGameProfile().getName());
    }

    public void updatePlayerList(boolean bl) {
        if (bl && !this.isBeingRendered) {
            this.lastTimeOpened = Minecraft.getSystemTime();
        }
        this.isBeingRendered = bl;
    }

    public void renderPlayerlist(int n3, Scoreboard scoreboard, ScoreObjective scoreObjective) {
        int n2;
        int n3;
        int n4;
        int n5;
        NetHandlerPlayClient netHandlerPlayClient = this.mc.thePlayer.sendQueue;
        List \u26032 = field_175252_a.sortedCopy(netHandlerPlayClient.getPlayerInfoMap());
        int \u26033 = 0;
        int \u26034 = 0;
        for (NetworkPlayerInfo networkPlayerInfo : \u26032) {
            int n6 = this.mc.fontRendererObj.getStringWidth(this.getPlayerName(networkPlayerInfo));
            \u26033 = Math.max(\u26033, n6);
            if (scoreObjective == null || scoreObjective.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) continue;
            n6 = this.mc.fontRendererObj.getStringWidth(" " + scoreboard.getValueFromObjective(networkPlayerInfo.getGameProfile().getName(), scoreObjective).getScorePoints());
            \u26034 = Math.max(\u26034, n6);
        }
        \u26032 = \u26032.subList(0, Math.min(\u26032.size(), 80));
        \u2603 = n5 = \u26032.size();
        n6 = 1;
        while (\u2603 > 20) {
            \u2603 = (n5 + ++n6 - 1) / n6;
        }
        boolean bl = \u2603 = this.mc.isIntegratedServerRunning() || this.mc.getNetHandler().getNetworkManager().getIsencrypted();
        \u2603 = scoreObjective != null ? (scoreObjective.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS ? 90 : \u26034) : 0;
        \u2603 = Math.min(n6 * ((\u2603 ? 9 : 0) + \u26033 + \u2603 + 13), n3 - 50) / n6;
        \u2603 = n3 / 2 - (\u2603 * n6 + (n6 - 1) * 5) / 2;
        n7 = 10;
        n4 = \u2603 * n6 + (n6 - 1) * 5;
        List<String> \u26035 = null;
        List<String> \u26036 = null;
        if (this.header != null) {
            \u26035 = this.mc.fontRendererObj.listFormattedStringToWidth(this.header.getFormattedText(), n3 - 50);
            for (String string : \u26035) {
                n4 = Math.max(n4, this.mc.fontRendererObj.getStringWidth(string));
            }
        }
        if (this.footer != null) {
            \u26036 = this.mc.fontRendererObj.listFormattedStringToWidth(this.footer.getFormattedText(), n3 - 50);
            for (String string : \u26036) {
                n4 = Math.max(n4, this.mc.fontRendererObj.getStringWidth(string));
            }
        }
        if (\u26035 != null) {
            int n7;
            GuiPlayerTabOverlay.drawRect(n3 / 2 - n4 / 2 - 1, n7 - 1, n3 / 2 + n4 / 2 + 1, n7 + \u26035.size() * this.mc.fontRendererObj.FONT_HEIGHT, Integer.MIN_VALUE);
            for (String string : \u26035) {
                n2 = this.mc.fontRendererObj.getStringWidth(string);
                this.mc.fontRendererObj.drawStringWithShadow(string, n3 / 2 - n2 / 2, n7, -1);
                n7 += this.mc.fontRendererObj.FONT_HEIGHT;
            }
            ++n7;
        }
        GuiPlayerTabOverlay.drawRect(n3 / 2 - n4 / 2 - 1, n7 - 1, n3 / 2 + n4 / 2 + 1, n7 + \u2603 * 9, Integer.MIN_VALUE);
        for (\u2603 = 0; \u2603 < n5; ++\u2603) {
            int \u26039;
            \u2603 = \u2603 / \u2603;
            n2 = \u2603 % \u2603;
            \u2603 = \u2603 + \u2603 * \u2603 + \u2603 * 5;
            \u2603 = n7 + n2 * 9;
            GuiPlayerTabOverlay.drawRect(\u2603, \u2603, \u2603 + \u2603, \u2603 + 8, 0x20FFFFFF);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.enableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            if (\u2603 >= \u26032.size()) continue;
            NetworkPlayerInfo networkPlayerInfo = (NetworkPlayerInfo)\u26032.get(\u2603);
            String \u26037 = this.getPlayerName(networkPlayerInfo);
            GameProfile \u26038 = networkPlayerInfo.getGameProfile();
            if (\u2603) {
                EntityPlayer entityPlayer = this.mc.theWorld.getPlayerEntityByUUID(\u26038.getId());
                \u26039 = entityPlayer != null && entityPlayer.isWearing(EnumPlayerModelParts.CAPE) && (\u26038.getName().equals("Dinnerbone") || \u26038.getName().equals("Grumm")) ? 1 : 0;
                this.mc.getTextureManager().bindTexture(networkPlayerInfo.getLocationSkin());
                int \u260310 = 8 + (\u26039 != 0 ? 8 : 0);
                int \u260311 = 8 * (\u26039 != 0 ? -1 : 1);
                Gui.drawScaledCustomSizeModalRect(\u2603, \u2603, 8.0f, \u260310, 8, \u260311, 8, 8, 64.0f, 64.0f);
                if (entityPlayer != null && entityPlayer.isWearing(EnumPlayerModelParts.HAT)) {
                    int n8 = 8 + (\u26039 != 0 ? 8 : 0);
                    \u2603 = 8 * (\u26039 != 0 ? -1 : 1);
                    Gui.drawScaledCustomSizeModalRect(\u2603, \u2603, 40.0f, n8, 8, \u2603, 8, 8, 64.0f, 64.0f);
                }
                \u2603 += 9;
            }
            if (networkPlayerInfo.getGameType() == WorldSettings.GameType.SPECTATOR) {
                \u26037 = (Object)((Object)EnumChatFormatting.ITALIC) + \u26037;
                this.mc.fontRendererObj.drawStringWithShadow(\u26037, \u2603, \u2603, -1862270977);
            } else {
                this.mc.fontRendererObj.drawStringWithShadow(\u26037, \u2603, \u2603, -1);
            }
            if (scoreObjective != null && networkPlayerInfo.getGameType() != WorldSettings.GameType.SPECTATOR && (\u26039 = (\u2603 = \u2603 + \u26033 + 1) + \u2603) - \u2603 > 5) {
                this.drawScoreboardValues(scoreObjective, \u2603, \u26038.getName(), \u2603, \u26039, networkPlayerInfo);
            }
            this.drawPing(\u2603, \u2603 - (\u2603 ? 9 : 0), \u2603, networkPlayerInfo);
        }
        if (\u26036 != null) {
            GuiPlayerTabOverlay.drawRect(n3 / 2 - n4 / 2 - 1, (n7 += \u2603 * 9 + 1) - 1, n3 / 2 + n4 / 2 + 1, n7 + \u26036.size() * this.mc.fontRendererObj.FONT_HEIGHT, Integer.MIN_VALUE);
            for (String string : \u26036) {
                n2 = this.mc.fontRendererObj.getStringWidth(string);
                this.mc.fontRendererObj.drawStringWithShadow(string, n3 / 2 - n2 / 2, n7, -1);
                n7 += this.mc.fontRendererObj.FONT_HEIGHT;
            }
        }
    }

    protected void drawPing(int n, int n2, int n3, NetworkPlayerInfo networkPlayerInfo) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(icons);
        int n4 = 0;
        \u2603 = 0;
        \u2603 = networkPlayerInfo.getResponseTime() < 0 ? 5 : (networkPlayerInfo.getResponseTime() < 150 ? 0 : (networkPlayerInfo.getResponseTime() < 300 ? 1 : (networkPlayerInfo.getResponseTime() < 600 ? 2 : (networkPlayerInfo.getResponseTime() < 1000 ? 3 : 4))));
        this.zLevel += 100.0f;
        this.drawTexturedModalRect(n2 + n - 11, n3, 0 + n4 * 10, 176 + \u2603 * 8, 10, 8);
        this.zLevel -= 100.0f;
    }

    private void drawScoreboardValues(ScoreObjective scoreObjective, int n, String string, int n2, int n3, NetworkPlayerInfo networkPlayerInfo) {
        int n4 = scoreObjective.getScoreboard().getValueFromObjective(string, scoreObjective).getScorePoints();
        if (scoreObjective.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
            this.mc.getTextureManager().bindTexture(icons);
            if (this.lastTimeOpened == networkPlayerInfo.func_178855_p()) {
                if (n4 < networkPlayerInfo.func_178835_l()) {
                    networkPlayerInfo.func_178846_a(Minecraft.getSystemTime());
                    networkPlayerInfo.func_178844_b(this.guiIngame.getUpdateCounter() + 20);
                } else if (n4 > networkPlayerInfo.func_178835_l()) {
                    networkPlayerInfo.func_178846_a(Minecraft.getSystemTime());
                    networkPlayerInfo.func_178844_b(this.guiIngame.getUpdateCounter() + 10);
                }
            }
            if (Minecraft.getSystemTime() - networkPlayerInfo.func_178847_n() > 1000L || this.lastTimeOpened != networkPlayerInfo.func_178855_p()) {
                networkPlayerInfo.func_178836_b(n4);
                networkPlayerInfo.func_178857_c(n4);
                networkPlayerInfo.func_178846_a(Minecraft.getSystemTime());
            }
            networkPlayerInfo.func_178843_c(this.lastTimeOpened);
            networkPlayerInfo.func_178836_b(n4);
            \u2603 = MathHelper.ceiling_float_int((float)Math.max(n4, networkPlayerInfo.func_178860_m()) / 2.0f);
            \u2603 = Math.max(MathHelper.ceiling_float_int(n4 / 2), Math.max(MathHelper.ceiling_float_int(networkPlayerInfo.func_178860_m() / 2), 10));
            boolean bl = \u2603 = networkPlayerInfo.func_178858_o() > (long)this.guiIngame.getUpdateCounter() && (networkPlayerInfo.func_178858_o() - (long)this.guiIngame.getUpdateCounter()) / 3L % 2L == 1L;
            if (\u2603 > 0) {
                float f = Math.min((float)(n3 - n2 - 4) / (float)\u2603, 9.0f);
                if (f > 3.0f) {
                    int n5;
                    for (n5 = \u2603; n5 < \u2603; ++n5) {
                        this.drawTexturedModalRect((float)n2 + (float)n5 * f, (float)n, \u2603 ? 25 : 16, 0, 9, 9);
                    }
                    for (n5 = 0; n5 < \u2603; ++n5) {
                        this.drawTexturedModalRect((float)n2 + (float)n5 * f, (float)n, \u2603 ? 25 : 16, 0, 9, 9);
                        if (\u2603) {
                            if (n5 * 2 + 1 < networkPlayerInfo.func_178860_m()) {
                                this.drawTexturedModalRect((float)n2 + (float)n5 * f, (float)n, 70, 0, 9, 9);
                            }
                            if (n5 * 2 + 1 == networkPlayerInfo.func_178860_m()) {
                                this.drawTexturedModalRect((float)n2 + (float)n5 * f, (float)n, 79, 0, 9, 9);
                            }
                        }
                        if (n5 * 2 + 1 < n4) {
                            this.drawTexturedModalRect((float)n2 + (float)n5 * f, (float)n, n5 >= 10 ? 160 : 52, 0, 9, 9);
                        }
                        if (n5 * 2 + 1 != n4) continue;
                        this.drawTexturedModalRect((float)n2 + (float)n5 * f, (float)n, n5 >= 10 ? 169 : 61, 0, 9, 9);
                    }
                } else {
                    float \u26032 = MathHelper.clamp_float((float)n4 / 20.0f, 0.0f, 1.0f);
                    \u2603 = (int)((1.0f - \u26032) * 255.0f) << 16 | (int)(\u26032 * 255.0f) << 8;
                    String \u26033 = "" + (float)n4 / 2.0f;
                    if (n3 - this.mc.fontRendererObj.getStringWidth(\u26033 + "hp") >= n2) {
                        \u26033 = \u26033 + "hp";
                    }
                    this.mc.fontRendererObj.drawStringWithShadow(\u26033, (n3 + n2) / 2 - this.mc.fontRendererObj.getStringWidth(\u26033) / 2, n, \u2603);
                }
            }
        } else {
            String string2 = (Object)((Object)EnumChatFormatting.YELLOW) + "" + n4;
            this.mc.fontRendererObj.drawStringWithShadow(string2, n3 - this.mc.fontRendererObj.getStringWidth(string2), n, 0xFFFFFF);
        }
    }

    public void setFooter(IChatComponent iChatComponent) {
        this.footer = iChatComponent;
    }

    public void setHeader(IChatComponent iChatComponent) {
        this.header = iChatComponent;
    }

    public void resetFooterHeader() {
        this.header = null;
        this.footer = null;
    }

    static class PlayerComparator
    implements Comparator<NetworkPlayerInfo> {
        private PlayerComparator() {
        }

        @Override
        public int compare(NetworkPlayerInfo networkPlayerInfo, NetworkPlayerInfo networkPlayerInfo2) {
            ScorePlayerTeam scorePlayerTeam = networkPlayerInfo.getPlayerTeam();
            \u2603 = networkPlayerInfo2.getPlayerTeam();
            return ComparisonChain.start().compareTrueFirst(networkPlayerInfo.getGameType() != WorldSettings.GameType.SPECTATOR, networkPlayerInfo2.getGameType() != WorldSettings.GameType.SPECTATOR).compare((Comparable)((Object)(scorePlayerTeam != null ? scorePlayerTeam.getRegisteredName() : "")), (Comparable)((Object)(\u2603 != null ? \u2603.getRegisteredName() : ""))).compare((Comparable)((Object)networkPlayerInfo.getGameProfile().getName()), (Comparable)((Object)networkPlayerInfo2.getGameProfile().getName())).result();
        }

        @Override
        public /* synthetic */ int compare(Object object, Object object2) {
            return this.compare((NetworkPlayerInfo)object, (NetworkPlayerInfo)object2);
        }
    }
}

