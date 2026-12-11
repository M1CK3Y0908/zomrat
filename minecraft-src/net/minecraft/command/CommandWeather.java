/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import java.util.Random;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;

public class CommandWeather
extends CommandBase {
    @Override
    public String getCommandName() {
        return "weather";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.weather.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 1 || stringArray.length > 2) {
            throw new WrongUsageException("commands.weather.usage", new Object[0]);
        }
        int n = (300 + new Random().nextInt(600)) * 20;
        if (stringArray.length >= 2) {
            n = CommandWeather.parseInt(stringArray[1], 1, 1000000) * 20;
        }
        WorldServer \u26032 = MinecraftServer.getServer().worldServers[0];
        WorldInfo \u26033 = \u26032.getWorldInfo();
        if ("clear".equalsIgnoreCase(stringArray[0])) {
            \u26033.setCleanWeatherTime(n);
            \u26033.setRainTime(0);
            \u26033.setThunderTime(0);
            \u26033.setRaining(false);
            \u26033.setThundering(false);
            CommandWeather.notifyOperators(iCommandSender, (ICommand)this, "commands.weather.clear", new Object[0]);
        } else if ("rain".equalsIgnoreCase(stringArray[0])) {
            \u26033.setCleanWeatherTime(0);
            \u26033.setRainTime(n);
            \u26033.setThunderTime(n);
            \u26033.setRaining(true);
            \u26033.setThundering(false);
            CommandWeather.notifyOperators(iCommandSender, (ICommand)this, "commands.weather.rain", new Object[0]);
        } else if ("thunder".equalsIgnoreCase(stringArray[0])) {
            \u26033.setCleanWeatherTime(0);
            \u26033.setRainTime(n);
            \u26033.setThunderTime(n);
            \u26033.setRaining(true);
            \u26033.setThundering(true);
            CommandWeather.notifyOperators(iCommandSender, (ICommand)this, "commands.weather.thunder", new Object[0]);
        } else {
            throw new WrongUsageException("commands.weather.usage", new Object[0]);
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandWeather.getListOfStringsMatchingLastWord(stringArray, "clear", "rain", "thunder");
        }
        return null;
    }
}

