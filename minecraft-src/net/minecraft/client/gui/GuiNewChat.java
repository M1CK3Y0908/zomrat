/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiNewChat
extends Gui {
    private static final Logger logger = LogManager.getLogger();
    private final Minecraft mc;
    private final List<String> sentMessages = Lists.newArrayList();
    private final List<ChatLine> chatLines = Lists.newArrayList();
    private final List<ChatLine> drawnChatLines = Lists.newArrayList();
    private int scrollPos;
    private boolean isScrolled;

    public GuiNewChat(Minecraft minecraft) {
        this.mc = minecraft;
    }

    public void drawChat(int n) {
        int \u26039;
        int \u26038;
        int n2;
        if (this.mc.gameSettings.chatVisibility == EntityPlayer.EnumChatVisibility.HIDDEN) {
            return;
        }
        \u2603 = this.getLineCount();
        boolean bl = false;
        int \u26032 = 0;
        int \u26033 = this.drawnChatLines.size();
        float \u26034 = this.mc.gameSettings.chatOpacity * 0.9f + 0.1f;
        if (\u26033 <= 0) {
            return;
        }
        if (this.getChatOpen()) {
            bl = true;
        }
        float \u26035 = this.getChatScale();
        int \u26036 = MathHelper.ceiling_float_int((float)this.getChatWidth() / \u26035);
        GlStateManager.pushMatrix();
        GlStateManager.translate(2.0f, 20.0f, 0.0f);
        GlStateManager.scale(\u26035, \u26035, 1.0f);
        for (n2 = 0; n2 + this.scrollPos < this.drawnChatLines.size() && n2 < \u2603; ++n2) {
            ChatLine chatLine = this.drawnChatLines.get(n2 + this.scrollPos);
            if (chatLine == null || (\u2603 = n - chatLine.getUpdatedCounter()) >= 200 && !bl) continue;
            double \u26037 = (double)\u2603 / 200.0;
            \u26037 = 1.0 - \u26037;
            \u26037 *= 10.0;
            \u26037 = MathHelper.clamp_double(\u26037, 0.0, 1.0);
            \u26037 *= \u26037;
            \u26038 = (int)(255.0 * \u26037);
            if (bl) {
                \u26038 = 255;
            }
            \u26038 = (int)((float)\u26038 * \u26034);
            ++\u26032;
            if (\u26038 <= 3) continue;
            \u26039 = 0;
            int \u260310 = -n2 * 9;
            GuiNewChat.drawRect(\u26039, \u260310 - 9, \u26039 + \u26036 + 4, \u260310, \u26038 / 2 << 24);
            String \u260311 = chatLine.getChatComponent().getFormattedText();
            GlStateManager.enableBlend();
            this.mc.fontRendererObj.drawStringWithShadow(\u260311, \u26039, \u260310 - 8, 0xFFFFFF + (\u26038 << 24));
            GlStateManager.disableAlpha();
            GlStateManager.disableBlend();
        }
        if (bl) {
            n2 = this.mc.fontRendererObj.FONT_HEIGHT;
            GlStateManager.translate(-3.0f, 0.0f, 0.0f);
            \u2603 = \u26033 * n2 + \u26033;
            \u2603 = \u26032 * n2 + \u26032;
            \u2603 = this.scrollPos * \u2603 / \u26033;
            \u2603 = \u2603 * \u2603 / \u2603;
            if (\u2603 != \u2603) {
                \u26038 = \u2603 > 0 ? 170 : 96;
                \u26039 = this.isScrolled ? 0xCC3333 : 0x3333AA;
                GuiNewChat.drawRect(0, -\u2603, 2, -\u2603 - \u2603, \u26039 + (\u26038 << 24));
                GuiNewChat.drawRect(2, -\u2603, 1, -\u2603 - \u2603, 0xCCCCCC + (\u26038 << 24));
            }
        }
        GlStateManager.popMatrix();
    }

    public void clearChatMessages() {
        this.drawnChatLines.clear();
        this.chatLines.clear();
        this.sentMessages.clear();
    }

    public void printChatMessage(IChatComponent iChatComponent) {
        this.printChatMessageWithOptionalDeletion(iChatComponent, 0);
    }

    public void printChatMessageWithOptionalDeletion(IChatComponent iChatComponent, int n) {
        this.setChatLine(iChatComponent, n, this.mc.ingameGUI.getUpdateCounter(), false);
        logger.info("[CHAT] " + iChatComponent.getUnformattedText());
    }

    private void setChatLine(IChatComponent iChatComponent, int n, int n2, boolean bl2) {
        boolean bl2;
        if (n != 0) {
            this.deleteChatLine(n);
        }
        int n3 = MathHelper.floor_float((float)this.getChatWidth() / this.getChatScale());
        List<IChatComponent> \u26032 = GuiUtilRenderComponents.splitText(iChatComponent, n3, this.mc.fontRendererObj, false, false);
        boolean \u26033 = this.getChatOpen();
        for (IChatComponent iChatComponent2 : \u26032) {
            if (\u26033 && this.scrollPos > 0) {
                this.isScrolled = true;
                this.scroll(1);
            }
            this.drawnChatLines.add(0, new ChatLine(n2, iChatComponent2, n));
        }
        while (this.drawnChatLines.size() > 100) {
            this.drawnChatLines.remove(this.drawnChatLines.size() - 1);
        }
        if (!bl2) {
            this.chatLines.add(0, new ChatLine(n2, iChatComponent, n));
            while (this.chatLines.size() > 100) {
                this.chatLines.remove(this.chatLines.size() - 1);
            }
        }
    }

    public void refreshChat() {
        this.drawnChatLines.clear();
        this.resetScroll();
        for (int i = this.chatLines.size() - 1; i >= 0; --i) {
            ChatLine chatLine = this.chatLines.get(i);
            this.setChatLine(chatLine.getChatComponent(), chatLine.getChatLineID(), chatLine.getUpdatedCounter(), true);
        }
    }

    public List<String> getSentMessages() {
        return this.sentMessages;
    }

    public void addToSentMessages(String string) {
        if (this.sentMessages.isEmpty() || !this.sentMessages.get(this.sentMessages.size() - 1).equals(string)) {
            this.sentMessages.add(string);
        }
    }

    public void resetScroll() {
        this.scrollPos = 0;
        this.isScrolled = false;
    }

    public void scroll(int n) {
        this.scrollPos += n;
        \u2603 = this.drawnChatLines.size();
        if (this.scrollPos > \u2603 - this.getLineCount()) {
            this.scrollPos = \u2603 - this.getLineCount();
        }
        if (this.scrollPos <= 0) {
            this.scrollPos = 0;
            this.isScrolled = false;
        }
    }

    public IChatComponent getChatComponent(int n, int n2) {
        if (!this.getChatOpen()) {
            return null;
        }
        ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        int \u26032 = scaledResolution.getScaleFactor();
        float \u26033 = this.getChatScale();
        int \u26034 = n / \u26032 - 3;
        int \u26035 = n2 / \u26032 - 27;
        \u26034 = MathHelper.floor_float((float)\u26034 / \u26033);
        \u26035 = MathHelper.floor_float((float)\u26035 / \u26033);
        if (\u26034 < 0 || \u26035 < 0) {
            return null;
        }
        int \u26036 = Math.min(this.getLineCount(), this.drawnChatLines.size());
        if (\u26034 <= MathHelper.floor_float((float)this.getChatWidth() / this.getChatScale()) && \u26035 < this.mc.fontRendererObj.FONT_HEIGHT * \u26036 + \u26036) {
            int n3 = \u26035 / this.mc.fontRendererObj.FONT_HEIGHT + this.scrollPos;
            if (n3 >= 0 && n3 < this.drawnChatLines.size()) {
                ChatLine chatLine = this.drawnChatLines.get(n3);
                int \u26037 = 0;
                for (IChatComponent iChatComponent : chatLine.getChatComponent()) {
                    if (!(iChatComponent instanceof ChatComponentText) || (\u26037 += this.mc.fontRendererObj.getStringWidth(GuiUtilRenderComponents.func_178909_a(((ChatComponentText)iChatComponent).getChatComponentText_TextValue(), false))) <= \u26034) continue;
                    return iChatComponent;
                }
            }
            return null;
        }
        return null;
    }

    public boolean getChatOpen() {
        return this.mc.currentScreen instanceof GuiChat;
    }

    public void deleteChatLine(int n) {
        ChatLine chatLine;
        Iterator<ChatLine> iterator = this.drawnChatLines.iterator();
        while (iterator.hasNext()) {
            chatLine = iterator.next();
            if (chatLine.getChatLineID() != n) continue;
            iterator.remove();
        }
        iterator = this.chatLines.iterator();
        while (iterator.hasNext()) {
            chatLine = iterator.next();
            if (chatLine.getChatLineID() != n) continue;
            iterator.remove();
            break;
        }
    }

    public int getChatWidth() {
        return GuiNewChat.calculateChatboxWidth(this.mc.gameSettings.chatWidth);
    }

    public int getChatHeight() {
        return GuiNewChat.calculateChatboxHeight(this.getChatOpen() ? this.mc.gameSettings.chatHeightFocused : this.mc.gameSettings.chatHeightUnfocused);
    }

    public float getChatScale() {
        return this.mc.gameSettings.chatScale;
    }

    public static int calculateChatboxWidth(float f) {
        int n = 320;
        \u2603 = 40;
        return MathHelper.floor_float(f * (float)(n - \u2603) + (float)\u2603);
    }

    public static int calculateChatboxHeight(float f) {
        int n = 180;
        \u2603 = 20;
        return MathHelper.floor_float(f * (float)(n - \u2603) + (float)\u2603);
    }

    public int getLineCount() {
        return this.getChatHeight() / 9;
    }
}

