/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class CommandMessage
extends CommandBase {
    @Override
    public List<String> getCommandAliases() {
        return Arrays.asList("w", "msg");
    }

    @Override
    public String getCommandName() {
        return "tell";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.message.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 2) {
            throw new WrongUsageException("commands.message.usage", new Object[0]);
        }
        EntityPlayerMP entityPlayerMP = CommandMessage.getPlayer(iCommandSender, stringArray[0]);
        if (entityPlayerMP == iCommandSender) {
            throw new PlayerNotFoundException("commands.message.sameTarget", new Object[0]);
        }
        IChatComponent \u26032 = CommandMessage.getChatComponentFromNthArg(iCommandSender, stringArray, 1, !(iCommandSender instanceof EntityPlayer));
        ChatComponentTranslation \u26033 = new ChatComponentTranslation("commands.message.display.incoming", iCommandSender.getDisplayName(), \u26032.createCopy());
        ChatComponentTranslation \u26034 = new ChatComponentTranslation("commands.message.display.outgoing", entityPlayerMP.getDisplayName(), \u26032.createCopy());
        \u26033.getChatStyle().setColor(EnumChatFormatting.GRAY).setItalic(true);
        \u26034.getChatStyle().setColor(EnumChatFormatting.GRAY).setItalic(true);
        ((Entity)entityPlayerMP).addChatMessage(\u26033);
        iCommandSender.addChatMessage(\u26034);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        return CommandMessage.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

