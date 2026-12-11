/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.command.server;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandOp
extends CommandBase {
    @Override
    public String getCommandName() {
        return "op";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.op.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length != 1 || stringArray[0].length() <= 0) {
            throw new WrongUsageException("commands.op.usage", new Object[0]);
        }
        MinecraftServer minecraftServer = MinecraftServer.getServer();
        GameProfile \u26032 = minecraftServer.getPlayerProfileCache().getGameProfileForUsername(stringArray[0]);
        if (\u26032 == null) {
            throw new CommandException("commands.op.failed", stringArray[0]);
        }
        minecraftServer.getConfigurationManager().addOp(\u26032);
        CommandOp.notifyOperators(iCommandSender, (ICommand)this, "commands.op.success", stringArray[0]);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            String string = stringArray[stringArray.length - 1];
            ArrayList \u26032 = Lists.newArrayList();
            for (GameProfile gameProfile : MinecraftServer.getServer().getGameProfiles()) {
                if (MinecraftServer.getServer().getConfigurationManager().canSendCommands(gameProfile) || !CommandOp.doesStringStartWith(string, gameProfile.getName())) continue;
                \u26032.add(gameProfile.getName());
            }
            return \u26032;
        }
        return null;
    }
}

