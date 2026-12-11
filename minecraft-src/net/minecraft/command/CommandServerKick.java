/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandServerKick
extends CommandBase {
    @Override
    public String getCommandName() {
        return "kick";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.kick.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length <= 0 || stringArray[0].length() <= 1) {
            throw new WrongUsageException("commands.kick.usage", new Object[0]);
        }
        EntityPlayerMP entityPlayerMP = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(stringArray[0]);
        String \u26032 = "Kicked by an operator.";
        boolean \u26033 = false;
        if (entityPlayerMP == null) {
            throw new PlayerNotFoundException();
        }
        if (stringArray.length >= 2) {
            \u26032 = CommandServerKick.getChatComponentFromNthArg(iCommandSender, stringArray, 1).getUnformattedText();
            \u26033 = true;
        }
        entityPlayerMP.playerNetServerHandler.kickPlayerFromServer(\u26032);
        if (\u26033) {
            CommandServerKick.notifyOperators(iCommandSender, (ICommand)this, "commands.kick.success.reason", entityPlayerMP.getName(), \u26032);
        } else {
            CommandServerKick.notifyOperators(iCommandSender, (ICommand)this, "commands.kick.success", entityPlayerMP.getName());
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length >= 1) {
            return CommandServerKick.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        return null;
    }
}

