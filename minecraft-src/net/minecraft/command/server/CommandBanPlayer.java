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
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.UserListBansEntry;
import net.minecraft.util.BlockPos;

public class CommandBanPlayer
extends CommandBase {
    @Override
    public String getCommandName() {
        return "ban";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.ban.usage";
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender iCommandSender) {
        return MinecraftServer.getServer().getConfigurationManager().getBannedPlayers().isLanServer() && super.canCommandSenderUseCommand(iCommandSender);
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 1 || stringArray[0].length() <= 0) {
            throw new WrongUsageException("commands.ban.usage", new Object[0]);
        }
        MinecraftServer minecraftServer = MinecraftServer.getServer();
        GameProfile \u26032 = minecraftServer.getPlayerProfileCache().getGameProfileForUsername(stringArray[0]);
        if (\u26032 == null) {
            throw new CommandException("commands.ban.failed", stringArray[0]);
        }
        String \u26033 = null;
        if (stringArray.length >= 2) {
            \u26033 = CommandBanPlayer.getChatComponentFromNthArg(iCommandSender, stringArray, 1).getUnformattedText();
        }
        UserListBansEntry \u26034 = new UserListBansEntry(\u26032, null, iCommandSender.getName(), null, \u26033);
        minecraftServer.getConfigurationManager().getBannedPlayers().addEntry(\u26034);
        EntityPlayerMP \u26035 = minecraftServer.getConfigurationManager().getPlayerByUsername(stringArray[0]);
        if (\u26035 != null) {
            \u26035.playerNetServerHandler.kickPlayerFromServer("You are banned from this server.");
        }
        CommandBanPlayer.notifyOperators(iCommandSender, (ICommand)this, "commands.ban.success", stringArray[0]);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length >= 1) {
            return CommandBanPlayer.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        return null;
    }
}

