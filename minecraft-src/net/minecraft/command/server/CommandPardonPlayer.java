/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.command.server;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandPardonPlayer
extends CommandBase {
    @Override
    public String getCommandName() {
        return "pardon";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.unban.usage";
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender iCommandSender) {
        return MinecraftServer.getServer().getConfigurationManager().getBannedPlayers().isLanServer() && super.canCommandSenderUseCommand(iCommandSender);
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length != 1 || stringArray[0].length() <= 0) {
            throw new WrongUsageException("commands.unban.usage", new Object[0]);
        }
        MinecraftServer minecraftServer = MinecraftServer.getServer();
        GameProfile \u26032 = minecraftServer.getConfigurationManager().getBannedPlayers().isUsernameBanned(stringArray[0]);
        if (\u26032 == null) {
            throw new CommandException("commands.unban.failed", stringArray[0]);
        }
        minecraftServer.getConfigurationManager().getBannedPlayers().removeEntry(\u26032);
        CommandPardonPlayer.notifyOperators(iCommandSender, (ICommand)this, "commands.unban.success", stringArray[0]);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandPardonPlayer.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getConfigurationManager().getBannedPlayers().getKeys());
        }
        return null;
    }
}

