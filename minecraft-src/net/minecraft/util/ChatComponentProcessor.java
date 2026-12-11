/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.util.List;
import net.minecraft.command.CommandException;
import net.minecraft.command.EntityNotFoundException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.Entity;
import net.minecraft.util.ChatComponentScore;
import net.minecraft.util.ChatComponentSelector;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;

public class ChatComponentProcessor {
    public static IChatComponent processComponent(ICommandSender iCommandSender, IChatComponent iChatComponent2, Entity entity) throws CommandException {
        Object object;
        IChatComponent \u26033 = null;
        if (iChatComponent2 instanceof ChatComponentScore) {
            ChatComponentScore \u26034 = (ChatComponentScore)iChatComponent2;
            String \u26032 = \u26034.getName();
            if (PlayerSelector.hasArguments(\u26032)) {
                List<Entity> list = PlayerSelector.matchEntities(iCommandSender, \u26032, Entity.class);
                if (list.size() == 1) {
                    \u26032 = list.get(0).getName();
                } else {
                    throw new EntityNotFoundException();
                }
            }
            \u26033 = entity != null && \u26032.equals("*") ? new ChatComponentScore(entity.getName(), \u26034.getObjective()) : new ChatComponentScore(\u26032, \u26034.getObjective());
            ((ChatComponentScore)\u26033).setValue(\u26034.getUnformattedTextForChat());
        } else if (iChatComponent2 instanceof ChatComponentSelector) {
            object = ((ChatComponentSelector)iChatComponent2).getSelector();
            \u26033 = PlayerSelector.matchEntitiesToChatComponent(iCommandSender, (String)object);
            if (\u26033 == null) {
                \u26033 = new ChatComponentText("");
            }
        } else if (iChatComponent2 instanceof ChatComponentText) {
            \u26033 = new ChatComponentText(((ChatComponentText)iChatComponent2).getChatComponentText_TextValue());
        } else if (iChatComponent2 instanceof ChatComponentTranslation) {
            object = ((ChatComponentTranslation)iChatComponent2).getFormatArgs();
            for (int i = 0; i < ((Object[])object).length; ++i) {
                Object object2 = object[i];
                if (!(object2 instanceof IChatComponent)) continue;
                object[i] = ChatComponentProcessor.processComponent(iCommandSender, (IChatComponent)object2, entity);
            }
            \u26033 = new ChatComponentTranslation(((ChatComponentTranslation)iChatComponent2).getKey(), (Object[])object);
        } else {
            return iChatComponent2;
        }
        object = iChatComponent2.getChatStyle();
        if (object != null) {
            \u26033.setChatStyle(((ChatStyle)object).createShallowCopy());
        }
        for (IChatComponent iChatComponent : iChatComponent2.getSiblings()) {
            \u26033.appendSibling(ChatComponentProcessor.processComponent(iCommandSender, iChatComponent, entity));
        }
        return \u26033;
    }
}

