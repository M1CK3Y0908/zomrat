/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class GuiUtilRenderComponents {
    public static String func_178909_a(String string, boolean bl) {
        if (bl || Minecraft.getMinecraft().gameSettings.chatColours) {
            return string;
        }
        return EnumChatFormatting.getTextWithoutFormattingCodes(string);
    }

    public static List<IChatComponent> splitText(IChatComponent iChatComponent, int n, FontRenderer fontRenderer, boolean bl, boolean bl2) {
        int n2 = 0;
        ChatComponentText \u26032 = new ChatComponentText("");
        ArrayList \u26033 = Lists.newArrayList();
        ArrayList \u26034 = Lists.newArrayList((Iterable)iChatComponent);
        for (\u2603 = 0; \u2603 < \u26034.size(); ++\u2603) {
            String \u26037;
            IChatComponent iChatComponent2 = (IChatComponent)\u26034.get(\u2603);
            String \u26035 = iChatComponent2.getUnformattedTextForChat();
            boolean \u26036 = false;
            if (\u26035.contains("\n")) {
                int n3 = \u26035.indexOf(10);
                \u26037 = \u26035.substring(n3 + 1);
                \u26035 = \u26035.substring(0, n3 + 1);
                ChatComponentText \u26038 = new ChatComponentText(\u26037);
                \u26038.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
                \u26034.add(\u2603 + 1, \u26038);
                \u26036 = true;
            }
            \u26037 = (\u2603 = GuiUtilRenderComponents.func_178909_a(iChatComponent2.getChatStyle().getFormattingCode() + \u26035, bl2)).endsWith("\n") ? \u2603.substring(0, \u2603.length() - 1) : \u2603;
            n5 = fontRenderer.getStringWidth(\u26037);
            ChatComponentText \u260310 = new ChatComponentText(\u26037);
            \u260310.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
            if (n2 + n5 > n) {
                String string = fontRenderer.trimStringToWidth(\u2603, n - n2, false);
                String string2 = string3 = string.length() < \u2603.length() ? \u2603.substring(string.length()) : null;
                if (string3 != null && string3.length() > 0) {
                    String string3;
                    int n4 = string.lastIndexOf(" ");
                    if (n4 >= 0 && fontRenderer.getStringWidth(\u2603.substring(0, n4)) > 0) {
                        string = \u2603.substring(0, n4);
                        if (bl) {
                            ++n4;
                        }
                        string3 = \u2603.substring(n4);
                    } else if (n2 > 0 && !\u2603.contains(" ")) {
                        string = "";
                        string3 = \u2603;
                    }
                    ChatComponentText \u26039 = new ChatComponentText(string3);
                    \u26039.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
                    \u26034.add(\u2603 + 1, \u26039);
                }
                \u2603 = string;
                int n5 = fontRenderer.getStringWidth(\u2603);
                \u260310 = new ChatComponentText(\u2603);
                \u260310.setChatStyle(iChatComponent2.getChatStyle().createShallowCopy());
                \u26036 = true;
            }
            if (n2 + n5 <= n) {
                n2 += n5;
                \u26032.appendSibling(\u260310);
            } else {
                \u26036 = true;
            }
            if (!\u26036) continue;
            \u26033.add(\u26032);
            n2 = 0;
            \u26032 = new ChatComponentText("");
        }
        \u26033.add(\u26032);
        return \u26033;
    }
}

