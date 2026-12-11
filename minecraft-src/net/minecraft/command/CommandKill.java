/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandKill
extends CommandBase {
    @Override
    public String getCommandName() {
        return "kill";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.kill.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray) throws CommandException {
        ICommandSender iCommandSender2;
        if (stringArray.length == 0) {
            EntityPlayerMP entityPlayerMP = CommandKill.getCommandSenderAsPlayer(iCommandSender2);
            entityPlayerMP.onKillCommand();
            CommandKill.notifyOperators(iCommandSender2, (ICommand)this, "commands.kill.successful", entityPlayerMP.getDisplayName());
            return;
        }
        Entity \u26032 = CommandKill.getEntity(iCommandSender2, stringArray[0]);
        \u26032.onKillCommand();
        CommandKill.notifyOperators(iCommandSender2, (ICommand)this, "commands.kill.successful", \u26032.getDisplayName());
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandKill.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        return null;
    }
}

