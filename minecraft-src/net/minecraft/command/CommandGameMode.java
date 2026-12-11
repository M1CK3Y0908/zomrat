/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.WorldSettings;

public class CommandGameMode
extends CommandBase {
    @Override
    public String getCommandName() {
        return "gamemode";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.gamemode.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length <= 0) {
            throw new WrongUsageException("commands.gamemode.usage", new Object[0]);
        }
        WorldSettings.GameType gameType = this.getGameModeFromCommand(iCommandSender, stringArray[0]);
        EntityPlayerMP \u26032 = stringArray.length >= 2 ? CommandGameMode.getPlayer(iCommandSender, stringArray[1]) : CommandGameMode.getCommandSenderAsPlayer(iCommandSender);
        ((EntityPlayer)\u26032).setGameType(gameType);
        \u26032.fallDistance = 0.0f;
        if (iCommandSender.getEntityWorld().getGameRules().getBoolean("sendCommandFeedback")) {
            ((Entity)\u26032).addChatMessage(new ChatComponentTranslation("gameMode.changed", new Object[0]));
        }
        ChatComponentTranslation \u26033 = new ChatComponentTranslation("gameMode." + gameType.getName(), new Object[0]);
        if (\u26032 != iCommandSender) {
            CommandGameMode.notifyOperators(iCommandSender, (ICommand)this, 1, "commands.gamemode.success.other", \u26032.getName(), \u26033);
        } else {
            CommandGameMode.notifyOperators(iCommandSender, (ICommand)this, 1, "commands.gamemode.success.self", \u26033);
        }
    }

    protected WorldSettings.GameType getGameModeFromCommand(ICommandSender iCommandSender, String string) throws NumberInvalidException {
        if (string.equalsIgnoreCase(WorldSettings.GameType.SURVIVAL.getName()) || string.equalsIgnoreCase("s")) {
            return WorldSettings.GameType.SURVIVAL;
        }
        if (string.equalsIgnoreCase(WorldSettings.GameType.CREATIVE.getName()) || string.equalsIgnoreCase("c")) {
            return WorldSettings.GameType.CREATIVE;
        }
        if (string.equalsIgnoreCase(WorldSettings.GameType.ADVENTURE.getName()) || string.equalsIgnoreCase("a")) {
            return WorldSettings.GameType.ADVENTURE;
        }
        if (string.equalsIgnoreCase(WorldSettings.GameType.SPECTATOR.getName()) || string.equalsIgnoreCase("sp")) {
            return WorldSettings.GameType.SPECTATOR;
        }
        return WorldSettings.getGameTypeById(CommandGameMode.parseInt(string, 0, WorldSettings.GameType.values().length - 2));
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandGameMode.getListOfStringsMatchingLastWord(stringArray, "survival", "creative", "adventure", "spectator");
        }
        if (stringArray.length == 2) {
            return CommandGameMode.getListOfStringsMatchingLastWord(stringArray, this.getListOfPlayerUsernames());
        }
        return null;
    }

    protected String[] getListOfPlayerUsernames() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 1;
    }
}

