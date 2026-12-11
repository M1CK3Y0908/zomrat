/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

public class CommandSaveOff
extends CommandBase {
    @Override
    public String getCommandName() {
        return "save-off";
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.save-off.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray) throws CommandException {
        ICommandSender iCommandSender2;
        MinecraftServer minecraftServer = MinecraftServer.getServer();
        boolean \u26032 = false;
        for (int i = 0; i < minecraftServer.worldServers.length; ++i) {
            if (minecraftServer.worldServers[i] == null) continue;
            WorldServer worldServer = minecraftServer.worldServers[i];
            if (worldServer.disableLevelSaving) continue;
            worldServer.disableLevelSaving = true;
            \u26032 = true;
        }
        if (!\u26032) {
            throw new CommandException("commands.save-off.alreadyOff", new Object[0]);
        }
        CommandSaveOff.notifyOperators(iCommandSender2, (ICommand)this, "commands.save.disabled", new Object[0]);
    }
}

